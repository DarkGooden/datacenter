---
navigation:
  title: "Energia"
  icon: combustion_generator
  parent: index.md
  position: 20
item_ids:
  - datacenter:combustion_generator
  - datacenter:power_cable
  - datacenter:battery_bank
---

# Energia

Cada rack, servidor, máquina e arrefecedor gasta **FE**. Quando a rede fica sem energia, tudo pára ao mesmo tempo e
cada contrato regista uma falha.

**O gerador que vem com o mod**

Um **Gerador a Combustão** dá 60 FE/t e queima 1 carvão a cada 80 s. Chega para a garagem, não para um datacenter.

<RecipeFor id="combustion_generator" />

**Faz as contas antes de crescer**

| O quê | FE/t |
|---|---|
| Controlador | 10 |
| Rack | 5 |
| CPU: Basic / Pro / Extreme | 4 / 8 / 16 cada |
| Chiller | 80 |
| Tanque de imersão | 10 |
| Forno de Arco | 120 |

Três contratos Enterprise e o Mainframe pedem cerca de 640 núcleos: mais de 400 FE/t só em servidores.

**Traz energia de fora**

O **Cabo de Energia** também aceita FE de outros mods: um reator ou Magmator do Powah, o Mekanism, o Create: New Age,
painéis solares. Encosta o gerador ao cabo. Combustível que não tens de minar vale mais do que um monte maior de carvão.

**Prioridades**

A carga do datacenter (controlador, racks, arrefecimento) é servida antes das máquinas da fábrica, por isso um forno de
arco guloso já não deita abaixo os teus clientes.

**Banco de Baterias**

Guarda 2 000 000 FE e alimenta a rede quando os geradores não chegam. Só carrega com o que sobra: faz um gerador a mais do
que precisas. Liga-o ao **controlador** com cabo de energia.

<RecipeFor id="battery_bank" />
