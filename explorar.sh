CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
p net.minecraft.world.entity.monster.illager.SpellcasterIllager
J=$(echo "$CPL" | tr ':' '\n' | grep 'minecraft-merged.*\.jar' | head -1)
unzip -l "$J" | grep -oE 'net/minecraft/[^ ]*(Evoker|SpellcasterIllager|IllagerRenderer|SpawnEggItem)[^ /]*\.class|assets/minecraft/items/evoker_spawn_egg.json'
EV=$(unzip -l "$J" | grep -oE 'net/minecraft/world/entity/monster/[^ ]*/Evoker\.class' | head -1 | sed 's/\.class//; s|/|.|g')
RD=$(unzip -l "$J" | grep -oE 'net/minecraft/client/renderer/entity/EvokerRenderer\.class' | sed 's/\.class//; s|/|.|g')
p $EV -p
p $RD -p
g net.minecraft.world.item.Item\$Properties 'spawnEgg'
g net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry 'register'
unzip -p "$J" assets/minecraft/items/evoker_spawn_egg.json
