package com.gitgaming.datacenter.storage;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * Operating system installed on a server's boot drive. It decides what the server gives to the network:
 * <ul>
 *   <li>COMPUTE: CPU cores, RAM and GPUs for autocrafting and the cache; its data bays are not exported;</li>
 *   <li>STORAGE: serves its data drives; CPUs only process I/O;</li>
 *   <li>HYPERVISOR: both, at {@code hypervisorEfficiency} of the compute resources (virtualisation overhead).</li>
 * </ul>
 * Every booted server's cores count towards the network's I/O budget.
 */
public enum OsRole implements StringRepresentable {
    COMPUTE, STORAGE, HYPERVISOR;

    public static final Codec<OsRole> CODEC = StringRepresentable.fromEnum(OsRole::values);
    public static final StreamCodec<ByteBuf, OsRole> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(i -> values()[i], OsRole::ordinal);

    public boolean computes() {
        return this != STORAGE;
    }

    public boolean servesStorage() {
        return this != COMPUTE;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String getSerializedName() {
        return id();
    }
}
