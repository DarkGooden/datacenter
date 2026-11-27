package com.gitgaming.datacenter.machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

/** What a machine offers to its recipes: the input slots and the (optional) tool slot. */
public record MachineInput(MachineType machine, List<ItemStack> items, ItemStack tool) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    @Override
    public int size() {
        return items.size();
    }
}
