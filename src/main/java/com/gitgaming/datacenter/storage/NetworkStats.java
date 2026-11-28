package com.gitgaming.datacenter.storage;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Snapshot of a network for terminals and NOC displays.
 *
 * @param cores    effective CPU cores of the booted servers (overclock included)
 * @param cacheHit RAM cache hit rate, 0-100
 * @param cpuLoad  share of the item throughput used recently, 0-100
 * @param jobProgress progress of the running autocrafting job, 0-100
 * @param maxTemp  hottest rack, °C
 * @param facility FE/t drawn by the cooling devices of the datacenter (chillers, immersion, towers)
 * @param pue      power usage effectiveness × 100: (IT + facility) / IT; 0 when the IT load is 0
 */
public record NetworkStats(boolean online, long used, long capacity, int types, int maxTypes,
                           int energy, int energyCapacity, long usage, int racks,
                           int servers, int cores, int ramGb, int cacheHit, int cpuLoad,
                           int jobs, int jobProgress, int maxTemp, long facility, int pue) {
    public static final NetworkStats OFFLINE = new NetworkStats(false, 0, 0, 0, 0, 0, 0, 0, 0,
            0, 0, 0, 0, 0, 0, 0, 20, 0, 0);

    public double pueValue() {
        return pue / 100.0;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(online);
        buf.writeVarLong(used);
        buf.writeVarLong(capacity);
        buf.writeVarInt(types);
        buf.writeVarInt(maxTypes);
        buf.writeVarInt(energy);
        buf.writeVarInt(energyCapacity);
        buf.writeVarLong(usage);
        buf.writeVarInt(racks);
        buf.writeVarInt(servers);
        buf.writeVarInt(cores);
        buf.writeVarInt(ramGb);
        buf.writeVarInt(cacheHit);
        buf.writeVarInt(cpuLoad);
        buf.writeVarInt(jobs);
        buf.writeVarInt(jobProgress);
        buf.writeVarInt(maxTemp);
        buf.writeVarLong(facility);
        buf.writeVarInt(pue);
    }

    public static NetworkStats read(FriendlyByteBuf buf) {
        return new NetworkStats(buf.readBoolean(), buf.readVarLong(), buf.readVarLong(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt());
    }
}
