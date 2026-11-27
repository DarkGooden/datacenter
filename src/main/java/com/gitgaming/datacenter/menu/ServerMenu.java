package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.registry.ModMenus;
import com.gitgaming.datacenter.storage.Chassis;
import com.gitgaming.datacenter.storage.OsRole;
import com.gitgaming.datacenter.storage.ServerParts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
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

/**
 * Configuration of one bare-metal server inside a rack: motherboard, CPU sockets and DIMMs (enabled by the board),
 * data bays and PCIe slots (enabled by the chassis), boot drive, OS install media, and the install / overclock /
 * RAID 1 switches.
 */
public class ServerMenu extends AbstractContainerMenu {
    public static final int BUTTON_OVERCLOCK = 0, BUTTON_BACK = 1, BUTTON_RAID = 2, BUTTON_INSTALL = 3;
    public static final int ROW1_Y = 28, ROW2_Y = 58, ROW3_Y = 88, INV_Y = 146, HOTBAR_Y = 204;
    public static final int BOARD_X = 8, CPU_X = 34, BOOT_X = 84, MEDIA_X = 102, GPU_X = 134;
    public static final int DATA = 11;

    private final ContainerData data;
    private final BlockPos pos;
    private final int serverSlot;
    private final Chassis chassis;
    private final IItemHandler parts;
    @Nullable
    private final ServerRackBlockEntity rack;

    public ServerMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), buf.readVarInt(), Chassis.values()[buf.readVarInt()]);
    }

    private ServerMenu(int containerId, Inventory inventory, BlockPos pos, int slot, Chassis chassis) {
        this(containerId, inventory, null, ServerRackBlockEntity.createPartsHandler(() -> {}, () -> chassis),
                new SimpleContainerData(DATA), pos, slot, chassis);
    }

    public ServerMenu(int containerId, Inventory inventory, ServerRackBlockEntity rack, int slot) {
        this(containerId, inventory, rack, rack.getParts(slot), dataOf(rack, slot), rack.getBlockPos(), slot, rack.chassis(slot));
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
                    case 4 -> rack.state(slot).ordinal();
                    case 5 -> rack.isRaid(slot) ? 1 : 0;
                    case 6 -> rack.isRaidSynced(slot) ? 1 : 0;
                    case 7 -> rack.installPercent(slot);
                    case 8 -> rack.role(slot) == null ? 0 : rack.role(slot).ordinal() + 1;
                    case 9 -> rack.serverGpuCrafts(slot);
                    case 10 -> rack.getStatus().ordinal();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return DATA;
            }
        };
    }

    private ServerMenu(int containerId, Inventory inventory, @Nullable ServerRackBlockEntity rack, IItemHandler parts,
                       ContainerData data, BlockPos pos, int serverSlot, Chassis chassis) {
        super(ModMenus.SERVER.get(), containerId);
        checkContainerDataCount(data, DATA);
        this.data = data;
        this.rack = rack;
        this.pos = pos;
        this.serverSlot = serverSlot;
        this.chassis = chassis;
        this.parts = parts;
        // slots are added in ServerParts index order, so menu slot i == parts slot i
        for (int i = 0; i < ServerParts.SIZE; i++) addSlot(new PartSlot(parts, i, slotX(i), slotY(i)));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
        addDataSlots(data);
    }

    public static int slotX(int i) {
        if (i < ServerParts.RAM0) return CPU_X + (i - ServerParts.CPU0) * 18;
        if (i < ServerParts.DRIVE0) return 8 + (i - ServerParts.RAM0) * 18;
        if (i < ServerParts.GPU0) return 8 + (i - ServerParts.DRIVE0) * 18;
        if (i < ServerParts.BOARD) return GPU_X + (i - ServerParts.GPU0) * 18;
        if (i == ServerParts.BOARD) return BOARD_X;
        if (i == ServerParts.BOOT) return BOOT_X;
        return MEDIA_X;
    }

    public static int slotY(int i) {
        if (i >= ServerParts.RAM0 && i < ServerParts.DRIVE0) return ROW2_Y;
        if (i >= ServerParts.DRIVE0 && i < ServerParts.GPU0) return ROW3_Y;
        return ROW1_Y;
    }

    /** A parts slot that only exists when the motherboard / chassis provide it. */
    public class PartSlot extends SlotItemHandler {
        PartSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean isActive() {
            return ServerRackBlockEntity.slotEnabled(getSlotIndex(), chassis, parts.getStackInSlot(ServerParts.BOARD));
        }
    }

    public boolean slotEnabled(int partsSlot) {
        return ServerRackBlockEntity.slotEnabled(partsSlot, chassis, parts.getStackInSlot(ServerParts.BOARD));
    }

    public Chassis chassis() {
        return chassis;
    }

    public int getServerSlot() {
        return serverSlot;
    }

    public boolean isOverclocked() { return data.get(0) != 0; }
    public int getCores() { return data.get(1); }
    public int getRam() { return data.get(2); }
    public boolean isEcc() { return data.get(3) != 0; }
    public boolean isRaid() { return data.get(5) != 0; }
    public boolean isRaidSynced() { return data.get(6) != 0; }
    public int installPercent() { return data.get(7); }
    public int gpuCrafts() { return data.get(9); }

    public ServerRackBlockEntity.ServerState state() {
        ServerRackBlockEntity.ServerState[] all = ServerRackBlockEntity.ServerState.values();
        return all[Math.min(Math.max(0, data.get(4)), all.length - 1)];
    }

    @Nullable
    public OsRole role() {
        int r = data.get(8);
        return r <= 0 || r > OsRole.values().length ? null : OsRole.values()[r - 1];
    }

    public ServerRackBlockEntity.Status rackStatus() {
        ServerRackBlockEntity.Status[] all = ServerRackBlockEntity.Status.values();
        return all[Math.min(Math.max(0, data.get(10)), all.length - 1)];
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
                player.displayClientMessage(Component.translatable("message.datacenter.raid.needs").withStyle(ChatFormatting.RED), true);
            }
            return true;
        }
        if (id == BUTTON_INSTALL) {
            String error = rack.startInstall(serverSlot);
            player.displayClientMessage(error == null
                    ? Component.translatable("message.datacenter.os.started").withStyle(ChatFormatting.AQUA)
                    : Component.translatable(error).withStyle(ChatFormatting.RED), true);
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
        } else {
            // board first, then boot drive before data bays, then everything else
            boolean moved = moveItemStackTo(stack, ServerParts.BOARD, ServerParts.BOARD + 1, false)
                    || moveItemStackTo(stack, ServerParts.BOOT, ServerParts.SIZE, false);
            if (!moved && !moveItemStackTo(stack, 0, ServerParts.BOARD, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }
}
