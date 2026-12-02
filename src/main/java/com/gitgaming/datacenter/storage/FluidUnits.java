package com.gitgaming.datacenter.storage;

import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * Fluids live in the network as a hidden item, the fluid drop: one drop per mB, the fluid in a data component.
 * Storage weighs them by the bucket: 1000 mB (or less) of one fluid in one place uses 1 unit of capacity, like one
 * item; CPU budgets and drive bandwidth count the same units.
 */
public final class FluidUnits {
    public static final int MB = 1000;

    private FluidUnits() {
    }

    public static boolean isFluid(ItemStack template) {
        return template.is(ModItems.FLUID_DROP.get());
    }

    /** The template stored for a fluid (count 1). */
    public static ItemStack template(FluidStack fluid) {
        ItemStack s = new ItemStack(ModItems.FLUID_DROP.get());
        s.set(ModComponents.FLUID.get(), SimpleFluidContent.copyOf(fluid.copyWithAmount(1)));
        return s;
    }

    /** The fluid a template stands for, with an amount in mB. */
    public static FluidStack fluid(ItemStack template, int amount) {
        SimpleFluidContent c = template.get(ModComponents.FLUID.get());
        return c == null || c.isEmpty() ? FluidStack.EMPTY : c.copy().copyWithAmount(amount);
    }

    /** Capacity units used by {@code count} of a template (items 1:1, fluids by the bucket, rounded up). */
    public static long units(ItemStack template, long count) {
        return isFluid(template) ? ceil(count) : count;
    }

    public static long ceil(long mb) {
        return (mb + MB - 1) / MB;
    }

    /** How much of {@code amount} fits on top of {@code have} with {@code freeUnits} of capacity left. */
    public static long maxInsert(ItemStack template, long have, long freeUnits, long amount) {
        if (!isFluid(template)) return Math.max(0, Math.min(amount, freeUnits));
        long room = (ceil(have) + Math.max(0, freeUnits)) * MB - have;
        return Math.max(0, Math.min(amount, room));
    }

    /** Units a budget of {@code units} allows to move of a template. */
    public static long allowance(ItemStack template, long units) {
        return isFluid(template) ? units * MB : units;
    }
}
