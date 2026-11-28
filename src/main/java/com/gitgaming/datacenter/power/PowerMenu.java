package com.gitgaming.datacenter.power;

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
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

/** GUI of a generator (one fuel slot, backup-mode switch), a battery bank or a chiller (no slots). */
public class PowerMenu extends AbstractContainerMenu {
    public static final int FUEL_X = 80, FUEL_Y = 44, INV_Y = 84, HOTBAR_Y = 142, DATA = 10;
    public static final int KIND_GENERATOR = 0, KIND_BATTERY = 1, KIND_CHILLER = 2, KIND_IMMERSION = 3, KIND_TOWER = 4, BUTTON_MODE = 0;

    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final Block block;
    private final boolean generator;
    @Nullable
    private final Runnable onMode;

    public PowerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    private PowerMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, inventory.player.level().getBlockState(pos).getBlock() instanceof GeneratorBlock
                ? GeneratorBlockEntity.createHandler(() -> {}) : null, new SimpleContainerData(DATA), pos, null);
    }

    public PowerMenu(int id, Inventory inventory, @Nullable IItemHandler fuel, ContainerData data, BlockPos pos,
                     @Nullable Runnable onMode) {
        super(ModMenus.POWER.get(), id);
        this.onMode = onMode;
        this.data = data;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        this.block = inventory.player.level().getBlockState(pos).getBlock();
        this.generator = fuel != null;
        if (fuel != null) addSlot(new SlotItemHandler(fuel, 0, FUEL_X, FUEL_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        checkContainerDataCount(data, DATA);
        addDataSlots(data);
    }

    /** energy lo/hi, capacity lo/hi, burn (battery: FE/t in), burnTotal, FE/t out lo/hi. */
    static ContainerData data(IntSupplier energy, IntSupplier capacity, IntSupplier burn, IntSupplier burnTotal, IntSupplier out,
                              int kind, IntSupplier mode) {
        return new ContainerData() {
            @Override
            public int get(int i) {
                return switch (i) {
                    case 0 -> energy.getAsInt() & 0xFFFF;
                    case 1 -> energy.getAsInt() >>> 16;
                    case 2 -> capacity.getAsInt() & 0xFFFF;
                    case 3 -> capacity.getAsInt() >>> 16;
                    case 4 -> Math.min(0xFFFF, burn.getAsInt());
                    case 5 -> Math.min(0xFFFF, burnTotal.getAsInt());
                    case 6 -> out.getAsInt() & 0xFFFF;
                    case 7 -> out.getAsInt() >>> 16;
                    case 8 -> kind;
                    case 9 -> mode.getAsInt();
                    default -> 0;
                };
            }

            @Override
            public void set(int i, int v) {
            }

            @Override
            public int getCount() {
                return DATA;
            }
        };
    }

    private int get(int i) {
        return data.get(i) & 0xFFFF;
    }

    public boolean isGenerator() { return generator; }
    public int energy() { return get(0) | get(1) << 16; }
    public int capacity() { return get(2) | get(3) << 16; }
    public int burn() { return get(4); }
    public int burnTotal() { return get(5); }
    public int out() { return get(6) | get(7) << 16; }
    public int kind() { return get(8); }
    public boolean backupMode() { return get(9) != 0; }
    public int flags() { return get(9); }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BUTTON_MODE && onMode != null) {
            onMode.run();
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, block);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!generator) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
