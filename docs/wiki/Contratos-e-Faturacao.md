# Clientes e faturação

Um datacenter existe para servir clientes. Com **contratos de alojamento** e uma **Consola de Faturação**, a tua rede aluga núcleos de CPU ou armazenamento a clientes que pagam em esmeraldas, desde que o serviço cumpra o **SLA** (*Service Level Agreement*, a disponibilidade prometida).

![Consola de Faturação com um contrato](images/screenshots/gui_billing.png)

## Contratos

| Contrato | Núcleos alugados | SLA | Pagamento por ciclo |
|---|---|---|---|
| **Contrato de Alojamento Básico** | 8 | 95 % | 2 esmeraldas |
| **Contrato de Alojamento Empresarial** | 32 | 99 % | 8 esmeraldas |
| **Contrato de Alojamento Corporativo** | 128 | 99,9 % | 32 esmeraldas |
| **Contrato de Alojamento com Picos** | 16, e 64 durante um pico | 97 % | 12 esmeraldas |
| **Contrato de Aluguer de Armazenamento** | nenhum: aluga 262 144 itens de espaço livre | 99 % | 8 esmeraldas |

- **Receitas:** 2 papéis, um saco de tinta, uma pena e o pagamento de entrada do cliente.
  - Básico: + 1 esmeralda.
  - Empresarial: + 1 lingote de ouro e 2 esmeraldas.
  - Corporativo: + 1 diamante e 1 bloco de esmeralda.
  - Com Picos: + 1 redstone e 2 esmeraldas.
  - Armazenamento: + 1 baú e 1 esmeralda.

**Picos de carga:** o cliente com picos tem, em média a cada **5 minutos** (`contractBurstEvery`), um pico de **1 minuto** (`contractBurstLength`). Durante o pico precisa de mais **48 núcleos** (`contractBurstSpikeCores`). A dica do contrato mostra quanto falta para o pico acabar. Deixa núcleos de folga ou o pico conta como tempo em baixo.

**Aluguer de armazenamento:** a rede tem de manter livre o espaço alugado, somando discos, storage arrays e bibliotecas de fitas (1000 mB de fluido contam como 1 item). É o espaço de dois discos NVMe (`contractStorageItems`).
- **Ciclo de faturação:** 20 minutos (`contractCycle`, 1200 s), um dia de Minecraft.

## Consola de Faturação

Liga-a à rede, como um terminal, e põe-lhe até **9 contratos** (clique para abrir).

A cada segundo, a consola verifica se o **serviço está em pé**:

1. a rede está **online**, com energia e sem conflito de controladores;
2. os nós de computação e os hipervisores têm **núcleos suficientes** para todos os contratos da rede, somados, com os picos de carga;
3. o armazenamento tem o **espaço livre** que os contratos de armazenamento alugam;
4. **nenhum rack ou storage array está em estado crítico**.

Uma consola desligada da rede conta como serviço em baixo.

No fim de cada ciclo, o cliente paga:

- **Cumpriu o SLA:** o pagamento inteiro.
- **Falhou o SLA:** só metade (`contractPenalty`), e o contrato soma uma **falha**.
  - Ao fim de **3 falhas** (`contractBreaches`), o cliente **rescinde**: o contrato deixa de pagar e de reservar núcleos.
  - Cada ciclo **limpo** apaga uma falha anterior (`contractForgive`): um apagão isolado não condena o contrato, mas falhas seguidas sim.

As esmeraldas vão para os LUNs do autocrafting; podes trocá-las por [DataCoin](DataCoin.md) numa Consola Cripto. Se a rede estiver cheia ou offline, ficam **em dívida** e entram quando houver espaço.

Passa o cursor por cima de um contrato para ver:

- o progresso do ciclo e o uptime até agora;
- o resultado do último ciclo (✔ pago ou ✘ SLA falhado);
- o total pago e em dívida;
- as falhas de SLA.

## Núcleos reservados

