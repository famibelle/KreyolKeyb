"""Les dessins du carnaval, en papier découpé : le grand masque, le loup, le chapeau, le pantin articulé, le roucou, le cabri.

Les masques et le pantin ont des trous à la place des yeux ; le cabri n'a pas d'œil du tout (règle du propriétaire)."""
import math
from personnages import pose, plat, fil, ombre, madras, creole
from une import eclaircir

ROUGE, JAUNE, BLEU, VERT, VIOLET, BLANC, ORANGE, NOIR = '#C41627', '#F2B21E', '#1F6FA8', '#2F8B4B', '#6A4C8C', '#FFFDF5', '#E8792B', '#2A2320'
BOIS = '#B07A45'


def _rayon(a, l, w):
    """Une languette de papier partie du centre : angle depuis la verticale, longueur, largeur."""
    r = math.radians(a); d, n = (math.sin(r), -math.cos(r)), (math.cos(r), math.sin(r))
    p = lambda t, s: f'{d[0]*l*t+n[0]*w*s:.1f} {d[1]*l*t+n[1]*w*s:.1f}'
    return f'M{p(.4,-.6)}C{p(.62,-1)} {p(.86,-1)} {p(1,0)}C{p(.86,1)} {p(.62,1)} {p(.4,.6)}Z'


def masque(x, y, k=1.0, manche=80):
    """Le grand masque : une couronne de papier, une coiffe de madras, un visage à deux couleurs, un manche de bois."""
    d, t = madras(2.0)
    o = pose(f'M-3 40H3L3.4 {manche}H-3.4Z', BOIS)
    for i, a in enumerate(range(-105, 106, 14)): o += pose(_rayon(a, 62 if i % 2 else 55, 6.6), (JAUNE, VERT, BLANC, BLEU, ORANGE)[i % 5])
    for s in (-1, 1):                                                                 # les rubans, de chaque côté
        for j, c in enumerate((ROUGE, JAUNE, VERT)):
            a = s * (31 - j * 3.4)
            o += pose(f'M{a} {14+j*5}q{s*9} 12 {s*3} 24t{s*3} 22l{-s*5.6} 1.6q{s*2}-12 {-s*3}-22t{-s*3}-25Z', c)
    face = 'M-34-14C-36 14-24 44 0 50C24 44 36 14 34-14C30-34-30-34-34-14Z'
    o += pose(face, ROUGE) + plat('M0-29C17-29 32-26 34-14C36 14 24 44 0 50Z', BLEU)
    o += pose('M-28-6Q-14-18-3-5Q-13 9-27 3Z M28-6Q14-18 3-5Q13 9 27 3Z', JAUNE)
    o += plat('M-22.6-2.6Q-14-10-7.4-2.6Q-14 3.4-22.6-2.6Z M22.6-2.6Q14-10 7.4-2.6Q14 3.4 22.6-2.6Z', '#17110E')
    o += pose('M0-8L6.4 15Q0 20-6.4 15Z', ORANGE) + plat('M0-8L6.4 15Q3.2 17.6 0 17.6Z', eclaircir(ORANGE, -.22), .8)
    o += pose('M-14 25.4Q0 31.4 14 25.4Q10 37.6 0 37.6T-14 25.4Z', JAUNE) + plat('M-9.6 28.4Q0 32 9.6 28.4Q7 34.4 0 34.4T-9.6 28.4Z', '#17110E')
    for s in (-1, 1): o += ''.join(f'<circle cx="{s*a}" cy="{b}" r="{r}" fill="{BLANC}"/>' for a, b, r in ((24, 14, 1.9), (20.6, 20, 1.6), (26, 20.4, 1.3)))
    c = 'M-36-12C-40-38-20-46 0-46S40-38 36-12Q0-32-36-12Z'
    o += d + ombre(c) + f'<path d="{c}" fill="{t}" stroke="#FFE28A" stroke-width=".5"/>' + fil('M-34.6-14Q0-33.6 34.6-14', JAUNE, 2) + ''.join(f'<circle cx="{a}" cy="{-24.6+abs(a)**1.9/86:.1f}" r="1.5" fill="{BLANC}"/>' for a in range(-30, 31, 6))
    for s in (-1, 1): o += creole(s * 35.4, 10, 5)
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'


