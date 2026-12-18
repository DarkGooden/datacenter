package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Battery bank (UPS). Charges from any source, and every tick feeds the consumers it reaches through power
 * cables (never other batteries). Its LED is lit while it is discharging.
 */
public class BatteryBlockEntity extends BlockEntity implements MenuProvider {
    private int energy;
    private int lastOut;
    private int lastIn;
    private int inThisTick;
    @Nullable
    private List<PowerGrid.Target> targets;

    private final ContainerData data = PowerMenu.data(() -> energy, BatteryBlockEntity::capacity, () -> lastIn, () -> 0, () -> lastOut,
            PowerMenu.KIND_BATTERY, () -> 0);

    public double fraction() {
        return energy / (double) capacity();
    }

    private final IEnergyStorage storage = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            int n = Math.max(0, Math.min(amount, Math.min(transfer() - inThisTick, capacity() - energy)));
            if (!simulate && n > 0) {
                energy += n;
                inThisTick += n;
            }
            return n;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            int n = Math.min(amount, Math.min(energy, transfer()));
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
            return true;
        }
    };

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BATTERY.get(), pos, state);
    }

    static int capacity() {
        try {
            return Config.BATTERY_CAPACITY.get();
        } catch (IllegalStateException e) {
            return 2_000_000;
        }
    }

    static int transfer() {
        try {
            return Config.BATTERY_TRANSFER.get();
        } catch (IllegalStateException e) {
            return 2_000;
        }
    }

    public IEnergyStorage storage() {
        return storage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BatteryBlockEntity be) {
        if (be.targets == null || level.getGameTime() % 20 == 0) be.targets = PowerGrid.scan(level, pos, true);
        be.lastIn = be.inThisTick;
        be.inThisTick = 0;
        be.lastOut = PowerGrid.pushReserve(level, be.targets, Math.min(be.energy, transfer()));
        be.energy -= be.lastOut;
        PowerDeviceBlock.setActive(level, pos, state, be.lastOut > be.lastIn);
        if (level.getGameTime() % 40 == 0) be.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("energy", energy);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = tag.getInt("energy");
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PowerMenu(id, inventory, null, data, worldPosition, null);
    }
}
