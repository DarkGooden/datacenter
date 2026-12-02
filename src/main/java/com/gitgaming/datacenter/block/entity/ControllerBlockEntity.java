package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.ControllerBlock;
import com.gitgaming.datacenter.block.MachineInterfaceBlock;
import com.gitgaming.datacenter.cloud.CloudChunks;
import com.gitgaming.datacenter.cloud.CloudGatewayBlockEntity;
import com.gitgaming.datacenter.crafting.CraftJob;
import com.gitgaming.datacenter.crafting.CraftStock;
import com.gitgaming.datacenter.crafting.CraftingPlanner;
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
    public static final int MAX_JOBS = 8;
    private static final int RESCAN_TICKS = 20;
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

    /** A machine next to a Machine Interface; {@code side} is the machine's face that touches the interface. */
    private record MachineSite(BlockPos pos, Direction side) {}
    private final List<BlockPos> consoles = new ArrayList<>();
    /** SAN: names of the 8 volumes and the LUNs the autocrafting engine may use. */
    private final String[] lunNames = new String[StorageProvider.LUNS];
    private int craftMask;
    private boolean online;
    /** Ran out of FE: stays off until the buffer holds restartReserveTicks of usage again. */
    private boolean brownout;
    /** Chunks this network keeps loaded while it has a Cloud Gateway (ChunkPos longs). */
    private final Set<Long> cloudChunks = new HashSet<>();
    private boolean conflict;
    private int scanCooldown;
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
    private final List<CraftJob> jobs = new ArrayList<>();
    /** FE/t of the cooling devices around this controller (PUE metric). */
    private long facilityUsage;
    private String stallReason = "";
    private final com.gitgaming.datacenter.security.NetworkAccess access = new com.gitgaming.datacenter.security.NetworkAccess();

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
        if (--scanCooldown <= 0) {
            scan(level);
            scanCooldown = RESCAN_TICKS;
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

        boolean powered;
        if (conflict) powered = false;
        else if (!Config.REQUIRE_ENERGY.get()) powered = true;
        else {
            long reserve = Math.min(energy.getMaxEnergyStored(), usage * Config.RESTART_RESERVE.get());
            if (brownout && energy.getEnergyStored() >= reserve) brownout = false;
            powered = !brownout && energy.consume(usage);
            if (!powered) brownout = true;
        }
        online = powered;

        for (ServerRackBlockEntity rack : rs) rack.link(worldPosition, now, powered);
        for (TapeLibraryBlockEntity lib : libs) lib.link(worldPosition, now, powered);
        for (StorageArrayBlockEntity a : arr) a.link(worldPosition, now, powered);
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

        if (online) tickCrafting(level);

        if (state.getValue(ControllerBlock.ACTIVE) != powered) {
            level.setBlock(worldPosition, state.setValue(ControllerBlock.ACTIVE, powered), Block.UPDATE_ALL);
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

    private boolean canPay(long cost) {
        return !Config.REQUIRE_ENERGY.get() || energy.getEnergyStored() >= cost;
    }

    private void pay(long cost) {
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
        return cores > 0;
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
        amount = Math.min(amount, budget);
        if (amount <= 0) return 0;
        long done = insertInternal(stack, amount, simulate, effective(mask));
        if (!simulate) {
            budget -= done;
            movedThisTick += done;
        }
        return done;
    }

    /** @return how many items were (or would be) removed from the host's LUNs. Limited by this tick's CPU budget. */
    public long extract(ItemStack template, long amount, boolean simulate, int mask) {
        amount = Math.min(amount, budget);
        if (amount <= 0) return 0;
        long done = extractInternal(template, amount, simulate, effective(mask));
        if (!simulate) {
            budget -= done;
            movedThisTick += done;
        }
        return done;
    }

    /** Autocrafting: uses the crafting LUNs. */
    private long insertInternal(ItemStack stack, long amount, boolean simulate) {
        return insertInternal(stack, amount, simulate, craftMask());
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

    private long extractInternal(ItemStack template, long amount, boolean simulate) {
        return extractInternal(template, amount, simulate, craftMask());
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
    private Map<ItemKey, Long> craftStock() {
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
        double maxTemp = ServerRackBlockEntity.AMBIENT;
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
        CraftJob job = jobs.isEmpty() ? null : jobs.get(0);
        return new NetworkStats(online, used, capacity, types, maxTypes,
                energy.getEnergyStored(), energy.getMaxEnergyStored(), lastUsage, rs.size(),
                servers, (int) Math.round(cores), ramGb, (int) Math.round(cacheHitRate * 100),
                (int) Math.round(cpuLoad * 100), jobs.size(), job == null ? 0 : job.progressPercent(),
                (int) Math.round(maxTemp), facilityUsage, pue100());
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
                if (level.getBlockEntity(p) instanceof TerminalBlockEntity t) {
                    int kind = t instanceof CloudGatewayBlockEntity ? com.gitgaming.datacenter.san.SanState.HOST_CLOUD
                            : t instanceof AccessPortBlockEntity ? com.gitgaming.datacenter.san.SanState.HOST_PORT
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

    // ---------------------------------------------------------------- autocrafting

    public List<CraftJob> getJobs() {
        return jobs;
    }

    /** Plans and queues a crafting job; returns a message for the player. */
    public Component requestCraft(ItemStack target, long amount) {
        if (level == null || !online) return Component.translatable("message.datacenter.craft.offline").withStyle(ChatFormatting.RED);
        if (!hasCompute()) return Component.translatable("message.datacenter.craft.no_cpu").withStyle(ChatFormatting.RED);
        if (jobs.size() >= MAX_JOBS) return Component.translatable("message.datacenter.craft.queue_full").withStyle(ChatFormatting.RED);
        RecipeIndex index = RecipeIndex.of(level.getRecipeManager(), level.registryAccess());
        if (!index.isCraftable(target.getItem())) {
            return Component.translatable("message.datacenter.craft.no_recipe", target.getHoverName()).withStyle(ChatFormatting.RED);
        }
        Map<Item, Long> available = new HashMap<>();
        craftStock().forEach((k, c) -> available.merge(k.stack().getItem(), c, Long::sum));
        java.util.Set<Object> machines = new java.util.HashSet<>();
        for (AbstractFurnaceBlockEntity f : furnaceEntities(level)) machines.add(machineType(f));
        for (MachineSite m : machineSites) {
            Object kind = siteKind(level, m);
            if (kind != null) machines.add(kind);
        }
        CraftingPlanner.Plan plan = CraftingPlanner.plan(index, level.registryAccess(), available, target.getItem(), amount,
                machines);
        if (!plan.missing().isEmpty()) {
            MutableComponent list = Component.empty();
            int n = 0;
            for (Map.Entry<Item, Long> e : plan.missing().entrySet()) {
                if (n++ > 0) list.append(", ");
                if (n > 4) {
                    list.append("…");
                    break;
                }
                list.append(e.getValue() + "× ").append(new ItemStack(e.getKey()).getHoverName());
            }
            return Component.translatable("message.datacenter.craft.missing", list).withStyle(ChatFormatting.RED);
        }
        long limit = (long) ramGb * Config.CRAFT_ITEMS_PER_GB.get();
        if (plan.items() > limit) {
            long gb = (plan.items() + Config.CRAFT_ITEMS_PER_GB.get() - 1) / Config.CRAFT_ITEMS_PER_GB.get();
            return Component.translatable("message.datacenter.craft.no_ram", gb, ramGb).withStyle(ChatFormatting.RED);
        }
        jobs.add(new CraftJob(target, amount, plan.steps()));
        setChanged();
        return Component.translatable("message.datacenter.craft.queued", amount, target.getHoverName(), plan.steps().size())
                .withStyle(ChatFormatting.GREEN);
    }

    public void cancelJobs() {
        jobs.clear();
        setChanged();
    }

    /**
     * Cancels one job. {@code target} must be what the player saw at that place in the queue, so a click on a list
     * that changed in the meantime never cancels another job.
     *
     * @return false if there is no such job
     */
    public boolean cancelJob(int index, ItemStack target) {
        if (index < 0 || index >= jobs.size()) return false;
        if (!target.isEmpty() && !ItemStack.isSameItemSameComponents(jobs.get(index).target(), target)) return false;
        jobs.remove(index);
        setChanged();
        return true;
    }

    public List<com.gitgaming.datacenter.crafting.JobView> jobViews() {
        List<com.gitgaming.datacenter.crafting.JobView> list = new ArrayList<>(jobs.size());
        for (CraftJob j : jobs) list.add(com.gitgaming.datacenter.crafting.JobView.of(j));
        return list;
    }

    /**
     * Runs the first job of the queue. A job that is only waiting (nothing in a machine, nothing it can craft) lets
     * the next one run, so one missing ingredient never blocks the whole queue; a job with no progress for
     * {@code craftStallTimeout} seconds is dropped.
     */
    private void tickCrafting(Level level) {
        if (jobs.isEmpty() || !hasCompute()) return;
        int crafts = Math.max(1, (int) (cores / Config.CORES_PER_CRAFT.get())) + (int) gpuCrafts;
        int timeout = Config.CRAFT_STALL_TIMEOUT.get() * 20;
        tickStock = null;
        int j = 0;
        while (j < jobs.size()) {
            CraftJob job = jobs.get(j);
            boolean progress = runJob(level, job, crafts);
            if (job.isDone()) {
                jobs.remove(j);
                break;
            }
            job.tickIdle(progress);
            if (progress) break;
            if (timeout > 0 && job.idleTicks() >= timeout) {
                com.gitgaming.datacenter.Datacenter.LOGGER.info("Crafting job for {}x {} dropped after {} s without progress: {}",
                        job.amount(), job.target().getItem(), timeout / 20, stallReason);
                jobs.remove(j);
                continue;
            }
            if (!job.isWaiting()) break; // busy in machines: the jobs behind it wait for their turn
            j++;
        }
        tickStock = null;
        setChanged();
    }

    /** Crafting-table stock of this tick, shared by the jobs that run in it. */
    @javax.annotation.Nullable
    private Map<ItemKey, Long> tickStock;

    /** @return true if the job got anywhere this tick */
    private boolean runJob(Level level, CraftJob job, int crafts) {
        boolean progress = false;
        for (int i = 0; i < crafts; i++) {
            ResourceLocation id = job.current();
            if (id == null) break;
            Optional<RecipeHolder<?>> holder = level.getRecipeManager().byKey(id);
            if (holder.isPresent() && RecipeIndex.isCooking(holder.get())
                    && holder.get().value() instanceof AbstractCookingRecipe cooking) {
                if (level.getGameTime() % 10 == 0) progress |= smeltTick(level, job, cooking);
                break;
            }
            if (holder.isPresent() && !(holder.get().value() instanceof CraftingRecipe)) {
                if (level.getGameTime() % 10 == 0) progress |= machineTick(level, job, holder.get());
                break;
            }
            if (holder.isEmpty() || !(holder.get().value() instanceof CraftingRecipe recipe)) {
                job.skipStep();
                progress = true;
                continue;
            }
            if (tickStock == null) tickStock = craftStock();
            if (!craftOnce(level, recipe, tickStock)) {
                if (!job.isWaiting()) com.gitgaming.datacenter.Datacenter.LOGGER.debug("Crafting job waiting: {}", stallReason);
                job.setWaiting(true);
                break;
            }
            job.setWaiting(false);
            job.ranOnce();
            progress = true;
        }
        return progress;
    }

    /** Takes one set of ingredients from storage, stores the result and any leftovers (buckets...). */
    private boolean craftOnce(Level level, CraftingRecipe recipe, Map<ItemKey, Long> stock) {
        if (!canPay(Config.OPERATION_COST.get())) return false;
        List<ItemStack> picked = new ArrayList<>();
        Map<ItemKey, Long> reserved = new HashMap<>();
        for (Ingredient ing : recipe.getIngredients()) {
            if (ing.isEmpty()) continue;
            ItemKey best = null;
            long bestCount = 0;
            for (Map.Entry<ItemKey, Long> e : stock.entrySet()) {
                long free = e.getValue() - reserved.getOrDefault(e.getKey(), 0L);
                if (free > bestCount && ing.test(e.getKey().stack())) {
                    best = e.getKey();
                    bestCount = free;
                }
            }
            if (best == null) {
                stallReason = "no stock for " + java.util.Arrays.toString(ing.getItems());
                return false;
            }
            reserved.merge(best, 1L, Long::sum);
            picked.add(best.stack().copyWithCount(1));
        }
        ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
        if (insertInternal(result, result.getCount(), true) < result.getCount()) {
            stallReason = "no room for " + result;
            return false;
        }
        List<ItemStack> taken = new ArrayList<>();
        for (ItemStack s : picked) {
            if (extractInternal(s, 1, false) < 1) {
                stallReason = "extract failed for " + s;
                for (ItemStack back : taken) storeOrDrop(level, back);
                return false;
            }
            taken.add(s);
        }
        reserved.forEach((k, n) -> stock.merge(k, -n, Long::sum));
        storeOrDrop(level, result);
        stock.merge(new ItemKey(result.copyWithCount(1)), (long) result.getCount(), Long::sum);
        for (ItemStack s : taken) {
            if (s.hasCraftingRemainingItem()) storeOrDrop(level, s.getCraftingRemainingItem());
        }
        pay(Config.OPERATION_COST.get());
        movedThisTick += taken.size() + result.getCount();
        return true;
    }

    private List<AbstractFurnaceBlockEntity> furnaceEntities(Level level) {
        List<AbstractFurnaceBlockEntity> list = new ArrayList<>();
        for (BlockPos p : furnaces) {
            if (level.getBlockEntity(p) instanceof AbstractFurnaceBlockEntity f) list.add(f);
        }
        return list;
    }

    /** The recipe type a furnace-like block cooks: furnace, blast furnace or smoker. */
    public static RecipeType<?> machineType(AbstractFurnaceBlockEntity f) {
        if (f instanceof net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity) return RecipeType.BLASTING;
        if (f instanceof net.minecraft.world.level.block.entity.SmokerBlockEntity) return RecipeType.SMOKING;
        return RecipeType.SMELTING;
    }

    public int furnaceCount() {
        return furnaces.size();
    }

    public int machineCount() {
        return machineSites.size();
    }

    /** What a machine site runs ({@link RecipeIndex#kind}): its MachineType, or the configured recipe type. */
    @javax.annotation.Nullable
    private static Object siteKind(Level level, MachineSite m) {
        if (level.getBlockEntity(m.pos()) instanceof com.gitgaming.datacenter.machine.MachineBlockEntity mb) return mb.type();
        ResourceLocation type = Config.craftMachines().get(net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(level.getBlockState(m.pos()).getBlock()));
        return type == null ? null : net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE.get(type);
    }

    @javax.annotation.Nullable
    private static net.neoforged.neoforge.items.IItemHandler siteHandler(Level level, MachineSite m) {
        if (level.getBlockEntity(m.pos()) instanceof com.gitgaming.datacenter.machine.MachineBlockEntity mb) return mb.automation;
        return level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, m.pos(), m.side());
    }

    /**
     * Runs one machine step (this mod's machines or other mods'): collects finished results, then sends one run of
     * inputs to every machine that has room, until every remaining run is in a machine. This mod's machines also
     * hand back their by-products so they never clog.
     */
    private boolean machineTick(Level level, CraftJob job, RecipeHolder<?> holder) {
        Object kind = RecipeIndex.kind(holder);
        Recipe<?> recipe = holder.value();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        int per = Math.max(1, result.getCount());
        List<RecipeIndex.In> ins = RecipeIndex.inputs(recipe);
        boolean progress = false;
        int found = 0, collected = 0;
        Map<ItemKey, Long> stock = null;
        for (MachineSite m : machineSites) {
            if (!java.util.Objects.equals(siteKind(level, m), kind)) continue;
            net.neoforged.neoforge.items.IItemHandler h = siteHandler(level, m);
            if (h == null) continue;
            found++;
            com.gitgaming.datacenter.machine.MachineBlockEntity own =
                    level.getBlockEntity(m.pos()) instanceof com.gitgaming.datacenter.machine.MachineBlockEntity mb ? mb : null;
            // collect
            int firstOut = own == null ? 0 : own.type().firstOutput();
            for (int slot = firstOut; slot < h.getSlots(); slot++) {
                ItemStack st = h.getStackInSlot(slot);
                if (st.isEmpty()) continue;
                boolean isResult = st.is(result.getItem());
                if (!isResult && own == null) continue; // other mods: only take what we asked for
                ItemStack peek = h.extractItem(slot, st.getCount(), true);
                if (peek.isEmpty()) continue;
                long fits = insertInternal(peek, peek.getCount(), true);
                if (fits <= 0) continue;
                ItemStack got = h.extractItem(slot, (int) fits, false);
                if (got.isEmpty()) continue;
                storeOrDrop(level, got);
                if (isResult) collected += got.getCount();
                progress = true;
            }
            // dispatch one run if the machine takes all of it
            if (job.remainingRuns() - job.dispatched() <= 0) continue;
            if (own != null && !ownMachineFree(own, recipe)) continue;
            if (stock == null) stock = craftStock();
            List<ItemStack> batch = new ArrayList<>();
            Map<ItemKey, Long> reserved = new HashMap<>();
            for (RecipeIndex.In in : ins) {
                ItemKey key = null;
                for (Map.Entry<ItemKey, Long> e : stock.entrySet()) {
                    if (e.getValue() - reserved.getOrDefault(e.getKey(), 0L) >= in.count() && in.ingredient().test(e.getKey().stack())) {
                        key = e.getKey();
                        break;
                    }
                }
                if (key == null) {
                    batch = null;
                    break;
                }
                reserved.merge(key, (long) in.count(), Long::sum);
                batch.add(key.stack().copyWithCount(in.count()));
            }
            if (batch == null) {
                stallReason = "no stock for a machine run";
                continue;
            }
            boolean fits = true;
            for (ItemStack s : batch) {
                if (!net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(h, s.copy(), true).isEmpty()) fits = false;
            }
            if (!fits) continue;
            for (ItemStack s : batch) {
                long got = extractInternal(s, s.getCount(), false);
                if (got <= 0) continue;
                ItemStack left = net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(h, s.copyWithCount((int) got), false);
                storeOrDrop(level, left);
            }
            for (Map.Entry<ItemKey, Long> e : reserved.entrySet()) stock.merge(e.getKey(), -e.getValue(), Long::sum);
            job.addDispatched(1);
            progress = true;
        }
        if (collected > 0) job.collectedItems(collected, per);
        if (found == 0) stallReason = "no machine for " + kind;
        job.setWaiting(!progress && job.dispatched() == 0);
        return progress;
    }

    /** This mod's machines only get inputs while their input slots hold nothing foreign to the recipe. */
    private static boolean ownMachineFree(com.gitgaming.datacenter.machine.MachineBlockEntity m, Recipe<?> recipe) {
        if (!(recipe instanceof com.gitgaming.datacenter.machine.ProcessingRecipe p)) return true;
        int loaded = 0;
        for (int i = 0; i < m.type().inputs; i++) {
            ItemStack s = m.items().getStackInSlot(i);
            if (s.isEmpty()) continue;
            if (!p.accepts(s)) return false;
            loaded = Math.max(loaded, s.getCount());
        }
        // keep at most a few runs queued in each machine so the work spreads over all of them
        int most = p.inputs().stream().mapToInt(com.gitgaming.datacenter.machine.ProcessingRecipe.Input::count).max().orElse(1);
        return loaded < most * 4;
    }

    /**
     * Runs one furnace step: collects finished results from the attached furnaces, then sends more input
     * (and fuel when a furnace has none) until every remaining run is in a furnace.
     */
    private boolean smeltTick(Level level, CraftJob job, AbstractCookingRecipe recipe) {
        List<AbstractFurnaceBlockEntity> fs = new ArrayList<>(furnaceEntities(level));
        fs.removeIf(f -> machineType(f) != recipe.getType());
        if (fs.isEmpty()) {
            stallReason = "no furnace";
            job.setWaiting(true);
            return false;
        }
        ItemStack result = recipe.getResultItem(level.registryAccess());
        int per = Math.max(1, result.getCount());
        boolean progress = false;
        // collect
        for (AbstractFurnaceBlockEntity f : fs) {
            ItemStack out = f.getItem(2);
            if (out.isEmpty() || !ItemStack.isSameItemSameComponents(out, result)) continue;
            int runs = Math.min(out.getCount() / per, job.remainingRuns());
            if (runs <= 0) continue;
            long stored = insertInternal(out, (long) runs * per, false);
            if (stored <= 0) continue;
            f.removeItem(2, (int) stored);
            f.setChanged();
            job.collected((int) (stored / per));
            progress = true;
        }
        // dispatch
        Ingredient ing = recipe.getIngredients().get(0);
        Map<ItemKey, Long> stock = craftStock();
        int toSend = job.remainingRuns() - job.dispatched();
        for (AbstractFurnaceBlockEntity f : fs) {
            if (toSend <= 0) break;
            ItemStack in = f.getItem(0);
            if (!in.isEmpty() && !ing.test(in)) continue;
            int room = in.isEmpty() ? 64 : in.getMaxStackSize() - in.getCount();
            int n = Math.min(Math.min(room, toSend), 16);
            if (n <= 0) continue;
            ItemKey key = null;
            for (Map.Entry<ItemKey, Long> e : stock.entrySet()) {
                if (e.getValue() <= 0) continue;
                ItemStack s = e.getKey().stack();
                if (in.isEmpty() ? ing.test(s) : ItemStack.isSameItemSameComponents(s, in)) {
                    key = e.getKey();
                    break;
                }
            }
            if (key == null) continue;
            long got = extractInternal(key.stack(), n, false);
            if (got <= 0) continue;
            if (in.isEmpty()) f.setItem(0, key.stack().copyWithCount((int) got));
            else in.grow((int) got);
            stock.merge(key, -got, Long::sum);
            job.addDispatched((int) got);
            toSend -= (int) got;
            progress = true;
            refuel(f, stock);
            f.setChanged();
        }
        for (AbstractFurnaceBlockEntity f : fs) {
            if (!f.getItem(0).isEmpty() && f.getItem(1).isEmpty()) refuel(f, stock);
        }
        if (!progress && job.dispatched() == 0) stallReason = "nothing to smelt or no fuel";
        job.setWaiting(!progress && job.dispatched() == 0);
        return progress;
    }

    /** Puts up to 8 fuel items from storage into an empty fuel slot (coal and charcoal first). */
    private void refuel(AbstractFurnaceBlockEntity f, Map<ItemKey, Long> stock) {
        if (!f.getItem(1).isEmpty()) return;
        ItemKey best = null;
        int bestScore = 0;
        for (Map.Entry<ItemKey, Long> e : stock.entrySet()) {
            if (e.getValue() <= 0) continue;
            ItemStack s = e.getKey().stack();
            int burn = s.getBurnTime(RecipeType.SMELTING);
            if (burn <= 0 || s.hasCraftingRemainingItem()) continue;
            int score = s.is(Items.COAL) || s.is(Items.CHARCOAL) ? Integer.MAX_VALUE : burn;
            if (score > bestScore) {
                bestScore = score;
                best = e.getKey();
            }
        }
        if (best == null) return;
        long got = extractInternal(best.stack(), 8, false);
        if (got > 0) {
            f.setItem(1, best.stack().copyWithCount((int) got));
            stock.merge(best, -got, Long::sum);
        }
    }

    private void storeOrDrop(Level level, ItemStack stack) {
        if (stack.isEmpty()) return;
        long n = insertInternal(stack, stack.getCount(), false);
        if (n < stack.getCount()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                    worldPosition.getZ() + 0.5, stack.copyWithCount((int) (stack.getCount() - n)));
        }
    }

    // ---------------------------------------------------------------- persistence

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("energy", energy.serializeNBT(registries));
        ListTag list = new ListTag();
        for (CraftJob j : jobs) list.add(j.save(registries));
        tag.put("jobs", list);
        tag.putInt("craftMask", craftMask);
        tag.putLong("facility", facilityUsage);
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
        jobs.clear();
        ListTag list = tag.getList("jobs", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) jobs.add(CraftJob.load(list.getCompound(i), registries));
    }
}
