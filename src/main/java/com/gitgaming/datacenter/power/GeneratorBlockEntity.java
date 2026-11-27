package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.registry.ModBlockEntities;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Burns any furnace fuel for {@code generatorOutput} FE/t and pushes it through the power cables. */
public class GeneratorBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler fuel = createHandler(this::setChanged);
    private int energy;
    private int burn;
    private int burnTotal;
    private int lastOut;
    @Nullable
    private List<PowerGrid.Target> targets;

    /** Backup mode: only starts burning when a battery on its grid falls below 30 %, keeps going until they reach 90 %. */
    private boolean backup;
    private boolean backupRunning;

    private final ContainerData data = PowerMenu.data(() -> energy, GeneratorBlockEntity::capacity, () -> burn, () -> burnTotal,
            () -> lastOut, PowerMenu.KIND_GENERATOR, () -> backup ? 1 : 0);

    /** External view: other mods may pull energy out, nothing can be pushed in. */
    private final IEnergyStorage external = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            int n = Math.min(amount, energy);
            if (!simulate) energy -= n;
            return n;
        }

        @Override
        public int getEnergyStored() {
            return energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return capacity();
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return false;
        }
    };

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    public static ItemStackHandler createHandler(Runnable onChange) {
        return new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                onChange.run();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getBurnTime(RecipeType.SMELTING) > 0;
            }
        };
    }

    static int capacity() {
        try {
            return Config.GENERATOR_CAPACITY.get();
        } catch (IllegalStateException e) {
            return 50_000;
        }
    }

    public ItemStackHandler fuel() {
        return fuel;
    }

    public IEnergyStorage external() {
        return external;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        int output = Config.GENERATOR_OUTPUT.get();
        int cap = capacity();
        if (targets == null || level.getGameTime() % 20 == 0) targets = PowerGrid.scan(level, pos, false);
        if (burn <= 0 && energy + output <= cap && (!backup || backupDemand(level))) {
            ItemStack f = fuel.getStackInSlot(0);
            int t = f.getBurnTime(RecipeType.SMELTING);
            if (t > 0) {
                burnTotal = burn = t;
                ItemStack remainder = f.getCraftingRemainingItem();
                fuel.extractItem(0, 1, false);
                if (!remainder.isEmpty() && fuel.getStackInSlot(0).isEmpty()) fuel.setStackInSlot(0, remainder);
            }
        }
        if (burn > 0) {
            burn--;
            energy = Math.min(cap, energy + output);
        }
        lastOut = PowerGrid.push(level, targets, Math.min(energy, output * 4));
        energy -= lastOut;
        PowerDeviceBlock.setActive(level, pos, state, burn > 0);
        if (level.getGameTime() % 40 == 0) setChanged();
    }

    /** Hysteresis on the lowest battery charge of the grid (no battery: always run). */
    private boolean backupDemand(Level level) {
        double lowest = 2;
        for (PowerGrid.Target t : targets) {
            if (level.getBlockEntity(t.pos()) instanceof BatteryBlockEntity b) lowest = Math.min(lowest, b.fraction());
        }
        if (lowest > 1) return true;
        if (lowest < 0.3) backupRunning = true;
        else if (lowest >= 0.9) backupRunning = false;
        return backupRunning;
    }

    public void toggleBackup() {
        backup = !backup;
        backupRunning = false;
        setChanged();
    }

    public void dropContents() {
        if (level != null) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), fuel.getStackInSlot(0));
        fuel.setStackInSlot(0, ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("fuel", fuel.serializeNBT(registries));
        tag.putInt("energy", energy);
        tag.putInt("burn", burn);
        tag.putInt("burnTotal", burnTotal);
        tag.putBoolean("backup", backup);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("fuel")) fuel.deserializeNBT(registries, tag.getCompound("fuel"));
        energy = tag.getInt("energy");
        burn = tag.getInt("burn");
        burnTotal = tag.getInt("burnTotal");
        backup = tag.getBoolean("backup");
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PowerMenu(id, inventory, fuel, data, worldPosition, this::toggleBackup);
    }
}
