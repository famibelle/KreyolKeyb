#!/usr/bin/env python3
"""Le cacao en papier découpé, de l'arbre à la tasse, et l'agouti. Repère : le bas de l'objet, ou son centre, en (0, 0).

Aucun œil sur la bête (règle du propriétaire)."""
import math
from personnages import pose, plat, fil
from nature import papier
from une import eclaircir
JAUNE, ORANGE, ROUGE, VERT = '#E8B02E', '#DE7A2A', '#B5392A', '#8FA03A'
BRUN, CHOCO, CREME = '#6B3F22', '#4A2817', '#FFF3DC'

def _g(d, x=0, y=0, k=1.0, r=0): return f'<g transform="translate({x} {y}) rotate({r}) scale({k})">{d}</g>'
def _contour(l, w, n=26):
    """La cabosse : pointue d'un bout, arrondie de l'autre ; [l] et [w] sont ses demi-axes."""
    p = []
    for i in range(n + 1):
        t = i / n; y = -l + 2*l*t; p.append((w*math.sin(math.pi*t**.86)**.78 if 0 < t < 1 else 0, y))
    return p
def _tranche(l, w, a, b):
    p = _contour(l, w); d = 'M' + 'L'.join(f'{x*a:.2f} {y:.2f}' for x, y in p) + 'L' + 'L'.join(f'{x*b:.2f} {y:.2f}' for x, y in reversed(p)) + 'Z'
    return d
def cabosse(l=20, c=JAUNE, x=0, y=0, r=0, queue=True):
    """La cabosse entière, avec ses côtes."""
    w = l*.5; o = fil(f'M0 {-l*.96}q{l*.04} {-l*.16} {-l*.05} {-l*.26}', '#6E4A26', l*.1) if queue else ''
    o += pose(_tranche(l, w, -1, 1), c)
    for i, (a, b) in enumerate(((-1, -.72), (-.36, .02), (.36, .66))): o += plat(_tranche(l, w, a, b), eclaircir(c, .34), .75)
    o += plat(_tranche(l, w, .8, 1), '#3A1A0A', .2)
    for a in (-.72, -.36, .02, .36, .66): o += fil('M' + 'L'.join(f'{px*a:.2f} {py:.2f}' for px, py in _contour(l*.97, w)), '#5A2A10', l*.02, .5)
    return _g(o, x, y, 1, r)
def feve(x, y, t=1.0, r=0, c=CREME):
    o = pose('M-3.4 0C-3.4-2.6-1.4-3.4 .4-3.1C2.8-2.8 3.8-1 3.5 .5C3 2.7 .6 3.1-1 2.9C-2.7 2.6-3.4 1.6-3.4 0Z', c) + plat('M-2-1.3Q0-2.6 2.2-1.6Q0-1.6-2-1.3Z', '#fff', .55)
    return _g(o, x, y, t, r)
def cabosse_ouverte(l=20, c=JAUNE, x=0, y=0, r=0):
    """Fendue en long : l'écorce, la chair pâle, et les fèves dans leur pulpe blanche."""
    w = l*.5; o = pose(_tranche(l, w, -1, 1), c) + plat(_tranche(l*.93, w*.87, -1, 1), '#F3D9A0') + plat(_tranche(l*.84, w*.7, -1, 1), '#C98F55')
    k = l*.046
    for i in range(7):
        yy = -l*.6 + i*l*.205; ec = w*.33*math.sin(math.pi*(i + 1.1)/8.6)
        o += feve(-ec - .02*l, yy, k, -28) + feve(ec + .02*l, yy + l*.09, k, 200)
    return _g(o, x, y, 1, r)
def tas(cs, x, y, k=1.0): return _g(''.join(cabosse(9, c, a, b, r) for c, a, b, r in cs), x, y, k)
def feuille(l, c='#4F8A3A', r=0, x=0, y=0):
    """La feuille du cacaoyer : longue, pointue, et pendante."""
    w = l*.17; d = f'M0 0C{w*1.2:.1f} {l*.2:.1f} {w*1.5:.1f} {l*.6:.1f} 0 {l}C{-w*1.5:.1f} {l*.6:.1f} {-w*1.2:.1f} {l*.2:.1f} 0 0Z'
    o = papier(d, c) + plat(f'M0 0C{w*1.2:.1f} {l*.2:.1f} {w*1.5:.1f} {l*.6:.1f} 0 {l}Z', eclaircir(c, .3), .7) + fil(f'M0 .6V{l*.92:.1f}', '#DCE8A8', l*.018)
    return _g(o, x, y, 1, r)
