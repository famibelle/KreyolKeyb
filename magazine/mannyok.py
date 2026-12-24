#!/usr/bin/env python3
"""Le manioc en papier découpé, de la racine à la cassave, puis le fromager et la fourmi-manioc.

Repère : le bas de l'objet, ou son centre, en (0, 0). Aucun œil sur la bête (règle du propriétaire)."""
import math
from personnages import pose, plat, fil
from nature import papier, tubercule, feuille_manioc, PEAU, PEAU_CLAIRE, FEUILLE, FEUILLE_CLAIRE
from kako import _g, chodyere
BLANC, GALETTE, DORE = '#FFF8E8', '#F3DDA9', '#D9A24E'

_RAC = lambda l, w: f'M{-w*.5} {-l*.03}C{-w*1.15} {l*.14} {-w*1.2} {l*.42} {-w*.7} {l*.68}C{-w*.5} {l*.82} {-w*.1} {l*.94} {w*.2} {l}C{w*.45} {l*.9} {w} {l*.7} {w} {l*.44}C{w*1.05} {l*.2} {w*.8} {l*.03} {w*.5} {-l*.03}Q0 {-l*.07} {-w*.5} {-l*.03}Z'
def racine(x, y, k=1.0, r=0, pelee=False):
    """Une racine, environ 60 de long, couchée quand r vaut 90. [pelee] : la moitié épluchée montre la chair blanche."""
    o = papier(_RAC(60, 10), PEAU) + ''.join(fil(f'M{-6+i*2.2} {12+i*9}q{4} 1.6 {8} 0', '#7E5228', .9, .55) for i in range(4))
    if pelee: o += plat('M-10.4 20Q-4 23 0 21T10 20C10.6 34 8 48 2.4 58C-4 52-10 38-10.4 20Z', BLANC) + fil('M-10.4 20Q-4 23 0 21T10 20', '#C98F55', 1.4)
    return _g(o, x, y, k, r)
def botte(x, y, k=1.0):
    """Le pied arraché : un bout de tige, les racines en éventail."""
    o = ''.join(_g(papier(_RAC(l, w*1.12), c), dx, 0, 1, -a) for a, l, w, dx, c in ((-62, 46, 6.4, -4, PEAU), (62, 46, 6.4, 4, PEAU_CLAIRE), (-34, 54, 7.4, -3, PEAU_CLAIRE), (34, 54, 7.4, 3, PEAU), (0, 58, 8, 0, PEAU_CLAIRE)))
    return _g(o + papier('M-4 4C-5-10-4-20-3.4-30L3.6-31C4.4-20 5-10 4 4Z', '#9A5130') + fil('M-3.8-10H4M-3.8-20H4', '#6E3418', 1.2), x, y, k)
def plant(x, y, k=1.0):
    """Le pied entier sur pied : tiges et feuilles palmées, sans les racines. Une centaine de haut."""
    o = ''
    for x0, y0, x1, y1, r, l in ((0, -30, -30, -56, -38, 30), (0, -36, 30, -62, 40, 30), (0, -48, -24, -82, -24, 32), (0, -54, 25, -88, 26, 32), (0, -62, 0, -102, 0, 36), (0, -22, -26, -30, -66, 24), (0, -24, 27, -34, 64, 24)):
        o += fil(f'M{x0} {y0}Q{(x0+x1)/2} {y1+6} {x1} {y1}', '#B5533A', 1.8) + _g(papier(feuille_manioc(l), FEUILLE if (x1 + l) % 2 else FEUILLE_CLAIRE), x1, y1, 1, r)
    return _g(papier('M-2.6 0C-3-20-2.8-44-1.4-66H1.6C3-44 3.2-20 2.8 0Z', '#9A5130') + ''.join(fil(f'M-2.6 {-y_}H2.8', '#6E3418', .8, .6) for y_ in range(8, 60, 9)) + o, x, y, k)
