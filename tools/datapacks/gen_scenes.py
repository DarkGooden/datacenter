"""Writes the rack-heavy mcfunctions of the dctest and dcshow datapacks.

Rack NBT (lower half): servers = ItemStackHandler with 8 server chassis, parts = 8 handlers of 23 slots
(0-1 CPU, 2-9 RAM, 10-17 data drives, 18-19 PCIe, 20 motherboard, 21 boot drive, 22 OS media) plus flags.
Run from the project root:  python tools/datapacks/gen_scenes.py
"""
import os

HERE = os.path.dirname(os.path.abspath(__file__))

CONTENTS = {
    "a": [("diamond", 2200), ("iron_ingot", 3000), ("gold_ingot", 900), ("raw_iron", 640)],
    "b": [("redstone", 12000), ("coal", 8000), ("oak_log", 5000), ("cobblestone", 6400)],
    "c": [("emerald", 640), ("lapis_lazuli", 2300), ("quartz", 3100), ("copper_ingot", 4800)],
    "d": [("glass", 1500), ("stone", 6400), ("sand", 2200)],
    "e": [("netherite_ingot", 64), ("ender_pearl", 512), ("blaze_rod", 900), ("obsidian", 2048), ("amethyst_shard", 1337)],
    "f": [("wheat", 3500), ("bread", 700), ("cooked_beef", 420), ("apple", 256)],
    "logs": [("oak_log", 16)],
    "clay": [("clay_ball", 64)],
    "bones": [("bone", 64), ("string", 200)],
    "feathers": [("feather", 32)],
    "arr6": [("iron_block", 1800), ("gold_block", 600), ("redstone_block", 2400), ("lapis_block", 900),
             ("emerald_block", 120), ("diamond_block", 64)],
    "arr5": [("cobblestone", 20000), ("dirt", 9000), ("gravel", 4100), ("andesite", 3000)],
}
DRIVE = {"H": "hdd_drive", "S": "ssd_drive", "N": "nvme_drive"}


def item(slot, name, contents=None):
    s = f'{{Slot:{slot},id:"datacenter:{name}",count:1'
    if contents:
        entries = ",".join(f'{{item:{{id:"minecraft:{i}"}},count:{n}L}}' for i, n in CONTENTS[contents])
        s += f',components:{{"datacenter:drive_contents":[{entries}]}}'
    return s + "}"


def server(cpus=(), rams=(), drives=(), oc=False, gpu=None, raid=False, os_="hypervisor", chassis="server_2u",
           board=None, media=None, installing=False, lun=0):
    """drives: codes like 'H', 'Sa' (tier letter + optional contents key) or 'Hlogs'. gpu goes in PCIe slot 18.
    The server gets a motherboard (dual when it has 2 CPUs or more than 4 DIMMs) and an SSD boot drive with os_
    installed (os_=None: blank boot drive). Returns (chassis item, parts NBT)."""
    items = [item(i, c) for i, c in enumerate(cpus)]
    if gpu:
        items.append(item(18, gpu))
    items += [item(2 + i, r) for i, r in enumerate(rams)]
    items += [item(10 + i, DRIVE[d[0]], d[1:] or None) for i, d in enumerate(drives)]
    board = board or ("motherboard_dual" if len(cpus) > 1 or len(rams) > 4 else "motherboard_single")
    items.append(item(20, board))
    boot = '{Slot:21,id:"datacenter:ssd_drive",count:1'
    if os_:
        boot += f',components:{{"datacenter:installed_os":"{os_}"}}'
    items.append(boot + "}")
    if media:
        items.append(item(22, media))
    flags = f'overclock:{"1b" if oc else "0b"},raid:{"1b" if raid else "0b"},install:{0 if installing else -1},lun:{lun}'
    return chassis, f'{{Size:23,Items:[{",".join(items)}],{flags}}}'


LEVELS = ["RAID0", "RAID1", "RAID5", "RAID6", "RAID10"]
TIER_CAP = {"H": (8192, 32), "S": (32768, 63), "N": (131072, 63)}


def storage_array(x, y, z, level, bays, uid, volume=None, rebuild=None, facing="north", lun=0):
    """bays: up to 12 codes: 'H0' = HDD that is member role 0, 'H' = blank drive (hot spare), None = empty bay.
    volume: contents key of the array's data (a pre-built array needs members, so give member codes)."""
    items, roles, caps = [], [], []
    for b, code in enumerate(bays):
        if not code:
            continue
        it = f'{{Slot:{b},id:"datacenter:{DRIVE[code[0]]}",count:1'
        if len(code) > 1:
            role = int(code[1:])
            roles.append(role)
            caps.append(TIER_CAP[code[0]])
            it += f',components:{{"datacenter:array_member":{{array:[I;{uid},1,2,3],role:{role},level:{LEVELS.index(level)}}}}}'
        items.append(it + "}")
    nbt = f'bays:{{Size:12,Items:[{",".join(items)}]}},level:"{level}",lun:{lun}'
    if volume:
        n = len(rebuild) if rebuild else max(roles) + 1
        rb = rebuild or [-1] * n
        entries = ",".join(f'{{item:{{id:"minecraft:{i}"}},count:{c}L}}' for i, c in CONTENTS[volume])
        nbt += (f',arrayId:[I;{uid},1,2,3],members:{n},memberCapacity:{min(c[0] for c in caps)}L,'
                f'memberTypes:{min(c[1] for c in caps)},rebuild:[I;{",".join(map(str, rb))}],volume:[{entries}]')
    return f"setblock {x} {y} {z} datacenter:storage_array[facing={facing}]{{{nbt}}}"


def rack(x, y, z, servers, open_=False, facing="north"):
    """servers: list of up to 8 server() strings or None for an empty slot."""
    chassis = ",".join(item(i, s[0]) for i, s in enumerate(servers) if s)
    parts = ",".join(s[1] if s else "{Size:23,Items:[]}" for s in (list(servers) + [None] * 8)[:8])
    nbt = f'{{servers:{{Size:8,Items:[{chassis}]}},parts:[{parts}]}}'
    o = "true" if open_ else "false"
    return [f"setblock {x} {y} {z} datacenter:server_rack[facing={facing},half=lower,open={o}]{nbt}",
            f"setblock {x} {y + 1} {z} datacenter:server_rack[facing={facing},half=upper,open={o}]"]


def machine(x, y, z, block, slots, facing="north", energy=0, size=None):
    """slots: {slot: (item id, count[, components])}; block e.g. 'crusher' or 'arc_furnace_controller'."""
    items = []
    for slot, v in slots.items():
        it = f'{{Slot:{slot},id:"{v[0]}",count:{v[1]}'
        if len(v) > 2:
            it += f',components:{{{v[2]}}}'
        items.append(it + "}")
    nbt = f'items:{{Size:{size or 12},Items:[{",".join(items)}]}},energy:{energy}'
    return f"setblock {x} {y} {z} datacenter:{block}[facing={facing}]{{{nbt}}}"


