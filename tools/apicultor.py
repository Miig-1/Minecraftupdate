"""Apicultor: roupa do aldeao, trocas e dados. A bancada e a colmeia do jogo."""
V = 'src/main/resources/assets/vanillalike'
D = 'src/main/resources/data'
import random as _r
_rnd = _r.Random(11)

def _mult(img, x, y, f):
    c = img.getpixel((x, y))
    img.putpixel((x, y), tuple(min(255, int(v * f)) for v in c[:3]) + (c[3],))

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
# so as pecas do oficio: o resto fica transparente para aparecer a roupa do bioma
def _limpo(x0, y0, w, h):
    for y in range(h):
        for x in range(w): roupa.putpixel((x0 + x, y0 + y), (0, 0, 0, 0))
# cinto em volta da jaqueta e alcas cruzadas atras
for x in range(28):
    ponto(x, 52, COURO[1 + (x % 5 == 0)]); ponto(x, 53, COURO[2 if x % 2 else 0])
for k in range(8):
    ponto(20 + k, 44 + k, COURO[3 - k % 2]); ponto(27 - k, 44 + k, COURO[2 - k % 2])
# avental de couro com alcas, barra gasta e bolso de favo
pintar(7, 49, 6, 13, COURO, base=4, queda=2.4)
for x in (7, 12):
    for y in range(44, 49): ponto(x, y, COURO[2 + y % 2])
for x in (7, 9, 12): ponto(x, 62, COURO[1])
for x, y, k in ((9, 55, 5), (10, 55, 4), (8, 56, 4), (9, 56, 2), (10, 56, 2), (11, 56, 3), (8, 57, 3), (9, 57, 5), (10, 57, 4), (11, 57, 1), (9, 58, 2), (10, 58, 1)):
    ponto(x, y, MEL[k])
# gola de linho
for x in range(6, 14): ponto(x, 44, LINHO[3 + x % 2])
for x in (7, 8, 11, 12): ponto(x, 45, LINHO[2 + x % 2])
# punhos de linho e luvas (bracos soltos do aldeao zumbi e bracos cruzados)
pintar(52, 22, 4, 4, LUVA)
for x in range(44, 60):
    ponto(x, 31, LINHO[3 + x % 2])
    for y in (32, 33): ponto(x, y, LUVA[3 - (y - 32) + _rnd.choice((0, 0, 1))])
for y in range(42, 46):
    for x in (47, 48, 59, 60): ponto(x, y, LUVA[4 - (y - 42)])
    ponto(46, y, LINHO[3 + y % 2]); ponto(49, y, LINHO[3 + y % 2])
# botas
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
# bordas da aba (espessura 1): sem isto as duas faces pareciam dois chapeus
for k in range(16):
    for x, y in ((31 + k, 47), (47 + k, 47), (30, 48 + k), (47, 48 + k)):
        ponto(x, y, PALHA[2 + k % 2])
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

salvar(f'{D}/minecraft/tags/point_of_interest_type/acquirable_job_site.json', {'values': ['minecraft:beehive']})
import json as _json
for _l, _prof in (('pt_br', 'Apicultor'), ('en_us', 'Beekeeper')):
    with open(f'{V}/lang/{_l}.json') as _f: _d = _json.load(_f)
    _d['entity.vanillalike.villager.beekeeper'] = _prof
    with open(f'{V}/lang/{_l}.json', 'w') as _f: _json.dump(_d, _f, ensure_ascii=False, indent=1)
