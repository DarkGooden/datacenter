---
navigation:
  title: "Multiblocks"
  icon: arc_furnace_controller
  parent: index.md
  position: 90
item_ids:
  - datacenter:arc_furnace_controller
  - datacenter:heatproof_casing
  - datacenter:graphite_electrode
  - datacenter:crystal_puller_controller
  - datacenter:quartz_crucible
  - datacenter:heating_coil
  - datacenter:lithography_controller
  - datacenter:cleanroom_casing
  - datacenter:cleanroom_glass
  - datacenter:hepa_filter
  - datacenter:duv_lens
  - datacenter:euv_lens
---

# Multiblocks

Big machines are built around a **controller** with a screen. If a block is wrong, the controller's screen names it:
layer, row and column, counting from its face. Drag the scenes to look around;
the second one of each pair has a wall open.

**Electric Arc Furnace** (3×3×3): 22 heat-proof casings, 3 graphite electrodes on top. The middle stays empty.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="0" y="1" z="0" />
  <Block id="datacenter:arc_furnace_controller" x="1" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:heatproof_casing" x="2" y="1" z="0" />
  <Block id="datacenter:heatproof_casing" x="0" y="1" z="1" />
  <Block id="datacenter:heatproof_casing" x="2" y="1" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="1" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="1" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="1" z="2" />
  <Block id="datacenter:heatproof_casing" x="0" y="2" z="0" />
  <Block id="datacenter:heatproof_casing" x="1" y="2" z="0" />
  <Block id="datacenter:heatproof_casing" x="2" y="2" z="0" />
  <Block id="datacenter:graphite_electrode" x="0" y="2" z="1" />
  <Block id="datacenter:graphite_electrode" x="1" y="2" z="1" />
  <Block id="datacenter:graphite_electrode" x="2" y="2" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="2" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="2" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="2" z="2" />
</GameScene>

**Crystal Puller** (3×4×3): heating coils around a quartz crucible, clean glass around the growth chamber.

<Row>
<GameScene zoom="2.5" interactive={true}>
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="2" />
  <Block id="datacenter:heating_coil" x="0" y="1" z="0" />
  <Block id="datacenter:crystal_puller_controller" x="1" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:heating_coil" x="2" y="1" z="0" />
  <Block id="datacenter:heating_coil" x="0" y="1" z="1" />
  <Block id="datacenter:quartz_crucible" x="1" y="1" z="1" />
  <Block id="datacenter:heating_coil" x="2" y="1" z="1" />
  <Block id="datacenter:heating_coil" x="0" y="1" z="2" />
  <Block id="datacenter:heating_coil" x="1" y="1" z="2" />
  <Block id="datacenter:heating_coil" x="2" y="1" z="2" />
  <Block id="datacenter:heatproof_casing" x="0" y="2" z="0" />
  <Block id="datacenter:cleanroom_glass" x="1" y="2" z="0" />
  <Block id="datacenter:heatproof_casing" x="2" y="2" z="0" />
  <Block id="datacenter:cleanroom_glass" x="0" y="2" z="1" />
  <Block id="datacenter:cleanroom_glass" x="2" y="2" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="2" z="2" />
  <Block id="datacenter:cleanroom_glass" x="1" y="2" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="2" z="2" />
  <Block id="datacenter:heatproof_casing" x="0" y="3" z="0" />
  <Block id="datacenter:heatproof_casing" x="1" y="3" z="0" />
  <Block id="datacenter:heatproof_casing" x="2" y="3" z="0" />
  <Block id="datacenter:heatproof_casing" x="0" y="3" z="1" />
  <Block id="datacenter:heatproof_casing" x="1" y="3" z="1" />
  <Block id="datacenter:heatproof_casing" x="2" y="3" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="3" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="3" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="3" z="2" />
</GameScene>

