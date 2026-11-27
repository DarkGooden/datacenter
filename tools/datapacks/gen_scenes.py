"""Writes the rack-heavy mcfunctions of the dctest and dcshow datapacks.

Rack NBT (lower half): servers = ItemStackHandler with 8 server chassis, parts = 8 handlers of
[CPU, CPU, RAM, RAM, RAM, RAM, drive, drive] plus an overclock flag.
Run from the project root:  python tools/datapacks/gen_scenes.py
"""
import os

HERE = os.path.dirname(os.path.abspath(__file__))

CONTENTS = {
    "a": [("diamond", 4200), ("iron_ingot", 3000), ("gold_ingot", 900)],
    "b": [("redstone", 12000), ("coal", 8000), ("oak_log", 5000), ("cobblestone", 6400)],
    "c": [("emerald", 640), ("lapis_lazuli", 2300), ("quartz", 3100), ("copper_ingot", 4800)],
    "d": [("glass", 1500), ("stone", 6400), ("sand", 2200)],
    "e": [("netherite_ingot", 64), ("ender_pearl", 512), ("blaze_rod", 900), ("obsidian", 2048), ("amethyst_shard", 1337)],
    "f": [("wheat", 3500), ("bread", 700), ("cooked_beef", 420), ("apple", 256)],
    "logs": [("oak_log", 16)],
}
DRIVE = {"H": "hdd_drive", "S": "ssd_drive", "N": "nvme_drive"}


def item(slot, name, contents=None):
    s = f'{{Slot:{slot},id:"datacenter:{name}",count:1'
    if contents:
        entries = ",".join(f'{{item:{{id:"minecraft:{i}"}},count:{n}L}}' for i, n in CONTENTS[contents])
        s += f',components:{{"datacenter:drive_contents":[{entries}]}}'
    return s + "}"


def server(cpus=(), rams=(), drives=(), oc=False):
    """drives: codes like 'H', 'Sa' (tier letter + optional contents key) or 'Hlogs'."""
    items = [item(i, c) for i, c in enumerate(cpus)]
    items += [item(2 + i, r) for i, r in enumerate(rams)]
    items += [item(6 + i, DRIVE[d[0]], d[1:] or None) for i, d in enumerate(drives)]
    return f'{{Size:8,Items:[{",".join(items)}],overclock:{"1b" if oc else "0b"}}}'


def rack(x, y, z, servers, open_=False, facing="north"):
    """servers: list of up to 8 server() strings or None for an empty slot."""
    chassis = ",".join(item(i, "server") for i, s in enumerate(servers) if s)
    parts = ",".join(s or "{Size:8,Items:[]}" for s in (list(servers) + [None] * 8)[:8])
    nbt = f'{{servers:{{Size:8,Items:[{chassis}]}},parts:[{parts}]}}'
    o = "true" if open_ else "false"
    return [f"setblock {x} {y} {z} datacenter:server_rack[facing={facing},half=lower,open={o}]{nbt}",
            f"setblock {x} {y + 1} {z} datacenter:server_rack[facing={facing},half=upper,open={o}]"]


def write(path, lines):
    with open(os.path.join(HERE, path), "w", newline="\n") as f:
        f.write("\n".join(lines) + "\n")


