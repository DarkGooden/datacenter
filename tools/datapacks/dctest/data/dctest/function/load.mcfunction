forceload add 0 0
scoreboard objectives add dc dummy
setblock 0 100 0 datacenter:creative_power
setblock 1 100 0 datacenter:controller
setblock 3 100 0 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server",count:1},{Slot:1,id:"datacenter:server",count:1},{Slot:2,id:"datacenter:server",count:1},{Slot:3,id:"datacenter:server",count:1},{Slot:4,id:"datacenter:server",count:1}]},parts:[{Size:9,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:8,id:"datacenter:gpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:6,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:oak_log"},count:16L}]}},{Slot:7,id:"datacenter:nvme_drive",count:1}],overclock:0b,raid:0b},{Size:9,Items:[{Slot:0,id:"datacenter:cpu_pro",count:1},{Slot:2,id:"datacenter:ram_64gb_ecc",count:1},{Slot:6,id:"datacenter:nvme_drive",count:1}],overclock:0b,raid:0b},{Size:9,Items:[{Slot:6,id:"datacenter:nvme_drive",count:1}],overclock:0b,raid:0b},{Size:9,Items:[{Slot:0,id:"datacenter:cpu_pro",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1}],overclock:1b,raid:0b},{Size:9,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:6,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:oak_log"},count:16L}]}},{Slot:7,id:"datacenter:hdd_drive",count:1}],overclock:0b,raid:1b},{Size:9,Items:[]},{Size:9,Items:[]},{Size:9,Items:[]}]}
setblock 3 101 0 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 4 100 0 datacenter:terminal
setblock 5 100 0 datacenter:noc_display[facing=north]
setblock 2 100 0 datacenter:fiber_cable
setblock 1 100 1 datacenter:fiber_cable
setblock 1 100 2 datacenter:fiber_cable
setblock 3 100 2 minecraft:chest{Items:[{Slot:0b,id:"minecraft:cobblestone",count:20},{Slot:1b,id:"minecraft:raw_iron",count:8},{Slot:2b,id:"minecraft:coal",count:8}]}
setblock 2 100 2 datacenter:import_bus[facing=east]
setblock -1 100 2 minecraft:chest
setblock 0 100 2 datacenter:export_bus[facing=west]{filter:{Items:[{Slot:0b,id:"minecraft:cobblestone",count:1}]}}
setblock 1 100 3 datacenter:machine_interface
setblock 1 100 4 minecraft:furnace
setblock 0 100 3 minecraft:blast_furnace
setblock 6 100 0 datacenter:tape_library{tapes:{Size:6,Items:[{Slot:0,id:"datacenter:lto_tape",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:clay_ball"},count:64L}]}}]}}
setblock 7 100 0 datacenter:storage_array[facing=north]{bays:{Size:12,Items:[{Slot:0,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;7,1,2,3],role:0,level:2}}},{Slot:1,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;7,1,2,3],role:1,level:2}}},{Slot:2,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;7,1,2,3],role:2,level:2}}},{Slot:4,id:"datacenter:hdd_drive",count:1}]},level:"RAID5",arrayId:[I;7,1,2,3],members:4,memberCapacity:8192L,memberTypes:32,rebuild:[I;-1,-1,-1,-1],volume:[{item:{id:"minecraft:bone"},count:64L},{item:{id:"minecraft:string"},count:200L}]}
setblock 8 100 0 datacenter:storage_array[facing=north]{bays:{Size:12,Items:[{Slot:0,id:"datacenter:ssd_drive",count:1},{Slot:1,id:"datacenter:ssd_drive",count:1},{Slot:2,id:"datacenter:ssd_drive",count:1}]},level:"RAID0"}
say DCTEST_PLACED
schedule function dctest:craft 60t
schedule function dctest:smelt 160t
schedule function dctest:check 760t
