package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.registry.ModMenus;
import com.gitgaming.datacenter.storage.ServerParts;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/** Configuration of one 2U server inside a rack: 2 CPU sockets, 4 RAM slots, 2 drive bays, overclock. */
public class ServerMenu extends AbstractContainerMenu {
    public static final int BUTTON_OVERCLOCK = 0, BUTTON_BACK = 1, BUTTON_RAID = 2;
    public static final int ROW_Y = 30, INV_Y = 84, HOTBAR_Y = 142;
    public static final int CPU_X = 8, RAM_X = 46, DRIVE_X = 120, GPU_X = 154;

    private final ContainerData data;
    private final BlockPos pos;
    private final int serverSlot;
    @Nullable
    private final ServerRackBlockEntity rack;

    public ServerMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, ServerRackBlockEntity.createPartsHandler(() -> {}),
                new SimpleContainerData(7), buf.readBlockPos(), buf.readVarInt());
    }

    public ServerMenu(int containerId, Inventory inventory, ServerRackBlockEntity rack, int slot) {
        this(containerId, inventory, rack, rack.getParts(slot), dataOf(rack, slot), rack.getBlockPos(), slot);
    }

    private static ContainerData dataOf(ServerRackBlockEntity rack, int slot) {
        return new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> rack.isOverclocked(slot) ? 1 : 0;
                    case 1 -> rack.serverCores(slot);
                    case 2 -> rack.serverRam(slot);
                    case 3 -> rack.serverEcc(slot) ? 1 : 0;
                    case 4 -> rack.isBooted(slot) ? 1 : 0;
                    case 5 -> rack.isRaid(slot) ? 1 : 0;
                    case 6 -> rack.isRaidSynced(slot) ? 1 : 0;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 7;
            }
        };
    }

    private ServerMenu(int containerId, Inventory inventory, @Nullable ServerRackBlockEntity rack, IItemHandler parts,
                       ContainerData data, BlockPos pos, int serverSlot) {
        super(ModMenus.SERVER.get(), containerId);
        checkContainerDataCount(data, 7);
        this.data = data;
        this.rack = rack;
        this.pos = pos;
        this.serverSlot = serverSlot;
        for (int i = 0; i < ServerParts.CPUS; i++) {
            addSlot(new SlotItemHandler(parts, ServerParts.CPU0 + i, CPU_X + i * 18, ROW_Y));
        }
        for (int i = 0; i < ServerParts.RAMS; i++) {
            addSlot(new SlotItemHandler(parts, ServerParts.RAM0 + i, RAM_X + i * 18, ROW_Y));
        }
        for (int i = 0; i < ServerParts.DRIVES; i++) {
            addSlot(new SlotItemHandler(parts, ServerParts.DRIVE0 + i, DRIVE_X + i * 18, ROW_Y));
        }
        addSlot(new SlotItemHandler(parts, ServerParts.GPU0, GPU_X, ROW_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        }
        addDataSlots(data);
    }

    public int getServerSlot() {
        return serverSlot;
    }

    public boolean isOverclocked() {
        return data.get(0) != 0;
    }

    public int getCores() {
        return data.get(1);
    }

    public int getRam() {
        return data.get(2);
    }

    public boolean isEcc() {
        return data.get(3) != 0;
    }

    public boolean isBooted() {
        return data.get(4) != 0;
    }

    public boolean isRaid() {
        return data.get(5) != 0;
    }

    public boolean isRaidSynced() {
        return data.get(6) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (rack == null) return false;
        if (id == BUTTON_OVERCLOCK) {
            rack.toggleOverclock(serverSlot);
            return true;
        }
        if (id == BUTTON_RAID) {
            if (!rack.toggleRaid(serverSlot)) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.datacenter.raid.needs")
                        .withStyle(net.minecraft.ChatFormatting.RED), true);
            }
            return true;
        }
        if (id == BUTTON_BACK && player instanceof ServerPlayer sp) {
            sp.openMenu(rack, buf -> buf.writeBlockPos(pos));
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        if (rack == null) return true;
        return !rack.isRemoved() && rack.hasServer(serverSlot)
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < ServerParts.SIZE) {
            if (!moveItemStackTo(stack, ServerParts.SIZE, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, ServerParts.SIZE, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
