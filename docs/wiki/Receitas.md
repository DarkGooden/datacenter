# Receitas

As receitas desta página usam a mesa de crafting. `C` = **Circuit Board**.

> **Modo REALISTIC (padrão):** a placa de circuito, os discos, os CPUs, a RAM, as GPUs e as fitas LTO **não** têm receita de mesa de crafting: fazem-se nas máquinas (ver [Produção](Producao.md) e [Fabrico de chips](Fabrico-de-Chips.md)). As receitas abaixo marcadas com *(SIMPLE)* só existem com `recipeMode = SIMPLE`.

`T` = lingote de estanho, `Cu` = lingote de cobre, `M` = Carcaça de Máquina, `Br` = lingote de bronze.

### Circuit Board (×2) *(SIMPLE)*
```
[pepita de ouro] [redstone]   [pepita de ouro]
[quartzo]        [lingote ferro] [quartzo]
```
Sem quartzo do Nether, rende 1: troca o quartzo por **lingotes de cobre**.

### HDD Drive *(SIMPLE)*
```
[ferro] [ferro]    [ferro]
[ferro] [C]        [ferro]
[ferro] [redstone] [ferro]
```

### SSD Drive *(SIMPLE)*
```
[ouro] [C]                [ouro]
[C]    [bloco redstone]   [C]
[ouro] [C]                [ouro]
```

### NVMe Drive *(SIMPLE)*
```
[diamante] [C]         [diamante]
[C]        [esmeralda] [C]
[diamante] [C]         [diamante]
```

### Server Rack
```
[ferro]         [painel vidro] [ferro]
[barras ferro]  [C]            [barras ferro]
[ferro]         [painel vidro] [ferro]
```

### Fiber Optic Cable (×8)
```
[painel vidro]      [painel vidro] [painel vidro]
[cristais prismarine] [fio]        [cristais prismarine]
[painel vidro]      [painel vidro] [painel vidro]
```
Sem prismarine, rende 4: troca os cristais por **lingotes de cobre**.

### Manual do Datacenter (sem forma)
```
[livro] + [Fiber Optic Cable]
```

### Network Controller
```
[ferro] [C]        [ferro]
[C]     [diamante] [C]
[ferro] [C]        [ferro]
```

### Storage Terminal
```
[painel vidro] [painel vidro] [painel vidro]
[ferro]        [C]            [ferro]
[ferro]        [redstone]     [ferro]
```

### Cooling Fan
```
[ferro]        [barras ferro] [ferro]
[barras ferro] [redstone]     [barras ferro]
[ferro]        [barras ferro] [ferro]
```

> Os ficheiros estão em `src/main/resources/data/datacenter/recipe/` e são gerados por `tools/generate_assets.py`. Usa JEI/EMI para ver no jogo.

## Computação

### Servidor 2U
```
[ferro]        [ferro] [ferro]
[barras ferro] [C]     [barras ferro]
[ferro]        [ferro] [ferro]
```

### CPU de 8 núcleos
```
[quartzo] [pepita ouro] [quartzo]
[pepita ouro] [C]       [pepita ouro]
[quartzo] [redstone]    [quartzo]
```
*(SIMPLE)* Também com **fragmentos de ametista** no lugar do quartzo.

### CPU de 16 núcleos
```
[diamante] [ouro]     [diamante]
[ouro]     [CPU 8n]   [ouro]
[diamante] [ouro]     [diamante]
```

### CPU de 64 núcleos
```
[fragmento netherite] [ametista] [fragmento netherite]
[ametista]            [CPU 16n]  [ametista]
[fragmento netherite] [ametista] [fragmento netherite]
```

### RAM 16 GB
```
[redstone]    [redstone]    [redstone]
[pepita ferro] [C]          [pepita ferro]
[pepita ouro] [pepita ouro] [pepita ouro]
```

### RAM 64 GB
```
[lápis] [RAM 16] [lápis]
[RAM 16] [C]     [RAM 16]
[lápis] [RAM 16] [lápis]
```

### RAM ECC (16 ou 64 GB)
A RAM normal rodeada de 4 esmeraldas (em cruz).

