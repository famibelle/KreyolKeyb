"""Les personnages des magazines, en papier découpé : visage de trois quarts, bras, vêtements en pièces collées.

Repère : le sommet du crâne à y = -52, l'épaule à -16, le coude à 9, le poignet au repos à 31, le bas du dessin à 60.
Une main au repos arrive à mi-cuisse : dans une fenêtre coupée à la taille, elle ne se voit pas, et c'est normal.
Le visage regarde à droite ; le bras proche est donc celui de gauche."""
import math
from une import eclaircir

def ombre(d, w=0):
    s = f' stroke="#10202A" stroke-width="{w}" stroke-linejoin="round"' if w else ''
    return f'<path d="{d}" transform="translate(.8 .9)" fill="#10202A"{s} opacity=".1"/><path d="{d}" transform="translate(.35 .45)" fill="#10202A"{s} opacity=".18"/>'
def pose(d, c, l=.3):
    """Une pièce de papier : son ombre, l'arête qui prend la lumière, l'aplat."""
    return ombre(d) + f'<path d="{d}" fill="{c}" stroke="{eclaircir(c, l)}" stroke-width=".26" stroke-linejoin="round"/>'
def plat(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' opacity="{o}"' if o != 1 else '') + '/>'
def fil(d, c, w, o=1): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"' + (f' opacity="{o}"' if o != 1 else '') + '/>'
def fondu(formes, c, l=.3, bords=None):
    """Plusieurs formes d'une seule pièce : les ombres, puis les arêtes, puis les aplats, sans couture entre elles."""
    b = bords or formes; tous = lambda f, a: ''.join(f'<path d="{d}" {a}/>' for d in f)
    noir = tous(b, 'fill="#10202A"')      # sorti du f-string : imbriquer la même apostrophe demande Python 3.12
    return ''.join(f'<g transform="translate({x} {y})" opacity="{o}">{noir}</g>' for x, y, o in ((.8, .9, .1), (.35, .45, .18))) + tous(b, f'fill="none" stroke="{eclaircir(c, l)}" stroke-width=".5"') + tous(formes, f'fill="{c}"')
def boudin(a, b, ra, rb):
    """Un segment arrondi qui s'affine, de [a] (rayon ra) à [b] (rayon rb)."""
    n = math.hypot(b[0]-a[0], b[1]-a[1]) or 1; ux, uy = -(b[1]-a[1])/n, (b[0]-a[0])/n
    p = lambda q, r: f'{q[0]+ux*r:.2f} {q[1]+uy*r:.2f}'
    return f'M{p(a,ra)}L{p(b,rb)}A{rb} {rb} 0 0 0 {p(b,-rb)}L{p(a,-ra)}A{ra} {ra} 0 0 0 {p(a,ra)}Z'

# ---------- les mains ----------
# doigts, dans le repère de la main (poignet en 0,0, doigts vers le haut) : index, majeur, annulaire, auriculaire, pouce
MAINS = dict(
    ouverte=[((-2.3, -6), (-3.9, -12.3)), ((-.7, -6.5), (-1.2, -13.7)), ((1, -6.4), (1.6, -13)), ((2.5, -5.6), (4.1, -10.9)), ((-2.2, -2.4), (-5.3, -5.4)), ((-5.3, -5.4), (-6.2, -7.9))],
    repos=[((-2.2, -6), (-2.5, -11.4)), ((-.7, -6.5), (-.6, -12.6)), ((.9, -6.4), (1.2, -12)), ((2.4, -5.6), (2.8, -10.2)), ((-2.2, -2.2), (-3.9, -5)), ((-3.9, -5), (-3.7, -7.8))],
    index=[((-2.2, -6), (-3, -13.6)), ((-.6, -6.3), (.2, -8.4)), ((1, -6), (1.8, -8)), ((2.4, -5.2), (3.1, -6.9)), ((-2, -2.4), (-3.9, -4.4)), ((-3.9, -4.4), (-1.4, -6.4))],
    prise=[((-2, -5.4), (-2.9, -8)), ((-.5, -5.8), (-1, -8.6)), ((1, -5.7), (.8, -8.4)), ((2.3, -5), (2.5, -7.4)), ((-2, -2.4), (-3.6, -4.8)), ((-3.6, -4.8), (-2.2, -6.6))])
def main(x, y, r, c, forme='repos', miroir=False, k=1.0):
    f = eclaircir(c, -.24)
    d = [boudin(a, b, 1.12, .92) for a, b in MAINS[forme]] + ['M-2.3 1.4L-2.9-3Q-3.2-6-2.6-7.2Q.4-8.4 3.2-6.4Q3.6-4 2.7-1.4L2.4 1.4Z']
    plis = {'ouverte': 'M-1.9-2.2Q-.2-3.2-.3-5.9M2.4-4.6Q.6-5.4-1-4.6', 'repos': 'M-1.4-6.4L-1.5-9.6M.2-6.6L.4-10.2M1.7-6.2L2-9.2', 'index': 'M-.9-4.6Q-.4-6 .3-6M.7-4.4Q1.2-5.6 1.9-5.4', 'prise': 'M-1.3-5L-1.9-7.6M.2-5.3L0-8M1.7-5L1.7-7.2'}[forme]
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-k if miroir else k} {k})">{fondu(d, c)}{fil(plis, f, .26, .8)}</g>'

