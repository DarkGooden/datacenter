# Getting started

To build a minimal network you need:

| Quantity | Item |
|---|---|
| 1 | Network Controller |
| 1 | Server Rack |
| 1+ | 2U Server |
| 1+ | Single-Socket Motherboard |
| 1+ | 8-Core CPU |
| 1+ | 16 GB RAM |
| 2+ | Drives (one boot drive + one data drive; HDD to start) |
| 1 | Install Media: Storage OS or Hypervisor |
| 1 | Storage Terminal |
| 1 | SAN Console |
| a few | Fiber Optic Cable |
| 1+ | In-Row Cooling Unit (recommended) |
| — | A source of FE: the mod's Combustion Generator, a generator from another mod, or the Creative UPS in creative mode |

> 📖 A **Datacenter Manual** (book + Fiber Optic Cable) sums all of this up in game. The mod's **advancements** (*Advanced Datacenter* tab) mark the next steps: servers, terminal, arrays, tapes, cooling, chips, cloud and automation.
>
> 🚨 There are also six **incident advancements**, hidden until they happen: a rack or array at critical temperature, the network out of power, a contract below its SLA, a customer who cancels, contracts that need more cores than the network has, and a drive added to an array with data that becomes a spare instead of more space. The network's owner, its members and anyone within 32 blocks get it. In the Uptime modpacks each one opens a quest that explains what went wrong and how to avoid it.

In **REALISTIC** recipe mode (the default), CPUs, RAM and drives come from the [production chains](Production.md). If you only want the storage, use `recipeMode = SIMPLE` and `requireMapping = false` in the [configuration](Configuration.md).

## 1. Power → Controller

Place the **Network Controller** and connect an FE power source to it: a **Combustion Generator** with **Copper Power Cables**, or a generator from any mod (Mekanism, Thermal, Powah, etc.). Fiber cables do **not** carry FE. See [Energy](Energy.md).

When it has enough power, the controller **lights up**. Click it to see the network status.

## 2. Connect the network

Connect the controller to the rack and the terminal with **Fiber Optic Cable**. Racks, terminals and the controller also pass the signal to each other when they touch, so you can put racks side by side.

> ⚠️ There can be only **one controller per network**. Two connected controllers conflict and the network shuts down.

> 💡 With **Jade** installed, looking at a network block shows whether it is online. The controller also shows the owner, the CPU load and the jobs.

![Jade looking at the controller](../images/screenshots/hud_jade_controller.png)

## 3. Servers in the rack

Place the **Server Rack** (it is 2 blocks tall) and click it. Put a **2U Server** in one of the 8 slots and click the **⚙** below it. In the server screen:

1. Insert the **motherboard**, **1 CPU** and **1 RAM**.
2. Put an **empty drive** in the boot slot (**OS**) and the **install media** next to it. Press **Install OS** and wait 20 s.
3. Put **data drives** in the bays below.

When the status changes to **Running · Storage OS**, the server serves its drives to the network. See [Servers and compute](Servers-and-Compute.md).

Drives store items **inside the item itself**. When you take out a server or break the rack, everything comes out with it.

Sneak + click (empty hand) opens and closes the **glass door**.

## 4. Map the storage (SAN)

Place a **SAN Console** connected to the network and open it:

1. In the **Storage** tab, press the server's **—** button to put it in **LUN 0**.
2. In the **Hosts** tab, turn on square **0** for your terminal and for the *autocrafting engine*.

Without this step, the terminal stays empty. See [SAN](SAN.md).

## 5. Use the terminal

Click the **Storage Terminal**:

| Action | Effect |
|---|---|
| Left-click an item | Takes a stack |
| Right-click an item | Takes half a stack |
| Shift + click an item | Sends a stack to your inventory |
| Click with an item in hand (over the grid) | Stores everything in your hand |
| Right-click with an item in hand | Stores 1 |
| Shift + click in your inventory | Stores that stack in the network |
| Mouse wheel | Scroll |

The search box filters by name. `@mod` filters by mod (e.g. `@minecraft iron`). The **#/A/@** button changes the sort order (quantity, name, mod). At the top you see the used space and types, on the right the network's cores and RAM, and at the bottom right the power. The **⚒** button opens [Autocrafting](Autocrafting.md).

### Fluids

The network stores **fluids** as well as items. In the terminal, a fluid shows as a drop in its color, with the amount in mB:

- **Pour**: with a full bucket (or tank) on the cursor, **right-click** the grid.
- **Fill**: with an empty bucket on the cursor, **click** the fluid.
- 1000 mB (one bucket) takes the space of 1 item in drives, arrays and tapes.
- To automate, use [modules or the Access Port](Import-and-Export.md#fluids).

## 6. Cool down

Every drive heats the rack. Put **In-Row Cooling Units** against the racks (any side, either half — behind the racks is the most realistic). See [Heat and cooling](Heat-and-Cooling.md).

![Racks with fans](../images/screenshots/shot_close_day.png)
