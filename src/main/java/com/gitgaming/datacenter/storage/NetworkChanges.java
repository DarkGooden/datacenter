package com.gitgaming.datacenter.storage;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Counts changes to network blocks (placed, removed, or a machine next to a Machine Interface). Controllers scan
 * their network again when the count moves, instead of every second; a slow periodic scan covers what no block
 * reports, such as chunks loading.
 */
public final class NetworkChanges {
    private static volatile long generation;

    private NetworkChanges() {
    }

    public static long generation() {
        return generation;
    }

    public static void changed(Level level) {
        if (!level.isClientSide) generation++;
    }

    /** For onPlace/onRemove: only a different block counts, not a state change such as a cable connecting. */
    public static void changed(Level level, BlockState before, BlockState after) {
        if (!before.is(after.getBlock())) changed(level);
    }
}
