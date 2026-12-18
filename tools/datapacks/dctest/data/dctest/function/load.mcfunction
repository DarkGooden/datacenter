forceload add 0 -8 72 24
scoreboard objectives add dc dummy
setblock 0 100 0 datacenter:creative_power
setblock 1 100 0 datacenter:controller{craftMask:127,jobs:[{target:{id:"minecraft:diamond_block",count:1},amount:1L,total:1,done:0,dispatched:0,steps:[{recipe:"minecraft:diamond_block",runs:1}]},{target:{id:"minecraft:emerald_block",count:1},amount:1L,total:1,done:0,dispatched:0,idle:5990,steps:[{recipe:"minecraft:emerald_block",runs:1}]}]}
setblock 3 100 0 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server_2u",count:1},{Slot:1,id:"datacenter:server_2u",count:1},{Slot:2,id:"datacenter:server_2u",count:1},{Slot:3,id:"datacenter:server_2u",count:1},{Slot:4,id:"datacenter:server_2u",count:1},{Slot:5,id:"datacenter:server_1u",count:1},{Slot:6,id:"datacenter:server_4u",count:1}]},parts:[{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:18,id:"datacenter:gpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:10,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:oak_log"},count:16L}]}},{Slot:11,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[{Slot:0,id:"datacenter:cpu_pro",count:1},{Slot:2,id:"datacenter:ram_64gb_ecc",count:1},{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[{Slot:0,id:"datacenter:cpu_pro",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:1b,raid:0b,install:-1,lun:0},{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:10,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:oak_log"},count:16L}]}},{Slot:11,id:"datacenter:hdd_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:1b,install:-1,lun:0},{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1},{Slot:22,id:"datacenter:os_storage",count:1}],overclock:0b,raid:0b,install:0,lun:0},{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:10,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:clay_ball"},count:64L}]}},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"compute"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[]}]}
setblock 3 101 0 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 4 100 0 datacenter:terminal{lunMask:255}
setblock 5 100 0 datacenter:noc_display[facing=north]
setblock 2 100 0 datacenter:fiber_cable
setblock 1 100 1 datacenter:fiber_cable
setblock 1 100 2 datacenter:fiber_cable
setblock 3 100 2 minecraft:chest{Items:[{Slot:0b,id:"minecraft:cobblestone",count:20},{Slot:1b,id:"minecraft:raw_iron",count:8},{Slot:2b,id:"minecraft:coal",count:8},{Slot:3b,id:"minecraft:copper_ingot",count:4},{Slot:4b,id:"minecraft:sand",count:8}]}
setblock 2 100 2 datacenter:import_bus[facing=east]{lunMask:255}
setblock -1 100 2 minecraft:chest
setblock 3 100 1 minecraft:chest{Items:[{Slot:0b,id:"datacenter:server_2u",count:1,components:{"datacenter:server_parts":{parts:[{},{},{},{},{},{},{},{},{},{},{id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:dirt"},count:5L}]}}]}}},{Slot:1b,id:"minecraft:sugar_cane",count:4,components:{"minecraft:custom_name":'"Reserva"'}}]}
setblock 2 100 1 datacenter:import_bus[facing=east]{lunMask:255}
setblock 0 100 2 datacenter:export_bus[facing=west]{lunMask:255,filter:{Items:[{Slot:0b,id:"minecraft:cobblestone",count:1}]}}
setblock 1 100 3 datacenter:machine_interface
setblock 1 100 4 minecraft:furnace
setblock 0 100 3 minecraft:blast_furnace
setblock 2 100 3 datacenter:crusher[facing=north]{items:{Size:12,Items:[]},energy:20000}
setblock 8 100 1 datacenter:immersion_tank{coolant:8000,energy:20000}
setblock 40 100 10 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server_2u",count:1}]},parts:[{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]}]}
setblock 40 101 10 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 40 100 9 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server_2u",count:1}]},parts:[{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]}]}
setblock 40 101 9 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 1 100 -1 datacenter:cloud_gateway{lunMask:255}
execute in minecraft:the_nether run forceload add 0 0
execute in minecraft:the_nether run setblock 0 64 0 datacenter:cloud_terminal{gatewayDim:"minecraft:overworld",gatewayPos:[I;1,100,-1]}
setblock 6 100 0 datacenter:tape_library{lun:0,tapes:{Size:6,Items:[{Slot:0,id:"datacenter:lto_tape",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:clay_ball"},count:64L}]}}]}}
setblock 7 100 0 datacenter:storage_array[facing=north]{bays:{Size:12,Items:[{Slot:0,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;7,1,2,3],role:0,level:2}}},{Slot:1,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;7,1,2,3],role:1,level:2}}},{Slot:2,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;7,1,2,3],role:2,level:2}}},{Slot:4,id:"datacenter:hdd_drive",count:1}]},level:"RAID5",lun:0,arrayId:[I;7,1,2,3],members:4,memberCapacity:8192L,memberTypes:32,rebuild:[I;-1,-1,-1,-1],volume:[{item:{id:"minecraft:bone"},count:64L},{item:{id:"minecraft:string"},count:200L}]}
setblock 8 100 0 datacenter:storage_array[facing=north]{bays:{Size:12,Items:[{Slot:0,id:"datacenter:ssd_drive",count:1},{Slot:1,id:"datacenter:ssd_drive",count:1},{Slot:2,id:"datacenter:ssd_drive",count:1}]},level:"RAID0",lun:0}
setblock 9 100 0 datacenter:storage_array[facing=north]{bays:{Size:12,Items:[{Slot:0,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;9,1,2,3],role:0,level:1}}},{Slot:1,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;9,1,2,3],role:1,level:1}}}]},level:"RAID1",lun:7,arrayId:[I;9,1,2,3],members:2,memberCapacity:8192L,memberTypes:32,rebuild:[I;-1,-1],volume:[{item:{id:"minecraft:bone"},count:64L},{item:{id:"minecraft:string"},count:200L}]}
setblock 10 100 0 datacenter:storage_array[facing=north]{bays:{Size:12,Items:[{Slot:0,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;10,1,2,3],role:0,level:1}}},{Slot:1,id:"datacenter:hdd_drive",count:1,components:{"datacenter:array_member":{array:[I;10,1,2,3],role:1,level:1}}}]},level:"RAID1",lun:6,arrayId:[I;10,1,2,3],members:2,memberCapacity:8192L,memberTypes:32,rebuild:[I;-1,-1],volume:[{item:{id:"minecraft:feather"},count:32L}]}
setblock 11 100 0 datacenter:access_port{lunMask:64}
setblock 11 101 0 minecraft:hopper[facing=down]{Items:[{Slot:0b,id:"minecraft:flint",count:3}]}
setblock 11 99 0 minecraft:hopper[facing=down]
setblock 12 100 0 datacenter:export_bus[facing=east]{lunMask:255,amounts:[I;5,0,0,0,0,0,0,0,0],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}
setblock 13 100 0 minecraft:chest
setblock 12 100 1 datacenter:import_bus[facing=south]{lunMask:255,blacklist:1b,tagMode:1b,filter:{Items:[{Slot:0b,id:"minecraft:oak_planks",count:1}]}}
setblock 12 100 2 minecraft:chest{Items:[{Slot:0b,id:"minecraft:spruce_planks",count:4},{Slot:1b,id:"minecraft:stick",count:2}]}
setblock 30 100 10 datacenter:controller{owner:[I;1,2,3,4],ownerName:"Ana",members:[{id:[I;5,6,7,8],name:"Rui"}]}
setblock 20 100 0 datacenter:combustion_generator{energy:50000,fuel:{Size:1,Items:[{Slot:0,id:"minecraft:coal",count:16}]}}
setblock 21 100 0 datacenter:power_cable
setblock 22 100 0 datacenter:crusher[facing=north]{items:{Size:12,Items:[{Slot:0,id:"datacenter:raw_tin",count:4}]},energy:0}
setblock 21 100 1 datacenter:battery_bank
# a battery bank charges before a controller's big buffer is full (gridReserve)
setblock 66 100 20 datacenter:combustion_generator{energy:50000,fuel:{Size:1,Items:[{Slot:0,id:"minecraft:coal",count:16}]}}
setblock 67 100 20 datacenter:power_cable
setblock 68 100 20 datacenter:controller
setblock 67 100 21 datacenter:battery_bank
setblock 25 100 0 datacenter:creative_power
setblock 26 100 0 datacenter:alloy_furnace[facing=north]{items:{Size:12,Items:[{Slot:0,id:"minecraft:copper_ingot",count:3},{Slot:1,id:"datacenter:tin_ingot",count:1}]},energy:0}
setblock 25 100 1 datacenter:wafer_saw[facing=north]{items:{Size:12,Items:[{Slot:0,id:"datacenter:etched_wafer_cpu",count:2,components:{"datacenter:chip_quality":85}}]},energy:0}
setblock 24 100 0 datacenter:chip_tester[facing=north]{items:{Size:12,Items:[{Slot:0,id:"datacenter:cpu_package",count:4,components:{"datacenter:chip_quality":85}}]},energy:0}
fill 29 100 0 31 102 2 datacenter:heatproof_casing
setblock 30 101 1 minecraft:air
fill 29 102 1 31 102 1 datacenter:graphite_electrode
setblock 30 101 0 datacenter:arc_furnace_controller[facing=north]{items:{Size:12,Items:[{Slot:0,id:"datacenter:quartz_dust",count:2},{Slot:1,id:"datacenter:coal_dust",count:2}]},energy:0}
setblock 30 101 -1 datacenter:creative_power
fill 36 100 0 40 103 4 datacenter:cleanroom_casing
fill 37 101 1 39 102 3 minecraft:air
fill 37 103 1 39 103 3 datacenter:hepa_filter
setblock 38 101 2 datacenter:euv_lens
setblock 36 101 2 datacenter:cleanroom_glass
setblock 38 101 0 datacenter:lithography_controller[facing=north]{items:{Size:12,Items:[{Slot:0,id:"datacenter:silicon_wafer",count:1},{Slot:1,id:"datacenter:photoresist",count:1},{Slot:2,id:"datacenter:photomask_cpu",count:1}]},energy:0}
setblock 38 101 -1 datacenter:creative_power
setblock 34 101 0 datacenter:crystal_puller_controller[facing=north]{items:{Size:12,Items:[{Slot:0,id:"datacenter:polysilicon",count:8},{Slot:1,id:"minecraft:redstone",count:1}]},energy:0}
setblock 34 101 -1 datacenter:creative_power
setblock 44 100 0 datacenter:chiller{energy:50000,water:{Fluid:{id:"minecraft:water",amount:16000}}}
setblock 43 100 0 datacenter:creative_power
setblock 46 100 0 datacenter:storage_array{temperature:90.0d}
setblock 44 100 3 datacenter:combustion_generator{backup:1b,fuel:{Size:1,Items:[{Slot:0,id:"minecraft:coal",count:16}]}}
setblock 45 100 3 datacenter:battery_bank{energy:2000000}
setblock 50 100 14 datacenter:storage_array{temperature:90.0d}
setblock 51 100 14 datacenter:immersion_tank{coolant:8000,energy:10000}
fill 54 100 0 56 104 2 datacenter:tower_casing
fill 55 102 1 55 103 1 minecraft:air
setblock 55 101 1 minecraft:water
setblock 55 104 1 datacenter:tower_fan
setblock 55 101 0 datacenter:cooling_tower_controller[facing=north]{energy:40000}
setblock 55 101 -1 datacenter:creative_power
setblock 60 100 0 datacenter:chiller{energy:50000}
setblock 61 100 0 datacenter:storage_array{temperature:90.0d}
setblock 7 101 0 datacenter:level_emitter[facing=north]{lunMask:255,amounts:[I;100],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}
setblock 8 101 0 datacenter:level_emitter[facing=north]{lunMask:255,below:1b,amounts:[I;100],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}
setblock 9 101 0 datacenter:stock_keeper[facing=north]{amounts:[I;1,0,0,0,0,0,0,0,0],filter:{Items:[{Slot:0b,id:"minecraft:oak_button",count:1}]}}
setblock 10 101 0 datacenter:export_bus[facing=up]{lunMask:255,redstone:1,filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}
setblock 10 102 0 minecraft:chest
setblock 8 101 1 datacenter:export_bus[facing=south]{lunMask:255,redstone:2,amounts:[I;3,0,0,0,0,0,0,0,0],filter:{Items:[{Slot:0b,id:"minecraft:bone",count:1}]}}
setblock 8 101 2 minecraft:chest
setblock 7 102 0 datacenter:import_bus[facing=up]{lunMask:255}
setblock 7 103 0 minecraft:water_cauldron[level=3]
setblock 9 102 0 datacenter:import_bus[facing=up]{lunMask:255}
setblock 9 103 0 minecraft:water_cauldron[level=3]
setblock 8 102 0 datacenter:export_bus[facing=up]{lunMask:255,filter:{Items:[{Slot:0b,id:"minecraft:water_bucket",count:1}]}}
setblock 8 103 0 minecraft:cauldron
setblock 44 100 10 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server_2u",count:1}]},parts:[{Size:23,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"hypervisor"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]}]}
setblock 44 101 10 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 44 102 9 datacenter:containment_panel
setblock 44 102 11 datacenter:containment_panel
setblock 2 100 -1 datacenter:billing_console{Items:[{Slot:0b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:1190,up:1190}}},{Slot:1b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:1195,up:0,breaches:2}}}]}
setblock 2 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,components:{"datacenter:pattern":{inputs:[{id:"minecraft:sand",count:2}],outputs:[{id:"minecraft:gravel",count:1}]}}}]}
setblock 2 100 -3 minecraft:chest
setblock 3 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,components:{"datacenter:pattern":{fluids:[{id:"minecraft:water",amount:1000}],outputs:[{id:"minecraft:ice",count:1}]}}}]}
setblock 3 100 -3 minecraft:cauldron
setblock 4 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,components:{"datacenter:pattern":{fluids:[{id:"minecraft:water",amount:1000}],fluid_outputs:[{id:"minecraft:lava",amount:1000}]}}}]}
setblock 4 100 -3 minecraft:cauldron
setblock 5 100 -2 datacenter:pattern_provider[facing=north]{Items:[{Slot:0b,id:"datacenter:processing_pattern",count:1,components:{"datacenter:pattern":{fluids:[{id:"minecraft:lava",amount:1000}],outputs:[{id:"minecraft:obsidian",count:1}]}}}]}
setblock 5 100 -3 minecraft:cauldron
setblock 3 100 -1 datacenter:crypto_console[facing=north]{Items:[{Slot:0b,id:"datacenter:wallet",count:1}]}
say DCTEST_PLACED
schedule function dctest:craft 60t
schedule function dctest:crypto 80t
schedule function dctest:machine 420t
schedule function dctest:smelt 160t
schedule function dctest:check 760t
