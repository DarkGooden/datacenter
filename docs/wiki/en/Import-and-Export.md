# Import, export and machines

![Machine room: modules on chests, machine interface with furnaces](../images/screenshots/shot_machines.png)

## Import Module / Export Module

Small network modules (a box with SFP ports and a fiber plugged in) that **mount on the face of an inventory**: chest, barrel, hopper, another mod's machine — anything with an inventory. Place them by clicking the face of the inventory. They connect to the network by cable or by touching other network blocks.

| Module | What it does |
|---|---|
| **Import** (green arrow) | Pulls items from the inventory into the network. Empty filter = pulls everything; with a filter, only the filtered items (or everything except them, in blacklist mode). |
| **Export** (orange arrow) | Sends the filtered items from the network into the inventory (until it is full, or up to each slot's amount). |

- Click the module to open the **filter** (9 "ghost" slots): click with an item in your hand to copy it into the slot, with an empty hand to clear it; Shift+click in your inventory adds it.

### Filter options

![Export Module: iron up to 64 and clay up to 128](../images/screenshots/gui_io_export.png)

| Option | Where | What it does |
|---|---|---|
| **Whitelist / blacklist** (✔ / ✖) | Button in the title, import only | ✔ imports only the filtered items; ✖ imports **everything except** them (the filter title changes to *Never import*). |
| **Exact item / by tag** (= / #) | Button in the title | By tag, a filter item also matches every item that shares a tag with it: oak planks match all planks (`#minecraft:planks`), an iron ingot matches the other ingots (`#c:ingots`). On export it sends every stored item that matches. |
| **Redstone** (R / ¬R) | Button in the title | Gray: ignores redstone. Red **R**: only works **with** a signal on the module's block. **¬R**: only works **without** a signal. |
| **Amount** | Mouse wheel over a slot (±1, Shift ±64, Ctrl ±1000; up to 1,000,000) | Export: **keeps N** in the inventory (only sends what is missing). Import in whitelist mode: **leaves N** in the inventory. 0 = no limit. The number shows in the corner of the slot. |

![Import Module in tag blacklist mode: never imports logs](../images/screenshots/gui_io_import.png)

### Fluids

The modules also move **fluids** when the block in front has a tank (cauldron, tanks and other mods' machines):

- **Import**: an empty filter pulls all fluids. To choose, put a **full bucket** (or another container with fluid) in the filter: a water bucket imports only water; in blacklist mode, everything except water. The slot's amount leaves that much (in mB) in the tank.
- **Export**: a lava bucket in the filter sends lava from the network into the tank; the slot's amount keeps that much (in mB) inside.
- Up to `ioFluidPerOperation` mB per operation (1000).

Example: an export module on a furnace with coal set to 16 always keeps 16 coal inside. An import module on an ore chest with a tag blacklist of a log takes everything except wood.

- Each module does one operation every `ioInterval` ticks (10), moving up to `ioItemsPerOperation` items (64).
- Transfers count against the network's **CPU budget**, like everything else.

## Access Port

A *patch panel* that shows the network to **pipes, hoppers and other mods' machines** as one big inventory, on **every side**:

- **Insert:** a hopper, pipe or machine that pushes items into the port stores them in the network.
- **Extract:** a hopper underneath, or an extraction pipe, takes out any stored item. Each item type shows as one slot.
- **Fluids**: fluid pipes also fill and drain the port; each stored fluid shows as one tank.
- Unlike the modules, the port **does nothing on its own**: other blocks pull and push. It is for connecting the network to logistics systems (Create, Mekanism, Pipez...).
- It is a **SAN host**: it only sees the LUNs mapped to it in the [SAN Console](SAN.md) (host *Access Port*). With no LUNs mapped, it stores and extracts nothing.
- Transfers count against the **CPU budget** and use energy like a terminal's.
- Click the port to see whether it is online and how many LUNs it has mapped.

## Level Emitter

A panel with a level bar and a lamp that gives a **redstone signal (strength 15)** based on how many items of one type the network holds.

![Level Emitter: signal with 16k or more clay balls](../images/screenshots/gui_emitter.png)

- Click it to choose the **watched item** (1 ghost slot) and the **amount** (mouse wheel over the slot: ±1, Shift ±64, Ctrl ±1000).
- **≥ / <** (button in the title): signal when the network has **at least** the amount, or **less** than it.
- **= / #**: by tag, every item that shares a tag with the watched item counts (all planks, all ingots...).
- The screen shows the rule and the current count (*Now: 1.2k*). The count updates every half second.
- With the network offline, it gives no signal.
- It is a **SAN host** (host *Level Emitter*): it only counts items in the LUNs mapped to it.

Example: an emitter set to "< 64 coal" turns on a charcoal factory when stock runs low; an emitter set to "≥ 10,000 stone" turns off the quarry through an import module in **¬R** mode.

## Stock Keeper

Keeps up to **9 items in stock** with [autocrafting](Autocrafting.md): whenever the network holds less than the amount set for an item, it queues a job to craft what is missing.

![Stock Keeper: chests, torches, iron blocks and bookshelves, only with a redstone signal](../images/screenshots/gui_stock.png)

- Click it, put the items in the ghost slots and set each amount with the mouse wheel. A slot with amount 0 is ignored.
- Checks every 5 seconds. Counts what is already queued: it does not request again what a job is already going to craft. Requests at most 1024 items at a time.
- Uses the LUNs and stock of the autocrafting engine, and needs CPU cores or a GPU in the network, like any craft. If there are not enough ingredients for all of it, it requests what they allow (halving the request until it fits) and tries for the rest later.
- **Redstone** (R / ¬R): pauses the keeper with or without a signal. For example, connect it to a Level Emitter so it only crafts while there is spare energy.

## Machine Interface

An industrial *gateway* (a white box with DIN rail modules). Connect it to the network and place **furnaces, blast furnaces or smokers** against it (any side). From then on, [Autocrafting](Autocrafting.md) knows the **recipes of those machines** (smelting, blast furnace, smoker). When there is a blast furnace (ores) or a smoker (food), it prefers them because they are faster:

- sends material to the furnaces (up to 16 at a time per furnace, split across all of them);
- adds **fuel** from the network when a furnace has none (coal/charcoal first, otherwise any fuel);
- collects the results back into the network.

More furnaces = faster smelting. Without a Machine Interface, items that can only be obtained by smelting show as *Missing*.

The interface also drives **this mod's machines** (crusher, alloy furnace, assembler...) and **other mods' machines** listed in `craftMachines`. See [Autocrafting → Machines in autocrafting](Autocrafting.md#machines-in-autocrafting).
