CP=$(find ~/.gradle .gradle -name '*.jar' 2>/dev/null | grep -iE 'minecraft|fabric' | grep -v sources)
echo "$CP" | grep -i minecraft | head
MC=$(echo "$CP" | grep -iE 'minecraft-(merged|common|clientonly)' )
ALL=$(echo "$CP" | tr '\n' ':')
for j in $MC; do unzip -Z1 $j; done | grep '\.class$' | grep -v '\$' > /tmp/classes
echo "== nomes"
grep -E '/(AbstractArrow|Arrow|SpectralArrow|ArrowItem|FletchingTableBlock|ItemCombinerMenu|AbstractContainerMenu|AbstractContainerScreen|MenuScreens|MenuType|ArrowRenderer|TippableArrowRenderer|LivingEntityRenderer|AbstractSkeleton|Skeleton|Piglin|Monster|Warden|WardenAi|Bat|WindCharge|AbstractWindCharge|DispenserBlock|Items|DataComponents|ItemIds|BlockItemIds|GameRules|CustomModelData|PotionContents|GuiGraphics[A-Za-z]*|Hud|Gui|RenderPipelines)\.class$' /tmp/classes
echo "== dados"
J=$(for j in $MC; do unzip -Z1 $j | grep -q '^data/minecraft/loot_table' && echo $j; done | head -1)
unzip -Z1 $J | grep -E '^data/minecraft/(villager_trade/fletcher|trade_set/fletcher|tags/villager_trade/fletcher)' 
for f in $(unzip -Z1 $J | grep -E '^data/minecraft/loot_table/.*\.json$'); do unzip -p $J $f | grep -qE 'minecraft:(spectral_|tipped_)?arrow"' && echo "ARROW $f"; done
for f in $(unzip -Z1 $J | grep -E '^data/minecraft/(villager_trade/fletcher/.*(emerald|arrow)|trade_set/fletcher|tags/villager_trade/fletcher)' | head -8); do echo "-- $f"; unzip -p $J $f; echo; done
