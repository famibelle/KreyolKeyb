"""« Mémoire du pays » et « Le saviez-vous ? » : les deux rubriques communes aux trois séries, depuis janvier 2027.

    import memoire; memoire.brancher()      # les styles
    pages.append(memoire.page(...))         # la page
    pages[i] += memoire.saviez(...)         # l'encart, posé là où une page a de la place

Le sujet change de nature d'une série à l'autre : une plante, un savoir, un lieu, un signe, une croyance.
Chaque fait a sa source dans LIEUX.md. Une croyance s'imprime comme une croyance ; aucune dose, aucune recette de remède.
Pas d'yeux sur les animaux (règle du propriétaire)."""
import math
from pwason import pose, plat, fil, _g
from personnages import ombre

CSS = '''
.sv{position:absolute;overflow:hidden;background:var(--or);box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.25)}.sv svg{position:absolute;left:0;top:0;height:100%}
.sv>div{position:absolute;box-sizing:border-box;padding:3.2mm 4mm 2mm 4.4mm;top:0;right:0;bottom:0}.sv h2{margin:0 0 1mm;font:700 15pt/1.1 Lora;color:var(--acc)}.sv p{margin:0 0 1.1mm;line-height:1.24}
.mem .voc td{padding:.8mm 0}
.mlab{position:absolute;text-align:center;white-space:nowrap;font-size:9.6pt;line-height:1.2;background:#FFFDF5;padding:1.3mm 0 1.6mm;box-shadow:.4mm .7mm 0 rgba(16,32,42,.3)}.mlab b{display:block;font-size:12.8pt}
.page .b.serre.quinze .som{padding:.95mm 0!important}'''      # seize lignes au sommaire
def brancher():
    import adultes; adultes.CSS += CSS

def saviez(x, y, l, h, image, fond, dessin, html, corps='12.2pt'):
    """L'encart : une image à gauche (largeur [image], dessin au millimètre), trois phrases et un mot de kréyòl à droite."""
    from commun import svg
    return (f'<div class="b sv" style="left:{x}mm;top:{y}mm;width:{l}mm;height:{h}mm;font-size:{corps}">'
            + svg(f'0 0 {image} {h}', f'<rect width="{image}" height="{h}" fill="{fond}"/>' + dessin, f'width:{image}mm')
            + f'<div style="left:{image}mm"><h2>Le saviez-vous ?</h2>{html}</div></div>')

def page(titre, chapo, scene, etiquettes, recit, mots, coin, exo, solution, pos='50% 45%', cadrage='50% 100%', corps='12.4pt'):
    """La page : la scène, le récit et ses mots, puis un encadré et un exercice dont la solution est au bas de la page.

    [scene] : (décor, dessin de 186 x 78) ; [recit], [coin], [exo] : (titre, html) ; [etiquettes] : (kréyòl, français, x, y, largeur)."""
    from adultes import rub, fenetre, boite, KR, kr
    return (rub('Mémoire du pays', titre, chapo, h=44, pos=pos) + fenetre(12, 66, 186, 78, scene[0], scene[1], cadrage)
        + ''.join(f'<div class="mlab" style="left:{x}mm;top:{y}mm;width:{l}mm">{KR(a)}{b}</div>' for a, b, x, y, l in etiquettes)
        + boite(12, 154, 116, 66, f'<h2>{recit[0]}</h2>{recit[1]}', 'clair', f'font-size:{corps};line-height:1.26')
        + boite(134, 154, 64, 66, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in mots) + '</table>', 'jaune mem', 'font-size:11.4pt')
        + boite(12, 228, 90, 48, f'<h2>{coin[0]}</h2>{coin[1]}', 'jaune', 'font-size:12pt;line-height:1.25')
        + boite(108, 228, 90, 48, f'<h2><span class="cr">✎</span> {exo[0]}</h2>{exo[1]}', 'exo', 'font-size:12pt;line-height:1.22;padding-top:5.4mm')
        + f'<div class="b" style="left:12mm;top:278.4mm;width:186mm;font-size:9.6pt;line-height:1.2;color:#4A4234"><b>Solutions :</b> {solution}</div>')

# ---------- l'igname (A1) ----------
PEAU, PEAU2, CHAIR = '#8A5E3C', '#6B4526', '#FBF3DC'
def ziyanm(x, y, k=1.0, r=0, coupe=False):
    """Une igname couchée, longue de 40, trapue, avec ses racines fines ; [coupe] : tranchée, chair blanche."""
    d = 'M-19-3C-16-9-7-9 0-8C9-8 17-7 20-1C21 5 14 8 6 8C-2 9-8 7-14 7C-20 6-21 1-19-3Z'
    if coupe: d = 'M-19-3C-16-9-7-9 0-8L10-7.6L10 7.8C2 9-8 7-14 7C-20 6-21 1-19-3Z'
    o = pose(d, PEAU) + ''.join(fil(f'M{a} {b}q3-1.2 6 0', PEAU2, .7) for a, b in ((-13, -2), (-5, 3), (-3, -4), (3, 1), (-14, 4)))
    o += ''.join(fil(f'M{a} {b}l{c} {d_}', PEAU2, .5) for a, b, c, d_ in ((-12, 7, -1, 3), (-4, 8, .6, 3), (4, 8, 1, 2.6)))
    if coupe: o += pose('M10-7.8A3.6 7.8 0 1 1 10 7.8A3.6 7.8 0 1 1 10-7.8Z', PEAU2) + plat('M10-6.6A2.9 6.6 0 1 1 10 6.6A2.9 6.6 0 1 1 10-6.6Z', CHAIR)
    return _g(o, x, y, k, r)
