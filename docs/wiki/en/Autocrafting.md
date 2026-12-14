# Autocrafting

> **With JEI:** with a Storage Terminal open, the **+** button on a crafting table, furnace, blast furnace or smoker recipe asks the network to **craft** that item: once, or a stack with **Shift**. The planner picks the recipe from the network's stock, as in the ⚒ tab.

The network can craft **any crafting table recipe** (vanilla and from other mods). With a [Machine Interface](Import-and-Export.md) it can also craft **furnace recipes, recipes from this mod's machines and recipes from other mods' machines**, using the stored items. It crafts **the missing intermediates** on its own (logs → planks → sticks → …). You do not need patterns.

![Autocrafting tab](../images/screenshots/gui_craft.png)

## Requesting a craft

1. Open the **Storage Terminal** and click the **⚒** button (next to the search box). The title changes to *Autocrafting* and the grid shows everything you can craft (search works).
2. Click an item:
   - **left** → 1 craft (e.g. 4 planks),
   - **right** → 8 crafts,
   - **Shift** → 64 crafts.
3. The bottom line shows the result: *Crafting 64 × Chest (2 steps)*, or what is missing (*Missing: 3× Oak Log*), or whether you need more RAM.
4. At the top you see *Jobs: 2 · 66%*. The **☰** button opens the **job queue**.

### Job queue

![Job queue: a beacon and a conduit waiting](../images/screenshots/gui_jobs.png)

Each job shows as an item with its amount and a progress bar (orange: waiting for ingredients or a machine; green: running). The tooltip shows the job number, the items and the percentage.

- **Click** a job: cancels only that one.
- **Shift + click**: cancels all of them.
- **☰** again goes back to the recipes. When the queue is empty, the terminal goes back to the recipes on its own.

Items already crafted stay in the network. Ingredients that were not used yet never left it.

### Keeping items in stock