def production_test():
    """Generator -> cable -> crusher + battery; creative-powered alloy furnace and chip tester;
    a complete arc furnace and an EUV lithography cleanroom."""
    L = [
        'setblock 20 100 0 datacenter:combustion_generator{energy:50000,fuel:{Size:1,Items:[{Slot:0,id:"minecraft:coal",count:16}]}}',
        "setblock 21 100 0 datacenter:power_cable",
        machine(22, 100, 0, "crusher", {0: ("datacenter:raw_tin", 4)}),
        "setblock 21 100 1 datacenter:battery_bank",
        "setblock 25 100 0 datacenter:creative_power",
        machine(26, 100, 0, "alloy_furnace", {0: ("minecraft:copper_ingot", 3), 1: ("datacenter:tin_ingot", 1)}),
        # regression: chip outputs carry their quality and must keep stacking in a single output slot
        machine(25, 100, 1, "wafer_saw", {0: ("datacenter:etched_wafer_cpu", 2, '"datacenter:chip_quality":85')}),
        machine(24, 100, 0, "chip_tester", {0: ("datacenter:cpu_package", 4, '"datacenter:chip_quality":85')}),
        # arc furnace 3x3x3, controller facing north at its front centre (30,101,0)
        "fill 29 100 0 31 102 2 datacenter:heatproof_casing",
        "setblock 30 101 1 minecraft:air",
        "fill 29 102 1 31 102 1 datacenter:graphite_electrode",
        machine(30, 101, 0, "arc_furnace_controller", {0: ("datacenter:quartz_dust", 2), 1: ("datacenter:coal_dust", 2)}),
        "setblock 30 101 -1 datacenter:creative_power",
        # lithography cleanroom 5x4x5 with an EUV lens, controller at (38,101,0)
        "fill 36 100 0 40 103 4 datacenter:cleanroom_casing",
        "fill 37 101 1 39 102 3 minecraft:air",
        "fill 37 103 1 39 103 3 datacenter:hepa_filter",
        "setblock 38 101 2 datacenter:euv_lens",
        "setblock 36 101 2 datacenter:cleanroom_glass",
        machine(38, 101, 0, "lithography_controller", {0: ("datacenter:silicon_wafer", 1), 1: ("datacenter:photoresist", 1),
                                                       2: ("datacenter:photomask_cpu", 1)}),
        "setblock 38 101 -1 datacenter:creative_power",
        # incomplete crystal puller: must stay idle
        machine(34, 101, 0, "crystal_puller_controller", {0: ("datacenter:polysilicon", 8), 1: ("minecraft:redstone", 1)}),
        "setblock 34 101 -1 datacenter:creative_power",
        # chiller with water and FE cools a hot (unpowered) storage array; passive cooling alone would leave it ~45 C
        'setblock 44 100 0 datacenter:chiller{energy:50000,water:{Fluid:{id:"minecraft:water",amount:16000}}}',
        "setblock 43 100 0 datacenter:creative_power",
        "setblock 46 100 0 datacenter:storage_array{temperature:90.0d}",
        # backup generator next to a full battery bank: must not burn its coal
        'setblock 44 100 3 datacenter:combustion_generator{backup:1b,fuel:{Size:1,Items:[{Slot:0,id:"minecraft:coal",count:16}]}}',
        "setblock 45 100 3 datacenter:battery_bank{energy:2000000}",
        # immersion tank with coolant cools the hot array it touches
        "setblock 50 100 14 datacenter:storage_array{temperature:90.0d}",
        "setblock 51 100 14 datacenter:immersion_tank{coolant:8000,energy:10000}",
        # cooling tower (3x5x3, controller facing north at 55,101,0) serves a chiller that has NO water of its own
        "fill 54 100 0 56 104 2 datacenter:tower_casing",
        "fill 55 102 1 55 103 1 minecraft:air",
        "setblock 55 101 1 minecraft:water",
        "setblock 55 104 1 datacenter:tower_fan",
        "setblock 55 101 0 datacenter:cooling_tower_controller[facing=north]{energy:40000}",
        "setblock 55 101 -1 datacenter:creative_power",
        "setblock 60 100 0 datacenter:chiller{energy:50000}",
        "setblock 61 100 0 datacenter:storage_array{temperature:90.0d}",
    ]
    return L


PRODUCTION_CHECKS = [
    'execute if data block 22 100 0 items.Items[{Slot:1,id:"datacenter:tin_dust"}] run say DCTEST_CRUSHER_OK',
    "execute store result score #b dc run data get block 21 100 1 energy 1",
    "execute if score #b dc matches 1.. run say DCTEST_BATTERY_CHARGED",
    'execute if data block 26 100 0 items.Items[{Slot:3,id:"datacenter:bronze_ingot",count:4}] run say DCTEST_ALLOY_OK',
    'execute if data block 24 100 0 items.Items[{Slot:1}] run say DCTEST_BINNING_OK',
    'execute if data block 30 101 0 items.Items[{Slot:3,id:"datacenter:metallurgical_silicon"}] run say DCTEST_ARC_OK',
    'execute if data block 38 101 0 items.Items[{Slot:3,id:"datacenter:exposed_wafer_cpu",components:{"datacenter:chip_quality":85}}] run say DCTEST_LITHO_OK',
    'execute if data block 38 101 0 items.Items[{Slot:2,components:{"minecraft:damage":1}}] run say DCTEST_MASK_WORN',
    'execute if data block 34 101 0 items.Items[{Slot:0,count:8}] run say DCTEST_PULLER_IDLE',
    "execute store result score #c dc run data get block 46 100 0 temperature 1",
    "execute if score #c dc matches ..29 run say DCTEST_CHILLER_OK",
    'execute if data block 44 100 3 fuel.Items[{Slot:0,count:16}] run say DCTEST_BACKUP_IDLE',
    "execute store result score #i dc run data get block 50 100 14 temperature 1",
    "execute if score #i dc matches ..29 run say DCTEST_IMMERSION_OK",
    "execute store result score #w dc run data get block 61 100 0 temperature 1",
    "execute if score #w dc matches ..29 run say DCTEST_TOWER_OK",
    "execute if block 55 101 0 datacenter:cooling_tower_controller[active=true] run say DCTEST_TOWER_FORMED",
    'execute if data block 25 100 1 items.Items[{Slot:1,id:"datacenter:cpu_die",count:8,components:{"datacenter:chip_quality":85}}] run say DCTEST_QUALITY_STACKS',
]


def write(path, lines):
    with open(os.path.join(HERE, path), "w", newline="\n") as f:
        f.write("\n".join(lines) + "\n")


