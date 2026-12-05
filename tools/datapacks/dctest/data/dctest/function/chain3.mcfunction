execute if block 4 100 -3 minecraft:cauldron if block 5 100 -3 minecraft:lava_cauldron run say DCTEST_FLUID_PATTERN_CHAIN
setblock 6 100 -2 datacenter:billing_console{Items:[{Slot:0b,id:"datacenter:contract_storage",count:1,components:{"datacenter:contract":{seconds:1,up:1}}},{Slot:1b,id:"datacenter:contract_burst",count:1,components:{"datacenter:contract":{seconds:1,up:1,spike:3}}}]}
schedule function dctest:clients 120t
