execute if data block 2 100 -3 Items[{id:"minecraft:sand",count:4}] run say DCTEST_PATTERN_DISPATCHED
execute if data block 2 100 -3 Items[{id:"minecraft:sand"}] run data merge block 2 100 -3 {Items:[{Slot:0b,id:"minecraft:gravel",count:2}]}
datacenter craft 1 100 0 minecraft:ice 1
datacenter crypto 3 100 -1 share 2
