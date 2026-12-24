package com.gitgaming.datacenter.billing;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Where a customer contract stands, kept on the contract item while a Billing Console runs it.
 *
 * @param seconds   seconds into the current billing cycle
 * @param up        of those, seconds the service was up
 * @param breaches  cycles that ended below the SLA
 * @param billed    currency items paid into the network so far
 * @param owed      currency items invoiced but not stored yet (the network was full or offline)
 * @param last      uptime of the last cycle in tenths of a percent, -1 before the first one
 * @param cancelled the customer left after too many breaches
 * @param spike     seconds left of a load spike (BURST contracts)
 * @param held      on hold: the company's stage is too low for this contract (stageGating)
 */
public record ContractState(int seconds, int up, int breaches, long billed, int owed, int last, boolean cancelled, int spike, boolean held) {
    public static final ContractState NEW = new ContractState(0, 0, 0, 0, 0, -1, false, 0, false);

    /** Still a customer and not on hold: it reserves cores or storage, counts uptime and pays. */
    public boolean running() {
        return !cancelled && !held;
    }

    public ContractState withHeld(boolean held) {
        return new ContractState(seconds, up, breaches, billed, owed, last, cancelled, spike, held);
    }

    public static final Codec<ContractState> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("seconds", 0).forGetter(ContractState::seconds),
            Codec.INT.optionalFieldOf("up", 0).forGetter(ContractState::up),
            Codec.INT.optionalFieldOf("breaches", 0).forGetter(ContractState::breaches),
            Codec.LONG.optionalFieldOf("billed", 0L).forGetter(ContractState::billed),
            Codec.INT.optionalFieldOf("owed", 0).forGetter(ContractState::owed),
            Codec.INT.optionalFieldOf("last", -1).forGetter(ContractState::last),
            Codec.BOOL.optionalFieldOf("cancelled", false).forGetter(ContractState::cancelled),
            Codec.INT.optionalFieldOf("spike", 0).forGetter(ContractState::spike),
            Codec.BOOL.optionalFieldOf("held", false).forGetter(ContractState::held)
    ).apply(i, ContractState::new));

    public static final StreamCodec<ByteBuf, ContractState> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    /** Uptime so far in this cycle, in percent (100 before the first second). */
    public double uptime() {
        return seconds == 0 ? 100.0 : 100.0 * up / seconds;
    }
}
