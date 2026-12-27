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
