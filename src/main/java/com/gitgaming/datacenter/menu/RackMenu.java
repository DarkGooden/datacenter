package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.item.ServerItem;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/** Rack GUI: the 8 server slots (with a configure button each), temperature and status. */
public class RackMenu extends AbstractContainerMenu {
    public static final int SERVER_X = 8, SERVER_Y = 18;
    public static final int INV_Y = 104, HOTBAR_Y = 162;
    private static final int SERVERS = ServerRackBlockEntity.SLOTS;

    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final BlockPos pos;
    @Nullable
    private final ServerRackBlockEntity rack;

    public RackMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, clientServers(), new SimpleContainerData(3), buf.readBlockPos());
    }

    public RackMenu(int containerId, Inventory inventory, ServerRackBlockEntity rack) {
        this(containerId, inventory, rack, rack.getServers(), rack.getData(), rack.getBlockPos());
    }

    private static ItemStackHandler clientServers() {
        return new ItemStackHandler(SERVERS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof ServerItem;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
    }

    private RackMenu(int containerId, Inventory inventory, @Nullable ServerRackBlockEntity rack, IItemHandler servers,
                     ContainerData data, BlockPos pos) {
        super(ModMenus.RACK.get(), containerId);
        checkContainerDataCount(data, 3);
        this.data = data;
        this.rack = rack;
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int i = 0; i < SERVERS; i++) {
            addSlot(new ServerSlot(servers, i, SERVER_X + i * 18, SERVER_Y));
        }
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

    /**
     * A server slot. On the server side it exposes the server *with its parts* so that every vanilla click path
     * (pick up, swap, hotbar swap, drop) carries the parts along, and it never lets NeoForge's max-size probe
     * empty and refill the slot (which would wipe the parts).
     */
    private static class ServerSlot extends SlotItemHandler {
        ServerSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public ItemStack getItem() {
            if (getItemHandler() instanceof ServerRackBlockEntity.ServerBayHandler bays) return bays.packed(getSlotIndex());
            return super.getItem();
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 1;
        }
    }

    public BlockPos getPos() {
        return pos;
    }

    public double getTemperature() {
        return data.get(0) / 10.0;
    }

    public ServerRackBlockEntity.Status getStatus() {
        ServerRackBlockEntity.Status[] values = ServerRackBlockEntity.Status.values();
        int i = data.get(1);
        return i >= 0 && i < values.length ? values[i] : ServerRackBlockEntity.Status.OFFLINE;
    }

    /** Effective cooling units (weighted by hot/cold aisle orientation). */
    public double getFans() {
        return (data.get(2) % 1000) / 10.0;
    }

    public boolean isRecirculating() {
        return ((data.get(2) / 1000) & 1) != 0;
    }

    /** {@link com.gitgaming.datacenter.storage.Airflow#containment} bits. */
    public int containment() {
        return data.get(2) / 2000;
    }

    /** Server side: open the configuration screen of the server in {@code slot}. */
    public void openServer(ServerPlayer player, int slot) {
        if (rack == null || slot < 0 || slot >= SERVERS || !rack.hasServer(slot) || !stillValid(player)) return;
        ServerRackBlockEntity r = rack;
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ServerMenu(id, inv, r, slot),
                Component.translatable("gui.datacenter.server.title", slot + 1, r.chassis(slot).label)), buf -> {
            buf.writeBlockPos(r.getBlockPos());
            buf.writeVarInt(slot);
            buf.writeVarInt(r.chassis(slot).ordinal());
        });
    }

    /** Button {@code n} (0-7) = the ⚙ under server {@code n}: the same as {@link com.gitgaming.datacenter.network.OpenServerPayload}, for anyone without the screen (the test bot). */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id >= SERVERS || !(player instanceof ServerPlayer sp)) return false;
        openServer(sp, id);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SERVER_RACK.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        if (index < SERVERS) {
            ItemStack packed = slot.getItem().copy();
            ItemStack moving = packed.copy();
            if (!moveItemStackTo(moving, SERVERS, slots.size(), true)) return ItemStack.EMPTY;
            // moved into the inventory: really take it out of the rack
            ((SlotItemHandler) slot).getItemHandler().extractItem(index, 1, false);
            slot.setChanged();
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        if (!(stack.getItem() instanceof ServerItem)) return ItemStack.EMPTY;
        for (int i = 0; i < SERVERS && !stack.isEmpty(); i++) {
            Slot target = slots.get(i);
            if (!target.hasItem() && target.mayPlace(stack)) {
                target.set(stack.split(1));
            }
        }
        slot.setChanged();
        return ItemStack.EMPTY;
    }
}
