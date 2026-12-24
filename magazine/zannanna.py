#!/usr/bin/env python3
"""L'ananas en papier découpé, du champ à la boîte, et le foufou (colibri huppé). Repère : le bas de l'objet, ou son centre, en (0, 0).

Aucun œil sur la bête (règle du propriétaire)."""
import math
from itertools import count
from personnages import pose, plat, fil
from nature import papier
from une import eclaircir
from kako import _g
_N = count()      # un nom par fruit : deux découpes du même nom feraient refuser l'EPUB
OR_, MIEL, BRUN, FEY, FER = '#E9A52A', '#C8761E', '#8A4A14', '#3F7A46', '#C9D0D2'

def _lame(l, w, c, r=0, x=0, y=0, plie=0.):
    """Une feuille raide et pointue ; [plie] courbe la pointe."""
    d = f'M{-w:.1f} 0C{-w*1.05:.1f} {-l*.4:.1f} {-w*.6 + plie*.4:.1f} {-l*.75:.1f} {plie:.1f} {-l:.1f}C{w*.7 + plie*.4:.1f} {-l*.7:.1f} {w*1.05:.1f} {-l*.4:.1f} {w:.1f} 0Z'
    o = papier(d, c) + plat(f'M0 0C{w*.1:.1f} {-l*.4:.1f} {plie*.35:.1f} {-l*.75:.1f} {plie:.1f} {-l:.1f}C{w*.7 + plie*.4:.1f} {-l*.7:.1f} {w*1.05:.1f} {-l*.4:.1f} {w:.1f} 0Z', eclaircir(c, .22), .8)
    return _g(o, x, y, 1, r)