LOUP = 'M-30-9C-16-15-6-10 0-6C6-10 16-15 30-9C32 6 20 15 9 11C4 9 3 5 0 5S-4 9-9 11C-20 15-32 6-30-9Z M-21-2.4Q-13.6-8.6-6.6-1.4Q-14 5.4-21-2.4Z M21-2.4Q13.6-8.6 6.6-1.4Q14 5.4 21-2.4Z'


def loup(x, y, k, c, bord='#10202A', w=0.0):
    """Un petit masque qui cache le haut du visage. [w] : un trait autour, pour les couleurs claires."""
    f = lambda t, a: f'<path d="{LOUP}" fill-rule="evenodd" {t} {a}/>'
    t = f(f'fill="{c}"', f'stroke="{bord}" stroke-width="{w}"' if w else f'stroke="{eclaircir(c, .3)}" stroke-width=".7"')
    return f'<g transform="translate({x} {y}) scale({k})">{f("fill=#10202A".replace("=", "=" + chr(34)) + chr(34), "opacity=" + chr(34) + ".22" + chr(34) + " transform=" + chr(34) + "translate(1 1.4)" + chr(34))}{t}</g>'


def chapeau(c, ruban=JAUNE):
    """Un chapeau posé sur la tête d'un personnage, dans son repère à lui (voir personnages.py)."""
    b = eclaircir(c, -.16)
    return (pose('M-18.4-47C-12-42.6-5-43.6 1-45.4C7-47 13-47.6 18.4-51C14-52.4 9-52 5-51.4L-6-49.4C-11-48.6-15-48.2-18.4-47Z', b) + pose('M-9.6-48.4C-10.6-56-9.4-64-8-66Q0-70 9-68.4C10.4-62 11-57 10.4-51.8Q.6-51.4-9.6-48.4Z', c)
            + pose('M-9.8-50.2Q.4-54.2 10.4-53.8L10.3-50.2Q.6-50-9.6-47.2Z', ruban))


