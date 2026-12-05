package com.gitgaming.datacenter.crypto;

import com.gitgaming.datacenter.Config;
import com.gitgaming.datacenter.block.entity.ControllerBlockEntity;
import com.gitgaming.datacenter.registry.ModComponents;
import com.gitgaming.datacenter.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * What a Crypto Console (or {@code /datacenter crypto}) does with a network's DataCoin balance. Coins as items and
 * the market currency come from and go to the autocrafting LUNs; nothing changes when the other side cannot take it.
 */
public final class CryptoOps {
    public static final int MAX_OFFERS = 9;

    public record Offer(Item item, int price) {}

    private CryptoOps() {}

    private static ItemStack coin() {
        return new ItemStack(ModItems.DATACOIN.get());
    }

    /** Balance -> DataCoin items in the network. */
    public static boolean withdraw(ControllerBlockEntity c, int coins) {
        long n = Math.min(coins, c.cryptoBalance() / Wallet.COIN);
        if (n <= 0) return false;
        long stored = c.craftInsert(coin(), n, false);
        c.addCrypto(-stored * Wallet.COIN);
        return stored > 0;
    }

    /** DataCoin items in the network -> balance (up to {@code max} coins). */
    public static boolean deposit(ControllerBlockEntity c, int max) {
        long got = c.craftExtract(coin(), max, false);
        c.addCrypto(got * Wallet.COIN);
        return got > 0;
    }

    /** Market currency paid for selling {@code coins} DataCoin. */
    public static int sellValue(double price, int coins) {
        return (int) Math.floor(coins * price * (1.0 - Config.CRYPTO_SPREAD.get()) + 1e-9);
    }

    /** Market currency charged for buying {@code coins} DataCoin. */
    public static int buyCost(double price, int coins) {
        return (int) Math.ceil(coins * price * (1.0 + Config.CRYPTO_SPREAD.get()) - 1e-9);
    }

    public static boolean sell(ControllerBlockEntity c, CryptoMarket m, int coins) {
        long millis = coins * Wallet.COIN;
        int pay = sellValue(m.price(), coins);
        if (c.cryptoBalance() < millis || pay <= 0) return false;
        ItemStack cur = new ItemStack(Config.contractCurrency());
        if (c.craftInsert(cur, pay, true) < pay) return false;
        c.craftInsert(cur, pay, false);
        c.addCrypto(-millis);
        return true;
    }

    public static boolean buy(ControllerBlockEntity c, CryptoMarket m, int coins) {
        int cost = buyCost(m.price(), coins);
        ItemStack cur = new ItemStack(Config.contractCurrency());
        if (c.craftExtract(cur, cost, true) < cost) return false;
        c.craftExtract(cur, cost, false);
        c.addCrypto(coins * Wallet.COIN);
        return true;
    }

    /** Network balance -> the wallet (anyone may pay into a wallet). */
    public static boolean toWallet(ControllerBlockEntity c, ItemStack wallet, int coins) {
        long millis = coins * Wallet.COIN;
        if (!(wallet.getItem() instanceof WalletItem) || c.cryptoBalance() < millis) return false;
        Wallet w = WalletItem.wallet(wallet);
        wallet.set(ModComponents.WALLET.get(), w.withBalance(w.balance() + millis));
        c.addCrypto(-millis);
        return true;
    }

    /** Everything in the wallet -> network balance; only its owner (or an operator, or a command) may. */
    public static boolean fromWallet(ControllerBlockEntity c, ItemStack wallet, Player player) {
        if (!(wallet.getItem() instanceof WalletItem)) return false;
        Wallet w = WalletItem.wallet(wallet);
        if (w.balance() <= 0 || (player != null && !w.ownedBy(player))) return false;
        wallet.set(ModComponents.WALLET.get(), w.withBalance(0));
        c.addCrypto(w.balance());
        return true;
    }

    /** Rents cloud cores for the network: cryptoCloudPrice DC for cryptoCloudMinutes more (up to 6 rentals ahead). */
    public static boolean rentCloud(ControllerBlockEntity c) {
        int price = Config.CRYPTO_CLOUD_PRICE.get();
        if (price <= 0 || !c.isOnline()) return false;
        long millis = price * Wallet.COIN, ticks = Config.CRYPTO_CLOUD_MINUTES.get() * 1200L;
        if (c.cryptoBalance() < millis || !c.extendCloud(ticks, ticks * 6)) return false;
        c.addCrypto(-millis);
        return true;
    }

    /** Buys one of offer {@code index} of the shop into the network. */
    public static boolean shop(ControllerBlockEntity c, int index) {
        List<Offer> offers = offers();
        if (index < 0 || index >= offers.size()) return false;
        Offer o = offers.get(index);
        long millis = o.price() * Wallet.COIN;
        ItemStack stack = new ItemStack(o.item());
        if (c.cryptoBalance() < millis || c.craftInsert(stack, 1, true) < 1) return false;
        c.craftInsert(stack, 1, false);
        c.addCrypto(-millis);
        return true;
    }

    /** cryptoShop parsed: "item=price" (bad entries skipped, at most 9). */
    public static List<Offer> offers() {
        List<Offer> list = new ArrayList<>();
        List<? extends String> raw;
        try {
            raw = Config.CRYPTO_SHOP.get();
        } catch (IllegalStateException e) {
            return list;
        }
        for (String s : raw) {
            int i = s.indexOf('=');
            if (i <= 0 || list.size() >= MAX_OFFERS) continue;
            ResourceLocation id = ResourceLocation.tryParse(s.substring(0, i).trim());
            Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
            int price;
            try {
                price = Integer.parseInt(s.substring(i + 1).trim());
            } catch (NumberFormatException e) {
                continue;
            }
            if (item != Items.AIR && price > 0) list.add(new Offer(item, price));
        }
        return list;
    }
}
