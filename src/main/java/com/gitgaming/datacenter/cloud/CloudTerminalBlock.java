package com.gitgaming.datacenter.cloud;

import com.gitgaming.datacenter.block.TerminalBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Storage Terminal that talks to a Cloud Gateway (pair it with a Cloud Link Card). */
public class CloudTerminalBlock extends TerminalBlock {
    public static final MapCodec<CloudTerminalBlock> CODEC = simpleCodec(CloudTerminalBlock::new);

    public CloudTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CloudTerminalBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        return stack.getItem() instanceof CloudLinkCardItem ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
                : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CloudTerminalBlockEntity t && t.getOnlineController() == null) {
            player.displayClientMessage(t.describe().copy().withStyle(ChatFormatting.GOLD), false);
            player.displayClientMessage(hint(t), true);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    private static net.minecraft.network.chat.Component hint(CloudTerminalBlockEntity t) {
        return net.minecraft.network.chat.Component.translatable(t.isPaired() ? "message.datacenter.cloud.unreachable"
                : "message.datacenter.cloud.pair_hint").withStyle(ChatFormatting.RED);
    }
}
