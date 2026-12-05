# Arquitetura

Código em `src/main/java/com/gitgaming/datacenter/`.

```
Datacenter.java            entrada do mod: registos, config, capabilities
Config.java                ModConfigSpec (difficulty, energy, heat)
registry/                  DeferredRegisters: blocos, itens, BEs, menus, componentes, tab
storage/                   modelo de dados (sem dependências de blocos)
  DriveTier                capacidade, tipos, fatores de calor/energia, cor
  StoredStack              template (count 1) + long count, com codecs
  DriveContents            lista imutável de StoredStack → data component do disco
  ItemKey                  chave de hash por item + componentes
  NetworkStats             resumo enviado ao terminal
  NetworkEnergyStorage     EnergyStorage com consumo interno
  NetworkNode              interface marcador para blocos da rede
item/DriveItem             operações insert/extract/count/corrupt sobre o componente
machine/                   produção: MachineType, ProcessingRecipe (datacenter:processing), MachineBlockEntity,
                           Multiblock/Multiblocks (estruturas), ModeCondition (receitas SIMPLE/REALISTIC)
san/                       Consola SAN: SanState (volumes, dispositivos, hosts), SanMenu; payloads SanState/SanAction
power/                     gerador, banco de baterias, cabo de energia, PowerGrid (distribuição de FE)
block/                     blocos (rack, cabo, controlador, terminal, ventoinha, fonte criativa)
block/entity/              lógica: rack (calor, LEDs), controlador (rede), terminal
menu/                      TerminalMenu (grelha virtual), RackMenu (slots + ContainerData)
network/                   payloads: TerminalContentsPayload (S→C), TerminalActionPayload (C→S)
client/                    ecrãs, RackRenderer (LEDs), ShowcaseCapture (screenshots dev)
```

## Como os itens são guardados

Os itens vivem no **data component** `datacenter:drive_contents` do próprio disco (`DriveContents`). Isto significa:
- discos são portáteis e mantêm tudo ao sair do rack;
- o mundo guarda-os como qualquer item (persistência grátis);
- cada alteração cria um `DriveContents` novo (imutável) → a sincronização de slots deteta a mudança.

**Fluidos** guardam-se como um item escondido, `datacenter:fluid_drop`, com o fluido no componente `datacenter:fluid` e uma unidade por mB. `FluidUnits` pesa-os ao balde: 1000 mB (ou menos) de um fluido num sítio ocupam 1 unidade de capacidade, e o mesmo vale para o orçamento de CPU e a largura de banda dos arrays e das fitas. `NetworkFluidHandler` mostra os fluidos de uns LUNs como `IFluidHandler` (Porta de Acesso, módulos, baldes no terminal); a gota nunca sai da rede como item.

## Rede

```
Fonte FE ──► Controller ──(BFS por NetworkNode quando a rede muda)──► racks[], terminals[]
                 │ cada tick: consome FE, chama rack.link() / terminal.link()
                 ▼
          insert/extract/snapshot  ──► racks legíveis/graváveis ──► DriveItem.*
```

- **Cache por tick**: o controlador resolve as posições de racks, arrays e bibliotecas em block entities uma vez por tick (`refreshEntities`), e de novo se algum for partido a meio do tick.
- **Descoberta**: `ControllerBlockEntity.scan()` faz flood-fill por blocos que implementam `NetworkNode` (máx. 4096 nós). Encontrar outro controlador → `conflict`. Só corre quando `NetworkChanges` regista uma mudança (um bloco de rede posto ou partido, ou uma máquina ao lado de uma Interface de Máquinas), no máximo a cada 5 ticks, e de qualquer forma a cada 100 ticks (chunks que carregam).
- **Ligação**: racks e terminais guardam a posição do controlador e o tick da última ligação; sem ligação há mais de 5 ticks = offline.
- **Armazenamento aninhado**: `Nesting.holdsStorage` recusa na inserção qualquer item que já traga dados (disco, servidor com discos cheios, array/biblioteca com dados, shulker ou bolsa com esses itens).
- **Inserção**: 2 passagens — primeiro discos que já têm o item, depois qualquer disco com espaço. Racks limitados (≥ throttle) são ignorados.

## SAN

`StorageProvider` recebe uma **máscara de LUNs** em todas as operações (`insert/extract/count/collect`). Cada dispositivo guarda o seu LUN (rack: um por slot de servidor; array e biblioteca: um por bloco). O controlador aplica a máscara do host que pede (`TerminalBlockEntity.lunMask`, `IoBusBlockEntity.lunMask`, `craftMask` do próprio controlador para o autocrafting); com `requireMapping = false` usa `StorageProvider.ALL`, que vê tudo, mesmo o que não tem LUN.

## Calor

