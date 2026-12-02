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

/**
 * Filter configuration of an import/export bus: 9 "ghost" slots that hold a copy of an item, never the item, the
 * blacklist and tag switches and an amount per slot. Buttons arrive through {@link #clickMenuButton}.
 */
public class IoBusMenu extends AbstractContainerMenu {
    public static final int FILTER_X = 8, FILTER_Y = 30, INV_Y = 84, HOTBAR_Y = 142;
    private static final int FILTER = IoBusBlockEntity.FILTER;

    public static final int BUTTON_BLACKLIST = 0, BUTTON_TAGS = 1, BUTTON_AMOUNT = 100;
    /** Amount button steps, in order: id = BUTTON_AMOUNT + slot * 4 + step. */
    public static final int[] AMOUNT_STEPS = {1, -1, 64, -64};

    private final Container filter;
    private final net.minecraft.world.inventory.ContainerData data;
    @org.jetbrains.annotations.Nullable
    private final IoBusBlockEntity bus;
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public IoBusMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, new SimpleContainer(FILTER), buf.readBlockPos(),
                new net.minecraft.world.inventory.SimpleContainerData(IoBusBlockEntity.DATA_COUNT), null);
    }

    public IoBusMenu(int containerId, Inventory inventory, IoBusBlockEntity bus) {
        this(containerId, inventory, bus.getFilter(), bus.getBlockPos(), bus.getData(), bus);
    }

    private IoBusMenu(int containerId, Inventory inventory, Container filter, BlockPos pos,
                      net.minecraft.world.inventory.ContainerData data, @org.jetbrains.annotations.Nullable IoBusBlockEntity bus) {
        super(ModMenus.IO_BUS.get(), containerId);
        this.filter = filter;
        this.data = data;
        this.bus = bus;
        addDataSlots(data);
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

    public boolean isBlacklist() {
        return (data.get(IoBusBlockEntity.DATA_FLAGS) & 1) != 0;
    }

    public boolean isTagMode() {
        return (data.get(IoBusBlockEntity.DATA_FLAGS) & 2) != 0;
    }

    public int amount(int slot) {
        return data.get(IoBusBlockEntity.DATA_AMOUNTS + slot);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (bus == null) return false;
        if (id == BUTTON_BLACKLIST) bus.toggleBlacklist();
        else if (id == BUTTON_TAGS) bus.toggleTagMode();
        else if (id >= BUTTON_AMOUNT && id < BUTTON_AMOUNT + FILTER * AMOUNT_STEPS.length) {
            int k = id - BUTTON_AMOUNT;
            bus.addAmount(k / AMOUNT_STEPS.length, AMOUNT_STEPS[k % AMOUNT_STEPS.length]);
        } else return false;
        return true;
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
