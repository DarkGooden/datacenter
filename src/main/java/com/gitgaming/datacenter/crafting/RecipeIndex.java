package com.gitgaming.datacenter.crafting;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.machine.ProcessingRecipe;
import com.gitgaming.datacenter.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Recipes autocrafting can run, grouped by result item: crafting table, furnaces (smelting, blasting, smoking), this
 * mod's processing machines (deterministic recipes only) and the recipe types of other mods' machines listed in
 * {@code craftMachines}. Built once per recipe manager (i.e. per /reload). Crafting recipes come first in each list.
 */
public final class RecipeIndex {
    /** One recipe input: an ingredient and how many items of it one run takes. */
    public record In(Ingredient ingredient, int count) {}

    private static final Map<RecipeManager, RecipeIndex> CACHE = new WeakHashMap<>();
    private static final Set<RecipeType<?>> FURNACE_TYPES = Set.of(RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING);

    private final Map<Item, List<RecipeHolder<?>>> byResult = new HashMap<>();
    private final List<ItemStack> craftables = new ArrayList<>();

    @SuppressWarnings({"unchecked", "rawtypes"})
    private RecipeIndex(RecipeManager manager, HolderLookup.Provider registries) {
        for (RecipeHolder<CraftingRecipe> holder : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            add(holder, registries);
        }
        // faster machines first: blast furnace (ores) and smoker (food) before the plain furnace
        for (RecipeHolder<?> holder : manager.getAllRecipesFor(RecipeType.BLASTING)) add(holder, registries);
        for (RecipeHolder<?> holder : manager.getAllRecipesFor(RecipeType.SMOKING)) add(holder, registries);
        for (RecipeHolder<SmeltingRecipe> holder : manager.getAllRecipesFor(RecipeType.SMELTING)) {
            add(holder, registries);
        }
        for (RecipeHolder<ProcessingRecipe> holder : manager.getAllRecipesFor(ModRecipes.PROCESSING.get())) {
            if (deterministic(holder.value())) add(holder, registries);
        }
        Set<RecipeType<?>> done = new HashSet<>(FURNACE_TYPES);
        done.add(RecipeType.CRAFTING);
        done.add(ModRecipes.PROCESSING.get());
        for (ResourceLocation id : Config.craftMachines().values()) {
            RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(id);
            if (type == null || !done.add(type)) continue;
            for (Object holder : manager.getAllRecipesFor((RecipeType) type)) add((RecipeHolder<?>) holder, registries);
        }
        craftables.sort((a, b) -> a.getHoverName().getString().compareToIgnoreCase(b.getHoverName().getString()));
    }

    /** Processing recipes autocrafting can plan: the first output is certain (no chance, no chip binning). */
    public static boolean deterministic(ProcessingRecipe r) {
        if (r.outputs().isEmpty()) return false;
        ProcessingRecipe.Output o = r.outputs().get(0);
        return o.chance() >= 1f && o.weight() == 0;
    }

    private void add(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        Recipe<?> recipe = holder.value();
        if (recipe.isSpecial() && !(recipe instanceof ProcessingRecipe)) return;
        ItemStack out;
        try {
            out = recipe.getResultItem(registries);
        } catch (RuntimeException e) { // other mods' recipes that need a real input to know their result
            return;
        }
        if (out.isEmpty() || recipe.getIngredients().stream().allMatch(Ingredient::isEmpty)) return;
        // skip recipes that consume their own result (recolouring, repairs...)
        if (recipe.getIngredients().stream().anyMatch(i -> !i.isEmpty() && i.test(out))) return;
        List<RecipeHolder<?>> list = byResult.computeIfAbsent(out.getItem(), k -> new ArrayList<>());
        if (list.isEmpty()) craftables.add(out.copy());
        list.add(holder);
    }

    /** True for vanilla furnace recipes, which autocrafting runs in furnaces attached to a Machine Interface. */
    public static boolean isCooking(RecipeHolder<?> holder) {
        return holder.value() instanceof AbstractCookingRecipe && FURNACE_TYPES.contains(holder.value().getType());
    }

    /**
     * What a recipe needs to run: null for the crafting table (the network crafts it itself), the
     * {@link com.gitgaming.datacenter.machine.MachineType} for this mod's machines, else the recipe type (furnaces,
     * other mods' machines).
     */
    public static Object kind(RecipeHolder<?> holder) {
        Recipe<?> r = holder.value();
        if (r instanceof CraftingRecipe) return null;
        if (r instanceof ProcessingRecipe p) return p.machine();
        return r.getType();
    }

    /** The inputs of one run, with counts (this mod's machines take several items per ingredient). */
    public static List<In> inputs(Recipe<?> recipe) {
        List<In> list = new ArrayList<>();
        if (recipe instanceof ProcessingRecipe p) {
            for (ProcessingRecipe.Input in : p.inputs()) list.add(new In(in.ingredient(), Math.max(1, in.count())));
            return list;
        }
        for (Ingredient ing : recipe.getIngredients()) if (!ing.isEmpty()) list.add(new In(ing, 1));
        return list;
    }

    public static synchronized RecipeIndex of(RecipeManager manager, HolderLookup.Provider registries) {
        return CACHE.computeIfAbsent(manager, m -> new RecipeIndex(m, registries));
    }

    public List<RecipeHolder<?>> recipesFor(Item item) {
        return byResult.getOrDefault(item, Collections.emptyList());
    }

    public boolean isCraftable(Item item) {
        return byResult.containsKey(item);
    }

    /** One stack per craftable item (count = result of one craft), sorted by name (terminal craft tab). */
    public List<ItemStack> craftables() {
        return craftables;
    }
}
