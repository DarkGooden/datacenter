# Blocos e itens

![Galeria](images/gallery.png)

![Equipamento](images/screenshots/shot_equipment.png)

![Corredor quente com unidades de refrigeração](images/screenshots/shot_hot_aisle.png)

## Blocos

### Server Rack
<img src="images/items/server_rack_large.png" width="200" align="right">

O coração do armazenamento, desenhado como um **armário de servidores real** (tipo 42U): **2 blocos de altura**, estrutura de aço preta, calhas de montagem furadas, switch no topo, porta de vidro fumado à frente e porta perfurada atrás.

- **8 slots para Servidores 2U** (cada um com CPU, RAM e 2 discos — ver [Servidores e computação](Servidores-e-Computacao.md)). O aspeto de cada servidor depende do primeiro disco:
  - HDD → servidor com 8 baias 3.5" prateadas;
  - SSD → servidor com 7 baias 2.5" de patilha azul;
  - NVMe → servidor com 10 baias U.2 de patilha roxa.
  - Slot vazio → painel cego (blanking panel), como num rack a sério.
- **LED por baia**: verde fixo = online, a piscar = leitura/escrita, laranja = limitado, vermelho a piscar = crítico, apagado = sem rede.
- **LED de saúde** na orelha esquerda de cada servidor: azul = ok. O switch no topo pisca as luzes de ligação quando a rede está online.
- **Porta de vidro**: agachar + usar com a mão vazia (em qualquer metade). Abre as duas metades juntas.
- Coloca-se como uma porta: precisa de 2 blocos livres. Partir qualquer metade parte o rack inteiro.
- Cabos e ventoinhas ligam-se a **qualquer metade**.
- Gera calor conforme os discos instalados. Ver [Calor](Calor-e-Refrigeracao.md).
- Partir o rack deixa cair os discos com os itens lá dentro.

![GUI do rack](images/screenshots/gui_rack.png)

### Network Controller
<img src="images/items/controller.png" width="96" align="right">

Parece um **switch/controlador modular** real: gaveta de ventoinhas, 5 placas de linha com portas e luzes de ligação a piscar (quando está online), 4 fontes de alimentação. Tem frente (orienta-se para ti ao colocar). Alimenta e gere a rede. Guarda FE (200K por defeito), procura racks e terminais ligados a cada segundo e executa todas as operações de armazenamento. Acende quando está online. **Clicar** mostra: estado, nº de racks, armazenamento usado, energia e consumo.

### Storage Terminal
<img src="images/items/terminal.png" width="96" align="right">

