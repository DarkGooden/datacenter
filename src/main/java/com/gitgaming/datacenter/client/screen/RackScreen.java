package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity;
import com.gitgaming.datacenter.menu.RackMenu;
import com.gitgaming.datacenter.network.OpenServerPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Locale;

public class RackScreen extends AbstractContainerScreen<RackMenu> {
    private static final int BUTTON_Y = 37, BUTTON_H = 9;

    public RackScreen(RackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 186;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int slot = hoveredButton(mouseX, mouseY);
        if (slot >= 0) g.renderTooltip(font, Component.translatable("gui.datacenter.rack.configure"), mouseX, mouseY);
        renderTooltip(g, mouseX, mouseY);
    }

    private int hoveredButton(double mouseX, double mouseY) {
        for (int i = 0; i < ServerRackBlockEntity.SLOTS; i++) {
            if (!menu.slots.get(i).hasItem()) continue;
            int bx = leftPos + RackMenu.SERVER_X + i * 18 - 1, by = topPos + BUTTON_Y;
            if (mouseX >= bx && mouseX < bx + 18 && mouseY >= by && mouseY < by + BUTTON_H) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int slot = hoveredButton(mouseX, mouseY);
        if (slot >= 0 && button == 0) {
            PacketDistributor.sendToServer(new OpenServerPayload(menu.containerId, slot));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, x + slot.x, y + slot.y);
        int hovered = hoveredButton(mouseX, mouseY);
        for (int i = 0; i < ServerRackBlockEntity.SLOTS; i++) {
            if (!menu.slots.get(i).hasItem()) continue;
            GuiDraw.button(g, x + RackMenu.SERVER_X + i * 18 - 1, y + BUTTON_Y, 18, BUTTON_H, hovered == i);
            g.drawCenteredString(font, "⚙", x + RackMenu.SERVER_X + i * 18 + 8, y + BUTTON_Y + 1, GuiDraw.TEXT);
        }
        double t = menu.getTemperature();
        float fraction = (float) ((t - ServerRackBlockEntity.AMBIENT) / 100.0);
        GuiDraw.bar(g, x + RackMenu.SERVER_X, y + 72, 160, 4, fraction, GuiDraw.temperatureColor(t));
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
        int left = RackMenu.SERVER_X, right = 96;
        Component statusLabel = Component.translatable("gui.datacenter.rack.status");
        g.drawString(font, statusLabel, left, 50, GuiDraw.TEXT_DIM, false);
        g.drawString(font, statusName, left + font.width(statusLabel) + 4, 50, statusColor, false);
        g.drawString(font, Component.translatable("gui.datacenter.rack.fans", String.format(Locale.ROOT, "%.2f", menu.getFans()).replaceAll("\\.?0+$", "")), right, 50, GuiDraw.TEXT_DIM, false);
        double t = menu.getTemperature();
        Component tempLabel = Component.translatable("gui.datacenter.rack.temperature");
        g.drawString(font, tempLabel, left, 61, GuiDraw.TEXT_DIM, false);
        g.drawString(font, String.format(Locale.ROOT, "%.1f °C", t), left + font.width(tempLabel) + 4, 61,
                GuiDraw.temperatureColor(t), false);
        if (menu.isRecirculating()) {
            g.drawString(font, Component.translatable("gui.datacenter.rack.recirculation"), left, 80, GuiDraw.ORANGE, false);
        } else if (menu.containment() != 0) {
            g.drawString(font, Component.translatable("gui.datacenter.rack.contained." + menu.containment()), left, 80, GuiDraw.GREEN, false);
        } else {
            g.drawString(font, Component.translatable("gui.datacenter.rack.hint"), left, 80, 0xFF5E6B78, false);
        }
    }
}
