package com.gitgaming.datacenter.crafting;

import com.gitgaming.datacenter.item.ServerItem;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.storage.Nesting;
import net.minecraft.world.item.ItemStack;

/**
 * Which stored stacks autocrafting may use as ingredients. Recipes match by item, so anything that differs from a
 * freshly made item (enchanted, damaged, renamed, filled, a drive with an OS, a server with parts...) is left alone:
 * the player's enchanted bow never ends up inside a dispenser. Chip quality is the one exception, it is part of
 * the production chain, and a fluid drop's fluid is what it is (Processing Patterns take fluids).
 */
public final class CraftStock {
    private CraftStock() {}

    public static boolean plain(ItemStack stack) {
        if (stack.isEmpty() || Nesting.holdsStorage(stack)) return false;
        if (stack.getItem() instanceof ServerItem && !ServerItem.parts(stack).isEmpty()) return false;
        for (var e : stack.getComponentsPatch().entrySet()) {
            if (e.getKey() != ModComponents.CHIP_QUALITY.get() && e.getKey() != ModComponents.FLUID.get()) return false;
        }
        return true;
    }
}
