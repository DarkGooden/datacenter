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

> **PUE:** o Ecrã NOC mostra a eficiência energética do datacenter: (TI + refrigeração) / TI. Ver [Calor e refrigeração](Calor-e-Refrigeracao.md#pue-eficiência-energética).

## Sem energia

Se o buffer não tiver energia para o tick, a rede fica **offline**: o controlador apaga-se, os racks mostram LEDs vermelho escuro e o terminal mostra *REDE OFFLINE*. Nada se perde. A rede só volta a ligar quando o controlador tiver energia para 100 ticks de consumo (`restartReserveTicks`), para não piscar com uma fonte fraca.

## Produzir e transportar energia

O mod traz a sua própria infraestrutura elétrica (e funciona com geradores e cabos de outros mods, porque tudo é FE):

| Bloco | O que faz |
|---|---|
| **Gerador a Combustão** | Queima qualquer combustível de fornalha e produz **60 FE/t** (`generatorOutput`). Um carvão dá 1600 ticks = 96 000 FE. Empurra a energia pelos cabos. |
| **Cabo de Energia de Cobre** | Liga geradores e baterias às máquinas e ao controlador da rede. Liga-se sozinho a tudo o que aceita FE, e aceita o FE que os geradores de outros mods (Powah, Create: New Age, Mekanism...) lhe empurram (`cableAcceptsForeign`). |
| **Banco de Baterias (UPS)** | Guarda **2 M FE**, recebe e dá até **2000 FE/t**. Mantém o buffer do controlador a pelo menos 10 % (`gridReserve`): os geradores enchem o controlador e as outras máquinas até aí, repartindo por igual, depois carregam o banco e só então o resto do controlador; quando os geradores não chegam, o banco alimenta a rede (falta de combustível = o datacenter continua ligado). O LED acende enquanto descarrega. |

### Gerador de backup e autonomia da UPS

- **Modo do gerador:** o botão no ecrã do gerador alterna entre **contínuo** e **backup**.
  - Em **backup**, o gerador fica parado enquanto as baterias da rede estiverem carregadas. Arranca quando a bateria mais vazia desce abaixo de **30 %** e pára quando todas chegam a **90 %**, como um gerador diesel de emergência.
  - Sem baterias na rede, trabalha sempre.
- **Ecrã do banco de baterias:** mostra a carga, a entrada e a saída em FE/t.
  - Quando está a descarregar, mostra também a **autonomia** (por exemplo *"Em bateria · autonomia 12m 30s"*).
  - Um datacenter bem montado tem geradores em modo contínuo para a carga normal, UPS para os picos e um gerador de backup para as faltas de combustível.

Regras de distribuição:
- Os geradores dão primeiro às **máquinas e controladores** e só o que sobra vai para as **baterias**.
- As baterias nunca se carregam umas às outras.
- Uma máquina ou controlador encostado a um gerador também recebe, sem cabo.

**Prioridade:** a carga do próprio datacenter (controlador, chiller, arrefecimento) recebe primeiro; as máquinas de produção ficam com o resto (`gridItPriority`). Se os geradores não chegam, o forno de arco abranda, mas os servidores e os contratos não caem.

## Máquinas

Cada máquina de produção tem um buffer próprio de **20 000 FE** (os controladores de multibloco têm 160 000) e gasta FE por tick só enquanto trabalha:

| Máquina | FE/t |
|---|---|
| Triturador, Trefiladora | 16 |
| Prensa, Testador de Chips | 20 |
| Forno de Ligas, Serra de Wafers | 24 |
| Reator Químico | 30–40 |
| Montadora | 24–128 (conforme a receita) |
| Forno de Arco | 120 |
| Puxador de Cristais | 200 |
| Sala Limpa de Litografia | 400 |

## Sem mods de energia?

Na [configuração](Configuracao.md), põe `requireEnergy = false` e a rede funciona sem FE.
