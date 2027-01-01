CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
S=net.minecraft.world.level.levelgen.structure
for c in $S.StructureStart $S.structures.WoodlandMansionStructure net.minecraft.world.level.LevelReader; do echo "== $c"; javap -cp $CPL -p $c | grep -E 'placeInChunk|getPieces|afterPlace|NoiseBiome|getBoundingBox'; done
