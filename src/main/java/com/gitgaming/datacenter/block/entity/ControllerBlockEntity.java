package com.gitgaming.datacenter.block.entity;


import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.ControllerBlock;
import com.gitgaming.datacenter.block.MachineInterfaceBlock;
import com.gitgaming.datacenter.cloud.CloudChunks;
import com.gitgaming.datacenter.cloud.CloudGatewayBlockEntity;
import com.gitgaming.datacenter.crafting.CraftJob;
import com.gitgaming.datacenter.crafting.CraftStock;
import com.gitgaming.datacenter.crafting.CraftingEngine;
import com.gitgaming.datacenter.crafting.MachineSite;
import com.gitgaming.datacenter.crafting.RecipeIndex;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.Nesting;
import com.gitgaming.datacenter.storage.NetworkEnergyStorage;
import com.gitgaming.datacenter.storage.NetworkNode;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.gitgaming.datacenter.storage.StorageProvider;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Network brain. Besides power and discovery it now runs the "compute" side of the datacenter:
 * <ul>
 *   <li><b>CPU</b>: the booted servers' cores give an item budget per tick for every transfer;</li>
 *   <li><b>RAM</b>: an LRU cache of item types (cheaper, cooler operations), the number of terminals served at
 *   full speed, and the maximum size of autocrafting jobs;</li>
 *   <li><b>autocrafting</b>: queued jobs run a number of crafts per tick that depends on the cores.</li>
 * </ul>
 */
public class ControllerBlockEntity extends BlockEntity {
    public static final int MAX_NODES = 4096;
    public static final int MAX_JOBS = CraftingEngine.MAX_JOBS;
    /** Scan again at most this often after a network block changed, and at least this often anyway. */
    private static final int RESCAN_MIN_TICKS = 5, RESCAN_MAX_TICKS = 100;
    private static final int SESSION_TIMEOUT = 40;

    private final NetworkEnergyStorage energy = new NetworkEnergyStorage(capacityFromConfig(), this::setChanged);
    private final List<BlockPos> racks = new ArrayList<>();
    private final List<BlockPos> terminals = new ArrayList<>();
    private final List<BlockPos> displays = new ArrayList<>();
    private final List<BlockPos> buses = new ArrayList<>();
    private final List<BlockPos> libraries = new ArrayList<>();
    private final List<BlockPos> arrays = new ArrayList<>();
    private final List<BlockPos> furnaces = new ArrayList<>();
    /** Processing machines on Machine Interfaces: this mod's machines and other mods' (craftMachines config). */
    private final List<MachineSite> machineSites = new ArrayList<>();
    private final List<BlockPos> consoles = new ArrayList<>();
    /** Fibre cables of the network (at most MAX_CABLES), where a fiber_cut incident can strike. */
    private final List<BlockPos> cables = new ArrayList<>();
    private static final int MAX_CABLES = 4096;
    private final com.gitgaming.datacenter.incident.Outages outages = new com.gitgaming.datacenter.incident.Outages(this);
    /** SAN: names of the 8 volumes and the LUNs the autocrafting engine may use. */
    private final String[] lunNames = new String[StorageProvider.LUNS];
    private int craftMask;
    private boolean online;
    /** Ran out of FE: stays off until the buffer holds restartReserveTicks of usage again. */
    private boolean brownout;
    /** Chunks this network keeps loaded while it has a Cloud Gateway (ChunkPos longs). */
    private final Set<Long> cloudChunks = new HashSet<>();
    private boolean conflict;
    private int sinceScan = Integer.MAX_VALUE / 2;
    private long seenGeneration = -1;
    private long lastUsage;

    // compute
    private double cores;
    /** Cores of every running server (storage nodes included): the I/O budget. */
    private double ioCores;
    private double gpuCrafts;
    private int ramGb;
    private int servers;
    private long budget;
    private double cpuLoad;
    private long movedThisTick;
    private final LinkedHashMap<ItemKey, Boolean> cache = new LinkedHashMap<>(64, 0.75f, true);
    private double cacheHitRate;
    /** Open terminal menus in the order they connected, with the tick they were last seen. */
    private final LinkedHashMap<Object, Long> sessions = new LinkedHashMap<>();
    private final CraftingEngine crafting = new CraftingEngine(this);
    /** FE/t of the cooling devices around this controller (PUE metric). */
    private long facilityUsage;
    private final com.gitgaming.datacenter.security.NetworkAccess access = new com.gitgaming.datacenter.security.NetworkAccess();
    // DataCoin: the network's balance (thousandths of a coin), the quarters of the GPUs that mine, and the fraction mined
    private long cryptoBalance;
    private int miningShare;
    private double miningCarry;
    /** Game time until which cloud cores rented with DataCoin are added. */
    private long cloudUntil;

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

