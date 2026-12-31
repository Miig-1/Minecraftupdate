CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
J=$(echo "$CPL" | tr ':' '\n' | grep 'minecraft-merged.*\.jar' | head -1)
unzip -p "$J" data/minecraft/tags/worldgen/biome/has_structure/woodland_mansion.json; echo
unzip -p "$J" data/minecraft/worldgen/structure/mansion.json; echo
unzip -l "$J" | grep -oE 'net/minecraft/[^ ]*(WoodlandMansionPieces\$WoodlandMansionPiece|DeathProtection|ApplyStatusEffectsConsumeEffect|ClearAllStatusEffectsConsumeEffect)\.class'
c(){ unzip -l "$J" | grep -oE "net/minecraft/[^ ]*/$1\.class" | head -1 | sed 's/\.class//; s|/|.|g'; }
p "$(c 'WoodlandMansionPieces\$WoodlandMansionPiece')" -p
p "$(c DeathProtection)"
p "$(c ApplyStatusEffectsConsumeEffect)"
p "$(c ClearAllStatusEffectsConsumeEffect)"
p net.minecraft.world.effect.MobEffect
g net.minecraft.world.effect.MobEffects '(?i)fr[eo]|cold|FIRE_RES'
g net.minecraft.world.entity.LivingEntity 'canFreeze'
