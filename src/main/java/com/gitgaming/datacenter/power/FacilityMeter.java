package com.gitgaming.datacenter.power;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Facility (non-IT) power of a datacenter, for the PUE metric: cooling devices (chillers, immersion tanks, cooling
 * towers) report the FE/t they draw each tick; a network controller adds up what was drawn near it.
 * PUE = (IT power + facility power) / IT power. In memory only: rebuilt within a second after a restart.
 */
public final class FacilityMeter {
    private record Reading(long usage, long tick) {}

    private static final Map<ResourceKey<Level>, Map<BlockPos, Reading>> READINGS = new HashMap<>();

    private FacilityMeter() {}

    public static synchronized void report(Level level, BlockPos pos, long usage) {
        READINGS.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(pos.immutable(), new Reading(usage, level.getGameTime()));
    }

    /** FE/t drawn by facility devices within {@code radius} blocks of {@code center} during the last 2 seconds. */
    public static synchronized long near(Level level, BlockPos center, int radius) {
        Map<BlockPos, Reading> map = READINGS.get(level.dimension());
        if (map == null) return 0;
        long now = level.getGameTime(), sum = 0;
        long r2 = (long) radius * radius;
        for (Iterator<Map.Entry<BlockPos, Reading>> it = map.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Reading> e = it.next();
            if (now - e.getValue().tick() > 40 || e.getValue().tick() > now) {
                it.remove();
                continue;
            }
            if (e.getKey().distSqr(center) <= r2) sum += e.getValue().usage();
        }
        return sum;
    }
}
