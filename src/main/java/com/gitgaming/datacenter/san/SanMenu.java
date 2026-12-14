package com.gitgaming.datacenter.san;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.network.SanActionPayload;
import com.gitgaming.datacenter.network.SanStatePayload;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** SAN console menu: no slots, the state travels in {@link SanStatePayload}, changes in {@link SanActionPayload}. */
public class SanMenu extends AbstractContainerMenu {
    private static final int SYNC_INTERVAL = 10;

    @Nullable
    private final SanConsoleBlockEntity console;
    private final ContainerLevelAccess access;
    private final Player player;
    private SanState clientState = SanState.EMPTY;
    private int cooldown;
    private int lastHash;

    public SanMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, null, buf.readBlockPos());
    }

    public SanMenu(int id, Inventory inventory, SanConsoleBlockEntity console) {
        this(id, inventory, console, console.getBlockPos());
    }

    private SanMenu(int id, Inventory inventory, @Nullable SanConsoleBlockEntity console, BlockPos pos) {
        super(ModMenus.SAN.get(), id);
        this.console = console;
        this.player = inventory.player;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
    }

    /** Server side, for the dev bot: the state this console would send its screen. */
    public SanState botState() {
        ControllerBlockEntity c = console == null ? null : console.controller();
        return c == null ? SanState.EMPTY : c.sanState();
    }

    public SanState state() {
        return clientState;
    }

    @Nullable
    private Component clientMessage;
    private long clientMessageTick;

    public void setClientMessage(Component message, long tick) {
        clientMessage = message;
        clientMessageTick = tick;
    }

    /** The last answer of the server to a members action, for a few seconds. */
    @Nullable
    public Component clientMessage(long now) {
        return clientMessage != null && now - clientMessageTick < 100 ? clientMessage : null;
    }

    public void setClientState(SanState state) {
        this.clientState = state;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (console == null || !(player instanceof ServerPlayer sp)) return;
        if (--cooldown > 0) return;
        cooldown = SYNC_INTERVAL;
        send(sp, false);
    }

    private void send(ServerPlayer sp, boolean force) {
        ControllerBlockEntity c = console == null ? null : console.controller();
        SanState state = c == null ? SanState.EMPTY : c.sanState().withAccess(new SanState.Access(
                c.getAccess().ownerName(), c.getAccess().memberNames(), c.canManage(sp)));
        int hash = state.hashCode();
        if (!force && hash == lastHash) return;
        lastHash = hash;
        PacketDistributor.sendToPlayer(sp, new SanStatePayload(containerId, state));
    }

    public void handleAction(ServerPlayer sp, SanActionPayload p) {
        ControllerBlockEntity c = console == null ? null : console.controller();
        if (c == null || !stillValid(sp)) return;
        switch (p.action()) {
            case SanActionPayload.SET_LUN -> c.sanSetDeviceLun(p.pos(), p.slot(), p.value());
            case SanActionPayload.TOGGLE_HOST -> c.sanToggleHost(p.slot(), p.pos(), p.value());
            case SanActionPayload.RENAME -> c.sanRename(p.value(), p.text());
            case SanActionPayload.ADD_MEMBER, SanActionPayload.REMOVE_MEMBER, SanActionPayload.CLAIM -> {
                if (!c.canManage(sp)) return;
                Component msg = members(sp, c, p);
                if (msg != null) PacketDistributor.sendToPlayer(sp, new com.gitgaming.datacenter.network.TerminalMessagePayload(containerId, msg));
            }
            default -> {
                return;
            }
        }
        send(sp, true);
    }

    /** Adds, removes or claims; returns the message for the player. */
    @Nullable
    private static Component members(ServerPlayer sp, ControllerBlockEntity c, SanActionPayload p) {
        if (p.action() == SanActionPayload.CLAIM) {
            if (c.getAccess().hasOwner()) return null;
            c.setOwner(sp.getUUID(), sp.getGameProfile().getName());
            return Component.translatable("message.datacenter.security.claimed");
        }
        if (!c.getAccess().hasOwner()) return Component.translatable("message.datacenter.security.claim_first");
        String name = p.text().trim();
        if (name.isEmpty()) return null;
        if (p.action() == SanActionPayload.REMOVE_MEMBER) {
            return c.removeMember(name) != null ? Component.translatable("message.datacenter.security.removed", name)
                    : Component.translatable("message.datacenter.security.not_member", name);
        }
        var profile = sp.server.getProfileCache() == null ? java.util.Optional.<com.mojang.authlib.GameProfile>empty()
                : sp.server.getProfileCache().get(name);
        ServerPlayer online = sp.server.getPlayerList().getPlayerByName(name);
        com.mojang.authlib.GameProfile gp = online != null ? online.getGameProfile() : profile.orElse(null);
        if (gp == null) return Component.translatable("message.datacenter.security.unknown", name);
        if (c.getAccess().isOwner(gp.getId())) return Component.translatable("message.datacenter.security.is_owner", gp.getName());
        if (c.getAccess().members().size() >= com.gitgaming.datacenter.security.NetworkAccess.MAX_MEMBERS) {
            return Component.translatable("message.datacenter.security.full", com.gitgaming.datacenter.security.NetworkAccess.MAX_MEMBERS);
        }
        return c.addMember(gp.getId(), gp.getName()) ? Component.translatable("message.datacenter.security.added", gp.getName())
                : Component.translatable("message.datacenter.security.already", gp.getName());
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SAN_CONSOLE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
