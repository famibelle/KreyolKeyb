"""Les dessins du départ pour la pêche (A2, n° 5), en papier découpé. Pas d'yeux sur les bêtes.

Sauf mention, le pied du dessin est en (0, 0) et l'échelle 1 fait quelques dizaines d'unités.
"""
import itertools, math
from pwason import pose, plat, fil, _g, kannot, vivanno
_id = itertools.count()
PLUME, PLUME2, BLAN = '#7A6350', '#5C4838', '#F6EEDD'

def pelikan(x, y, k=1.0, etat='pose', inv=False):
    """Le pélican brun : 'pose' (debout, pattes en 0, 0), 'vole' (centre en 0, 0) ou 'plonje' (le bec en 0, 0, vers le bas)."""
    bec = lambda: pose('M0 0C10-1 22 2 33 9C24 12 12 13 2 9Z', '#B98A5A') + plat('M0 0C10-1 22 2 33 9L32 9.6C21 5 10 3.4 0 4Z', '#E3B871')
    if etat == 'pose':
        o = (plat('M-20 1A20 3 0 1 0 20 1A20 3 0 1 0-20 1Z', '#10202A', .2) + pose('M-5-10L-6 0H2L1-10Z', '#4A4238') + pose('M4-10L4 0H12L9-10Z', '#4A4238')
             + pose('M-30-14C-24-34-6-42 10-36C22-31 22-14 12-9C-2-4-20-6-30-14Z', PLUME) + pose('M6-34C2-46 4-60 14-62C22-63 24-55 20-50C15-45 17-38 19-28Z', BLAN)
             + pose('M9-61C13-66 22-65 24-59C24-55 20-53 16-54Z', '#F1DFA8') + _g(bec(), 21, -61, .82, 34) + pose('M-32-13C-24-32-6-36 6-30C6-18-8-8-32-13Z', PLUME2)
             + ''.join(fil(f'M{-24+i*8} {-15-i*1.4}q6-3 9-9', '#9A8068', 1.1) for i in range(4)))
    elif etat == 'vole':
        o = (pose('M-26 3C-14-8 8-8 18-3C16 5-6 11-26 3Z', PLUME) + pose('M12-6C18-12 28-14 32-9C33-4 28-1 22-1C18 0 14 1 11 2Z', BLAN) + _g(bec(), 30, -10, .74, 6)
             + pose('M-10-3C-22-22-44-34-68-33C-60-24-54-20-50-14C-40-8-22 0-6 3Z', PLUME2) + pose('M2-5C2-24 14-42 36-50C34-38 30-28 24-20C18-10 12-4 8 0Z', PLUME)
             + ''.join(fil(f'M{-20-i*10} {-9-i*5}l-8 1', '#9A8068', 1.1) for i in range(4)))
    else:
        o = (_g(bec(), -4, -34, 1, 80) + pose('M-6-52C-11-44-9-33-1-31C7-31 9-40 6-52Z', BLAN) + pose('M-9-86C-15-70-12-54-5-46C2-42 9-50 11-64C12-76 8-84 0-92Z', PLUME)
             + pose('M-8-78C-22-86-34-100-37-118C-25-114-12-104-2-90Z', PLUME2) + pose('M7-80C20-90 28-106 27-122C15-114 5-104 0-92Z', PLUME2)
             + ''.join(fil(f'M{-13-i*6} {-86-i*8}l1-7', '#9A8068', 1.1) for i in range(3)) + ''.join(fil(f'M{11+i*4} {-90-i*8}l-2-7', '#9A8068', 1.1) for i in range(3)))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'

def eclat(x, y, k=1.0): return _g(''.join(fil(f'M{a} 0Q{a*1.5} {-h} {a*2.1} {-h*.7}', '#FFFFFF', 2) for a, h in ((-10, 9), (-5, 15), (5, 15), (10, 9))) + fil('M-24 2Q0 7 24 2', '#FFFFFF', 1.6, .8), x, y, k)

