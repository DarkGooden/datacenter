# Produção (cadeias à GregTech)

A partir da versão 0.5 o Datacenter tem as suas próprias **cadeias de produção**. Os CPUs, as GPUs, a RAM e os discos deixam de nascer numa mesa de crafting: fazem-se como na vida real, a partir de minérios, ligas, silício e litografia.

![Sala de máquinas](images/screenshots/shot_production.png)

![Produção](images/gallery_production.png)

## Modo de receitas: simples ou realista

Na configuração (`recipeMode`, ver [Configuração](Configuracao.md)):

| Modo | O que muda |
|---|---|
| **REALISTIC** (padrão) | Placas de circuito, CPUs, GPUs, RAM, HDD/SSD/NVMe e fitas LTO **só** saem das máquinas. As receitas de mesa de crafting destes componentes desaparecem. |
| **SIMPLE** | Voltam as receitas antigas de mesa de crafting. As máquinas continuam a funcionar e podem ser usadas à mesma. |

Os blocos (racks, controlador, terminal, cabos, etc.) usam a mesa de crafting nos dois modos. No modo realista precisam de placas de circuito, que vêm do reator químico. Mudar de modo exige `/reload` ou reiniciar o mundo.

## Materiais

Todos os materiais usam as tags comuns `c:` (`c:ingots/tin`, `c:plates/steel`, `c:dusts/coal`…). O estanho, a prata ou o aço de outros mods servem nas receitas e vice-versa.

### Minérios (geram-se no mundo)

| Minério | Altura | Picareta | Uso |
|---|---|---|---|
| **Estanho** | −24 a 96 (mais comum a ~36) | pedra | bronze, solda, carcaças |
| **Prata** | −64 a 32 | ferro | electrum, solda, fotomáscaras, lentes |
| **Bauxite** | 32 a 128 | pedra | alumínio (só no forno de arco) |

Todos têm variante de ardósia, dão material em bruto (com Fortune) e um bloco de armazenamento.

### Formas

| Forma | Como se faz | Materiais |
|---|---|---|
| **Pó** | Triturador (minério → 2 pós) | estanho, prata, alumínio, cobre, ferro, ouro, bronze, electrum, bauxite, carvão, quartzo, enxofre, obsidiana |
| **Lingote** | Fornalha a partir do pó/bruto; ligas no forno de ligas | estanho, prata, alumínio, bronze, aço, electrum, solda |
| **Chapa** | Prensa (1 lingote → 1 chapa) | estanho, prata, alumínio, cobre, ferro, ouro, bronze, aço, electrum |
| **Fio** | Trefiladora (1 lingote → 2 fios) | cobre, ouro, prata, alumínio |

### Ligas (Forno de Ligas Elétrico)

| Liga | Receita |
|---|---|
| **Bronze** ×4 | 3 cobre + 1 estanho |
| **Electrum** ×2 | 1 ouro + 1 prata |
| **Solda SAC** ×5 | 3 estanho + 1 prata + 1 cobre (solda sem chumbo, como a real) |
| **Aço** ×1 | 1 ferro + 2 pó de carvão (o forno de arco faz 4 de uma vez) |
| **Fibra de vidro** ×2 | 2 areia + 1 pó de quartzo |

O **alumínio** não se funde numa fornalha. A bauxite só vira alumínio no [forno de arco elétrico](Multiblocos.md).

## Máquinas

Todas gastam **FE** (ver [Energia](Energia.md)). Têm um ecrã com o medidor de energia, o progresso e o estado (*parada*, *a trabalhar*, *sem energia*, *saída cheia*). Aceitam itens por funis e tubos nas entradas, e só deixam tirar as saídas.

Uma máquina só começa quando o que tem nas entradas corresponde a uma receita sem sobrar nada estranho. Se tiver vidro, prata e ametista, espera pela chapa de aço da lente DUV em vez de fazer uma fotomáscara em branco com o vidro e a prata. Entre várias receitas que servem, faz a mais completa.

| Máquina | Entradas → saídas | Faz |
|---|---|---|
| **Triturador** | 1 → 3 | minérios para 2× pó (com subprodutos: o estanho dá prata, o cobre dá ouro…), lingotes para pó, carvão, quartzo, pólvora (enxofre), obsidiana |
| **Forno de Ligas Elétrico** | 3 → 1 | ligas, aço, fibra de vidro |
| **Prensa** | 1 → 1 | chapas |
| **Trefiladora** | 1 → 1 | fios |
| **Montadora** | 6 → 1 | placas revestidas, fotomáscaras, encapsulamentos de chips, RAM, discos, GPUs, dissipadores, ventoinhas, fontes, lentes |
| **Reator Químico** | 3 → 2 | ácido sulfúrico, polissilício, fotorresiste, placas de circuito (gravação de PCB), gravação de wafers, pratos de HDD |
| **Serra de Wafers** | 1 → 2 | lingote de silício → 8 wafers; wafer gravado → dies |
| **Testador de Chips** | 1 → 1 | classifica (*binning*) CPUs, GPUs e DRAM por qualidade |
| **Forno de Arco Elétrico** | multibloco | silício metalúrgico, alumínio, aço |
| **Puxador de Cristais** | multibloco | lingote de silício monocristalino |
| **Sala Limpa de Litografia** | multibloco | expõe wafers através de fotomáscaras |

Os três multiblocos estão em [Multiblocos](Multiblocos.md); a cadeia do silício ao CPU está em [Fabrico de chips](Fabrico-de-Chips.md).

## Por onde começar

1. Minera **estanho** e cobre. Faz **Carcaças de Máquina** (ferro + estanho) e um **Gerador a Combustão**.
2. Liga o gerador às máquinas com **Cabos de Energia de Cobre**. Começa pelo **Triturador** (dobra os minérios) e pelo **Forno de Ligas** (bronze e aço).
3. Faz a **Prensa** e a **Trefiladora**. Depois, com bronze, faz a **Montadora** e o **Reator Químico**.
4. Com aço e elétrodos de grafite, constrói o **Forno de Arco** para teres alumínio e silício.
5. Monta o **Puxador de Cristais** e a **Sala Limpa**, e começa a fazer chips.

Receitas de mesa de crafting das máquinas: ver [Receitas](Receitas.md#máquinas-e-energia).
