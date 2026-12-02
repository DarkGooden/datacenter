package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.IoBusBlock;
import com.gitgaming.datacenter.menu.FilterSettings;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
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
public class IoBusBlockEntity extends BlockEntity implements MenuProvider, com.gitgaming.datacenter.menu.FilterDevice {
    public static final int FILTER = 9;
    private static final int LINK_TIMEOUT = 5;

    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;
    /** SAN volumes this host may use (bit i = LUN i). */
    private int lunMask;
    @Nullable
    private FilterSettings settings;

    @Override
    public FilterSettings filterSettings() {
        if (settings == null) settings = new FilterSettings(isExport() ? FilterSettings.EXPORT : FilterSettings.IMPORT, this::setChanged);
        return settings;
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

    public boolean isExport() {
        return getBlockState().getBlock() instanceof IoBusBlock b && b.isExport();
    }

    public void link(BlockPos controller, long now) {
        this.controllerPos = controller;
        this.lastLinkTick = now;
    }

    public boolean isOnline() {
        return controller() != null;
    }

    @Nullable
    private ControllerBlockEntity controller() {
        if (level == null || controllerPos == null || level.getGameTime() - lastLinkTick > LINK_TIMEOUT) return null;
        return level.getBlockEntity(controllerPos) instanceof ControllerBlockEntity c && c.isOnline() ? c : null;
    }

    /** How many items in the inventory match a filter slot. */
    private int countIn(IItemHandler target, int slot) {
        int n = 0;
        for (int s = 0; s < target.getSlots(); s++) {
            ItemStack st = target.getStackInSlot(s);
            if (filterSettings().matches(slot, st)) n += st.getCount();
        }
        return n;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IoBusBlockEntity bus) {
        if (level.getGameTime() % Config.IO_INTERVAL.get() != 0) return;
        ControllerBlockEntity c = bus.controller();
        if (c == null || !bus.filterSettings().redstoneAllows(level, pos)) return;
        Direction facing = state.getValue(IoBusBlock.FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(facing), facing.getOpposite());
        if (target != null) {
            int budget = Config.IO_ITEMS_PER_OP.get();
            if (bus.isExport()) bus.export(level, c, target, budget);
            else bus.importItems(level, c, target, budget);
        }
        IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(facing), facing.getOpposite());
        if (tank != null) {
            IFluidHandler network = new com.gitgaming.datacenter.storage.NetworkFluidHandler(() -> c, bus::lunMask, null);
            int budget = Config.IO_FLUID_PER_OP.get();
            if (bus.isExport()) bus.exportFluids(network, tank, budget);
            else bus.importFluids(network, tank, budget);
        }
    }

    // ---------------------------------------------------------------- fluids (a container in the filter stands for its fluid)

    /** The fluid a filter slot stands for (a bucket or tank item holding it), empty if none. */
    private FluidStack filterFluid(int slot) {
        ItemStack f = filterSettings().item(slot);
        return f.isEmpty() ? FluidStack.EMPTY : FluidUtil.getFluidContained(f).orElse(FluidStack.EMPTY);
    }

    private int fluidMatchIndex(FluidStack fluid) {
        for (int i = 0; i < FILTER; i++) {
            FluidStack f = filterFluid(i);
            if (!f.isEmpty() && FluidStack.isSameFluid(f, fluid)) return i;
        }
        return -1;
    }

    private static int fluidIn(IFluidHandler tank, FluidStack fluid) {
        int n = 0;
        for (int t = 0; t < tank.getTanks(); t++) {
            FluidStack in = tank.getFluidInTank(t);
            if (FluidStack.isSameFluidSameComponents(in, fluid)) n += in.getAmount();
        }
        return n;
    }

