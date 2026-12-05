# SAN: volumes and mapping

In a real datacenter, a drive does not show up on every computer. Storage is organized in a **SAN** (*Storage Area Network*): drives form **volumes** (LUNs), and each server only sees the volumes the administrator **assigns** to it.

The Datacenter works the same way:

1. **Assign:** each storage device belongs to one **LUN** (0 to 7) or to none.
2. **Map:** each **host** (terminal, import/export module, autocrafting engine) has a list of the LUNs it can use.
3. **Isolate:** a host only sees, stores and takes items in its own LUNs.

![SAN Console](../images/screenshots/gui_san.png)

> ⚠️ With `requireMapping = true` (the default), **a new device is not in any volume** and **a new terminal has no LUN**. Until you map them in a SAN Console, the terminal stays empty and shows *"No SAN volume mapped to this terminal"*. To play without SAN, set `requireMapping = false` in the [configuration](Configuration.md#san).

## Devices (storage)

| Device | Granularity |
|---|---|
| **Server** with Storage OS or Hypervisor | each server in the rack has its own LUN (all of that server's data drives) |
| **Storage Array** | the whole RAID volume |
| **Tape Library** | all the tapes |

Servers with Compute OS do not appear in the list, because they do not export drives (see [Servers and compute](Servers-and-Compute.md#operating-systems)). Removing a server from the rack clears that slot's assignment: the next server that goes in must be assigned again.

## Hosts

| Host | What the mapping decides |
|---|---|
| **Storage Terminal** | what the player sees and where items are stored |
| **Import Module** | where imported items go |
| **Export Module** | where exported items come from |
| **Access Port** | what pipes and hoppers from other mods can insert and extract |
| **Level Emitter** | which items it counts for the redstone signal |
| **Autocrafting engine** (the controller) | where it looks for ingredients and stores results (including furnace results); the Stock Keeper counts stock here |

A host with several LUNs sees them all together, as a single volume. Inside those LUNs, the network still prefers hot storage (racks and arrays) and only then uses tapes.

## SAN Console

A network block (it connects like a terminal) with four tabs:

- **Volumes:**
  - Shows the 8 LUNs with their color, name, usage, number of devices and number of hosts.
  - Click the name to change it (for example *Production*, *Archive*, *Backups*) and press Enter to save.
- **Storage:**
  - Lists every storage server, array and library on the network, with position and usage.
  - The button on the right picks the LUN: left-click for the next one, right-click for the previous one.
  - **—** means no volume: the device is invisible to everyone.
- **Hosts:**
  - Lists the terminals, the modules and the autocrafting engine.
  - The 8 colored squares on the right turn each LUN on and off for that host.
- **Access:** the network's owner and members (see [Owner and members](#owner-and-members)).

![Hosts](../images/screenshots/gui_san_hosts.png)

![Volumes](../images/screenshots/gui_san_volumes.png)

## Example layouts

| LUN | Name | Devices | Hosts |
|---|---|---|---|
| 0 | Production | NVMe RAID 10 arrays | base terminals, autocrafting, machine imports |
| 1 | Archive | 4U servers with HDDs | warehouse terminal, export to the furnaces |
| 2 | Tape vault | tape library | admin terminal only |
| 7 | Quarantine | a separate array | none (what is there stays untouched) |

- **Isolate autocrafting:** if the autocrafting engine does not have the "vault" LUN, it never spends the diamonds you keep there.
- **Separate players:** among the members of a network, each one can have their own terminal with their own LUN.

## Owner and members

![Access tab: owner and three members](../images/screenshots/gui_san_access.png)

On a multiplayer server, each network has an **owner**: the player who placed the controller. The owner adds **members** in the **Access** tab of the SAN Console: type the player's name and press **Add** (or Enter). The **✖** next to a member removes them. Up to 32 members per network.

Anyone who is neither the owner nor a member **cannot**:
- open any network block (terminals, racks, arrays, libraries, modules, consoles, access port, controller);
- break network blocks;
- connect blocks to the network (cables, terminals, modules, another controller), so they cannot take items out with their own module or access port.

When they try, they see *This network belongs to X: ask to be added as a member*.

- Members use the network like the owner, but only the owner adds and removes members.
- **Operators** (permission level 2) always get through.
- Clicking the controller shows the owner and the number of members.
- **Networks with no owner** (built before 0.6.1 or placed by command) are open to everyone until someone presses **Claim** in the Access tab.
- Machines from other mods that act as players (*fake players*) are not members: they cannot use or break the network.
- It does not protect against explosions or blocks pushed by pistons: use a land-claim mod for that.
- Turn it all off with `networkSecurity = false` in the [configuration](Configuration.md).

Admin commands (level 2):

```
/datacenter owner <controller x y z> <player>|none
/datacenter members <controller x y z> [add <player> | remove <name>]
```

## Cloud Gateway

A [Cloud Gateway](Cloud.md) appears in *Hosts* as **Cloud Gateway**. The LUNs mapped to it are the ones that **all Cloud Terminals** paired with that gateway see.
