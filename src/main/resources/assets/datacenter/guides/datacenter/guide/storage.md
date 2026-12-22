---
navigation:
  title: "Storage"
  icon: storage_array
  parent: index.md
  position: 50
item_ids:
  - datacenter:storage_array
  - datacenter:hdd_drive
  - datacenter:ssd_drive
  - datacenter:nvme_drive
  - datacenter:tape_library
  - datacenter:lto_tape
  - datacenter:san_console
---

# Storage

Items live on **drives**. A server with the **storage OS** shares its data drives; a **Storage Array** is a cabinet of 12
bays made only for that.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:storage_array" x="0" y="0" z="0" p:facing="north" />
  <Block id="datacenter:storage_array" x="0" y="1" z="0" p:facing="north" />
  <Block id="datacenter:fiber_cable" x="1" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:server_rack" x="2" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="2" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:tape_library" x="3" y="0" z="0" p:facing="north" />
  <Block id="datacenter:san_console" x="4" y="0" z="0" p:facing="north" />
</GameScene>

**RAID in an array**

The array joins its drives into one **volume** and picks a RAID level. RAID5 needs at least **3 drives** and survives one
dying; the rest of the drives hold the data and the space of one goes to parity.

**Hot spares: the surprise**

A drive you put in an array **after it holds items** does not add space. It becomes a **hot spare** and takes over by
itself when another drive dies. To get more space, build **another array** and fill it before you start using it.

**Tape and SAN**

- A **Tape Library** with **LTO tapes** is slow and huge: good for what you hardly use.
- The **SAN Console** splits storage into volumes (LUNs) and decides who sees what.

**The terminal says "No SAN volume mapped"?** By default new storage and new terminals belong to no volume. Place a **SAN
Console**, assign each device to a LUN and map that LUN to the terminal. (The Uptime pack turns this off.)

<RecipeFor id="storage_array" />