def kasav(x, y, k=1.0, garnie=False):
    """La galette, vue de trois quarts, environ 60 de large. [garnie] : pliée sur le coco."""
    if garnie:
        o = pose('M-30 0C-30-22-14-32 4-32C22-32 32-20 32 0Z', DORE) + pose('M-32 2C-32-16-16-26 2-26C20-26 32-15 32 2Q0 9-32 2Z', GALETTE)
        o += ''.join(plat(f'M{a} {b}l3.4-1.2 .8 1.8-3.4 1.2Z', BLANC) for a, b in ((-24, 2), (-17, 4), (-9, 3), (-2, 5), (6, 3), (13, 5), (20, 3), (25, 1)))
        return _g(o + ''.join(plat(f'M{a} {b}a2.4 1.5 0 1 0 4.8 0a2.4 1.5 0 1 0-4.8 0Z', DORE, .55) for a, b in ((-18, -8), (-4, -17), (8, -9), (17, -15), (-9, -5))), x, y, k)
    o = pose('M-32-6a32 11 0 1 0 64 0a32 11 0 1 0-64 0Z', DORE) + plat('M-31-9a31 10.4 0 1 0 62 0a31 10.4 0 1 0-62 0Z', GALETTE)
    return _g(o + ''.join(plat(f'M{a} {b}a{r} {r*.5} 0 1 0 {2*r} 0a{r} {r*.5} 0 1 0 {-2*r} 0Z', DORE, .5) for a, b, r in ((-20, -10, 3), (-8, -14, 2.4), (2, -7, 3.6), (14, -12, 2.8), (-10, -5, 2), (21, -8, 2))), x, y, k)
def galette(x, y, r=40, n=90):
    """La galette de face, ronde, pour la couverture et les cartes."""
    p = lambda q: 'M' + 'L'.join(f'{q*(1 + .012*math.sin(5*t) + .008*math.sin(9*t + 1))*math.cos(t):.2f} {q*(1 + .012*math.sin(5*t) + .008*math.sin(9*t + 1))*math.sin(t):.2f}' for t in (2*math.pi*i/n for i in range(n))) + 'Z'
    o = pose(p(r), DORE) + plat(p(r*.93), GALETTE)
    return _g(o + ''.join(plat(f'M{r*.78*math.sqrt(((i*37) % 41)/41)*math.cos(i*2.4)-w:.1f} {r*.78*math.sqrt(((i*37) % 41)/41)*math.sin(i*2.4):.1f}a{w} {w*.8} 0 1 0 {2*w} 0a{w} {w*.8} 0 1 0 {-2*w} 0Z', DORE if i % 3 else BLANC, .5) for i, w in enumerate([r*(.03 + (j*3 % 5)*.011) for j in range(26)])), x, y)
def rape(x, y, k=1.0):
    """La râpe : une planche, une tôle percée."""
    o = pose('M-15-64H15V0H-15Z', '#A9713A') + pose('M-11.5-50H11.5V-8H-11.5Z', '#B9C2C4') + ''.join(plat(f'M{a} {b}a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0-2.6 0Z', '#5F696C') for a in (-9, -4, 1, 6) for b in range(-46, -9, 6)) + plat('M-4-60H4V-56H-4Z', '#5A3A1E')
    return _g(o, x, y, k, 9)
def tas_farin(x, y, k=1.0):
    o = pose('M-32 0C-24-8-14-25 0-27C14-25 24-8 32 0Q0 5-32 0Z', BLANC) + plat('M4-26C16-22 24-8 32 0Q18 3 6 2.6C16-6 12-18 4-26Z', '#E4D3AE', .7)
    return _g(o + ''.join(plat(f'M{a} {b}a1 1 0 1 0 2 0a1 1 0 1 0-2 0Z', '#D9C08C') for a, b in ((-18, -4), (-8, -12), (2, -18), (-3, -5), (9, -8), (18, -4))), x, y, k)
def sak(x, y, k=1.0, jus=False):
    """Le sac de toile. [jus] : sous la pierre, le jus coule."""
    o = pose('M-22 0C-29-14-26-34-15-42C-6-39 6-39 15-42C26-34 29-14 22 0Q0 5-22 0Z', '#D8BC8A') + ''.join(fil(f'M{-20+i*8}-2C{-24+i*9.4:.0f}-16 {-18+i*7}-30 {-13+i*5}-40', '#A98855', .8, .5) for i in range(6))
    if jus:
        o += pose('M-24-40C-26-52-14-60 2-59C18-60 27-52 25-41Q0-35-24-40Z', '#8D8F8C') + plat('M-18-44C-18-52-8-56 2-55C-6-51-12-48-12-42Z', '#fff', .25)
        o += fil('M-17 1V9M-4 3V13M9 3V10M18 1V8', '#F6EFD8', 2.6) + plat('M-26 14Q0 8 26 14Q0 20-26 14Z', '#F6EFD8')
    else: o += pose('M-15-42C-10-52 10-52 15-42Q0-37-15-42Z', '#C7A872') + plat('M-11-43Q0-49 11-43Q0-39-11-43Z', BLANC)
    return _g(o, x, y, k)
