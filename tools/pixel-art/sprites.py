# Fuente de verdad del arte pixel de Cacería nocturna. Genera la vista previa y SpriteData.kt
PALETTE = {
 '.': None,
 'k': '#1a1420',  # contorno
 's': '#f2b57c', 'S': '#c98a54',            # piel
 'r': '#d8453c', 'R': '#8f2b2b',            # pañuelo / rojos
 'v': '#bda55a', 'V': '#8c7a3e',            # chaleco
 'b': '#3d68ae', 'B': '#25437b',            # pantalón
 'n': '#6e4527', 'N': '#40271a',            # botas / cinturón
 'w': '#dfe3e6', 'W': '#929aa3', 'D': '#4b505a',  # metal
 'y': '#f6cf4f', 'Y': '#bb8a24',            # amarillo
 'o': '#f28c2c', 'O': '#b8501c',            # naranja
 'g': '#7fae4a', 'G': '#4f7a30', 'H': '#2f4d22',  # verde zombi
 'e': '#ff3b30',                            # ojos rojos
 'p': '#7b4f90', 'P': '#4d2f5e',            # morado
 'c': '#66d1c9', 'C': '#2c8f8a',            # cian (rayo)
 'm': '#cfd3d8', 'M': '#7d838c',            # humo/piedra
 'x': '#fff4c2',                            # destello
}

def fit(rows, w, h):
    rows = [r.ljust(w, '.')[:w] for r in rows]
    rows += ['.' * w] * (h - len(rows))
    return rows[:h]

HERO_W, HERO_H = 22, 24
HERO_HEAD = [
"......kkkkkk..........",
".....krrrrrrk.........",
"....krrrrrrrrk........",
"..kkkRRRRRRRRkk.......",
".kRRkssssssssk........",
"..kkkskssssssk........",
"....ksssssSsskk.......",
"....kssssssskSk.......",
".....kssskkkk.........",
"......kkkvvk..........",
]
HERO_TORSO = [
".....kvvvvvvvk........",
"....kvvVvvvvvvk.......",
"....kvvVvvvvvvkkk.....",
"....kvvVvvvvvvsssk....",
"....kvvvvvvvvkkkWWWWk.",
"....kNNNNNNNNkDDwwwWWk",
".....kbbbbbbbk.kkkkkk.",
]
LEGS = {
 'idle': [
".....kbbbbbbbk........",
".....kbbBkbbbk........",
".....kbbBkbbbk........",
".....kbbBkbbbk........",
".....knnnknnnk........",
"....knnnnknnnnk.......",
"....kkkkkkkkkkk.......",
 ],
 'run1': [
".....kbbbbbbbk........",
"....kbbbBkbbbbk.......",
"...kbbbB.kbbbbk.......",
"...kbbk...kbbbk.......",
"..knnnk...kbbbk.......",
".knnnnk...knnnnk......",
".kkkkkk...kkkkkkk.....",
 ],
 'run2': [
".....kbbbbbbbk........",
".....kbbbkbbbbk.......",
"....kbbbk.kbbbBk......",
"....kbbk...kbbBk......",
"....kbbk...knnnnk.....",
"....knnk...knnnnnk....",
"....kkkk...kkkkkkk....",
 ],
 'jump': [
".....kbbbbbbbk........",
"....kbbbbbkbbbk.......",
"...kbbbbBkkbbbbk......",
"..knnnnbk...kbbbk.....",
"..knnnnk....knnnk.....",
"...kkkkk....kkkkk.....",
"......................",
 ],
}
def hero(legs, flash=False):
    rows = HERO_HEAD + HERO_TORSO + LEGS[legs]
    rows = fit(rows, HERO_W, HERO_H)
    return rows

