# Calor e refrigeração

Cada rack (os 2 blocos) tem uma **temperatura** (começa nos 20 °C, a temperatura ambiente).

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
arrefecimento = passiveCooling (0.06) + nº de unidades de refrigeração encostadas × fanCooling (0.05)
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

O estado crítico tem **histerese**: só sai quando a temperatura desce abaixo de 70 °C — evita ligar/desligar em loop.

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
- Não arrefece abaixo da temperatura ambiente (20 °C).

| Opção | Padrão |
|---|---|
| `chillerUsage` | 80 FE/t |
| `chillerCooling` | 0.6 °/tick (partilhado) |
| `chillerRange` | 8 blocos |
| `chillerWater` | 0.25 mB/t |