# ------------------------------------------------------------------ dctest (server smoke test)
basic = dict(cpus=["cpu_basic"], rams=["ram_16gb"])
test_rack = [
    server(**basic, drives=["Hlogs", "N"], gpu="gpu_basic"),
    server(cpus=["cpu_pro"], rams=["ram_64gb_ecc"], drives=["N"]),
    server(drives=["N"]),  # no CPU / RAM: must not boot
    server(cpus=["cpu_pro"], rams=["ram_16gb"], oc=True),  # overclocked: warms the rack (not to critical)
    server(**basic, drives=["Hlogs", "H"], raid=True),  # RAID 1: the blank second drive must be rebuilt
    # bare metal: a 1U with a blank boot drive installs a storage OS from USB media (install already started)
    server(**basic, os_=None, chassis="server_1u", media="os_storage", installing=True),
    # compute node: its data drive must NOT be exported to the network
    server(**basic, drives=["Hclay"], os_="compute", chassis="server_4u"),
]
write("dctest/data/dctest/function/load.mcfunction", [
    "forceload add 0 -8 72 24",
    "scoreboard objectives add dc dummy",
    "setblock 0 100 0 datacenter:creative_power",
    # two jobs already queued: diamond blocks can never be crafted (the queue must run the jobs behind it), and
    # the emerald one is 10 ticks away from craftStallTimeout (it must be dropped)
    'setblock 1 100 0 datacenter:controller{craftMask:127,jobs:['
    '{target:{id:"minecraft:diamond_block",count:1},amount:1L,total:1,done:0,dispatched:0,steps:[{recipe:"minecraft:diamond_block",runs:1}]},'
    '{target:{id:"minecraft:emerald_block",count:1},amount:1L,total:1,done:0,dispatched:0,idle:5990,steps:[{recipe:"minecraft:emerald_block",runs:1}]}]}',
    *rack(3, 100, 0, test_rack),
    "setblock 4 100 0 datacenter:terminal{lunMask:255}",
    "setblock 5 100 0 datacenter:noc_display[facing=north]",
    "setblock 2 100 0 datacenter:fiber_cable",
    # import module pulls a chest into the network; export module sends cobblestone to another chest
    "setblock 1 100 1 datacenter:fiber_cable",
    "setblock 1 100 2 datacenter:fiber_cable",
    'setblock 3 100 2 minecraft:chest{Items:[{Slot:0b,id:"minecraft:cobblestone",count:20},'
    '{Slot:1b,id:"minecraft:raw_iron",count:8},{Slot:2b,id:"minecraft:coal",count:8},'
    '{Slot:3b,id:"minecraft:copper_ingot",count:4},{Slot:4b,id:"minecraft:sand",count:8}]}',
    "setblock 2 100 2 datacenter:import_bus[facing=east]{lunMask:255}",
    "setblock -1 100 2 minecraft:chest",
    # second import: a server with a loaded drive must stay in the chest (no storage inside storage); the renamed
    # sugar cane is imported but autocrafting must not use it
    'setblock 3 100 1 minecraft:chest{Items:[{Slot:0b,id:"datacenter:server_2u",count:1,components:{"datacenter:server_parts":{parts:[{},{},{},{},{},{},{},{},{},{},'
    '{id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:dirt"},count:5L}]}}]}}},'
    '{Slot:1b,id:"minecraft:sugar_cane",count:4,components:{"minecraft:custom_name":\'"Reserva"\'}}]}',
    "setblock 2 100 1 datacenter:import_bus[facing=east]{lunMask:255}",
    'setblock 0 100 2 datacenter:export_bus[facing=west]{lunMask:255,filter:{Items:[{Slot:0b,id:"minecraft:cobblestone",count:1}]}}',
    # machine interface with a furnace: autocrafting smelts raw iron
    "setblock 1 100 3 datacenter:machine_interface",
    "setblock 1 100 4 minecraft:furnace",
    "setblock 0 100 3 minecraft:blast_furnace",
    # ... and one of this mod's machines: autocrafting crushes copper ingots into dust
    machine(2, 100, 3, "crusher", {}, energy=20000),
    # immersion tank on the RAID 0 array: its pump counts as facility power for the PUE
    "setblock 8 100 1 datacenter:immersion_tank{coolant:8000,energy:20000}",
    # hot/cold aisle: rack A breathes in rack B's exhaust (both face north, B right in front of A)
    *rack(40, 100, 10, [server(**basic, drives=["N"])]),
    *rack(40, 100, 9, [server(**basic, drives=["N"])]),
    # cloud: a gateway on the network and a cloud terminal in the Nether paired with it
    "setblock 1 100 -1 datacenter:cloud_gateway{lunMask:255}",
    "execute in minecraft:the_nether run forceload add 0 0",
    'execute in minecraft:the_nether run setblock 0 64 0 datacenter:cloud_terminal{gatewayDim:"minecraft:overworld",gatewayPos:[I;1,100,-1]}',
    # tape library with a cartridge of clay balls (archive), read back by a craft request
    'setblock 6 100 0 datacenter:tape_library{lun:0,tapes:{Size:6,Items:[{Slot:0,id:"datacenter:lto_tape",count:1,'
    'components:{"datacenter:drive_contents":[{item:{id:"minecraft:clay_ball"},count:64L}]}}]}}',
    storage_array(7, 100, 0, "RAID5", ["H0", "H1", "H2", None, "H"], 7, volume="bones", rebuild=[-1, -1, -1, -1]),
    # RAID 0 array built from blank drives: must initialise itself
    storage_array(8, 100, 0, "RAID0", ["S", "S", "S"], 8),
    # SAN: an array on LUN 7, which the autocrafting engine is not mapped to: its string must stay untouched
    storage_array(9, 100, 0, "RAID1", ["H0", "H1"], 9, volume="bones", lun=7),
    # access port on LUN 6: the hopper above feeds flint into the network, the hopper below pulls feathers out
    storage_array(10, 100, 0, "RAID1", ["H0", "H1"], 10, volume="feathers", lun=6),
    "setblock 11 100 0 datacenter:access_port{lunMask:64}",
    'setblock 11 101 0 minecraft:hopper[facing=down]{Items:[{Slot:0b,id:"minecraft:flint",count:3}]}',
    "setblock 11 99 0 minecraft:hopper[facing=down]",
    # module filters: export bones only up to 5 in the chest; import with a tag blacklist of oak planks keeps
    # every plank (they share #minecraft:planks) and takes the sticks
    'setblock 12 100 0 datacenter:export_bus[facing=east]{lunMask:255,amounts:[I;5,0,0,0,0,0,0,0,0],'
    'filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}',
    "setblock 13 100 0 minecraft:chest",
    'setblock 12 100 1 datacenter:import_bus[facing=south]{lunMask:255,blacklist:1b,tagMode:1b,'
    'filter:{Items:[{Slot:0b,id:"minecraft:oak_planks",count:1}]}}',
    'setblock 12 100 2 minecraft:chest{Items:[{Slot:0b,id:"minecraft:spruce_planks",count:4},{Slot:1b,id:"minecraft:stick",count:2}]}',
    # network owner and members: saved with the controller, changed by the admin commands
    'setblock 30 100 10 datacenter:controller{owner:[I;1,2,3,4],ownerName:"Ana",members:[{id:[I;5,6,7,8],name:"Rui"}]}',
    *production_test(),
    'setblock 7 101 0 datacenter:level_emitter[facing=north]{lunMask:255,amounts:[I;100],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}',
    'setblock 8 101 0 datacenter:level_emitter[facing=north]{lunMask:255,below:1b,amounts:[I;100],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}',
    'setblock 9 101 0 datacenter:stock_keeper[facing=north]{amounts:[I;1,0,0,0,0,0,0,0,0],filter:{Items:[{Slot:0b,id:"minecraft:oak_button",count:1}]}}',
    'setblock 10 101 0 datacenter:export_bus[facing=up]{lunMask:255,redstone:1,filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}',
    "setblock 10 102 0 minecraft:chest",
    'setblock 8 101 1 datacenter:export_bus[facing=south]{lunMask:255,redstone:2,amounts:[I;3,0,0,0,0,0,0,0,0],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}',
    "setblock 8 101 2 minecraft:chest",
    # fluids: two water cauldrons imported, one empty cauldron filled back by an export module with a water bucket
    "setblock 7 102 0 datacenter:import_bus[facing=up]{lunMask:255}",
    "setblock 7 103 0 minecraft:water_cauldron[level=3]",
    "setblock 9 102 0 datacenter:import_bus[facing=up]{lunMask:255}",
    "setblock 9 103 0 minecraft:water_cauldron[level=3]",
    'setblock 8 102 0 datacenter:export_bus[facing=up]{lunMask:255,filter:{Items:[{Slot:0b,id:"minecraft:water_bucket",count:1}]}}',
    "setblock 8 103 0 minecraft:cauldron",
    # aisle containment: a rack with Containment Panels over its cold (front) and hot (back) aisles
    *rack(44, 100, 10, [server(**basic, drives=["N"])]),
    "setblock 44 102 9 datacenter:containment_panel",
    "setblock 44 102 11 datacenter:containment_panel",
    # customer contracts: one about to end a good cycle (paid), one about to end a bad one with 2 breaches (cancelled)
    'setblock 2 100 -1 datacenter:billing_console{Items:['
    '{Slot:0b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:1190,up:1190}}},'
    '{Slot:1b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:1195,up:0,breaches:2}}}]}',
    # processing patterns: 2 sand -> 1 gravel in a chest (the "machine"), 1000 mB water -> ice in a cauldron
    'setblock 2 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,'
    'components:{"datacenter:pattern":{inputs:[{id:"minecraft:sand",count:2}],outputs:[{id:"minecraft:gravel",count:1}]}}}]}',
    "setblock 2 100 -3 minecraft:chest",
    'setblock 3 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,'
    'components:{"datacenter:pattern":{fluids:[{id:"minecraft:water",amount:1000}],outputs:[{id:"minecraft:ice",count:1}]}}}]}',
    "setblock 3 100 -3 minecraft:cauldron",
    # fluid outputs: 1000 mB water -> 1000 mB lava (cauldron "machine"), and obsidian from 1000 mB lava (another cauldron)
    'setblock 4 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,'
    'components:{"datacenter:pattern":{fluids:[{id:"minecraft:water",amount:1000}],fluid_outputs:[{id:"minecraft:lava",amount:1000}]}}}]}',
    "setblock 4 100 -3 minecraft:cauldron",
    'setblock 5 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,'
    'components:{"datacenter:pattern":{fluids:[{id:"minecraft:lava",amount:1000}],outputs:[{id:"minecraft:obsidian",count:1}]}}}]}',
    "setblock 5 100 -3 minecraft:cauldron",
    # DataCoin: a Crypto Console with an empty wallet
    'setblock 3 100 -1 datacenter:crypto_console[facing=north]{Items:[{Slot:0b,id:"datacenter:wallet",count:1}]}',
    "say DCTEST_PLACED",
    "schedule function dctest:craft 60t",
    "schedule function dctest:crypto 80t",
    "schedule function dctest:machine 420t",
    "schedule function dctest:smelt 160t",
    "schedule function dctest:check 760t",
])
write("dctest/data/dctest/function/smelt.mcfunction", [
    "datacenter craft 1 100 0 minecraft:iron_ingot 2",
    "datacenter craft 1 100 0 minecraft:clay 2",
    "datacenter craft 1 100 0 datacenter:copper_dust 2",
    "datacenter craft 1 100 0 minecraft:sugar 1",
    "say DCTEST_SMELT_REQUESTED",
])
# DataCoin: every console operation, checked against the balance it returns (thousandths of a coin)
crypto_steps = [("grant 20", 20000), ("withdraw 5", 15000), ("deposit 3", 18000), ("sell 2", 16000), ("buy 1", 17000),
                ("shop 0", 9000), ("towallet 3", 6000), ("fromwallet", 9000),
                ("grant 5", 14000), ("cloud", 9000)]
