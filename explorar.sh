CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
p 'net.minecraft.world.entity.monster.illager.SpellcasterIllager$SpellcasterUseSpellGoal' -p
p 'net.minecraft.world.entity.monster.illager.SpellcasterIllager$SpellcasterCastingSpellGoal' -p
p 'net.minecraft.world.entity.monster.illager.SpellcasterIllager$IllagerSpell' -p
p net.minecraft.world.item.SpawnEggItem
J=$(echo "$CPL" | tr ':' '\n' | grep 'minecraft-merged.*\.jar' | head -1)
echo "## egg"; javap -cp "$CPL" -p net.minecraft.world.item.Item\$Properties | grep -iE 'egg|entity'; javap -cp "$CPL" -p -c net.minecraft.world.item.Items | grep -B8 -A8 'evoker_spawn_egg\|EVOKER_SPAWN_EGG' | head -30
javap -cp "$CPL" -p -c net.minecraft.world.entity.monster.illager.Evoker | sed -n '/void registerGoals/,/return$/p;/createAttributes/,/areturn/p' | grep -E 'new|invoke|double|ldc' 
