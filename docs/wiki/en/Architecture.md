# Architecture

Code is in `src/main/java/com/gitgaming/datacenter/`.

```
Datacenter.java            mod entry point: registries, config, capabilities
Config.java                ModConfigSpec (difficulty, energy, heat)
registry/                  DeferredRegisters: blocks, items, BEs, menus, components, tab
storage/                   data model (no block dependencies)
  DriveTier                capacity, types, heat/energy factors, color
  StoredStack              template (count 1) + long count, with codecs
  DriveContents            immutable list of StoredStack → drive data component
  ItemKey                  hash key per item + components
  NetworkStats             summary sent to the terminal
  NetworkEnergyStorage     EnergyStorage with internal consumption
  NetworkNode              marker interface for network blocks
item/DriveItem             insert/extract/count/corrupt operations on the component
machine/                   production: MachineType, ProcessingRecipe (datacenter:processing), MachineBlockEntity,
                           Multiblock/Multiblocks (structures), ModeCondition (SIMPLE/REALISTIC recipes)
san/                       SAN Console: SanState (volumes, devices, hosts), SanMenu; SanState/SanAction payloads
power/                     generator, battery bank, power cable, PowerGrid (FE distribution)
block/                     blocks (rack, cable, controller, terminal, fan, creative source)
block/entity/              logic: rack (heat, LEDs), controller (network), terminal
menu/                      TerminalMenu (virtual grid), RackMenu (slots + ContainerData)
network/                   payloads: TerminalContentsPayload (S→C), TerminalActionPayload (C→S)
client/                    screens, RackRenderer (LEDs), ShowcaseCapture (dev screenshots)
```

## How items are stored

Items live in the drive's own **data component** `datacenter:drive_contents` (`DriveContents`). This means:
- drives are portable and keep everything when removed from the rack;
- the world saves them like any other item (free persistence);
- each change creates a new (immutable) `DriveContents` → slot sync detects the change.

**Fluids** are stored as a hidden item, `datacenter:fluid_drop`, with the fluid in the `datacenter:fluid` component and one unit per mB. `FluidUnits` weighs them by the bucket: 1000 mB (or less) of one fluid in one place takes 1 unit of capacity, and the same applies to the CPU budget and the bandwidth of arrays and tapes. `NetworkFluidHandler` exposes the fluids of some LUNs as `IFluidHandler` (Access Port, modules, buckets in the terminal); the drop never leaves the network as an item.

## Network

```
FE source ──► Controller ──(BFS over NetworkNode when the network changes)──► racks[], terminals[]
                 │ each tick: consumes FE, calls rack.link() / terminal.link()
                 ▼
          insert/extract/snapshot  ──► readable/writable racks ──► DriveItem.*
```

- **Per-tick cache**: the controller resolves the positions of racks, arrays and libraries into block entities once per tick (`refreshEntities`), and again if one is broken mid-tick.
- **Discovery**: `ControllerBlockEntity.scan()` flood-fills through blocks that implement `NetworkNode` (max. 4096 nodes). Finding another controller → `conflict`. It only runs when `NetworkChanges` records a change (a network block placed or broken, or a machine next to a Machine Interface), at most every 5 ticks, and in any case every 100 ticks (chunks that load).
- **Link**: racks and terminals store the controller position and the tick of the last link; no link for more than 5 ticks = offline.
- **Nested storage**: `Nesting.holdsStorage` rejects on insert any item that already carries data (drive, server with full drives, array/library with data, shulker or bundle with such items).
- **Insertion**: 2 passes — first drives that already have the item, then any drive with space. Throttled racks (≥ throttle) are skipped.

## SAN

