package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.menu.RackMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.Locale;

public class RackScreen extends AbstractContainerScreen<RackMenu> {
    public RackScreen(RackMenu menu, Inventory inventory, Component title) {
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
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, x + slot.x, y + slot.y);

        double t = menu.getTemperature();
        float fraction = (float) ((t - ServerRackBlockEntity.AMBIENT) / 100.0);
        GuiDraw.bar(g, x + RackMenu.DRIVE_X, y + 46, 70, 6, fraction, GuiDraw.temperatureColor(t));
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);

        ServerRackBlockEntity.Status status = menu.getStatus();
        int statusColor = switch (status) {
            case OFFLINE -> GuiDraw.TEXT_DIM;
            case ONLINE -> GuiDraw.GREEN;
            case THROTTLED -> GuiDraw.ORANGE;
            case CRITICAL -> GuiDraw.RED;
        };
        Component statusName = Component.translatable("gui.datacenter.status." + status.name().toLowerCase(Locale.ROOT));
        int col = 90;
        g.drawString(font, Component.translatable("gui.datacenter.rack.status"), col, 16, GuiDraw.TEXT_DIM, false);
        g.drawString(font, statusName, col, 26, statusColor, false);
        double t = menu.getTemperature();
        g.drawString(font, String.format(Locale.ROOT, "%.1f °C", t), col, 37, GuiDraw.temperatureColor(t), false);
        g.drawString(font, Component.translatable("gui.datacenter.rack.fans", menu.getFans()), col, 48, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.rack.temperature"), RackMenu.DRIVE_X, 38, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.rack.hint"), RackMenu.DRIVE_X, 61, 0xFF5E6B78, false);
    }
}