crypto_fn = ["scoreboard players set #ok dc 0"]
for i, (op, want) in enumerate(crypto_steps):
    crypto_fn.append(f"execute store result score #c dc run datacenter crypto 3 100 -1 {op}")
    crypto_fn.append(f"execute if score #c dc matches {want} run scoreboard players add #ok dc 1")
    if op.startswith("towallet"):
        crypto_fn.append('execute if data block 3 100 -1 Items[{Slot:0b,components:{"datacenter:wallet":{balance:3000L}}}] run say DCTEST_CRYPTO_WALLET')
crypto_fn.append(f"execute if score #ok dc matches {len(crypto_steps)} run say DCTEST_CRYPTO_OPS")
crypto_fn.append("execute unless data block 1 100 0 {cloudUntil:0L} run say DCTEST_CLOUD_RENTED")
write("dctest/data/dctest/function/crypto.mcfunction", crypto_fn)
# the pattern "machine": the chest got the sand of both runs; turn it into the output, then ask for ice (fluid pattern)
write("dctest/data/dctest/function/machine.mcfunction", [
    'execute if data block 2 100 -3 Items[{id:"minecraft:sand",count:4}] run say DCTEST_PATTERN_DISPATCHED',
    'execute if data block 2 100 -3 Items[{id:"minecraft:sand"}] run data merge block 2 100 -3 {Items:[{Slot:0b,id:"minecraft:gravel",count:2}]}',
    "datacenter craft 1 100 0 minecraft:ice 1",
    "datacenter crypto 3 100 -1 share 2",
])
write("dctest/data/dctest/function/craft.mcfunction", [
    "datacenter craft 1 100 0 minecraft:chest 1",
    "datacenter craft 1 100 0 minecraft:bow 1",
    "datacenter craft 1 100 0 minecraft:gravel 2",
    "say DCTEST_CRAFT_REQUESTED",
])
write("dctest/data/dctest/function/check.mcfunction", [
    "execute if block 1 100 0 datacenter:controller[active=true] run say DCTEST_CONTROLLER_ACTIVE",
    "execute if block 1 100 0 datacenter:controller[active=false] run say DCTEST_CONTROLLER_INACTIVE",
    "execute store result score #t dc run data get block 3 100 0 temperature 1",
    "execute if score #t dc matches 30.. run say DCTEST_RACK_HEATING",
    "execute if score #t dc matches ..29 run say DCTEST_RACK_COLD",
    'execute if data block 3 100 0 parts[0].Items[{Slot:0,id:"datacenter:cpu_basic"}] run say DCTEST_SERVER_PARTS_SAVED',
    'execute if data block 3 100 0 parts[0].Items[{Slot:10}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_CRAFTED_CHEST',
    'execute unless data block 3 100 0 parts[0].Items[{Slot:10}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_NO_CHEST',
    "execute if block 3 101 0 datacenter:server_rack[half=upper] run say DCTEST_RACK_UPPER",
    "execute unless data block 3 100 2 Items[0] run say DCTEST_IMPORT_OK",
    'execute if data block 3 100 0 parts[4].Items[{Slot:11}].components."datacenter:drive_contents"[{item:{id:"minecraft:oak_log"}}] run say DCTEST_RAID_MIRROR',
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:clay"}}] run say DCTEST_TAPE_READ',
    'execute if data block 6 100 0 tapes.Items[0].components."datacenter:drive_contents"[{item:{id:"minecraft:clay_ball"},count:56L}] run say DCTEST_TAPE_CONSUMED',
    'execute if data block -1 100 2 Items[{id:"minecraft:cobblestone"}] run say DCTEST_EXPORT_OK',
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:iron_ingot"}}] run say DCTEST_SMELTED_IRON',
    'execute unless data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:iron_ingot"}}] run say DCTEST_NO_IRON',
    'execute if data block 7 100 0 bays.Items[{Slot:4}].components."datacenter:array_member"{role:3} run say DCTEST_ARRAY_SPARE_TAKEN',
    "execute if data block 7 100 0 {rebuild:[I;-1,-1,-1,-1]} run say DCTEST_ARRAY_REBUILT",
    'execute if data block 7 100 0 volume[{item:{id:"minecraft:string"},count:197L}] run say DCTEST_ARRAY_READ',
    "execute if data block 8 100 0 {members:3} run say DCTEST_ARRAY_INIT",
    'execute if data block 8 100 0 bays.Items[{Slot:2}].components."datacenter:array_member"{role:2} run say DCTEST_ARRAY_STAMPED',
    *PRODUCTION_CHECKS,
    'execute if data block 9 100 0 volume[{item:{id:"minecraft:string"},count:200L}] run say DCTEST_LUN_ISOLATED',
    'execute if data block 3 100 0 parts[5].Items[{Slot:21,components:{"datacenter:installed_os":"storage"}}] run say DCTEST_OS_INSTALLED',
    'execute if data block 3 100 0 parts[6].Items[{Slot:10}].components."datacenter:drive_contents"[{item:{id:"minecraft:clay_ball"},count:64L}] run say DCTEST_COMPUTE_NODE_PRIVATE',
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"datacenter:copper_dust"}}] run say DCTEST_MACHINE_CRAFT',
    'execute if data block 7 100 0 volume[{item:{id:"datacenter:copper_dust"}}] run say DCTEST_MACHINE_CRAFT',
    'execute if data block 8 100 0 volume[{item:{id:"datacenter:copper_dust"}}] run say DCTEST_MACHINE_CRAFT',
    "execute store result score #f dc run data get block 1 100 0 facility",
    "execute if score #f dc matches 1.. run say DCTEST_PUE_FACILITY",
    "execute if data block 40 100 10 {recirculating:1b} run say DCTEST_RECIRCULATION",
    "execute if data block 40 100 9 {recirculating:0b} run say DCTEST_NO_RECIRCULATION_FRONT",
    "execute in minecraft:the_nether store result score #c dc run datacenter cloud 0 64 0",
    "execute if score #c dc matches 1 run say DCTEST_CLOUD_REACHABLE",
    'execute if data block 3 100 1 Items[{id:"datacenter:server_2u"}] run say DCTEST_NESTED_REFUSED',
    'execute unless data block 3 100 1 Items[{id:"datacenter:server_2u"}] run say DCTEST_NESTED_STORED',
    'execute unless data block 3 100 1 Items[{id:"minecraft:sugar_cane"}] run say DCTEST_NAMED_IMPORTED',
    "scoreboard players set #s dc 0",
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:sugar"}}] run scoreboard players set #s dc 1',
    *[f'execute if data block {x} 100 0 volume[{{item:{{id:"minecraft:sugar"}}}}] run scoreboard players set #s dc 1' for x in (7, 8, 9)],
    "execute if score #s dc matches 0 run say DCTEST_SPECIAL_KEPT",
    "execute if score #s dc matches 1 run say DCTEST_SPECIAL_CONSUMED",
    'execute if data block 1 100 0 jobs[{target:{id:"minecraft:diamond_block"}}] run say DCTEST_WAITING_JOB_KEPT',
    'execute unless data block 1 100 0 jobs[{target:{id:"minecraft:emerald_block"}}] run say DCTEST_STALL_DROPPED',
    'execute if data block 1 100 0 jobs[{target:{id:"minecraft:emerald_block"}}] run say DCTEST_STALL_KEPT',
    "execute if data block 1 100 0 cloudChunks[0] run say DCTEST_CLOUD_CHUNKS",
    "execute unless data block 11 101 0 Items[0] run say DCTEST_PORT_INSERT",
    'execute if data block 11 99 0 Items[{id:"minecraft:feather"}] run say DCTEST_PORT_EXTRACT',
    'execute if data block 13 100 0 Items[{id:"minecraft:bone",count:5}] run say DCTEST_EXPORT_KEEP',
    'execute if data block 12 100 2 Items[{id:"minecraft:spruce_planks",count:4}] unless data block 12 100 2 Items[{id:"minecraft:stick"}] run say DCTEST_IMPORT_BLACKLIST_TAG',
    'execute if data block 1 100 0 jobs[{target:{id:"minecraft:diamond_block"}}] run datacenter cancel 1 100 0 1',
    'execute unless data block 1 100 0 jobs[{target:{id:"minecraft:diamond_block"}}] run say DCTEST_JOB_CANCELLED',
    'execute if data block 30 100 10 {ownerName:"Ana"} if data block 30 100 10 members[{name:"Rui"}] run say DCTEST_OWNER_SAVED',
    "datacenter members 30 100 10 remove rui",
    'execute if data block 30 100 10 {ownerName:"Ana"} unless data block 30 100 10 members[{name:"Rui"}] run say DCTEST_MEMBER_REMOVED',
    "datacenter owner 30 100 10 none",
    "execute unless data block 30 100 10 owner run say DCTEST_OWNER_CLEARED",
    "execute if block 7 101 0 datacenter:level_emitter[powered=true] run say DCTEST_EMITTER_ON",
    "execute if block 8 101 0 datacenter:level_emitter[powered=false] run say DCTEST_EMITTER_BELOW_OFF",
    "execute if block 8 101 0 datacenter:level_emitter[powered=true] run say DCTEST_EMITTER_WRONG",
    "execute unless data block 10 102 0 Items[0] run say DCTEST_REDSTONE_PAUSED",
    "scoreboard players set #k dc 0",
    'execute if data block 1 100 0 jobs[{target:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1',
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1',
    'execute if data block 7 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1',
    'execute if data block 8 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1',
    'execute if data block 9 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1',
    'execute if data block 10 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1',
    "execute if score #k dc matches 1 run say DCTEST_STOCK_KEPT",
    'execute if data block 8 101 2 Items[{id:"minecraft:bone",count:3}] run say DCTEST_REDSTONE_LOW_RUNS',
    "execute if block 7 103 0 minecraft:cauldron if block 9 103 0 minecraft:cauldron run say DCTEST_FLUID_IMPORTED",
    "execute if block 8 103 0 minecraft:water_cauldron[level=3] run say DCTEST_FLUID_EXPORTED",
    "scoreboard players set #w dc 0",
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1',
    'execute if data block 7 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1',
    'execute if data block 8 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1',
    'execute if data block 9 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1',
    'execute if data block 10 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1',
    "execute if score #w dc matches 1 run say DCTEST_FLUID_STORED",
    "execute if data block 44 100 10 {containment:3} run say DCTEST_CONTAINMENT",
    'execute if data block 2 100 -1 Items[{Slot:0b,components:{"datacenter:contract":{billed:2L}}}] unless data block 2 100 -1 Items[{Slot:0b,components:{"datacenter:contract":{cancelled:1b}}}] run say DCTEST_CONTRACT_PAID',
    'execute if data block 2 100 -1 Items[{Slot:1b,components:{"datacenter:contract":{billed:1L,breaches:3,cancelled:1b}}}] run say DCTEST_CONTRACT_CANCELLED',
    "scoreboard players set #g dc 0",
    'execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:gravel"}}] run scoreboard players set #g dc 1',
    *[f'execute if data block {x} 100 0 volume[{{item:{{id:"minecraft:gravel"}}}}] run scoreboard players set #g dc 1' for x in (7, 8, 9, 10)],
    'execute if score #g dc matches 1 unless data block 2 100 -3 Items[0] run say DCTEST_PATTERN_COLLECTED',
    "execute store result score #c dc run datacenter crypto 3 100 -1 balance",
    "execute if score #c dc matches 9001.. run say DCTEST_CRYPTO_MINED",
    "datacenter crypto 3 100 -1 share 0",
    "schedule function dctest:late 200t",
])
# the fluid pattern waits behind the machine jobs: checked later
write("dctest/data/dctest/function/late.mcfunction", [
    "execute if block 3 100 -3 minecraft:water_cauldron[level=3] run say DCTEST_PATTERN_FLUID",
    # fluid chain: clear the queue (the ice never comes back), give the network water, ask for obsidian
    "datacenter cancel 1 100 0",
    "data merge block 3 100 0 {temperature:25.0d,critical:0b}",  # the test rack runs hot by now: cool it for compute
    "setblock 9 103 0 minecraft:water_cauldron[level=3]",
    "schedule function dctest:chain1 60t",
])
write("dctest/data/dctest/function/chain1.mcfunction", [
    "datacenter craft 1 100 0 minecraft:obsidian 1",
    "schedule function dctest:chain2 100t",
])
# no lava in the network: the planner makes it with the water -> lava pattern first; the "machine" turns it to lava
write("dctest/data/dctest/function/chain2.mcfunction", [
    "execute if block 4 100 -3 minecraft:water_cauldron[level=3] run say DCTEST_FLUID_PATTERN_DISPATCHED",
    "execute if block 4 100 -3 minecraft:water_cauldron run setblock 4 100 -3 minecraft:lava_cauldron",
    "schedule function dctest:chain3 120t",
])
# the lava was collected into the network, then sent into the obsidian pattern's cauldron
write("dctest/data/dctest/function/chain3.mcfunction", [
    "execute if block 4 100 -3 minecraft:cauldron if block 5 100 -3 minecraft:lava_cauldron run say DCTEST_FLUID_PATTERN_CHAIN",
    # new customers: a storage rental (the test network has far less than 50 000 free) and a burst at the end of a spike
    'setblock 6 100 -2 datacenter:billing_console{Items:['
    '{Slot:0b,id:"datacenter:contract_storage",count:1,components:{"datacenter:contract":{seconds:1,up:1}}},'
    '{Slot:1b,id:"datacenter:contract_burst",count:1,components:{"datacenter:contract":{seconds:1,up:1,spike:3}}}]}',
    "schedule function dctest:clients 120t",
])
write("dctest/data/dctest/function/clients.mcfunction", [
    # one storage contract fits in the test network; the burst spike is over
    'execute store result score #u1 dc run data get block 6 100 -2 Items[{Slot:0b}].components."datacenter:contract".up',
    "execute if score #u1 dc matches 4.. run say DCTEST_STORAGE_CONTRACT_UP",
    'execute unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{seconds:1}}}] '
    'unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{spike:3}}}] '
    'unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{spike:2}}}] '
    'unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{spike:1}}}] run say DCTEST_BURST_SPIKE_ENDED',
    "say DCTEST_DONE",
])

