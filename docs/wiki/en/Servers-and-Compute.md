# Servers and compute

Servers are **bare metal**: they arrive empty, with no motherboard and no operating system. You must build them part by part and install an OS from a USB stick. The OS decides the role of each server.

![Server setup](../images/screenshots/gui_server.png)

## Chassis

| Chassis | Data bays | PCIe slots | Heat |
|---|---|---|---|
| **1U Server** | 2 | 0 | ×1.3 (little room for airflow) |
| **2U Server** | 4 | 1 | ×1.0 |
| **4U Server** | 8 | 2 | ×0.8 |

Each chassis takes one rack slot. Bays and slots the chassis does not have show on the screen as **blanking plates**.

## Motherboard

| Board | CPU sockets | DIMM slots |
|---|---|---|
| **Single-Socket Motherboard** | 1 | 4 |
| **Dual-Socket Motherboard** | 2 | 8 |

The board goes in first and enables the sockets and the memory slots. It only comes out after you remove the CPUs and the RAM.

## Building and installing a server

1. Put a chassis in a rack slot and click the **⚙** below the slot.
2. Add the **motherboard**, then the **CPUs** and the **RAM**.
   - No board: *"No motherboard"*.
   - No CPU: *"No CPU in a socket"*.
   - No RAM: *"No RAM: POST failed"*.
3. Put a **blank drive** (HDD, SSD or NVMe) in the **boot** slot. It sits under the **OS** label, with a blue border. This drive does not store items: it is where the system lives.
4. Put **install media** (a USB stick) in the slot next to it and press **Install OS**. The rack must be powered.
   - The install takes **20 s** (`osInstallSeconds`) and uses an extra **30 FE/t**.
   - Removing a part halfway cancels the install.
5. At the end you hear a beep and the state changes to **Running · … OS**. The boot drive now holds the OS (hover over it to see it), and the USB stick can install more servers.

To change a server's role, install another OS over it. A server with no OS is powered on, heats up and uses energy, but **does nothing**.

When you take a server out of the rack, it keeps everything inside it: board, CPUs, RAM, drives with the items, and the boot drive with the OS.

**LEDs on the rack:**
- **Orange:** server without enough hardware or without an OS; the bays stay dark.
- **Magenta:** server overclocked.
- **Empty drive caddies:** server with no data drives (it is a **compute node**).

## Operating systems

| Install media | Role | What it gives the network |
|---|---|---|
| **Compute OS** | compute node | CPU, RAM and GPUs for autocrafting and the cache. It does **not** export its data drives. |
| **Storage OS** | storage node | serves its **data drives** to the network. The CPUs only do I/O. |
| **Hypervisor** | both | drives and compute, but only **75 %** of the cores, RAM and GPUs (`hypervisorEfficiency`), because of virtualization overhead |

The cores of **all** powered servers, whatever their OS, count toward the **I/O budget** (items per tick the network moves). Only compute nodes and hypervisors count for autocrafting.

## CPU — speed

| CPU | Cores | Heat | Energy |
|---|---|---|---|
| 8-Core CPU | 8 | x1 | x1 |
| 16-Core CPU | 16 | x2 | x2 |
| 64-Core CPU | 64 | x5 | x4 |

- The network has an **item budget per tick** = cores of all powered servers × `itemsPerCore` (16). With one 8-core CPU it moves 128 items/tick. Dumping your whole inventory into a weak network takes a few ticks; with many cores it is instant.
- **With no powered server, the network moves nothing** (the terminal shows *NO SERVERS*).
- Autocrafting does `compute cores / 8` crafts per tick.
- A CPU in a second socket only counts with a dual-socket board.
- The CPU is the part that heats the most: `cpuHeat` (0.006) × the tier factor per CPU.

## RAM — cache, sessions and jobs

| RAM | GB | ECC |
|---|---|---|
| 16 GB RAM | 16 | — |
| 64 GB RAM | 64 | — |
| 16 GB ECC RAM | 16 | ✔ |
| 64 GB ECC RAM | 64 | ✔ |

The RAM of compute nodes and hypervisors adds up and is used for:

- **Cache**: recently used item types (LRU, `0.5` types per GB) stay in RAM. Storing/taking a cached item costs **¼ of the energy** and **does not heat the drives**. The NOC shows the cache hit rate.
- **Sessions**: each `16 GB` serves one terminal at full speed. Extra terminals become **busy** (they refresh every 3 s and show *Busy: add RAM*).
- **Crafting jobs**: a job can involve up to `256` items per GB. See [Autocrafting](Autocrafting.md).
- **ECC**: in HARDCORE, a server where **all** the RAM is ECC never corrupts its drives.

## GPU — parallel crafting

| GPU | Extra crafts/tick | Heat | Energy |
|---|---|---|---|
| GPU | +4 | x3 | x3 |
| Pro GPU | +16 | x8 | x8 |

The GPU goes in a PCIe slot (the 2U has 1, the 4U has 2, the 1U none) of a compute node or hypervisor and speeds up **only autocrafting** (it adds to the CPUs' crafts per tick). It is the part that heats the most — one Pro GPU alone makes almost as much heat as 8 HDD drives.

## RAID 1 (mirror)

On the server screen, **R1** turns on mirroring between the first two bays (for RAID 0/5/6/10 with up to 12 drives, use a [Storage Array](Storage-Array.md)):

- it needs **two drives of the same type**, with the second one **empty** (the first is copied onto it);
- the network sees **a single drive** (the capacity of one drive) and every write goes to both;
- if you remove a drive, the server keeps serving the data from the other one (**degraded**, orange indicator);
- put in an **empty drive of the same type** and it is **rebuilt automatically** in 1 s (green indicator);
- in **HARDCORE**, corruption of **one** drive is repaired by the mirror; only a failure of **both in the same second** loses items.

## Overclock

On the server screen, **OC** (overclock): **x1.5** throughput, but CPU heat and energy **x2**. In HARDCORE, if the rack goes critical, each overclocked CPU has a 2%/second chance to **burn out** (it disappears, with smoke).

## Heat of a full rack (default values)

| Rack | Heat/tick | Cooling units to stabilize |
|---|---|---|
| 8 servers, 1×8-core CPU + 16 GB + 2 HDD | 0.152 | 2 |
| 8 servers, 1×16-core CPU + 2×64 GB + 2 SSD | 0.17 | 3 |
| 8 servers, 2×64-core CPU overclocked + 2 NVMe | ~1.2 | impossible — goes critical |

See [Heat and cooling](Heat-and-Cooling.md).
