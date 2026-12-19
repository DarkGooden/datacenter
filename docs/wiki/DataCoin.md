# DataCoin

> **Desligado na 0.9.0.** A Consola Cripto, o DataCoin e a Carteira ficaram de fora por agora e voltam numa versão futura. Esta página descreve como funcionavam na 0.8.

O **DataCoin** (DC) é a moeda do datacenter. Minera-se com as **GPUs** da rede e gasta-se na **loja** da Consola Cripto ou a **alugar núcleos na cloud**, troca-se com outros jogadores ou vende-se por esmeraldas.

A moeda existe em dois sítios:

- como **saldo da rede**, guardado no controlador, com três casas decimais (12,345 DC);
- como **item**, o DataCoin, que vai para os discos como qualquer outro item e se troca à mão.

Há ainda a **Carteira**, um item que guarda DataCoin como saldo pessoal.

![Consola Cripto](images/screenshots/gui_crypto.png)

## Consola Cripto

Liga-a à rede, como um terminal, e abre-a (clique direito). Todas as consolas de uma rede mostram o mesmo saldo e a mesma mineração, porque isso pertence ao controlador.

| Parte do ecrã | O que faz |
|---|---|
| **Mineração** (− / +) | Parte das GPUs de computação que minera: 0, 25, 50, 75 ou 100 % |
| Linha azul | Poder de mineração (H/s) e quanto rende por minuto |
| **Saldo** | DataCoin da rede |
| **Cloud** | Aluga núcleos de CPU na cloud com DataCoin (ver abaixo); com um aluguer a correr, o botão mostra o tempo que falta, a verde |
| **1 DC = …** | Preço no mercado, em esmeraldas, e a variação desde o último passo (▲ / ▼) |
| **Tirar 1 / Tirar 10** | Passa moedas do saldo para a rede, como itens DataCoin |
| **Depositar** | Passa os itens DataCoin da rede para o saldo |
| **Vender / Comprar** | Troca saldo por esmeraldas da rede e vice-versa, ao preço do mercado |
| **Slot da carteira**, **→ Carteira**, **← Carteira** | Paga 10 DC à carteira; passa a carteira toda para o saldo (só o dono) |
| **Loja** | Clica numa oferta para comprar uma unidade, que vai para a rede |

Os itens e as esmeraldas entram e saem pelos LUNs do autocrafting (ver [SAN](SAN.md)).

## Mineração

1. As GPUs que mineram têm de estar em servidores com **SO de Computação** ou **Hipervisor** (como no autocrafting).
2. Cada GPU dá **hashes**:
   - GPU: 1 hash;
   - GPU Pro: 4 hashes;
   - no Hipervisor, 75 % disso; com overclock, 1,5×.
3. Cada hash minera **0,001 DC por segundo** (`cryptoReward`), ou seja 3,6 DC por hora.

**Halving:** a recompensa cai para **metade** a cada **1000 DC** minerados no mundo inteiro (`cryptoHalving`), somando todas as redes e todos os jogadores. Quem começa cedo ganha mais. O ecrã mostra `½^n` depois do primeiro halving.

**O custo:**
- As GPUs que mineram **saem do autocrafting**: a 50 %, só metade das GPUs soma crafts.
- As GPUs a minerar **aquecem e gastam mais**: até 1,5× com a mineração a 100 % (`cryptoMiningHeat`). Um rack com muitas GPUs a minerar precisa de [refrigeração](Calor-e-Refrigeracao.md) a sério.
- Com a rede offline ou um rack crítico, as GPUs desse rack param e não mineram.
- **HARDCORE:** num rack crítico, cada GPU a minerar pode **queimar** (desaparece). A probabilidade por segundo é `cpuBurnChance` × a parte a minerar: 2 % com a mineração a 100 %.

## Mercado

- O preço começa em **2 esmeraldas** (`cryptoBasePrice`).
- A cada **5 minutos** (`cryptoPriceInterval`) dá um passo aleatório (`cryptoVolatility`) e tende a voltar ao preço base.
- Fica sempre entre 1/8 e 8× o preço base.
- O preço é o mesmo para todo o mundo.
- Vender paga **5 % abaixo** do preço e comprar custa **5 % acima** (`cryptoSpread`).
  - Exemplo, com o preço a 2: vender 10 DC dá 19 esmeraldas; comprar 10 DC custa 21.
- A moeda é a mesma dos [contratos de clientes](Contratos-e-Faturacao.md) (`contractCurrency`). Os clientes pagam em esmeraldas e o mercado converte-as em DataCoin.

## Loja

Por omissão, a loja da consola vende:

| Item | Preço |
|---|---|
| GPU | 8 DC |
| GPU Pro | 40 DC |
| CPU de 64 núcleos | 30 DC |
| RAM ECC 64 GB | 16 DC |
| Disco NVMe | 10 DC |
| Ótica de Projeção EUV | 120 DC |
| Diamante | 3 DC |
| Lingote de netherite | 25 DC |

A lista muda-se em `cryptoShop` (até 9 ofertas, `item=preço`).

## Aluguer de cloud

O botão **Cloud** paga **5 DC** (`cryptoCloudPrice`) e dá à rede mais **64 núcleos de CPU** (`cryptoCloudCores`) durante **10 minutos** (`cryptoCloudMinutes`).

- Os núcleos da cloud contam como os dos nós de computação: aceleram o autocrafting e seguram os [contratos de clientes](Contratos-e-Faturacao.md), por exemplo durante os picos de carga.
- Carregar de novo soma mais 10 minutos, até 6 alugueres à frente (1 hora).
- Com um aluguer a correr, o botão mostra a verde o tempo que falta. Com a rede offline, não se aluga.
- Com `cryptoCloudPrice` = 0, o botão não faz nada.

## Carteira

A **Carteira** faz-se com 2 de couro, um lingote de ouro e uma redstone (sem forma).

- Usa-a (clique direito) para ficares **dono**. Depois disso, usá-la mostra o saldo.
- **Qualquer pessoa pode pagar** a uma carteira: põe-na no slot de uma Consola Cripto e carrega em **→ Carteira**.
- **Só o dono** (ou um operador) passa o saldo da carteira para a rede, com **← Carteira**.
- O saldo fica no item: a carteira pode ser guardada, levada ou deixada num baú.

**Para pagar a outro jogador:**
- dá-lhe itens DataCoin; ou
- põe a carteira dele na tua consola e paga-lhe.

## Comando de admin

`/datacenter crypto <consola> <operação> [n]`, com nível de permissão 2. Faz o mesmo que os botões da consola indicada:

| Operação | O que faz |
|---|---|
| `balance` | Mostra o saldo |
| `grant` | Dá n DC à rede |
| `share` | Põe a mineração em n quartos das GPUs (0–4) |
| `withdraw`, `deposit`, `sell`, `buy` | Os botões Tirar, Depositar, Vender e Comprar, com n moedas |
| `towallet`, `fromwallet` | Os botões da carteira |
| `shop` | Compra a oferta número n (a primeira é 0) |
| `cloud` | O botão Cloud |

Devolve o saldo da rede em milésimas de DC.

## Opções

Ver `[crypto]` na [Configuração](Configuracao.md#crypto).
