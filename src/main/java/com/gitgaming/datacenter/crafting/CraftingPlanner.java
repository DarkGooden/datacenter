package com.gitgaming.datacenter.crafting;

import com.gitgaming.datacenter.storage.FluidUnits;
import com.gitgaming.datacenter.storage.ItemKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Works out how to craft an item from what is in storage, recursively crafting missing intermediates
 * (logs -> planks -> sticks...). Steps come out in dependency order. Besides recipes it plans with Processing
 * Patterns, which may also take fluids from storage.
 */
public final class CraftingPlanner {
    private static final int MAX_DEPTH = 12;

    public record Plan(List<CraftJob.Step> steps, Map<Item, Long> missing, Map<ItemKey, Long> missingFluids, long items) {
        public boolean ok() {
            return missing.isEmpty() && missingFluids.isEmpty() && !steps.isEmpty();
        }
    }

    /** One way to make an item: a recipe or a pattern, reduced to what planning needs. */
    private record Option(ResourceLocation id, int per, long units, List<RecipeIndex.In> inputs, List<FluidStack> fluids) {
        static Option of(RecipeHolder<?> h, HolderLookup.Provider registries) {
            int per = Math.max(1, h.value().getResultItem(registries).getCount());
            return new Option(h.id(), per, per, RecipeIndex.inputs(h.value()), List.of());
        }

        static Option of(Pattern p) {
            int per = Math.max(1, p.primary().getCount());
            return new Option(p.id(), per, per, ins(p), p.fluids());
        }

        /** A pattern used for the fluid it gives: {@code per} is in mB. */
        static Option ofFluid(Pattern p, FluidStack fluid) {
            int per = Math.max(1, p.fluidOut(fluid));
            return new Option(p.id(), per, FluidUnits.ceil(per), ins(p), p.fluids());
        }

        private static List<RecipeIndex.In> ins(Pattern p) {
            List<RecipeIndex.In> ins = new ArrayList<>();
            for (ItemStack s : p.inputs()) ins.add(new RecipeIndex.In(Ingredient.of(s.getItem()), s.getCount()));
            return ins;
        }
    }

    private final RecipeIndex index;
    private final HolderLookup.Provider registries;
    private final Map<Item, Long> avail;
    private final Map<ItemKey, Long> fluidAvail;
    private final Map<Item, List<Pattern>> patterns;
    private final Map<ItemKey, List<Pattern>> fluidPatterns;
    private final Set<ItemKey> fluidsInProgress = new HashSet<>();
    private final Map<Item, Long> missing = new LinkedHashMap<>();
    private final Map<ItemKey, Long> missingFluids = new LinkedHashMap<>();
    private final List<CraftJob.Step> steps = new ArrayList<>();
    private final Set<Item> inProgress = new HashSet<>();
    private final Set<Object> machines;
    private long items;

    private CraftingPlanner(RecipeIndex index, HolderLookup.Provider registries, Map<Item, Long> available,
                            Map<ItemKey, Long> fluids, Map<Item, List<Pattern>> patterns,
                            Map<ItemKey, List<Pattern>> fluidPatterns, Set<Object> machines) {
        this.index = index;
        this.machines = machines;
        this.registries = registries;
        this.avail = new LinkedHashMap<>(available);
        this.fluidAvail = new LinkedHashMap<>(fluids);
        this.patterns = patterns;
        this.fluidPatterns = fluidPatterns;
    }

    /**
     * Plans crafting {@code amount} of {@code target} (the target itself is always crafted, never taken from storage).
     *
     * @param fluids   stored fluids: fluid drop template -> mB
     * @param patterns the network's Processing Patterns by the item they make
     * @param fluidPatterns the patterns that give a fluid, by that fluid's template: used when a fluid runs short
     * @param machines what the machines on the Machine Interfaces can run: {@link RecipeIndex#kind} values (furnace
     *                 recipe types, this mod's machine types, other mods' recipe types)
     */
    public static Plan plan(RecipeIndex index, HolderLookup.Provider registries, Map<Item, Long> available,
                            Map<ItemKey, Long> fluids, Map<Item, List<Pattern>> patterns,
                            Map<ItemKey, List<Pattern>> fluidPatterns, Item target, long amount, Set<Object> machines) {
        CraftingPlanner p = new CraftingPlanner(index, registries, available, fluids, patterns, fluidPatterns, machines);
        p.craft(target, amount, 0);
        return new Plan(p.steps, p.missing, p.missingFluids, p.items);
    }

    private boolean craftable(Item item) {
        return index.isCraftable(item) || patterns.containsKey(item);
    }

    private void need(Item item, long count, int depth) {
        long have = avail.getOrDefault(item, 0L);
        long use = Math.min(have, count);
        if (use > 0) avail.put(item, have - use);
        count -= use;
        if (count > 0) craft(item, count, depth);
    }