Uma **consola KVM**: monitor num pé (o ecrã brilha e mostra a interface) e teclado à frente. Não é um bloco cheio. Interface para ver, guardar e tirar itens da rede. Ver [Primeiros passos](Primeiros-Passos.md#5-usar-o-terminal) para os controlos.

![Terminal](images/screenshots/gui_terminal.png)

### Fiber Optic Cable
<img src="images/items/fiber_cable.png" width="96" align="right">

Cabo de fibra **OM4 cor aqua** (o padrão dos datacenters), fino (2 px) e com marcas impressas; brilha ligeiramente no escuro. O ícone é um cabo de patch enrolado com conectores LC. Liga blocos da rede. Liga-se automaticamente a racks, terminais, controladores e outros cabos. Não transporta energia.

### In-Row Cooling Unit (Unidade de Refrigeração)
<img src="images/items/cooling_fan.png" width="96" align="right">

Unidade de refrigeração de precisão (como as que ficam entre/atrás dos racks): caixa branca, painel com LCD e LEDs, porta perfurada com as ventoinhas a rodar lá atrás. Arrefece todos os racks em que toca (qualquer face de qualquer metade — até 10 por rack). Cada unidade remove 0.05 °C/tick por defeito. O sítio realista é **atrás** dos racks (corredor quente).

### NOC Display (Ecrã NOC)
<img src="images/items/noc_display.png" width="96" align="right">

Ecrã de parede do "centro de operações": liga-se à rede como um terminal e mostra **ao vivo** estado, energia, armazenamento, carga de CPU, RAM e taxa de acertos da cache, racks/servidores, consumo, tarefas de crafting, e gráficos do histórico de carga do CPU e da temperatura máxima (40 s). Coloca-se contra uma parede (o ecrã fica virado para ti).

![Ecrã NOC](images/screenshots/shot_noc.png)

### Módulos de Importação / Exportação, Porta de Acesso, Interface de Máquinas
<img src="images/items/import_bus.png" width="64" align="right"><img src="images/items/access_port.png" width="64" align="right"><img src="images/items/machine_interface.png" width="64" align="right">

A **Porta de Acesso** mostra a rede a tubos e funis de outros mods como um inventário.

### Emissor de Nível, Gestor de Stock
<img src="images/items/level_emitter.png" width="64" align="right"><img src="images/items/stock_keeper.png" width="64" align="right">

O **Emissor de Nível** dá um sinal de redstone conforme o stock de um item; o **Gestor de Stock** mantém itens fabricados até uma quantidade. Ver [Importação, exportação e máquinas](Importacao-e-Exportacao.md#emissor-de-nível).

Ver [Importação, exportação e máquinas](Importacao-e-Exportacao.md).

### Painel de Contenção
<img src="images/items/containment_panel.png" width="96" align="right">

Vidro com moldura para fechar os corredores: por cima do corredor frio ou quente, dá +25 % de arrefecimento a ar aos racks e arrays de cada lado contido. Ver [Calor e refrigeração](Calor-e-Refrigeracao.md#contenção-de-corredores).

### Consola de Faturação e contratos
<img src="images/items/billing_console.png" width="96" align="right"><img src="images/items/contract_enterprise.png" width="64" align="right">

A **Consola de Faturação** leva até 9 **contratos de alojamento** (Básico, Empresarial, Corporativo, com Picos e de Armazenamento). Cada contrato aluga núcleos de CPU ou espaço livre e paga esmeraldas a cada ciclo em que o uptime cumpre o SLA. Ver [Clientes e faturação](Contratos-e-Faturacao.md).

### Fornecedor de Hardware
<img src="images/items/hardware_supplier.png" width="96" align="right">

O **Fornecedor de Hardware** vende peças pelas esmeraldas que os clientes pagam, com mais ofertas à medida que a empresa cresce de Garagem para Colocation e Hyperscaler. Não precisa de rede. Ver [Fases da empresa](Contratos-e-Faturacao.md#fases-da-empresa).

### Mainframe Exascale e Prémio Uptime
<img src="images/items/exascale_mainframe.png" width="96" align="right"><img src="images/items/uptime_award.png" width="64" align="right">

O **Mainframe Exascale** é o objetivo final: um supercomputador que fica online com 256 núcleos a mais e conta um dia inteiro de cinco noves com 3 contratos Enterprise. O **Prémio Uptime** é o troféu. Ver [Objetivo final](Contratos-e-Faturacao.md#objetivo-final-mainframe-exascale).

### Consola Cripto, DataCoin e Carteira

> Desligados na 0.9.0: voltam numa versão futura.

<img src="images/items/crypto_console.png" width="96" align="right"><img src="images/items/datacoin.png" width="64" align="right"><img src="images/items/wallet.png" width="64" align="right">

A **Consola Cripto** põe as GPUs da rede a minerar **DataCoin** e mostra o saldo da rede. Também tira e deposita moedas, troca-as por esmeraldas e compra componentes na loja. A **Carteira** guarda DataCoin como saldo pessoal. Ver [DataCoin](DataCoin.md).

### Fornecedor de Padrões e Padrão de Processamento
<img src="images/items/pattern_provider.png" width="96" align="right"><img src="images/items/processing_pattern.png" width="64" align="right">

O **Padrão de Processamento** define uma receita de máquina: itens e fluidos que entram, itens que saem. O **Fornecedor de Padrões**, encostado à máquina, deixa o autocrafting usá-lo. Ver [Autocrafting](Autocrafting.md#padrões-de-processamento).

### Chiller Arrefecido a Água
<img src="images/items/chiller.png" width="96" align="right">

Arrefece todos os racks e storage arrays num raio de 8 blocos, com FE e água (uma fonte de água ao lado enche o tanque). Ver [Calor e refrigeração](Calor-e-Refrigeracao.md#chiller-arrefecido-a-água).

### Tanque de imersão e torre de arrefecimento
<img src="images/items/immersion_tank.png" width="96" align="right">

O **Tanque de Refrigeração por Imersão** arrefece muito os racks e arrays em que encosta. A **Torre de Arrefecimento** é um multibloco 3×5×3 que duplica os chillers por perto e os dispensa de água. Ver [Calor e refrigeração](Calor-e-Refrigeracao.md).

### Gateway Cloud, Terminal Cloud e Cartão de Ligação
<img src="images/items/cloud_gateway.png" width="96" align="right">

O **Gateway Cloud** publica a rede. O **Terminal Cloud** chega-lhe a partir de qualquer sítio, até de outra dimensão, com latência e um custo em FE por ação. O **Cartão de Ligação Cloud** emparelha os dois. Ver [Cloud](Cloud.md).

### Terminal sem Fios
<img src="images/items/wireless_terminal.png" width="96" align="right">

Um Storage Terminal na mão. Usa-o num Gateway Cloud para o ligar; depois abre-o em qualquer sítio: direto até 64 blocos do gateway, pela cloud mais longe. Ver [Cloud](Cloud.md#terminal-sem-fios).

### Manual do Datacenter
<img src="images/items/manual.png" width="96" align="right">

Faz-se com um livro e um Cabo de Fibra Ótica; usa-o (clique direito) para ler.

Com o mod **GuideME** instalado (vem nos modpacks Uptime), o Manual abre o **guia do jogo**: 13 páginas com cenas 3D que se rodam com o rato (os corredores frio e quente, o chiller, o interior dos multiblocos em corte). Com o cursor num item do mod, carrega em **G** para abrir a página dele. As quests dos modpacks têm links para a página certa. O guia está em inglês e português.

Sem o GuideME, o Manual abre o livro de 17 páginas: energia, rede, servidores, SAN, terminal, calor, armazenamento, logística, automação, cloud, multijogador, chips, fluidos, contenção, clientes e padrões.

![Manual do Datacenter aberto](images/screenshots/gui_manual.png)

### Consola SAN
<img src="images/items/san_console.png" width="96" align="right">

Appliance de gestão da SAN: dá nome aos 8 volumes (LUNs), atribui cada servidor de armazenamento, array e biblioteca de fitas a um LUN e escolhe os LUNs que cada terminal, módulo e o autocrafting podem usar. Ver [SAN](SAN.md).

### Storage Array
<img src="images/items/storage_array.png" width="96" align="right">

Prateleira de **12 discos** num só volume **RAID 0, 1, 5, 6 ou 10**, com hot spares, reconstrução automática e modo degradado. Os LEDs de cada disco mostram o estado (azul: ok, âmbar: a reconstruir, branco: reserva, vermelho: problema). Ao partir, guarda os discos e os dados no item. Ver [Storage Array](Storage-Array.md).

### Tape Library (Biblioteca de Fitas)
<img src="images/items/tape_library.png" width="96" align="right">

**Arquivo frio**: guarda até 6 **cartuchos LTO** (1 048 576 itens e 255 tipos cada). Não aquece e gasta só 2 FE/t, mas o robô só move **4 itens por tick** (80/s) a ler ou escrever. A rede enche **primeiro os racks** e só escreve em fita quando eles estão cheios; ao tirar itens também tenta os racks primeiro. Os itens em fita aparecem no terminal como os outros. Os cartuchos não cabem nos servidores.

### Creative UPS
<img src="images/items/creative_power.png" width="96" align="right">

Uma **UPS de torre** com LCD (bateria cheia + raio) e risca roxa de "criativo". Só em criativo. Empurra FE infinita para todos os blocos vizinhos. Útil para testes.

## Itens

### Discos

| | Disco | Capacidade | Tipos | Calor | Energia |
|---|---|---|---|---|---|
| <img src="images/items/hdd_drive.png" width="48"> | **HDD** 3.5" | 8 192 itens | 32 | x1.0 | x1.0 |
| <img src="images/items/ssd_drive.png" width="48"> | **SSD** 2.5" | 32 768 itens | 63 | x0.6 | x1.5 |
| <img src="images/items/lto_tape.png" width="48"> | **Fita LTO** | 1 048 576 itens | 255 | x0 | x0 |
| <img src="images/items/nvme_drive.png" width="48"> | **NVMe** M.2 | 131 072 itens | 63 | **x1.8** | x2.5 |

- O conteúdo fica guardado no próprio item (podes transportar discos cheios).
- A barra por baixo do ícone mostra quanto está cheio (verde → vermelho).
- O tooltip mostra itens, tipos e os multiplicadores.
- Não podes guardar na rede um item que já traga dados: um disco **com itens**, um servidor com discos cheios, um Storage Array ou biblioteca partidos com dados, nem caixas de shulker ou bolsas com esses itens (evita armazenamento infinito encaixado).

**Escolha:** o SSD é o equilíbrio; o NVMe tem 4x a capacidade do SSD mas aquece quase 3x mais — precisa de boa refrigeração.

### Servidores, placas-mãe, SO, CPUs e RAM

| | Item | |
|---|---|---|
| <img src="images/items/server_1u.png" width="48"> | **Servidor 1U** | 2 baías · sem PCIe · aquece ×1.3 |
| <img src="images/items/server_2u.png" width="48"> | **Servidor 2U** | 4 baías · 1 PCIe |
| <img src="images/items/server_4u.png" width="48"> | **Servidor 4U** | 8 baías · 2 PCIe · aquece ×0.8 |
| <img src="images/items/motherboard_single.png" width="48"> | **Placa-Mãe Single-Socket** | 1 CPU · 4 DIMM |
| <img src="images/items/motherboard_dual.png" width="48"> | **Placa-Mãe Dual-Socket** | 2 CPU · 8 DIMM |
| <img src="images/items/os_compute.png" width="48"> | **Media: SO de Computação** | nó de computação |
| <img src="images/items/os_storage.png" width="48"> | **Media: SO de Armazenamento** | nó de armazenamento |
| <img src="images/items/os_hypervisor.png" width="48"> | **Media: Hipervisor** | ambos, a 75 % |
| <img src="images/items/cpu_basic.png" width="48"> | **CPU de 8 núcleos** | calor x1 |
| <img src="images/items/cpu_pro.png" width="48"> | **CPU de 16 núcleos** | calor x2 |
| <img src="images/items/cpu_extreme.png" width="48"> | **CPU de 64 núcleos** | calor x5 |
| <img src="images/items/ram_16gb.png" width="48"> | **RAM 16 GB** | |
| <img src="images/items/ram_64gb.png" width="48"> | **RAM 64 GB** | |
| <img src="images/items/ram_16gb_ecc.png" width="48"> | **RAM ECC 16 GB** | protege contra corrupção (hardcore) |
| <img src="images/items/ram_64gb_ecc.png" width="48"> | **RAM ECC 64 GB** | protege contra corrupção (hardcore) |
| <img src="images/items/gpu_basic.png" width="48"> | **GPU** | +4 crafts/tick |
| <img src="images/items/gpu_pro.png" width="48"> | **GPU Pro** | +16 crafts/tick |

Detalhes em [Servidores e computação](Servidores-e-Computacao.md).

### Produção

Máquinas, multiblocos, energia, minérios, ligas e os chips intermédios estão em [Produção](Producao.md), [Multiblocos](Multiblocos.md) e [Fabrico de chips](Fabrico-de-Chips.md).

![Produção](images/gallery_production.png)

### Circuit Board
<img src="images/items/circuit_board.png" width="64" align="right">

Componente base usado em quase todas as receitas.
