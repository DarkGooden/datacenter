package com.gitgaming.datacenter.crypto;

import com.gitgaming.datacenter.Config;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The world's DataCoin market, shared by every network: the price in the market currency (emeralds by default),
 * which takes a random step every {@code cryptoPriceInterval} seconds and drifts back towards
 * {@code cryptoBasePrice}, and the coins mined so far, which halve the mining reward every {@code cryptoHalving} coins.
 */
public class CryptoMarket extends SavedData {
    private static final String NAME = "datacenter_crypto";
    private final RandomSource random = RandomSource.create();
    private double price;
    private double previous;
    private long minedMillis;
    private long nextUpdate;

    public static CryptoMarket get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(CryptoMarket::new, CryptoMarket::load, null), NAME);
    }

    private static CryptoMarket load(CompoundTag tag, HolderLookup.Provider registries) {
        CryptoMarket m = new CryptoMarket();
        m.price = tag.getDouble("price");
        m.previous = tag.getDouble("previous");
        m.minedMillis = tag.getLong("mined");
        m.nextUpdate = tag.getLong("nextUpdate");
        return m;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putDouble("price", price);
        tag.putDouble("previous", previous);
        tag.putLong("mined", minedMillis);
        tag.putLong("nextUpdate", nextUpdate);
        return tag;
    }

    /** Market currency per DataCoin. */
    public double price() {
        if (price <= 0) {
            price = previous = Config.CRYPTO_BASE_PRICE.get();
            setDirty();
        }
        return price;
    }

    /** The price before the last step. */
    public double previous() {
        price();
        return previous;
    }

    /** Moves the price when its interval has passed. */
    public void update(long gameTime) {
        price();
        long interval = Config.CRYPTO_PRICE_INTERVAL.get() * 20L;
        if (nextUpdate == 0 || nextUpdate > gameTime + interval) {
            nextUpdate = gameTime + interval;
            setDirty();
            return;
        }
        if (gameTime < nextUpdate) return;
        double base = Config.CRYPTO_BASE_PRICE.get();
        double lp = Math.log(price);
        lp += 0.1 * (Math.log(base) - lp) + Config.CRYPTO_VOLATILITY.get() * random.nextGaussian();
        previous = price;
        price = Mth.clamp(Math.exp(lp), base / 8.0, base * 8.0);
        nextUpdate = gameTime + interval;
        setDirty();
    }

    /** Halvings so far: the mining reward is divided by 2 for each. */
    public int halvings() {
        long every = Config.CRYPTO_HALVING.get();
        return every <= 0 ? 0 : (int) Math.min(30, minedMillis / (every * Wallet.COIN));
    }

    /** DataCoin per second for one hash of mining power. */
    public double rewardPerHash() {
        return Config.CRYPTO_REWARD.get() / (1L << halvings());
    }

    public long minedMillis() {
        return minedMillis;
    }

    public void mined(long millis) {
        minedMillis += millis;
        setDirty();
    }
}
