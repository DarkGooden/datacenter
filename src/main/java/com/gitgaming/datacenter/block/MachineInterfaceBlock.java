package com.gitgaming.datacenter.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.gitgaming.datacenter.storage.NetworkNode;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * Industrial I/O gateway: lets the network drive the furnaces touching it. Autocrafting sends smelting inputs and
 * fuel into them and collects the results. No block entity: the controller finds the machines while scanning.
 */
public class MachineInterfaceBlock extends HorizontalDirectionalBlock implements NetworkNode {
    public static final MapCodec<MachineInterfaceBlock> CODEC = simpleCodec(MachineInterfaceBlock::new);

    public MachineInterfaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        com.gitgaming.datacenter.storage.NetworkChanges.changed(level, state, newState);
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        com.gitgaming.datacenter.storage.NetworkChanges.changed(level, oldState, state);
    }

    /** A machine placed or removed next to the interface changes what autocrafting can use. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block neighbor,
                                   BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, neighbor, from, moving);
        if (level.getBlockState(from).getBlock() != neighbor) com.gitgaming.datacenter.storage.NetworkChanges.changed(level);
    }
}