def bras(epaule, coude, poignet, c, forme='repos', peau='#fff', miroir=False, revers=None, r=(4.5, 3.6, 2.75), devant='', tour=None, montre=None):
    """Un bras d'une seule pièce, de l'épaule au poignet, puis la main dans le prolongement de l'avant-bras."""
    a = math.degrees(math.atan2(poignet[1]-coude[1], poignet[0]-coude[0])) + 90; f = eclaircir(c, -.3)
    n = math.hypot(poignet[0]-coude[0], poignet[1]-coude[1]); u = ((poignet[0]-coude[0])/n, (poignet[1]-coude[1])/n)
    o = main(poignet[0]-u[0]*.6, poignet[1]-u[1]*.6, a if tour is None else tour, peau, forme, miroir)
    bout = (poignet[0]-u[0]*2.4, poignet[1]-u[1]*2.4); t = .45; haut = (epaule[0]+(coude[0]-epaule[0])*t, epaule[1]+(coude[1]-epaule[1])*t)
    v = (-u[1], u[0]); P = lambda t, s: f'{coude[0]+u[0]*t+v[0]*s:.2f} {coude[1]+u[1]*t+v[1]*s:.2f}'
    m = math.hypot(epaule[0]-coude[0], epaule[1]-coude[1]); w = ((epaule[0]-coude[0])/m, (epaule[1]-coude[1])/m)      # du coude vers l'épaule
    s = 1 if w[0]*v[0] + w[1]*v[1] > 0 else -1; g = n - 2.4; r1 = r[1]                                               # s : le côté du pli
    # l'avant-bras : le muscle gonfle sous le coude, puis s'affine jusqu'au poignet
    avant = (f'M{P(0, -s*r1)}C{P(g*.2, -s*r1*1.08)} {P(g*.45, -s*r1*1.04)} {P(g, -s*r[2])}L{P(g+1.4, -s*r[2]*.96)}L{P(g+1.4, s*r[2]*.96)}L{P(g, s*r[2])}'
             f'C{P(g*.6, s*r1*.98)} {P(g*.36, s*r1*1.22)} {P(g*.12, s*r1*1.04)}L{P(0, s*r1*.9)}Z')
    pieces, bords = [boudin(epaule, coude, r[0], r1), avant], [boudin(haut, coude, r[0]+(r1-r[0])*t, r1), avant]
    plie = w[0]*u[0] + w[1]*u[1]                                                                                    # -1 : bras tendu ; vers 1 : bras replié
    if plie > -.5:                                                                                                  # la pointe du coude, à l'extérieur du pli
        b = (-w[0]-u[0], -w[1]-u[1]); l = math.hypot(*b); b = (b[0]/l, b[1]/l); e = lambda d, k, q: (coude[0]+d[0]*k+q[0]*r1*.97, coude[1]+d[1]*k+q[1]*r1*.97)
        ho = (-w[1], w[0]); ho = ho if ho[0]*b[0] + ho[1]*b[1] > 0 else (w[1], -w[0]); vo = (-s*v[0], -s*v[1])
        A, B, C = e(w, 4.6, ho), (coude[0]+b[0]*r1*1.62, coude[1]+b[1]*r1*1.62), e(u, 4.6, vo)
        os = f'M{A[0]:.2f} {A[1]:.2f}Q{B[0]:.2f} {B[1]:.2f} {C[0]:.2f} {C[1]:.2f}L{coude[0]:.2f} {coude[1]:.2f}Z'; pieces.append(os); bords.append(os)
    o += fondu(pieces, c, bords=bords)
    if plie > -.5:
        k = r1 / max(.45, math.sqrt((1 - plie) / 2)); c1 = (coude[0]-b[0]*k, coude[1]-b[1]*k)                          # le pli part du creux et s'arrête avant l'os
        o += fil(f'M{c1[0]:.2f} {c1[1]:.2f}Q{coude[0]-b[0]*k*.5+u[0]*.7:.2f} {coude[1]-b[1]*k*.5+u[1]*.7:.2f} {coude[0]-b[0]*.5:.2f} {coude[1]-b[1]*.5:.2f}', f, .42, .8)
        o += fil(f'M{coude[0]+b[0]*r1*.5+w[0]*1.5:.2f} {coude[1]+b[1]*r1*.5+w[1]*1.5:.2f}Q{coude[0]+b[0]*r1*.95:.2f} {coude[1]+b[1]*r1*.95:.2f} {coude[0]+b[0]*r1*.5+u[0]*1.5:.2f} {coude[1]+b[1]*r1*.5+u[1]*1.5:.2f}', f, .32, .5)
    else: o += fil(f'M{P(-1, s*2.8)}Q{P(.4, s*1)} {P(.6, -s*.6)}', f, .36, .6)
    if revers:
        q = lambda t, s: f'{poignet[0]-u[0]*t+v[0]*s:.2f} {poignet[1]-u[1]*t+v[1]*s:.2f}'; w = r[2] + .45
        o += pose(f'M{q(3.6, w)}L{q(-.5, w-.1)}L{q(-.5, -w+.1)}L{q(3.6, -w)}Z', revers)
    return o + devant

