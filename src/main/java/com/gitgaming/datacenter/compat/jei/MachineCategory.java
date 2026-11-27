package com.gitgaming.datacenter.compat.jei;

import com.gitgaming.datacenter.Datacenter;
import com.gitgaming.datacenter.machine.MachineType;
import com.gitgaming.datacenter.machine.ProcessingRecipe;
import com.gitgaming.datacenter.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** JEI category of one machine: inputs (with counts), optional photomask, outputs with chance / binning weights. */
public class MachineCategory implements IRecipeCategory<ProcessingRecipe> {
    public static final int W = 170, H = 62;
    private static final int OUT_X = 112;

    private final MachineType type;
    private final RecipeType<ProcessingRecipe> recipeType;
    private final IDrawable icon;

    public MachineCategory(IGuiHelper gui, MachineType type) {
        this.type = type;
        this.recipeType = recipeType(type);
        this.icon = gui.createDrawableItemStack(new ItemStack(ModItems.MACHINES.get(type).get()));
    }

    public static RecipeType<ProcessingRecipe> recipeType(MachineType type) {
        return RecipeType.create(Datacenter.MODID, type.id(), ProcessingRecipe.class);
    }

    @Override
    public RecipeType<ProcessingRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return ModItems.MACHINES.get(type).get().getDescription();
    }

    @Override
    public int getWidth() {
        return W;
    }

    @Override
    public int getHeight() {
        return H;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ProcessingRecipe r, IFocusGroup focuses) {
        for (int i = 0; i < r.inputs().size(); i++) {
            ProcessingRecipe.Input in = r.inputs().get(i);
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack s : in.ingredient().getItems()) stacks.add(s.copyWithCount(in.count()));
            builder.addSlot(RecipeIngredientRole.INPUT, 1 + (i % 3) * 18, 1 + (i / 3) * 18)
                    .setStandardSlotBackground().addItemStacks(stacks);
        }
        r.tool().ifPresent(tool -> builder.addSlot(RecipeIngredientRole.CATALYST, 1, 41)
                .setStandardSlotBackground().addItemStacks(Arrays.asList(tool.getItems()))
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable("jei.datacenter.tool"))));
        for (int i = 0; i < r.outputs().size(); i++) {
            ProcessingRecipe.Output o = r.outputs().get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_X + (i % 3) * 18, 1 + (i / 3) * 18)
                    .setOutputSlotBackground().addItemStack(o.item())
                    .addRichTooltipCallback((view, tooltip) -> {
                        if (r.binning()) {
                            tooltip.add(Component.translatable("jei.datacenter.bin", pct(o.weightFor(40), sum(r, 40)),
                                    pct(o.weightFor(85), sum(r, 85))));
                        } else if (o.chance() < 1f) {
                            tooltip.add(Component.translatable("jei.datacenter.chance", Math.round(o.chance() * 100)));
                        }
                    });
        }
    }

    private static int sum(ProcessingRecipe r, int q) {
        int s = 0;
        for (ProcessingRecipe.Output o : r.outputs()) s += o.weightFor(q);
        return Math.max(1, s);
    }

    private static String pct(int w, int total) {
        return String.format(Locale.ROOT, "%.0f%%", 100.0 * w / total);
    }

    @Override
    public void draw(ProcessingRecipe r, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        int ax = 78, ay = 8;
        g.fill(ax, ay, ax + 22, ay + 2, 0xFF8D9AA8);
        g.fill(ax + 18, ay - 2, ax + 20, ay + 4, 0xFF8D9AA8);
        g.fill(ax + 20, ay - 1, ax + 22, ay + 3, 0xFF8D9AA8);
        String time = String.format(Locale.ROOT, "%.1fs", r.time() / 20.0);
        g.drawString(font, time, ax + 11 - font.width(time) / 2, ay + 6, 0xFF5E6B78, false);
        Component info = Component.translatable("jei.datacenter.energy", r.energy(), r.energy() * r.time());
        g.drawString(font, info, 22, 44, 0xFF404040, false);
        if (r.binning()) g.drawString(font, Component.translatable("jei.datacenter.binning"), 22, 53, 0xFF2F6F8A, false);
        else if (r.stampQuality()) g.drawString(font, Component.translatable("jei.datacenter.stamp"), 22, 53, 0xFF2F6F8A, false);
        else if (type.multiblock) g.drawString(font, Component.translatable("jei.datacenter.multiblock"), 22, 53, 0xFF8A5A2F, false);
    }
}
