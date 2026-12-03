package com.gitgaming.datacenter.network;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.menu.TerminalMenu;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client: the items and stats of the network a terminal is showing. The first packet is {@code full};
 * later ones only carry the entries whose count changed (count 0 = the item is gone).
 */
public record TerminalContentsPayload(int containerId, List<StoredStack> entries, NetworkStats stats, boolean busy, boolean full,
                                      List<com.gitgaming.datacenter.crafting.JobView> jobs, List<net.minecraft.world.item.ItemStack> patterns)
        implements CustomPacketPayload {
    public static final Type<TerminalContentsPayload> TYPE = new Type<>(Datacenter.id("terminal_contents"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalContentsPayload> STREAM_CODEC =
            StreamCodec.of(TerminalContentsPayload::write, TerminalContentsPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, TerminalContentsPayload p) {
        buf.writeVarInt(p.containerId);
        buf.writeVarInt(p.entries.size());
        for (StoredStack e : p.entries) StoredStack.STREAM_CODEC.encode(buf, e);
        p.stats.write(buf);
        buf.writeBoolean(p.busy);
        buf.writeBoolean(p.full);
        buf.writeVarInt(p.jobs.size());
        for (var j : p.jobs) com.gitgaming.datacenter.crafting.JobView.STREAM_CODEC.encode(buf, j);
        net.minecraft.world.item.ItemStack.LIST_STREAM_CODEC.encode(buf, p.patterns);
    }

    private static TerminalContentsPayload read(RegistryFriendlyByteBuf buf) {
        int id = buf.readVarInt();
        int size = buf.readVarInt();
        List<StoredStack> list = new ArrayList<>(Math.min(size, 4096));
        for (int i = 0; i < size; i++) list.add(StoredStack.STREAM_CODEC.decode(buf));
        NetworkStats stats = NetworkStats.read(buf);
        boolean busy = buf.readBoolean(), full = buf.readBoolean();
        int n = Math.min(buf.readVarInt(), 64);
        List<com.gitgaming.datacenter.crafting.JobView> jobs = new ArrayList<>(n);
        for (int i = 0; i < n; i++) jobs.add(com.gitgaming.datacenter.crafting.JobView.STREAM_CODEC.decode(buf));
        List<net.minecraft.world.item.ItemStack> patterns = net.minecraft.world.item.ItemStack.LIST_STREAM_CODEC.decode(buf);
        return new TerminalContentsPayload(id, list, stats, busy, full, jobs, patterns);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TerminalContentsPayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof TerminalMenu menu && menu.containerId == p.containerId) {
                menu.setClientData(p.entries, p.stats, p.busy, p.full, p.jobs);
                menu.setPatternOutputs(p.patterns);
            }
        });
    }
}
