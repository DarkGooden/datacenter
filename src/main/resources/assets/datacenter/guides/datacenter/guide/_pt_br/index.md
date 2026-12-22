---
navigation:
  title: "Advanced Datacenter"
  icon: manual
  position: 0
item_ids:
  - datacenter:manual
---

# Advanced Datacenter

Constrói um **datacenter a sério**: racks, servidores, energia, calor e clientes que pagam.

Tudo está preso a uma só rede. Um **Controlador** manda nela, a **fibra** liga-a, os **servidores** dão-lhe núcleos e
espaço, a **energia** mantém-na de pé e o **arrefecimento** não a deixa cozer. Depois os clientes pagam, enquanto
estiveres online.

<GameScene zoom="3.5" interactive={true}>
  <Block id="datacenter:combustion_generator" x="5" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:power_cable" x="4" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:controller" x="3" y="0" z="0" p:facing="north" p:active="true" />
  <Block id="datacenter:fiber_cable" x="2" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:server_rack" x="1" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="1" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:terminal" x="0" y="0" z="0" p:facing="north" />
</GameScene>

**Por ordem:**

1. [Primeiros passos](getting-started.md): o primeiro rack e o terminal
2. [Energia](power.md): geradores, cabos, baterias e contas de energia
3. [Servidores](servers.md): o que leva um servidor e o que faz cada SO
4. [Calor e arrefecimento](heat.md): porque é que os racks se desligam e como evitar
5. [Armazenamento](storage.md): arrays, RAID, discos de reserva e fitas
6. [Contratos](contracts.md): clientes, SLA e contas de núcleos
7. [Automação](autocrafting.md): buses, padrões e autocrafting
8. [Fábrica de chips](fab.md) e [Multiblocos](multiblocks.md): os teus próprios CPUs
9. [Nuvem](cloud.md): a tua rede a partir de outras dimensões
10. [Fim de jogo](endgame.md): o Mainframe Exascale

Correu alguma coisa mal? Vê os [Incidentes](incidents.md).
