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

/**
 * Moves items between the network and the inventory in front of the bus every {@code ioInterval} ticks,
 * up to {@code ioItemsPerOperation} items, within the network's CPU budget.
 * Import: pulls everything (or only the filtered items). Export: pushes the filtered items.
 */
public class IoBusBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FILTER = 9;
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

    private boolean matches(ItemStack stack) {
        for (int i = 0; i < FILTER; i++) {
            if (ItemStack.isSameItem(filter.getItem(i), stack)) return true;
        }
        return false;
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
        for (int slot = 0; slot < target.getSlots() && budget > 0; slot++) {
            ItemStack peek = target.extractItem(slot, budget, true);
            if (peek.isEmpty() || (!all && !matches(peek))) continue;
            int accept = (int) c.insert(peek, peek.getCount(), true, lunMask);
            if (accept <= 0) continue;
            ItemStack taken = target.extractItem(slot, accept, false);
            if (taken.isEmpty()) continue;
            long stored = c.insert(taken, taken.getCount(), false, lunMask);
            budget -= (int) stored;
            if (stored < taken.getCount()) giveBack(level, target, taken.copyWithCount((int) (taken.getCount() - stored)));
        }
    }

    private void export(Level level, ControllerBlockEntity c, IItemHandler target, int budget) {
        for (int i = 0; i < FILTER && budget > 0; i++) {
            ItemStack f = filter.getItem(i);
            if (f.isEmpty()) continue;
            long stored = c.count(f, lunMask);
            if (stored <= 0) continue;
            int want = (int) Math.min(Math.min(budget, stored), f.getMaxStackSize());
            ItemStack rest = ItemHandlerHelper.insertItemStacked(target, f.copyWithCount(want), true);
            int accept = want - rest.getCount();
            if (accept <= 0) continue;
            long got = c.extract(f, accept, false, lunMask);
            if (got <= 0) continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(target, f.copyWithCount((int) got), false);
            budget -= (int) got - left.getCount();
            if (!left.isEmpty()) {
                long back = c.insert(left, left.getCount(), false, lunMask);
                if (back < left.getCount()) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                            worldPosition.getZ() + 0.5, left.copyWithCount((int) (left.getCount() - back)));
                }
            }
        }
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
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        filter.clearContent();
        lunMask = tag.getInt("lunMask");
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
