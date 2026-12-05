package com.gitgaming.datacenter.crafting;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.storage.ItemKey;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The autocrafting side of a network controller: the job queue, crafting-table crafts done in storage, and the
 * furnaces and machines driven through Machine Interfaces. Items come from and go to the controller's crafting
 * LUNs; energy and the CPU count come from the controller.
 */
public final class CraftingEngine {
    public static final int MAX_JOBS = 8;

    private final ControllerBlockEntity c;
    private final List<CraftJob> jobs = new ArrayList<>();
    private String stallReason = "";

    public CraftingEngine(ControllerBlockEntity controller) {
        this.c = controller;
    }

    public List<CraftJob> getJobs() {
        return jobs;
    }

    /** Plans and queues a crafting job; returns a message for the player. */
    public Component requestCraft(ItemStack target, long amount) {
        Level level = c.getLevel();
        if (level == null || !c.isOnline()) return Component.translatable("message.datacenter.craft.offline").withStyle(ChatFormatting.RED);
        if (!c.hasCompute()) return Component.translatable("message.datacenter.craft.no_cpu").withStyle(ChatFormatting.RED);
        if (jobs.size() >= MAX_JOBS) return Component.translatable("message.datacenter.craft.queue_full").withStyle(ChatFormatting.RED);
        RecipeIndex index = RecipeIndex.of(level.getRecipeManager(), level.registryAccess());
        Map<Item, List<Pattern>> patterns = c.patternIndex();
        if (!index.isCraftable(target.getItem()) && !patterns.containsKey(target.getItem())) {
            return Component.translatable("message.datacenter.craft.no_recipe", target.getHoverName()).withStyle(ChatFormatting.RED);
        }
        Map<Item, Long> available = new HashMap<>();
        Map<ItemKey, Long> fluids = new HashMap<>();
        c.craftStock().forEach((k, n) -> {
            if (com.gitgaming.datacenter.storage.FluidUnits.isFluid(k.stack())) fluids.merge(k, n, Long::sum);
            else available.merge(k.stack().getItem(), n, Long::sum);
        });
        java.util.Set<Object> machines = new java.util.HashSet<>();
        for (AbstractFurnaceBlockEntity f : furnaceEntities(level)) machines.add(machineType(f));
        for (MachineSite m : c.machineSites()) {
            Object kind = siteKind(level, m);
            if (kind != null) machines.add(kind);
        }
        CraftingPlanner.Plan plan = CraftingPlanner.plan(index, level.registryAccess(), available, fluids, patterns,
                c.fluidPatternIndex(), target.getItem(), amount, machines);
        if (!plan.missing().isEmpty() || !plan.missingFluids().isEmpty()) {
            List<Component> parts = new ArrayList<>();
            plan.missing().forEach((item, count) -> parts.add(Component.literal(count + "× ").append(new ItemStack(item).getHoverName())));
            plan.missingFluids().forEach((key, mb) -> parts.add(Component.literal(mb + " mB ").append(key.stack().getHoverName())));
            MutableComponent list = Component.empty();
            for (int n = 0; n < parts.size(); n++) {
                if (n > 0) list.append(", ");
                if (n >= 4) {
                    list.append("…");
                    break;
                }
                list.append(parts.get(n));
            }
            return Component.translatable("message.datacenter.craft.missing", list).withStyle(ChatFormatting.RED);
        }
        long limit = (long) c.ramGb() * Config.CRAFT_ITEMS_PER_GB.get();
        if (plan.items() > limit) {
            long gb = (plan.items() + Config.CRAFT_ITEMS_PER_GB.get() - 1) / Config.CRAFT_ITEMS_PER_GB.get();
            return Component.translatable("message.datacenter.craft.no_ram", gb, c.ramGb()).withStyle(ChatFormatting.RED);
        }
        jobs.add(new CraftJob(target, amount, plan.steps()));
        c.setChanged();
        return Component.translatable("message.datacenter.craft.queued", amount, target.getHoverName(), plan.steps().size())
                .withStyle(ChatFormatting.GREEN);
    }

