package com.gitgaming.datacenter.client.screen;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.crypto.CryptoMenu;
import com.gitgaming.datacenter.crypto.CryptoOps;
import com.gitgaming.datacenter.crypto.Wallet;
import com.gitgaming.datacenter.crypto.WalletItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Crypto Console: mining share, balance and price, coin/market/wallet buttons and the shop row. */
public class CryptoScreen extends AbstractContainerScreen<CryptoMenu> {
    private record Btn(int id, int x, int y, int w, String key) {}

    private static final int H = 12;
    private static final List<Btn> BUTTONS = List.of(
            new Btn(CryptoMenu.B_SHARE_DOWN, 140, 15, 13, "-"),
            new Btn(CryptoMenu.B_SHARE_UP, 155, 15, 13, "+"),
            new Btn(CryptoMenu.B_TAKE_1, 8, 66, 52, "gui.datacenter.crypto.take_1"),
            new Btn(CryptoMenu.B_TAKE_10, 62, 66, 52, "gui.datacenter.crypto.take_10"),
            new Btn(CryptoMenu.B_DEPOSIT, 116, 66, 52, "gui.datacenter.crypto.deposit"),
            new Btn(CryptoMenu.B_SELL_1, 8, 80, 39, "gui.datacenter.crypto.sell_1"),
            new Btn(CryptoMenu.B_SELL_10, 49, 80, 39, "gui.datacenter.crypto.sell_10"),
            new Btn(CryptoMenu.B_BUY_1, 90, 80, 38, "gui.datacenter.crypto.buy_1"),
            new Btn(CryptoMenu.B_BUY_10, 130, 80, 38, "gui.datacenter.crypto.buy_10"),
            new Btn(CryptoMenu.B_TO_WALLET, 28, 100, 46, "gui.datacenter.crypto.to_wallet"),
            new Btn(CryptoMenu.B_FROM_WALLET, 76, 100, 46, "gui.datacenter.crypto.from_wallet"),
            new Btn(CryptoMenu.B_CLOUD, 128, 40, 40, "gui.datacenter.crypto.cloud"));

    public CryptoScreen(CryptoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 250;
        inventoryLabelY = CryptoMenu.INV_Y - 11;
    }

