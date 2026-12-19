# DataCoin

> **Switched off in 0.9.0.** The Crypto Console, DataCoin and the Wallet are out for now and come back in a future version. This page describes how they worked in 0.8.

**DataCoin** (DC) is the datacenter's currency. You mine it with the network's **GPUs** and spend it in the Crypto Console's **shop** or on **renting cloud cores**. You can also trade it with other players or sell it for emeralds.

The coin exists in two places:

- as the **network balance**, stored in the controller, with three decimal places (12.345 DC);
- as an **item**, the DataCoin, which goes into the drives like any other item and can be traded by hand.

There is also the **Wallet**, an item that holds DataCoin as a personal balance.

![Crypto Console](../images/screenshots/gui_crypto.png)

## Crypto Console

Connect it to the network, like a terminal, and open it (right-click). All consoles on a network show the same balance and the same mining, because those belong to the controller.

| Part of the screen | What it does |
|---|---|
| **Mining** (− / +) | Share of the compute GPUs that mine: 0, 25, 50, 75 or 100 % |
| Blue line | Mining power (H/s) and how much it earns per minute |
| **Balance** | The network's DataCoin |
| **Cloud** | Rents CPU cores in the cloud with DataCoin (see below); while a rental is running, the button shows the time left, in green |
| **1 DC = …** | Market price, in emeralds, and the change since the last step (▲ / ▼) |
| **Take 1 / Take 10** | Moves coins from the balance into the network, as DataCoin items |
| **Deposit** | Moves the DataCoin items in the network into the balance |
| **Sell / Buy** | Trades balance for emeralds in the network and back, at the market price |
| **Wallet slot**, **→ Wallet**, **← Wallet** | Pays 10 DC into the wallet; moves the whole wallet into the balance (owner only) |
| **Shop** | Click an offer to buy one unit, which goes into the network |

Items and emeralds go in and out through the autocrafting LUNs (see [SAN](SAN.md)).

## Mining

1. Mining GPUs must be in servers with **Compute OS** or **Hypervisor** (as for autocrafting).
2. Each GPU gives **hashes**:
   - GPU: 1 hash;
   - Pro GPU: 4 hashes;
   - on a Hypervisor, 75 % of that; with overclock, 1.5×.
3. Each hash mines **0.001 DC per second** (`cryptoReward`), which is 3.6 DC per hour.

**Halving:** the reward drops to **half** every **1000 DC** mined in the whole world (`cryptoHalving`), counting all networks and all players. Early miners earn more. The screen shows `½^n` after the first halving.

**The cost:**
- Mining GPUs **leave autocrafting**: at 50 %, only half of the GPUs add crafts.
- Mining GPUs **run hotter and use more power**: up to 1.5× with mining at 100 % (`cryptoMiningHeat`). A rack with many mining GPUs needs serious [cooling](Heat-and-Cooling.md).
- When the network is offline or a rack is critical, the GPUs in that rack stop and do not mine.
- **HARDCORE:** in a critical rack, each mining GPU can **burn out** (it disappears). The chance per second is `cpuBurnChance` × the mining share: 2 % with mining at 100 %.

## Market

- The price starts at **2 emeralds** (`cryptoBasePrice`).
- Every **5 minutes** (`cryptoPriceInterval`) it takes a random step (`cryptoVolatility`) and tends to drift back to the base price.
- It always stays between 1/8 and 8× the base price.
- The price is the same for the whole world.
- Selling pays **5 % below** the price and buying costs **5 % above** it (`cryptoSpread`).
  - Example, with the price at 2: selling 10 DC gives 19 emeralds; buying 10 DC costs 21.
- The currency is the same as for [customer contracts](Customers-and-Billing.md) (`contractCurrency`). Customers pay in emeralds and the market converts them into DataCoin.

## Shop

By default, the console's shop sells:

| Item | Price |
|---|---|
| GPU | 8 DC |
| Pro GPU | 40 DC |
| 64-Core CPU | 30 DC |
| 64 GB ECC RAM | 16 DC |
| NVMe Drive | 10 DC |
| EUV Projection Optics | 120 DC |
| Diamond | 3 DC |
| Netherite Ingot | 25 DC |

Change the list in `cryptoShop` (up to 9 offers, `item=price`).

## Cloud rental

The **Cloud** button pays **5 DC** (`cryptoCloudPrice`) and gives the network **64 more CPU cores** (`cryptoCloudCores`) for **10 minutes** (`cryptoCloudMinutes`).

- Cloud cores count like the cores of compute nodes: they speed up autocrafting and keep [customer contracts](Customers-and-Billing.md) running, for example during load spikes.
- Pressing again adds another 10 minutes, up to 6 rentals ahead (1 hour).
- While a rental is running, the button shows the time left in green. You cannot rent while the network is offline.
- With `cryptoCloudPrice` = 0, the button does nothing.

## Wallet

The **Wallet** is made from 2 leather, a gold ingot and a redstone (shapeless).

- Use it (right-click) to become its **owner**. After that, using it shows the balance.
- **Anyone can pay** into a wallet: put it in the slot of a Crypto Console and press **→ Wallet**.
- **Only the owner** (or an operator) moves the wallet's balance into the network, with **← Wallet**.
- The balance stays on the item: the wallet can be stored, carried or left in a chest.

**To pay another player:**
- give them DataCoin items; or
- put their wallet in your console and pay into it.

## Admin command

`/datacenter crypto <console> <operation> [n]`, with permission level 2. It does the same as the buttons of the given console:

| Operation | What it does |
|---|---|
| `balance` | Shows the balance |
| `grant` | Gives n DC to the network |
| `share` | Sets mining to n quarters of the GPUs (0–4) |
| `withdraw`, `deposit`, `sell`, `buy` | The Take, Deposit, Sell and Buy buttons, with n coins |
| `towallet`, `fromwallet` | The wallet buttons |
| `shop` | Buys offer number n (the first is 0) |
| `cloud` | The Cloud button |

It returns the network balance in thousandths of a DC.

## Options

See `[crypto]` in [Configuration](Configuration.md#crypto).
