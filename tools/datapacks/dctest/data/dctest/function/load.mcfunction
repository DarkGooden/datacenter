forceload add 0 0
scoreboard objectives add dc dummy
setblock 0 100 0 datacenter:creative_power
setblock 1 100 0 datacenter:controller
setblock 3 100 0 datacenter:server_rack[facing=north,half=lower,open=false]{drives:{Size:8,Items:[{Slot:0,id:"datacenter:nvme_drive",count:1},{Slot:1,id:"datacenter:nvme_drive",count:1},{Slot:2,id:"datacenter:nvme_drive",count:1},{Slot:3,id:"datacenter:nvme_drive",count:1},{Slot:4,id:"datacenter:nvme_drive",count:1},{Slot:5,id:"datacenter:nvme_drive",count:1},{Slot:6,id:"datacenter:nvme_drive",count:1},{Slot:7,id:"datacenter:nvme_drive",count:1}]}}
setblock 3 101 0 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 4 100 0 datacenter:terminal
setblock 2 100 0 datacenter:fiber_cable
say DCTEST_PLACED
schedule function dctest:check 300t