    /** Share of the CPU budget used, smoothed (0..1). */
    public double cpuLoad() {
        return cpuLoad;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean hasConflict() {
        return conflict;
    }

    /** Owner and members of this network. Change it through the methods below so the change is saved. */
    public com.gitgaming.datacenter.security.NetworkAccess getAccess() {
        return access;
    }

    public void setOwner(@org.jetbrains.annotations.Nullable java.util.UUID id, String name) {
        access.setOwner(id, name);
        setChanged();
    }

    public boolean addMember(java.util.UUID id, String name) {
        boolean added = access.addMember(id, name);
        if (added) setChanged();
        return added;
    }

    @org.jetbrains.annotations.Nullable
    public java.util.UUID removeMember(String name) {
        java.util.UUID id = access.removeMember(name);
        if (id != null) setChanged();
        return id;
    }

    /** May this player add or remove members? The owner, an operator, or anyone while the network has no owner. */
    public boolean canManage(net.minecraft.world.entity.player.Player player) {
        return !access.hasOwner() || access.isOwner(player.getUUID()) || player.hasPermissions(2);
    }

    // ---------------------------------------------------------------- ticking

    public static void serverTick(Level level, BlockPos pos, BlockState state, ControllerBlockEntity controller) {
        controller.tickServer(level, state);
    }

    private void tickServer(Level level, BlockState state) {
        long now = level.getGameTime();
        sinceScan++;
        long generation = com.gitgaming.datacenter.storage.NetworkChanges.generation();
        if ((generation != seenGeneration && sinceScan >= RESCAN_MIN_TICKS) || sinceScan >= RESCAN_MAX_TICKS) {
            seenGeneration = generation;
            sinceScan = 0;
            scan(level);
        }

        List<ServerRackBlockEntity> rs = rackEntities();
        long usage = Config.CONTROLLER_IDLE.get();
        for (ServerRackBlockEntity rack : rs) usage += Config.RACK_IDLE.get() + rack.serverPower();
        List<TapeLibraryBlockEntity> libs = libraryEntities();
        usage += (long) libs.size() * Config.TAPE_USAGE.get();
        List<StorageArrayBlockEntity> arr = arrayEntities();
        for (StorageArrayBlockEntity a : arr) usage += a.power();
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof com.gitgaming.datacenter.cloud.CloudGatewayBlockEntity) usage += Config.CLOUD_GATEWAY_USAGE.get();
        }
        lastUsage = usage;
        if (now % 20 == 0) facilityUsage = com.gitgaming.datacenter.power.FacilityMeter.near(level, worldPosition, Config.PUE_RADIUS.get());

        if (now % 20 == 0 && level instanceof net.minecraft.server.level.ServerLevel sl) outages.second(sl, now);
        energy.setFault(outages.gridFault());

        boolean powered;
        if (conflict) powered = false;
        else if (!Config.REQUIRE_ENERGY.get()) powered = true;
        else {
            long reserve = Math.min(energy.getMaxEnergyStored(), usage * Config.RESTART_RESERVE.get());
            if (brownout && energy.getEnergyStored() >= reserve) brownout = false;
            powered = !brownout && energy.consume(usage);
            if (!powered) {
                // only a network that was up can black out (not one just built with no power yet)
                if (!brownout && online) com.gitgaming.datacenter.incident.Incidents.report(level, worldPosition, this, com.gitgaming.datacenter.incident.Incidents.BLACKOUT);
                brownout = true;
            }
        }
        online = powered;

