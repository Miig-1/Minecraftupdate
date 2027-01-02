"""Apicultor: colmeia artificial (texturas montadas das do jogo), roupa do aldeao, trocas e dados."""
V = 'src/main/resources/assets/vanillalike'
D = 'src/main/resources/data'
import random as _r
_rnd = _r.Random(11)

def _bloco(n): return abrir(f'assets/minecraft/textures/block/{n}.png').crop((0, 0, 16, 16))
def _tingir(img, cor, forca):
    o = img.copy()
    for y in range(o.height):
        for x in range(o.width):
            c = o.getpixel((x, y))
            if c[3]:
                l = lum(c) / 180
                o.putpixel((x, y), tuple(int(c[i] * (1 - forca) + min(255, cor[i] * l) * forca) for i in range(3)) + (c[3],))
    return o
def _mult(img, x, y, f):
    c = img.getpixel((x, y))
    img.putpixel((x, y), tuple(min(255, int(v * f)) for v in c[:3]) + (c[3],))

# caixas empilhadas: tabuas claras com emendas, puxador e cera nos cantos
caixa = _tingir(_bloco('birch_planks'), (226, 182, 104), .65)
favo = _bloco('honeycomb_block')
for x in range(16):
    _mult(caixa, x, 7, .62); _mult(caixa, x, 12, .62)       # emendas das duas caixas (y 7 e 12 = alturas 9 e 4)
    _mult(caixa, x, 8, 1.16); _mult(caixa, x, 2, 1.12)
for y in (4, 9):                                            # puxadores
    for x in range(6, 10): _mult(caixa, x, y, .5); _mult(caixa, x, y + 1, 1.15)
for x, y in ((2, 11), (3, 11), (2, 10), (12, 6), (13, 6), (13, 5), (3, 6), (12, 11)):
    caixa.putpixel((x, y), favo.getpixel((x, y)))
frente = caixa.copy()
for x in range(5, 11):                                      # entrada das abelhas (altura 4 a 6)
    frente.putpixel((x, 10), (74, 45, 20, 255)); frente.putpixel((x, 11), (40, 24, 12, 255))
for x in (4, 11): frente.putpixel((x, 11), favo.getpixel((x, 11)))
teto = _tingir(_bloco('spruce_planks'), (150, 98, 54), .35)
for x in range(16): _mult(teto, x, 0, 1.22); _mult(teto, x, 1, .7)
perna = _bloco('stripped_spruce_log')
mel = _bloco('honey_block_top')
gotas = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for x, comp in ((3, 2), (4, 3), (5, 1), (8, 1), (11, 4), (12, 2)):   # mel escorrendo, em 2D
    for k in range(comp):
        y = 2 + k
        c = mel.getpixel((x, y))
        f = 1.15 - k * .13 + (.2 if k == comp - 1 else 0)
        gotas.putpixel((x, y), tuple(min(255, int(v * f)) for v in c[:3]) + (235,))

os.makedirs(V + '/textures/block', exist_ok=True)
for n, t in (('caixa', caixa), ('frente', frente), ('teto', teto), ('perna', perna), ('gotas', gotas)):
    t.save(f'{V}/textures/block/artificial_hive_{n}.png')

def _el(de, ate, tex, faces=('north', 'south', 'east', 'west', 'up', 'down'), norte=None):
    return {'from': de, 'to': ate, 'faces': {f: {'texture': norte if f == 'north' and norte else tex} for f in faces}}
els = [_el([x, 0, z], [x + 2, 3, z + 2], '#perna') for x in (2, 12) for z in (2, 12)]
els += [_el([1, 3, 0], [15, 4, 15], '#teto'), _el([2, 4, 2], [14, 14, 14], '#caixa', norte='#frente'),
        _el([.5, 14, .5], [15.5, 16, 15.5], '#teto'), _el([2, 10, 1.9], [14, 14, 1.9], '#gotas', ('north',))]
salvar(V + '/models/block/artificial_hive.json', {'parent': 'minecraft:block/block', 'elements': els, 'textures': {
    **{k: f'vanillalike:block/artificial_hive_{k}' for k in ('caixa', 'frente', 'teto', 'perna', 'gotas')},
    'particle': 'vanillalike:block/artificial_hive_caixa'}})
