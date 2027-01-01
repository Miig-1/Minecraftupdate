CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
echo "##### marker"; javap -cp "$CPL" -c -p 'net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces$WoodlandMansionPiece' | grep -E 'String |EntityTypes\.' | sed 's/.*\/\/ //' | sort -u | tr '\n' ';'
echo; M=net.minecraft
g $M.world.entity.EntityTypes ' (ILLUSIONER|EVOKER);'
g $M.world.entity.monster.illager.Illusioner 'Illusioner\('
p $M.client.renderer.OrderedSubmitNodeCollector
p net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry -public
p net.fabricmc.fabric.api.biome.v1.BiomeModifications -public
p net.fabricmc.fabric.api.biome.v1.BiomeSelectors -public
g $M.world.entity.SpawnPlacements 'register\('
p $M.client.renderer.entity.layers.EyesLayer
g $M.client.renderer.rendertype.RenderTypes ' (eyes|entityCutout|entityTranslucent|entityCutoutNoCull|entitySolid|entityTranslucentEmissive)\('
p $M.world.level.storage.ValueOutput
g $M.world.level.storage.ValueInput 'Or\('
g $M.world.entity.vehicle.boat.AbstractBoat 'getControllingPassenger|getPassengers|class'
g $M.world.entity.TamableAnimal 'tame\(|isTame|isOwnedBy|getOwner|tryToTeleport|setOrderedToSit'
g $M.world.entity.LivingEntity ' (getOwner|travel|isSuppressingBounce|getBlockSpeedFactor|getFrictionInfluencedSpeed)\('
g $M.world.entity.ai.goal.TemptGoal 'TemptGoal\('
g $M.world.entity.ai.goal.BreedGoal 'BreedGoal\('
g $M.world.entity.ai.goal.FollowParentGoal 'FollowParentGoal\('
g $M.world.entity.ai.goal.PanicGoal 'PanicGoal\('
g $M.world.entity.ai.goal.RandomSwimmingGoal 'Goal\('
g $M.world.entity.ai.control.SmoothSwimmingMoveControl 'Control\('
g $M.world.entity.ai.navigation.AmphibiousPathNavigation 'Navigation\('
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
echo "##### json $J"
for f in worldgen/structure/pillager_outpost worldgen/structure/woodland_mansion worldgen/structure_set/woodland_mansions; do echo "== $f"; unzip -p "$J" data/minecraft/$f.json | tr -d ' \n'; echo; done
unzip -l "$J" | grep -E 'structure/fossil/|textures/item/(evoker_spawn_egg|totem_of_undying|sniffer_egg)' | awk '{print $4}' | tr '\n' ' '; echo
echo "##### fim"
