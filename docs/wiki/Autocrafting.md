# Autocrafting

> **Com o JEI:** com um Terminal de Armazenamento aberto, o botão **+** de uma receita de mesa de crafting, fornalha, alto-forno ou defumador pede à rede para **fabricar** esse item: 1 vez, ou um stack com **Shift**. O planeador escolhe a receita a partir do stock da rede, como no separador ⚒.

A rede sabe fabricar **qualquer receita da mesa de crafting** (vanilla e de outros mods) e, com uma [Interface de Máquinas](Importacao-e-Exportacao.md), **receitas de fornalhas, das máquinas deste mod e de máquinas de outros mods** usando os itens guardados, e fabrica **os intermédios em falta** sozinha (troncos → tábuas → paus → …). Não precisas de padrões.

![Separador de autocrafting](images/screenshots/gui_craft.png)

## Pedir um craft

1. Abre o **Storage Terminal** e clica no botão **⚒** (ao lado da pesquisa). O título passa a *Autocrafting* e a grelha mostra tudo o que se pode fabricar (a pesquisa funciona).
2. Clica num item:
   - **esquerdo** → 1 craft (ex.: 4 tábuas),
   - **direito** → 8 crafts,
   - **Shift** → 64 crafts.
3. A linha de baixo mostra o resultado: *A fabricar 64 × Baú (2 passos)*, ou o que falta (*Falta: 3× Tronco de carvalho*), ou se precisas de mais RAM.
4. Em cima vês *Tarefas: 2 · 66%*. O botão **☰** abre a **fila de tarefas**.

### Fila de tarefas

![Fila de tarefas: um farol e um conduto à espera](images/screenshots/gui_jobs.png)

Cada tarefa aparece como um item com a quantidade e uma barra de progresso (laranja: à espera de ingredientes ou de uma máquina; verde: a correr). O tooltip mostra o número da tarefa, os itens e a percentagem.

- **Clique** numa tarefa: cancela só essa.
- **Shift + clique**: cancela todas.
- **☰** outra vez volta às receitas. Quando a fila esvazia, o terminal volta sozinho às receitas.

Os itens já fabricados ficam na rede; os ingredientes que ainda não foram usados nunca saíram dela.

### Manter em stock

