package com.gitgaming.datacenter.network;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.san.SanMenu;
import com.gitgaming.datacenter.san.SanState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server to client: the SAN state for an open SAN console. */
public record SanStatePayload(int containerId, SanState state) implements CustomPacketPayload {
    public static final Type<SanStatePayload> TYPE = new Type<>(Datacenter.id("san_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SanStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SanStatePayload::containerId,
            SanState.STREAM_CODEC, SanStatePayload::state,
            SanStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SanStatePayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof SanMenu menu && menu.containerId == p.containerId) menu.setClientState(p.state);
        });
    }
}
