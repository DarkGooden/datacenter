package com.gitgaming.datacenter.machine;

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

import static com.gitgaming.datacenter.machine.MachineBlockEntity.*;

public class MachineMenu extends AbstractContainerMenu {
    public static final int INV_Y = 98, HOTBAR_Y = 156, OUT_X = 112, ARROW_X = 86, ARROW_Y = 35;

    private final MachineType type;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final Block block;

    public MachineMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    private MachineMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, typeAt(inventory, pos), null, new SimpleContainerData(DATA_COUNT), pos);
    }

    public MachineMenu(int id, Inventory inventory, MachineBlockEntity be) {
        this(id, inventory, be.type(), be.items(), be.data(), be.getBlockPos());
    }

    private static MachineType typeAt(Inventory inventory, BlockPos pos) {
        return inventory.player.level().getBlockState(pos).getBlock() instanceof MachineBlock mb ? mb.type() : MachineType.CRUSHER;
    }

    private MachineMenu(int id, Inventory inventory, MachineType type, IItemHandler handler, ContainerData data, BlockPos pos) {
        super(ModMenus.MACHINE.get(), id);
        this.type = type;
        this.data = data;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        this.block = inventory.player.level().getBlockState(pos).getBlock();
        IItemHandler items = handler != null ? handler : MachineBlockEntity.createHandler(type, () -> {});
        for (int i = 0; i < type.inputs; i++) {
            addSlot(new SlotItemHandler(items, i, inputX(type, i), inputY(type, i)));
        }
        if (type.tool) addSlot(new SlotItemHandler(items, type.toolSlot(), toolX(type), toolY()));
        for (int i = 0; i < type.outputs; i++) {
            addSlot(new SlotItemHandler(items, type.firstOutput() + i, OUT_X + i * 18, ARROW_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        checkContainerDataCount(data, DATA_COUNT);
        addDataSlots(data);
    }

    private static int cols(MachineType t) {
        return Math.min(3, t.inputs);
    }

    public static int inputX(MachineType t, int i) {
        int cols = cols(t);
        int x0 = 26 + (3 - cols) * 9;
        return x0 + (i % 3) * 18;
    }

    public static int inputY(MachineType t, int i) {
        int rows = (t.inputs + 2) / 3;
        int y0 = t.tool ? 22 : rows == 1 ? ARROW_Y : 26;
        return y0 + (i / 3) * 18;
    }

    public static int toolX(MachineType t) {
        return 44;
    }

    public static int toolY() {
        return 50;
    }

    public MachineType type() {
        return type;
    }

    private int get(int i) {
        return data.get(i) & 0xFFFF;
    }

    public int progress() { return get(D_PROGRESS); }
    public int maxProgress() { return get(D_MAX); }
    public int energy() { return get(D_ENERGY) | get(D_ENERGY + 1) << 16; }
    public int capacity() { return get(D_CAPACITY) | get(D_CAPACITY + 1) << 16; }
    public int usage() { return get(D_USAGE); }
    /** -1 when the machine has no quality (no lens). */
    public int quality() { return get(D_QUALITY) - 1; }
    public int errX() { return get(D_ERR_X) - 1; }
    public int errY() { return get(D_ERR_Y) - 1; }
    public int errZ() { return get(D_ERR_Z) - 1; }
    public char errKey() { return (char) get(D_ERR_KEY); }

    public MachineBlockEntity.State state() {
        MachineBlockEntity.State[] all = MachineBlockEntity.State.values();
        return all[Math.min(get(D_STATE), all.length - 1)];
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, block);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        int machineSlots = type.slots();
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean moved = type.tool && !stack.isStackable() && moveItemStackTo(stack, type.toolSlot(), type.toolSlot() + 1, false);
            if (!moved && !moveItemStackTo(stack, 0, type.inputs, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
