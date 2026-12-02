package com.gitgaming.datacenter.network;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.san.SanMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client to server: a SAN console action. SET_LUN (pos, slot, value = LUN or -1), TOGGLE_HOST (pos, slot = host
 * kind, value = LUN bit), RENAME (value = LUN, text = new name), ADD_MEMBER / REMOVE_MEMBER (text = player name),
 * CLAIM (become the owner of a network nobody owns).
 */
public record SanActionPayload(int containerId, int action, BlockPos pos, int slot, int value, String text)
        implements CustomPacketPayload {
    public static final int SET_LUN = 0, TOGGLE_HOST = 1, RENAME = 2, ADD_MEMBER = 3, REMOVE_MEMBER = 4, CLAIM = 5;
    public static final Type<SanActionPayload> TYPE = new Type<>(Datacenter.id("san_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SanActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SanActionPayload::containerId,
            ByteBufCodecs.VAR_INT, SanActionPayload::action,
            BlockPos.STREAM_CODEC, SanActionPayload::pos,
            ByteBufCodecs.VAR_INT, SanActionPayload::slot,
            ByteBufCodecs.VAR_INT, SanActionPayload::value,
            ByteBufCodecs.stringUtf8(32), SanActionPayload::text,
            SanActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SanActionPayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof SanMenu menu
                    && menu.containerId == p.containerId) {
                menu.handleAction(sp, p);
            }
        });
    }
}
