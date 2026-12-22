---
navigation:
  title: "Multiblocos"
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

# Multiblocos

As máquinas grandes constroem-se à volta de um **controlador** com ecrã. Se um bloco estiver errado, o ecrã diz qual:
camada, fila e coluna, a contar da face dele. Arrasta as cenas para veres por
todos os lados; a segunda de cada par tem uma parede aberta.

**Forno de Arco Elétrico** (3×3×3): 22 carcaças refratárias, 3 elétrodos de grafite em cima. O meio fica vazio.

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

**Puxador de Cristal** (3×4×3): bobinas de aquecimento à volta de um cadinho de quartzo, e vidro limpo à volta da câmara.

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

**Sala limpa da Litografia** (5×4×5): painéis de sala limpa, vidro ou uma porta nas paredes, filtros HEPA no teto e a
**lente** no meio. DUV ou EUV, uma de cada vez.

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

**Torre de Arrefecimento** (3×5×3): carcaças da torre, uma ventoinha em cima e uma fonte de água na segunda camada. Cada
chiller a 16 blocos passa a arrefecer o dobro e a poupar a água.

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
