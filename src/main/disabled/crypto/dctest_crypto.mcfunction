scoreboard players set #ok dc 0
execute store result score #c dc run datacenter crypto 3 100 -1 grant 20
execute if score #c dc matches 20000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 withdraw 5
execute if score #c dc matches 15000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 deposit 3
execute if score #c dc matches 18000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 sell 2
execute if score #c dc matches 16000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 buy 1
execute if score #c dc matches 17000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 shop 0
execute if score #c dc matches 9000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 towallet 3
execute if score #c dc matches 6000 run scoreboard players add #ok dc 1
execute if data block 3 100 -1 Items[{Slot:0b,components:{"datacenter:wallet":{balance:3000L}}}] run say DCTEST_CRYPTO_WALLET
execute store result score #c dc run datacenter crypto 3 100 -1 fromwallet
execute if score #c dc matches 9000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 grant 5
execute if score #c dc matches 14000 run scoreboard players add #ok dc 1
execute store result score #c dc run datacenter crypto 3 100 -1 cloud
execute if score #c dc matches 9000 run scoreboard players add #ok dc 1
execute if score #ok dc matches 10 run say DCTEST_CRYPTO_OPS
execute unless data block 1 100 0 {cloudUntil:0L} run say DCTEST_CLOUD_RENTED