def pied_ziyanm(x, y, k=1.0, h=46):
    """Le pied d'igname : une butte, un tuteur, la liane qui s'enroule et ses feuilles en cœur."""
    coeur = 'M0 0C-1.2-1.6-4.6-1.8-4.6 1.4C-4.6 4.4-1.4 6.4 0 9C1.4 6.4 4.6 4.4 4.6 1.4C4.6-1.8 1.2-1.6 0 0Z'
    o = pose(f'M-.9 0L-.7 {-h}H.7L.9 0Z', '#A9713A')
    pts = [(3.2 * math.sin(i * 1.05), -4 - i * (h - 6) / 14) for i in range(15)]
    o += fil('M0-2' + ''.join(f'L{a:.1f} {b:.1f}' for a, b in pts), '#5F7F34', 1)
    for i, (a, b) in enumerate(pts[1:], 1):
        s = 1 if i % 2 else -1
        o += _g(pose(coeur, ('#4F8A3C', '#6BA64B', '#3E7A3A')[i % 3]), a + s * 3.4, b, 1, s * -48)
    o += pose('M-15 2C-12-6-6-8 0-8S12-6 15 2C8 4-8 4-15 2Z', '#7A4E30') + fil('M-9-2q4-3 8-3M3-3q4 0 6 2', '#5C3820', .7)
    return _g(o, x, y, k)

# ---------- les rimèd razyé (A2) ----------
def sitwonel(x, y, k=1.0):
    """La citronnelle : une touffe de longues feuilles fines qui retombent."""
    o = ''
    for i in range(15):
        a = -1 + i * 2 / 14; s = 1 if a >= 0 else -1; h = 34 - abs(a) * 9 + (i % 3) * 2; w = a * 22
        o += pose(f'M{a*3-.8:.1f} 0Q{w*.3:.1f} {-h:.1f} {w:.1f} {-h+abs(a)*12:.1f}Q{w*.42+s*1.6:.1f} {-h*.82:.1f} {a*3+.8:.1f} 0Z', ('#7FA648', '#9BBE5C', '#658C3A')[i % 3])
    return _g(o, x, y, k)
def gwo_ten(x, y, k=1.0):
    """Le gros thym : bas, touffu, des feuilles rondes et dentelées, par paires."""
    f = 'M0 0C-3.6-.6-6-3.4-5.2-6.6L-3.6-6.4L-3.4-8.4L-1.6-7.8L0-9.4L1.6-7.8L3.4-8.4L3.6-6.4L5.2-6.6C6-3.4 3.6-.6 0 0Z'
    o = ''.join(fil(f'M0 0Q{a*.3} {-h*.6} {a} {-h}', '#7C9A5A', 1.2) for a, h in ((-11, 13), (-5, 19), (2, 22), (8, 18), (13, 12)))
    for i, (a, b, r, s) in enumerate(((-14, -9, -60, 1), (-7, -9, 20, 1), (-10, -15, -30, 1.05), (-3, -8, -20, 1), (4, -8, 24, 1), (13, -7, 62, 1), (-6, -20, -24, .95), (11, -13, 34, 1), (0, -15, -8, 1.1), (6, -17, 20, 1.05), (2, -23, 4, .9), (15, -13, 50, .8))):
        o += _g(pose(f, ('#7DB36A', '#5E9A55', '#93C47C')[i % 3]) + fil('M0-1V-6.4', '#DCEBCB', .4), a, b, s, r)
    return _g(o, x, y, k)

# ---------- les animaux des encarts ----------
def sikriye(x, y, k=1.0, inv=False):
    """Le sucrier : dos sombre, ventre jaune, gorge grise, sourcil blanc, bec courbe. Perché en (0, 0)."""
    o = (fil('M-1-2V1M3-2V1', '#2A2622', .9) + pose('M-9-7C-14-3-18 1-21 5L-17 6C-12 3-8 0-5-2Z', '#35333A')
         + pose('M-11-7C-10-15-3-20 4-19C10-17 11-9 7-4C3 0-6 0-11-7Z', '#F2C22E') + pose('M-12-6C-11-15-5-21 2-20C2-14-2-8-10-3Z', '#3F3D46')
         + pose('M0-19C1-25 7-28 12-25C15-23 15-19 12-17C8-15 3-15 0-19Z', '#2F2D35') + plat('M5-17C8-15.4 11-16 13-18.4C12-14 9-12.6 5.6-13.4Z', '#B9B6B0')
         + fil('M2.4-22.4Q7-25.4 13-23.4', '#FFFDF5', 1.2) + pose('M13.4-22.6C17-22.6 19.6-20.6 20.4-17C18-19 16-19.6 13.6-19.6Z', '#1E1C20') + fil('M-6-11Q-4-15 0-17', '#FFFDF5', .7, .7))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def sucrier_de_table(x, y, k=1.0):
    return _g(pose('M-11-9C-12-2-7 0 0 0S12-2 11-9Z', '#FFFDF5') + fil('M11-7q5 0 3 3.4q-1.6 2-4 1.4', '#E3DAC4', 1.4) + pose('M-10.4-9C-7-14-3-13 0-14.4C4-13 8-13 10.4-9Z', '#FFFFFF')
              + fil('M-6 -4H6', '#2F8FB8', 1) + ''.join(plat(f'M{a} {b}h1.5v1.5h-1.5Z', '#D9D2C2') for a, b in ((-5, -11), (0, -12), (4, -10.8), (-1, -10))), x, y, k)
