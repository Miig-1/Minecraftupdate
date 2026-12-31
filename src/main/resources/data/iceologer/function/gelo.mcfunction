scoreboard players add @s ice.t 1
execute if score @s ice.t matches ..40 at @p[gamemode=!creative,gamemode=!spectator,distance=..24] run function iceologer:seguir
execute if score @s ice.t matches ..55 run particle minecraft:snowflake ~ ~ ~ 1 0.1 1 0 4
execute if score @s ice.t matches 56.. at @s run tp @s ~ ~-0.5 ~
execute if score @s ice.t matches 56.. at @s if entity @a[distance=..1.8,gamemode=!creative,gamemode=!spectator] run return run function iceologer:impacto
execute if score @s ice.t matches 56.. at @s unless block ~ ~-0.1 ~ #minecraft:replaceable run return run function iceologer:impacto
execute if score @s ice.t matches 100.. run kill @s
