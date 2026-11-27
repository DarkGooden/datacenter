package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class CreativePowerBlockEntity extends BlockEntity {
    public CreativePowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CREATIVE_POWER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CreativePowerBlockEntity be) {
        for (Direction d : Direction.values()) {
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(d), d.getOpposite());
            if (target != null && target.canReceive()) target.receiveEnergy(Integer.MAX_VALUE, false);
        }
    }
}
