# Development

## Requirements

- **JDK 21** (e.g. `C:/Program Files/Android/openjdk/jdk-21.0.8`)
- Python 3 + Pillow + numpy (only to generate assets/images)
- Stack: NeoForge **21.1.268**, ModDevGradle **2.0.149**, Gradle 8.14.3

## Commands

```bash
export JAVA_HOME="C:/Program Files/Android/openjdk/jdk-21.0.8"
./gradlew build                                # jar in build/libs/
./gradlew runClient                            # dev client
./gradlew runClient -PquickPlay=MeuMundo       # opens a world from run/saves/ right away
./gradlew runServer                            # dev server (run/)
```

## Assets

Textures, models, blockstates, recipes, loot tables, tags and translations are **generated**:

```bash
python tools/generate_assets.py   # writes to src/main/resources
python tools/render_icons.py      # wiki images: docs/wiki/images/items + gallery.png
```

The in-game guide (GuideME) is generated too: `generate_assets.py` runs `tools/gen_guide.py`, which writes the pages in English and Portuguese (`assets/datacenter/guides/`), the 3D scenes and the list of items for the G key.

To change a recipe, translation or texture, edit the script and run it again. You can also replace PNGs with hand-made art (Blockbench, Aseprite) — in that case remove the matching function from the script.

## Tests

### Unit tests
`./gradlew build` runs the JUnit tests in `src/test/java` (pure logic, no Minecraft: RAID levels, LUN masks). The `.github/workflows/build.yml` workflow does the same on every push and keeps the jar.

### Server smoke test
**JEI:** the mod compiles against the JEI API (`compileOnly`); the plugin is in `compat/jei`. To test with JEI in the dev client: `./gradlew runClient -Pjei`.

**Jade:** the plugin is in `compat/jade` and compiles against the Jade jar (Modrinth Maven, `compileOnly`). Test with `./gradlew runClient -Pjade`; the showcase already turns it on.

The `tools/datapacks/dctest` datapack builds a network and checks dozens of behaviors (network, RAID, tapes, arrays, autocrafting, machines, multiblocks, lithography, OS install, LUN isolation). Run everything with `JAVA_HOME=<jdk21> tools/dctest.sh`: it creates a new world, waits for `DCTEST_DONE` and lists the `DCTEST_*` lines. See [tools/datapacks/README.md](../../../tools/datapacks/README.md).

### Multiplayer test
`JAVA_HOME=<jdk21> tools/mptest.sh` starts the dev server (port 25600, no operators) with the `dcmp` datapack and connects a client to it as **Rui** (`./gradlew runClient -PquickPlayServer=localhost:25600 -Pusername=Rui -Pshowcase`, folder `run/client-Rui`). The network belongs to the player "Dev". Rui clicks the terminal three times: while not a member (refused), after `/datacenter members ... add Rui` (opens) and after being removed (refused). The script checks in the client log which screen opened on each click and writes `MPTEST PASS` or `MPTEST FAIL`.

### Performance

`JAVA_HOME=<jdk21> tools/perftest.sh` uses the `dcperf` datapack. It measures the time per tick (`/tick sprint 1200`), first with the world empty, then with a network of 128 racks: 1024 servers and 2048 full drives, items moving and an order of 4096 sticks in autocrafting. In v0.8: 0.18 ms/tick without the network and 0.68 ms/tick with it.

To start the dev server in another folder, for example with a modpack's mods, use `./gradlew runServer -PserverDir=<folder>`.

### Test bot (`/dcbot`)