# ---------- la tête ----------
# le bas du visage, propre à chacun : (de la joue gauche au menton, du menton à la pommette droite)
FORMES = dict(
    fine=('C-6-34-4.6-32.4-2.6-30.6C-.8-28.8 1.8-27.4 3.5-28.2', 'C5.6-29.4 7.2-32.6 7.9-35.8'),
    forte=('C-6.2-33.4-5.2-31-3-29.3C-.8-27.7 2.6-27 4.6-27.7', 'C6.8-28.8 7.8-32.2 8.2-35.8'),
    ovale=('C-6-33.8-4.8-31.6-2.7-29.8C-.8-28.1 2-27.1 3.9-27.9', 'C6.3-29.2 7.7-32.6 8.2-35.8'),
    ronde=('C-6.4-33.6-5.3-31.6-3-29.8C-.9-28.3 1.8-27.7 3.8-28.4', 'C6.4-29.6 8-32.4 8.3-35.6'))
def tete(d, r=0): return f'<g transform="translate(0 1.9) rotate({r} 0 -27) translate(0 -28) scale(1.05) translate(0 28)">{d}</g>'
def cou(peau, l=4.4):
    f = eclaircir(peau, -.24)
    return pose(f'M{-l+.2}-33V-25Q{-l-.6}-21.5-7.6-20Q0-12 8-20Q{l+.6}-21.5 {l+.2}-25V-31Z', peau) + plat(f'M{-l+.2}-30.6Q-1-26 3-26L{l+.2}-27.4V-23.6Q0-22 {-l+.2}-27.6Z', f, .7)
def visage(peau, iris='#4A2E1A', levres='#B5483F', sourcil='#3A2214', age=False, barbe=None, cils=False, forme='ovale', nez=1.0, pleines=False, joue='#D9483B'):
    f = eclaircir(peau, -.26); m = eclaircir(peau, -.1); g, d = FORMES[forme]
    o = pose('M-5.4-39.8Q-8.2-40.6-8-37.6Q-7.7-34.8-5.6-35.2Z', peau) + fil('M-6.9-38.5Q-7.2-37-6.2-36.4', f, .35)
    o += pose(f'M-6.4-42L-6.2-36.6{g}{d}C8.5-37.3 8.3-38.6 7.7-39.9C7.5-41 8.1-41.8 7.9-43.6C7.6-51-6.6-50-6.4-42Z', peau)
    o += plat(f'M-6.4-42L-6.2-36.6{g}Q-.6-29.8-2.6-33.4Q-4.4-37.6-3.8-44Z', m, .8)                                                                                # le côté à l'ombre
    o += plat('M1.2-44.6Q4.4-46.6 6.8-44.4Q7-43.4 6.2-43Q4-43.6 1.8-43.2Z', eclaircir(peau, .2), .5)                                                               # la lumière sur le front
    for x, y, a, b, t in ((-1.4, -35.4, 2.3, 1.5, .15), (7, -35.6, 1, 1.3, .12)): o += f'<ellipse cx="{x}" cy="{y}" rx="{a}" ry="{b}" fill="{joue}" opacity="{t}"/>'
    if barbe:
        o += plat(f'M-6.2-38.6L-6.2-36.6{g}{d}Q7.2-34.8 6.6-35Q4.4-35.8 2-34.9Q.4-34.6-.8-33.4Q-2.8-32.6-4.2-35.4Q-5.2-37.4-6.2-38.6Z', barbe)
        o += fil('M-4.4-33.4L-3.8-32M-3-32.2L-2.2-30.8M-1.4-31.2L-.6-29.8M.4-30.4L1-29M2.4-30L2.8-28.6M4.4-30.2L4.6-28.8M6-31.4L5.9-30M-3.6-34L-3-33M7-33.4L6.8-32.2', eclaircir(barbe, -.22), .26, .7) + fil('M.4-34.4L1-33.9M2.2-34.8L2.6-34.2M6-34.8L5.8-34.2', eclaircir(barbe, .25), .24)
    n = nez; q = lambda v: f'{v:.2f}'                                                                                                                              # le nez : l'arête, l'aile, la narine
    o += plat(f'M4.4-40.4Q5.2-38.4 {q(5.4+1.2*n)}-36.7Q{q(5.6+1.3*n)}-35.5 {q(5+.6*n)}-35.3Q4.4-35 {q(4.4-1*n)}-35.6Q{q(4.2-1*n)}-36.7 {q(4.7-.6*n)}-36.9Q5-38.4 4.4-40.4Z', f, .3)
    o += fil(f'M4.5-40Q5.2-38.2 {q(5.4+1.1*n)}-36.6Q{q(5.6+1.2*n)}-35.6 {q(5.1+.5*n)}-35.4', f, .3, .7) + fil(f'M{q(4.6-1*n)}-35.7Q{q(4.6-.5*n)}-35.1 4.7-35.4Q5.1-35.1 {q(5+.4*n)}-35.5', eclaircir(peau, -.48), .3)
    for cx, w in ((1.1, 1.85), (6.5, 1.22)):                                                                                                                      # les yeux, sous leurs paupières
        o += plat(f'M{cx-w-.2:.2f}-39Q{cx}-41.6 {cx+w+.1:.2f}-39.2L{cx+w:.2f}-39.6Q{cx}-42 {cx-w:.2f}-39.6Z', f, .35)
        o += plat(f'M{cx-w:.2f}-38.9Q{cx-.1:.2f}-41.2 {cx+w:.2f}-39.1Q{cx+.1:.2f}-37.5 {cx-w:.2f}-38.9Z', '#FFFDF7') + f'<ellipse cx="{cx+.12*w:.2f}" cy="-39.2" rx="{.5*w:.2f}" ry=".98" fill="{iris}"/><ellipse cx="{cx+.12*w:.2f}" cy="-39.2" rx="{.26*w:.2f}" ry=".52" fill="#140C08"/><circle cx="{cx+.34*w:.2f}" cy="-39.65" r=".25" fill="#fff"/>'
        o += fil(f'M{cx-w-.15:.2f}-38.85Q{cx-.1:.2f}-41.3 {cx+w+.05:.2f}-39.1', '#2A1A12', .44) + fil(f'M{cx-w+.5:.2f}-38.3Q{cx+.1:.2f}-37.6 {cx+w-.3:.2f}-38.5', f, .22)
        o += plat(f'M{cx-w-.2:.2f}-41.9Q{cx-.2:.2f}-43.8 {cx+w+.2:.2f}-42.5Q{cx-.1:.2f}-43 {cx-w-.2:.2f}-41.9Z', sourcil) + fil(f'M{cx-w-.1:.2f}-42Q{cx-.2:.2f}-43.4 {cx+w:.2f}-42.6', sourcil, .5)
        if cils and cx < 3: o += fil(f'M{cx-w-.15:.2f}-38.85L{cx-w-.75:.2f}-39.5M{cx-w+.3:.2f}-39.7L{cx-w-.2:.2f}-40.3', '#2A1A12', .32)
    if pleines: o += plat('M1.4-33.1Q2.6-34.3 3.6-34.2Q4.2-33.9 4.8-34.2Q5.8-34.2 6.7-33.3Q5.6-30.4 3.8-30.5Q2.2-30.7 1.4-33.1Z', levres) + plat('M2.1-33Q4.2-33 6.1-33.2Q4.4-31.9 2.1-33Z', '#FFFDF7') + fil('M3-31.2Q4-30.9 4.8-31.3', eclaircir(levres, .3), .3, .8)
    else: o += plat('M1.4-33.2Q3-34 4.2-33.6Q5.4-34 6.5-33.5Q4.8-30.7 1.4-33.2Z', levres) + plat('M2.1-33Q4.2-32.9 6-33.2Q4.4-31.8 2.1-33Z', '#FFFDF7')
    o += fil('M3.1-29.9Q4-29.6 4.8-30', f, .26) + fil('M.9-33.7Q.5-33.1.9-32.6', f, .26)
    if age: o += fil('M-1.5-38.4L-2.5-37.9M-1.4-37.7L-2.3-37M.4-35Q-.4-33.7.1-32.3M2.6-45Q4.4-45.4 6-44.9M-.2-37.2Q1-36.7 2.2-37.2', f, .26)
    return o

