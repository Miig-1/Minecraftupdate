# blocos visuais do Iceologer: gelo azul com neve em cima, e pingentes de gelo
A = 'src/main/resources/assets/vanillalike'
os.makedirs(A + '/textures/block', exist_ok=True)
azul = abrir('assets/minecraft/textures/block/blue_ice.png').crop((0, 0, 16, 16))
neve = abrir('assets/minecraft/textures/block/snow.png').crop((0, 0, 16, 16))
lado = azul.copy()
franja = [4, 5, 7, 5, 4, 4, 6, 8, 6, 4, 5, 4, 7, 6, 4, 5]   # a neve escorre como a grama
for x, h in enumerate(franja):
    for y in range(h):
        lado.putpixel((x, y), neve.getpixel((x, y)))
    c = lado.getpixel((x, h))
    lado.putpixel((x, h), (int(c[0] * .78), int(c[1] * .84), int(c[2] * .92), 255))
lado.save(A + '/textures/block/gelo_nevado_lado.png')
neve.save(A + '/textures/block/gelo_nevado_topo.png')
azul.save(A + '/textures/block/gelo_nevado_base.png')

def cubo(x, z):
    faces = {f: {'uv': [0, 0, 16, 16], 'texture': '#lado'} for f in ('north', 'south', 'east', 'west')}
    faces['up'] = {'uv': [0, 0, 16, 16], 'texture': '#topo'}
    faces['down'] = {'uv': [0, 0, 16, 16], 'texture': '#base'}
    return {'from': [x, 0, z], 'to': [x + 16, 16, z + 16], 'faces': faces}

# tres por tres sem dois cantos, formando degraus como na imagem de referencia
casas = [(0, 0), (16, 0), (-16, 16), (0, 16), (16, 16), (-16, 0), (0, -16), (16, 16)]
casas = sorted(set(casas + [(0, 16), (-16, 0)]))
salvar(A + '/models/block/gelo_nevado.json', {'textures': {'lado': 'vanillalike:block/gelo_nevado_lado', 'topo': 'vanillalike:block/gelo_nevado_topo',
       'base': 'vanillalike:block/gelo_nevado_base', 'particle': 'vanillalike:block/gelo_nevado_base'}, 'elements': [cubo(x, z) for x, z in casas]})

tons_gelo = [(62, 108, 190), (96, 150, 222), (132, 188, 242), (176, 218, 252), (226, 244, 255)]
for nome, origem in (('pingente_base', 'pointed_dripstone_up_frustum'), ('pingente_ponta', 'pointed_dripstone_up_tip')):
    img = abrir(f'assets/minecraft/textures/block/{origem}.png').crop((0, 0, 16, 16))
    repintar(img, tons_gelo).save(f'{A}/textures/block/{nome}.png')
    salvar(f'{A}/models/block/{nome}.json', {'parent': 'minecraft:block/cross', 'textures': {'cross': f'vanillalike:block/{nome}'}})
for nome in ('gelo_nevado', 'pingente_base', 'pingente_ponta'):
    salvar(f'{A}/blockstates/{nome}.json', {'variants': {'': {'model': f'vanillalike:block/{nome}'}}})
