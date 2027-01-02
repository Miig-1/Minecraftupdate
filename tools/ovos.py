# ovos proprios, no estilo dos do jogo: o illager mantem o rosto e troca a roupa/capuz
import random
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
evoker = abrir('assets/minecraft/textures/item/evoker_spawn_egg.png')
rnd = random.Random(3)
dentro = {(x, y) for y in range(16) for x in range(16) if evoker.getpixel((x, y))[3]}

def tom(rampa, x, y, extra=0):
    # luz de cima e da esquerda, com graozinho
    v = 1.0 - (y / 15) * .8 - (x - 8) / 22 + rnd.uniform(-.16, .16) + extra
    return rampa[max(0, min(len(rampa) - 1, int(v * len(rampa))))] + (255,)

def roupa(img, principal, detalhe):
    for (x, y) in dentro:
        if y < 9 or (6 <= x <= 9 and y <= 12): continue
        r, g, b, _ = evoker.getpixel((x, y))
        if r > g > b and r - b > 40: img.putpixel((x, y), tom(detalhe, x, y, .25))
        elif lum((r, g, b)) < 45: img.putpixel((x, y), tom(principal, x, y, .2))

def capuz(img, rampa, borda):
    rosto = {(x, y) for (x, y) in dentro if 4 <= x <= 11 and 4 <= y <= 12 and not (y == 4 and x in (4, 11))}
    pano = {(x, y) for (x, y) in dentro if (x, y) not in rosto and y <= 10}
    pano |= {(7, 0), (8, 0)}
    for (x, y) in pano:
        na_borda = any((x + dx, y + dy) in rosto for dx, dy in ((1, 0), (-1, 0), (0, 1)))
        img.putpixel((x, y), tom(borda if na_borda else rampa, x, y, .15))

def olhos(img, fora, iris):
    for x in (4, 11): img.putpixel((x, 5), fora + (255,))
    for x in (5, 10): img.putpixel((x, 5), iris + (255,))

ovos = {}
# Iceologer: capuz azul claro com borda de pelo branco
i = evoker.copy()
roupa(i, [(22, 40, 82), (34, 62, 112), (52, 92, 148), (78, 128, 182)], [(120, 190, 225), (165, 220, 242), (215, 242, 252)])
capuz(i, [(40, 82, 142), (64, 120, 178), (96, 156, 206), (134, 190, 228), (172, 214, 240)], [(168, 182, 200), (205, 216, 228), (232, 239, 246), (252, 253, 255)])
olhos(i, (232, 246, 255), (60, 130, 200))
ovos['iceologer'] = i
# Ilusionista: capuz roxo com sombra grafite no rosto e roupa roxa, como a textura nova dele
abrir('assets/minecraft/textures/entity/illager/illusioner.png')  # confere que o caminho que substituimos existe
i = evoker.copy()
roupa(i, [(24, 14, 26), (38, 22, 40), (58, 36, 60), (84, 54, 86)], [(52, 92, 94), (80, 124, 126), (122, 160, 160)])
capuz(i, [(34, 18, 36), (48, 28, 52), (66, 40, 70), (84, 54, 86), (104, 68, 106)], [(22, 26, 26), (34, 40, 40), (50, 58, 58)])
olhos(i, (232, 214, 196), (170, 40, 90))
ovos['illusioner'] = i
# Geomante: roupa de couro marrom, sobrancelhas pesadas e colar de cristais
i = evoker.copy()
roupa(i, [(46, 24, 16), (72, 40, 24), (100, 58, 34), (128, 78, 46)], [(86, 52, 30), (124, 82, 50), (158, 112, 72)])
for x in (3, 4, 5, 10, 11, 12): i.putpixel((x, 4), ((36, 38, 42) if x % 3 else (56, 58, 62)) + (255,))
olhos(i, (250, 250, 255), (160, 100, 190))
for k, (x, y) in enumerate(((2, 9), (3, 11), (4, 12), (5, 13), (10, 13), (11, 12), (12, 11), (13, 9), (7, 13), (8, 14))):
    i.putpixel((x, y), [(178, 92, 184), (226, 136, 222), (250, 196, 244)][k % 3] + (255,))
ovos['geomancer'] = i
# Enchanter: chapeu carmim com a joia, gola carmim e ouro
i = evoker.copy()
carmim = [(58, 6, 24), (92, 12, 36), (126, 22, 50), (158, 36, 66), (186, 56, 84)]
ouro = [(150, 100, 24), (200, 146, 36), (240, 192, 66), (255, 226, 120)]
roupa(i, carmim, ouro)
for y in range(4):
    for x in range(4, 12): i.putpixel((x, y), tom(carmim, x, y, -.05))
