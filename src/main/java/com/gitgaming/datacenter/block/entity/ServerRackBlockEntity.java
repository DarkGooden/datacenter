package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.CoolingFanBlock;
import com.gitgaming.datacenter.item.CpuItem;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.item.GpuItem;
import com.gitgaming.datacenter.item.MotherboardItem;
import com.gitgaming.datacenter.item.OsMediaItem;
import com.gitgaming.datacenter.storage.Chassis;
import com.gitgaming.datacenter.storage.OsRole;
import com.gitgaming.datacenter.item.RamItem;
import com.gitgaming.datacenter.item.ServerItem;
import com.gitgaming.datacenter.menu.RackMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.storage.DriveContents;
import com.gitgaming.datacenter.storage.DriveTier;
import com.gitgaming.datacenter.storage.StorageProvider;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.ServerParts;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Lower half of a server cabinet. Holds 8 server slots; each server has its own parts (2 CPUs, 4 RAM, 2 drives).
 * A server only boots with at least one CPU and one RAM module; only booted servers serve their drives.
 * <p>
 * The parts live here (one handler per slot) while a server is mounted, and are packed into the server item's
 * {@link ServerParts} component whenever it leaves the rack (see {@link ServerBayHandler}).
 */
public class ServerRackBlockEntity extends BlockEntity implements MenuProvider, StorageProvider {
    public static final int SLOTS = 8;
    public static final double AMBIENT = 20.0;

    /** Degrees per tick that passive cooling and {@code fans} remove at {@code temperature}: proportional to the gap to ambient. */
    public static double airCooling(double temperature, double fans, double ambient) {
        double rate = Config.PASSIVE_COOLING.get() + fans * Config.FAN_COOLING.get();
        return rate * Math.max(0.0, temperature - ambient) / Config.COOLING_REFERENCE.get();
    }
    /** Ticks a rack stays linked after the controller last reported in. */
    private static final int LINK_TIMEOUT = 5;
    /** How long a drive LED keeps blinking after a read/write. */
    private static final int ACTIVITY_TICKS = 20;
    /** Server face shown when a server has no drives. */
    public static final int FACE_DISKLESS = 3;

    public enum Status { OFFLINE, ONLINE, THROTTLED, CRITICAL }

    /** What a server is doing, from missing hardware to running its OS. */
    /** PSU_FAULT: a failed power supply (incident), until a PSU module is used on the rack. */
    public enum ServerState { PSU_FAULT, NO_BOARD, NO_CPU, NO_RAM, NO_BOOT_DRIVE, NO_OS, INSTALLING, RUNNING }

