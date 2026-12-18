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
| **Redstone** (R / ¬R) | Botão no título | Cinzento: ignora o redstone. **R** vermelho: só trabalha **com** sinal no bloco do módulo. **¬R**: só trabalha **sem** sinal. |
| **Quantidade** | Roda do rato sobre um slot (±1, Shift ±64, Ctrl ±1000; até 1 000 000) | Exportação: **mantém N** no inventário (só envia o que falta). Importação em lista branca: **deixa N** no inventário. 0 = sem limite. O número aparece no canto do slot. |

![Módulo de Importação em lista negra por tag: nunca importa troncos](images/screenshots/gui_io_import.png)

### Fluidos

Os módulos também movem **fluidos** quando o bloco à frente tem um tanque (caldeirão, tanques e máquinas de outros mods):

- **Importação**: filtro vazio puxa todos os fluidos. Para escolher, põe no filtro um **balde cheio** (ou outro recipiente com fluido): um balde de água importa só água; em lista negra, tudo menos água. A quantidade do slot deixa esse tanto (em mB) no tanque.
- **Exportação**: um balde de lava no filtro envia lava da rede para o tanque; a quantidade do slot mantém esse tanto (em mB) lá dentro.
- Até `ioFluidPerOperation` mB por operação (1000).

Exemplo: um módulo de exportação numa fornalha com carvão a 16 mantém sempre 16 carvões lá dentro; um módulo de importação num baú de minério com lista negra por tag de um tronco tira tudo menos madeira.

- Cada módulo faz uma operação a cada `ioInterval` ticks (10), movendo até `ioItemsPerOperation` itens (64).
- As transferências contam no **orçamento de CPU** da rede, como tudo o resto.

## Porta de Acesso

Um painel de ligações (*patch panel*) que mostra a rede a **tubos, funis e máquinas de outros mods** como um único inventário grande, em **todos os lados**:

- **Pôr:** um funil, tubo ou máquina que empurre itens para a porta guarda-os na rede.
- **Tirar:** um funil por baixo, ou um tubo de extração, tira qualquer item guardado. Cada tipo de item aparece como um slot.
- **Fluidos**: os tubos de fluidos também enchem e esvaziam a porta; cada fluido guardado aparece como um tanque.
- Ao contrário dos módulos, a porta **não faz nada sozinha**: são os outros blocos que puxam e empurram. Serve para ligar a rede a sistemas de logística (Create, Mekanism, Pipez...).
- É um **host SAN**: só vê os LUNs mapeados nela na [Consola SAN](SAN.md) (host *Porta de Acesso*). Sem LUNs mapeados não guarda nem tira nada.
- As transferências contam no **orçamento de CPU** e gastam energia como as de um terminal.
- Clica na porta para ver se está online e quantos LUNs tem mapeados.

## Emissor de Nível

Um painel com uma barra de nível e uma lâmpada que dá um **sinal de redstone (força 15)** conforme quantos itens de um tipo a rede tem.

![Emissor de Nível: sinal com 16k ou mais bolas de argila](images/screenshots/gui_emitter.png)

- Clica nele para escolher o **item vigiado** (1 slot fantasma) e a **quantidade** (roda do rato sobre o slot: ±1, Shift ±64, Ctrl ±1000).
- **≥ / <** (botão no título): sinal quando a rede tem **pelo menos** a quantidade, ou **menos** que ela.
- **= / #**: por tag, contam todos os itens que partilham uma tag com o item vigiado (todas as tábuas, todos os lingotes...).
- O ecrã mostra a regra e a contagem atual (*Agora: 1,2k*). A contagem é atualizada a cada meio segundo.
- Com a rede offline, não dá sinal.
- É um **host SAN** (host *Emissor de Nível*): só conta os itens dos LUNs mapeados nele.

Exemplo: um emissor "< 64 carvão" liga uma fábrica de carvão vegetal quando o stock baixa; um emissor "≥ 10 000 pedra" desliga a pedreira com um módulo de importação em modo **¬R**.

## Gestor de Stock

Mantém até **9 itens em stock** com o [autocrafting](Autocrafting.md): sempre que a rede tem menos que a quantidade definida para um item, põe uma tarefa na fila para fabricar o que falta.

![Gestor de Stock: baús, tochas, blocos de ferro e estantes, só com sinal de redstone](images/screenshots/gui_stock.png)

- Clica nele, põe os itens nos slots fantasma e define a quantidade de cada um com a roda do rato. Um slot com quantidade 0 é ignorado.
- Verifica a cada 5 segundos. Conta o que já está na fila: não pede outra vez o que uma tarefa já vai fabricar. Pede no máximo 1024 itens de cada vez.
- Usa os LUNs e o stock do motor de autocrafting, e precisa de núcleos de CPU ou de uma GPU na rede, como qualquer craft. Se faltarem ingredientes para tudo, pede o que eles permitirem (reduz o pedido a metade até caber) e tenta o resto mais tarde. Enquanto houver uma tarefa na fila para um item, não pede outra para esse item.
- **Redstone** (R / ¬R): pausa o gestor com ou sem sinal; por exemplo, liga-o a um Emissor de Nível para só fabricar enquanto houver energia de sobra.

## Interface de Máquinas

Um *gateway* industrial (caixa branca com módulos em calha DIN). Liga-o à rede e encosta-lhe **fornalhas, altos-fornos ou defumadores** (qualquer lado). A partir daí o [Autocrafting](Autocrafting.md) passa a conhecer as **receitas dessas máquinas** (fundição, alto-forno, defumador). Quando há alto-forno (minérios) ou defumador (comida), prefere-os por serem mais rápidos:

- envia o material para as fornalhas (até 16 de cada vez por fornalha, repartindo entre todas);
- põe **combustível** da rede quando a fornalha não tem (carvão/carvão vegetal primeiro, senão qualquer combustível);
- recolhe os resultados de volta para a rede.

Mais fornalhas = fundição mais rápida. Sem Interface de Máquinas, itens que só se obtêm por fundição aparecem como *Falta*.

A interface também comanda as **máquinas deste mod** (triturador, forno de ligas, montadora...) e **máquinas de outros mods** listadas em `craftMachines`. Ver [Autocrafting → Máquinas no autocrafting](Autocrafting.md#máquinas-no-autocrafting).

