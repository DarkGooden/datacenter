package com.gitgaming.datacenter.cloud;

import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Network side of the cloud: a SAN host (its LUN mask is what every Cloud Terminal paired with it sees) that
 * publishes the network to Cloud Terminals anywhere, in any dimension.
 */
public class CloudGatewayBlockEntity extends TerminalBlockEntity {
    public CloudGatewayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLOUD_GATEWAY.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.cloud_gateway");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return null;
    }
}
