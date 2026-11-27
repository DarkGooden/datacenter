package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.storage.CpuTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A server processor. More cores = more items per tick through the network and faster autocrafting. */
public class CpuItem extends Item {
    private final CpuTier tier;

    public CpuItem(CpuTier tier, Properties properties) {
        super(properties.stacksTo(16));
        this.tier = tier;
    }

    public CpuTier getTier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.cpu.cores", tier.cores()).withStyle(ChatFormatting.GRAY));
        int perTick = tier.cores() * safeItemsPerCore();
        tooltip.add(Component.translatable("tooltip.datacenter.cpu.throughput", perTick).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.drive.factors",
                String.format("%.1f", tier.heatFactor()), String.format("%.1f", tier.powerFactor()))
                .withStyle(ChatFormatting.DARK_AQUA));
    }

    private static int safeItemsPerCore() {
        try {
            return Config.ITEMS_PER_CORE.get();
        } catch (IllegalStateException e) {
            return 16;
        }
    }
}
