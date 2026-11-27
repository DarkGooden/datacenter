# Servidores e computação

Cada slot do rack leva um **Servidor 2U**. Um servidor é como um a sério: tem **2 sockets de CPU**, **4 slots de RAM**, **2 baias de discos** e **1 slot PCIe** para uma GPU. Só **arranca** com pelo menos **1 CPU e 1 RAM**. Os discos de um servidor que não arrancou ficam inacessíveis.

![Configuração de um servidor](images/screenshots/gui_server.png)

## Montar um servidor

1. Põe um **Servidor 2U** num slot do rack.
2. Clica no **⚙** por baixo do slot para abrir a configuração do servidor.
3. Coloca CPU(s), RAM e discos. O estado passa a **Arrancado** e aparece o resumo (núcleos · GB).
4. **Voltar** regressa ao rack.

Ao tirar um servidor do rack, ele leva tudo o que tem lá dentro (CPU, RAM, discos com os itens). O tooltip do item mostra o conteúdo.

No rack, um servidor sem CPU/RAM tem o LED de saúde **laranja** e as baias apagadas. Um servidor em overclock tem o LED **magenta**. Um servidor sem discos aparece como **nó de computação** (gavetas vazias).

## CPU — velocidade

| CPU | Núcleos | Calor | Energia |
|---|---|---|---|
| CPU de 8 núcleos | 8 | x1 | x1 |
| CPU de 16 núcleos | 16 | x2 | x2 |
| CPU de 64 núcleos | 64 | x5 | x4 |

- A rede tem um **orçamento de itens por tick** = núcleos × `itemsPerCore` (16). Com um CPU de 8 núcleos movem-se 128 itens/tick. Despejar o inventário inteiro numa rede fraca demora alguns ticks; com muitos núcleos é instantâneo.
- **Sem nenhum servidor arrancado a rede não move nada** (o terminal mostra *SEM SERVIDORES*).
- O autocrafting faz `núcleos / 8` crafts por tick.
- O CPU é o que mais aquece: `cpuHeat` (0.006) × fator do tier por CPU.

## RAM — cache, sessões e tarefas

| RAM | GB | ECC |
|---|---|---|
| RAM 16 GB | 16 | — |
| RAM 64 GB | 64 | — |
| RAM ECC 16 GB | 16 | ✔ |
| RAM ECC 64 GB | 64 | ✔ |

A RAM de todos os servidores arrancados da rede soma-se e serve para:

- **Cache**: os tipos de itens usados recentemente (LRU, `0.5` tipos por GB) ficam em RAM. Guardar/tirar um item em cache custa **¼ da energia** e **não aquece os discos**. O NOC mostra a taxa de acertos da cache.
- **Sessões**: cada `16 GB` serve um terminal à velocidade total. Terminais a mais ficam **ocupados** (atualizam a cada 3 s e mostram *Ocupado: mais RAM*).
- **Tarefas de crafting**: uma tarefa pode envolver até `256` itens por GB. Ver [Autocrafting](Autocrafting.md).
- **ECC**: em HARDCORE, um servidor com **toda** a RAM ECC nunca corrompe os seus discos.

## GPU — crafting em paralelo

| GPU | Crafts/tick extra | Calor | Energia |
|---|---|---|---|
| GPU | +4 | x3 | x3 |
| GPU Pro | +16 | x8 | x8 |

A GPU vai no slot PCIe do servidor e acelera **só o autocrafting** (soma aos crafts por tick dos CPUs). É a peça que mais aquece — uma GPU Pro sozinha gera quase tanto calor como 8 discos HDD.

## RAID 1 (espelho)

No ecrã do servidor, **RAID 1** liga o espelho entre as duas baias (para RAID 0/5/6/10 com até 12 discos, usa um [Storage Array](Storage-Array.md)):

- precisa de **dois discos do mesmo tipo**, com o segundo **vazio** (o primeiro é copiado para ele);
- a rede vê **um só disco** (a capacidade é a de um disco) e cada escrita vai para os dois;
- se tirares um disco, o servidor continua a servir os dados pelo outro (**degradado**, indicador laranja);
- pões um disco **vazio do mesmo tipo** e ele é **reconstruído sozinho** em 1 s (indicador verde);
- em **HARDCORE**, a corrupção de **um** disco é reparada pelo espelho; só a falha dos **dois no mesmo segundo** perde itens.

## Overclock

No ecrã do servidor, **Overclock**: débito **x1.5**, mas o calor e a energia dos CPUs **x2**. Em HARDCORE, se o rack entrar em crítico, cada CPU em overclock tem 2%/segundo de probabilidade de **queimar** (desaparece, com fumo).

## Calor de um rack cheio (valores padrão)

| Rack | Calor/tick | Unidades de refrigeração para estabilizar |
|---|---|---|
| 8 servidores, 1×CPU 8n + 16 GB + 2 HDD | 0.152 | 2 |
| 8 servidores, 1×CPU 16n + 2×64 GB + 2 SSD | 0.17 | 3 |
| 8 servidores, 2×CPU 64n em overclock + 2 NVMe | ~1.2 | impossível — vai a crítico |

Ver [Calor e refrigeração](Calor-e-Refrigeracao.md).
