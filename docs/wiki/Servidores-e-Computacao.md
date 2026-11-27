# Servidores e computação

Os servidores são **bare metal**: chegam vazios, sem placa-mãe nem sistema operativo. Tens de os montar peça a peça, instalar um SO a partir de uma pen USB e escolher assim a função de cada um.

![Configuração de um servidor](images/screenshots/gui_server.png)

## Chassis

| Chassis | Baías de dados | Slots PCIe | Calor |
|---|---|---|---|
| **Servidor 1U** | 2 | 0 | ×1.3 (pouco espaço para o ar) |
| **Servidor 2U** | 4 | 1 | ×1.0 |
| **Servidor 4U** | 8 | 2 | ×0.8 |

Cada chassis ocupa um slot do rack. As baías e os slots que o chassis não tem aparecem no ecrã como **tampas cegas**.

## Placa-mãe

| Placa | Sockets de CPU | Slots DIMM |
|---|---|---|
| **Placa-Mãe Single-Socket** | 1 | 4 |
| **Placa-Mãe Dual-Socket** | 2 | 8 |

A placa entra primeiro e liga os sockets e os slots de memória. Só sai depois de tirares os CPUs e a RAM.

## Montar e instalar um servidor

1. Põe um chassis num slot do rack e clica no **⚙** por baixo do slot.
2. Coloca a **placa-mãe**, depois os **CPUs** e a **RAM**.
   - Sem placa: *"Sem placa-mãe"*.
   - Sem CPU: *"Sem CPU no socket"*.
   - Sem RAM: *"Sem RAM: falha no POST"*.
3. Põe um **disco vazio** (HDD, SSD ou NVMe) na ranhura de **arranque**. Fica sob a etiqueta **OS**, com rebordo azul. Este disco não guarda itens: é onde vive o sistema.
4. Põe uma **media de instalação** (pen USB) na ranhura ao lado e carrega em **Instalar SO**. O rack tem de estar ligado.
   - A instalação demora **20 s** (`osInstallSeconds`) e gasta mais **30 FE/t**.
   - Tirar uma peça a meio cancela a instalação.
5. No fim ouves um sinal e o estado passa a **Ligado · SO de …**. O disco de arranque leva o SO gravado (passa o cursor por cima para ver) e a pen pode instalar mais servidores.

Para mudar a função de um servidor, instala outro SO por cima. Um servidor sem SO está ligado, aquece e gasta energia, mas **não faz nada**.

Ao tirar um servidor do rack, ele leva tudo o que tem lá dentro: placa, CPUs, RAM, discos com os itens e o disco de arranque com o SO.

**LEDs no rack:**
- **Laranja:** servidor sem hardware suficiente ou sem SO; as baías ficam apagadas.
- **Magenta:** servidor em overclock.
- **Gavetas vazias:** servidor sem discos de dados (é um **nó de computação**).

## Sistemas operativos

| Media de instalação | Função | O que dá à rede |
|---|---|---|
| **SO de Computação** | nó de computação | CPU, RAM e GPUs para o autocrafting e a cache. **Não** exporta os discos de dados. |
| **SO de Armazenamento** | nó de armazenamento | serve os **discos de dados** à rede. Os CPUs só fazem I/O. |
| **Hipervisor** | as duas coisas | discos e computação, mas só **75 %** dos núcleos, da RAM e das GPUs (`hypervisorEfficiency`), por causa das perdas de virtualização |

Os núcleos de **todos** os servidores ligados, seja qual for o SO, contam para o **orçamento de I/O** (itens por tick que a rede move). Só os nós de computação e os hipervisores contam para o autocrafting.

## CPU — velocidade

| CPU | Núcleos | Calor | Energia |
|---|---|---|---|
| CPU de 8 núcleos | 8 | x1 | x1 |
| CPU de 16 núcleos | 16 | x2 | x2 |
| CPU de 64 núcleos | 64 | x5 | x4 |

