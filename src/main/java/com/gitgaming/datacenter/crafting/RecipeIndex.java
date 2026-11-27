package com.gitgaming.datacenter.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Crafting-table recipes grouped by result item. Built once per recipe manager (i.e. per /reload). */
public final class RecipeIndex {
    private static final Map<RecipeManager, RecipeIndex> CACHE = new WeakHashMap<>();

    private final Map<Item, List<RecipeHolder<CraftingRecipe>>> byResult = new HashMap<>();
    private final List<ItemStack> craftables = new ArrayList<>();

    private RecipeIndex(RecipeManager manager, HolderLookup.Provider registries) {
        for (RecipeHolder<CraftingRecipe> holder : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            CraftingRecipe recipe = holder.value();
            if (recipe.isSpecial()) continue;
            ItemStack out = recipe.getResultItem(registries);
            if (out.isEmpty() || recipe.getIngredients().stream().allMatch(Ingredient::isEmpty)) continue;
            // skip recipes that consume their own result (recolouring, repairs...)
            if (recipe.getIngredients().stream().anyMatch(i -> !i.isEmpty() && i.test(out))) continue;
            List<RecipeHolder<CraftingRecipe>> list = byResult.computeIfAbsent(out.getItem(), k -> new ArrayList<>());
            if (list.isEmpty()) craftables.add(out.copy());
            list.add(holder);
        }
        craftables.sort((a, b) -> a.getHoverName().getString().compareToIgnoreCase(b.getHoverName().getString()));
    }

    public static synchronized RecipeIndex of(RecipeManager manager, HolderLookup.Provider registries) {
        return CACHE.computeIfAbsent(manager, m -> new RecipeIndex(m, registries));
    }

    public List<RecipeHolder<CraftingRecipe>> recipesFor(Item item) {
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
