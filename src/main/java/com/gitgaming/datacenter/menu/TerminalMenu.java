package com.gitgaming.datacenter.menu;

import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.network.TerminalContentsPayload;
import com.gitgaming.datacenter.network.TerminalMessagePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import com.gitgaming.datacenter.registry.ModBlocks;
import com.gitgaming.datacenter.registry.ModMenus;
import com.gitgaming.datacenter.storage.ItemKey;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Terminal menu. Only the player inventory is made of real slots; the network grid is virtual and is
 * synced with {@link TerminalContentsPayload}, while clicks on it arrive as
 * {@link com.gitgaming.datacenter.network.TerminalActionPayload}.
 */
public class TerminalMenu extends AbstractContainerMenu {
    public static final int GRID_X = 8, GRID_Y = 30, COLS = 9, ROWS = 5;
    public static final int INV_X = 8, INV_Y = 137, HOTBAR_Y = 195;

    public static final int ACTION_TAKE_STACK = 0;
    public static final int ACTION_TAKE_HALF = 1;
    public static final int ACTION_TAKE_TO_INVENTORY = 2;
    public static final int ACTION_INSERT_ALL = 3;
    public static final int ACTION_INSERT_ONE = 4;
    public static final int ACTION_CRAFT = 5;
    public static final int ACTION_CANCEL_JOBS = 6;
    /** Shift-click on an inventory slot (amount = slot index): goes through the same path as the grid actions. */
    public static final int ACTION_INSERT_SLOT = 7;
    /** Cancels one job: amount = its place in the queue, template = its target (checked on the server). */
    public static final int ACTION_CANCEL_JOB = 8;
    /** Fills the carried container (bucket, tank item...) with the template's fluid. */
    public static final int ACTION_FILL = 9;

    private static final int SYNC_INTERVAL = 10;
    /** Refresh interval for terminals beyond the network's RAM session limit. */
    private static final int BUSY_SYNC_INTERVAL = 60;

    private final Player player;
    private final ContainerLevelAccess access;
    @Nullable
    private final TerminalHost terminal;

    // server-side sync state
    private int syncCooldown;
    private int lastHash;
    private boolean everSent;
    private boolean busyServer;
    /** What the client has: only the differences are sent. */
    private final Map<ItemKey, Long> sent = new HashMap<>();

    // client-side view
    private final Map<ItemKey, Long> clientItems = new LinkedHashMap<>();
    private List<StoredStack> entries = List.of();
    private List<com.gitgaming.datacenter.crafting.JobView> jobs = List.of();
    private NetworkStats stats = NetworkStats.OFFLINE;
    private boolean busy;
    private int revision;
    private Component message = Component.empty();
    private long messageTime;

