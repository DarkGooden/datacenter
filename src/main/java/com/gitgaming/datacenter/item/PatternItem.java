package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.crafting.Pattern;
import com.gitgaming.datacenter.menu.PatternMenu;
import com.gitgaming.datacenter.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Processing Pattern: use it to set what one machine run takes (items and fluids) and gives; put it in a Pattern
 * Provider facing the machine and autocrafting can make the output. Sneak + use clears it.
 */
public class PatternItem extends Item {
    public PatternItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public static Pattern pattern(ItemStack stack) {
        Pattern p = stack.get(ModComponents.PATTERN.get());
        return p != null && p.valid() ? p : null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) stack.remove(ModComponents.PATTERN.get());
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new PatternMenu(id, inv, hand),
                    Component.translatable("item.datacenter.processing_pattern")), buf -> buf.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        Pattern p = pattern(stack);
        return p == null ? super.getName(stack)
                : Component.translatable("item.datacenter.processing_pattern.encoded",
                        p.makesItem() ? p.primary().getHoverName() : p.fluidOutputs().get(0).getHoverName());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return pattern(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Pattern p = stack.get(ModComponents.PATTERN.get());
        if (p == null || (p.inputs().isEmpty() && p.fluids().isEmpty() && p.outputs().isEmpty() && p.fluidOutputs().isEmpty())) {
            tooltip.add(Component.translatable("tooltip.datacenter.pattern.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("tooltip.datacenter.pattern.inputs").withStyle(ChatFormatting.GRAY));
        for (ItemStack s : p.inputs()) {
            tooltip.add(Component.literal("  " + s.getCount() + "× ").append(s.getHoverName()).withStyle(ChatFormatting.WHITE));
        }
        for (var f : p.fluids()) {
            tooltip.add(Component.literal("  " + f.getAmount() + " mB ").append(f.getHoverName()).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tooltip.datacenter.pattern.outputs").withStyle(ChatFormatting.GRAY));
        for (ItemStack s : p.outputs()) {
            tooltip.add(Component.literal("  " + s.getCount() + "× ").append(s.getHoverName()).withStyle(ChatFormatting.GREEN));
        }
        for (var f : p.fluidOutputs()) {
            tooltip.add(Component.literal("  " + f.getAmount() + " mB ").append(f.getHoverName()).withStyle(ChatFormatting.DARK_AQUA));
        }
        if (!p.valid()) tooltip.add(Component.translatable("tooltip.datacenter.pattern.incomplete").withStyle(ChatFormatting.RED));
    }
}
