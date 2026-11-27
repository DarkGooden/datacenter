package com.gitgaming.datacenter.network;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.menu.RackMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server: the configure button of a server slot in the rack GUI was pressed. */
public record OpenServerPayload(int containerId, int slot) implements CustomPacketPayload {
    public static final Type<OpenServerPayload> TYPE = new Type<>(Datacenter.id("open_server"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenServerPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenServerPayload::containerId,
            ByteBufCodecs.VAR_INT, OpenServerPayload::slot,
            OpenServerPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenServerPayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof RackMenu menu
                    && menu.containerId == p.containerId) {
                menu.openServer(sp, p.slot);
            }
        });
    }
}
