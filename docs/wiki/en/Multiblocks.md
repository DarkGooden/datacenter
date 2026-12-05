# Multiblocks

Three machines are **multi-block structures**, as in GregTech: a **controller** (with the screen) and a structure around it. The controller checks the structure once per second and only works when it is complete.

If something is missing, the screen shows **"Structure incomplete"** and the first wrong block, for example: *"Graphite Electrode: layer 3, row 2, col 1"*.

**How to read the blueprints:**
- **Layers:** layer 1 is the bottom one.
- **Rows:** row 1 is the front one, where the controller's face is.
- **Columns:** count from left to right, as seen by someone facing the controller.

![Arc furnace and cleanroom](../images/screenshots/shot_multiblocks.png)

Items go in and out through the controller (by hand, or with hoppers and pipes), and power also goes to the controller. The recipes for these blocks are in [Recipes](Recipes.md#multiblock-parts).

## Electric Arc Furnace (3×3×3)

Makes **metallurgical silicon** (2 quartz dust + 2 coal dust), **aluminium** (2 bauxite dust + 1 coal dust) and **steel** (4 iron dust + 1 coal dust → 4). Uses 120 FE/t.

Key: `H` = Heat-Proof Casing, `E` = Graphite Electrode, `C` = controller, `.` = air.

```
Layer 1      Layer 2      Layer 3
H H H        H C H        H H H
H H H        H . H        E E E
H H H        H H H        H H H
```

20 heat-proof casings, 3 electrodes and the controller. The inside stays empty: that is where the arc melts the material.

## Crystal Puller — Czochralski (3×4×3)

Grows a **monocrystalline silicon boule** from 8 polysilicon and 1 redstone (the dopant). Takes 60 s at 200 FE/t.

Key: `H` = Heat-Proof Casing, `K` = Heating Coil, `Q` = Quartz Crucible, `G` = Cleanroom Glass, `C` = controller, `.` = air.

```
Layer 1      Layer 2      Layer 3      Layer 4
H H H        K C K        H G H        H H H
H H H        K Q K        G . G        H H H
H H H        K K K        H G H        H H H
```

- **Layer 2:** the crucible is surrounded by coils.
- **Layer 3:** the growth chamber. It has glass viewports and the crystal rises through the middle.

## Lithography Cleanroom (5×4×5)

The most expensive machine in the mod: a closed **cleanroom** with HEPA filters in the ceiling and the **stepper lens** in the middle. It exposes photoresist-coated wafers through a **photomask** (see [Chip fabrication](Chip-Fabrication.md)). Uses 400 FE/t for 30 s per wafer.

Key: `R` = Cleanroom Panel, `W` = wall (panel, cleanroom glass **or a door**), `F` = HEPA Filter Unit, `L` = lens (DUV or EUV), `C` = controller, ` ` = anything.

```
Layer 1 (floor)   Layer 2           Layer 3           Layer 4 (ceiling)
R R R R R         W W C W W         W W W W W         R R R R R
R R R R R         W       W         W       W         R F F F R
R R R R R         W   L   W         W       W         R F F F R
R R R R R         W       W         W       W         R F F F R
R R R R R         W W W W W         W W W W W         R R R R R
```

The inside (3×2×3) is free and you can walk in through the door.

![Cleanroom screen](../images/screenshots/gui_lithography.png)

### Process quality

The lens sets the **process node** and the quality of the wafers:

| Lens | Quality | Node |
|---|---|---|
| **DUV Projection Lens** | 40 % (`duvQuality`) | 45 nm |
| **EUV Projection Optics** | 85 % (`euvQuality`) | 7 nm |

The quality is stored on the wafer and carries over to the dies and the packages. At the end, the [Chip Tester](Chip-Fabrication.md#binning) uses it to grade the chips: with EUV you get many more Pro and Extreme CPUs.
