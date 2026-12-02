package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.storage.FluidUnits;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** How the network shows a stored fluid (see {@link FluidUnits}). Never meant to leave the network. */
public class FluidDropItem extends Item {
    public FluidDropItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack f = FluidUnits.fluid(stack, 1);
        return f.isEmpty() ? super.getName(stack) : f.getHoverName();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.fluid").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.datacenter.fluid_hint").withStyle(ChatFormatting.GRAY));
    }
}