def pantin(x, y, k=1.0, c=None, baton=False):
    """Le pantin articulé, de face : chapeau, visage, chemise, pantalon, chaussures. Sans couleurs ([c] vide), c'est un dessin à colorier.

    Repère : le haut du chapeau à -78, les semelles à 80. Un pantin a des charnières : bras et jambes sont des bandes droites, tenues par des attaches."""
    C = dict(chapeau=ROUGE, ruban=JAUNE, peau='#F0DDB4', chemise=JAUNE, pantalon=BLEU, chaussure=NOIR, main='#F0DDB4', bouton=ROUGE)
    C.update(c or {}); vide = c is None
    P = (lambda d, n: f'<path d="{d}" fill="#FFFFFF" stroke="#2A2320" stroke-width=".9" stroke-linejoin="round"/>') if vide else (lambda d, n: pose(d, C[n]))
    A = lambda a, b: f'<circle cx="{a}" cy="{b}" r="1.5" fill="{"#FFFFFF" if vide else "#E6B53C"}" stroke="#2A2320" stroke-width="{.7 if vide else .3}"/>'
    def bande(a, b, w1, w2, n):
        l = math.hypot(b[0]-a[0], b[1]-a[1]); u = ((b[0]-a[0])/l, (b[1]-a[1])/l); q = lambda t, s: f'{a[0]+u[0]*t-u[1]*s:.1f} {a[1]+u[1]*t+u[0]*s:.1f}'
        return P(f'M{q(-3,-w1)}L{q(l+2,-w2)}A{w2} {w2} 0 0 1 {q(l+2,w2)}L{q(-3,w1)}A{w1} {w1} 0 0 1 {q(-3,-w1)}Z', n)
    o = '' if not baton else pose('M-2-80H2V120H-2Z', BOIS)
    for s in (-1, 1):
        ep, co, po = (s*17, -20), (s*33, -4), (s*41, -25) if s > 0 else (s*44, 13)
        u = (po[0]-co[0], po[1]-co[1]); l = math.hypot(*u); u = (u[0]/l, u[1]/l); q = lambda t, w: f'{po[0]+u[0]*t-u[1]*w:.1f} {po[1]+u[1]*t+u[0]*w:.1f}'
        o += P(f'M{q(-4,-3.6)}C{q(1,-7)} {q(9,-7)} {q(11,-2)}C{q(12,2)} {q(9,5.6)} {q(5,5.4)}L{q(-4,3.6)}Z', 'main')
        o += bande(co, (po[0]-(po[0]-co[0])*.14, po[1]-(po[1]-co[1])*.14), 5, 4.4, 'chemise') + bande(ep, co, 6, 5.2, 'chemise') + A(*co)
        ha, ge, pi = (s*8.4, 20), (s*13, 44), (s*(15 if s < 0 else 17), 68)
        o += P(f'M{pi[0]-s*5} {pi[1]+2}V{pi[1]+11}H{pi[0]+s*13}Q{pi[0]+s*13} {pi[1]+4} {pi[0]+s*5} {pi[1]+2}Z', 'chaussure') + bande(ge, pi, 6.6, 6, 'pantalon') + bande(ha, ge, 8, 7, 'pantalon') + A(*ge)
    o += P('M-15.6 14H15.6L16.6 27H-16.6Z', 'pantalon') + P('M-19-26Q0-32 19-26L16.4 18Q0 22-16.4 18Z', 'chemise') + ''.join(A(s*17, -21) for s in (-1, 1))
    o += ''.join(f'<circle cx="0" cy="{b}" r="1.8" fill="{"#FFFFFF" if vide else C["bouton"]}" stroke="#2A2320" stroke-width="{.7 if vide else .2}"/>' for b in (-16, -5, 6))
    o += P('M-5-34H5V-25Q0-22-5-25Z', 'peau') + P('M-14.5-52C-15-38-9-30 0-30S15-38 14.5-52Z', 'peau')
    if c == {}: o += plat('M0-52H14.5C15-38 9-30 0-30Z', VERT, .9)
    trou = '#17110E' if not vide else '#FFFFFF'; bt = '' if not vide else ' stroke="#2A2320" stroke-width=".8"'
    o += ''.join(f'<path d="{d}" fill="{trou if d[0] == "M" else ""}"{bt}/>' for d in ('M-9.4-46.4Q-6-50-2.4-46.4Q-6-43.4-9.4-46.4Z', 'M9.4-46.4Q6-50 2.4-46.4Q6-43.4 9.4-46.4Z', 'M-4.4-37.4Q0-35.8 4.4-37.4Q3-34 0-34T-4.4-37.4Z')) + f'<path d="M0-45.4L2.2-40.4H-2.2Z" fill="{"#FFFFFF" if vide else ROUGE}"{bt}/>'
    o += P('M-25-53Q0-62 25-53Q24-49.6 20-49.6Q0-56-20-49.6Q-24-49.6-25-53Z', 'chapeau') + P('M-14-56.4L-11.4-76Q0-80 11.4-76L14-56.4Q0-60.6-14-56.4Z', 'chapeau') + P('M-14-56.4L-13.2-62Q0-66 13.2-62L14-56.4Q0-60.6-14-56.4Z', 'ruban')
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'


# ---------- la plante : le roucou ----------
def feuille_coeur(l): return f'M0 0C{-l*.1} {-l*.06} {-l*.5} {-l*.02} {-l*.46} {-l*.42}C{-l*.4} {-l*.74} {-l*.1} {-l*.86} 0 {-l}C{l*.1} {-l*.86} {l*.4} {-l*.74} {l*.46} {-l*.42}C{l*.5} {-l*.02} {l*.1} {-l*.06} 0 0Z'
def cosse(l, c='#B5352A', ouverte=False):
    """La cosse en cœur, couverte de poils souples ; ouverte, elle montre ses graines rouges."""
    f = f'M0 0C{-l*.34} {-l*.04} {-l*.5} {-l*.3} {-l*.42} {-l*.56}C{-l*.34} {-l*.8} {-l*.1} {-l*.94} 0 {-l*1.06}C{l*.1} {-l*.94} {l*.34} {-l*.8} {l*.42} {-l*.56}C{l*.5} {-l*.3} {l*.34} {-l*.04} 0 0Z'
    poils = ''
    for i in range(34):
        a = i * 2 * math.pi / 34; x, y = math.sin(a) * l * .42, -l * .5 - math.cos(a) * l * .5
        poils += f'M{x:.2f} {y:.2f}l{math.sin(a)*l*.17:.2f} {-math.cos(a)*l*.17:.2f}'
    o = fil(poils, eclaircir(c, -.14), l * .035) + pose(f, c)
    if not ouverte: return o + fil(f'M0 {-l*.06}V{-l*.98}', eclaircir(c, -.35), l * .03) + ''.join(fil(f'M{a*l:.2f} {b*l:.2f}l{.05*l:.2f} {-.06*l:.2f}', eclaircir(c, .35), l * .025) for a, b in ((-.26, -.3), (-.2, -.55), (.14, -.32), (.2, -.62), (-.3, -.5), (.08, -.75), (.26, -.42), (-.12, -.2)))
    o += pose(f'M0 {-l*.1}C{-l*.28} {-l*.14} {-l*.36} {-l*.34} {-l*.31} {-l*.55}C{-l*.25} {-l*.74} {-l*.08} {-l*.84} 0 {-l*.92}C{l*.08} {-l*.84} {l*.25} {-l*.74} {l*.31} {-l*.55}C{l*.36} {-l*.34} {l*.28} {-l*.14} 0 {-l*.1}Z', '#F0D9B0', 0)
    for i, (a, b) in enumerate([(-.17, -.3), (-.06, -.24), (.09, -.25), (.19, -.34), (-.21, -.43), (-.09, -.38), (.05, -.39), (.17, -.48), (-.19, -.56), (-.06, -.52), (.08, -.54), (-.12, -.67), (.02, -.66), (.14, -.63), (0, -.78)]):
        o += f'<ellipse cx="{a*l:.2f}" cy="{b*l:.2f}" rx="{l*.062:.2f}" ry="{l*.052:.2f}" fill="{"#D3261C" if i % 2 else "#A81510"}" stroke="#7A0E0A" stroke-width="{l*.01:.2f}"/>'
    return o
