# Energy

The network runs on **FE (Forge Energy)**, which is compatible with nearly every NeoForge tech mod.

## Where energy enters

Only the **Network Controller** receives energy, on any face. Fiber cables do **not** carry FE. The controller stores up to **200 000 FE** (configurable).

## Usage (default values)

| Source | FE/tick |
|---|---|
| Controller | 10 |
| Each rack | 5 |
| Each drive | 2 × energy factor |
| Each operation (store/take) | 20 FE (once) |

| Drive | Factor | FE/t |
|---|---|---|
| HDD | 1.0 | 2 |
| SSD | 1.5 | 3 |
| NVMe | 2.5 | 5 |

**Example:** controller + 4 racks with 4 SSDs each = 10 + 4×5 + 16×3 = **78 FE/t**.

> **PUE:** the NOC Display shows the power efficiency of the datacenter: (IT + cooling) / IT. See [Heat and cooling](Heat-and-Cooling.md#pue-power-efficiency).

## Out of energy

If the buffer does not have enough energy for the tick, the network goes **offline**: the controller turns off, the racks show dark red LEDs and the terminal shows *NETWORK OFFLINE*. Nothing is lost. The network only comes back on when the controller has energy for 100 ticks of usage (`restartReserveTicks`), so it does not flicker on a weak source.

## Generating and moving energy

The mod has its own power infrastructure (and works with generators and cables from other mods, because everything is FE):

| Block | What it does |
|---|---|
| **Combustion Generator** | Burns any furnace fuel and produces **60 FE/t** (`generatorOutput`). One coal gives 1600 ticks = 96 000 FE. It pushes the energy through the cables. |
| **Copper Power Cable** | Connects generators and batteries to the machines and to the network controller. It connects by itself to anything that accepts FE, and takes the FE that other mods' generators (Powah, Create: New Age, Mekanism...) push into it (`cableAcceptsForeign`). |
| **Battery Bank (UPS)** | Stores **2 M FE**, receives and gives up to **2000 FE/t**. It keeps the controller's buffer at 10 % or more (`gridReserve`): generators fill the controller and the other machines up to that, sharing evenly, then charge the bank, then the rest of the controller; when the generators fall short, the bank powers the network (out of fuel = the datacenter stays on). The LED lights up while it discharges. |

### Backup generator and UPS autonomy

- **Generator mode:** the button on the generator screen switches between **always** and **backup**.
  - In **backup**, the generator stays idle while the network's batteries are charged. It starts when the emptiest battery drops below **30 %** and stops when all of them reach **90 %**, like an emergency diesel generator.
  - With no batteries on the network, it always runs.
- **Battery bank screen:** shows the charge, the input and the output in FE/t.
  - While discharging, it also shows the **autonomy** (for example *"On battery · autonomy 12m 30s"*).
  - A well-built datacenter has generators in always mode for the normal load, a UPS for the peaks and a backup generator for fuel shortages.

Distribution rules:
- Generators give to **machines and controllers** first; only the surplus goes to **batteries**.
- Batteries never charge each other.
- A machine or controller touching a generator also receives energy, without a cable.

**Priority:** the datacenter's own load (controller, chiller, cooling) is served first; production machines get the rest (`gridItPriority`). If the generators fall short, the arc furnace slows down, but the servers and the contracts stay up.

## Machines

Each production machine has its own buffer of **20 000 FE** (multiblock controllers have 160 000) and only uses FE per tick while working:

| Machine | FE/t |
|---|---|
| Crusher, Wiremill | 16 |
| Metal Press, Chip Tester | 20 |
| Alloy Furnace, Wafer Saw | 24 |
| Chemical Reactor | 30–40 |
| Assembler | 24–128 (depending on the recipe) |
| Arc Furnace | 120 |
| Crystal Puller | 200 |
| Lithography Cleanroom | 400 |

## No energy mods?

In the [configuration](Configuration.md), set `requireEnergy = false` and the network runs without FE.
