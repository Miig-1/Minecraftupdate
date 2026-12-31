CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
W=net.minecraft.world
p $W.entity.projectile.arrow.AbstractArrow
p $W.entity.projectile.arrow.Arrow
p $W.item.ArrowItem
g $W.entity.projectile.Projectile 'shoot|onHit|owner|Owner|mayInteract|mayBreak'
p $W.inventory.ItemCombinerMenu
p $W.inventory.ContainerLevelAccess
g $W.inventory.AbstractContainerMenu 'addSlot|quickMove|moveItemStackTo|stillValid|clicked|addStandard|removed|slotsChanged|clearContainer|AbstractContainerMenu\(|broadcast'
p $W.inventory.ResultContainer
g $W.inventory.Slot 'public'
g $W.inventory.MenuType 'MenuType'
g net.minecraft.client.gui.screens.MenuScreens 'register'
g net.minecraft.client.gui.screens.inventory.AbstractContainerScreen 'extract|AbstractContainerScreen\(|leftPos|topPos|imageWidth|imageHeight|LabelX|LabelY|renderBg|Background'
g net.minecraft.client.gui.GuiGraphicsExtractor ' void (fill|blit|blitSprite)\('
p $W.entity.monster.warden.WardenAi
g $W.entity.ambient.Bat 'Resting|target|customServerAiStep'
g $W.entity.Mob 'finalizeSpawn|getProjectile'
g $W.entity.monster.Monster 'getProjectile'
g $W.entity.monster.skeleton.AbstractSkeleton 'finalizeSpawn|getArrow|performRangedAttack'
g $W.entity.monster.piglin.Piglin 'finalizeSpawn|performRangedAttack'
g $W.entity.LivingEntity 'getProjectile|TicksFrozen|addEffect|spawnAtLocation|getRandom'
g $W.entity.Entity 'TicksFrozen|TicksRequiredToFreeze|igniteFor|getRemainingFireTicks|setRemainingFireTicks|Attached|setAttached|getAttached|public .* level\(\)|setDeltaMovement|push'
p $W.level.block.DispenserBlock
g $W.level.Level 'explode|destroyBlock|removeBlock|playSound|getEntitiesOfClass|mayInteract|getGameTime'
g net.minecraft.server.level.ServerLevel 'explode|getGameRules|sendParticles'
g $W.level.block.Block 'dropResources|getDrops|popResource'
p $W.entity.projectile.hurtingprojectile.windcharge.WindCharge
g $W.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge 'explode|DAMAGE|Calculator'
p $W.item.component.CustomModelData
p $W.item.alchemy.PotionContents -public
g net.minecraft.world.item.Items ' (ARROW|TIPPED_ARROW|FLINT|ICE_BALL|ICEBALL|ICE_[A-Z]*|FIRE_CHARGE|WIND_CHARGE|ECHO_SHARD|DYE[A-Z_]*|.*_DYE|COPPER_INGOT|POTION|SPLASH_POTION|LINGERING_POTION|GLASS_BOTTLE);'
g $W.item.Item 'Properties'
g 'net.minecraft.world.item.Item$Properties' 'public'
g net.minecraft.client.renderer.entity.LivingEntityRenderer 'getModelTint|extractRenderState|submit'
p net.minecraft.client.renderer.entity.TippableArrowRenderer
p net.minecraft.client.renderer.entity.ArrowRenderer
g net.minecraft.world.level.gamerules.GameRules 'register|MOB_GRIEFING| get\('
for c in $(for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null; done | grep -E '^net/fabricmc/.*/(LootTableEvents[^/]*|AttachmentRegistry[^/]*|AttachmentSyncPredicate|GameRuleBuilder|UseBlockCallback|HudElementRegistry|HudElement|FabricRenderState|RenderStateDataKey|EntityRendererRegistry|EntityRenderers|ServerTickEvents[^/]*|ServerEntityEvents|FabricEntityType[^/]*|CreativeModeTabEvents)\.class$' | sed 's/\.class$//; s#/#.#g' | sort -u); do p "$c" -public; done
g net.minecraft.client.renderer.entity.EntityRenderers 'register'
J=$(for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null | grep -q '^data/minecraft/trade_set' && echo $j; done | head -1)
d(){ echo "##### $1"; unzip -p $J "$1"; echo; }
d data/minecraft/villager_trade/fletcher/1/emerald_arrow.json
d data/minecraft/villager_trade/fletcher/5/arrow_and_emerald_tipped_arrow.json
d data/minecraft/trade_set/fletcher/level_3.json
d data/minecraft/tags/villager_trade/fletcher/level_3.json
unzip -Z1 $J | grep -E 'ice_ball|iceball' | head
C=$(for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null | grep -q '^assets/minecraft/textures/item/arrow.png' && echo $j; done | head -1); echo "ASSETS=$C"
unzip -Z1 "$C" | grep -E 'textures/item/(arrow|tipped_arrow.*|ice_ball)\.png|textures/gui/sprites/container/(slot|smithing)|items/tipped_arrow.json'
unzip -p "$C" assets/minecraft/items/tipped_arrow.json
