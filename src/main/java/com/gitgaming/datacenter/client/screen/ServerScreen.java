package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.menu.ServerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Server configuration GUI: CPU sockets, RAM slots, drive bays, overclock switch and a back button. */
public class ServerScreen extends AbstractContainerScreen<ServerMenu> {
    private static final int OC_X = 8, OC_Y = 56, OC_W = 72, RAID_X = 83, RAID_W = 50, BACK_X = 136, BACK_W = 32, BTN_H = 12;

    public ServerScreen(ServerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (over(mouseX, mouseY, OC_X, OC_W)) {
            g.renderTooltip(font, font.split(Component.translatable("gui.datacenter.server.overclock_hint"), 180), mouseX, mouseY);
        } else if (over(mouseX, mouseY, RAID_X, RAID_W)) {
            g.renderTooltip(font, font.split(Component.translatable("gui.datacenter.server.raid_hint"), 180), mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }

    private boolean over(double mx, double my, int bx, int bw) {
        int x = leftPos + bx, y = topPos + OC_Y;
        return mx >= x && mx < x + bw && my >= y && my < y + BTN_H;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            if (over(mouseX, mouseY, OC_X, OC_W)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ServerMenu.BUTTON_OVERCLOCK);
                return true;
            }
            if (over(mouseX, mouseY, RAID_X, RAID_W)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ServerMenu.BUTTON_RAID);
                return true;
            }
            if (over(mouseX, mouseY, BACK_X, BACK_W)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ServerMenu.BUTTON_BACK);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, x + slot.x, y + slot.y);
        boolean oc = menu.isOverclocked();
        GuiDraw.button(g, x + OC_X, y + OC_Y, OC_W, BTN_H, over(mouseX, mouseY, OC_X, OC_W));
        g.fill(x + OC_X + 3, y + OC_Y + 3, x + OC_X + 9, y + OC_Y + 9, oc ? GuiDraw.ORANGE : 0xFF3A4552);
        g.drawString(font, Component.translatable(oc ? "gui.datacenter.server.overclock_on" : "gui.datacenter.server.overclock_off"),
                x + OC_X + 12, y + OC_Y + 2, oc ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
        boolean raid = menu.isRaid();
        int raidColor = !raid ? GuiDraw.TEXT_DIM : menu.isRaidSynced() ? GuiDraw.GREEN : GuiDraw.ORANGE;
        GuiDraw.button(g, x + RAID_X, y + OC_Y, RAID_W, BTN_H, over(mouseX, mouseY, RAID_X, RAID_W));
        g.fill(x + RAID_X + 3, y + OC_Y + 3, x + RAID_X + 9, y + OC_Y + 9, raid ? raidColor : 0xFF3A4552);
        g.drawString(font, "RAID 1", x + RAID_X + 12, y + OC_Y + 2, raidColor, false);
        GuiDraw.button(g, x + BACK_X, y + OC_Y, BACK_W, BTN_H, over(mouseX, mouseY, BACK_X, BACK_W));
        g.drawCenteredString(font, Component.translatable("gui.datacenter.server.back"), x + BACK_X + BACK_W / 2, y + OC_Y + 2, GuiDraw.TEXT);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        int ly = ServerMenu.ROW_Y - 10;
        g.drawString(font, "CPU", ServerMenu.CPU_X, ly, GuiDraw.TEXT_DIM, false);
        g.drawString(font, "RAM", ServerMenu.RAM_X, ly, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.server.drives"), ServerMenu.DRIVE_X, ly, GuiDraw.TEXT_DIM, false);
        g.drawString(font, "GPU", ServerMenu.GPU_X, ly, GuiDraw.TEXT_DIM, false);
        Component status = menu.isBooted()
                ? Component.translatable("gui.datacenter.server.booted").withColor(GuiDraw.GREEN)
                : Component.translatable("gui.datacenter.server.no_boot").withColor(GuiDraw.RED);
        g.drawString(font, status, 8, 48, GuiDraw.TEXT, false);
        Component spec = Component.translatable(menu.isEcc() ? "gui.datacenter.server.spec_ecc" : "gui.datacenter.server.spec",
                menu.getCores(), menu.getRam());
        g.drawString(font, spec, imageWidth - 8 - font.width(spec), 48, GuiDraw.TEXT_DIM, false);
    }
}
