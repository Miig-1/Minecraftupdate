scoreboard players add @s ice.t 1
execute if score @s ice.t matches 1..9 run particle minecraft:snowflake ~ ~0.1 ~ 0.3 0 0.3 0 2
execute if score @s ice.t matches 10 run function iceologer:subir
execute if score @s ice.t matches 10 run playsound minecraft:block.glass.break hostile @a ~ ~ ~ 0.5 1.6
execute if entity @s[tag=ice.base] if score @s ice.t matches 11 as @a[distance=..1.1,gamemode=!creative,gamemode=!spectator] run function iceologer:furar
execute if score @s ice.t matches 26.. run kill @s