Os núcleos que os contratos alugam ficam **reservados**: o autocrafting só usa o resto (ver [Autocrafting](Autocrafting.md#requisitos)).

- Por exemplo, numa rede com 48 núcleos de computação e um contrato Empresarial, sobram 16 núcleos: 2 crafts por tick.
- As GPUs não são alugadas e continuam a somar crafts.

## Fases da empresa

Cada dono de rede tem uma **empresa**; os membros das redes do dono pertencem a ela. Tudo o que se fatura aos clientes conta como **faturação**, e a faturação faz a empresa subir:

| Fase | Faturação | O que muda |
|---|---|---|
| **Garagem** | 0 | O início: peças básicas no Fornecedor de Hardware |
| **Colocation** | 120 | Mais ofertas; com `stageGating` (ligado nos packs Uptime), os **contratos Corporativos (Enterprise)** só correm a partir daqui |
| **Hyperscaler** | 1200 | As ofertas de topo (CPUs extremos, GPUs Pro, ótica EUV) |

Chegar a uma fase é anunciado no chat e dá as conquistas **Fornecedor de Colocation** e **Hyperscaler**. Um contrato Enterprise de uma empresa de garagem fica **em espera**: não reserva, não conta e não paga nada (a tooltip diz isso).

## Fornecedor de Hardware

<img src="images/items/hardware_supplier.png" width="96" align="right">

O terminal de encomendas de um fornecedor: clica para comprar peças com as esmeraldas que os clientes pagam, no ecrã de trocas normal. Não precisa de rede. As ofertas de uma fase que a empresa ainda não atingiu aparecem esgotadas. As ofertas e os preços estão em `supplierOffers` ([Configuração](Configuracao.md#company)); por defeito:

- **Garagem**: cabo de fibra, ventoinha, módulos PSU, HDD, RAM de 16 GB, banco de baterias.
- **Colocation**: SSD, CPU de 16 núcleos, RAM ECC, GPU básica, NVMe, lente DUV.
- **Hyperscaler**: CPU de 64 núcleos, RAM ECC de 64 GB, GPU Pro, ótica EUV, netherite.

Receita: ferro, papel, placas de circuito, uma esmeralda e um barril.

## Classificação

- `/sla`: a tua empresa: fase, faturação, uptime médio, ciclos com SLA cumprido, tickets resolvidos e falhados, e o teu lugar.
- `/sla top`: as dez melhores empresas por faturação.
- `/sla tickets`: os tickets de incidente abertos nas tuas redes.

Os objetivos de scoreboard `dc_revenue` e `dc_sla` (uptime médio em décimas de percentagem) têm os mesmos números, uma linha por empresa; com `leaderboardSidebar` a faturação aparece na barra lateral de todos. Um admin começa uma temporada nova com `/datacenter season reset` (números a zero, as fases ficam).

## Tickets de incidente

Com `incidents` ligado (os packs Uptime ligam-no), uma rede online, com dono e com contratos tem um **incidente aleatório** mais ou menos a cada 40 minutos (`incidentEvery`), nunca a menos de 15 minutos (`incidentCooldown`) do anterior ou de os contratos arrancarem. O dono, os membros e quem estiver perto recebem um **ticket** no chat, com coordenadas clicáveis e prazo:

| Incidente | O que acontece | Resolvido se |
|---|---|---|
| **Onda de calor** | O ambiente de todos os racks e arrays da rede sobe 15 °C durante 3 minutos | Nenhum rack ou array fica crítico |
| **Disparo dos geradores** | Durante 90 segundos o controlador só recebe energia das **baterias**: os geradores e a energia de outros mods deixam de lhe chegar | A rede continua online (o buffer do controlador e as baterias seguram-na) |
| **Fonte avariada** | Um servidor a correr vai abaixo (*Fonte avariada*) | Usas um **módulo PSU** no rack em 5 minutos |
| **Fibra cortada** | Um cabo de fibra parte-se (cai como item) | Volta a estar um cabo no sítio em 5 minutos. Uma rede com **segundo caminho** quase nem dá por isso |

Uma fonte avariada ou um cabo cortado ficam estragados até os arranjares, mesmo depois do prazo. Os tickets resolvidos e falhados contam para a empresa (`/sla`). Cada tipo dá também uma conquista escondida da primeira vez, como os outros incidentes. Um admin abre um com `/datacenter incident <controlador> <tipo>` e fecha-o com `... resolve`.

## Dicas

- **SLA de 99,9 %** quer dizer pouco mais de 1 segundo em baixo por ciclo. Um rack crítico ou uma falha de energia de alguns segundos chegam para falhar o ciclo.
- **Baterias** ([Energia](Energia.md)) seguram a rede numa falha do gerador (e num disparo dos geradores).
- **Módulos PSU de reserva** e **um segundo caminho de fibra** tornam os piores incidentes em coisa pouca.
- **Refrigeração com folga** (chillers, imersão, [contenção de corredores](Calor-e-Refrigeracao.md#contenção-de-corredores)) evita racks críticos.
- O **modo HARDCORE** não muda nada aos contratos: um rack crítico conta como serviço em baixo, quer desligue quer continue a corromper discos.

## Objetivo final: Mainframe Exascale

O **Mainframe Exascale** é o fim do jogo de um datacenter. Faz-se com 4 racks, 2 CPUs extremos, 2 GPUs Pro e um lingote de netherite (a receita está em [Receitas](Receitas.md)).

1. Liga-o à rede com fibra. Fica **online** (luz e LEDs azuis) quando a rede tem os núcleos que os contratos reservam **e mais 256**. Dá a conquista **Exascale**.
2. Depois mantém **3 contratos Corporativos (Enterprise)** a correr, com o serviço em cima, durante **um dia inteiro seguido** (20 minutos). Um segundo em baixo (rede offline, núcleos a menos, rack ou array crítico, ou o Mainframe sem núcleos) recomeça a contagem do zero.
3. Ao chegar ao dia inteiro, os jogadores até 128 blocos ganham a conquista **Cinco Noves a Sério**. Nos modpacks Uptime, a quest final dá o **Prémio Uptime**, um troféu que não se faz na mesa.

Clica no Mainframe para ver o estado: online ou não, núcleos, contratos Enterprise, a contagem e o melhor tempo. As opções estão em `[mainframe]` na [Configuração](Configuracao.md#mainframe).

## Opções

Ver `[contracts]` na [Configuração](Configuracao.md#contracts): o ciclo, a penalização, as falhas até rescindir, o item da moeda e, para cada contrato, núcleos, SLA e pagamento. As fases, o fornecedor e a classificação estão em `[company]`, os incidentes em `[incidents]`.
