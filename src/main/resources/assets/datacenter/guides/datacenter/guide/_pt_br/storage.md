---
navigation:
  title: "Armazenamento"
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

# Armazenamento

Os itens vivem em **discos**. Um servidor com o **SO de armazenamento** partilha os seus discos de dados; um **Storage
Array** é um armário de 12 baías só para isso.

<GameScene zoom="3" interactive={true}>
  <Block id="datacenter:storage_array" x="0" y="0" z="0" p:facing="north" />
  <Block id="datacenter:storage_array" x="0" y="1" z="0" p:facing="north" />
  <Block id="datacenter:fiber_cable" x="1" y="0" z="0" p:east="true" p:west="true" />
  <Block id="datacenter:server_rack" x="2" y="0" z="0" p:facing="north" p:half="lower" p:open="false" />
  <Block id="datacenter:server_rack" x="2" y="1" z="0" p:facing="north" p:half="upper" p:open="false" />
  <Block id="datacenter:tape_library" x="3" y="0" z="0" p:facing="north" />
  <Block id="datacenter:san_console" x="4" y="0" z="0" p:facing="north" />
</GameScene>

**RAID num array**

O array junta os discos num **volume** e escolhe um nível de RAID. O RAID5 pede pelo menos **3 discos** e aguenta a morte
de um: os outros guardam os dados e o espaço de um vai para a paridade.

**Discos de reserva: a surpresa**

Um disco que metes num array **depois de ele ter itens** não dá mais espaço. Fica como **hot spare** (reserva) e entra
sozinho quando outro morre. Para mais espaço, monta **outro array** e enche-o antes de o começares a usar.

**Fitas e SAN**

- Uma **Biblioteca de Fitas** com **fitas LTO** é lenta e enorme: boa para o que quase não usas.
- A **Consola SAN** divide o armazenamento em volumes (LUNs) e decide quem vê o quê.

**O terminal diz que não tem nenhum volume SAN mapeado?** Por omissão, o armazenamento e os terminais novos não pertencem a
nenhum volume. Põe uma **Consola SAN**, atribui cada dispositivo a uma LUN e mapeia essa LUN no terminal. (O pack Uptime
tem isto desligado.)

<RecipeFor id="storage_array" />
