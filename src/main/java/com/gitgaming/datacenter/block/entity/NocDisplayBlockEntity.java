package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.NetworkStats;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * NOC (network operations centre) wall display. Once a second it samples its network's stats and keeps a short
 * history of CPU load and the hottest rack temperature, which the renderer draws as live graphs.
 */
public class NocDisplayBlockEntity extends BlockEntity {
    public static final int HISTORY = 40;
    private static final int LINK_TIMEOUT = 5;

    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;

    // synced to the client
    private NetworkStats stats = NetworkStats.OFFLINE;
    private final byte[] cpuHistory = new byte[HISTORY];
    private final byte[] tempHistory = new byte[HISTORY];

    public NocDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NOC_DISPLAY.get(), pos, state);
    }

    public void link(BlockPos controller, long now) {
        this.controllerPos = controller;
        this.lastLinkTick = now;
    }

    @Nullable
    private ControllerBlockEntity controller() {
        if (level == null || controllerPos == null || level.getGameTime() - lastLinkTick > LINK_TIMEOUT) return null;
        return level.getBlockEntity(controllerPos) instanceof ControllerBlockEntity c ? c : null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, NocDisplayBlockEntity display) {
        if (level.getGameTime() % 20 != 0) return;
        ControllerBlockEntity c = display.controller();
        display.stats = c == null ? NetworkStats.OFFLINE : c.stats();
        System.arraycopy(display.cpuHistory, 1, display.cpuHistory, 0, HISTORY - 1);
        System.arraycopy(display.tempHistory, 1, display.tempHistory, 0, HISTORY - 1);
        display.cpuHistory[HISTORY - 1] = (byte) Math.min(100, display.stats.cpuLoad());
        display.tempHistory[HISTORY - 1] = (byte) Math.min(127, display.stats.maxTemp());
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
    }

    public NetworkStats getStats() {
        return stats;
    }

    public byte[] getCpuHistory() {
        return cpuHistory;
    }

    public byte[] getTempHistory() {
        return tempHistory;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        stats.write(buf);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        buf.release();
        tag.putByteArray("stats", bytes);
        tag.putByteArray("cpu", cpuHistory);
        tag.putByteArray("temp", tempHistory);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("stats")) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(tag.getByteArray("stats")));
            try {
                stats = NetworkStats.read(buf);
            } catch (RuntimeException e) {
                stats = NetworkStats.OFFLINE;
            } finally {
                buf.release();
            }
        }
        copy(tag.getByteArray("cpu"), cpuHistory);
        copy(tag.getByteArray("temp"), tempHistory);
    }

    private static void copy(byte[] from, byte[] to) {
        if (from.length == to.length) System.arraycopy(from, 0, to, 0, to.length);
    }
}
