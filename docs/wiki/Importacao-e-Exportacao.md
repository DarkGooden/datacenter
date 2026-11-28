# Importação, exportação e máquinas

![Sala de máquinas: módulos em baús, interface de máquinas com fornalhas](images/screenshots/shot_machines.png)

## Módulo de Importação / Módulo de Exportação

Pequenos módulos de rede (caixa com portas SFP e uma fibra ligada) que se **montam na face de um inventário**: baú, barril, funil, máquina de outro mod — qualquer coisa com inventário. Coloca-os clicando na face do inventário; ligam-se à rede por cabo ou encostados a outros blocos da rede.

| Módulo | O que faz |
|---|---|
| **Importação** (seta verde) | Puxa itens do inventário para a rede. Filtro vazio = puxa tudo; com filtro, só os itens do filtro. |
| **Exportação** (seta laranja) | Envia os itens do filtro da rede para o inventário (até encher). |

- Clica no módulo para abrir o **filtro** (9 slots "fantasma"): clica com um item na mão para o copiar para o slot, com a mão vazia para limpar; Shift+clique no teu inventário adiciona-o.
- Cada módulo faz uma operação a cada `ioInterval` ticks (10), movendo até `ioItemsPerOperation` itens (64).
- As transferências contam no **orçamento de CPU** da rede, como tudo o resto.

## Interface de Máquinas

Um *gateway* industrial (caixa branca com módulos em calha DIN). Liga-o à rede e encosta-lhe **fornalhas, altos-fornos ou defumadores** (qualquer lado). A partir daí o [Autocrafting](Autocrafting.md) passa a conhecer as **receitas dessas máquinas** (fundição, alto-forno, defumador). Quando há alto-forno (minérios) ou defumador (comida), prefere-os por serem mais rápidos:

- envia o material para as fornalhas (até 16 de cada vez por fornalha, repartindo entre todas);
- põe **combustível** da rede quando a fornalha não tem (carvão/carvão vegetal primeiro, senão qualquer combustível);
- recolhe os resultados de volta para a rede.

Mais fornalhas = fundição mais rápida. Sem Interface de Máquinas, itens que só se obtêm por fundição aparecem como *Falta*.

A interface também comanda as **máquinas deste mod** (triturador, forno de ligas, montadora...) e **máquinas de outros mods** listadas em `craftMachines`. Ver [Autocrafting → Máquinas no autocrafting](Autocrafting.md#máquinas-no-autocrafting).

