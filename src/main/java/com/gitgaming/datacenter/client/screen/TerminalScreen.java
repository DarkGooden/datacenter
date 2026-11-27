package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.TerminalMenu;
import com.gitgaming.datacenter.network.TerminalActionPayload;
import com.gitgaming.datacenter.storage.NetworkStats;
import com.gitgaming.datacenter.storage.StoredStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static com.gitgaming.datacenter.menu.TerminalMenu.COLS;
import static com.gitgaming.datacenter.menu.TerminalMenu.GRID_X;
import static com.gitgaming.datacenter.menu.TerminalMenu.GRID_Y;
import static com.gitgaming.datacenter.menu.TerminalMenu.ROWS;

public class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final int SCROLL_X = 174, SCROLL_W = 12, SCROLL_H = ROWS * 18, THUMB_H = 15;

    private EditBox search;
    private int scroll;
    private boolean draggingScroll;
    private int seenRevision = -1;
    private String lastQuery = "";
    private List<StoredStack> view = List.of();

    public TerminalScreen(TerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 194;
        imageHeight = 219;
        inventoryLabelY = 126;
    }

    @Override
    protected void init() {
        super.init();
        search = new EditBox(font, leftPos + 96, topPos + 5, 90, 12, Component.translatable("gui.datacenter.search"));
        search.setMaxLength(64);
        search.setHint(Component.translatable("gui.datacenter.search").withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(search);
    }

    // ---------------------------------------------------------------- view

    private void refreshView() {
        String query = search.getValue();
        if (seenRevision == menu.getRevision() && lastQuery.equals(query)) return;
        seenRevision = menu.getRevision();
        lastQuery = query;
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<StoredStack> list = new ArrayList<>();
        for (StoredStack e : menu.getEntries()) {
            if (q.isEmpty() || e.template().getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)) list.add(e);
        }
        list.sort(Comparator.comparingLong(StoredStack::count).reversed()
                .thenComparing(e -> e.template().getHoverName().getString()));
        view = list;
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private int maxScroll() {
        int rows = (view.size() + COLS - 1) / COLS;
        return Math.max(0, rows - ROWS);
    }

    private boolean inGrid(double mx, double my) {
        double rx = mx - (leftPos + GRID_X), ry = my - (topPos + GRID_Y);
        return rx >= 0 && ry >= 0 && rx < COLS * 18 && ry < ROWS * 18;
    }

    private int hoveredIndex(double mx, double my) {
        if (!inGrid(mx, my)) return -1;
        int col = (int) (mx - (leftPos + GRID_X)) / 18;
        int row = (int) (my - (topPos + GRID_Y)) / 18;
        int idx = (scroll + row) * COLS + col;
        return idx < view.size() ? idx : -1;
    }

    // ---------------------------------------------------------------- rendering

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        refreshView();
        super.render(g, mouseX, mouseY, partialTick);
        int idx = hoveredIndex(mouseX, mouseY);
        if (idx >= 0 && menu.getCarried().isEmpty()) {
            StoredStack e = view.get(idx);
            List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(e.template()));
            lines.add(Component.translatable("gui.datacenter.stored", String.format(Locale.ROOT, "%,d", e.count()))
                    .withStyle(ChatFormatting.AQUA));
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) GuiDraw.slot(g, x + GRID_X + c * 18, y + GRID_Y + r * 18);
        }
        for (Slot slot : menu.slots) GuiDraw.slot(g, x + slot.x, y + slot.y);

        // scrollbar
        int sx = x + SCROLL_X, sy = y + GRID_Y;
        g.fill(sx - 1, sy - 1, sx + SCROLL_W + 1, sy + SCROLL_H + 1, 0xFF3A4552);
        g.fill(sx, sy, sx + SCROLL_W, sy + SCROLL_H, 0xFF101419);
        int max = maxScroll();
        int thumbY = sy + (max == 0 ? 0 : Math.round((SCROLL_H - THUMB_H) * (scroll / (float) max)));
        g.fill(sx + 1, thumbY, sx + SCROLL_W - 1, thumbY + THUMB_H, max == 0 ? 0xFF4A5562 : GuiDraw.ACCENT);

        // items
        int start = scroll * COLS;
        for (int i = 0; i < COLS * ROWS; i++) {
            int idx = start + i;
            if (idx >= view.size()) break;
            StoredStack e = view.get(idx);
            int ix = x + GRID_X + (i % COLS) * 18, iy = y + GRID_Y + (i / COLS) * 18;
            g.renderItem(e.template(), ix, iy);
            drawCount(g, ix, iy, e.count());
        }

        int hovered = hoveredIndex(mouseX, mouseY);
        if (inGrid(mouseX, mouseY)) {
            int col = (mouseX - (x + GRID_X)) / 18, row = (mouseY - (y + GRID_Y)) / 18;
            int hx = x + GRID_X + col * 18, hy = y + GRID_Y + row * 18;
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.fill(hx, hy, hx + 16, hy + 16, hovered >= 0 || !menu.getCarried().isEmpty() ? 0x60FFFFFF : 0x20FFFFFF);
            g.pose().popPose();
        }

        if (!menu.getStats().online()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 310);
            g.drawCenteredString(font, Component.translatable("gui.datacenter.offline"),
                    x + GRID_X + COLS * 9, y + GRID_Y + ROWS * 9 - 4, GuiDraw.RED);
            g.pose().popPose();
        }
    }

    private void drawCount(GuiGraphics g, int x, int y, long count) {
        String text = DriveItem.fmt(count);
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        g.pose().scale(0.5f, 0.5f, 1.0f);
        g.drawString(font, text, (x + 16) * 2 - font.width(text), (y + 16) * 2 - 8, 0xFFFFFFFF, true);
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        NetworkStats s = menu.getStats();
        g.drawString(font, Component.translatable("gui.datacenter.stats",
                DriveItem.fmt(s.used()), DriveItem.fmt(s.capacity()), s.types(), s.maxTypes()), 8, 19, GuiDraw.TEXT_DIM, false);
        Component energy = Component.translatable("gui.datacenter.energy",
                DriveItem.fmt(s.energy()), DriveItem.fmt(s.energyCapacity()));
        g.drawString(font, energy, imageWidth - 8 - font.width(energy), inventoryLabelY,
                s.online() ? GuiDraw.YELLOW : GuiDraw.TEXT_DIM, false);
    }

    // ---------------------------------------------------------------- input

    private void send(int action, ItemStack template) {
        PacketDistributor.sendToServer(new TerminalActionPayload(menu.containerId, action,
                template.isEmpty() ? ItemStack.EMPTY : template.copyWithCount(1)));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inGrid(mx, my) && (button == 0 || button == 1)) {
            if (!menu.getCarried().isEmpty()) {
                send(button == 1 ? TerminalMenu.ACTION_INSERT_ONE : TerminalMenu.ACTION_INSERT_ALL, ItemStack.EMPTY);
            } else {
                int idx = hoveredIndex(mx, my);
                if (idx >= 0) {
                    int action = hasShiftDown() ? TerminalMenu.ACTION_TAKE_TO_INVENTORY
                            : button == 1 ? TerminalMenu.ACTION_TAKE_HALF : TerminalMenu.ACTION_TAKE_STACK;
                    send(action, view.get(idx).template());
                }
            }
            return true;
        }
        if (overScrollbar(mx, my) && button == 0) {
            draggingScroll = true;
            scrollTo(my);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private boolean overScrollbar(double mx, double my) {
        double rx = mx - (leftPos + SCROLL_X), ry = my - (topPos + GRID_Y);
        return rx >= 0 && rx < SCROLL_W && ry >= 0 && ry < SCROLL_H;
    }

    private void scrollTo(double my) {
        int max = maxScroll();
        if (max == 0) return;
        double f = (my - (topPos + GRID_Y) - THUMB_H / 2.0) / (SCROLL_H - THUMB_H);
        scroll = Mth.clamp((int) Math.round(f * max), 0, max);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (draggingScroll) {
            scrollTo(my);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        draggingScroll = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (scrollY != 0) {
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) return super.keyPressed(keyCode, scanCode, modifiers);
        if (search.isFocused()) {
            search.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
