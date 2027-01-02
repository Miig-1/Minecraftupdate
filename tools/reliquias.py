"""Texturas dos itens unicos dos illagers e o drop do ilusionista."""
def _item(nome, img, modelo='minecraft:item/generated'):
    os.makedirs(A + '/textures/item', exist_ok=True)
    img.save(f'{A}/textures/item/{nome}.png')
    salvar(f'{A}/models/item/{nome}.json', {'parent': modelo, 'textures': {'layer0': f'vanillalike:item/{nome}'}})
    salvar(f'{A}/items/{nome}.json', {'model': {'type': 'minecraft:model', 'model': f'vanillalike:item/{nome}'}})

def _px(img, pontos):
    for (x, y), c in pontos.items(): img.putpixel((x, y), c + (255,))

# Livro de Bencaos: o livro do jogo em carmim, com fecho e emblema dourado
base = abrir('assets/minecraft/textures/item/enchanted_book.png')
livro = base.copy()
for y in range(16):
    for x in range(16):
        r, g, b, a = base.getpixel((x, y))
        if not a: continue
        l = lum((r, g, b))
        if r > 170 and g > 150 and b < 140: continue                 # fitas douradas ficam
        if max(r, g, b) - min(r, g, b) < 40 and l > 150: continue    # paginas ficam
        rampa = [(48, 6, 20), (76, 10, 30), (110, 18, 44), (144, 30, 58), (176, 48, 72), (204, 78, 92)]
        livro.putpixel((x, y), rampa[min(5, int(l / 30))] + (a,))
cheios = [(x, y) for x in range(16) for y in range(16) if livro.getpixel((x, y))[3]]
cx, cy = sum(p[0] for p in cheios) // len(cheios), sum(p[1] for p in cheios) // len(cheios)
_px(livro, {(cx, cy - 2): (255, 240, 160), (cx, cy - 1): (252, 214, 80), (cx, cy): (255, 250, 210), (cx, cy + 1): (226, 170, 44),
            (cx, cy + 2): (180, 124, 30), (cx - 1, cy): (240, 192, 60), (cx + 1, cy): (214, 160, 40)})
_item('blessing_book', livro)

def _desenho(linhas, cores):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    assert len(linhas) == 16 and all(len(l) == 16 for l in linhas)
    for y, linha in enumerate(linhas):
        for x, ch in enumerate(linha):
            if ch != '.': img.putpixel((x, y), cores[ch] + (255,))
    return img

# Gema do Inverno: cristal hexagonal lapidado, com um floco de neve preso dentro e geada em volta
_item('winter_gem', _desenho([
    '.......oo.......',
    '..g..oo76oo.....',
    '.....o7766o..g..',
    '...oo776655oo...',
    '..o7766w55544o..',
    '..o766wcw5444o..',
    '..o66c5w5c443o..',
    '..o65wcwcw433o..',
    '..o55c5w5c332o..',
    '..o554wcw3322o..',
    '..o4444w33221o..',
    '...oo3332221oo..',
    '.g...oo2211o....',
    '.......o11o...g.',
    '........oo......',
    '................'], {'o': (20, 38, 78), '1': (36, 66, 118), '2': (48, 92, 150), '3': (66, 122, 180), '4': (92, 156, 206),
    '5': (126, 188, 226), '6': (170, 218, 242), '7': (214, 242, 252), 'w': (255, 255, 255), 'c': (196, 240, 255), 'g': (190, 232, 250)}))

# Pedra Magnetica: rocha escura rachada ao meio, com cristais dos dois polos e faiscas entre eles
_item('magnetic_stone', _desenho([
    '................',
    '..R.........B...',
    '.RrR.......BbB..',
    '.mrrm..y..qbbq..',
    '..mrmk....kqbq..',
    '..kkmek..kqbkk..',
    '.k54kkk.ykkk32k.',
    'k65544k..k33221k',
    'k55443kyyk32221k',
    'k5443k.kk.k2211k',
    'k44333k..k32211k',
    '.k33322kk32211k.',
    '.k322222221111k.',
    '..kk2211111kkk..',
    '....kkkkkkk.....',
    '................'], {'k': (16, 14, 24), '1': (32, 30, 44), '2': (48, 45, 62), '3': (66, 62, 82), '4': (88, 83, 106),
    '5': (114, 108, 132), '6': (146, 140, 164), 'R': (255, 170, 150), 'r': (232, 74, 70), 'm': (150, 30, 44), 'e': (96, 16, 34),
    'B': (180, 226, 255), 'b': (66, 142, 232), 'q': (28, 54, 120), 'y': (255, 236, 140)}))

salvar('src/main/resources/data/minecraft/loot_table/entities/illusioner.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:emerald', 'modifier': [
        {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]},
    {'rolls': 1, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.25}], 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bow', 'modifier': [
        {'type': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.05, 'max': 0.4}}]}]}]})