    private Btn buttonAt(double mx, double my) {
        for (Btn b : BUTTONS) {
            if (mx >= leftPos + b.x && mx < leftPos + b.x + b.w && my >= topPos + b.y && my < topPos + b.y + H) return b;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Btn b = buttonAt(mx, my);
        if (button == 0 && b != null) {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, b.id);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private Component currency() {
        return Config.contractCurrency().getDescription();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        Btn b = buttonAt(mouseX, mouseY);
        if (b != null) {
            double p = menu.price();
            Component tip = switch (b.id) {
                case CryptoMenu.B_SHARE_DOWN, CryptoMenu.B_SHARE_UP -> Component.translatable("gui.datacenter.crypto.share_hint",
                        String.format(Locale.ROOT, "%.1f", Config.CRYPTO_MINING_HEAT.get()));
                case CryptoMenu.B_TAKE_1 -> Component.translatable("gui.datacenter.crypto.take_hint", 1);
                case CryptoMenu.B_TAKE_10 -> Component.translatable("gui.datacenter.crypto.take_hint", 10);
                case CryptoMenu.B_DEPOSIT -> Component.translatable("gui.datacenter.crypto.deposit_hint");
                case CryptoMenu.B_SELL_1 -> Component.translatable("gui.datacenter.crypto.sell_hint", 1, CryptoOps.sellValue(p, 1), currency());
                case CryptoMenu.B_SELL_10 -> Component.translatable("gui.datacenter.crypto.sell_hint", 10, CryptoOps.sellValue(p, 10), currency());
                case CryptoMenu.B_BUY_1 -> Component.translatable("gui.datacenter.crypto.buy_hint", 1, CryptoOps.buyCost(p, 1), currency());
                case CryptoMenu.B_BUY_10 -> Component.translatable("gui.datacenter.crypto.buy_hint", 10, CryptoOps.buyCost(p, 10), currency());
                case CryptoMenu.B_TO_WALLET -> Component.translatable("gui.datacenter.crypto.to_wallet_hint");
                case CryptoMenu.B_CLOUD -> menu.cloudSeconds() > 0
                        ? Component.translatable("gui.datacenter.crypto.cloud_hint_on", Config.CRYPTO_CLOUD_PRICE.get(), Config.CRYPTO_CLOUD_CORES.get(),
                        Config.CRYPTO_CLOUD_MINUTES.get(), menu.cloudSeconds() / 60, String.format(Locale.ROOT, "%02d", menu.cloudSeconds() % 60))
                        : Component.translatable("gui.datacenter.crypto.cloud_hint", Config.CRYPTO_CLOUD_PRICE.get(), Config.CRYPTO_CLOUD_CORES.get(),
                        Config.CRYPTO_CLOUD_MINUTES.get());
                default -> Component.translatable("gui.datacenter.crypto.from_wallet_hint");
            };
            g.renderTooltip(font, font.split(tip, 180), mouseX, mouseY);
        } else if (hoveredSlot != null && hoveredSlot.index == CryptoMenu.WALLET && !hoveredSlot.hasItem()) {
            g.renderTooltip(font, Component.translatable("gui.datacenter.crypto.wallet_hint"), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = new ArrayList<>(super.getTooltipFromContainerItem(stack));
        if (hoveredSlot != null && CryptoMenu.isOffer(hoveredSlot.index)) {
            int price = menu.offerPrice(hoveredSlot.index - CryptoMenu.OFFER);
            lines.add(Component.translatable("gui.datacenter.crypto.offer_price", price).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable(menu.balance() >= price * Wallet.COIN ? "gui.datacenter.crypto.offer_buy"
                    : "gui.datacenter.crypto.offer_poor").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiDraw.panel(g, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots) {
            if (CryptoMenu.isOffer(slot.index) && !slot.hasItem()) continue;
            GuiDraw.slot(g, leftPos + slot.x, topPos + slot.y);
        }
        Btn hover = buttonAt(mouseX, mouseY);
        for (Btn b : BUTTONS) {
            int x = leftPos + b.x, y = topPos + b.y;
            GuiDraw.button(g, x, y, b.w, H, hover == b);
            String text = b.key.length() == 1 ? b.key : Component.translatable(b.key).getString();
            if (b.id == CryptoMenu.B_CLOUD && menu.cloudSeconds() > 0) {
                text = String.format(Locale.ROOT, "%d:%02d", menu.cloudSeconds() / 60, menu.cloudSeconds() % 60);
            }
            float scale = Math.min(1.0f, (b.w - 4) / (float) Math.max(1, font.width(text)));
            g.pose().pushPose();
            g.pose().translate(x + b.w / 2.0f, y + H / 2.0f - 4 * scale + 0.5f, 0);
            g.pose().scale(scale, scale, 1);
            int color = !menu.online() ? GuiDraw.TEXT_DIM : b.id == CryptoMenu.B_CLOUD && menu.cloudSeconds() > 0 ? GuiDraw.GREEN : GuiDraw.TEXT;
            g.drawString(font, text, -font.width(text) / 2, 0, color, false);
            g.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, GuiDraw.TEXT, false);
        if (!menu.online()) {
            g.drawString(font, Component.translatable("gui.datacenter.crypto.offline"), 8, 18, GuiDraw.RED, false);
        } else {
            g.drawString(font, Component.translatable("gui.datacenter.crypto.share", menu.share() * 25), 8, 18, GuiDraw.TEXT, false);
            String rate = String.format(Locale.ROOT, "%.2f H/s · +%s DC/min", menu.hashrate(), Wallet.fmt(menu.rewardPerMinute()));
            if (menu.halvings() > 0) rate += " · ½^" + menu.halvings();
            g.drawString(font, rate, 8, 29, menu.share() > 0 ? GuiDraw.ACCENT : GuiDraw.TEXT_DIM, false);
        }
        g.drawString(font, Component.translatable("gui.datacenter.crypto.balance", Wallet.fmt(menu.balance())), 8, 42, GuiDraw.YELLOW, false);
        double p = menu.price(), prev = menu.previousPrice();
        double change = prev > 0 ? (p / prev - 1) * 100 : 0;
        Component price = Component.translatable("gui.datacenter.crypto.price", String.format(Locale.ROOT, "%.3f", p), currency());
        g.drawString(font, price, 8, 53, GuiDraw.TEXT, false);
        String arrow = String.format(Locale.ROOT, "%s%.1f%%", change >= 0 ? "▲" : "▼", Math.abs(change));
        g.drawString(font, arrow, 168 - font.width(arrow), 53, change >= 0 ? GuiDraw.GREEN : GuiDraw.RED, false);
        ItemStack w = menu.slots.get(CryptoMenu.WALLET).getItem();
        if (w.getItem() instanceof WalletItem) {
            String wb = Wallet.fmt(WalletItem.wallet(w).balance());
            g.drawString(font, wb, 168 - font.width(wb), 102, GuiDraw.YELLOW, false);
        }
        g.drawString(font, Component.translatable("gui.datacenter.crypto.shop"), 8, CryptoMenu.OFFER_Y - 10, GuiDraw.TEXT_DIM, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, GuiDraw.TEXT_DIM, false);
        // prices on the offers
        for (int i = 0; i < CryptoOps.MAX_OFFERS; i++) {
            Slot s = menu.slots.get(CryptoMenu.OFFER + i);
            if (!s.hasItem()) continue;
            String text = String.valueOf(menu.offerPrice(i));
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.pose().scale(0.5f, 0.5f, 1.0f);
            g.drawString(font, text, (s.x + 16) * 2 - font.width(text), (s.y + 16) * 2 - 8, GuiDraw.YELLOW, true);
            g.pose().popPose();
        }
    }
}
