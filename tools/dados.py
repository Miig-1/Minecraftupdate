import json, os
def w(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, 'w').write(json.dumps(o, indent=2, ensure_ascii=False) + '\n')
RES = 'src/main/resources'
w(f'{RES}/fabric.mod.json', {"schemaVersion": 1, "id": "flecheiro", "version": "0.11.0", "name": "VanillaLikeUpdate",
  "description": "Mesa de flecheiro com pontas, hastes e efeitos.", "environment": "*",
  "entrypoints": {"main": ["io.github.miig1.flecheiro.Flecheiro"], "client": ["io.github.miig1.flecheiro.client.FlecheiroClient"]},
  "mixins": ["flecheiro.mixins.json"],
  "depends": {"fabricloader": ">=0.20.1", "minecraft": "~26.4", "java": ">=25", "fabric-api": "*"}})
w(f'{RES}/flecheiro.mixins.json', {"required": True, "package": "io.github.miig1.flecheiro.mixin", "compatibilityLevel": "JAVA_25",
  "mixins": ["MonsterMixin", "SkeletonSpawnMixin", "PiglinSpawnMixin", "MansaoMixin", "OvoFarejadorMixin", "InicioMansaoMixin", "MadeiraMansaoMixin", "FrioMixin", "IlusionistaMixin", "ObjetivosAccessor", "JoqueiZumbiMixin", "PoiTypesAccessor"], "client": ["client.PaintMixin"], "injectors": {"defaultRequire": 1}})
w(f'{RES}/data/minecraft/tags/item/arrows.json', {"values": ["flecheiro:flecha"]})

trocas = {2: [('copper', 'minecraft:copper_ingot', 4, 1), ('bambu', 'minecraft:bamboo', 8, 1)],
          3: [('tinta', 'minecraft:glow_ink_sac', 2, 2), ('fogo', 'minecraft:fire_charge', 3, 2)],
          4: [('gelo', 'minecraft:ice_ball', 3, 3), ('vento', 'minecraft:wind_charge', 3, 3)],
          5: [('eco', 'minecraft:echo_shard', 1, 8), ('tnt', 'minecraft:tnt', 1, 6)]}
for nivel, lista in trocas.items():
    for nome, item, n, preco in lista:
        w(f'{RES}/data/flecheiro/villager_trade/{nome}.json', {"wants": {"id": "minecraft:emerald", "count": preco},
          "gives": {"id": item, "count": n}, "max_uses": 12, "reputation_discount": 0.05, "xp": 5 * nivel})
    w(f'{RES}/data/minecraft/tags/villager_trade/fletcher/level_{nivel}.json', {"values": [f"flecheiro:{t[0]}" for t in lista]})

tipos = {'flint': ('Sílex', 'Flint'), 'stone': ('Pedra', 'Stone'), 'copper': ('Cobre', 'Copper'), 'iron': ('Ferro', 'Iron'), 'gold': ('Ouro', 'Gold'), 'diamond': ('Diamante', 'Diamond')}
extras = {'pearl': ('Pérola', 'Pearl'), 'fire': ('Fogo', 'Fire'), 'ice': ('Gelo', 'Ice'), 'glow': ('Brilho', 'Glow'), 'wind': ('Vento', 'Wind'), 'sonic': ('Sonora', 'Sonic'), 'tnt': ('TNT', 'TNT'),
  'potion_normal': ('Poção', 'Potion'), 'potion_splash': ('Poção Arremessável', 'Splash Potion'), 'potion_lingering': ('Poção Prolongada', 'Lingering Potion')}
cores = {'white': ('Branca', 'White'), 'orange': ('Laranja', 'Orange'), 'magenta': ('Magenta', 'Magenta'), 'light_blue': ('Azul Claro', 'Light Blue'), 'yellow': ('Amarela', 'Yellow'),
  'lime': ('Lima', 'Lime'), 'pink': ('Rosa', 'Pink'), 'gray': ('Cinza', 'Gray'), 'light_gray': ('Cinza Claro', 'Light Gray'), 'cyan': ('Ciano', 'Cyan'), 'purple': ('Roxa', 'Purple'),
  'blue': ('Azul', 'Blue'), 'brown': ('Marrom', 'Brown'), 'green': ('Verde', 'Green'), 'red': ('Vermelha', 'Red'), 'black': ('Preta', 'Black')}
