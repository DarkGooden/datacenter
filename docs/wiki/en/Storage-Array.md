# Storage Array (RAID)

<img src="../images/items/storage_array.png" width="96" align="right">

The **Storage Array** is a drive shelf like the ones in real server rooms: **12 drive bays** that together form **a single RAID volume**. The network sees the array as one big drive. You choose the RAID level, and each level has the same pros and cons as in real life.

![Storage arrays](../images/screenshots/shot_array.png)

## Building an array

1. Connect the Storage Array to the network: place it against a cable or another network block. Two arrays touching each other are also connected.
2. Put **blank drives** (HDD, SSD or NVMe) in the bays. Drives with items do not fit, because the volume's data is stored in the array, not on the drives.
3. Click the level button (for example **RAID 5**) to choose the level.

While the volume is **empty**, the array is recreated every time you change the drives or the level, and every drive in the bays becomes a **member**. Once the volume holds data, the level is locked. To change the level, you must empty the array first.

If you mix drives of different types, each member counts with the capacity of the **smallest drive**, just like in real arrays.

## Levels

`n` is the number of member drives. Speed is counted in "drives": each drive moves `arrayItemsPerDrive` items per tick (16 by default).

| Level | Minimum drives | Usable space | Survives | Read | Write | Heat per write |
|---|---|---|---|---|---|---|
| **RAID 0** (stripe) | 2 | n drives | **0 failures**: one lost drive wipes everything | n | n | ×1 |
| **RAID 1** (mirror) | 2 | 1 drive | n−1 failures | n | 1 | ×2 |
| **RAID 5** (parity) | 3 | n−1 drives | 1 failure | n−1 | n/4 | ×2 |
| **RAID 6** (double parity) | 4 | n−2 drives | 2 failures | n−2 | n/6 | ×3 |
| **RAID 10** (striped mirrors) | 4 (even number) | n/2 drives | 1 per pair (up to n/2) | n | n/2 | ×2 |

- **RAID 0:** for speed and space. It has no protection at all.
- **RAID 5 and 6:** writes are slow, because of the parity *read-modify-write* penalty. With the array degraded, each read must rebuild the data from parity, so it heats twice as much.
- **RAID 10:** fast and safe, but uses half the space. The drives form pairs (1-2, 3-4, …). You only lose data if both drives of the same pair are gone.
- **RAID 10 with an odd number of drives:** the last drive is kept in reserve as a **hot spare**.

## States

| State | What it means |
|---|---|
| **Optimal** | All members are present. Blue status LED. |
| **Degraded** | Drives are missing, but still within what the level survives. The data is still accessible, but the array runs at **half speed**. Amber LED. |
| **Rebuilding** | A new drive is receiving the data (30 s by default, plus 20 FE/t). It counts as missing until it finishes. |
| **Failed** | More drives are missing than the level survives. The volume goes **offline**, but the data is **not lost** as long as you can put the original drives back. |
| **No array** | There are not enough drives yet for the chosen level. |

Each member drive records its array and its disk number: hover over it to see "RAID 5 array member · disk 3". So you can **take a drive out and put it back in any bay**, and it is recognized right away.

## Failed drives, hot spares and rebuilding

- **When a member is missing,** any **blank drive** in a free bay takes its place and starts **rebuilding** on its own. That drive must have **at least the capacity of the members**.
- **Hot spares:** blank drives you add after the array has data are kept in reserve (white LED). When a member fails, one of them takes over automatically.
- **Rebuilding:** only happens while the array is readable. A RAID 5 missing two drives does not rebuild. You must put back one of the original drives first.
- **Drive not usable here** (red LED): it belongs to another array or is too small. To clear it, put it in an empty array, or use it in a server: when something is written to a drive outside an array, its member mark goes away.

## Heat and hardcore

- **Heat:** the array heats up like a rack. It counts the heat of each drive, plus the extra heat of writes, which depends on the level. Cool it with cooling units placed against it (see [Heat and cooling](Heat-and-Cooling.md)).
- **CASUAL mode:** at critical temperature, the array shuts down.
- **HARDCORE mode:** at critical temperature, member drives **die** (they disappear from the bay), with the same chance per second as rack corruption.
  - As long as the level survives the failures, the array is only degraded.
  - **One failure too many destroys the whole volume.** A RAID 0 loses everything at the first drive that dies.

## Breaking the block

Breaking the Storage Array **loses nothing**. The block goes to your inventory with the drives and the data inside, like a shulker box.

## Racks or arrays?

| | Server Rack | Storage Array |
|---|---|---|
| Drives | 2 per server, each one is a volume | 12 in a single volume |
| Protection | RAID 1 per server, ECC RAM | RAID 0/1/5/6/10, hot spares |
| Compute | CPUs, RAM, GPU | None: it only stores items |
| Order in the network | Hot storage | Hot storage (after the racks) |

The network stores in the racks and arrays first. It only uses the [tape library](Blocks-and-Items.md#tape-library) when both are full.

## Screen

![Storage Array screen](../images/screenshots/gui_array.png)

- **Bar under each bay:**
  - green: member online
  - blinking amber: rebuilding
  - blue: hot spare
  - red: the drive is not usable here
- **On the right:** the level button, how many drives (and how many hold data), how many failures the array survives and the temperature.
- **At the bottom:** the state, usage, items and types.

Degraded array (one drive missing, no hot spare):

![Degraded array](../images/screenshots/gui_array_degraded.png)
