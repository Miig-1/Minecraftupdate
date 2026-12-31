scoreboard players set @s ice.t 0
playsound minecraft:entity.evoker.prepare_attack hostile @a ~ ~ ~ 1 1.4
execute at @p[gamemode=!creative,gamemode=!spectator,distance=..24] run summon minecraft:block_display ~ ~2 ~ {Tags:["ice.bloco"],teleport_duration:2,block_state:{id:"minecraft:packed_ice"},transformation:{translation:[-1.5f,0f,-1.5f],scale:[3f,1f,3f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}
