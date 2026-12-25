"""Les dessins du port et du charbon (B1, n° 5), en papier découpé. Pas d'yeux sur les bêtes.

Sauf mention, le pied du dessin est en (0, 0).
"""
import math, random
from pwason import pose, plat, fil, _g
from antan import marchande, pois, raies
NOIR, NOIR2 = '#2B2D33', '#45484F'

def blocs(w, h, n=26, graine=3):
    """Un tas de charbon : des éclats taillés à facettes, en cône. [w] de large, [h] de haut."""
    r = random.Random(graine); o = pose(f'M{-w/2} 0Q{-w*.3:.1f} {-h*.62:.1f} {-w*.06:.1f} {-h}Q{w*.28:.1f} {-h*.7:.1f} {w/2} 0Z', '#1F2126'); t = max(2.2, w / 15)
    for _ in range(n):
        a = r.uniform(-.9, .9); y = -h * (1 - abs(a)) * r.uniform(.04, .92); x = a * w / 2 * .94; s = t * r.uniform(.7, 1.25)
        o += pose(f'M{x-s:.1f} {y:.1f}L{x-s*.4:.1f} {y-s:.1f}L{x+s*.7:.1f} {y-s*.8:.1f}L{x+s:.1f} {y+s*.1:.1f}L{x+s*.2:.1f} {y+s*.6:.1f}Z', r.choice((NOIR, NOIR2, '#33363D'))) + plat(f'M{x-s*.4:.1f} {y-s:.1f}L{x+s*.7:.1f} {y-s*.8:.1f}L{x+s*.1:.1f} {y-s*.2:.1f}Z', '#8B909A', .75)
    return o
def tas(x, y, k=1.0, w=80, h=34, n=44): return _g(blocs(w, h, n), x, y, k)
def pannyé_(x=0, y=0, k=1.0, plein=True):
    """La manne : un grand panier d'osier. 34 de large, 24 de haut."""
    tresse = ''.join(''.join(plat(f'M{-14.6+3.5*i+(j%2)*1.7+(j*.9)-i*j*.22:.1f} {-18.6+j*4.1:.1f}h2v2.4h-2Z', '#8A5A2B', .55) for i in range(8)) for j in range(4))
    return _g((_g(blocs(29, 11, 15, 7), 0, -19) if plein else plat('M-15-21Q0-16 15-21Q0-26-15-21Z', '#5E3C1B')) + pose('M-17-21Q0-16.5 17-21L12.6-1Q0 2-12.6-1Z', '#C9853A') + tresse + fil('M-17-21Q0-16.5 17-21', '#E3B06A', 2.2) + fil('M-12.8-1.4Q0 1.6 12.8-1.4', '#8A5A2B', 1.4), x, y, k)
def sak(x, y, k=1.0): return _g(plat('M-15 1A15 2.6 0 1 0 15 1A15 2.6 0 1 0-15 1Z', '#10202A', .25) + _g(blocs(17, 9, 9, 5), 0, -26) + pose('M-10-28Q0-24 10-28C14-20 17-6 13 0H-13C-17-6-14-20-10-28Z', '#B79A6B') + ''.join(fil(f'M{a}-25Q{a*1.5:.1f}-12 {a*1.2:.1f}-1', '#8E7347', .7, .7) for a in (-7, -2, 3, 8)), x, y, k)
def batho(x, y, k=1.0, fume=True):
    """Le vapeur, de profil, la ligne de flottaison en y = 0. 190 de long, 100 de haut."""
    o = ''
    if fume: o += plat('M6-86C-2-96 10-106 0-114C-16-124-40-116-58-124C-46-110-30-112-18-104C-10-98-8-92-2-86Z', '#5F6570', .55)
    o += pose('M-52-24V-78H-49V-24ZM58-24V-74H61V-24Z', '#7A4E26') + fil('M-50-76L-90-26M-50-76L-14-46M60-72L92-28M60-72L30-46', '#4A4238', .8)
    o += pose('M-6-46L-3-86H12L15-46Z', '#C41627') + pose('M-3.4-86H12.4V-77H-4Z', '#1E2A33') + plat('M9-77L11.4-46H15L12.2-77Z', '#7E0D18', .7)
    o += pose('M-36-46H44V-24H-36Z', '#F6EEDD') + pose('M-41-49H49V-45H-41Z', '#C9853A') + ''.join(pose(f'M{a}-40h6v7h-6Z', '#2F5E78') for a in range(-30, 40, 12))
    o += pose('M-98-30L-88-26H92L98-29C96-18 91-7 84 0H-82C-90-8-95-18-98-30Z', '#22343F') + plat('M-94.6-22L-93-17.6H94.4L95.8-22Z', '#F6EEDD') + plat('M-87-5.4L-82 0H84L88.4-5.4Z', '#A82A1C') + ''.join(plat(f'M{a+2}-12A2.4 2.4 0 1 1 {a+1.9}-12Z', '#E3C77A') for a in range(-72, 80, 17))
    return _g(o, x, y, k)
