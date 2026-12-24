package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.CoolingFanBlock;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.StorageArrayMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.storage.ArrayMember;
import com.gitgaming.datacenter.storage.DriveContents;
import com.gitgaming.datacenter.storage.DriveTier;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.RaidLevel;
import com.gitgaming.datacenter.storage.StorageProvider;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Storage array (disk shelf): 12 drive bays grouped into one RAID volume (0, 1, 5, 6 or 10).
 * <p>
 * The volume's items live here, in the array controller; the drives are its members. Each member drive carries an
 * {@link ArrayMember} stamp (array id + role), so drives can be pulled and put back in any bay. A missing member
 * makes the array <i>degraded</i>; a blank drive anywhere in the shelf (a hot spare) takes the missing role and is
 * rebuilt. Losing more members than the level tolerates takes the array offline until they come back; a member
 * destroyed by heat (HARDCORE) when the array cannot survive it loses the volume.
 * <p>
 * While the volume is empty the array re-initialises whenever its drives or level change.
 */
public class StorageArrayBlockEntity extends BlockEntity implements MenuProvider, StorageProvider {
    public static final int BAYS = 12;
    private static final int LINK_TIMEOUT = 5;
    private static final int ACTIVITY_TICKS = 20;

    public enum Status { OFFLINE, NO_ARRAY, OPTIMAL, DEGRADED, REBUILDING, FAILED, CRITICAL }

    /** Per-bay state shown in the GUI and on the shelf. */
    public static final int BAY_EMPTY = 0, BAY_OK = 1, BAY_REBUILDING = 2, BAY_SPARE = 3, BAY_FOREIGN = 4;
    /** Container data layout. */
    public static final int D_STATUS = 0, D_LEVEL = 1, D_TEMP = 2, D_USED = 3, D_CAP = 5, D_TYPES = 7, D_MAX_TYPES = 8,
            D_REBUILD = 9, D_MEMBERS = 10, D_MISSING = 11, D_FANS = 12, D_BAYS = 13, DATA_COUNT = D_BAYS + BAYS;

    private final ItemStackHandler bays = createHandler(this::onBaysChanged);
    private RaidLevel raidLevel = RaidLevel.RAID5;
    @Nullable
    private UUID arrayId;
    private int members;
    private long memberCapacity;
    private int memberTypes;
    /** Rebuild progress in ticks per role; -1 = in sync. */
    private int[] rebuild = new int[0];

    private final Map<ItemKey, Long> volume = new LinkedHashMap<>();
    private long volumeTotal;

    /** role -> bay holding it (-1 missing); bay -> state. Recomputed by {@link #refresh}. */
    private int[] roleBay = new int[0];
    private final int[] bayState = new int[BAYS];
    private boolean dirtyBays = true;
    /** Bays that held a hot spare at the last refresh; -1 until the first one, so a spare that was already there when the chunk loaded is no incident. */
    private int spareMask = -1;

    private double temperature = ServerRackBlockEntity.AMBIENT;
    private boolean critical;
    private double fanCount;
    private boolean recirculating;
    /** {@link com.gitgaming.datacenter.storage.Airflow#containment} bits. */
    private int containment;
    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;
    private boolean networkPowered;
    private double readTokens, writeTokens;
    private long lastActivity = -1000;
    private int lastSentVisual = Integer.MIN_VALUE;
    /** Set when a creative player breaks an empty shelf. */
    public boolean skipDrop;

