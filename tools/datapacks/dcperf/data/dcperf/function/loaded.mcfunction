execute if block 1 100 0 datacenter:controller[active=true] run say DCPERF_ONLINE
execute if block 3 100 -1 datacenter:server_rack run say DCPERF_RACKS_PLACED
say DCPERF_LOADED
tick sprint 1200
schedule function dcperf:done 1300t
