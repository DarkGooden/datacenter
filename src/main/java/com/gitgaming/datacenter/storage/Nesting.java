package com.gitgaming.datacenter.storage;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.item.ServerItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Storage inside storage. A network never stores an item that itself carries stored items: a drive or tape with
 * data, a server with such a drive in a bay, a storage array or tape library broken with its contents, or a
 * shulker box / bundle holding any of those. Otherwise one drive could hold unlimited data.
 */
public final class Nesting {
    private static final int MAX_DEPTH = 4;

    private Nesting() {}

    public static boolean holdsStorage(ItemStack stack) {
        return holds(stack, 0);
    }

    private static boolean holds(ItemStack stack, int depth) {
        if (stack.isEmpty()) return false;
        if (depth > MAX_DEPTH) return true; // too deep to check: refuse
        if (stack.getItem() instanceof DriveItem && DriveItem.contents(stack).types() > 0) return true;
        if (stack.getItem() instanceof ServerItem) {
            for (ItemStack part : ServerItem.parts(stack).parts()) if (holds(part, depth + 1)) return true;
        }
        if (stack.has(DataComponents.BLOCK_ENTITY_DATA)
                && Datacenter.MODID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) {
            return true;
        }
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (ItemStack s : container.nonEmptyItems()) if (holds(s, depth + 1)) return true;
        }
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStack s : bundle.items()) if (holds(s, depth + 1)) return true;
        }
        return false;
    }
}
