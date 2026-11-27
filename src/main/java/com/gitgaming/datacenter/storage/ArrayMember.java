package com.gitgaming.datacenter.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/** Written on a drive that belongs to a storage array: which array, which member (role) and the RAID level. */
public record ArrayMember(UUID array, int role, int level) {
    public static final Codec<ArrayMember> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("array").forGetter(ArrayMember::array),
            Codec.INT.fieldOf("role").forGetter(ArrayMember::role),
            Codec.INT.fieldOf("level").forGetter(ArrayMember::level)
    ).apply(i, ArrayMember::new));

    public static final StreamCodec<ByteBuf, ArrayMember> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ArrayMember::array,
            ByteBufCodecs.VAR_INT, ArrayMember::role,
            ByteBufCodecs.VAR_INT, ArrayMember::level,
            ArrayMember::new);
}
