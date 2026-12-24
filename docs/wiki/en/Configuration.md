# Configuration

File: `config/datacenter-common.toml`. You can also edit it in game under **Mods → Datacenter → Config**.

## General

| Option | Default | Description |
|---|---|---|
| `difficulty` | `CASUAL` | `CASUAL`: overheating only throttles and shuts down. `HARDCORE`: critical racks corrupt drives. See [Heat](Heat-and-Cooling.md). |
| `sounds` | `true` | Network sounds: network on/off, autocrafting job finished, rebuild or OS install finished, critical temperature alarm. |
| `recipeMode` | `REALISTIC` | `REALISTIC`: CPUs, GPUs, RAM, drives, tapes and boards only come from machines. `SIMPLE`: the crafting table recipes come back. Needs `/reload`. See [Production](Production.md). |

## `[energy]`

| Option | Default | Description |
|---|---|---|
| `requireEnergy` | `true` | `false` = the network works without FE |
| `controllerCapacity` | 200000 | FE buffer of the controller |
| `controllerIdleUsage` | 10 | FE/t of the controller |
| `rackIdleUsage` | 5 | FE/t per rack |
| `driveUsage` | 2 | FE/t per drive (× tier factor) |
| `operationCost` | 20 | FE per store/take operation |
| `restartReserveTicks` | 100 | After running out of FE, the network only comes back on when the controller holds this many ticks of its usage (or a full buffer) |

## `[heat]`