def mabouya(x, y, k=1.0, r=0):
    """Le mabouya vu de dessus, collé au mur : corps plat, doigts en pelotes, queue annelée."""
    patte = lambda a, b, c, d, s: fil(f'M{a} {b}Q{(a+c)/2} {b+s*1.5} {c} {d}', '#B79A78', 2.3) + ''.join(fil(f'M{c} {d}l{3*math.cos(t):.1f} {3*math.sin(t):.1f}', '#C9AE8C', 1.2) for t in [math.atan2(d - b, c - a) + z for z in (-1, -.4, .3, .9)])
    o = (patte(9, -3, 15, -11, -1) + patte(9, 3, 16, 10, 1) + patte(-8, -3, -13, -11, -1) + patte(-8, 3, -14, 10, 1)
         + pose('M-11-3C-20-3-28 1-40 9C-29 5-20 4-11 3Z', '#B79A78') + pose('M-13 0C-10-5 2-6 10-4.4C13-6 20-5.6 25 0C20 5.6 13 6 10 4.4C2 6-10 5-13 0Z', '#C9AE8C')
         + ''.join(fil(f'M{a}-3.6Q{a+2.4} 0 {a} 3.6', '#8B6F50', 1.3, .75) for a in (-9, -3, 3, 9)) + ''.join(fil(f'M{a} {b}l1 3.2', '#8B6F50', 1.1, .75) for a, b in ((-17, -2), (-23, 0), (-29, 2.4))))
    return _g(o, x, y, k, r)
def mangous(x, y, k=1.0):
    """La mangouste : basse, longue, le museau pointu, la queue qui s'amincit. Pattes en y = 0."""
    p, s = '#8A6A45', '#6E5234'
    o = (plat('M-26 1A30 2.4 0 1 0 30 1A30 2.4 0 1 0-26 1Z', '#10202A', .22) + pose('M-19-11C-30-13-40-9-54-2C-42-4-32-3-20-4Z', s)
         + pose('M-15-6L-17 0H-12L-9-6ZM14-6L13 0H18L19-7Z', s) + pose('M-22-7C-20-16-8-17 2-15C10-14 16-17 22-19C28-21 33-17 40-11.6C35-9 29-9 25-8C20-3 8-3-4-3C-12-3-20-1-22-7Z', p)
         + pose('M-9-5L-9 0H-4L-3-5ZM20-7L22 0H27L25-8Z', p) + pose('M22-19C21-22.6 25-23.4 26.6-20Z', s) + plat('M38-12.8L41-11.2L38.4-10Z', '#2A1E16')
         + ''.join(fil(f'M{a} {b}l5-.6', '#A98A60', .8) for a, b in ((-14, -11), (-5, -12), (4, -11), (-9, -7), (0, -7), (11, -9), (-32, -8), (-42, -5))))
    return _g(o, x, y, k)
def pied_kann(x, y, k=1.0, h=44):
    """Quelques tiges de canne, et leurs longues feuilles."""
    o = ''
    for a, hh, c in ((-7, h, '#A9B65A'), (0, h + 6, '#C2C36A'), (7, h - 3, '#98A84E')):
        o += pose(f'M{a-1.6} 0L{a-1.2} {-hh}H{a+1.2}L{a+1.6} 0Z', c) + ''.join(fil(f'M{a-1.4} {-b}h2.8', '#6E7A34', .6) for b in range(6, int(hh), 7))
        o += ''.join(pose(f'M{a} {-hh+4}Q{a+s*7} {-hh-10} {a+s*17} {-hh+u}Q{a+s*8} {-hh-6} {a} {-hh+7}Z', d) for s, u, d in ((1, 6, '#7FA648'), (-1, 4, '#658C3A'), (1, -5, '#9BBE5C')))
    return _g(o, x, y, k)

# ---------- le madras (A1, n° 3) ----------
def etoffe(x, y, l, h, k=1.0, fond='#F2B21E'):
    """Un pan de madras qui pend de sa corde : deux pinces, un bas qui ondule, deux plis."""
    from personnages import madras
    d, c = madras(k, fond)
    f = f'M0 0Q{l/2} 2.4 {l} 0L{l-.6} {h}Q{l*.75} {h+3} {l/2} {h}T.6 {h}Z'; o = d + ombre(f) + plat(f, c)
    o += ''.join(plat(f'M{a} 1.4Q{a+1.6} {h/2} {a-.6} {h}L{a+2} {h}Q{a+4} {h/2} {a+2.4} 1.4Z', '#10202A', .1) for a in (l * .26, l * .62))
    return _g(o + ''.join(pose(f'M{a} -2.4h1.8v5h-1.8Z', '#C98F45') for a in (l * .12, l * .82)), x, y)
def rouleau(x, y, l=30, k=.7, fond='#F2B21E'):
    from personnages import madras
    d, c = madras(k, fond)
    return _g(d + ombre(f'M0-4H{l}Q{l+2.4} 0 {l} 4H0Z') + plat(f'M0-4H{l}Q{l+2.4} 0 {l} 4H0Z', c) + pose('M0-4A2.2 4 0 1 0 0 4A2.2 4 0 1 0 0-4Z', '#FFF3D0') + fil('M0-1.8A1 1.8 0 1 0 0 1.8', '#C98F45', .6), x, y)
def violoniste(x, y, k=1.0):
    """Le crabe violoniste mâle : une petite pince, et l'énorme, levée devant lui. Pattes en y = 0."""
    c, s = '#B5563A', '#8A3D29'
    o = plat('M-15 .6A15 1.6 0 1 0 15 .6A15 1.6 0 1 0-15 .6Z', '#10202A', .2)
    o += ''.join(fil(f'M{a*6} -5Q{a*(11+i*2.4)} {-9+i*1.6} {a*(12+i*2.6)} {-.4-i*.4}', s, 1.5) for a in (-1, 1) for i in range(3))
    o += fil('M-7-9Q-11-12-9.6-15', s, 1.7) + pose('M-9.6-14C-12.6-16-12-19-9.6-20L-9.4-17L-7.6-19.4C-6.6-16.6-7.6-14.6-9.6-14Z', '#F0D9B0')
    o += fil('M7-9Q13-11 13.4-17', s, 2.6) + pose('M12-15C7-20 6-28 11-33C16-36 22-35 24-31C20-32 17-30.6 15.8-27.4C19-28.6 22-27.6 24-24.6C22-18.6 17-14.6 12-15Z', '#E9B24A')
    o += pose('M-9.4-9.4C-9-13-4-14 0-14S9-13 9.4-9.4C9-4 5-2.4 0-2.4S-9-4-9.4-9.4Z', c) + fil('M-5-7Q0-4.6 5-7', s, .9) + plat('M-6-11.4Q0-13.4 5-11.8Q0-11.4-6-11.4Z', '#D98263')
    return _g(o + ''.join(fil(f'M{a}-13.4V-16.4', s, 1) for a in (-2, 2)), x, y, k)

