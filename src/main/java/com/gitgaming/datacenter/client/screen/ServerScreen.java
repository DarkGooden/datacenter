package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.block.entity.ServerRackBlockEntity.ServerState;
import com.gitgaming.datacenter.menu.ServerMenu;
import com.gitgaming.datacenter.storage.OsRole;
import com.gitgaming.datacenter.storage.ServerParts;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.Locale;

/**
 * Bare-metal server GUI. Row 1: motherboard, CPU sockets, boot drive, OS media, PCIe. Row 2: DIMMs. Row 3: data
 * bays. Slots the board or chassis do not provide are drawn as blanking plates.
 */
public class ServerScreen extends AbstractContainerScreen<ServerMenu> {
    private static final int BTN_Y = 110, BTN_H = 12;
    private static final int INST_X = 8, INST_W = 52, OC_X = 62, OC_W = 44, RAID_X = 108, RAID_W = 38, BACK_X = 148, BACK_W = 20;

    public ServerScreen(ServerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 228;
        inventoryLabelY = ServerMenu.INV_Y - 11;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (over(mouseX, mouseY, INST_X, INST_W)) {
            g.renderTooltip(font, font.split(Component.translatable("gui.datacenter.server.install_hint"), 200), mouseX, mouseY);
        } else if (over(mouseX, mouseY, OC_X, OC_W)) {
            g.renderTooltip(font, font.split(Component.translatable("gui.datacenter.server.overclock_hint"), 180), mouseX, mouseY);
        } else if (over(mouseX, mouseY, RAID_X, RAID_W)) {
            g.renderTooltip(font, font.split(Component.translatable("gui.datacenter.server.raid_hint"), 180), mouseX, mouseY);
        } else if (hoveredSlot != null && hoveredSlot.index < ServerParts.SIZE && !hoveredSlot.hasItem()) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.server.slot." + slotKind(hoveredSlot.index)), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    private static String slotKind(int i) {
        if (i < ServerParts.RAM0) return "cpu";
        if (i < ServerParts.DRIVE0) return "ram";
        if (i < ServerParts.GPU0) return "drive";
        if (i < ServerParts.BOARD) return "pcie";
        if (i == ServerParts.BOARD) return "board";
        if (i == ServerParts.BOOT) return "boot";
        return "media";
    }