Para a rede fabricar sozinha sempre que um item baixa de uma quantidade, usa um [Gestor de Stock](Importacao-e-Exportacao.md#gestor-de-stock): até 9 itens, cada um com a sua quantidade.

Os itens fabricados vão para a rede. Sobras (baldes vazios, etc.) também. Se a rede estiver cheia, caem por cima do controlador.

## Requisitos

| Recurso | Para quê |
|---|---|
| **CPU** | Sem núcleos não há tarefas. Faz `núcleos / 8` crafts por tick (mínimo 1). Os núcleos alugados a [clientes](Contratos-e-Faturacao.md) não contam, nem as GPUs a minerar [DataCoin](DataCoin.md). Os núcleos alugados na cloud com DataCoin contam. |
| **GPU** | Cada GPU soma +4 (GPU) ou +16 (GPU Pro) crafts por tick. |
| **Máquinas** | Para receitas de fundição e de processamento: fornalhas ou máquinas encostadas a uma Interface de Máquinas (ver abaixo). |
| **RAM** | Uma tarefa pode envolver até `256 itens × GB`. Uma tarefa de 64 baús (~1 200 itens) precisa de ~5 GB. |
| **Energia** | Cada craft custa `operationCost` FE. |

Até **8 tarefas** em fila; correm por ordem. Se um ingrediente desaparecer a meio (alguém o tirou), a tarefa fica à espera até voltar a haver, e entretanto **as tarefas seguintes correm**. Uma tarefa sem qualquer progresso durante 5 minutos (`craftStallTimeout`) é retirada da fila.

O autocrafting só usa como ingrediente itens **de fábrica**: itens encantados, danificados, com nome, cheios (caixas de shulker, discos com dados ou com SO, servidores com peças) nunca são gastos.

## Como funciona (planeamento)

- Para cada ingrediente com várias opções (ex.: *qualquer tábua*), escolhe a que tens em maior quantidade; se não tiveres nenhuma, escolhe uma que se possa fabricar.
- Entre várias receitas para o mesmo item, prefere a que tem todos os ingredientes em stock; se nenhuma tiver, prefere uma cujos ingredientes em falta se possam fabricar (paus a partir de tábuas, não de bambu).
- Recursão até 12 níveis; receitas que consomem o próprio resultado (tingir, reparar) são ignoradas.

## Máquinas no autocrafting

Tudo o que encostas a uma [Interface de Máquinas](Importacao-e-Exportacao.md) passa a contar para o planeador.

| Máquina | O que faz |
|---|---|
| **Fornalha, alto-forno, defumador** | Fundição. O planeador prefere o alto-forno para minérios e o defumador para comida, porque são mais rápidos. |
| **Máquinas deste mod** | Triturador, forno de ligas, prensa, trefiladora, montadora, reator químico, etc., com as receitas **determinísticas**: a saída principal é certa, sem probabilidade nem binning. Os multiblocos funcionam quando estão formados. A litografia precisa da fotomáscara no slot da ferramenta, que tens de pôr tu. |
| **Máquinas de outros mods** | As que estiverem em `craftMachines` (`[compute]`), no formato `bloco=tipo de receita`, por exemplo `create:millstone=create:milling`. |

- **Envio:** a rede envia **uma execução de cada vez** a cada máquina livre e espalha o trabalho por todas. Uma máquina deste mod só recebe material se as entradas não tiverem outra coisa e se tiver no máximo 4 execuções em fila.
- **Recolha:** a cada 0,5 s a rede recolhe o resultado. Nas máquinas deste mod recolhe também os **subprodutos**, para a máquina nunca entupir.
- **Outros mods:** a rede usa a *capability* de itens da máquina. Põe os ingredientes pelo lado que toca na interface e tira de lá o resultado.
  - Máquinas que precisam de fluidos: usa um [Padrão de Processamento](#padrões-de-processamento). A energia própria e as ferramentas são da tua responsabilidade.
  - As receitas de outros mods que só sabem o resultado depois de ver o input são ignoradas.

Exemplo, pó de cobre a partir de lingotes: o planeador vê a receita do triturador, envia `1 lingote de cobre` por execução e recolhe o pó.

## Padrões de processamento

Para máquinas que o planeador não conhece, ou receitas com **fluidos**, define tu a receita num **Padrão de Processamento**:

1. **Faz um padrão:** 2 papéis, redstone e lápis-lazúli.
2. **Abre-o:** usa o padrão na mão (clique direito).
   - Até **9 itens** de entrada, à esquerda: clica num slot com o item. O clique esquerdo copia o stack inteiro e o direito só um.
   - Até **3 fluidos** de entrada, ao meio: clica com um balde ou tanque cheio.
   - Até **3 itens** de saída, à direita. A **primeira saída** é a que o autocrafting planeia; as outras são subprodutos e também são recolhidas.
   - Até **3 fluidos** de saída, na coluna da direita: clica com um balde ou tanque cheio. Um padrão só com fluidos de saída serve para fazer esse fluido.
   - **Quantidades:** a roda do rato muda ±1 nos itens e ±100 mB nos fluidos. Com Shift, ±16 e ±1000 mB.
   - **Limpar:** mão vazia limpa um slot; agachar + usar limpa o padrão todo.
3. Põe o padrão num **Fornecedor de Padrões** encostado à máquina. O fornecedor vira-se para o bloco em que o colocas e leva até 9 padrões. Tem de estar ligado à rede: toca num cabo ou noutro bloco da rede. Numa fornalha vanilla, pode estar em qualquer face: põe os ingredientes na entrada, não no combustível.
4. O item da primeira saída aparece no separador ⚒ do terminal. O Gestor de Stock e o JEI também o podem pedir.

Os padrões têm **prioridade** sobre as receitas normais do mesmo item.

![Editor de um padrão de um cadinho: 4 pedregulho e 1 carvão dão 1000 mB de lava](images/screenshots/gui_pattern.png)

**Como corre:**
- **Envio:** a cada 0,5 s a rede põe na máquina **uma execução**: os itens pela *capability* de itens e os fluidos pela de fluidos. Só envia se a máquina aceitar tudo.
- **Recolha:** a rede tira da máquina as saídas do padrão e deixa lá o resto. A tarefa avança quando volta a primeira saída.
- **Vários fornecedores:** o mesmo padrão em vários fornecedores (e máquinas) reparte o trabalho por todos.
- **Fluidos de entrada:** saem da rede ([fluidos na rede](Primeiros-Passos.md#fluidos)).
- **Fluidos de saída:** a rede tira-os do tanque da máquina e guarda-os.
- **Fluidos em falta:** se um padrão da rede dá esse fluido, o planeador corre-o primeiro, como faz com os itens intermédios. Por exemplo, para fazer obsidiana com 1000 mB de lava, corre antes o padrão que faz lava. Se nenhum padrão o dá, o pedido diz quanto falta, por exemplo *Falta: 1000 mB Água*.

![Fornecedor de Padrões com dois padrões](images/screenshots/gui_provider.png)

## Comando de admin

```
/datacenter craft <x y z do controlador> <item> [quantidade]
```

Pede um craft diretamente ao controlador (nível de permissão 2). Útil em servidores e nos testes automáticos.

```
/datacenter cancel <x y z do controlador> [tarefa]
```

Cancela a tarefa número *tarefa* (1 = a primeira da fila) ou, sem número, todas.