# ------------------------------------------------------------------ dcshow (screenshot scene)
# heat per server: CPU 8n 0.006 + 2 RAM 0.002 + 2 HDD 0.012 = 0.020 -> 8 servers = 0.16 = passive + 2 coolers
std = dict(cpus=["cpu_basic"], rams=["ram_64gb", "ram_64gb"])
ecc = dict(cpus=["cpu_pro"], rams=["ram_64gb_ecc"] * 2, gpu="gpu_pro", raid=True)
scene_racks = [
    [server(**std, drives=["Ha", "H"]), server(**std, drives=["Hd", "H"]), server(**std, drives=["H", "H"]),
     server(**std, drives=["H"]), server(**std, drives=["H", "H"]), server(**std, drives=["H"]),
     server(**std, drives=["H", "H"]), server(**std, drives=["H"])],
    [server(**std, drives=["Sb", "S"]), server(**std, drives=["S"]), server(**std, drives=["S", "S"]),
     server(**std, drives=["S"]), server(**std), server(**std), None, None],
    [server(**ecc, drives=["Ne", "N"]), server(**ecc, drives=["N"]), server(**std, drives=["Sc", "S"]),
     server(**std, drives=["S"]), server(**std, drives=["H"]), server(**std, drives=["H"]), None, None],
    [server(**std, drives=["H"]), server(**std, drives=["H"]), server(**std, drives=["H"]), server(**std, drives=["H"]),
     None, None, server(**std, drives=["Sf"]), server(**std, drives=["S"])],
    [server(**std, drives=["S", "S"]) for _ in range(8)],
    [server(cpus=["cpu_extreme", "cpu_extreme"], rams=["ram_64gb"] * 4, drives=["N", "N"], oc=True) for _ in range(8)],
]
lines = """gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule doMobSpawning false
gamerule sendCommandFeedback false
weather clear
time set 6000
forceload add -16 -16 32 32
fill -6 199 -10 18 199 12 minecraft:polished_deepslate
fill -6 200 -10 18 212 11 minecraft:air
fill -6 200 8 18 206 8 minecraft:gray_concrete
fill -6 200 -10 -6 206 8 minecraft:gray_concrete
fill 18 200 -10 18 206 8 minecraft:gray_concrete""".splitlines()
scene_racks[1] = [(s[0], s[1].replace("lun:0", "lun:3")) if s else None for s in scene_racks[1]]
for i, servers_ in enumerate(scene_racks):
    lines += rack(1 + i, 200, 4, servers_, open_=(i == 2))
