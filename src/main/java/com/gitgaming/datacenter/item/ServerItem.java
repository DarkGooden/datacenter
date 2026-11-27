package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.storage.ServerParts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A 2U server chassis: goes into a rack slot and holds 2 CPUs, 4 RAM modules and 2 drives. */
public class ServerItem extends Item {
    public ServerItem(Properties properties) {
        super(properties.stacksTo(1).component(ModComponents.SERVER_PARTS.get(), ServerParts.EMPTY));
    }

    public static ServerParts parts(ItemStack stack) {
        return stack.getOrDefault(ModComponents.SERVER_PARTS.get(), ServerParts.EMPTY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ServerParts p = parts(stack);
        int cpus = 0, cores = 0, ram = 0, drives = 0, gpu = 0;
        boolean ecc = true, anyRam = false;
        for (int i = 0; i < ServerParts.SIZE; i++) {
            ItemStack s = p.get(i);
            if (s.getItem() instanceof CpuItem c) {
                cpus++;
                cores += c.getTier().cores();
            } else if (s.getItem() instanceof RamItem r) {
                anyRam = true;
                ram += r.getGigabytes();
                ecc &= r.isEcc();
            } else if (s.getItem() instanceof DriveItem) {
                drives++;
            } else if (s.getItem() instanceof GpuItem g) {
                gpu = g.getTier().crafts;
            }
        }
        tooltip.add(Component.translatable("tooltip.datacenter.server.cpu", cpus, cores).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(anyRam && ecc ? "tooltip.datacenter.server.ram_ecc" : "tooltip.datacenter.server.ram", ram)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.server.drives", drives, ServerParts.DRIVES).withStyle(ChatFormatting.GRAY));
        if (gpu > 0) tooltip.add(Component.translatable("tooltip.datacenter.server.gpu", gpu).withStyle(ChatFormatting.GRAY));
        if (p.overclock()) tooltip.add(Component.translatable("tooltip.datacenter.server.overclock").withStyle(ChatFormatting.GOLD));
        if (cpus == 0 || !anyRam) {
            tooltip.add(Component.translatable("tooltip.datacenter.server.no_boot").withStyle(ChatFormatting.RED));
        }
    }
}
