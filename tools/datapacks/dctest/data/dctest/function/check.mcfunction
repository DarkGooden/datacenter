execute if block 1 100 0 datacenter:controller[active=true] run say DCTEST_CONTROLLER_ACTIVE
execute if block 1 100 0 datacenter:controller[active=false] run say DCTEST_CONTROLLER_INACTIVE
execute store result score #t dc run data get block 3 100 0 temperature 1
execute if score #t dc matches 30.. run say DCTEST_RACK_HEATING
execute if score #t dc matches ..29 run say DCTEST_RACK_COLD
execute if data block 3 100 0 parts[0].Items[{Slot:0,id:"datacenter:cpu_basic"}] run say DCTEST_SERVER_PARTS_SAVED
execute if data block 3 100 0 parts[0].Items[{Slot:10}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_CRAFTED_CHEST
execute unless data block 3 100 0 parts[0].Items[{Slot:10}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_NO_CHEST
execute if block 3 101 0 datacenter:server_rack[half=upper] run say DCTEST_RACK_UPPER
execute unless data block 3 100 2 Items[0] run say DCTEST_IMPORT_OK
execute if data block 3 100 0 parts[4].Items[{Slot:11}].components."datacenter:drive_contents"[{item:{id:"minecraft:oak_log"}}] run say DCTEST_RAID_MIRROR
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:clay"}}] run say DCTEST_TAPE_READ
execute if data block 6 100 0 tapes.Items[0].components."datacenter:drive_contents"[{item:{id:"minecraft:clay_ball"},count:56L}] run say DCTEST_TAPE_CONSUMED
execute if data block -1 100 2 Items[{id:"minecraft:cobblestone"}] run say DCTEST_EXPORT_OK
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:iron_ingot"}}] run say DCTEST_SMELTED_IRON
execute unless data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:iron_ingot"}}] run say DCTEST_NO_IRON
execute if data block 7 100 0 bays.Items[{Slot:4}].components."datacenter:array_member"{role:3} run say DCTEST_ARRAY_SPARE_TAKEN
execute if data block 7 100 0 {rebuild:[I;-1,-1,-1,-1]} run say DCTEST_ARRAY_REBUILT
execute if data block 7 100 0 volume[{item:{id:"minecraft:string"},count:197L}] run say DCTEST_ARRAY_READ
execute if data block 8 100 0 {members:3} run say DCTEST_ARRAY_INIT
execute if data block 8 100 0 bays.Items[{Slot:2}].components."datacenter:array_member"{role:2} run say DCTEST_ARRAY_STAMPED
execute if data block 22 100 0 items.Items[{Slot:1,id:"datacenter:tin_dust"}] run say DCTEST_CRUSHER_OK
execute store result score #b dc run data get block 21 100 1 energy 1
execute if score #b dc matches 1.. run say DCTEST_BATTERY_CHARGED
execute store result score #b dc run data get block 67 100 21 energy 1
execute store result score #e dc run data get block 68 100 20 energy 1
execute if score #b dc matches 1.. if score #e dc matches ..199999 run say DCTEST_BATTERY_BEFORE_CONTROLLER_FULL
execute if data block 26 100 0 items.Items[{Slot:3,id:"datacenter:bronze_ingot",count:4}] run say DCTEST_ALLOY_OK
execute if data block 24 100 0 items.Items[{Slot:1}] run say DCTEST_BINNING_OK
execute if data block 30 101 0 items.Items[{Slot:3,id:"datacenter:metallurgical_silicon"}] run say DCTEST_ARC_OK
execute if data block 38 101 0 items.Items[{Slot:3,id:"datacenter:exposed_wafer_cpu",components:{"datacenter:chip_quality":85}}] run say DCTEST_LITHO_OK
execute if data block 38 101 0 items.Items[{Slot:2,components:{"minecraft:damage":1}}] run say DCTEST_MASK_WORN
execute if data block 34 101 0 items.Items[{Slot:0,count:8}] run say DCTEST_PULLER_IDLE
execute store result score #c dc run data get block 46 100 0 temperature 1
execute if score #c dc matches ..29 run say DCTEST_CHILLER_OK
execute if data block 44 100 3 fuel.Items[{Slot:0,count:16}] run say DCTEST_BACKUP_IDLE
execute store result score #i dc run data get block 50 100 14 temperature 1
execute if score #i dc matches ..29 run say DCTEST_IMMERSION_OK
execute store result score #w dc run data get block 61 100 0 temperature 1
execute if score #w dc matches ..29 run say DCTEST_TOWER_OK
execute if block 55 101 0 datacenter:cooling_tower_controller[active=true] run say DCTEST_TOWER_FORMED
execute if data block 25 100 1 items.Items[{Slot:1,id:"datacenter:cpu_die",count:8,components:{"datacenter:chip_quality":85}}] run say DCTEST_QUALITY_STACKS
execute if data block 9 100 0 volume[{item:{id:"minecraft:string"},count:200L}] run say DCTEST_LUN_ISOLATED
execute if data block 3 100 0 parts[5].Items[{Slot:21,components:{"datacenter:installed_os":"storage"}}] run say DCTEST_OS_INSTALLED
execute if data block 3 100 0 parts[6].Items[{Slot:10}].components."datacenter:drive_contents"[{item:{id:"minecraft:clay_ball"},count:64L}] run say DCTEST_COMPUTE_NODE_PRIVATE
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"datacenter:copper_dust"}}] run say DCTEST_MACHINE_CRAFT
execute if data block 7 100 0 volume[{item:{id:"datacenter:copper_dust"}}] run say DCTEST_MACHINE_CRAFT
execute if data block 8 100 0 volume[{item:{id:"datacenter:copper_dust"}}] run say DCTEST_MACHINE_CRAFT
execute store result score #f dc run data get block 1 100 0 facility
execute if score #f dc matches 1.. run say DCTEST_PUE_FACILITY
execute if data block 40 100 10 {recirculating:1b} run say DCTEST_RECIRCULATION
execute if data block 40 100 9 {recirculating:0b} run say DCTEST_NO_RECIRCULATION_FRONT
execute in minecraft:the_nether store result score #c dc run datacenter cloud 0 64 0
execute if score #c dc matches 1 run say DCTEST_CLOUD_REACHABLE
execute if data block 3 100 1 Items[{id:"datacenter:server_2u"}] run say DCTEST_NESTED_REFUSED
execute unless data block 3 100 1 Items[{id:"datacenter:server_2u"}] run say DCTEST_NESTED_STORED
execute unless data block 3 100 1 Items[{id:"minecraft:sugar_cane"}] run say DCTEST_NAMED_IMPORTED
scoreboard players set #s dc 0
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:sugar"}}] run scoreboard players set #s dc 1
execute if data block 7 100 0 volume[{item:{id:"minecraft:sugar"}}] run scoreboard players set #s dc 1
execute if data block 8 100 0 volume[{item:{id:"minecraft:sugar"}}] run scoreboard players set #s dc 1
execute if data block 9 100 0 volume[{item:{id:"minecraft:sugar"}}] run scoreboard players set #s dc 1
execute if score #s dc matches 0 run say DCTEST_SPECIAL_KEPT
execute if score #s dc matches 1 run say DCTEST_SPECIAL_CONSUMED
execute if data block 1 100 0 jobs[{target:{id:"minecraft:diamond_block"}}] run say DCTEST_WAITING_JOB_KEPT
execute unless data block 1 100 0 jobs[{target:{id:"minecraft:emerald_block"}}] run say DCTEST_STALL_DROPPED
execute if data block 1 100 0 jobs[{target:{id:"minecraft:emerald_block"}}] run say DCTEST_STALL_KEPT
execute if data block 1 100 0 cloudChunks[0] run say DCTEST_CLOUD_CHUNKS
execute unless data block 11 101 0 Items[0] run say DCTEST_PORT_INSERT
execute if data block 11 99 0 Items[{id:"minecraft:feather"}] run say DCTEST_PORT_EXTRACT
execute if data block 13 100 0 Items[{id:"minecraft:bone",count:5}] run say DCTEST_EXPORT_KEEP
execute if data block 12 100 2 Items[{id:"minecraft:spruce_planks",count:4}] unless data block 12 100 2 Items[{id:"minecraft:stick"}] run say DCTEST_IMPORT_BLACKLIST_TAG
execute if data block 1 100 0 jobs[{target:{id:"minecraft:diamond_block"}}] run datacenter cancel 1 100 0 1
execute unless data block 1 100 0 jobs[{target:{id:"minecraft:diamond_block"}}] run say DCTEST_JOB_CANCELLED
execute if data block 30 100 10 {ownerName:"Ana"} if data block 30 100 10 members[{name:"Rui"}] run say DCTEST_OWNER_SAVED
datacenter members 30 100 10 remove rui
execute if data block 30 100 10 {ownerName:"Ana"} unless data block 30 100 10 members[{name:"Rui"}] run say DCTEST_MEMBER_REMOVED
datacenter owner 30 100 10 none
execute unless data block 30 100 10 owner run say DCTEST_OWNER_CLEARED
execute if block 7 101 0 datacenter:level_emitter[powered=true] run say DCTEST_EMITTER_ON
execute if block 8 101 0 datacenter:level_emitter[powered=false] run say DCTEST_EMITTER_BELOW_OFF
execute if block 8 101 0 datacenter:level_emitter[powered=true] run say DCTEST_EMITTER_WRONG
execute unless data block 10 102 0 Items[0] run say DCTEST_REDSTONE_PAUSED
scoreboard players set #k dc 0
execute if data block 1 100 0 jobs[{target:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1
execute if data block 7 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1
execute if data block 8 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1
execute if data block 9 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1
execute if data block 10 100 0 volume[{item:{id:"minecraft:oak_button"}}] run scoreboard players set #k dc 1
execute if score #k dc matches 1 run say DCTEST_STOCK_KEPT
execute if data block 8 101 2 Items[{id:"minecraft:bone",count:3}] run say DCTEST_REDSTONE_LOW_RUNS
execute if block 7 103 0 minecraft:cauldron if block 9 103 0 minecraft:cauldron run say DCTEST_FLUID_IMPORTED
execute if block 8 103 0 minecraft:water_cauldron[level=3] run say DCTEST_FLUID_EXPORTED
scoreboard players set #w dc 0
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1
execute if data block 7 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1
execute if data block 8 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1
execute if data block 9 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1
execute if data block 10 100 0 volume[{item:{id:"datacenter:fluid_drop"}}] run scoreboard players set #w dc 1
execute if score #w dc matches 1 run say DCTEST_FLUID_STORED
execute if data block 44 100 10 {containment:3} run say DCTEST_CONTAINMENT
execute if data block 2 100 -1 Items[{Slot:0b,components:{"datacenter:contract":{billed:2L}}}] unless data block 2 100 -1 Items[{Slot:0b,components:{"datacenter:contract":{cancelled:1b}}}] run say DCTEST_CONTRACT_PAID
execute if data block 2 100 -1 Items[{Slot:1b,components:{"datacenter:contract":{billed:1L,breaches:3,cancelled:1b}}}] run say DCTEST_CONTRACT_CANCELLED
scoreboard players set #g dc 0
execute if data block 3 100 0 parts[].Items[].components."datacenter:drive_contents"[{item:{id:"minecraft:gravel"}}] run scoreboard players set #g dc 1
execute if data block 7 100 0 volume[{item:{id:"minecraft:gravel"}}] run scoreboard players set #g dc 1
execute if data block 8 100 0 volume[{item:{id:"minecraft:gravel"}}] run scoreboard players set #g dc 1
execute if data block 9 100 0 volume[{item:{id:"minecraft:gravel"}}] run scoreboard players set #g dc 1
execute if data block 10 100 0 volume[{item:{id:"minecraft:gravel"}}] run scoreboard players set #g dc 1
execute if score #g dc matches 1 unless data block 2 100 -3 Items[0] run say DCTEST_PATTERN_COLLECTED
execute store result score #c dc run datacenter crypto 3 100 -1 balance
execute if score #c dc matches 9001.. run say DCTEST_CRYPTO_MINED
datacenter crypto 3 100 -1 share 0
schedule function dctest:late 200t
