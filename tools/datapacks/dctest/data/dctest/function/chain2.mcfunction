execute if block 4 100 -3 minecraft:water_cauldron[level=3] run say DCTEST_FLUID_PATTERN_DISPATCHED
execute if block 4 100 -3 minecraft:water_cauldron run setblock 4 100 -3 minecraft:lava_cauldron
schedule function dctest:chain3 120t
