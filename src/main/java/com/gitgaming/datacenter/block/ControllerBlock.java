package com.gitgaming.datacenter.block;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.NetworkNode;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Heart of the network: holds the FE buffer, discovers racks/terminals and runs storage operations. */
public class ControllerBlock extends BaseEntityBlock implements NetworkNode {
    public static final MapCodec<ControllerBlock> CODEC = simpleCodec(ControllerBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public ControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE, FACING);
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
        return new ControllerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.CONTROLLER.get(), ControllerBlockEntity::serverTick);
    }

    /** The player who places the controller owns the network. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable net.minecraft.world.entity.LivingEntity placer,
                            net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player && (!(player instanceof net.neoforged.neoforge.common.util.FakePlayer) || player instanceof com.gitgaming.datacenter.dev.BotPlayer)
                && level.getBlockEntity(pos) instanceof ControllerBlockEntity controller) {
            controller.setOwner(player.getUUID(), player.getGameProfile().getName());
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        com.gitgaming.datacenter.storage.NetworkChanges.changed(level, state, now);
        if (!state.is(now.getBlock()) && level.getBlockEntity(pos) instanceof ControllerBlockEntity controller) {
            controller.releaseCloudChunks();
        }
        super.onRemove(state, level, pos, now, moving);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ControllerBlockEntity controller) {
            if (controller.hasConflict()) {
                player.displayClientMessage(Component.translatable("message.datacenter.controller.conflict")
                        .withStyle(ChatFormatting.RED), false);
            } else {
                NetworkStats s = controller.stats();
                Component status = Component.translatable(s.online() ? "gui.datacenter.status.online" : "gui.datacenter.status.offline")
                        .withStyle(s.online() ? ChatFormatting.GREEN : ChatFormatting.RED);
                player.displayClientMessage(Component.translatable("message.datacenter.controller.status",
                        status, s.racks(), DriveItem.fmt(s.used()), DriveItem.fmt(s.capacity()),
                        DriveItem.fmt(s.energy()), DriveItem.fmt(s.energyCapacity()), s.usage()), false);
                var access = controller.getAccess();
                player.displayClientMessage(access.hasOwner()
                        ? Component.translatable("message.datacenter.security.owner", access.ownerName(), access.members().size())
                        .withStyle(ChatFormatting.GRAY)
                        : Component.translatable("message.datacenter.security.no_owner").withStyle(ChatFormatting.GOLD), false);
                if (s.pue() > 0) {
                    player.displayClientMessage(Component.translatable("message.datacenter.controller.pue",
                            String.format(java.util.Locale.ROOT, "%.2f", s.pueValue()), s.usage(), s.facility())
                            .withStyle(s.pue() <= 130 ? ChatFormatting.GREEN : s.pue() <= 160 ? ChatFormatting.YELLOW : ChatFormatting.GOLD), false);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        com.gitgaming.datacenter.storage.NetworkChanges.changed(level, oldState, state);
    }
}
