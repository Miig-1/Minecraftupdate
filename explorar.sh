CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
M=net.minecraft
J=$(echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'data/minecraft/worldgen/structure/pillager_outpost.json' && echo $j && break; done)
Z(){ echo "##### $1"; unzip -p "$J" "$1" | tr -d ' \n'; echo; }
Z data/minecraft/trade_set/fletcher/level_1.json
Z data/minecraft/trade_set/fletcher/level_5.json
Z data/minecraft/tags/villager_trade/fletcher/level_1.json
Z data/minecraft/villager_trade/fletcher/1/stick_emerald.json
Z data/minecraft/villager_trade/fletcher/1/emerald_arrow.json
Z data/minecraft/tags/point_of_interest_type/acquirable_job_site.json
Z assets/minecraft/textures/entity/villager/profession/fletcher.png.mcmeta
Z assets/minecraft/textures/entity/villager/profession/farmer.png.mcmeta
Z data/minecraft/loot_table/gameplay/hero_of_the_village/fletcher_gift.json
echo "$CPL" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | awk '{print $4}' | grep -E 'fabric.*([Pp]oi|[Vv]illag|[Tt]rad|Gift)' ; done | grep class | grep -v '\$' | sort -u
g $M.world.entity.ai.village.poi.PoiTypes '.'
p $M.world.entity.ai.village.poi.PoiTypes -private