### NOC Display
```
[painel vidro] [painel vidro]    [painel vidro]
[painel vidro] [pó glowstone]    [painel vidro]
[ferro]        [C]               [ferro]
```

### GPU
```
[ferro] [ouro]    [ferro]
[C]     [CPU 8n]  [C]
[ferro] [ouro]    [ferro]
```

### GPU Pro
```
[diamante] [pó glowstone] [diamante]
[ouro]     [GPU]          [ouro]
[diamante] [pó glowstone] [diamante]
```

## Importação / exportação

### Módulo de Importação
```
[ferro] [C]     [ferro]
[ferro] [funil] [ferro]
```

### Módulo de Exportação
```
[ferro] [funil] [ferro]
[ferro] [C]     [ferro]
```

## Servidores

| Item | Receita (REALISTIC) |
|---|---|
| Servidor 1U | `SSS` / `FPF` — S = chapa de aço, F = módulo de ventilação, P = fonte |
| Servidor 2U | `SSS` / `FPF` / `SSS` |
| Servidor 4U | `SSS` / `FPF` / `SFS` |

No modo SIMPLE os chassis usam ferro, grades de ferro e uma placa de circuito. As placas-mãe e as medias de instalação fazem-se na Montadora (ver [Fabrico de chips](Fabrico-de-Chips.md#componentes-finais-montadora)); no modo SIMPLE também têm receita de mesa de crafting.

## Máquinas e energia

### Carcaça de Máquina (×2)
```
[ferro] [T]  [ferro]
[T]     [ ]  [T]
[ferro] [T]  [ferro]
```

### Gerador a Combustão
```
[ferro] [ferro]    [ferro]
[Cu]    [fornalha] [Cu]
[ferro] [M]        [ferro]
```

### Cabo de Energia de Cobre (×12)
```
[alga seca] [alga seca] [alga seca]
[Cu]        [Cu]        [Cu]
[alga seca] [alga seca] [alga seca]
```
Também com **lã** (qualquer cor) no lugar da alga seca.

### Banco de Baterias (UPS)
```
[T]        [bloco redstone] [T]
[bloco redstone] [M]        [bloco redstone]
[T]        [Cu]             [T]
```

### Máquinas de processamento

Todas têm `M` no centro e a linha de baixo `[Cu/Br] [redstone] [Cu/Br]`:

| Máquina | Linha de cima | Linha do meio |
|---|---|---|
| Triturador | 3 sílex | pistão · M · pistão |
| Forno de Ligas Elétrico | 3 tijolos | fornalha · M · fornalha |
| Prensa | ferro · bigorna · ferro | pistão · M · pistão |
| Trefiladora | ferro · tesoura · ferro | grades · M · grades |
| Montadora | Br · crafter · Br | pistão · M · pistão (baixo: Br · redstone · Br) |
| Reator Químico | vidro · caldeirão · vidro | suporte de poções · M · suporte (baixo: Br) |
| Serra de Wafers | diamante · cortador de pedra · diamante | chapa de aço · M · chapa de aço (baixo: Br) |
| Testador de Chips | chapa de ouro · observador · chapa de ouro | fio de ouro · M · fio de ouro (baixo: Br · comparador · Br) |

### Controladores de multibloco

| Controlador | Receita |
|---|---|
| Forno de Arco Elétrico | chapas de aço à volta, observador em cima, 2 elétrodos de grafite ao lado de `M`, bloco de redstone em baixo |
| Puxador de Cristais | chapas de aço à volta, cadinho de quartzo em cima, 2 bobinas ao lado de `M`, comparador em baixo |
| Sala Limpa de Litografia | chapas de alumínio nos cantos, lente DUV em cima, 2 placas de circuito ao lado de `M`, comparador em baixo |

## Peças de multiblocos

| Bloco | Receita |
|---|---|
| Carcaça Refratária (×4) | tijolos do Nether nos cantos, chapas de aço nos lados, centro vazio |
| Bobina de Aquecimento | 8 fios de cobre à volta de um centro vazio |
| Elétrodo de Grafite | pó de carvão / lingote de aço / pó de carvão (coluna) |
| Cadinho de Quartzo | 7 blocos de quartzo em forma de U |
| Painel de Sala Limpa (×8) | chapas de alumínio nos cantos, betão branco nos lados |
| Vidro de Sala Limpa (×8) | chapas de alumínio nos cantos, vidro nos lados |
| Filtro HEPA (×2) | chapas de alumínio nos cantos, lã branca nos lados, módulo de ventilação no centro |
| Lente DUV | Montadora: 4 vidro + 4 ametista + 2 chapas de prata + 2 chapas de aço |
| Ótica EUV | Montadora: lente DUV + 2 fragmentos de eco + 4 chapas de electrum + 2 olhos de ender + 4 pó de obsidiana |

## Importação / exportação

### Porta de Acesso
```
[ferro] [funil] [ferro]
[C]     [fibra] [C]
[ferro] [funil] [ferro]
```

### Emissor de Nível
```
[ferro] [tocha de redstone] [ferro]
[C]     [comparador]        [C]
[ferro] [fibra]             [ferro]
```

### Gestor de Stock
```
[ferro] [crafter]    [ferro]
[C]     [comparador] [C]
[ferro] [fibra]      [ferro]
```

### Fornecedor de Padrões
```
[ferro] [funil]                  [ferro]
[C]     [Interface de Máquinas]  [C]
[ferro] [fibra]                  [ferro]
```

### Padrão de Processamento (sem forma)
```
[papel] + [papel] + [redstone] + [lápis-lazúli]
```

### Consola de Faturação
```
[ferro] [papel]     [ferro]
[C]     [esmeralda] [C]
[ferro] [fibra]     [ferro]
```

### Contratos de alojamento (sem forma)
```
Básico:      [papel] + [saco de tinta] + [pena] + [esmeralda]
Empresarial: [papel] + [saco de tinta] + [pena] + [lingote de ouro] + [esmeralda] + [esmeralda]
Corporativo: [papel] + [saco de tinta] + [pena] + [diamante] + [bloco de esmeralda]
Com Picos:   [papel] + [saco de tinta] + [pena] + [redstone] + [esmeralda] + [esmeralda]
Armazenam.:  [papel] + [saco de tinta] + [pena] + [baú] + [esmeralda]
```

### Mainframe Exascale
```
[rack]    [CPU extremo] [rack]
[GPU Pro] [netherite]   [GPU Pro]
[rack]    [CPU extremo] [rack]
```
O **Prémio Uptime** não tem receita.

### Consola Cripto

> Desligada na 0.9.0, tal como a Carteira.

```
[ferro] [GPU]            [ferro]
[C]     [lingote de ouro] [C]
[ferro] [fibra]          [ferro]
```

### Carteira (sem forma)
```
[couro] + [couro] + [lingote de ouro] + [redstone]
```

O DataCoin não tem receita: minera-se (ver [DataCoin](DataCoin.md)).

### Painel de Contenção (×8)
```
[vidro] [vidro] [vidro]
[ferro]         [ferro]
[vidro] [vidro] [vidro]
```

### Interface de Máquinas
```
[ferro]    [C]         [ferro]
[redstone] [fornalha]  [redstone]
[ferro]    [C]         [ferro]
```

## Cloud

### Gateway Cloud
```
[pérola de ender] [fibra]            [pérola de ender]
[circuito]        [chip controlador] [circuito]
[ferro]           [redstone]         [ferro]
```
*SIMPLE:* o chip controlador é trocado por redstone e a linha de baixo é toda de ferro.

### Terminal Cloud
```
        [olho de ender]
[circuito] [Storage Terminal] [circuito]
```

### Cartão de Ligação Cloud
```
[papel] [circuito] [papel]
```

### Terminal sem Fios
```
          [para-raios]
[ferro] [Storage Terminal] [ferro]
        [Cartão de Ligação Cloud]
```

## Arquivo

### Cartucho de Fita LTO *(SIMPLE)*
```
[corante preto] [ferro]    [corante preto]
[fio]           [redstone] [fio]
[corante preto] [ferro]    [corante preto]
```

### Storage Array
```
[ferro] [HDD]        [ferro]
[C]     [baú]        [C]
[ferro] [redstone]   [ferro]
```

### Biblioteca de Fitas
```
[ferro] [painel vidro] [ferro]
[C]     [baú]          [C]
[ferro] [redstone]     [ferro]
```
