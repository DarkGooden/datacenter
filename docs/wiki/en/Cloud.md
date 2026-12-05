# Cloud (access across dimensions)

With the cloud you reach the network from anywhere, even from another dimension, without running fiber. In exchange there is **latency** and each action costs **FE**.

## Blocks

| Block / item | Function |
|---|---|
| **Cloud Gateway** | An edge router that connects to the network by fiber. It uses 40 FE/t and makes the network keep its chunks loaded. In the [SAN Console](SAN.md) it appears as the *Cloud Gateway* host. |
| **Cloud Terminal** | A Storage Terminal that talks to the gateway instead of the fiber. It can go anywhere, including the Nether or the End. |
| **Cloud Link Card** | Pairs terminals with a gateway. |
| **Wireless Terminal** | A Storage Terminal in your hand, linked to a gateway. See [below](#wireless-terminal). |

## Setup

1. Place a **Cloud Gateway** touching the network, a fiber cable or another network block.
2. In the **SAN Console**, *Hosts* tab, map to the *Cloud Gateway* the LUNs that cloud terminals should see. All terminals paired with that gateway see those LUNs.
3. Use a **Cloud Link Card** on the gateway: the card stores the dimension and position.
4. Use the card on each **Cloud Terminal**. A message confirms the pairing and the latency.
5. Click the terminal to open it: it works like a normal terminal, with storage, autocrafting and JEI +.

Clicking the gateway without a card tells you whether it is on an online network. If you click a cloud terminal that cannot reach the network, the message tells you whether it is not paired or the gateway is unreachable.

## Latency and cost

| | Same dimension | Other dimension |
|---|---|---|
| Wait per action | 6 ticks (0.3 s) | 20 ticks (1 s) |
| Cost per action | 200 FE | 200 FE |
| Grid refresh | every 0.8 s | every 1.5 s |

- **Actions that wait:** taking, inserting and requesting crafts are queued until the reply, with at most 32 pending actions.
- **No FE:** if the network has no power for the round trip, the action fails with a message.
- **Shift + click:** inserting items with Shift + click from the inventory waits and costs FE like the other actions.

## Wireless Terminal

![Wireless Terminal open in hand](../images/screenshots/gui_wireless.png)

A Storage Terminal you carry with you.

1. Use the **Wireless Terminal** on a **Cloud Gateway**: it links to that network (the tooltip shows where).
2. Use it in the air (right-click) to open the terminal, with storage, autocrafting, task queue and JEI.

| | Up to 64 blocks from the gateway | Farther or in another dimension |
|---|---|---|
| Wait per action | none | like the Cloud Terminal (0.3 s; 1 s in another dimension) |
| Cost per action | 20 FE | 200 FE |

- It sees the LUNs mapped to the gateway, like Cloud Terminals.
- Out of range it only works through the cloud if `throughCloud` is on (default); otherwise it says *Out of range*.
- It follows the [permissions](SAN.md#owner-and-members): only the owner and the network members can open it, and the menu closes if you stop being a member.
- The menu closes if you drop the terminal or if the gateway can no longer reach the network.

## Chunks

- **What stays loaded:** with a gateway connected, the controller keeps the chunks of **all network equipment** loaded (controller, racks, arrays, cables...), so the cloud terminal works with nobody nearby (`chunkLoad`). Removing the gateway or the controller releases them.
- **Recommendation:** keep the network compact: every chunk it passes through stays loaded.
- **Terminal in another dimension:** it loads by itself while you are near it.

## Configuration (`[cloud]`)

| Option | Default | Description |
|---|---|---|
| `latency` | 6 | Wait ticks per action in the same dimension |
| `dimensionLatency` | 20 | Wait ticks per action across dimensions |
| `operationCost` | 200 | FE per cloud terminal action |
| `gatewayUsage` | 40 | FE/t of each gateway |
| `chunkLoad` | `true` | A network with a Cloud Gateway keeps the chunks of all its equipment loaded |