def planch(x1, y1, x2, y2, w=5):
    """La passerelle : une planche avec ses tasseaux."""
    d = math.hypot(x2-x1, y2-y1); a = math.degrees(math.atan2(y2-y1, x2-x1))
    return f'<g transform="translate({x1} {y1}) rotate({a:.1f})">' + pose(f'M0 0H{d:.1f}V{w}H0Z', '#B07A42') + ''.join(plat(f'M{i} -.6h1.6v{w-.4}h-1.6Z', '#6E4420') for i in range(5, int(d), 9)) + '</g>'
_P = (('#6B3F26', '#3F7F8C', 'raie', '#C41627'), ('#55301C', '#C98F2E', 'pois', '#2F5E78'), ('#7A4A2D', '#A8482E', 'raie', '#F2B632'), ('#4C2B1A', '#5B7F4A', 'pois', '#C41627'))
def potez(x, y, k=1.0, i=0, plein=True, inv=False):
    """Une porteuse : robe retroussée par le tablier, tête attachée, la manne sur la tête. Les pieds en (x, y)."""
    p, r, t, m = _P[i]; et = raies(r) if t == 'raie' else pois(r, '#F6EEDD')
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k}) translate(0 -92)">' + marchande(p, r, et, ('', m), pannyé_(0, 1, 1.12, plein), tablier='#A9A08E', forme=('ronde', 'ovale')[i % 2] if i % 2 == 0 else 'ronde') + '</g>'

def kanpech(x, y, k=1.0, fleurs=True):
    """Le campêche : un tronc tordu et cannelé, des feuilles menues en cœur, des grappes jaunes. 100 de haut."""
    r = random.Random(11)
    o = plat('M-24 1A24 3.4 0 1 0 24 1A24 3.4 0 1 0-24 1Z', '#10202A', .22)
    o += pose('M-9 0C-6-12-10-20-7-30C-5-40-16-46-24-56L-20-59C-12-51-4-48-1-42C2-50 0-58-1-70L3.6-70C4.6-58 6-50 5-43C10-49 18-52 24-60L28-57C21-46 10-42 8-32C6-20 11-12 11 0Z', '#8C7A66') + ''.join(fil(d, '#5B4C3E', 1.1, .8) for d in ('M-4-1C-2-14-5-22-2-34', 'M2-1C3-14 0-22 3-34', 'M6.6-1C5-12 3-22 5.6-32'))
    for a, b, q, c in ((-24, -66, 16, '#3E6E3C'), (24, -67, 16, '#3E6E3C'), (0, -80, 18, '#4C8046'), (-12, -74, 13, '#5B9150'), (13, -74, 13, '#5B9150')):
        o += pose('M' + 'L'.join(f'{a+math.cos(t/14*2*math.pi)*q*(1+.13*(t%2)):.1f} {b+math.sin(t/14*2*math.pi)*q*.78*(1+.13*(t%2)):.1f}' for t in range(14)) + 'Z', c)
    for _ in range(60):
        a, b = r.uniform(-30, 30), r.uniform(-88, -62)
        if (a/33)**2 + ((b+74)/14)**2 < 1: o += plat(f'M{a:.1f} {b:.1f}q-2.6-2.8-.2-3.8q2.8 1 .2 3.8Z', r.choice(('#8CBF74', '#2F5A30')), .8)
    if fleurs:
        for a, b in ((-30, -58), (-20, -74), (-8, -62), (6, -86), (14, -64), (28, -72), (33, -58), (-2, -76)): o += ''.join(pose(f'M{a+c-1.5} {b+e}a1.7 1.7 0 1 1 3 0a1.7 1.7 0 1 1-3 0Z', ('#F6CE46', '#EDB72C')[g % 2]) for g, (c, e) in enumerate(((0, 0), (1.7, 2.7), (-1.4, 3), (.4, 5.6), (0, 8.2))))
    return _g(o, x, y, k)