| Option | Default | Description |
|---|---|---|
| `heatPerDrive` | 0.006 | °C/tick per drive (× tier factor) |
| `activityHeat` | 0.05 | Extra °C per operation on a drive |
| `passiveCooling` | 0.06 | °C/tick a rack loses on its own, at `coolingReference` degrees above ambient |
| `fanCooling` | 0.05 | °C/tick per touching fan, at `coolingReference` degrees above ambient |
| `coolingReference` | 50.0 | Degrees above ambient (20 °C) at which air cooling gives the listed rate; below it, proportionally less. A rack settles at 20 + coolingReference × heat / cooling |
| `aisleSideCooling` | 0.75 | Fraction of the cooling of a unit facing the side of the rack |
| `aisleWrongCooling` | 0.5 | Fraction of the cooling of a unit facing the hot aisle (back of the rack) |
| `recirculationHeat` | 1.25 | Heat multiplier for a rack/array that draws in the hot air of another one (see [hot/cold aisle](Heat-and-Cooling.md#hot-aisle--cold-aisle)) |
| `containmentBonus` | 0.25 | Extra air cooling (in-row units and chillers) for each aisle contained with Containment Panels (see [containment](Heat-and-Cooling.md#aisle-containment)) |
| `throttleTemperature` | 70 | From here on the rack does not accept writes |
| `criticalTemperature` | 100 | Critical: shuts down (casual) / corrupts (hardcore) |
| `corruptionChance` | 0.05 | Hardcore: corruption chance/second/drive |

## `[compute]`

| Option | Default | Description |
|---|---|---|
| `itemsPerCore` | 16 | Items per tick each CPU core can move |
| `cpuHeat` | 0.006 | °C/tick per CPU (× tier factor) |
| `cpuUsage` | 4 | FE/t per CPU (× tier factor) |
| `ramHeat` | 0.001 | °C/tick per RAM module |
| `ramUsage` | 1 | FE/t per RAM module |
| `cacheTypesPerGb` | 0.5 | Item types cached per GB of RAM |
| `gbPerSession` | 16 | GB of RAM per terminal served at full speed |
| `craftItemsPerGb` | 256 | Items a crafting job can involve per GB |
| `craftStallTimeout` | 300 | Seconds without progress before an autocrafting job is removed from the queue (0 = never) |
| `coresPerCraft` | 8 | Cores per craft per tick |
| `craftMachines` | `["create:millstone=create:milling"]` | Machines from other mods that autocrafting uses through a Machine Interface: `block=recipe type`. Applies after `/reload` |
| `overclockSpeed` | 1.5 | Throughput multiplier when overclocked |
| `overclockHeat` | 2.0 | CPU heat/energy multiplier when overclocked |
| `cpuBurnChance` | 0.02 | Hardcore: chance/second that an overclocked CPU burns out while the rack is critical; GPUs mining [DataCoin](DataCoin.md) burn out with this chance × the mining share |

Also in `[compute]`:

| Option | Default | Description |
|---|---|---|
| `osInstallSeconds` | 20 | Seconds a server takes to install an operating system |
| `osInstallUsage` | 30 | Extra FE/t during the install |
| `hypervisorEfficiency` | 0.75 | Fraction of a hypervisor's cores, RAM and GPU that the network gets |

## `[cloud]`

| Option | Default | Description |
|---|---|---|
| `latency` | 6 | Ticks each Cloud Terminal action waits (same dimension) |
| `dimensionLatency` | 20 | Ticks to wait when the terminal is in another dimension |
| `operationCost` | 200 | FE per Cloud Terminal action |
| `gatewayUsage` | 40 | FE/t of each Cloud Gateway |
| `chunkLoad` | `true` | A network with a Cloud Gateway keeps the chunks of all its equipment loaded |

See [Cloud](Cloud.md).

## `[wireless]`

| Option | Default | Description |
|---|---|---|
| `range` | 64 | Blocks around the gateway where the Wireless Terminal works directly, with no wait |
| `operationCost` | 20 | FE per Wireless Terminal action within range |
| `throughCloud` | `true` | Out of range or in another dimension it works through the cloud, with the latency and cost of the Cloud Terminal; `false`: only within range |

See [Cloud](Cloud.md#wireless-terminal).

## `[io]`

| Option | Default | Description |
|---|---|---|
| `ioInterval` | 10 | Ticks between operations of an import/export module |
| `ioFluidPerOperation` | 1000 | Fluid (mB) a module moves per operation |
| `ioItemsPerOperation` | 64 | Items moved per operation |

## `[tape]`

| Option | Default | Description |
|---|---|---|
| `tapeItemsPerTick` | 4 | Items per tick a tape library's robot reads or writes |
| `tapeUsage` | 2 | FE/t per tape library |

## `[array]`

| Option | Default | Description |
|---|---|---|
| `arrayItemsPerDrive` | 16 | Items per tick each drive of a Storage Array moves (multiplied by the read/write speed of the RAID level) |
| `arrayRebuildSeconds` | 30 | Seconds to rebuild a replaced drive |
| `arrayIdleUsage` | 4 | FE/t of each shelf (the drives add `driveUsage`) |
| `arrayRebuildUsage` | 20 | Extra FE/t during a rebuild |

Array heat uses the `[heat]` options (`heatPerDrive`, `activityHeat`, `fanCooling`, temperatures) and, in HARDCORE, `corruptionChance` is the chance per second that each member drive dies.

## `[san]`

| Option | Default | Description |
|---|---|---|
| `requireMapping` | `true` | `true`: storage devices must be in a volume (LUN), and each terminal, module and autocrafting only use the LUNs mapped to them in a [SAN Console](SAN.md). `false`: everyone sees everything, as before. |
| `networkSecurity` | `true` | `true`: only the network owner (whoever placed the controller) and the members they added in the [SAN Console](SAN.md#owner-and-members) can use, break or connect blocks to the network; operators always get through. `false`: everyone can use every network. |

## `[power]`

| Option | Default | Description |
|---|---|---|
| `generatorOutput` | 60 | FE/t of a combustion generator while burning |
| `generatorCapacity` | 50 000 | FE buffer of the generator |
| `batteryCapacity` | 2 000 000 | FE stored by a battery bank (UPS) |
| `batteryTransfer` | 2 000 | FE/t a battery bank receives or gives |
| `chillerUsage` | 80 | FE/t of a working chiller |
| `chillerStart` | 1.0 | An idle chiller starts when a rack or array in range is this many degrees above ambient |
| `chillerStop` | 0.1 | A running chiller stops when every rack and array in range is within this many degrees of ambient |
| `chillerCooling` | 0.6 | Degrees per tick a chiller removes, split among the racks and arrays in range |
| `chillerRange` | 8 | Horizontal radius of the chiller (2 blocks vertically) |
| `chillerWater` | 0.25 | mB of water evaporated per tick |
| `immersionCooling` | 0.25 | Degrees per tick an immersion tank removes from each touching rack/array |
| `immersionUsage` | 10 | FE/t of the immersion tank pump |
| `immersionWear` | 0.05 | mB of dielectric coolant used per tick and per rack/array |
| `towerUsage` | 100 | FE/t of the cooling tower fan |
| `towerBoost` | 2.0 | Cooling multiplier for chillers served by a tower |
| `towerRange` | 16 | Radius in which the tower serves chillers (4 vertically) |
| `pueRadius` | 32 | Radius (blocks) in which chillers, immersion tanks and towers count toward a controller's PUE |
| `cableRange` | 512 | Maximum number of power cables a generator or battery walks through |
| `gridReserve` | 0.1 | Fraction of the consumers' buffer (the controller's) that battery banks keep: generators fill consumers up to it, then charge the banks, then fill the rest; banks only discharge up to it |
| `gridItPriority` | true | The datacenter's own load (controller, chiller, cooling) gets energy before production machines: when the generators fall short, the machines slow down instead of the servers going dark |
| `cableAcceptsForeign` | true | Power cables take the FE that other mods' generators (Powah, Create: New Age, Mekanism...) push into them and share it through the grid |

## `[machines]`

| Option | Default | Description |
|---|---|---|
| `machineCapacity` | 20 000 | FE buffer of a machine (multiblock controllers store 8×) |
| `machineSpeed` | 1.0 | Speed multiplier for all recipes (total energy stays the same) |
| `duvQuality` | 40 | Quality (0-100) of lithography with a DUV lens |
| `euvQuality` | 85 | Quality (0-100) of lithography with EUV optics |

## `[mainframe]`

See [Customers and billing](Customers-and-Billing.md#end-goal-exascale-mainframe).

| Option | Default | Description |
|---|---|---|
| `mainframeCores` | 256 | Cores the Exascale Mainframe needs on top of the ones the contracts reserve |
| `mainframeContracts` | 3 | Enterprise contracts running on the network for the five nines goal |
| `mainframeSeconds` | 1200 | Seconds in a row without downtime that reach the goal (1200 = one Minecraft day) |

## `[contracts]`

See [Customers and billing](Customers-and-Billing.md).

| Option | Default | Description |
|---|---|---|
| `contractCycle` | 1200 | Seconds in a billing cycle (1200 = one Minecraft day) |
| `contractBreaches` | 3 | Cycles below the SLA before the customer cancels |
| `contractForgive` | true | A cycle that meets the SLA wipes one earlier breach |
| `contractPenalty` | 0.5 | Share of the payment withheld in a cycle below the SLA |
| `contractCurrency` | `minecraft:emerald` | Item customers pay with |
| `contractBasicCores` / `contractBasicSla` / `contractBasicPay` | 8 / 95.0 / 2 | Basic contract: cores, SLA (%) and payment per cycle |
| `contractBusinessCores` / `contractBusinessSla` / `contractBusinessPay` | 32 / 99.0 / 8 | Business contract |
| `contractEnterpriseCores` / `contractEnterpriseSla` / `contractEnterprisePay` | 128 / 99.9 / 32 | Enterprise contract |
| `contractStorageItems` / `contractStorageSla` / `contractStoragePay` | 262144 / 99.0 / 8 | Storage Rental Contract: free space to keep (items; 1000 mB = 1), SLA and payment |
| `contractBurstCores` / `contractBurstSla` / `contractBurstPay` | 16 / 97.0 / 12 | Burst Hosting Contract |
| `contractBurstSpikeCores` | 48 | Extra cores during a load spike |
| `contractBurstEvery` / `contractBurstLength` | 300 / 60 | Average seconds between spikes, and length of a spike |

## `[ambient]`

See [Ambient temperature](Heat-and-Cooling.md#ambient-temperature).

| Option | Default | Description |
|---|---|---|
| `ambientDimensions` | Nether 40, End 10, Moon −30, Mars −20, Glacio −25, Mercury 50, Venus 60, orbits −40 | Air temperature (°C) of racks and arrays per dimension: `dimension=degrees`; others are 20 °C |
| `biomeAmbient` | false | In dimensions not listed, the biome moves the ambient (desert ~32 °C, snowy plains ~12 °C) |

## `[incidents]`

See [Incident tickets](Customers-and-Billing.md#incident-tickets).

| Option | Default | Description |
|---|---|---|
| `incidents` | false | Random incidents with a ticket on networks that run contracts (the Uptime packs turn it on) |
| `incidentEvery` | 2400 | Average seconds of running contracts between incidents |
| `incidentCooldown` | 900 | Seconds with no new incident after one (and after the contracts start) |
| `incidentKinds` | all four | Which can happen: `heat_wave`, `grid_fault`, `psu_fault`, `fiber_cut` |
| `heatWaveDegrees` / `heatWaveSeconds` | 15.0 / 180 | Heat wave: degrees added to the ambient, and how long |
| `gridFaultSeconds` | 90 | Generator trip: seconds the controller only takes battery energy |
| `incidentDeadline` | 300 | Seconds to fix a failed PSU or a cut fibre |

## `[company]`

See [Company stages](Customers-and-Billing.md#company-stages).

| Option | Default | Description |
|---|---|---|
| `colocationRevenue` / `hyperscalerRevenue` | 120 / 1200 | Total paid by customers that makes the company Colocation / Hyperscaler |
| `stageGating` | false | Enterprise contracts stay on hold until Colocation (on in the Uptime packs) |
| `supplierOffers` | 17 offers | The Hardware Supplier: `stage\|price\|item[*count]`, price in `contractCurrency` (at most 64) |
| `leaderboardSidebar` | false | Show `dc_revenue` in every player's sidebar |

## `[crypto]`

> No effect in 0.9.0: crypto is switched off.

See [DataCoin](DataCoin.md).

| Option | Default | Description |
|---|---|---|
| `cryptoReward` | 0.001 | DataCoin per second per hash (GPU = 1 hash, Pro GPU = 4), before halvings |
| `cryptoHalving` | 1000 | DataCoin mined in the world between reward halvings (0 = never) |
| `cryptoMiningHeat` | 1.5 | Heat and energy multiplier of a GPU mining with mining at 100 % |
| `cryptoBasePrice` | 2.0 | Base price of 1 DC in the market currency (`contractCurrency`); the price tends to drift back to this value |
| `cryptoVolatility` | 0.08 | Size of the random price step (0 = fixed price) |
| `cryptoPriceInterval` | 300 | Seconds between price steps |
| `cryptoCloudPrice` | 5 | DataCoin per cloud rental (0 = no rental) |
| `cryptoCloudCores` | 64 | CPU cores a cloud rental gives the network |
| `cryptoCloudMinutes` | 10 | Minutes a rental lasts; up to 6 rentals can be stacked ahead |
| `cryptoSpread` | 0.05 | Market fee: selling pays this much below the price, buying costs this much above |
| `cryptoShop` | GPU 8, Pro GPU 40, 64-Core CPU 30, 64 GB ECC RAM 16, NVMe 10, EUV optics 120, diamond 3, netherite 25 | Crypto Console shop offers: `item=price`, up to 9 |

## `[dev]`

| Option | Default | What it does |
|---|---|---|
| `botCommands` | false | Testing only: turns on the `/dcbot` commands, a survival bot player driven by commands (over RCON) to playtest a modpack without a client. See [Development](Development.md#test-bot-dcbot). Keep it off on real servers |

> Default values only apply to new files: after updating the mod, delete `config/datacenter-common.toml` if you want the new values.

## Suggested presets

**Relaxed:** `heatPerDrive = 0.01`, `requireEnergy = false`.

**Hardcore tech server:** `difficulty = HARDCORE`, `fanCooling = 0.03`, `corruptionChance = 0.1`.
