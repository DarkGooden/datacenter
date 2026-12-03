package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.crafting.RecipeIndex;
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
    private static final int TAB_X = 94, TAB_Y = 4, TAB_W = 14, TAB_H = 13;
    private static final int CANCEL_W = 10, MESSAGE_TICKS = 120;
    private static final int SORT_X = 110;
    /** 0 = by amount, 1 = by name, 2 = by mod. Kept while the game runs. */
    private static int sortMode;
    private static final String[] SORT_ICONS = {"#", "A", "@"};

    private EditBox search;
    private int scroll;
    private boolean draggingScroll;
    private int seenRevision = -1;
    private String lastQuery = "";
    private List<StoredStack> view = List.of();
    /** Craft tab: the grid lists everything the network can autocraft. */
    private boolean craftMode;
    /** Craft tab, job list: the grid shows the queued jobs; clicking one cancels it. */
    private boolean jobsMode;
    private List<com.gitgaming.datacenter.crafting.JobView> jobView = List.of();

    public TerminalScreen(TerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 194;
        imageHeight = 219;
        inventoryLabelY = 126;
    }

    @Override
    protected void init() {
        super.init();
        search = new EditBox(font, leftPos + 128, topPos + 5, 58, 12, Component.translatable("gui.datacenter.search"));
        search.setMaxLength(64);
        search.setHint(Component.translatable("gui.datacenter.search").withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(search);
    }

    // ---------------------------------------------------------------- view

    private void refreshView() {
        if (jobsMode && menu.getJobs().isEmpty()) {
            jobsMode = false;
            seenRevision = -1;
        }
        String query = search.getValue();
        if (seenRevision == menu.getRevision() && lastQuery.equals(query)) return;
        seenRevision = menu.getRevision();
        lastQuery = query;
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<StoredStack> list = new ArrayList<>();
        // "@mod" tokens filter by namespace, the rest by name
        StringBuilder nameQuery = new StringBuilder();
        List<String> mods = new ArrayList<>();
        for (String token : q.split("\\s+")) {
            if (token.startsWith("@")) {
                if (token.length() > 1) mods.add(token.substring(1));
            } else if (!token.isEmpty()) {
                if (nameQuery.length() > 0) nameQuery.append(' ');
                nameQuery.append(token);
            }
        }
        q = nameQuery.toString();
        if (jobsMode) {
            jobView = menu.getJobs();
            for (var j : jobView) list.add(new StoredStack(j.target(), j.amount()));
        } else if (craftMode) {
            if (minecraft != null && minecraft.level != null) {
                RecipeIndex index = RecipeIndex.of(minecraft.level.getRecipeManager(), minecraft.level.registryAccess());
                for (ItemStack out : menu.getPatternOutputs()) {
                    if (matches(out, q, mods)) list.add(new StoredStack(out, out.getCount()));
                }
                for (ItemStack out : index.craftables()) {
                    if (matches(out, q, mods) && menu.getPatternOutputs().stream().noneMatch(p -> p.is(out.getItem()))) {
                        list.add(new StoredStack(out, out.getCount()));
                    }
                }
            }
        } else {
            for (StoredStack e : menu.getEntries()) {
                if (matches(e.template(), q, mods)) list.add(e);
            }
            Comparator<StoredStack> byName = Comparator.comparing(e -> e.template().getHoverName().getString());
            list.sort(switch (sortMode) {
                case 1 -> byName;
                case 2 -> Comparator.<StoredStack, String>comparing(e -> modOf(e.template())).thenComparing(byName);
                default -> Comparator.comparingLong(StoredStack::count).reversed().thenComparing(byName);
            });
        }
        view = list;
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private static String modOf(ItemStack stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
    }

    private static boolean matches(ItemStack stack, String name, List<String> mods) {
        for (String m : mods) if (!modOf(stack).contains(m)) return false;
        return name.isEmpty() || stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(name);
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
            if (jobsMode && idx < jobView.size()) {
                var j = jobView.get(idx);
                lines.add(Component.translatable("gui.datacenter.craft.job", idx + 1, j.amount(), j.progress()).withStyle(ChatFormatting.AQUA));
                lines.add(Component.translatable(j.waiting() ? "gui.datacenter.craft.job_waiting" : "gui.datacenter.craft.job_running")
                        .withStyle(j.waiting() ? ChatFormatting.GOLD : ChatFormatting.GREEN));
                lines.add(Component.translatable("gui.datacenter.craft.job_hint").withStyle(ChatFormatting.GRAY));
            } else if (craftMode) {
                long per = Math.max(1, e.count());
                lines.add(Component.translatable("gui.datacenter.craft.hint", per, per * 8, per * 64).withStyle(ChatFormatting.AQUA));
            } else {
                lines.add(Component.translatable("gui.datacenter.stored", String.format(Locale.ROOT, "%,d", e.count()))
                        .withStyle(ChatFormatting.AQUA));
            }
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else if (overTab(mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable(craftMode ? "gui.datacenter.tab.storage" : "gui.datacenter.tab.craft"), mouseX, mouseY);
        } else if (overSort(mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.sort." + sortMode), mouseX, mouseY);
        } else if (overCancel(mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable(jobsMode ? "gui.datacenter.craft.back" : "gui.datacenter.craft.list"), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        GuiDraw.panel(g, x, y, imageWidth, imageHeight);
        GuiDraw.button(g, x + TAB_X, y + TAB_Y, TAB_W, TAB_H, overTab(mouseX, mouseY) || craftMode);
        g.drawCenteredString(font, craftMode ? "▤" : "⚒", x + TAB_X + TAB_W / 2, y + TAB_Y + 3, craftMode ? GuiDraw.ACCENT : GuiDraw.TEXT);
        if (!craftMode) {
            GuiDraw.button(g, x + SORT_X, y + TAB_Y, TAB_W, TAB_H, overSort(mouseX, mouseY));
            g.drawCenteredString(font, SORT_ICONS[sortMode], x + SORT_X + TAB_W / 2, y + TAB_Y + 3, GuiDraw.TEXT);
        }
        if (showCancel()) {
            int cx = x + cancelX();
            GuiDraw.button(g, cx, y + 17, CANCEL_W, 11, overCancel(mouseX, mouseY) || jobsMode);
            g.drawCenteredString(font, "☰", cx + CANCEL_W / 2, y + 19, jobsMode ? GuiDraw.ACCENT : GuiDraw.TEXT);
        }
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
            if (!craftMode || jobsMode || e.count() > 1) drawCount(g, ix, iy, e.count());
            if (jobsMode && idx < jobView.size()) {
                var j = jobView.get(idx);
                g.pose().pushPose();
                g.pose().translate(0, 0, 310);
                g.fill(ix, iy + 15, ix + 16, iy + 16, 0xFF101419);
                g.fill(ix, iy + 15, ix + Math.round(16 * j.progress() / 100f), iy + 16, j.waiting() ? GuiDraw.ORANGE : GuiDraw.GREEN);
                g.pose().popPose();
            }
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

        NetworkStats st = menu.getStats();
        Component overlay = !st.online() ? Component.translatable("gui.datacenter.offline")
                : st.cores() == 0 ? Component.translatable("gui.datacenter.no_compute") : null;
        if (overlay != null) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 310);
            int cx = x + GRID_X + COLS * 9, cy = y + GRID_Y + ROWS * 9 - 4;
            int w = font.width(overlay) + 8;
            g.fill(cx - w / 2, cy - 3, cx + w / 2, cy + 11, 0xE0101419);
            g.drawCenteredString(font, overlay, cx, cy, GuiDraw.RED);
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
        g.drawString(font, jobsMode ? Component.translatable("gui.datacenter.craft.queue")
                        : craftMode ? Component.translatable("gui.datacenter.tab.craft") : title, titleLabelX, titleLabelY,
                GuiDraw.TEXT, false);
        boolean showMessage = minecraft != null && minecraft.level != null
                && minecraft.level.getGameTime() - menu.getMessageTime() < MESSAGE_TICKS && !menu.getMessage().getString().isEmpty();
        if (showMessage) {
            g.drawString(font, font.plainSubstrByWidth(menu.getMessage().getString(), 110), inventoryLabelX, inventoryLabelY,
                    menu.getMessage().getStyle().getColor() == null ? GuiDraw.TEXT : menu.getMessage().getStyle().getColor().getValue(), false);
        } else {
            g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        }
        NetworkStats s = menu.getStats();
        if (craftMode) {
            Component jobs = s.jobs() == 0 ? Component.translatable("gui.datacenter.craft.idle")
                    : Component.translatable("gui.datacenter.craft.jobs", s.jobs(), s.jobProgress());
            g.drawString(font, jobs, 8, 19, s.jobs() == 0 ? GuiDraw.TEXT_DIM : GuiDraw.ACCENT, false);
        } else {
            g.drawString(font, Component.translatable("gui.datacenter.stats",
                    DriveItem.fmt(s.used()), DriveItem.fmt(s.capacity()), s.types(), s.maxTypes()), 8, 19, GuiDraw.TEXT_DIM, false);
        }
        Component compute = menu.isBusy() ? Component.translatable("gui.datacenter.busy")
                : Component.translatable("gui.datacenter.compute", s.cores(), DriveItem.fmt(s.ramGb()));
        int right = showCancel() ? cancelX() - 3 : imageWidth - 8;
        g.drawString(font, compute, right - font.width(compute), 19, menu.isBusy() ? GuiDraw.ORANGE : GuiDraw.TEXT_DIM, false);
        Component energy = Component.translatable("gui.datacenter.energy",
                DriveItem.fmt(s.energy()), DriveItem.fmt(s.energyCapacity()));
        g.drawString(font, energy, imageWidth - 8 - font.width(energy), inventoryLabelY,
                s.online() ? GuiDraw.YELLOW : GuiDraw.TEXT_DIM, false);
    }

    // ---------------------------------------------------------------- input

    private void send(int action, ItemStack template) {
        send(action, template, 0);
    }

    private void send(int action, ItemStack template, int amount) {
        PacketDistributor.sendToServer(new TerminalActionPayload(menu.containerId, action,
                template.isEmpty() ? ItemStack.EMPTY : template.copyWithCount(1), amount));
    }

    public void setCraftMode(boolean craft) {
        craftMode = craft;
        jobsMode = false;
        seenRevision = -1;
        scroll = 0;
    }

    /** Opens the job list of the craft tab (wiki screenshots). */
    public void showJobs() {
        craftMode = true;
        jobsMode = true;
        seenRevision = -1;
        scroll = 0;
    }

    private boolean overTab(double mx, double my) {
        double rx = mx - (leftPos + TAB_X), ry = my - (topPos + TAB_Y);
        return rx >= 0 && rx < TAB_W && ry >= 0 && ry < TAB_H;
    }

    private boolean overSort(double mx, double my) {
        if (craftMode) return false;
        double rx = mx - (leftPos + SORT_X), ry = my - (topPos + TAB_Y);
        return rx >= 0 && rx < TAB_W && ry >= 0 && ry < TAB_H;
    }

    private boolean showCancel() {
        return craftMode && menu.getStats().jobs() > 0;
    }

    private int cancelX() {
        return imageWidth - 8 - CANCEL_W;
    }

    private boolean overCancel(double mx, double my) {
        if (!showCancel()) return false;
        double rx = mx - (leftPos + cancelX()), ry = my - (topPos + 17);
        return rx >= 0 && rx < CANCEL_W && ry >= 0 && ry < 11;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && overTab(mx, my)) {
            craftMode = !craftMode;
            jobsMode = false;
            seenRevision = -1;
            scroll = 0;
            return true;
        }
        if (button == 0 && overSort(mx, my)) {
            sortMode = (sortMode + 1) % SORT_ICONS.length;
            seenRevision = -1;
            return true;
        }
        if (button == 0 && overCancel(mx, my)) {
            jobsMode = !jobsMode;
            seenRevision = -1;
            scroll = 0;
            return true;
        }
        if (jobsMode && inGrid(mx, my)) {
            int idx = hoveredIndex(mx, my);
            if (button == 0 && idx >= 0 && idx < jobView.size()) {
                if (hasShiftDown()) send(TerminalMenu.ACTION_CANCEL_JOBS, ItemStack.EMPTY);
                else send(TerminalMenu.ACTION_CANCEL_JOB, jobView.get(idx).target(), idx);
            }
            return true;
        }
        if (craftMode && inGrid(mx, my) && (button == 0 || button == 1)) {
            int idx = hoveredIndex(mx, my);
            if (idx >= 0) {
                StoredStack e = view.get(idx);
                long per = Math.max(1, e.count());
                long amount = hasShiftDown() ? per * 64 : button == 1 ? per * 8 : per;
                send(TerminalMenu.ACTION_CRAFT, e.template(), (int) Math.min(4096, amount));
            }
            return true;
        }
        if (inGrid(mx, my) && (button == 0 || button == 1)) {
            int hovered = hoveredIndex(mx, my);
            ItemStack carried = menu.getCarried();
            if (!carried.isEmpty() && button == 0 && hovered >= 0
                    && com.gitgaming.datacenter.storage.FluidUnits.isFluid(view.get(hovered).template())
                    && net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(carried).isPresent()) {
                // a container on the cursor over a fluid: fill it
                send(TerminalMenu.ACTION_FILL, view.get(hovered).template());
            } else if (!carried.isEmpty()) {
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
