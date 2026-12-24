execute unless data block 61 100 0 outages.ticket run say DCTEST_FIBER_TICKET_MET
datacenter incident 61 100 0 heat_wave
execute if data block 61 100 0 outages.ticket{kind:"heat_wave"} run say DCTEST_HEAT_WAVE
datacenter incident 61 100 0 resolve
datacenter incident 61 100 0 grid_fault
execute if data block 61 100 0 outages.ticket{kind:"grid_fault"} run say DCTEST_GRID_FAULT
schedule function dctest:company5 60t