    private final ServerBayHandler servers = new ServerBayHandler();
    private final ItemStackHandler[] parts = new ItemStackHandler[SLOTS];
    private final boolean[] overclock = new boolean[SLOTS];
    /** RAID 1: bay 2 mirrors bay 1. */
    private final boolean[] raid = new boolean[SLOTS];
    /** RAID 1 mirror holds the same data as the primary (checked every second). */
    private final boolean[] mirrorSynced = new boolean[SLOTS];
    /** OS installation progress in ticks per server, -1 when not installing. */
    private final int[] install = new int[SLOTS];
    /** SAN volume of each server's data drives, -1 when unassigned. */
    private final int[] lun = new int[SLOTS];
    /** Failed power supply per server (psu_fault incident). */
    private final boolean[] psuFault = new boolean[SLOTS];
    private double temperature = AMBIENT;
    private boolean critical;
    /** Share (0-1) of the compute GPUs mining DataCoin, set by the controller every tick. */
    private double miningLoad;
    private long miningLoadTick = Long.MIN_VALUE / 2;
    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;
    private boolean networkPowered;
    private final long[] lastActivity = new long[SLOTS];
    private double fanCount;
    /** Air temperature here (see {@link com.gitgaming.datacenter.heat.Ambient}), refreshed every second. */
    private double ambient = AMBIENT;
    /** Extra degrees of a heat wave the controller reports (incident). */
    private double ambientBonus;
    private boolean recirculating;
    /** {@link com.gitgaming.datacenter.storage.Airflow#containment} bits. */
    private int containment;
    private long lastSentVisual = -1;
    /** Client-side copy of the packed visual state (see {@link #computeVisual}). */
    private long clientVisual;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) Math.round(temperature * 10);
                case 1 -> getStatus().ordinal();
                case 2 -> (int) Math.round(fanCount * 10) + (recirculating ? 1000 : 0) + containment * 2000;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public ServerRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SERVER_RACK.get(), pos, state);
        Arrays.fill(lastActivity, -1000L);
        Arrays.fill(install, -1);
        Arrays.fill(lun, -1);
        for (int i = 0; i < SLOTS; i++) {
            final int slot = i;
            parts[i] = createPartsHandler(this::setChanged, () -> ServerItem.chassis(servers.getStackInSlot(slot)));
        }
    }

    /**
     * Validates the parts of a server. The motherboard enables sockets and DIMMs, the chassis enables bays and PCIe
     * slots. Also used client-side by the server menu.
     */
    public static ItemStackHandler createPartsHandler(Runnable onChange, java.util.function.Supplier<Chassis> chassis) {
        return new ItemStackHandler(ServerParts.SIZE) {
            @Override
            protected void onContentsChanged(int slot) {
                onChange.run();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slotEnabled(slot, chassis.get(), getStackInSlot(ServerParts.BOARD)) && accepts(slot, stack);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                // the board cannot come out while CPUs or RAM sit on it
                if (slot == ServerParts.BOARD) {
                    for (int i = ServerParts.CPU0; i < ServerParts.DRIVE0; i++) if (!getStackInSlot(i).isEmpty()) return ItemStack.EMPTY;
                }
                return super.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
    }

    /** Whether a parts slot exists on this chassis / motherboard combination. */
    public static boolean slotEnabled(int slot, Chassis chassis, ItemStack board) {
        if (slot < ServerParts.RAM0) return slot - ServerParts.CPU0 < MotherboardItem.sockets(board);
        if (slot < ServerParts.DRIVE0) return slot - ServerParts.RAM0 < MotherboardItem.dimms(board);
        if (slot < ServerParts.GPU0) return slot - ServerParts.DRIVE0 < chassis.bays;
        if (slot < ServerParts.BOARD) return slot - ServerParts.GPU0 < chassis.pcie;
        return true;
    }

    private static boolean accepts(int slot, ItemStack stack) {
        if (slot < ServerParts.RAM0) return stack.getItem() instanceof CpuItem;
        if (slot < ServerParts.DRIVE0) return stack.getItem() instanceof RamItem;
        if (slot < ServerParts.GPU0) {
            return stack.getItem() instanceof DriveItem d && d.getTier() != DriveTier.TAPE
                    && !stack.has(ModComponents.INSTALLED_OS.get());
        }
        if (slot < ServerParts.BOARD) return stack.getItem() instanceof GpuItem;
        if (slot == ServerParts.BOARD) return stack.getItem() instanceof MotherboardItem;
        if (slot == ServerParts.BOOT) {
            return stack.getItem() instanceof DriveItem d && d.getTier() != DriveTier.TAPE && DriveItem.contents(stack).types() == 0;
        }
        return stack.getItem() instanceof OsMediaItem;
    }

    /** Server slots. Taking a server out packs its parts into the item; putting one in unpacks them. */
    public class ServerBayHandler extends ItemStackHandler {
        ServerBayHandler() {
            super(SLOTS);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof ServerItem;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        /**
         * EMPTY clears the slot's parts; a stack carrying a parts component replaces them; a bare chassis
         * (as stored here) keeps them.
         */
        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (stack.isEmpty()) {
                clearParts(slot);
                super.setStackInSlot(slot, ItemStack.EMPTY);
                return;
            }
            ItemStack bare = stack.copyWithCount(1);
            if (stack.has(ModComponents.SERVER_PARTS.get())) {
                ServerParts p = ServerItem.parts(stack);
                for (int i = 0; i < ServerParts.SIZE; i++) parts[slot].setStackInSlot(i, p.get(i).copy());
                overclock[slot] = p.overclock();
                raid[slot] = p.raid();
                mirrorSynced[slot] = false;
                install[slot] = -1;
                bare.remove(ModComponents.SERVER_PARTS.get());
            }
            super.setStackInSlot(slot, bare);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !isItemValid(slot, stack) || !getStackInSlot(slot).isEmpty()) return stack;
            if (!simulate) setStackInSlot(slot, stack.copyWithCount(1));
            return stack.getCount() == 1 ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || getStackInSlot(slot).isEmpty()) return ItemStack.EMPTY;
            ItemStack out = packed(slot);
            if (!simulate) setStackInSlot(slot, ItemStack.EMPTY);
            return out;
        }

        /** Stores a bare chassis without touching the parts (loading). */
        void setRaw(int slot, ItemStack stack) {
            stacks.set(slot, stack);
        }

        /** The server in this slot as an item, with its parts. */
        public ItemStack packed(int slot) {
            ItemStack chassis = getStackInSlot(slot);
            if (chassis.isEmpty()) return ItemStack.EMPTY;
            ItemStack out = chassis.copy();
            List<ItemStack> list = new ArrayList<>(ServerParts.SIZE);
            for (int i = 0; i < ServerParts.SIZE; i++) list.add(parts[slot].getStackInSlot(i).copy());
            out.set(ModComponents.SERVER_PARTS.get(), new ServerParts(list, overclock[slot], raid[slot]));
            return out;
        }
    }

    private void clearParts(int slot) {
        for (int i = 0; i < ServerParts.SIZE; i++) parts[slot].setStackInSlot(i, ItemStack.EMPTY);
        overclock[slot] = false;
        raid[slot] = false;
        mirrorSynced[slot] = false;
        install[slot] = -1;
        lun[slot] = -1;
    }

    public ServerBayHandler getServers() {
        return servers;
    }

    public ItemStackHandler getParts(int slot) {
        return parts[slot];
    }

    public boolean hasServer(int slot) {
        return !servers.getStackInSlot(slot).isEmpty();
    }

    public boolean isOverclocked(int slot) {
        return overclock[slot];
    }

    public void toggleOverclock(int slot) {
        if (!hasServer(slot)) return;
        overclock[slot] = !overclock[slot];
        setChanged();
    }

    public boolean isRaid(int slot) {
        return raid[slot];
    }

    public boolean isRaidSynced(int slot) {
        return raid[slot] && mirrorSynced[slot];
    }

    /**
     * Turns RAID 1 on or off. Turning it on needs two drives of the same tier, the second one empty (or already
     * identical): the first drive is copied onto it.
     *
     * @return false if RAID could not be enabled
     */
    public boolean toggleRaid(int slot) {
        if (!hasServer(slot)) return false;
        if (raid[slot]) {
            raid[slot] = false;
            mirrorSynced[slot] = false;
            setChanged();
            return true;
        }
        ItemStack a = bay(slot, 0), b = bay(slot, 1);
        if (!(a.getItem() instanceof DriveItem da) || !(b.getItem() instanceof DriveItem db) || da.getTier() != db.getTier()) {
            return false;
        }
        DriveContents ca = DriveItem.contents(a), cb = DriveItem.contents(b);
        if (cb.types() > 0 && !cb.equals(ca)) return false;
        b.set(ModComponents.DRIVE_CONTENTS.get(), ca);
        raid[slot] = true;
        mirrorSynced[slot] = true;
        setChanged();
        return true;
    }

    private ItemStack bay(int slot, int b) {
        return parts[slot].getStackInSlot(ServerParts.DRIVE0 + b);
    }

    /** RAID 1: the drive that serves data (bay 1, or bay 2 when bay 1 is missing). */
    private ItemStack primary(int slot) {
        ItemStack a = bay(slot, 0);
        if (a.getItem() instanceof DriveItem) return a;
        ItemStack b = bay(slot, 1);
        return b.getItem() instanceof DriveItem ? b : ItemStack.EMPTY;
    }

    /** RAID 1: copies the primary's data onto the mirror after a write. */
    private void syncMirror(int slot) {
        if (!raid[slot] || !mirrorSynced[slot]) return;
        ItemStack a = bay(slot, 0), b = bay(slot, 1);
        if (a.getItem() instanceof DriveItem && b.getItem() instanceof DriveItem) {
            b.set(ModComponents.DRIVE_CONTENTS.get(), DriveItem.contents(a));
        }
    }

    /**
     * Once a second: checks every RAID 1 array. A blank replacement drive of the same tier is rebuilt from the
     * primary; a missing or different drive leaves the array degraded (data still served from the primary).
     */
    private void checkRaid(Level level) {
        for (int s = 0; s < SLOTS; s++) {
            if (!raid[s]) {
                mirrorSynced[s] = false;
                continue;
            }
            ItemStack a = bay(s, 0), b = bay(s, 1);
            boolean was = mirrorSynced[s];
            if (a.getItem() instanceof DriveItem da && b.getItem() instanceof DriveItem db && da.getTier() == db.getTier()) {
                DriveContents ca = DriveItem.contents(a), cb = DriveItem.contents(b);
                if (cb.equals(ca)) {
                    mirrorSynced[s] = true;
                } else if (cb.types() == 0) {
                    b.set(ModComponents.DRIVE_CONTENTS.get(), ca);
                    mirrorSynced[s] = true;
                    level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.5f, 1.6f);
                } else {
                    mirrorSynced[s] = false;
                }
            } else {
                mirrorSynced[s] = false;
            }
            if (was != mirrorSynced[s]) setChanged();
        }
    }

    public ContainerData getData() {
        return data;
    }

    // ---------------------------------------------------------------- server introspection

    public Chassis chassis(int slot) {
        return ServerItem.chassis(servers.getStackInSlot(slot));
    }

    private ItemStack board(int slot) {
        return parts[slot].getStackInSlot(ServerParts.BOARD);
    }

    private int sockets(int slot) {
        return Math.min(ServerParts.CPUS, MotherboardItem.sockets(board(slot)));
    }

    private int dimms(int slot) {
        return Math.min(ServerParts.RAMS, MotherboardItem.dimms(board(slot)));
    }

    /** Powered on: board, at least one CPU in a socket and one RAM module in a DIMM slot. */
    public boolean hardwareOk(int slot) {
        return state(slot).ordinal() > ServerState.NO_RAM.ordinal();
    }

    public boolean hasPsuFault(int slot) {
        return slot >= 0 && slot < SLOTS && psuFault[slot];
    }

    public void setPsuFault(int slot, boolean fault) {
        if (slot < 0 || slot >= SLOTS || psuFault[slot] == fault) return;
        psuFault[slot] = fault;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    /** Replaces the first failed power supply; false if none failed. */
    public boolean replacePsu() {
        for (int s = 0; s < SLOTS; s++) {
            if (psuFault[s]) {
                setPsuFault(s, false);
                return true;
            }
        }
        return false;
    }

    /** Operating system on the boot drive, or null. */
    @Nullable
    public OsRole role(int slot) {
        return parts[slot].getStackInSlot(ServerParts.BOOT).get(ModComponents.INSTALLED_OS.get());
    }

    public ServerState state(int slot) {
        if (!hasServer(slot) || !(board(slot).getItem() instanceof MotherboardItem)) return ServerState.NO_BOARD;
        if (psuFault[slot]) return ServerState.PSU_FAULT;
        if (serverCores(slot) == 0) return ServerState.NO_CPU;
        if (serverRam(slot) == 0) return ServerState.NO_RAM;
        if (install[slot] >= 0) return ServerState.INSTALLING;
        if (!(parts[slot].getStackInSlot(ServerParts.BOOT).getItem() instanceof DriveItem)) return ServerState.NO_BOOT_DRIVE;
        if (role(slot) == null) return ServerState.NO_OS;
        return ServerState.RUNNING;
    }

    /** Running its operating system. */
    public boolean isBooted(int slot) {
        return state(slot) == ServerState.RUNNING;
    }

    public int installPercent(int slot) {
        if (install[slot] < 0) return 0;
        return Math.min(100, install[slot] * 100 / Math.max(1, Config.OS_INSTALL_SECONDS.get() * 20));
    }

    /**
     * Starts installing the OS of the media in the media slot onto the boot drive (wiping the old one).
     *
     * @return null when started, otherwise the reason as a translation key
     */
    @Nullable
    public String startInstall(int slot) {
        if (!hasServer(slot)) return "message.datacenter.os.no_server";
        if (install[slot] >= 0) return "message.datacenter.os.busy";
        if (!hardwareOk(slot)) return "message.datacenter.os.no_hardware";
        if (!(parts[slot].getStackInSlot(ServerParts.BOOT).getItem() instanceof DriveItem)) return "message.datacenter.os.no_boot";
        if (!(parts[slot].getStackInSlot(ServerParts.MEDIA).getItem() instanceof OsMediaItem)) return "message.datacenter.os.no_media";
        if (critical && !Config.hardcore()) return "message.datacenter.os.overheated";
        if (!canRead()) return "message.datacenter.os.no_power";
        install[slot] = 0;
        setChanged();
        return null;
    }

    private void tickInstalls(Level level) {
        int total = Config.OS_INSTALL_SECONDS.get() * 20;
        for (int s = 0; s < SLOTS; s++) {
            if (install[s] < 0) continue;
            ItemStack boot = parts[s].getStackInSlot(ServerParts.BOOT);
            ItemStack media = parts[s].getStackInSlot(ServerParts.MEDIA);
            boolean ok = canRead() && hasServer(s) && boot.getItem() instanceof DriveItem && media.getItem() instanceof OsMediaItem
                    && board(s).getItem() instanceof MotherboardItem && serverCores(s) > 0 && serverRam(s) > 0;
            if (!ok) {
                install[s] = -1;
                setChanged();
                continue;
            }
            lastActivity[s] = level.getGameTime();
            if (++install[s] >= total) {
                install[s] = -1;
                ItemStack installed = boot.copy();
                installed.set(ModComponents.INSTALLED_OS.get(), ((OsMediaItem) media.getItem()).role());
                parts[s].setStackInSlot(ServerParts.BOOT, installed);
                com.gitgaming.datacenter.registry.ModSounds.play(level, worldPosition, com.gitgaming.datacenter.registry.ModSounds.TASK_DONE, 0.6f);
                setChanged();
            }
        }
    }

    public int serverCores(int slot) {
        int cores = 0;
        for (int i = ServerParts.CPU0; i < ServerParts.CPU0 + sockets(slot); i++) {
            if (parts[slot].getStackInSlot(i).getItem() instanceof CpuItem c) cores += c.getTier().cores();
        }
        return cores;
    }

    public int serverRam(int slot) {
        int gb = 0;
        for (int i = ServerParts.RAM0; i < ServerParts.RAM0 + dimms(slot); i++) {
            if (parts[slot].getStackInSlot(i).getItem() instanceof RamItem r) gb += r.getGigabytes();
        }
        return gb;
    }

    /** True when every installed RAM module is ECC (and there is at least one). */
    public boolean serverEcc(int slot) {
        boolean any = false;
        for (int i = ServerParts.RAM0; i < ServerParts.RAM0 + dimms(slot); i++) {
            ItemStack s = parts[slot].getStackInSlot(i);
            if (s.getItem() instanceof RamItem r) {
                if (!r.isEcc()) return false;
                any = true;
            }
        }
        return any;
    }

    /** Drives of booted servers, i.e. the storage this rack serves. Index = slot * DRIVES + bay. */
    private boolean servesStorage(int s) {
        OsRole r = role(s);
        return isBooted(s) && r != null && r.servesStorage();
    }

    public void setMiningLoad(double load, long now) {
        miningLoad = load;
        miningLoadTick = now;
    }

    /** Heat and power multiplier of the GPUs of server {@code s}: mining runs them flat out. */
    private double gpuLoad(int s) {
        if (level == null || level.getGameTime() - miningLoadTick > 40 || computeShare(s) <= 0) return 1.0;
        return 1.0 + miningLoad * (Config.CRYPTO_MINING_HEAT.get() - 1.0);
    }

    private double computeShare(int s) {
        OsRole r = role(s);
        if (!isBooted(s) || r == null || !r.computes()) return 0;
        return r == OsRole.HYPERVISOR ? Config.HYPERVISOR_EFFICIENCY.get() : 1.0;
    }

    public int lun(int slot) {
        return lun[slot];
    }

    public void setLun(int slot, int value) {
        lun[slot] = value;
        setChanged();
    }

    /** Whether a server's data drives are exported (storage or hypervisor OS) - SAN devices of this rack. */
    public boolean isStorageServer(int slot) {
        return servesStorage(slot);
    }

    private List<ItemStack> onlineDrives() {
        return onlineDrives(StorageProvider.ALL);
    }

    private List<ItemStack> onlineDrives(int mask) {
        List<ItemStack> out = new ArrayList<>();
        for (int s = 0; s < SLOTS; s++) {
            if (servesStorage(s) && StorageProvider.visible(lun[s], mask)) out.addAll(serverDrives(s));
        }
        return out;
    }

    /** Readable data drives of one server (the RAID 1 primary, or every drive in its bays). */
    private List<ItemStack> serverDrives(int s) {
        List<ItemStack> out = new ArrayList<>();
        if (raid[s]) {
            ItemStack p = primary(s);
            if (!p.isEmpty()) out.add(p);
            return out;
        }
        for (int b = 0; b < chassis(s).bays; b++) {
            ItemStack d = parts[s].getStackInSlot(ServerParts.DRIVE0 + b);
            if (d.getItem() instanceof DriveItem) out.add(d);
        }
        return out;
    }

    /** Compute cores (COMPUTE / HYPERVISOR servers, overclock included) for autocrafting; 0 when the rack cannot run. */
    public double computeCores() {
        if (!canRead()) return 0;
        double cores = 0;
        for (int s = 0; s < SLOTS; s++) {
            cores += serverCores(s) * computeShare(s) * (overclock[s] ? Config.OVERCLOCK_SPEED.get() : 1.0);
        }
        return cores;
    }

    /** Cores of every running server (any OS): they set the network's I/O budget. */
    public double ioCores() {
        if (!canRead()) return 0;
        double cores = 0;
        for (int s = 0; s < SLOTS; s++) {
            if (isBooted(s)) cores += serverCores(s) * (overclock[s] ? Config.OVERCLOCK_SPEED.get() : 1.0);
        }
        return cores;
    }

    /** GB of RAM of the compute servers; 0 when the rack cannot run. */
    public int computeRam() {
        if (!canRead()) return 0;
        double gb = 0;
        for (int s = 0; s < SLOTS; s++) gb += serverRam(s) * computeShare(s);
        return (int) Math.round(gb);
    }

    /** Extra crafts per tick from the GPUs of compute servers (overclock included); 0 when the rack cannot run. */
    public double computeGpuCrafts() {
        if (!canRead()) return 0;
        double crafts = 0;
        for (int s = 0; s < SLOTS; s++) {
            crafts += serverGpuCrafts(s) * computeShare(s) * (overclock[s] ? Config.OVERCLOCK_SPEED.get() : 1.0);
        }
        return crafts;
    }

    public int serverGpuCrafts(int slot) {
        int crafts = 0;
        for (int i = 0; i < Math.min(ServerParts.GPUS, chassis(slot).pcie); i++) {
            if (parts[slot].getStackInSlot(ServerParts.GPU0 + i).getItem() instanceof GpuItem g) crafts += g.getTier().crafts;
        }
        return crafts;
    }

    public int bootedServers() {
        int n = 0;
        for (int s = 0; s < SLOTS; s++) if (isBooted(s)) n++;
        return n;
    }

    // ---------------------------------------------------------------- ticking

    public static void serverTick(Level level, BlockPos pos, BlockState state, ServerRackBlockEntity rack) {
        rack.tickServer(level);
    }

    private void tickServer(Level level) {
        long now = level.getGameTime();
        if (now % 20 == 0) {
            net.minecraft.core.Direction front = getBlockState().getValue(com.gitgaming.datacenter.block.ServerRackBlock.FACING);
            containment = com.gitgaming.datacenter.storage.Airflow.containment(level, worldPosition, front, 2);
            fanCount = com.gitgaming.datacenter.storage.Airflow.fans(level, worldPosition, front, true)
                    * com.gitgaming.datacenter.storage.Airflow.containmentFactor(containment);
            recirculating = com.gitgaming.datacenter.storage.Airflow.recirculating(level, worldPosition, front);
            ambient = com.gitgaming.datacenter.heat.Ambient.at(level, worldPosition);
            for (int s = 0; s < SLOTS; s++) if (psuFault[s] && !hasServer(s)) setPsuFault(s, false);  // the server was swapped
            checkRaid(level);
        }
        tickInstalls(level);

        boolean powered = isPowered(now);
        boolean hardcore = Config.hardcore();
        boolean running = powered && (!critical || hardcore);

        double gen = 0;
        if (running) {
            for (int s = 0; s < SLOTS; s++) {
                if (!hardwareOk(s)) continue;
                double oc = overclock[s] ? Config.OVERCLOCK_HEAT.get() : 1.0;
                double server = 0;
                for (int i = 0; i < ServerParts.SIZE; i++) {
                    ItemStack p = parts[s].getStackInSlot(i);
                    if (p.getItem() instanceof DriveItem d) server += d.getTier().heatFactor() * Config.HEAT_PER_DRIVE.get();
                    else if (p.getItem() instanceof CpuItem c) server += c.getTier().heatFactor() * Config.CPU_HEAT.get() * oc;
                    else if (p.getItem() instanceof RamItem) server += Config.RAM_HEAT.get();
                    else if (p.getItem() instanceof GpuItem g) server += g.getTier().heatFactor * Config.CPU_HEAT.get() * oc * gpuLoad(s);
                }
                gen += server * chassis(s).heatFactor;
            }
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

        if (critical && hardcore && powered && now % 20 == 0) {
            corruptDrives(level);
            burnOverclockedCpus(level);
        }
        if (now % 4 == 0) syncVisual(level, now);
        if (now % 100 == 0) setChanged();
    }

    public boolean isRecirculating() {
        return recirculating;
    }

    public double effectiveFans() {
        return fanCount;
    }

    private void corruptDrives(Level level) {
        double chance = Config.CORRUPTION_CHANCE.get();
        boolean any = false;
        for (int s = 0; s < SLOTS; s++) {
            if (!isBooted(s) || serverEcc(s)) continue; // ECC memory protects the server's data
            if (isRaidSynced(s)) {
                // RAID 1: a single failed drive is rebuilt from its mirror; only a double failure loses data
                boolean hitA = level.random.nextDouble() < chance, hitB = level.random.nextDouble() < chance;
                if (hitA && hitB && DriveItem.corrupt(bay(s, 0), level.random)) {
                    syncMirror(s);
                    any = true;
                    lastActivity[s] = level.getGameTime();
                } else if (hitA || hitB) {
                    level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.5f, 1.6f);
                }
                continue;
            }
            for (int b = 0; b < ServerParts.DRIVES; b++) {
                ItemStack drive = parts[s].getStackInSlot(ServerParts.DRIVE0 + b);
                if (drive.getItem() instanceof DriveItem && level.random.nextDouble() < chance
                        && DriveItem.corrupt(drive, level.random)) {
                    any = true;
                    lastActivity[s] = level.getGameTime();
                }
            }
        }
        if (any) {
            setChanged();
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.4f);
            smoke(level, 6);
        }
    }

    /** HARDCORE, critical rack: overclocked CPUs and DataCoin-mining GPUs may burn out. */
    private void burnOverclockedCpus(Level level) {
        double chance = Config.CPU_BURN_CHANCE.get();
        boolean any = false;
        for (int s = 0; s < SLOTS; s++) {
            if (!hasServer(s)) continue;
            if (overclock[s]) {
                for (int i = ServerParts.CPU0; i < ServerParts.CPU0 + ServerParts.CPUS; i++) {
                    if (parts[s].getStackInSlot(i).getItem() instanceof CpuItem && level.random.nextDouble() < chance) {
                        parts[s].setStackInSlot(i, ItemStack.EMPTY);
                        any = true;
                    }
                }
            }
            // GPUs mining DataCoin run flat out: in a critical rack they burn like overclocked CPUs, by the mining share
            if (gpuLoad(s) > 1.0) {
                for (int i = ServerParts.GPU0; i < ServerParts.GPU0 + ServerParts.GPUS; i++) {
                    if (parts[s].getStackInSlot(i).getItem() instanceof GpuItem && level.random.nextDouble() < chance * miningLoad) {
                        parts[s].setStackInSlot(i, ItemStack.EMPTY);
                        any = true;
                    }
                }
            }
        }
        if (any) {
            level.playSound(null, worldPosition, SoundEvents.GENERIC_BURN, SoundSource.BLOCKS, 0.8f, 0.8f);
            smoke(level, 12);
        }
    }

    private void smoke(Level level, int count) {
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 2.0,
                    worldPosition.getZ() + 0.5, count, 0.3, 0.05, 0.3, 0.01);
        }
    }

    // ---------------------------------------------------------------- network link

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
        if (critical) return Status.CRITICAL;
        if (temperature >= Config.THROTTLE_TEMP.get()) return Status.THROTTLED;
        return Status.ONLINE;
    }

    public boolean canRead() {
        return level != null && isPowered(level.getGameTime()) && (!critical || Config.hardcore());
    }

    public boolean canWrite() {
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

    /** The air temperature the rack cools towards: the place's ambient plus any heat wave. */
    public double getAmbient() {
        return ambient + ambientBonus;
    }

    /** Set by the controller every tick: degrees a heat wave adds to the ambient (0 without one). */
    public void setAmbientBonus(double degrees) {
        this.ambientBonus = degrees;
    }

    /** Extra FE/t drawn by the servers in this rack (drives, CPUs, RAM of booted servers). */
    public long serverPower() {
        double total = 0;
        for (int s = 0; s < SLOTS; s++) {
            if (!hardwareOk(s)) continue;
            if (install[s] >= 0) total += Config.OS_INSTALL_USAGE.get();
            for (int i = 0; i < ServerParts.SIZE; i++) {
                ItemStack p = parts[s].getStackInSlot(i);
                if (p.getItem() instanceof DriveItem d) total += d.getTier().powerFactor() * Config.DRIVE_USAGE.get();
                else if (p.getItem() instanceof CpuItem c) {
                    total += c.getTier().powerFactor() * Config.CPU_USAGE.get() * (overclock[s] ? Config.OVERCLOCK_HEAT.get() : 1.0);
                } else if (p.getItem() instanceof RamItem) total += Config.RAM_USAGE.get();
                else if (p.getItem() instanceof GpuItem g) total += g.getTier().powerFactor * Config.CPU_USAGE.get() * gpuLoad(s);
            }
        }
        return Math.round(total);
    }

    // ---------------------------------------------------------------- storage

    private void markActivity(int server, boolean cached) {
        if (level != null) lastActivity[server] = level.getGameTime();
        if (!cached) temperature += Config.ACTIVITY_HEAT.get();
    }

    private interface DriveVisitor {
        /** @return true to stop */
        boolean visit(int server, ItemStack drive);
    }

    private void forEachOnlineDrive(int mask, DriveVisitor v) {
        for (int s = 0; s < SLOTS; s++) {
            if (!servesStorage(s) || !StorageProvider.visible(lun[s], mask)) continue;
            if (raid[s]) {
                ItemStack p = primary(s);
                if (!p.isEmpty() && v.visit(s, p)) return;
                continue;
            }
            for (int b = 0; b < chassis(s).bays; b++) {
                ItemStack d = parts[s].getStackInSlot(ServerParts.DRIVE0 + b);
                if (d.getItem() instanceof DriveItem && v.visit(s, d)) return;
            }
        }
    }

    /**
     * @param existingOnly first pass: only drives that already hold this item; second pass: only the others.
     * @param cached       the item type is in the network RAM cache: the write does not heat the rack.
     */
    public long insert(ItemStack template, long amount, boolean simulate, boolean existingOnly, boolean cached, int mask) {
        if (!canWrite()) return 0;
        long[] done = {0};
        forEachOnlineDrive(mask, (s, drive) -> {
            if (existingOnly != DriveItem.contains(drive, template)) return false;
            long n = DriveItem.insert(drive, template, amount - done[0], simulate);
            if (n > 0 && !simulate) {
                markActivity(s, cached);
                syncMirror(s);
            }
            done[0] += n;
            return done[0] >= amount;
        });
        if (done[0] > 0 && !simulate) setChanged();
        return done[0];
    }

    public long extract(ItemStack template, long amount, boolean simulate, boolean cached, int mask) {
        if (!canRead()) return 0;
        long[] done = {0};
        forEachOnlineDrive(mask, (s, drive) -> {
            long n = DriveItem.extract(drive, template, amount - done[0], simulate);
            if (n > 0 && !simulate) {
                markActivity(s, cached);
                syncMirror(s);
            }
            done[0] += n;
            return done[0] >= amount;
        });
        if (done[0] > 0 && !simulate) setChanged();
        return done[0];
    }

    public long count(ItemStack template, int mask) {
        if (!canRead()) return 0;
        long total = 0;
        for (ItemStack d : onlineDrives(mask)) total += DriveItem.count(d, template);
        return total;
    }

    public void collect(Map<ItemKey, Long> out, int mask) {
        if (!canRead()) return;
        for (ItemStack d : onlineDrives(mask)) {
            for (StoredStack e : DriveItem.contents(d).entries()) {
                out.merge(new ItemKey(e.template()), e.count(), Long::sum);
            }
        }
    }

    /** @return {used, capacity, types, maxTypes} of the readable drives. */
    public long[] capacityInfo() {
        return capacityInfo(StorageProvider.ALL);
    }

    /** @return {used, capacity, types, maxTypes} of the readable drives of one server. */
    public long[] serverCapacity(int slot) {
        long[] r = new long[4];
        if (!canRead() || !servesStorage(slot)) return r;
        for (ItemStack drive : serverDrives(slot)) add(r, drive);
        return r;
    }

    private static void add(long[] r, ItemStack drive) {
        DriveItem d = (DriveItem) drive.getItem();
        DriveContents c = DriveItem.contents(drive);
        r[0] += c.totalItems();
        r[1] += d.getTier().capacity();
        r[2] += c.types();
        r[3] += d.getTier().maxTypes();
    }

    private long[] capacityInfo(int mask) {
        long[] r = new long[4];
        if (!canRead()) return r;
        for (ItemStack drive : onlineDrives(mask)) {
            DriveItem d = (DriveItem) drive.getItem();
            DriveContents c = DriveItem.contents(drive);
            r[0] += c.totalItems();
            r[1] += d.getTier().capacity();
            r[2] += c.types();
            r[3] += d.getTier().maxTypes();
        }
        return r;
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = servers.packed(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                servers.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    // ---------------------------------------------------------------- client visuals

    /**
     * Packed visual state: bits 0-1 status; then 6 bits per server slot starting at bit 2:
     * present, booted, active, overclock, face (2 bits: 0-2 drive tier of the first drive, 3 = diskless).
     */
    private long computeVisual(long now) {
        long v = getStatus().ordinal();
        for (int s = 0; s < SLOTS; s++) {
            if (!hasServer(s)) continue;
            long bits = 1;
            if (isBooted(s)) bits |= 2;
            if (now - lastActivity[s] < ACTIVITY_TICKS) bits |= 4;
            if (overclock[s]) bits |= 8;
            int face = FACE_DISKLESS;
            for (int b = 0; b < ServerParts.DRIVES; b++) {
                if (parts[s].getStackInSlot(ServerParts.DRIVE0 + b).getItem() instanceof DriveItem d) {
                    face = d.getTier().ordinal();
                    break;
                }
            }
            bits |= (long) face << 4;
            v |= bits << (2 + 6 * s);
        }
        return v;
    }

    private void syncVisual(Level level, long now) {
        long v = computeVisual(now);
        if (v != lastSentVisual) {
            lastSentVisual = v;
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    private long clientBits(int slot) {
        return (clientVisual >>> (2 + 6 * slot)) & 63;
    }

    public Status clientStatus() {
        return Status.values()[(int) (clientVisual & 3)];
    }

    public boolean clientPresent(int slot) {
        return (clientBits(slot) & 1) != 0;
    }

    public boolean clientBooted(int slot) {
        return (clientBits(slot) & 2) != 0;
    }

    public boolean clientActive(int slot) {
        return (clientBits(slot) & 4) != 0;
    }

    public boolean clientOverclock(int slot) {
        return (clientBits(slot) & 8) != 0;
    }

    /** 0-2 drive tier shown on the bezel, {@link #FACE_DISKLESS} for a server without drives. */
    public int clientFace(int slot) {
        return (int) ((clientBits(slot) >> 4) & 3);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("visual", level == null ? 0 : computeVisual(level.getGameTime()));
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ---------------------------------------------------------------- persistence

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("recirculating", recirculating);
        tag.putInt("containment", containment);
        tag.put("servers", servers.serializeNBT(registries));
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            CompoundTag p = parts[i].serializeNBT(registries);
            p.putBoolean("overclock", overclock[i]);
            p.putBoolean("raid", raid[i]);
            p.putBoolean("synced", mirrorSynced[i]);
            p.putInt("install", install[i]);
            p.putInt("lun", lun[i]);
            p.putBoolean("psuFault", psuFault[i]);
            list.add(p);
        }
        tag.put("parts", list);
        tag.putDouble("temperature", temperature);
        tag.putBoolean("critical", critical);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("servers")) {
            // read into a scratch handler: deserializeNBT resizes to the saved "Size"
            ItemStackHandler saved = new ItemStackHandler();
            saved.deserializeNBT(registries, tag.getCompound("servers"));
            for (int i = 0; i < SLOTS; i++) {
                ItemStack s = i < saved.getSlots() ? saved.getStackInSlot(i).copy() : ItemStack.EMPTY;
                s.remove(ModComponents.SERVER_PARTS.get());
                servers.setRaw(i, s);
            }
        }
        if (tag.contains("parts")) {
            ListTag list = tag.getList("parts", Tag.TAG_COMPOUND);
            for (int i = 0; i < SLOTS && i < list.size(); i++) {
                CompoundTag p = list.getCompound(i);
                ItemStackHandler saved = new ItemStackHandler();
                saved.deserializeNBT(registries, p);
                for (int k = 0; k < ServerParts.SIZE; k++) {
                    parts[i].setStackInSlot(k, k < saved.getSlots() ? saved.getStackInSlot(k) : ItemStack.EMPTY);
                }
                overclock[i] = p.getBoolean("overclock");
                raid[i] = p.getBoolean("raid");
                mirrorSynced[i] = p.getBoolean("synced");
                install[i] = p.contains("install") ? p.getInt("install") : -1;
                lun[i] = p.contains("lun") ? p.getInt("lun") : -1;
                psuFault[i] = p.getBoolean("psuFault");
            }
        }
        if (tag.contains("temperature")) temperature = tag.getDouble("temperature");
        critical = tag.getBoolean("critical");
        // Sent by getUpdateTag; only present on the client.
        if (tag.contains("visual")) clientVisual = tag.getLong("visual");
    }

    // ---------------------------------------------------------------- menu

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.server_rack");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RackMenu(containerId, inventory, this);
    }
}