salvar(V + '/blockstates/artificial_hive.json', {'variants': {f'facing={d}': {'model': 'vanillalike:block/artificial_hive', **({'y': y} if y else {})}
       for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
salvar(V + '/items/artificial_hive.json', {'model': {'type': 'minecraft:model', 'model': 'vanillalike:block/artificial_hive'}})

# ---- roupa do aldeao (64x64, mesmas posicoes das roupas do jogo) ----
roupa = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
def rampa(base, passo=11, n=6): return [tuple(max(0, min(255, v + (k - 3) * passo)) for v in base) for k in range(n)]
LINHO, COURO, PALHA, LUVA = rampa((222, 214, 188)), rampa((176, 112, 40), 14), rampa((214, 176, 92), 14), rampa((108, 74, 46), 10)
MEL, TELA = rampa((236, 170, 40), 16), (70, 66, 58)
def pintar(x0, y0, w, h, tons, grao=(-1, 0, 0, 0, 1), base=3.6, queda=2.2):
    for y in range(h):
        for x in range(w):
            k = base - queda * y / max(1, h - 1) - (1 if x in (0, w - 1) and w > 2 else 0) + _rnd.choice(grao)
            roupa.putpixel((x0 + x, y0 + y), tons[max(0, min(5, int(round(k))))] + (255,))
def ponto(x, y, cor): roupa.putpixel((x, y), tuple(cor) + (255,))
# corpo e jaqueta longa de linho, acolchoada
pintar(22, 20, 8, 6, LINHO, base=4); pintar(30, 20, 8, 6, LINHO, base=2)
for x0, w in ((16, 6), (22, 8), (30, 6), (36, 8)): pintar(x0, 26, w, 12, LINHO)
for x0, w in ((0, 6), (6, 8), (14, 6), (20, 8)):
    pintar(x0, 44, w, 18, LINHO, base=3.8, queda=2.6)
    for x in range(w):
        for y in range(3, 16, 5): ponto(x0 + x, 44 + y + (x % 2), LINHO[1])          # costuras
        if x % 3 != 1: ponto(x0 + x, 61, LINHO[0])                                   # barra desfiada
    for x in range(w): ponto(x0 + x, 52, COURO[1]); ponto(x0 + x, 53, COURO[2 if x % 2 else 0])   # cinto
# avental de couro com bolso de favo
pintar(7, 53, 6, 8, COURO, base=4)
for x in (7, 12): 
    for y in range(44, 52): ponto(x, y, COURO[2 + y % 2])
for x, y, k in ((9, 55, 5), (10, 55, 4), (8, 56, 4), (9, 56, 2), (10, 56, 2), (11, 56, 3), (8, 57, 3), (9, 57, 5), (10, 57, 4), (11, 57, 1), (9, 58, 2), (10, 58, 1)):
    ponto(x, y, MEL[k])
# gola
for x in range(8, 12): ponto(x, 44, MEL[3 + x % 2])
# bracos: mangas e luvas
pintar(48, 22, 4, 4, LINHO, base=4); pintar(52, 22, 4, 4, LUVA)
pintar(44, 26, 16, 12, LINHO)
for x in range(44, 60):
    ponto(x, 31, LINHO[1])
    for y in (32, 33): ponto(x, y, LUVA[3 - (y - 32) + _rnd.choice((0, 0, 1))])
pintar(44, 38, 8, 4, LINHO, base=4); pintar(52, 38, 8, 4, LINHO, base=2)
pintar(40, 42, 24, 4, LINHO)
for y in range(42, 46):
    for x in list(range(47, 49)) + list(range(59, 61)): ponto(x, y, LUVA[4 - (y - 42)])
# pernas: calca e botas
pintar(0, 26, 16, 12, rampa((116, 98, 72), 9))
for x in range(16):
    ponto(x, 33, LUVA[4])
    for y in range(34, 38): ponto(x, y, LUVA[max(0, 3 - (y - 34) + _rnd.choice((-1, 0, 0)))])
# chapeu de palha (copa) e tela
pintar(40, 0, 8, 8, PALHA, base=4, queda=1.4)
for y in range(8):
    for x in range(8):
        if (x + y) % 2 == 0: _mult(roupa, 40 + x, y, .88)
for x0 in (32, 40, 48, 56):
    pintar(x0, 8, 8, 3, PALHA, base=4, queda=1.6)
    for x in range(8): ponto(x0 + x, 10, COURO[1 + (x % 3 == 0)])
    for y in range(11, 18):
        for x in range(8):
            if (x + y) % 2 == 0 and (x0 != 40 or y > 16 or x in (0, 7) or (x + y) % 4 == 0):
                ponto(x0 + x, y, [v + _rnd.choice((-8, 0, 8)) for v in TELA])
    for x in range(8): ponto(x0 + x, 17, LINHO[2 + x % 2])
# aba do chapeu (plano 16x16)
for x0 in (31, 48):
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 7 and (abs(x - 7.5) > 6 and abs(y - 7.5) > 6): continue
            k = 5 - int(d > 4) - int(d > 6) * 2 + _rnd.choice((-1, 0, 0))
            if (x + y) % 2 == 0: k -= 1
            ponto(x0 + x, 48 + y, PALHA[max(0, min(5, k))])
for pasta in ('villager', 'zombie_villager'):
    os.makedirs(f'{V}/textures/entity/{pasta}/profession', exist_ok=True)
    roupa.save(f'{V}/textures/entity/{pasta}/profession/beekeeper.png')
    salvar(f'{V}/textures/entity/{pasta}/profession/beekeeper.png.mcmeta', {'villager': {'hat': 'full'}})

# ---- trocas ----
def _c(n): return 'minecraft:' + n
def vende(item, qtd, preco): return ('emerald', preco, item, qtd)
def compra(item, qtd): return (item, qtd, 'emerald', 1)
NIVEIS = {
    1: [compra('dandelion', 12), compra('poppy', 12), vende('glass_bottle', 6, 1), vende('oxeye_daisy', 4, 1), vende('cornflower', 4, 1), vende('allium', 4, 1)],
    2: [compra('honeycomb', 8), vende('campfire', 1, 2), vende('shears', 1, 3), vende('sunflower', 2, 1), vende('lilac', 2, 1), vende('rose_bush', 2, 1), vende('peony', 2, 1)],
    3: [compra('honey_bottle', 4), vende('honey_bottle', 3, 3), vende('flowering_azalea_leaves', 4, 2), vende('cherry_leaves', 4, 2), vende('pink_petals', 8, 2), vende('candle', 3, 2)],
    4: [vende('honeycomb_block', 2, 4), vende('honey_block', 2, 4), vende('soul_campfire', 1, 3), vende('wildflowers', 8, 3), vende('flowering_azalea', 2, 3), vende('lead', 2, 4)],
    5: [vende('beehive', 1, 8), vende('bee_nest', 1, 14), vende('spore_blossom', 1, 6), vende('torchflower', 2, 6)],
}
for nivel, lista in NIVEIS.items():
    ids = []
    for quer, n, da, m in lista:
        nome = f'beekeeper/{nivel}/{quer}_{da}'
        ids.append('vanillalike:' + nome)
        salvar(f'{D}/vanillalike/villager_trade/{nome}.json', {'wants': {'id': _c(quer), 'count': n}, 'gives': {'id': _c(da), 'count': m},
               'max_uses': 16 if nivel == 1 else 12, 'reputation_discount': 0.05, 'xp': {1: 2, 2: 10, 3: 15, 4: 20, 5: 30}[nivel]})
    salvar(f'{D}/vanillalike/tags/villager_trade/beekeeper/level_{nivel}.json', {'values': ids})
    salvar(f'{D}/vanillalike/trade_set/beekeeper/level_{nivel}.json', {'amount': 2,
           'random_sequence': f'vanillalike:trade_set/beekeeper/level_{nivel}', 'trades': f'#vanillalike:beekeeper/level_{nivel}'})

salvar(f'{D}/minecraft/tags/point_of_interest_type/acquirable_job_site.json', {'values': ['vanillalike:beekeeper']})
salvar(f'{D}/minecraft/tags/block/mineable/axe.json', {'values': ['vanillalike:artificial_hive']})
salvar(f'{D}/vanillalike/loot_table/blocks/artificial_hive.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1,
       'entries': [{'type': 'minecraft:item', 'name': 'vanillalike:artificial_hive'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
salvar(f'{D}/vanillalike/recipe/artificial_hive.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc',
       'key': {'S': '#minecraft:wooden_slabs', 'P': '#minecraft:planks', 'H': 'minecraft:honeycomb', 'V': 'minecraft:stick'},
       'pattern': ['SSS', 'PHP', 'V V'], 'result': {'id': 'vanillalike:artificial_hive'}})
import json as _json
for _l, _bloco_n, _prof in (('pt_br', 'Colmeia Artificial', 'Apicultor'), ('en_us', 'Artificial Hive', 'Beekeeper')):
    with open(f'{V}/lang/{_l}.json') as _f: _d = _json.load(_f)
    _d['block.vanillalike.artificial_hive'] = _bloco_n
    _d['entity.vanillalike.villager.beekeeper'] = _prof
    with open(f'{V}/lang/{_l}.json', 'w') as _f: _json.dump(_d, _f, ensure_ascii=False, indent=1)
