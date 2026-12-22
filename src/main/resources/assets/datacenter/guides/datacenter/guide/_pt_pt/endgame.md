---
navigation:
  title: "O Mainframe Exascale"
  icon: exascale_mainframe
  parent: index.md
  position: 110
item_ids:
  - datacenter:exascale_mainframe
  - datacenter:uptime_award
---

# O Mainframe Exascale

O objetivo final: um supercomputador que fica online um dia inteiro enquanto três clientes Enterprise dependem dele.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:server_rack" x="0" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="0" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:fiber_cable" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:exascale_mainframe" x="3" y="0" z="0" p:facing="north" p:online="true" />
</GameScene>

**1. Pô-lo online**

Liga o **Mainframe Exascale** à rede com fibra. Fica online enquanto a rede tiver **mais 256 núcleos do que os que os
contratos reservam**. Com três contratos Enterprise (384 núcleos) precisas de **640 núcleos**: por exemplo 6 CPUs Extreme
em servidores dual e 16 CPUs Pro.

**2. Cinco noves durante um dia**

Agora mantém três contratos Enterprise a correr e o serviço em cima durante **20 minutos seguidos**. Um segundo em baixo
recomeça a contagem. Usa o Mainframe para a veres.

**Antes de começares a contar**

- Energia com umas centenas de FE/t de margem, e não carvão que tens de repor à mão
- Todos os racks de computação abaixo dos 70 °C, com chiller e imersão
- Nenhum outro contrato na consola: também reservam núcleos

<RecipeFor id="exascale_mainframe" />
