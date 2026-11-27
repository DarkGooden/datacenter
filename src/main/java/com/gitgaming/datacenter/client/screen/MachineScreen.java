package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.item.ChipItem;
import com.gitgaming.datacenter.machine.MachineBlockEntity;
import com.gitgaming.datacenter.machine.MachineMenu;
import com.gitgaming.datacenter.machine.Multiblock;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.Locale;

/** Generic machine GUI: inputs, progress arrow, outputs, FE gauge, status and multiblock diagnostics. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int BAR_X = 8, BAR_Y = 18, BAR_W = 6, BAR_H = 52;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 180;
        inventoryLabelY = MachineMenu.INV_Y - 11;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int rx = mouseX - leftPos, ry = mouseY - topPos;
        if (rx >= BAR_X - 1 && rx <= BAR_X + BAR_W && ry >= BAR_Y - 1 && ry <= BAR_Y + BAR_H) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.datacenter.machine.energy", fmt(menu.energy()), fmt(menu.capacity())),
                    Component.translatable("gui.datacenter.machine.usage", menu.usage())), mouseX, mouseY);
        } else if (menu.type().tool && hoveredSlot != null && hoveredSlot.index == menu.type().toolSlot() && !hoveredSlot.hasItem()) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.machine.tool_hint"), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    private static String fmt(int fe) {
        if (fe >= 1_000_000) return String.format(Locale.ROOT, "%.1fM", fe / 1_000_000.0);
        if (fe >= 10_000) return String.format(Locale.ROOT, "%.0fk", fe / 1_000.0);
        return Integer.toString(fe);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, x + slot.x, y + slot.y);
        // FE gauge (vertical)
        int cap = Math.max(1, menu.capacity());
        int filled = Math.round(BAR_H * Math.min(1f, menu.energy() / (float) cap));
        g.fill(x + BAR_X - 1, y + BAR_Y - 1, x + BAR_X + BAR_W + 1, y + BAR_Y + BAR_H + 1, 0xFF3A4552);
        g.fill(x + BAR_X, y + BAR_Y, x + BAR_X + BAR_W, y + BAR_Y + BAR_H, 0xFF101419);
        if (filled > 0) g.fill(x + BAR_X, y + BAR_Y + BAR_H - filled, x + BAR_X + BAR_W, y + BAR_Y + BAR_H, 0xFFE03F3F);
        // progress arrow
        int ax = x + MachineMenu.ARROW_X, ay = y + MachineMenu.ARROW_Y + 6;
        float frac = menu.maxProgress() == 0 ? 0 : menu.progress() / (float) menu.maxProgress();
        GuiDraw.bar(g, ax, ay, 20, 4, frac, menu.state() == MachineBlockEntity.State.RUNNING ? GuiDraw.ACCENT : 0xFF5E6B78);
        g.fill(ax + 20, ay - 2, ax + 21, ay + 6, 0xFF3A4552);
        g.fill(ax + 21, ay - 1, ax + 22, ay + 5, 0xFF3A4552);
        g.fill(ax + 22, ay, ax + 23, ay + 4, 0xFF3A4552);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        if (menu.type().tool) {
            g.drawString(font, Component.translatable("gui.datacenter.machine.tool"), MachineMenu.toolX(menu.type()) - 26,
                    MachineMenu.toolY() + 4, GuiDraw.TEXT_DIM, false);
        }
        MachineBlockEntity.State st = menu.state();
        Component status;
        int color;
        switch (st) {
            case RUNNING -> {
                status = Component.translatable("gui.datacenter.machine.state.running",
                        menu.maxProgress() == 0 ? 0 : menu.progress() * 100 / menu.maxProgress());
                color = GuiDraw.GREEN;
            }
            case NO_POWER -> {
                status = Component.translatable("gui.datacenter.machine.state.no_power", menu.usage());
                color = GuiDraw.RED;
            }
            case OUTPUT_FULL -> {
                status = Component.translatable("gui.datacenter.machine.state.output_full");
                color = GuiDraw.ORANGE;
            }
            case INCOMPLETE -> {
                status = Component.translatable("gui.datacenter.machine.state.incomplete");
                color = GuiDraw.ORANGE;
            }
            default -> {
                status = Component.translatable("gui.datacenter.machine.state.idle");
                color = GuiDraw.TEXT_DIM;
            }
        }
        g.drawString(font, status, 20, 68, color, false);
        if (st == MachineBlockEntity.State.INCOMPLETE && menu.errY() >= 0) {
            Multiblock m = menu.type().structure();
            Multiblock.Key key = m == null ? null : m.keys().get(menu.errKey());
            Component name = key == null ? Component.literal("?") : key.name();
            g.drawString(font, Component.translatable("gui.datacenter.multiblock.missing", name,
                    menu.errY() + 1, menu.errZ() + 1, menu.errX() + 1), 20, 77, 0xFF5E6B78, false);
        } else if (menu.quality() >= 0) {
            g.drawString(font, Component.translatable("gui.datacenter.machine.quality", menu.quality(),
                    ChipItem.node(menu.quality())), 20, 77, GuiDraw.ACCENT, false);
        }
    }
}
