package com.gitgaming.datacenter.network;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.menu.TerminalMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server: a click on the terminal's virtual item grid (amount is used by craft requests). */
public record TerminalActionPayload(int containerId, int action, ItemStack template, int amount) implements CustomPacketPayload {
    public static final Type<TerminalActionPayload> TYPE = new Type<>(Datacenter.id("terminal_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TerminalActionPayload::containerId,
            ByteBufCodecs.VAR_INT, TerminalActionPayload::action,
            ItemStack.OPTIONAL_STREAM_CODEC, TerminalActionPayload::template,
            ByteBufCodecs.VAR_INT, TerminalActionPayload::amount,
            TerminalActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TerminalActionPayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp
                    && sp.containerMenu instanceof TerminalMenu menu
                    && menu.containerId == p.containerId
                    && menu.stillValid(sp)) {
                menu.handleAction(sp, p.action, p.template, p.amount);
            }
        });
    }
}
