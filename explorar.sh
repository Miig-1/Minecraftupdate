CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
echo "##### recipe"; unzip -p "$J" data/minecraft/recipe/carrot_on_a_stick.json; echo
p $M.world.entity.Saddleable
p $M.client.renderer.entity.layers.RenderLayer
javap -classpath "$CPL" $M.world.entity.monster.zombie.Frostbite | head -2
javap -classpath "$CPL" $M.world.item.Items | grep -E ' (IRON_SPEAR|COD|SALMON|FISHING_ROD|SADDLE);' | sed 's/public static final //'
javap -classpath "$CPL" $M.client.model.geom.ModelLayers | grep -E 'POLAR_BEAR' | sed 's/public static final //'
g $M.world.entity.Entity 'onSyncedDataUpdated|isSecondaryUseActive|hasPassenger\(|getFirstPassenger|isVehicle'
g $M.world.entity.LivingEntity 'canAttack'
g $M.world.entity.monster.zombie.Zombie 'finalizeSpawn|canControlVehicle'
g $M.world.entity.monster.skeleton.AbstractSkeleton 'finalizeSpawn'
g $M.world.entity.Mob 'canControlVehicle|setItemSlot|setGuaranteedDrop'
g $M.world.level.LevelReader 'canSeeSky|noCollision'
g $M.world.entity.ai.attributes.Attributes 'SCALE|STEP_HEIGHT'
