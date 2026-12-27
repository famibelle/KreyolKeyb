"""A1 n° 6 : les gens du ka (boula, makè, danseuse), la petite grenouille de la nuit, le flamboyant.

Le boula est couché, on le joue à califourchon ; le makè est debout, entre les genoux (fiche d'inventaire du gwoka, UNESCO : voir LIEUX.md).
"""
import math, random
import personnages as P
from personnages import pose, plat, fil, perso, membre
from kannaval import ka, ROUGE, JAUNE, chacha
PEAU, BOIS, SOMBRE = '#F4E3C1', '#8A5A34', '#10202A'

def sans_bras(qui):
    """Le personnage sans ses bras, et de quoi les redessiner : (dessin, bras proche, bras lointain)."""
    vus = []; vrai = P.membre
    P.membre = lambda *a, **q: vus.append((a, q)) or ''
    try: d = P.QUI[qui]('bas')
    finally: P.membre = vrai
    loin, pres = vus
    return d, pres, loin
def bras_(m, coude, poignet, forme='repos', miroir=False, **q):
    a, _ = m; reste = a[6:]; l = _.get('l', reste[0] if reste else 13.5)
    return membre(a[0], coude, poignet, a[3], a[4], forme, l, miroir=miroir, **q)
def peau_de_face(y, r, c):
    """Le boula couché, vu du côté de la peau."""
    o = pose(f'M{-r-1.6} {y}A{r+1.6} {r+1.6} 0 1 1 {r+1.6} {y}A{r+1.6} {r+1.6} 0 1 1 {-r-1.6} {y}Z', c) + pose(f'M{-r} {y}A{r} {r} 0 1 1 {r} {y}A{r} {r} 0 1 1 {-r} {y}Z', PEAU)
    o += ''.join(plat(f'M{(r+.7)*math.cos(t)-1:.2f} {y+(r+.7)*math.sin(t):.2f}a1 1 0 1 0 2 0a1 1 0 1 0-2 0Z', '#F2B21E') for t in [i*math.pi/6 + .26 for i in range(12)])
    return o + plat(f'M{-r*.62} {y-r*.1}A{r*.62} {r*.62} 0 0 1 {r*.62} {y-r*.1}A{r*.7} {r*.6} 0 0 0 {-r*.62} {y-r*.1}Z', '#E3CB9C', .7)
def jambe(s, c, peau, ouvert=25):
    """Une jambe pliée, de face : la cuisse vient vers nous, le tibia descend. [s] : -1 ou 1."""
    k = s*ouvert
    o = pose(f'M{s*(ouvert-6)} 56.4H{s*(ouvert+2)}Q{s*(ouvert+7)} 57 {s*(ouvert+6.5)} 60.6H{s*(ouvert-6)}Z', peau)
    o += pose(f'M{s*2} 24C{s*12} 23 {s*(ouvert+1)} 27 {s*(ouvert+4)} 33C{s*(ouvert+5)} 38 {s*(ouvert+3.6)} 48 {s*(ouvert+3)} 56.8H{s*(ouvert-6.4)}C{s*(ouvert-7)} 50 {s*(ouvert-8)} 44 {s*(ouvert-9)} 40L{s*2} 38Z', c)
    return o + fil(f'M{s*(ouvert-8.4)} 39.4Q{s*(ouvert-3)} 38.6 {s*(ouvert+.4)} 34.6', '#10202A', .5, .4)
PANT = dict(ludo=('#C9A66B', '#8A5236'), albe=('#4B5563', '#5A3218'))
_n = [0]
def _haut(qui, y=33):
    d, a, b = sans_bras(qui); _n[0] += 1; i = f'assis{_n[0]}'
    return f'<clipPath id="{i}"><path d="M-40-90H40V{y}H-40Z"/></clipPath><g clip-path="url(#{i})">{d}</g>', a, b
