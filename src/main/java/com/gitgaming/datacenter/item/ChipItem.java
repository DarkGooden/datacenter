package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A wafer, die or chip package. Carries the lithography quality (0-100) that decides how the chip bins. */
public class ChipItem extends Item {
    public ChipItem(Properties properties) {
        super(properties);
    }

    public static int quality(ItemStack stack) {
        Integer q = stack.get(ModComponents.CHIP_QUALITY.get());
        return q == null ? -1 : q;
    }

    /** Marketing name of the process node for a quality value. */
    public static String node(int quality) {
        if (quality >= 80) return "7 nm";
        if (quality >= 60) return "14 nm";
        if (quality >= 40) return "45 nm";
        return "90 nm";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int q = quality(stack);
        if (q >= 0) {
            tooltip.add(Component.translatable("tooltip.datacenter.chip.quality", q, node(q)).withStyle(ChatFormatting.GRAY));
        }
    }
}