# ---------- le mofwazé (A2, n° 3) ----------
def chien(x, y, k=1.0, c='#5A4030'):
    """Un chien de rue, debout, de profil vers la droite : silhouette pleine, sans œil. Pattes en y = 0."""
    s = '#432E22'
    o = (plat('M-20 .8A22 2 0 1 0 24 .8A22 2 0 1 0-20 .8Z', '#10202A', .3) + fil('M-17-18Q-25-20-25-29', c, 2.4)
         + pose('M-14-14L-16-7L-14.6 0H-10.6L-11-6L-7-12ZM9-12L8.6 0H12.4L14-12Z', s)
         + pose('M-18-19C-14-23-4-21 4-22C10-23 13-27 15-31L22-34L24.4-30L32-27.4C32.6-25 30-24 26-24C23-22 20-18 17-14C12-10 2-11-5-12C-10-10-15-11-18-15Z', c)
         + pose('M-17-15C-19-10-17-7-18.6 0H-14.4L-13-7L-9-13ZM12-16L14 0H18L17-15Z', c) + pose('M15-31C13-33.6 14-37.6 16-39.6L21-33.4Z', s) + plat('M30.4-28L33.2-26.8L31-25.2Z', '#17110E')
         + fil('M-6-17q3 1.6 7 .8M-12-18q1.6 2.6 .6 5', '#7A5A44', .8))
    return _g(o, x, y, k)
def ombre_d_homme(x, y, k=1.0, c='#0C1424', o=.62):
    """L'ombre d'un homme au chapeau, portée sur un mur : elle ne ressemble pas à celui qui la fait."""
    d = 'M-7 0L-6-24C-13-24-15-32-13.6-40C-12.6-46-7-48-3.6-48.6L-3.6-52C-6.6-54-7.4-57-7-60L-13-59.6C-12.6-62-8-62.6-6.4-63L-5-70C-2-72 3-72 5.4-70L6.6-63C9-62.4 13-62 13.4-59.6L7-60C7.4-56 6.4-53.6 3.8-52L3.8-48.6C8-48 12.6-46 13.6-40C15-32 13-24 6.6-24L7.4 0H1.6L.4-20L-1.4 0Z'
    return _g(plat(d, c, o), x, y, k)
def mur_de_case(x, y, l, h):
    """Le mur d'une case, la nuit : planches, porte entrouverte d'où vient la lumière, bord du toit."""
    o = pose(f'M0 0H{l}V{h}H0Z', '#8C7A5C') + ''.join(fil(f'M0 {a}H{l}', '#6B5B42', .7) for a in range(8, int(h), 8))
    o += pose(f'M{l-40} 12H{l-14}V{h}H{l-40}Z', '#3A2A1C') + plat(f'M{l-38} 14H{l-28}V{h}H{l-38}Z', '#FFD774') + pose(f'M{l-28} 13L{l-15} 15V{h-1}L{l-28} {h}Z', '#2F6B5E')
    return _g(o + pose(f'M-7-3H{l+7}V3Q{l/2} 6-7 3Z', '#7A2E22'), x, y)

# ---------- le fouet, le héron (B1, n° 3) ----------
def fouet(x0, y0, d):
    """La lanière, du poing jusqu'à la mèche : elle s'amincit. [d] : liste de points."""
    o = fil(f'M{x0-1.4} {y0+3.4}L{x0+2} {y0-5}', '#5C3A20', 2.6)
    pts = [(x0 + 2, y0 - 5)] + d
    n = 60; P = []
    def pt(t):                                                        # Catmull-Rom : une seule courbe, sans cassure
        t *= len(pts) - 1; i = min(int(t), len(pts) - 2); u = t - i
        a, b, c, e = (pts[max(0, min(len(pts) - 1, i + j))] for j in (-1, 0, 1, 2))
        return tuple(.5 * (2 * b[z] + (c[z] - a[z]) * u + (2 * a[z] - 5 * b[z] + 4 * c[z] - e[z]) * u * u + (3 * b[z] - a[z] - 3 * c[z] + e[z]) * u ** 3) for z in (0, 1))
    P = [pt(i / n) for i in range(n + 1)]
    for coul, w, dx in (('#10202A', 2.0, .5), ('#E9CF9A', 1.7, 0)):
        o += ''.join(f'<path d="M{a[0]+dx:.2f} {a[1]+dx:.2f}L{b[0]+dx:.2f} {b[1]+dx:.2f}" stroke="{coul}" stroke-width="{w*(1-.72*i/n):.2f}" stroke-linecap="round" fill="none" opacity="{.3 if dx else 1}"/>' for i, (a, b) in enumerate(zip(P, P[1:])))
    return o
def garde_boeuf(x, y, k=1.0, inv=False):
    """Le héron garde-bœufs : blanc, trapu, bec jaune, un peu de roux sur la tête. Pattes en y = 0, sans œil."""
    o = (plat('M-10 .5A10 1.3 0 1 0 12 .5A10 1.3 0 1 0-10 .5Z', '#10202A', .22) + fil('M-2-12L-3 0h4M4-12L5 0h4', '#7A6A3A', 1.1)
         + pose('M-16-10C-12-18-4-24 4-23C10-22 11-15 7-11C2-8-8-9-16-10Z', '#FFFEF8') + pose('M2-20C3-26 1-30 4-34C6-38 12-38 14-34.6C15-31.6 12-29.6 10.6-28C9-25 11-20 8-16Z', '#FFFEF8')
         + pose('M4-34C6-38.6 11-38.6 13-36C10-35.4 7-34 5-31.4Z', '#E3A55C') + pose('M13.4-35.4L23-32.4L13.4-31.8Z', '#E9B021') + fil('M-10-12Q-3-13 3-18', '#D8D2C0', .8))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'

