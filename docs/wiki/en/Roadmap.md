# Roadmap

## ✅ v0.1 — MVP
- Server Rack with 4 bays, glass door, animated LEDs (BER)
- HDD / SSD / NVMe drives (data components)
- Network Controller with FE, network discovery, controller conflict
- Storage Terminal with search, scroll, click actions
- Fiber Optic Cable with glow
- Heat, throttling, critical state, fans, CASUAL/HARDCORE mode
- In-game config, EN/PT translations, recipes
- Automated server tests and screenshots

## ✅ v0.2 — Real datacenter look
- 2-block rack (42U style) with 8 slots, 2U servers, per-bay LEDs, blanking panels
- Modular switch, KVM console, in-row cooling unit, UPS, OM4 fiber

## 🚧 v0.3 — Compute
- [x] 2U servers with CPU, RAM and drives; own GUI
- [x] CPU = network throughput and crafting speed
- [x] RAM = cache, terminal sessions, job size
- [x] Autocrafting with recursive planning
- [x] Overclock and ECC RAM
- [x] NOC Display with live graphs
- [x] GPUs in the PCIe slot (parallel crafting)
- [x] Import/export modules with filter
- [x] Furnaces in autocrafting (Machine Interface)
- [x] Blast furnace and smoker in autocrafting
- [x] Machines from other mods in autocrafting (and this mod's machines)

## 🚧 v0.4 — Reliability
- [x] Per-server RAID 1 (mirror, automatic rebuild, protection in hardcore)
- [x] Tape Library (cold archive, LTO cartridges)
- [x] Sorting in the terminal (quantity, name, mod) and `@mod` search
- [x] Storage Array: 12-drive shelf with RAID 0/1/5/6/10, hot spares and rebuild
- [x] JEI: categories for the 11 machines, catalysts and info pages (multiblocks, SAN, OS)
- [x] JEI: the + button in the terminal requests autocrafting of the recipe

## 🚧 v0.5 — Real datacenter (GregTech-style)
- [x] Ores, alloys and metal forms with `c:` tags (tin, silver, bauxite, bronze, steel, electrum, solder)
- [x] FE machines and three multiblocks (arc furnace, crystal puller, lithography cleanroom)
- [x] Chip fabrication: wafers, photomasks, etching, dies, quality binning (DUV/EUV)
- [x] Own power: combustion generator, copper cables, battery bank (UPS)
- [x] SIMPLE / REALISTIC recipe mode
- [x] Bare-metal servers: 1U/2U/4U chassis, single/dual socket motherboards
- [x] Operating system: installation from media, roles (compute, storage, hypervisor)
- [x] SAN: named volumes (LUNs), required mapping to terminals, modules and autocrafting

## 🔭 Later
- [x] Water-cooled chiller
- [x] Backup generator and UPS runtime
- [x] Cooling tower (multiblock) and immersion cooling

## ✅ v0.6 — Advanced Datacenter
- [x] Mod name: **Advanced Datacenter** (internal id `datacenter`), author ZetrixPT
- [x] Hot/cold aisle: in-row unit orientation and hot air recirculation
- [x] PUE metric on the NOC Display and the controller
- [x] Cloud: Cloud Gateway, Cloud Terminal (any dimension, with latency and FE cost), Link Card
- [x] Autocrafting with this mod's machines and other mods' machines (`craftMachines`)

## ✅ v0.6.1 — Reliability and integration
- [x] No storage inside storage; autocrafting does not use up special items
- [x] Non-blocking autocrafting queue; stuck jobs removed
- [x] Cloud: chunks of the whole network with their own tickets
- [x] Performance: equipment per tick, terminal sends only differences
- [x] **Access Port**: the network as an inventory for pipes and hoppers from other mods
- [x] Job queue in the terminal: cancel a single job (and `/datacenter cancel`)
- [x] Module filters: blacklist, by tag and "keep N in stock"
- [x] Multiplayer permissions: network owner and members (Access tab of the SAN Console)

## ✅ v0.7 — Automation
- [x] MIT license
- [x] Network scanned only when it changes; autocrafting in its own class
- [x] **Wireless Terminal**: direct near the gateway, through the cloud further away
- [x] **Redstone**: Level Emitter and signal-controlled modules
- [x] **Stock Keeper**: "keep in stock" autocrafting
- [x] **Jade**: network status when looking at blocks
- [x] **Fluids in the network**: stored in drives, arrays and tapes (1 bucket = 1 item), buckets in the terminal, modules and Access Port
- [x] **Custom sounds** (network on/off, job done, rebuild done, alarm), **advancements** (12) and the in-game **Datacenter Manual**
- [x] **Aisle containment**: Containment Panels over the cold and the hot aisle, +25 % air cooling each
- [x] **Customers**: hosting contracts with SLA, Billing Console and payment in emeralds
- [x] **Processing patterns**: player-defined machine recipes, with fluids, in a Pattern Provider

## ✅ v0.8 — Economy
- [x] **DataCoin**: mining with GPUs (halving, more heat), network balance and coin as an item
- [x] **Wallet** with an owner; market with a floating price against emeralds; component shop
- [x] Patterns with **fluid outputs**; the planner makes missing fluids
- [x] New customers: **storage rental** and **burst hosting** with load spikes
- [x] New advancements, Jade for the consoles, mining GPUs can burn out in HARDCORE
- [x] More uses for DataCoin: **cloud rental** (temporary cores)

## ✅ v0.11 — Operations
- [x] **Incident tickets**: heat waves, generator trips, failed power supplies and cut fibre, with a deadline
- [x] **Company**: Garage, Colocation and Hyperscaler stages by revenue; Enterprise only from Colocation (optional)
- [x] **Hardware Supplier**: a parts shop in emeralds, with more offers at each stage
- [x] **Leaderboard** between companies (`/sla top`, scoreboard) and seasons
- [x] **Ambient temperature** per dimension: datacenters on the Moon and in orbit cool for free

## ✅ Public release (beta)
- [x] Public repository, GitHub wiki (Portuguese and English)
- [x] CurseForge: approved since 0.9.0 (2026-12-20); the Modrinth project was deleted on 2026-12-22
- [x] [Uptime and Uptime Advanced](https://github.com/DarkGooden/uptime) modpacks built around the mod

## 🔭 Ideas
- [ ] Feedback from beta players (Issues) and balance tuning