# ---------- les quatre personnages ----------
# Nina, jeune femme ; Ludo, jeune homme ; Man Titin, marchande ; Misyé Albè, retraité.
_n = 0
def manche(a, b, col, l=13.5):
    """Une manche courte : fondue dans l'épaule, coupée net au-dessus du coude."""
    n = math.hypot(b[0]-a[0], b[1]-a[1]); u = ((b[0]-a[0])/n, (b[1]-a[1])/n); P = lambda t, w: f'{a[0]+u[0]*t-u[1]*w:.2f} {a[1]+u[1]*t+u[0]*w:.2f}'
    d = f'M{P(0,-4.5)}L{P(l,-5)}Q{P(l+1.5,0)} {P(l,5)}L{P(0,4.5)}A4.5 4.5 0 0 1 {P(0,-4.5)}Z'; e = f'M{P(l*.45,-4.7)}L{P(l,-5)}Q{P(l+1.5,0)} {P(l,5)}L{P(l*.4,4.7)}'
    return ombre(f'{e}Z') + fil(e, eclaircir(col, .16), .5) + plat(d, col) + plat(f'M{P(l-1.6,-4.9)}L{P(l,-5)}Q{P(l+1.5,0)} {P(l,5)}L{P(l-1.6,4.9)}Q{P(l-.1,0)} {P(l-1.6,-4.9)}Z', eclaircir(col, .12))
def membre(a, b, w, peau, col, forme='repos', l=13.5, **q):
    """Un bras nu et sa manche courte."""
    return bras(a, b, w, peau, forme, peau, r=(4, 3.3, 2.3), **q) + manche(a, b, col, l)
