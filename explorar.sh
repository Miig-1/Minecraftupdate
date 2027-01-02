CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
echo "##### loot"; unzip -p "$J" data/minecraft/loot_table/chests/ancient_city.json | tr -d ' \n' | grep -oE '.{250}enchant_randomly.{200}' | head -2
p $M.world.entity.monster.illager.Illusioner
p $M.client.renderer.entity.IllusionerRenderer
p $M.client.renderer.entity.state.IllusionerRenderState
p $M.client.renderer.entity.state.IllagerRenderState
p $M.client.renderer.entity.IllagerRenderer
g $M.world.entity.LivingEntity 'travel|isPushable|jumpInLiquid|isAffectedByFluids|canBreatheUnderwater|getWaterSlowDown|knockback|hurtServer|isInvisible'
g $M.world.entity.Mob 'travel|createNavigation|moveControl|lookControl|MoveControl|isPushedByFluid|getMaxAirSupply'
g $M.world.entity.Entity ' move\(|moveRelative|isPushedByFluid|isInWater\(|getMaxAirSupply|setSwimming|addEffect|canSpawnSprintParticle'
g $M.world.entity.ai.control.SmoothSwimmingMoveControl 'Control\('
g $M.world.entity.ai.navigation.AmphibiousPathNavigation 'Navigation\('
g $M.world.entity.ai.goal.RandomSwimmingGoal 'Goal\('
g $M.world.entity.animal.turtle.Turtle 'travel|createNavigation'
g $M.world.entity.animal.frog.Frog 'travel|createNavigation|travelInWater'
g $M.world.entity.monster.zombie.Drowned 'travel'
echo "##### textures"; unzip -l $(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'textures/item/arrow.png' && echo $j && break; done) | grep -E 'textures/(item/(chicken|parrot|evoker|vindicator|pillager)_spawn_egg|entity/illager/illusioner|entity/goat|block/(ice|blue_ice|snow|packed_ice|powder_snow)\.png)' | awk '{print $4}'
