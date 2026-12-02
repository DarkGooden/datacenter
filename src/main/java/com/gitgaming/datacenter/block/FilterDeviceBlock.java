package com.gitgaming.datacenter.block;

import com.gitgaming.datacenter.block.entity.LevelEmitterBlockEntity;
import com.gitgaming.datacenter.block.entity.StockKeeperBlockEntity;
import com.gitgaming.datacenter.menu.FilterDevice;
import com.gitgaming.datacenter.menu.IoBusMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.NetworkChanges;
import com.gitgaming.datacenter.storage.NetworkNode;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Network blocks configured with the filter menu: the Level Emitter (a redstone signal from a stored amount) and
 * the Stock Keeper (keeps items crafted). {@code POWERED} is the emitter's output; the Stock Keeper never sets it.
 */
public class FilterDeviceBlock extends BaseEntityBlock implements NetworkNode {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private final boolean emitter;
    private final MapCodec<FilterDeviceBlock> codec;

    public FilterDeviceBlock(Properties properties, boolean emitter) {
        super(properties);
        this.emitter = emitter;
        this.codec = simpleCodec(p -> new FilterDeviceBlock(p, emitter));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    public boolean isEmitter() {
        return emitter;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return emitter ? new LevelEmitterBlockEntity(pos, state) : new StockKeeperBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return emitter ? createTickerHelper(type, ModBlockEntities.LEVEL_EMITTER.get(), LevelEmitterBlockEntity::serverTick)
                : createTickerHelper(type, ModBlockEntities.STOCK_KEEPER.get(), StockKeeperBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FilterDevice device && device instanceof MenuProvider provider) {
            player.openMenu(provider, buf -> IoBusMenu.writeOpenData(buf, device));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // ---------------------------------------------------------------- redstone output (emitter)

    @Override
    protected boolean isSignalSource(BlockState state) {
        return emitter;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return emitter && state.getValue(POWERED) ? 15 : 0;
    }

    // ---------------------------------------------------------------- network changes

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        NetworkChanges.changed(level, state, newState);
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        NetworkChanges.changed(level, oldState, state);
    }
}
