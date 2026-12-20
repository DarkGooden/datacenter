package com.gitgaming.datacenter.machine;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.item.ChipItem;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic FE-powered processing machine. Runs {@link ProcessingRecipe}s of its {@link MachineType}; multiblock
 * controllers first check their structure once a second and only work while it is complete.
 */
public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    public enum State { IDLE, RUNNING, NO_POWER, OUTPUT_FULL, INCOMPLETE }

    public static final int D_PROGRESS = 0, D_MAX = 1, D_ENERGY = 2, D_CAPACITY = 4, D_STATE = 6, D_QUALITY = 7,
            D_ERR_X = 8, D_ERR_Y = 9, D_ERR_Z = 10, D_ERR_KEY = 11, D_USAGE = 12, DATA_COUNT = 13;

    private final MachineType type;
    private final ItemStackHandler items;
    private final Energy energy;
    @Nullable
    private RecipeHolder<ProcessingRecipe> current;
    @Nullable
    private ResourceLocation savedRecipe;
    private boolean dirty = true;
    private int progress;
    private int maxProgress;
    private int usage;
    private State state = State.IDLE;
    private Multiblock.Result structure = Multiblock.Result.NONE;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case D_PROGRESS -> progress;
                case D_MAX -> maxProgress;
                case D_ENERGY -> energy.getEnergyStored() & 0xFFFF;
                case D_ENERGY + 1 -> energy.getEnergyStored() >>> 16;
                case D_CAPACITY -> energy.getMaxEnergyStored() & 0xFFFF;
                case D_CAPACITY + 1 -> energy.getMaxEnergyStored() >>> 16;
                case D_STATE -> state.ordinal();
                case D_QUALITY -> structure.quality() + 1;
                case D_ERR_X -> structure.x() + 1;
                case D_ERR_Y -> structure.y() + 1;
                case D_ERR_Z -> structure.z() + 1;
                case D_ERR_KEY -> structure.expected();
                case D_USAGE -> usage;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int v) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    /** Receive-only FE buffer. */
    public class Energy extends EnergyStorage {
        Energy(int capacity) {
            super(capacity, capacity, 0);
        }

        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            int r = super.receiveEnergy(amount, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }

        void use(int amount) {
            energy = Math.max(0, energy - amount);
        }

        void set(int amount) {
            energy = Math.min(capacity, Math.max(0, amount));
        }
    }

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACHINE.get(), pos, state);
        this.type = ((MachineBlock) state.getBlock()).type();
        this.items = createHandler(type, () -> {
            dirty = true;
            setChanged();
        });
        int cap = capacity();
        this.energy = new Energy(type.multiblock ? cap * 8 : cap);
    }

    private static int capacity() {
        try {
            return Config.MACHINE_CAPACITY.get();
        } catch (IllegalStateException e) {
            return 20_000;
        }
    }

    public static ItemStackHandler createHandler(MachineType type, Runnable onChange) {
        return new ItemStackHandler(type.slots()) {
            @Override
            protected void onContentsChanged(int slot) {
                onChange.run();
            }
        };
    }

    public MachineType type() {
        return type;
    }

    public ItemStackHandler items() {
        return items;
    }

    public IEnergyStorage energy() {
        return energy;
    }

    public ContainerData data() {
        return data;
    }

    public State state() {
        return state;
    }

    public Multiblock.Result structure() {
        return structure;
    }

    /** Automation view: inputs can be inserted, only outputs extracted. */
    public final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= type.inputs) return stack;
            // keep different ingredients in different slots so a hopper cannot fill every slot with coal
            for (int s = 0; s < type.inputs; s++) {
                if (s != slot && ItemStack.isSameItemSameComponents(items.getStackInSlot(s), stack)) {
                    return s < slot ? stack : items.insertItem(s, stack, simulate);
                }
            }
            return items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < type.firstOutput()) return ItemStack.EMPTY;
            return items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < type.inputs;
        }
    };

    // ---------------------------------------------------------------- ticking

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        be.tick(level, state);
    }

    private void tick(Level level, BlockState blockState) {
        if (savedRecipe != null) {
            current = findById(level, savedRecipe);
            savedRecipe = null;
        }
        if (type.multiblock) {
            Multiblock m = type.structure();
            if (m != null && (level.getGameTime() % 20 == 0 || structure == Multiblock.Result.NONE)) {
                structure = m.check(level, worldPosition, blockState.getValue(MachineBlock.FACING));
            }
            if (!structure.formed()) {
                setState(level, blockState, State.INCOMPLETE);
                progress = 0;
                return;
            }
        }
        if (dirty) {
            dirty = false;
            RecipeHolder<ProcessingRecipe> found = current != null && current.value().matches(input(), level) ? current : find(level);
            if (found != current) progress = 0;
            current = found;
        }
        if (current == null) {
            progress = 0;
            maxProgress = 0;
            usage = 0;
            setState(level, blockState, State.IDLE);
            return;
        }
        ProcessingRecipe r = current.value();
        double speed = Config.MACHINE_SPEED.get();
        maxProgress = Math.max(1, (int) Math.round(r.time() / speed));
        usage = (int) Math.ceil(r.energy() * (double) r.time() / maxProgress);
        if (!outputsFit(r)) {
            setState(level, blockState, State.OUTPUT_FULL);
            return;
        }
        if (energy.getEnergyStored() < usage) {
            setState(level, blockState, State.NO_POWER);
            return;
        }
        energy.use(usage);
        setState(level, blockState, State.RUNNING);
        if (++progress >= maxProgress) {
            progress = 0;
            finish(level, r);
        }
        if (level.getGameTime() % 40 == 0) setChanged();
    }

    private void setState(Level level, BlockState blockState, State s) {
        state = s;
        boolean active = s == State.RUNNING;
        if (blockState.getValue(MachineBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, blockState.setValue(MachineBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
        }
    }

    private MachineInput input() {
        List<ItemStack> in = new ArrayList<>(type.inputs);
        for (int i = 0; i < type.inputs; i++) in.add(items.getStackInSlot(i));
        return new MachineInput(type, in, type.tool ? items.getStackInSlot(type.toolSlot()) : ItemStack.EMPTY);
    }

    @Nullable
    private RecipeHolder<ProcessingRecipe> find(Level level) {
        MachineInput in = input();
        // the fullest match wins: glass + silver plate (blank photomask) must not eat a DUV lens being loaded
        RecipeHolder<ProcessingRecipe> best = null;
        for (RecipeHolder<ProcessingRecipe> h : level.getRecipeManager().getAllRecipesFor(ModRecipes.PROCESSING.get())) {
            if (!h.value().matches(in, level)) continue;
            if (best == null || weight(h.value()) > weight(best.value())) best = h;
        }
        return best;
    }

    private static int weight(ProcessingRecipe r) {
        return r.inputs().size() * 1000 + r.inputs().stream().mapToInt(ProcessingRecipe.Input::count).sum() + (r.tool().isPresent() ? 500 : 0);
    }

    @Nullable
    private static RecipeHolder<ProcessingRecipe> findById(Level level, ResourceLocation id) {
        var h = level.getRecipeManager().byKey(id).orElse(null);
        if (h != null && h.value() instanceof ProcessingRecipe) {
            @SuppressWarnings("unchecked") RecipeHolder<ProcessingRecipe> cast = (RecipeHolder<ProcessingRecipe>) h;
            return cast;
        }
        return null;
    }

    private boolean outputsFit(ProcessingRecipe r) {
        List<ItemStack> slots = input().items();
        int[] assign = r.assign(slots);
        int stamped = stampedQuality(r, assign == null ? -1 : inputQuality(slots, assign));
        List<ItemStack> sim = outputCopy();
        for (ProcessingRecipe.Output o : r.outputs()) {
            // binning produces only one of the outputs, so each one must fit on its own
            if (r.binning()) sim = outputCopy();
            if (!place(sim, stamp(o.item().copy(), stamped), true)) return false;
        }
        return true;
    }

    /** Highest chip quality among the stacks that feed the recipe, -1 if none has one. */
    private static int inputQuality(List<ItemStack> slots, int[] assign) {
        int quality = -1;
        for (int slot : assign) quality = Math.max(quality, ChipItem.quality(slots.get(slot)));
        return quality;
    }

    /** Quality written on the outputs: the multiblock's for lithography, the input's when carried, else -1. */
    private int stampedQuality(ProcessingRecipe r, int inputQuality) {
        return r.stampQuality() ? Math.max(0, structure.quality()) : r.carryQuality() ? inputQuality : -1;
    }

    private static ItemStack stamp(ItemStack out, int quality) {
        if (quality >= 0 && out.getItem() instanceof ChipItem) out.set(ModComponents.CHIP_QUALITY.get(), quality);
        return out;
    }

    private List<ItemStack> outputCopy() {
        int first = type.firstOutput();
        List<ItemStack> sim = new ArrayList<>();
        for (int i = 0; i < type.outputs; i++) sim.add(items.getStackInSlot(first + i).copy());
        return sim;
    }

    /** Puts a stack into the simulated (or real) output list; returns false if it does not fit entirely. */
    private static boolean place(List<ItemStack> outs, ItemStack stack, boolean merge) {
        for (int i = 0; i < outs.size() && !stack.isEmpty(); i++) {
            ItemStack o = outs.get(i);
            if (!o.isEmpty() && ItemStack.isSameItemSameComponents(o, stack)) {
                int n = Math.min(stack.getCount(), o.getMaxStackSize() - o.getCount());
                o.grow(n);
                stack.shrink(n);
            }
        }
        for (int i = 0; i < outs.size() && !stack.isEmpty(); i++) {
            if (outs.get(i).isEmpty()) {
                outs.set(i, stack.copy());
                stack.setCount(0);
            }
        }
        return stack.isEmpty();
    }

    private void finish(Level level, ProcessingRecipe r) {
        List<ItemStack> slots = input().items();
        int[] assign = r.assign(slots);
        if (assign == null) {
            dirty = true;
            return;
        }
        int quality = -1;
        for (int k = 0; k < assign.length; k++) {
            ItemStack st = slots.get(assign[k]);
            quality = Math.max(quality, ChipItem.quality(st));
        }
        for (int k = 0; k < assign.length; k++) items.extractItem(assign[k], r.inputs().get(k).count(), false);
        if (r.tool().isPresent()) {
            ItemStack tool = items.getStackInSlot(type.toolSlot()).copy();
            if (tool.isDamageableItem() && level instanceof ServerLevel sl) {
                tool.hurtAndBreak(1, sl, null, item -> {});
            }
            items.setStackInSlot(type.toolSlot(), tool);
        }

        List<ItemStack> produced = new ArrayList<>();
        if (r.binning()) {
            int total = 0;
            for (ProcessingRecipe.Output o : r.outputs()) total += o.weightFor(quality);
            if (total > 0) {
                int roll = level.random.nextInt(total);
                for (ProcessingRecipe.Output o : r.outputs()) {
                    roll -= o.weightFor(quality);
                    if (roll < 0) {
                        produced.add(o.item().copy());
                        break;
                    }
                }
            }
        } else {
            for (ProcessingRecipe.Output o : r.outputs()) {
                if (o.chance() >= 1f || level.random.nextFloat() < o.chance()) produced.add(o.item().copy());
            }
        }
        int stamped = stampedQuality(r, quality);
        int first = type.firstOutput();
        for (ItemStack out : produced) {
            stamp(out, stamped);
            for (int i = 0; i < type.outputs && !out.isEmpty(); i++) out = items.insertItem(first + i, out, false);
            if (!out.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, out);
            }
        }
        dirty = true;
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty()) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
            items.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    // ---------------------------------------------------------------- persistence & menu

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("progress", progress);
        if (current != null) tag.putString("recipe", current.id().toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("items")) {
            ItemStackHandler saved = new ItemStackHandler();
            saved.deserializeNBT(registries, tag.getCompound("items"));
            for (int i = 0; i < items.getSlots() && i < saved.getSlots(); i++) items.setStackInSlot(i, saved.getStackInSlot(i));
        }
        energy.set(tag.getInt("energy"));
        progress = tag.getInt("progress");
        if (tag.contains("recipe")) savedRecipe = ResourceLocation.tryParse(tag.getString("recipe"));
        dirty = true;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(id, inventory, this);
    }
}
