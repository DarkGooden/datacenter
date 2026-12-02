package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Access Port: shows the network to other mods as one big inventory (item capability on every side), so pipes,
 * hoppers and machines can put items in and take them out. It is a SAN host like a terminal: it only reaches the
 * LUNs mapped to it, and every transfer counts against the CPU budget and the energy of the network.
 */
public class AccessPortBlockEntity extends TerminalBlockEntity {
    /** The network contents as slots, looked up at most once per tick. */
    private List<StoredStack> view = List.of();
    private long viewTick = Long.MIN_VALUE;

    public AccessPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ACCESS_PORT.get(), pos, state);
    }

    private List<StoredStack> view() {
        long now = level == null ? 0 : level.getGameTime();
        if (now != viewTick) {
            viewTick = now;
            ControllerBlockEntity c = getOnlineController();
            if (c == null) {
                view = List.of();
            } else {
                Map<ItemKey, Long> contents = c.contents(lunMask());
                List<StoredStack> list = new ArrayList<>(contents.size());
                contents.forEach((key, count) -> {
                    if (!com.gitgaming.datacenter.storage.FluidUnits.isFluid(key.stack())) list.add(new StoredStack(key.stack(), count));
                });
                view = list;
            }
        }
        return view;
    }

    private final IItemHandler handler = new IItemHandler() {
        /** One slot per stored item type, plus an empty one that takes anything. */
        @Override
        public int getSlots() {
            return view().size() + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            List<StoredStack> v = view();
            if (slot < 0 || slot >= v.size()) return ItemStack.EMPTY;
            StoredStack e = v.get(slot);
            return e.template().copyWithCount((int) Math.min(Integer.MAX_VALUE, e.count()));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) return ItemStack.EMPTY;
            if (com.gitgaming.datacenter.storage.FluidUnits.isFluid(stack)) return stack;
            ControllerBlockEntity c = getOnlineController();
            if (c == null) return stack;
            long done = c.insert(stack, stack.getCount(), simulate, lunMask());
            if (done <= 0) return stack;
            if (!simulate) viewTick = Long.MIN_VALUE;
            return done >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount((int) (stack.getCount() - done));
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            List<StoredStack> v = view();
            if (amount <= 0 || slot < 0 || slot >= v.size()) return ItemStack.EMPTY;
            ControllerBlockEntity c = getOnlineController();
            if (c == null) return ItemStack.EMPTY;
            ItemStack template = v.get(slot).template();
            long got = c.extract(template, Math.min(amount, template.getMaxStackSize()), simulate, lunMask());
            if (got <= 0) return ItemStack.EMPTY;
            if (!simulate) viewTick = Long.MIN_VALUE;
            return template.copyWithCount((int) got);
        }

        @Override
        public int getSlotLimit(int slot) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    };

    public IItemHandler handler() {
        return handler;
    }

    /** The fluids of its LUNs, for pipes: one tank per stored fluid plus an empty one to fill. */
    private final com.gitgaming.datacenter.storage.NetworkFluidHandler fluids =
            new com.gitgaming.datacenter.storage.NetworkFluidHandler(this::getOnlineController, this::lunMask, null);

    public net.neoforged.neoforge.fluids.capability.IFluidHandler fluids() {
        return fluids;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.access_port");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return null;
    }
}
