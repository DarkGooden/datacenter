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
        imageHeight = 176;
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
        GuiDraw.bar(g, x + RackMenu.DRIVE_X, y + 62, 160, 4, fraction, GuiDraw.temperatureColor(t));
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
        int left = RackMenu.DRIVE_X, right = 96;
        Component statusLabel = Component.translatable("gui.datacenter.rack.status");
        g.drawString(font, statusLabel, left, 40, GuiDraw.TEXT_DIM, false);
        g.drawString(font, statusName, left + font.width(statusLabel) + 4, 40, statusColor, false);
        g.drawString(font, Component.translatable("gui.datacenter.rack.fans", menu.getFans()), right, 40, GuiDraw.TEXT_DIM, false);
        double t = menu.getTemperature();
        Component tempLabel = Component.translatable("gui.datacenter.rack.temperature");
        g.drawString(font, tempLabel, left, 51, GuiDraw.TEXT_DIM, false);
        g.drawString(font, String.format(Locale.ROOT, "%.1f °C", t), left + font.width(tempLabel) + 4, 51,
                GuiDraw.temperatureColor(t), false);
        g.drawString(font, Component.translatable("gui.datacenter.rack.hint"), left, 71, 0xFF5E6B78, false);
    }
}