def _pose(o, x, y, k, inv): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k}) translate(0 -60)">{o}</g>'
def joueur_boula(qui, x, y, k=1.0, inv=False, c=ROUGE, leve=False):
    """À califourchon sur le boula couché. Les pieds en (x, y)."""
    h, a, b = _haut(qui); p, s = PANT[qui]
    o = h + jambe(1, p, s) + jambe(-1, p, s) + peau_de_face(44, 14.4, c)
    o += bras_(b, (20.6, 7.4), (9.4, 23.4) if not leve else (12.6, 21), 'repos', False) + bras_(a, (-20.6, 7.4), (-9.4, 23.4), 'repos', True)
    return _pose(o, x, y, k, inv)
def joueur_make(qui, x, y, k=1.0, inv=False, c='#1F6B5A'):
    """Assis, le makè debout entre les genoux."""
    h, a, b = _haut(qui); p, s = PANT[qui]
    o = pose('M-13 36H13V40H-13Z', BOIS) + h + jambe(1, p, s, 23) + jambe(-1, p, s, 23) + ka(0, 61, 1.02, c)
    o += bras_(b, (21.4, 6.4), (8.6, 20.6), 'repos', False) + bras_(a, (-19.8, 8), (-7.4, 22.6), 'repos', True)
    return _pose(o, x, y, k, inv)
def danseuse(x, y, k=1.0, inv=False, jupe='#F2A81D', bord='#C41627'):
    """Nina danse : un bras en l'air, l'autre à la taille, la jupe qui tourne."""
    d, a, b = sans_bras('nina'); _n[0] += 1; i = f'assis{_n[0]}'; s = '#8E5532'
    pied = lambda q, w, z: pose(f'M{q} 40L{q+5.4} 40L{q+4.6+w*.2} {z-3}Q{q+6+w} {z-2} {q+6+w} {z}H{q-.4}L{q+.6} {z-4}Z', s)
    o = pied(-8, 3, 60.4) + pied(5, 4, 57)
    o += f'<clipPath id="{i}"><path d="M-40-90H40V9H-40Z"/></clipPath><g clip-path="url(#{i})">{d}</g>'
    f = P.eclaircir(jupe, -.22)
    o += pose('M-12.8 5.6Q-.4 9.4 11.8 5.6C17 18 25 30 36 38Q33 45 25 43.4Q20 50 11 47Q2 53-7 48Q-17 51-22 43Q-30 43-31 35C-22 26-16 16-12.8 5.6Z', jupe)
    o += plat('M36 38Q33 45 25 43.4Q20 50 11 47Q2 53-7 48Q-17 51-22 43Q-30 43-31 35L-29.4 33.4Q-27 39.6-20.6 39.6Q-16 46.8-6.6 44.4Q2 49 10.4 43.4Q18.6 46 23.6 40Q30.6 41.4 33.8 36.4Z', bord, .95)
    o += ''.join(fil(q, f, .6, .7) for q in ('M-9 9Q-14 26-21 38', 'M-3 10Q-5 28-7 43', 'M4 10Q7 28 10.6 42', 'M9.4 8.6Q15 26 24 38'))
    o += pose('M-12.8 4.6Q-.4 8.4 11.8 4.6L11.6 8.8Q-.4 12.6-12.6 8.8Z', bord)
    r = random.Random(4)
    for _ in range(22):
        t = r.uniform(12, 37); w = 10 + (t-8)*.62; u = r.uniform(-w, w); o += f'<circle cx="{u:.1f}" cy="{t:.1f}" r=".8" fill="#FFF8E6"/>'
    o += bras_(b, (25.6, 4), (12.4, 13.6), 'repos', False) + bras_(a, (-29.4, -13), (-33, -32), 'ouverte', True, tour=-8)
    return _pose(o, x, y, k, inv)

