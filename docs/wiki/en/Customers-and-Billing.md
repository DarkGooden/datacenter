# Customers and billing

A datacenter exists to serve customers. With **hosting contracts** and a **Billing Console**, your network rents CPU cores or storage to customers who pay in emeralds, as long as the service meets the **SLA** (*Service Level Agreement*, the promised availability).

![Billing Console with a contract](../images/screenshots/gui_billing.png)

## Contracts

| Contract | Rented cores | SLA | Payment per cycle |
|---|---|---|---|
| **Basic Hosting Contract** | 8 | 95 % | 2 emeralds |
| **Business Hosting Contract** | 32 | 99 % | 8 emeralds |
| **Enterprise Hosting Contract** | 128 | 99.9 % | 32 emeralds |
| **Burst Hosting Contract** | 16, and 64 during a spike | 97 % | 12 emeralds |
| **Storage Rental Contract** | none: rents 262,144 items of free space | 99 % | 8 emeralds |

- **Recipes:** 1 paper, an ink sac, a feather and the customer's down payment.
  - Basic: + 1 emerald.
  - Business: + 1 gold ingot and 2 emeralds.
  - Enterprise: + 1 diamond and 1 block of emerald.
  - Burst: + 1 redstone and 2 emeralds.
  - Storage: + 1 chest and 1 emerald.

**Load spikes:** the burst customer has, on average every **5 minutes** (`contractBurstEvery`), a spike of **1 minute** (`contractBurstLength`). During the spike it needs **48 more cores** (`contractBurstSpikeCores`). The contract's tooltip shows how long until the spike ends. Leave spare cores or the spike counts as downtime.

**Storage rental:** the network must keep the rented space free, counting drives, storage arrays and tape libraries (1000 mB of fluid counts as 1 item). It is the space of two NVMe drives (`contractStorageItems`).
- **Billing cycle:** 20 minutes (`contractCycle`, 1200 s), one Minecraft day.

## Billing Console

Connect it to the network, like a terminal, and put up to **9 contracts** in it (click to open).

Every second, the console checks whether the **service is up**:

1. the network is **online**, with power and no controller conflict;
2. the compute nodes and hypervisors have **enough cores** for all the network's contracts added together, including load spikes;
3. the storage has the **free space** that the storage contracts rent;
4. **no rack or storage array is in a critical state**.

A console disconnected from the network counts as service down.

At the end of each cycle, the customer pays:

- **SLA met:** the full payment.
- **SLA missed:** only half (`contractPenalty`), and the contract adds a **breach**.
  - After **3 breaches** (`contractBreaches`), the customer **cancels**: the contract stops paying and stops reserving cores.
  - Each **clean** cycle wipes one earlier breach (`contractForgive`): a single outage does not doom the contract, but breaches in a row do.

The emeralds go into the autocrafting LUNs; you can trade them for [DataCoin](DataCoin.md) at a Crypto Console. If the network is full or offline, they stay **owed** and come in when there is room.

Hover over a contract to see:

- the cycle progress and the uptime so far;
- the result of the last cycle (✔ paid or ✘ SLA missed);
- the total paid and owed;
- the SLA breaches.

## Reserved cores

The cores rented by contracts are **reserved**: autocrafting only uses the rest (see [Autocrafting](Autocrafting.md#requirements)).

- For example, on a network with 48 compute cores and a Business contract, 16 cores are left: 2 crafts per tick.
- GPUs are not rented and keep adding crafts.

## Tips

- **An SLA of 99.9 %** means just over 1 second of downtime per cycle. A critical rack or a power cut of a few seconds is enough to miss the cycle.
- **Batteries** ([Energy](Energy.md)) keep the network up when the generator fails.
- **Cooling with headroom** (chillers, immersion, [aisle containment](Heat-and-Cooling.md#aisle-containment)) prevents critical racks.
- **HARDCORE mode** changes nothing for contracts: a critical rack counts as service down, whether it shuts down or keeps corrupting drives.

## End goal: Exascale Mainframe

The **Exascale Mainframe** is the end of a datacenter's game. It takes 4 racks, 2 extreme CPUs, 2 Pro GPUs and a netherite ingot (the recipe is in [Recipes](Recipes.md)).

1. Wire it to the network with fiber. It goes **online** (light and blue LEDs) when the network has the cores the contracts reserve **plus 256 more**. That gives the **Exascale** advancement.
2. Then keep **3 Enterprise contracts** running, with the service up, for **a whole day in a row** (20 minutes). One second down (network offline, too few cores, a critical rack or array, or the Mainframe short of cores) starts the count over.
3. When it reaches the whole day, players within 128 blocks get the **Five Nines, For Real** advancement. In the Uptime modpacks the final quest gives the **Uptime Award**, a trophy that cannot be crafted.

Click the Mainframe to see its status: online or not, cores, Enterprise contracts, the count and the best time. The options are under `[mainframe]` in [Configuration](Configuration.md#mainframe).

## Options

See `[contracts]` in [Configuration](Configuration.md#contracts): the cycle, the penalty, the breaches before cancellation, the currency item and, for each contract, cores, SLA and payment.
