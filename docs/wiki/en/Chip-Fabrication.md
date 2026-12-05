# Chip fabrication

In **REALISTIC** mode (the default), every chip in the mod comes from a semiconductor fab that you build. The steps are those of a real fab, simplified.

```
quartz ─ Crusher ─▶ quartz dust ┐
coal ─ Crusher ─▶ coal dust     ├─ Arc Furnace ─▶ metallurgical silicon
                                ┘
metallurgical silicon + sulfuric acid ─ Chemical Reactor ─▶ polysilicon
8 polysilicon + redstone ─ Crystal Puller ─▶ monocrystalline boule
boule ─ Wafer Saw ─▶ 8 wafers
wafer + photoresist + [photomask] ─ Cleanroom ─▶ exposed wafer
exposed wafer + sulfuric acid ─ Chemical Reactor ─▶ etched wafer
etched wafer ─ Wafer Saw ─▶ dies
die + board + gold wire + solder + copper plate ─ Assembler ─▶ package
package ─ Chip Tester ─▶ basic / Pro / Extreme CPU, controller or scrap
```

## Chemicals

| Product | Chemical Reactor |
|---|---|
| **Sulfuric Acid** | sulfur dust + glass bottle (sulfur comes from coal or gunpowder, in the crusher) |
| **Polysilicon** ×2 | 2 metallurgical silicon + sulfuric acid (purification, returns the bottle) |
| **Photoresist** ×2 | slimeball + coal dust + glass bottle |
| **Circuit Board** ×2 | copper-clad board + sulfuric acid (PCB etching) |

The **Copper-Clad Board** is made in the Assembler (FR-4 fiberglass + copper plate). The fiberglass comes from the Alloy Furnace.

## Photomasks

Each chip family has its own mask. It is made in the Assembler from a **Blank Photomask** (glass + silver plate):

| Mask | Pattern | Wire |
|---|---|---|
| **CPU** | 4 redstone | 2 gold wire |
| **GPU** | 4 glowstone dust | 2 gold wire |
| **DRAM** | 4 lapis lazuli | 2 copper wire |
| **NAND Flash** | 4 amethyst shards | 2 copper wire |

The mask goes into the cleanroom's **Mask** slot. It is not used up at once: it loses 1 durability per exposure and lasts **64 wafers**.

## Dies per wafer

| Etched wafer | Dies (Wafer Saw) |
|---|---|
| CPU | 4 |
| GPU | 2 (large chips yield less per wafer) |
| DRAM | 8 |
| NAND | 8 |

## Binning

A wafer never comes out perfect. The **Chip Tester** measures each package and puts it in a *bin*. The chance of each result depends on the **quality** the cleanroom etched into the wafer (DUV 40 %, EUV 85 %):

| CPU | DUV (40 %) | EUV (85 %) |
|---|---|---|
| Silicon Scrap | 21 % | 10 % |
| 2× Embedded Controller | 14 % | 9 % |
| 8-Core CPU | 33 % | 25 % |
| 16-Core CPU | 23 % | 38 % |
| 64-Core CPU | 9 % | 19 % |

| GPU | DUV | EUV |
|---|---|---|
| Scrap | 20 % | 9 % |
| GPU Core | 47 % | 38 % |
| GPU Core (Pro bin) | 33 % | 53 % |

| DRAM | DUV | EUV |
|---|---|---|
| Scrap | 14 % | 8 % |
| DRAM Chip | 56 % | 46 % |
| DRAM Chip (ECC grade) | 30 % | 47 % |

CPUs that do not make the CPU grade become **Embedded Controllers**, which drives and tapes use. Silicon scrap goes back to the crusher: 4 scrap give 1 metallurgical silicon.

## Final components (Assembler)

| Component | Ingredients |
|---|---|
| 16 GB RAM | 8 DRAM chips + board + gold wire |
| 16 GB ECC RAM | 9 ECC DRAM chips + board + gold wire (the 9th chip stores parity) |
| 64 GB RAM | 32 DRAM chips + board + 2 gold wire + solder |
| 64 GB ECC RAM | 36 ECC DRAM chips + board + 2 gold wire + solder |
| GPU / Pro GPU | GPU core + board + 8 DRAM chips (VRAM) + 1/2 fans + heatsink |
| HDD | 3 platters + motor + controller + 2 aluminium plates |
| SSD | 4 NAND chips + controller + board + aluminium plate |
| NVMe | 16 NAND chips + controller + board + heatsink + 2 gold wire |
| Single-Socket Motherboard | 2 boards + 4 copper wire + solder + controller (the BMC) |
| Dual-Socket Motherboard | 3 boards + 8 copper wire + 2 solder + controller + 2 gold wire |
| Install media (USB stick) | NAND chip + controller + aluminium plate + redstone (Compute) / chest (Storage) / ender pearl (Hypervisor) |
| LTO Cartridge | 2 iron dust (magnetic tape) + 4 wire + black dye + controller |

The helper parts (heatsink, fan, PSU, HDD platter and motor) are also made in the Assembler or the Chemical Reactor. See the exact ingredients in game or in `src/main/resources/data/datacenter/recipe/`.
