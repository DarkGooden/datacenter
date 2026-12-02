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

    private CloudChunks() {}

    public static void register(RegisterTicketControllersEvent event) {
        event.register(TICKETS);
    }
}
