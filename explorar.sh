CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
echo "##### marker"; javap -cp "$CPL" -c -p 'net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces$WoodlandMansionPiece' | grep -A60 'void handleDataMarker' | grep -E 'ldc|getstatic|invoke' | sed 's/.*\/\/ //' | head -40
echo "##### classes"; for j in $(echo "$CPL" | tr ':' ' '); do unzip -l $j 2>/dev/null; done | awk '{print $4}' | grep -E '(ModelLayer|EntityModelLayer|SpawnRestriction|EyesLayer|RenderTypes|RenderType|SubmitNodeCollector|BiomeModifications|SpawnPlacements|AbstractBoat|Illusioner|LightningBolt|DustParticleOptions|EntityTypes)[A-Za-z]*\.class$' | sort -u
p $M.world.level.block.SnifferEggBlock -p
g $M.world.entity.EntityType 'ILLUSIONER|EVOKER'
g $M.world.entity.LightningBolt 'setVisualOnly|setDamage'
g $M.world.level.Level ' explode\('
g $M.server.level.ServerLevel 'sendParticles\('
g $M.core.particles.DustParticleOptions 'public'
g $M.world.entity.Entity ' (canBeCollidedWith|isPickable|hurtServer|addAdditionalSaveData|readAdditionalSaveData|tick|defineSynchedData|isPushable|push|getDismountLocationForPassenger|setDeltaMovement|getDeltaMovement|onGround|isInWater|playerTouch|getControllingPassenger)\('
g $M.network.syncher.SynchedEntityData 'defineId|public .* get\(|set\('
g $M.world.entity.animal.Animal 'isFood|getBreedOffspring|mobInteract|canMate|spawnChildFromBreeding|checkAnimalSpawnRules|createAnimalAttributes|usePlayerItem|setInLove'
g $M.world.entity.AgeableMob 'getBreedOffspring|isBaby|finalizeSpawn'
p $M.client.model.geom.builders.CubeListBuilder
p $M.client.model.geom.builders.PartDefinition
p $M.client.model.geom.builders.LayerDefinition
p $M.client.model.geom.builders.MeshDefinition
p $M.client.model.geom.PartPose
g $M.client.model.geom.ModelPart 'public (float|boolean|boolean)? ?[a-zA-Z]+;|getChild|public .* (x|y|z|xRot|yRot|zRot|visible);'
p $M.client.model.EntityModel
p $M.client.renderer.entity.MobRenderer
p $M.client.renderer.entity.EntityRenderer
p $M.client.renderer.entity.state.LivingEntityRenderState -public
p $M.client.renderer.entity.state.EntityRenderState -public
g $M.client.renderer.entity.LivingEntityRenderer 'addLayer|getTextureLocation|setupRotations|extractRenderState'
