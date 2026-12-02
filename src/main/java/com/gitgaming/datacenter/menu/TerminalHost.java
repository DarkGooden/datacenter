package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** What a terminal menu is opened on: a terminal block, a Cloud Terminal or a Wireless Terminal in a player's hand. */
public interface TerminalHost {
    /** The controller of the network this host reaches, if it is online. */
    @Nullable
    ControllerBlockEntity getOnlineController();

    /** SAN volumes this host may use (bit i = LUN i). */
    int lunMask();

    /** Ticks every action waits before it runs (0 = at once). */
    default int latency() {
        return 0;
    }

    /** Extra FE every action costs the network (Cloud and long-range wireless round trips). */
    default long actionCost() {
        return 0;
    }

    /** May the player keep the menu open? */
    boolean stillValid(Player player);
}
