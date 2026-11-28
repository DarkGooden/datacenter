package com.gitgaming.datacenter.compat.jei;

import com.gitgaming.datacenter.menu.TerminalMenu;
import com.gitgaming.datacenter.network.TerminalActionPayload;
import com.gitgaming.datacenter.registry.ModMenus;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * JEI "+" button in a Storage Terminal: asks the network to autocraft the recipe's result (1, or 64 with shift),
 * using the stock of the terminal's network.
 */
public class TerminalCraftTransfer<R extends Recipe<?>> implements IRecipeTransferHandler<TerminalMenu, RecipeHolder<R>> {
    private final RecipeType<RecipeHolder<R>> type;
    private final IRecipeTransferHandlerHelper helper;

    public TerminalCraftTransfer(RecipeType<RecipeHolder<R>> type, IRecipeTransferHandlerHelper helper) {
        this.type = type;
        this.helper = helper;
    }

    @Override
    public Class<? extends TerminalMenu> getContainerClass() {
        return TerminalMenu.class;
    }

    @Override
    public Optional<MenuType<TerminalMenu>> getMenuType() {
        return Optional.of(ModMenus.TERMINAL.get());
    }

    @Override
    public RecipeType<RecipeHolder<R>> getRecipeType() {
        return type;
    }

    @Nullable
    @Override
    public IRecipeTransferError transferRecipe(TerminalMenu menu, RecipeHolder<R> recipe, IRecipeSlotsView slots, Player player,
                                               boolean maxTransfer, boolean doTransfer) {
        ItemStack result = recipe.value().getResultItem(player.level().registryAccess());
        if (result.isEmpty()) return helper.createUserErrorWithTooltip(Component.translatable("jei.datacenter.transfer.no_result"));
        if (doTransfer) {
            int amount = maxTransfer ? Math.max(1, result.getMaxStackSize()) : result.getCount();
            PacketDistributor.sendToServer(new TerminalActionPayload(menu.containerId, TerminalMenu.ACTION_CRAFT,
                    result.copyWithCount(1), amount));
        }
        return null;
    }
}
