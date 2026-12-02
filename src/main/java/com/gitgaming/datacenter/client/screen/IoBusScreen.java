package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.FilterSettings;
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

/**
 * Filter screen of the import/export modules, the Level Emitter and the Stock Keeper. Switches sit in the title row
 * (only those the device uses); the amount of a slot changes with the mouse wheel over it.
 */
public class IoBusScreen extends AbstractContainerScreen<IoBusMenu> {
    private static final int BTN_Y = 4, BTN_W = 14, BTN_H = 13;
    private final int kind;
    /** Buttons in the title row, right to left: their FilterSettings button ids. */
    private final List<Integer> buttons = new ArrayList<>();

    public IoBusScreen(IoBusMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
        kind = menu.kind();
        if (FilterSettings.hasTags(kind)) buttons.add(FilterSettings.BUTTON_TAGS);
        if (FilterSettings.hasBlacklist(kind)) buttons.add(FilterSettings.BUTTON_BLACKLIST);
        if (FilterSettings.hasBelow(kind)) buttons.add(FilterSettings.BUTTON_BELOW);
        if (FilterSettings.hasRedstone(kind)) buttons.add(FilterSettings.BUTTON_REDSTONE);
    }

    private int buttonX(int i) {
        return imageWidth - 8 - BTN_W - i * (BTN_W + 2);
    }

    /** The button under the mouse, -1 if none. */
    private int buttonAt(double mx, double my) {
        for (int i = 0; i < buttons.size(); i++) {
            double rx = mx - (leftPos + buttonX(i)), ry = my - (topPos + BTN_Y);
            if (rx >= 0 && rx < BTN_W && ry >= 0 && ry < BTN_H) return buttons.get(i);
        }
        return -1;
    }

    /** Import with a blacklist: amounts do not apply. */
    private boolean amountsApply() {
        return !(kind == FilterSettings.IMPORT && menu.isBlacklist());
    }

