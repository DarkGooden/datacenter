package com.gitgaming.datacenter.san;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/** Snapshot of a network's SAN shown by the SAN console: volumes, storage devices and hosts. */
public record SanState(List<Lun> luns, List<Device> devices, List<Host> hosts, boolean mappingRequired, Access access) {
    public static final int DEV_SERVER = 0, DEV_ARRAY = 1, DEV_TAPE = 2;
    public static final int HOST_TERMINAL = 0, HOST_IMPORT = 1, HOST_EXPORT = 2, HOST_CRAFTING = 3, HOST_CLOUD = 4, HOST_PORT = 5, HOST_EMITTER = 6;

    public record Lun(String name, long used, long capacity, int devices, int hosts) {
        public static final StreamCodec<ByteBuf, Lun> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Lun::name, ByteBufCodecs.VAR_LONG, Lun::used, ByteBufCodecs.VAR_LONG, Lun::capacity,
                ByteBufCodecs.VAR_INT, Lun::devices, ByteBufCodecs.VAR_INT, Lun::hosts, Lun::new);
    }

    /** A storage device. slot is the rack server slot (DEV_SERVER) or -1; detail is e.g. the RAID level or chassis. */
    public record Device(int kind, BlockPos pos, int slot, int lun, long used, long capacity, String detail) {
        public static final StreamCodec<ByteBuf, Device> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public Device decode(ByteBuf buf) {
                return new Device(ByteBufCodecs.VAR_INT.decode(buf), BlockPos.STREAM_CODEC.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                        ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_LONG.decode(buf), ByteBufCodecs.VAR_LONG.decode(buf),
                        ByteBufCodecs.STRING_UTF8.decode(buf));
            }

            @Override
            public void encode(ByteBuf buf, Device d) {
                ByteBufCodecs.VAR_INT.encode(buf, d.kind);
                BlockPos.STREAM_CODEC.encode(buf, d.pos);
                ByteBufCodecs.VAR_INT.encode(buf, d.slot);
                ByteBufCodecs.VAR_INT.encode(buf, d.lun);
                ByteBufCodecs.VAR_LONG.encode(buf, d.used);
                ByteBufCodecs.VAR_LONG.encode(buf, d.capacity);
                ByteBufCodecs.STRING_UTF8.encode(buf, d.detail);
            }
        };
    }

    /**
     * Who may use the network. owner is empty while nobody owns it; manage tells the viewing player whether they may
     * change the members (or claim the network).
     */
    public record Access(String owner, List<String> members, boolean manage) {
        public static final Access NONE = new Access("", List.of(), false);
        public static final StreamCodec<ByteBuf, Access> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(16), Access::owner, ByteBufCodecs.stringUtf8(16).apply(ByteBufCodecs.list(64)), Access::members,
                ByteBufCodecs.BOOL, Access::manage, Access::new);
    }

    public SanState withAccess(Access a) {
        return new SanState(luns, devices, hosts, mappingRequired, a);
    }

    public record Host(int kind, BlockPos pos, int mask) {
        public static final StreamCodec<ByteBuf, Host> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Host::kind, BlockPos.STREAM_CODEC, Host::pos, ByteBufCodecs.VAR_INT, Host::mask, Host::new);
    }

    public static final StreamCodec<ByteBuf, SanState> STREAM_CODEC = StreamCodec.composite(
            Lun.STREAM_CODEC.apply(ByteBufCodecs.list()), SanState::luns,
            Device.STREAM_CODEC.apply(ByteBufCodecs.list()), SanState::devices,
            Host.STREAM_CODEC.apply(ByteBufCodecs.list()), SanState::hosts,
            ByteBufCodecs.BOOL, SanState::mappingRequired,
            Access.STREAM_CODEC, SanState::access,
            SanState::new);

    public static final SanState EMPTY = new SanState(List.of(), List.of(), List.of(), true, Access.NONE);

    /** Display colour of a LUN (index -1 = unassigned). */
    public static int color(int lun) {
        return switch (lun) {
            case 0 -> 0xFF2FD4FF;
            case 1 -> 0xFF3FD46A;
            case 2 -> 0xFFE0C23F;
            case 3 -> 0xFFFF8A2F;
            case 4 -> 0xFFC86BFF;
            case 5 -> 0xFFFF5C8A;
            case 6 -> 0xFF7FA8FF;
            case 7 -> 0xFFB0B8C0;
            default -> 0xFF4A5562;
        };
    }
}
