# Fabrico de chips

No modo **REALISTIC** (o padrão), todos os chips do mod saem de uma fábrica de semicondutores construída por ti. Os passos são os de uma fab real, simplificados.

```
quartzo ─ Triturador ─▶ pó de quartzo ┐
carvão ─ Triturador ─▶ pó de carvão  ├─ Forno de Arco ─▶ silício metalúrgico
                                      ┘
silício metalúrgico + ácido sulfúrico ─ Reator Químico ─▶ polissilício
8 polissilício + redstone ─ Puxador de Cristais ─▶ lingote monocristalino
lingote ─ Serra de Wafers ─▶ 8 wafers
wafer + fotorresiste + [fotomáscara] ─ Sala Limpa ─▶ wafer exposto
wafer exposto + ácido sulfúrico ─ Reator Químico ─▶ wafer gravado
wafer gravado ─ Serra de Wafers ─▶ dies
die + placa + fio de ouro + solda + chapa de cobre ─ Montadora ─▶ encapsulamento
encapsulamento ─ Testador de Chips ─▶ CPU básico / Pro / Extreme, controlador ou sucata
```

## Químicos

| Produto | Reator Químico |
|---|---|
| **Ácido sulfúrico** | pó de enxofre + frasco de vidro (o enxofre vem do carvão ou da pólvora, no triturador) |
| **Polissilício** ×2 | 2 silício metalúrgico + ácido sulfúrico (purificação, devolve o frasco) |
| **Fotorresiste** ×2 | bola de slime + pó de carvão + frasco de vidro |
| **Placa de circuito** ×2 | placa revestida a cobre + ácido sulfúrico (gravação da PCB) |

A **placa revestida a cobre** faz-se na Montadora (fibra de vidro FR-4 + chapa de cobre). A fibra de vidro vem do Forno de Ligas.

## Fotomáscaras

Cada família de chip tem a sua máscara. Faz-se na Montadora a partir de uma **fotomáscara virgem** (vidro + chapa de prata):

| Máscara | Padrão | Fio |
|---|---|---|
| **CPU** | 4 redstone | 2 fio de ouro |
| **GPU** | 4 pó de glowstone | 2 fio de ouro |
| **DRAM** | 4 lápis-lazúli | 2 fio de cobre |
| **NAND Flash** | 4 fragmentos de ametista | 2 fio de cobre |

A máscara vai para a ranhura **Máscara** da sala limpa. Não se gasta de uma vez: perde 1 de durabilidade por exposição e aguenta **64 wafers**.

## Dies por wafer

| Wafer gravado | Dies (Serra de Wafers) |
|---|---|
| CPU | 4 |
| GPU | 2 (os chips grandes rendem menos por wafer) |
| DRAM | 8 |
| NAND | 8 |

## Binning

Um wafer nunca sai perfeito. O **Testador de Chips** mede cada encapsulamento e põe-no num *bin*. A probabilidade de cada resultado depende da **qualidade** que a sala limpa gravou no wafer (DUV 40 %, EUV 85 %):

| CPU | DUV (40 %) | EUV (85 %) |
|---|---|---|
| Sucata de silício | 21 % | 10 % |
| 2× Controlador Embebido | 14 % | 9 % |
| CPU 8 núcleos | 33 % | 25 % |
| CPU 16 núcleos | 23 % | 38 % |
| CPU 64 núcleos | 9 % | 19 % |

| GPU | DUV | EUV |
|---|---|---|
| Sucata | 20 % | 9 % |
| Núcleo de GPU | 47 % | 38 % |
| Núcleo de GPU (bin Pro) | 33 % | 53 % |

| DRAM | DUV | EUV |
|---|---|---|
| Sucata | 14 % | 8 % |
| Chip DRAM | 56 % | 46 % |
| Chip DRAM (grau ECC) | 30 % | 47 % |

Os CPUs que não chegam a CPU tornam-se **controladores embebidos**, que os discos e as fitas usam. A sucata de silício volta ao triturador: 4 sucatas dão 1 silício metalúrgico.

## Componentes finais (Montadora)

| Componente | Ingredientes |
|---|---|
| RAM 16 GB | 8 chips DRAM + placa + fio de ouro |
| RAM 16 GB ECC | 9 chips DRAM ECC + placa + fio de ouro (o 9.º chip guarda a paridade) |
| RAM 64 GB | 32 chips DRAM + placa + 2 fio de ouro + solda |
| RAM 64 GB ECC | 36 chips DRAM ECC + placa + 2 fio de ouro + solda |
| GPU / GPU Pro | núcleo de GPU + placa + 8 chips DRAM (VRAM) + 1/2 ventoinhas + dissipador |
| HDD | 3 pratos + motor + controlador + 2 chapas de alumínio |
| SSD | 4 chips NAND + controlador + placa + chapa de alumínio |
| NVMe | 16 chips NAND + controlador + placa + dissipador + 2 fio de ouro |
| Placa-Mãe Single-Socket | 2 placas + 4 fio de cobre + solda + controlador (o BMC) |
| Placa-Mãe Dual-Socket | 3 placas + 8 fio de cobre + 2 solda + controlador + 2 fio de ouro |
| Media de instalação (pen USB) | chip NAND + controlador + chapa de alumínio + redstone (Computação) / baú (Armazenamento) / pérola de ender (Hipervisor) |
| Cartucho LTO | 2 pó de ferro (fita magnética) + 4 fio + corante preto + controlador |

As peças auxiliares (dissipador, ventoinha, fonte, prato e motor de HDD) também se fazem na Montadora ou no Reator Químico. Vê os ingredientes exatos no próprio jogo ou em `src/main/resources/data/datacenter/recipe/`.
