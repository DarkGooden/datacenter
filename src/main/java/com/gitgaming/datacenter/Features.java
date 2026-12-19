package com.gitgaming.datacenter;

/** Features that are in the code but switched off for now. */
public final class Features {
    /**
     * The Crypto Console, DataCoin and the Wallet (package crypto). Off until it comes back in a later version: the
     * block and items are not registered, the crypto command is gone, and their recipes, advancement and loot table
     * wait in src/main/disabled/crypto (copy them back into src/main/resources to switch it on again).
     */
    public static final boolean CRYPTO = false;

    private Features() {}
}
