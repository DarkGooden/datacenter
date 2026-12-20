package com.gitgaming.datacenter.cloud;

import com.gitgaming.datacenter.Datacenter;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/**
 * Chunk tickets of networks that have a Cloud Gateway. Each network controller owns the tickets of its own chunks,
 * so removing one network never unloads a chunk another network (or an admin's /forceload) still needs.
 */
public final class CloudChunks {
    public static final TicketController TICKETS = new TicketController(Datacenter.id("cloud"));
    /**
     * The test bot's chunks (/dcbot): ticking tickets, so blocks around it get random ticks and mobs spawn as near a
     * player (plain forced chunks get neither). Dropped when the world loads: the bot asks again where it stands.
     */
    public static final TicketController BOT = new TicketController(Datacenter.id("bot"),
            (level, helper) -> new java.util.ArrayList<>(helper.getEntityTickets().keySet()).forEach(helper::removeAllTickets));

    private CloudChunks() {}

    public static void register(RegisterTicketControllersEvent event) {
        event.register(TICKETS);
        event.register(BOT);
    }
}
