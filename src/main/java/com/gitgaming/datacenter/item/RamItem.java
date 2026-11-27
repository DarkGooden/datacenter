package com.gitgaming.datacenter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A memory module. RAM feeds the network cache, the number of terminals served at full speed and the size of
 * autocrafting jobs. ECC modules protect a server's drives from corruption in HARDCORE.
 */
public class RamItem extends Item {
    private final int gigabytes;
    private final boolean ecc;

    public RamItem(int gigabytes, boolean ecc, Properties properties) {
        super(properties.stacksTo(16));
        this.gigabytes = gigabytes;
        this.ecc = ecc;
    }

    public int getGigabytes() {
        return gigabytes;
    }

    public boolean isEcc() {
        return ecc;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.ram.size", gigabytes).withStyle(ChatFormatting.GRAY));
        if (ecc) tooltip.add(Component.translatable("tooltip.datacenter.ram.ecc").withStyle(ChatFormatting.GREEN));
    }
}
