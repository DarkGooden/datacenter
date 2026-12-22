# Primeiros passos

Para montar uma rede mínima vais precisar de:

| Quantidade | Item |
|---|---|
| 1 | Network Controller |
| 1 | Server Rack |
| 1+ | Servidor 2U |
| 1+ | Placa-Mãe Single-Socket |
| 1+ | CPU de 8 núcleos |
| 1+ | RAM 16 GB |
| 2+ | Discos (um de arranque + um de dados; HDD para começar) |
| 1 | Media de instalação: SO de Armazenamento ou Hipervisor |
| 1 | Storage Terminal |
| 1 | Consola SAN |
| alguns | Fiber Optic Cable |
| 1+ | Cooling Unit (recomendado) |
| — | Uma fonte de FE: o Gerador a Combustão do mod, um gerador de outro mod ou a Creative UPS em criativo |

> 📖 Um **Manual do Datacenter** (livro + Cabo de Fibra Ótica) resume tudo isto no jogo. Os **avanços** do mod (separador *Advanced Datacenter*) marcam os passos seguintes: servidores, terminal, arrays, fitas, refrigeração, chips, cloud e automação.
>
> 🚨 Há também seis **avanços de incidente**, escondidos até acontecerem: um rack ou array em temperatura crítica, a rede sem energia, um contrato abaixo do SLA, um cliente que cancela, contratos com mais núcleos do que a rede tem, e um disco que entra num array com dados e fica de reserva em vez de dar espaço. Ganha-o o dono da rede, os membros e quem estiver até 32 blocos. Nos modpacks Uptime, cada um abre uma quest que explica o que correu mal e como evitar.

No modo de receitas **REALISTIC** (o padrão), os CPUs, a RAM e os discos saem das [cadeias de produção](Producao.md). Se só queres o armazenamento, usa `recipeMode = SIMPLE` e `requireMapping = false` na [configuração](Configuracao.md).

## 1. Energia → Controlador

Coloca o **Network Controller** e liga-lhe uma fonte de energia FE: um **Gerador a Combustão** com **Cabos de Energia de Cobre**, ou um gerador de qualquer mod (Mekanism, Thermal, Powah, etc.). Os cabos de fibra **não** transportam FE. Ver [Energia](Energia.md).

Quando tiver energia suficiente, o controlador **acende**. Clica nele para ver o estado da rede.

## 2. Ligar a rede

Liga o controlador ao rack e ao terminal com **Fiber Optic Cable**. Racks, terminais e controlador também passam o sinal entre si quando encostados, por isso podes pôr racks lado a lado.

> ⚠️ Só pode existir **um controlador por rede**. Dois controladores ligados entram em conflito e a rede desliga.

> 💡 Com o **Jade** instalado, olhar para um bloco da rede mostra se está online; o controlador mostra também o dono, a carga de CPU e as tarefas.

![Jade a olhar para o controlador](images/screenshots/hud_jade_controller.png)

## 3. Servidores no rack

Coloca o **Server Rack** (ocupa 2 blocos de altura) e clica nele. Põe um **Servidor 2U** num dos 8 slots e clica no **⚙** por baixo dele. No ecrã do servidor:

1. Coloca a **placa-mãe**, **1 CPU** e **1 RAM**.
2. Põe um **disco vazio** na ranhura de arranque (**OS**) e a **pen de instalação** ao lado. Carrega em **Instalar SO** e espera 20 s.
3. Põe **discos de dados** nas baías de baixo.

Quando o estado passar a **Ligado · SO de Armazenamento**, o servidor serve os discos à rede. Ver [Servidores e computação](Servidores-e-Computacao.md).

Os discos guardam os itens **dentro do próprio item**; ao tirar um servidor ou partir o rack, tudo sai junto.

Agachar + clicar (mão vazia) abre e fecha a **porta de vidro**.

## 4. Mapear o armazenamento (SAN)

Coloca uma **Consola SAN** ligada à rede e abre-a:

1. No separador **Armazenamento**, carrega no botão **—** do servidor para o pôr no **LUN 0**.
2. No separador **Hosts**, liga o quadrado **0** do teu terminal e do *motor de autocrafting*.

Sem este passo, o terminal fica vazio. Ver [SAN](SAN.md).

## 5. Usar o terminal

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

### Fluidos

A rede guarda **fluidos** além de itens. No terminal, um fluido aparece como uma gota da cor dele, com a quantidade em mB:

- **Despejar**: com um balde (ou tanque) cheio no cursor, **clique direito** na grelha.
- **Encher**: com um balde vazio no cursor, **clique** no fluido.
- 1000 mB (um balde) ocupam o espaço de 1 item nos discos, arrays e fitas.
- Para automatizar, usa [módulos ou a Porta de Acesso](Importacao-e-Exportacao.md#fluidos).

## 6. Arrefecer

Cada disco aquece o rack. Põe **Cooling Units** encostadas aos racks (qualquer lado, qualquer metade — atrás dos racks é o mais realista). Ver [Calor e refrigeração](Calor-e-Refrigeracao.md).

![Racks com ventoinhas](images/screenshots/shot_close_day.png)
