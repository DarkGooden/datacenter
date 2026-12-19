# Crypto (switched off)

The Crypto Console, DataCoin and the Wallet are switched off with `Features.CRYPTO = false` (mod) and `CRYPTO = False`
(`tools/gen_production.py`). These are their 0.8 data files (recipes, advancement, loot table), kept out of
`src/main/resources` so the game does not load them. Textures, models and translations are still generated.

To switch crypto back on: set both flags to true and run `python tools/generate_assets.py` (it writes the recipes, the
loot table, the pickaxe tag entry, the advancement and the manual page again), then delete this folder.
