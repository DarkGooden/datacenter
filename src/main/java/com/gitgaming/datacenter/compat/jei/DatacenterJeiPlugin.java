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
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
        // the fluid drop is how the network stores fluids, never an item to look up
        runtime.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                java.util.List.of(new net.minecraft.world.item.ItemStack(ModItems.FLUID_DROP.get())));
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
        registration.addIngredientInfo(ModItems.IMMERSION_TANK.get(), Component.translatable("jei.datacenter.info.immersion"));
        registration.addIngredientInfo(ModItems.COOLING_TOWER.get(), Component.translatable("jei.datacenter.info.cooling_tower"));
        for (var cloud : java.util.List.of(ModItems.CLOUD_GATEWAY, ModItems.CLOUD_TERMINAL, ModItems.CLOUD_LINK_CARD)) {
            registration.addIngredientInfo(cloud.get(), Component.translatable("jei.datacenter.info.cloud"));
        }
        registration.addIngredientInfo(ModItems.WIRELESS_TERMINAL.get(), Component.translatable("jei.datacenter.info.wireless_terminal"));
        registration.addIngredientInfo(ModItems.MACHINE_INTERFACE.get(), Component.translatable("jei.datacenter.info.machine_interface"));
        registration.addIngredientInfo(ModItems.ACCESS_PORT.get(), Component.translatable("jei.datacenter.info.access_port"));
        registration.addIngredientInfo(ModItems.LEVEL_EMITTER.get(), Component.translatable("jei.datacenter.info.level_emitter"));
        registration.addIngredientInfo(ModItems.MANUAL.get(), Component.translatable("jei.datacenter.info.manual"));
        registration.addIngredientInfo(ModItems.STOCK_KEEPER.get(), Component.translatable("jei.datacenter.info.stock_keeper"));
        registration.addIngredientInfo(ModItems.CONTAINMENT_PANEL.get(), Component.translatable("jei.datacenter.info.containment_panel"));
        registration.addIngredientInfo(ModItems.BILLING_CONSOLE.get(), Component.translatable("jei.datacenter.info.billing_console"));
        registration.addIngredientInfo(ModItems.EXASCALE_MAINFRAME.get(), Component.translatable("jei.datacenter.info.exascale_mainframe"));
        registration.addIngredientInfo(ModItems.UPTIME_AWARD.get(), Component.translatable("jei.datacenter.info.uptime_award"));
        registration.addIngredientInfo(ModItems.PATTERN_PROVIDER.get(), Component.translatable("jei.datacenter.info.pattern_provider"));
        registration.addIngredientInfo(ModItems.PROCESSING_PATTERN.get(), Component.translatable("jei.datacenter.info.processing_pattern"));
        registration.addIngredientInfo(ModItems.CONTRACT_BASIC.get(), Component.translatable("jei.datacenter.info.contract_basic"));
        registration.addIngredientInfo(ModItems.CONTRACT_BUSINESS.get(), Component.translatable("jei.datacenter.info.contract_business"));
        registration.addIngredientInfo(ModItems.CONTRACT_ENTERPRISE.get(), Component.translatable("jei.datacenter.info.contract_enterprise"));
        registration.addIngredientInfo(ModItems.CONTRACT_STORAGE.get(), Component.translatable("jei.datacenter.info.contract_storage"));
        registration.addIngredientInfo(ModItems.CONTRACT_BURST.get(), Component.translatable("jei.datacenter.info.contract_burst"));
        if (com.gitgaming.datacenter.Features.CRYPTO) {
            registration.addIngredientInfo(ModItems.CRYPTO_CONSOLE.get(), Component.translatable("jei.datacenter.info.crypto_console"));
            registration.addIngredientInfo(ModItems.DATACOIN.get(), Component.translatable("jei.datacenter.info.datacoin"));
            registration.addIngredientInfo(ModItems.WALLET.get(), Component.translatable("jei.datacenter.info.wallet"));
        }
        for (var media : List.of(ModItems.OS_COMPUTE, ModItems.OS_STORAGE, ModItems.OS_HYPERVISOR)) {
            registration.addIngredientInfo(media.get(), Component.translatable("jei.datacenter.info.os"));
        }
        registration.addIngredientInfo(ModItems.SERVER.get(), Component.translatable("jei.datacenter.info.server"));
    }

    @Override
    public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration registration) {
        var helper = registration.getTransferHelper();
        registration.addRecipeTransferHandler(new TerminalCraftTransfer<>(mezz.jei.api.constants.RecipeTypes.CRAFTING, helper),
                mezz.jei.api.constants.RecipeTypes.CRAFTING);
        registration.addRecipeTransferHandler(new TerminalCraftTransfer<>(mezz.jei.api.constants.RecipeTypes.SMELTING, helper),
                mezz.jei.api.constants.RecipeTypes.SMELTING);
        registration.addRecipeTransferHandler(new TerminalCraftTransfer<>(mezz.jei.api.constants.RecipeTypes.BLASTING, helper),
                mezz.jei.api.constants.RecipeTypes.BLASTING);
        registration.addRecipeTransferHandler(new TerminalCraftTransfer<>(mezz.jei.api.constants.RecipeTypes.SMOKING, helper),
                mezz.jei.api.constants.RecipeTypes.SMOKING);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (MachineType t : MachineType.values()) {
            registration.addRecipeCatalyst(ModItems.MACHINES.get(t).get(), MachineCategory.recipeType(t));
        }
    }
}