        double heatWave = outages.ambientBonus();
        for (ServerRackBlockEntity rack : rs) {
            rack.setAmbientBonus(heatWave);
            rack.link(worldPosition, now, powered);
            rack.setMiningLoad(powered ? miningShare / 4.0 : 0, now);
        }
        for (TapeLibraryBlockEntity lib : libs) lib.link(worldPosition, now, powered);
        for (StorageArrayBlockEntity a : arr) {
            a.setAmbientBonus(heatWave);
            a.link(worldPosition, now, powered);
        }
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof TerminalBlockEntity t) t.link(worldPosition, now);
        }
        for (BlockPos p : displays) {
            if (level.getBlockEntity(p) instanceof NocDisplayBlockEntity d) d.link(worldPosition, now);
        }
        for (BlockPos p : buses) {
            if (level.getBlockEntity(p) instanceof IoBusBlockEntity b) b.link(worldPosition, now);
        }
        for (BlockPos p : consoles) {
            if (level.getBlockEntity(p) instanceof com.gitgaming.datacenter.san.SanConsoleBlockEntity s) s.link(worldPosition, now);
        }

        // compute resources of the booted servers
        double c = 0, gpu = 0, io = 0;
        int ram = 0, srv = 0;
        for (ServerRackBlockEntity rack : rs) {
            c += rack.computeCores();
            io += rack.ioCores();
            gpu += rack.computeGpuCrafts();
            ram += rack.computeRam();
            srv += rack.canRead() ? rack.bootedServers() : 0;
        }
        cores = c;
        gpuCrafts = gpu;
        ramGb = ram;
        servers = srv;
        ioCores = io;
        long fullBudget = Math.round(io * Config.ITEMS_PER_CORE.get());
        cpuLoad = cpuLoad * 0.95 + 0.05 * (fullBudget == 0 ? 0 : Math.min(1.0, movedThisTick / (double) fullBudget));
        movedThisTick = 0;
        budget = fullBudget;
        trimCache();
        sessions.values().removeIf(seen -> now - seen > SESSION_TIMEOUT);

        if (online) crafting.tick(level);
        if (online && now % 20 == 0) mine(level);

        if (state.getValue(ControllerBlock.ACTIVE) != powered) {
            level.setBlock(worldPosition, state.setValue(ControllerBlock.ACTIVE, powered), Block.UPDATE_ALL);
            com.gitgaming.datacenter.registry.ModSounds.play(level, worldPosition, powered
                    ? com.gitgaming.datacenter.registry.ModSounds.NETWORK_ONLINE : com.gitgaming.datacenter.registry.ModSounds.NETWORK_OFFLINE, 0.6f);
        }
    }

    /** Flood-fills through connected network nodes to find racks, terminals and displays. */
    private void scan(Level level) {
        racks.clear();
        terminals.clear();
        displays.clear();
        buses.clear();
        furnaces.clear();
        machineSites.clear();
        consoles.clear();
        libraries.clear();
        arrays.clear();
        cables.clear();
        conflict = false;
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(worldPosition);
        queue.add(worldPosition);
        Set<Long> nodeChunks = new HashSet<>();
        nodeChunks.add(ChunkPos.asLong(worldPosition));
        boolean gateway = false;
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
                if (s.getBlock() instanceof com.gitgaming.datacenter.block.FiberCableBlock && cables.size() < MAX_CABLES) cables.add(next);
                BlockEntity be = level.getBlockEntity(next);
                if (be instanceof com.gitgaming.datacenter.cloud.CloudTerminalBlockEntity) continue; // reached through its gateway
                nodeChunks.add(ChunkPos.asLong(next));
                if (be instanceof CloudGatewayBlockEntity) gateway = true;
                if (be instanceof ServerRackBlockEntity) racks.add(next);
                else if (be instanceof TerminalBlockEntity) terminals.add(next);
                else if (be instanceof NocDisplayBlockEntity) displays.add(next);
                else if (be instanceof IoBusBlockEntity) buses.add(next);
                else if (be instanceof TapeLibraryBlockEntity) libraries.add(next);
                else if (be instanceof StorageArrayBlockEntity) arrays.add(next);
                else if (be instanceof com.gitgaming.datacenter.san.SanConsoleBlockEntity) consoles.add(next);
                if (s.getBlock() instanceof MachineInterfaceBlock) {
                    for (Direction md : Direction.values()) {
                        BlockPos mp = next.relative(md);
                        BlockEntity mbe = level.getBlockEntity(mp);
                        if (mbe instanceof AbstractFurnaceBlockEntity) {
                            if (!furnaces.contains(mp)) furnaces.add(mp);
                        } else if (mbe != null && !(level.getBlockState(mp).getBlock() instanceof NetworkNode)
                                && (mbe instanceof com.gitgaming.datacenter.machine.MachineBlockEntity
                                || Config.craftMachines().containsKey(net.minecraft.core.registries.BuiltInRegistries.BLOCK
                                .getKey(level.getBlockState(mp).getBlock())))
                                && machineSites.stream().noneMatch(m -> m.pos().equals(mp))) {
                            machineSites.add(new MachineSite(mp, md.getOpposite()));
                        }
                    }
                }
                queue.add(next);
            }
        }
        entityTick = Long.MIN_VALUE;
        updateCloudChunks(level, gateway, nodeChunks);
    }

    /**
     * A network with a Cloud Gateway keeps the chunks of all its devices loaded, so Cloud Terminals reach it while
     * nobody is near. Chunks seen holding devices are remembered: one that is not loaded right now cannot be
     * checked, so its ticket stays until it loads and turns out to hold nothing of this network.
     */
    private void updateCloudChunks(Level level, boolean gateway, Set<Long> nodeChunks) {
        if (!(level instanceof ServerLevel sl)) return;
        Set<Long> wanted = new HashSet<>();
        if (gateway && Config.CLOUD_CHUNK_LOAD.get()) {
            wanted.addAll(nodeChunks);
            for (long c : cloudChunks) {
                if (!sl.hasChunk(ChunkPos.getX(c), ChunkPos.getZ(c))) wanted.add(c);
            }
        }
        if (wanted.equals(cloudChunks)) return;
        for (long c : wanted) {
            if (!cloudChunks.contains(c)) CloudChunks.TICKETS.forceChunk(sl, worldPosition, ChunkPos.getX(c), ChunkPos.getZ(c), true, false);
        }
        for (long c : cloudChunks) {
            if (!wanted.contains(c)) CloudChunks.TICKETS.forceChunk(sl, worldPosition, ChunkPos.getX(c), ChunkPos.getZ(c), false, false);
        }
        cloudChunks.clear();
        cloudChunks.addAll(wanted);
        setChanged();
    }

    /** The controller is being removed: its network no longer keeps any chunk loaded. */
    public void releaseCloudChunks() {
        if (level instanceof ServerLevel sl) {
            for (long c : cloudChunks) CloudChunks.TICKETS.forceChunk(sl, worldPosition, ChunkPos.getX(c), ChunkPos.getZ(c), false, false);
        }
        cloudChunks.clear();
    }

    // The storage devices of the network, looked up once per tick instead of once per operation.
    private long entityTick = Long.MIN_VALUE;
    private List<ServerRackBlockEntity> rackCache = List.of();
    private List<StorageArrayBlockEntity> arrayCache = List.of();
    private List<TapeLibraryBlockEntity> libraryCache = List.of();
    private List<StorageProvider> hotCache = List.of();
    private List<StorageProvider> providerCache = List.of();

    private void refreshEntities() {
        if (level == null) return;
        long now = level.getGameTime();
        if (now == entityTick && !cacheStale()) return;
        entityTick = now;
        List<ServerRackBlockEntity> rs = new ArrayList<>(racks.size());
        for (BlockPos p : racks) if (level.getBlockEntity(p) instanceof ServerRackBlockEntity r) rs.add(r);
        List<StorageArrayBlockEntity> as = new ArrayList<>(arrays.size());
        for (BlockPos p : arrays) if (level.getBlockEntity(p) instanceof StorageArrayBlockEntity x) as.add(x);
        List<TapeLibraryBlockEntity> ls = new ArrayList<>(libraries.size());
        for (BlockPos p : libraries) if (level.getBlockEntity(p) instanceof TapeLibraryBlockEntity t) ls.add(t);
        List<StorageProvider> hot = new ArrayList<>(rs.size() + as.size());
        hot.addAll(rs);
        hot.addAll(as);
        List<StorageProvider> all = new ArrayList<>(hot.size() + ls.size());
        all.addAll(hot);
        all.addAll(ls);
        rackCache = Collections.unmodifiableList(rs);
        arrayCache = Collections.unmodifiableList(as);
        libraryCache = Collections.unmodifiableList(ls);
        hotCache = Collections.unmodifiableList(hot);
        providerCache = Collections.unmodifiableList(all);
    }

    /** A device broken since the lookup (same tick) must not be used again. */
    private boolean cacheStale() {
        for (BlockEntity be : rackCache) if (be.isRemoved()) return true;
        for (BlockEntity be : arrayCache) if (be.isRemoved()) return true;
        for (BlockEntity be : libraryCache) if (be.isRemoved()) return true;
        return false;
    }

    private List<TapeLibraryBlockEntity> libraryEntities() {
        refreshEntities();
        return libraryCache;
    }

    private List<StorageArrayBlockEntity> arrayEntities() {
        refreshEntities();
        return arrayCache;
    }

    /** Hot storage (racks and storage arrays). */
    private List<StorageProvider> hotStorage() {
        refreshEntities();
        return hotCache;
    }

    /** Hot storage (racks, arrays) first, then cold storage (tape libraries). */
    private List<StorageProvider> providers() {
        refreshEntities();
        return providerCache;
    }

    private List<ServerRackBlockEntity> rackEntities() {
        refreshEntities();
        return rackCache;
    }

    // ---------------------------------------------------------------- RAM: cache and sessions

    private int cacheCapacity() {
        return (int) Math.floor(ramGb * Config.CACHE_TYPES_PER_GB.get());
    }

    private void trimCache() {
        int cap = cacheCapacity();
        Iterator<ItemKey> it = cache.keySet().iterator();
        while (cache.size() > cap && it.hasNext()) {
            it.next();
            it.remove();
        }
    }

    /** Looks the item up in the cache (counting the hit/miss) and makes it the most recently used. */
    private boolean touchCache(ItemStack stack) {
        int cap = cacheCapacity();
        if (cap <= 0) return false;
        ItemKey key = new ItemKey(stack.copyWithCount(1));
        boolean hit = cache.get(key) != null;
        cacheHitRate = cacheHitRate * 0.98 + (hit ? 0.02 : 0.0);
        if (!hit) {
            cache.put(key, Boolean.TRUE);
            trimCache();
        }
        return hit;
    }

    /**
     * Called every tick by open terminal menus. The first {@code RAM / gbPerSession} terminals (at least one)
     * are served at full speed; the others are "busy" and refresh slowly.
     */
    public boolean sessionAllowed(Object menu) {
        long now = level == null ? 0 : level.getGameTime();
        if (!sessions.containsKey(menu)) sessions.put(menu, now);
        else sessions.replace(menu, now);
        int allowed = Math.max(1, ramGb / Config.GB_PER_SESSION.get());
        int rank = 0;
        for (Object o : sessions.keySet()) {
            if (o == menu) return rank < allowed;
            rank++;
        }
        return true;
    }

    // ---------------------------------------------------------------- storage operations

    private long operationCost(boolean cached) {
        long cost = Config.OPERATION_COST.get();
        return cached ? cost / 4 : cost;
    }

    public boolean canPay(long cost) {
        return !Config.REQUIRE_ENERGY.get() || energy.getEnergyStored() >= cost;
    }

    public void pay(long cost) {
        if (Config.REQUIRE_ENERGY.get()) energy.consume(cost);
    }

    /** True if the network has at least one compute server (COMPUTE or HYPERVISOR OS) for autocrafting. */
    /** Charges a Cloud Terminal round trip; false when the network cannot pay it. */
    public boolean payCloud(long fe) {
        if (!Config.REQUIRE_ENERGY.get() || fe <= 0) return true;
        if (!canPay(fe)) return false;
        pay(fe);
        return true;
    }

    public boolean hasCompute() {
        return cores() > 0;
    }

    /** The mask actually applied: everything when SAN mapping is disabled in the config. */
    private static int effective(int mask) {
        return Config.SAN_REQUIRE_MAPPING.get() ? mask : StorageProvider.ALL;
    }

    /** LUNs the autocrafting engine reads from and writes to. */
    public int craftMask() {
        return effective(craftMask);
    }

    /** @return how many items were (or would be) stored on the host's LUNs. Limited by this tick's CPU budget. */
    public long insert(ItemStack stack, long amount, boolean simulate, int mask) {
        if (Nesting.holdsStorage(stack)) return 0;
        amount = Math.min(amount, com.gitgaming.datacenter.storage.FluidUnits.allowance(stack, budget));
        if (amount <= 0) return 0;
        long done = insertInternal(stack, amount, simulate, effective(mask));
        if (!simulate) {
            long units = com.gitgaming.datacenter.storage.FluidUnits.units(stack, done);
            budget -= units;
            movedThisTick += units;
        }
        return done;
    }

    /** @return how many items were (or would be) removed from the host's LUNs. Limited by this tick's CPU budget. */
    public long extract(ItemStack template, long amount, boolean simulate, int mask) {
        amount = Math.min(amount, com.gitgaming.datacenter.storage.FluidUnits.allowance(template, budget));
        if (amount <= 0) return 0;
        long done = extractInternal(template, amount, simulate, effective(mask));
        if (!simulate) {
            long units = com.gitgaming.datacenter.storage.FluidUnits.units(template, done);
            budget -= units;
            movedThisTick += units;
        }
        return done;
    }

    private long insertInternal(ItemStack stack, long amount, boolean simulate, int mask) {
        if (!online || stack.isEmpty() || amount <= 0) return 0;
        boolean cached = !simulate && touchCache(stack);
        if (!canPay(operationCost(cached))) return 0;
        long done = 0;
        List<List<? extends StorageProvider>> tiers = List.of(hotStorage(), libraryEntities());
        for (List<? extends StorageProvider> tier : tiers) {
            for (int pass = 0; pass < 2 && done < amount; pass++) {
                for (StorageProvider p : tier) {
                    done += p.insert(stack, amount - done, simulate, pass == 0, cached, mask);
                    if (done >= amount) break;
                }
            }
        }
        if (done > 0 && !simulate) pay(operationCost(cached));
        return done;
    }

    private long extractInternal(ItemStack template, long amount, boolean simulate, int mask) {
        if (!online || template.isEmpty() || amount <= 0) return 0;
        boolean cached = !simulate && touchCache(template);
        if (!canPay(operationCost(cached))) return 0;
        long done = 0;
        for (StorageProvider p : providers()) {
            done += p.extract(template, amount - done, simulate, cached, mask);
            if (done >= amount) break;
        }
        if (done > 0 && !simulate) pay(operationCost(cached));
        return done;
    }

    public long count(ItemStack template, int mask) {
        if (!online) return 0;
        long total = 0;
        for (StorageProvider p : providers()) total += p.count(template, effective(mask));
        return total;
    }

    /**
     * Autocrafting stock: what the crafting LUNs hold, minus the stacks crafting must never consume (enchanted,
     * damaged, renamed, filled... see {@link CraftStock}).
     */
    public Map<ItemKey, Long> craftStock() {
        Map<ItemKey, Long> stock = merged(craftMask());
        stock.keySet().removeIf(k -> !CraftStock.plain(k.stack()));
        return stock;
    }

    private Map<ItemKey, Long> merged(int mask) {
        Map<ItemKey, Long> merged = new LinkedHashMap<>();
        if (!online) return merged;
        for (StorageProvider p : providers()) p.collect(merged, mask);
        return merged;
    }

    /** Contents of the host's LUNs. */
    public Map<ItemKey, Long> contents(int mask) {
        return merged(effective(mask));
    }

    public NetworkStats stats() {
        long used = 0, capacity = 0;
        int types = 0, maxTypes = 0;
        double maxTemp = -1000;
        List<ServerRackBlockEntity> rs = rackEntities();
        for (StorageArrayBlockEntity a : arrayEntities()) {
            long[] info = a.capacityInfo();
            used += info[0];
            capacity += info[1];
            types += (int) info[2];
            maxTypes += (int) info[3];
            maxTemp = Math.max(maxTemp, a.getTemperature());
        }
        for (TapeLibraryBlockEntity lib : libraryEntities()) {
            long[] info = lib.capacityInfo();
            used += info[0];
            capacity += info[1];
            types += (int) info[2];
            maxTypes += (int) info[3];
        }
        for (ServerRackBlockEntity rack : rs) {
            long[] info = rack.capacityInfo();
            used += info[0];
            capacity += info[1];
            types += (int) info[2];
            maxTypes += (int) info[3];
            maxTemp = Math.max(maxTemp, rack.getTemperature());
        }
        List<CraftJob> jobs = crafting.getJobs();
        CraftJob job = jobs.isEmpty() ? null : jobs.get(0);
        return new NetworkStats(online, used, capacity, types, maxTypes,
                energy.getEnergyStored(), energy.getMaxEnergyStored(), lastUsage, rs.size(),
                servers, (int) Math.round(cores()), ramGb, (int) Math.round(cacheHitRate * 100),
                (int) Math.round(cpuLoad * 100), jobs.size(), job == null ? 0 : job.progressPercent(),
                (int) Math.round(maxTemp < -999 ? ServerRackBlockEntity.AMBIENT : maxTemp), facilityUsage, pue100());
    }

    /** Power usage effectiveness × 100: (IT + facility) / IT. 0 when nothing draws power. */
    public int pue100() {
        return lastUsage <= 0 ? 0 : (int) Math.round(100.0 * (lastUsage + facilityUsage) / lastUsage);
    }

    // ---------------------------------------------------------------- SAN

    public String lunName(int lun) {
        return lunNames[lun] == null ? "LUN " + lun : lunNames[lun];
    }

    /** Everything the SAN console shows. */
    public com.gitgaming.datacenter.san.SanState sanState() {
        List<com.gitgaming.datacenter.san.SanState.Device> devices = new ArrayList<>();
        List<com.gitgaming.datacenter.san.SanState.Device> servers = new ArrayList<>();
        for (ServerRackBlockEntity rack : rackEntities()) {
            for (int s = 0; s < ServerRackBlockEntity.SLOTS; s++) {
                if (!rack.hasServer(s) || !rack.isStorageServer(s)) continue;
                long[] info = rack.serverCapacity(s);
                servers.add(new com.gitgaming.datacenter.san.SanState.Device(com.gitgaming.datacenter.san.SanState.DEV_SERVER,
                        rack.getBlockPos(), s, rack.lun(s), info[0], info[1], rack.chassis(s).label));
            }
        }
        for (StorageArrayBlockEntity a : arrayEntities()) {
            long[] info = a.capacityInfo();
            devices.add(new com.gitgaming.datacenter.san.SanState.Device(com.gitgaming.datacenter.san.SanState.DEV_ARRAY,
                    a.getBlockPos(), -1, a.lun(), info[0], info[1], a.raidLabel()));
        }
        for (TapeLibraryBlockEntity t : libraryEntities()) {
            long[] info = t.capacityInfo();
            devices.add(new com.gitgaming.datacenter.san.SanState.Device(com.gitgaming.datacenter.san.SanState.DEV_TAPE,
                    t.getBlockPos(), -1, t.lun(), info[0], info[1], "LTO"));
        }
        devices.addAll(servers); // arrays and libraries first: a rack can list up to 8 servers
        List<com.gitgaming.datacenter.san.SanState.Host> hosts = new ArrayList<>();
        hosts.add(new com.gitgaming.datacenter.san.SanState.Host(com.gitgaming.datacenter.san.SanState.HOST_CRAFTING, worldPosition, craftMask));
        if (level != null) {
            for (BlockPos p : terminals) {
                if (level.getBlockEntity(p) instanceof TerminalBlockEntity t && !(t instanceof StockKeeperBlockEntity)
                        && !(t instanceof PatternProviderBlockEntity) && !(t instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity)
                        && !(t instanceof com.gitgaming.datacenter.crypto.CryptoConsoleBlockEntity)) {
                    int kind = t instanceof CloudGatewayBlockEntity ? com.gitgaming.datacenter.san.SanState.HOST_CLOUD
                            : t instanceof AccessPortBlockEntity ? com.gitgaming.datacenter.san.SanState.HOST_PORT
                            : t instanceof LevelEmitterBlockEntity ? com.gitgaming.datacenter.san.SanState.HOST_EMITTER
                            : com.gitgaming.datacenter.san.SanState.HOST_TERMINAL;
                    hosts.add(new com.gitgaming.datacenter.san.SanState.Host(kind, p, t.lunMask()));
                }
            }
            for (BlockPos p : buses) {
                if (level.getBlockEntity(p) instanceof IoBusBlockEntity b) {
                    hosts.add(new com.gitgaming.datacenter.san.SanState.Host(b.isExport() ? com.gitgaming.datacenter.san.SanState.HOST_EXPORT
                            : com.gitgaming.datacenter.san.SanState.HOST_IMPORT, p, b.lunMask()));
                }
            }
        }
        List<com.gitgaming.datacenter.san.SanState.Lun> luns = new ArrayList<>();
        for (int i = 0; i < StorageProvider.LUNS; i++) {
            long used = 0, cap = 0;
            int devs = 0, hs = 0;
            for (var d : devices) {
                if (d.lun() == i) {
                    used += d.used();
                    cap += d.capacity();
                    devs++;
                }
            }
            for (var h : hosts) if ((h.mask() & (1 << i)) != 0) hs++;
            luns.add(new com.gitgaming.datacenter.san.SanState.Lun(lunName(i), used, cap, devs, hs));
        }
        return new com.gitgaming.datacenter.san.SanState(luns, devices, hosts, Config.SAN_REQUIRE_MAPPING.get(),
                com.gitgaming.datacenter.san.SanState.Access.NONE);
    }

    /** Assigns a storage device (rack server slot, array or tape library) to a LUN (-1 = unassigned). */
    public void sanSetDeviceLun(BlockPos pos, int slot, int lun) {
        if (level == null || lun < -1 || lun >= StorageProvider.LUNS) return;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof ServerRackBlockEntity r && racks.contains(pos) && slot >= 0 && slot < ServerRackBlockEntity.SLOTS) r.setLun(slot, lun);
        else if (be instanceof StorageArrayBlockEntity a && arrays.contains(pos)) a.setLun(lun);
        else if (be instanceof TapeLibraryBlockEntity t && libraries.contains(pos)) t.setLun(lun);
    }

    /** Toggles one LUN in a host's mask. */
    public void sanToggleHost(int kind, BlockPos pos, int lun) {
        if (level == null || lun < 0 || lun >= StorageProvider.LUNS) return;
        int bit = 1 << lun;
        if (kind == com.gitgaming.datacenter.san.SanState.HOST_CRAFTING && pos.equals(worldPosition)) {
            craftMask ^= bit;
            setChanged();
        } else if (level.getBlockEntity(pos) instanceof TerminalBlockEntity t && terminals.contains(pos)) {
            t.setLunMask(t.lunMask() ^ bit);
        } else if (level.getBlockEntity(pos) instanceof IoBusBlockEntity b && buses.contains(pos)) {
            b.setLunMask(b.lunMask() ^ bit);
        }
    }

    public void sanRename(int lun, String name) {
        if (lun < 0 || lun >= StorageProvider.LUNS) return;
        String n = name == null ? "" : name.strip();
        if (n.length() > 24) n = n.substring(0, 24);
        lunNames[lun] = n.isEmpty() ? null : n;
        setChanged();
    }

    // ---------------------------------------------------------------- autocrafting (see CraftingEngine)

    public CraftingEngine crafting() {
        return crafting;
    }

    public List<CraftJob> getJobs() {
        return crafting.getJobs();
    }

    public Component requestCraft(ItemStack target, long amount) {
        return crafting.requestCraft(target, amount);
    }

    public void cancelJobs() {
        crafting.cancelJobs();
    }

    public boolean cancelJob(int index, ItemStack target) {
        return crafting.cancelJob(index, target);
    }

    public List<com.gitgaming.datacenter.crafting.JobView> jobViews() {
        return crafting.jobViews();
    }

    public static RecipeType<?> machineType(AbstractFurnaceBlockEntity f) {
        return CraftingEngine.machineType(f);
    }

    public int furnaceCount() {
        return furnaces.size();
    }

    public int machineCount() {
        return machineSites.size();
    }

    public List<BlockPos> furnacePositions() {
        return furnaces;
    }

    public List<MachineSite> machineSites() {
        return machineSites;
    }

    /** Pattern Providers on the network. */
    public List<PatternProviderBlockEntity> patternProviders() {
        List<PatternProviderBlockEntity> list = new ArrayList<>();
        if (level == null) return list;
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof PatternProviderBlockEntity pp) list.add(pp);
        }
        return list;
    }

    /** Every distinct pattern on the network, by the item it makes. */
    public Map<net.minecraft.world.item.Item, List<com.gitgaming.datacenter.crafting.Pattern>> patternIndex() {
        Map<net.minecraft.world.item.Item, List<com.gitgaming.datacenter.crafting.Pattern>> map = new LinkedHashMap<>();
        for (PatternProviderBlockEntity pp : patternProviders()) {
            for (com.gitgaming.datacenter.crafting.Pattern pt : pp.patterns()) {
                if (!pt.makesItem()) continue;
                List<com.gitgaming.datacenter.crafting.Pattern> list = map.computeIfAbsent(pt.primary().getItem(), k -> new ArrayList<>());
                if (!list.contains(pt)) list.add(pt);
            }
        }
        return map;
    }

    /** Every distinct pattern that gives a fluid, by that fluid (its storage template). */
    public Map<com.gitgaming.datacenter.storage.ItemKey, List<com.gitgaming.datacenter.crafting.Pattern>> fluidPatternIndex() {
        Map<com.gitgaming.datacenter.storage.ItemKey, List<com.gitgaming.datacenter.crafting.Pattern>> map = new LinkedHashMap<>();
        for (PatternProviderBlockEntity pp : patternProviders()) {
            for (com.gitgaming.datacenter.crafting.Pattern pt : pp.patterns()) {
                for (net.neoforged.neoforge.fluids.FluidStack f : pt.fluidOutputs()) {
                    var key = new com.gitgaming.datacenter.storage.ItemKey(com.gitgaming.datacenter.storage.FluidUnits.template(f));
                    List<com.gitgaming.datacenter.crafting.Pattern> list = map.computeIfAbsent(key, k -> new ArrayList<>());
                    if (!list.contains(pt)) list.add(pt);
                }
            }
        }
        return map;
    }

    /** One stack per item the patterns make (count = one run), for the terminal's craft tab. */
    public List<ItemStack> patternOutputs() {
        List<ItemStack> list = new ArrayList<>();
        for (List<com.gitgaming.datacenter.crafting.Pattern> ps : patternIndex().values()) list.add(ps.get(0).primary().copy());
        return list;
    }

    /** The network's racks (loaded ones). */
    public List<ServerRackBlockEntity> racks() {
        return rackEntities();
    }

    /** The network's storage arrays (loaded ones). */
    public List<StorageArrayBlockEntity> arrays() {
        return arrayEntities();
    }

    /** Fibre cable positions found by the last scan. */
    public List<BlockPos> cables() {
        return java.util.Collections.unmodifiableList(cables);
    }

    public com.gitgaming.datacenter.incident.Outages outages() {
        return outages;
    }

    /** Running (not cancelled, not on hold) contracts on the network's Billing Consoles. */
    public int runningContracts() {
        int n = 0;
        if (level == null) return 0;
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity b) n += b.activeContracts();
        }
        return n;
    }

    /** CPU cores the customer contracts of the network's Billing Consoles reserve. */
    public int contractCores() {
        int n = 0;
        if (level == null) return 0;
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity b) n += b.activeCores();
        }
        return n;
    }

    /** Running (not cancelled) contracts of one tier on the network's Billing Consoles. */
    public int runningContracts(com.gitgaming.datacenter.billing.ContractTier tier) {
        int n = 0;
        if (level == null) return 0;
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity b) n += b.runningContracts(tier);
        }
        return n;
    }

    /** Free storage the storage contracts of the network's Billing Consoles need. */
    public long contractStorage() {
        long n = 0;
        if (level == null) return 0;
        for (BlockPos p : terminals) {
            if (level.getBlockEntity(p) instanceof com.gitgaming.datacenter.billing.BillingConsoleBlockEntity b) n += b.activeStorage();
        }
        return n;
    }

    /**
     * Whether the customers' service is up: the network is online, the compute nodes and hypervisors have the cores
     * the contracts reserve (load spikes included), the storage has the free room the storage contracts rent, and no
     * rack or storage array is critical.
     */
    public boolean serviceUp() {
        if (!online || cores() < contractCores()) return false;
        long room = contractStorage();
        if (room > 0) {
            NetworkStats s = stats();
            if (s.capacity() - s.used() < room) return false;
        }
        for (ServerRackBlockEntity r : rackEntities()) if (r.getStatus() == ServerRackBlockEntity.Status.CRITICAL) return false;
        for (StorageArrayBlockEntity a : arrayEntities()) if (a.getStatus() == StorageArrayBlockEntity.Status.CRITICAL) return false;
        return true;
    }

    /** The servers' compute cores, plus cloud cores while a rental runs. */
    public double cores() {
        return cores + cloudCores();
    }

    /** Cloud cores rented with DataCoin, 0 when no rental runs. */
    public int cloudCores() {
        return cloudSeconds() > 0 ? Config.CRYPTO_CLOUD_CORES.get() : 0;
    }

    /** Seconds the cloud rental still runs. */
    public int cloudSeconds() {
        return level == null ? 0 : (int) Math.max(0, (cloudUntil - level.getGameTime() + 19) / 20);
    }

    /** Extends the cloud rental by {@code ticks}, up to {@code maxTicks} ahead; false if it is already that far. */
    public boolean extendCloud(long ticks, long maxTicks) {
        if (level == null) return false;
        long now = level.getGameTime(), from = Math.max(now, cloudUntil);
        if (from + ticks - now > maxTicks) return false;
        cloudUntil = from + ticks;
        setChanged();
        return true;
    }

    public double gpuCrafts() {
        return gpuCrafts;
    }

    /** GPU crafts per tick left for autocrafting: the share that mines DataCoin is taken out. */
    public double craftGpuCrafts() {
        return gpuCrafts * (1.0 - miningShare / 4.0);
    }

    // ---------------------------------------------------------------- DataCoin

    /** Mining power: one hash per 4 GPU crafts (a basic GPU = 1, a pro GPU = 4) of the share that mines. */
    public double hashrate() {
        return online ? gpuCrafts / 4.0 * miningShare / 4.0 : 0;
    }

    /** Quarters (0-4) of the compute GPUs that mine. */
    public int miningShare() {
        return miningShare;
    }

    public boolean setMiningShare(int quarters) {
        int q = Math.max(0, Math.min(4, quarters));
        if (q == miningShare) return false;
        miningShare = q;
        setChanged();
        return true;
    }

    /** DataCoin balance in thousandths of a coin. */
    public long cryptoBalance() {
        return cryptoBalance;
    }

    public void addCrypto(long millis) {
        cryptoBalance = Math.max(0, cryptoBalance + millis);
        setChanged();
    }

    private void mine(Level level) {
        double h = hashrate();
        if (h <= 0 || !(level instanceof net.minecraft.server.level.ServerLevel sl)) return;
        com.gitgaming.datacenter.crypto.CryptoMarket m = com.gitgaming.datacenter.crypto.CryptoMarket.get(sl);
        m.update(level.getGameTime());
        miningCarry += h * m.rewardPerHash() * com.gitgaming.datacenter.crypto.Wallet.COIN;
        long whole = (long) miningCarry;
        if (whole <= 0) return;
        miningCarry -= whole;
        cryptoBalance += whole;
        m.mined(whole);
        setChanged();
    }

    public int ramGb() {
        return ramGb;
    }

    /** Crafting LUNs. */
    public long craftInsert(ItemStack stack, long amount, boolean simulate) {
        return insertInternal(stack, amount, simulate, craftMask());
    }

    public long craftExtract(ItemStack template, long amount, boolean simulate) {
        return extractInternal(template, amount, simulate, craftMask());
    }

    public void countMoved(long items) {
        movedThisTick += items;
    }

    @Override
    public void setRemoved() {
        if (level instanceof net.minecraft.server.level.ServerLevel sl) outages.forget(sl);
        super.setRemoved();
    }

    // ---------------------------------------------------------------- persistence

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energy.serializeNBT(registries));
        tag.put("jobs", crafting.save(registries));
        tag.putInt("craftMask", craftMask);
        tag.putLong("cryptoBalance", cryptoBalance);
        tag.putInt("miningShare", miningShare);
        tag.putDouble("miningCarry", miningCarry);
        tag.putLong("cloudUntil", cloudUntil);
        tag.putLong("facility", facilityUsage);
        tag.put("outages", outages.save());
        if (!cloudChunks.isEmpty()) tag.putLongArray("cloudChunks", cloudChunks.stream().mapToLong(Long::longValue).toArray());
        ListTag names = new ListTag();
        for (int i = 0; i < StorageProvider.LUNS; i++) {
            names.add(net.minecraft.nbt.StringTag.valueOf(lunNames[i] == null ? "" : lunNames[i]));
        }
        tag.put("lunNames", names);
        if (access.hasOwner()) {
            tag.put("owner", net.minecraft.nbt.NbtUtils.createUUID(access.owner()));
            tag.putString("ownerName", access.ownerName());
            ListTag members = new ListTag();
            for (var e : access.members().entrySet()) {
                CompoundTag m = new CompoundTag();
                m.put("id", net.minecraft.nbt.NbtUtils.createUUID(e.getKey()));
                m.putString("name", e.getValue());
                members.add(m);
            }
            tag.put("members", members);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("energy")) energy.deserializeNBT(registries, tag.get("energy"));
        craftMask = tag.getInt("craftMask");
        cryptoBalance = tag.getLong("cryptoBalance");
        miningShare = Math.max(0, Math.min(4, tag.getInt("miningShare")));
        miningCarry = tag.getDouble("miningCarry");
        cloudUntil = tag.getLong("cloudUntil");
        outages.load(tag.getCompound("outages"));
        cloudChunks.clear();
        for (long c : tag.getLongArray("cloudChunks")) cloudChunks.add(c);
        ListTag names = tag.getList("lunNames", Tag.TAG_STRING);
        for (int i = 0; i < StorageProvider.LUNS; i++) {
            String n = i < names.size() ? names.getString(i) : "";
            lunNames[i] = n.isEmpty() ? null : n;
        }
        java.util.Map<java.util.UUID, String> members = new java.util.LinkedHashMap<>();
        ListTag ml = tag.getList("members", Tag.TAG_COMPOUND);
        for (int i = 0; i < ml.size(); i++) {
            Tag id = ml.getCompound(i).get("id");
            if (id != null) members.put(net.minecraft.nbt.NbtUtils.loadUUID(id), ml.getCompound(i).getString("name"));
        }
        Tag owner = tag.get("owner");
        access.restore(owner == null ? null : net.minecraft.nbt.NbtUtils.loadUUID(owner), tag.getString("ownerName"), members);
        crafting.load(tag.getList("jobs", Tag.TAG_COMPOUND), registries);
    }
}
