CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
echo "##### data"; unzip -p "$J" data/minecraft/tags/item/frostbite_preferred_weapons.json; echo
p $M.world.entity.monster.zombie.Frostbite
p $M.world.entity.monster.zombie.RangedZombie
p $M.world.entity.monster.zombie.Zombie | grep -iE 'goal|behaviour|weapon|class'
echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | awk '{print $4}' | grep -E 'SpearUseGoal|RangedBowAttackGoal|RangedAttackGoal'; done
p $M.world.entity.ai.goal.SpearUseGoal
g $M.world.level.LevelReader 'canSeeSky'
g $M.world.level.BlockAndLightGetter 'canSeeSky'
g $M.world.level.CollisionGetter 'noCollision'