ENEMY_W, ENEMY_H = 18, 24
ENEMY_BODY = [
"....kkkkkkkk......",
"...kgggggggGk.....",
"..kgggggggggGk....",
"..kgeekggeekGk....",
"..kggkkggkkgGk....",
"..kgggggggggGk....",
"...kgkkkkkkGk.....",
"...kggwkwkwgk.....",
"....kkgggggkk.....",
"...kVVkkkkVVk.....",
"..kVvvVVVvvVVk....",
".kgkVvvVVVvvVkgk..",
"kggkVvvVVVvvVkggk.",
"kgGkVvvVVVvvVkGgk.",
".kkkVVVVVVVVVkkk..",
"...kBBBBBBBBBk....",
]
ENEMY_LEGS = {
 'a': [
"...kBBBkkBBBk.....",
"...kBBBk.kBBk.....",
"...kBBk...kBBk....",
"...kNNk...kNNNk...",
"..kNNNk...kNNNNk..",
"..kkkkk...kkkkkk..",
 ],
 'b': [
"...kBBBkkBBBk.....",
"..kBBBk..kBBBk....",
"..kBBk....kBBk....",
"..kNNk....kNNk....",
".kNNNk....kNNNk...",
".kkkkk....kkkkk...",
 ],
}
def enemy(frame):
    return fit(ENEMY_BODY + ENEMY_LEGS[frame], ENEMY_W, ENEMY_H)

BOSS_W, BOSS_H = 44, 44
def boss(frame):
    # Mecha-bruto: casco morado, ojo rojo, brazos con garras, pies pesados
    rows = [
"............kkkkkkkkkkkkkkkk................",
"..........kkppppppppppppppppkk..............",
"........kkpppppppppppppppppppkk.............",
".......kppppPPPPPPPPPPPPPPPpppk.............",
"......kpppPPkkkkkkkkkkkkkkPPppk.............",
"......kppPPkeeeeeekkkkkkkkkPPpk.............",
"......kppPPkeeeeeeekkkkkkkkPPpk.............",
"......kpppPPkeeeeekkkkkkkkPPppk.............",
".......kppPPPkkkkkkkkkkkkPPPpk..............",
"........kkppPPPPPPPPPPPPPPpkk...............",
"..........kkkkkWWWWWWWWkkkk.................",
"......kkkkkkWWWwwwwwwwwWWWkkkkkk............",
"....kkWWWWWkWWwwWWWWWWwwWWkWWWWWkk..........",
"...kWWwwWWWkWWwWWDDDDWWwWWkWWwwWWWk.........",
"..kWWwWWDDWkWWwWDDDDDDWwWWkWWDDWWWWk........",
"..kWwWWDDDWkWWwWDDDDDDWwWWkWDDDWWwWk........",
"..kWWWWDDDWkWWWWWDDDDWWWWWkWDDDWWWWk........",
"..kkWWWWWWkkWWWWWWWWWWWWWWkkWWWWWWkk........",
"...kkkkkkkk.kWWWWWWWWWWWWk.kkkkkkkk.........",
"..kkoooookk.kDDDDDDDDDDDDk.kkooookk.........",
"..kooyyyook.kWWWWWWWWWWWWk.kooyyook.........",
"..kkoooookk.kWWWWWWWWWWWWk.kkoooookk........",
"...kkkkkkk..kkWWWWWWWWWWkk..kkkkkkk.........",
"............kWWWWkkkkWWWWk..................",
"............kWWWWk..kWWWWk..................",
"............kDDDDk..kDDDDk..................",
"...........kkWWWWkk.kkWWWWkk................",
"..........kWWWWWWWk.kWWWWWWWk...............",
"..........kWDDDDDWk.kWDDDDDWk...............",
"..........kkkkkkkkk.kkkkkkkkk...............",
    ]
    if frame == 1:
        rows = [r for r in rows]
        rows = ['.'*44] + rows[:-1]
    return fit(rows, BOSS_W, BOSS_H)