def branche_roucou(x, y, k=1.0):
    """Une branche de roucouyer : grandes feuilles en cœur, un bouquet de cosses, dont une ouverte."""
    g = lambda a, b, r, d: f'<g transform="translate({a} {b}) rotate({r})">{d}</g>'
    o = fil('M-40 22C-22 16-10 6 4-8M-14 9Q-10-4-14-16M-4 1Q8 6 22 4', '#7A5230', 1.7)
    for a, b, r, l, c in ((-34, 19, -52, 20, '#2F7D3B'), (-24, 14, 150, 19, '#3E8F47'), (-14, -14, -28, 22, '#2F7D3B'), (20, 4, 108, 22, '#3E8F47'), (-2, 2, 158, 20, '#5BA349')): o += g(a, b, r, pose(feuille_coeur(l), c) + fil(f'M0-1V{-l*.86}M0{-l*.3}L{-l*.26} {-l*.5}M0{-l*.3}L{l*.26} {-l*.5}M0{-l*.52}L{-l*.2} {-l*.68}M0{-l*.52}L{l*.2} {-l*.68}', eclaircir(c, .3), .35))
    o += fil('M4-8L-2-16M4-8L12-15M4-8L18-6', '#7A5230', 1.1) + g(-2, -15, -14, cosse(15)) + g(12, -14, 24, cosse(14, '#C2452E')) + g(17, -6, 74, cosse(13))
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'