def gonmye(x, y, k=1.0):
    """Le gommier : un fût droit et long, une cime ronde très haut. 100 de haut."""
    masses = ((-20, -78, 15), (18, -80, 15), (0, -90, 17), (-8, -74, 14), (10, -72, 13), (-28, -70, 9), (28, -71, 9))
    o = (plat('M-22 1A22 3.4 0 1 0 22 1A22 3.4 0 1 0-22 1Z', '#10202A', .2) + pose('M-4.4-68C-4-40-4.6-14-11 0H11C4.6-14 4-40 4.4-68Z', '#B99B78') + plat('M-4.4-68C-4-40-4.6-14-11 0H-5C-1.6-16-1.6-40-1.6-68Z', '#8E7355', .8)
         + ''.join(pose(f'M{a-r} {b}A{r} {r*.82:.1f} 0 1 1 {a+r} {b}A{r} {r*.82:.1f} 0 1 1 {a-r} {b}Z', c) for (a, b, r), c in zip(masses, ('#3F7A46', '#4B8A4C', '#5C9C55', '#356B3E', '#437F48', '#356B3E', '#3F7A46')))
         + ''.join(fil(f'M{a} {b}q3-3 6 0', '#8CC07A', 1.1) for a, b in ((-24, -84), (-6, -96), (6, -88), (14, -84), (-14, -76), (-2, -80)))
         + ''.join(pose(f'M{a} {b}q1.8 3.6 0 5.4q-1.8-1.8 0-5.4Z', '#FFFDF5') for a, b in ((1.6, -40), (.4, -28), (2.4, -18))))
    return _g(o, x, y, k)

def sen(x, y, k=1.0, pris=0):
    """La senne tendue entre deux perches : flotteurs en haut, plombs en bas. 80 de large, 44 de haut, pied en (0, 0)."""
    n = f'sn{next(_id)}'; d = 'M-38-40Q0-30 38-40L35-4Q0 4-35-4Z'
    maille = ''.join(f'<path d="M{a}-44l48 48M{a}-44l-48 48" stroke="#F4E3BE" stroke-width=".9"/>' for a in range(-84, 85, 6))
    o = (pose('M-41-46H-37L-36 0H-40Z', '#A9713A') + pose('M37-46H41L40 0H36Z', '#A9713A') + plat(d, '#2E6E86', .34) + f'<clipPath id="{n}"><path d="{d}"/></clipPath><g clip-path="url(#{n})">{maille}</g>'
         + ''.join(vivanno(a, b, .26, r=r) for a, b, r in ((-16, -20, -14), (4, -12, 10), (18, -24, -4), (-4, -28, 4), (-22, -10, 8))[:pris]) + fil('M-38-40Q0-30 38-40', '#7A4E26', 1.4) + fil('M-35-4Q0 4 35-4', '#7A4E26', 1.4)
         + ''.join(pose(f'M{a-3} {-40+9.6*(1-(a/38)**2)*.52:.1f}h6v3.6h-6Z', '#E0662E') for a in range(-30, 31, 12)) + ''.join(pose(f'M{a-1.6} {-4+4*(1-(a/35)**2):.1f}h3.2v3h-3.2Z', '#6B7280') for a in range(-28, 29, 8)))
    return _g(o, x, y, k)

def kod(x, y, k=1.0):
    """Une corde lovée."""
    o = plat('M-26 1A26 5 0 1 0 26 1A26 5 0 1 0-26 1Z', '#10202A', .2)
    for i, (r, h) in enumerate(((25, -4), (24, -9), (22.5, -14), (21, -19))):
        o += pose(f'M{-r} {h}A{r} {r*.32:.1f} 0 1 0 {r} {h}A{r} {r*.32:.1f} 0 1 0 {-r} {h}ZM{-r+6} {h}A{r-6} {(r-6)*.28:.1f} 0 1 1 {r-6} {h}A{r-6} {(r-6)*.28:.1f} 0 1 1 {-r+6} {h}Z'.replace('Z M', 'ZM'), ('#C98F45', '#D9A55E')[i % 2]) + ''.join(fil(f'M{a} {h+math.sqrt(max(0, 1-(a/r)**2))*r*.32-3.6:.1f}l2.4 3', '#8E5F2A', .9) for a in range(int(-r)+4, int(r)-3, 5))
    return _g(o + pose('M20-20C32-22 38-12 34-2L30-3C32-10 28-15 20-15Z', '#D9A55E'), x, y, k)

