package com.gitgaming.datacenter.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Server motherboard: decides how many CPU sockets and DIMM slots a server has. */
public class MotherboardItem extends Item {
    private final int sockets;
    private final int dimms;

    public MotherboardItem(int sockets, int dimms, Properties properties) {
        super(properties.stacksTo(16));
        this.sockets = sockets;
        this.dimms = dimms;
    }

    public int sockets() {
        return sockets;
    }

    public int dimms() {
        return dimms;
    }

    public static int sockets(ItemStack board) {
        return board.getItem() instanceof MotherboardItem m ? m.sockets : 0;
    }

    public static int dimms(ItemStack board) {
        return board.getItem() instanceof MotherboardItem m ? m.dimms : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.motherboard", sockets, dimms).withStyle(ChatFormatting.GRAY));
    }
}
