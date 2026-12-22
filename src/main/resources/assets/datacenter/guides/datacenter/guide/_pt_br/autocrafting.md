---
navigation:
  title: "Automação"
  icon: pattern_provider
  parent: index.md
  position: 70
item_ids:
  - datacenter:import_bus
  - datacenter:export_bus
  - datacenter:stock_keeper
  - datacenter:level_emitter
  - datacenter:pattern_provider
  - datacenter:processing_pattern
  - datacenter:machine_interface
---

# Automação

A rede sabe mover itens e fabricar sozinha.

- **Bus de Importação** e **de Exportação**: encostados a um baú ou a uma máquina, metem itens na rede ou tiram-nos.
  Filtra o que movem.
- **Stock Keeper**: mantém uma quantidade de um item na rede e manda fazer mais quando está a acabar.
- **Level Emitter**: dá redstone quando um item passa acima ou abaixo de um nível.
- **Fornecedor de Padrões** com **Padrões de Processamento**: encosta-o a qualquer máquina (deste mod ou de outro) e a rede
  usa-a no autocrafting. Os padrões levam itens e fluidos, a entrar e a sair.

O autocrafting usa os **núcleos de computação** da rede: mais núcleos, mais coisas ao mesmo tempo.

<Row>
  <RecipeFor id="pattern_provider" />
  <RecipeFor id="processing_pattern" />
</Row>