def geste_bras(geste, p, h, l=13.5, peau2=None):
    """Le bras proche (à gauche), selon le geste. Le coude levé s'écarte du corps : le pli reste entre 60 et 90 degrés, et les deux segments gardent leur longueur."""
    e = (-13.8, -10.8)
    if geste == 'salut': return membre(e, (-30, 1), (-34.6, -17.8), p, h, 'ouverte', l, tour=-6, miroir=True)
    if geste == 'parler': return membre(e, (-18, 8.6), (.6, 3.4), p, h, 'ouverte', l, tour=64)
    if geste == 'montrer': return membre(e, (-29.6, 1.6), (-34, -17.2), p, h, 'index', l, tour=-22, miroir=True)
    return membre(e, (-17.6, 9), (-15.6, 28.6), p, h, 'repos', l, miroir=True)
def touffu(cx, cy, rx, ry, n, c, dedans=None):
    """Une masse de cheveux crépus : un contour de petites touffes, des spires serrées dedans."""
    import random
    r = random.Random(3); pts = [(cx+rx*math.cos(a), cy+ry*math.sin(a)) for a in [i*2*math.pi/n for i in range(n)]]; q = 2*math.pi*(rx+ry)/2/n*.56
    d = f'M{pts[0][0]:.2f} {pts[0][1]:.2f}' + ''.join(f'A{q:.2f} {q:.2f} 0 0 1 {x:.2f} {y:.2f}' for x, y in pts[1:] + pts[:1]) + 'Z'
    o = pose(d, c, .16); cl, cm = eclaircir(c, .3), eclaircir(c, .16)
    for j in range(int(2*ry/1.35)):
        for i in range(int(2*rx/1.3)):
            x, y = cx-rx+.8+i*1.3+(j % 2)*.65, cy-ry+.9+j*1.35
            if ((x-cx)/rx)**2 + ((y-cy)/ry)**2 < .9: t = r.uniform(.5, .72); o += f'<path d="M{t:.2f} 0A{t:.2f} {t:.2f} 0 1 1 {-t*.2:.2f} {-t*.95:.2f}" transform="translate({x:.2f} {y:.2f}) rotate({r.randrange(360)})" fill="none" stroke="{cl if r.random() < .3 else cm}" stroke-width=".27" stroke-linecap="round"/>'
    return o
def madras(k=1.0, base='#F2B21E'):
    """Le tissu madras, en carreaux de papier. Rend (la définition, la couleur à employer)."""
    global _n; _n += 1; i = f'mdr{_n}'
    raies = ''.join(f'<rect x="{x}" width="{w}" height="12" fill="{c}" opacity="{o}"/><rect y="{x}" width="12" height="{w}" fill="{c}" opacity="{o}"/>' for x, w, c, o in ((1, 2.6, '#C41627', .85), (5, 1, '#1F6B3A', .85), (7.4, 2, '#1B4A8A', .7), (10.4, .7, '#FFF3D0', .9)))
    return f'<defs><pattern id="{i}" width="12" height="12" patternUnits="userSpaceOnUse" patternTransform="rotate(18) scale({k*.62})"><rect width="12" height="12" fill="{base}"/>{raies}</pattern></defs>', f'url(#{i})'
def creole(x, y, r=1.7): return f'<circle cx="{x}" cy="{y}" r="{r}" fill="none" stroke="#10202A" stroke-width=".7" opacity=".25" transform="translate(.3 .4)"/><circle cx="{x}" cy="{y}" r="{r}" fill="none" stroke="#E6B53C" stroke-width=".62"/>'

def nina(geste='bas'):
    p, c, h = '#8E5532', '#1E1512', '#F2A81D'; f = eclaircir(h, -.2); ff = eclaircir(h, -.38); pf = eclaircir(p, -.14)
    o = tete(touffu(-.4, -43.4, 15.4, 14.6, 34, c))
    o += membre((11.8, -11), (15.6, 9), (13.4, 27.6), pf, f, l=9)
    o += cou(p, 4) + plat('M-7-20Q0-8 7-20L4-9H-4Z', p) + pose('M-6.6-19.4C-9.6-17.4-14-17-16-12.4C-17-7.6-13.4 0-12.4 6.6C-13 14-17 24-19 36L-21.6 60H20.4L17.6 36C15.6 24 11.8 14 11.4 6.6C12 0 15.4-6 14.6-11.6C13.4-16.6 9.4-17.4 6.6-19.4Q0-8.4-6.6-19.4Z', h)
    o += plat('M11.4 6.6C12 0 15.4-6 14.6-11.6Q12-4 9 4Q9 22 13 60H20.4L17.6 36C15.6 24 11.8 14 11.4 6.6Z', f, .6)
    import random; r = random.Random(5)
    for k in range(46):                                                                                             # de petites fleurs blanches, collées sur la robe
        y = r.uniform(-8, 57); l = 11 + max(0, y-6)*.12; x = r.uniform(-l, l)
        o += ''.join(f'<circle cx="{x+.62*math.cos(a):.2f}" cy="{y+.62*math.sin(a):.2f}" r=".5" fill="#FFF8E6"/>' for a in [i*1.2566 for i in range(5)]) + f'<circle cx="{x:.2f}" cy="{y:.2f}" r=".34" fill="#C41627"/>'
    o += pose('M-12.8 4.6Q-.4 8.4 11.8 4.6L11.6 8.4Q-.4 12.2-12.6 8.4Z', '#C41627') + fil('M-10 12Q-11 24-14 40M-3 13.4Q-3.4 30-5 56M5 13Q6 30 8.4 56M9.6 11.6Q11.4 24 14 40', ff, .4, .55) + fil('M-6.6-19.4Q0-8.4 6.6-19.4', ff, .45)
    v = visage(p, '#2A170E', '#A23B3A', '#17100E', cils=True, forme='fine', nez=1.25, pleines=True, joue='#C2452E')
    v += touffu(.6, -49.6, 9.6, 5.4, 22, c) + pose('M-8.6-46.4Q0-54.4 9.6-47.4L9.4-44.4Q.4-50.6-8.4-43.2Z', '#0E7C86') + creole(-6.6, -33.4)
    o += tete(v) + geste_bras(geste, p, h, 9)
    return o