# ---------- la luciole (spécial des vœux) ----------
def luciole(x, y, k=1.0, r=0):
    """La luciole en vol, la nuit : corps brun, ailes ouvertes, le bout de l'abdomen dans son halo."""
    o = ''.join(f'<circle cx="0" cy="9" r="{a}" fill="#FFE27A" opacity="{b}"/>' for a, b in ((17, .1), (11, .18), (6.6, .4)))
    o += pose('M-2-3C-10-10-17-9-19-4C-14 0-7 1-2-1Z', '#D9E3EA') + pose('M2-3C10-10 17-9 19-4C14 0 7 1 2-1Z', '#D9E3EA')
    o += pose('M-3.4-4C-4 4-3 10 0 13C3 10 4 4 3.4-4Z', '#4A3323') + pose('M-3 5.4C-2.6 9.6-1.4 11.8 0 13C1.4 11.8 2.6 9.6 3 5.4Z', '#FFE88A')
    o += pose('M-3.8-3.6C-4-8.4 4-8.4 3.8-3.6Z', '#C8622E') + fil('M-1.4-7.4Q-3-11-5.4-11.6M1.4-7.4Q3-11 5.4-11.6', '#4A3323', .7)
    return _g(o, x, y, k, r)

# ---------- l'arada et les lieux spirituels (spécial des vœux) ----------
def arada(x, y, k=1.0):
    """L'arada (Petiveria alliacea) : une herbe droite, des feuilles ovales et pointues, de longs épis grêles à fleurs blanches."""
    f = 'M0 0C-4.6-3-5.4-9.4 0-16C5.4-9.4 4.6-3 0 0Z'; o = ''
    for a, h, s in ((-15, 40, -1), (0, 52, 1), (15, 43, 1)):
        o += fil(f'M0 0Q{a*.25} {-h*.5} {a} {-h}', '#5B7F48', 1.5) + fil(f'M{a} {-h}Q{a+s*3} {-h-11} {a+s*9} {-h-20}', '#7C9A5A', .9)
        o += ''.join(f'<circle cx="{a+s*(1.4+7.4*t*t):.1f}" cy="{-h-3-16.4*t:.1f}" r="1.15" fill="#FFFDF5" stroke="#B9C7A2" stroke-width=".25"/>' for t in (.08, .26, .44, .62, .8, 1))
    for i, (a, b, r, s) in enumerate(((-4, -14, -68, .9), (4, -12, 66, .95), (-8, -26, -78, 1), (1, -25, 58, 1), (8, -24, 82, .95), (-13, -36, -60, .85), (0, -39, -56, .95), (1, -41, 54, .9), (13, -36, 66, .9), (-15, -39, 14, .8), (0, -50, -34, .7), (15, -42, -28, .8))):
        o += _g(pose(f, ('#5E9A55', '#7DB36A', '#4C8649')[i % 3]) + fil('M0-1V-13', '#CFE3BD', .4), a, b, s, r)
    return _g(o, x, y, k)