<GameScene zoom="2.5" interactive={true}>
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="0" />
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="0" z="2" />
  <Block id="datacenter:heatproof_casing" x="2" y="0" z="2" />
  <Block id="datacenter:heating_coil" x="0" y="1" z="0" />
  <Block id="datacenter:crystal_puller_controller" x="1" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:heating_coil" x="0" y="1" z="1" />
  <Block id="datacenter:quartz_crucible" x="1" y="1" z="1" />
  <Block id="datacenter:heating_coil" x="0" y="1" z="2" />
  <Block id="datacenter:heating_coil" x="1" y="1" z="2" />
  <Block id="datacenter:heatproof_casing" x="0" y="2" z="0" />
  <Block id="datacenter:cleanroom_glass" x="1" y="2" z="0" />
  <Block id="datacenter:cleanroom_glass" x="0" y="2" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="2" z="2" />
  <Block id="datacenter:cleanroom_glass" x="1" y="2" z="2" />
  <Block id="datacenter:heatproof_casing" x="0" y="3" z="0" />
  <Block id="datacenter:heatproof_casing" x="1" y="3" z="0" />
  <Block id="datacenter:heatproof_casing" x="0" y="3" z="1" />
  <Block id="datacenter:heatproof_casing" x="1" y="3" z="1" />
  <Block id="datacenter:heatproof_casing" x="0" y="3" z="2" />
  <Block id="datacenter:heatproof_casing" x="1" y="3" z="2" />
</GameScene>
</Row>

**Lithography clean room** (5×4×5): clean room panels, glass or a door in the walls, HEPA filters in the ceiling and the
**lens** in the middle. DUV or EUV, one at a time.

<Row>
<GameScene zoom="2" interactive={true}>
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="1" z="0" />
  <Block id="datacenter:lithography_controller" x="2" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:cleanroom_casing" x="3" y="1" z="0" />
  <Block id="datacenter:cleanroom_casing" x="4" y="1" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="1" />
  <Block id="datacenter:cleanroom_casing" x="4" y="1" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="2" />
  <Block id="datacenter:duv_lens" x="2" y="1" z="2" />
  <Block id="datacenter:cleanroom_casing" x="4" y="1" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="3" />
  <Block id="datacenter:cleanroom_casing" x="4" y="1" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="4" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="2" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="3" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="4" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="1" />
  <Block id="datacenter:cleanroom_casing" x="4" y="2" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="2" />
  <Block id="datacenter:cleanroom_casing" x="4" y="2" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="3" />
  <Block id="datacenter:cleanroom_casing" x="4" y="2" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="4" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="2" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="3" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="4" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="1" />
  <Block id="datacenter:hepa_filter" x="1" y="3" z="1" />
  <Block id="datacenter:hepa_filter" x="2" y="3" z="1" />
  <Block id="datacenter:hepa_filter" x="3" y="3" z="1" />
  <Block id="datacenter:cleanroom_casing" x="4" y="3" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="2" />
  <Block id="datacenter:hepa_filter" x="1" y="3" z="2" />
  <Block id="datacenter:hepa_filter" x="2" y="3" z="2" />
  <Block id="datacenter:hepa_filter" x="3" y="3" z="2" />
  <Block id="datacenter:cleanroom_casing" x="4" y="3" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="3" />
  <Block id="datacenter:hepa_filter" x="1" y="3" z="3" />
  <Block id="datacenter:hepa_filter" x="2" y="3" z="3" />
  <Block id="datacenter:hepa_filter" x="3" y="3" z="3" />
  <Block id="datacenter:cleanroom_casing" x="4" y="3" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="4" y="3" z="4" />
</GameScene>

<GameScene zoom="2" interactive={true}>
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="4" y="0" z="4" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="1" z="0" />
  <Block id="datacenter:lithography_controller" x="2" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:cleanroom_casing" x="3" y="1" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="2" />
  <Block id="datacenter:duv_lens" x="2" y="1" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="1" z="4" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="2" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="3" y="2" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="2" z="4" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="1" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="2" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="3" y="3" z="0" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="1" />
  <Block id="datacenter:hepa_filter" x="1" y="3" z="1" />
  <Block id="datacenter:hepa_filter" x="2" y="3" z="1" />
  <Block id="datacenter:hepa_filter" x="3" y="3" z="1" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="2" />
  <Block id="datacenter:hepa_filter" x="1" y="3" z="2" />
  <Block id="datacenter:hepa_filter" x="2" y="3" z="2" />
  <Block id="datacenter:hepa_filter" x="3" y="3" z="2" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="3" />
  <Block id="datacenter:hepa_filter" x="1" y="3" z="3" />
  <Block id="datacenter:hepa_filter" x="2" y="3" z="3" />
  <Block id="datacenter:hepa_filter" x="3" y="3" z="3" />
  <Block id="datacenter:cleanroom_casing" x="0" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="1" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="2" y="3" z="4" />
  <Block id="datacenter:cleanroom_casing" x="3" y="3" z="4" />
