execute if block 61 100 0 datacenter:controller[active=true] run say DCTEST_GRID_FAULT_BUFFER
datacenter incident 61 100 0 resolve
execute unless data block 61 100 0 outages.ticket run say DCTEST_COMPANY_DONE
