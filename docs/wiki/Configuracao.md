# Configuração

Ficheiro: `config/datacenter-common.toml`. Também editável no jogo em **Mods → Datacenter → Config**.

## Geral

| Opção | Padrão | Descrição |
|---|---|---|
| `difficulty` | `CASUAL` | `CASUAL`: sobreaquecimento só limita e desliga. `HARDCORE`: racks críticos corrompem discos. Ver [Calor](Calor-e-Refrigeracao.md). |

## `[energy]`

| Opção | Padrão | Descrição |
|---|---|---|
| `requireEnergy` | `true` | `false` = rede funciona sem FE |
| `controllerCapacity` | 200000 | Buffer de FE do controlador |
| `controllerIdleUsage` | 10 | FE/t do controlador |
| `rackIdleUsage` | 5 | FE/t por rack |
| `driveUsage` | 2 | FE/t por disco (× fator do tier) |
| `operationCost` | 20 | FE por operação de guardar/tirar |

## `[heat]`

| Opção | Padrão | Descrição |
|---|---|---|
| `heatPerDrive` | 0.02 | °C/tick por disco (× fator do tier) |
| `activityHeat` | 0.05 | °C extra por operação num disco |
| `passiveCooling` | 0.03 | °C/tick que um rack perde sozinho |
| `fanCooling` | 0.05 | °C/tick por ventoinha encostada |
| `throttleTemperature` | 70 | A partir daqui o rack não aceita escrita |
| `criticalTemperature` | 100 | Crítico: desliga (casual) / corrompe (hardcore) |
| `corruptionChance` | 0.05 | Hardcore: probabilidade/segundo/disco de corrupção |

## Predefinições sugeridas

**Relaxado:** `heatPerDrive = 0.01`, `requireEnergy = false`.

**Servidor técnico hardcore:** `difficulty = HARDCORE`, `fanCooling = 0.03`, `corruptionChance = 0.1`.
