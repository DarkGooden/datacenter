---
navigation:
  title: "Calor e Arrefecimento"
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

# Calor e Arrefecimento

Os servidores transformam energia em calor. Cada rack estabiliza numa temperatura que depende do **que corre lá dentro** e
de **quanto arrefecimento recebe**. Acima de **70 °C** não aceita itens novos; aos **100 °C** fica **crítico** e desliga-se
até voltar abaixo dos 70 °C.

**Ventoinhas: os corredores contam**

Os racks aspiram pela frente (a porta) e sopram ar quente por trás. Uma **ventoinha** ao lado de um rack trabalha a 100 %
quando está virada para o mesmo lado que ele, e a metade quando sopra para o corredor quente.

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
  <BoxAnnotation min="0 0 1" max="3 2 3" color="#4080ff" thickness="0.05">Corredor frio</BoxAnnotation>
  <BoxAnnotation min="0 0 -1" max="3 2 0" color="#ff5030" thickness="0.05">Corredor quente</BoxAnnotation>
  <BoxAnnotation min="0 0 4" max="3 2 5" color="#ff5030" thickness="0.05">Corredor quente</BoxAnnotation>
</GameScene>

Põe as filas **frente a frente**, a partilhar um corredor frio (azul), e nunca a respirar o ar quente umas das outras
(vermelho). Os painéis sobre o corredor frio dão mais 25 % a todo o arrefecimento a ar, e mais 25 % sobre o corredor quente.

<Row>
  <RecipeFor id="cooling_fan" />
  <RecipeFor id="containment_panel" />
</Row>

**Chiller e imersão: racks cheios**

Um rack cheio de servidores dual com CPUs Extreme precisa de mais do que ventoinhas.

- Um **Chiller** arrefece todos os racks e arrays a 8 blocos e divide o arrefecimento por eles. Encosta-lhe uma fonte de
  água e ele enche-se sozinho.
- Um **Tanque de Imersão** encostado a um rack tira-lhe, sozinho, uma grande parte do calor. Enche-o com frascos de fluido
  dielétrico.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:server_rack" x="0" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:immersion_tank" x="0" y="0" z="1" p:facing="north" p:active="true" />
  <Block id="datacenter:chiller" x="3" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="minecraft:water" x="4" y="0" z="0" />
</GameScene>

Na cena: os racks, um tanque de imersão atrás do primeiro, e um chiller com uma fonte de água ao lado. Ambos gastam energia.

**Torre de arrefecimento**

Os chillers perto de uma **Torre de Arrefecimento** arrefecem o dobro e deixam de gastar a sua água. Vê os
[Multiblocos](multiblocks.md).

<Row>
  <RecipeFor id="chiller" />
  <RecipeFor id="immersion_tank" />
</Row>
