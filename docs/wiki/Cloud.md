# Cloud (acesso entre dimensões)

Com a cloud chegas à rede a partir de qualquer sítio, mesmo de outra dimensão, sem puxar fibra. Em troca há **latência** e cada ação custa **FE**.

## Blocos

| Bloco / item | Função |
|---|---|
| **Gateway Cloud** | Um router de borda que se liga à rede por fibra. Gasta 40 FE/t e faz a rede manter os seus chunks carregados. Na [Consola SAN](SAN.md) aparece como host *Gateway Cloud*. |
| **Terminal Cloud** | Um Storage Terminal que fala com o gateway em vez da fibra. Pode ficar em qualquer sítio, no Nether ou no End incluídos. |
| **Cartão de Ligação Cloud** | Emparelha os terminais com um gateway. |
| **Terminal sem Fios** | Um Storage Terminal na mão, ligado a um gateway. Ver [abaixo](#terminal-sem-fios). |

## Montar

1. Põe um **Gateway Cloud** encostado à rede, a um cabo de fibra ou a outro bloco da rede.
2. Na **Consola SAN**, separador *Hosts*, mapeia no *Gateway Cloud* os LUNs que os terminais cloud devem ver. Todos os terminais emparelhados com esse gateway veem esses LUNs.
3. Usa um **Cartão de Ligação Cloud** no gateway: o cartão guarda a dimensão e a posição.
4. Usa o cartão em cada **Terminal Cloud**. Uma mensagem confirma o emparelhamento e a latência.
5. Clica no terminal para o abrir: funciona como um terminal normal, com armazenamento, autocrafting e JEI +.

Clicar no gateway sem cartão diz se está numa rede online. Se clicares num terminal cloud que não chega à rede, a mensagem diz se ele não está emparelhado ou se o gateway está inacessível.

## Latência e custo

| | Mesma dimensão | Outra dimensão |
|---|---|---|
| Espera por ação | 6 ticks (0,3 s) | 20 ticks (1 s) |
| Custo por ação | 200 FE | 200 FE |
| Atualização da grelha | cada 0,8 s | cada 1,5 s |

- **Ações com espera:** tirar, pôr e pedir crafts ficam em fila até à resposta, no máximo 32 ações pendentes.
- **Sem FE:** se a rede não tiver energia para a ida e volta, a ação falha com uma mensagem.
- **Shift + clique:** pôr itens com Shift + clique a partir do inventário espera e custa FE como as outras ações.

## Terminal sem Fios

![Terminal sem Fios aberto na mão](images/screenshots/gui_wireless.png)

Um Storage Terminal que levas contigo.

1. Usa o **Terminal sem Fios** num **Gateway Cloud**: fica ligado a essa rede (o tooltip mostra onde).
2. Usa-o no ar (clique direito) para abrir o terminal, com armazenamento, autocrafting, fila de tarefas e JEI.

| | Até 64 blocos do gateway | Mais longe ou noutra dimensão |
|---|---|---|
| Espera por ação | nenhuma | como o Terminal Cloud (0,3 s; 1 s noutra dimensão) |
| Custo por ação | 20 FE | 200 FE |

- Vê os LUNs mapeados no gateway, como os Terminais Cloud.
- Fora de alcance só funciona pela cloud se `throughCloud` estiver ligado (padrão); senão diz *Fora de alcance*.
- Segue as [permissões](SAN.md#dono-e-membros): só o dono e os membros da rede o abrem, e o menu fecha se deixares de ser membro.
- O menu fecha se largares o terminal ou se o gateway deixar de chegar à rede.

## Chunks

- **O que fica carregado:** com um gateway ligado, o controlador mantém carregados os chunks de **todos os equipamentos da rede** (controlador, racks, arrays, cabos...), para o terminal cloud funcionar sem ninguém por perto (`chunkLoad`). Tirar o gateway ou o controlador liberta-os.
- **Recomendação:** mantém a rede compacta: cada chunk por onde ela passa fica carregado.
- **Terminal noutra dimensão:** carrega-se sozinho enquanto estás ao pé dele.

## Configuração (`[cloud]`)

| Opção | Padrão | Descrição |
|---|---|---|
| `latency` | 6 | Ticks de espera por ação na mesma dimensão |
| `dimensionLatency` | 20 | Ticks de espera por ação entre dimensões |
| `operationCost` | 200 | FE por ação de um terminal cloud |
| `gatewayUsage` | 40 | FE/t de cada gateway |
| `chunkLoad` | `true` | Uma rede com Gateway Cloud mantém carregados os chunks de todos os seus equipamentos |
