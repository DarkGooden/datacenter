package com.gitgaming.datacenter.cloud;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** Use on a Cloud Gateway to record it, then on Cloud Terminals to pair them with that gateway. */
public class CloudLinkCardItem extends Item {
    public CloudLinkCardItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        if (level.getBlockEntity(pos) instanceof CloudGatewayBlockEntity) {
            if (!level.isClientSide) {
                CompoundTag tag = new CompoundTag();
                tag.putString("dim", level.dimension().location().toString());
                tag.putInt("x", pos.getX());
                tag.putInt("y", pos.getY());
                tag.putInt("z", pos.getZ());
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                if (player != null) player.displayClientMessage(Component.translatable("message.datacenter.cloud.card_set",
                        pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.getBlockEntity(pos) instanceof CloudTerminalBlockEntity t) {
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            ResourceLocation dim = ResourceLocation.tryParse(tag.getString("dim"));
            if (!tag.contains("dim") || dim == null) {
                if (!level.isClientSide && player != null) player.displayClientMessage(
                        Component.translatable("message.datacenter.cloud.card_empty").withStyle(ChatFormatting.RED), true);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                t.pair(ResourceKey.create(Registries.DIMENSION, dim), new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")));
                if (player != null) player.displayClientMessage(t.describe().copy().withStyle(ChatFormatting.GREEN), false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains("dim")) {
            tooltip.add(Component.translatable("tooltip.datacenter.cloud_card.linked", tag.getString("dim"),
                    tag.getInt("x"), tag.getInt("y"), tag.getInt("z")).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.datacenter.cloud_card.empty").withStyle(ChatFormatting.GRAY));
        }
    }
}