# ---------- la bête : le cabri ----------
def cabri(x, y, k=1.0, c='#8A5A34', inv=False):
    """Un cabri créole de profil, tourné vers la droite, les quatre sabots au sol (y = 0). Pas d'œil."""
    f = eclaircir(c, -.28); s = '#2A2320'; o = ''
    def patte(x0, y0, x1, x2, col): return pose(f'M{x0-3.4} {y0}C{x0-4.4} {y0-7} {x0+4.6} {y0-8} {x0+3.8} {y0}C{x0+4} {y0+7} {x1+2.2} {y0+10} {x1+1.7} {y0+15}L{x2+1.6}-2.6H{x2-1.4}L{x1-1.5} {y0+15}C{x1-1.6} {y0+11} {x0-3} {y0+8} {x0-3.4} {y0}Z', col, 0) + plat(f'M{x2-1.6}-3H{x2+1.8}L{x2+2.4} 0H{x2-1.9}Z', s)
    o += patte(-14, -27, -17, -15, f) + patte(14, -25, 15, 16.5, f)
    o += pose('M-23-38Q-29-43-27.6-47Q-23-46-19.6-40Z', f)                                                     # la queue, dressée
    corps = 'M-22-38C-24-30-21-22-14-20.6C-4-17 8-17.6 15-21C20-24 22-31 24-37L31-47C29-53 23-52 20-46C16-41 8-40.6-4-40.8C-12-42.6-19-42-22-38Z'
    o += pose(corps, c) + plat('M-20.6-27C-18-22-16-21-14-20.6C-4-17 8-17.6 15-21C18-22.8 19.6-26 21-29.6Q6-20-20.6-27Z', f, .5) + plat('M-19-39.6Q-4-42.4 10-39.6Q18-40.6 21-45L19-41Q14-36.6-4-37.6Q-14-39.4-20-36Z', f, .75)
    o += patte(-18.5, -29, -21.5, -19.5, c) + patte(18, -27, 19, 20.5, c)
    o += pose('M22.6-54C18-60 12.6-60.6 9.6-57.6C13-57.4 17-54.6 20.6-50.6Z', '#5B4A3C') + pose('M26-55C23.6-63 18-66 14-64.4C17.6-62.4 20.6-57 22.6-51.6Z', '#6F5C4B')       # les cornes, courbées vers l'arrière
    o += pose('M21-51C23-56 28-56.4 31-53.4L40-45.6C41.6-43.8 40.6-41 38-41C33.6-41 29-42 25.6-44.6C22-46 20-48.4 21-51Z', c) + plat('M40-45.6C41.6-43.8 40.6-41 38-41L35.4-41.2Q37-43.6 37.4-47.8Z', f)
    o += pose('M23.6-50.6C18.4-50.6 14.6-47.6 14-44.4C18-43.6 22.6-45.4 25.6-48.4Z', f) + pose('M33.6-41.6Q33-36 30.4-33.6Q29.6-38 30-42.4Z', f, .1) + fil('M38.4-43.4Q36.4-42.6 35-43.4', s, .4)
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'


def ka(x, y, k=1.0, c=ROUGE):
    """Un ka, le tambour guadeloupéen, vu de trois quarts, posé debout : la peau est claire, tendue par des cordes. La base est à y = 0."""
    o = pose('M-15-30L-11 0Q0 4 11 0L15-30Q0-25-15-30Z', c) + ''.join(f'<path d="M{a} {b}L{a*.86+2} -14L{a*.72} {1.6-abs(a)*.12}M{a} {b}L{a*.86-2} -14" fill="none" stroke="#F2E3BE" stroke-width=".7"/>' for a, b in ((-11, -27.6), (-4, -26.4), (4, -26.4), (11, -27.6)))
    o += fil('M-12.9-14Q0-9.6 12.9-14', '#F2B21E', 1.3) + pose('M-15.6-30.6A15.6 4.4 0 0 1 15.6-30.6A15.6 4.4 0 0 1-15.6-30.6Z', '#F4E3C1') + fil('M-15.4-30A15.6 4.4 0 0 0 15.4-30', '#8A5A34', 1.1)
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'


if __name__ == '__main__':
    import sys
    svg = lambda vb, d, w: f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}" width="{w}">{d}</svg>'
    from personnages import perso
    loups = ''.join(loup(20 + i * 24, 12, .34, c, w=.8) for i, c in enumerate((ROUGE, BLANC, NOIR, VERT, JAUNE, BLEU)))
    corps = masque(75, 75, 1) + pantin(190, 85, .95, {}) + pantin(290, 85, .95) + branche_roucou(60, 205, 1.3) + f'<g transform="translate(130 225)">{cosse(34, ouverte=True)}</g>' + cabri(200, 230, 1.1) + tambour(255, 230, 1.1)
    corps += f'<g transform="translate(300 175)">{loups}</g>' + f'<g transform="translate(330 260) scale(1.1)">{perso("nina", 0, 0)}{chapeau(ROUGE)}</g><g transform="translate(400 260) scale(1.1)">{perso("ludo", 0, 0)}{loup(3, -39.4, .3, JAUNE)}</g>'
    open(sys.argv[1], 'w').write(f'<body style="margin:0;background:#CFE3E0">{svg("0 0 450 330", corps, 1800)}</body>')


# ---------- A2 n° 3 : ce qu'on voit et ce qu'on entend dans le défilé ----------
def calebasse(x, y, r, c='#6E9A3A'):
    """Le fruit entier : une boule verte et lisse, et son reflet."""
    return (pose(f'M{x-r} {y}A{r} {r*.96} 0 1 1 {x+r} {y}A{r} {r*.96} 0 1 1 {x-r} {y}Z', c) + plat(f'M{x-r*.66} {y-r*.1}Q{x-r*.6} {y-r*.68} {x-r*.02} {y-r*.74}Q{x-r*.42} {y-r*.42} {x-r*.66} {y-r*.1}Z', '#A9C466')
            + plat(f'M{x-1.2} {y-r-.4}h2.4l.5 2.2h-3.4Z', '#5B4020'))
