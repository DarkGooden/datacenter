package com.gitgaming.datacenter.storage;

import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * Something on the network that stores items: server racks and storage arrays (hot storage) and tape libraries
 * (archive). Every storage device belongs to a SAN volume (LUN 0-7, or -1 when unassigned); hosts only reach the
 * volumes in their LUN mask.
 */
public interface StorageProvider {
    int LUNS = 8;
    /** Mask that sees every device, assigned or not (SAN mapping disabled in the config). */
    int ALL = -1;

    static boolean visible(int lun, int mask) {
        return mask == ALL || (lun >= 0 && lun < LUNS && (mask & (1 << lun)) != 0);
    }

    /**
     * @param existingOnly first pass: only media that already hold this item; second pass: only the others
     * @param cached       the item type is in the network RAM cache (cheaper, cooler)
     * @param mask         LUNs the calling host may use
     */
    long insert(ItemStack template, long amount, boolean simulate, boolean existingOnly, boolean cached, int mask);

    long extract(ItemStack template, long amount, boolean simulate, boolean cached, int mask);

    long count(ItemStack template, int mask);

    void collect(Map<ItemKey, Long> out, int mask);

    /** @return {used, capacity, types, maxTypes} of everything (any LUN) */
    long[] capacityInfo();
}
