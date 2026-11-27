gamerule doDaylightCycle false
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
fill 18 200 -10 18 206 8 minecraft:gray_concrete
setblock 1 200 4 datacenter:server_rack[facing=north,half=lower,open=false]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:diamond"},count:4200L},{item:{id:"minecraft:iron_ingot"},count:3000L},{item:{id:"minecraft:gold_ingot"},count:900L}]}},{Slot:1,id:"datacenter:hdd_drive",count:1},{Slot:2,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:glass"},count:1500L},{item:{id:"minecraft:stone"},count:6400L},{item:{id:"minecraft:sand"},count:2200L}]}},{Slot:3,id:"datacenter:hdd_drive",count:1},{Slot:4,id:"datacenter:hdd_drive",count:1},{Slot:5,id:"datacenter:hdd_drive",count:1},{Slot:6,id:"datacenter:hdd_drive",count:1},{Slot:7,id:"datacenter:hdd_drive",count:1}]}}
setblock 1 201 4 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 2 200 4 datacenter:server_rack[facing=north,half=lower,open=false]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:ssd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:redstone"},count:12000L},{item:{id:"minecraft:coal"},count:8000L},{item:{id:"minecraft:oak_log"},count:5000L},{item:{id:"minecraft:cobblestone"},count:6400L}]}},{Slot:1,id:"datacenter:ssd_drive",count:1},{Slot:2,id:"datacenter:ssd_drive",count:1},{Slot:3,id:"datacenter:ssd_drive",count:1},{Slot:4,id:"datacenter:ssd_drive",count:1},{Slot:5,id:"datacenter:ssd_drive",count:1}]}}
setblock 2 201 4 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 3 200 4 datacenter:server_rack[facing=north,half=lower,open=true]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:nvme_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:netherite_ingot"},count:64L},{item:{id:"minecraft:ender_pearl"},count:512L},{item:{id:"minecraft:blaze_rod"},count:900L},{item:{id:"minecraft:obsidian"},count:2048L},{item:{id:"minecraft:amethyst_shard"},count:1337L}]}},{Slot:1,id:"datacenter:nvme_drive",count:1},{Slot:2,id:"datacenter:ssd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:emerald"},count:640L},{item:{id:"minecraft:lapis_lazuli"},count:2300L},{item:{id:"minecraft:quartz"},count:3100L},{item:{id:"minecraft:copper_ingot"},count:4800L}]}},{Slot:3,id:"datacenter:ssd_drive",count:1},{Slot:4,id:"datacenter:hdd_drive",count:1},{Slot:5,id:"datacenter:hdd_drive",count:1}]}}
setblock 3 201 4 datacenter:server_rack[facing=north,half=upper,open=true]
setblock 4 200 4 datacenter:server_rack[facing=north,half=lower,open=false]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:hdd_drive",count:1},{Slot:1,id:"datacenter:hdd_drive",count:1},{Slot:2,id:"datacenter:hdd_drive",count:1},{Slot:3,id:"datacenter:hdd_drive",count:1},{Slot:6,id:"datacenter:ssd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:wheat"},count:3500L},{item:{id:"minecraft:bread"},count:700L},{item:{id:"minecraft:cooked_beef"},count:420L},{item:{id:"minecraft:apple"},count:256L}]}},{Slot:7,id:"datacenter:ssd_drive",count:1}]}}
setblock 4 201 4 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 5 200 4 datacenter:server_rack[facing=north,half=lower,open=false]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:ssd_drive",count:1},{Slot:1,id:"datacenter:ssd_drive",count:1},{Slot:2,id:"datacenter:ssd_drive",count:1},{Slot:3,id:"datacenter:ssd_drive",count:1},{Slot:4,id:"datacenter:ssd_drive",count:1},{Slot:5,id:"datacenter:ssd_drive",count:1},{Slot:6,id:"datacenter:ssd_drive",count:1},{Slot:7,id:"datacenter:ssd_drive",count:1}]}}
setblock 5 201 4 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 6 200 4 datacenter:server_rack[facing=north,half=lower,open=false]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:nvme_drive",count:1},{Slot:1,id:"datacenter:nvme_drive",count:1},{Slot:2,id:"datacenter:nvme_drive",count:1},{Slot:3,id:"datacenter:nvme_drive",count:1},{Slot:4,id:"datacenter:nvme_drive",count:1},{Slot:5,id:"datacenter:nvme_drive",count:1},{Slot:6,id:"datacenter:nvme_drive",count:1},{Slot:7,id:"datacenter:nvme_drive",count:1}]}}
setblock 6 201 4 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 1 200 5 datacenter:cooling_fan[facing=south]
setblock 1 201 5 datacenter:cooling_fan[facing=south]
setblock 2 200 5 datacenter:cooling_fan[facing=south]
setblock 2 201 5 datacenter:cooling_fan[facing=south]
setblock 3 200 5 datacenter:cooling_fan[facing=south]
setblock 3 201 5 datacenter:cooling_fan[facing=south]
setblock 4 200 5 datacenter:cooling_fan[facing=south]
setblock 4 201 5 datacenter:cooling_fan[facing=south]
setblock 5 200 5 datacenter:cooling_fan[facing=south]
setblock 5 201 5 datacenter:cooling_fan[facing=south]
setblock 7 200 4 datacenter:fiber_cable[east=true,west=true]
setblock 8 200 4 datacenter:terminal[facing=north]
setblock 9 200 4 datacenter:controller
setblock 10 200 4 datacenter:creative_power
setblock 9 201 4 datacenter:fiber_cable[up=true,down=true]
setblock 9 202 4 datacenter:fiber_cable[down=true,west=true]
fill 7 202 4 8 202 4 datacenter:fiber_cable[east=true,west=true]
fill 1 202 4 6 202 4 datacenter:fiber_cable[east=true,west=true,down=true]
setblock 0 202 4 datacenter:fiber_cable[east=true]
kill @e[type=item]
