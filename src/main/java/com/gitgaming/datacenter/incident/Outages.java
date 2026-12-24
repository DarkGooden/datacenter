package com.gitgaming.datacenter.incident;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.company.CompanyData;
import com.gitgaming.datacenter.registry.ModSounds;
import com.gitgaming.datacenter.storage.NetworkNode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Random incidents with a ticket, one network at a time ({@code incidents} config, off by default; the Uptime packs
 * turn it on). Only a network that is online, has an owner and runs customer contracts gets them, and never within
 * {@code incidentCooldown} of the last one or of the contracts starting.
 *
 * <ul>
 *   <li><b>heat_wave</b>: the ambient of every rack and array rises by {@code heatWaveDegrees} for
 *   {@code heatWaveSeconds}. Met if none goes critical.</li>
 *   <li><b>grid_fault</b>: a generator trip; for {@code gridFaultSeconds} the controller takes energy only from battery
 *   banks. Met if the network stays online.</li>
 *   <li><b>psu_fault</b>: a running server's power supply fails and the server goes down until a PSU module is used on
 *   the rack. Met if fixed within {@code incidentDeadline}.</li>
 *   <li><b>fiber_cut</b>: something chewed through one fibre cable, which breaks (it drops as an item). Met if a cable or
 *   another network block is back in its place within {@code incidentDeadline}. A network with a second path barely
 *   notices.</li>
 * </ul>
 *
 * The owner, the members and players nearby get the ticket in chat; met and missed tickets count for the company
 * ({@link CompanyData}).
 */
public final class Outages {
    public static final List<String> KINDS = List.of(Incidents.HEAT_WAVE, Incidents.GRID_FAULT, Incidents.PSU_FAULT, Incidents.FIBER_CUT);

    /** Open tickets of every loaded network, for {@code /sla tickets}. */
    private static final Map<GlobalPos, Ticket> OPEN = new LinkedHashMap<>();

    /** One incident ticket. */
    public static final class Ticket {
        public final String kind;
        public final int id;
        public final long start;
        /** When a heat wave or generator trip ends, or the deadline of a repair. */
        public final long end;
        public final BlockPos pos;
        public final int slot;
        /** Something went wrong meanwhile (a critical rack, the network offline). */
        boolean failed;

        Ticket(String kind, int id, long start, long end, BlockPos pos, int slot) {
            this.kind = kind;
            this.id = id;
            this.start = start;
            this.end = end;
            this.pos = pos;
            this.slot = slot;
        }

        public int secondsLeft(long now) {
            return (int) Math.max(0, (end - now) / 20);
        }
    }

    private final ControllerBlockEntity network;
    @Nullable
    private Ticket ticket;
    private long quietUntil = Long.MIN_VALUE;
    private int nextId = 1;

    public Outages(ControllerBlockEntity network) {
        this.network = network;
    }

    @Nullable
    public Ticket ticket() {
        return ticket;
    }

    /** Degrees a heat wave adds to the ambient of the network's racks and arrays right now. */
    public double ambientBonus() {
        return ticket != null && ticket.kind.equals(Incidents.HEAT_WAVE) ? Config.HEAT_WAVE_DEGREES.get() : 0.0;
    }

    /** A generator trip is on: the controller takes energy only from battery banks. */
    public boolean gridFault() {
        return ticket != null && ticket.kind.equals(Incidents.GRID_FAULT);
    }

    /** Once a second, from the controller's tick. */
    public void second(ServerLevel level, long now) {
        if (ticket != null) {
            OPEN.put(GlobalPos.of(level.dimension(), network.getBlockPos()), ticket);
            follow(level, now);
            return;
        }
        boolean eligible = Config.INCIDENTS.get() && network.isOnline() && network.getAccess().hasOwner()
                && network.runningContracts() > 0;
        if (!eligible) {
            quietUntil = now + Config.INCIDENT_COOLDOWN.get() * 20L;
            return;
        }
        if (now < quietUntil) return;
        if (level.random.nextDouble() >= 1.0 / Math.max(1, Config.INCIDENT_EVERY.get())) return;
        List<String> kinds = new ArrayList<>();
        for (String k : Config.INCIDENT_KINDS.get()) if (KINDS.contains(k)) kinds.add(k);
        Collections.shuffle(kinds, new java.util.Random(level.random.nextLong()));
        for (String k : kinds) if (start(level, now, k)) return;
        quietUntil = now + Config.INCIDENT_COOLDOWN.get() * 20L;
    }

