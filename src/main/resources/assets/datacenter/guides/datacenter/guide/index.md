---
navigation:
  title: "Advanced Datacenter"
  icon: manual
  position: 0
item_ids:
  - datacenter:manual
---

# Advanced Datacenter

Build a **real datacenter**: racks, servers, power, heat and paying customers.

Everything hangs off one network. A **Controller** runs it, **fiber** joins it up, **servers** give it cores and space,
**power** keeps it up and **cooling** keeps it from cooking itself. Then customers pay you, as long as you stay online.

<GameScene zoom="3.5" interactive={true}>
  <Block id="datacenter:combustion_generator" x="5" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:power_cable" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:controller" x="3" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:fiber_cable" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:terminal" x="0" y="0" z="0" p:facing="north" />
</GameScene>

**In order:**

1. [Getting started](getting-started.md): the first rack and terminal
2. [Power](power.md): generators, cables, batteries and power budgets
3. [Servers](servers.md): what goes in a server and what each OS does
4. [Heat and cooling](heat.md): why racks shut down and how to stop it
5. [Storage](storage.md): arrays, RAID, spares and tape
6. [Contracts](contracts.md): customers, SLA and counting cores
7. [Automation](autocrafting.md): buses, patterns and autocrafting
8. [Chip fab](fab.md) and [Multiblocks](multiblocks.md): your own CPUs
9. [Cloud](cloud.md): your network from other dimensions
10. [Endgame](endgame.md): the Exascale Mainframe

Something went wrong? See [Incidents](incidents.md).
