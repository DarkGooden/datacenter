execute if score Tester dc_revenue matches 1.. run say DCTEST_COMPANY_REVENUE
execute store result score #nt dc in minecraft:the_nether run data get block 4 64 0 temperature 1
execute if score #nt dc matches 39.. run say DCTEST_NETHER_AMBIENT
execute store success score #i dc run datacenter incident 61 100 0 psu_fault
execute if score #i dc matches 1 if data block 63 100 0 parts[{psuFault:1b}] run say DCTEST_PSU_FAULT
execute if data block 61 100 0 outages.ticket{kind:"psu_fault"} run say DCTEST_TICKET_OPEN
data modify block 63 100 0 parts[0].psuFault set value 0b
schedule function dctest:company3 60t