    public TerminalMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, null, buf.readBlockPos(), true);
    }

    public TerminalMenu(int containerId, Inventory inventory, TerminalBlockEntity terminal) {
        this(containerId, inventory, terminal, terminal.getBlockPos(), true);
    }

    /** A host that is not a block (Wireless Terminal); pos is only used as the menu's reference point. */
    public TerminalMenu(int containerId, Inventory inventory, TerminalHost host, BlockPos pos) {
        this(containerId, inventory, (TerminalHost) host, pos, true);
    }

    private TerminalMenu(int containerId, Inventory inventory, @Nullable TerminalHost terminal, BlockPos pos, boolean unused) {
        super(ModMenus.TERMINAL.get(), containerId);
        this.player = inventory.player;
        this.terminal = terminal;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * 18, HOTBAR_Y));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return terminal == null || terminal.stillValid(player);
    }

    /** Cloud Terminal actions waiting for their round trip. */
    private record Pending(long due, int action, ItemStack template, int amount) {}

    private final java.util.ArrayDeque<Pending> pending = new java.util.ArrayDeque<>();

    private int latency() {
        return terminal == null ? 0 : terminal.latency();
    }

    private int mask() {
        return terminal == null ? 0 : terminal.lunMask();
    }

    @Nullable
    private ControllerBlockEntity controller() {
        return terminal == null ? null : terminal.getOnlineController();
    }

    // ---------------------------------------------------------------- server

    /** Takes exactly up to {@code count} of an item into the player's inventory (dev test bot); returns how many. */
    public int botTake(ServerPlayer sp, ItemStack template, int count) {
        ControllerBlockEntity c = controller();
        if (c == null || template.isEmpty() || com.gitgaming.datacenter.storage.FluidUnits.isFluid(template)) return 0;
        int got = 0;
        while (got < count) {
            long n = c.extract(template, Math.min(template.getMaxStackSize(), count - got), false, mask());
            if (n <= 0) break;
            ItemStack stack = template.copyWithCount((int) n);
            sp.getInventory().add(stack);
            got += (int) n - stack.getCount();
            if (!stack.isEmpty()) {
                c.insert(stack, stack.getCount(), false, mask());
                break;
            }
        }
        return got;
    }

    /** What this terminal shows (server side), for the dev test bot that has no screen. */
    public Map<com.gitgaming.datacenter.storage.ItemKey, Long> botContents() {
        ControllerBlockEntity c = controller();
        return c == null ? Map.of() : c.contents(mask());
    }

    /** Why the terminal would refuse an action (the red line a player reads on screen), or null. For the dev test bot. */
    @Nullable
    public String botProblem() {
        ControllerBlockEntity c = controller();
        if (c == null) return Component.translatable("message.datacenter.terminal_offline").getString();
        if (!c.hasCompute()) return Component.translatable("message.datacenter.no_compute").getString();
        return null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (terminal != null && player instanceof ServerPlayer sp) {
            long now = sp.level().getGameTime();
            while (!pending.isEmpty() && pending.peek().due() <= now) {
                Pending p = pending.poll();
                runAction(sp, p.action(), p.template(), p.amount());
            }
            ControllerBlockEntity c = controller();
            boolean allowed = c == null || c.sessionAllowed(this);
            if (allowed != !busyServer) {
                busyServer = !allowed;
                syncCooldown = 0;
            }
            if (--syncCooldown <= 0) {
                syncCooldown = (allowed ? SYNC_INTERVAL : BUSY_SYNC_INTERVAL) + latency();
                sendContents(sp, false);
            }
        }
    }

    private void sendContents(ServerPlayer sp, boolean force) {
        ControllerBlockEntity c = controller();
        Map<ItemKey, Long> now = c == null ? Map.of() : c.contents(mask());
        NetworkStats st = c == null ? NetworkStats.OFFLINE : c.stats();
        List<StoredStack> delta = new ArrayList<>();
        now.forEach((key, count) -> {
            Long old = sent.get(key);
            if (old == null || old.longValue() != count) delta.add(new StoredStack(key.stack(), count));
        });
        for (ItemKey key : sent.keySet()) {
            if (!now.containsKey(key)) delta.add(new StoredStack(key.stack(), 0));
        }
        List<com.gitgaming.datacenter.crafting.JobView> jobs = c == null ? List.of() : c.jobViews();
        List<ItemStack> patterns = c == null ? List.of() : c.patternOutputs();
        int hash = 31 * (31 * (31 * st.hashCode() + jobs.hashCode()) + ItemStack.hashStackList(patterns)) + Boolean.hashCode(busyServer);
        if (!force && everSent && delta.isEmpty() && hash == lastHash) return;
        boolean full = !everSent;
        if (!everSent && c != null && mask() == 0 && com.gitgaming.datacenter.Config.SAN_REQUIRE_MAPPING.get()) {
            PacketDistributor.sendToPlayer(sp, new TerminalMessagePayload(containerId,
                    Component.translatable("message.datacenter.san.unmapped").withStyle(ChatFormatting.GOLD)));
        }
        everSent = true;
        lastHash = hash;
        sent.clear();
        sent.putAll(now);
        PacketDistributor.sendToPlayer(sp, new TerminalContentsPayload(containerId, delta, st, busyServer, full, jobs, patterns));
    }

    public void handleAction(ServerPlayer sp, int action, ItemStack template, int amount) {
        int lag = latency();
        if (lag > 0) {
            if (pending.size() < 32) pending.add(new Pending(sp.level().getGameTime() + lag, action, template.copy(), amount));
            return;
        }
        runAction(sp, action, template, amount);
    }

    private void runAction(ServerPlayer sp, int action, ItemStack template, int amount) {
        ControllerBlockEntity c = controller();
        if (c == null) return;
        if (terminal != null && !c.payCloud(terminal.actionCost())) {
            PacketDistributor.sendToPlayer(sp, new TerminalMessagePayload(containerId,
                    Component.translatable("message.datacenter.cloud.no_energy").withStyle(ChatFormatting.RED)));
            return;
        }
        ItemStack carried = getCarried();
        if (!c.hasCompute() && action != ACTION_CANCEL_JOBS && action != ACTION_CANCEL_JOB) {
            PacketDistributor.sendToPlayer(sp, new TerminalMessagePayload(containerId,
                    Component.translatable("message.datacenter.no_compute").withStyle(ChatFormatting.RED)));
            return;
        }
        switch (action) {
            case ACTION_CRAFT -> {
                if (template.isEmpty() || amount <= 0) return;
                Component msg = c.requestCraft(template, Math.min(amount, 4096));
                PacketDistributor.sendToPlayer(sp, new TerminalMessagePayload(containerId, msg));
            }
            case ACTION_CANCEL_JOBS -> {
                c.cancelJobs();
                PacketDistributor.sendToPlayer(sp, new TerminalMessagePayload(containerId,
                        Component.translatable("message.datacenter.craft.cancelled")));
            }
            case ACTION_FILL -> {
                if (template.isEmpty() || carried.isEmpty() || !com.gitgaming.datacenter.storage.FluidUnits.isFluid(template)) return;
                var fluid = com.gitgaming.datacenter.storage.FluidUnits.fluid(template, 1);
                var handler = new com.gitgaming.datacenter.storage.NetworkFluidHandler(() -> c, this::mask, fluid);
                var r = net.neoforged.neoforge.fluids.FluidUtil.tryFillContainerAndStow(carried, handler,
                        new net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper(sp.getInventory()), Integer.MAX_VALUE, sp, true);
                if (r.isSuccess()) setCarried(r.getResult());
            }
            case ACTION_INSERT_ALL, ACTION_INSERT_ONE -> {
                if (carried.isEmpty()) return;
                if (action == ACTION_INSERT_ONE && pour(sp, c, carried)) break;
                long want = action == ACTION_INSERT_ALL ? carried.getCount() : 1;
                long n = c.insert(carried, want, false, mask());
                if (n > 0) {
                    carried.shrink((int) n);
                    setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                }
            }
            case ACTION_CANCEL_JOB -> {
                if (c.cancelJob(amount, template)) {
                    PacketDistributor.sendToPlayer(sp, new TerminalMessagePayload(containerId,
                            Component.translatable("message.datacenter.craft.job_cancelled", template.getHoverName())));
                }
            }
            case ACTION_INSERT_SLOT -> {
                if (amount < 0 || amount >= slots.size()) return;
                Slot slot = slots.get(amount);
                ItemStack stack = slot.getItem();
                if (stack.isEmpty() || !slot.mayPickup(sp)) return;
                long n = c.insert(stack, stack.getCount(), false, mask());
                if (n <= 0) return;
                stack.shrink((int) n);
                slot.setChanged();
            }
            case ACTION_TAKE_STACK, ACTION_TAKE_HALF -> {
                if (template.isEmpty() || !carried.isEmpty() || com.gitgaming.datacenter.storage.FluidUnits.isFluid(template)) return;
                long stored = c.count(template, mask());
                if (stored <= 0) return;
                int max = template.getMaxStackSize();
                long want = action == ACTION_TAKE_STACK
                        ? Math.min(max, stored)
                        : Math.max(1, (Math.min(max, stored) + 1) / 2);
                long got = c.extract(template, want, false, mask());
                if (got > 0) setCarried(template.copyWithCount((int) got));
            }
            case ACTION_TAKE_TO_INVENTORY -> {
                if (template.isEmpty() || com.gitgaming.datacenter.storage.FluidUnits.isFluid(template)) return;
                long got = c.extract(template, template.getMaxStackSize(), false, mask());
                if (got <= 0) return;
                ItemStack stack = template.copyWithCount((int) got);
                sp.getInventory().add(stack);
                if (!stack.isEmpty()) {
                    long back = c.insert(stack, stack.getCount(), false, mask());
                    stack.shrink((int) back);
                    if (!stack.isEmpty()) sp.drop(stack, false);
                }
            }
            default -> {
                return;
            }
        }
        broadcastChanges();
        sendContents(sp, true);
    }

    /** Right click with a container holding a fluid: pours the fluid into the network (false: not a fluid container). */
    private boolean pour(ServerPlayer sp, ControllerBlockEntity c, ItemStack carried) {
        if (net.neoforged.neoforge.fluids.FluidUtil.getFluidContained(carried).isEmpty()) return false;
        var handler = new com.gitgaming.datacenter.storage.NetworkFluidHandler(() -> c, this::mask, null);
        var r = net.neoforged.neoforge.fluids.FluidUtil.tryEmptyContainerAndStow(carried, handler,
                new net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper(sp.getInventory()), Integer.MAX_VALUE, sp, true);
        if (r.isSuccess()) setCarried(r.getResult());
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        if (p.level().isClientSide || index < 0 || index >= slots.size() || !slots.get(index).hasItem()) return ItemStack.EMPTY;
        // same path as the grid clicks, so a Cloud Terminal pays its round trip and its FE here too
        if (p instanceof ServerPlayer sp) handleAction(sp, ACTION_INSERT_SLOT, ItemStack.EMPTY, index);
        return ItemStack.EMPTY;
    }

    // ---------------------------------------------------------------- client

    public void setClientData(List<StoredStack> changes, NetworkStats stats, boolean busy, boolean full,
                              List<com.gitgaming.datacenter.crafting.JobView> jobs) {
        this.jobs = jobs;
        if (full) clientItems.clear();
        for (StoredStack e : changes) {
            ItemKey key = new ItemKey(e.template());
            if (e.count() <= 0) clientItems.remove(key);
            else clientItems.put(key, e.count());
        }
        List<StoredStack> list = new ArrayList<>(clientItems.size());
        clientItems.forEach((key, count) -> list.add(new StoredStack(key.stack(), count)));
        this.entries = list;
        this.stats = stats;
        this.busy = busy;
        this.revision++;
    }

    public void setClientMessage(Component message, long time) {
        this.message = message;
        this.messageTime = time;
    }

    public Component getMessage() {
        return message;
    }

    public long getMessageTime() {
        return messageTime;
    }

    public boolean isBusy() {
        return busy;
    }

    public List<StoredStack> getEntries() {
        return entries;
    }

    private List<ItemStack> patternOutputs = List.of();

    /** Client: what the network's Processing Patterns make (shown in the craft tab). */
    public void setPatternOutputs(List<ItemStack> outputs) {
        patternOutputs = outputs;
    }

    public List<ItemStack> getPatternOutputs() {
        return patternOutputs;
    }

    public List<com.gitgaming.datacenter.crafting.JobView> getJobs() {
        return jobs;
    }

    public NetworkStats getStats() {
        return stats;
    }

    public int getRevision() {
        return revision;
    }
}
