package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.crafting.CraftJob;
import com.gitgaming.datacenter.menu.FilterDevice;
import com.gitgaming.datacenter.menu.FilterSettings;
import com.gitgaming.datacenter.menu.IoBusMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Stock Keeper: keeps up to 9 items in stock through autocrafting. Every {@link #INTERVAL} ticks, for each item
 * with an amount N and no job for it already queued, if the autocrafting LUNs hold fewer than N, it queues a
 * job for the difference, at most {@link #MAX_REQUEST} items at a time; when the materials are short it queues as
 * much as they allow (the request is halved until it plans). A redstone switch can pause it. It uses the
 * autocrafting engine's LUNs, so it is not a SAN host of its own.
 */
public class StockKeeperBlockEntity extends TerminalBlockEntity implements FilterDevice {
    public static final int INTERVAL = 100, MAX_REQUEST = 1024;

    private final FilterSettings settings = new FilterSettings(FilterSettings.STOCK, this::setChanged);

    public StockKeeperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STOCK_KEEPER.get(), pos, state);
    }

    @Override
    public FilterSettings filterSettings() {
        return settings;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StockKeeperBlockEntity s) {
        if ((level.getGameTime() + pos.hashCode()) % INTERVAL != 0) return;
        ControllerBlockEntity c = s.getOnlineController();
        if (c == null || !c.hasCompute() || !s.settings.redstoneAllows(level, pos)) return;
        for (int i = 0; i < s.settings.size(); i++) {
            ItemStack item = s.settings.item(i);
            int want = s.settings.amount(i);
            if (item.isEmpty() || want <= 0) continue;
            // one job per item at a time: the planner does not reserve the materials of queued jobs, so a second job
            // planned now could count the same materials and then wait forever for them
            boolean queued = false;
            for (CraftJob job : c.getJobs()) {
                if (ItemStack.isSameItem(job.target(), item)) queued = true;
            }
            if (queued) continue;
            long have = c.count(item, c.craftMask());
            if (have >= want) continue;
            if (c.getJobs().size() >= ControllerBlockEntity.MAX_JOBS) return;
            // ask for the whole gap; if the network lacks materials for it, ask for what it can make (halving down)
            for (long amount = Math.min(want - have, MAX_REQUEST); amount >= 1; amount /= 2) {
                int before = c.getJobs().size();
                Component result = c.requestCraft(item.copyWithCount(1), amount);
                com.gitgaming.datacenter.Datacenter.LOGGER.debug("Stock Keeper at {}: {}", pos.toShortString(), result.getString());
                if (c.getJobs().size() > before || c.getJobs().size() >= ControllerBlockEntity.MAX_JOBS) break;
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        settings.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        settings.load(tag, registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.stock_keeper");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new IoBusMenu(containerId, inventory, this);
    }
}