def platine(x, y, k=1.0, dessus='farin'):
    """La platine : un grand plateau de fonte sur le feu."""
    feu = ''.join(_g(plat('M0 0C-7-4-5-10-1-16C0-11 5-9 4-4C4-1 2 0 0 0Z', '#E8622E') + plat('M0-1C-3-3-2-6 0-9C1-6 2.6-4 0-1Z', '#F6C84A'), a, 0, 1.1) for a in (-22, -8, 6, 20))
    o = pose('M-40 0L-34-20H-28L-30 0ZM40 0L34-20H28L30 0Z', '#7D6A58') + feu + pose('M-42-24a42 9 0 1 0 84 0a42 9 0 1 0-84 0Z', '#3A3432') + plat('M-38-25.4a38 7 0 1 0 76 0a38 7 0 1 0-76 0Z', '#5A524E')
    o += _g(kasav(0, 0, .86), 0, -20) if dessus == 'kasav' else plat('M-28-25C-16-34 14-35 28-25Q0-20-28-25Z', BLANC)
    return _g(o, x, y, k)
def koko(x, y, k=1.0):
    """Une demi-noix de coco et un peu de coco râpé."""
    o = pose('M-24-14C-24 4-12 12 0 12C12 12 24 4 24-14Z', '#6B4526') + pose('M-24-14a24 8.6 0 1 0 48 0a24 8.6 0 1 0-48 0Z', '#8A5A34') + plat('M-21-14a21 6.8 0 1 0 42 0a21 6.8 0 1 0-42 0Z', '#FFFDF5') + plat('M-14-13a14 4.4 0 1 0 28 0a14 4.4 0 1 0-28 0Z', '#DCE8E2')
    return _g(o, x, y - 12*k, k)
def konfiti(x, y, k=1.0):
    o = pose('M-20-40H20V-4Q20 0 16 0H-16Q-20 0-20-4Z', '#D85A4A') + plat('M-16-36H-10V-6H-16Z', '#fff', .3) + pose('M-22-50H22V-40H-22Z', '#FFFDF5') + ''.join(plat(f'M{a}-50H{a+5}V-40H{a}Z', '#1F6B5A') for a in (-22, -11, 0, 11)) + pose('M-13-29H13V-14H-13Z', '#FFF6E0') + plat('M-6-21a6 5 0 1 0 12 0a6 5 0 1 0-12 0Z', '#E98A8A')
    return _g(o, x, y, k)
def kouto(x, y, k=1.0, r=0):
    return _g(pose('M-36 4C-14-9 10-9 24-8V6H-8C-20 6-30 6-36 4Z', '#C3CCCE') + plat('M-36 4C-20 6-8 5 24 4V6H-8C-20 6-30 6-36 4Z', '#8B979A') + pose('M24-9H46Q50-9 50-5V3Q50 7 46 7H24Z', '#5A3A1E') + ''.join(plat(f'M{a}-2a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0-3 0Z', '#D9B889') for a in (28, 40)), x, y, k, r)
def wou(x, y, k=1.0, r=0):
    """La houe : un long manche, une lame plate."""
    return _g('<path d="M0 44V-44" stroke="#9A6A3A" stroke-width="4.6" stroke-linecap="round"/>' + pose('M-5-48H5V-38H-5Z', '#5F696C') + pose('M2-46C14-47 26-42 32-32L20-17C16-28 10-35 2-38Z', '#98A4A7') + plat('M20-17L32-32L30-20Z', '#D5DCDD'), x, y, k, r)
def tik(x, y, k=1.0):
    """La terre en butte, et la bouture qui repart."""
    o = pose('M-44 4C-34-10-18-20 0-20C18-20 34-10 44 4Q0 10-44 4Z', '#7A4E2C') + ''.join(plat(f'M{a} {b}l4-1.4 2.4 2.6-4 1.6Z', '#9C7140') for a, b in ((-26, -4), (-10, -10), (8, -6), (22, -4), (-2, 0)))
    return _g(papier('M-3-16L-9-40L-4.4-41L2.4-17Z', '#9A5130') + fil('M-7-38Q-6-50 2-54', '#B5533A', 1.6) + _g(papier(feuille_manioc(20), FEUILLE_CLAIRE), 2, -53, 1, 14) + fil('M-7-34Q-16-40-19-46', '#B5533A', 1.4) + _g(papier(feuille_manioc(15), FEUILLE), -19, -45, 1, -34) + o, x, y, k)

