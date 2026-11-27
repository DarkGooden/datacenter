package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.item.DriveItem;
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

public class RackMenu extends AbstractContainerMenu {
    public static final int DRIVE_X = 8, DRIVE_Y = 20;
    private static final int DRIVES = ServerRackBlockEntity.SLOTS;

    private final ContainerData data;
    private final ContainerLevelAccess access;

    public RackMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, ServerRackBlockEntity.createDriveHandler(() -> {}),
                new SimpleContainerData(3), buf.readBlockPos());
    }

    public RackMenu(int containerId, Inventory inventory, ServerRackBlockEntity rack) {
        this(containerId, inventory, rack.getDrives(), rack.getData(), rack.getBlockPos());
    }

    private RackMenu(int containerId, Inventory inventory, IItemHandler drives, ContainerData data, BlockPos pos) {
        super(ModMenus.RACK.get(), containerId);
        checkContainerDataCount(data, 3);
        this.data = data;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int i = 0; i < DRIVES; i++) {
            addSlot(new SlotItemHandler(drives, i, DRIVE_X + i * 18, DRIVE_Y));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    public double getTemperature() {
        return data.get(0) / 10.0;
    }

    public ServerRackBlockEntity.Status getStatus() {
        ServerRackBlockEntity.Status[] values = ServerRackBlockEntity.Status.values();
        int i = data.get(1);
        return i >= 0 && i < values.length ? values[i] : ServerRackBlockEntity.Status.OFFLINE;
    }

    public int getFans() {
        return data.get(2);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SERVER_RACK.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < DRIVES) {
            if (!moveItemStackTo(stack, DRIVES, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!(stack.getItem() instanceof DriveItem) || !moveItemStackTo(stack, 0, DRIVES, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
