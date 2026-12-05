package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.item.DriveItem;
import com.gitgaming.datacenter.menu.PatternMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Processing Pattern editor: 3×3 item inputs, 3 fluid inputs, an arrow, 3 item outputs and 3 fluid outputs. */
public class PatternScreen extends AbstractContainerScreen<PatternMenu> {
    public PatternScreen(PatternMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    private int hoveredGhost() {
        return hoveredSlot != null && hoveredSlot.index < PatternMenu.SIZE ? hoveredSlot.index : -1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int ghost = hoveredGhost();
        if (ghost >= 0 && !hoveredSlot.hasItem()) {
            String key = ghost >= PatternMenu.FLUID_OUT ? "gui.datacenter.pattern.fluid_output_hint"
                    : PatternMenu.isFluidSlot(ghost) ? "gui.datacenter.pattern.fluid_hint"
                    : ghost >= PatternMenu.OUT ? "gui.datacenter.pattern.output_hint" : "gui.datacenter.pattern.input_hint";
            g.renderComponentTooltip(font, List.of(Component.translatable(key)), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        int ghost = hoveredGhost();
        if (ghost >= 0 && PatternMenu.isFluidSlot(ghost)) {
            lines.add(stack.getHoverName());
            lines.add(Component.literal(menu.fluidAmount(PatternMenu.amountIndex(ghost)) + " mB").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("gui.datacenter.pattern.fluid_amount_hint").withStyle(ChatFormatting.GRAY));
            return lines;
        }
        lines.addAll(super.getTooltipFromContainerItem(stack));
        if (ghost >= 0) lines.add(Component.translatable("gui.datacenter.pattern.amount_hint").withStyle(ChatFormatting.GRAY));
        return lines;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        int ghost = hoveredGhost();
        if (ghost >= 0 && scrollY != 0 && hoveredSlot.hasItem()) {
            int op = (scrollY > 0 ? PatternMenu.OP_UP : PatternMenu.OP_DOWN) + (hasShiftDown() ? 2 : 0);
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ghost * 4 + op);
            }
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
        // arrow from the inputs to the outputs
        int ax = leftPos + PatternMenu.ARROW_X, ay = topPos + PatternMenu.TOP + 22;
        g.fill(ax, ay + 3, ax + 12, ay + 6, GuiDraw.TEXT_DIM);
        for (int i = 0; i < 5; i++) g.fill(ax + 12 + i, ay + i - 0, ax + 13 + i, ay + 9 - i, GuiDraw.TEXT_DIM);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        // fluid amounts in the corner of the fluid slots
        for (int i = 0; i < 6; i++) {
            Slot s = menu.slots.get(i < 3 ? PatternMenu.FLUID + i : PatternMenu.FLUID_OUT + i - 3);
            if (!s.hasItem()) continue;
            int mb = menu.fluidAmount(i);
            String text = mb % 1000 == 0 ? (mb / 1000) + "B" : DriveItem.fmt(mb);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.pose().scale(0.5f, 0.5f, 1.0f);
            g.drawString(font, text, (s.x + 16) * 2 - font.width(text), (s.y + 16) * 2 - 8, GuiDraw.ACCENT, true);
            g.pose().popPose();
        }
    }
}
