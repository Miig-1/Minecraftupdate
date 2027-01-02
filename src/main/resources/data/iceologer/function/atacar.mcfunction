scoreboard players set @s ice.t 0
playsound minecraft:entity.evoker.prepare_attack hostile @a ~ ~ ~ 1 1.4
execute at @p[gamemode=!creative,gamemode=!spectator,distance=..24] run summon minecraft:block_display ~ ~2 ~ {Tags:["ice.bloco"],teleport_duration:2,block_state:{id:"vanillalike:gelo_nevado"},transformation:{translation:[-0.5f,0f,-0.5f],scale:[1f,1f,1f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}
