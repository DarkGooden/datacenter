# Rui (a member, not an operator) opens the Crypto Console, then tries to empty Dev's wallet: refused
say GUI_MP_CRYPTO@3,100,0
execute as @a[name=Rui] store result score #r dcmp run datacenter crypto 3 100 0 fromwallet
execute if score #r dcmp matches 0 if data block 3 100 0 Items[{Slot:0b,components:{"datacenter:wallet":{balance:5000L}}}] run say MPTEST_WALLET_REFUSED
# the same wallet, now Rui's: he empties it into the network
data modify block 3 100 0 Items[0].components."datacenter:wallet".owner set value [I;-1612595384,-293587699,-1610845758,600316174]
data modify block 3 100 0 Items[0].components."datacenter:wallet".owner_name set value "Rui"
execute as @a[name=Rui] store result score #r dcmp run datacenter crypto 3 100 0 fromwallet
execute if score #r dcmp matches 5000 run say MPTEST_WALLET_EMPTIED
schedule function dcmp:removed 200t
