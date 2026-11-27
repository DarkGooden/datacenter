execute as @a[tag=!dcshow] run function dcshow:start
# entities saved in the world load asynchronously after load.mcfunction runs, so keep the floor clean
kill @e[type=item]