def calebassier(x, y, k=1.0):
    """Une branche de calebassier : les feuilles en touffes serrées, les fruits pendus au bois."""
    f = lambda a, b, r, l, c: f'<g transform="translate({a} {b}) rotate({r})">' + pose(f'M0 0C{l*.2} {-l*.1} {l*.34} {-l*.6} {l*.1} {-l}Q0 {-l*1.06} {-l*.1} {-l}C{-l*.34} {-l*.6} {-l*.2} {-l*.1} 0 0Z', c) + fil(f'M0 -1V{-l*.86}', '#DCE7A8', .35, .7) + '</g>'
    touffe = lambda a, b, l: ''.join(f(a, b, r, l * (1 - abs(r) / 260), c) for r, c in ((-78, '#2F6B34'), (72, '#2F6B34'), (-46, '#3E8442'), (42, '#3E8442'), (-14, '#59A04A'), (14, '#4B9345')))
    bois_ = pose('M-46 -9C-26-15-6-13 12-9C24-6 34-8 46-14L47-11C35-4 25-2 12-4.6C-6-8-24-9-46-3Z', '#7A5A36')
    return f'<g transform="translate({x} {y}) scale({k})">' + touffe(-30, -11, 15) + touffe(2, -11, 17) + touffe(32, -8, 15) + bois_ + fil('M-16-9V1M20-4V6', '#7A5A36', 1.1) + calebasse(-16, 11, 11) + calebasse(20, 13.4, 8.6, '#7FA746') + '</g>'
def kwi(x, y, r):
    """Le coui : la calebasse coupée en deux et vidée."""
    return pose(f'M{x-r} {y}Q{x-r} {y+r*.94} {x} {y+r*.94}Q{x+r} {y+r*.94} {x+r} {y}Z', '#A8733A') + pose(f'M{x-r} {y}A{r} {r*.27} 0 1 1 {x+r} {y}A{r} {r*.27} 0 1 1 {x-r} {y}Z', '#E2B878') + plat(f'M{x-r*.8} {y+r*.05}A{r*.8} {r*.17} 0 1 1 {x+r*.8} {y+r*.05}A{r*.8} {r*.17} 0 1 1 {x-r*.8} {y+r*.05}Z', '#B98A4C')
def chacha(x, y, k=1.0, r=0):
    """Le chacha : une petite calebasse sèche sur son manche."""
    return f'<g transform="translate({x} {y}) rotate({r}) scale({k})">' + pose('M-1.5 6H1.5L2 24H-2Z', '#7A4A24') + pose('M-9.4-2C-9.4-12 9.4-12 9.4-2C9.4 5 4 7 1.8 9H-1.8C-4 7-9.4 5-9.4-2Z', '#C98A3E') + fil('M-9-1Q0 3.4 9-1', ROUGE, 1.3) + fil('M-8.4 1.6Q0 6 8.4 1.6', JAUNE, 1) + plat('M-6-4Q-5-8.4-.8-8.8Q-4-6.6-6-4Z', '#F0C98A') + '</g>'
def coquille(x, y, k=1.0, r=0, inv=False):
    """Kal a lanbi : la coquille du lambi vue du côté de l'ouverture, une fente étroite et la grande aile rose. La bête n'est pas montrée."""
    corps = 'M0-52L5-42L13-41L10-34L22-31L14-23C10-6 8 22 3 50Q-1 54-4 49C-16 32-24 12-25-5L-35-13L-23-17L-26-28L-14-28L-14-38L-5-40Z'
    aile = 'M6-25C14-37 34-39 43-27C51-12 47 14 35 29C25 41 13 48 2 50C7 26 0 4 6-25Z'
    return (f'<g transform="translate({x} {y}) rotate({r}) scale({-k if inv else k} {k})">' + pose(aile, '#F4B3A2') + plat('M9-22C17-31 31-32 37-23C44-9 40 12 30 24C22 34 13 41 5 44C10 22 4 2 9-22Z', '#EA8C84')
            + pose(corps, '#E6C48E') + plat('M-35-13L-23-17L-20-8Z M-26-28L-14-28L-14-19Z M-14-38L-5-40L-5-31Z M22-31L10-34L8-25Z M13-41L5-42L4-35Z', '#F7E3BC')
            + fil('M-14-38Q-2-32 10-34M-24-26Q-6-18 16-24M-24-6Q-10 0 4-4M-19 14Q-8 20 2 17M-12 31Q-5 36 2 33', '#BD9358', 1, .75)
            + plat('M9-20C5 0 11 22 3.6 45C1.6 24-1 2 9-20Z', '#8E3B40') + fil('M36-24Q43-8 35 13M29 24Q22 33 14 38', '#FFE0D6', 1.2, .9) + '</g>')


