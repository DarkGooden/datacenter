# Heat and cooling

Each rack (both blocks) has a **temperature**. It starts at 20 °C, the ambient temperature.

## Ambient temperature

The ambient is the air around the rack or storage array. A rack never cools below it, and passive and fan cooling grow with the gap to it (the `temperature − 20` below is really `temperature − ambient`).

| Where | Ambient |
|---|---|
| Overworld | 20 °C (with `biomeAmbient`: about 32 °C in a desert, 12 °C on snowy plains) |
| Nether | 40 °C |
| The End | 10 °C |
| Moon, Mars, Glacio (Ad Astra) | −30, −20, −25 °C |
| Mercury, Venus (Ad Astra) | 50, 60 °C |
| Any orbit (Ad Astra) | −40 °C |

So a datacenter on the Moon or in orbit **cools almost for free**, and one in the Nether or on Venus has little headroom before 70 °C. Change the table with `ambientDimensions` ([Configuration](Configuration.md#ambient)). A **heat wave** ([incident](Customers-and-Billing.md#incident-tickets)) adds 15 °C to the ambient of a whole network for 3 minutes.

Meeting a contract's SLA for a whole cycle with a Billing Console outside the Overworld gives the **Off-World Uptime** advancement.

## How it heats up

Each tick, a **powered** rack gains:

```
heat = Σ drives (factor × heatPerDrive) + Σ CPUs (factor × cpuHeat × overclock) + Σ RAM × ramHeat
        + activityHeat for each operation that is not cached
```

| Drive | Factor | °C/tick (default) |
|---|---|---|
| HDD | 1.0 | 0.006 |
| SSD | 0.6 | 0.0036 |
| NVMe | 1.8 | 0.0108 |
| 8-Core CPU | 1.0 | 0.006 |
| 16-Core CPU | 2.0 | 0.012 |
| 64-Core CPU | 5.0 | 0.030 (0.060 overclocked) |
| RAM | — | 0.001 |

Only **booted** servers count.

And it loses:

```
cooling = (passiveCooling (0.06) + adjacent cooling units (weighted by facing) × fanCooling (0.05))
          × (temperature − 20) / coolingReference (50)
```

Air removes more heat the hotter the rack is, so **each load settles at its own temperature**:

```
equilibrium temperature = 20 + 50 × heat / (passiveCooling + fans × fanCooling)
```

For example, a rack with eight 16-core CPUs goes critical with no fans, sits at ~61 °C with 3 and at ~48 °C with 5. A server with one basic CPU stays near 30 °C.

## Hot aisle / cold aisle

Racks and storage arrays **take in air at the front**, on the door side, which is the cold aisle. They **blow hot air out the back**, into the hot aisle. Facing matters:

- **In-row cooling units:** they cool at 100 % when they face **the same way** as the rack they touch, because they blow cold air into the cold aisle.
  - Side-on they cool at 75 % (`aisleSideCooling`).
  - Facing backwards, blowing into the hot aisle, they cool at 50 % (`aisleWrongCooling`).
  - If you place them while standing in front of the rack, they face the right way at once.
- **Recirculation:** if **the back** of another rack or array facing the same way is 1–2 blocks in front of a rack, that rack takes in the other one's hot air and **heats 25 % more** (`recirculationHeat`).
  - The rack screen shows *⚠ Hot air recirculation*.
  - A solid block between the two, such as a wall or a containment panel, stops the recirculation.

**The rule of a real datacenter:** rows of racks **front to front**, sharing a cold aisle, and **back to back**, sharing a hot aisle.

```
   back    back            <- hot aisle
 [rack][rack][rack]  ^ front
                           <- cold aisle (in-row units facing here)
 [rack][rack][rack]  v front
   back    back            <- hot aisle
```

The rack screen shows the **effective cooling units**, for example *Coolers: 1.75* for two units facing the right way and one side-on.

## Aisle containment

In a real datacenter, the aisles are **closed off** so cold air and hot air do not mix. Use the **Containment Panel** (framed glass; 6 glass + 2 iron make 8):

- Place a row of panels **over the cold aisle**, in front of the racks, at the height of their top: the block right above the rack or up to 2 higher.
- Do the same **over the hot aisle**, behind.
- The aisle must be clear at floor level: a wall or a cooling unit placed there does not count as an aisle.

| Contained aisles | Air cooling |
|---|---|
| none | ×1 |
| cold **or** hot | ×1.25 |
| cold **and** hot | ×1.5 |

- **What counts as air cooling:** in-row units and chillers. The immersion tank and passive cooling get nothing.
- **Bonus:** +25 % per aisle (`containmentBonus`).
- **On the rack screen:** *Cold aisle contained*, *Hot aisle contained*, or both. The *Coolers* number already includes the bonus.

![Cold aisle contained with panels](../images/screenshots/shot_containment.png)

```
   [panel][panel][panel]      <- hot aisle roof
   back    back    back
 [rack]  [rack]  [rack]    ^ front
   [panel][panel][panel]      <- cold aisle roof
 [rack]  [rack]  [rack]    v front
```

### Examples (default values)

| Rack | Fans | Balance/tick | Result |
|---|---|---|---|
| 8 servers (8-core CPU + 16 GB + 2 HDD) | 0 | +0.092 | reaches 70 °C in ~27 s |
| 8 servers (8-core CPU + 16 GB + 2 HDD) | 2 (back) | −0.008 | stable |
| 8 servers (16-core CPU + 2×64 GB + 2 SSD) | 3 | −0.04 | stable |
| 8 servers (2× overclocked 64-core CPU + 2 NVMe) | 0 | ≈ +1.1 | **critical in ~4 s** |

Fans count on any free face of the two halves (up to 10). In a row of racks side by side, only the back (2) and the top (1) are left, so NVMe-only racks need to stand more on their own.

## States

| State | When | What happens | LEDs |
|---|---|---|---|
| **Online** | < 70 °C | Normal | green |
| **Throttled** | ≥ 70 °C | The rack **does not accept new items** (the network writes to other racks); you can still read | orange |
| **Critical** | ≥ 100 °C | See mode below | blinking red |
| **Offline** | No controller/power | Items invisible, does not heat | dark red |

The critical state has **hysteresis**: it only ends when the temperature drops below 70 °C. This stops it from switching on and off in a loop. When it enters the critical state, the rack or array sounds an **alarm** (option `sounds`).

![Rack GUI in critical state](../images/screenshots/gui_rack.png)

## Difficulty modes

Choose in **Mods → Datacenter → Config** (or `config/datacenter-common.toml`).

### CASUAL (default)
When critical, the rack **shuts down**: the items become inaccessible, it stops generating heat and cools down. **Items are never lost.**

### HARDCORE
When critical, the rack **keeps running** (and heating). Every second, each drive has a 5% chance to **corrupt**: it loses 25–100% of one random item type. Smoke comes out and you hear a hiss. Cool your racks!

Protection: servers with **ECC RAM** do not corrupt. Servers with a synced **RAID 1** repair a drive failure (see [Servers and compute](Servers-and-Compute.md)). In [Storage Arrays](Storage-Array.md) the drives die and the RAID level decides whether the volume survives.

## Tips

- Mix drives: SSDs heat little, NVMe a lot.
- Two fans behind each rack (hot aisle) are enough for HDD and SSD.
- The terminal keeps working even with some racks throttled. The network picks the cool ones to write to.

## Water-Cooled Chiller

When in-row units are no longer enough, use a **Water-Cooled Chiller**:

- It cools **all** racks and storage arrays within **8 blocks** (2 up and down). It splits **0.6 °/tick** between them, the same as 12 in-row units.
- It uses **80 FE/t** and evaporates **0.25 mB/t** of water.
  - **Filling the tank** (16 000 mB): a **water source** next to the chiller (the building's water supply), buckets, or pipes from other mods.
  - **With no FE or no water,** it stops and the LED turns amber.
- The screen shows the water, the power, and how many racks and arrays it is cooling.
- It does not cool below the ambient temperature (20 °C). When every rack and array in range is within 0.1 °C of ambient it idles (no FE and no water), and it starts again only when one goes 1 °C above (`chillerStop`, `chillerStart`).

| Option | Default |
|---|---|
| `chillerUsage` | 80 FE/t |
| `chillerCooling` | 0.6 °/tick (shared) |
| `chillerRange` | 8 blocks |
| `chillerWater` | 0.25 mB/t |

## Cooling tower (3×5×3 multiblock)

Chillers dump their heat into a **cooling tower**:

- **Range:** with **100 FE/t**, the tower serves all chillers within **16 blocks**.
- **Effect on the chillers it serves:**
  - they cool **twice as much** (`towerBoost`);
  - they **use no water from their own tank**, because the make-up water comes from the tower basin.
- **Screens:** the chiller screen shows *"Cooling tower"*. The tower screen shows how many chillers it serves, or the first missing block.

Legend: `T` = Tower Casing, `W` = **water source** (the basin), `F` = Tower Fan, `C` = controller, `.` = air.

```
Layer 1    Layer 2    Layer 3    Layer 4    Layer 5
T T T      T C T      T T T      T T T      T T T
T T T      T W T      T . T      T . T      T F T
T T T      T T T      T T T      T T T      T T T
```

## Immersion cooling

The **Immersion Cooling Tank** goes next to a rack (either half) or a storage array. The servers sit submerged in dielectric fluid:

- **Cooling:** it removes **0.25 °/tick from each** adjacent rack or array, the same as 5 in-row units.
- **Power:** only the pump uses power, **10 FE/t**.
- **Fluid:** the tank holds 8000 mB and the fluid degrades slowly (0.05 mB/tick per rack).
  - Refill it with bottles of **Dielectric Coolant** (right-click or hopper).
  - The fluid is made in the chemical reactor: 2 coal dust + 2 bottles.
- **Screen:** shows the fluid and how many racks it is cooling.

| Option | Default |
|---|---|
| `immersionCooling` | 0.25 °/tick per rack/array |
| `immersionUsage` | 10 FE/t |
| `immersionWear` | 0.05 mB/tick per rack/array |
| `towerUsage` | 100 FE/t |
| `towerBoost` | ×2 |
| `towerRange` | 16 blocks |

## Comparison

| Solution | Cooling | Cost |
|---|---|---|
| In-row unit | 0.05 °/tick on one adjacent rack | none |
| Immersion tank | 0.25 °/tick on each adjacent rack | 10 FE/t + fluid |
| Chiller | 0.6 °/tick split within a radius of 8 | 80 FE/t + water |
| Chiller + tower | 1.2 °/tick split, no water | + 100 FE/t for the tower |
| Aisle containment | ×1.25 per aisle on units and chillers | only the panels |

## PUE (power efficiency)

**PUE** (*Power Usage Effectiveness*) is the metric that real datacenters use:

```
PUE = (IT power + cooling power) / IT power
```

- **IT:** the controller, racks, servers, arrays, tapes and cloud gateways.
- **Cooling:** the usage of chillers, immersion tanks and cooling towers within **32 blocks** of the controller (`pueRadius`).
- **Where to see it:** on the **NOC Display**, next to the total usage, and when you click the controller.
- **Colors:** green up to 1.30, yellow up to 1.60, orange up to 2.00, red above.

| Setup | Typical PUE |
|---|---|
| In-row units only (passive) | 1.00, but they cool little |
| Immersion (10 FE/t per tank) | 1.05–1.15 |
| Chillers (80 FE/t) | 1.3–2.0 |
| Chillers + cooling tower | more FE, but twice the cooling per chiller |

A good datacenter cools **everything it needs to** with the lowest PUE possible. Well-built, contained hot/cold aisles and immersion on the hottest racks lower the PUE: you need fewer chillers for the same heat.
