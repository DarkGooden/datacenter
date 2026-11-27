package com.gitgaming.datacenter.san;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.network.SanActionPayload;
import com.gitgaming.datacenter.network.SanStatePayload;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModMenus;
import net.minecraft.core.BlockPos;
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

    public SanState state() {
        return clientState;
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
        SanState state = c == null ? SanState.EMPTY : c.sanState();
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
            default -> {
                return;
            }
        }
        send(sp, true);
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