# ---------- B1 n° 3 : plumes, encens et proverbe ----------
def plume(l, w, c, a=0, x=0, y=0):
    """Une plume dressée : la hampe claire, deux échancrures. Elle part de (x, y) et s'incline de [a] degrés."""
    d = f'M0 0C{-w*.5} {-l*.1} {-w} {-l*.42} {-w*.8} {-l*.74}Q{-w*.5} {-l*.95} 0 {-l}Q{w*.6} {-l*.95} {w*.84} {-l*.72}C{w} {-l*.42} {w*.5} {-l*.1} 0 0Z'
    return f'<g transform="translate({x} {y}) rotate({a})">{pose(d, c)}{plat(f"M0 0C{w*.5} {-l*.1} {w} {-l*.42} {w*.84} {-l*.72}Q{w*.6} {-l*.95} 0 {-l}Z", eclaircir(c, -.2), .5)}{fil(f"M0 0Q{w*.1} {-l*.5} 0 {-l*.93}", eclaircir(c, .5), max(.4, w*.09))}{plat(f"M{-w*.95} {-l*.5}l{w*.5} {-l*.02}l{-w*.46} {-l*.05}Z", eclaircir(c, -.36), .6)}</g>'


def coiffe_plumes(x=0, y=0, k=1.0):
    """La coiffe d'une grande parade : trois rangs de plumes et un bandeau brillant. (0, 0) est le milieu du front."""
    o = ''
    for rang, (n, l, w, cs, ouv) in enumerate(((9, 40, 5, (ORANGE, ROUGE), 84), (8, 30, 4.4, (JAUNE, VIOLET), 72), (7, 19, 3.6, (VERT, BLEU), 62))):
        for i in range(n):
            a = -ouv + 2 * ouv * i / (n - 1); o += plume(l - abs(a) * .1, w, cs[i % 2], a, a * .1, abs(a) * .035)
    o += pose('M-11.6 3Q0-5.6 11.6 3L10.6 7Q0-1.4-10.6 7Z', JAUNE) + ''.join(f'<circle cx="{a}" cy="{1.4+abs(a)**2*.032:.1f}" r="1.15" fill="{BLANC}"/>' for a in (-8, -4, 0, 4, 8)) + pose('M0-5.4L3 .2L0 5L-3 .2Z', ROUGE)
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'


def poule(x, y, k=1.0, c='#B4582C', inv=False):
    """Une poule de jardin, de profil. Pas d'œil : règle du propriétaire. Les pattes touchent y = 0."""
    f, cl = eclaircir(c, -.3), eclaircir(c, .26)
    o = fil('M-3-12L-4-1M-4-1L-9 0M-4-1L.6 0M-4-1L-6.4 .6M6-12L6-1M6-1L1.4 0M6-1L11 0M6-1L4 .6', '#D9962E', 1.5)
    for i, (a, l) in enumerate(((-62, 21), (-48, 24), (-34, 23), (-20, 19))): o += plume(l, 5, (f, '#2A2320', f, '#2A2320')[i], a, -15, -25)
    o += pose('M-22-26C-20-13-9-8 3-9C15-10 22-19 21-31C20.6-38 21-42 22.6-47L13-49C11-41 7-35-2-33C-9-31.6-16-31-22-26Z', c)
    o += pose('M12.4-46C11-54 16-59 21-58C26.4-57 27.6-51 25.4-46C23-40 14-40 12.4-46Z', c) + plat('M12.6-46C11.6-39 8-34 1-32C6-26 17-27 21-33C20.6-38 21-42 23-45Z', cl, .75)
    o += pose('M13.6-56C11.6-61 15-63 16.6-60.4C17-65 21-65.4 21-61C23.4-64.4 26.8-62 24.4-56.4Q19-60 13.6-56Z', ROUGE) + pose('M26-53.4L32.6-50.6L25.6-48.6Z', '#F2B21E') + pose('M24-47.6C27.4-47 27.4-41.6 24.6-40.8C22-41.6 22-46 24-47.6Z', ROUGE)
    o += pose('M-15-26C-10-32 4-31 9-25C5-16-7-14-15-26Z', f) + fil('M-10-25Q-3-18 5-23M-7-27.4Q0-22 7-25', cl, 1)
    o += ''.join(f'<path d="M{a} {b}q1.6 2 3.2 0" fill="none" stroke="{cl}" stroke-width=".7"/>' for a, b in ((-3, -13), (3, -14), (9, -17), (13, -22), (14, -28)))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'


