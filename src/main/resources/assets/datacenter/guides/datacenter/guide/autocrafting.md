---
navigation:
  title: "Automation"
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

# Automation

The network can move items and craft on its own.

- **Import Bus** and **Export Bus**: against a chest or a machine, pull items in or push them out. Filter what they move.
- **Stock Keeper**: keeps a set amount of an item in the network, crafting more when it runs low.
- **Level Emitter**: redstone when an item is above or below a level.
- **Pattern Provider** with **Processing Patterns**: put it against any machine (this mod's or another's) and the network
  can run that machine as part of autocrafting. Patterns take items and fluids, in and out.

Autocrafting uses the network's **compute cores**: more cores, more crafts at once.

<Row>
  <RecipeFor id="pattern_provider" />
  <RecipeFor id="processing_pattern" />
</Row>