`ServerRackBlockEntity.tickServer`:
1. conta ventoinhas vizinhas (a cada 20 ticks);
2. `temp += geração − arrefecimento`, limitado a [20, crítico+25];
3. `critical` liga em ≥ crítico e desliga em < throttle (histerese);
4. hardcore + crítico → `corruptDrives` a cada 20 ticks.

## Sincronização com o cliente

| O quê | Como |
|---|---|
| LEDs do rack | `computeVisual()` empacota estado + atividade + tier por baia num `int`; enviado via `getUpdateTag` só quando muda (verificado a cada 4 ticks) |
| GUI do rack | `ContainerData` (temperatura ×10, estado, ventoinhas) |
| Terminal | `TerminalMenu.broadcastChanges` compara o conteúdo com o que o cliente já tem a cada 10 ticks (e logo após cada ação) e envia em `TerminalContentsPayload` só as entradas que mudaram (contagem 0 = item removido); o primeiro pacote é completo |
| Cliques no terminal | `TerminalActionPayload(containerId, ação, template)`, validado no servidor |

## Renderização

- **Servidores**: `ServerRackBlockEntity` guarda 8 chassis (`ServerBayHandler`) e 8 handlers de peças (`ServerParts`: CPU 0-1, RAM 2-5, discos 6-7). Ao sair do rack, as peças são empacotadas no componente `datacenter:server_parts` do item; o `RackMenu.ServerSlot` expõe sempre a versão empacotada para que todos os caminhos de clique do vanilla levem as peças.
- **Computação** (`ControllerBlockEntity`): a cada tick soma núcleos/RAM dos servidores arrancados → orçamento de itens (`itemsPerCore`), cache LRU de `ItemKey` (custo/4, sem calor), sessões de terminal por RAM e tarefas de crafting. O autocrafting vive em `crafting/CraftingEngine` (fila, crafts em armazenamento, fornalhas e máquinas), que o controlador cria e chama a cada tick; usa `RecipeIndex`, `CraftingPlanner` e `CraftJob`. Os Padrões de Processamento (`crafting/Pattern`, componente `datacenter:pattern`) entram no planeador como opções com fluidos; os passos deles têm ids `datacenter:pattern/<hash>` e correm em `CraftingEngine.patternTick` pelos `PatternProviderBlockEntity` da rede. Os contratos (`billing/`) guardam o estado no próprio item (componente `datacenter:contract`); o controlador diz se o serviço está em pé (`serviceUp`) e quantos núcleos estão reservados (`contractCores`). O DataCoin (`crypto/`) é um saldo no controlador (`cryptoBalance`, em milésimas) e uma parte das GPUs a minerar (`miningShare`, em quartos, que o controlador passa aos racks para o calor); o preço e o total minerado do mundo vivem em `CryptoMarket` (SavedData `datacenter_crypto`); a carteira é o componente `datacenter:wallet`.
- **E/S**: `IoBusBlockEntity` (importação/exportação via capability `ItemHandler.BLOCK`, filtro em `SimpleContainer`). `MachineInterfaceBlock` não tem BE: o scan do controlador regista as `FurnaceBlockEntity` vizinhas e `CraftingEngine.smeltTick` envia material/combustível e recolhe resultados a cada 10 ticks (`CraftJob.dispatched`).
- **Armazenamento** (`StorageProvider`): racks e Storage Arrays são armazenamento quente, a `TapeLibraryBlockEntity` é armazenamento frio; o controlador insere primeiro no quente (duas passagens: quem já tem o item, depois o resto) e só depois nas fitas.
- **Storage Array**: `StorageArrayBlockEntity` guarda o volume (`Map<ItemKey, Long>`) no próprio bloco; os discos são membros marcados com o componente `datacenter:array_member` (id do array, papel, nível). `refresh()` encontra os papéis nas baías, atribui hot spares e (só com o volume vazio) recria o array. `RaidLevel` define capacidade, tolerância (`readable(n, missingMask)`), velocidade e calor por nível. Partir o bloco grava tudo em `BLOCK_ENTITY_DATA` do item. `StorageArrayRenderer` desenha os discos e LEDs à frente da face.
- **NOC**: `NocDisplayBlockEntity` amostra `NetworkStats` a cada segundo (histórico de 40) e `NocDisplayRenderer` desenha o painel (quads primeiro, texto depois, para não fechar o buffer).
- O rack tem 2 metades (`HALF`, como as portas); só a de baixo tem block entity. `RackRenderer` desenha a partir dela os servidores (`rack_servers.png`, um bezel 24x6 por tier, luz do mundo) e os LEDs por baia (full-bright) nos 2 blocos, atrás do vidro, rodando conforme `FACING`. A grelha (texturas 32 px/bloco) está descrita em `tools/generate_assets.py` e tem de bater certo com o renderer.
- O vidro está no modelo (`render_type: translucent`), renderizado depois do BER → efeito de vidro por cima dos LEDs.
- Cabos e ecrãs usam `neoforge_data: {block_light: 15, sky_light: 15}` nos modelos para brilhar.
