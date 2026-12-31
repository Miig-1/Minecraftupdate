CPL=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric|mixin|authlib|brigadier|datafix|joml' | grep -v sources | tr '\n' ':')
p(){ echo "##### $1"; javap -cp "$CPL" ${2:--protected} "$1" 2>&1 | grep -vE '^Compiled|lambda\$' | sed 's/net\.minecraft\./M./g; s/java\.lang\./J./g; s/java\.util\.function\./F./g'; }
g(){ echo "##### $1 ($2)"; javap -cp "$CPL" -protected "$1" 2>&1 | grep -E "$2" | sed 's/net\.minecraft\./M./g'; }
for c in net.fabricmc.fabric.mixin.registry.sync.client.BuiltInClientRegistriesMixin; do echo "## $c"; javap -cp "$CPL" -p -c -v $c | grep -E 'Mixin|Redirect|Inject|method=|value=|target=|invoke|freeze|void ' | head -40; done
echo "## boot"; javap -cp "$CPL" -p -c net.minecraft.client.core.registries.BuiltInClientRegistries | grep -A12 'void bootStrap'
