# the showcase network runs hot (critical racks), so reset the contracts to a mid-cycle state just before the shot
data merge block 10 201 4 {Items:[{Slot:0b,id:"datacenter:contract_business",count:1,components:{"datacenter:contract":{seconds:900,up:897,billed:56L,last:1000}}},{Slot:1b,id:"datacenter:contract_basic",count:1,components:{"datacenter:contract":{seconds:900,up:880,billed:6L,breaches:1,last:978}}},{Slot:4b,id:"datacenter:contract_enterprise",count:1}]}
tp @a 10.5 200 1.6 0 20
say GUI_BILLING@10,201,4#hover0
schedule function dcshow:shot6z 300t