# rear cooling for every rack except the last one, which overheats on purpose; the units face north like the racks
# (hot/cold aisle rule: a unit facing the hot aisle only gives 50 %)
for x in range(1, 6):
    lines += [f"setblock {x} 200 5 datacenter:cooling_fan[facing=north]",
              f"setblock {x} 201 5 datacenter:cooling_fan[facing=north]"]
# a water chiller at the end of the row: its pump is facility power, so the NOC shows a real PUE
lines += ['setblock 0 200 4 datacenter:chiller[facing=north]{energy:500000,water:{Fluid:{id:"minecraft:water",amount:16000}}}']
lines += [
    "setblock 7 200 4 datacenter:fiber_cable[east=true,west=true]",
    "setblock 8 200 4 datacenter:terminal[facing=north]{lunMask:255}",
    # two jobs that wait for ever (no nether star, no heart of the sea) for the job list screenshot
    "setblock 9 200 4 datacenter:controller[facing=north]{craftMask:255,lunNames:[\"Production\",\"Archive\",\"Tape vault\",\"Backups\",\"\",\"\",\"\",\"Quarantine\"],"
    "owner:[I;11,22,33,44],ownerName:\"ZetrixPT\",members:[{id:[I;1,2,3,4],name:\"Ana\"},{id:[I;5,6,7,8],name:\"Rui\"},{id:[I;9,9,9,9],name:\"Marta\"}],"
    "jobs:[{target:{id:\"minecraft:beacon\",count:1},amount:2L,total:2,done:0,dispatched:0,idle:-1000000,steps:[{recipe:\"minecraft:beacon\",runs:2}]},"
    "{target:{id:\"minecraft:conduit\",count:1},amount:1L,total:1,done:0,dispatched:0,idle:-1000000,steps:[{recipe:\"minecraft:conduit\",runs:1}]}]}",
    "setblock 10 200 4 datacenter:creative_power[facing=north]",
    "setblock 9 201 4 datacenter:fiber_cable[up=true,down=true]",
    "setblock 9 202 4 datacenter:fiber_cable[down=true,west=true,east=true]",
    "setblock 10 202 4 datacenter:fiber_cable[west=true,east=true]",
    "setblock 11 202 4 datacenter:fiber_cable[west=true,down=true,east=true]",
    # machine room: interface + furnaces, import/export modules on chests
    "setblock 12 202 4 datacenter:fiber_cable[west=true,down=true]",
    "setblock 12 201 4 datacenter:fiber_cable[up=true,down=true,east=true]",
    "setblock 12 200 4 datacenter:machine_interface[facing=north]",
    "setblock 11 200 4 minecraft:furnace[facing=north]",
    "setblock 13 200 4 minecraft:furnace[facing=north]",
    "setblock 13 201 4 datacenter:fiber_cable[west=true,east=true]",
    'setblock 14 200 4 minecraft:chest[facing=north]{Items:[{Slot:0b,id:"minecraft:cobblestone",count:64},'
    '{Slot:1b,id:"minecraft:oak_log",count:32}]}',
    'setblock 14 201 4 datacenter:import_bus[facing=down]{lunMask:1,blacklist:1b,tagMode:1b,filter:{Items:[{Slot:0b,id:"minecraft:oak_log",count:1}]}}',
    "setblock 15 200 4 minecraft:barrel[facing=north]",
    'setblock 15 201 4 datacenter:export_bus[facing=down]{lunMask:3,amounts:[I;64,128,0,0,0,0,0,0,0],'
    'filter:{Items:[{Slot:0b,id:"minecraft:iron_ingot",count:1},{Slot:1b,id:"minecraft:clay_ball",count:1}]}}',
    "setblock 16 201 4 datacenter:fiber_cable[west=true,down=true]",
    'setblock 16 200 4 datacenter:tape_library[facing=north]{lun:2,tapes:{Size:6,Items:[{Slot:0,id:"datacenter:lto_tape",count:1,'
    'components:{"datacenter:drive_contents":[{item:{id:"minecraft:clay_ball"},count:20000L},{item:{id:"minecraft:bone"},count:9000L},'
    '{item:{id:"datacenter:fluid_drop",components:{"datacenter:fluid":{id:"minecraft:water",amount:1}}},count:96000L},'
    '{item:{id:"datacenter:fluid_drop",components:{"datacenter:fluid":{id:"minecraft:lava",amount:1}}},count:24000L}]}},'
    '{Slot:1,id:"datacenter:lto_tape",count:1},{Slot:2,id:"datacenter:lto_tape",count:1}]}}',
    storage_array(17, 200, 4, "RAID6", [f"S{i}" for i in range(12)], 61, volume="arr6", lun=1),
    storage_array(17, 201, 4, "RAID5", [f"H{i}" for i in range(9)], 51, volume="arr5",
                  rebuild=[-1] * 10),
    "fill 11 200 5 11 202 5 minecraft:gray_concrete",
    "setblock 11 201 4 datacenter:noc_display[facing=north]",
    "fill 7 202 4 8 202 4 datacenter:fiber_cable[east=true,west=true]",
    "fill 1 202 4 6 202 4 datacenter:fiber_cable[east=true,west=true,down=true]",
    "setblock 0 202 4 datacenter:fiber_cable[east=true]",
    # access point for the Wireless Terminal shot
    "setblock 0 202 5 datacenter:cloud_gateway[facing=south]{lunMask:255}",
    "setblock 7 201 4 datacenter:san_console[facing=north]",
    # automation: Level Emitter and Stock Keeper on top of the machine room
    'setblock 13 202 4 datacenter:level_emitter[facing=north]{lunMask:255,amounts:[I;16000],'
    'filter:{Items:[{Slot:0b,id:"minecraft:clay_ball",count:1}]}}',
    'setblock 14 202 4 datacenter:stock_keeper[facing=north]{redstone:1,amounts:[I;64,256,32,16,0,0,0,0,0],'
    'filter:{Items:[{Slot:0b,id:"minecraft:chest",count:1},{Slot:1b,id:"minecraft:torch",count:1},'
    '{Slot:2b,id:"minecraft:iron_block",count:1},{Slot:3b,id:"minecraft:bookshelf",count:1}]}}',
    # cold aisle containment: Containment Panels over the aisle in front of the rack row
    "fill 1 202 3 6 202 3 datacenter:containment_panel",
    # customer contracts on the network, and a Pattern Provider feeding a barrel
    'setblock 10 201 4 datacenter:billing_console[facing=north]{Items:['
    '{Slot:0b,id:"datacenter:contract_business",count:1,components:{"datacenter:contract":{seconds:900,up:897,billed:56L,last:1000}}},'
    '{Slot:1b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:900,up:880,billed:6L,breaches:1,last:978}}},'
    '{Slot:4b,id:"datacenter:contract_enterprise",count:1}]}',
    'setblock 15 202 4 datacenter:pattern_provider[facing=east]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,'
    'components:{"datacenter:pattern":{inputs:[{id:"minecraft:gravel",count:4}],fluids:[{id:"minecraft:water",amount:1000}],'
    'outputs:[{id:"minecraft:clay_ball",count:4},{id:"minecraft:flint",count:1}]}}},'
    '{Slot:1b,id:"datacenter:processing_pattern",count:1,components:{"datacenter:pattern":{inputs:[{id:"minecraft:cobblestone",count:1}],'
    'fluids:[{id:"minecraft:lava",amount:250}],outputs:[{id:"minecraft:obsidian",count:1}]}}}]}',
    "setblock 16 202 4 minecraft:barrel[facing=north]",
    # DataCoin: a Crypto Console at the end of the cable, with a player's wallet
    'setblock 17 201 4 datacenter:crypto_console[facing=north]{Items:[{Slot:0b,id:"datacenter:wallet",count:1,'
    'components:{"datacenter:wallet":{owner:[I;1,2,3,4],owner_name:"ZetrixPT",balance:42500L}}}]}',
    "kill @e[type=item]",
]
# production hall behind the camera of the front shots: a row of machines (facing south) and two multiblocks
Q = '"datacenter:chip_quality":85'
row = [
    ("crusher", {0: ("datacenter:raw_tin", 64)}),
    ("alloy_furnace", {0: ("minecraft:copper_ingot", 48), 1: ("datacenter:tin_ingot", 16)}),
    ("metal_press", {0: ("datacenter:steel_ingot", 64)}),
    ("wiremill", {0: ("minecraft:copper_ingot", 64)}),
    ("assembler", {0: ("datacenter:aluminum_plate", 48), 1: ("datacenter:copper_plate", 16)}),
    ("chemical_reactor", {0: ("datacenter:sulfur_dust", 64), 1: ("minecraft:glass_bottle", 16)}),
    ("wafer_saw", {0: ("datacenter:silicon_boule", 16)}),
    ("chip_tester", {0: ("datacenter:cpu_package", 16, Q)}),
]
refill = []
for i, (block, slots) in enumerate(row):
    x = -4 + i
    refill += [f"setblock {x} 200 -5 minecraft:air", machine(x, 200, -5, block, slots, facing="south", energy=20000)]
    lines += [f"setblock {x} 200 -6 datacenter:creative_power"]
