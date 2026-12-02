package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.network.SanActionPayload;
import com.gitgaming.datacenter.san.SanMenu;
import com.gitgaming.datacenter.san.SanState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * SAN console: four tabs. Volumes (rename, usage), Storage (assign each server / array / tape library to a LUN),
 * Hosts (which LUNs each terminal, module and the autocrafting engine may use) and Access (owner and members).
 */
public class SanScreen extends AbstractContainerScreen<SanMenu> {
    private static final int W = 256, H = 206, TAB_Y = 16, TAB_H = 14, LIST_Y = 36, ROW_H = 18, ROWS = 8;
    private static final String[] TABS = {"volumes", "storage", "hosts", "access"};
    private static final int TAB_W = 58, TAB_STEP = 60, ACCESS = 3;
    private static final int ADD_W = 40, BOX_W = W - 16 - ADD_W - 4;

    private int tab;
    private int scroll;
    private int editing = -1;
    private EditBox nameBox;
    private EditBox memberBox;

    public SanScreen(SanMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = W;
        imageHeight = H;
    }

    @Override
    protected void init() {
        super.init();
        nameBox = new EditBox(font, 0, 0, 110, 12, Component.empty());
        nameBox.setMaxLength(24);
        nameBox.setVisible(false);
        addRenderableWidget(nameBox);
        memberBox = new EditBox(font, leftPos + 9, footerY() - 2, BOX_W - 2, 12, Component.empty());
        memberBox.setMaxLength(16);
        memberBox.setHint(Component.translatable("gui.datacenter.san.member_hint"));
        memberBox.setVisible(false);
        addRenderableWidget(memberBox);
    }

    private int footerY() {
        return topPos + LIST_Y + ROWS * ROW_H + 6;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        boolean show = tab == ACCESS && menu.state().access().manage() && !menu.state().access().owner().isEmpty();
        memberBox.setVisible(show);
        if (!show && memberBox.isFocused()) {
            memberBox.setFocused(false);
            setFocused(null);
        }
    }

    private boolean overAdd(double mx, double my) {
        int bx = leftPos + W - 8 - ADD_W, by = footerY() - 3;
        return memberBox.isVisible() && mx >= bx && mx < bx + ADD_W && my >= by && my < by + 14;
    }

    /** The remove button of a member row, or the claim button of the owner row. */
    private boolean overRowButton(double mx, int row) {
        SanState.Access a = menu.state().access();
        if (!a.manage()) return false;
        int bx = leftPos + W - 8 - (row == 0 ? 70 : 16);
        return (row == 0 ? a.owner().isEmpty() : true) && mx >= bx && mx < leftPos + W - 10;
    }

    private void addMember() {
        String name = memberBox.getValue().trim();
        if (name.isEmpty()) return;
        send(SanActionPayload.ADD_MEMBER, BlockPos.ZERO, 0, 0, name);
        memberBox.setValue("");
    }

    private int rowCount() {
        SanState s = menu.state();
        return switch (tab) {
            case 0 -> s.luns().size();
            case 1 -> s.devices().size();
            case ACCESS -> 1 + s.access().members().size();
            default -> s.hosts().size();
        };
    }

