execute unless data block 61 100 0 outages.ticket run say DCTEST_PSU_TICKET_MET
execute store success score #i dc run datacenter incident 61 100 0 fiber_cut
execute if score #i dc matches 1 unless block 62 100 0 datacenter:fiber_cable run say DCTEST_FIBER_CUT
execute if score #i dc matches 1 unless block 61 100 1 datacenter:fiber_cable run say DCTEST_FIBER_CUT
setblock 62 100 0 datacenter:fiber_cable
setblock 61 100 1 datacenter:fiber_cable
schedule function dctest:company4 60t
