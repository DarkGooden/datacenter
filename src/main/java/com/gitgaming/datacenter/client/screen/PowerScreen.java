package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.power.PowerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.Locale;

public class PowerScreen extends AbstractContainerScreen<PowerMenu> {
    public PowerScreen(PowerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = PowerMenu.INV_Y - 11;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    static String fe(long fe) {
        if (fe >= 1_000_000) return String.format(Locale.ROOT, "%.2f M", fe / 1_000_000.0);
        if (fe >= 10_000) return String.format(Locale.ROOT, "%.1f k", fe / 1_000.0);
        return Long.toString(fe);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
        float frac = menu.capacity() == 0 ? 0 : menu.energy() / (float) menu.capacity();
        GuiDraw.bar(g, leftPos + 8, topPos + 30, 160, 6, frac, 0xFFE03F3F);
        if (menu.isGenerator() && menu.burnTotal() > 0) {
            GuiDraw.bar(g, leftPos + 102, topPos + 50, 40, 4, menu.burn() / (float) menu.burnTotal(), GuiDraw.ORANGE);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.power.stored", fe(menu.energy()), fe(menu.capacity())), 8, 19, GuiDraw.TEXT_DIM, false);
        if (menu.isGenerator()) {
            g.drawString(font, Component.translatable("gui.datacenter.power.fuel"), 8, 48, GuiDraw.TEXT_DIM, false);
            g.drawString(font, Component.translatable(menu.burn() > 0 ? "gui.datacenter.power.burning" : "gui.datacenter.power.no_fuel"),
                    102, 58, menu.burn() > 0 ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
        } else {
            g.drawString(font, Component.translatable("gui.datacenter.power.in", menu.burn()), 8, 44, GuiDraw.GREEN, false);
        }
        g.drawString(font, Component.translatable("gui.datacenter.power.out", menu.out()), 8, menu.isGenerator() ? 66 : 56, GuiDraw.ACCENT, false);
    }
}
