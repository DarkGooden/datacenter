[Português](../Home.md)

# Advanced Datacenter — Wiki

Welcome to the wiki of **Advanced Datacenter** (by ZetrixPT), a digital storage mod for Minecraft **1.21.1 / NeoForge** where you build and run a datacenter: racks, drives, fiber optics, power and cooling.

![Datacenter](../images/screenshots/shot_front_day.png)

## For players

| Page | Contents |
|---|---|
| [Getting started](Getting-Started.md) | Build your first network, step by step |
| [Blocks and items](Blocks-and-Items.md) | Everything the mod adds |
| [Heat and cooling](Heat-and-Cooling.md) | Temperature, hot/cold aisle, containment, chillers, immersion, PUE |
| [Customers and billing](Customers-and-Billing.md) | Contracts with SLA, uptime and payments |
| [DataCoin](DataCoin.md) | Switched off in 0.9.0 (back in a future version) |
| [Energy](Energy.md) | FE consumption and how to power the network |
| [Servers and compute](Servers-and-Compute.md) | Chassis, motherboards, OS installation, CPU, RAM, GPU |
| [Storage Array](Storage-Array.md) | 12-drive shelves with RAID 0/1/5/6/10 |
| [SAN](SAN.md) | Volumes (LUNs) and mapping of terminals, modules and autocrafting |
| [Cloud](Cloud.md) | Terminals in any dimension, with latency |
| [Production](Production.md) | Ores, alloys, machines and simple/realistic mode |
| [Multiblocks](Multiblocks.md) | Arc furnace, crystal puller and cleanroom |
| [Chip fabrication](Chip-Fabrication.md) | From quartz to CPU: lithography and binning |
| [Autocrafting](Autocrafting.md) | Craft items from the network |
| [Import, export and machines](Import-and-Export.md) | Modules on chests, furnaces in autocrafting |
| [Recipes](Recipes.md) | How to craft every block and item |
| [Configuration](Configuration.md) | All options and what they do |

📘 **PDF catalog** (Portuguese and English), with one chapter per part of the mod and all blocks, items, recipes and blueprints: attached to every [release](https://github.com/DarkGooden/datacenter/releases/latest)

⬇️ **Download:** [CurseForge](https://www.curseforge.com/minecraft/mc-mods/advanced-datacenter) or [GitHub releases](https://github.com/DarkGooden/datacenter/releases/latest). Modpacks on CurseForge: [Uptime](https://www.curseforge.com/minecraft/modpacks/uptime) and [Uptime Advanced](https://www.curseforge.com/minecraft/modpacks/uptime-advanced) ([source](https://github.com/DarkGooden/uptime)).

## For developers

| Page | Contents |
|---|---|
| [Architecture](Architecture.md) | How the code is organized and how the network works |
| [Development](Development.md) | Build, test, generate assets and screenshots |
| [Roadmap](Roadmap.md) | What comes next |

## Current status

**Version 0.11.0** — *Operations*: incident tickets (heat wave, generator trip, failed PSU, cut fibre), company stages (Garage, Colocation, Hyperscaler), the Hardware Supplier, the `/sla top` leaderboard and ambient temperature per dimension. **0.10.1** — in-game guide (GuideME) with 3D scenes, incident advancements, cables take FE from other mods and the datacenter load comes first. **0.10.0** — the Exascale Mainframe, the end goal. **0.9.0** — crypto (Crypto Console, DataCoin and Wallet) is switched off for now. **0.8.3** — energy shared evenly up to 10 %; the chiller keeps its margin without power. **0.8.2** — the battery bank charges before the controller is full; chiller with a margin. **0.8.1** — playtest fixes: heat equilibrium, forgiven SLA breaches, early recipes without far-away materials, test bot. **0.8.0** — *Economy*: DataCoin mined with the GPUs, wallets, a market, a shop and cloud rental; burst and storage-rental customers; patterns with fluid outputs; English wiki. **0.7.0** — *Automation*: Wireless Terminal, redstone (Level Emitter, Stock Keeper), fluids in the network, processing patterns with fluids, aisle containment, customers with SLA and billing, sounds, advancements and the in-game Manual. **0.6.0** — *Advanced Datacenter*: hot/cold aisle, PUE, cross-dimension cloud and machines (from this mod and other mods) in autocrafting. **0.5.0** — a real GregTech-style datacenter: ores and alloys, machines and multiblocks, chip fabrication with lithography and binning, bare-metal servers with OS installation, SAN with volumes and mapping, own power. Before that: RAID, tapes, autocrafting, NOC.
