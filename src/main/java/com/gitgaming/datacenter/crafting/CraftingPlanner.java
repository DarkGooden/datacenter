package com.gitgaming.datacenter.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Works out how to craft an item from what is in storage, recursively crafting missing intermediates
 * (logs -> planks -> sticks...). Steps come out in dependency order.
 */
public final class CraftingPlanner {
    private static final int MAX_DEPTH = 12;

    public record Plan(List<CraftJob.Step> steps, Map<Item, Long> missing, long items) {
        public boolean ok() {
            return missing.isEmpty() && !steps.isEmpty();
        }
    }

    private final RecipeIndex index;
    private final HolderLookup.Provider registries;
    private final Map<Item, Long> avail;
    private final Map<Item, Long> missing = new LinkedHashMap<>();
    private final List<CraftJob.Step> steps = new ArrayList<>();
    private final Set<Item> inProgress = new HashSet<>();
    private final java.util.Set<net.minecraft.world.item.crafting.RecipeType<?>> machines;
    private long items;

    private CraftingPlanner(RecipeIndex index, HolderLookup.Provider registries, Map<Item, Long> available,
                            java.util.Set<net.minecraft.world.item.crafting.RecipeType<?>> machines) {
        this.index = index;
        this.machines = machines;
        this.registries = registries;
        this.avail = new LinkedHashMap<>(available);
    }

    /**
     * Plans crafting {@code amount} of {@code target} (the target itself is always crafted, never taken from storage).
     *
     * @param machines cooking recipe types the network can run (furnace, blast furnace, smoker on a Machine Interface)
     */
    public static Plan plan(RecipeIndex index, HolderLookup.Provider registries, Map<Item, Long> available,
                            Item target, long amount, java.util.Set<net.minecraft.world.item.crafting.RecipeType<?>> machines) {
        CraftingPlanner p = new CraftingPlanner(index, registries, available, machines);
        p.craft(target, amount, 0);
        return new Plan(p.steps, p.missing, p.items);
    }

    private void need(Item item, long count, int depth) {
        long have = avail.getOrDefault(item, 0L);
        long use = Math.min(have, count);
        if (use > 0) avail.put(item, have - use);
        count -= use;
        if (count > 0) craft(item, count, depth);
    }

    private void craft(Item item, long count, int depth) {
        RecipeHolder<?> holder = depth > MAX_DEPTH || inProgress.contains(item) ? null : pick(item);
        if (holder == null) {
            missing.merge(item, count, Long::sum);
            return;
        }
        inProgress.add(item);
        Recipe<?> recipe = holder.value();
        int per = Math.max(1, recipe.getResultItem(registries).getCount());
        long runs = (count + per - 1) / per;
        Map<Item, Long> needs = new LinkedHashMap<>();
        int ingredientCount = 0;
        for (Ingredient ing : recipe.getIngredients()) {
            if (ing.isEmpty()) continue;
            needs.merge(choose(ing), runs, Long::sum);
            ingredientCount++;
        }
        for (Map.Entry<Item, Long> e : needs.entrySet()) need(e.getKey(), e.getValue(), depth + 1);
        inProgress.remove(item);
        steps.add(new CraftJob.Step(holder.id(), (int) Math.min(Integer.MAX_VALUE, runs)));
        avail.merge(item, runs * per - count, Long::sum);
        items += runs * (ingredientCount + per);
    }

    /**
     * Prefers a recipe whose ingredients are all in storage right now, then one whose missing ingredients can at
     * least be crafted (sticks from planks rather than from bamboo), then the first one.
     */
    private RecipeHolder<?> pick(Item item) {
        List<RecipeHolder<?>> options = index.recipesFor(item).stream()
                .filter(h -> !RecipeIndex.isCooking(h) || machines.contains(h.value().getType())).toList();
        if (options.isEmpty()) return null;
        for (RecipeHolder<?> h : options) if (usable(h, false)) return h;
        for (RecipeHolder<?> h : options) if (usable(h, true)) return h;
        return options.get(0);
    }

    private boolean usable(RecipeHolder<?> h, boolean allowCrafting) {
        for (Ingredient ing : h.value().getIngredients()) {
            if (ing.isEmpty()) continue;
            boolean found = false;
            for (ItemStack s : ing.getItems()) {
                Item i = s.getItem();
                if (avail.getOrDefault(i, 0L) > 0 || (allowCrafting && index.isCraftable(i) && !inProgress.contains(i))) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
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
            if (index.isCraftable(s.getItem()) && !inProgress.contains(s.getItem())) return s.getItem();
        }
        return opts.length > 0 ? opts[0].getItem() : net.minecraft.world.item.Items.AIR;
    }
}
