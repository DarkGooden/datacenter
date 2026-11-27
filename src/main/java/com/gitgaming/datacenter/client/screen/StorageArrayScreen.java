package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity;
import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.StorageArrayMenu;
import com.gitgaming.datacenter.storage.RaidLevel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Locale;

import static com.gitgaming.datacenter.block.entity.StorageArrayBlockEntity.*;

/** Disk shelf GUI: 12 bays with status strips, the RAID level switch and the volume's health and usage. */
public class StorageArrayScreen extends AbstractContainerScreen<StorageArrayMenu> {
    private static final int BTN_X = 120, BTN_Y = 19, BTN_W = 48, BTN_H = 14;

    public StorageArrayScreen(StorageArrayMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 210;
        inventoryLabelY = StorageArrayMenu.INV_Y - 11;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (overButton(mouseX, mouseY)) {
            String key = "gui.datacenter.array.desc." + menu.level().name().toLowerCase(Locale.ROOT);
            g.renderComponentTooltip(font, List.of(Component.translatable(key), Component.translatable("gui.datacenter.array.level_hint")),
                    mouseX, mouseY);
        } else if (hoveredSlot != null && hoveredSlot.index < BAYS && !hoveredSlot.hasItem()) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.array.bay_hint"), mouseX, mouseY);
        } else if (hoveredSlot != null && hoveredSlot.index < BAYS) {
            List<Component> lines = new java.util.ArrayList<>(getTooltipFromContainerItem(hoveredSlot.getItem()));
            lines.add(Component.translatable("gui.datacenter.array.bay." + menu.bayState(hoveredSlot.index)).withStyle(s -> s.withColor(bayColor(menu.bayState(hoveredSlot.index)))));
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    private boolean overButton(double mx, double my) {
        double rx = mx - (leftPos + BTN_X), ry = my - (topPos + BTN_Y);
        return rx >= 0 && rx < BTN_W && ry >= 0 && ry < BTN_H;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && overButton(mouseX, mouseY) && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, StorageArrayMenu.BUTTON_LEVEL);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (var slot : menu.slots) GuiDraw.slot(g, x + slot.x, y + slot.y);
        // status strip under each bay
        for (int b = 0; b < BAYS; b++) {
            int sx = x + StorageArrayMenu.BAY_X + (b % StorageArrayMenu.BAY_COLS) * 18;
            int sy = y + StorageArrayMenu.BAY_Y + (b / StorageArrayMenu.BAY_COLS) * StorageArrayMenu.BAY_STEP_Y + 18;
            g.fill(sx, sy, sx + 16, sy + 2, bayColor(menu.bayState(b)));
        }
        GuiDraw.button(g, x + BTN_X, y + BTN_Y, BTN_W, BTN_H, overButton(mouseX, mouseY));
        long cap = menu.capacity();
        GuiDraw.bar(g, x + 8, y + 98, 160, 4, cap == 0 ? 0 : (float) menu.used() / cap, GuiDraw.ACCENT);
    }

    private int bayColor(int state) {
        boolean blink = minecraft != null && minecraft.level != null && (minecraft.level.getGameTime() / 8) % 2 == 0;
        return switch (state) {
            case BAY_OK -> menu.status() == StorageArrayBlockEntity.Status.FAILED ? GuiDraw.RED : GuiDraw.GREEN;
            case BAY_REBUILDING -> blink ? GuiDraw.ORANGE : 0xFF5A3A10;
            case BAY_SPARE -> 0xFF2F8CFF;
            case BAY_FOREIGN -> GuiDraw.RED;
            default -> 0xFF2A323C;
        };
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        RaidLevel lvl = menu.level();
        g.drawCenteredString(font, lvl.label(), BTN_X + BTN_W / 2, BTN_Y + 3, GuiDraw.ACCENT);

        double t = menu.temperature();
        g.drawCenteredString(font, String.format(Locale.ROOT, "%.0f°C", t), BTN_X + BTN_W / 2, 40, GuiDraw.temperatureColor(t));

        int n = menu.members();
        if (n > 0) {
            g.drawString(font, Component.translatable("gui.datacenter.array.members", n, lvl.dataDrives(n)), 8, 77, GuiDraw.TEXT_DIM, false);
            g.drawString(font, Component.translatable("gui.datacenter.array.tolerance", lvl.tolerance(n)), 8, 87,
                    lvl.tolerance(n) == 0 ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
        } else {
            g.drawString(font, Component.translatable("gui.datacenter.array.min", lvl.minDrives()), 8, 77, GuiDraw.TEXT_DIM, false);
        }

        StorageArrayBlockEntity.Status st = menu.status();
        Component status = switch (st) {
            case REBUILDING -> Component.translatable("gui.datacenter.array.status.rebuilding", menu.rebuildPercent());
            case DEGRADED -> Component.translatable("gui.datacenter.array.status.degraded", menu.missing());
            default -> Component.translatable("gui.datacenter.array.status." + st.name().toLowerCase(Locale.ROOT));
        };
        g.drawString(font, status, 8, 66, statusColor(st), false);
        g.drawString(font, Component.translatable("gui.datacenter.array.usage", DriveItem.fmt(menu.used()),
                DriveItem.fmt(menu.capacity()), menu.types(), menu.maxTypes()), 8, 106, 0xFF5E6B78, false);
    }

    private static int statusColor(StorageArrayBlockEntity.Status st) {
        return switch (st) {
            case OPTIMAL -> GuiDraw.GREEN;
            case DEGRADED, REBUILDING -> GuiDraw.ORANGE;
            case FAILED, CRITICAL -> GuiDraw.RED;
            default -> GuiDraw.TEXT_DIM;
        };
    }
}
