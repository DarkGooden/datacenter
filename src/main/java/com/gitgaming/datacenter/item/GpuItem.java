package com.gitgaming.datacenter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A PCIe accelerator card for a server's expansion slot. GPUs run autocrafting in parallel: each adds a fixed
 * number of crafts per tick on top of what the CPUs do. They are the hottest part you can put in a server.
 */
public class GpuItem extends Item {
    public enum Tier {
        BASIC(4, 3.0, 3.0),
        PRO(16, 8.0, 8.0);

        public final int crafts;
        public final double heatFactor;
        public final double powerFactor;

        Tier(int crafts, double heatFactor, double powerFactor) {
            this.crafts = crafts;
            this.heatFactor = heatFactor;
            this.powerFactor = powerFactor;
        }
    }

    private final Tier tier;

    public GpuItem(Tier tier, Properties properties) {
        super(properties.stacksTo(16));
        this.tier = tier;
    }

    public Tier getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.gpu.crafts", tier.crafts).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.drive.factors",
                String.format("%.1f", tier.heatFactor), String.format("%.1f", tier.powerFactor)).withStyle(ChatFormatting.DARK_AQUA));
    }
}
