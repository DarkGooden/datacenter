---
navigation:
  title: "Getting Started"
  icon: controller
  parent: index.md
  position: 10
item_ids:
  - datacenter:controller
  - datacenter:fiber_cable
  - datacenter:terminal
---

# Getting Started

<GameScene zoom="3.5" interactive={true}>
  <Block id="datacenter:combustion_generator" x="5" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:power_cable" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:controller" x="3" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:fiber_cable" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:terminal" x="0" y="0" z="0" p:facing="north" />
</GameScene>

From left to right: a **Combustion Generator** makes power, a **Power Cable** takes it to the **Controller**, and
**Fiber** joins the Controller to a **Rack** with a **Terminal** next to it.

- One **Controller** per network. Two on the same network conflict and shut it down.
- **Fiber** carries the network, **power cable** carries FE. Racks, terminals and the controller also pass the network on
  when they touch.
- The **Terminal** opens only while the network is online and has compute cores (a server with the
  [compute OS](servers.md)).

<RecipeFor id="controller" />

<RecipeFor id="fiber_cable" />
