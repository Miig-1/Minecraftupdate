CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
p $M.world.entity.npc.villager.VillagerProfession
p $M.world.entity.ai.village.poi.PoiType
g $M.world.entity.ai.village.poi.PoiTypes 'register|bootstrap|BlockStates|forState|TYPE_BY'
echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | awk '{print $4}' | grep -iE 'PointOfInterest|PoiHelper|TradeOffer|VillagerHelper|VillagerInteraction|/trading/.*Trade'; done | grep -v '\$'
echo "##### files"; unzip -l "$J" | awk '{print $4}' | grep -E 'trade_set/fletcher|villager_trade/fletcher/1|tags/villager_trade/fletcher|tags/point_of_interest|textures/entity/villager/profession/(fletcher|farmer)|gameplay/hero_of_the_village/fletcher|advancement.*villager'
unzip -p "$J" data/minecraft/trade_set/fletcher/level_1.json; echo; unzip -p "$J" data/minecraft/tags/point_of_interest_type/acquirable_job_site.json; echo; unzip -p "$J" assets/minecraft/textures/entity/villager/profession/farmer.png.mcmeta; unzip -p "$J" assets/minecraft/textures/entity/villager/profession/fletcher.png.mcmeta; echo
unzip -l "$J" | awk '{print $4}' | grep -E 'village_(plains)/houses|structure/village/plains/houses/plains_fletcher|template_pool/village/plains/houses'
