package com.gitgaming.datacenter.billing;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.block.entity.TerminalBlockEntity;
import com.gitgaming.datacenter.registry.ModBlockEntities;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Billing Console: runs up to 9 customer contracts on its network. Every second each contract counts whether the
 * service was up (see {@link ControllerBlockEntity#serviceUp}); at the end of a cycle ({@code contractCycle}) it
 * invoices the customer: the full pay when the cycle's uptime met the SLA, else the pay minus
 * {@code contractPenalty} and a breach. The currency goes into the autocrafting LUNs. After
 * {@code contractBreaches} breaches the customer cancels; with {@code contractForgive} each clean cycle wipes one
 * earlier breach. A disconnected console counts as downtime.
 */
public class BillingConsoleBlockEntity extends TerminalBlockEntity {
    public static final int SLOTS = 9;

    private final SimpleContainer contracts = new SimpleContainer(SLOTS) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof ContractItem;
        }

        @Override
        public boolean stillValid(Player player) {
            return BillingConsoleBlockEntity.this.stillValid(player);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            BillingConsoleBlockEntity.this.setChanged();
        }
    };

    public BillingConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BILLING_CONSOLE.get(), pos, state);
    }

    public SimpleContainer contracts() {
        return contracts;
    }

    /** CPU cores the running (not cancelled) contracts reserve, load spikes included. */
    public int activeCores() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = contracts.getItem(i);
            if (!(s.getItem() instanceof ContractItem c)) continue;
            ContractState st = ContractItem.state(s);
            if (st.running()) n += c.tier().cores() + (st.spike() > 0 ? c.tier().spikeCores() : 0);
        }
        return n;
    }

    /** Free storage the running contracts need. */
    public long activeStorage() {
        long n = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = contracts.getItem(i);
            if (s.getItem() instanceof ContractItem c && ContractItem.state(s).running()) n += c.tier().storage();
        }
        return n;
    }

    /** Contracts that still run (not cancelled). */
    public int activeContracts() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = contracts.getItem(i);
            if (s.getItem() instanceof ContractItem && ContractItem.state(s).running()) n++;
        }
        return n;
    }

    /** Running (not cancelled) contracts of one tier. */
    public int runningContracts(ContractTier tier) {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = contracts.getItem(i);
            if (s.getItem() instanceof ContractItem c && c.tier() == tier && ContractItem.state(s).running()) n++;
        }
        return n;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BillingConsoleBlockEntity b) {
        if (level.getGameTime() % 20 == 0) b.second(level);
    }

    private void second(Level level) {
        ControllerBlockEntity c = getOnlineController();
        boolean up = c != null && c.serviceUp();
        int cycle = Math.max(1, Config.CONTRACT_CYCLE.get());
        boolean changed = false, paid = false;
        boolean running = false;
        var server = level.getServer();
        com.gitgaming.datacenter.company.CompanyData companies = server == null ? null : com.gitgaming.datacenter.company.CompanyData.get(server);
        boolean gate = Config.STAGE_GATING.get() && (c == null || companies == null
                || companies.stage(c).ordinal() < com.gitgaming.datacenter.company.CompanyStage.COLOCATION.ordinal());
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = contracts.getItem(i);
            if (!(stack.getItem() instanceof ContractItem item)) continue;
            ContractState s = ContractItem.state(stack);
            if (s.cancelled()) continue;
            ContractTier tier = item.tier();
            boolean hold = gate && tier == ContractTier.ENTERPRISE;
            if (hold || s.held()) {
                if (hold != s.held()) {
                    stack.set(ModComponents.CONTRACT.get(), s.withHeld(hold));
                    changed = true;
                }
                if (hold) continue;
                s = s.withHeld(false);
            }
            int seconds = s.seconds() + 1, upS = s.up() + (up ? 1 : 0), breaches = s.breaches(), owed = s.owed(), last = s.last();
            int spike = Math.max(0, s.spike() - 1);
            if (spike == 0 && tier.spikeCores() > 0 && level.random.nextDouble() < 1.0 / Math.max(1, Config.CONTRACT_BURST_EVERY.get())) {
                spike = Config.CONTRACT_BURST_LENGTH.get();
            }
            long billed = s.billed();
            boolean cancelled = false;
            if (seconds >= cycle) {
                double uptime = 100.0 * upS / seconds;
                boolean met = uptime + 1e-9 >= tier.sla();
                owed += met ? tier.pay() : (int) Math.floor(tier.pay() * (1.0 - Config.CONTRACT_PENALTY.get()));
                if (!met) {
                    breaches++;
                    com.gitgaming.datacenter.incident.Incidents.report(level, worldPosition, c, com.gitgaming.datacenter.incident.Incidents.BREACH);
                }
                else if (breaches > 0 && Config.CONTRACT_FORGIVE.get()) breaches--;
                last = (int) Math.floor(uptime * 10);
                if (c != null && companies != null && level instanceof net.minecraft.server.level.ServerLevel sl) {
                    companies.recordCycle(sl, worldPosition, c, met ? tier.pay() : (int) Math.floor(tier.pay() * (1.0 - Config.CONTRACT_PENALTY.get())), met, last);
                    if (met && level.dimension() != Level.OVERWORLD) {
                        com.gitgaming.datacenter.incident.Incidents.award(level, worldPosition, c, com.gitgaming.datacenter.Datacenter.id("offworld"));
                    }
                }
                seconds = 0;
                upS = 0;
                cancelled = breaches >= Config.CONTRACT_BREACHES.get();
                if (cancelled) com.gitgaming.datacenter.incident.Incidents.report(level, worldPosition, c, com.gitgaming.datacenter.incident.Incidents.CANCELLED);
            }
            if (!cancelled) running = true;
            if (owed > 0 && c != null) {
                long stored = c.craftInsert(new ItemStack(Config.contractCurrency()), owed, false);
                if (stored > 0) {
                    owed -= (int) stored;
                    billed += stored;
                    paid = true;
                }
            }
            stack.set(ModComponents.CONTRACT.get(), new ContractState(seconds, upS, breaches, billed, owed, last, cancelled, cancelled ? 0 : spike, false));
            changed = true;
        }
        if (running && c != null && c.isOnline() && c.cores() < c.contractCores()) {
            com.gitgaming.datacenter.incident.Incidents.report(level, worldPosition, c, com.gitgaming.datacenter.incident.Incidents.NO_CORES);
        }
        if (paid) ModSounds.play(level, worldPosition, ModSounds.TASK_DONE, 0.4f);
        if (changed) setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, contracts.getItems(), registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contracts.getItems().clear();
        ContainerHelper.loadAllItems(tag, contracts.getItems(), registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.datacenter.billing_console");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new DispenserMenu(containerId, inventory, contracts);
    }
}