def ludo(geste='bas'):
    p, c, h = '#A96C43', '#1C1412', '#FFFDF5'; f, ff = '#DCD6C4', '#B9B29C'; pf = eclaircir(p, -.14); b = '#0E7C86'
    o = pose('M-14 24L-15.6 60H15L13.6 24Z', '#C9A66B') + fil('M0 34V60M-10 30Q-9 42-10.4 56', '#A5824B', .5) + membre((13.4, -10.8), (17, 8.8), (14.6, 27.4), pf, '#0B646C')
    o += cou(p, 5) + pose('M-6.8-20.2C-10-17.4-15.6-17-17.8-12.2C-19-7-15.8 0-15.4 8L-15.8 33Q0 36 15.2 33L14.8 8C15.4 0 17.8-7 16.6-11.6C15-16.4 9.6-17 6.8-20.2Q0-13.6-6.8-20.2Z', b)
    o += pose('M-15.5 2Q0 6 15-.6V8.6Q0 14-15.4 10.6Z', h) + fil('M-15.4 6.4Q0 10.2 14.8 4', '#F2A81D', 1.5)
    o += plat('M14.8 8C15.4 0 17.8-7 16.6-11.6Q13 0 11.6 10L12 33.4L15.2 33Z', '#063B40', .3) + pose('M-6.8-20.8L-9.8-16.6L-3-8.8L.4-13.6Z M6.8-20.8L9.4-16.4L3.4-8.8L.4-13.6Z', '#0B646C') + fil('M.4-13.4L.6-3', '#063B40', .5) + '<circle cx="1.7" cy="-9.6" r=".55" fill="#FFF3D0"/><circle cx="1.8" cy="-5.4" r=".55" fill="#FFF3D0"/>'
    v = visage(p, '#2A170E', '#97433C', '#17100E', barbe='#4A2C1B', forme='forte', nez=1.35, pleines=True, joue='#C2452E')
    v += plat('M-6.6-45Q-7.6-41-6.4-37.6L-5.2-38.8Q-5.6-42-4.2-45Z', c, .85) + boucles(COUPE, c)
    o += tete(v, 1) + geste_bras(geste, p, b)
    return o
def titin(geste='bas'):
    p, h = '#754123', '#FFFDF5'; f = '#E3DCC9'; pf = eclaircir(p, -.14); d1, m = madras(); d2, t = madras(1.15)
    o = d1 + d2 + pose('M-15 18C-17 30-18.4 44-19.4 60H18.6C18 44 16.6 30 14.6 18Z', '#C41627', .18)
    o += membre((13, -10.8), (17.4, 8.8), (14.8, 27.6), pf, f)
    o += cou(p, 5) + pose('M-7-18.8C-10.4-17-16-16.8-18.2-12C-19.8-6.6-16 0-15.4 8L-15.8 24H15.4L15 8C15.6 0 18.6-6.6 17.4-11.4C15.6-16.2 10-16.8 7-18.8Q0-10-7-18.8Z', h, 0)
    o += plat('M15 8C15.6 0 18.6-6.6 17.4-11.4Q13.8 0 12 9L12.4 24H15.4Z', '#B9AE92', .6) + fil('M-12.6 0Q-10.6 3-12 8M12.4 0Q10.8 3 11.6 8', '#B9AE92', .4)
    o += ''.join(f'<path d="M{x:.1f} {y:.1f}q1.1 1.9 2.4 .2" fill="none" stroke="#B9AE92" stroke-width=".45"/>' for x, y in ((-7.6, -16.6), (-5.8, -13.8), (-3.6, -11.6), (-1.2, -10.6), (1.4, -11), (3.8, -12.6), (5.6, -15.2)))
    o += ombre('M-17.6-12.6Q-13-17-8.4-18.2Q-2 0 10 12.4L-3 14.6Q-12 2-17.6-12.6Z') + f'<path d="M-17.6-12.6Q-13-17-8.4-18.2Q-2 0 10 12.4L-3 14.6Q-12 2-17.6-12.6Z" fill="{m}" stroke="#FFE28A" stroke-width=".3"/>'            # le foulard, sur une épaule
    o += pose('M-13.4 13Q0 17.4 13.4 13L16 56Q0 60-16.4 56Z', '#FFF8E6', 0) + fil('M-15.4 13.4Q0 18 15 13.4', '#D9CFB4', 1.5) + pose('M-7 26H8V36.6Q.6 39.4-7 36.6Z', '#FFFDF5', 0) + fil('M-7 28.6H8', '#D9CFB4', .5) + ''.join(f'<path d="M{x:.1f} {54.6+.1*abs(x):.1f}q1.3 2.4 2.7 0" fill="none" stroke="#C41627" stroke-width=".5"/>' for x in [-14+k*2.7 for k in range(10)])
    o += ''.join(f'<circle cx="{a}" cy="{b}" r="1.05" fill="#10202A" opacity=".25" transform="translate(.25 .4)"/><circle cx="{a}" cy="{b}" r="1" fill="#E6B53C" stroke="#A87A1B" stroke-width=".18"/>' for a, b in ((-5.8, -18.4), (-4.4, -16.4), (-2.6, -15), (-.4, -14.4), (1.8, -14.6), (3.7, -15.6), (5.3, -17.2)))
    v = visage(p, '#2A170E', '#8E2F33', '#4A3A34', age=True, forme='ronde', nez=1.4, pleines=True, joue='#C2452E')
    coiffe = 'M-8.4-40.6C-11.4-46-9.6-53.6-3.6-56C2.4-58.4 9.6-55.4 10.4-49C10.7-46.4 9.8-44.4 8.7-43.2Q.6-48.4-8.4-40.6Z'
    v += ombre('M-4-55L-13.4-63.6L-1.6-59.6L2.4-67L5-58.4L13-61L7-54Z') + f'<path d="M-4-55L-13.4-63.6L-1.6-59.6L2.4-67L5-58.4L13-61L7-54Z" fill="{t}" stroke="#FFE28A" stroke-width=".3" stroke-linejoin="round"/>'
    v += ombre(coiffe) + f'<path d="{coiffe}" fill="{t}" stroke="#FFE28A" stroke-width=".3"/>' + fil('M-8-42Q-2-51 9.4-46.4M-5-53Q1-52 7-55', '#7A3A10', .45, .6) + creole(-6.7, -33.2, 1.9)
    o += tete(v) + geste_bras(geste, p, h)
    return o
