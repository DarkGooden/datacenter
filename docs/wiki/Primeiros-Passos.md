# Primeiros passos

Montar uma rede mínima demora 2 minutos. Vais precisar de:

| Quantidade | Item |
|---|---|
| 1 | Network Controller |
| 1 | Server Rack |
| 1+ | Servidor 2U |
| 1+ | CPU de 8 núcleos |
| 1+ | RAM 16 GB |
| 1+ | Disco (HDD para começar) |
| 1 | Storage Terminal |
| alguns | Fiber Optic Cable |
| 1+ | Cooling Unit (recomendado) |
| — | Uma fonte de FE (gerador de outro mod, ou a Creative UPS em criativo) |

## 1. Energia → Controlador

Coloca o **Network Controller** e encosta-lhe uma fonte de energia FE (qualquer mod: Mekanism, Thermal, Powah, etc.). O controlador **só recebe energia diretamente** — os cabos de fibra não transportam FE.

Quando tiver energia suficiente, o controlador **acende**. Clica nele para ver o estado da rede.

## 2. Ligar a rede

Liga o controlador ao rack e ao terminal com **Fiber Optic Cable**. Racks, terminais e controlador também passam o sinal entre si quando encostados, por isso podes pôr racks lado a lado.

> ⚠️ Só pode existir **um controlador por rede**. Dois controladores ligados entram em conflito e a rede desliga.

## 3. Servidores no rack

Coloca o **Server Rack** (ocupa 2 blocos de altura) e clica nele. Põe um **Servidor 2U** num dos 8 slots e clica no **⚙** por baixo dele. No ecrã do servidor coloca **1 CPU**, **1 RAM** e **1 disco**: o servidor **arranca** e o disco fica disponível na rede. Sem CPU e RAM nada funciona. Ver [Servidores e computação](Servidores-e-Computacao.md).

Os discos guardam os itens **dentro do próprio item**; ao tirar um servidor ou partir o rack, tudo sai junto.

Agachar + clicar (mão vazia) abre e fecha a **porta de vidro**.

## 4. Usar o terminal

Clica no **Storage Terminal**:

| Ação | Efeito |
|---|---|
| Clique esquerdo num item | Tira um stack |
| Clique direito num item | Tira meio stack |
| Shift + clique num item | Manda um stack para o inventário |
| Clique com item na mão (sobre a grelha) | Guarda tudo o que tens na mão |
| Clique direito com item na mão | Guarda 1 |
| Shift + clique no teu inventário | Guarda esse stack na rede |
| Roda do rato | Scroll |

A caixa de pesquisa filtra pelo nome; `@mod` filtra pelo mod (ex.: `@minecraft ferro`). O botão **#/A/@** muda a ordenação (quantidade, nome, mod). Em cima vês o espaço usado e tipos, e à direita os núcleos e a RAM da rede; em baixo à direita a energia. O botão **⚒** abre o [Autocrafting](Autocrafting.md).

## 5. Arrefecer

Cada disco aquece o rack. Põe **Cooling Units** encostadas aos racks (qualquer lado, qualquer metade — atrás dos racks é o mais realista). Ver [Calor e refrigeração](Calor-e-Refrigeracao.md).

![Racks com ventoinhas](images/screenshots/shot_close_day.png)
