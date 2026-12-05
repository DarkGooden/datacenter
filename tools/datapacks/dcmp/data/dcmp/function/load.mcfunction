forceload add 0 0
fill -2 99 -3 4 99 3 minecraft:smooth_stone
fill -2 100 -3 4 103 3 minecraft:air
setblock 0 100 0 datacenter:creative_power
setblock 1 100 0 datacenter:controller{owner:[I;940439953,-167562164,-1601161573,-1389718966],ownerName:"Dev"}
setblock 2 100 0 datacenter:terminal{lunMask:255}
setblock 3 100 0 datacenter:crypto_console[facing=south]{Items:[{Slot:0b,id:"datacenter:wallet",count:1,components:{"datacenter:wallet":{owner:[I;940439953,-167562164,-1601161573,-1389718966],owner_name:"Dev",balance:5000L}}}]}
scoreboard objectives add dcmp dummy
gamerule doDaylightCycle false
time set 6000
say MPTEST_LOADED
