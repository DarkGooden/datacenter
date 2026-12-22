---
navigation:
  title: "Primeiros Passos"
  icon: controller
  parent: index.md
  position: 10
item_ids:
  - datacenter:controller
  - datacenter:fiber_cable
  - datacenter:terminal
---

# Primeiros Passos

<GameScene zoom="3.5" interactive={true}>
  <Block id="datacenter:combustion_generator" x="5" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:power_cable" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:controller" x="3" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:fiber_cable" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:terminal" x="0" y="0" z="0" p:facing="north" />
</GameScene>

Da esquerda para a direita: um **Gerador a Combustão** faz energia, um **Cabo de Energia** leva-a ao **Controlador**, e a
**Fibra** liga o Controlador a um **Rack** com um **Terminal** ao lado.

- Um **Controlador** por rede. Dois na mesma rede entram em conflito e desligam-na.
- A **fibra** leva a rede, o **cabo de energia** leva FE. Racks, terminais e o controlador também passam a rede quando se
  tocam.
- O **Terminal** só abre com a rede online e com núcleos de computação (um servidor com o
  [SO de computação](servers.md)).

<RecipeFor id="controller" />

<RecipeFor id="fiber_cable" />
