# Storage Array (RAID)

<img src="images/items/storage_array.png" width="96" align="right">

O **Storage Array** é uma prateleira de discos como as das salas de servidores reais: **12 baías** de discos que juntas formam **um único volume RAID**. A rede vê o array como um disco grande. Escolhes o nível de RAID, e cada nível tem as mesmas vantagens e desvantagens que na vida real.

![Storage arrays](images/screenshots/shot_array.png)

## Montar um array

1. Liga o Storage Array à rede: encosta-o a um cabo ou a outro bloco da rede. Dois arrays encostados também ficam ligados.
2. Põe **discos vazios** (HDD, SSD ou NVMe) nas baías. Discos com itens não entram, porque os dados do volume ficam guardados no array e não nos discos.
3. Clica no botão do nível (por exemplo **RAID 5**) para escolher o nível.

Enquanto o volume está **vazio**, o array é recriado sempre que mudas os discos ou o nível, e todos os discos das baías passam a ser **membros**. Depois de o volume ter dados, o nível fica fixo. Para mudar o nível, tens de esvaziar o array primeiro.

Se misturares discos de tipos diferentes, cada membro conta com a capacidade do **disco mais pequeno**, tal como nos arrays reais.

## Níveis

`n` é o número de discos membros. A velocidade conta em "discos": cada disco move `arrayItemsPerDrive` itens por tick (16 por omissão).

| Nível | Mínimo de discos | Espaço útil | Aguenta | Leitura | Escrita | Calor por escrita |
|---|---|---|---|---|---|---|
| **RAID 0** (stripe) | 2 | n discos | **0 falhas**: um disco perdido apaga tudo | n | n | ×1 |
| **RAID 1** (espelho) | 2 | 1 disco | n−1 falhas | n | 1 | ×2 |
| **RAID 5** (paridade) | 3 | n−1 discos | 1 falha | n−1 | n/4 | ×2 |
| **RAID 6** (paridade dupla) | 4 | n−2 discos | 2 falhas | n−2 | n/6 | ×3 |
| **RAID 10** (espelhos em stripe) | 4 (número par) | n/2 discos | 1 por par (até n/2) | n | n/2 | ×2 |

- **RAID 0:** é para velocidade e espaço. Não tem proteção nenhuma.
- **RAID 5 e 6:** as escritas são lentas, por causa da penalização *read-modify-write* da paridade. Com o array degradado, cada leitura tem de recalcular os dados a partir da paridade, por isso aquece o dobro.
- **RAID 10:** é rápido e seguro, mas gasta metade do espaço. Os discos formam pares (1-2, 3-4, …). Só perdes os dados se os dois discos do mesmo par desaparecerem.
- **RAID 10 com número ímpar de discos:** o último disco fica de reserva, como **hot spare**.

## Estados

| Estado | O que quer dizer |
|---|---|
| **Ótimo** | Todos os membros estão presentes. LED de estado azul. |
| **Degradado** | Faltam discos, mas ainda dentro do que o nível aguenta. Os dados continuam acessíveis, mas o array fica a **metade da velocidade**. LED âmbar. |
| **A reconstruir** | Um disco novo está a receber os dados (30 s por omissão, mais 20 FE/t). Conta como em falta até acabar. |
| **Falhou** | Faltam mais discos do que o nível aguenta. O volume fica **offline**, mas os dados **não se perdem** enquanto puderes devolver os discos originais. |
| **Sem array** | Ainda não há discos suficientes para o nível escolhido. |

Cada disco membro leva gravado o array e o número do disco: passa o cursor por cima para ver "Membro de array RAID 5 · disco 3". Por isso podes **tirar um disco e voltar a pô-lo em qualquer baía**, e ele é reconhecido logo.

## Discos avariados, hot spares e reconstrução

- **Quando falta um membro,** qualquer **disco vazio** que esteja numa baía livre fica com o lugar dele e começa a ser **reconstruído** sozinho. Esse disco tem de ter **pelo menos a capacidade dos membros**.
- **Hot spares:** discos vazios que pões depois de o array ter dados ficam de reserva (LED branco). Quando um membro falha, um deles entra automaticamente.
- **Reconstrução:** só acontece enquanto o array é legível. Um RAID 5 a que faltam dois discos não reconstrói. Tens de devolver um dos discos originais primeiro.
- **Disco que não serve aqui** (LED vermelho): pertence a outro array ou é pequeno demais. Para o limpar, põe-no num array vazio, ou usa-o num servidor: quando se escreve num disco fora de um array, a marca de membro desaparece.

## Calor e hardcore

- **Calor:** o array aquece como um rack. Conta o calor de cada disco, mais o calor extra das escritas, que depende do nível. Arrefece com unidades de refrigeração encostadas (ver [Calor e refrigeração](Calor-e-Refrigeracao.md)).
- **Modo CASUAL:** à temperatura crítica, o array desliga-se.
- **Modo HARDCORE:** à temperatura crítica, os discos membros **morrem** (desaparecem da baía), com a mesma probabilidade por segundo que a corrupção dos racks.
  - Enquanto o nível aguentar as falhas, o array só fica degradado.
  - **A falha a mais destrói o volume inteiro.** Um RAID 0 perde tudo logo ao primeiro disco que morre.

## Partir o bloco

Partir o Storage Array **não perde nada**. O bloco vem para o inventário com os discos e os dados lá dentro, como uma shulker box.

## Racks ou arrays?

| | Rack de servidores | Storage Array |
|---|---|---|
| Discos | 2 por servidor, cada um é um volume | 12 num só volume |
| Proteção | RAID 1 por servidor, RAM ECC | RAID 0/1/5/6/10, hot spares |
| Computação | CPUs, RAM, GPU | Nenhuma: só guarda itens |
| Ordem na rede | Armazenamento quente | Armazenamento quente (depois dos racks) |

A rede guarda primeiro nos racks e nos arrays. Só usa a [biblioteca de fitas](Blocos-e-Itens.md#tape-library-biblioteca-de-fitas) quando ambos estão cheios.

## Ecrã

![Ecrã do Storage Array](images/screenshots/gui_array.png)

- **Barra por baixo de cada baía:**
  - verde: membro online
  - âmbar a piscar: a reconstruir
  - azul: hot spare
  - vermelha: o disco não serve aqui
- **À direita:** o botão do nível, quantos discos (e quantos de dados), quantas falhas o array aguenta e a temperatura.
- **Em baixo:** o estado, a ocupação, os itens e os tipos.

Array degradado (falta um disco, sem hot spare):

![Array degradado](images/screenshots/gui_array_degraded.png)
