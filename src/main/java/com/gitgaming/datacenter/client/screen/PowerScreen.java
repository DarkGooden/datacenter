package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.power.PowerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.Locale;

/** Generator (fuel, backup switch), battery bank (charge, autonomy) and chiller (water, cooling) GUI. */
public class PowerScreen extends AbstractContainerScreen<PowerMenu> {
    private static final int MODE_X = 102, MODE_Y = 66, MODE_W = 66, MODE_H = 12;

    public PowerScreen(PowerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = PowerMenu.INV_Y - 11;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (menu.kind() == PowerMenu.KIND_GENERATOR && overMode(mouseX, mouseY)) {
            g.renderTooltip(font, font.split(Component.translatable("gui.datacenter.power.mode_hint"), 200), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    private boolean overMode(double mx, double my) {
        double rx = mx - leftPos - MODE_X, ry = my - topPos - MODE_Y;
        return rx >= 0 && rx < MODE_W && ry >= 0 && ry < MODE_H;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && menu.kind() == PowerMenu.KIND_GENERATOR && overMode(mx, my) && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, PowerMenu.BUTTON_MODE);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    static String fe(long fe) {
        if (fe >= 1_000_000) return String.format(Locale.ROOT, "%.2f M", fe / 1_000_000.0);
        if (fe >= 10_000) return String.format(Locale.ROOT, "%.1f k", fe / 1_000.0);
        return Long.toString(fe);
    }

    static String duration(long ticks) {
        long s = ticks / 20;
        if (s >= 3600) return String.format(Locale.ROOT, "%dh %02dm", s / 3600, (s % 3600) / 60);
        if (s >= 60) return String.format(Locale.ROOT, "%dm %02ds", s / 60, s % 60);
        return s + "s";
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
        float frac = menu.capacity() == 0 ? 0 : menu.energy() / (float) menu.capacity();
        GuiDraw.bar(g, leftPos + 8, topPos + 30, 160, 6, frac, 0xFFE03F3F);
        switch (menu.kind()) {
            case PowerMenu.KIND_GENERATOR -> {
                if (menu.burnTotal() > 0) {
                    GuiDraw.bar(g, leftPos + 102, topPos + 50, 40, 4, menu.burn() / (float) menu.burnTotal(), GuiDraw.ORANGE);
                }
                GuiDraw.button(g, leftPos + MODE_X, topPos + MODE_Y, MODE_W, MODE_H, overMode(mouseX, mouseY));
            }
            case PowerMenu.KIND_CHILLER -> GuiDraw.bar(g, leftPos + 8, topPos + 52, 160, 6,
                    menu.burnTotal() == 0 ? 0 : menu.burn() / (float) menu.burnTotal(), 0xFF2F6FFF);
            case PowerMenu.KIND_IMMERSION -> GuiDraw.bar(g, leftPos + 8, topPos + 52, 160, 6,
                    menu.burnTotal() == 0 ? 0 : menu.burn() / (float) menu.burnTotal(), 0xFFE0C23F);
            default -> {
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.power.stored", fe(menu.energy()), fe(menu.capacity())), 8, 19, GuiDraw.TEXT_DIM, false);
        switch (menu.kind()) {
            case PowerMenu.KIND_GENERATOR -> {
                g.drawString(font, Component.translatable("gui.datacenter.power.fuel"), 8, 48, GuiDraw.TEXT_DIM, false);
                g.drawString(font, Component.translatable(menu.burn() > 0 ? "gui.datacenter.power.burning" : "gui.datacenter.power.no_fuel"),
                        102, 56, menu.burn() > 0 ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
                g.drawString(font, Component.translatable("gui.datacenter.power.out", menu.out()), 8, 68, GuiDraw.ACCENT, false);
                g.drawCenteredString(font, Component.translatable(menu.backupMode() ? "gui.datacenter.power.mode_backup"
                        : "gui.datacenter.power.mode_always"), MODE_X + MODE_W / 2, MODE_Y + 2, menu.backupMode() ? GuiDraw.YELLOW : GuiDraw.TEXT);
            }
            case PowerMenu.KIND_BATTERY -> {
                int in = menu.burn(), out = menu.out();
                g.drawString(font, Component.translatable("gui.datacenter.power.in", in), 8, 42, GuiDraw.GREEN, false);
                g.drawString(font, Component.translatable("gui.datacenter.power.out", out), 8, 52, GuiDraw.ACCENT, false);
                Component autonomy = out > in
                        ? Component.translatable("gui.datacenter.power.autonomy", duration(menu.energy() / Math.max(1, out - in)))
                        : Component.translatable(in > 0 ? "gui.datacenter.power.charging" : "gui.datacenter.power.standby");
                g.drawString(font, autonomy, 8, 62, out > in ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
            }
            case PowerMenu.KIND_IMMERSION -> {
                g.drawString(font, Component.translatable("gui.datacenter.immersion.coolant", menu.burn(), menu.burnTotal()), 8, 42, GuiDraw.YELLOW, false);
                boolean on = (menu.flags() & 1) != 0;
                g.drawString(font, on ? Component.translatable("gui.datacenter.immersion.cooling", menu.out())
                        : Component.translatable("gui.datacenter.immersion.idle"), 8, 62, on ? GuiDraw.GREEN : GuiDraw.ORANGE, false);
            }
            case PowerMenu.KIND_TOWER -> {
                boolean formed = (menu.flags() & 2) != 0, on = (menu.flags() & 1) != 0;
                if (!formed) {
                    int code = menu.burnTotal();
                    g.drawString(font, Component.translatable("gui.datacenter.machine.state.incomplete"), 8, 42, GuiDraw.ORANGE, false);
                    var key = com.gitgaming.datacenter.power.CoolingTowerBlockEntity.structure().keys().get((char) menu.burn());
                    if (key != null && code != 0) {
                        g.drawString(font, Component.translatable("gui.datacenter.multiblock.missing", key.name(),
                                ((code >> 4) & 15), ((code >> 8) & 15), (code & 15)), 8, 52, 0xFF5E6B78, false);
                    }
                } else {
                    g.drawString(font, on ? Component.translatable("gui.datacenter.tower.serving", menu.out())
                            : Component.translatable("gui.datacenter.machine.state.no_power", 100), 8, 42, on ? GuiDraw.GREEN : GuiDraw.RED, false);
                }
            }
            default -> {
                g.drawString(font, Component.translatable("gui.datacenter.chiller.water", menu.burn(), menu.burnTotal()), 8, 42, 0xFF7FA8FF, false);
                boolean on = (menu.flags() & 1) != 0, tower = (menu.flags() & 2) != 0;
                g.drawString(font, on ? Component.translatable("gui.datacenter.chiller.cooling", menu.out())
                        : Component.translatable("gui.datacenter.chiller.idle"), 8, 62, on ? GuiDraw.GREEN : GuiDraw.ORANGE, false);
                if (tower) { Component t = Component.translatable("gui.datacenter.chiller.tower"); g.drawString(font, t, imageWidth - 8 - font.width(t), 62, GuiDraw.ACCENT, false); }
            }
        }
    }
}
