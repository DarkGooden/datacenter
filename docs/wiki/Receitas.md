# Receitas

Todas as receitas usam a mesa de crafting. `C` = **Circuit Board**.

### Circuit Board (×2)
```
[pepita de ouro] [redstone]   [pepita de ouro]
[quartzo]        [lingote ferro] [quartzo]
```

### HDD Drive
```
[ferro] [ferro]    [ferro]
[ferro] [C]        [ferro]
[ferro] [redstone] [ferro]
```

### SSD Drive
```
[ouro] [C]                [ouro]
[C]    [bloco redstone]   [C]
[ouro] [C]                [ouro]
```

### NVMe Drive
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

### Interface de Máquinas
```
[ferro]    [C]         [ferro]
[redstone] [fornalha]  [redstone]
[ferro]    [C]         [ferro]
```

## Arquivo

### Cartucho de Fita LTO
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
