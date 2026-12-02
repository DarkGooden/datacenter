package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.TapeLibraryMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.DriveContents;
import com.gitgaming.datacenter.storage.DriveTier;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.StorageProvider;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Tape library: cold archive storage. Holds LTO cartridges with huge capacity, makes no heat and uses little power,
 * but the robot can only move {@code tapeItemsPerTick} items per tick (reads and writes). The network fills racks
 * first and only writes to tape when the racks are full; reads also try racks first.
 */
public class TapeLibraryBlockEntity extends BlockEntity implements MenuProvider, StorageProvider {
    public static final int SLOTS = 6;
    private static final int LINK_TIMEOUT = 5;

    private final ItemStackHandler tapes = createHandler(this::setChanged);
    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;
    private boolean networkPowered;
    private long tokens;
    private long lastActivity = -1000;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> isOnline() ? 1 : 0;
                case 1 -> level != null && level.getGameTime() - lastActivity < 20 ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public TapeLibraryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TAPE_LIBRARY.get(), pos, state);
    }

    public static ItemStackHandler createHandler(Runnable onChange) {
        return new ItemStackHandler(SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                onChange.run();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof DriveItem d && d.getTier() == DriveTier.TAPE;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
    }

    public ItemStackHandler getTapes() {
        return tapes;
    }

    public ContainerData getData() {
        return data;
    }

    public void link(BlockPos controller, long now, boolean powered) {
        this.controllerPos = controller;
        this.lastLinkTick = now;
        this.networkPowered = powered;
    }

    public boolean isOnline() {
        return level != null && controllerPos != null && networkPowered && level.getGameTime() - lastLinkTick <= LINK_TIMEOUT;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TapeLibraryBlockEntity lib) {
        int rate = Config.TAPE_ITEMS_PER_TICK.get();
        lib.tokens = Math.min(lib.tokens + rate, rate * 20L);
    }

    private void spend(long n) {
        tokens -= n;
        if (n > 0 && level != null) lastActivity = level.getGameTime();
        if (n > 0) setChanged();
    }

    // ---------------------------------------------------------------- StorageProvider

    @Override
    public long insert(ItemStack template, long amount, boolean simulate, boolean existingOnly, boolean cached, int mask) {
        if (!StorageProvider.visible(lun, mask) || !isOnline()) return 0;
        long want = Math.min(amount, com.gitgaming.datacenter.storage.FluidUnits.allowance(template, tokens));
        long done = 0;
        for (int i = 0; i < SLOTS && done < want; i++) {
            ItemStack tape = tapes.getStackInSlot(i);
            if (!(tape.getItem() instanceof DriveItem)) continue;
            if (existingOnly != DriveItem.contains(tape, template)) continue;
            done += DriveItem.insert(tape, template, want - done, simulate);
        }
        if (!simulate) spend(com.gitgaming.datacenter.storage.FluidUnits.units(template, done));
        return done;
    }

    @Override
    public long extract(ItemStack template, long amount, boolean simulate, boolean cached, int mask) {
        if (!StorageProvider.visible(lun, mask) || !isOnline()) return 0;
        long want = Math.min(amount, com.gitgaming.datacenter.storage.FluidUnits.allowance(template, tokens));
        long done = 0;
        for (int i = 0; i < SLOTS && done < want; i++) {
            ItemStack tape = tapes.getStackInSlot(i);
            if (tape.getItem() instanceof DriveItem) done += DriveItem.extract(tape, template, want - done, simulate);
        }
        if (!simulate) spend(com.gitgaming.datacenter.storage.FluidUnits.units(template, done));
        return done;
    }

    @Override
    public long count(ItemStack template, int mask) {
        if (!StorageProvider.visible(lun, mask) || !isOnline()) return 0;
        long total = 0;
        for (int i = 0; i < SLOTS; i++) total += DriveItem.count(tapes.getStackInSlot(i), template);
        return total;
    }

    @Override
    public void collect(Map<ItemKey, Long> out, int mask) {
        if (!StorageProvider.visible(lun, mask) || !isOnline()) return;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack tape = tapes.getStackInSlot(i);
            if (!(tape.getItem() instanceof DriveItem)) continue;
            for (StoredStack e : DriveItem.contents(tape).entries()) out.merge(new ItemKey(e.template()), e.count(), Long::sum);
        }
    }

    @Override
    public long[] capacityInfo() {
        long[] r = new long[4];
        if (!isOnline()) return r;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack tape = tapes.getStackInSlot(i);
            if (!(tape.getItem() instanceof DriveItem d)) continue;
            DriveContents c = DriveItem.contents(tape);
            r[0] += c.totalItems();
            r[1] += d.getTier().capacity();
            r[2] += c.types();
            r[3] += d.getTier().maxTypes();
        }
        return r;
    }

    /** SAN volume of this library, -1 when unassigned. */
    private int lun = -1;

    public int lun() {
        return lun;
    }

    public void setLun(int lun) {
        this.lun = lun;
        setChanged();
    }

    public int tapeCount() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) if (!tapes.getStackInSlot(i).isEmpty()) n++;
        return n;
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = tapes.getStackInSlot(i);
            if (!s.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
                tapes.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    // ---------------------------------------------------------------- persistence / menu

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tapes", tapes.serializeNBT(registries));
        tag.putInt("lun", lun);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lun = tag.contains("lun") ? tag.getInt("lun") : -1;
        if (tag.contains("tapes")) {
            ItemStackHandler saved = new ItemStackHandler();
            saved.deserializeNBT(registries, tag.getCompound("tapes"));
            for (int i = 0; i < SLOTS; i++) tapes.setStackInSlot(i, i < saved.getSlots() ? saved.getStackInSlot(i) : ItemStack.EMPTY);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.tape_library");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new TapeLibraryMenu(containerId, inventory, this);
    }
}