def lank(x, y, k=1.0): return _g(pose('M-3-44H3V-10C12-11 18-16 20-23L14-22L22-34L29-20L24.6-21C22-8 12 0 0 1C-12 0-22-8-24.6-21L-29-20L-22-34L-14-22L-20-23C-18-16-12-11-3-10Z', '#5E6A74') + pose('M-13-40H13V-35H-13Z', '#7D8993') + pose('M0-58A7 7 0 1 1 0-44A7 7 0 1 1 0-58ZM0-54.6A3.6 3.6 0 1 0 0-47.4A3.6 3.6 0 1 0 0-54.6Z', '#7D8993').replace('<path', '<path fill-rule="evenodd"'), x, y, k)

def soley(x, y, k=1.0, c='#F2B632'):
    return _g(''.join(f'<g transform="rotate({a})">{pose("M-4.6-24L0-37L4.6-24Z", "#E8872B")}</g>' for a in range(0, 360, 30)) + pose('M21 0A21 21 0 1 1-21 0A21 21 0 1 1 21 0Z', c) + plat('M13 0A13 13 0 1 1-13 0A13 13 0 1 1 13 0Z', '#FFE08A', .8), x, y, k)
def lalin(x, y, k=1.0): return _g(pose('M30 0A30 30 0 1 1-30 0A30 30 0 1 1 30 0Z', '#2B3557') + pose('M8-21A22 22 0 1 0 8 21A17.6 17.6 0 0 1 8-21Z', '#FFE9A8') + ''.join(plat(f'M{a} {b-3}l.9 2.1 2.1.9-2.1.9-.9 2.1-.9-2.1-2.1-.9 2.1-.9Z', '#FFF6D8') for a, b in ((13, -9), (18, 6), (7, 3))), x, y, k)
def chapo(x, y, k=1.0):
    return _g(plat('M-38 2A38 6 0 1 0 38 2A38 6 0 1 0-38 2Z', '#10202A', .2) + pose('M-38-5C-28-12 28-12 38-5C30 4-30 4-38-5Z', '#E3B95E') + pose('M-19-9C-18-30-10-34 0-34C10-34 18-30 19-9C10-4-10-4-19-9Z', '#F0CC78') + plat('M-19.4-14C-10-9 10-9 19.4-14L19-8C10-3.6-10-3.6-19-8Z', '#C41627')
              + ''.join(fil(f'M{a}-7.4Q{a*1.1:.1f}-3 {a*1.2:.1f} 0', '#B98A35', .8, .7) for a in range(-28, 29, 7)), x, y, k)
def kado(x, y, k=1.0):
    return _g(plat('M-28 1A28 4 0 1 0 28 1A28 4 0 1 0-28 1Z', '#10202A', .2) + pose('M-24-30H24V0H-24Z', '#C41627') + pose('M-28-39H28V-29H-28Z', '#D8342F') + pose('M-5-39H5V0H-5Z', '#FFC72E') + pose('M0-39C-8-54-24-54-22-44C-20-38-8-38 0-39Z', '#FFC72E') + pose('M0-39C8-54 24-54 22-44C20-38 8-38 0-39Z', '#FFC72E')
              + plat('M-3-41C-9-49-18-49-17-44C-15-41-8-41-3-41ZM3-41C9-49 18-49 17-44C15-41 8-41 3-41Z', '#B5790F', .7) + pose('M-4.6-43H4.6V-36H-4.6Z', '#F9D65C'), x, y, k)
