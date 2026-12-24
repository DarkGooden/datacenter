# Changelog

## 0.11.0 — Operações (2026-12-24)

- **Tickets de incidente** (config `[incidents]`, desligado por defeito; os packs Uptime ligam-no): uma rede online, com dono e com contratos tem de vez em quando um incidente com prazo, que chega no chat ao dono, aos membros e a quem estiver perto, com coordenadas clicáveis:
  - **Onda de calor**: +15 °C no ambiente da rede durante 3 minutos; resolvido se nenhum rack ou array ficar crítico
  - **Disparo dos geradores**: durante 90 s o controlador só recebe energia das baterias; resolvido se a rede não cair
  - **Fonte avariada**: um servidor vai abaixo até se usar um **módulo PSU** no rack (5 minutos de prazo)
  - **Fibra cortada**: um cabo de fibra parte-se; resolvido se voltar a estar um cabo no sítio em 5 minutos
  - Quatro avanços escondidos novos, e `/datacenter incident <controlador> <tipo>|resolve` para admins
- **Empresa** (config `[company]`): cada dono de rede tem uma empresa que sobe de **Garagem** para **Colocation** (120 faturados) e **Hyperscaler** (1200), anunciado no chat e com conquistas. Com `stageGating`, os contratos Enterprise ficam **em espera** até Colocation
- **Fornecedor de Hardware**: bloco novo que vende peças por esmeraldas no ecrã de trocas; as ofertas de fases mais altas aparecem esgotadas até lá chegares (`supplierOffers`)
- **Classificação**: `/sla`, `/sla top` e `/sla tickets` para todos; objetivos `dc_revenue` e `dc_sla` no scoreboard (`leaderboardSidebar` mostra-os na barra lateral); `/datacenter season reset` começa uma temporada nova
- **Temperatura ambiente por dimensão** (config `[ambient]`): Nether 40 °C, Lua −30 °C, órbitas −40 °C, Vénus 60 °C... Os racks não arrefecem abaixo dela e o arrefecimento a ar cresce com a diferença. Opção `biomeAmbient` para desertos e neve. Conquista nova **Uptime Fora da Terra**: cumprir um ciclo de SLA com a consola fora do Overworld

## 0.10.1 — Playtest 6 e guia (2026-12-22)

- **Os cabos de energia aceitam FE de outros mods**: um Furnator do Powah, um motor do Create: New Age ou um gerador do Mekanism encostado ao cabo passa a alimentar a rede (config `cableAcceptsForeign`). Antes só os geradores e as baterias do mod empurravam energia pelos cabos, e o Furnator ficava cheio sem dar nada
- **Prioridade à carga do datacenter**: o controlador, o chiller e o arrefecimento recebem energia antes das máquinas de produção (config `gridItPriority`). No playtest, o forno de arco esvaziou a rede e os contratos caíram (o Empresarial foi cancelado)
- **Máquinas escolhem a receita certa**: uma receita só arranca se nenhum item carregado lhe for estranho, e entre as que servem ganha a mais completa. Antes, o montador gastava o vidro e a prata da lente DUV a fazer fotomáscaras em branco enquanto o jogador ainda a carregava, e a lente nunca saía
- **Fluido Dielétrico** no reator químico: 2 pó de carvão + 2 frascos (sem slime). Tinha os mesmos ingredientes do fotorresiste e o reator fazia fluido quando se queria fotorresiste
- Wiki: o Forno de Arco leva 22 carcaças refratárias (não 20); o Fluido Dielétrico já não leva slime
- **Instalador do SO diz porque não arranca**: num rack crítico (sobreaquecido) a mensagem era *The rack is offline*; agora diz que está crítico e que tem de arrefecer abaixo de 70 °C
- Bot de testes (`/dcbot`): `break` recusa fluidos, `useon` já não rebenta quando o item se gasta, `goto` nada debaixo de água, os chunks do bot recebem ticks aleatórios (as plantas crescem), e o que não cabe no inventário cai aos pés do bot em vez de ser atirado
- Bot de testes: `break` recusa blocos duros sem a ferramenta certa (não dariam nada); o bot monta veículos (`startRiding`, `rideTick` sem pacotes, conduz o veículo no servidor); novos `land <dimensão>` (escolha do planeta no foguetão do Ad Astra), `jump`, `sneakon` (shift+clique), e `useon` aceita qualquer entidade