</GameScene>
</Row>

**Cooling Tower** (3×5×3): tower casings, a fan on top and a water source in the second layer. It makes every chiller within
16 blocks cool twice as much and save its water.

<Row>
<GameScene zoom="2" interactive={true}>
  <Block id="datacenter:tower_casing" x="0" y="0" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="0" z="0" />
  <Block id="datacenter:tower_casing" x="2" y="0" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="0" z="1" />
  <Block id="datacenter:tower_casing" x="1" y="0" z="1" />
  <Block id="datacenter:tower_casing" x="2" y="0" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="0" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="0" z="2" />
  <Block id="datacenter:tower_casing" x="2" y="0" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="1" z="0" />
  <Block id="datacenter:cooling_tower_controller" x="1" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:tower_casing" x="2" y="1" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="1" z="1" />
  <Block id="minecraft:water" x="1" y="1" z="1" />
  <Block id="datacenter:tower_casing" x="2" y="1" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="1" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="1" z="2" />
  <Block id="datacenter:tower_casing" x="2" y="1" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="2" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="2" z="0" />
  <Block id="datacenter:tower_casing" x="2" y="2" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="2" z="1" />
  <Block id="datacenter:tower_casing" x="2" y="2" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="2" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="2" z="2" />
  <Block id="datacenter:tower_casing" x="2" y="2" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="3" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="3" z="0" />
  <Block id="datacenter:tower_casing" x="2" y="3" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="3" z="1" />
  <Block id="datacenter:tower_casing" x="2" y="3" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="3" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="3" z="2" />
  <Block id="datacenter:tower_casing" x="2" y="3" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="4" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="4" z="0" />
  <Block id="datacenter:tower_casing" x="2" y="4" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="4" z="1" />
  <Block id="datacenter:tower_fan" x="1" y="4" z="1" />
  <Block id="datacenter:tower_casing" x="2" y="4" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="4" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="4" z="2" />
  <Block id="datacenter:tower_casing" x="2" y="4" z="2" />
</GameScene>

<GameScene zoom="2" interactive={true}>
  <Block id="datacenter:tower_casing" x="0" y="0" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="0" z="0" />
  <Block id="datacenter:tower_casing" x="2" y="0" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="0" z="1" />
  <Block id="datacenter:tower_casing" x="1" y="0" z="1" />
  <Block id="datacenter:tower_casing" x="2" y="0" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="0" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="0" z="2" />
  <Block id="datacenter:tower_casing" x="2" y="0" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="1" z="0" />
  <Block id="datacenter:cooling_tower_controller" x="1" y="1" z="0" p:facing="north" p:active="false" />
  <Block id="datacenter:tower_casing" x="0" y="1" z="1" />
  <Block id="minecraft:water" x="1" y="1" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="1" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="1" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="2" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="2" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="2" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="2" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="2" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="3" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="3" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="3" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="3" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="3" z="2" />
  <Block id="datacenter:tower_casing" x="0" y="4" z="0" />
  <Block id="datacenter:tower_casing" x="1" y="4" z="0" />
  <Block id="datacenter:tower_casing" x="0" y="4" z="1" />
  <Block id="datacenter:tower_fan" x="1" y="4" z="1" />
  <Block id="datacenter:tower_casing" x="0" y="4" z="2" />
  <Block id="datacenter:tower_casing" x="1" y="4" z="2" />
</GameScene>
</Row>
