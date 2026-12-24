# 0.11: a small network with an owner for the company, incident and ambient tests
setblock 60 100 0 datacenter:creative_power
setblock 61 100 0 datacenter:controller{owner:[I;1,2,3,4],ownerName:"Tester"}
setblock 62 100 0 datacenter:fiber_cable
setblock 63 100 0 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server_2u",count:1}]},parts:[{Size:23,Items:[{Slot:0,id:"datacenter:cpu_extreme",count:1},{Slot:2,id:"datacenter:ram_64gb",count:1},{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"compute"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]}]}
setblock 63 101 0 datacenter:server_rack[facing=north,half=upper,open=false]
setblock 61 100 1 datacenter:fiber_cable
setblock 61 100 2 datacenter:billing_console{Items:[{Slot:0b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:1196,up:1196}}}]}
execute in minecraft:the_nether run setblock 4 64 0 datacenter:server_rack[facing=north,half=lower,open=false]{servers:{Size:8,Items:[{Slot:0,id:"datacenter:server_2u",count:1}]},parts:[{Size:23,Items:[{Slot:0,id:"datacenter:cpu_extreme",count:1},{Slot:2,id:"datacenter:ram_64gb",count:1},{Slot:10,id:"datacenter:nvme_drive",count:1},{Slot:20,id:"datacenter:motherboard_single",count:1},{Slot:21,id:"datacenter:ssd_drive",count:1,components:{"datacenter:installed_os":"compute"}}],overclock:0b,raid:0b,install:-1,lun:0},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]},{Size:23,Items:[]}]}
execute in minecraft:the_nether run setblock 4 65 0 datacenter:server_rack[facing=north,half=upper,open=false]
schedule function dctest:company2 120t
