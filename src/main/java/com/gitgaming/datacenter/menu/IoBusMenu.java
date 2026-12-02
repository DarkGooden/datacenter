package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Filter menu of a {@link FilterDevice}: import/export modules, Level Emitter and Stock Keeper. Its "ghost" slots
 * hold a copy of an item, never the item; switches and amounts are {@link FilterSettings} buttons that arrive
 * through {@link #clickMenuButton}. The opener writes the block position and the device kind.
 */
public class IoBusMenu extends AbstractContainerMenu {
    public static final int FILTER_X = 8, FILTER_Y = 30, INV_Y = 84, HOTBAR_Y = 142;

    private final int kind;
    private final int filterSlots;
    private final Container filter;
    private final ContainerData data;
    @Nullable
    private final FilterSettings settings;
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public IoBusMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), buf.readVarInt());
    }

    private IoBusMenu(int containerId, Inventory inventory, BlockPos pos, int kind) {
        this(containerId, inventory, pos, kind, new SimpleContainer(FilterSettings.slots(kind)),
                new SimpleContainerData(FilterSettings.dataCount(kind)), null);
    }

    public IoBusMenu(int containerId, Inventory inventory, FilterDevice device) {
        this(containerId, inventory, device.getBlockPos(), device.filterSettings().kind(), device.filterSettings().filter(),
                device.filterSettings(), device.filterSettings());
    }

    private IoBusMenu(int containerId, Inventory inventory, BlockPos pos, int kind, Container filter, ContainerData data,
                      @Nullable FilterSettings settings) {
        super(ModMenus.IO_BUS.get(), containerId);
        this.kind = kind;
        this.filterSlots = FilterSettings.slots(kind);
        this.filter = filter;
        this.data = data;
        this.settings = settings;
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        addDataSlots(data);
        for (int i = 0; i < filterSlots; i++) {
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

    /** What the opener writes: the block position and the device kind. */
    public static void writeOpenData(RegistryFriendlyByteBuf buf, FilterDevice device) {
        buf.writeBlockPos(device.getBlockPos());
        buf.writeVarInt(device.filterSettings().kind());
    }

    public BlockPos getPos() {
        return pos;
    }

    public int kind() {
        return kind;
    }

    public int filterSlots() {
        return filterSlots;
    }

    public boolean isExport() {
        return kind == FilterSettings.EXPORT;
    }

    public boolean isBlacklist() {
        return (FilterSettings.flags(data) & 1) != 0;
    }

    public boolean isTagMode() {
        return (FilterSettings.flags(data) & 2) != 0;
    }

    public int redstone() {
        return (FilterSettings.flags(data) >> 2) & 3;
    }

    public boolean isBelow() {
        return (FilterSettings.flags(data) & 16) != 0;
    }

    public int amount(int slot) {
        return FilterSettings.amount(data, slot);
    }

    /** The Level Emitter's current count. */
    public long live() {
        return FilterSettings.live(data, kind);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return settings != null && settings.press(id);
    }

    /** Clicking a filter slot copies the carried item into it (or clears it); nothing is consumed. */
    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < filterSlots) {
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
        if (index < filterSlots) return ItemStack.EMPTY;
        ItemStack stack = slots.get(index).getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        for (int i = 0; i < filterSlots; i++) {
            if (ItemStack.isSameItem(filter.getItem(i), stack)) return ItemStack.EMPTY;
        }
        for (int i = 0; i < filterSlots; i++) {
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