To make the network craft an item on its own whenever it drops below an amount, use a [Stock Keeper](Import-and-Export.md#stock-keeper): up to 9 items, each with its own amount.

Crafted items go into the network. So do leftovers (empty buckets, etc.). If the network is full, they drop on top of the controller.

## Requirements

| Resource | What for |
|---|---|
| **CPU** | No cores, no jobs. Does `cores / 8` crafts per tick (minimum 1). Cores rented to [customers](Customers-and-Billing.md) do not count, and neither do GPUs mining [DataCoin](DataCoin.md). Cores rented in the cloud with DataCoin do count. |
| **GPU** | Each GPU adds +4 (GPU) or +16 (Pro GPU) crafts per tick. |
| **Machines** | For smelting and processing recipes: furnaces or machines placed against a Machine Interface (see below). |
| **RAM** | A job can involve up to `256 items × GB`. A job of 64 chests (~1,200 items) needs ~5 GB. |
| **Energy** | Each craft costs `operationCost` FE. |

Up to **8 jobs** in the queue; they run in order. If an ingredient disappears halfway (someone took it), the job waits until it is available again, and **the next jobs run** in the meantime. A job with no progress at all for 5 minutes (`craftStallTimeout`) is removed from the queue.

Autocrafting only uses **plain** items as ingredients: enchanted, damaged, named or filled items (shulker boxes, drives with data or with an OS, servers with parts) are never used up.

## How it works (planning)

- For each ingredient with several options (e.g. *any planks*), it picks the one you have the most of. If you have none, it picks one that can be crafted.
- Among several recipes for the same item, it prefers the one with all ingredients in stock. If none has them, it prefers one whose missing ingredients can be crafted (sticks from planks, not from bamboo).
- Recursion goes up to 12 levels. Recipes that consume their own result (dyeing, repairing) are ignored.

## Machines in autocrafting

Everything you place against a [Machine Interface](Import-and-Export.md) now counts for the planner.

| Machine | What it does |
|---|---|
| **Furnace, blast furnace, smoker** | Smelting. The planner prefers the blast furnace for ores and the smoker for food, because they are faster. |
| **This mod's machines** | Crusher, alloy furnace, press, wiremill, assembler, chemical reactor, etc., with their **deterministic** recipes: the main output is certain, with no chance and no binning. Multiblocks work when they are formed. Lithography needs the photomask in the tool slot, which you must put in yourself. |
| **Other mods' machines** | Those listed in `craftMachines` (`[compute]`), in the format `block=recipe type`, for example `create:millstone=create:milling`. |

- **Sending:** the network sends **one run at a time** to each free machine and spreads the work across all of them. A machine from this mod only gets material if its inputs hold nothing else and it has at most 4 runs queued.
- **Collecting:** every 0.5 s the network collects the result. From this mod's machines it also collects the **byproducts**, so the machine never clogs.
- **Other mods:** the network uses the machine's item *capability*. It puts the ingredients in through the side that touches the interface and takes the result out from there.
  - Machines that need fluids: use a [Processing Pattern](#processing-patterns). Their own power and tools are your responsibility.
  - Recipes from other mods that only know their result after seeing the input are ignored.

Example, copper dust from ingots: the planner sees the crusher recipe, sends `1 copper ingot` per run and collects the dust.

## Processing patterns

For machines the planner does not know, or recipes with **fluids**, define the recipe yourself in a **Processing Pattern**:

1. **Make a pattern:** 2 paper, redstone and lapis lazuli.
2. **Open it:** use the pattern in your hand (right-click).
   - Up to **9 input items**, on the left: click a slot with the item. Left-click copies the whole stack and right-click only one.
   - Up to **3 input fluids**, in the middle: click with a full bucket or tank.
   - Up to **3 output items**, on the right. The **first output** is the one autocrafting plans for; the others are byproducts and are collected too.
   - Up to **3 output fluids**, in the right column: click with a full bucket or tank. A pattern with only output fluids is used to make that fluid.
   - **Amounts:** the mouse wheel changes ±1 for items and ±100 mB for fluids. With Shift, ±16 and ±1000 mB.
   - **Clearing:** an empty hand clears a slot; sneak + use clears the whole pattern.
3. Put the pattern in a **Pattern Provider** placed against the machine. The provider faces the block you place it on and holds up to 9 patterns. It must be connected to the network: touch a cable or another network block. On a vanilla furnace any face works: it puts the ingredients in the input slot, not the fuel slot.
4. The item of the first output shows up in the terminal's ⚒ tab. The Stock Keeper and JEI can also request it.

Patterns have **priority** over normal recipes for the same item.

![Pattern editor for a crucible: 4 cobblestone and 1 coal give 1000 mB of lava](../images/screenshots/gui_pattern.png)

**How it runs:**
- **Sending:** every 0.5 s the network puts **one run** into the machine: items through the item capability and fluids through the fluid capability. It only sends if the machine accepts everything.
- **Collecting:** the network takes the pattern's outputs out of the machine and leaves the rest there. The job moves forward when the first output comes back.
- **Several providers:** the same pattern in several providers (and machines) splits the work across all of them.
- **Input fluids:** come out of the network ([fluids in the network](Getting-Started.md#fluids)).
- **Output fluids:** the network takes them out of the machine's tank and stores them.
- **Missing fluids:** if a pattern in the network makes that fluid, the planner runs it first, as it does with intermediate items. For example, to make obsidian with 1000 mB of lava, it first runs the pattern that makes lava. If no pattern makes it, the request says how much is missing, for example *Missing: 1000 mB Water*.

![Pattern Provider with two patterns](../images/screenshots/gui_provider.png)

## Admin command

```
/datacenter craft <controller x y z> <item> [amount]
```

Requests a craft directly from the controller (permission level 2). Useful on servers and in automated tests.

```
/datacenter cancel <controller x y z> [job]
```

Cancels job number *job* (1 = the first in the queue) or, without a number, all of them.
