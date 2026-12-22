---
navigation:
  title: "Power"
  icon: combustion_generator
  parent: index.md
  position: 20
item_ids:
  - datacenter:combustion_generator
  - datacenter:power_cable
  - datacenter:battery_bank
---

# Power

Every rack, server, machine and cooler uses **FE**. When the network runs out, everything stops at once and every
contract logs an outage.

**The generator that comes with the mod**

A **Combustion Generator** gives 60 FE/t and burns 1 coal every 80 s. It is enough for the garage, not for a datacenter.

<RecipeFor id="combustion_generator" />

**Do the sums before you grow**

| What | FE/t |
|---|---|
| Controller | 10 |
| Rack | 5 |
| CPU: Basic / Pro / Extreme | 4 / 8 / 16 each |
| Water-Cooled Chiller | 80 |
| Immersion tank | 10 |
| Arc Furnace | 120 |

Three Enterprise contracts and the Mainframe want about 640 cores: over 400 FE/t of servers alone.

**Bring your own power**

**Power Cable** takes FE from other mods too: a Powah reactor or Magmator, Mekanism, Create: New Age, solar panels. Put
their generator against the cable. Fuel you do not have to mine beats a bigger coal pile.

**Priorities**

The datacenter's own load (controller, racks, cooling) is served before the factory's machines, so a hungry arc furnace
no longer takes your customers down.

**Battery Bank**

It holds 2,000,000 FE and feeds the network when generators fall short. It only charges with what is left over, so build
one more generator than you need. Connect it to the **controller** with power cable.

<RecipeFor id="battery_bank" />