    private void craft(Item item, long count, int depth) {
        Option option = depth > MAX_DEPTH || inProgress.contains(item) ? null : pick(item);
        if (option == null) {
            missing.merge(item, count, Long::sum);
            return;
        }
        inProgress.add(item);
        long runs = run(option, count, depth);
        inProgress.remove(item);
        avail.merge(item, runs * option.per() - count, Long::sum);
    }

    /** Plans enough runs of {@code option} for {@code count} of its output; returns the runs. */
    private long run(Option option, long count, int depth) {
        long runs = (count + option.per() - 1) / option.per();
        Map<Item, Long> needs = new LinkedHashMap<>();
        long ingredientCount = 0;
        for (RecipeIndex.In in : option.inputs()) {
            needs.merge(choose(in.ingredient()), runs * in.count(), Long::sum);
            ingredientCount += in.count();
        }
        for (Map.Entry<Item, Long> e : needs.entrySet()) need(e.getKey(), e.getValue(), depth + 1);
        for (FluidStack f : option.fluids()) {
            ItemKey key = new ItemKey(FluidUnits.template(f));
            long want = runs * f.getAmount(), have = fluidAvail.getOrDefault(key, 0L), use = Math.min(have, want);
            if (use > 0) fluidAvail.put(key, have - use);
            if (want > use) craftFluid(key, f, want - use, depth + 1);
            ingredientCount += FluidUnits.ceil(f.getAmount());
        }
        steps.add(new CraftJob.Step(option.id(), (int) Math.min(Integer.MAX_VALUE, runs)));
        items += runs * (ingredientCount + option.units());
        return runs;
    }

    /** A fluid ran short: makes {@code mb} of it with a pattern that gives it, else it is missing. */
    private void craftFluid(ItemKey key, FluidStack fluid, long mb, int depth) {
        List<Pattern> list = fluidPatterns.getOrDefault(key, List.of());
        if (list.isEmpty() || depth > MAX_DEPTH || fluidsInProgress.contains(key)) {
            missingFluids.merge(key, mb, Long::sum);
            return;
        }
        Option option = null;
        for (Pattern p : list) {
            Option o = Option.ofFluid(p, fluid);
            if (usable(o, false)) {
                option = o;
                break;
            }
        }
        if (option == null) option = Option.ofFluid(list.get(0), fluid);
        fluidsInProgress.add(key);
        long runs = run(option, mb, depth);
        fluidsInProgress.remove(key);
        fluidAvail.merge(key, runs * option.per() - mb, Long::sum);
    }

    /**
     * Patterns first (the player set them up for this item), then recipes. Prefers an option whose ingredients are
     * all in storage right now, then one whose missing ingredients can at least be crafted (sticks from planks
     * rather than from bamboo), then the first one.
     */
    private Option pick(Item item) {
        List<Option> options = new ArrayList<>();
        for (Pattern p : patterns.getOrDefault(item, List.of())) options.add(Option.of(p));
        for (RecipeHolder<?> h : index.recipesFor(item)) {
            if (RecipeIndex.kind(h) == null || machines.contains(RecipeIndex.kind(h))) options.add(Option.of(h, registries));
        }
        if (options.isEmpty()) return null;
        for (Option o : options) if (usable(o, false)) return o;
        for (Option o : options) if (usable(o, true)) return o;
        return options.get(0);
    }

    private boolean usable(Option o, boolean allowCrafting) {
        for (RecipeIndex.In in : o.inputs()) {
            if (in.ingredient().isEmpty()) continue;
            boolean found = false;
            for (ItemStack s : in.ingredient().getItems()) {
                Item i = s.getItem();
                if (avail.getOrDefault(i, 0L) > 0 || (allowCrafting && craftable(i) && !inProgress.contains(i))) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        for (FluidStack f : o.fluids()) {
            ItemKey key = new ItemKey(FluidUnits.template(f));
            if (fluidAvail.getOrDefault(key, 0L) <= 0 && !(allowCrafting && fluidPatterns.containsKey(key) && !fluidsInProgress.contains(key))) {
                return false;
            }
        }
        return true;
    }

    /** The stored option with most items, else a craftable option, else the first one. */
    private Item choose(Ingredient ing) {
        ItemStack[] opts = ing.getItems();
        Item best = null;
        long bestCount = 0;
        for (ItemStack s : opts) {
            long c = avail.getOrDefault(s.getItem(), 0L);
            if (c > bestCount) {
                bestCount = c;
                best = s.getItem();
            }
        }
        if (best != null) return best;
        for (ItemStack s : opts) {
            if (craftable(s.getItem()) && !inProgress.contains(s.getItem())) return s.getItem();
        }
        return opts.length > 0 ? opts[0].getItem() : net.minecraft.world.item.Items.AIR;
    }
}
