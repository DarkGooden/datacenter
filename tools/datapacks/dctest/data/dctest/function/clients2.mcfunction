execute store result score #u2 dc run data get block 6 100 -2 Items[{Slot:0b}].components."datacenter:contract".up
scoreboard players add #u1 dc 1
execute if score #u2 dc <= #u1 dc run say DCTEST_STORAGE_CONTRACT_DOWN
say DCTEST_DONE