def gounouy(x, y, k=1.0, inv=False, chante=True):
    """La petite grenouille des nuits, de profil, assise, la gorge gonflée. Pas d'yeux."""
    c, f, v = '#A9743F', '#7C4E26', '#EBD3A6'; cl = P.eclaircir(c, .14); b = P.boudin
    doigts = lambda a, h, s: ''.join(fil(f'M{a} {h}L{a+s*d} {h+e}', cl, 1.2) + f'<circle cx="{a+s*d}" cy="{h+e}" r="1.05" fill="{cl}"/>' for d, e in ((3.4, -.9), (4, .6), (3, 1.7)))
    o = pose(b((-5, 2), (-3, 10.6), 2, 1.3), f) + doigts(-3, 10.6, -1)
    if chante: o += pose('M-22.6-10.6C-30-9-31.6-.6-26 3C-20 6.6-12 3-11-3.4Z', v) + plat('M-27.6-5.4Q-29.6-2-27 .6Q-26.6-3-23.6-6Z', '#FFF8E6', .85)
    o += pose('M-26-13.4C-24.6-16-21-17.4-19-18.4C-18-21.6-13-22-11.4-18.8C-4-18-6-15 2-11C12-6 20 0 21 6C21.4 11 16 12.4 9 12C0 11.6-8 9-12 3C-14-1-14.6-3-15.4-5.4C-19-7.4-24-9.4-26-13.4Z', c)
    o += plat('M-15.4-5.4C-14.6-3-14-1-12 3C-8 9 0 11.6 9 12Q-1 6-6-1Q-10-5-15.4-5.4Z', v, .85) + fil('M-25.6-13.2Q-18-9.4-11.6-11', f, .8)
    o += plat('M-11.4-18.8C-4-18-6-15 2-11C12-6 20 0 21 6Q13-3 2-7.6Q-7-12-11.4-18.8Z', P.eclaircir(c, .26), .7) + ''.join(plat(f'M{p} {q}l4.6 1.6l-.8 2.4l-4.8-1.8Z', f, .6) for p, q in ((-6, -13.4), (2, -8.8), (9, -4)))
    o += pose('M14 9.6L19 12.4H-1.6Q-3.6 11.6-1.6 10.4Z', cl) + doigts(-1.6, 11.4, -1)                                      # le long pied, à plat
    o += P.fondu([b((2, 2.6), (15.6, 9.8), 2.6, 1.7)], P.eclaircir(c, -.08)) + P.fondu([b((15.6, 4.4), (2.2, 1.8), 5.4, 3)], cl) + ''.join(plat(f'M{p} {q}l1.6-3.6l2 .4l-1.4 3.8Z', f, .55) for p, q in ((6, 4.6), (11, 6)))
    o += P.fondu([b((-9, .4), (-12.4, 11), 2.6, 1.5)], cl) + doigts(-12.4, 11, -1)
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def _petale(l, w, c, a, raies=False):
    o = pose(f'M-1 0C-1.6 {-l*.35:.1f} {-w} {-l*.5:.1f} {-w*.94} {-l*.8:.1f}Q{-w*.4} {-l*1.08:.1f} 0 {-l*.97:.1f}Q{w*.4} {-l*1.08:.1f} {w*.94} {-l*.8:.1f}C{w} {-l*.5:.1f} 1.6 {-l*.35:.1f} 1 0Z', c)
    o += ''.join(fil(f'M0 {-l*.3:.1f}Q{b*.5} {-l*.55:.1f} {b} {-l*.86:.1f}', P.eclaircir(c, -.2), .4, .7) for b in (-w*.5, 0, w*.5))
    if raies: o += ''.join(fil(f'M{b*.3} {-l*.36:.1f}L{b} {-l*.8:.1f}', '#C41627', .9) for b in (-w*.5, 0, w*.5)) + plat(f'M-1 {-l*.26:.1f}Q0 {-l*.62:.1f} 1 {-l*.26:.1f}Z', '#F2B21E')
    return f'<g transform="rotate({a})">{o}</g>'
def flanbwayan(x, y, k=1.0, r=0):
    """La fleur, de face : quatre pétales rouges, et un cinquième, pâle et rayé."""
    o = ''.join(pose('M-1.4 0L-2.6-9L0-13L2.6-9L1.4 0Z', '#8FA53A') .join((f'<g transform="rotate({a})">', '</g>')) for a in (36, 108, 180, 252, 324))
    o += ''.join(_petale(23, 8.4, '#D8341F', a) for a in (72, 144, 216, 288)) + _petale(22, 7.4, '#FFF1CF', 0, True)
    o += ''.join(f'<g transform="rotate({a})">' + fil('M0 0Q1-6 .4-12', '#F0603A', .7) + '<ellipse cx=".4" cy="-12.6" rx="1.1" ry=".7" fill="#7A2414"/></g>' for a in (100, 124, 150, 172, 194, 216, 242))
    return f'<g transform="translate({x} {y}) rotate({r}) scale({k})">{o}</g>'
