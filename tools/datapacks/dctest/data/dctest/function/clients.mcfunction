execute store result score #u1 dc run data get block 6 100 -2 Items[{Slot:0b}].components."datacenter:contract".up
execute if score #u1 dc matches 4.. run say DCTEST_STORAGE_CONTRACT_UP
execute unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{seconds:1}}}] unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{spike:3}}}] unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{spike:2}}}] unless data block 6 100 -2 Items[{Slot:1b,components:{"datacenter:contract":{spike:1}}}] run say DCTEST_BURST_SPIKE_ENDED
say DCTEST_DONE
