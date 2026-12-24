package com.gitgaming.datacenter.incident;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Outages as hidden advancements ({@code datacenter:incident_<kind>}), so a quest book can explain each one the
 * moment it first happens (the Uptime packs' "Incidents" chapter of post-mortems).
 *
 * <p>Who gets it: the network's owner and members (where they are online) and every player near the block where it
 * happened. A player gets each one once; awarding it again does nothing.
 */
public final class Incidents {
    /** A rack or storage array reached the critical temperature. */
    public static final String OVERHEAT = "overheat";
    /** The network ran out of power (brownout). */
    public static final String BLACKOUT = "blackout";
    /** A contract ended a cycle below its SLA. */
    public static final String BREACH = "breach";
    /** A customer cancelled after too many breaches. */
    public static final String CANCELLED = "cancelled";
    /** The running contracts reserve more cores than the network has. */
    public static final String NO_CORES = "no_cores";
    /** A drive added to an array that holds data became a hot spare instead of more space. */
    public static final String SPARE = "spare";
    /** Incident tickets (see {@link Outages}): one advancement per kind, awarded when the ticket opens. */
    public static final String HEAT_WAVE = "heat_wave";
    public static final String GRID_FAULT = "grid_fault";
    public static final String PSU_FAULT = "psu_fault";
    public static final String FIBER_CUT = "fiber_cut";

    /** Players this close to the incident get it too. */
    private static final double RANGE = 32;

    private Incidents() {
    }

    /** For a network member that only knows its controller's position. */
    public static void report(Level level, BlockPos where, @Nullable BlockPos controller, String kind) {
        ControllerBlockEntity c = controller != null && level.getBlockEntity(controller) instanceof ControllerBlockEntity ce ? ce : null;
        report(level, where, c, kind);
    }

    public static void report(Level level, BlockPos where, @Nullable ControllerBlockEntity network, String kind) {
        award(level, where, network, ResourceLocation.fromNamespaceAndPath(Datacenter.MODID, "incident_" + kind));
    }

    /** Awards an advancement to the network's owner and members (where they are online) and the players near {@code where}. */
    public static void award(Level level, BlockPos where, @Nullable ControllerBlockEntity network, ResourceLocation id) {
        if (!(level instanceof ServerLevel sl)) return;
        AdvancementHolder adv = sl.getServer().getAdvancements().get(id);
        if (adv == null) return;
        for (ServerPlayer p : people(sl, where, network)) {
            if (p.getAdvancements().getOrStartProgress(adv).isDone()) continue;
            for (String criterion : adv.value().criteria().keySet()) p.getAdvancements().award(adv, criterion);
        }
    }

    /** The network's owner and members who are online, and every player within {@code RANGE} of {@code where}. */
    public static java.util.List<ServerPlayer> people(ServerLevel sl, BlockPos where, @Nullable ControllerBlockEntity network) {
        Set<UUID> people = new HashSet<>();
        if (network != null) {
            var access = network.getAccess();
            if (access.owner() != null) people.add(access.owner());
            people.addAll(access.members().keySet());
        }
        java.util.List<ServerPlayer> out = new java.util.ArrayList<>();
        for (ServerPlayer p : sl.getServer().getPlayerList().getPlayers()) {
            boolean near = p.level() == sl && p.distanceToSqr(where.getX() + 0.5, where.getY() + 0.5, where.getZ() + 0.5) <= RANGE * RANGE;
            if (near || people.contains(p.getUUID())) out.add(p);
        }
        return out;
    }
}
