execute if block 1 100 0 datacenter:controller[active=true] run say DCTEST_CONTROLLER_ACTIVE
execute if block 1 100 0 datacenter:controller[active=false] run say DCTEST_CONTROLLER_INACTIVE
execute store result score #t dc run data get block 3 100 0 temperature 1
execute if score #t dc matches 30.. run say DCTEST_RACK_HEATING
execute if score #t dc matches ..29 run say DCTEST_RACK_COLD
execute if data block 3 100 0 parts[0].Items[{Slot:0,id:"datacenter:cpu_basic"}] run say DCTEST_SERVER_PARTS_SAVED
execute if data block 3 100 0 parts[0].Items[{Slot:6}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_CRAFTED_CHEST
execute unless data block 3 100 0 parts[0].Items[{Slot:6}].components."datacenter:drive_contents"[{item:{id:"minecraft:chest"}}] run say DCTEST_NO_CHEST
execute if block 3 101 0 datacenter:server_rack[half=upper] run say DCTEST_RACK_UPPER
execute unless data block 3 100 2 Items[0] run say DCTEST_IMPORT_OK
execute if data block 3 100 0 parts[4].Items[{Slot:7}].components."datacenter:drive_contents"[{item:{id:"minecraft:oak_log"}}] run say DCTEST_RAID_MIRROR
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
say DCTEST_DONE
