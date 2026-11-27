package com.gitgaming.datacenter.compat.jei;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.machine.MachineType;
import com.gitgaming.datacenter.machine.ProcessingRecipe;
import com.gitgaming.datacenter.registry.ModItems;
import com.gitgaming.datacenter.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;

/** JEI support: one category per machine, the machines as catalysts and info pages for multiblocks and key items. */
@JeiPlugin
public class DatacenterJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return Datacenter.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        for (MachineType t : MachineType.values()) {
            registration.addRecipeCategories(new MachineCategory(registration.getJeiHelpers().getGuiHelper(), t));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        List<RecipeHolder<ProcessingRecipe>> all = level.getRecipeManager().getAllRecipesFor(ModRecipes.PROCESSING.get());
        for (MachineType t : MachineType.values()) {
            List<ProcessingRecipe> list = new ArrayList<>();
            for (RecipeHolder<ProcessingRecipe> h : all) if (h.value().machine() == t) list.add(h.value());
            registration.addRecipes(MachineCategory.recipeType(t), list);
        }
        Datacenter.LOGGER.info("JEI: registered {} machine recipes in {} categories", all.size(), MachineType.values().length);
        for (MachineType t : MachineType.values()) {
            if (t.multiblock) {
                registration.addIngredientInfo(ModItems.MACHINES.get(t).get(),
                        Component.translatable("jei.datacenter.info." + t.id()));
            }
        }
        registration.addIngredientInfo(ModItems.SAN_CONSOLE.get(), Component.translatable("jei.datacenter.info.san"));
        registration.addIngredientInfo(ModItems.CHILLER.get(), Component.translatable("jei.datacenter.info.chiller"));
        for (var media : List.of(ModItems.OS_COMPUTE, ModItems.OS_STORAGE, ModItems.OS_HYPERVISOR)) {
            registration.addIngredientInfo(media.get(), Component.translatable("jei.datacenter.info.os"));
        }
        registration.addIngredientInfo(ModItems.SERVER.get(), Component.translatable("jei.datacenter.info.server"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (MachineType t : MachineType.values()) {
            registration.addRecipeCatalyst(ModItems.MACHINES.get(t).get(), MachineCategory.recipeType(t));
        }
    }
}
