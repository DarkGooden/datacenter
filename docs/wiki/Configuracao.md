# Configuração

Ficheiro: `config/datacenter-common.toml`. Também editável no jogo em **Mods → Datacenter → Config**.

## Geral

| Opção | Padrão | Descrição |
|---|---|---|
| `difficulty` | `CASUAL` | `CASUAL`: sobreaquecimento só limita e desliga. `HARDCORE`: racks críticos corrompem discos. Ver [Calor](Calor-e-Refrigeracao.md). |
| `sounds` | `true` | Sons da rede: rede liga/desliga, tarefa de autocrafting terminada, reconstrução ou instalação de SO terminada, alarme de temperatura crítica. |
| `recipeMode` | `REALISTIC` | `REALISTIC`: CPUs, GPUs, RAM, discos, fitas e placas só saem das máquinas. `SIMPLE`: voltam as receitas de mesa de crafting. Precisa de `/reload`. Ver [Produção](Producao.md). |

## `[energy]`

| Opção | Padrão | Descrição |
|---|---|---|
| `requireEnergy` | `true` | `false` = rede funciona sem FE |
| `controllerCapacity` | 200000 | Buffer de FE do controlador |
| `controllerIdleUsage` | 10 | FE/t do controlador |
| `rackIdleUsage` | 5 | FE/t por rack |
| `driveUsage` | 2 | FE/t por disco (× fator do tier) |
| `operationCost` | 20 | FE por operação de guardar/tirar |
| `restartReserveTicks` | 100 | Depois de ficar sem FE, a rede só volta a ligar quando o controlador tiver este número de ticks do seu consumo (ou o buffer cheio) |

## `[heat]`