lines += refill
write("dcshow/data/dcshow/function/refill.mcfunction", refill)
lines += [
    'setblock 4 200 -5 datacenter:combustion_generator[facing=south]{fuel:{Size:1,Items:[{Slot:0,id:"minecraft:coal_block",count:64}]}}',
    "setblock 5 200 -5 datacenter:battery_bank[facing=south]{energy:1500000}",
    "fill -4 201 -5 5 201 -5 datacenter:power_cable",
    # arc furnace, controller facing south at (8,201,-5), structure behind it (towards -z)
    "fill 7 200 -7 9 202 -5 datacenter:heatproof_casing",
    "setblock 8 201 -6 minecraft:air",
    "fill 7 202 -6 9 202 -6 datacenter:graphite_electrode",
    machine(8, 201, -5, "arc_furnace_controller", {0: ("datacenter:quartz_dust", 64), 1: ("datacenter:coal_dust", 64)},
            facing="south", energy=160000),
    "setblock 8 200 -2 datacenter:battery_bank[facing=south]{energy:2000000}",
    "setblock 8 200 -3 datacenter:power_cable",
    "setblock 8 200 -4 datacenter:power_cable",
    "setblock 8 201 -4 datacenter:power_cable",
    # lithography cleanroom 5x4x5, controller facing south at (14,201,-5)
    "fill 12 200 -9 16 203 -5 datacenter:cleanroom_casing",
    "fill 13 201 -8 15 202 -6 minecraft:air",
    "fill 13 203 -8 15 203 -6 datacenter:hepa_filter",
    "setblock 14 201 -7 datacenter:euv_lens",
    "fill 12 201 -8 12 202 -6 datacenter:cleanroom_glass",
    "fill 16 201 -8 16 202 -6 datacenter:cleanroom_glass",
    "setblock 13 202 -5 datacenter:cleanroom_glass",
    "setblock 15 202 -5 datacenter:cleanroom_glass",
    "setblock 12 201 -5 minecraft:iron_door[facing=south,half=lower]",
    "setblock 12 202 -5 minecraft:iron_door[facing=south,half=upper]",
    machine(14, 201, -5, "lithography_controller", {0: ("datacenter:silicon_wafer", 32), 1: ("datacenter:photoresist", 32),
                                                    2: ("datacenter:photomask_cpu", 1)}, facing="south", energy=160000),
    "setblock 14 200 -2 datacenter:battery_bank[facing=south]{energy:2000000}",
    "setblock 14 200 -3 datacenter:power_cable",
    "setblock 14 200 -4 datacenter:power_cable",
    "setblock 14 201 -4 datacenter:power_cable",
]
write("dcshow/data/dcshow/function/load.mcfunction", lines)
print("scenes written")


