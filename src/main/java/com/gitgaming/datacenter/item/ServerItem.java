package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.storage.Chassis;
import com.gitgaming.datacenter.storage.ServerParts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A bare-metal server chassis (1U, 2U or 4U): goes into a rack slot. Needs a motherboard, CPUs, RAM and a boot
 * drive with an installed operating system before it does anything.
 */
public class ServerItem extends Item {
    private final Chassis chassis;

    public ServerItem(Chassis chassis, Properties properties) {
        super(properties.stacksTo(1).component(ModComponents.SERVER_PARTS.get(), ServerParts.EMPTY));
        this.chassis = chassis;
    }

    public Chassis chassis() {
        return chassis;
    }

    public static Chassis chassis(ItemStack stack) {
        return stack.getItem() instanceof ServerItem s ? s.chassis : Chassis.U2;
    }

    public static ServerParts parts(ItemStack stack) {
        return stack.getOrDefault(ModComponents.SERVER_PARTS.get(), ServerParts.EMPTY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ServerParts p = parts(stack);
        tooltip.add(Component.translatable("tooltip.datacenter.server.chassis", chassis.label, chassis.bays, chassis.pcie)
                .withStyle(ChatFormatting.DARK_AQUA));
        if (p.get(ServerParts.BOARD).getItem() instanceof MotherboardItem board) {
            tooltip.add(Component.translatable("tooltip.datacenter.motherboard", board.sockets(), board.dimms())
                    .withStyle(ChatFormatting.GRAY));
        }
        var os = p.get(ServerParts.BOOT).get(ModComponents.INSTALLED_OS.get());
        if (os != null) {
            tooltip.add(Component.translatable("tooltip.datacenter.drive.os",
                    Component.translatable("gui.datacenter.os." + os.id())).withStyle(ChatFormatting.AQUA));
        }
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
            } else if (s.getItem() instanceof DriveItem && i >= ServerParts.DRIVE0 && i < ServerParts.DRIVE0 + ServerParts.DRIVES) {
                drives++;
            } else if (s.getItem() instanceof GpuItem g) {
                gpu = g.getTier().crafts;
            }
        }
        tooltip.add(Component.translatable("tooltip.datacenter.server.cpu", cpus, cores).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(anyRam && ecc ? "tooltip.datacenter.server.ram_ecc" : "tooltip.datacenter.server.ram", ram)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.server.drives", drives, chassis.bays).withStyle(ChatFormatting.GRAY));
        if (gpu > 0) tooltip.add(Component.translatable("tooltip.datacenter.server.gpu", gpu).withStyle(ChatFormatting.GRAY));
        if (p.overclock()) tooltip.add(Component.translatable("tooltip.datacenter.server.overclock").withStyle(ChatFormatting.GOLD));
        if (cpus == 0 || !anyRam || os == null) {
            tooltip.add(Component.translatable("tooltip.datacenter.server.no_boot").withStyle(ChatFormatting.RED));
        }
    }
}
