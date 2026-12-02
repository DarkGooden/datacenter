package com.gitgaming.datacenter.security;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.ControllerBlock;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.storage.NetworkNode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Keeps players who are not the owner or a member of a network away from it: they cannot use, break or connect
 * blocks to it. Operators (permission level 2) always pass. Checked on the server only.
 */
public final class NetworkSecurity {
    private NetworkSecurity() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(NetworkSecurity::onRightClick);
        NeoForge.EVENT_BUS.addListener(NetworkSecurity::onBreak);
        NeoForge.EVENT_BUS.addListener(NetworkSecurity::onPlace);
    }

    private static boolean enabled() {
        try {
            return Config.NETWORK_SECURITY.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    /**
     * The controllers of the network(s) a block belongs to: a terminal's (or cloud terminal's) linked controller,
     * otherwise every controller reachable through network blocks from it.
     */
    public static List<ControllerBlockEntity> controllersOf(Level level, BlockPos start) {
        List<ControllerBlockEntity> found = new ArrayList<>();
        if (level.getBlockEntity(start) instanceof TerminalBlockEntity t) {
            ControllerBlockEntity c = t.getOnlineController();
            if (c != null) {
                found.add(c);
                return found;
            }
        }
        if (!(level.getBlockState(start).getBlock() instanceof NetworkNode)) return found;
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty() && visited.size() < ControllerBlockEntity.MAX_NODES) {
            BlockPos current = queue.poll();
            if (level.getBlockState(current).getBlock() instanceof ControllerBlock) {
                BlockEntity be = level.getBlockEntity(current);
                if (be instanceof ControllerBlockEntity c) found.add(c);
            }
            for (Direction d : Direction.values()) {
                BlockPos next = current.relative(d);
                if (visited.contains(next) || !level.isLoaded(next)) continue;
                if (!(level.getBlockState(next).getBlock() instanceof NetworkNode)) continue;
                visited.add(next);
                queue.add(next);
            }
        }
        return found;
    }

    /** May this player use this network? */
    public static boolean allowed(Player player, ControllerBlockEntity c) {
        return !enabled() || player.hasPermissions(2) || c.getAccess().canAccess(player.getUUID());
    }

    /** @return the controller that refuses this player, or null if the player may use the block */
    public static ControllerBlockEntity refusing(Player player, Level level, BlockPos pos) {
        for (ControllerBlockEntity c : controllersOf(level, pos)) {
            if (!allowed(player, c)) return c;
        }
        return null;
    }

    private static void deny(Player player, ControllerBlockEntity c) {
        player.displayClientMessage(Component.translatable("message.datacenter.security.denied", c.getAccess().ownerName())
                .withStyle(ChatFormatting.RED), true);
    }

    private static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide || !(level.getBlockState(event.getPos()).getBlock() instanceof NetworkNode)) return;
        ControllerBlockEntity c = refusing(event.getEntity(), level, event.getPos());
        if (c == null) return;
        if (event.getItemStack().getItem() instanceof BlockItem bi && !(bi.getBlock() instanceof NetworkNode)) {
            // building next to the network is fine, using it is not
            event.setUseBlock(TriState.FALSE);
            return;
        }
        deny(event.getEntity(), c);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide) return;
        if (!(event.getState().getBlock() instanceof NetworkNode)) return;
        ControllerBlockEntity c = refusing(event.getPlayer(), level, event.getPos());
        if (c == null) return;
        deny(event.getPlayer(), c);
        event.setCanceled(true);
    }

    private static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide) return;
        if (!(event.getEntity() instanceof Player player) || !(event.getPlacedBlock().getBlock() instanceof NetworkNode)) return;
        // the block is already in the world: it refuses if it joins a network the player may not use
        ControllerBlockEntity c = refusing(player, level, event.getPos());
        if (c == null) return;
        deny(player, c);
        event.setCanceled(true);
    }
}