- **Guia no jogo (GuideME)**: com o GuideME instalado, o Manual abre um guia de 13 páginas com cenas 3D (corredores, chiller, multiblocos em corte), em inglês e português; a tecla **G** num item do mod abre a página dele. Sem o GuideME continua o livro de sempre
- **Avanços de incidente**: seis avanços escondidos (sobreaquecimento, apagão, falha de SLA, cliente cancelou, núcleos a menos, disco de reserva) para o dono, os membros da rede e quem estiver até 32 blocos. Os modpacks usam-nos para explicar cada falha no momento em que acontece

## 0.10.0 — Objetivo final (2026-12-20)

- **Mainframe Exascale**: um bloco de rede novo, o fim do jogo. Fica online quando a rede tem os núcleos dos contratos e mais 256 (conquista **Exascale**). Com 3 contratos Enterprise e nem um segundo em baixo durante um dia inteiro seguido dá a conquista **Cinco Noves a Sério**. Clicar nele mostra a contagem. Configs novas em `[mainframe]`
- **Prémio Uptime**: um troféu decorativo, sem receita (a recompensa dos modpacks Uptime)

## 0.9.0 — Crypto desligada (2026-12-19)

- **A Consola Cripto, o DataCoin e a Carteira ficam desligados por agora**: não aparecem no jogo, no JEI nem no menu criativo, e o comando `/datacenter crypto` saiu. O código fica no mod (`Features.CRYPTO`) e as receitas, o avanço e a loot table estão em `src/main/disabled/crypto`, para voltarem numa versão futura
- Num mundo antigo, as Consolas Cripto colocadas e os itens DataCoin e Carteira desaparecem ao carregar

## 0.8.3 — Playtest 5 (2026-12-18)

- A energia até aos 10 % (`gridReserve`) reparte-se por igual entre os consumidores abaixo dela. Na 0.8.2 o controlador ficava com tudo e, com pouca geração, o chiller ficava sem energia e os racks aqueciam
- O chiller guarda a margem de arranque e paragem mesmo quando lhe falta energia ou água (antes, uma falta de FE fazia-o esperar pelos 21 °C para voltar a arrancar)

## 0.8.2 — Playtest 4 (2026-12-18)

- **O Banco de Baterias carrega com uma base pequena:** os geradores enchem o controlador só até 10 % (config nova `gridReserve`), depois carregam o banco e só então o resto do controlador; o banco descarrega só até esses 10 %. Antes o banco ficava vazio enquanto o buffer de 200 000 FE do controlador não enchesse
- **Chiller com margem:** um chiller parado arranca quando um rack passa 1 °C acima do ambiente e pára quando todos estão a menos de 0,1 °C (configs novas `chillerStart` e `chillerStop`). Antes ligava e desligava a cada tick perto dos 20 °C
- Bot de teste: `place` com um balde cheio despeja-o

## 0.8.1 — Playtests (2026-12-17)
Correções dos dois primeiros playtests dos modpacks Uptime, jogados pelo Claude com o bot de teste.