`StorageProvider` receives a **LUN mask** in all operations (`insert/extract/count/collect`). Each device stores its LUN (rack: one per server slot; array and library: one per block). The controller applies the mask of the host that asks (`TerminalBlockEntity.lunMask`, `IoBusBlockEntity.lunMask`, the controller's own `craftMask` for autocrafting); with `requireMapping = false` it uses `StorageProvider.ALL`, which sees everything, even what has no LUN.

## Heat

`ServerRackBlockEntity.tickServer`:
1. counts neighboring fans (every 20 ticks);
2. `temp += generation − cooling`, clamped to [20, critical+25];
3. `critical` turns on at ≥ critical and off at < throttle (hysteresis);
4. hardcore + critical → `corruptDrives` every 20 ticks.

## Client sync

| What | How |
|---|---|
| Rack LEDs | `computeVisual()` packs state + activity + tier per bay into an `int`; sent via `getUpdateTag` only when it changes (checked every 4 ticks) |
| Rack GUI | `ContainerData` (temperature ×10, state, fans) |
| Terminal | `TerminalMenu.broadcastChanges` compares the contents with what the client already has every 10 ticks (and right after each action) and sends only the changed entries in `TerminalContentsPayload` (count 0 = item removed); the first packet is complete |
| Terminal clicks | `TerminalActionPayload(containerId, action, template)`, validated on the server |

## Rendering

- **Servers**: `ServerRackBlockEntity` holds 8 chassis (`ServerBayHandler`) and 8 part handlers (`ServerParts`: CPU 0-1, RAM 2-5, drives 6-7). When removed from the rack, the parts are packed into the item's `datacenter:server_parts` component; `RackMenu.ServerSlot` always exposes the packed version so that every vanilla click path carries the parts.
- **Compute** (`ControllerBlockEntity`): each tick it adds up the cores/RAM of booted servers → item budget (`itemsPerCore`), LRU cache of `ItemKey` (cost/4, no heat), terminal sessions per RAM, and crafting tasks. Autocrafting lives in `crafting/CraftingEngine` (queue, crafts in storage, furnaces and machines), which the controller creates and calls each tick; it uses `RecipeIndex`, `CraftingPlanner` and `CraftJob`. Processing Patterns (`crafting/Pattern`, component `datacenter:pattern`) enter the planner as options with fluids; their steps have ids `datacenter:pattern/<hash>` and run in `CraftingEngine.patternTick` through the network's `PatternProviderBlockEntity`s. Contracts (`billing/`) store their state in the item itself (component `datacenter:contract`); the controller says whether the service is up (`serviceUp`) and how many cores are reserved (`contractCores`). DataCoin (`crypto/`) is a balance in the controller (`cryptoBalance`, in thousandths) and a share of the GPUs mining (`miningShare`, in quarters, which the controller passes to the racks for heat); the price and the world's total mined amount live in `CryptoMarket` (SavedData `datacenter_crypto`); the wallet is the `datacenter:wallet` component.
- **I/O**: `IoBusBlockEntity` (import/export via the `ItemHandler.BLOCK` capability, filter in `SimpleContainer`). `MachineInterfaceBlock` has no BE: the controller scan registers neighboring `FurnaceBlockEntity`s and `CraftingEngine.smeltTick` sends material/fuel and collects results every 10 ticks (`CraftJob.dispatched`).
- **Storage** (`StorageProvider`): racks and Storage Arrays are hot storage, `TapeLibraryBlockEntity` is cold storage; the controller inserts into hot storage first (two passes: those that already have the item, then the rest) and only then into tapes.
- **Storage Array**: `StorageArrayBlockEntity` stores the volume (`Map<ItemKey, Long>`) in the block itself; drives are members tagged with the `datacenter:array_member` component (array id, role, level). `refresh()` finds the roles in the bays, assigns hot spares and (only with an empty volume) recreates the array. `RaidLevel` defines capacity, tolerance (`readable(n, missingMask)`), speed and heat per level. Breaking the block saves everything to the item's `BLOCK_ENTITY_DATA`. `StorageArrayRenderer` draws the drives and LEDs in front of the face.
- **NOC**: `NocDisplayBlockEntity` samples `NetworkStats` every second (history of 40) and `NocDisplayRenderer` draws the panel (quads first, then text, so the buffer is not closed).
- The rack has 2 halves (`HALF`, like doors); only the bottom one has a block entity. From it, `RackRenderer` draws the servers (`rack_servers.png`, one 24x6 bezel per tier, world light) and the per-bay LEDs (full-bright) on both blocks, behind the glass, rotating with `FACING`. The grid (32 px/block textures) is described in `tools/generate_assets.py` and must match the renderer.
- The glass is in the model (`render_type: translucent`), rendered after the BER → glass effect over the LEDs.
- Cables and screens use `neoforge_data: {block_light: 15, sky_light: 15}` in their models to glow.
