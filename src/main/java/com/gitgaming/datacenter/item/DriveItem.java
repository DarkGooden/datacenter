package com.gitgaming.datacenter.item;

import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.storage.DriveContents;
import com.gitgaming.datacenter.storage.DriveTier;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A storage drive. Its contents live in the {@link ModComponents#DRIVE_CONTENTS} component. */
public class DriveItem extends Item {
    private final DriveTier tier;

    public DriveItem(DriveTier tier, Properties properties) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public DriveTier getTier() {
        return tier;
    }

    public static DriveContents contents(ItemStack drive) {
        return drive.getOrDefault(ModComponents.DRIVE_CONTENTS.get(), DriveContents.EMPTY);
    }

    private static int indexOf(DriveContents contents, ItemStack template) {
        List<StoredStack> entries = contents.entries();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).matches(template)) return i;
        }
        return -1;
    }

    public static boolean contains(ItemStack drive, ItemStack template) {
        return indexOf(contents(drive), template) >= 0;
    }

    public static long count(ItemStack drive, ItemStack template) {
        DriveContents c = contents(drive);
        int idx = indexOf(c, template);
        return idx < 0 ? 0 : c.entries().get(idx).count();
    }

    /** @return how many items were (or would be) inserted. */
    public static long insert(ItemStack drive, ItemStack template, long amount, boolean simulate) {
        if (!(drive.getItem() instanceof DriveItem item) || amount <= 0) return 0;
        DriveContents c = contents(drive);
        long free = item.tier.capacity() - c.totalItems();
        int idx = indexOf(c, template);
        if (idx < 0 && c.types() >= item.tier.maxTypes()) return 0;
        long n = com.gitgaming.datacenter.storage.FluidUnits.maxInsert(template, idx < 0 ? 0 : c.entries().get(idx).count(), free, amount);
        if (n <= 0) return 0;
        if (!simulate) {
            List<StoredStack> list = new ArrayList<>(c.entries());
            if (idx >= 0) {
                StoredStack e = list.get(idx);
                list.set(idx, new StoredStack(e.template(), e.count() + n));
            } else {
                list.add(new StoredStack(template.copyWithCount(1), n));
            }
            drive.set(ModComponents.DRIVE_CONTENTS.get(), new DriveContents(list));
            // used outside a storage array: it no longer belongs to one
            drive.remove(ModComponents.ARRAY_MEMBER.get());
        }
        return n;
    }

    /** @return how many items were (or would be) extracted. */
    public static long extract(ItemStack drive, ItemStack template, long amount, boolean simulate) {
        if (amount <= 0) return 0;
        DriveContents c = contents(drive);
        int idx = indexOf(c, template);
        if (idx < 0) return 0;
        StoredStack e = c.entries().get(idx);
        long n = Math.min(e.count(), amount);
        if (!simulate) {
            List<StoredStack> list = new ArrayList<>(c.entries());
            if (n >= e.count()) list.remove(idx);
            else list.set(idx, new StoredStack(e.template(), e.count() - n));
            drive.set(ModComponents.DRIVE_CONTENTS.get(), new DriveContents(list));
        }
        return n;
    }

    /** HARDCORE: destroys 25-100% of one random stored item type. */
    public static boolean corrupt(ItemStack drive, RandomSource random) {
        DriveContents c = contents(drive);
        if (c.entries().isEmpty()) return false;
        List<StoredStack> list = new ArrayList<>(c.entries());
        int idx = random.nextInt(list.size());
        StoredStack e = list.get(idx);
        long lose = Math.max(1, (long) (e.count() * (0.25 + random.nextDouble() * 0.75)));
        if (lose >= e.count()) list.remove(idx);
        else list.set(idx, new StoredStack(e.template(), e.count() - lose));
        drive.set(ModComponents.DRIVE_CONTENTS.get(), new DriveContents(list));
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        DriveContents c = contents(stack);
        com.gitgaming.datacenter.storage.OsRole os = stack.get(ModComponents.INSTALLED_OS.get());
        if (os != null) {
            tooltip.add(Component.translatable("tooltip.datacenter.drive.os",
                    Component.translatable("gui.datacenter.os." + os.id())).withStyle(ChatFormatting.AQUA));
        }
        com.gitgaming.datacenter.storage.ArrayMember m = stack.get(ModComponents.ARRAY_MEMBER.get());
        if (m != null) {
            tooltip.add(Component.translatable("tooltip.datacenter.drive.member",
                    com.gitgaming.datacenter.storage.RaidLevel.byId(m.level()).label(), m.role() + 1)
                    .withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable("tooltip.datacenter.drive.usage",
                fmt(c.totalItems()), fmt(tier.capacity())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.drive.types",
                c.types(), tier.maxTypes()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.datacenter.drive.factors",
                String.format(Locale.ROOT, "%.1f", tier.heatFactor()),
                String.format(Locale.ROOT, "%.1f", tier.powerFactor())).withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return contents(stack).totalItems() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * fraction(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float f = fraction(stack);
        return Mth.hsvToRgb(Math.max(0.0f, (1.0f - f)) / 3.0f, 1.0f, 1.0f);
    }

    private float fraction(ItemStack stack) {
        return Mth.clamp((float) contents(stack).totalItems() / tier.capacity(), 0.0f, 1.0f);
    }

    public static String fmt(long n) {
        if (n < 1_000) return Long.toString(n);
        if (n < 10_000) return String.format(Locale.ROOT, "%.1fK", n / 1_000.0);
        if (n < 1_000_000) return (n / 1_000) + "K";
        if (n < 10_000_000) return String.format(Locale.ROOT, "%.1fM", n / 1_000_000.0);
        if (n < 1_000_000_000) return (n / 1_000_000) + "M";
        return String.format(Locale.ROOT, "%.1fG", n / 1_000_000_000.0);
    }
}