def gommier_rouge(x, y, k=1.0):
    """Le tronc rouge du gommier : l'écorce part en rubans minces, la résine perle. La base est à y = 0."""
    o = pose('M-10 0C-7-10-7.6-24-7-38C-8-50-19-58-30-64L-27.6-68C-17-64-8-59-3.4-52C-1-62 1-72 9-82L13-79C7.6-70 5.6-60 6-50C11-57 20-60 30-63L31.6-59C20-55 10-48 8-38C7.4-24 8-10 12 0Q1 3-10 0Z', '#B4502F')
    o += plat('M2-49C1-34 3-14 4 1.4Q8 1.4 12 0C8-10 7.4-24 8-38C8.6-44 6-49 2-49Z', '#7E3320', .55)
    for a, b, l, s in ((-7, -34, 11, -1), (7.6, -27, 12, 1), (-7.4, -17, 9, -1), (8, -12, 8, 1), (-6, -47, 8, -1)):
        o += pose(f'M{a} {b}q{s*5} 1.4 {s*5.4} {l*.6}q{-s*.4} {l*.3} {-s*2} {l*.4}q0 {-l*.5} {-s*3} {-l*.6}Z', '#E3A07A')
    o += ''.join(plat(f'M{a} {b}q1.7 2.6 0 4q-1.7-1.4 0-4Z', '#FFE9A8') for a, b in ((-2, -22), (1.4, -17.6), (-1.6, -13)))
    for a, b, r in ((-33, -68, 13), (-20, -76, 12), (10, -90, 14), (-3, -84, 13), (26, -80, 13), (36, -67, 12)):
        o += ''.join(pose(f'M{a+r*.62*math.cos(t):.1f} {b+r*.5*math.sin(t):.1f}q{4*math.cos(t)-3*math.sin(t):.1f} {4*math.sin(t)+3*math.cos(t):.1f} {9*math.cos(t):.1f} {9*math.sin(t):.1f}q{-4*math.cos(t)+3*math.sin(t)-2*math.cos(t):.1f} {-4*math.sin(t)-3*math.cos(t)-2*math.sin(t):.1f} {-9*math.cos(t):.1f} {-9*math.sin(t):.1f}Z', '#4E8A3E' if j % 2 else '#7BAA4C') for j, t in enumerate(math.tau * q / 9 + r for q in range(9)))
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'


def encensoir(x, y, k=1.0):
    """Une boîte de fer percée, trois braises, un ruban de fumée. La base est à y = 0."""
    o = ''.join(f'<path d="M{a}-22C{a-9}-32 {a+9}-40 {a-1}-51C{a-6}-57 {a+4}-62 {a+2}-68" fill="none" stroke="#FFFDF5" stroke-width="{w}" stroke-linecap="round" opacity="{p}"/>' for a, w, p in ((-4, 4, .62), (4, 3, .5)))
    o += pose('M-13-18L-10.6 0Q0 3 10.6 0L13-18Q0-14-13-18Z', '#8D9398') + pose('M-13.4-18.6A13.4 3.6 0 0 1 13.4-18.6A13.4 3.6 0 0 1-13.4-18.6Z', '#3A3432')
    o += ''.join(plat(f'M{a}-18.6q2.6-4 5.2 0q-2.6 2.4-5.2 0Z', q) for a, q in ((-8, '#E8792B'), (-2.4, '#F9C83A'), (3, '#E8792B'))) + ''.join(f'<circle cx="{a}" cy="{b}" r="1.1" fill="#3A3432"/>' for a in (-7, 0, 7) for b in (-11, -5))
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
