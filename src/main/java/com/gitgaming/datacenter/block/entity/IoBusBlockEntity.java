package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.IoBusBlock;
import com.gitgaming.datacenter.menu.IoBusMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Moves items between the network and the inventory in front of the bus every {@code ioInterval} ticks,
 * up to {@code ioItemsPerOperation} items, within the network's CPU budget.
 * <ul>
 *   <li>Import: pulls everything, only the filtered items (whitelist) or everything but them (blacklist).</li>
 *   <li>Export: pushes the filtered items.</li>
 *   <li>Tag mode: a filter item also matches every item that shares one of its tags.</li>
 *   <li>Amount per filter slot (0 = off): export fills the inventory only up to it; a whitelist import leaves that
 *       many in the inventory.</li>
 * </ul>
 */
public class IoBusBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FILTER = 9;
    /** Container data sends 16-bit values: amounts stay below this. */
    public static final int MAX_AMOUNT = 9999;
    /** Container data layout: flags (bit 0 blacklist, bit 1 tag mode), then one amount per filter slot. */
    public static final int DATA_FLAGS = 0, DATA_AMOUNTS = 1, DATA_COUNT = 1 + FILTER;
    private static final int LINK_TIMEOUT = 5;

    private final SimpleContainer filter = new SimpleContainer(FILTER) {
        @Override
        public void setChanged() {
            super.setChanged();
            IoBusBlockEntity.this.setChanged();
        }
    };
    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;
    /** SAN volumes this host may use (bit i = LUN i). */
    private int lunMask;
    private boolean blacklist;
    private boolean tagMode;
    private final int[] amounts = new int[FILTER];

    private final net.minecraft.world.inventory.ContainerData data = new net.minecraft.world.inventory.ContainerData() {
        @Override
        public int get(int index) {
            if (index == DATA_FLAGS) return (blacklist ? 1 : 0) | (tagMode ? 2 : 0);
            return index - DATA_AMOUNTS < FILTER ? amounts[index - DATA_AMOUNTS] : 0;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public net.minecraft.world.inventory.ContainerData getData() {
        return data;
    }

    public void toggleBlacklist() {
        blacklist = !blacklist && !isExport();
        setChanged();
    }

    public void toggleTagMode() {
        tagMode = !tagMode;
        setChanged();
    }

    public void addAmount(int slot, int delta) {
        if (slot < 0 || slot >= FILTER) return;
        amounts[slot] = Math.max(0, Math.min(MAX_AMOUNT, amounts[slot] + delta));
        setChanged();
    }

    public int lunMask() {
        return lunMask;
    }

    public void setLunMask(int mask) {
        this.lunMask = mask;
        setChanged();
    }

    public IoBusBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.IO_BUS.get(), pos, state);
    }

    public SimpleContainer getFilter() {
        return filter;
    }

    public boolean isExport() {
        return getBlockState().getBlock() instanceof IoBusBlock b && b.isExport();
    }

    public void link(BlockPos controller, long now) {
        this.controllerPos = controller;
        this.lastLinkTick = now;
    }

    @Nullable
    private ControllerBlockEntity controller() {
        if (level == null || controllerPos == null || level.getGameTime() - lastLinkTick > LINK_TIMEOUT) return null;
        return level.getBlockEntity(controllerPos) instanceof ControllerBlockEntity c && c.isOnline() ? c : null;
    }

    private boolean filterEmpty() {
        for (int i = 0; i < FILTER; i++) if (!filter.getItem(i).isEmpty()) return false;
        return true;
    }

    /** The filter slot an item matches (same item, or a shared tag in tag mode), -1 if none. */
    private int matchIndex(ItemStack stack) {
        for (int i = 0; i < FILTER; i++) if (matchesSlot(i, stack)) return i;
        return -1;
    }

    private boolean matchesSlot(int slot, ItemStack stack) {
        ItemStack f = filter.getItem(slot);
        if (f.isEmpty() || stack.isEmpty()) return false;
        if (ItemStack.isSameItem(f, stack)) return true;
        return tagMode && f.getTags().anyMatch(stack::is);
    }

    /** How many items in the inventory match a filter slot. */
    private int countIn(IItemHandler target, int slot) {
        int n = 0;
        for (int s = 0; s < target.getSlots(); s++) {
            ItemStack st = target.getStackInSlot(s);
            if (matchesSlot(slot, st)) n += st.getCount();
        }
        return n;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IoBusBlockEntity bus) {
        if (level.getGameTime() % Config.IO_INTERVAL.get() != 0) return;
        ControllerBlockEntity c = bus.controller();
        if (c == null) return;
        Direction facing = state.getValue(IoBusBlock.FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(facing), facing.getOpposite());
        if (target == null) return;
        int budget = Config.IO_ITEMS_PER_OP.get();
        if (bus.isExport()) bus.export(level, c, target, budget);
        else bus.importItems(level, c, target, budget);
    }

    private void importItems(Level level, ControllerBlockEntity c, IItemHandler target, int budget) {
        boolean all = filterEmpty();
        // whitelist with amounts: how many of each filter slot may still leave the inventory
        int[] spare = new int[FILTER];
        java.util.Arrays.fill(spare, Integer.MAX_VALUE);
        if (!all && !blacklist) {
            for (int i = 0; i < FILTER; i++) if (amounts[i] > 0) spare[i] = Math.max(0, countIn(target, i) - amounts[i]);
        }
        for (int slot = 0; slot < target.getSlots() && budget > 0; slot++) {
            ItemStack peek = target.extractItem(slot, budget, true);
            if (peek.isEmpty()) continue;
            int idx = all ? -1 : matchIndex(peek);
            if (!all && (blacklist ? idx >= 0 : idx < 0)) continue;
            if (idx >= 0 && !blacklist && spare[idx] < peek.getCount()) {
                if (spare[idx] <= 0) continue;
                peek = peek.copyWithCount(spare[idx]);
            }
            int accept = (int) c.insert(peek, peek.getCount(), true, lunMask);
            if (accept <= 0) continue;
            ItemStack taken = target.extractItem(slot, accept, false);
            if (taken.isEmpty()) continue;
            long stored = c.insert(taken, taken.getCount(), false, lunMask);
            budget -= (int) stored;
            if (idx >= 0 && !blacklist && spare[idx] != Integer.MAX_VALUE) spare[idx] -= (int) stored;
            if (stored < taken.getCount()) giveBack(level, target, taken.copyWithCount((int) (taken.getCount() - stored)));
        }
    }

    private void export(Level level, ControllerBlockEntity c, IItemHandler target, int budget) {
        java.util.Map<com.gitgaming.datacenter.storage.ItemKey, Long> contents = null;
        for (int i = 0; i < FILTER && budget > 0; i++) {
            ItemStack filterItem = filter.getItem(i);
            if (filterItem.isEmpty()) continue;
            List<ItemStack> candidates = new java.util.ArrayList<>();
            if (tagMode) {
                if (contents == null) contents = c.contents(lunMask);
                for (var key : contents.keySet()) if (matchesSlot(i, key.stack())) candidates.add(key.stack());
            } else {
                candidates.add(filterItem);
            }
            int room = amounts[i] > 0 ? amounts[i] - countIn(target, i) : Integer.MAX_VALUE;
            for (ItemStack f : candidates) {
                if (budget <= 0 || room <= 0) break;
                int moved = exportOne(level, c, target, f, Math.min(budget, room));
                budget -= moved;
                if (room != Integer.MAX_VALUE) room -= moved;
            }
        }
    }

    /** Pushes up to {@code limit} of one item into the inventory; returns how many went in. */
    private int exportOne(Level level, ControllerBlockEntity c, IItemHandler target, ItemStack f, int limit) {
        long stored = c.count(f, lunMask);
        if (stored <= 0) return 0;
        int want = (int) Math.min(Math.min(limit, stored), f.getMaxStackSize());
        ItemStack rest = ItemHandlerHelper.insertItemStacked(target, f.copyWithCount(want), true);
        int accept = want - rest.getCount();
        if (accept <= 0) return 0;
        long got = c.extract(f, accept, false, lunMask);
        if (got <= 0) return 0;
        ItemStack left = ItemHandlerHelper.insertItemStacked(target, f.copyWithCount((int) got), false);
        if (!left.isEmpty()) {
            long back = c.insert(left, left.getCount(), false, lunMask);
            if (back < left.getCount()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, left.copyWithCount((int) (left.getCount() - back)));
            }
        }
        return (int) got - left.getCount();
    }

    private void giveBack(Level level, IItemHandler target, ItemStack stack) {
        ItemStack left = ItemHandlerHelper.insertItemStacked(target, stack, false);
        if (!left.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, left);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag f = new CompoundTag();
        ContainerHelper.saveAllItems(f, filter.getItems(), registries);
        tag.put("filter", f);
        tag.putInt("lunMask", lunMask);
        tag.putBoolean("blacklist", blacklist);
        tag.putBoolean("tagMode", tagMode);
        tag.putIntArray("amounts", amounts);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        filter.clearContent();
        lunMask = tag.getInt("lunMask");
        blacklist = tag.getBoolean("blacklist");
        tagMode = tag.getBoolean("tagMode");
        int[] a = tag.getIntArray("amounts");
        for (int i = 0; i < FILTER; i++) amounts[i] = i < a.length ? Math.max(0, Math.min(MAX_AMOUNT, a[i])) : 0;
        if (tag.contains("filter")) ContainerHelper.loadAllItems(tag.getCompound("filter"), filter.getItems(), registries);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new IoBusMenu(containerId, inventory, this);
    }
}
