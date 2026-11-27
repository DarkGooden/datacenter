package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.TapeLibraryBlockEntity;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class TapeLibraryMenu extends AbstractContainerMenu {
    public static final int TAPE_X = 35, TAPE_Y = 24, INV_Y = 84, HOTBAR_Y = 142;
    private static final int TAPES = TapeLibraryBlockEntity.SLOTS;

    private final ContainerData data;
    private final ContainerLevelAccess access;

    public TapeLibraryMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, TapeLibraryBlockEntity.createHandler(() -> {}), new SimpleContainerData(2), buf.readBlockPos());
    }

    public TapeLibraryMenu(int containerId, Inventory inventory, TapeLibraryBlockEntity lib) {
        this(containerId, inventory, lib.getTapes(), lib.getData(), lib.getBlockPos());
    }

    private TapeLibraryMenu(int containerId, Inventory inventory, IItemHandler tapes, ContainerData data, BlockPos pos) {
        super(ModMenus.TAPE_LIBRARY.get(), containerId);
        checkContainerDataCount(data, 2);
        this.data = data;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int i = 0; i < TAPES; i++) addSlot(new SlotItemHandler(tapes, i, TAPE_X + i * 18, TAPE_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        addDataSlots(data);
    }

    public boolean isOnline() {
        return data.get(0) != 0;
    }

    public boolean isBusy() {
        return data.get(1) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.TAPE_LIBRARY.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < TAPES) {
            if (!moveItemStackTo(stack, TAPES, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, TAPES, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