# ---- le fromager : un tronc épineux, de grands contreforts, une couronne étalée. Environ 100 de haut.
def fwomaje(x, y, k=1.0, nuit=False):
    T, T2, F = ('#5A5470', '#474260', ('#2B4A52', '#355A5C', '#406A66')) if nuit else ('#A8977C', '#8C7B62', ('#2F6330', '#3F7A34', '#5A9440'))
    o = fil('M0-60C-10-72-24-76-38-78M0-60C10-72 24-78 40-79M0-64C-4-78-12-86-18-92M0-64C4-78 12-86 20-93', T2, 4)
    o = ''.join(papier(f'M{a-r} {b}q{r*.1:.1f} {-r*.7:.1f} {r*.6:.1f} {-r*.62:.1f}q{r*.3:.1f} {-r*.36:.1f} {r*.8:.1f} {-r*.06:.1f}q{r*.5:.1f} {-r*.1:.1f} {r*.6:.1f} {r*.68:.1f}Z', F[i % 3]) for i, (a, b, r) in enumerate(((-34, -82, 17), (36, -83, 17), (0, -92, 20), (-20, -90, 15), (20, -91, 15)))) + o
    o += ''.join(papier(f'M{a-r} {b}q{r*.1:.1f} {-r*.6:.1f} {r*.7:.1f} {-r*.5:.1f}q{r*.4:.1f} {-r*.3:.1f} {r*.7:.1f} 0q{r*.5:.1f} {-r*.1:.1f} {r*.6:.1f} {r*.5:.1f}Z', F[(i + 1) % 3]) for i, (a, b, r) in enumerate(((-46, -72, 13), (-26, -73, 12), (27, -74, 12), (47, -73, 13), (-8, -78, 13), (11, -79, 13))))
    o += pose('M-30 2C-18-3-9-12-7-28C-6-44-7-54-6-66H6C7-54 6-44 7-28C9-12 18-3 30 2C22 3 14 2 9-4C7 1 3 3 0 3S-7 1-9-4C-14 2-22 3-30 2Z', T) + plat('M7-28C9-12 18-3 30 2C22 3 14 2 9-4C6-12 4-20 7-28ZM-9-4C-7-12-6-18-6.6-28C-4-18-4-8-6 1Z', T2)
    o += ''.join(papier(f'M{a} {b}l{1.6*s} -1.4-{0 if s > 0 else -0} 2.8Z' if False else f'M{a} {b-1.2}L{a+2.8*s} {b}L{a} {b+1.2}Z', T2) for a, b, s in ((-6.4, -34, -1), (-6.4, -44, -1), (-6.2, -55, -1), (6.4, -38, 1), (6.4, -49, 1), (6.2, -60, 1))) + ''.join(plat(f'M{a} {b}l1.3-2 1.3 2Z', T2) for a, b in ((-3, -30), (1.4, -36), (-2.4, -42), (2, -48), (-2.4, -54), (0.6, -60)))
    return _g(o, x, y, k)

# ---- la fourmi-manioc de profil, un morceau de feuille au-dessus d'elle. Pas d'yeux. Environ 60 de long.
def foumi(x, y, k=1.0, inv=False, fey=True, c='#7E3A20'):
    j = '#5E2814'
    o = ''.join(fil(d, j, 1.9) for d in ('M-3-15L-14-22L-20 0', 'M1-15L-3-25L-8 0', 'M5-15L12-24L15 0'))
    if fey: o += _g(papier('M-20 4C-24-12-12-30 8-32C22-32 30-22 28-8C16-12 6 2-4 3C-10-1-14 1-20 4Z', '#4F9A3E') + fil('M-14-2C-4-14 8-22 24-24M-4-11L-6-22M6-18L4-28', '#2F6E2C', 1.2), 6, -29, 1, -4)
    o += pose('M-30-17C-31-25-23-29-15-26C-9-23-9-15-15-12C-22-9-29-11-30-17Z', c) + pose('M-10.6-17a3 3 0 1 0 6 0a3 3 0 1 0-6 0Z', c) + pose('M-6-16C-6-22 0-24 5-23C11-22 13-17 11-14C6-11-5-11-6-16Z', c)
    o += plat('M-3-22l1-4 2 3.6ZM4-23l1.6-4 1.6 4.2ZM-24-27l.8-2.6 1.6 2.4Z', c) + pose('M10-17C10-24 16-28 22-26C28-24 29-16 25-12C20-9 11-10 10-17Z', c) + pose('M24-14C29-14 31-18 30-22L33-17C33-12 29-10 24-11Z', j)
    o += fil('M20-26Q25-34 32-33L37-28M17-26Q20-36 27-38L33-36', j, 1.4) + ''.join(fil(d, c, 2) for d in ('M-2-14L-12-19L-16 0', 'M2-14L2-24L0 0', 'M6-14L16-20L20 0'))
    return _g(o, x, y, k) if not inv else f'<g transform="translate({x} {y}) scale({-k} {k})">{o}</g>'
