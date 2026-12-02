# SAN: volumes e mapeamento

Num datacenter real, um disco não aparece em todos os computadores. O armazenamento é organizado numa **SAN** (*Storage Area Network*): os discos formam **volumes** (LUNs), e cada servidor só vê os volumes que o administrador lhe **atribui**.

No Datacenter acontece o mesmo:

1. **Atribuir:** cada dispositivo de armazenamento pertence a um **LUN** (0 a 7) ou a nenhum.
2. **Mapear:** cada **host** (terminal, módulo de importação/exportação, motor de autocrafting) tem a lista dos LUNs que pode usar.
3. **Isolar:** um host só vê, guarda e tira itens dos seus LUNs.

![Consola SAN](images/screenshots/gui_san.png)

> ⚠️ Com `requireMapping = true` (o padrão), **um dispositivo novo não está em nenhum volume** e **um terminal novo não tem nenhum LUN**. Até os mapeares numa Consola SAN, o terminal fica vazio e mostra *"Nenhum volume SAN mapeado"*. Para jogar sem SAN, põe `requireMapping = false` na [configuração](Configuracao.md#san).

## Dispositivos (armazenamento)

| Dispositivo | Granularidade |
|---|---|
| **Servidor** com SO de Armazenamento ou Hipervisor | cada servidor do rack tem o seu LUN (todos os discos de dados desse servidor) |
| **Storage Array** | o volume RAID inteiro |
| **Biblioteca de Fitas** | todas as fitas |

Os servidores com SO de Computação não aparecem na lista, porque não exportam discos (ver [Servidores e computação](Servidores-e-Computacao.md#sistemas-operativos)). Tirar um servidor do rack apaga a atribuição desse slot: o servidor que entrar a seguir tem de ser atribuído outra vez.

## Hosts

| Host | O que o mapeamento decide |
|---|---|
| **Terminal de Armazenamento** | o que o jogador vê e onde guarda |
| **Módulo de Importação** | para onde vão os itens importados |
| **Módulo de Exportação** | de onde saem os itens exportados |
| **Porta de Acesso** | o que os tubos e funis de outros mods podem pôr e tirar |
| **Emissor de Nível** | que itens conta para o sinal de redstone |
| **Motor de autocrafting** (o controlador) | onde procura ingredientes e guarda os resultados (também os das fornalhas); o Gestor de Stock conta o stock aqui |

Um host com vários LUNs vê-os todos juntos, como um volume só. Dentro desses LUNs, a rede continua a preferir o armazenamento quente (racks e arrays) e só depois usa as fitas.

## Consola SAN

Bloco de rede (liga-se como um terminal) com quatro separadores:

- **Volumes:**
  - Mostra os 8 LUNs com a cor, o nome, a ocupação, o número de dispositivos e o número de hosts.
  - Clica no nome para o mudar (por exemplo *Produção*, *Arquivo*, *Backups*) e carrega em Enter para gravar.
- **Discos:**
  - Lista todos os servidores de armazenamento, arrays e bibliotecas da rede, com a posição e a ocupação.
  - O botão à direita escolhe o LUN: clique esquerdo para o seguinte, clique direito para o anterior.
  - **—** quer dizer sem volume: o dispositivo fica invisível para todos.
- **Hosts:**
  - Lista os terminais, os módulos e o motor de autocrafting.
  - Os 8 quadrados coloridos à direita ligam e desligam cada LUN para esse host.
- **Acesso:** o dono e os membros da rede (ver [Dono e membros](#dono-e-membros)).

![Hosts](images/screenshots/gui_san_hosts.png)

![Volumes](images/screenshots/gui_san_volumes.png)

## Exemplos de organização

| LUN | Nome | Dispositivos | Hosts |
|---|---|---|---|
| 0 | Produção | arrays RAID 10 de NVMe | terminais da base, autocrafting, importação das máquinas |
| 1 | Arquivo | servidores 4U com HDD | terminal do armazém, exportação para as fornalhas |
| 2 | Cofre de fitas | biblioteca de fitas | só o terminal do administrador |
| 7 | Quarentena | um array à parte | nenhum (o que lá está fica intocável) |

- **Isolar o autocrafting:** se o motor de autocrafting não tiver o LUN do "cofre", nunca gasta os teus diamantes guardados lá.
- **Separar jogadores:** entre os membros de uma rede, cada um pode ter o seu terminal com o seu LUN.

## Dono e membros

![Separador Acesso: dono e três membros](images/screenshots/gui_san_access.png)

Num servidor multijogador, cada rede tem um **dono**: o jogador que colocou o controlador. O dono junta **membros** no separador **Acesso** da Consola SAN: escreve o nome do jogador e carrega em **Juntar** (ou Enter). O **✖** ao lado de um membro retira-o. Até 32 membros por rede.

Quem não é dono nem membro **não pode**:
- abrir nenhum bloco da rede (terminais, racks, arrays, bibliotecas, módulos, consolas, porta de acesso, controlador);
- partir blocos da rede;
- ligar blocos à rede (cabos, terminais, módulos, outro controlador), por isso não consegue tirar itens com um módulo ou uma porta de acesso seus.

Ao tentar, vê *Esta rede é de X: pede para te juntar como membro*.

- Os membros usam a rede como o dono, mas só o dono junta e retira membros.
- Os **operadores** (nível de permissão 2) passam sempre.
- Clicar no controlador mostra o dono e o número de membros.
- **Redes sem dono** (feitas antes da 0.6.1 ou colocadas por comando) estão abertas a todos até alguém carregar em **Reclamar** no separador Acesso.
- Máquinas de outros mods que agem como jogadores (*fake players*) não são membros: não usam nem partem a rede.
- Não protege contra explosões nem contra blocos empurrados por pistões: para isso usa um mod de proteção de terreno.
- Desliga tudo com `networkSecurity = false` na [configuração](Configuracao.md).

Comandos de admin (nível 2):

```
/datacenter owner <x y z do controlador> <jogador>|none
/datacenter members <x y z do controlador> [add <jogador> | remove <nome>]
```

## Gateway Cloud

Um [Gateway Cloud](Cloud.md) aparece em *Hosts* como **Gateway Cloud**. Os LUNs mapeados nele são os que **todos os Terminais Cloud** emparelhados com esse gateway veem.