def albe(geste='bas'):
    p, h = '#6B3D22', '#8FC3D6'; f = eclaircir(h, -.2); ff = eclaircir(h, -.4); pf = eclaircir(p, -.14); g = '#D8D5CE'; pai = '#E9C878'
    o = pose('M-14 24L-15.8 60H15L13.8 24Z', '#4B5563') + fil('M0 34V60', '#363F4B', .5) + membre((13.4, -10.8), (17, 8.8), (14.6, 27.4), pf, f)
    o += cou(p, 4.8) + plat('M-7-19Q0-14 7-19L5-6H-5Z', '#FFFDF5') + pose('M-7-19.8C-10.4-17.4-15.6-17-17.6-12.2C-18.8-7-15.6 0-15.4 8L-16.2 34Q0 37 15.8 34L15 8C15.4 0 17.6-7 16.4-11.6C14.8-16.4 9.6-17.2 7-19.8L.6-9.6Z', h)
    o += plat('M15 8C15.4 0 17.6-7 16.4-11.6Q13 0 11.8 10L12.4 34.6L15.8 34Z', f, .6) + pose('M-7-21L-10.8-16.6L-4.2-8.2L.6-10Z M7-21L10.4-16.4L5.2-8.2L.6-10Z', eclaircir(h, .2)) + fil('M.6-9.6Q1.6 14 .8 35.6', ff, .5) + ''.join(f'<circle cx="2.4" cy="{y}" r=".7" fill="#FFFDF5" stroke="{ff}" stroke-width=".15"/>' for y in (-4, 5, 14, 23)) + pose('M6.4 0H13V7.4Q9.6 9.6 6.4 7.4Z', eclaircir(h, .08)) + fil('M6.4 2H13', ff, .35)
    o += ''.join(fil(f'M{x} {-11+abs(x)*.1:.1f}V33', eclaircir(h, .45), .4, .75) for x in (-13, -10, -7, -4))
    v = visage(p, '#2A170E', '#8E3F3A', '#C9C5BC', age=True, barbe=g, forme='forte', nez=1.45, pleines=True, joue='#C2452E')
    v += plat('M.4-34.9Q2.4-36.2 4-35Q5.6-36 7.2-34.6Q5.6-33.9 4-34.3Q2.2-33.9.4-34.9Z', g) + plat('M-6.6-45Q-8-41-6.8-36.6L-5.2-38.4Q-5.6-42-4.2-45Z', g)
    v += pose('M-17-45.6C-12-41.6-6-42.6 .6-44.6C7-46.2 12.6-47 17-50.6C13-51.6 9-51.4 5-50.8L-6-48.4C-10-47.4-14-46.6-17-45.6Z', eclaircir(pai, -.12)) + pose('M-8.6-47.4C-9.4-53-7.6-58.6-3-60Q1-58.4 4.6-61.4C8.4-61 10-55.4 9.4-50.8Q.6-50.4-8.6-47.4Z', pai) + pose('M-8.7-48.6Q.4-52.4 9.5-52.2L9.4-49.8Q.6-49.6-8.5-46.4Z', '#C41627')
    v += fil('M-7.4-52Q0-55.6 9-55M-6.6-56Q0-58.6 8-57.8M-13-45.4Q-4-44.4 4-47.4M8-48.6L14-50.2', '#B8903F', .3, .8)
    o += tete(v) + geste_bras(geste, p, h)
    return o