def tronçon(x, y, k=1.0):
    """Une bûche coupée : l'aubier clair, le cœur rouge."""
    return _g(pose('M-26-13H14V3H-26Q-31-5-26-13Z', '#7B6A58') + ''.join(fil(f'M-26 {a}H12', '#54473A', .8, .7) for a in (-9, -5, -1)) + pose('M23-5A9 9 0 1 1 5-5A9 9 0 1 1 23-5Z', '#EBD3A4') + plat('M20-5A6 6 0 1 1 8-5A6 6 0 1 1 20-5Z', '#A8241C') + plat('M17-5A3 3 0 1 1 11-5A3 3 0 1 1 17-5Z', '#7C1512'), x, y, k)
def mori(x, y, k=1.0, inv=False):
    """La morue vivante : trois nageoires sur le dos, un barbillon sous le menton. Le centre en (0, 0), 76 de long, tête à droite."""
    o = pose('M-32 0L-44-9Q-41 0-44 9Z', '#6F6A48') + ''.join(pose(d, '#7D7750') for d in ('M20-9C16-17 11-20 7-20C6-16 5-13 4-10Z', 'M2-10C-3-17-8-19-12-18C-12-14-13-10-13-7Z', 'M-14-6C-19-12-23-13-27-12C-27-8-28-5-28-2Z', 'M-2 9C-6 16-10 18-14 17C-14 13-14 9-14 6Z', 'M-16 5C-20 11-24 12-27 11C-27 7-28 4-28 2Z'))
    o += pose('M38 2C34-8 22-13 8-13C-10-13-24-6-34-2.4V2.4C-24 7-8 12 8 12C22 12 32 9 38 2Z', '#A79C68') + plat('M37 4C30 10 20 12 8 12C-8 12-24 7-34 2.4C-14 6 16 6 37 4Z', '#F1E9CF')
    o += fil('M20-3Q6-8-6-2Q-20 0-33 0', '#F6F0DA', 1.3) + ''.join(plat(f'M{a+1.4} {b}a1.4 1.4 0 1 1-.1-.1Z', '#6F6A48', .8) for a, b in ((14, -8), (8, -9.6), (2, -7.6), (-4, -9), (-10, -5.4), (-17, -4.6), (10, -5), (-2, -5.4), (-24, -2.6)))
    o += fil('M23-9Q17-1 22 8', '#7D7750', 1.2) + pose('M17 3L8 11L6 5Z', '#7D7750') + fil('M31 7.4Q31 12 28 13.4', '#7D7750', 1.3) + fil('M37.4 2.6L30 4', '#6F6A48', 1)
    return _g(o, x, y, k) if not inv else f'<g transform="translate({x} {y}) scale({-k} {k})">{o}</g>'
def mori_sel(x, y, k=1.0):
    """La morue salée : ouverte à plat, raide, blanche de sel."""
    return _g(pose('M0-26C12-26 20-16 20-4C18 8 9 18 4 27L10 34H-10L-4 27C-9 18-18 8-20-4C-20-16-12-26 0-26Z', '#EADDB8') + plat('M0-22V28L-3 24C-7 16-15 7-16.4-4C-16-13-9-21 0-22Z', '#F8F1DC', .9) + fil('M0-24V28', '#B9A472', 1.2) + ''.join(fil(f'M{s*2} {b}L{s*(15-abs(b+4)*.28):.1f} {b-4}', '#CDBB8C', .8) for b in range(-16, 18, 6) for s in (-1, 1)) + ''.join(plat(f'M{a} {b}h1.6v1.6h-1.6Z', '#FFFFFF') for a, b in ((-9, -10), (7, -12), (10, 0), (-11, 3), (4, 9), (-5, 13), (2, -18))), x, y, k)
def ja(x, y, k=1.0, c='#B8683C'):
    """Une grande jarre de terre, comme sur le quai."""
    return _g(plat('M-16 1A16 2.8 0 1 0 16 1A16 2.8 0 1 0-16 1Z', '#10202A', .25) + pose('M-7-33H7L6-28C18-24 20-10 9 0H-9C-20-10-18-24-6-28Z', c) + pose('M-9-36H9V-32H-9Z', '#D58A58') + plat('M-11-20C-9-24-6-26-3-26C-8-20-10-12-6-4C-13-8-14-14-11-20Z', '#F0B58A', .6), x, y, k)
