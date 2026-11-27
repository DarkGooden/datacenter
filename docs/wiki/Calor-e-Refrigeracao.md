# Calor e refrigeração

Cada rack (os 2 blocos) tem uma **temperatura** (começa nos 20 °C, a temperatura ambiente).

## Como aquece

Por tick, um rack **ligado** ganha:

```
calor = Σ (fator de calor do disco × heatPerDrive)  + activityHeat por cada operação
```

| Disco | Fator | °C/tick (padrão) |
|---|---|---|
| HDD | 1.0 | 0.020 |
| SSD | 0.6 | 0.012 |
| NVMe | 1.8 | 0.036 |

E perde:

```
arrefecimento = passiveCooling (0.06) + nº de unidades de refrigeração encostadas × fanCooling (0.05)
```

### Exemplos (valores padrão)

| Rack | Ventoinhas | Balanço/tick | Resultado |
|---|---|---|---|
| 8 × HDD | 0 | +0.10 | chega a 70 °C em ~25 s |
| 8 × HDD | 2 (atrás) | 0.00 | estável |
| 8 × SSD | 1 | −0.014 | estável |
| 8 × NVMe | 0 | +0.228 | **crítico em ~18 s** |
| 8 × NVMe | 5 | −0.022 | estável |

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

## Dicas

- Mistura discos: SSDs aquecem pouco, NVMe muito.
- Duas ventoinhas atrás de cada rack (corredor quente) chegam para HDD e SSD.
- O terminal continua a funcionar mesmo com alguns racks limitados — a rede escolhe os que estão frios para escrever.