def couronne(x=0, y=0, k=1.0):
    o = ''
    for i, (l, r, p) in enumerate(((17, -62, -5), (17, 62, 5), (21, -40, -4), (21, 40, 4), (25, -21, -3), (25, 21, 3), (30, 0, 0), (17, -30, -2), (17, 30, 2), (19, 0, 0))):
        o += _lame(l, 3.1, ('#2F6A40', '#3F7A46', '#55935A')[min(i//4, 2)], r, r*.05, 0, p)
    return _g(o, x, y, k)
def fruit(x, y, k=1.0, r=0, c=OR_, crete=True):
    """Le fruit, posé sur (0, 0) : 44 de haut, sans la couronne ; une fleur par écaille."""
    corps = 'M0 0C-9 0-15.4-6-16.4-17C-17.2-29-13-42-4.6-44.4Q0-45.6 4.6-44.4C13-42 17.2-29 16.4-17C15.4-6 9 0 0 0Z'
    o = couronne(0, -42.6, .8) if crete else ''
    o += pose(corps, c); n = f'zan{next(_N)}'
    e = ''
    for j in range(-1, 9):
        for i in range(-3, 4):
            cx, cy = i*7.2 + (3.6 if j % 2 else 0), -3 - j*5.3
            e += f'<path d="M{cx} {cy-5}L{cx+3.4} {cy}L{cx} {cy+5}L{cx-3.4} {cy}Z" fill="{MIEL if (i+j) % 3 else eclaircir(c, .25)}" opacity=".62"/><path d="M{cx-1.5} {cy+.6}Q{cx} {cy-1.6} {cx+1.5} {cy+.6}Q{cx} {cy-.2} {cx-1.5} {cy+.6}Z" fill="{BRUN}" opacity=".8"/>'
    o += f'<clipPath id="{n}"><path d="{corps}"/></clipPath><g clip-path="url(#{n})">{e}<path d="M7-48C15-36 14-10 5 2H22V-48Z" fill="#6A300A" opacity=".2"/></g>'
    return _g(o, x, y, k, r)
def rondelle(x, y, k=1.0, plat_=1.0):
    """La tranche percée, vue de dessus ou de trois quarts."""
    o = pose('M12 0A12 12 0 1 1-12 0A12 12 0 1 1 12 0Z', '#F6CF52') + '<circle r="10.4" fill="#FBE084"/>'
    o += ''.join(fil(f'M{4.6*math.cos(a):.2f} {4.6*math.sin(a):.2f}L{9.4*math.cos(a):.2f} {9.4*math.sin(a):.2f}', '#E0A92E', .6, .7) for a in (i*math.pi/9 for i in range(18))) + '<circle r="3.3" fill="#C98A1E"/><circle r="2.7" cy=".4" fill="#7A4A12"/>'
    return f'<g transform="translate({x} {y}) scale({k} {k*plat_})">{o}</g>'
def bwet(x, y, k=1.0, papier_=True, ouverte=False):
    """La boîte de conserve : 26 de large, 32 de haut."""
    o = pose('M-13-30V-2C-13 2 13 2 13-2V-30Z', FER) + plat('M5-30V.8C10 .4 13-.6 13-2V-30Z', '#6B777B', .45) + ''.join(fil(f'M-13 {y_}Q0 {y_+3.6} 13 {y_}', '#7C898D', .5, .8) for y_ in (-27, -5, -2.6))
    if papier_:
        o += plat('M-13-25Q0-21.4 13-25V-7Q0-3.4-13-7Z', '#1F6B5A') + plat('M-13-24Q0-20.4 13-24V-22.6Q0-19-13-22.6ZM-13-9.4Q0-5.8 13-9.4V-8Q0-4.4-13-8Z', '#F3C44A')
        o += f'<ellipse cx="0" cy="-14.2" rx="7.6" ry="6.6" fill="#FFF3D2"/>' + fruit(0, -9.4, .2)
    o += f'<ellipse cx="0" cy="-30" rx="13" ry="3.4" fill="{"#8A9599" if ouverte else "#E3E8E9"}" stroke="#7C898D" stroke-width=".6"/>' + (rondelle(0, -29.6, .84, .24) if ouverte else '<ellipse cx="0" cy="-30" rx="10" ry="2.3" fill="none" stroke="#9AA5A8" stroke-width=".6"/>')
    return _g(o, x, y, k)
def pied(x, y, k=1.0, stade='fruit'):
    """Le plant : une rosette de lames raides ; [stade] fruit, fleur, ou rien."""
    o = f'<ellipse cx="0" cy="0" rx="26" ry="3" fill="#10202A" opacity=".22"/>'
    for i, (l, r, p) in enumerate(((44, -74, -7), (44, 74, 7), (48, -55, -6), (48, 55, 6), (50, -37, -5), (50, 37, 5), (46, -20, -3), (46, 20, 3))): o += _lame(l, 3.5, ('#2F6A40', '#3A7443', '#4A8650', '#3F7A46')[i//2], r, 0, 0, p)
    if stade: o += pose('M-2.4 0V-30H2.4V0Z', '#6E9A50')
    if stade == 'fruit': o += fruit(0, -24, .62)
    elif stade == 'fleur':
        o += couronne(0, -48, .42) + pose('M0-26C-7-27-9-36-6-44Q0-52 6-44C9-36 7-27 0-26Z', '#C8453C')
        for j in range(4):
            for i in range(-1, 2):
                a, b = i*4.4 + (2.2 if j % 2 else 0), -29 - j*4.6
                if abs(a) < 6.7: o += plat(f'M{a-2} {b}Q{a} {b-4.6} {a+2} {b}Z', '#E46A54') + (f'<g transform="translate({a} {b}) rotate({a*8})"><path d="M-1.1-1.4L0-6.2L1.1-1.4Z" fill="#7A5BB8"/><path d="M0-6.2L.9-2H0Z" fill="#B9A2E0"/></g>' if (i + j) % 2 else '')
    for i, (l, r, p) in enumerate(((34, -62, -6), (34, 62, 6), (30, -33, -4), (30, 33, 4), (20, -8, -2), (20, 14, 2))): o += _lame(l, 3.7, ('#55935A', '#64A266', '#6FAB6C')[i//2], r, 0, 1, p)
    return _g(o, x, y, k)
def ti_pye(x, y, k=1.0): return _g('<path d="M-22 2Q-16-7 0-8Q16-7 22 2Z" fill="#7A4A2A"/>' + ''.join(_lame(l, 2.7, c, r, 0, -5, p) for l, r, p, c in ((20, -52, -3, '#3A7443'), (20, 52, 3, '#3A7443'), (24, -25, -2, '#55935A'), (24, 25, 2, '#55935A'), (26, 0, 0, '#6FAB6C'))) + '<path d="M-14 1Q0-7 14 1Z" fill="#8F5A34"/>', x, y, k)
def chodye(x, y, k=1.0):
    """La marmite où les boîtes cuisent."""
    o = ''.join(plat(f'M{a} 3C{a-4} -2 {a-1}-5 {a}-10C{a+4}-5 {a+4} -1 {a} 3Z', '#E8792B') + plat(f'M{a} 3C{a-1.8} 0 {a}-3 {a}-5C{a+2}-2 {a+1.8} 1 {a} 3Z', '#F9C83A') for a in (-13, -5, 3, 11))
    o += ''.join(bwet(a, -24, .42, False) for a in (-10, 1, 12)) + pose('M-22-32H22L19-9Q0-5-19-9Z', '#4A4A50') + plat('M8-32H22L19-9Q12-7 8-7Z', '#1F1F24', .4) + pose('M-24-34H24V-30.6H-24Z', '#66666E')
    return _g(o + ''.join(fil(f'M{a}-40q3-4 0-8t0-8', '#fff', 1.3, .75) for a in (-9, 2, 12)), x, y, k)
def foufou(x, y, k=1.0, inv=False):
    """Le colibri huppé en vol, le bec vers la gauche. Sans œil."""
    o = pose('M9 6C16 9 22 15 25 22L20 21.4L18 24.6C14 19 9 14 5 10Z', '#1E3A34')
    o += papier('M2-3C8-14 20-25 33-28C31-15 20-4 7 4Z', '#2D6B57', .2) + plat('M2-3C8-14 20-25 33-28C22-20 12-9 5 1Z', '#7FBFA0', .75) + ''.join(fil(f'M{5+i*2.4:.1f} {2-i*1.6:.1f}Q{14+i*3} {-6-i*3} {30-i*1.4:.1f} {-16-i*3.4:.1f}', '#173F34', .45, .6) for i in range(4))
    o += pose('M-10-6C-6-11 1-9 5-3C10 3 12 8 9 12C3 14-5 8-8 1C-10-1-11.6-3.4-10-6Z', '#2E7D58') + plat('M-9-1C-5 2 2 6 9 12C3 14-5 8-8 1Z', '#6E7F76', .9)
    o += pose('M-14-7C-13-12-7-13.4-4-10C-2-7-4-2-8-1.6C-12-1.4-14.6-4-14-7Z', '#2A7350') + pose('M-13-9.6C-12-14-9-18-5.6-20.6C-6-17-5-13-4.4-10.4Q-9-12.6-13-9.6Z', '#3FC08A') + plat('M-9.6-11.6L-5.6-20.6L-6.4-11.4Z', '#B6F0C8', .8)
    o += fil('M-13.8-6.4Q-20-6.4-26-4.6', '#20262A', 1.1)
    o += papier('M0-4C-3-15-1-27 6-35C11-25 11-13 6-2Z', '#3E8A6B', .2) + plat('M0-4C-3-15-1-27 6-35C4-25 3-14 4-3Z', '#A5D8BC', .75) + ''.join(fil(f'M{2.4+i*1.2:.1f}-4Q{3+i*1.6:.1f}-16 {5.6+i*.9:.1f} {-31+i*4}', '#1C4A3B', .4, .6) for i in range(3))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def kaisson(x, y, k=1.0): return _g(pose('M-24-20H24V0H-24Z', '#C08A4E') + ''.join(plat(f'M-24 {a}H24V{a+.9}H-24Z', '#6E4420', .7) for a in (-14, -7)) + plat('M-24-20H-20V0H-24ZM20-20H24V0H20Z', '#8E5E30', .8), x, y, k)