    /** Pulls fluids from the tank in front: all with an empty filter, else those of the filter's containers (or the others, in a blacklist). */
    private void importFluids(IFluidHandler network, IFluidHandler tank, int budget) {
        FilterSettings f = filterSettings();
        boolean all = f.isEmpty();
        for (int t = 0; t < tank.getTanks() && budget > 0; t++) {
            FluidStack in = tank.getFluidInTank(t);
            if (in.isEmpty()) continue;
            int idx = all ? -1 : fluidMatchIndex(in);
            if (!all && (f.blacklist() ? idx >= 0 : idx < 0)) continue;
            int want = Math.min(budget, in.getAmount());
            if (idx >= 0 && !f.blacklist() && f.amount(idx) > 0) want = Math.min(want, fluidIn(tank, in) - f.amount(idx));
            if (want <= 0) continue;
            FluidStack can = tank.drain(in.copyWithAmount(want), IFluidHandler.FluidAction.SIMULATE);
            int accept = can.isEmpty() ? 0 : network.fill(can, IFluidHandler.FluidAction.SIMULATE);
            if (accept <= 0) continue;
            FluidStack got = tank.drain(in.copyWithAmount(accept), IFluidHandler.FluidAction.EXECUTE);
            if (got.isEmpty()) continue;
            int stored = network.fill(got, IFluidHandler.FluidAction.EXECUTE);
            budget -= stored;
            if (stored < got.getAmount()) tank.fill(got.copyWithAmount(got.getAmount() - stored), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Pushes the fluids of the filter's containers into the tank in front (up to the slot's amount in mB, if set). */
    private void exportFluids(IFluidHandler network, IFluidHandler tank, int budget) {
        FilterSettings fs = filterSettings();
        for (int i = 0; i < FILTER && budget > 0; i++) {
            FluidStack f = filterFluid(i);
            if (f.isEmpty()) continue;
            int want = budget;
            if (fs.amount(i) > 0) want = Math.min(want, fs.amount(i) - fluidIn(tank, f));
            if (want <= 0) continue;
            FluidStack can = network.drain(f.copyWithAmount(want), IFluidHandler.FluidAction.SIMULATE);
            int accept = can.isEmpty() ? 0 : tank.fill(can, IFluidHandler.FluidAction.SIMULATE);
            if (accept <= 0) continue;
            FluidStack got = network.drain(f.copyWithAmount(accept), IFluidHandler.FluidAction.EXECUTE);
            if (got.isEmpty()) continue;
            int put = tank.fill(got, IFluidHandler.FluidAction.EXECUTE);
            budget -= put;
            if (put < got.getAmount()) network.fill(got.copyWithAmount(got.getAmount() - put), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void importItems(Level level, ControllerBlockEntity c, IItemHandler target, int budget) {
        FilterSettings f = filterSettings();
        boolean all = f.isEmpty();
        boolean blacklist = f.blacklist();
        // whitelist with amounts: how many of each filter slot may still leave the inventory
        int[] spare = new int[FILTER];
        java.util.Arrays.fill(spare, Integer.MAX_VALUE);
        if (!all && !blacklist) {
            for (int i = 0; i < FILTER; i++) if (f.amount(i) > 0) spare[i] = Math.max(0, countIn(target, i) - f.amount(i));
        }
        for (int slot = 0; slot < target.getSlots() && budget > 0; slot++) {
            ItemStack peek = target.extractItem(slot, budget, true);
            if (peek.isEmpty()) continue;
            int idx = all ? -1 : f.matchIndex(peek);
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
        FilterSettings fs = filterSettings();
        java.util.Map<com.gitgaming.datacenter.storage.ItemKey, Long> contents = null;
        for (int i = 0; i < FILTER && budget > 0; i++) {
            ItemStack filterItem = fs.item(i);
            if (filterItem.isEmpty()) continue;
            List<ItemStack> candidates = new java.util.ArrayList<>();
            if (fs.tagMode()) {
                if (contents == null) contents = c.contents(lunMask);
                for (var key : contents.keySet()) if (fs.matches(i, key.stack())) candidates.add(key.stack());
            } else {
                candidates.add(filterItem);
            }
            int room = fs.amount(i) > 0 ? fs.amount(i) - countIn(target, i) : Integer.MAX_VALUE;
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
        filterSettings().save(tag, registries);
        tag.putInt("lunMask", lunMask);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lunMask = tag.getInt("lunMask");
        filterSettings().load(tag, registries);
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
