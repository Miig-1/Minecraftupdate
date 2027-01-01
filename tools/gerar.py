"""Recolore a flecha do proprio jogo na hora de compilar (nenhuma textura do jogo fica no repositorio)."""
import glob, io, json, os, zipfile
from PIL import Image

jars = glob.glob(os.path.expanduser('~/.gradle/**/*.jar'), recursive=True) + glob.glob('.gradle/**/*.jar', recursive=True)
def abrir(nome):
    for j in jars:
        if 'minecraft' not in j: continue
        with zipfile.ZipFile(j) as z:
            if nome in z.namelist():
                return Image.open(io.BytesIO(z.read(nome))).convert('RGBA')
    raise SystemExit('nao achei ' + nome)

item = abrir('assets/minecraft/textures/item/arrow.png').crop((0, 0, 16, 16))
ent = abrir('assets/minecraft/textures/entity/projectiles/arrow.png')
part = abrir('assets/minecraft/textures/item/tipped_arrow_head.png').crop((0, 0, 16, 16))
R = 'src/main/resources/assets/flecheiro'

def lum(c): return .3 * c[0] + .59 * c[1] + .11 * c[2]
def cinza(c): return c[3] > 0 and max(c[:3]) - min(c[:3]) < 12
def tons(c): return [tuple(min(255, int(v * f)) for v in c) for f in (.4, .65, 1, 1.25)]

pontas = {'flint': tons((80, 80, 86)), 'stone': tons((135, 135, 135)), 'copper': tons((205, 108, 72)),
          'iron': tons((205, 205, 212)), 'gold': tons((245, 195, 35)), 'diamond': tons((70, 215, 210))}
corantes = {'white': 0xF9FFFE, 'orange': 0xF9801D, 'magenta': 0xC74EBD, 'light_blue': 0x3AB3DA, 'yellow': 0xFED83D,
            'lime': 0x80C71F, 'pink': 0xF38BAA, 'gray': 0x474F52, 'light_gray': 0x9D9D97, 'cyan': 0x169C9C,
            'purple': 0x8932B8, 'blue': 0x3C44AA, 'brown': 0x835432, 'green': 0x5E7C16, 'red': 0xB02E26, 'black': 0x1D1D21}
penas = {'none': None,
         'pearl': [(4, 40, 35), (12, 90, 75), (25, 150, 125), (45, 205, 175)],
         'fire': [(150, 35, 5), (225, 90, 10), (255, 165, 25), (255, 235, 130)],
         'ice': [(70, 85, 160), (110, 140, 215), (150, 185, 250), (200, 220, 255)],
         'glow': [(120, 60, 5), (190, 120, 20), (220, 180, 40), (255, 245, 110)],
         'wind': [(130, 145, 170), (170, 185, 215), (215, 225, 250), (240, 244, 255)],
         'sonic': [(3, 18, 26), (8, 45, 60), (14, 78, 95), (30, 135, 150)],
         'tnt': [(90, 15, 10), (200, 40, 25), (235, 70, 45), (245, 240, 235)]}
for n, c in corantes.items():
    penas['dye_' + n] = tons(((c >> 16) & 255, (c >> 8) & 255, c & 255))

def pintar(base, pontos, pal):
    valores = sorted({lum(base.getpixel(p)) for p in pontos})
    pal = sorted(pal, key=lum)
    def aplicar(im):
        for p in pontos:
            i = valores.index(lum(base.getpixel(p)))
            c = pal[round(i * (len(pal) - 1) / max(1, len(valores) - 1))]
            im.putpixel(p, tuple(c[:3]) + (base.getpixel(p)[3],))
    return aplicar

W, H = item.size
px = [(x, y) for y in range(H) for x in range(W) if item.getpixel((x, y))[3]]
ponta_i = [p for p in px if cinza(item.getpixel(p)) and p[0] >= 8 and p[1] < 8]
pena_i = [p for p in px if cinza(item.getpixel(p)) and p[0] < 8 and p[1] >= 8]
faixa = [p for p in px if p not in ponta_i and p not in pena_i and 6 <= p[0] <= 8]
ew, eh = ent.size
ex = [(x, y) for y in range(eh) for x in range(ew) if cinza(ent.getpixel((x, y)))]
ponta_e = [p for p in ex if p[0] >= 10 and p[1] < 5]
pena_e = [p for p in ex if p[0] < 6]
faixa_e = [(x, y) for y in range(5) for x in range(6, 9) if ent.getpixel((x, y))[3]]

def salvar(caminho, obj):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    if isinstance(obj, Image.Image): obj.save(caminho)
    else:
        with open(caminho, 'w') as f: json.dump(obj, f)

mascara = Image.new('RGBA', (W, H))
for y in range(H):
    for x in range(W):
        c = part.getpixel((x, y))
        if c[3] and not item.getpixel((x, y))[3] and not (x >= 9 and y <= 6):
            mascara.putpixel((x, y), c)
salvar(f'{R}/textures/item/particulas.png', mascara)

