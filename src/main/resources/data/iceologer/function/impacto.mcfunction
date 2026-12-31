execute as @a[distance=..2.5,gamemode=!creative,gamemode=!spectator] run function iceologer:ferir
particle minecraft:block{block_state:"minecraft:packed_ice"} ~ ~0.5 ~ 1.5 0.5 1.5 0 80
playsound minecraft:block.glass.break hostile @a ~ ~ ~ 2 0.6
kill @s
