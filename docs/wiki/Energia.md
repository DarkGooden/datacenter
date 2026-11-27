# Energia

A rede funciona a **FE (Forge Energy)**, compatível com praticamente todos os mods técnicos de NeoForge.

## Onde entra a energia

Só o **Network Controller** recebe energia, por qualquer face. Os cabos de fibra **não** transportam FE. O controlador guarda até **200 000 FE** (configurável).

## Consumo (valores padrão)

| Fonte | FE/tick |
|---|---|
| Controlador | 10 |
| Cada rack | 5 |
| Cada disco | 2 × fator de energia |
| Cada operação (guardar/tirar) | 20 FE (uma vez) |

| Disco | Fator | FE/t |
|---|---|---|
| HDD | 1.0 | 2 |
| SSD | 1.5 | 3 |
| NVMe | 2.5 | 5 |

**Exemplo:** controlador + 4 racks com 4 SSD cada = 10 + 4×5 + 16×3 = **78 FE/t**.

## Sem energia

Se o buffer não tiver energia para o tick, a rede fica **offline**: o controlador apaga-se, os racks mostram LEDs vermelho escuro e o terminal mostra *REDE OFFLINE*. Nada se perde.

## Sem mods de energia?

Na [configuração](Configuracao.md), põe `requireEnergy = false` e a rede funciona sem FE.
