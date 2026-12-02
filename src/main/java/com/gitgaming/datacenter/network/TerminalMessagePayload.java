package com.gitgaming.datacenter.network;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.menu.TerminalMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server to client: a status line for the terminal (craft request results, errors). */
public record TerminalMessagePayload(int containerId, Component message) implements CustomPacketPayload {
    public static final Type<TerminalMessagePayload> TYPE = new Type<>(Datacenter.id("terminal_message"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalMessagePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TerminalMessagePayload::containerId,
            ComponentSerialization.STREAM_CODEC, TerminalMessagePayload::message,
            TerminalMessagePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TerminalMessagePayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof TerminalMenu menu && menu.containerId == p.containerId) {
                menu.setClientMessage(p.message, ctx.player().level().getGameTime());
            } else if (ctx.player().containerMenu instanceof com.gitgaming.datacenter.san.SanMenu san && san.containerId == p.containerId) {
                san.setClientMessage(p.message, ctx.player().level().getGameTime());
            }
        });
    }
}
