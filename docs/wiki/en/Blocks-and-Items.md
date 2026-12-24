# Blocks and items

![Gallery](../images/gallery.png)

![Equipment](../images/screenshots/shot_equipment.png)

![Hot aisle with cooling units](../images/screenshots/shot_hot_aisle.png)

## Blocks

### Server Rack
<img src="../images/items/server_rack_large.png" width="200" align="right">

The heart of the storage, built to look like a **real server cabinet** (42U style): **2 blocks tall**, black steel frame, punched mounting rails, a switch on top, a smoked glass door at the front and a perforated door at the back.

- **8 slots for 2U Servers** (each with CPU, RAM and 2 drives — see [Servers and compute](Servers-and-Compute.md)). The look of each server depends on its first drive:
  - HDD → server with 8 silver 3.5" bays;
  - SSD → server with 7 2.5" bays with blue latches;
  - NVMe → server with 10 U.2 bays with purple latches.
  - Empty slot → blanking panel, like in a real rack.
- **LED per bay**: solid green = online, blinking = read/write, orange = throttled, blinking red = critical, off = no network.
- **Health LED** on the left ear of each server: blue = ok. The switch on top blinks its link lights when the network is online.
- **Glass door**: sneak + use with an empty hand (on either half). Opens both halves together.
- Placed like a door: needs 2 free blocks. Breaking either half breaks the whole rack.
- Cables and fans connect to **either half**.
- Generates heat based on the installed drives. See [Heat](Heat-and-Cooling.md).
- Breaking the rack drops the drives with the items inside them.

![Rack GUI](../images/screenshots/gui_rack.png)

### Network Controller
<img src="../images/items/controller.png" width="96" align="right">

Looks like a real **modular switch/controller**: a fan tray, 5 line cards with ports and blinking link lights (when online), and 4 power supplies. It has a front (it faces you when placed). It powers and manages the network. It stores FE (200K by default), searches for connected racks and terminals every second and runs all storage operations. It lights up when online. **Clicking** it shows: status, number of racks, used storage, energy and usage.

### Storage Terminal
<img src="../images/items/terminal.png" width="96" align="right">

