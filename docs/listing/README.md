# Texts for the CurseForge page

The Modrinth project (`K1IMLVYd`) was deleted on 2026-12-22; the mod is only on CurseForge and GitHub now.

**Modrinth:** published on 2026-12-08 as [advanced-datacenter](https://modrinth.com/mod/advanced-datacenter) (project id `K1IMLVYd`), version 0.8.0 as beta, environment "client and server"; submitted for review the same day. 0.8.3 added on 2026-12-18 (release), with the description and gallery below. **CurseForge:** created on 2026-12-20 as project `1888220` (slug `advanced-datacenter`), category Storage plus Technology, Automation and Energy, MIT, third-party distribution allowed, source on GitHub; 0.9.0 uploaded as release (file `10459049`) with the 8 gallery images 1, 3, 4, 5, 6, 7, 8 and 10 below; waiting for moderation. From 0.9.0 the Crypto Console, DataCoin and Wallet are off, so the texts below leave them out.

Copy these into the project pages. The description is Markdown: Modrinth takes it as is; on CurseForge, pick the "Markdown" editor.

## Basic data

| Field | Value |
|---|---|
| Name | Advanced Datacenter |
| Slug | `advanced-datacenter` |
| Summary (Modrinth, max 256) | Build and run a real datacenter: server racks, drives, fiber, power, heat and cooling. Digital storage, autocrafting, chip fabrication and customers with SLAs. |
| Summary (CurseForge, max 50 chars) | Digital storage as a real datacenter |
| Loader | NeoForge |
| Minecraft | 1.21.1 |
| Environment | Client and server (both required) |
| License | MIT |
| Source | https://github.com/DarkGooden/datacenter |
| Issues | https://github.com/DarkGooden/datacenter/issues |
| Wiki | https://github.com/DarkGooden/datacenter/wiki |
| Categories (Modrinth) | Storage, Technology, Utility |
| Categories (CurseForge) | Storage, Technology, Energy |
| Optional dependencies | JEI, Jade |
| Icon | `docs/wiki/images/items/server_rack.png` (square, transparent background) |
| Files | `advanced-datacenter-<version>.jar`; for each version, paste that version's CHANGELOG section as the changelog |

## Gallery

Upload in this order (from `docs/wiki/images/screenshots/`), each with its caption as the description:

| # | File | Title | Description |
|---|---|---|---|
| 1 | `shot_front_day.png` | The datacenter | A small datacenter: server racks with aisle containment, cooling, power and the production line, all linked to the controller with fiber. (banner) |
| 2 | `shot_close_night.png` | Racks at night | Every drive bay has its own activity and status LEDs, so a full row of racks lights up the room at night. |
| 3 | `gui_terminal.png` | Storage Terminal | Search, sort and craft from every drive on the network. Items and fluids share the same storage. |
| 4 | `shot_hot_aisle.png` | Hot and cold aisles | Racks pull cold air from the front and blow hot air out the back. Face them right, add containment and in-row coolers, and the room runs cooler. |
| 5 | `gui_san.png` | SAN Console | Group drives into LUNs and map them to hosts: each terminal, import/export bus or crafting engine only sees the storage you give it. |
| 6 | `shot_production.png` | Chip fabrication | From raw ore to silicon wafers, EUV lithography and tested chips: make your own CPUs, RAM and drives. |
| 7 | `gui_craft.png` | Autocrafting | Ask for 64 of anything: the network plans the intermediates, uses the CPU cores of your compute servers and drives furnaces and machines from other mods. |
| 8 | `gui_billing.png` | Customer contracts | Host customers on your servers. They pay every cycle while you keep the uptime in the SLA; outages cost money. |
| 9 | `shot_noc.png` | NOC display | A wall display with live charts of energy, storage, CPU load, power draw and PUE for the whole network. |
| 10 | `gui_server.png` | Building a server | Each 2U server takes a motherboard, CPUs, RAM, drives, PCIe cards and an OS: storage, compute or hypervisor. |
| 11 | `shot_containment.png` | Aisle containment | Close off the aisles with containment panels so cold and hot air do not mix, and the racks cool better. |
| 12 | `shot_multiblocks.png` | Multiblock machines | The Electric Arc Furnace and the Lithography Cleanroom: build the structure, place the controller and feed it power. |
| 13 | `hud_jade_controller.png` | Network Controller and Jade | The controller is the heart of the network. With Jade you see its status, CPU cores, crafting jobs and energy at a glance. |

Note: `shot_array.png` shows the DataCoin corner, not a storage array; do not upload it (or `gui_crypto.png`) while crypto is off.

## Description

```markdown
# Advanced Datacenter

**Digital storage, built like a real datacenter.**

Instead of channels, you manage **power, heat and reliability**. Fill server racks with 2U servers, give them CPUs, RAM and drives, wire everything with glowing fiber, keep it cool, and keep your customers happy.

![The datacenter](https://raw.githubusercontent.com/DarkGooden/datacenter/main/docs/wiki/images/screenshots/shot_front_day.png)

## How it plays

1. **Power it.** Combustion generators, battery banks and power cables feed a Network Controller. Any FE source from other mods works too.
2. **Build servers.** A server needs a motherboard, a CPU, RAM, an OS and drives. Eight of them go into a rack.
3. **Keep it cool.** Every rack heats up with its load. Fans and air cool a little; chillers, cooling towers, in-row coolers and immersion tanks cool a lot.
4. **Grow it.** Autocraft, fabricate your own chips and sign customers to pay for the next row of racks.

## Features

- **Server racks** with 8 servers each; every drive bay has its own LEDs. HDD, SSD and NVMe drives with different capacity, heat and power.
- **Servers with CPU, RAM and an OS**: storage, compute or hypervisor. ECC RAM protects against corruption, overclocking is faster and hotter.
- **Power grid**: generators, cables and battery banks. Banks charge from the surplus and carry the base through a blackout.
- **Heat and cooling**: racks settle at a temperature that depends on their load. In-row cooling units, chillers with water, cooling towers, immersion tanks and aisle containment. Hot/cold aisles matter. **CASUAL** shuts a hot rack down; **HARDCORE** corrupts data and burns parts.
- **Storage arrays with RAID** 0/1/5/6/10, hot spares and rebuilds, and **tape libraries** for cold archive.
- **SAN**: split storage into LUNs and give each terminal, bus or player access only to what it needs.
- **Autocrafting**: any crafting-table recipe with intermediates, plus furnaces and machines (also from other mods). **Processing Patterns** for any machine, with fluids in and out. A **Stock Keeper** keeps a set amount of each item in stock.
- **Fluids** stored on the same drives as items.
- **Production chain**: from raw ore to silicon wafers, EUV lithography and your own chips, with multiblock machines (arc furnace, cleanroom, cooling tower).
- **Cloud**: reach your network from any dimension, with latency and an FE cost. Wireless Terminal included.
- **Customers**: hosting contracts with an uptime SLA that pay every cycle. Outages cost money; a clean cycle forgives an earlier breach. Storage rental and burst customers with load spikes.
- **NOC display** with live charts and PUE, Jade and JEI support, an in-game manual, custom sounds and advancements.

![Hot and cold aisles](https://raw.githubusercontent.com/DarkGooden/datacenter/main/docs/wiki/images/screenshots/shot_hot_aisle.png)

## Your rules

Almost every number is in the config (`config/datacenter-common.toml`):

- `recipeMode`: **REALISTIC** (CPUs, RAM and drives come only from machines) or **SIMPLE** (crafting-table recipes).
- `difficulty`: **CASUAL** or **HARDCORE**.
- Heat, power, cooling, SLA and economy values, all documented on the [Configuration](https://github.com/DarkGooden/datacenter/wiki/EN-Configuration) page.

## Getting started

Read the [wiki](https://github.com/DarkGooden/datacenter/wiki) (English and Portuguese). The first page, *Getting Started*, takes you from a generator to a working terminal. The in-game manual and JEI show every recipe. There is also a printable catalogue of every block and item on each [release](https://github.com/DarkGooden/datacenter/releases).

## Modpacks

Two modpacks are built around it, with quests from the first generator to a full datacenter:

- **Uptime**: relaxed, with Create and Powah.
- **Uptime Advanced**: hardcore, with Mekanism, Immersive Engineering and other tech mods.

You can use it in your own modpack too. MIT license: use it, change it, ship it; keep the copyright notice.

## Status

**Beta.** The mod is tested in game on every release and the Uptime modpack has been through five playtests. Report bugs and ideas on the [issue tracker](https://github.com/DarkGooden/datacenter/issues).
```
