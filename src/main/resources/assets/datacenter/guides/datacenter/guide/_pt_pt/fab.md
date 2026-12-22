---
navigation:
  title: "Fábrica de Chips"
  icon: silicon_wafer
  parent: index.md
  position: 80
item_ids:
  - datacenter:crusher
  - datacenter:alloy_furnace
  - datacenter:metal_press
  - datacenter:wiremill
  - datacenter:assembler
  - datacenter:chemical_reactor
  - datacenter:wafer_saw
  - datacenter:chip_tester
  - datacenter:silicon_wafer
  - datacenter:silicon_boule
  - datacenter:metallurgical_silicon
  - datacenter:photoresist
  - datacenter:cpu_die
  - datacenter:cpu_package
  - datacenter:circuit_board
---

# Fábrica de Chips

As receitas simples fazem chips na mesa. A fábrica faz melhores, e nos packs realistas é a única maneira.

**A cadeia**

1. **Forno de Arco**: pó de quartzo e pó de carvão → silício metalúrgico
2. **Reator Químico**: silício → polissilício; também fotorresiste, placas e fluido dielétrico
3. **Puxador de Cristal**: polissilício e redstone → um lingote de silício (boule)
4. **Serra de Wafers**: boule → wafers
5. **Litografia**: um wafer, fotorresiste e uma **fotomáscara** → um wafer exposto, que depois se grava em dies
6. **Montadora**: dies → pacotes
7. **Testador de Chips**: pacotes → CPUs, GPUs e RAM, separados por qualidade

O forno de arco, o puxador e a litografia são [multiblocos](multiblocks.md); o resto são blocos únicos. Pós, chapas e fios
vêm do triturador, da prensa e da trefiladora, e as ligas do forno de ligas.

**Qualidade e binning**

Cada die tem uma **qualidade**. O testador sorteia o grau de cada chip: melhor qualidade, melhores hipóteses. Quem decide
quase tudo é a lente:

- a lente **DUV** dá cerca de 40 % de qualidade: quase tudo Basic, alguns Pro
- a lente **EUV** dá cerca de 85 %: perto de um em cada cinco chips sai **Extreme**

Uma **sala limpa** fechada tira o pó dos wafers. Os chips que falham viram controller chips ou sucata que volta à cadeia.

**Máquinas e energia**

A fábrica partilha a energia com o datacenter, que é servido primeiro. Dá à fábrica o seu próprio excedente, ou ela anda
devagar sempre que os racks estão ocupados.