    private boolean over(double mx, double my, int bx, int bw) {
        int x = leftPos + bx, y = topPos + BTN_Y;
        return mx >= x && mx < x + bw && my >= y && my < y + BTN_H;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            int id = over(mouseX, mouseY, INST_X, INST_W) ? ServerMenu.BUTTON_INSTALL
                    : over(mouseX, mouseY, OC_X, OC_W) ? ServerMenu.BUTTON_OVERCLOCK
                    : over(mouseX, mouseY, RAID_X, RAID_W) ? ServerMenu.BUTTON_RAID
                    : over(mouseX, mouseY, BACK_X, BACK_W) ? ServerMenu.BUTTON_BACK : -1;
            if (id >= 0) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (Slot slot : menu.slots) {
            if (slot.index < ServerParts.SIZE && !menu.slotEnabled(slot.index)) {
                // blanking plate: the board / chassis has no such slot
                int sx = x + ServerMenu.slotX(slot.index), sy = y + ServerMenu.slotY(slot.index);
                g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF2A323C);
                g.fill(sx, sy, sx + 16, sy + 16, 0xFF161B21);
                g.fill(sx + 3, sy + 7, sx + 13, sy + 9, 0xFF2A323C);
                continue;
            }
            GuiDraw.slot(g, x + slot.x, y + slot.y);
        }
        // boot and media slots get a cyan rim: that is where the OS lives
        for (int i : new int[]{ServerParts.BOOT, ServerParts.MEDIA}) {
            int sx = x + ServerMenu.slotX(i), sy = y + ServerMenu.slotY(i);
            g.fill(sx - 1, sy + 17, sx + 17, sy + 18, GuiDraw.ACCENT);
        }
        ServerState st = menu.state();
        // install button (shows progress while installing)
        GuiDraw.button(g, x + INST_X, y + BTN_Y, INST_W, BTN_H, over(mouseX, mouseY, INST_X, INST_W));
        if (st == ServerState.INSTALLING) {
            int w = (INST_W - 2) * menu.installPercent() / 100;
            g.fill(x + INST_X + 1, y + BTN_Y + 1, x + INST_X + 1 + w, y + BTN_Y + BTN_H - 1, 0xFF1F6F8A);
        }
        g.drawCenteredString(font, Component.translatable(st == ServerState.INSTALLING ? "gui.datacenter.server.installing_short"
                : "gui.datacenter.server.install"), x + INST_X + INST_W / 2, y + BTN_Y + 2, GuiDraw.ACCENT);
        boolean oc = menu.isOverclocked();
        GuiDraw.button(g, x + OC_X, y + BTN_Y, OC_W, BTN_H, over(mouseX, mouseY, OC_X, OC_W));
        g.fill(x + OC_X + 3, y + BTN_Y + 3, x + OC_X + 9, y + BTN_Y + 9, oc ? GuiDraw.ORANGE : 0xFF3A4552);
        g.drawString(font, "OC", x + OC_X + 13, y + BTN_Y + 2, oc ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
        boolean raid = menu.isRaid();
        int raidColor = !raid ? GuiDraw.TEXT_DIM : menu.isRaidSynced() ? GuiDraw.GREEN : GuiDraw.ORANGE;
        GuiDraw.button(g, x + RAID_X, y + BTN_Y, RAID_W, BTN_H, over(mouseX, mouseY, RAID_X, RAID_W));
        g.fill(x + RAID_X + 3, y + BTN_Y + 3, x + RAID_X + 9, y + BTN_Y + 9, raid ? raidColor : 0xFF3A4552);
        g.drawString(font, "R1", x + RAID_X + 13, y + BTN_Y + 2, raidColor, false);
        GuiDraw.button(g, x + BACK_X, y + BTN_Y, BACK_W, BTN_H, over(mouseX, mouseY, BACK_X, BACK_W));
        g.drawCenteredString(font, "<", x + BACK_X + BACK_W / 2, y + BTN_Y + 2, GuiDraw.TEXT);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        int l1 = ServerMenu.ROW1_Y - 9;
        g.drawString(font, Component.translatable("gui.datacenter.server.board"), ServerMenu.BOARD_X, l1, GuiDraw.TEXT_DIM, false);
        g.drawString(font, "CPU", ServerMenu.CPU_X, l1, GuiDraw.TEXT_DIM, false);
        g.drawString(font, "OS", ServerMenu.BOOT_X, l1, GuiDraw.ACCENT, false);
        g.drawString(font, "PCIe", ServerMenu.GPU_X, l1, GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.server.dimms", menu.getRam()), 8, ServerMenu.ROW2_Y - 9,
                menu.isEcc() ? GuiDraw.GREEN : GuiDraw.TEXT_DIM, false);
        g.drawString(font, Component.translatable("gui.datacenter.server.bays", menu.chassis().bays), 8, ServerMenu.ROW3_Y - 9,
                GuiDraw.TEXT_DIM, false);

        ServerState st = menu.state();
        OsRole role = menu.role();
        Component status = switch (st) {
            case RUNNING -> Component.translatable("gui.datacenter.server.state.running",
                    Component.translatable("gui.datacenter.os." + (role == null ? "compute" : role.id())));
            case INSTALLING -> Component.translatable("gui.datacenter.server.state.installing", menu.installPercent());
            default -> Component.translatable("gui.datacenter.server.state." + st.name().toLowerCase(Locale.ROOT));
        };
        int color = switch (st) {
            case RUNNING -> GuiDraw.GREEN;
            case INSTALLING -> GuiDraw.ACCENT;
            case NO_OS, NO_BOOT_DRIVE -> GuiDraw.ORANGE;
            default -> GuiDraw.RED;
        };
        g.drawString(font, status, 8, 126, color, false);
        Component spec = Component.translatable("gui.datacenter.server.spec", menu.getCores(), menu.getRam());
        g.drawString(font, spec, imageWidth - 8 - font.width(spec), 126, GuiDraw.TEXT_DIM, false);
    }
}
