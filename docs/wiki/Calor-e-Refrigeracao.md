# Calor e refrigeração

Cada rack (os 2 blocos) tem uma **temperatura** (começa nos 20 °C, a temperatura ambiente).

## Temperatura ambiente

O ambiente é o ar à volta do rack ou do storage array. Um rack nunca arrefece abaixo dele, e o arrefecimento passivo e das ventoinhas cresce com a diferença para ele (o `temperatura − 20` mais abaixo é na verdade `temperatura − ambiente`).

| Onde | Ambiente |
|---|---|
| Overworld | 20 °C (com `biomeAmbient`: uns 32 °C num deserto, 12 °C em planícies nevadas) |
| Nether | 40 °C |
| The End | 10 °C |
| Lua, Marte, Glacio (Ad Astra) | −30, −20, −25 °C |
| Mercúrio, Vénus (Ad Astra) | 50, 60 °C |
| Qualquer órbita (Ad Astra) | −40 °C |

Um datacenter na Lua ou em órbita **arrefece quase de graça**, e um no Nether ou em Vénus tem pouca folga até aos 70 °C. Muda a tabela com `ambientDimensions` ([Configuração](Configuracao.md#ambient)). Uma **onda de calor** ([incidente](Contratos-e-Faturacao.md#tickets-de-incidente)) soma 15 °C ao ambiente de uma rede inteira durante 3 minutos.

Cumprir o SLA de um contrato durante um ciclo inteiro com uma Consola de Faturação fora do Overworld dá a conquista **Uptime Fora da Terra**.

## Como aquece

Por tick, um rack **ligado** ganha:

```
calor = Σ discos (fator × heatPerDrive) + Σ CPUs (fator × cpuHeat × overclock) + Σ RAM × ramHeat
        + activityHeat por cada operação que não está em cache
```

| Disco | Fator | °C/tick (padrão) |
|---|---|---|
| HDD | 1.0 | 0.006 |
| SSD | 0.6 | 0.0036 |
| NVMe | 1.8 | 0.0108 |
| CPU 8 núcleos | 1.0 | 0.006 |
| CPU 16 núcleos | 2.0 | 0.012 |
| CPU 64 núcleos | 5.0 | 0.030 (0.060 em overclock) |
| RAM | — | 0.001 |

Só contam os servidores **arrancados**.

E perde:

```
arrefecimento = (passiveCooling (0.06) + unidades de refrigeração encostadas (pesadas pela orientação) × fanCooling (0.05))
                × (temperatura − 20) / coolingReference (50)
```

O ar arrefece mais quanto mais quente está o rack, por isso **cada carga estabiliza numa temperatura**:

```
temperatura de equilíbrio = 20 + 50 × calor / (passiveCooling + ventoinhas × fanCooling)
```

Por exemplo, um rack com 8 CPUs de 16 núcleos fica crítico sem ventoinhas, a ~61 °C com 3 e a ~48 °C com 5. Um servidor com um CPU básico fica perto dos 30 °C.

## Corredor quente / corredor frio

Os racks e os storage arrays **aspiram ar à frente**, do lado da porta, que é o corredor frio, e **deitam o ar quente atrás**, para o corredor quente. A orientação conta:

- **Unidades de refrigeração in-row:** arrefecem a 100 % quando estão viradas **para o mesmo lado** que o rack em que encostam, porque sopram ar frio para o corredor frio.
  - De lado arrefecem 75 % (`aisleSideCooling`).
  - Viradas para trás, a soprar para o corredor quente, arrefecem 50 % (`aisleWrongCooling`).
  - Colocadas por quem está à frente do rack, ficam logo bem viradas.
- **Recirculação:** se a 1–2 blocos à frente de um rack estiver **as costas** de outro rack ou array virado para o mesmo lado, esse rack aspira o ar quente do outro e **aquece 25 % mais** (`recirculationHeat`).
  - O ecrã do rack mostra *⚠ Recirculação de ar quente*.
  - Um bloco sólido entre os dois, como uma parede ou um painel de contenção, corta a recirculação.

**A regra de um datacenter a sério:** filas de racks **frente com frente**, a partilhar um corredor frio, e **costas com costas**, a partilhar um corredor quente.

```
   costas  costas          <- corredor quente
 [rack][rack][rack]  ^ frente
                           <- corredor frio (unidades in-row viradas para aqui)
 [rack][rack][rack]  v frente
   costas  costas          <- corredor quente
```

O ecrã do rack mostra as **unidades de refrigeração efetivas**, por exemplo *Refrigeração: 1.75* para duas unidades bem viradas e uma de lado.

## Contenção de corredores

Num datacenter a sério, os corredores são **fechados** para o ar frio e o ar quente não se misturarem. Usa o **Painel de Contenção** (vidro com moldura; 6 vidros + 2 ferro dão 8):

- Põe uma fila de painéis **por cima do corredor frio**, à frente dos racks, à altura do topo deles: o bloco logo acima do rack ou até 2 mais acima.
- Faz o mesmo **por cima do corredor quente**, atrás.
- O corredor tem de estar livre ao nível do chão: uma parede ou uma unidade de refrigeração encostada nesse sítio não conta como corredor.

| Corredores contidos | Arrefecimento a ar |
|---|---|
| nenhum | ×1 |
| frio **ou** quente | ×1.25 |
| frio **e** quente | ×1.5 |

- **O que conta como arrefecimento a ar:** as unidades in-row e os chillers. O tanque de imersão e a refrigeração passiva não ganham nada.
- **Bónus:** +25 % por corredor (`containmentBonus`).
- **No ecrã do rack:** *Corredor frio contido*, *Corredor quente contido* ou os dois. O número de *Refrigeração* já inclui o bónus.

![Corredor frio contido com painéis](images/screenshots/shot_containment.png)

```
   [painel][painel][painel]      <- teto do corredor quente
   costas  costas  costas
 [rack]  [rack]  [rack]    ^ frente
   [painel][painel][painel]      <- teto do corredor frio
 [rack]  [rack]  [rack]    v frente
```

### Exemplos (valores padrão)

| Rack | Ventoinhas | Balanço/tick | Resultado |
|---|---|---|---|
| 8 servidores (CPU 8n + 16 GB + 2 HDD) | 0 | +0.092 | chega a 70 °C em ~27 s |
| 8 servidores (CPU 8n + 16 GB + 2 HDD) | 2 (atrás) | −0.008 | estável |
| 8 servidores (CPU 16n + 2×64 GB + 2 SSD) | 3 | −0.04 | estável |
| 8 servidores (2×CPU 64n em overclock + 2 NVMe) | 0 | ≈ +1.1 | **crítico em ~4 s** |

As ventoinhas contam em qualquer face livre das duas metades (até 10). Numa fila de racks lado a lado sobram a traseira (2) e o topo (1), por isso racks só de NVMe precisam de ficar mais isolados.

## Estados

| Estado | Quando | O que acontece | LEDs |
|---|---|---|---|
| **Online** | < 70 °C | Normal | verde |
| **Limitado** | ≥ 70 °C | O rack **não aceita itens novos** (a rede escreve noutros racks); ainda podes ler | laranja |
| **Crítico** | ≥ 100 °C | Ver modo abaixo | vermelho a piscar |
| **Offline** | Sem controlador/energia | Itens invisíveis, não aquece | vermelho escuro |

O estado crítico tem **histerese**: só sai quando a temperatura desce abaixo de 70 °C — evita ligar/desligar em loop. Ao entrar em crítico, o rack ou array toca um **alarme** (opção `sounds`).

![GUI do rack em estado crítico](images/screenshots/gui_rack.png)

## Modos de dificuldade

Escolhe em **Mods → Datacenter → Config** (ou `config/datacenter-common.toml`).

### CASUAL (padrão)
Em crítico o rack **desliga-se**: os itens ficam inacessíveis, deixa de gerar calor e arrefece. **Nunca se perdem itens.**

### HARDCORE
Em crítico o rack **continua a funcionar** (e a aquecer). A cada segundo, cada disco tem 5% de probabilidade de **corromper**: perde 25–100% de um tipo de item aleatório. Sai fumo e ouve-se um chiado. Arrefece os teus racks!

Proteções: servidores com **RAM ECC** não corrompem; servidores com **RAID 1** sincronizado reparam a falha de um disco (ver [Servidores e computação](Servidores-e-Computacao.md)). Nos [Storage Arrays](Storage-Array.md) os discos morrem e o nível de RAID decide se o volume sobrevive.

## Dicas

- Mistura discos: SSDs aquecem pouco, NVMe muito.
- Duas ventoinhas atrás de cada rack (corredor quente) chegam para HDD e SSD.
- O terminal continua a funcionar mesmo com alguns racks limitados — a rede escolhe os que estão frios para escrever.

## Chiller arrefecido a água

Quando as unidades in-row já não chegam, usa um **Chiller Arrefecido a Água**:

- Arrefece **todos** os racks e storage arrays num raio de **8 blocos** (2 para cima e para baixo). Reparte **0.6 °/tick** entre eles, o equivalente a 12 unidades in-row.
- Gasta **80 FE/t** e evapora **0.25 mB/t** de água.
  - **Encher o tanque** (16 000 mB): uma **fonte de água** encostada ao chiller (o abastecimento do edifício), baldes, ou tubos de outros mods.
  - **Sem FE ou sem água,** pára, e o LED fica âmbar.
- O ecrã mostra a água, a energia e quantos racks e arrays está a arrefecer.
- Não arrefece abaixo da temperatura ambiente (20 °C). Quando todos os racks e arrays ao alcance estão a menos de 0,1 °C da temperatura ambiente, fica em repouso (não gasta FE nem água) e só volta a arrancar quando um passa 1 °C acima (`chillerStop`, `chillerStart`).

| Opção | Padrão |
|---|---|
| `chillerUsage` | 80 FE/t |
| `chillerCooling` | 0.6 °/tick (partilhado) |
| `chillerRange` | 8 blocos |
| `chillerWater` | 0.25 mB/t |

## Torre de arrefecimento (multibloco 3×5×3)

Os chillers deitam o calor fora numa **torre de arrefecimento**:

- **Alcance:** com **100 FE/t**, a torre serve todos os chillers num raio de **16 blocos**.
- **Efeito nos chillers servidos:**
  - arrefecem **o dobro** (`towerBoost`);
  - **não gastam água do próprio tanque**, porque a água de compensação vem da bacia da torre.
- **Ecrãs:** o do chiller mostra *"Torre de arrefecimento"*. O da torre mostra quantos chillers serve ou o primeiro bloco em falta.

Legenda: `T` = Carcaça de Torre, `W` = **fonte de água** (a bacia), `F` = Ventilador de Torre, `C` = controlador, `.` = ar.

```
Camada 1   Camada 2   Camada 3   Camada 4   Camada 5
T T T      T C T      T T T      T T T      T T T
T T T      T W T      T . T      T . T      T F T
T T T      T T T      T T T      T T T      T T T
```

## Refrigeração por imersão

O **Tanque de Refrigeração por Imersão** encosta-se a um rack (qualquer metade) ou a um storage array. Os servidores ficam mergulhados em fluido dielétrico:

- **Arrefecimento:** retira **0.25 °/tick a cada** rack ou array encostado, o equivalente a 5 unidades in-row.
- **Energia:** só gasta a bomba, **10 FE/t**.
- **Fluido:** o tanque leva 8000 mB e o fluido degrada-se devagar (0.05 mB/tick por rack).
  - Repõe com frascos de **Fluido Dielétrico** (clique direito ou funil).
  - O fluido faz-se no reator químico: 2 pó de carvão + 2 frascos.
- **Ecrã:** mostra o fluido e quantos racks está a arrefecer.

| Opção | Padrão |
|---|---|
| `immersionCooling` | 0.25 °/tick por rack/array |
| `immersionUsage` | 10 FE/t |
| `immersionWear` | 0.05 mB/tick por rack/array |
| `towerUsage` | 100 FE/t |
| `towerBoost` | ×2 |
| `towerRange` | 16 blocos |

## Comparação

| Solução | Arrefecimento | Custo |
|---|---|---|
| Unidade in-row | 0.05 °/tick num rack encostado | nenhum |
| Tanque de imersão | 0.25 °/tick em cada rack encostado | 10 FE/t + fluido |
| Chiller | 0.6 °/tick repartidos num raio de 8 | 80 FE/t + água |
| Chiller + torre | 1.2 °/tick repartidos, sem água | + 100 FE/t da torre |
| Contenção de corredores | ×1.25 por corredor nas unidades e nos chillers | só os painéis |

## PUE (eficiência energética)

O **PUE** (*Power Usage Effectiveness*) é a métrica que os datacenters reais usam:

```
PUE = (energia de TI + energia de refrigeração) / energia de TI
```

- **TI:** o controlador, os racks, os servidores, os arrays, as fitas e os gateways cloud.
- **Refrigeração:** o consumo dos chillers, dos tanques de imersão e das torres de arrefecimento num raio de **32 blocos** do controlador (`pueRadius`).
- **Onde se vê:** no **Ecrã NOC**, ao lado do consumo total, e ao clicar no controlador.
- **Cores:** verde até 1.30, amarelo até 1.60, laranja até 2.00, vermelho acima.

| Configuração | PUE típico |
|---|---|
| Só unidades in-row (passivas) | 1.00, mas arrefecem pouco |
| Imersão (10 FE/t por tanque) | 1.05–1.15 |
| Chillers (80 FE/t) | 1.3–2.0 |
| Chillers + torre de arrefecimento | mais FE, mas o dobro do arrefecimento por chiller |

Um bom datacenter arrefece **tudo o que precisa** com o PUE mais baixo possível. Corredores quente/frio bem feitos e contidos, e imersão nos racks mais quentes, baixam o PUE: precisas de menos chillers para o mesmo calor.
