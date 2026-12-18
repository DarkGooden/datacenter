package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.machine.MachineBlock;
import com.gitgaming.datacenter.registry.ModBlockEntities;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Water-cooled chiller: while it has FE and water it pulls heat out of every server rack and storage array within
 * {@code chillerRange} blocks, sharing {@code chillerCooling} degrees per tick between them. Water evaporates in
 * the cooling loop; a water source block next to the chiller tops the tank up, or fill it with buckets / pipes.
 */
public class ChillerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int TANK = 16_000;

    /** Receive-only buffer that the chiller drains itself. */
    private static final class Buffer extends EnergyStorage {
        Buffer() {
            super(50_000, 50_000, 0);
        }

        void use(int amount) {
            energy = Math.max(0, energy - amount);
        }
    }

    private final Buffer energy = new Buffer();
    private final FluidTank water = new FluidTank(TANK, s -> s.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final List<BlockPos> targets = new ArrayList<>();
    private double evaporation;
    private boolean running;
    /** The hysteresis state (some rack is warm enough to cool), kept apart from running so a lack of FE or water does not reset it. */
    private boolean cooling;
    private int cooled;
    /** Last tick a formed, powered cooling tower in range served this chiller. */
    private long lastTower = -1000;

    private final ContainerData data = PowerMenu.data(energy::getEnergyStored, energy::getMaxEnergyStored,
            water::getFluidAmount, () -> TANK, () -> running ? cooled : 0, PowerMenu.KIND_CHILLER, () -> (running ? 1 : 0) | (tower() ? 2 : 0));

    public void towerLink(long now) {
        lastTower = now;
    }

    private boolean tower() {
        return level != null && level.getGameTime() - lastTower < 40;
    }

    public ChillerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHILLER.get(), pos, state);
    }

    public IEnergyStorage energy() {
        return energy;
    }

    public IFluidHandler water() {
        return water;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChillerBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        long now = level.getGameTime();
        if (now % 20 == 0) {
            rescan(level, pos);
            // a water source next to the chiller is the building's water supply
            for (Direction d : Direction.values()) {
                if (level.getFluidState(pos.relative(d)).isSourceOfType(Fluids.WATER)) {
                    water.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
                    break;
                }
            }
        }
        int usage = Config.CHILLER_USAGE.get();
        boolean tower = tower();
        cooling = anyWarm(level, cooling);
        running = cooling && energy.getEnergyStored() >= usage && (tower || water.getFluidAmount() > 0);
        if (running) {
            energy.use(usage);
            FacilityMeter.report(level, worldPosition, usage);
            if (!tower) { // with a cooling tower the make-up water comes from the tower's basin
                evaporation += Config.CHILLER_WATER.get();
                if (evaporation >= 1) {
                    water.drain((int) evaporation, IFluidHandler.FluidAction.EXECUTE);
                    evaporation -= (int) evaporation;
                }
            }
            double each = Config.CHILLER_COOLING.get() * (tower ? Config.TOWER_BOOST.get() : 1.0) / targets.size();
            cooled = 0;
            for (BlockPos p : targets) {
                if (level.getBlockEntity(p) instanceof ServerRackBlockEntity r) {
                    r.chill(each);
                    cooled++;
                } else if (level.getBlockEntity(p) instanceof StorageArrayBlockEntity a) {
                    a.chill(each);
                    cooled++;
                }
            }
        }
        if (state.getValue(MachineBlock.ACTIVE) != running) {
            level.setBlock(pos, state.setValue(MachineBlock.ACTIVE, running), Block.UPDATE_CLIENTS);
        }
    }

    /**
     * Idle (no FE, no water) while every rack and array in range is near ambient temperature. With hysteresis: an
     * idle chiller starts when one is {@code chillerStart} degrees above ambient, a running one stops when all are
     * within {@code chillerStop} degrees, so it does not flicker on and off every tick.
     */
    private boolean anyWarm(Level level, boolean wasCooling) {
        double margin = wasCooling ? Config.CHILLER_STOP.get() : Config.CHILLER_START.get();
        for (BlockPos p : targets) {
            BlockEntity be = level.getBlockEntity(p);
            double t = be instanceof ServerRackBlockEntity r ? r.getTemperature()
                    : be instanceof StorageArrayBlockEntity a ? a.getTemperature() : ServerRackBlockEntity.AMBIENT;
            if (t > ServerRackBlockEntity.AMBIENT + margin) return true;
        }
        return false;
    }

    private void rescan(Level level, BlockPos pos) {
        targets.clear();
        int r = Config.CHILLER_RANGE.get();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -2, -r), pos.offset(r, 2, r))) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof ServerRackBlockEntity || be instanceof StorageArrayBlockEntity) targets.add(p.immutable());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energy.serializeNBT(registries));
        tag.put("water", water.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) energy.deserializeNBT(registries, tag.get("energy"));
        if (tag.contains("water")) water.readFromNBT(registries, tag.getCompound("water"));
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
