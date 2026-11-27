package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.menu.IoBusMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class IoBusScreen extends AbstractContainerScreen<IoBusMenu> {
    private final boolean export;

    public IoBusScreen(IoBusMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
        this.export = menu.isExport(inventory.player);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.io.filter"), IoBusMenu.FILTER_X, IoBusMenu.FILTER_Y - 10,
                GuiDraw.TEXT_DIM, false);
        Component hint = Component.translatable(export ? "gui.datacenter.io.export_hint" : "gui.datacenter.io.import_hint");
        g.drawWordWrap(font, hint, 8, IoBusMenu.FILTER_Y + 22, 160, 0xFF5E6B78);
    }
}
