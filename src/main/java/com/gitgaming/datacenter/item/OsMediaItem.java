package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.storage.OsRole;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Bootable USB install media of an operating system. Not used up: it can install any number of servers. */
public class OsMediaItem extends Item {
    private final OsRole role;

    public OsMediaItem(OsRole role, Properties properties) {
        super(properties.stacksTo(1));
        this.role = role;
    }

    public OsRole role() {
        return role;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.datacenter.os." + role.id()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.os.install").withStyle(ChatFormatting.DARK_AQUA));
    }
}