def dokte(geste='bas'):
    """La personne qui soigne : blouse blanche, stéthoscope, un chignon."""
    p, c, h, b = '#7C4A2C', '#1A1311', '#FFFDF5', '#2F8F83'; f, ff = '#E4E6E2', '#A9B1AE'; pf = eclaircir(p, -.14)
    o = tete(touffu(.4, -58.2, 6.6, 5.6, 22, c) + touffu(-.2, -44.6, 10.6, 11, 28, c))
    o += pose('M-14 24L-15.6 60H15L13.6 24Z', '#33475C') + membre((13, -10.8), (17, 8.8), (14.6, 27.4), pf, f, l=15)
    o += cou(p, 4.4) + plat('M-8-20L-10 40H10L8-20Q0-10-8-20Z', b) + plat('M-7-20Q0-9 7-20L4-9H-4Z', p)
    o += pose('M-7-19.8C-10.4-17.4-15-17-17-12.2C-18-7-15-1-14.4 7L-17.4 46Q-9 48.6-2.4 47.6L-2.2 4Z M7-19.8C10-17.4 14.6-16.8 16-11.6C17-7 14.8-1 14.4 7L17.4 45Q9 48.6 2.6 47.6L2.2 4Z', h, .18)
    o += pose('M-7-20.6L-11-13L-7.4-9.6L-9-7L-2.2 6L-3-4Z M7-20.6L11-13L7.6-9.6L9-7L2.2 6L3-4Z', f, .2) + fil('M5.4 20H12.6V28H5.8Z', ff, .5) + fil('M-12.4 20H-5.6V28H-12Z', ff, .5) + fil('M7.4 21V16.6', '#C41627', .9) + fil('M9.6 21V17.4', '#1B4A8A', .9)
    o += fil('M-6.4-19.4C-8-6-5 3 0 4C5 3 8-6 6.4-19.4M0 4C0 12 6 13 6.4 8', '#2B3440', 1.1) + '<circle cx="6.4" cy="7.4" r="2.2" fill="#C9D1D6" stroke="#2B3440" stroke-width=".6"/>'
    v = visage(p, '#2A170E', '#9A353A', '#17100E', cils=True, forme='fine', nez=1.3, pleines=True, joue='#C2452E')
    v += plat('M-8.6-41.6C-10-49-6.4-55 .8-55.2C7.4-55 10.4-49.4 9.2-43.4Q6.6-49 .6-49.2Q-5.6-48.6-8.6-41.6Z', c) + creole(-6.6, -33.4, 1.2)
    return o + tete(v) + geste_bras(geste, p, h, 15)
def boucles(contour, c):
    """Des cheveux crépus : un contour de petites touffes, et des spires serrées dedans."""
    o = pose(contour, c, .16); cl, cm = eclaircir(c, .34), eclaircir(c, .17); n = 0
    for j in range(9):
        for i in range(17):
            x = -10.4 + i*1.3 + (j % 2)*.65; y = -56.6 + j*1.35; n += 1
            dans = ((x+.3)/9.7)**2 + ((y+47)/9.6)**2 < .86 and ((x-1)/7.3)**2 + ((y+38.6)/8.1)**2 > 1.06 and (y < -46 or x < -5)
            if dans:
                t = .52 + .1*((n*7) % 3); r = (n*47) % 360; o += f'<path d="M{t} 0A{t} {t} 0 1 1 {-t*.2:.2f} {-t*.95:.2f}" transform="translate({x:.2f} {y:.2f}) rotate({r})" fill="none" stroke="{cl if (n*5) % 3 == 0 and x < 3 else cm}" stroke-width=".27" stroke-linecap="round"/>'
    return o
COUPE = (lambda t, d: f'M{t[0][0]} {t[0][1]}' + ''.join(f'A1.35 1.35 0 0 1 {x} {y}' for x, y in t[1:]) + ''.join(f'A1.5 1.5 0 0 1 {x} {y}' for x, y in d) + 'Z')(
    [(-7.6, -40.2), (-9, -42.2), (-9.4, -44.6), (-9.7, -47), (-9.2, -49.4), (-8.1, -51.6), (-6.4, -53.5), (-4.3, -54.9), (-1.9, -55.7), (.6, -55.9), (3.1, -55.4), (5.3, -54.2), (7.1, -52.5), (8.4, -50.4), (9, -48), (8.8, -45.7), (8, -44)],
    [(6.9, -45), (5, -46.2), (2.8, -46.6), (.6, -46.7), (-1.6, -46.4), (-3.4, -45.4), (-4.6, -43.6), (-5.2, -41.6), (-7.6, -40.2)])
QUI = dict(nina=nina, ludo=ludo, titin=titin, albe=albe, dokte=dokte)
def perso(qui, x, y, k=1, inv=False, geste='bas'):
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{QUI[qui](geste)}</g>'