BULLET_PISTOL = ["yyy","xyy"]
BULLET_PELLET = ["yy","yy"]
BULLET_RAY = ["cccccccc","ccxxxxcc","cccccccc"]
GRENADE = ["..kk..","kkOOkk","kOooOk","kOooOk","kkOOkk","..kk.."]
FLASH = [
"..x..x..",
".xyyyyx.",
"xyyxxyyx",
"xyyxxyyx",
".xyyyyx.",
"..x..x..",
]
def explosion(frame):
    sizes = [
     ["....xx....","..xxyyxx..",".xyyooyyx.","xyyooOooyx","xyyooOooyx",".xyyooyyx.","..xxyyxx..","....xx...."],
     ["..x.yy.x..",".xyyooyyx.","xyooOOooyx","yooOOkOOoy","yooOkkOOoy","xyooOOooyx",".xyyooyyx.","..x.yy.x.."],
     ["x..oo..oo.","..ooOOOO..",".oOOkkkkOo","oOkkmmkkOo","oOkmmmmkOo",".oOkkkkOo.","..ooOOOO..","x..oo..oo."],
     ["..m....m..","....mm....",".m.mMMm.m.","..mMmmMm..","..mMmmMm..",".m.mMMm.m.","....mm....","..m....m.."],
    ]
    return sizes[frame]


def recolor(rows, mapping):
    return [''.join(mapping.get(ch, ch) for ch in row) for row in rows]

# Corredor: piel morada y pantalón rojo (rápido). Blindado: chaleco de metal (resiste 3 impactos).
RUNNER_MAP = {'g': 'p', 'G': 'P', 'H': 'P', 'B': 'R', 'V': 'P', 'v': 'p'}
TANK_MAP = {'v': 'W', 'V': 'D', 'B': 'D', 'e': 'y'}

SPRITES = {
 'hero_idle': hero('idle'), 'hero_run1': hero('run1'), 'hero_run2': hero('run2'), 'hero_jump': hero('jump'),
 'enemy_a': enemy('a'), 'enemy_b': enemy('b'),
 'enemy_runner_a': recolor(enemy('a'), RUNNER_MAP), 'enemy_runner_b': recolor(enemy('b'), RUNNER_MAP),
 'enemy_tank_a': recolor(enemy('a'), TANK_MAP), 'enemy_tank_b': recolor(enemy('b'), TANK_MAP),
 'boss_a': boss(0), 'boss_b': boss(1),
 'bullet_pistol': BULLET_PISTOL, 'bullet_pellet': BULLET_PELLET, 'bullet_ray': BULLET_RAY, 'grenade': GRENADE,
 'flash': FLASH,
 'boom0': explosion(0), 'boom1': explosion(1), 'boom2': explosion(2), 'boom3': explosion(3),
}

def render_preview(path, scale=10):
    from PIL import Image
    names = list(SPRITES)
    pad = 2
    W = sum(len(SPRITES[n][0]) + pad for n in names)
    H = max(len(SPRITES[n]) for n in names)
    img = Image.new('RGBA', (W * scale, H * scale), (60, 70, 100, 255))
    x = 0
    for n in names:
        rows = SPRITES[n]
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                col = PALETTE.get(ch)
                if col:
                    c = tuple(int(col[k:k+2], 16) for k in (1, 3, 5)) + (255,)
                    for dy in range(scale):
                        for dx in range(scale):
                            img.putpixel(((x + i) * scale + dx, j * scale + dy), c)
        x += len(rows[0]) + pad
    img.save(path)

if __name__ == '__main__' and len(__import__('sys').argv) > 1 and __import__('sys').argv[1].endswith('.png'):
    import sys
    render_preview(sys.argv[1])


def emit_kotlin(path):
    lines = ["package com.zeedatik.nexthelp", "",
             "// GENERADO por tools/pixel-art/sprites.py. No editar a mano: cambia el script y vuelve a generar.", "",
             "internal object SpriteData {",
             "    /** Paleta del arte del juego: carácter de los sprites -> color ARGB. `.` es transparente. */",
             "    val palette: Map<Char, Int> = mapOf("]
    for k, v in PALETTE.items():
        if v is None:
            continue
        lines.append(f"        '{k}' to 0xFF{v[1:].upper()}.toInt(),")
    lines += ["    )", "", "    val sprites: Map<String, List<String>> = mapOf("]
    for name, rows in SPRITES.items():
        lines.append(f'        "{name}" to listOf(')
        for r in rows:
            lines.append(f'            "{r}",')
        lines.append("        ),")
    lines += ["    )", "}"]
    open(path, 'w').write("\n".join(lines) + "\n")