A **KVM console**: a monitor on a stand (the screen glows and shows the interface) and a keyboard in front. It is not a full block. The interface to view, store and take items from the network. See [Getting started](Getting-Started.md#5-use-the-terminal) for the controls.

![Terminal](../images/screenshots/gui_terminal.png)

### Fiber Optic Cable
<img src="../images/items/fiber_cable.png" width="96" align="right">

**Aqua OM4** fiber cable (the datacenter standard), thin (2 px) and with printed markings; it glows slightly in the dark. The icon is a coiled patch cable with LC connectors. It connects network blocks. It connects automatically to racks, terminals, controllers and other cables. It does not carry energy.

### In-Row Cooling Unit
<img src="../images/items/cooling_fan.png" width="96" align="right">

A precision cooling unit (like the ones that sit between/behind racks): white box, panel with LCD and LEDs, perforated door with the fans spinning behind it. It cools every rack it touches (any face of either half — up to 10 per rack). Each unit removes 0.05 °C/tick by default. The realistic spot is **behind** the racks (hot aisle).

### NOC Display
<img src="../images/items/noc_display.png" width="96" align="right">

A wall screen for the "operations center": it connects to the network like a terminal and shows **live** status, energy, storage, CPU load, RAM and cache hit rate, racks/servers, usage, crafting jobs, and history graphs of CPU load and maximum temperature (40 s). Place it against a wall (the screen faces you).

![NOC Display](../images/screenshots/shot_noc.png)

### Import / Export Modules, Access Port, Machine Interface
<img src="../images/items/import_bus.png" width="64" align="right"><img src="../images/items/access_port.png" width="64" align="right"><img src="../images/items/machine_interface.png" width="64" align="right">

The **Access Port** shows the network to pipes and hoppers from other mods as an inventory.

### Level Emitter, Stock Keeper
<img src="../images/items/level_emitter.png" width="64" align="right"><img src="../images/items/stock_keeper.png" width="64" align="right">

The **Level Emitter** gives a redstone signal based on the stock of an item; the **Stock Keeper** keeps items crafted up to an amount. See [Import, export and machines](Import-and-Export.md#level-emitter).

See [Import, export and machines](Import-and-Export.md).

### Containment Panel
<img src="../images/items/containment_panel.png" width="96" align="right">

Framed glass to close off aisles: placed over the cold or hot aisle, it gives +25 % air cooling to the racks and arrays on each contained side. See [Heat and cooling](Heat-and-Cooling.md#aisle-containment).

### Billing Console and contracts
<img src="../images/items/billing_console.png" width="96" align="right"><img src="../images/items/contract_enterprise.png" width="64" align="right">

The **Billing Console** holds up to 9 **hosting contracts** (Basic, Business, Enterprise, Burst and Storage Rental). Each contract rents CPU cores or free space and pays emeralds every cycle in which uptime meets the SLA. See [Customers and billing](Customers-and-Billing.md).

### Hardware Supplier
<img src="../images/items/hardware_supplier.png" width="96" align="right">

The **Hardware Supplier** sells parts for the emeralds your customers pay, with more offers as your company grows from Garage to Colocation and Hyperscaler. It needs no network. See [Company stages](Customers-and-Billing.md#company-stages).

### Exascale Mainframe and Uptime Award
<img src="../images/items/exascale_mainframe.png" width="96" align="right"><img src="../images/items/uptime_award.png" width="64" align="right">

The **Exascale Mainframe** is the end goal: a supercomputer that goes online with 256 extra cores and counts a whole day of five nines with 3 Enterprise contracts. The **Uptime Award** is the trophy. See [End goal](Customers-and-Billing.md#end-goal-exascale-mainframe).

### Crypto Console, DataCoin and Wallet

> Switched off in 0.9.0: back in a future version.

<img src="../images/items/crypto_console.png" width="96" align="right"><img src="../images/items/datacoin.png" width="64" align="right"><img src="../images/items/wallet.png" width="64" align="right">

The **Crypto Console** puts the network's GPUs to work mining **DataCoin** and shows the network balance. It also withdraws and deposits coins, trades them for emeralds and buys components in the shop. The **Wallet** stores DataCoin as a personal balance. See [DataCoin](DataCoin.md).

### Pattern Provider and Processing Pattern
<img src="../images/items/pattern_provider.png" width="96" align="right"><img src="../images/items/processing_pattern.png" width="64" align="right">

The **Processing Pattern** defines a machine recipe: items and fluids that go in, items that come out. The **Pattern Provider**, placed against the machine, lets autocrafting use it. See [Autocrafting](Autocrafting.md#processing-patterns).

### Water-Cooled Chiller
<img src="../images/items/chiller.png" width="96" align="right">

Cools every rack and storage array within 8 blocks, using FE and water (a water source next to it fills the tank). See [Heat and cooling](Heat-and-Cooling.md#water-cooled-chiller).

### Immersion tank and cooling tower
<img src="../images/items/immersion_tank.png" width="96" align="right">

The **Immersion Cooling Tank** strongly cools the racks and arrays it touches. The **Cooling Tower** is a 3×5×3 multiblock that doubles the nearby chillers and frees them from needing water. See [Heat and cooling](Heat-and-Cooling.md).

### Cloud Gateway, Cloud Terminal and Cloud Link Card
<img src="../images/items/cloud_gateway.png" width="96" align="right">

The **Cloud Gateway** publishes the network. The **Cloud Terminal** reaches it from anywhere, even from another dimension, with latency and an FE cost per action. The **Cloud Link Card** pairs the two. See [Cloud](Cloud.md).

### Wireless Terminal
<img src="../images/items/wireless_terminal.png" width="96" align="right">

A Storage Terminal in your hand. Use it on a Cloud Gateway to link it; then open it anywhere: directly within 64 blocks of the gateway, through the cloud when farther away. See [Cloud](Cloud.md#wireless-terminal).

### Datacenter Manual
<img src="../images/items/manual.png" width="96" align="right">

Craft it from a book and a Fiber Optic Cable; use it (right-click) to read.

With the **GuideME** mod installed (it comes with the Uptime modpacks), the Manual opens the **in-game guide**: 13 pages with 3D scenes you can turn with the mouse (the cold and hot aisles, the chiller, the multiblocks cut open). Hover over an item of the mod and press **G** to open its page. The modpacks' quests link to the right page. The guide is in English and Portuguese.

Without GuideME, the Manual opens the 17-page book: energy, network, servers, SAN, terminal, heat, storage, logistics, automation, cloud, multiplayer, chips, fluids, containment, customers and patterns.

![Datacenter Manual open](../images/screenshots/gui_manual.png)

### SAN Console
<img src="../images/items/san_console.png" width="96" align="right">

The SAN management appliance: it names the 8 volumes (LUNs), assigns each storage server, array and tape library to a LUN, and chooses the LUNs that each terminal, module and autocrafting can use. See [SAN](SAN.md).

### Storage Array
<img src="../images/items/storage_array.png" width="96" align="right">

A shelf of **12 drives** in a single **RAID 0, 1, 5, 6 or 10** volume, with hot spares, automatic rebuild and degraded mode. The LEDs of each drive show its state (blue: ok, amber: rebuilding, white: spare, red: problem). When broken, it keeps the drives and the data in the item. See [Storage Array](Storage-Array.md).

### Tape Library
<img src="../images/items/tape_library.png" width="96" align="right">

**Cold archive**: holds up to 6 **LTO cartridges** (1 048 576 items and 255 types each). It does not heat up and uses only 2 FE/t, but the robot only moves **4 items per tick** (80/s) when reading or writing. The network fills **the racks first** and only writes to tape when they are full; when taking items out it also tries the racks first. Items on tape show up in the terminal like any others. Cartridges do not fit in servers.

### Creative UPS
<img src="../images/items/creative_power.png" width="96" align="right">

A **tower UPS** with an LCD (full battery + lightning bolt) and a purple "creative" stripe. Creative only. It pushes infinite FE into all neighboring blocks. Useful for testing.

## Items

### Drives

| | Drive | Capacity | Types | Heat | Energy |
|---|---|---|---|---|---|
| <img src="../images/items/hdd_drive.png" width="48"> | **HDD** 3.5" | 8 192 items | 32 | x1.0 | x1.0 |
| <img src="../images/items/ssd_drive.png" width="48"> | **SSD** 2.5" | 32 768 items | 63 | x0.6 | x1.5 |
| <img src="../images/items/lto_tape.png" width="48"> | **LTO Tape** | 1 048 576 items | 255 | x0 | x0 |
| <img src="../images/items/nvme_drive.png" width="48"> | **NVMe** M.2 | 131 072 items | 63 | **x1.8** | x2.5 |

- The contents are stored in the item itself (you can carry full drives around).
- The bar under the icon shows how full it is (green → red).
- The tooltip shows items, types and the multipliers.
- You cannot store in the network an item that already holds data: a drive **with items**, a server with full drives, a broken Storage Array or library with data, or shulker boxes or bundles holding those items (this prevents infinite nested storage).

**Choosing:** the SSD is the balanced option; the NVMe has 4x the capacity of the SSD but heats up almost 3x more — it needs good cooling.

### Servers, motherboards, OS, CPUs and RAM

| | Item | |
|---|---|---|
| <img src="../images/items/server_1u.png" width="48"> | **1U Server** | 2 bays · no PCIe · heat ×1.3 |
| <img src="../images/items/server_2u.png" width="48"> | **2U Server** | 4 bays · 1 PCIe |
| <img src="../images/items/server_4u.png" width="48"> | **4U Server** | 8 bays · 2 PCIe · heat ×0.8 |
| <img src="../images/items/motherboard_single.png" width="48"> | **Single-Socket Motherboard** | 1 CPU · 4 DIMM |
| <img src="../images/items/motherboard_dual.png" width="48"> | **Dual-Socket Motherboard** | 2 CPU · 8 DIMM |
| <img src="../images/items/os_compute.png" width="48"> | **Install Media: Compute OS** | compute node |
| <img src="../images/items/os_storage.png" width="48"> | **Install Media: Storage OS** | storage node |
| <img src="../images/items/os_hypervisor.png" width="48"> | **Install Media: Hypervisor** | both, at 75 % |
| <img src="../images/items/cpu_basic.png" width="48"> | **8-Core CPU** | heat x1 |
| <img src="../images/items/cpu_pro.png" width="48"> | **16-Core CPU** | heat x2 |
| <img src="../images/items/cpu_extreme.png" width="48"> | **64-Core CPU** | heat x5 |
| <img src="../images/items/ram_16gb.png" width="48"> | **16 GB RAM** | |
| <img src="../images/items/ram_64gb.png" width="48"> | **64 GB RAM** | |
| <img src="../images/items/ram_16gb_ecc.png" width="48"> | **16 GB ECC RAM** | protects against corruption (hardcore) |
| <img src="../images/items/ram_64gb_ecc.png" width="48"> | **64 GB ECC RAM** | protects against corruption (hardcore) |
| <img src="../images/items/gpu_basic.png" width="48"> | **GPU** | +4 crafts/tick |
| <img src="../images/items/gpu_pro.png" width="48"> | **Pro GPU** | +16 crafts/tick |

Details in [Servers and compute](Servers-and-Compute.md).

### Production

Machines, multiblocks, power, ores, alloys and the intermediate chips are covered in [Production](Production.md), [Multiblocks](Multiblocks.md) and [Chip fabrication](Chip-Fabrication.md).

![Production](../images/gallery_production.png)

### Circuit Board
<img src="../images/items/circuit_board.png" width="64" align="right">

A base component used in almost every recipe.
