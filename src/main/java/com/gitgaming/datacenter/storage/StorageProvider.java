package com.gitgaming.datacenter.storage;

import net.minecraft.world.item.ItemStack;

import java.util.Map;

/** Something on the network that stores items: server racks (hot storage) and tape libraries (archive). */
public interface StorageProvider {
    /**
     * @param existingOnly first pass: only media that already hold this item; second pass: only the others
     * @param cached       the item type is in the network RAM cache (cheaper, cooler)
     */
    long insert(ItemStack template, long amount, boolean simulate, boolean existingOnly, boolean cached);

    long extract(ItemStack template, long amount, boolean simulate, boolean cached);

    long count(ItemStack template);

    void collect(Map<ItemKey, Long> out);

    /** @return {used, capacity, types, maxTypes} */
    long[] capacityInfo();
}
