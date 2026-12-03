package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModMenus;
import com.gitgaming.datacenter.storage.RaidLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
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
import org.jetbrains.annotations.Nullable;

import static com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity.*;

public class StorageArrayMenu extends AbstractContainerMenu {
    public static final int BAY_X = 8, BAY_Y = 20, BAY_COLS = 6, BAY_STEP_Y = 22, INV_Y = 128, HOTBAR_Y = 186;
    public static final int BUTTON_LEVEL = 0;

    private final ContainerData data;
    private final ContainerLevelAccess access;
    @Nullable
    private final StorageArrayBlockEntity array;

    public StorageArrayMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, StorageArrayBlockEntity.createHandler(() -> {}), new SimpleContainerData(DATA_COUNT),
                buf.readBlockPos(), null);
    }

    public StorageArrayMenu(int containerId, Inventory inventory, StorageArrayBlockEntity array) {
        this(containerId, inventory, array.getBays(), array.getData(), array.getBlockPos(), array);
    }

    private StorageArrayMenu(int containerId, Inventory inventory, IItemHandler bays, ContainerData data, BlockPos pos,
                             @Nullable StorageArrayBlockEntity array) {
        super(ModMenus.STORAGE_ARRAY.get(), containerId);
        checkContainerDataCount(data, DATA_COUNT);
        this.data = data;
        this.array = array;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int i = 0; i < BAYS; i++) {
            addSlot(new SlotItemHandler(bays, i, BAY_X + (i % BAY_COLS) * 18, BAY_Y + (i / BAY_COLS) * BAY_STEP_Y));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        addDataSlots(data);
    }

    /** Data slots travel as 16-bit values. */
    private int get(int i) {
        return data.get(i) & 0xFFFF;
    }

    public StorageArrayBlockEntity.Status status() {
        StorageArrayBlockEntity.Status[] all = StorageArrayBlockEntity.Status.values();
        return all[Math.min(get(D_STATUS), all.length - 1)];
    }

    public RaidLevel level() {
        return RaidLevel.byId(get(D_LEVEL));
    }

    public double temperature() {
        return (short) data.get(D_TEMP) / 10.0;
    }

    public long used() {
        return get(D_USED) | (long) get(D_USED + 1) << 16;
    }

    public long capacity() {
        return get(D_CAP) | (long) get(D_CAP + 1) << 16;
    }

    public int types() { return get(D_TYPES); }
    public int maxTypes() { return get(D_MAX_TYPES); }
    public int rebuildPercent() { return get(D_REBUILD); }
    public int members() { return get(D_MEMBERS); }
    public int missing() { return get(D_MISSING); }
    public double fans() { return (get(D_FANS) % 1000) / 10.0; }
    public boolean recirculating() { return ((get(D_FANS) / 1000) & 1) != 0; }
    public int containment() { return get(D_FANS) / 2000; }

    public int bayState(int bay) {
        return get(D_BAYS + bay);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (array == null || id != BUTTON_LEVEL) return false;
        if (!array.cycleLevel()) {
            player.displayClientMessage(Component.translatable("message.datacenter.array.not_empty").withStyle(ChatFormatting.RED), true);
        }
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.STORAGE_ARRAY.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < BAYS) {
            if (!moveItemStackTo(stack, BAYS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, BAYS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
