package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.menu.TapeLibraryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class TapeLibraryScreen extends AbstractContainerScreen<TapeLibraryMenu> {
    public TapeLibraryScreen(TapeLibraryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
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
        Component status = menu.isOnline()
                ? Component.translatable(menu.isBusy() ? "gui.datacenter.tape.busy" : "gui.datacenter.tape.idle")
                : Component.translatable("gui.datacenter.status.offline");
        g.drawString(font, status, 8, 48, menu.isOnline() ? (menu.isBusy() ? GuiDraw.ACCENT : GuiDraw.GREEN) : GuiDraw.TEXT_DIM, false);
        int rate;
        try {
            rate = Config.TAPE_ITEMS_PER_TICK.get();
        } catch (IllegalStateException e) {
            rate = 4;
        }
        g.drawString(font, Component.translatable("gui.datacenter.tape.rate", rate * 20), 8, 59, 0xFF5E6B78, false);
    }
}