With `[dev] botCommands = true`, `/dcbot` (permission level 2) drives **ClaudeBot**, a survival fake player, to play a modpack without a client. Claude plays it through the `mcplay` MCP of the [Uptime modpacks](https://github.com/DarkGooden/uptime). Every action answers with one line of JSON, and the messages blocks would show the player come in `msgs`.

The bot only does what a player can:
- it breaks blocks with the best tool it carries and picks up the drops; with the wrong tool, nothing drops;
- it only reaches blocks within ~4.5 blocks and in sight (the centre or one of the faces);
- it places blocks against a neighbour;
- it crafts from its own inventory, and 3x3 recipes only next to a crafting table;
- it moves items in and out of blocks and clicks menu slots (`menu` shows in `bag` the slot of each of the bot's items);
- it uses items like a player: a bucket on water, flint and steel on a portal, and with `useitem` it holds the click until done (eating, Create's sandpaper with the item in the off hand);
- it goes through portals (`portal`, standing in one) and is saved in the dimension it is in.

When the inventory is full, what does not fit falls on the ground and the answer warns (`warning`); `pickup` collects what lies at its feet. A tool that breaks shows in `toolBroke`, and one nearly worn out in `toolDurability`.

There are two shortcuts. Moving is a teleport to a spot where it fits, and the distance is counted in `travelled`. Breaking is instant, and the ticks a player would spend are counted in `workTicks`.

Its inventory, position and dimension are kept in `world/dcbot.dat`. The chunks around it stay loaded.

Actions: `spawn [pos]`, `reset`, `status`, `inv`, `pickup`, `portal`, `goto <pos>`, `surface <x> <z>` (the nearest shore, if it lands on water), `scan [radius] [filter]`, `block <pos>`, `break <pos>`, `place <pos> <item> [north|south|east|west|up|down]`, `use <pos> [item]`, `useitem <item> [offhand <item>]`, `menu`, `click <slot> [button] [type]`, `button <id>`, `close`, `craft <item> [n]`, `recipes <item>`, `insert <pos> <item> [n] [side]`, `extract <pos> [item] [n] [side]`, `contents <pos> [side]`, `drop <item> <n>`, `mobs [radius] [filter]`, `attack <filter>`, `useon <filter> [item]` (shears on a sheep), `take <item> [n]` and `store <item>` (on an open terminal), `san <action> <pos> <slot> <value> [text]` (the SAN screen, which only works with packets).

The bot does not make mobs spawn (it is not a real player). In a playtest, a mob a player would meet can be created with `/summon` near the bot, and each one goes in the report.

The ⚙ of each server in a rack is `button 0`–`7` of the rack menu. The buttons of screens that use their own packets (terminal, SAN, crypto console) do not go through menus: the `/datacenter` commands cover those.

### Wiki screenshots (automatic)
```bash
tools/showcase.sh
```
1. Creates the world `run/saves/Datacenter` with the `dcshow` datapack (demo scene).
2. Opens the client with `-PquickPlay=Datacenter -Pshowcase`.
3. `ShowcaseCapture` (only active with `-Ddatacenter.showcase=true`) listens for the `SHOT_*`/`GUI_*`/`HUD_*` markers in chat (`HUD_*`: with the HUD and the Jade overlay visible), hides the HUD, opens GUIs and takes screenshots of the framebuffer.
4. Copies everything to `docs/wiki/images/screenshots/`.

It works without access to the desktop (it does not simulate keyboard/mouse).

## Wiki

The wiki lives in `docs/wiki/` (source of truth, versioned with the code) and is published at [github.com/DarkGooden/datacenter/wiki](https://github.com/DarkGooden/datacenter/wiki). To update it:

```bash
bash tools/publish_wiki.sh
```

The script copies `docs/wiki/` to the wiki repository, turns the English pages into `EN-<Page>` and drops `.md` from the links.

Rule: **every new feature updates the matching wiki page in the same commit.**

## Releasing a version

1. Bump `mod_version` in `gradle.properties`, write the `CHANGELOG.md` section and the news in `README.md`/`Home.md`.
2. `./gradlew build` and `tools/dctest.sh`; generate the catalogs (`python tools/make_catalog.py`).
3. Commit, tag `vX.Y.Z` and a GitHub release with the jar and both PDFs.
4. **CurseForge** ([advanced-datacenter](https://www.curseforge.com/minecraft/mc-mods/advanced-datacenter), project 1888220): a new file with the jar, NeoForge, Minecraft 1.21.1, client and server, and the changelog in English. The page texts and images are in `docs/listing/`.
5. `bash tools/publish_wiki.sh`.
6. Modpacks ([uptime](https://github.com/DarkGooden/uptime)): put the new CurseForge file id in each pack's `pack.json` (`datacenter.file`).

## Conventions

- Server logic lives in the BlockEntities; the client only receives packed state.
- Everything tunable goes in `Config`.
- Visible strings always go through a translation key (`en_us` + `pt_br`/`pt_pt`).

## PDF catalog

`python tools/make_catalog.py [version] [--lang en|pt|all]` generates `docs/Advanced-Datacenter-Catalog.pdf` (English) and `docs/Advanced-Datacenter-Catalogo.pdf` (Portuguese); by default it makes both (needs the Windows Segoe UI fonts). The printed version comes from `mod_version` (or from the argument, for example `0.7` before bumping the version). The PDFs are not in git: attach both to the GitHub release. The catalog has:
- a table of contents with each page number (clickable) and PDF bookmarks;
- a "Getting started" chapter with the steps for the first network;
- 13 chapters, one per part of the mod (network, servers, storage, SAN, logistics, cloud, energy, cooling, machines, multiblocks, chips, components, ores). Each opens with how it works, a key facts box and a screenshot, and is split into subsections;
- for each block and item: icon, name, id, description, where it is used ("Used in", from recipes and tags) and every recipe drawn out (crafting table, furnace and machines, with time, FE and binning chances);
- the multiblock blueprints in the multiblocks chapter;
- a quick reference appendix (drives, RAID, servers, heat, machines, options).

The English chapters and descriptions are in `CHAPTERS` and `D`, in the script itself; the Portuguese texts are in `tools/catalog_pt.py` (chapters line up by order, and item lists come from the English one). Names come from the mod's language files and, for vanilla in Portuguese, from the asset index downloaded by Gradle. A new item that is not in any chapter, or has no Portuguese description, gives a warning.

It uses the mod's textures and the vanilla Minecraft ones, which come from the jar `build/moddev/artifacts/*client-extra*.jar` (run `./gradlew build` first). It needs `reportlab` (`pip install reportlab`). Run the script after `generate_assets.py` and `render_icons.py`.
