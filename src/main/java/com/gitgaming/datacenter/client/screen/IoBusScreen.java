package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.block.entity.IoBusBlockEntity;
import com.gitgaming.datacenter.menu.IoBusMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class IoBusScreen extends AbstractContainerScreen<IoBusMenu> {
    private static final int BTN_Y = 4, BTN_W = 14, BTN_H = 13;
    private static final int TAG_X = 176 - 8 - BTN_W, LIST_X = TAG_X - BTN_W - 2;
    private final boolean export;

    public IoBusScreen(IoBusMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
        this.export = menu.isExport(inventory.player);
    }

    /** Import with a blacklist: amounts do not apply. */
    private boolean amountsApply() {
        return export || !menu.isBlacklist();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (over(mouseX, mouseY, TAG_X)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isTagMode() ? "gui.datacenter.io.mode_tag" : "gui.datacenter.io.mode_item"),
                    Component.translatable("gui.datacenter.io.mode_hint").withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (!export && over(mouseX, mouseY, LIST_X)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable(menu.isBlacklist() ? "gui.datacenter.io.blacklist" : "gui.datacenter.io.whitelist"),
                    Component.translatable("gui.datacenter.io.list_hint").withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        } else if (hoveredFilter() >= 0 && !hoveredSlot.hasItem()) {
            List<Component> lines = amountLines(hoveredFilter());
            if (!lines.isEmpty()) g.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    /** Filter slot under the mouse, -1 if none. */
    private int hoveredFilter() {
        return hoveredSlot != null && hoveredSlot.index < IoBusBlockEntity.FILTER ? hoveredSlot.index : -1;
    }

    private List<Component> amountLines(int slot) {
        List<Component> lines = new ArrayList<>();
        if (!amountsApply()) return lines;
        int n = menu.amount(slot);
        lines.add(n == 0
                ? Component.translatable(export ? "gui.datacenter.io.amount_off_export" : "gui.datacenter.io.amount_off_import")
                : Component.translatable(export ? "gui.datacenter.io.amount_export" : "gui.datacenter.io.amount_import", n)
                .withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("gui.datacenter.io.amount_hint").withStyle(ChatFormatting.GRAY));
        return lines;
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = new ArrayList<>(super.getTooltipFromContainerItem(stack));
        int slot = hoveredFilter();
        if (slot >= 0) lines.addAll(amountLines(slot));
        return lines;
    }

    private boolean over(double mx, double my, int bx) {
        double rx = mx - (leftPos + bx), ry = my - (topPos + BTN_Y);
        return rx >= 0 && rx < BTN_W && ry >= 0 && ry < BTN_H;
    }

    private void press(int id) {
        if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && over(mx, my, TAG_X)) {
            press(IoBusMenu.BUTTON_TAGS);
            return true;
        }
        if (button == 0 && !export && over(mx, my, LIST_X)) {
            press(IoBusMenu.BUTTON_BLACKLIST);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        int slot = hoveredFilter();
        if (slot >= 0 && scrollY != 0 && amountsApply()) {
            int step = (scrollY > 0 ? 0 : 1) + (hasShiftDown() ? 2 : 0);
            press(IoBusMenu.BUTTON_AMOUNT + slot * IoBusMenu.AMOUNT_STEPS.length + step);
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
        GuiDraw.button(g, leftPos + TAG_X, topPos + BTN_Y, BTN_W, BTN_H, over(mouseX, mouseY, TAG_X) || menu.isTagMode());
        g.drawCenteredString(font, menu.isTagMode() ? "#" : "=", leftPos + TAG_X + BTN_W / 2, topPos + BTN_Y + 3,
                menu.isTagMode() ? GuiDraw.ACCENT : GuiDraw.TEXT);
        if (!export) {
            GuiDraw.button(g, leftPos + LIST_X, topPos + BTN_Y, BTN_W, BTN_H, over(mouseX, mouseY, LIST_X) || menu.isBlacklist());
            g.drawCenteredString(font, menu.isBlacklist() ? "✖" : "✔", leftPos + LIST_X + BTN_W / 2, topPos + BTN_Y + 3,
                    menu.isBlacklist() ? GuiDraw.RED : GuiDraw.GREEN);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        Component label = Component.translatable(amountsApply() ? "gui.datacenter.io.filter" : "gui.datacenter.io.filter_blacklist");
        g.drawString(font, label, IoBusMenu.FILTER_X, IoBusMenu.FILTER_Y - 10, GuiDraw.TEXT_DIM, false);
        Component hint = Component.translatable(export ? "gui.datacenter.io.export_hint" : "gui.datacenter.io.import_hint");
        g.drawWordWrap(font, hint, 8, IoBusMenu.FILTER_Y + 22, 160, 0xFF5E6B78);
        if (!amountsApply()) return;
        // amounts in the corner of the filter slots, above the items
        for (int i = 0; i < IoBusBlockEntity.FILTER; i++) {
            int n = menu.amount(i);
            if (n <= 0) continue;
            Slot s = menu.slots.get(i);
            String text = n >= 1000 ? (n / 1000) + "K" : Integer.toString(n);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.pose().scale(0.5f, 0.5f, 1.0f);
            g.drawString(font, text, (s.x + 16) * 2 - font.width(text), (s.y + 16) * 2 - 8, GuiDraw.ACCENT, true);
            g.pose().popPose();
        }
    }
}