    /** Client copy of the shelf visuals: per bay (state | tier << 3), plus status. */
    private int[] clientBays = new int[BAYS];
    private int clientStatus;
    private boolean clientActive;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case D_STATUS -> getStatus().ordinal();
                case D_LEVEL -> raidLevel.ordinal();
                case D_TEMP -> (int) Math.round(temperature * 10);
                case D_USED -> (int) (volumeTotal & 0xFFFF);
                case D_USED + 1 -> (int) ((volumeTotal >>> 16) & 0xFFFF);
                case D_CAP -> (int) (totalCapacity() & 0xFFFF);
                case D_CAP + 1 -> (int) ((totalCapacity() >>> 16) & 0xFFFF);
                case D_TYPES -> volume.size();
                case D_MAX_TYPES -> totalTypes();
                case D_REBUILD -> rebuildPercent();
                case D_MEMBERS -> members;
                case D_MISSING -> Integer.bitCount(missingMask());
                case D_FANS -> (int) Math.round(fanCount * 10) + (recirculating ? 1000 : 0) + containment * 2000;
                default -> index >= D_BAYS && index < DATA_COUNT ? bayState[index - D_BAYS] : 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public StorageArrayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORAGE_ARRAY.get(), pos, state);
    }

    /** Bays take empty drives only: the data lives in the array, not on the drives. */
    public static ItemStackHandler createHandler(Runnable onChange) {
        return new ItemStackHandler(BAYS) {
            @Override
            protected void onContentsChanged(int slot) {
                onChange.run();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof DriveItem d && d.getTier() != DriveTier.TAPE
                        && DriveItem.contents(stack).entries().isEmpty();
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
    }

    public ItemStackHandler getBays() {
        return bays;
    }

    public ContainerData getData() {
        return data;
    }

    public RaidLevel getRaidLevel() {
        return raidLevel;
    }

    private void onBaysChanged() {
        dirtyBays = true;
        setChanged();
    }

    // ---------------------------------------------------------------- array membership

    /** Re-reads the bays: (re)initialises an empty array, finds members, assigns hot spares. */
    private void refresh(boolean baysChanged) {
        dirtyBays = false;
        if (baysChanged && volume.isEmpty()) initialise();
        roleBay = new int[members];
        Arrays.fill(roleBay, -1);
        Arrays.fill(bayState, BAY_EMPTY);
        for (int b = 0; b < BAYS; b++) {
            ItemStack d = bays.getStackInSlot(b);
            if (d.isEmpty()) continue;
            ArrayMember m = d.get(ModComponents.ARRAY_MEMBER.get());
            if (m != null && m.array().equals(arrayId) && m.role() < members && roleBay[m.role()] < 0) {
                roleBay[m.role()] = b;
                bayState[b] = rebuild[m.role()] >= 0 ? BAY_REBUILDING : BAY_OK;
            } else {
                bayState[b] = compatibleSpare(d) ? BAY_SPARE : BAY_FOREIGN;
            }
        }
        // hot spares take over missing roles, as long as the array can still be rebuilt
        if (arrayId != null && raidLevel.readable(members, missingMask())) {
            for (int r = 0; r < members; r++) {
                if (roleBay[r] >= 0) continue;
                for (int b = 0; b < BAYS; b++) {
                    if (bayState[b] != BAY_SPARE) continue;
                    ItemStack d = bays.getStackInSlot(b);
                    d.set(ModComponents.ARRAY_MEMBER.get(), new ArrayMember(arrayId, r, raidLevel.ordinal()));
                    roleBay[r] = b;
                    rebuild[r] = 0;
                    bayState[b] = BAY_REBUILDING;
                    if (level != null) level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.4f, 1.8f);
                    break;
                }
            }
        }
        // a drive the player just added to a volume that already holds data stays a spare: it adds no space
        int spares = 0;
        for (int b = 0; b < BAYS; b++) if (bayState[b] == BAY_SPARE) spares |= 1 << b;
        if (baysChanged && spareMask >= 0 && (spares & ~spareMask) != 0 && !volume.isEmpty() && level != null && !level.isClientSide) {
            com.gitgaming.datacenter.incident.Incidents.report(level, worldPosition, controllerPos, com.gitgaming.datacenter.incident.Incidents.SPARE);
        }
        if (level != null && !level.isClientSide) spareMask = spares;
    }

    /** Empty volume: every drive in the shelf becomes a member (RAID 10 keeps an odd last drive as a spare). */
    private void initialise() {
        List<Integer> drives = new ArrayList<>();
        for (int b = 0; b < BAYS; b++) if (bays.getStackInSlot(b).getItem() instanceof DriveItem) drives.add(b);
        int n = raidLevel.members(drives.size());
        for (int b = 0; b < BAYS; b++) bays.getStackInSlot(b).remove(ModComponents.ARRAY_MEMBER.get());
        if (n == 0) {
            arrayId = null;
            members = 0;
            rebuild = new int[0];
            memberCapacity = 0;
            memberTypes = 0;
            return;
        }
        arrayId = UUID.randomUUID();
        members = n;
        rebuild = new int[n];
        Arrays.fill(rebuild, -1);
        memberCapacity = Long.MAX_VALUE;
        memberTypes = Integer.MAX_VALUE;
        for (int r = 0; r < n; r++) {
            ItemStack d = bays.getStackInSlot(drives.get(r));
            DriveTier t = ((DriveItem) d.getItem()).getTier();
            memberCapacity = Math.min(memberCapacity, t.capacity());
            memberTypes = Math.min(memberTypes, t.maxTypes());
            d.set(ModComponents.ARRAY_MEMBER.get(), new ArrayMember(arrayId, r, raidLevel.ordinal()));
        }
    }

    /** A blank drive (no data, not a member of another array) at least as big as the array's members. */
    private boolean compatibleSpare(ItemStack d) {
        if (arrayId == null || !(d.getItem() instanceof DriveItem item)) return false;
        if (d.has(ModComponents.ARRAY_MEMBER.get())) return false;
        DriveTier t = item.getTier();
        return t != DriveTier.TAPE && t.capacity() >= memberCapacity && t.maxTypes() >= memberTypes;
    }

    /** Roles that are missing or still rebuilding. */
    private int missingMask() {
        int mask = 0;
        for (int r = 0; r < members && r < roleBay.length; r++) {
            if (roleBay[r] < 0 || rebuild[r] >= 0) mask |= 1 << r;
        }
        return mask;
    }

    private boolean rebuilding() {
        for (int r = 0; r < members; r++) if (rebuild[r] >= 0 && roleBay[r] >= 0) return true;
        return false;
    }

    private int rebuildTicks() {
        return Math.max(1, Config.ARRAY_REBUILD_SECONDS.get() * 20);
    }

    private int rebuildPercent() {
        int best = -1;
        for (int r = 0; r < members; r++) {
            if (rebuild[r] >= 0 && roleBay[r] >= 0) best = Math.max(best, rebuild[r] * 100 / rebuildTicks());
        }
        return best < 0 ? 0 : best;
    }

    /** Changes the RAID level: only while the volume is empty (the array is re-created). */
    public boolean cycleLevel() {
        if (!volume.isEmpty()) return false;
        raidLevel = raidLevel.next();
        dirtyBays = true;
        setChanged();
        return true;
    }

    public long totalCapacity() {
        return arrayId == null ? 0 : raidLevel.dataDrives(members) * memberCapacity;
    }

    public int totalTypes() {
        return arrayId == null ? 0 : raidLevel.dataDrives(members) * memberTypes;
    }

    // ---------------------------------------------------------------- ticking

    public static void serverTick(Level level, BlockPos pos, BlockState state, StorageArrayBlockEntity array) {
        array.tickServer(level);
    }

    private void tickServer(Level level) {
        long now = level.getGameTime();
        if (dirtyBays) refresh(true);
        else if (now % 20 == 0) refresh(false);
        if (now % 20 == 0) {
            net.minecraft.core.Direction front = getBlockState().getValue(com.gitgaming.datacenter.block.StorageArrayBlock.FACING);
            containment = com.gitgaming.datacenter.storage.Airflow.containment(level, worldPosition, front, 1);
            fanCount = com.gitgaming.datacenter.storage.Airflow.fans(level, worldPosition, front, false)
                    * com.gitgaming.datacenter.storage.Airflow.containmentFactor(containment);
            recirculating = com.gitgaming.datacenter.storage.Airflow.recirculating(level, worldPosition, front);
            ambient = com.gitgaming.datacenter.heat.Ambient.at(level, worldPosition);
        }
        boolean powered = isPowered(now);
        boolean hardcore = Config.hardcore();
        boolean running = powered && (!critical || hardcore);

        double gen = 0;
        if (running) {
            for (int b = 0; b < BAYS; b++) {
                if ((bayState[b] == BAY_OK || bayState[b] == BAY_REBUILDING) && bays.getStackInSlot(b).getItem() instanceof DriveItem d) {
                    gen += d.getTier().heatFactor() * Config.HEAT_PER_DRIVE.get();
                }
            }
            if (rebuilding()) gen += Config.HEAT_PER_DRIVE.get() * 2;
            gen *= com.gitgaming.datacenter.storage.Airflow.heatFactor(recirculating);
        }
        double air = getAmbient();
        double cooling = ServerRackBlockEntity.airCooling(temperature, fanCount, air);
        double criticalTemp = Config.CRITICAL_TEMP.get();
        temperature = Mth.clamp(temperature + gen - cooling, air, Math.max(air, criticalTemp + 25.0));
        if (temperature >= criticalTemp && !critical) {
            com.gitgaming.datacenter.registry.ModSounds.play(level, worldPosition, com.gitgaming.datacenter.registry.ModSounds.ALARM, 0.7f);
            com.gitgaming.datacenter.incident.Incidents.report(level, worldPosition, controllerPos, com.gitgaming.datacenter.incident.Incidents.OVERHEAT);
        }
        if (temperature >= criticalTemp) critical = true;
        else if (temperature < Config.THROTTLE_TEMP.get()) critical = false;

        if (running && arrayId != null) {
            // rebuilds advance only while the data can still be read
            if (raidLevel.readable(members, missingMask())) {
                boolean changed = false;
                for (int r = 0; r < members; r++) {
                    if (rebuild[r] < 0 || roleBay[r] < 0) continue;
                    if (++rebuild[r] >= rebuildTicks()) {
                        rebuild[r] = -1;
                        changed = true;
                    }
                }
                if (changed) {
                    dirtyBays = true;
                    com.gitgaming.datacenter.registry.ModSounds.play(level, worldPosition, com.gitgaming.datacenter.registry.ModSounds.TASK_DONE, 0.5f);
                }
            }
            double perDrive = Config.ARRAY_ITEMS_PER_DRIVE.get();
            double slow = Integer.bitCount(missingMask()) > 0 ? 0.5 : 1.0;
            double rd = perDrive * raidLevel.readDrives(members) * slow, wr = perDrive * raidLevel.writeDrives(members) * slow;
            readTokens = Math.min(readTokens + rd, rd * 20);
            writeTokens = Math.min(writeTokens + wr, wr * 20);
        }

        if (critical && hardcore && powered && now % 20 == 0) failDrives(level);
        if (now % 4 == 0) syncVisual(level, now);
        if (now % 100 == 0) setChanged();
    }

    /** HARDCORE, critical: member drives die. Survivable failures degrade the array; one too many loses the volume. */
    private void failDrives(Level level) {
        double chance = Config.CORRUPTION_CHANCE.get();
        boolean any = false;
        for (int r = 0; r < members; r++) {
            int b = roleBay[r];
            if (b < 0 || level.random.nextDouble() >= chance) continue;
            bays.setStackInSlot(b, ItemStack.EMPTY);
            roleBay[r] = -1;
            bayState[b] = BAY_EMPTY;
            any = true;
            if (!raidLevel.readable(members, missingMask())) {
                volume.clear();
                volumeTotal = 0;
                dirtyBays = true;
                level.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.5f, 1.4f);
                break;
            }
        }
        if (any) {
            setChanged();
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.4f);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, 8, 0.3, 0.05, 0.3, 0.01);
            }
        }
    }

    public boolean isRecirculating() {
        return recirculating;
    }

    // ---------------------------------------------------------------- network link and status

    /** Air temperature here (see {@link com.gitgaming.datacenter.heat.Ambient}), refreshed every second. */
    private double ambient = ServerRackBlockEntity.AMBIENT;
    /** Extra degrees of a heat wave the controller reports (incident). */
    private double ambientBonus;

    /** The air temperature the array cools towards: the place's ambient plus any heat wave. */
    public double getAmbient() {
        return ambient + ambientBonus;
    }

    /** Set by the controller every tick: degrees a heat wave adds to the ambient (0 without one). */
    public void setAmbientBonus(double degrees) {
        this.ambientBonus = degrees;
    }

    public void link(BlockPos controller, long now, boolean powered) {
        this.controllerPos = controller;
        this.lastLinkTick = now;
        this.networkPowered = powered;
    }

    private boolean isPowered(long now) {
        return controllerPos != null && networkPowered && now - lastLinkTick <= LINK_TIMEOUT;
    }

    public Status getStatus() {
        if (level == null || !isPowered(level.getGameTime())) return Status.OFFLINE;
        if (arrayId == null) return Status.NO_ARRAY;
        if (critical) return Status.CRITICAL;
        int missing = missingMask();
        if (!raidLevel.readable(members, missing)) return Status.FAILED;
        if (rebuilding()) return Status.REBUILDING;
        if (missing != 0) return Status.DEGRADED;
        return Status.OPTIMAL;
    }

    private boolean canRead() {
        if (level == null || arrayId == null || !isPowered(level.getGameTime())) return false;
        if (critical && !Config.hardcore()) return false;
        return raidLevel.readable(members, missingMask());
    }

    private boolean canWrite() {
        return canRead() && temperature < Config.THROTTLE_TEMP.get();
    }

    /** Heat pulled out by a chiller this tick (never below ambient). */
    public void chill(double degrees) {
        degrees *= com.gitgaming.datacenter.storage.Airflow.containmentFactor(containment);
        temperature = Math.max(getAmbient(), temperature - degrees);
        lastChilled = level == null ? 0 : level.getGameTime();
    }

    private long lastChilled = -1000;

    /** True while a chiller is cooling this block. */
    public boolean isChilled() {
        return level != null && level.getGameTime() - lastChilled < 40;
    }

    public double getTemperature() {
        return temperature;
    }

    /** FE/t drawn by the shelf and its drives. */
    public long power() {
        double total = Config.ARRAY_IDLE.get();
        for (int b = 0; b < BAYS; b++) {
            if (bays.getStackInSlot(b).getItem() instanceof DriveItem d) total += d.getTier().powerFactor() * Config.DRIVE_USAGE.get();
        }
        if (rebuilding()) total += Config.ARRAY_REBUILD_USAGE.get();
        return Math.round(total);
    }

    // ---------------------------------------------------------------- StorageProvider

    private void activity(boolean write, boolean cached) {
        if (level != null) lastActivity = level.getGameTime();
        if (cached) return;
        double heat = write ? raidLevel.writeHeat() : (raidLevel.parity() && missingMask() != 0 ? 2.0 : 1.0);
        temperature += Config.ACTIVITY_HEAT.get() * heat;
    }

    @Override
    public long insert(ItemStack template, long amount, boolean simulate, boolean existingOnly, boolean cached, int mask) {
        if (!StorageProvider.visible(lun, mask) || !canWrite() || amount <= 0) return 0;
        ItemKey key = new ItemKey(template);
        Long have = volume.get(key);
        if (existingOnly != (have != null)) return 0;
        if (have == null && volume.size() >= totalTypes()) return 0;
        long before = have == null ? 0 : have;
        long n = Math.min(com.gitgaming.datacenter.storage.FluidUnits.maxInsert(template, before, totalCapacity() - volumeTotal, amount),
                com.gitgaming.datacenter.storage.FluidUnits.allowance(template, (long) writeTokens));
        if (n <= 0) return 0;
        if (!simulate) {
            volume.put(have == null ? new ItemKey(template.copyWithCount(1)) : key, before + n);
            long units = com.gitgaming.datacenter.storage.FluidUnits.units(template, before + n) - com.gitgaming.datacenter.storage.FluidUnits.units(template, before);
            volumeTotal += units;
            writeTokens -= units;
            activity(true, cached);
            setChanged();
        }
        return n;
    }

    @Override
    public long extract(ItemStack template, long amount, boolean simulate, boolean cached, int mask) {
        if (!StorageProvider.visible(lun, mask) || !canRead() || amount <= 0) return 0;
        ItemKey key = new ItemKey(template);
        Long have = volume.get(key);
        if (have == null) return 0;
        long n = Math.min(Math.min(amount, have), com.gitgaming.datacenter.storage.FluidUnits.allowance(template, (long) readTokens));
        if (n <= 0) return 0;
        if (!simulate) {
            if (n >= have) volume.remove(key);
            else volume.put(key, have - n);
            long units = com.gitgaming.datacenter.storage.FluidUnits.units(template, have) - com.gitgaming.datacenter.storage.FluidUnits.units(template, have - n);
            volumeTotal -= units;
            readTokens -= units;
            activity(false, cached);
            setChanged();
        }
        return n;
    }

    @Override
    public long count(ItemStack template, int mask) {
        if (!StorageProvider.visible(lun, mask) || !canRead()) return 0;
        return volume.getOrDefault(new ItemKey(template), 0L);
    }

    @Override
    public void collect(Map<ItemKey, Long> out, int mask) {
        if (!StorageProvider.visible(lun, mask) || !canRead()) return;
        volume.forEach((k, v) -> out.merge(k, v, Long::sum));
    }

    @Override
    public long[] capacityInfo() {
        if (!canRead()) return new long[4];
        return new long[]{volumeTotal, totalCapacity(), volume.size(), totalTypes()};
    }

    /** SAN volume of this array, -1 when unassigned. */
    private int lun = -1;

    public String raidLabel() {
        return raidLevel.label();
    }

    public int lun() {
        return lun;
    }

    public void setLun(int lun) {
        this.lun = lun;
        setChanged();
    }

    public boolean isEmpty() {
        if (!volume.isEmpty()) return false;
        for (int b = 0; b < BAYS; b++) if (!bays.getStackInSlot(b).isEmpty()) return false;
        return true;
    }

    /** The shelf keeps its drives and data when broken, like a shulker box. */
    public ItemStack asItem(HolderLookup.Provider registries) {
        ItemStack stack = new ItemStack(getBlockState().getBlock());
        if (!isEmpty()) BlockItem.setBlockEntityData(stack, getType(), saveCustomOnly(registries));
        return stack;
    }

    // ---------------------------------------------------------------- client visuals

    private int visualHash(long now) {
        int h = getStatus().ordinal();
        for (int b = 0; b < BAYS; b++) h = h * 31 + bayVisual(b);
        return h * 2 + (now - lastActivity < ACTIVITY_TICKS ? 1 : 0);
    }

    private int bayVisual(int b) {
        int tier = bays.getStackInSlot(b).getItem() instanceof DriveItem d ? d.getTier().ordinal() : 0;
        return bayState[b] | tier << 3;
    }

    private void syncVisual(Level level, long now) {
        int v = visualHash(now);
        if (v != lastSentVisual) {
            lastSentVisual = v;
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public int clientBayState(int b) {
        return clientBays[b] & 7;
    }

    public int clientBayTier(int b) {
        return clientBays[b] >> 3 & 3;
    }

    public Status clientStatus() {
        return Status.values()[Mth.clamp(clientStatus, 0, Status.values().length - 1)];
    }

    public boolean clientActive() {
        return clientActive;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        int[] v = new int[BAYS];
        for (int b = 0; b < BAYS; b++) v[b] = bayVisual(b);
        tag.putIntArray("vis", v);
        tag.putInt("visStatus", getStatus().ordinal());
        tag.putBoolean("visActive", level != null && level.getGameTime() - lastActivity < ACTIVITY_TICKS);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ---------------------------------------------------------------- persistence / menu

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("bays", bays.serializeNBT(registries));
        tag.putString("level", raidLevel.name());
        tag.putInt("lun", lun);
        if (arrayId != null) {
            tag.putUUID("arrayId", arrayId);
            tag.putInt("members", members);
            tag.putLong("memberCapacity", memberCapacity);
            tag.putInt("memberTypes", memberTypes);
            tag.putIntArray("rebuild", rebuild);
        }
        List<StoredStack> list = new ArrayList<>(volume.size());
        volume.forEach((k, v) -> list.add(new StoredStack(k.stack(), v)));
        DriveContents.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), new DriveContents(list))
                .result().ifPresent(t -> tag.put("volume", t));
        tag.putDouble("temperature", temperature);
        tag.putInt("containment", containment);
        tag.putBoolean("critical", critical);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("bays")) {
            ItemStackHandler saved = new ItemStackHandler();
            saved.deserializeNBT(registries, tag.getCompound("bays"));
            for (int i = 0; i < BAYS; i++) bays.setStackInSlot(i, i < saved.getSlots() ? saved.getStackInSlot(i) : ItemStack.EMPTY);
        }
        lun = tag.contains("lun") ? tag.getInt("lun") : -1;
        if (tag.contains("level")) {
            try {
                raidLevel = RaidLevel.valueOf(tag.getString("level"));
            } catch (IllegalArgumentException ignored) {
                raidLevel = RaidLevel.RAID5;
            }
        }
        if (tag.hasUUID("arrayId")) {
            arrayId = tag.getUUID("arrayId");
            members = Math.min(tag.getInt("members"), BAYS);
            memberCapacity = tag.getLong("memberCapacity");
            memberTypes = tag.getInt("memberTypes");
            int[] saved = tag.getIntArray("rebuild");
            rebuild = new int[members];
            Arrays.fill(rebuild, -1);
            System.arraycopy(saved, 0, rebuild, 0, Math.min(saved.length, members));
        }
        if (tag.contains("volume")) {
            volume.clear();
            volumeTotal = 0;
            DriveContents.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("volume")).result()
                    .ifPresent(c -> {
                        for (StoredStack e : c.entries()) volume.merge(new ItemKey(e.template()), e.count(), Long::sum);
                        volume.forEach((k, v) -> volumeTotal += com.gitgaming.datacenter.storage.FluidUnits.units(k.stack(), v));
                    });
        }
        if (tag.contains("temperature")) temperature = tag.getDouble("temperature");
        critical = tag.getBoolean("critical");
        dirtyBays = true;
        // sent by getUpdateTag; only present on the client
        if (tag.contains("vis", Tag.TAG_INT_ARRAY)) {
            int[] v = tag.getIntArray("vis");
            clientBays = Arrays.copyOf(v, BAYS);
            clientStatus = tag.getInt("visStatus");
            clientActive = tag.getBoolean("visActive");
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.storage_array");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new StorageArrayMenu(containerId, inventory, this);
    }
}
