package com.gitgaming.datacenter.block.entity;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.CoolingFanBlock;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.RackMenu;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.storage.DriveContents;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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

import java.util.Arrays;
import java.util.Map;

public class ServerRackBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOTS = 8;
    public static final double AMBIENT = 20.0;
    /** Ticks a rack stays linked after the controller last reported in. */
    private static final int LINK_TIMEOUT = 5;
    /** How long a drive LED keeps blinking after a read/write. */
    private static final int ACTIVITY_TICKS = 20;

    public enum Status { OFFLINE, ONLINE, THROTTLED, CRITICAL }

    private final ItemStackHandler drives = createDriveHandler(this::onDrivesChanged);
    private double temperature = AMBIENT;
    private boolean critical;
    @Nullable
    private BlockPos controllerPos;
    private long lastLinkTick = Long.MIN_VALUE / 2;
    private boolean networkPowered;
    private final long[] lastActivity = new long[SLOTS];
    private int fanCount;
    private int lastSentVisual = -1;
    /** Client-side copy of the packed visual state (see {@link #computeVisual}). */
    private int clientVisual;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) Math.round(temperature * 10);
                case 1 -> getStatus().ordinal();
                case 2 -> fanCount;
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
    }

    public static ItemStackHandler createDriveHandler(Runnable onChange) {
        return new ItemStackHandler(SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                onChange.run();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getItem() instanceof DriveItem;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
    }

    private void onDrivesChanged() {
        setChanged();
    }

    public ItemStackHandler getDrives() {
        return drives;
    }

    public ContainerData getData() {
        return data;
    }

    // ---------------------------------------------------------------- ticking

    public static void serverTick(Level level, BlockPos pos, BlockState state, ServerRackBlockEntity rack) {
        rack.tickServer(level);
    }

    private void tickServer(Level level) {
        long now = level.getGameTime();
        if (now % 20 == 0) fanCount = countFans(level);

        boolean powered = isPowered(now);
        boolean hardcore = Config.hardcore();
        boolean running = powered && (!critical || hardcore);

        double gen = 0;
        if (running) {
            for (int i = 0; i < SLOTS; i++) {
                if (drives.getStackInSlot(i).getItem() instanceof DriveItem d) {
                    gen += d.getTier().heatFactor() * Config.HEAT_PER_DRIVE.get();
                }
            }
        }
        double cooling = Config.PASSIVE_COOLING.get() + fanCount * Config.FAN_COOLING.get();
        double criticalTemp = Config.CRITICAL_TEMP.get();
        temperature = Mth.clamp(temperature + gen - cooling, AMBIENT, criticalTemp + 25.0);

        if (temperature >= criticalTemp) critical = true;
        else if (temperature < Config.THROTTLE_TEMP.get()) critical = false;

        if (critical && hardcore && powered && now % 20 == 0) corruptDrives(level);
        if (now % 4 == 0) syncVisual(level, now);
        if (now % 100 == 0) setChanged();
    }

    /** Fans touching either half of the cabinet (up to 10 faces). */
    private int countFans(Level level) {
        int n = 0;
        BlockPos top = worldPosition.above();
        for (Direction d : Direction.values()) {
            if (d != Direction.UP && level.getBlockState(worldPosition.relative(d)).getBlock() instanceof CoolingFanBlock) n++;
            if (d != Direction.DOWN && level.getBlockState(top.relative(d)).getBlock() instanceof CoolingFanBlock) n++;
        }
        return n;
    }

    private void corruptDrives(Level level) {
        double chance = Config.CORRUPTION_CHANCE.get();
        boolean any = false;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack drive = drives.getStackInSlot(i);
            if (drive.getItem() instanceof DriveItem && level.random.nextDouble() < chance
                    && DriveItem.corrupt(drive, level.random)) {
                any = true;
                lastActivity[i] = level.getGameTime();
            }
        }
        if (any) {
            setChanged();
            level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.4f);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 2.0,
                        worldPosition.getZ() + 0.5, 6, 0.3, 0.05, 0.3, 0.01);
            }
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

    public double getTemperature() {
        return temperature;
    }

    /** Extra FE/t drawn by the drives in this rack. */
    public long drivePower() {
        double total = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (drives.getStackInSlot(i).getItem() instanceof DriveItem d) {
                total += d.getTier().powerFactor() * Config.DRIVE_USAGE.get();
            }
        }
        return Math.round(total);
    }

    // ---------------------------------------------------------------- storage

    private void markActivity(int slot) {
        if (level != null) lastActivity[slot] = level.getGameTime();
        temperature += Config.ACTIVITY_HEAT.get();
    }

    /**
     * @param existingOnly first pass: only drives that already hold this item; second pass: only the others.
     */
    public long insert(ItemStack template, long amount, boolean simulate, boolean existingOnly) {
        if (!canWrite()) return 0;
        long done = 0;
        for (int i = 0; i < SLOTS && done < amount; i++) {
            ItemStack drive = drives.getStackInSlot(i);
            if (!(drive.getItem() instanceof DriveItem)) continue;
            if (existingOnly != DriveItem.contains(drive, template)) continue;
            long n = DriveItem.insert(drive, template, amount - done, simulate);
            if (n > 0 && !simulate) markActivity(i);
            done += n;
        }
        if (done > 0 && !simulate) setChanged();
        return done;
    }

    public long extract(ItemStack template, long amount, boolean simulate) {
        if (!canRead()) return 0;
        long done = 0;
        for (int i = 0; i < SLOTS && done < amount; i++) {
            ItemStack drive = drives.getStackInSlot(i);
            if (!(drive.getItem() instanceof DriveItem)) continue;
            long n = DriveItem.extract(drive, template, amount - done, simulate);
            if (n > 0 && !simulate) markActivity(i);
            done += n;
        }
        if (done > 0 && !simulate) setChanged();
        return done;
    }

    public long count(ItemStack template) {
        if (!canRead()) return 0;
        long total = 0;
        for (int i = 0; i < SLOTS; i++) total += DriveItem.count(drives.getStackInSlot(i), template);
        return total;
    }

    public void collect(Map<ItemKey, Long> out) {
        if (!canRead()) return;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack drive = drives.getStackInSlot(i);
            if (!(drive.getItem() instanceof DriveItem)) continue;
            for (StoredStack e : DriveItem.contents(drive).entries()) {
                out.merge(new ItemKey(e.template()), e.count(), Long::sum);
            }
        }
    }

    /** @return {used, capacity, types, maxTypes} of the readable drives. */
    public long[] capacityInfo() {
        long[] r = new long[4];
        if (!canRead()) return r;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack drive = drives.getStackInSlot(i);
            if (!(drive.getItem() instanceof DriveItem d)) continue;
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
            ItemStack stack = drives.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                drives.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    // ---------------------------------------------------------------- client visuals

    /**
     * Packed visual state: bits 0-1 status, bits 2-9 per-slot activity, bits 10-25 per-slot tier (2 bits each,
     * 0 = empty, otherwise tier ordinal + 1).
     */
    private int computeVisual(long now) {
        int v = getStatus().ordinal();
        for (int i = 0; i < SLOTS; i++) {
            if (now - lastActivity[i] < ACTIVITY_TICKS) v |= 1 << (2 + i);
            if (drives.getStackInSlot(i).getItem() instanceof DriveItem d) {
                v |= (d.getTier().ordinal() + 1) << (10 + 2 * i);
            }
        }
        return v;
    }

    private void syncVisual(Level level, long now) {
        int v = computeVisual(now);
        if (v != lastSentVisual) {
            lastSentVisual = v;
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public Status clientStatus() {
        return Status.values()[clientVisual & 3];
    }

    public boolean clientActive(int slot) {
        return (clientVisual & (1 << (2 + slot))) != 0;
    }

    /** @return -1 for an empty slot, otherwise the tier ordinal. */
    public int clientTier(int slot) {
        return ((clientVisual >> (10 + 2 * slot)) & 3) - 1;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("visual", level == null ? 0 : computeVisual(level.getGameTime()));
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
        tag.put("drives", drives.serializeNBT(registries));
        tag.putDouble("temperature", temperature);
        tag.putBoolean("critical", critical);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("drives")) {
            // read into a scratch handler: deserializeNBT resizes to the saved "Size", which may be older/smaller
            ItemStackHandler saved = new ItemStackHandler();
            saved.deserializeNBT(registries, tag.getCompound("drives"));
            for (int i = 0; i < SLOTS; i++) {
                drives.setStackInSlot(i, i < saved.getSlots() ? saved.getStackInSlot(i) : ItemStack.EMPTY);
            }
        }
        if (tag.contains("temperature")) temperature = tag.getDouble("temperature");
        critical = tag.getBoolean("critical");
        // Sent by getUpdateTag; only present on the client.
        if (tag.contains("visual")) clientVisual = tag.getInt("visual");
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
