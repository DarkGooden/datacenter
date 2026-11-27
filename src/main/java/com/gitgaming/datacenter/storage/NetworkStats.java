package com.gitgaming.datacenter.storage;

import net.minecraft.network.FriendlyByteBuf;

public record NetworkStats(boolean online, long used, long capacity, int types, int maxTypes,
                           int energy, int energyCapacity, long usage, int racks) {
    public static final NetworkStats OFFLINE = new NetworkStats(false, 0, 0, 0, 0, 0, 0, 0, 0);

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
    }

    public static NetworkStats read(FriendlyByteBuf buf) {
        return new NetworkStats(buf.readBoolean(), buf.readVarLong(), buf.readVarLong(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt());
    }
}