for k, lang in enumerate(('pt_br', 'en_us')):
    d = {"item.flecheiro.flecha": ("Flecha", "Arrow")[k], "entity.flecheiro.flecha": ("Flecha", "Arrow")[k],
         "container.flecheiro": ("Mesa de Flecheiro", "Fletching Table")[k],
         "flecheiro.nome": ("Flecha de %s", "%s Arrow")[k], "flecheiro.nome_extra": ("Flecha de %s (%s)", "%s Arrow (%s)")[k],
         "gamerule.flecheiro.tnt_quebra_blocos": ("Flecha de TNT quebra blocos", "TNT arrows break blocks")[k]}
    for t, v in tipos.items(): d[f"flecheiro.ponta.{t}"] = v[k]
    for t, v in extras.items(): d[f"flecheiro.extra.{t}"] = v[k]
    for t, v in cores.items(): d[f"flecheiro.extra.dye_{t}"] = v[k]
    w(f'{RES}/assets/flecheiro/lang/{lang}.json', d)

import json as _j
for _l, _n in (('pt_br', {'item.vanillalike.illusioner_spawn_egg': 'Ovo de Ilusionista', 'item.vanillalike.penguin_spawn_egg': 'Ovo de Pinguim', 'entity.vanillalike.penguin': 'Pinguim', 'item.vanillalike.geomancer_spawn_egg': 'Ovo de Geomante', 'item.vanillalike.enchanter_spawn_egg': 'Ovo de Enchanter', 'entity.vanillalike.geomancer': 'Geomante', 'entity.vanillalike.polar_mount': 'Urso Polar de Montaria', 'item.vanillalike.polar_mount_spawn_egg': 'Ovo de Jóquei de Urso Polar', 'item.vanillalike.cod_on_a_stick': 'Vara com Bacalhau', 'entity.vanillalike.enchanter': 'Enchanter', 'entity.vanillalike.column': 'Coluna de Pedra', 'item.vanillalike.magnetic_stone': 'Pedra Magnética', 'item.vanillalike.blessing_book': 'Livro de Bênçãos', 'item.vanillalike.winter_gem': 'Gema do Inverno'}), ('en_us', {'item.vanillalike.illusioner_spawn_egg': 'Illusioner Spawn Egg', 'item.vanillalike.penguin_spawn_egg': 'Penguin Spawn Egg', 'entity.vanillalike.penguin': 'Penguin', 'item.vanillalike.geomancer_spawn_egg': 'Geomancer Spawn Egg', 'item.vanillalike.enchanter_spawn_egg': 'Enchanter Spawn Egg', 'entity.vanillalike.geomancer': 'Geomancer', 'entity.vanillalike.polar_mount': 'Polar Bear Mount', 'item.vanillalike.polar_mount_spawn_egg': 'Polar Bear Jockey Spawn Egg', 'item.vanillalike.cod_on_a_stick': 'Cod on a Stick', 'entity.vanillalike.enchanter': 'Enchanter', 'entity.vanillalike.column': 'Stone Column', 'item.vanillalike.magnetic_stone': 'Magnetic Stone', 'item.vanillalike.blessing_book': 'Book of Blessings', 'item.vanillalike.winter_gem': 'Winter Gem'})):
    os.makedirs('src/main/resources/assets/vanillalike/lang', exist_ok=True)
    with open('src/main/resources/assets/vanillalike/lang/%s.json' % _l, 'w') as _f: _j.dump(_n, _f, ensure_ascii=False, indent=1)

for _n, _itens in (('geomancer', [{"type": "minecraft:item", "name": "vanillalike:magnetic_stone"}]),
                   ('enchanter', [{"type": "minecraft:item", "name": "vanillalike:blessing_book"},
                                  {"type": "minecraft:item", "name": "minecraft:book", "modifier": {"type": "minecraft:enchant_randomly", "options": "#minecraft:tradeable"}}])):
    os.makedirs('src/main/resources/data/vanillalike/loot_table/entities', exist_ok=True)
    with open('src/main/resources/data/vanillalike/loot_table/entities/%s.json' % _n, 'w') as _f:
        _j.dump({"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [_i]} for _i in _itens]}, _f, indent=1)

for _p, _d in (
        ('data/vanillalike/recipe/cod_on_a_stick', {"type": "minecraft:crafting_shaped", "key": {"#": "minecraft:fishing_rod", "X": "minecraft:cod"},
            "pattern": ["# ", " X"], "result": {"id": "vanillalike:cod_on_a_stick"}}),
        ('data/vanillalike/loot_table/entities/polar_mount', {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [
            {"type": "minecraft:item", "name": "minecraft:cod", "weight": 3}, {"type": "minecraft:item", "name": "minecraft:salmon"}]}]}),
        ('data/minecraft/tags/entity_type/can_equip_saddle', {"values": ["vanillalike:polar_mount"]}),
        ('data/minecraft/tags/entity_type/freeze_immune_entity_types', {"values": ["iceologer:iceologer", "vanillalike:polar_mount", "vanillalike:penguin"]})):
    os.makedirs(os.path.dirname('src/main/resources/' + _p), exist_ok=True)
    with open('src/main/resources/' + _p + '.json', 'w') as _f:
        _j.dump(_d, _f, indent=1)
