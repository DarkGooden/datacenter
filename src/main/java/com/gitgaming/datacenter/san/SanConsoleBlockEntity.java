package com.gitgaming.datacenter.san;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** SAN management console: lets players create volumes and map storage devices and hosts to them. */
public class SanConsoleBlockEntity extends BlockEntity implements MenuProvider {
    private static final int LINK_TIMEOUT = 5;
    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;

    public SanConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAN_CONSOLE.get(), pos, state);
    }

    public void link(BlockPos controller, long now) {
        this.controllerPos = controller;
        this.lastLinkTick = now;
    }

    /** The linked controller (online or not: the SAN can be configured during a power cut). */
    @Nullable
    public ControllerBlockEntity controller() {
        if (level == null || controllerPos == null || level.getGameTime() - lastLinkTick > LINK_TIMEOUT) return null;
        return level.getBlockEntity(controllerPos) instanceof ControllerBlockEntity c ? c : null;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.san_console");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SanMenu(id, inventory, this);
    }
}
