package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.IoBusBlock;
import com.gitgaming.datacenter.block.entity.IoBusBlockEntity;
import com.gitgaming.datacenter.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Filter configuration of an import/export bus: 9 "ghost" slots that hold a copy of an item, never the item. */
public class IoBusMenu extends AbstractContainerMenu {
    public static final int FILTER_X = 8, FILTER_Y = 30, INV_Y = 84, HOTBAR_Y = 142;
    private static final int FILTER = IoBusBlockEntity.FILTER;

    private final Container filter;
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public IoBusMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, new SimpleContainer(FILTER), buf.readBlockPos());
    }

    public IoBusMenu(int containerId, Inventory inventory, IoBusBlockEntity bus) {
        this(containerId, inventory, bus.getFilter(), bus.getBlockPos());
    }

    private IoBusMenu(int containerId, Inventory inventory, Container filter, BlockPos pos) {
        super(ModMenus.IO_BUS.get(), containerId);
        this.filter = filter;
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int i = 0; i < FILTER; i++) {
            addSlot(new Slot(filter, i, FILTER_X + i * 18, FILTER_Y) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        }
    }

    public BlockPos getPos() {
        return pos;
    }

    public boolean isExport(Player player) {
        return player.level().getBlockState(pos).getBlock() instanceof IoBusBlock b && b.isExport();
    }

    /** Clicking a filter slot copies the carried item into it (or clears it); nothing is consumed. */
    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < FILTER) {
            ItemStack carried = getCarried();
            filter.setItem(slotId, carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
            filter.setChanged();
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    /** Shift-clicking an inventory item adds it to the first free filter slot. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < FILTER) return ItemStack.EMPTY;
        ItemStack stack = slots.get(index).getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        for (int i = 0; i < FILTER; i++) {
            if (ItemStack.isSameItem(filter.getItem(i), stack)) return ItemStack.EMPTY;
        }
        for (int i = 0; i < FILTER; i++) {
            if (filter.getItem(i).isEmpty()) {
                filter.setItem(i, stack.copyWithCount(1));
                filter.setChanged();
                break;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, player.level().getBlockState(pos).getBlock());
    }
}