def fleur(x, y, t=1.0, r=0):
    """Cinq pétales pâles, un cœur rose : la fleur du cacaoyer, qui tient sur l'ongle."""
    o = ''.join(_g(pose('M0 0C-2.6-2.4-2-6.6 0-8.2C2-6.6 2.6-2.4 0 0Z', '#FFF6EA') + plat('M-.35-1V-6.4H.35V-1Z', '#D98A94', .6), 0, 0, 1, a) for a in range(0, 360, 72))
    o += ''.join(_g(pose('M0 0C-1.4-1.2-1.2-3.4 0-4.4C1.2-3.4 1.4-1.2 0 0Z', '#EFC75A'), 0, 0, 1, a) for a in range(36, 396, 72)) + '<circle r="1.25" fill="#B5485A"/>'
    return _g(o, x, y, t, r)
def pied_kako(x, y, k=1.0, fruits=True):
    """L'arbre : les feuilles en haut, les fleurs et les cabosses à même le tronc."""
    o = pose('M-4.6 0C-3.4-10-3.8-22-3.2-32C-6-42-13-50-21-57L-18.6-59.4C-10-54-4-49-.4-42C3-50 9-56 18-61L20.2-58.4C12-52 5.4-43 3.6-32C3.4-22 3.4-10 5.2 0Z', '#7A5230') + fil('M-1-4C-.4-16-1-28 0-38M1.8-10C2-18 1.6-26 2-32', '#5A3A1E', .5, .6)
    fs = [(-22, -60, 62), (-27, -58, 20), (-17, -64, 104), (-13, -57, -12), (-20, -66, 150), (-8, -63, 40), (0, -60, 12), (-3, -68, 175), (6, -66, -30), (12, -60, 14), (20, -62, -22), (24, -60, -62), (17, -67, -112), (10, -70, -160), (27, -63, -90), (-28, -62, 92), (3, -62, -8), (-11, -69, 128)]
    o = ''.join(papier(f'M{a-r_} {b}a{r_} {r_*.8} 0 1 1 {2*r_} 0a{r_} {r_*.8} 0 1 1 {-2*r_} 0Z', c) for a, b, r_, c in ((-15, -63, 14, '#2F6330'), (15, -64, 14, '#2F6330'), (0, -70, 16, '#3A7436'))) + o
    for i, (a, b, r) in enumerate(fs): o += feuille(19 + (i*7) % 6, ('#3F7A34', '#55923E', '#6BA548')[i % 3], r, a, b)
    if fruits:
        for l, c, a, b, r in ((6.4, JAUNE, -6.6, -25, 14), (6, ORANGE, 6.4, -18, -14), (5.4, VERT, 6.6, -34, -10), (5.8, ROUGE, -6.8, -9, 12)): o += cabosse(l, c, a, b, r)
        o += fleur(-.6, -30, .32) + fleur(1.6, -23, .3, 30) + fleur(-1.2, -16, .3, 12)
    return _g(o, x, y, k)

# ---- à la cuisine. Chaque objet pose en (0, 0), environ 60 de large
def tasse(x, y, k=1.0, c='#C41627', dedans='#6B3A1E', fume=True):
    o = '<path d="M21-30C40-32 40-8 17-10" fill="none" stroke="#10202A" stroke-width="7.4" opacity=".16"/>' + f'<path d="M20-31C38-33 38-10 17-11" fill="none" stroke="{c}" stroke-width="6"/>'
    o += pose('M-24-38H24C24-16 19 0 9 0H-9C-19 0-24-16-24-38Z', c) + plat('M-21-34C-20-18-16-5-8-2H-12C-18-6-22-18-22-34Z', eclaircir(c, .4), .7)
    o += '<ellipse cy="-38" rx="24" ry="6.2" fill="#FFFDF5"/>' + f'<ellipse cy="-37.4" rx="21" ry="4.6" fill="{dedans}"/><path d="M-13-38.4Q0-41.4 12-38.8" fill="none" stroke="#fff" stroke-width="1.1" opacity=".35"/>'
    if fume: o += ''.join(fil(f'M{a} -46C{a-5} -52 {a+5} -57 {a} -64', '#FFFDF5', 2.6, .8) for a in (-9, 1, 11))
    return _g(o, x, y, k)