- A rede tem um **orçamento de itens por tick** = núcleos de todos os servidores ligados × `itemsPerCore` (16). Com um CPU de 8 núcleos movem-se 128 itens/tick. Despejar o inventário inteiro numa rede fraca demora alguns ticks; com muitos núcleos é instantâneo.
- **Sem nenhum servidor ligado a rede não move nada** (o terminal mostra *SEM SERVIDORES*).
- O autocrafting faz `núcleos de computação / 8` crafts por tick.
- Um CPU num segundo socket só conta com uma placa dual-socket.
- O CPU é o que mais aquece: `cpuHeat` (0.006) × fator do tier por CPU.

## RAM — cache, sessões e tarefas

| RAM | GB | ECC |
|---|---|---|
| RAM 16 GB | 16 | — |
| RAM 64 GB | 64 | — |
| RAM ECC 16 GB | 16 | ✔ |
| RAM ECC 64 GB | 64 | ✔ |

A RAM dos nós de computação e dos hipervisores soma-se e serve para:

- **Cache**: os tipos de itens usados recentemente (LRU, `0.5` tipos por GB) ficam em RAM. Guardar/tirar um item em cache custa **¼ da energia** e **não aquece os discos**. O NOC mostra a taxa de acertos da cache.
- **Sessões**: cada `16 GB` serve um terminal à velocidade total. Terminais a mais ficam **ocupados** (atualizam a cada 3 s e mostram *Ocupado: mais RAM*).
- **Tarefas de crafting**: uma tarefa pode envolver até `256` itens por GB. Ver [Autocrafting](Autocrafting.md).
- **ECC**: em HARDCORE, um servidor com **toda** a RAM ECC nunca corrompe os seus discos.

## GPU — crafting em paralelo

| GPU | Crafts/tick extra | Calor | Energia |
|---|---|---|---|
| GPU | +4 | x3 | x3 |
| GPU Pro | +16 | x8 | x8 |

A GPU vai num slot PCIe (o 2U tem 1, o 4U tem 2, o 1U nenhum) de um nó de computação ou hipervisor e acelera **só o autocrafting** (soma aos crafts por tick dos CPUs). É a peça que mais aquece — uma GPU Pro sozinha gera quase tanto calor como 8 discos HDD.

## RAID 1 (espelho)

No ecrã do servidor, **R1** liga o espelho entre as duas primeiras baías (para RAID 0/5/6/10 com até 12 discos, usa um [Storage Array](Storage-Array.md)):

- precisa de **dois discos do mesmo tipo**, com o segundo **vazio** (o primeiro é copiado para ele);
- a rede vê **um só disco** (a capacidade é a de um disco) e cada escrita vai para os dois;
- se tirares um disco, o servidor continua a servir os dados pelo outro (**degradado**, indicador laranja);
- pões um disco **vazio do mesmo tipo** e ele é **reconstruído sozinho** em 1 s (indicador verde);
- em **HARDCORE**, a corrupção de **um** disco é reparada pelo espelho; só a falha dos **dois no mesmo segundo** perde itens.

## Overclock

No ecrã do servidor, **OC** (overclock): débito **x1.5**, mas o calor e a energia dos CPUs **x2**. Em HARDCORE, se o rack entrar em crítico, cada CPU em overclock tem 2%/segundo de probabilidade de **queimar** (desaparece, com fumo).

## Calor de um rack cheio (valores padrão)

| Rack | Calor/tick | Unidades de refrigeração para estabilizar |
|---|---|---|
| 8 servidores, 1×CPU 8n + 16 GB + 2 HDD | 0.152 | 2 |
| 8 servidores, 1×CPU 16n + 2×64 GB + 2 SSD | 0.17 | 3 |
| 8 servidores, 2×CPU 64n em overclock + 2 NVMe | ~1.2 | impossível — vai a crítico |

Ver [Calor e refrigeração](Calor-e-Refrigeracao.md).