    private List<Component> buttonTooltip(int id) {
        String key = switch (id) {
            case FilterSettings.BUTTON_TAGS -> menu.isTagMode() ? "gui.datacenter.io.mode_tag" : "gui.datacenter.io.mode_item";
            case FilterSettings.BUTTON_BLACKLIST -> menu.isBlacklist() ? "gui.datacenter.io.blacklist" : "gui.datacenter.io.whitelist";
            case FilterSettings.BUTTON_BELOW -> menu.isBelow() ? "gui.datacenter.emitter.below" : "gui.datacenter.emitter.at_least";
            default -> "gui.datacenter.redstone." + menu.redstone();
        };
        String hint = switch (id) {
            case FilterSettings.BUTTON_TAGS -> "gui.datacenter.io.mode_hint";
            case FilterSettings.BUTTON_REDSTONE -> "gui.datacenter.redstone.hint";
            default -> "gui.datacenter.io.list_hint";
        };
        return List.of(Component.translatable(key), Component.translatable(hint).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int button = buttonAt(mouseX, mouseY);
        if (button >= 0) {
            g.renderComponentTooltip(font, buttonTooltip(button), mouseX, mouseY);
        } else if (hoveredFilter() >= 0 && !hoveredSlot.hasItem()) {
            List<Component> lines = amountLines(hoveredFilter());
            if (!lines.isEmpty()) g.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    /** Filter slot under the mouse, -1 if none. */
    private int hoveredFilter() {
        return hoveredSlot != null && hoveredSlot.index < menu.filterSlots() ? hoveredSlot.index : -1;
    }

    private List<Component> amountLines(int slot) {
        List<Component> lines = new ArrayList<>();
        if (!amountsApply()) return lines;
        int n = menu.amount(slot);
        String set = switch (kind) {
            case FilterSettings.EXPORT -> "gui.datacenter.io.amount_export";
            case FilterSettings.EMITTER -> menu.isBelow() ? "gui.datacenter.emitter.amount_below" : "gui.datacenter.emitter.amount_at_least";
            case FilterSettings.STOCK -> "gui.datacenter.stock.amount";
            default -> "gui.datacenter.io.amount_import";
        };
        String off = switch (kind) {
            case FilterSettings.EXPORT -> "gui.datacenter.io.amount_off_export";
            case FilterSettings.STOCK -> "gui.datacenter.stock.amount_off";
            default -> "gui.datacenter.io.amount_off_import";
        };
        lines.add(n == 0 && kind != FilterSettings.EMITTER ? Component.translatable(off)
                : Component.translatable(set, n).withStyle(ChatFormatting.AQUA));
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

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int id = buttonAt(mx, my);
        if (button == 0 && id >= 0) {
            press(id);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void press(int id) {
        if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        int slot = hoveredFilter();
        if (slot >= 0 && scrollY != 0 && amountsApply()) {
            int step = (scrollY > 0 ? 0 : 1) + (hasControlDown() ? 4 : hasShiftDown() ? 2 : 0);
            press(FilterSettings.BUTTON_AMOUNT + slot * FilterSettings.AMOUNT_STEPS.length + step);
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
        int hover = buttonAt(mouseX, mouseY);
        for (int i = 0; i < buttons.size(); i++) {
            int id = buttons.get(i), bx = leftPos + buttonX(i), by = topPos + BTN_Y;
            boolean on = switch (id) {
                case FilterSettings.BUTTON_TAGS -> menu.isTagMode();
                case FilterSettings.BUTTON_BLACKLIST -> menu.isBlacklist();
                case FilterSettings.BUTTON_BELOW -> menu.isBelow();
                default -> menu.redstone() != FilterSettings.REDSTONE_IGNORE;
            };
            GuiDraw.button(g, bx, by, BTN_W, BTN_H, on || hover == id);
            String label;
            int color;
            switch (id) {
                case FilterSettings.BUTTON_TAGS -> {
                    label = on ? "#" : "=";
                    color = on ? GuiDraw.ACCENT : GuiDraw.TEXT;
                }
                case FilterSettings.BUTTON_BLACKLIST -> {
                    label = on ? "✖" : "✔";
                    color = on ? GuiDraw.RED : GuiDraw.GREEN;
                }
                case FilterSettings.BUTTON_BELOW -> {
                    label = on ? "<" : "≥";
                    color = GuiDraw.ACCENT;
                }
                default -> {
                    int r = menu.redstone();
                    label = r == FilterSettings.REDSTONE_LOW ? "¬R" : "R";
                    color = r == FilterSettings.REDSTONE_IGNORE ? GuiDraw.TEXT_DIM : GuiDraw.RED;
                }
            }
            g.drawCenteredString(font, label, bx + BTN_W / 2, by + 3, color);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        String labelKey = switch (kind) {
            case FilterSettings.EMITTER -> "gui.datacenter.emitter.item";
            case FilterSettings.STOCK -> "gui.datacenter.stock.items";
            default -> amountsApply() ? "gui.datacenter.io.filter" : "gui.datacenter.io.filter_blacklist";
        };
        g.drawString(font, Component.translatable(labelKey), IoBusMenu.FILTER_X, IoBusMenu.FILTER_Y - 10, GuiDraw.TEXT_DIM, false);
        String hintKey = switch (kind) {
            case FilterSettings.EXPORT -> "gui.datacenter.io.export_hint";
            case FilterSettings.EMITTER -> "gui.datacenter.emitter.hint";
            case FilterSettings.STOCK -> "gui.datacenter.stock.hint";
            default -> "gui.datacenter.io.import_hint";
        };
        if (kind == FilterSettings.EMITTER) {
            // the rule and the live count next to the single slot
            Component rule = Component.translatable(menu.isBelow() ? "gui.datacenter.emitter.rule_below"
                    : "gui.datacenter.emitter.rule_at_least", DriveItem.fmt(menu.amount(0)));
            g.drawString(font, rule, IoBusMenu.FILTER_X + 24, IoBusMenu.FILTER_Y, GuiDraw.TEXT, false);
            g.drawString(font, Component.translatable("gui.datacenter.emitter.now", DriveItem.fmt(menu.live())),
                    IoBusMenu.FILTER_X + 24, IoBusMenu.FILTER_Y + 9, GuiDraw.TEXT_DIM, false);
        }
        g.drawWordWrap(font, Component.translatable(hintKey), 8, IoBusMenu.FILTER_Y + 22, 160, 0xFF5E6B78);
        if (!amountsApply() || kind == FilterSettings.EMITTER) return;
        // amounts in the corner of the filter slots, above the items
        for (int i = 0; i < menu.filterSlots(); i++) {
            int n = menu.amount(i);
            if (n <= 0) continue;
            Slot s = menu.slots.get(i);
            String text = DriveItem.fmt(n);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.pose().scale(0.5f, 0.5f, 1.0f);
            g.drawString(font, text, (s.x + 16) * 2 - font.width(text), (s.y + 16) * 2 - 8, GuiDraw.ACCENT, true);
            g.pose().popPose();
        }
    }
}
