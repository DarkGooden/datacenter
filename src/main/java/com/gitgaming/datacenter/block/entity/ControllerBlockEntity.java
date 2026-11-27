package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.ControllerBlock;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.NetworkEnergyStorage;
import com.gitgaming.datacenter.storage.NetworkNode;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ControllerBlockEntity extends BlockEntity {
    public static final int MAX_NODES = 4096;
    private static final int RESCAN_TICKS = 20;

    private final NetworkEnergyStorage energy = new NetworkEnergyStorage(capacityFromConfig(), this::setChanged);
    private final List<BlockPos> racks = new ArrayList<>();
    private final List<BlockPos> terminals = new ArrayList<>();
    private boolean online;
    private boolean conflict;
    private int scanCooldown;
    private long lastUsage;

    public ControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONTROLLER.get(), pos, state);
    }

    private static int capacityFromConfig() {
        try {
            return Config.CONTROLLER_CAPACITY.get();
        } catch (IllegalStateException e) {
            return 200_000;
        }
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean hasConflict() {
        return conflict;
    }

    // ---------------------------------------------------------------- ticking

    public static void serverTick(Level level, BlockPos pos, BlockState state, ControllerBlockEntity controller) {
        controller.tickServer(level, state);
    }

    private void tickServer(Level level, BlockState state) {
        long now = level.getGameTime();
        if (--scanCooldown <= 0) {
            scan(level);
            scanCooldown = RESCAN_TICKS;
        }

        long usage = Config.CONTROLLER_IDLE.get();
        for (ServerRackBlockEntity rack : rackEntities()) {
            usage += Config.RACK_IDLE.get() + rack.drivePower();
        }
        lastUsage = usage;

        boolean powered;
        if (conflict) powered = false;
        else if (!Config.REQUIRE_ENERGY.get()) powered = true;
        else powered = energy.consume(usage);
        online = powered;

        for (ServerRackBlockEntity rack : rackEntities()) rack.link(worldPosition, now, powered);
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof TerminalBlockEntity t) t.link(worldPosition, now);
        }

        if (state.getValue(ControllerBlock.ACTIVE) != powered) {
            level.setBlock(worldPosition, state.setValue(ControllerBlock.ACTIVE, powered), Block.UPDATE_ALL);
        }
    }

    /** Flood-fills through connected network nodes to find racks and terminals. */
    private void scan(Level level) {
        racks.clear();
        terminals.clear();
        conflict = false;
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(worldPosition);
        queue.add(worldPosition);
        while (!queue.isEmpty() && visited.size() < MAX_NODES) {
            BlockPos current = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos next = current.relative(d);
                if (visited.contains(next) || !level.isLoaded(next)) continue;
                BlockState s = level.getBlockState(next);
                if (!(s.getBlock() instanceof NetworkNode)) continue;
                visited.add(next);
                if (s.getBlock() instanceof ControllerBlock) {
                    conflict = true;
                    continue;
                }
                BlockEntity be = level.getBlockEntity(next);
                if (be instanceof ServerRackBlockEntity) racks.add(next);
                else if (be instanceof TerminalBlockEntity) terminals.add(next);
                queue.add(next);
            }
        }
    }

    private List<ServerRackBlockEntity> rackEntities() {
        List<ServerRackBlockEntity> list = new ArrayList<>(racks.size());
        if (level == null) return list;
        for (BlockPos p : racks) {
            if (level.getBlockEntity(p) instanceof ServerRackBlockEntity r) list.add(r);
        }
        return list;
    }

    // ---------------------------------------------------------------- storage operations

    private boolean canPayOperation() {
        return !Config.REQUIRE_ENERGY.get() || energy.getEnergyStored() >= Config.OPERATION_COST.get();
    }

    private void payOperation() {
        if (Config.REQUIRE_ENERGY.get()) energy.consume(Config.OPERATION_COST.get());
    }

    /** @return how many items were (or would be) stored. */
    public long insert(ItemStack stack, long amount, boolean simulate) {
        if (!online || stack.isEmpty() || amount <= 0 || !canPayOperation()) return 0;
        // Never nest storage: a drive with items inside cannot be stored in the network.
        if (stack.getItem() instanceof DriveItem && DriveItem.contents(stack).types() > 0) return 0;
        List<ServerRackBlockEntity> rs = rackEntities();
        long done = 0;
        for (int pass = 0; pass < 2 && done < amount; pass++) {
            for (ServerRackBlockEntity rack : rs) {
                done += rack.insert(stack, amount - done, simulate, pass == 0);
                if (done >= amount) break;
            }
        }
        if (done > 0 && !simulate) payOperation();
        return done;
    }

    /** @return how many items were (or would be) removed. */
    public long extract(ItemStack template, long amount, boolean simulate) {
        if (!online || template.isEmpty() || amount <= 0 || !canPayOperation()) return 0;
        long done = 0;
        for (ServerRackBlockEntity rack : rackEntities()) {
            done += rack.extract(template, amount - done, simulate);
            if (done >= amount) break;
        }
        if (done > 0 && !simulate) payOperation();
        return done;
    }

    public long count(ItemStack template) {
        if (!online) return 0;
        long total = 0;
        for (ServerRackBlockEntity rack : rackEntities()) total += rack.count(template);
        return total;
    }

    public List<StoredStack> snapshot() {
        if (!online) return List.of();
        Map<ItemKey, Long> merged = new LinkedHashMap<>();
        for (ServerRackBlockEntity rack : rackEntities()) rack.collect(merged);
        List<StoredStack> list = new ArrayList<>(merged.size());
        merged.forEach((key, count) -> list.add(new StoredStack(key.stack(), count)));
        return list;
    }

    public NetworkStats stats() {
        long used = 0, capacity = 0;
        int types = 0, maxTypes = 0;
        List<ServerRackBlockEntity> rs = rackEntities();
        for (ServerRackBlockEntity rack : rs) {
            long[] info = rack.capacityInfo();
            used += info[0];
            capacity += info[1];
            types += (int) info[2];
            maxTypes += (int) info[3];
        }
        return new NetworkStats(online, used, capacity, types, maxTypes,
                energy.getEnergyStored(), energy.getMaxEnergyStored(), lastUsage, rs.size());
    }

    // ---------------------------------------------------------------- persistence

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energy.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) energy.deserializeNBT(registries, tag.get("energy"));
    }
}
