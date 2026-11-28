package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.machine.MachineBlock;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Single-phase immersion cooling: a tank of dielectric coolant that the servers of every touching rack (or storage
 * array) are submerged in. Removes {@code immersionCooling} degrees per tick from each of them with only a small
 * circulation pump; the coolant slowly degrades and must be topped up with Dielectric Coolant bottles.
 */
public class ImmersionTankBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CAPACITY = 8_000, PER_BOTTLE = 1_000;

    private static final class Buffer extends EnergyStorage {
        Buffer() {
            super(10_000, 10_000, 0);
        }

        void use(int amount) {
            energy = Math.max(0, energy - amount);
        }
    }

    private final Buffer energy = new Buffer();
    private int coolant;
    private double wear;
    private boolean running;
    private int cooled;

    private final ContainerData data = PowerMenu.data(energy::getEnergyStored, energy::getMaxEnergyStored, () -> coolant,
            () -> CAPACITY, () -> running ? cooled : 0, PowerMenu.KIND_IMMERSION, () -> running ? 1 : 0);

    /** Hoppers and pipes can feed coolant bottles; the empty bottle is not kept. */
    private final IItemHandler bottles = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isCoolant(stack)) return stack;
            int room = (CAPACITY - coolant) / PER_BOTTLE;
            int n = Math.min(room, stack.getCount());
            if (n <= 0) return stack;
            if (!simulate) addCoolant(n * PER_BOTTLE);
            return stack.copyWithCount(stack.getCount() - n);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isCoolant(stack);
        }
    };

    public ImmersionTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.IMMERSION_TANK.get(), pos, state);
    }

    public static boolean isCoolant(ItemStack stack) {
        return stack.is(ModMaterials.get("dielectric_coolant"));
    }

    public IEnergyStorage energy() {
        return energy;
    }

    public IItemHandler bottles() {
        return bottles;
    }

    /** Right-click with a coolant bottle. @return the item left in the hand */
    public ItemStack pour(ItemStack held) {
        if (!isCoolant(held) || coolant + PER_BOTTLE > CAPACITY) return held;
        addCoolant(PER_BOTTLE);
        held.shrink(1);
        return held;
    }

    private void addCoolant(int mb) {
        coolant = Math.min(CAPACITY, coolant + mb);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ImmersionTankBlockEntity be) {
        be.tick(level, pos, state);
    }

    /** Racks (by their lower half) and arrays touching the tank. */
    private Set<BlockEntity> neighbours(Level level, BlockPos pos) {
        Set<BlockEntity> out = new LinkedHashSet<>();
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            BlockEntity be = level.getBlockEntity(n);
            if (be == null) be = level.getBlockEntity(n.below()); // upper half of a rack has no block entity
            if (be instanceof ServerRackBlockEntity || be instanceof StorageArrayBlockEntity) out.add(be);
        }
        return out;
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        int usage = Config.IMMERSION_USAGE.get();
        Set<BlockEntity> targets = neighbours(level, pos);
        running = !targets.isEmpty() && coolant > 0 && energy.getEnergyStored() >= usage;
        cooled = targets.size();
        if (running) {
            energy.use(usage);
            FacilityMeter.report(level, worldPosition, usage);
            double c = Config.IMMERSION_COOLING.get();
            for (BlockEntity be : targets) {
                if (be instanceof ServerRackBlockEntity r) r.chill(c);
                else if (be instanceof StorageArrayBlockEntity a) a.chill(c);
            }
            wear += Config.IMMERSION_WEAR.get() * targets.size();
            if (wear >= 1) {
                coolant = Math.max(0, coolant - (int) wear);
                wear -= (int) wear;
                if (level.getGameTime() % 40 == 0) setChanged();
            }
        }
        if (state.getValue(MachineBlock.ACTIVE) != running) {
            level.setBlock(pos, state.setValue(MachineBlock.ACTIVE, running), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energy.serializeNBT(registries));
        tag.putInt("coolant", coolant);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) energy.deserializeNBT(registries, tag.get("energy"));
        coolant = tag.getInt("coolant");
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

    static ItemStack emptyBottle() {
        return new ItemStack(Items.GLASS_BOTTLE);
    }
}