- **Bot de teste** `/dcbot` (config nova `[dev] botCommands`, desligada por defeito): um jogador de sobrevivência controlado por comandos, para o Claude testar os modpacks por RCON sem cliente nem screenshots. Ver [Desenvolvimento](docs/wiki/Desenvolvimento.md#bot-de-teste-dcbot)
- Bot de teste, depois do primeiro playtest: atravessa portais (`portal`) e guarda a dimensão; `useitem` (comer, lixa do Create); `use` com um balde ou isqueiro funciona como no cliente; `pickup`; avisa quando o inventário está cheio e quando a ferramenta parte; vê um bloco por qualquer face; `surface` sobre água vai para a margem; `menu` mostra os slots dos itens do bot (`bag`)
- **Receitas para o início, sem ir longe** (do primeiro playtest): Fibra com lingotes de cobre em vez de prismarine (rende 4), Cabo de Energia com lã em vez de alga seca e, no modo SIMPLE, Circuit Board com cobre em vez de quartzo (rende 1) e CPU de 8 núcleos com ametista em vez de quartzo
- O ⚙ de um servidor no rack também responde ao botão de menu 0–7 (o mesmo que o pacote do ecrã)
- **Calor com equilíbrio** (do segundo playtest): o arrefecimento a ar é proporcional à diferença para os 20 °C, por isso cada carga estabiliza numa temperatura (config nova `coolingReference`). Antes o rack ficava nos 20 °C ou subia até crítico, sem meio-termo
- **Falhas de SLA perdoadas:** cada ciclo limpo apaga uma falha anterior (config nova `contractForgive`, ligada por defeito). Um apagão já não cancela um contrato
- O Chiller fica em repouso (sem FE nem água) quando nada ao alcance está acima da temperatura ambiente
- O Stock Keeper pede o que os ingredientes permitem quando não chegam para tudo, em vez de não pedir nada
- O Fornecedor de Padrões encostado a uma fornalha vanilla põe os ingredientes na entrada (antes iam para o slot do combustível e o padrão nunca corria)
- Os contratos levam 1 papel em vez de 2
- Mensagem do terminal sem computação: diz que falta um servidor com o SO de computação (o SO de armazenamento não dá núcleos)
- O Stock Keeper espera que a tarefa de um item acabe antes de pedir outra (do terceiro playtest: uma 2.ª tarefa contava os mesmos materiais e ficava parada para sempre)
- Bot de teste: `take <item> <n>` tira exatamente n (antes tirava sempre uma pilha inteira); `mobs`, `attack`, `useon` (tesoura numa ovelha), `take`/`store` no terminal, `san` para o ecrã SAN, `place` com direção, `pickup` com raio maior

## Publicação (2026-12-08)

- Repositório público e wiki publicada no GitHub (português e inglês)
- A 0.8.0 está no [Modrinth](https://modrinth.com/mod/advanced-datacenter) como beta (em revisão)
- Modpacks à volta do mod: [Uptime e Uptime Advanced](https://github.com/DarkGooden/uptime)

## 0.8.0 — Economia (2026-12-05)

- **DataCoin** (item novo) e **Consola Cripto** (bloco novo): a consola põe 0–100 % das GPUs de computação a minerar DataCoin para o saldo da rede (1 hash por GPU, 4 por GPU Pro; a recompensa cai para metade a cada 1000 DC minerados no mundo). As GPUs a minerar saem do autocrafting e aquecem e gastam até 1,5× mais. A consola tira o saldo como itens DataCoin e volta a depositá-los, vende e compra DataCoin por esmeraldas a um preço que varia (mercado partilhado pelo mundo, comissão de 5 %) e tem uma loja de componentes configurável
- **Carteira** (item novo): guarda DataCoin como saldo; fica de quem a usa primeiro; qualquer um lhe paga numa Consola Cripto, só o dono a esvazia
- Comando `/datacenter crypto <consola> <operação> [n]` para admins; config nova `[crypto]`
- **Aluguer de cloud:** o botão Cloud da Consola Cripto paga 5 DC por mais 64 núcleos de CPU durante 10 minutos (somam-se até 1 hora), para o autocrafting e os contratos; configs `cryptoCloud*`, operação `cloud` no comando
- Manual do Datacenter com uma página nova (DataCoin)
- **Wiki em inglês** (`docs/wiki/en`, publicada no wiki do GitHub como `EN-<Página>`)
- Teste de desempenho `tools/perftest.sh`: 1024 servidores custam cerca de 0,5 ms por tick
- **HARDCORE:** num rack crítico, as GPUs a minerar também podem queimar (`cpuBurnChance` × a parte a minerar)
- **Padrões de Processamento com fluidos de saída** (até 3): a rede tira-os do tanque da máquina; quando falta um fluido, o planeador corre primeiro o padrão que o dá
- **Clientes novos:** Contrato de Alojamento com Picos (16 núcleos, 64 durante um pico de carga de 1 minuto a cada ~5 minutos) e Contrato de Aluguer de Armazenamento (a rede mantém 262 144 itens de espaço livre); configs novas `contractBurst*` e `contractStorage*`
- **Conquistas novas:** Cinco Noves (arranjar um contrato), Ensinar as Máquinas (fazer um padrão) e Prova de Trabalho (minerar DataCoin e tirar uma moeda)
- **Jade:** a Consola de Faturação mostra os contratos ativos e a Consola Cripto o saldo e a mineração

## 0.7.0 — Automação (2026-12-03)
Inclui também as correções da 0.6.1, que não teve lançamento próprio.

- **Terminal sem Fios** (item novo): liga-se a um Gateway Cloud e abre o terminal na mão; até `range` blocos (64) cada ação custa 20 FE, mais longe ou noutra dimensão funciona pela cloud com a latência e o custo do Terminal Cloud. Config nova `[wireless]`
- **Performance**: a rede só é percorrida de novo quando um bloco dela muda (antes, a cada segundo); o autocrafting passou para uma classe própria (`CraftingEngine`)
- **Emissor de Nível** (bloco novo): sinal de redstone quando a rede tem pelo menos (ou menos que) N de um item, por item ou por tag; é um host SAN
- **Gestor de Stock** (bloco novo): mantém até 9 itens em stock com o autocrafting, contando as tarefas já na fila
- **Redstone nos módulos**: os Módulos de Importação/Exportação e o Gestor de Stock podem trabalhar só com sinal ou só sem sinal (botão R / ¬R)
- Quantidades dos filtros até 1 000 000 (antes 9999); Ctrl + roda soma ±1000
- **Jade** (opcional): ao olhar para um bloco da rede mostra se está online; o controlador mostra o dono, a carga de CPU e as tarefas; terminais e módulos mostram os LUNs mapeados e se estão em pausa pelo redstone; racks e arrays mostram o estado e a temperatura
- **Licença MIT** (antes, todos os direitos reservados)
- **Fluidos na rede**: guardam-se nos discos, arrays e fitas como itens (1000 mB ocupam o espaço de 1 item); no terminal, clique com um balde vazio enche-o, clique direito com um cheio despeja-o; os Módulos de Importação/Exportação movem fluidos de e para tanques (um balde no filtro escolhe o fluido) e a Porta de Acesso aceita tubos de fluidos. Opção `ioFluidPerOperation`
- **Sons próprios**: a rede a ligar e a desligar, uma tarefa de autocrafting terminada, uma reconstrução de RAID ou instalação de SO terminada e o alarme de temperatura crítica (rack ou array). Opção `sounds` para os desligar
- **Avanços** (12), do controlador à ótica EUV e ao Terminal sem Fios, no separador *Advanced Datacenter*
- **Manual do Datacenter** (item novo, livro + fibra): 17 páginas com o essencial do mod, em inglês e português
- **Contenção de corredores** (bloco novo, Painel de Contenção): por cima do corredor frio ou do quente dá +25 % de arrefecimento a ar (unidades in-row e chillers) a cada rack e array desse corredor; o ecrã do rack diz que corredores estão contidos. Opção `containmentBonus`
- **Clientes e faturação**: contratos de alojamento Básico, Empresarial e Corporativo (8/32/128 núcleos, SLA 95/99/99,9 %) numa Consola de Faturação (bloco novo). A cada ciclo (20 min) o cliente paga esmeraldas para a rede se o uptime cumpriu o SLA, metade se não; ao fim de 3 falhas rescinde. O serviço está em baixo com a rede offline, sem núcleos para todos os contratos ou com um rack/array crítico. Os núcleos alugados deixam de contar para o autocrafting. Config nova `[contracts]`
- **Padrões de processamento** (item novo) e **Fornecedor de Padrões** (bloco novo): o jogador define uma receita de máquina (até 9 itens e 3 fluidos para dentro, 3 itens para fora) e o autocrafting usa-a em qualquer máquina com *capabilities* de itens ou fluidos; os itens que os padrões fazem aparecem no separador ⚒ do terminal
- O catálogo em PDF saiu do repositório: passa a vir anexado a cada release. Foi reorganizado em capítulos (primeiros passos, rede, servidores, armazenamento, SAN, logística, cloud, energia, refrigeração, máquinas, multiblocos, chips, componentes, minérios), cada um com uma explicação, factos principais e uma screenshot; todos os itens têm descrição e "Used in"; índice com páginas clicáveis e marcadores; há agora também uma versão em português (`Advanced-Datacenter-Catalogo.pdf`)
- Teste multijogador automático (`tools/mptest.sh`): servidor dedicado e um cliente sem op verificam que um não-membro é recusado, um membro entra e um membro retirado volta a ser recusado

## 0.6.1 — incluída na 0.7.0
Correções de fiabilidade.

- **Armazenamento dentro de armazenamento**: a rede já não guarda servidores com discos cheios, Storage Arrays ou bibliotecas partidos com dados, nem caixas de shulker ou bolsas com esses itens (antes só recusava discos com dados)
- **Autocrafting não gasta itens especiais**: só usa como ingrediente itens "de fábrica"; encantados, danificados, com nome, cheios, discos com SO ou servidores com peças ficam intactos
- **Fila de tarefas**: uma tarefa à espera de ingredientes deixa correr as seguintes; uma tarefa sem progresso durante `craftStallTimeout` segundos (padrão 300) é retirada da fila
- A contagem de resultados parciais das máquinas fica guardada com a tarefa (antes perdia-se ao reiniciar o mundo)
- **Terminal Cloud**: Shift + clique no inventário passa a esperar a latência e a custar FE como as outras ações
- **Energia**: depois de ficar sem FE, a rede só volta a ligar quando o controlador tiver `restartReserveTicks` ticks de consumo (padrão 100) em vez de piscar a cada tick
- **Cloud**: uma rede com Gateway Cloud mantém carregados **todos os chunks dos seus equipamentos**, com tickets próprios por controlador (partir um gateway já não descarrega chunks de outra rede nem de um `/forceload`). Mundos da 0.6.0: o chunk do gateway antigo fica em `/forceload`; remove-o com `/forceload remove` se não o quiseres
- **Porta de Acesso** (bloco novo): mostra a rede a tubos, funis e máquinas de outros mods como um único inventário, em todos os lados; é um host SAN (host *Porta de Acesso*) e usa o orçamento de CPU e a energia da rede
- **Performance**: o controlador procura os equipamentos uma vez por tick (antes, a cada operação); o terminal recebe só os itens que mudaram em vez da lista inteira; o autocrafting por máquinas lê o stock uma vez por passagem
- **Fila de tarefas** no terminal (botão ☰ no autocrafting): cada tarefa com quantidade e progresso; clique cancela só essa, Shift + clique cancela todas; comando `/datacenter cancel <controlador> [tarefa]`
- **Filtros dos módulos**: lista negra na importação (tudo menos o filtro), correspondência **por tag** (tábuas de carvalho apanham todas as tábuas) e **quantidade por slot** com a roda do rato: a exportação mantém N no inventário, a importação deixa N
- **Dono e membros**: quem coloca o controlador é o dono da rede e junta membros no separador novo **Acesso** da Consola SAN; quem não é dono nem membro não abre, não parte e não liga blocos à rede (operadores passam sempre). Redes antigas ficam abertas até alguém as reclamar. Opção `networkSecurity`; comandos `/datacenter owner` e `/datacenter members`. O separador *Armazenamento* da consola passa a chamar-se *Discos*
- JEI declarado como dependência opcional; testes unitários (`RaidLevel`, máscaras de LUN, regras de acesso) e build automático no GitHub Actions
- Teste automático: dono e membros guardados, retirar membro, tirar o dono; exportação "manter 5", importação em lista negra por tag, cancelar uma tarefa; Porta de Acesso (funil põe e funil tira), armazenamento aninhado, item com nome fora do autocrafting, tarefa à espera que não bloqueia a fila, tarefa parada retirada, chunks da cloud

## 0.6.0 — Advanced Datacenter
O mod passa a chamar-se **Advanced Datacenter** (autor ZetrixPT). O id interno continua `datacenter`, por isso os mundos e as configs mantêm-se.

- **Corredor quente/frio**: as unidades in-row arrefecem a 100 % viradas como o rack, 75 % de lado e 50 % viradas para o corredor quente; um rack ou array que aspira o ar quente de outro, com as costas dele a 1–2 blocos à frente, aquece ×1.25. O ecrã do rack mostra as unidades efetivas e o aviso
- **PUE**: chillers, tanques de imersão e torres num raio de 32 blocos contam como energia de refrigeração; o Ecrã NOC e o controlador mostram o PUE com cores
- **Cloud**: **Gateway Cloud** (host SAN, 40 FE/t, mantém o chunk carregado), **Terminal Cloud** (qualquer dimensão; cada ação espera 0,3 s, ou 1 s entre dimensões, e custa 200 FE) e **Cartão de Ligação Cloud**; comando `/datacenter cloud <pos>`
- **Autocrafting com máquinas**: a Interface de Máquinas comanda as máquinas do mod (receitas determinísticas, com recolha de subprodutos) e máquinas de outros mods listadas em `craftMachines` (`bloco=tipo de receita`)
- Jar: `advanced-datacenter-0.6.0.jar`; config nova `[cloud]` e opções `aisleSideCooling`, `aisleWrongCooling`, `recirculationHeat`, `pueRadius`, `craftMachines`
- Teste automático: máquina no autocrafting, PUE, recirculação e terminal cloud no Nether

## 0.5.0
Produção à GregTech: o datacenter fabrica o seu próprio hardware.

- **Materiais** com tags `c:`: minérios de **estanho, prata e bauxite** (com ardósia, worldgen e Fortune), lingotes, pós, chapas, fios e blocos; ligas **bronze, aço, electrum e solda SAC**
- **Máquinas** a FE: Triturador, Forno de Ligas Elétrico, Prensa, Trefiladora, Montadora (6 entradas), Reator Químico, Serra de Wafers, Testador de Chips; aceitam funis/tubos
- **Multiblocos**: Forno de Arco Elétrico (3×3×3), Puxador de Cristais Czochralski (3×4×3) e **Sala Limpa de Litografia** (5×4×5, filtros HEPA, lente DUV ou ótica EUV); o ecrã mostra o bloco em falta
- **Fabrico de chips**: silício metalúrgico → polissilício → lingote monocristalino → wafers → litografia com **fotomáscaras** (gastam-se) → gravação → dies → encapsulamento → **binning** por qualidade (EUV dá mais CPUs Pro/Extreme)
- RAM, GPUs, HDD/SSD/NVMe e fitas LTO montadas a partir de chips DRAM/NAND, controladores, pratos, motores, dissipadores e ventoinhas
- **Energia**: Gerador a Combustão, Cabo de Energia de Cobre e Banco de Baterias (UPS)
- **Servidores bare metal**: chassis **1U / 2U / 4U** (2/4/8 baías, 0/1/2 PCIe, calor ×1.3/1.0/0.8), **placas-mãe** single-socket (1 CPU, 4 DIMM) e dual-socket (2 CPU, 8 DIMM), disco de arranque
- **Sistema operativo**: instala-se a partir de uma **pen USB** (20 s, `osInstallSeconds`); **SO de Computação** (CPU/RAM/GPU para o autocrafting), **SO de Armazenamento** (serve os discos) ou **Hipervisor** (ambos a 75 %); todos os servidores contam para o orçamento de I/O
- ⚠️ O item `server` passou a `server_2u` e o layout das peças mudou: mundos antigos perdem os servidores montados
- **SAN**: **Consola SAN** com volumes (8 LUNs com nome), atribuição de cada servidor de armazenamento, array e biblioteca a um LUN, e mapeamento de LUNs a terminais, módulos de importação/exportação e ao motor de autocrafting; `[san] requireMapping` (padrão `true`: o que não está mapeado não se vê)
- **Chiller arrefecido a água**: arrefece todos os racks e arrays num raio de 8 blocos (0.6 °/tick partilhados, 80 FE/t, água de uma fonte ao lado, baldes ou tubos)
- **Gerador em modo backup** (arranca abaixo de 30 % de bateria, pára aos 90 %) e **autonomia** no ecrã do banco de baterias
- **JEI**: categoria para cada máquina (entradas, máscara, saídas com probabilidades e bins DUV/EUV, FE e tempo), catalisadores e páginas de informação dos multiblocos, SAN, SO e chiller
- **Catálogo em PDF** (`docs/Datacenter-Catalog.pdf`, gerado por `tools/make_catalog.py`)
- **Refrigeração por imersão**: tanque de fluido dielétrico encostado a racks/arrays (0.25 °/tick a cada, 10 FE/t, fluido do reator químico)
- **Torre de arrefecimento** (multibloco 3×5×3 com bacia de água e ventilador): chillers num raio de 16 blocos arrefecem ×2 e deixam de gastar água
- **JEI → terminal**: o botão + pede o autocrafting da receita (Shift: um stack)
- **`recipeMode`**: `REALISTIC` (padrão) ou `SIMPLE` (receitas antigas de mesa de crafting)
- Novas secções de config `[power]` e `[machines]`; teste automático cobre máquinas, binning, multiblocos e litografia

## 0.4.0 — por lançar
Fiabilidade.

- **RAID 1** por servidor: espelho das duas baias, modo degradado, reconstrução automática de um disco vazio, proteção contra corrupção no hardcore
- **Biblioteca de Fitas** + **Cartucho LTO**: arquivo frio de 1M itens por fita, sem calor, robô lento (`[tape]` na config); a rede usa os racks primeiro
- Autocrafting usa também **altos-fornos e defumadores** (preferidos por serem mais rápidos)
- Terminal: **ordenação** (quantidade / nome / mod) e pesquisa **`@mod`**
- **Storage Array**: prateleira de 12 discos num só volume **RAID 0 / 1 / 5 / 6 / 10**, com capacidade, tolerância a falhas, velocidade e calor por nível; modo degradado, **hot spares**, reconstrução automática (`[array]` na config); em HARDCORE os discos morrem e a falha a mais destrói o volume; partir o bloco guarda discos e dados
- Autocrafting: entre receitas sem ingredientes em stock, prefere as que se podem fabricar (paus de tábuas em vez de bambu)
- Internamente: `StorageProvider` (racks, arrays e bibliotecas), `ServerParts` ganha o campo `raid`

## 0.3.0 — por lançar
Computação: o datacenter passa a ter servidores a sério.

- **Servidor 2U** (item) em cada slot do rack: 2 sockets de CPU, 4 slots de RAM, 2 baias de disco; arranca com ≥1 CPU e ≥1 RAM; GUI própria (⚙ no GUI do rack); leva as peças consigo quando sai do rack
- **CPUs** de 8/16/64 núcleos: orçamento de itens por tick da rede, velocidade do autocrafting, principal fonte de calor
- **RAM** 16/64 GB (+ ECC): cache LRU (operações mais baratas e frias), sessões de terminal, tamanho das tarefas; ECC evita corrupção em hardcore
- **Overclock** por servidor (x1.5 débito, x2 calor); em hardcore os CPUs podem queimar
- **Autocrafting** de receitas da mesa de crafting com planeamento recursivo; separador ⚒ no terminal, progresso e cancelamento; comando `/datacenter craft`
- **Ecrã NOC** de parede com estado, energia, armazenamento, CPU, RAM/cache, tarefas e gráficos ao vivo
- Calor rebalanceado (`heatPerDrive` 0.02 → 0.006); novas opções em `[compute]`
- Teste automático cobre servidores e autocrafting (baú a partir de troncos)
- **GPUs** (GPU e GPU Pro) no slot PCIe de cada servidor: +4 / +16 crafts por tick, muito calor
- **Módulos de Importação/Exportação** montados em baús/máquinas, com filtro de 9 itens (`[io]` na config)
- **Interface de Máquinas**: o autocrafting usa as fornalhas encostadas para receitas de fundição (envia material e combustível, recolhe o resultado)
- ⚠️ Mudaram valores padrão de calor: em mundos/configs antigos apaga `config/datacenter-common.toml` para os usar

## 0.2.0 — por lançar
Racks com aspeto de datacenter real.

- Server Rack passa a ser um armário de **2 blocos de altura** com **8 slots** (era 1 bloco, 4 baias)
- Cada disco aparece como um servidor 2U (HDD 3.5", SSD 2.5", NVMe U.2) com LED por baia; slots vazios mostram painéis cegos
- Texturas do rack a 32 px/bloco: estrutura preta, calhas furadas, switch no topo, vidro fumado, porta traseira perfurada
- Novas texturas dos discos (HDD 3.5", SSD 2.5", M.2 NVMe) e ícone do rack no inventário
- Ventoinhas contam em qualquer metade (até 10); `passiveCooling` por defeito 0.03 → 0.06
- GUI do rack reorganizado para 8 slots
- Network Controller com aspeto de switch modular (placas de linha, fontes, luzes de ligação animadas) e orientação
- Storage Terminal passa a ser uma consola KVM (monitor num pé + teclado), com forma própria
- Cooling Fan → **In-Row Cooling Unit** (unidade de refrigeração branca com LCD e ventoinhas atrás de porta perfurada)
- Creative Power Supply → **Creative UPS** (UPS de torre) com orientação
- Fiber Optic Cable fino (2 px) em aqua OM4; ícone de cabo de patch com conectores LC

## 0.1.0 — 2026-11-27
Primeira versão jogável.

- Server Rack (4 baias, porta de vidro, LEDs de atividade)
- Discos HDD, SSD, NVMe
- Network Controller (FE, descoberta de rede, deteção de conflito)
- Storage Terminal (pesquisa, scroll, inserir/extrair)
- Fiber Optic Cable (brilha)
- Cooling Fan, Creative Power Supply, Circuit Board
- Sistema de calor com estados Online / Limitado / Crítico
- Dificuldade CASUAL / HARDCORE configurável no jogo
- Traduções en_us, pt_br, pt_pt
- Ferramentas: gerador de assets, renders de ícones, datapacks de teste, screenshots automáticas