def pot_de_lait(x, y, k=1.0):
    o = '<path d="M17-36C36-38 36-10 18-12" fill="none" stroke="#3E7FA8" stroke-width="5"/>' + pose('M-15-50L-24-54L-19-42C-24-30-24-8-17 0H17C24-8 24-30 16-46L17-52C6-49-6-49-15-50Z', '#6FAFD0') + plat('M-15-40C-19-28-19-10-14-3H-10C-14-12-14-28-10-42Z', '#fff', .35)
    return _g(o + '<path d="M-20-52Q-2-47 17-52Q0-56-20-52Z" fill="#FFFDF5"/>' + plat('M-20.6-20H20.6V-15H-20.6Z', '#FFFDF5', .85), x, y, k)
def sucre(x, y, k=1.0):
    o = pose('M-26-20H26C26-6 17 0 9 0H-9C-17 0-26-6-26-20Z', '#E8B02E') + plat('M-23-17H-16C-16-8-12-3-8-2C-17-2-23-8-23-17Z', '#fff', .4)
    return _g('<path d="M-24-20C-20-34-8-42 1-43C12-41 20-34 24-20Z" fill="#C98F45"/>' + plat('M-24-20C-20-34-8-42 1-43C-6-36-12-28-13-20Z', '#DDAE68') + ''.join(f'<circle cx="{a}" cy="{b}" r="1.1" fill="#F3D9A0"/>' for a, b in ((-12, -27), (-4, -34), (4, -28), (10, -33), (14, -25), (0, -23), (-8, -31), (8, -24))) + o, x, y, k)
def cannelle(x, y, k=1.0):
    def baton(a, b, r): return _g(pose('M-28-4.5H28V4.5H-28Z', '#A9622E') + plat('M-28-4.5H28V-1.6H-28Z', '#CC8A50') + '<ellipse cx="28" rx="2.6" ry="4.5" fill="#D9A070"/><path d="M27-2.4q2.6 1 .8 4.2" fill="none" stroke="#5A2E12" stroke-width="1.1"/>', a, b, 1, r)
    return _g(baton(0, -6, -7) + baton(0, -15, 9) + fil('M-3-24C-6-14-5-6-1 1', '#C41627', 2.2), x, y, k)
def miscade(x, y, k=1.0):
    o = pose('M-13-10C-13-20-6-25 1-25C10-25 15-18 14-10C13-3 7 0 0 0C-7 0-13-3-13-10Z', '#8A5A34') + fil('M-9-16Q0-22 10-17M-11-10Q0-14 12-10M-9-4Q0-8 10-4', '#5F3A1E', 1, .7)
    return _g(o, x, y, k)
def beurre(x, y, k=1.0): return _g(pose('M-34-4H34L28 0H-28Z', '#FFFDF5') + pose('M-24-22L-14-29H26L17-22Z', '#F9DE82') + pose('M-24-22H17V-4H-24Z', '#F3CC50') + pose('M17-22L26-29V-11L17-4Z', '#D9AC34') + fil('M-10-22V-4', '#C99A28', .8), x, y, k)
def pain(x, y, k=1.0):
    """Le pain au beurre, tressé."""
    o = plat('M-36 0H36V-4H-36Z', '#10202A', .14)
    for i in range(5): o += _g(pose('M-12 0C-14-14-6-21 3-21C13-21 17-10 13 0Z', '#C9853A') + plat('M-7-6C-7-14-1-18 5-18C0-14-3-9-3-4Z', '#EBB465', .9), -26 + i*13, 0, 1, -6 + i*3)
    return _g(o, x, y, k)
def baton_kako(x, y, k=1.0, r=0): return _g(pose('M-27-7H24Q29-7 29 0T24 7H-27Q-31 7-31 0T-27-7Z', CHOCO) + plat('M-26-5H23Q26-4 26-1H-28Q-29-4-26-5Z', '#8A5636', .8) + fil('M-14-7V7M0-7V7M14-7V7', '#2E170C', .8, .5), x, y, k, r)
def feves_seches(x, y, k=1.0): return _g(''.join(feve(a, b, 2.1, r, c) for a, b, r, c in ((-17, -6, 10, '#7A4526'), (-4, -5, -20, '#8E5532'), (10, -6, 24, '#6B3A1E'), (21, -4, -6, '#8E5532'), (-10, -14, -30, '#9A5F38'), (4, -15, 12, '#7A4526'), (15, -13, 40, '#9A5F38'), (-1, -23, -8, '#8E5532'))), x, y, k)
def chodyere(x, y, k=1.0, dedans='#7A4526', feu=True, cuillere=False):
    o = ''
    if feu: o += ''.join(_g(plat('M0 0C-7-4-5-10-1-16C0-11 5-9 4-4C4-1 2 0 0 0Z', '#E8622E') + plat('M0-1C-3-3-2-6 0-9C1-6 2.6-4 0-1Z', '#F6C84A'), a, 4) for a in (-16, -5, 6, 17))
    o += '<path d="M-31-30H-39V-22H-31M31-30H39V-22H31" fill="none" stroke="#2A2320" stroke-width="3.4"/>' + pose('M-32-40H32V-22C32-10 24-6 16-6H-16C-24-6-32-10-32-22Z', '#4A4440') + plat('M-29-36H-23V-20C-23-12-18-9-15-8C-24-8-29-14-29-22Z', '#fff', .22)
    o += '<ellipse cy="-40" rx="32" ry="6.4" fill="#6A625C"/>' + f'<ellipse cy="-39.6" rx="28.6" ry="4.8" fill="{dedans}"/>'
    if cuillere: o += '<path d="M6-39L24-72" stroke="#B07A45" stroke-width="4.4" stroke-linecap="round"/>'
    return _g(o, x, y, k)
