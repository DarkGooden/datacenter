package com.gitgaming.datacenter.crypto;

import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Crypto Console: the screen for a network's DataCoin. It sets how much of the GPUs mine, moves the balance to and
 * from DataCoin items, a wallet in its slot and the market currency, and buys from the shop ({@link CryptoOps}).
 * The balance and the mining share belong to the network's controller, so every console on a network shows the same.
 */
public class CryptoConsoleBlockEntity extends TerminalBlockEntity {
    private final SimpleContainer wallet = new SimpleContainer(1) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof WalletItem;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean stillValid(Player player) {
            return CryptoConsoleBlockEntity.this.stillValid(player);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            CryptoConsoleBlockEntity.this.setChanged();
        }
    };

    public CryptoConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYPTO_CONSOLE.get(), pos, state);
    }

    public SimpleContainer wallet() {
        return wallet;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CryptoConsoleBlockEntity b) {
        if (level.getGameTime() % 20 == 0 && level instanceof ServerLevel sl) CryptoMarket.get(sl).update(level.getGameTime());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, wallet.getItems(), registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        wallet.getItems().clear();
        ContainerHelper.loadAllItems(tag, wallet.getItems(), registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.crypto_console");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CryptoMenu(containerId, inventory, this);
    }
}