# ------------------------------------------------------------------ dcperf (big network: ms per tick)
# 128 racks (1024 servers, 2048 drives full of items) on one cable line, an import/export loop and a big crafting
# job. /tick sprint logs "ms per tick": first on the bare world, then with the network running.
PERF_X = 64
perf_srv = [server(cpus=["cpu_pro", "cpu_pro"], rams=["ram_64gb_ecc"] * 4, drives=["Nb", "Na"], gpu="gpu_basic")] * 8
perf_build = [
    "gamerule doDaylightCycle false",
    "setblock 0 100 0 datacenter:creative_power",
    "setblock 1 100 0 datacenter:controller{craftMask:255,miningShare:1}",
    f"fill 2 100 0 {PERF_X + 1} 100 0 datacenter:fiber_cable",
]
for i in range(PERF_X):
    perf_build += rack(2 + i, 100, -1, perf_srv, facing="north")
    perf_build += rack(2 + i, 100, 1, perf_srv, facing="south")
perf_build += [
    # items flow in and out all the time: an import module empties a chest that an export module fills back
    "setblock 1 100 1 datacenter:fiber_cable",
    "setblock 1 100 2 datacenter:import_bus[facing=south]{lunMask:255}",
    "setblock 1 100 3 minecraft:chest",
    "setblock 0 100 1 datacenter:export_bus[facing=south]{lunMask:255,filter:{Items:[{Slot:0b,id:\"minecraft:cobblestone\",count:1}]}}",
    "setblock 0 100 2 minecraft:hopper[facing=east]",
    "setblock 4 101 0 datacenter:noc_display[facing=north]",
    "datacenter craft 1 100 0 minecraft:stick 4096",
    "say DCPERF_BUILT",
    "schedule function dcperf:loaded 400t",
]
write("dcperf/pack.mcmeta", ['{"pack": {"pack_format": 48, "description": "Datacenter performance test"}}'])
write("dcperf/data/minecraft/tags/function/load.json", ['{"values": ["dcperf:load"]}'])
write("dcperf/data/dcperf/function/load.mcfunction", [
    "forceload add -16 -16 80 16",
    "schedule function dcperf:bare 200t",
])
write("dcperf/data/dcperf/function/bare.mcfunction", [
    "say DCPERF_BARE",
    "tick sprint 1200",
    "schedule function dcperf:build 1300t",
])
write("dcperf/data/dcperf/function/build.mcfunction", perf_build)
write("dcperf/data/dcperf/function/loaded.mcfunction", [
    "execute if block 1 100 0 datacenter:controller[active=true] run say DCPERF_ONLINE",
    "execute if block 3 100 -1 datacenter:server_rack run say DCPERF_RACKS_PLACED",
    "say DCPERF_LOADED",
    "tick sprint 1200",
    "schedule function dcperf:done 1300t",
])
write("dcperf/data/dcperf/function/done.mcfunction", ["say DCPERF_DONE"])