# ------------------------------------------------------------------ dctest (server smoke test)
basic = dict(cpus=["cpu_basic"], rams=["ram_16gb"])
test_rack = [
    server(**basic, drives=["Hlogs", "N"]),
    server(cpus=["cpu_pro"], rams=["ram_64gb_ecc"], drives=["N"]),
    server(drives=["N"]),  # no CPU / RAM: must not boot
    server(cpus=["cpu_extreme", "cpu_extreme"], rams=["ram_16gb"], oc=True),  # overclocked: heats the rack
]
write("dctest/data/dctest/function/load.mcfunction", [
    "forceload add 0 0",
    "scoreboard objectives add dc dummy",
    "setblock 0 100 0 datacenter:creative_power",
    "setblock 1 100 0 datacenter:controller",
    *rack(3, 100, 0, test_rack),
    "setblock 4 100 0 datacenter:terminal",
    "setblock 5 100 0 datacenter:noc_display[facing=north]",
    "setblock 2 100 0 datacenter:fiber_cable",
    "say DCTEST_PLACED",
    "schedule function dctest:craft 60t",
    "schedule function dctest:check 300t",
])
write("dctest/data/dctest/function/craft.mcfunction", [
    "datacenter craft 1 100 0 minecraft:chest 1",
    "say DCTEST_CRAFT_REQUESTED",
])
write("dctest/data/dctest/function/check.mcfunction", [
    "execute if block 1 100 0 datacenter:controller[active=true] run say DCTEST_CONTROLLER_ACTIVE",
    "execute if block 1 100 0 datacenter:controller[active=false] run say DCTEST_CONTROLLER_INACTIVE",
    "execute store result score #t dc run data get block 3 100 0 temperature 1",
    "execute if score #t dc matches 30.. run say DCTEST_RACK_HEATING",
    "execute if score #t dc matches ..29 run say DCTEST_RACK_COLD",
    'execute if data block 3 100 0 parts[0].Items[{Slot:0,id:"datacenter:cpu_basic"}] run say DCTEST_SERVER_PARTS_SAVED',
    'execute if data block 3 100 0 parts[0].Items[{Slot:6}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_CRAFTED_CHEST',
    'execute unless data block 3 100 0 parts[0].Items[{Slot:6}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_NO_CHEST',
    "execute if block 3 101 0 datacenter:server_rack[half=upper] run say DCTEST_RACK_UPPER",
    "say DCTEST_DONE",
])

# ------------------------------------------------------------------ dcshow (screenshot scene)
# heat per server: CPU 8n 0.006 + 2 RAM 0.002 + 2 HDD 0.012 = 0.020 -> 8 servers = 0.16 = passive + 2 coolers
std = dict(cpus=["cpu_basic"], rams=["ram_64gb", "ram_64gb"])
ecc = dict(cpus=["cpu_pro"], rams=["ram_64gb_ecc"] * 2)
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
for i, servers_ in enumerate(scene_racks):
    lines += rack(1 + i, 200, 4, servers_, open_=(i == 2))
# rear cooling (hot aisle) for every rack except the last one, which overheats on purpose
for x in range(1, 6):
    lines += [f"setblock {x} 200 5 datacenter:cooling_fan[facing=south]",
              f"setblock {x} 201 5 datacenter:cooling_fan[facing=south]"]
lines += [
    "setblock 7 200 4 datacenter:fiber_cable[east=true,west=true]",
    "setblock 8 200 4 datacenter:terminal[facing=north]",
    "setblock 9 200 4 datacenter:controller[facing=north]",
    "setblock 10 200 4 datacenter:creative_power[facing=north]",
    "setblock 9 201 4 datacenter:fiber_cable[up=true,down=true]",
    "setblock 9 202 4 datacenter:fiber_cable[down=true,west=true,east=true]",
    "setblock 10 202 4 datacenter:fiber_cable[west=true,east=true]",
    "setblock 11 202 4 datacenter:fiber_cable[west=true,down=true]",
    "fill 11 200 5 11 202 5 minecraft:gray_concrete",
    "setblock 11 201 4 datacenter:noc_display[facing=north]",
    "fill 7 202 4 8 202 4 datacenter:fiber_cable[east=true,west=true]",
    "fill 1 202 4 6 202 4 datacenter:fiber_cable[east=true,west=true,down=true]",
    "setblock 0 202 4 datacenter:fiber_cable[east=true]",
    "kill @e[type=item]",
]
write("dcshow/data/dcshow/function/load.mcfunction", lines)
print("scenes written")
