# Texts for the Modrinth and CurseForge pages

**Modrinth:** published on 2026-12-08 as [advanced-datacenter](https://modrinth.com/mod/advanced-datacenter) (project id `K1IMLVYd`), version 0.8.0 as beta, environment "client and server"; submitted for review the same day. **CurseForge:** not published yet.

Copy these into the project pages. The description is Markdown: Modrinth takes it as is; on CurseForge, pick the "Markdown" editor.

## Basic data

| Field | Value |
|---|---|
| Name | Advanced Datacenter |
| Slug | `advanced-datacenter` |
| Summary (Modrinth, max 256) | Build and run a real datacenter: server racks, drives, fiber, power, heat and cooling. Digital storage, autocrafting, chip fabrication, customers with SLAs and DataCoin mining. |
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

Upload in this order (from `docs/wiki/images/screenshots/`):

1. `shot_front_day.png`: The datacenter
2. `shot_close_night.png`: Racks at night
3. `gui_terminal.png`: Storage Terminal
4. `shot_hot_aisle.png`: Hot and cold aisles
5. `gui_san.png`: SAN Console
6. `shot_production.png`: Chip fabrication
7. `gui_craft.png`: Autocrafting
8. `gui_billing.png`: Customer contracts
9. `gui_crypto.png`: DataCoin mining
10. `shot_noc.png`: NOC display

## Description

```markdown
# Advanced Datacenter

**Digital storage, built like a real datacenter.**

Instead of channels, you manage **power, heat and reliability**. Fill server racks with 2U servers, give them CPUs, RAM and drives, wire everything with glowing fiber, keep it cool, and keep your customers happy.

![The datacenter](https://raw.githubusercontent.com/DarkGooden/datacenter/main/docs/wiki/images/screenshots/shot_front_day.png)

## Features

- **Server racks** with 8 servers each; every drive bay has its own LEDs. HDD, SSD and NVMe drives with different capacity, heat and power.
- **Servers with CPU, RAM and an OS**: storage, compute or hypervisor. ECC RAM protects against corruption, overclocking is faster and hotter.
- **Heat and cooling**: in-row cooling units, chillers, immersion tanks and aisle containment. Hot/cold aisles matter. **CASUAL** shuts a hot rack down; **HARDCORE** corrupts data and burns parts.
- **Storage arrays with RAID** 0/1/5/6/10, hot spares and rebuilds, and **tape libraries** for cold archive.
- **SAN**: split storage into LUNs and give each terminal, bus or player access only to what it needs.
- **Autocrafting**: any crafting-table recipe with intermediates, plus furnaces and machines (also from other mods). **Processing Patterns** for any machine, with fluids in and out.
- **Fluids** stored on the same drives as items.
- **Production chain**: from raw ore to silicon wafers, EUV lithography and your own chips.
- **Cloud**: reach your network from any dimension, with latency and an FE cost. Wireless Terminal included.
- **Customers**: hosting contracts with an uptime SLA that pay every cycle. Outages cost money. Storage rental and burst customers with load spikes.
- **DataCoin**: mine with your GPUs (halvings included), keep coins in wallets, trade on a market whose price moves, buy parts in the shop or rent cloud cores.
- **NOC display** with live charts and PUE, Jade and JEI support, an in-game manual, custom sounds and advancements.

## Getting started

Read the [wiki](https://github.com/DarkGooden/datacenter/wiki) (English and Portuguese). The first page, *Getting Started*, takes you from a generator to a working terminal.

## Modpacks

Yes. MIT license: use it, change it, ship it; keep the copyright notice.
```
