CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
J=$(echo "$CPL" | tr ':' '\n' | grep 'minecraft-merged.*\.jar' | head -1)
echo "## data"; unzip -l "$J" | grep -oE 'data/minecraft/[^ ]*(fossil|sniffer)[^ ]*' | head -40
unzip -l "$J" | grep -oE 'data/minecraft/worldgen/[^/]+/' | sort | uniq -c
for f in $(unzip -l "$J" | grep -oE 'data/minecraft/worldgen/[^ ]*fossil[^ ]*\.json' | grep -v nether | head -6); do echo "=== $f"; unzip -p "$J" $f | head -40; done
p net.minecraft.world.level.levelgen.feature.FossilFeature -p
p net.minecraft.world.level.levelgen.feature.Feature
p net.minecraft.world.level.block.SnifferEggBlock -p
for c in $(unzip -l "$J" | grep -oE 'net/minecraft/world/level/levelgen/feature/Feature[A-Za-z]*\.class'); do echo $c; done
p net.fabricmc.fabric.api.biome.v1.BiomeModifications
g net.fabricmc.fabric.api.biome.v1.BiomeSelectors 'static'
g net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate 'placeInWorld|getSize'
g net.minecraft.core.registries.BuiltInRegistries 'FEATURE'
