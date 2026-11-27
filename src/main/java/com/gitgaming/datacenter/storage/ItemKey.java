package com.gitgaming.datacenter.storage;

import net.minecraft.world.item.ItemStack;

/** Hash key that treats stacks with the same item and components as equal. */
public final class ItemKey {
    private final ItemStack stack;
    private final int hash;

    public ItemKey(ItemStack stack) {
        this.stack = stack;
        this.hash = ItemStack.hashItemAndComponents(stack);
    }

    public ItemStack stack() {
        return stack;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ItemKey k && ItemStack.isSameItemSameComponents(stack, k.stack);
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