def lieux(rubrique, titre, chapo, L, bas, pos='50% 45%'):
    """Quatre lieux, chacun avec son paysage, sa phrase en kréyòl et son texte. [L] : (décor, cadrage, nom, commune, phrase, sens, texte)."""
    from adultes import rub, KR, decor
    o = rub(rubrique, titre, chapo, h=44, pos=pos)
    for i, (d, c, nom, ou, a, b, t) in enumerate(L):
        x, y = 12 + 96 * (i % 2), 66 + 89 * (i // 2)
        o += (f'<div class="b lieu" style="left:{x}mm;top:{y}mm;width:90mm;height:84mm">{decor(d, "width:100%;height:34mm;display:block", c)}'
              f'<div><h3>{nom} <small>{ou}</small></h3><p>{t}</p><p class="ph">{KR(a)} <small>{b}</small></p></div></div>')
    return o + bas
CSS += """
.lieu{background:var(--ton);box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.18);overflow:hidden}.lieu>div:last-child{padding:3mm 5mm 0}.lieu h3{margin:0 0 1.4mm;font:700 15pt/1.1 Lora;color:var(--acc)}
.lieu h3 small{font:600 10.4pt 'Source Sans 3',SS;color:#4A4234}.lieu p{margin:0 0 1.6mm;font-size:12pt;line-height:1.26}.lieu .ph{font-size:13pt;margin:0}.lieu .ph small{display:block;font:400 11pt/1.25 'Source Sans 3',SS!important;color:#4A4234}"""

# ---------- numéro 4 : le zèb a pik, les marrons des Mamelles, les engagés indiens ----------
def zeb_a_pik(x, y, k=1.0):
    """Neurolaena lobata : haute, droite, des feuilles à trois pointes, de petites fleurs jaunes en bouquets au sommet."""
    f = 'M0 0C-1.6-3-6-4-9.6-9.4C-6.6-9.2-4.8-9.6-3.6-10.6C-3.6-14-1.6-18 0-21C1.6-18 3.6-14 3.6-10.6C4.8-9.6 6.6-9.2 9.6-9.4C6-4 1.6-3 0 0Z'; o = ''
    T = ((-14, 50), (0, 64), (15, 53))
    for a, h in T: o += fil(f'M{a*.2} 0Q{a*.3} {-h*.5} {a} {-h}', '#6E8A4A', 1.8)
    for i, (a, b, r, s) in enumerate(((-3, -9, -84, .9), (4, -10, 80, .9), (-6, -21, -70, 1), (6, -22, 66, 1), (0, -30, -48, .95), (1, -33, 50, .95), (-11, -36, -82, .85), (12, -37, 82, .85), (-13, -44, -36, .75), (14, -46, 42, .75), (0, -48, -62, .8), (0, -50, 62, .8))):
        o += _g(pose(f, ('#5E9A55', '#7DB36A', '#4C8649')[i % 3]) + fil('M0-1V-17M0-5L-6.4-8.4M0-5L6.4-8.4', '#CFE3BD', .4), a, b, s, r)
    for a, h in T:
        for dx, dy in ((-6, -4), (-3, -8), (0, -4.6), (0, -11), (3.4, -8), (6, -4)):
            o += fil(f'M{a} {-h}L{a+dx} {-h+dy}', '#8FA85A', .7) + f'<circle cx="{a+dx}" cy="{-h+dy}" r="1.9" fill="#F2C22E" stroke="#B98A12" stroke-width=".3"/>'
    return _g(o, x, y, k)
def tapeur(x, y, k=1.0):
    """Le pic de la Guadeloupe, accroché à un tronc à sa droite : tout noir, le ventre rouge sombre. Les pattes en (0, 0)."""
    n = '#26242B'
    o = pose('M-7 11L-3 25L.6 24L-1 9Z', n) + pose('M-3 12C-9 4-10-6-5-13C-1-17 3-14 3-8C3 0 1 8-3 12Z', n) + pose('M-1.4 9C2.6 3 4-4 2.4-10C-.4-7-2.4 1-1.4 9Z', '#8E2B2B')
    o += pose('M-6.6-11C-8-18-4-23 1-22C5-21 5-16 2.6-13C0-10-4-9-6.6-11Z', n) + pose('M3.4-20.4L12-17.6L3.8-16.4Z', '#4A4752') + pose('M-8 6C-10-2-8-9-4-12C-3-5-4 4-8 6Z', '#3A3742')
    return _g(o + fil('M1.6 1L6 0M1 4L6 5', '#6E6A72', 1.1), x, y, k)
def ajoupa(x, y, k=1.0):
    """L'ajoupa : quatre bois, un toit de feuilles, et la lueur d'un feu dessous. Le sol en y = 0."""
    o = pose('M-20 0L-18.6-17H-16.6L-17.6 0ZM17.6 0L16.6-17H18.6L20 0Z', '#5C4028') + plat('M-17-17H17V0H-17Z', '#10160F', .55)
    o += plat('M-13 0A13 7 0 0 1 13 0Z', '#FFB347', .35) + pose('M-3.4 0C-5-4-1-5-1.4-9C2-7 4-3.6 3 0Z', '#F28A2E') + plat('M-1.4 0C-2-2 .4-3 .4-5C2-3.4 2-1.6 1.4 0Z', '#FFE27A')
    return _g(o + pose('M-26-13L-3-33H3L26-13L20-14.6L15-12.4L9-14.6L3-12.4L-3-14.6L-9-12.4L-15-14.6L-20-12.4Z', '#8C7A45') + ''.join(fil(f'M{a*.12:.1f}-31L{a}-15', '#5E5230', .8) for a in (-20, -13, -6, 0, 6, 13, 20)), x, y, k)
def fregate(x, y, k=1.0, r=0):
    """La frégate de dessous : longues ailes coudées, queue en ciseaux, la gorge rouge du mâle."""
    n = '#2A2830'
    o = pose('M-2 6L-6 22L-1 13L0 11L1 13L6 22L2 6Z', n) + pose('M0-6C-8-10-13-13-19-12C-26-9-32-2-37 7C-29 1-23-2-18-1C-12 2-6 6 0 6C6 6 12 2 18-1C23-2 29 1 37 7C32-2 26-9 19-12C13-13 8-10 0-6Z', n)
    return _g(o + pose('M-2.6 7C-3.6-4-2.4-11 0-13C2.4-11 3.6-4 2.6 7Z', '#38353F') + pose('M-2-9C-2.6-5 2.6-5 2-9C1-11-1-11-2-9Z', '#C41627') + pose('M-.9-12L-.4-21L1.4-22.4L.9-12Z', '#CFCBC0'), x, y, k, r)
def navire(x, y, k=1.0):
    """Un trois-mâts du XIXe siècle, sous voiles, vu de côté. La flottaison en y = 0."""
    o = ''.join(fil(f'M{a}-7V{-h}', '#5C4028', 1.4) for a, h in ((-24, 50), (0, 58), (23, 48))) + fil('M36-9L54-17', '#5C4028', 1.3) + fil('M53-16L23-46L0-57L-24-49L-42-12', '#6B5B42', .5)
    for a, h in ((-24, 48), (0, 56), (23, 46)):
        for i, (l, e) in enumerate(((7, .26), (9.4, .3), (11, .32))):
            t = -h + sum((.26, .3, .32)[:i]) * (h - 10); b = t + e * (h - 10) - 1.4
            o += pose(f'M{a-l} {t:.1f}H{a+l}Q{a+l+3.6} {(t+b)/2:.1f} {a+l+1.4} {b:.1f}Q{a+1} {b-3:.1f} {a-l-1.4} {b:.1f}Q{a-l+2.4} {(t+b)/2:.1f} {a-l} {t:.1f}Z', '#F6EBCF')
    return _g(o + pose('M-42-13L-38 0C-20 3 20 3 34 0L42-11C30-7-24-7-42-13Z', '#4A3323') + fil('M-39-7C-20-3 24-3 38-7', '#E9CF9A', 1), x, y, k)
def ermite(x, y, k=1.0, inv=False, c='#C9A06A'):
    """Le bernard-l'ermite : une coquille en spirale, des pattes et une grosse pince. Le sol en y = 0, sans œil."""
    o = plat('M-13 .6A14 1.5 0 1 0 17 .6A14 1.5 0 1 0-13 .6Z', '#10202A', .22)
    o += ''.join(fil(d, '#8E3F2C', 2.1) for d in ('M4-6Q10-9 11 0', 'M6-6Q14-10 16 0', 'M2-5Q5-5 5 0')) + fil('M9-9Q14-15 17-16M9-9Q15-12 19-12', '#8E3F2C', .7)
    o += pose('M5-8C9-12 15-9 17-5C15-2 11-1 8-3Z', '#7A4BA0') + fil('M11-4.6L17-5', '#3E2550', .7)
    o += pose('M8-6C7-16-2-20-9-15C-14-12-18-13-21-17C-20-9-17-2-9-1C-3 0 6 0 8-6Z', c) + fil('M3-14Q-1-8 1-1M-5-16.6Q-9-9-6-1M-12-13.6Q-15-9-13-3', '#8A6238', .9)
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'

# ---------- avril : Manman dlo, le crabe sémafòt, la dissidence, le poisson volant, le registre de 1849, le kio ----------
def houle(y, c, l=190, b=84, h=4): return f'<path d="M-2 {y}Q12 {y-h} 26 {y}' + ''.join(f'T{a} {y}' for a in range(54, l + 30, 28)) + f'V{b}H-2Z" fill="{c}"/>'
def manman_dlo(x, y, k=1.0):
    """Manman dlo, vue de dos, assise sur son rocher : la chevelure couvre tout le dos, elle lève un peigne. Le rocher touche l'eau en y = 0."""
    p, e = '#7A4A30', '#2F8C7E'
    o = pose('M-34 4C-32-8-22-13-10-13C6-15 20-12 26-4L31 4Z', '#6F6A62') + plat('M-30 2C-24-6-14-9-2-9C-10-4-18 0-20 4H-31Z', '#8C867C', .8)
    o += pose('M-9-15C-12-9-6-4 6-4C18-4 24-2 30 3C34 0 38-1 45-2C41 3 40 7 43 13C37 11 32 10 28 8C18 6 8 5-2 3C-14 1-18-8-13-17Z', e)
    o += ''.join(f'<path d="M{a} {b}q2.2 2.6 4.4 0" fill="none" stroke="#BFE3D2" stroke-width=".6" opacity=".8"/>' for a, b in ((-9, -9), (-4, -6), (-7, -4), (1, -3), (-2, 0), (6, -1), (11, 0), (16, 1.6), (5, 2.4), (21, 3)))
    o += fil('M30 4L42 0M30 6L40 10', '#BFE3D2', .6)
    o += pose('M-14-34C-19-30-20-22-15-17L-11.6-19C-14-23-14-28-11-31Z', p) + pose('M9-35C15-37 18-43 16-50L12.8-49.4C13.4-44 11-40 7-38.6Z', p)
    o += pose('M9-51H19V-48.6H9Z', '#E9C46A') + ''.join(fil(f'M{a}-49V-45.6', '#E9C46A', .8) for a in (10, 12, 14, 16, 18))
    o += pose('M-1-56C-10-56-13-48-12-40C-13-30-17-20-15-9C-8-5 4-5 9-10C12-20 9-30 9-40C10-49 7-56-1-56Z', '#1E1712')
    o += ''.join(fil(d, '#5A4030', .7) for d in ('M-4-53C-10-44-9-28-11-10', 'M-1-54C-4-42-4-26-5-8', 'M2-53C3-42 1-26 2-8', 'M5-50C7-40 5-26 7-12'))
    return _g(o + pose('M-11-46C-6-49 4-49 8.6-46.6L8.4-44C3-46-5-46-11.4-43Z', '#E9C46A'), x, y, k)
def krab_violoniste(x, y, k=1.0):
    """Le crabe « sémafòt » : une énorme pince repliée devant lui. Le sol en y = 0, sans œil."""
    o = plat('M-17 .8A17 1.6 0 1 0 17 .8A17 1.6 0 1 0-17 .8Z', '#10202A', .24)
    o += ''.join(fil(f'M{s*8}-6Q{s*(13+i*2.4)} {-11+i*2.6} {s*(13+i*3)} 0', '#8A4E22', 1.9) for s in (-1, 1) for i in range(3)) + fil('M-3-15V-20M3-15V-20', '#8A4E22', 1.2)
    o += pose('M-12-13C-7-17 7-17 12-13C12-7 8-3 0-3C-8-3-12-7-12-13Z', '#B8672C') + plat('M-9-13C-4-15.4 4-15.4 9-13C4-12-4-12-9-13Z', '#D98B4A', .8)
    o += fil('M10-9Q17-9 15-3', '#E59A3A', 3) + pose('M16-7C10-10 0-9-7-4C-2-5 3-4.6 7-3C1-2.6-4-.6-7 2.4C1 3.4 11 2.6 16-1Z', '#F0A93C') + fil('M7-3L13-3.4', '#A8651A', .7) + pose('M-11-8C-15-8-16-5-14-3L-12-5Z', '#F0A93C')
    return _g(o, x, y, k)
def exocet(x, y, k=1.0, r=-12):
    """Le poisson volant : les nageoires ouvertes comme des ailes, la queue en fourche, la pointe basse plus longue."""
    o = pose('M-20 0L-31-8L-27 0L-34 13L-19 3Z', '#2A5E86') + pose('M6-2C0-14-10-22-24-26C-20-16-12-6-2 1Z', '#A9D2DE') + fil('M4-3L-20-24M1-2L-18-17M-2-1L-13-10', '#5E93AC', .6)
    o += pose('M27 0C21-5 8-7-4-5C-12-4-18-2-22-1V2C-14 5 0 7 12 5.4C20 4.6 25 3 27 0Z', '#2F6E99') + plat('M-21 1.4C-6 3 12 3 26.4.6C24 3.4 18 4.8 12 5.4C0 7-14 5-21 1.4Z', '#EEF3EF')
    return _g(o + pose('M9 1C5 8-2 13-13 16C-11 9-5 3 2 0Z', '#C9E4EA') + fil('M7 2L-10 14M4 2L-6 9', '#5E93AC', .6) + pose('M-9 3L-16 9L-15 2Z', '#A9D2DE'), x, y, k, r)
def canot_de_nuit(x, y, k=1.0):
    """Un canot de pêche, la nuit : le pêcheur à l'arrière avec sa rame, cinq passagers serrés. Des ombres, sans visage. L'eau en y = 0."""
    o = fil('M-33-17L-46 6', '#8A6238', 1.4) + pose('M-49 3L-44 5L-47 14C-51 13-52 8-49 3Z', '#8A6238')
    for a, h, c, chap in ((-29, 27, '#4A5A72', 1), (-14, 19, '#5B4A58', 0), (-3, 21, '#3F5563', 0), (8, 18, '#665040', 2), (18, 20, '#46566E', 0), (28, 18, '#55475E', 0)):
        o += pose(f'M{a-6}-8C{a-6.4} {-h+3} {a-4} {-h} {a} {-h}C{a+4} {-h} {a+6.4} {-h+3} {a+6}-8Z', c) + pose(f'M{a-3.4} {-h-3.6}A3.4 4 0 1 1 {a+3.4} {-h-3.6}A3.4 4 0 1 1 {a-3.4} {-h-3.6}Z', '#2A1C16')
        if chap == 1: o += pose(f'M{a-8} {-h-5}C{a-4} {-h-7} {a-3} {-h-11} {a} {-h-11}C{a+3} {-h-11} {a+4} {-h-7} {a+8} {-h-5}Z', '#A08A56')
        if chap == 2: o += pose(f'M{a-3.8} {-h-4}C{a-4} {-h-9} {a+4} {-h-9} {a+3.8} {-h-4}Z', '#8E3A3A')
    o += fil('M-34-20L-28-15', '#2A1C16', 2)
    return _g(o + pose('M-44-13C-20-8 20-8 47-18C43-6 36 0 29 2H-29C-38-1-42-6-44-13Z', '#24455C') + plat('M-43-10.6C-20-5.4 20-5.4 45.6-14.6L44.6-12C20-2.4-20-2.4-42-8Z', '#B08C3C'), x, y, k)
def registre(x, y, k=1.0):
    """Le registre de l'indemnité, ouvert sur une table : à gauche les propriétaires, à droite les anciens esclaves. 116 de large, le bas en y = 0."""
    t = lambda a, b, s, c, q, w=400, f='Lora': f'<text x="{a}" y="{b}" font-family="{f}" font-size="{s}" fill="{c}" text-anchor="middle" font-weight="{w}">{q}</text>'
    o = pose('M-60-52H60V3H-60Z', '#5A2E1E') + pose('M-57-54C-38-58-16-57 0-52V0C-16-5-38-6-57-2Z', '#FBF1D6') + pose('M57-54C38-58 16-57 0-52V0C16-5 38-6 57-2Z', '#F6E9C6') + plat('M0-52C-5-54-9-55-13-55.4V-4C-9-3.4-4-2 0 0C4-2 9-3.4 13-4V-55.4C9-55 5-54 0-52Z', '#8A6238', .16)
    o += ''.join(fil(f'M{s*52} {-b}Q{s*34} {-b-2} {s*16} {-b+1}', '#C9B88A', .4) for s in (-1, 1) for b in (16, 23, 30, 37))
    o += t(-32, -44, 5, '#4A2E1C', 'Aux propriétaires', 700) + t(-32, -25, 7.8, '#1F4E3A', '126 millions', 700) + t(-32, -17.6, 5, '#1F4E3A', 'de francs')
    return _g(o + t(33, -44, 5, '#4A2E1C', 'Aux anciens esclaves', 700) + t(33, -22, 13, '#A32A1C', 'rien', 700), x, y, k)
def encrier(x, y, k=1.0):
    """L'encrier et sa plume, le bas en y = 0."""
    return _g(plat('M-11 .6A11 1.4 0 1 0 11 .6A11 1.4 0 1 0-11 .6Z', '#10202A', .25) + fil('M2-12L17-40', '#CFC6B0', 1) + pose('M8-24C8-36 16-48 27-54C28-42 22-30 10-22Z', '#F6F1E2') + fil('M9-23L25-51', '#B8AC8E', .6) + pose('M-9 0C-11-6-9-11-5-12V-15H5V-12C9-11 11-6 9 0Z', '#26344A') + plat('M-6-3C-7-6-6-9-4-10H-2C-4-8-5-5-4-2Z', '#7C90AE', .7), x, y, k)
def kio(x, y, k=1.0, inv=False):
    """Le kio, le héron vert, ramassé au bord de l'eau, le bec pointé. Les pattes en y = 0, sans œil."""
    o = fil('M-2-9L-3 0M3-9L4 0M-3 0L-7 1M-3 0L1 1M4 0L0 1M4 0L8 1', '#E0A030', 1.2) + pose('M-22-9C-16-20-4-25 8-23C13-21 13-13 7-9C-2-5-12-7-22-4L-25-5Z', '#3E6E68') + ''.join(fil(d, '#8FB5A6', .6) for d in ('M-18-9C-10-15-2-18 5-18', 'M-14-7C-6-11 1-13 7-13'))
    o += pose('M4-10C2-18 6-26 13-28L18-22C13-20 12-13 10-9Z', '#9A4E34') + fil('M8-11C8-17 11-22 15-24', '#F0E3C6', 1.3) + pose('M9-27C10-34 17-35 22-31L23-26C18-23 12-23 9-27Z', '#26403F') + pose('M10-30L1-33L10-27Z', '#26403F') + pose('M22-31L40-23L22-26.4Z', '#4A4640')
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
