CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
g 'net.minecraft.world.inventory.Slot$Section' 'static'
for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null; done | grep -E '/RenderPipelines\.class|/HudElementRegistry|EntityRendererRegistry|MenuScreen.*Registry|ScreenRegistry|/EntityRendererFactor'
for c in net.minecraft.client.renderer.entity.EntityRenderers net.minecraft.client.gui.screens.MenuScreens; do echo "## $c"; javap -cp "$CPL" -p -s $c | grep -A1 ' register'; done
g net.minecraft.world.entity.player.Inventory 'placeItemBack'
g net.minecraft.core.BlockPos 'getCenter|Center|atCenter'
g net.minecraft.world.phys.Vec3 'static .*[Cc]enter'
for j in $(echo $CPL | tr : ' '); do unzip -l $j 2>/dev/null | grep -q 'fabric-transitive' ; done
for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null | grep -E '\.(classtweaker|accesswidener)$' | while read f; do unzip -p $j $f | grep -E 'MenuScreens|EntityRenderers|MenuType' | sed "s|^|$(basename $j) |"; done; done | head -20