def panier(x, y, k=1.0, contenu=''):
    o = contenu + pose('M-30-26H30L23 0H-23Z', '#C98F45') + ''.join(fil(f'M{-29+j*2.2} {-19+j*7}H{29-j*2.2}', '#8A5A24', 1.4, .7) for j in range(3)) + ''.join(fil(f'M{a} -25L{a*.78:.1f} -1', '#8A5A24', 1.1, .5) for a in range(-24, 25, 8)) + pose('M-32-29H32V-24H-32Z', '#DDAE68')
    return _g(o, x, y, k)

# ---- l'agouti, assis, une graine entre les pattes. Pas d'yeux.
def gouti(x, y, k=1.0, inv=False, graine=True):
    R, C = '#9A5A2C', '#C4702E'
    o = '<ellipse cx="0" cy="0" rx="27" ry="2.4" fill="#10202A" opacity=".24"/>'
    o += pose('M7-8L9.5-1.6H15.5V0H7L3-7Z', '#6E3E1E')                                                   # patte arrière du fond
    o += pose('M-22-9C-25-22-17-33-4-35C5-36 12-37 17-42C20-46 27-47 32-43L41-36.5C43-34.6 42-32 39-31.4C34-30 29-29.6 26-27C22-23 21-17 16-12C12-7 4-4-6-4C-15-4-21-4-22-9Z', R)
    o += plat('M-22-9C-25-22-17-33-4-35C-9-27-11-15-9-4.6C-16-4-21-4-22-9Z', C)                            # la croupe, plus orangée
    o += ''.join(fil(f'M{a} {b}l-2.6 3.4', '#E09A50', .7, .8) for a, b in ((-15, -27), (-11, -30), (-18, -21), (-14, -20), (-19, -14), (-13, -13), (-16, -9), (-10, -24)))
    o += plat('M26-27C22-23 21-17 16-12C15-18 18-25 24-29.6C29-31 35-31 40.6-32C34-30 29-29.6 26-27Z', '#E3B27C', .8)
    o += pose('M-14-6C-14-15-5-19 1-14C6-9 2-4-1-2.6L7-1.4V0H-11C-14-1-14.4-3-14-6Z', C)                    # patte arrière
    o += pose('M19.4-42.6C16.6-48-.4 0 20.6-49.4C24.4-49 24.6-44.6 23-41.8Z'.replace('16.6-48-.4 0', '16.8-46.4 17.6-49.6'), '#7A4422') + plat('M20.2-43.4C18.8-45.8 19.4-47.8 20.8-47.8C22.8-47.4 22.8-44.8 22-42.8Z', '#E0A08A')
    o += pose('M41-36.6C43-35.4 43.2-33.4 41.6-32.6C40-33 39.4-35 41-36.6Z', '#3A2014') + fil('M39.8-31.8Q37.4-31.4 36-32.2', '#4A2817', .7)
    o += fil('M38-34L46-36.4M38-33.4L46.4-32.6', '#F3D9A0', .4, .8)
    o += pose('M14-23.4C19-24 25-24 29-25.4L30.6-23C26-19.6 20-15.6 15-14.6C10-14-1.0-1.0 14-23.4Z'.replace('C10-14-1.0-1.0 14-23.4', 'C9-14.6 9-22.6 14-23.4'), '#A9632F')
    if graine: o += feve(32.4, -25.4, 1.05, 20, '#8E5532')
    return _g(o, x, y, 1 if not inv else 1, 0).replace('scale(1)', f'scale({-k if inv else k} {k})', 1)
