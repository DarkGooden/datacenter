package com.gitgaming.datacenter.heat;

import com.gitgaming.datacenter.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The air temperature around a rack or storage array: {@code ambientDimensions} sets it per dimension (cold on the
 * Moon and in orbit, hot in the Nether), else 20 °C, moved by the biome with {@code biomeAmbient}. Racks and arrays
 * never cool below it, and passive and fan cooling grow with the gap to it, so a cold place cools for free.
 */
public final class Ambient {
    /** The temperature of a dimension that {@code ambientDimensions} does not list (and of the overworld). */
    public static final double DEFAULT = 20.0;

    private static List<? extends String> parsedFrom;
    private static Map<ResourceLocation, Double> byDimension = Map.of();

    private Ambient() {
    }

    public static double at(Level level, BlockPos pos) {
        Double d = dimensions().get(level.dimension().location());
        if (d != null) return d;
        if (!Config.BIOME_AMBIENT.get()) return DEFAULT;
        // biome base temperature: plains 0.8, desert/nether 2.0, snowy plains 0.0 -> about 20, 32 and 12 °C
        float t = level.getBiome(pos).value().getBaseTemperature();
        return DEFAULT + Math.max(-2.0, Math.min(2.0, t - 0.8)) * 10.0;
    }

    /** ambientDimensions parsed: dimension id -> °C (bad entries skipped). */
    public static Map<ResourceLocation, Double> dimensions() {
        List<? extends String> list;
        try {
            list = Config.AMBIENT_DIMENSIONS.get();
        } catch (IllegalStateException e) { // config not loaded yet
            return Map.of();
        }
        if (list == parsedFrom) return byDimension;
        Map<ResourceLocation, Double> map = new HashMap<>();
        for (String s : list) {
            int i = s.indexOf('=');
            if (i <= 0) continue;
            ResourceLocation id = ResourceLocation.tryParse(s.substring(0, i).trim());
            try {
                if (id != null) map.put(id, Double.parseDouble(s.substring(i + 1).trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        parsedFrom = list;
        byDimension = map;
        return map;
    }
}
