"""Gera, na compilacao, os moldes do fossil do farejador a partir dos fosseis do jogo."""
import gzip, struct

def ler(b):
    p = [0]
    def pega(f):
        v = struct.unpack_from('>' + f, b, p[0])[0]; p[0] += struct.calcsize(f); return v
    def texto():
        n = pega('H'); s = b[p[0]:p[0] + n].decode(); p[0] += n; return s
    def valor(t):
        if t in (1, 2, 3, 4, 5, 6): return (t, pega('bhiqfd'[t - 1]))
        if t == 8: return (8, texto())
        if t == 9:
            e, n = pega('b'), pega('i'); return (9, e, [valor(e) for _ in range(n)])
        if t == 10:
            d = {}
            while True:
                k = pega('b')
                if k == 0: return (10, d)
                nome = texto(); d[nome] = valor(k)
        if t in (7, 11, 12):
            n = pega('i'); return (t, [pega({7: 'b', 11: 'i', 12: 'q'}[t]) for _ in range(n)])
        raise ValueError(t)
    t = pega('b'); texto(); return valor(t)

def escrever(v):
    o = bytearray()
    def texto(s):
        e = s.encode(); o.extend(struct.pack('>H', len(e)) + e)
    def valor(x):
        t = x[0]
        if t in (1, 2, 3, 4, 5, 6): o.extend(struct.pack('>' + 'bhiqfd'[t - 1], x[1]))
        elif t == 8: texto(x[1])
        elif t == 9:
            o.extend(struct.pack('>bi', x[1], len(x[2])))
            for y in x[2]: valor(y)
        elif t == 10:
            for k, y in x[1].items():
                o.append(y[0]); texto(k); valor(y)
            o.append(0)
        else:
            o.extend(struct.pack('>i', len(x[1])))
            for y in x[1]: o.extend(struct.pack('>' + {7: 'b', 11: 'i', 12: 'q'}[t], y))
    o.append(10); texto(''); valor(v)
    return gzip.compress(bytes(o))

def molde(nome):
    for j in jars:
        if 'minecraft' not in j: continue
        with zipfile.ZipFile(j) as z:
            if nome in z.namelist(): return z.read(nome)
    raise SystemExit('nao achei ' + nome)

D = 'src/main/resources/data/vanillalike'
os.makedirs(D + '/structure/fossil', exist_ok=True)
elementos = []
for n in [f'{a}_{i}' for a in ('skull', 'spine') for i in range(1, 5)]:
    raiz = ler(gzip.decompress(molde(f'data/minecraft/structure/fossil/{n}.nbt')))
    for ovo in (False, True):
        r = ler(gzip.decompress(escrever(raiz)))
        if ovo:
            paleta = r[1]['palette'][2]
            paleta.append((10, {'Name': (8, 'minecraft:sniffer_egg')}))
            blocos = r[1]['blocks'][2]
            ossos = [b for b in blocos if paleta[b[1]['state'][1]][1]['Name'][1] == 'minecraft:bone_block']
            baixo = min(b[1]['pos'][2][1][1] for b in ossos)
            fundo = [b for b in ossos if b[1]['pos'][2][1][1] == baixo]
            fundo[len(fundo) // 2][1]['state'] = (3, len(paleta) - 1)
        destino = n + ('_ovo' if ovo else '')
        open(f'{D}/structure/fossil/{destino}.nbt', 'wb').write(escrever(r))
        elementos.append({'weight': 1 if ovo else 2, 'element': {'element_type': 'minecraft:legacy_single_pool_element',
                          'location': 'vanillalike:fossil/' + destino, 'projection': 'rigid', 'processors': {'processors': []}}})
salvar(D + '/worldgen/template_pool/fossil.json', {'fallback': 'minecraft:empty', 'elements': elementos})

def estrutura(nome, biomas, altura, superficie, sal):
    s = {'type': 'minecraft:jigsaw', 'biomes': '#vanillalike:has_structure/' + nome, 'step': 'surface_structures',
         'terrain_adaptation': 'none', 'spawn_overrides': {}, 'start_pool': 'vanillalike:fossil', 'size': 1,
         'max_distance_from_center': 32, 'use_expansion_hack': False, 'start_height': altura}
    if superficie: s['project_start_to_heightmap'] = 'OCEAN_FLOOR_WG'
    else: s['step'] = 'underground_structures'
    salvar(f'{D}/worldgen/structure/{nome}.json', s)
    salvar(f'{D}/tags/worldgen/biome/has_structure/{nome}.json', {'values': biomas})
    salvar(f'{D}/worldgen/structure_set/{nome}.json', {'structures': [{'structure': 'vanillalike:' + nome, 'weight': 1}],
           'placement': {'type': 'minecraft:random_spread', 'salt': sal, 'spacing': 28, 'separation': 10}})

estrutura('fossil', ['minecraft:' + b for b in ('desert', 'badlands', 'eroded_badlands', 'wooded_badlands', 'swamp',
          'mangrove_swamp', 'cherry_grove')] + ['#minecraft:is_ocean', '#minecraft:is_deep_ocean'], {'absolute': -2}, True, 51823417)
estrutura('fossil_cavernas', ['minecraft:lush_caves'], {'type': 'minecraft:uniform', 'min_inclusive': {'absolute': -20},
          'max_inclusive': {'absolute': 30}}, False, 90117233)
print('moldes de fossil', len(elementos))
