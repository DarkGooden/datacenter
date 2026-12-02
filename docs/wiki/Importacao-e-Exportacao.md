# Importação, exportação e máquinas

![Sala de máquinas: módulos em baús, interface de máquinas com fornalhas](images/screenshots/shot_machines.png)

## Módulo de Importação / Módulo de Exportação

Pequenos módulos de rede (caixa com portas SFP e uma fibra ligada) que se **montam na face de um inventário**: baú, barril, funil, máquina de outro mod — qualquer coisa com inventário. Coloca-os clicando na face do inventário; ligam-se à rede por cabo ou encostados a outros blocos da rede.

| Módulo | O que faz |
|---|---|
| **Importação** (seta verde) | Puxa itens do inventário para a rede. Filtro vazio = puxa tudo; com filtro, só os itens do filtro (ou tudo menos eles, em lista negra). |
| **Exportação** (seta laranja) | Envia os itens do filtro da rede para o inventário (até encher, ou até à quantidade de cada slot). |

- Clica no módulo para abrir o **filtro** (9 slots "fantasma"): clica com um item na mão para o copiar para o slot, com a mão vazia para limpar; Shift+clique no teu inventário adiciona-o.

### Opções do filtro

![Módulo de Exportação: ferro até 64 e argila até 128](images/screenshots/gui_io_export.png)

| Opção | Onde | O que faz |
|---|---|---|
| **Lista branca / negra** (✔ / ✖) | Botão no título, só na importação | ✔ importa só os itens do filtro; ✖ importa **tudo menos** eles (o título do filtro passa a *Nunca importar*). |
| **Item exato / por tag** (= / #) | Botão no título | Por tag, um item do filtro apanha também todos os itens que partilham uma tag com ele: tábuas de carvalho apanham todas as tábuas (`#minecraft:planks`), um lingote de ferro apanha os outros lingotes (`#c:ingots`). Na exportação envia todos os itens guardados que correspondem. |
| **Quantidade** | Roda do rato sobre um slot (±1, Shift ±64; até 9999) | Exportação: **mantém N** no inventário (só envia o que falta). Importação em lista branca: **deixa N** no inventário. 0 = sem limite. O número aparece no canto do slot. |

![Módulo de Importação em lista negra por tag: nunca importa troncos](images/screenshots/gui_io_import.png)

Exemplo: um módulo de exportação numa fornalha com carvão a 16 mantém sempre 16 carvões lá dentro; um módulo de importação num baú de minério com lista negra por tag de um tronco tira tudo menos madeira.

- Cada módulo faz uma operação a cada `ioInterval` ticks (10), movendo até `ioItemsPerOperation` itens (64).
- As transferências contam no **orçamento de CPU** da rede, como tudo o resto.

## Porta de Acesso

Um painel de ligações (*patch panel*) que mostra a rede a **tubos, funis e máquinas de outros mods** como um único inventário grande, em **todos os lados**:

- **Pôr:** um funil, tubo ou máquina que empurre itens para a porta guarda-os na rede.
- **Tirar:** um funil por baixo, ou um tubo de extração, tira qualquer item guardado. Cada tipo de item aparece como um slot.
- Ao contrário dos módulos, a porta **não faz nada sozinha**: são os outros blocos que puxam e empurram. Serve para ligar a rede a sistemas de logística (Create, Mekanism, Pipez...).
- É um **host SAN**: só vê os LUNs mapeados nela na [Consola SAN](SAN.md) (host *Porta de Acesso*). Sem LUNs mapeados não guarda nem tira nada.
- As transferências contam no **orçamento de CPU** e gastam energia como as de um terminal.
- Clica na porta para ver se está online e quantos LUNs tem mapeados.

## Interface de Máquinas

Um *gateway* industrial (caixa branca com módulos em calha DIN). Liga-o à rede e encosta-lhe **fornalhas, altos-fornos ou defumadores** (qualquer lado). A partir daí o [Autocrafting](Autocrafting.md) passa a conhecer as **receitas dessas máquinas** (fundição, alto-forno, defumador). Quando há alto-forno (minérios) ou defumador (comida), prefere-os por serem mais rápidos:

- envia o material para as fornalhas (até 16 de cada vez por fornalha, repartindo entre todas);
- põe **combustível** da rede quando a fornalha não tem (carvão/carvão vegetal primeiro, senão qualquer combustível);
- recolhe os resultados de volta para a rede.

Mais fornalhas = fundição mais rápida. Sem Interface de Máquinas, itens que só se obtêm por fundição aparecem como *Falta*.

A interface também comanda as **máquinas deste mod** (triturador, forno de ligas, montadora...) e **máquinas de outros mods** listadas em `craftMachines`. Ver [Autocrafting → Máquinas no autocrafting](Autocrafting.md#máquinas-no-autocrafting).

