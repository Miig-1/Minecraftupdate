$summon minecraft:block_display ~ ~ ~ {Tags:["ice.espinho","ice.novo"],interpolation_duration:4,block_state:{id:"minecraft:packed_ice"},transformation:{translation:[-0.35f,0f,-0.35f],scale:[0.7f,0.05f,0.7f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}
$scoreboard players set @e[tag=ice.novo] ice.t -$(atraso)
tag @e[tag=ice.novo] remove ice.novo
