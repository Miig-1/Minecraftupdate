CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
echo "##### classes"
echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | awk '{print $4}' | grep -iE 'frostbite|camelhusk|camel_husk|CamelHusk|PolarBear|FoodOnAStick|ItemSteerable|ItemBasedSteering'; done | grep -v '\$' | sort -u | head -40
echo "##### entity types"
javap -classpath "$CPL" $M.world.entity.EntityTypes | grep -iE 'frost|camel|polar|stray|parched' | sed 's/public static final //'
p $M.world.entity.animal.polarbear.PolarBear
p $M.world.entity.animal.camel.CamelHusk
p $M.world.entity.animal.camel.Camel
p $M.client.renderer.entity.PolarBearRenderer
p $M.client.model.animal.polarbear.PolarBearModel
p $M.client.renderer.entity.state.PolarBearRenderState
p $M.world.item.FoodOnAStickItem
p $M.world.entity.ItemSteerable
p $M.world.entity.ItemBasedSteering
p $M.world.entity.animal.pig.Pig
g $M.world.entity.Entity 'canAddPassenger|getPassengerAttachmentPoint|positionRider|getPassengers|startRiding|getControllingPassenger|removePassenger|addPassenger'
g $M.world.entity.Mob 'finalizeSpawn|isSaddled|canUseSlot|isSaddle|getControllingPassenger|tickRidden'
g $M.world.entity.LivingEntity 'getRiddenInput|tickRidden|getRiddenSpeed|canDispenserEquipIntoSlot|getDismountSoundEvent|canUseSlot|isEquippableInSlot'
g $M.world.entity.EntityType '\$Builder passengerAttachments|immuneTo|canSpawnFarFromPlayer'
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
echo "##### data"
unzip -l "$J" | awk '{print $4}' | grep -iE 'frostbite|polar_bear|camel_husk|carrot_on_a_stick|saddle' | head -40
unzip -p "$J" data/minecraft/tags/entity_type/can_equip_saddle.json | tr -d ' \n'; echo
echo "##### assets"
echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | awk '{print $4}' | grep -iE '^assets/minecraft/(textures/entity/(bear|polar|camel|equipment/(pig|camel)_saddle)|textures/item/(carrot_on_a_stick|fishing_rod|cod)|equipment/saddle|items/carrot_on)|frostbite'; done | sort -u | head -40
