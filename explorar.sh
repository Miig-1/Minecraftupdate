CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
J=$(for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null | grep -q '^data/minecraft/trade_set' && echo $j; done | head -1)
M=net.minecraft; W=$M.world
g $W.level.block.ColorCollection 'public'
g $W.item.DyeColor 'public .*(getName|getTextureDiffuseColor|getSerializedName|values|VALUES|getFireworkColor)'
g $W.item.ItemStack 'public .* (is|set|get|copy|copyWithCount|shrink|isEmpty|getCount|consume)\(|public M.world.item.ItemStack\('
g $W.entity.EntityType '(static .* register|getKey)\('
g "$W.entity.EntityType\$Builder" 'public'
g $W.entity.Entity '(distanceToSqr|getBoundingBox|getDeltaMovement|position|isAlive|getEyePosition|getType|getId|hurtServer|getUUID|getX|getY|getZ|isOnFire|isClientSide|onClientRemoval|discard|registryAccess|damageSources|random|getRandom)\('
g $W.phys.BlockHitResult 'public'
g $W.phys.EntityHitResult 'public'
g $W.level.block.state.BlockState 'public .*(getDestroySpeed|hasBlockEntity|is|isAir|getBlock)\('
g "$W.level.block.state.BlockBehaviour\$BlockStateBase" 'public .*(getDestroySpeed|hasBlockEntity| is|isAir|getBlock)\('
g $W.level.storage.loot.LootContext 'public'
g $W.level.storage.loot.parameters.LootContextParams 'public'
g $W.effect.MobEffects ' (GLOWING|POISON|WEAKNESS|SLOWNESS);'
g $W.effect.MobEffectInstance 'public (M.world.effect.MobEffectInstance\(|.* (getEffect|getDuration|getAmplifier)\()'
g $W.effect.MobEffect 'isInstant|applyInstant'
g $W.level.gameevent.GameEvent ' (PROJECTILE_LAND|EXPLODE|INSTRUMENT_PLAY);'
g $M.core.particles.ColorParticleOption 'public'
g $M.core.particles.ParticleTypes ' (ENTITY_EFFECT|SONIC_BOOM|SNOWFLAKE|FLAME);'
g $M.sounds.SoundEvents ' (WARDEN_SONIC_BOOM|BELL_RESONATE|WIND_CHARGE_BURST|SCULK_SHRIEKER_SHRIEK|ARROW_HIT);'
g $M.network.syncher.EntityDataSerializers ' STRING;'
g $M.network.syncher.SynchedEntityData 'public'
g $M.world.level.storage.ValueOutput 'put|store'
g $M.world.level.storage.ValueInput 'get|read'
g $W.entity.projectile.arrow.AbstractArrow 'getDefaultPickupItem|getPickupItem'
g $M.client.gui.GuiGraphicsExtractor ' void (text|centeredText|item)\('
g $M.client.renderer.entity.state.ArrowRenderState 'public'
g $M.client.renderer.entity.state.LivingEntityRenderState 'class'
g $M.client.Minecraft 'public .* player;|getInstance'
g $W.item.enchantment.EnchantmentHelper 'processProjectileCount|getPiercingCount|getItemEnchantmentLevel'
g $W.item.enchantment.Enchantments ' (FLAME|PIERCING);'
g $M.resources.ResourceKey 'public .* identifier'
g $W.InteractionResult ' (SUCCESS|PASS|CONSUME);'
g $W.SimpleMenuProvider 'public'
g $W.entity.player.Player 'openMenu|getInventory|sendOverlay|isSpectator|isSecondaryUseActive'
p $M.core.dispenser.DispenseBehaviors -public
for c in $(for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null; done | grep -E '^net/minecraft/core/dispenser/[A-Za-z]+\.class$' | sed 's/\.class$//; s#/#.#g' | sort -u); do echo "$c"; done
g $W.item.Items 'ARROW'
echo "##### ARROW dispensed"; javap -cp "$CPL" -c -p net.minecraft.world.item.Items | grep -B4 -A12 'String arrow$' | head -40
echo "##### mixin sites"
javap -cp "$CPL" -p -s net.minecraft.client.renderer.entity.LivingEntityRenderer | grep -A1 -E 'getModelTint|extractRenderState'
for f in data/minecraft/loot_table/chests/jungle_temple_dispenser.json assets/minecraft/items/arrow.json; do echo "## $f"; unzip -p $J $f 2>/dev/null; done
unzip -Z1 $J | grep -E 'textures/entity/projectiles/|data/minecraft/tags/item/arrows|data/minecraft/dispense|data/minecraft/.*dispens' | head -20
