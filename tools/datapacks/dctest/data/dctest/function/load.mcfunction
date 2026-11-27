forceload add 0 0
scoreboard objectives add dc dummy
setblock 0 100 0 datacenter:creative_power
setblock 1 100 0 datacenter:controller
setblock 3 100 0 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server",count:1},{Slot:1,id:"datacenter:server",count:1},{Slot:2,id:"datacenter:server",count:1},{Slot:3,id:"datacenter:server",count:1}]},parts:[{Size:8,Items:[{Slot:0,id:"datacenter:cpu_basic",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1},{Slot:6,id:"datacenter:hdd_drive",count:1,components:{"datacenter:drive_contents":[{item:{id:"minecraft:oak_log"},count:16L}]}},{Slot:7,id:"datacenter:nvme_drive",count:1}],overclock:0b},{Size:8,Items:[{Slot:0,id:"datacenter:cpu_pro",count:1},{Slot:2,id:"datacenter:ram_64gb_ecc",count:1},{Slot:6,id:"datacenter:nvme_drive",count:1}],overclock:0b},{Size:8,Items:[{Slot:6,id:"datacenter:nvme_drive",count:1}],overclock:0b},{Size:8,Items:[{Slot:0,id:"datacenter:cpu_extreme",count:1},{Slot:1,id:"datacenter:cpu_extreme",count:1},{Slot:2,id:"datacenter:ram_16gb",count:1}],overclock:1b},{Size:8,Items:[]},{Size:8,Items:[]},{Size:8,Items:[]},{Size:8,Items:[]}]}
setblock 3 101 0 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 4 100 0 datacenter:terminal
setblock 5 100 0 datacenter:noc_display[facing=north]
setblock 2 100 0 datacenter:fiber_cable
say DCTEST_PLACED
schedule function dctest:craft 60t
schedule function dctest:check 300t
