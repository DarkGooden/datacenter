package com.gitgaming.datacenter.block;

import net.minecraft.world.level.Level;
import com.gitgaming.datacenter.storage.NetworkNode;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/** Aqua OM4 fibre-optic cable that links network nodes together (2 px thick, hitbox a bit larger). */
public class FiberCableBlock extends Block implements NetworkNode {
    public static final MapCodec<FiberCableBlock> CODEC = simpleCodec(FiberCableBlock::new);
    public static final Map<Direction, BooleanProperty> PROPS = PipeBlock.PROPERTY_BY_DIRECTION;

    private static final VoxelShape CORE = Block.box(6.5, 6.5, 6.5, 9.5, 9.5, 9.5);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);

    static {
        ARMS.put(Direction.NORTH, Block.box(6.5, 6.5, 0, 9.5, 9.5, 6.5));
        ARMS.put(Direction.SOUTH, Block.box(6.5, 6.5, 9.5, 9.5, 9.5, 16));
        ARMS.put(Direction.WEST, Block.box(0, 6.5, 6.5, 6.5, 9.5, 9.5));
        ARMS.put(Direction.EAST, Block.box(9.5, 6.5, 6.5, 16, 9.5, 9.5));
        ARMS.put(Direction.DOWN, Block.box(6.5, 0, 6.5, 9.5, 6.5, 9.5));
        ARMS.put(Direction.UP, Block.box(6.5, 9.5, 6.5, 9.5, 16, 9.5));
    }

    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape shape = CORE;
            for (Direction d : Direction.values()) {
                if ((mask & (1 << d.ordinal())) != 0) shape = Shapes.or(shape, ARMS.get(d));
            }
            SHAPES[mask] = shape;
        }
    }

    public FiberCableBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (BooleanProperty p : PROPS.values()) state = state.setValue(p, false);
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PROPS.values().forEach(builder::add);
    }

    private static boolean connects(BlockState neighbor) {
        return neighbor.getBlock() instanceof NetworkNode;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values()) {
            BlockPos n = ctx.getClickedPos().relative(d);
            state = state.setValue(PROPS.get(d), connects(ctx.getLevel().getBlockState(n)));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(PROPS.get(direction), connects(neighborState));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        int mask = 0;
        for (Direction d : Direction.values()) {
            if (state.getValue(PROPS.get(d))) mask |= 1 << d.ordinal();
        }
        return SHAPES[mask];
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
}
