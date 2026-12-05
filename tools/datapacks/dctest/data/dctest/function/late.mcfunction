execute if block 3 100 -3 minecraft:water_cauldron[level=3] run say DCTEST_PATTERN_FLUID
datacenter cancel 1 100 0
data merge block 3 100 0 {temperature:25.0d,critical:0b}
setblock 9 103 0 minecraft:water_cauldron[level=3]
schedule function dctest:chain1 60t
