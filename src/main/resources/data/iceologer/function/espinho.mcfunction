summon minecraft:block_display ~ ~ ~ {Tags:["ice.espinho","ice.novo","ice.base"],interpolation_duration:4,block_state:{id:"vanillalike:pingente_base"},brightness:{sky:15,block:8},transformation:{translation:[-0.45f,0f,-0.45f],scale:[0.9f,0.05f,0.9f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}
summon minecraft:block_display ~ ~ ~ {Tags:["ice.espinho","ice.novo","ice.topo"],interpolation_duration:4,block_state:{id:"vanillalike:pingente_ponta"},brightness:{sky:15,block:8},transformation:{translation:[-0.45f,0f,-0.45f],scale:[0.9f,0.05f,0.9f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}
$scoreboard players set @e[tag=ice.novo] ice.t -$(atraso)
tag @e[tag=ice.novo] remove ice.novo
