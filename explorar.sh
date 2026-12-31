CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null | grep -E '^net/fabricmc/fabric/(api|mixin|impl)/.*(MenuScreen|EntityRender|ScreenRegist|RendererRegist)[^$]*\.class$'; done | sort -u
for c in $(for j in $(echo $CPL | tr : ' '); do unzip -Z1 $j 2>/dev/null | grep -E '^net/fabricmc/fabric/.*(MenuScreen|EntityRender|ScreenRegist|RendererRegist)[^$]*\.class$'; done | sort -u | sed 's/\.class$//; s#/#.#g'); do echo "## $c"; javap -cp "$CPL" -p $c | head -30; done
for c in net.minecraft.client.renderer.entity.EntityRenderers net.minecraft.client.gui.screens.MenuScreens; do echo "## $c"; javap -cp "$CPL" -p -c $c | grep -E 'static|invoke.*register|bootstrap|getstatic' | head -40; done