def gousse(x, y, l=30, r=0, c='#5A3218'):
    """La gousse : longue, plate, brune."""
    o = fil('M0 0V-5', BOIS, 1.2) + pose(f'M0-1C3 1 3.4 {l*.2} 3 {l*.5}C2.8 {l*.8} 2 {l*.96} -.6 {l}C-2.6 {l*.9}-3 {l*.7}-2.6 {l*.45}C-2.4 {l*.2}-2.4 1 0-1Z', c)
    return f'<g transform="translate({x} {y}) rotate({r})">{o}' + ''.join(fil(f'M-2.2 {l*t:.1f}Q0 {l*t+1:.1f} 2.4 {l*t:.1f}', P.eclaircir(c, .25), .45) for t in (.16, .28, .4, .52, .64, .76, .88)) + '</g>'
def pied_flanbwayan(x, y, k=1.0, gousses=True):
    """L'arbre : bas, large comme un parasol, tout rouge."""
    r = random.Random(9); o = pose('M-7 0Q-4.6-3-4.4-14C-5-24-14-30-25-36L-22.6-38C-13-34-5-29-1-23C1-31 9-37 20-42L22-39.6C12-34 5-28 4.6-14Q5-3 8 0Z', '#8A7560')
    def masse(n, cy, rx, ry, cs, t):
        s = ''
        for i in range(n):
            a = r.uniform(0, 2*math.pi); q = math.sqrt(r.random()); px, py = rx*q*math.cos(a), cy + ry*q*math.sin(a) - abs(math.cos(a*.5))*0 + (px_ := 0)
            py += 9*(px/rx)**2; s += f'<ellipse cx="{px:.1f}" cy="{py:.1f}" rx="{t*r.uniform(.8, 1.4):.1f}" ry="{t*.62:.1f}" fill="{r.choice(cs)}"/>'
        return s
    o += '<g filter="none">' + masse(130, -40, 54, 8, ('#3F6B2C', '#4F7F34', '#35592A'), 4) + '</g>'
    if gousses: o += ''.join(f'<g transform="translate({a} {b}) scale(.42)">{gousse(0, 0, 38, c)}</g>' for a, b, c in ((-36, -30, 6), (-30, -31, -4), (-14, -33, -5), (21, -32, 4), (27, -31, -3), (40, -28, -6)))
    o += masse(190, -47, 55, 9.5, ('#C9281B', '#D8341F', '#E5492B', '#B31D18'), 3.6) + masse(46, -52, 46, 7, ('#F0693F', '#EE5A33'), 2.4) + masse(16, -48, 50, 8, ('#5E8C3C',), 2.2)
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
def tòch(x, y, k=1.0):
    """Une torche plantée, sa flamme tranquille."""
    return f'<g transform="translate({x} {y}) scale({k})"><circle cx="0" cy="-34" r="15" fill="#FFC24A" opacity=".22"/>' + pose('M-1.6 0L-2.4-26H2.4L1.6 0Z', BOIS) + pose('M-3.4-26H3.4L2.6-20H-2.6Z', '#5A3218') + plat('M-3.4-26C-6-32-1-35-.6-42C4-37 6-31 3.4-26Z', '#F2801E') + plat('M-1.6-26C-3-30 0-32 .4-35.6C2.6-32 3-29 1.6-26Z', '#FFE08A') + '</g>'

if __name__ == '__main__':
    import sys
    d = joueur_boula('albe', 60, 150, 2) + joueur_make('ludo', 175, 150, 2) + danseuse(290, 150, 2) + gounouy(70, 200, 1.6) + flanbwayan(150, 200, 1.2) + gousse(190, 175, 40, 10) + pied_flanbwayan(270, 235, 1) + tòch(20, 240, 1.2) + joueur_boula('ludo', 350, 240, 1, True)
    open(sys.argv[1], 'w').write(f'<body style="margin:0;background:#CFE3E0"><svg viewBox="0 0 380 245" width="1520">{d}</svg></body>')