casos = []
for t, pt in pontas.items():
    for e, pe in penas.items():
        i, a = item.copy(), ent.copy()
        pintar(item, ponta_i, pt)(i); pintar(ent, ponta_e, pt)(a)
        if pe:
            pintar(item, pena_i, pe)(i); pintar(ent, pena_e, pe)(a)
            if e.startswith('dye_'):
                for p in faixa: i.putpixel(p, tuple(pe[2 if lum(item.getpixel(p)) > 60 else 1][:3]) + (255,))
                for p in faixa_e: a.putpixel(p, tuple(pe[2][:3]) + (255,))
        nome = f'{t}_{e}'
        salvar(f'{R}/textures/item/{nome}.png', i)
        salvar(f'{R}/textures/entity/{nome}.png', a)
        salvar(f'{R}/models/item/{nome}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'flecheiro:item/{nome}'}})
        casos.append({'when': f'{t}/{e}', 'model': {'type': 'minecraft:model', 'model': f'flecheiro:item/{nome}'}})
    nome = f'{t}_potion'
    salvar(f'{R}/models/item/{nome}.json', {'parent': 'minecraft:item/generated',
           'textures': {'layer0': f'flecheiro:item/{t}_none', 'layer1': 'flecheiro:item/particulas'}})
    casos.append({'when': f'{t}/potion', 'model': {'type': 'minecraft:model', 'model': f'flecheiro:item/{nome}',
                  'tints': [{'type': 'minecraft:constant', 'value': -1}, {'type': 'minecraft:potion', 'default': -13083194}]}})
salvar(f'{R}/items/flecha.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:custom_model_data', 'index': 0,
       'cases': casos, 'fallback': {'type': 'minecraft:model', 'model': 'minecraft:item/arrow'}}})
print('pontos', len(ponta_i), len(pena_i), len(ponta_e), len(pena_e), 'modelos', len(casos))

# icone do efeito Resistencia ao Frio: o de resistencia ao fogo, em tons de azul
ic = abrir('assets/minecraft/textures/mob_effect/fire_resistance.png')
for y in range(ic.height):
    for x in range(ic.width):
        c = ic.getpixel((x, y))
        if c[3]:
            v = lum(c) / 255
            ic.putpixel((x, y), (int(60 + 180 * v * v), int(110 + 145 * v), int(170 + 85 * v), c[3]))
os.makedirs('src/main/resources/assets/iceologer/textures/mob_effect', exist_ok=True)
ic.save('src/main/resources/assets/iceologer/textures/mob_effect/resistencia_frio.png')

# ovos proprios: a forma do ovo do evoker, repintada com as cores de cada mob
def repintar(img, paleta):
    out = img.copy()
    vs = sorted({lum(img.getpixel((x, y))) for y in range(img.height) for x in range(img.width) if img.getpixel((x, y))[3]})
    for y in range(img.height):
        for x in range(img.width):
            c = img.getpixel((x, y))
            if c[3]:
                k = vs.index(lum(c)) / max(1, len(vs) - 1) * (len(paleta) - 1)
                a, f = int(k), k - int(k)
                b = min(a + 1, len(paleta) - 1)
                out.putpixel((x, y), tuple(int(paleta[a][i] * (1 - f) + paleta[b][i] * f) for i in range(3)) + (c[3],))
    return out

A = 'src/main/resources/assets/vanillalike'
base = abrir('assets/minecraft/textures/item/evoker_spawn_egg.png')
for mob, pal in {'iceologer': [(20, 40, 90), (60, 120, 190), (130, 200, 240), (235, 250, 255)],
                 'illusioner': [(10, 25, 60), (30, 70, 150), (70, 130, 200), (190, 205, 225)],
                 'geomancer': [(35, 30, 30), (95, 85, 80), (150, 145, 140), (235, 150, 225)],
                 'enchanter': [(35, 5, 15), (110, 20, 45), (170, 40, 65), (250, 200, 60)],
                 'penguin': [(12, 12, 18), (45, 48, 58), (230, 232, 235), (250, 190, 30)]}.items():
    n = mob + '_spawn_egg'
    os.makedirs(A + '/textures/item', exist_ok=True)
    repintar(base, pal).save(f'{A}/textures/item/{n}.png')
    salvar(f'{A}/models/item/{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'vanillalike:item/{n}'}})
    ns = 'iceologer' if mob == 'iceologer' else 'vanillalike'
    salvar(f'src/main/resources/assets/{ns}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'vanillalike:item/{n}'}})

# totens novos: o totem do jogo repintado; os olhos verdes ganham outra cor
base = abrir('assets/minecraft/textures/item/totem_of_undying.png')
for n, corpo, olhos in (('totem_desenterrado', [(45, 28, 16), (95, 62, 36), (140, 98, 60), (190, 150, 105)], (220, 35, 25)),
                        ('totem_encantado', [(55, 6, 22), (120, 16, 48), (170, 32, 68), (235, 120, 140)], (130, 215, 255))):
    img = repintar(base, corpo)
    for y in range(base.height):
        for x in range(base.width):
            c = base.getpixel((x, y))
            if c[3] and c[1] > c[0] * 1.15 and c[1] > c[2] * 1.1:
                f = .6 + .4 * c[1] / 255
                img.putpixel((x, y), tuple(int(v * f) for v in olhos) + (c[3],))
    os.makedirs(A + '/textures/item', exist_ok=True)
    img.save(f'{A}/textures/item/{n}.png')
    salvar(f'{A}/models/item/{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'vanillalike:item/{n}'}})
    salvar(f'{A}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'vanillalike:item/{n}'}})

exec(open('tools/fossil.py').read())
