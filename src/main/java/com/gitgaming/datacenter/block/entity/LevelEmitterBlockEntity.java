package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.block.FilterDeviceBlock;
import com.gitgaming.datacenter.menu.FilterDevice;
import com.gitgaming.datacenter.menu.FilterSettings;
import com.gitgaming.datacenter.menu.IoBusMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.ItemKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Level Emitter: a redstone signal from how many of an item its LUNs hold. "≥ N" (or "< N") turns the signal on;
 * by tag, every item that shares a tag with the filter item counts. Checked every {@link #INTERVAL} ticks; no
 * signal while the network is offline. A SAN host (host "Level Emitter").
 */
public class LevelEmitterBlockEntity extends TerminalBlockEntity implements FilterDevice {
    public static final int INTERVAL = 10;

    private final FilterSettings settings = new FilterSettings(FilterSettings.EMITTER, this::setChanged);
    private long count;

    public LevelEmitterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LEVEL_EMITTER.get(), pos, state);
        settings.setLive(() -> count);
    }

    @Override
    public FilterSettings filterSettings() {
        return settings;
    }

    /** The last count measured. */
    public long count() {
        return count;
    }

    /** How many matching items the network holds right now (-1 while offline). */
    private long measure() {
        ControllerBlockEntity c = getOnlineController();
        ItemStack item = settings.item(0);
        if (c == null) return -1;
        if (item.isEmpty()) return 0;
        if (!settings.tagMode()) return c.count(item, lunMask());
        long n = 0;
        for (Map.Entry<ItemKey, Long> e : c.contents(lunMask()).entrySet()) if (settings.matches(0, e.getKey().stack())) n += e.getValue();
        return n;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LevelEmitterBlockEntity e) {
        if ((level.getGameTime() + pos.hashCode()) % INTERVAL != 0) return;
        long n = e.measure();
        e.count = Math.max(0, n);
        boolean on = n >= 0 && !e.settings.item(0).isEmpty()
                && (e.settings.below() ? n < e.settings.amount(0) : n >= e.settings.amount(0));
        if (state.getValue(FilterDeviceBlock.POWERED) != on) {
            level.setBlock(pos, state.setValue(FilterDeviceBlock.POWERED, on), Block.UPDATE_ALL);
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
        return Component.translatable("block.datacenter.level_emitter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new IoBusMenu(containerId, inventory, this);
    }
}