| Opção | Padrão | Descrição |
|---|---|---|
| `heatPerDrive` | 0.006 | °C/tick por disco (× fator do tier) |
| `activityHeat` | 0.05 | °C extra por operação num disco |
| `passiveCooling` | 0.06 | °C/tick que um rack perde sozinho, a `coolingReference` graus acima do ambiente |
| `fanCooling` | 0.05 | °C/tick por ventoinha encostada, a `coolingReference` graus acima do ambiente |
| `coolingReference` | 50.0 | Graus acima do ambiente (20 °C) em que o arrefecimento a ar dá o valor indicado; abaixo, tira proporcionalmente menos. Um rack estabiliza em 20 + coolingReference × calor / arrefecimento |
| `aisleSideCooling` | 0.75 | Fração do arrefecimento de uma unidade virada de lado para o rack |
| `aisleWrongCooling` | 0.5 | Fração do arrefecimento de uma unidade virada para o corredor quente (costas do rack) |
| `recirculationHeat` | 1.25 | Multiplicador de calor de um rack/array que aspira o ar quente de outro (ver [corredor quente/frio](Calor-e-Refrigeracao.md#corredor-quente--corredor-frio)) |
| `containmentBonus` | 0.25 | Arrefecimento a ar extra (unidades in-row e chillers) por cada corredor contido com Painéis de Contenção (ver [contenção](Calor-e-Refrigeracao.md#contenção-de-corredores)) |
| `throttleTemperature` | 70 | A partir daqui o rack não aceita escrita |
| `criticalTemperature` | 100 | Crítico: desliga (casual) / corrompe (hardcore) |
| `corruptionChance` | 0.05 | Hardcore: probabilidade/segundo/disco de corrupção |

## `[compute]`

| Opção | Padrão | Descrição |
|---|---|---|
| `itemsPerCore` | 16 | Itens por tick que cada núcleo de CPU consegue mover |
| `cpuHeat` | 0.006 | °C/tick por CPU (× fator do tier) |
| `cpuUsage` | 4 | FE/t por CPU (× fator do tier) |
| `ramHeat` | 0.001 | °C/tick por módulo de RAM |
| `ramUsage` | 1 | FE/t por módulo de RAM |
| `cacheTypesPerGb` | 0.5 | Tipos de item em cache por GB de RAM |
| `gbPerSession` | 16 | GB de RAM por terminal servido à velocidade total |
| `craftItemsPerGb` | 256 | Itens que uma tarefa de crafting pode envolver por GB |
| `craftStallTimeout` | 300 | Segundos sem progresso até uma tarefa de autocrafting ser retirada da fila (0 = nunca) |
| `coresPerCraft` | 8 | Núcleos por craft por tick |
| `craftMachines` | `["create:millstone=create:milling"]` | Máquinas de outros mods que o autocrafting usa numa Interface de Máquinas: `bloco=tipo de receita`. Aplica-se depois de `/reload` |
| `overclockSpeed` | 1.5 | Multiplicador de débito em overclock |
| `overclockHeat` | 2.0 | Multiplicador de calor/energia do CPU em overclock |
| `cpuBurnChance` | 0.02 | Hardcore: probabilidade/segundo de um CPU em overclock queimar com o rack crítico; as GPUs a minerar [DataCoin](DataCoin.md) queimam com esta probabilidade × a parte a minerar |

Também em `[compute]`:

| Opção | Padrão | Descrição |
|---|---|---|
| `osInstallSeconds` | 20 | Segundos que um servidor demora a instalar um sistema operativo |
| `osInstallUsage` | 30 | FE/t extra durante a instalação |
| `hypervisorEfficiency` | 0.75 | Fração dos núcleos, RAM e GPU de um hipervisor que a rede recebe |

## `[cloud]`

| Opção | Padrão | Descrição |
|---|---|---|
| `latency` | 6 | Ticks que cada ação de um Terminal Cloud espera (mesma dimensão) |
| `dimensionLatency` | 20 | Ticks de espera quando o terminal está noutra dimensão |
| `operationCost` | 200 | FE por ação de um Terminal Cloud |
| `gatewayUsage` | 40 | FE/t de cada Gateway Cloud |
| `chunkLoad` | `true` | Uma rede com Gateway Cloud mantém carregados os chunks de todos os seus equipamentos |

Ver [Cloud](Cloud.md).

## `[wireless]`

| Opção | Padrão | Descrição |
|---|---|---|
| `range` | 64 | Blocos à volta do gateway onde o Terminal sem Fios funciona direto, sem espera |
| `operationCost` | 20 | FE por ação do Terminal sem Fios dentro do alcance |
| `throughCloud` | `true` | Fora do alcance ou noutra dimensão funciona pela cloud, com a latência e o custo do Terminal Cloud; `false`: só dentro do alcance |

Ver [Cloud](Cloud.md#terminal-sem-fios).

## `[io]`

| Opção | Padrão | Descrição |
|---|---|---|
| `ioInterval` | 10 | Ticks entre operações de um módulo de importação/exportação |
| `ioFluidPerOperation` | 1000 | Fluido (mB) que um módulo move por operação |
| `ioItemsPerOperation` | 64 | Itens movidos por operação |

## `[tape]`

| Opção | Padrão | Descrição |
|---|---|---|
| `tapeItemsPerTick` | 4 | Itens por tick que o robô de uma biblioteca de fitas lê ou escreve |
| `tapeUsage` | 2 | FE/t por biblioteca de fitas |

## `[array]`

| Opção | Padrão | Descrição |
|---|---|---|
| `arrayItemsPerDrive` | 16 | Itens por tick que cada disco de um Storage Array move (multiplicado pela velocidade de leitura/escrita do nível RAID) |
| `arrayRebuildSeconds` | 30 | Segundos para reconstruir um disco substituído |
| `arrayIdleUsage` | 4 | FE/t de cada prateleira (os discos somam `driveUsage`) |
| `arrayRebuildUsage` | 20 | FE/t extra durante uma reconstrução |

O calor do array usa as opções de `[heat]` (`heatPerDrive`, `activityHeat`, `fanCooling`, temperaturas) e, em HARDCORE, `corruptionChance` é a probabilidade por segundo de cada disco membro morrer.

## `[san]`

| Opção | Padrão | Descrição |
|---|---|---|
| `requireMapping` | `true` | `true`: os dispositivos de armazenamento têm de estar num volume (LUN) e cada terminal, módulo e o autocrafting só usam os LUNs que lhes forem mapeados numa [Consola SAN](SAN.md). `false`: todos veem tudo, como antes. |
| `networkSecurity` | `true` | `true`: só o dono da rede (quem colocou o controlador) e os membros que ele juntou na [Consola SAN](SAN.md#dono-e-membros) usam, partem ou ligam blocos à rede; os operadores passam sempre. `false`: todos usam todas as redes. |

## `[power]`

| Opção | Padrão | Descrição |
|---|---|---|
| `generatorOutput` | 60 | FE/t de um gerador a combustão enquanto queima |
| `generatorCapacity` | 50 000 | Buffer de FE do gerador |
| `batteryCapacity` | 2 000 000 | FE guardados por um banco de baterias (UPS) |
| `batteryTransfer` | 2 000 | FE/t que um banco de baterias recebe ou dá |
| `chillerUsage` | 80 | FE/t de um chiller a trabalhar |
| `chillerStart` | 1.0 | Um chiller parado arranca quando um rack ou array no alcance está estes graus acima da temperatura ambiente |
| `chillerStop` | 0.1 | Um chiller a trabalhar pára quando todos os racks e arrays estão a menos destes graus da temperatura ambiente |
| `chillerCooling` | 0.6 | Graus por tick que um chiller retira, repartidos pelos racks e arrays no alcance |
| `chillerRange` | 8 | Raio horizontal do chiller (2 blocos na vertical) |
| `chillerWater` | 0.25 | mB de água evaporados por tick |
| `immersionCooling` | 0.25 | Graus por tick que um tanque de imersão retira a cada rack/array encostado |
| `immersionUsage` | 10 | FE/t da bomba do tanque de imersão |
| `immersionWear` | 0.05 | mB de fluido dielétrico gastos por tick e por rack/array |
| `towerUsage` | 100 | FE/t do ventilador da torre de arrefecimento |
| `towerBoost` | 2.0 | Multiplicador de arrefecimento dos chillers servidos por uma torre |
| `towerRange` | 16 | Raio em que a torre serve chillers (4 na vertical) |
| `pueRadius` | 32 | Raio (blocos) em que chillers, tanques de imersão e torres contam para o PUE de um controlador |
| `cableRange` | 512 | Número máximo de cabos de energia que um gerador ou bateria percorre |
| `gridReserve` | 0.1 | Fração do buffer dos consumidores (o do controlador) que os bancos de baterias mantêm: os geradores enchem os consumidores até aqui, depois carregam os bancos e só então enchem o resto; os bancos só descarregam até aqui |
| `gridItPriority` | true | A carga do próprio datacenter (controlador, chiller, arrefecimento) recebe energia antes das máquinas de produção: quando os geradores não chegam, as máquinas abrandam em vez de os servidores se apagarem |
| `cableAcceptsForeign` | true | Os cabos de energia aceitam o FE que os geradores de outros mods (Powah, Create: New Age, Mekanism...) lhes empurram e repartem-no pela rede |

## `[machines]`

| Opção | Padrão | Descrição |
|---|---|---|
| `machineCapacity` | 20 000 | Buffer de FE de uma máquina (os controladores de multibloco guardam 8×) |
| `machineSpeed` | 1.0 | Multiplicador de velocidade de todas as receitas (a energia total mantém-se) |
| `duvQuality` | 40 | Qualidade (0-100) da litografia com lente DUV |
| `euvQuality` | 85 | Qualidade (0-100) da litografia com ótica EUV |

## `[mainframe]`

Ver [Clientes e faturação](Contratos-e-Faturacao.md#objetivo-final-mainframe-exascale).

| Opção | Padrão | Descrição |
|---|---|---|
| `mainframeCores` | 256 | Núcleos que o Mainframe Exascale precisa além dos que os contratos reservam |
| `mainframeContracts` | 3 | Contratos Enterprise a correr na rede para o objetivo dos cinco noves |
| `mainframeSeconds` | 1200 | Segundos seguidos sem falhas que cumprem o objetivo (1200 = um dia de Minecraft) |

## `[contracts]`

Ver [Clientes e faturação](Contratos-e-Faturacao.md).

| Opção | Padrão | Descrição |
|---|---|---|
| `contractCycle` | 1200 | Segundos de um ciclo de faturação (1200 = um dia de Minecraft) |
| `contractBreaches` | 3 | Ciclos abaixo do SLA até o cliente rescindir |
| `contractForgive` | true | Um ciclo que cumpre o SLA apaga uma falha anterior |
| `contractPenalty` | 0.5 | Parte do pagamento retida num ciclo abaixo do SLA |
| `contractCurrency` | `minecraft:emerald` | Item com que os clientes pagam |
| `contractBasicCores` / `contractBasicSla` / `contractBasicPay` | 8 / 95.0 / 2 | Contrato Básico: núcleos, SLA (%) e pagamento por ciclo |
| `contractBusinessCores` / `contractBusinessSla` / `contractBusinessPay` | 32 / 99.0 / 8 | Contrato Empresarial |
| `contractEnterpriseCores` / `contractEnterpriseSla` / `contractEnterprisePay` | 128 / 99.9 / 32 | Contrato Corporativo |
| `contractStorageItems` / `contractStorageSla` / `contractStoragePay` | 262144 / 99.0 / 8 | Contrato de Aluguer de Armazenamento: espaço livre a manter (itens; 1000 mB = 1), SLA e pagamento |
| `contractBurstCores` / `contractBurstSla` / `contractBurstPay` | 16 / 97.0 / 12 | Contrato de Alojamento com Picos |
| `contractBurstSpikeCores` | 48 | Núcleos extra durante um pico de carga |
| `contractBurstEvery` / `contractBurstLength` | 300 / 60 | Segundos, em média, entre picos e duração de um pico |

## `[ambient]`

Ver [Temperatura ambiente](Calor-e-Refrigeracao.md#temperatura-ambiente).

| Opção | Padrão | Descrição |
|---|---|---|
| `ambientDimensions` | Nether 40, End 10, Lua −30, Marte −20, Glacio −25, Mercúrio 50, Vénus 60, órbitas −40 | Temperatura do ar (°C) dos racks e arrays por dimensão: `dimensão=graus`; as outras ficam nos 20 °C |
| `biomeAmbient` | false | Nas dimensões fora da lista, o bioma mexe no ambiente (deserto ~32 °C, planícies nevadas ~12 °C) |

## `[incidents]`

Ver [Tickets de incidente](Contratos-e-Faturacao.md#tickets-de-incidente).

| Opção | Padrão | Descrição |
|---|---|---|
| `incidents` | false | Incidentes aleatórios com ticket nas redes com contratos (os packs Uptime ligam-no) |
| `incidentEvery` | 2400 | Segundos de contratos a correr, em média, entre incidentes |
| `incidentCooldown` | 900 | Segundos sem incidentes novos depois de um (e depois de os contratos arrancarem) |
| `incidentKinds` | os quatro | Quais podem acontecer: `heat_wave`, `grid_fault`, `psu_fault`, `fiber_cut` |
| `heatWaveDegrees` / `heatWaveSeconds` | 15.0 / 180 | Onda de calor: graus somados ao ambiente, e quanto tempo |
| `gridFaultSeconds` | 90 | Disparo dos geradores: segundos em que o controlador só recebe energia das baterias |
| `incidentDeadline` | 300 | Segundos para arranjar uma fonte avariada ou uma fibra cortada |

## `[company]`

Ver [Fases da empresa](Contratos-e-Faturacao.md#fases-da-empresa).

| Opção | Padrão | Descrição |
|---|---|---|
| `colocationRevenue` / `hyperscalerRevenue` | 120 / 1200 | Total pago pelos clientes que faz a empresa Colocation / Hyperscaler |
| `stageGating` | false | Os contratos Enterprise ficam em espera até à fase Colocation (ligado nos packs Uptime) |
| `supplierOffers` | 17 ofertas | O Fornecedor de Hardware: `fase\|preço\|item[*quantidade]`, preço em `contractCurrency` (no máximo 64) |
| `leaderboardSidebar` | false | Mostra `dc_revenue` na barra lateral de todos os jogadores |

## `[crypto]`

> Sem efeito na 0.9.0: a crypto está desligada.

Ver [DataCoin](DataCoin.md).

| Opção | Padrão | Descrição |
|---|---|---|
| `cryptoReward` | 0.001 | DataCoin por segundo por hash (GPU = 1 hash, GPU Pro = 4), antes dos halvings |
| `cryptoHalving` | 1000 | DataCoin minerados no mundo entre halvings da recompensa (0 = nunca) |
| `cryptoMiningHeat` | 1.5 | Multiplicador de calor e energia de uma GPU a minerar com a mineração a 100 % |
| `cryptoBasePrice` | 2.0 | Preço base de 1 DC na moeda do mercado (`contractCurrency`); o preço tende a voltar a este valor |
| `cryptoVolatility` | 0.08 | Tamanho do passo aleatório do preço (0 = preço fixo) |
| `cryptoPriceInterval` | 300 | Segundos entre passos do preço |
| `cryptoCloudPrice` | 5 | DataCoin por aluguer de cloud (0 = sem aluguer) |
| `cryptoCloudCores` | 64 | Núcleos de CPU que um aluguer de cloud dá à rede |
| `cryptoCloudMinutes` | 10 | Minutos que dura um aluguer; somam-se até 6 alugueres à frente |
| `cryptoSpread` | 0.05 | Comissão do mercado: vender paga isto abaixo do preço, comprar custa isto acima |
| `cryptoShop` | GPU 8, GPU Pro 40, CPU de 64 núcleos 30, RAM ECC 64 GB 16, NVMe 10, ótica EUV 120, diamante 3, netherite 25 | Ofertas da loja da Consola Cripto: `item=preço`, até 9 |

## `[dev]`

| Opção | Padrão | O que faz |
|---|---|---|
| `botCommands` | false | Só para testes: liga os comandos `/dcbot`, um jogador-bot de sobrevivência controlado por comandos (por RCON) para testar um modpack sem cliente. Ver [Desenvolvimento](Desenvolvimento.md#bot-de-teste-dcbot). Deixa desligado em servidores a sério |

> Os valores padrão só se aplicam a ficheiros novos: depois de atualizar o mod, apaga `config/datacenter-common.toml` se quiseres os valores novos.

## Predefinições sugeridas

**Relaxado:** `heatPerDrive = 0.01`, `requireEnergy = false`.

**Servidor técnico hardcore:** `difficulty = HARDCORE`, `fanCooling = 0.03`, `corruptionChance = 0.1`.
