---
navigation:
  title: "Chip Fab"
  icon: silicon_wafer
  parent: index.md
  position: 80
item_ids:
  - datacenter:crusher
  - datacenter:alloy_furnace
  - datacenter:metal_press
  - datacenter:wiremill
  - datacenter:assembler
  - datacenter:chemical_reactor
  - datacenter:wafer_saw
  - datacenter:chip_tester
  - datacenter:silicon_wafer
  - datacenter:silicon_boule
  - datacenter:metallurgical_silicon
  - datacenter:photoresist
  - datacenter:cpu_die
  - datacenter:cpu_package
  - datacenter:circuit_board
---

# Chip Fab

Simple recipes make chips at a crafting table. The fab makes better ones, and in realistic packs it is the only way.

**The chain**

1. **Arc Furnace**: quartz dust and coal dust → metallurgical silicon
2. **Chemical Reactor**: silicon → polysilicon; also photoresist, boards and coolant
3. **Crystal Puller**: polysilicon and redstone → a silicon boule
4. **Wafer Saw**: boule → wafers
5. **Lithography**: a wafer, photoresist and a **photomask** → an exposed wafer, then etched into dies
6. **Assembler**: dies → packages
7. **Chip Tester**: packages → CPUs, GPUs and RAM, sorted by quality

The arc furnace, crystal puller and lithography are [multiblocks](multiblocks.md); the rest are single blocks. Dusts,
plates and wires come from the crusher, metal press and wiremill, alloys from the alloy furnace.

**Quality and binning**

Every die carries a **quality**. The tester rolls each chip's grade: better quality, better odds. The lens decides most of
it:

- the **DUV** lens gives about 40 % quality: mostly Basic, some Pro
- the **EUV** lens gives about 85 %: around one in five chips comes out **Extreme**

A closed **clean room** keeps dust off the wafers. Chips that fail turn into controller chips or scrap that goes back in.

**Machines and power**

The factory shares power with the datacenter, which is served first. Give the factory its own surplus, or it will run
slowly whenever your racks are busy.