    private int maxScroll() {
        return Math.max(0, rowCount() - ROWS);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int row = rowAt(mouseX, mouseY);
        if (tab == 1 && row >= 0 && mouseX >= leftPos + W - 52) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.san.lun_hint"), mouseX, mouseY);
        } else if (tab == 2 && row >= 0 && mouseX >= leftPos + W - 8 - 8 * 13) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.san.host_hint"), mouseX, mouseY);
        } else if (tab == 0 && row >= 0 && editing < 0 && mouseX < leftPos + 130) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.san.rename_hint"), mouseX, mouseY);
        } else if (tab == ACCESS && row > 0 && overRowButton(mouseX, row)) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.san.member_remove"), mouseX, mouseY);
        } else if (overAdd(mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.san.member_add_hint"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, W, H);
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 8 + i * TAB_STEP;
            boolean hover = mouseX >= tx && mouseX < tx + TAB_W && mouseY >= y + TAB_Y && mouseY < y + TAB_Y + TAB_H;
            GuiDraw.button(g, tx, y + TAB_Y, TAB_W, TAB_H, hover);
            if (i == tab) g.fill(tx + 1, y + TAB_Y + TAB_H - 2, tx + TAB_W - 1, y + TAB_Y + TAB_H - 1, GuiDraw.ACCENT);
            g.drawCenteredString(font, Component.translatable("gui.datacenter.san.tab." + TABS[i]), tx + TAB_W / 2, y + TAB_Y + 3,
                    i == tab ? GuiDraw.TEXT : GuiDraw.TEXT_DIM);
        }
        g.fill(x + 7, y + LIST_Y - 1, x + W - 7, y + LIST_Y + ROWS * ROW_H + 1, 0xFF3A4552);
        g.fill(x + 8, y + LIST_Y, x + W - 8, y + LIST_Y + ROWS * ROW_H, 0xFF101419);
        SanState s = menu.state();
        for (int r = 0; r < ROWS; r++) {
            int i = r + scroll;
            if (i >= rowCount()) break;
            int ry = y + LIST_Y + r * ROW_H;
            if ((r & 1) == 1) g.fill(x + 8, ry, x + W - 8, ry + ROW_H, 0xFF151A20);
            switch (tab) {
                case 0 -> drawLun(g, x, ry, i, s.luns().get(i));
                case 1 -> drawDevice(g, x, ry, s.devices().get(i), mouseX, mouseY);
                case ACCESS -> drawAccess(g, x, ry, i, mouseX, mouseY);
                default -> drawHost(g, x, ry, s.hosts().get(i), mouseX, mouseY);
            }
        }
        if (rowCount() == 0) {
            g.drawCenteredString(font, Component.translatable(s.luns().isEmpty() ? "gui.datacenter.san.offline"
                    : "gui.datacenter.san.empty." + TABS[tab]), x + W / 2, y + LIST_Y + 60, GuiDraw.TEXT_DIM);
        }
        if (maxScroll() > 0) {
            int track = ROWS * ROW_H;
            int knob = Math.max(10, track * ROWS / rowCount());
            int ky = y + LIST_Y + (track - knob) * scroll / maxScroll();
            g.fill(x + W - 7, ky, x + W - 5, ky + knob, GuiDraw.ACCENT);
        }
        if (tab == ACCESS) {
            if (memberBox.isVisible()) {
                g.fill(x + 8, footerY() - 3, x + 8 + BOX_W, footerY() + 11, 0xFF3A4552);
                g.fill(x + 9, footerY() - 2, x + 7 + BOX_W, footerY() + 10, 0xFF101419);
                int bx = x + W - 8 - ADD_W;
                GuiDraw.button(g, bx, footerY() - 3, ADD_W, 14, overAdd(mouseX, mouseY));
                g.drawCenteredString(font, Component.translatable("gui.datacenter.san.member_add"), bx + ADD_W / 2, footerY(), GuiDraw.TEXT);
            } else {
                Component f = Component.translatable(s.access().manage() ? "gui.datacenter.san.footer.access_unowned"
                        : "gui.datacenter.san.footer.access_member");
                g.drawString(font, f, x + 8, footerY(), 0xFF5E6B78, false);
            }
            return;
        }
        Component footer = !s.mappingRequired() ? Component.translatable("gui.datacenter.san.mapping_off")
                : Component.translatable("gui.datacenter.san.footer." + TABS[tab]);
        g.drawString(font, footer, x + 8, y + LIST_Y + ROWS * ROW_H + 6, s.mappingRequired() ? 0xFF5E6B78 : GuiDraw.ORANGE, false);
    }

    private void drawAccess(GuiGraphics g, int x, int ry, int i, int mouseX, int mouseY) {
        SanState.Access a = menu.state().access();
        if (i == 0) {
            g.drawString(font, "♚", x + 12, ry + 5, GuiDraw.ORANGE, false);
            if (a.owner().isEmpty()) {
                g.drawString(font, Component.translatable("gui.datacenter.san.no_owner"), x + 24, ry + 5, GuiDraw.TEXT_DIM, false);
                if (a.manage()) {
                    int bx = x + W - 8 - 70;
                    GuiDraw.button(g, bx, ry + 2, 62, 14, overRowButton(mouseX, 0) && mouseY >= ry && mouseY < ry + ROW_H);
                    g.drawCenteredString(font, Component.translatable("gui.datacenter.san.claim"), bx + 31, ry + 5, GuiDraw.TEXT);
                }
            } else {
                g.drawString(font, a.owner(), x + 24, ry + 5, GuiDraw.TEXT, false);
                Component role = Component.translatable("gui.datacenter.san.role_owner");
                g.drawString(font, role, x + W - 12 - font.width(role), ry + 5, GuiDraw.ORANGE, false);
            }
            return;
        }
        g.drawString(font, "•", x + 13, ry + 5, GuiDraw.ACCENT, false);
        g.drawString(font, a.members().get(i - 1), x + 24, ry + 5, GuiDraw.TEXT, false);
        if (a.manage()) {
            boolean hover = overRowButton(mouseX, i) && mouseY >= ry && mouseY < ry + ROW_H;
            g.drawString(font, "✖", x + W - 20, ry + 5, hover ? GuiDraw.RED : GuiDraw.TEXT_DIM, false);
        } else {
            Component role = Component.translatable("gui.datacenter.san.role_member");
            g.drawString(font, role, x + W - 12 - font.width(role), ry + 5, GuiDraw.TEXT_DIM, false);
        }
    }

    private void drawLun(GuiGraphics g, int x, int ry, int i, SanState.Lun lun) {
        g.fill(x + 12, ry + 4, x + 16, ry + 14, SanState.color(i));
        if (editing != i) g.drawString(font, lun.name(), x + 20, ry + 5, GuiDraw.TEXT, false);
        String info = lun.capacity() == 0 && lun.devices() == 0 ? "" : DriveItem.fmt(lun.used()) + "/" + DriveItem.fmt(lun.capacity());
        Component right = Component.translatable("gui.datacenter.san.lun_info", info, lun.devices(), lun.hosts());
        g.drawString(font, right, x + W - 12 - font.width(right), ry + 5, lun.devices() == 0 ? 0xFF5E6B78 : GuiDraw.TEXT_DIM, false);
    }

    private static String pos(BlockPos p) {
        return p.getX() + "," + p.getY() + "," + p.getZ();
    }

    private void drawDevice(GuiGraphics g, int x, int ry, SanState.Device d, int mouseX, int mouseY) {
        Component label = switch (d.kind()) {
            case SanState.DEV_SERVER -> Component.translatable("gui.datacenter.san.dev.server", d.slot() + 1, d.detail(), pos(d.pos()));
            case SanState.DEV_ARRAY -> Component.translatable("gui.datacenter.san.dev.array", d.detail(), pos(d.pos()));
            default -> Component.translatable("gui.datacenter.san.dev.tape", pos(d.pos()));
        };
        g.drawString(font, label, x + 12, ry + 1, GuiDraw.TEXT, false);
        g.drawString(font, DriveItem.fmt(d.used()) + " / " + DriveItem.fmt(d.capacity()), x + 12, ry + 10, 0xFF5E6B78, false);
        int bx = x + W - 52, by = ry + 3;
        boolean hover = mouseX >= bx && mouseX < bx + 40 && mouseY >= by && mouseY < by + 12;
        GuiDraw.button(g, bx, by, 40, 12, hover);
        g.fill(bx + 2, by + 2, bx + 4, by + 10, SanState.color(d.lun()));
        g.drawCenteredString(font, d.lun() < 0 ? "—" : "LUN " + d.lun(), bx + 22, by + 2, d.lun() < 0 ? GuiDraw.ORANGE : GuiDraw.TEXT);
    }

    private void drawHost(GuiGraphics g, int x, int ry, SanState.Host h, int mouseX, int mouseY) {
        String kind = switch (h.kind()) {
            case SanState.HOST_TERMINAL -> "terminal";
            case SanState.HOST_IMPORT -> "import";
            case SanState.HOST_EXPORT -> "export";
            case SanState.HOST_CLOUD -> "cloud";
            case SanState.HOST_PORT -> "port";
            case SanState.HOST_EMITTER -> "emitter";
            default -> "crafting";
        };
        g.drawString(font, Component.translatable("gui.datacenter.san.host." + kind), x + 12, ry + 1, GuiDraw.TEXT, false);
        g.drawString(font, pos(h.pos()), x + 12, ry + 10, 0xFF5E6B78, false);
        for (int b = 0; b < 8; b++) {
            int bx = x + W - 8 - (8 - b) * 13, by = ry + 3;
            boolean on = (h.mask() & (1 << b)) != 0;
            g.fill(bx, by, bx + 12, by + 12, on ? SanState.color(b) : 0xFF3A4552);
            g.fill(bx + 1, by + 1, bx + 11, by + 11, on ? SanState.color(b) : 0xFF1C2128);
            g.drawCenteredString(font, Integer.toString(b), bx + 6, by + 2, on ? 0xFF101419 : GuiDraw.TEXT_DIM);
        }
        if (h.mask() == 0 && menu.state().mappingRequired()) {
            g.drawString(font, Component.translatable("gui.datacenter.san.unmapped"), x + 92, ry + 5, GuiDraw.ORANGE, false);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        Component msg = minecraft == null || minecraft.level == null ? null : menu.clientMessage(minecraft.level.getGameTime());
        if (msg != null) g.drawString(font, msg, W - 8 - font.width(msg), titleLabelY, GuiDraw.ACCENT, false);
    }

    private int rowAt(double mx, double my) {
        int rx = (int) mx - leftPos, ry = (int) my - topPos - LIST_Y;
        if (rx < 8 || rx >= W - 8 || ry < 0 || ry >= ROWS * ROW_H) return -1;
        int i = ry / ROW_H + scroll;
        return i < rowCount() ? i : -1;
    }

    private void send(int action, BlockPos pos, int slot, int value, String text) {
        PacketDistributor.sendToServer(new SanActionPayload(menu.containerId, action, pos, slot, value, text));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (editing >= 0 && nameBox.isMouseOver(mx, my)) return super.mouseClicked(mx, my, button);
        if (editing >= 0) stopEditing(false);
        if (memberBox.isVisible() && memberBox.isMouseOver(mx, my)) {
            memberBox.setFocused(true);
            setFocused(memberBox);
            return super.mouseClicked(mx, my, button);
        }
        if (memberBox.isFocused()) {
            memberBox.setFocused(false);
            setFocused(null);
        }
        if (button == 0 && overAdd(mx, my)) {
            addMember();
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            int tx = leftPos + 8 + i * TAB_STEP;
            if (mx >= tx && mx < tx + TAB_W && my >= topPos + TAB_Y && my < topPos + TAB_Y + TAB_H) {
                tab = i;
                scroll = 0;
                return true;
            }
        }
        int row = rowAt(mx, my);
        if (row >= 0) {
            SanState s = menu.state();
            int ry = topPos + LIST_Y + (row - scroll) * ROW_H;
            if (tab == 0 && mx < leftPos + 130) {
                startEditing(row, ry);
                return true;
            }
            if (tab == ACCESS && button == 0 && overRowButton(mx, row)) {
                if (row == 0) send(SanActionPayload.CLAIM, BlockPos.ZERO, 0, 0, "");
                else send(SanActionPayload.REMOVE_MEMBER, BlockPos.ZERO, 0, 0, s.access().members().get(row - 1));
                return true;
            }
            if (tab == 1) {
                SanState.Device d = s.devices().get(row);
                int bx = leftPos + W - 52;
                if (mx >= bx && mx < bx + 40) {
                    int next = button == 1 ? (d.lun() <= -1 ? 7 : d.lun() - 1) : (d.lun() >= 7 ? -1 : d.lun() + 1);
                    send(SanActionPayload.SET_LUN, d.pos(), d.slot(), next, "");
                    return true;
                }
            }
            if (tab == 2) {
                SanState.Host h = s.hosts().get(row);
                for (int b = 0; b < 8; b++) {
                    int bx = leftPos + W - 8 - (8 - b) * 13;
                    if (mx >= bx && mx < bx + 12 && my >= ry + 3 && my < ry + 15) {
                        send(SanActionPayload.TOGGLE_HOST, h.pos(), h.kind(), b, "");
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void startEditing(int lun, int ry) {
        editing = lun;
        nameBox.setX(leftPos + 18);
        nameBox.setY(ry + 3);
        nameBox.setValue(menu.state().luns().get(lun).name());
        nameBox.setVisible(true);
        nameBox.setFocused(true);
        setFocused(nameBox);
    }

    private void stopEditing(boolean save) {
        if (save && editing >= 0) send(SanActionPayload.RENAME, BlockPos.ZERO, 0, editing, nameBox.getValue());
        editing = -1;
        nameBox.setVisible(false);
        nameBox.setFocused(false);
        setFocused(null);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (editing >= 0) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                stopEditing(true);
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                stopEditing(false);
                return true;
            }
            nameBox.keyPressed(key, scan, mods);
            return true;
        }
        if (memberBox.isVisible() && memberBox.isFocused()) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                addMember();
                return true;
            }
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                memberBox.keyPressed(key, scan, mods);
                return true;
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (editing >= 0) return nameBox.charTyped(c, mods);
        if (memberBox.isVisible() && memberBox.isFocused()) return memberBox.charTyped(c, mods);
        return super.charTyped(c, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (editing >= 0) stopEditing(false);
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(sy)));
        return true;
    }

    /** For screenshots: switch tab programmatically. */
    public void selectTab(int t) {
        tab = Math.max(0, Math.min(TABS.length - 1, t));
        scroll = 0;
    }

    static List<String> tabs() {
        return List.of(TABS);
    }
}
