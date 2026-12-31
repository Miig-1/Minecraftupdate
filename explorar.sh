CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
for j in $(echo "$CPL" | tr ':' '\n'); do unzip -l "$j" 2>/dev/null | grep -oE 'net/(fabricmc|minecraft)/[^ ]*(EntityRendererRegistry|EntityRendererRegistr[^ ]*|MenuScreen[^ /]*|BuiltInClientRegistries|ClientRegistries|ClientBootstrap)[^ ]*\.class' | sed "s|^|$(basename $j): |"; done | sort -u
echo "## callers"; javap -cp "$CPL" -p -c net.minecraft.client.main.Main | grep -nE 'bootStrap|BuiltInClient|ClientBootstrap'
javap -cp "$CPL" -p -c net.minecraft.client.Minecraft | grep -nE 'BuiltInClientRegistries|ClientBootstrap|onInitializeClient|startClient|Hooks'
javap -cp "$CPL" -p -c net.minecraft.client.ClientBootstrap | grep -nE 'invoke'
p net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
