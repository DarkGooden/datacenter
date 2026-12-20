# Production (GregTech-style chains)

Since version 0.5, the Datacenter has its own **production chains**. CPUs, GPUs, RAM and drives no longer come out of a crafting table: they are made as in real life, from ores, alloys, silicon and lithography.

![Machine room](../images/screenshots/shot_production.png)

![Production](../images/gallery_production.png)

## Recipe mode: simple or realistic

In the configuration (`recipeMode`, see [Configuration](Configuration.md)):

| Mode | What changes |
|---|---|
| **REALISTIC** (default) | Circuit boards, CPUs, GPUs, RAM, HDD/SSD/NVMe and LTO tapes come **only** from machines. The crafting table recipes for these components are removed. |
| **SIMPLE** | The old crafting table recipes come back. The machines still work and can be used anyway. |

Blocks (racks, controller, terminal, cables, etc.) use the crafting table in both modes. In realistic mode they need circuit boards, which come from the chemical reactor. Changing the mode requires `/reload` or restarting the world.

## Materials

All materials use the common `c:` tags (`c:ingots/tin`, `c:plates/steel`, `c:dusts/coal`…). Tin, silver or steel from other mods work in the recipes, and the other way round.

### Ores (generate in the world)

| Ore | Height | Pickaxe | Use |
|---|---|---|---|
| **Tin** | −24 to 96 (most common at ~36) | stone | bronze, solder, casings |
| **Silver** | −64 to 32 | iron | electrum, solder, photomasks, lenses |
| **Bauxite** | 32 to 128 | stone | aluminium (arc furnace only) |

All have a deepslate variant, drop raw material (with Fortune) and have a storage block.

### Forms

| Form | How it is made | Materials |
|---|---|---|
| **Dust** | Crusher (ore → 2 dusts) | tin, silver, aluminium, copper, iron, gold, bronze, electrum, bauxite, coal, quartz, sulfur, obsidian |
| **Ingot** | Furnace from dust/raw; alloys in the alloy furnace | tin, silver, aluminium, bronze, steel, electrum, solder |
| **Plate** | Metal Press (1 ingot → 1 plate) | tin, silver, aluminium, copper, iron, gold, bronze, steel, electrum |
| **Wire** | Wiremill (1 ingot → 2 wires) | copper, gold, silver, aluminium |

### Alloys (Electric Alloy Furnace)

| Alloy | Recipe |
|---|---|
| **Bronze** ×4 | 3 copper + 1 tin |
| **Electrum** ×2 | 1 gold + 1 silver |
| **SAC solder** ×5 | 3 tin + 1 silver + 1 copper (lead-free solder, like the real one) |
| **Steel** ×1 | 1 iron + 2 coal dust (the arc furnace makes 4 at once) |
| **Fiberglass** ×2 | 2 sand + 1 quartz dust |

**Aluminium** cannot be smelted in a furnace. Bauxite only becomes aluminium in the [electric arc furnace](Multiblocks.md).

## Machines

All machines use **FE** (see [Energy](Energy.md)). They have a screen with the energy gauge, the progress and the state (*idle*, *running*, *no power*, *output full*). They accept items from hoppers and pipes into the inputs, and only let you take from the outputs.

A machine only starts when its inputs make up a recipe with nothing foreign left over. With glass, silver and amethyst inside it waits for the steel plate of the DUV lens, instead of turning the glass and silver into a blank photomask. When several recipes fit, it makes the fullest one.

| Machine | Inputs → outputs | Makes |
|---|---|---|
| **Crusher** | 1 → 3 | ores into 2× dust (with byproducts: tin gives silver, copper gives gold…), ingots into dust, coal, quartz, gunpowder (sulfur), obsidian |
| **Electric Alloy Furnace** | 3 → 1 | alloys, steel, fiberglass |
| **Metal Press** | 1 → 1 | plates |
| **Wiremill** | 1 → 1 | wires |
| **Assembler** | 6 → 1 | copper-clad boards, photomasks, chip packages, RAM, drives, GPUs, heatsinks, fans, PSUs, lenses |
| **Chemical Reactor** | 3 → 2 | sulfuric acid, polysilicon, photoresist, circuit boards (PCB etching), wafer etching, HDD platters |
| **Wafer Saw** | 1 → 2 | silicon boule → 8 wafers; etched wafer → dies |
| **Chip Tester** | 1 → 1 | grades (*binning*) CPUs, GPUs and DRAM by quality |
| **Electric Arc Furnace** | multiblock | metallurgical silicon, aluminium, steel |
| **Crystal Puller** | multiblock | monocrystalline silicon boule |
| **Lithography Cleanroom** | multiblock | exposes wafers through photomasks |

The three multiblocks are in [Multiblocks](Multiblocks.md); the chain from silicon to CPU is in [Chip fabrication](Chip-Fabrication.md).

## Where to start

1. Mine **tin** and copper. Make **Machine Casings** (iron + tin) and a **Combustion Generator**.
2. Connect the generator to the machines with **Copper Power Cables**. Start with the **Crusher** (doubles ores) and the **Alloy Furnace** (bronze and steel).
3. Make the **Metal Press** and the **Wiremill**. Then, with bronze, make the **Assembler** and the **Chemical Reactor**.
4. With steel and graphite electrodes, build the **Arc Furnace** to get aluminium and silicon.
5. Build the **Crystal Puller** and the **Cleanroom**, and start making chips.

Crafting table recipes for the machines: see [Recipes](Recipes.md#machines-and-power).
