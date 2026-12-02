package com.gitgaming.datacenter.storage;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/** Immutable contents of a drive, stored as a data component on the drive item. */
public record DriveContents(List<StoredStack> entries) {
    public static final DriveContents EMPTY = new DriveContents(List.of());

    public static final Codec<DriveContents> CODEC =
            StoredStack.CODEC.listOf().xmap(DriveContents::new, DriveContents::entries);

    public static final StreamCodec<RegistryFriendlyByteBuf, DriveContents> STREAM_CODEC =
            StoredStack.STREAM_CODEC.apply(ByteBufCodecs.list()).map(DriveContents::new, DriveContents::entries);

    public DriveContents {
        entries = List.copyOf(entries);
    }

    /** Capacity units used: items one each, fluids by the bucket (see {@link FluidUnits}). */
    public long totalItems() {
        long total = 0;
        for (StoredStack e : entries) total += FluidUnits.units(e.template(), e.count());
        return total;
    }

    public int types() {
        return entries.size();
    }
}
