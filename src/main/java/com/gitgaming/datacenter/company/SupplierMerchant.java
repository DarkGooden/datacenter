package com.gitgaming.datacenter.company;

import com.gitgaming.datacenter.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * The Hardware Supplier's shop for one player, shown in the vanilla trading screen. Offers come from
 * {@code supplierOffers}; those of a stage the player's company has not reached show as sold out. Stock never runs
 * out.
 */
public final class SupplierMerchant implements Merchant {
    private final ServerPlayer player;
    private final CompanyStage stage;
    private MerchantOffers offers;
    @Nullable
    private Player trading;

    public SupplierMerchant(ServerPlayer player) {
        this.player = player;
        this.stage = CompanyData.get(player.server).stage(player.getUUID());
        this.offers = offers(stage);
    }

    /** supplierOffers parsed for a company at {@code stage} (bad entries skipped). */
    public static MerchantOffers offers(CompanyStage stage) {
        MerchantOffers list = new MerchantOffers();
        Item currency = Config.contractCurrency();
        for (String line : Config.SUPPLIER_OFFERS.get()) {
            String[] f = line.split("\\|");
            if (f.length != 3) continue;
            CompanyStage need = CompanyStage.byId(f[0]);
            int price;
            try {
                price = Math.max(1, Math.min(64, Integer.parseInt(f[1].trim())));
            } catch (NumberFormatException e) {
                continue;
            }
            String item = f[2].trim();
            int count = 1;
            int star = item.indexOf('*');
            if (star > 0) {
                try {
                    count = Math.max(1, Integer.parseInt(item.substring(star + 1).trim()));
                } catch (NumberFormatException e) {
                    continue;
                }
                item = item.substring(0, star).trim();
            }
            ResourceLocation id = ResourceLocation.tryParse(item);
            Item result = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (need == null || result == null || result == Items.AIR) continue;
            boolean open = stage.ordinal() >= need.ordinal();
            list.add(new MerchantOffer(new ItemCost(currency, price), Optional.empty(), new ItemStack(result, Math.min(count, result.getDefaultMaxStackSize())),
                    0, open ? Integer.MAX_VALUE : 0, 0, 0.0f));
        }
        return list;
    }

    public void open() {
        Component title = Component.translatable("gui.datacenter.supplier.title", Component.translatable(stage.key()));
        setTradingPlayer(player);  // MerchantMenu.stillValid checks it
        // as Merchant.openTradingScreen, but with a menu that does not take the merchant for an entity
        java.util.OptionalInt id = player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (containerId, inventory, p) -> new Menu(containerId, inventory, this), title));
        if (id.isPresent() && !offers.isEmpty()) player.sendMerchantOffers(id.getAsInt(), offers, 0, 0, false, false);
        CompanyStage next = stage.next();
        if (next != null) {
            CompanyData.Company c = CompanyData.get(player.server).of(player.getUUID());
            long revenue = c == null ? 0 : c.revenue;
            player.displayClientMessage(Component.translatable("message.datacenter.supplier.next", Component.translatable(next.key()),
                    revenue, next.threshold()).withStyle(ChatFormatting.GRAY), true);
        }
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        trading = player;
    }

    @Nullable
    @Override
    public Player getTradingPlayer() {
        return trading;
    }

    @Override
    public MerchantOffers getOffers() {
        return offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.resetUses();  // the supplier never runs out
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public boolean isClientSide() {
        return false;
    }

    /**
     * The vanilla trading menu, except shift-clicking the result: vanilla plays the trade sound at the merchant
     * cast to an entity, which the supplier is not.
     */
    static final class Menu extends net.minecraft.world.inventory.MerchantMenu {
        Menu(int containerId, net.minecraft.world.entity.player.Inventory inventory, Merchant merchant) {
            super(containerId, inventory, merchant);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            if (index != 2) return super.quickMoveStack(player, index);
            net.minecraft.world.inventory.Slot slot = slots.get(index);
            if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem();
            ItemStack copy = stack.copy();
            if (!moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
            return copy;
        }
    }
}
