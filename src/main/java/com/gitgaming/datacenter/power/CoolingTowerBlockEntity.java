package com.gitgaming.datacenter.power;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.machine.MachineBlock;
import com.gitgaming.datacenter.machine.Multiblock;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModBlocks;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Evaporative cooling tower (3x5x3 multiblock): rejects the heat of every chiller within {@code towerRange} blocks.
 * Linked chillers cool {@code towerBoost} times harder and draw their make-up water from the tower's basin instead
 * of their own tank.
 */
public class CoolingTowerBlockEntity extends BlockEntity implements MenuProvider {
    private static Multiblock structure;

    private static final class Buffer extends EnergyStorage {
        Buffer() {
            super(40_000, 40_000, 0);
        }

        void use(int amount) {
            energy = Math.max(0, energy - amount);
        }
    }

    private final Buffer energy = new Buffer();
    private Multiblock.Result result = Multiblock.Result.NONE;
    private boolean running;
    private int linked;

    private final ContainerData data = PowerMenu.data(energy::getEnergyStored, energy::getMaxEnergyStored,
            () -> result.formed() ? 0 : result.expected(),
            () -> result.formed() ? 0 : (result.x() + 1) | (result.y() + 1) << 4 | (result.z() + 1) << 8,
            () -> running ? linked : 0, PowerMenu.KIND_TOWER, () -> (running ? 1 : 0) | (result.formed() ? 2 : 0));

    public CoolingTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOLING_TOWER.get(), pos, state);
    }

    /** Layers bottom to top, row 0 = front. T casing, F fan, W water source (the basin), C controller, . air. */
    public static synchronized Multiblock structure() {
        if (structure == null) {
            Multiblock.Key casing = new Multiblock.Key(Component.translatable("block.datacenter.tower_casing"),
                    s -> s.is(ModBlocks.TOWER_CASING.get()));
            structure = new Multiblock(new String[][]{
                    {"TTT", "TTT", "TTT"},
                    {"TCT", "TWT", "TTT"},
                    {"TTT", "T.T", "TTT"},
                    {"TTT", "T.T", "TTT"},
                    {"TTT", "TFT", "TTT"}})
                    .key('T', casing)
                    .key('F', new Multiblock.Key(Component.translatable("block.datacenter.tower_fan"), s -> s.is(ModBlocks.TOWER_FAN.get())))
                    .key('W', new Multiblock.Key(Component.translatable("gui.datacenter.multiblock.water"),
                            s -> s.getFluidState().isSourceOfType(Fluids.WATER)))
                    .key('.', new Multiblock.Key(Component.translatable("gui.datacenter.multiblock.air"), BlockState::isAir));
        }
        return structure;
    }

    public IEnergyStorage energy() {
        return energy;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoolingTowerBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        long now = level.getGameTime();
        if (now % 20 == 0 || result == Multiblock.Result.NONE) {
            result = structure().check(level, pos, state.getValue(MachineBlock.FACING));
        }
        int usage = Config.TOWER_USAGE.get();
        running = result.formed() && energy.getEnergyStored() >= usage;
        if (running) {
            energy.use(usage);
            FacilityMeter.report(level, worldPosition, usage);
            if (now % 10 == 0) {
                linked = 0;
                int r = Config.TOWER_RANGE.get();
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -4, -r), pos.offset(r, 4, r))) {
                    if (level.getBlockEntity(p) instanceof ChillerBlockEntity c) {
                        c.towerLink(now);
                        linked++;
                    }
                }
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
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) energy.deserializeNBT(registries, tag.get("energy"));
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