    /** Opens a ticket of {@code kind} now (also {@code /datacenter incident}). False if there is one open or it cannot happen here. */
    public boolean start(ServerLevel level, long now, String kind) {
        if (ticket != null) return false;
        BlockPos pos = network.getBlockPos();
        int slot = -1;
        long end;
        switch (kind) {
            case Incidents.HEAT_WAVE -> end = now + Config.HEAT_WAVE_SECONDS.get() * 20L;
            case Incidents.GRID_FAULT -> end = now + Config.GRID_FAULT_SECONDS.get() * 20L;
            case Incidents.PSU_FAULT -> {
                List<long[]> booted = new ArrayList<>();
                for (ServerRackBlockEntity r : network.racks()) {
                    for (int s = 0; s < ServerRackBlockEntity.SLOTS; s++) if (r.isBooted(s)) booted.add(new long[]{r.getBlockPos().asLong(), s});
                }
                if (booted.isEmpty()) return false;
                long[] pick = booted.get(level.random.nextInt(booted.size()));
                pos = BlockPos.of(pick[0]);
                slot = (int) pick[1];
                if (!(level.getBlockEntity(pos) instanceof ServerRackBlockEntity rack)) return false;
                rack.setPsuFault(slot, true);
                end = now + Config.INCIDENT_DEADLINE.get() * 20L;
            }
            case Incidents.FIBER_CUT -> {
                List<BlockPos> cables = network.cables();
                if (cables.isEmpty()) return false;
                pos = cables.get(level.random.nextInt(cables.size()));
                if (!level.isLoaded(pos) || !(level.getBlockState(pos).getBlock() instanceof com.gitgaming.datacenter.block.FiberCableBlock)) return false;
                level.destroyBlock(pos, true);
                end = now + Config.INCIDENT_DEADLINE.get() * 20L;
            }
            default -> {
                return false;
            }
        }
        ticket = new Ticket(kind, nextId++, now, end, pos, slot);
        OPEN.put(GlobalPos.of(level.dimension(), network.getBlockPos()), ticket);
        network.setChanged();
        Incidents.report(level, pos, network, kind);
        ModSounds.play(level, network.getBlockPos(), ModSounds.ALARM, 0.8f);
        tell(level, Component.translatable("message.datacenter.ticket.open." + kind, ticket.id, where(ticket.pos),
                ticket.secondsLeft(now), slot + 1).withStyle(ChatFormatting.RED));
        return true;
    }

    private void follow(ServerLevel level, long now) {
        Ticket t = ticket;
        switch (t.kind) {
            case Incidents.HEAT_WAVE -> {
                for (ServerRackBlockEntity r : network.racks()) if (r.getStatus() == ServerRackBlockEntity.Status.CRITICAL) t.failed = true;
                for (StorageArrayBlockEntity a : network.arrays()) if (a.getStatus() == StorageArrayBlockEntity.Status.CRITICAL) t.failed = true;
                if (now >= t.end) close(level, now, !t.failed);
            }
            case Incidents.GRID_FAULT -> {
                if (!network.isOnline()) t.failed = true;
                if (now >= t.end) close(level, now, !t.failed);
            }
            case Incidents.PSU_FAULT -> {
                boolean fixed = !(level.getBlockEntity(t.pos) instanceof ServerRackBlockEntity r) || !r.hasPsuFault(t.slot);
                if (fixed) close(level, now, now <= t.end);
                else if (now > t.end) close(level, now, false);
            }
            case Incidents.FIBER_CUT -> {
                boolean fixed = level.isLoaded(t.pos) && level.getBlockState(t.pos).getBlock() instanceof NetworkNode;
                if (fixed) close(level, now, now <= t.end);
                else if (now > t.end) close(level, now, false);
            }
            default -> close(level, now, true);
        }
    }

    private void close(ServerLevel level, long now, boolean met) {
        Ticket t = ticket;
        ticket = null;
        OPEN.remove(GlobalPos.of(level.dimension(), network.getBlockPos()));
        quietUntil = now + Config.INCIDENT_COOLDOWN.get() * 20L;
        network.setChanged();
        CompanyData.get(level.getServer()).recordTicket(level, network, met);
        int took = (int) ((now - t.start) / 20);
        tell(level, Component.translatable(met ? "message.datacenter.ticket.met" : "message.datacenter.ticket.missed", t.id,
                        Component.translatable("ticket.datacenter.kind." + t.kind), took / 60, String.format("%02d", took % 60))
                .withStyle(met ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        if (met) ModSounds.play(level, network.getBlockPos(), ModSounds.TASK_DONE, 0.5f);
    }

    /** Ends an open ticket at once as met (heat waves and trips stop; a failed PSU or cut cable stays broken). */
    public boolean resolve(ServerLevel level, long now) {
        if (ticket == null) return false;
        close(level, now, true);
        return true;
    }

    private void tell(ServerLevel level, Component message) {
        for (ServerPlayer p : Incidents.people(level, network.getBlockPos(), network)) p.sendSystemMessage(message);
    }

    /** Clickable coordinates. */
    public static MutableComponent where(BlockPos p) {
        String xyz = p.getX() + " " + p.getY() + " " + p.getZ();
        return Component.literal("[" + xyz + "]").withStyle(s -> s.withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + xyz))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(xyz))));
    }

    /** The open tickets of every loaded network. */
    public static Map<GlobalPos, Ticket> open() {
        return Collections.unmodifiableMap(OPEN);
    }

    /** The controller went away (removed or unloaded). */
    public void forget(ServerLevel level) {
        OPEN.remove(GlobalPos.of(level.dimension(), network.getBlockPos()));
    }

    // ---------------------------------------------------------------- persistence

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("quietUntil", quietUntil);
        tag.putInt("nextId", nextId);
        if (ticket != null) {
            CompoundTag t = new CompoundTag();
            t.putString("kind", ticket.kind);
            t.putInt("id", ticket.id);
            t.putLong("start", ticket.start);
            t.putLong("end", ticket.end);
            t.putLong("pos", ticket.pos.asLong());
            t.putInt("slot", ticket.slot);
            t.putBoolean("failed", ticket.failed);
            tag.put("ticket", t);
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        quietUntil = tag.contains("quietUntil") ? tag.getLong("quietUntil") : Long.MIN_VALUE;
        nextId = Math.max(1, tag.getInt("nextId"));
        ticket = null;
        if (tag.contains("ticket")) {
            CompoundTag t = tag.getCompound("ticket");
            ticket = new Ticket(t.getString("kind"), t.getInt("id"), t.getLong("start"), t.getLong("end"),
                    BlockPos.of(t.getLong("pos")), t.getInt("slot"));
            ticket.failed = t.getBoolean("failed");
        }
    }
}