for x in range(3, 13): i.putpixel((x, 4), tom(ouro, x, 4, .1))
for (x, y), c in {(7, 1): (255, 255, 255), (8, 1): (222, 214, 255), (7, 2): (222, 214, 255), (8, 2): (160, 145, 230)}.items():
    i.putpixel((x, y), c + (255,))
olhos(i, (240, 244, 240), (38, 110, 80))
for x in (7, 8): i.putpixel((x, 13), (255, 226, 120, 255))
ovos['enchanter'] = i
# Pinguim: no estilo da galinha e do papagaio
desenho = [
    '................',
    '.y....kkkk....y.',
    '.yy..kKKKKk..yy.',
    '..yyykKKKKkyyy..',
    '...YyyKKKKyyY...',
    '...kkeKKKKekk...',
    '...kkkKrrKkkk...',
    '..akKwwRRwwKka..',
    '..akwwwwwwwwka..',
    '..akwwwwwwswka..',
    '..akwswwwwwwka..',
    '..akkwwwwswkka..',
    '...kkswwwwskk...',
    '....kkssSskk....',
    '....pPp..pPp....',
    '................']
cores_p = {'k': (24, 22, 34), 'K': (46, 45, 58), 'a': (62, 66, 92), 'w': (230, 230, 214), 's': (178, 194, 182), 'S': (150, 166, 164),
           'y': (236, 190, 56), 'Y': (180, 126, 20), 'e': (235, 238, 240), 'r': (204, 60, 44), 'R': (122, 20, 18), 'p': (226, 122, 156), 'P': (168, 84, 124)}
i = evoker.copy()
for y, linha in enumerate(desenho):
    for x, ch in enumerate(linha):
        if ch == '.':
            i.putpixel((x, y), (0, 0, 0, 0))
            continue
        d = int((7 - y) * 2.2 + (7.5 - x) * 1.2) + rnd.choice((-7, 0, 0, 7))
        i.putpixel((x, y), tuple(max(0, min(255, v + d)) for v in cores_p[ch]) + (255,))
ovos['penguin'] = i

# Urso de montaria: o ovo do urso polar com a manta e os dois assentos
i = abrir('assets/minecraft/textures/item/polar_bear_spawn_egg.png')
corpo = [(x, y) for y in range(16) for x in range(16) if i.getpixel((x, y))[3]]
pano = [(96, 22, 24), (132, 32, 32), (168, 48, 44), (196, 72, 60)]
couro = [(74, 44, 24), (104, 64, 36), (136, 88, 50)]
for x, y in corpo:
    if 9 <= y <= 12: i.putpixel((x, y), tom(pano, x, y, .15))
    if y == 12 and x % 2 == 0: i.putpixel((x, y), (226, 176, 66, 255))
    if y in (1, 2) and 5 <= x <= 10: i.putpixel((x, y), tom(couro, x, y))
ovos['polar_mount'] = i

# vara com bacalhau: a vara com cenoura, trocando a cenoura pelo peixe
vara = abrir('assets/minecraft/textures/item/carrot_on_a_stick.png').copy()
for y in range(16):
    for x in range(16):
        r, g, b, a = vara.getpixel((x, y))
        if a and ((r > 150 and r > b * 1.8) or (g > r * 1.1 and g > b * 1.3)): vara.putpixel((x, y), (0, 0, 0, 0))
peixe = abrir('assets/minecraft/textures/item/cod.png').resize((10, 10), 0)
vara.alpha_composite(peixe, (6, 6))
os.makedirs(A + '/textures/item', exist_ok=True)
vara.save(A + '/textures/item/cod_on_a_stick.png')
salvar(A + '/models/item/cod_on_a_stick.json', {'parent': 'minecraft:item/handheld_rod', 'textures': {'layer0': 'vanillalike:item/cod_on_a_stick'}})
salvar(A + '/items/cod_on_a_stick.json', {'model': {'type': 'minecraft:model', 'model': 'vanillalike:item/cod_on_a_stick'}})

os.makedirs(A + '/textures/item', exist_ok=True)
for mob, img in ovos.items():
    n = mob + '_spawn_egg'
    img.save(f'{A}/textures/item/{n}.png')
    salvar(f'{A}/models/item/{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'vanillalike:item/{n}'}})
    ns = 'iceologer' if mob == 'iceologer' else 'vanillalike'
    salvar(f'src/main/resources/assets/{ns}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'vanillalike:item/{n}'}})
