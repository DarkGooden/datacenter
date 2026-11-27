package com.gitgaming.datacenter.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What is installed in a 2U server while it is outside a rack (stored on the server item):
 * slots 0-1 CPU sockets, 2-5 RAM slots, 6-7 drive bays, 8 PCIe (GPU), plus the overclock switch.
 * Inside a rack the parts live in the rack's block entity instead.
 */
public record ServerParts(List<ItemStack> parts, boolean overclock, boolean raid) {
    public static final int CPU0 = 0, CPUS = 2, RAM0 = 2, RAMS = 4, DRIVE0 = 6, DRIVES = 2, GPU0 = 8, SIZE = 9;
    public static final ServerParts EMPTY = new ServerParts(List.of(), false, false);

    public static final Codec<ServerParts> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("parts").forGetter(ServerParts::parts),
            Codec.BOOL.optionalFieldOf("overclock", false).forGetter(ServerParts::overclock),
            Codec.BOOL.optionalFieldOf("raid", false).forGetter(ServerParts::raid)
    ).apply(i, ServerParts::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerParts> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), ServerParts::parts,
            ByteBufCodecs.BOOL, ServerParts::overclock,
            ByteBufCodecs.BOOL, ServerParts::raid,
            ServerParts::new);

    public ServerParts {
        List<ItemStack> fixed = new ArrayList<>(SIZE);
        for (int i = 0; i < SIZE; i++) fixed.add(i < parts.size() ? parts.get(i).copy() : ItemStack.EMPTY);
        parts = Collections.unmodifiableList(fixed);
    }

    public ItemStack get(int slot) {
        return parts.get(slot);
    }

    public boolean isEmpty() {
        for (ItemStack s : parts) if (!s.isEmpty()) return false;
        return !overclock && !raid;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ServerParts other && overclock == other.overclock && raid == other.raid
                && ItemStack.listMatches(parts, other.parts);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * ItemStack.hashStackList(parts) + Boolean.hashCode(overclock)) + Boolean.hashCode(raid);
    }
}
