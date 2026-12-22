---
navigation:
  title: "Heat and Cooling"
  icon: cooling_fan
  parent: index.md
  position: 40
item_ids:
  - datacenter:cooling_fan
  - datacenter:containment_panel
  - datacenter:chiller
  - datacenter:immersion_tank
  - datacenter:dielectric_coolant
  - datacenter:cooling_tower_controller
  - datacenter:tower_casing
  - datacenter:tower_fan
---

# Heat and Cooling

Servers turn power into heat. Each rack settles at a temperature that depends on **what runs in it** and **how much
cooling it gets**. Over **70 °C** it takes no new items; at **100 °C** it goes **critical** and shuts down until it is
back under 70 °C.

**Fans: aisles matter**

Racks breathe in at the front (the door) and blow hot air out the back. A **cooling fan** beside a rack works fully when it
faces the same way as the rack, and half as well when it blows into the hot aisle.

<GameScene zoom="2.5" interactive={true}>
  <Block id="datacenter:server_rack" x="0" y="0" z="0" p:facing="south" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="1" z="0" p:facing="south" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="0" z="3" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="1" z="3" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:containment_panel" x="0" y="2" z="1" />
  <Block id="datacenter:containment_panel" x="0" y="2" z="2" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="south" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="south" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="0" z="3" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="3" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:containment_panel" x="1" y="2" z="1" />
  <Block id="datacenter:containment_panel" x="1" y="2" z="2" />
  <Block id="datacenter:server_rack" x="2" y="0" z="0" p:facing="south" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="2" y="1" z="0" p:facing="south" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="2" y="0" z="3" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="2" y="1" z="3" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:containment_panel" x="2" y="2" z="1" />
  <Block id="datacenter:containment_panel" x="2" y="2" z="2" />
  <Block id="datacenter:cooling_fan" x="3" y="0" z="0" p:facing="south" />
  <Block id="datacenter:cooling_fan" x="3" y="0" z="3" p:facing="north" />
  <Block id="minecraft:light_blue_carpet" x="0" y="0" z="1" />
  <Block id="minecraft:light_blue_carpet" x="0" y="0" z="2" />
  <Block id="minecraft:red_carpet" x="0" y="0" z="-1" />
  <Block id="minecraft:red_carpet" x="0" y="0" z="4" />
  <Block id="minecraft:light_blue_carpet" x="1" y="0" z="1" />
  <Block id="minecraft:light_blue_carpet" x="1" y="0" z="2" />
  <Block id="minecraft:red_carpet" x="1" y="0" z="-1" />
  <Block id="minecraft:red_carpet" x="1" y="0" z="4" />
  <Block id="minecraft:light_blue_carpet" x="2" y="0" z="1" />
  <Block id="minecraft:light_blue_carpet" x="2" y="0" z="2" />
  <Block id="minecraft:red_carpet" x="2" y="0" z="-1" />
  <Block id="minecraft:red_carpet" x="2" y="0" z="4" />
  <BoxAnnotation min="0 0 1" max="3 2 3" color="#4080ff" thickness="0.05">Cold aisle</BoxAnnotation>
  <BoxAnnotation min="0 0 -1" max="3 2 0" color="#ff5030" thickness="0.05">Hot aisle</BoxAnnotation>
  <BoxAnnotation min="0 0 4" max="3 2 5" color="#ff5030" thickness="0.05">Hot aisle</BoxAnnotation>
</GameScene>

Put rows **front to front** so they share a cold aisle (blue) and never breathe each other's hot air (red). Panels over the
cold aisle add 25 % to all air cooling, and 25 % more over the hot aisle.

<Row>
  <RecipeFor id="cooling_fan" />
  <RecipeFor id="containment_panel" />
</Row>

**Chiller and immersion: full racks**

A rack full of dual servers with Extreme CPUs needs more than fans.

- A **Water-Cooled Chiller** cools every rack and array within 8 blocks and splits its cooling between them. Put a water
  source next to it and it fills itself.
- An **Immersion Cooling Tank** next to a rack takes a big share of that rack's heat on its own. Fill it with bottles of
  dielectric coolant.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:server_rack" x="0" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:immersion_tank" x="0" y="0" z="1" p:facing="north" p:active="true" />
  <Block id="datacenter:chiller" x="3" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="minecraft:water" x="4" y="0" z="0" />
</GameScene>

In the scene: racks, an immersion tank behind the first one, and a chiller with a water source beside it. Both need power.

**Cooling tower**

Chillers near a **Cooling Tower** cool twice as much and stop using their own water. See [Multiblocks](multiblocks.md).

<Row>
  <RecipeFor id="chiller" />
  <RecipeFor id="immersion_tank" />
</Row>