    public void cancelJobs() {
        jobs.clear();
        c.setChanged();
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
        c.setChanged();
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
        if (jobs.isEmpty() || !c.hasCompute()) return;
        // cores the customer contracts reserve are not used for crafting
        int crafts = Math.max(1, (int) (Math.max(0, c.cores() - c.contractCores()) / Config.CORES_PER_CRAFT.get())) + (int) c.craftGpuCrafts();
        int timeout = Config.CRAFT_STALL_TIMEOUT.get() * 20;
        tickStock = null;
        int j = 0;
        while (j < jobs.size()) {
            CraftJob job = jobs.get(j);
            boolean progress = runJob(level, job, crafts);
            if (job.isDone()) {
                jobs.remove(j);
                com.gitgaming.datacenter.registry.ModSounds.play(level, c.getBlockPos(), com.gitgaming.datacenter.registry.ModSounds.JOB_DONE, 0.5f);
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
        c.setChanged();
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
            if (Pattern.isPatternId(id)) {
                if (level.getGameTime() % 10 == 0) progress |= patternTick(level, job, id);
                break;
            }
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
            if (tickStock == null) tickStock = c.craftStock();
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
        if (!c.canPay(Config.OPERATION_COST.get())) return false;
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
        if (c.craftInsert(result, result.getCount(), true) < result.getCount()) {
            stallReason = "no room for " + result;
            return false;
        }
        List<ItemStack> taken = new ArrayList<>();
        for (ItemStack s : picked) {
            if (c.craftExtract(s, 1, false) < 1) {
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
        c.pay(Config.OPERATION_COST.get());
        c.countMoved(taken.size() + result.getCount());
        return true;
    }

    private List<AbstractFurnaceBlockEntity> furnaceEntities(Level level) {
        List<AbstractFurnaceBlockEntity> list = new ArrayList<>();
        for (BlockPos p : c.furnacePositions()) {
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

    /** What a machine site runs ({@link RecipeIndex#kind}): its MachineType, or the configured recipe type. */
    @javax.annotation.Nullable
    public static Object siteKind(Level level, MachineSite m) {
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
        for (MachineSite m : c.machineSites()) {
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
                long fits = c.craftInsert(peek, peek.getCount(), true);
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
            if (stock == null) stock = c.craftStock();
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
                long got = c.craftExtract(s, s.getCount(), false);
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

    /**
     * Runs one Processing Pattern step in the machines faced by the Pattern Providers holding that pattern: collects
     * the outputs (by-products too) from the machine, then sends one run of items and fluids to every machine that
     * takes all of it, until every remaining run is in a machine.
     */
    private boolean patternTick(Level level, CraftJob job, ResourceLocation id) {
        boolean progress = false;
        int found = 0, collected = 0, per = 1;
        Map<ItemKey, Long> stock = null;
        for (com.gitgaming.datacenter.block.entity.PatternProviderBlockEntity pp : c.patternProviders()) {
            Pattern pt = pp.find(id);
            if (pt == null) continue;
            net.neoforged.neoforge.items.IItemHandler h = pp.machineItems();
            net.neoforged.neoforge.fluids.capability.IFluidHandler fh = pp.machineFluids();
            if (h == null && fh == null) continue;
            found++;
            per = Math.max(1, pt.makesItem() ? pt.primary().getCount() : pt.fluidOutputs().get(0).getAmount());
            // collect
            if (h != null) {
                for (int slot = 0; slot < h.getSlots(); slot++) {
                    ItemStack st = h.getStackInSlot(slot);
                    if (st.isEmpty() || pt.outputs().stream().noneMatch(o -> ItemStack.isSameItemSameComponents(o, st))) continue;
                    if (pt.inputs().stream().anyMatch(i -> ItemStack.isSameItemSameComponents(i, st))) continue; // still an input
                    ItemStack peek = h.extractItem(slot, st.getCount(), true);
                    if (peek.isEmpty()) continue;
                    long fits = c.craftInsert(peek, peek.getCount(), true);
                    if (fits <= 0) continue;
                    ItemStack got = h.extractItem(slot, (int) fits, false);
                    if (got.isEmpty()) continue;
                    storeOrDrop(level, got);
                    if (ItemStack.isSameItemSameComponents(got, pt.primary())) collected += got.getCount();
                    progress = true;
                }
            }
            if (fh != null) {
                for (int i = 0; i < pt.fluidOutputs().size(); i++) {
                    net.neoforged.neoforge.fluids.FluidStack out = pt.fluidOutputs().get(i);
                    if (pt.fluids().stream().anyMatch(f -> net.neoforged.neoforge.fluids.FluidStack.isSameFluidSameComponents(f, out))) continue;
                    net.neoforged.neoforge.fluids.FluidStack peek = fh.drain(out.copyWithAmount(Integer.MAX_VALUE),
                            net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE);
                    if (peek.isEmpty()) continue;
                    ItemStack template = com.gitgaming.datacenter.storage.FluidUnits.template(peek);
                    long fits = c.craftInsert(template, peek.getAmount(), true);
                    if (fits <= 0) continue;
                    net.neoforged.neoforge.fluids.FluidStack got = fh.drain(out.copyWithAmount((int) fits),
                            net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    if (got.isEmpty()) continue;
                    c.craftInsert(template, got.getAmount(), false);
                    if (!pt.makesItem() && i == 0) collected += got.getAmount();
                    progress = true;
                }
            }
            // dispatch one run if the machine takes all of it
            if (job.remainingRuns() - job.dispatched() <= 0) continue;
            if ((!pt.inputs().isEmpty() && h == null) || (!pt.fluids().isEmpty() && fh == null)) continue;
            if (stock == null) stock = c.craftStock();
            Map<ItemKey, Long> reserved = new HashMap<>();
            boolean ok = true;
            for (ItemStack in : pt.inputs()) {
                ItemKey key = new ItemKey(in.copyWithCount(1));
                long free = stock.getOrDefault(key, 0L) - reserved.getOrDefault(key, 0L);
                if (free < in.getCount()
                        || !net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(h, in.copy(), true).isEmpty()) {
                    ok = false;
                    break;
                }
                reserved.merge(key, (long) in.getCount(), Long::sum);
            }
            for (int i = 0; ok && i < pt.fluids().size(); i++) {
                net.neoforged.neoforge.fluids.FluidStack f = pt.fluids().get(i);
                ItemKey key = new ItemKey(com.gitgaming.datacenter.storage.FluidUnits.template(f));
                long free = stock.getOrDefault(key, 0L) - reserved.getOrDefault(key, 0L);
                if (free < f.getAmount()
                        || fh.fill(f.copy(), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE) < f.getAmount()) {
                    ok = false;
                    break;
                }
                reserved.merge(key, (long) f.getAmount(), Long::sum);
            }
            if (!ok) {
                stallReason = "pattern " + id + ": no stock or the machine is full";
                continue;
            }
            for (ItemStack in : pt.inputs()) {
                long got = c.craftExtract(in.copyWithCount(1), in.getCount(), false);
                if (got <= 0) continue;
                storeOrDrop(level, net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(h, in.copyWithCount((int) got), false));
            }
            for (net.neoforged.neoforge.fluids.FluidStack f : pt.fluids()) {
                ItemStack template = com.gitgaming.datacenter.storage.FluidUnits.template(f);
                long got = c.craftExtract(template, f.getAmount(), false);
                if (got <= 0) continue;
                int filled = fh.fill(f.copyWithAmount((int) got), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                if (filled < got) c.craftInsert(template, got - filled, false);
            }
            for (Map.Entry<ItemKey, Long> e : reserved.entrySet()) stock.merge(e.getKey(), -e.getValue(), Long::sum);
            job.addDispatched(1);
            progress = true;
        }
        if (collected > 0) job.collectedItems(collected, per);
        if (found == 0) stallReason = "no Pattern Provider with " + id;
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
     * Runs one furnace step: collects finished results from the attached c.furnacePositions(), then sends more input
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
            long stored = c.craftInsert(out, (long) runs * per, false);
            if (stored <= 0) continue;
            f.removeItem(2, (int) stored);
            f.setChanged();
            job.collected((int) (stored / per));
            progress = true;
        }
        // dispatch
        Ingredient ing = recipe.getIngredients().get(0);
        Map<ItemKey, Long> stock = c.craftStock();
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
            long got = c.craftExtract(key.stack(), n, false);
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
        long got = c.craftExtract(best.stack(), 8, false);
        if (got > 0) {
            f.setItem(1, best.stack().copyWithCount((int) got));
            stock.merge(best, -got, Long::sum);
        }
    }

    private void storeOrDrop(Level level, ItemStack stack) {
        if (stack.isEmpty()) return;
        long n = c.craftInsert(stack, stack.getCount(), false);
        if (n < stack.getCount()) {
            Containers.dropItemStack(level, c.getBlockPos().getX() + 0.5, c.getBlockPos().getY() + 1.0,
                    c.getBlockPos().getZ() + 0.5, stack.copyWithCount((int) (stack.getCount() - n)));
        }
    }

    /** Runs the queue; called every tick while the network is online. */
    public void tick(Level level) {
        tickCrafting(level);
    }

    public ListTag save(HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (CraftJob j : jobs) list.add(j.save(registries));
        return list;
    }

    public void load(ListTag list, HolderLookup.Provider registries) {
        jobs.clear();
        for (int i = 0; i < list.size(); i++) jobs.add(CraftJob.load(list.getCompound(i), registries));
    }
}
