"""Texturas dos itens unicos dos illagers (repintadas das do jogo) e o drop do ilusionista."""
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

# Gema do Inverno: o coracao do mar em tons de gelo, com brilho branco
gema = repintar(abrir('assets/minecraft/textures/item/heart_of_the_sea.png'),
                [(22, 48, 92), (42, 86, 142), (70, 132, 190), (118, 184, 226), (172, 222, 245), (232, 250, 255)])
_item('winter_gem', gema)

# Pedra Magnetica: o minerio bruto de ferro em pedra escura, com veios dos dois polos
bruto = abrir('assets/minecraft/textures/item/raw_iron.png')
pedra = repintar(bruto, [(26, 26, 34), (44, 44, 54), (64, 64, 76), (86, 86, 98), (112, 112, 124), (144, 144, 156)])
cheios = [(x, y) for y in range(16) for x in range(16) if bruto.getpixel((x, y))[3] and 30 < lum(pedra.getpixel((x, y))) < 130]
for k, (x, y) in enumerate(cheios):
    if x + y < 13 and (x * 3 + y * 5) % 7 in (0, 1): pedra.putpixel((x, y), [(150, 30, 40), (208, 52, 56), (244, 112, 100)][k % 3] + (255,))
    if x + y > 17 and (x * 5 + y * 3) % 7 in (0, 1): pedra.putpixel((x, y), [(36, 72, 150), (60, 118, 206), (130, 182, 244)][k % 3] + (255,))
_item('magnetic_stone', pedra)

salvar('src/main/resources/data/minecraft/loot_table/entities/illusioner.json', {'type': 'minecraft:entity', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:emerald', 'modifier': [
        {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]},
    {'rolls': 1, 'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.25}], 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bow', 'modifier': [
        {'type': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.05, 'max': 0.4}}]}]}]})
