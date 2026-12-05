package com.gitgaming.datacenter.crypto;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * A wallet's contents: the player it is bound to (nobody until first used) and its DataCoin balance in thousandths
 * of a coin. Anyone may pay into a wallet; only its owner (or an operator) takes coins out.
 */
public record Wallet(Optional<UUID> owner, String ownerName, long balance) {
    /** Thousandths of a coin in one DataCoin. */
    public static final long COIN = 1000;
    public static final Wallet EMPTY = new Wallet(Optional.empty(), "", 0);

    public static final Codec<Wallet> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.optionalFieldOf("owner").forGetter(Wallet::owner),
            Codec.STRING.optionalFieldOf("owner_name", "").forGetter(Wallet::ownerName),
            Codec.LONG.optionalFieldOf("balance", 0L).forGetter(Wallet::balance)
    ).apply(i, Wallet::new));
    public static final StreamCodec<ByteBuf, Wallet> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public boolean bound() {
        return owner.isPresent();
    }

    public boolean ownedBy(Player player) {
        return owner.isEmpty() || owner.get().equals(player.getUUID()) || player.hasPermissions(2);
    }

    public Wallet withBalance(long b) {
        return new Wallet(owner, ownerName, b);
    }

    public Wallet boundTo(Player player) {
        return new Wallet(Optional.of(player.getUUID()), player.getGameProfile().getName(), balance);
    }

    /** Thousandths of a coin as "12.345". */
    public static String fmt(long millis) {
        return String.format(Locale.ROOT, "%.3f", millis / (double) COIN);
    }
}
