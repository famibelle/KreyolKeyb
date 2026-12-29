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
    from commun import svg
    image = lambda d, c: svg('0 0 90 34', d, 'width:100%;height:34mm;display:block') if d.startswith('<') else decor(d, 'width:100%;height:34mm;display:block', c)      # un décor, ou un dessin
    o = rub(rubrique, titre, chapo, h=44, pos=pos)
    for i, (d, c, nom, ou, a, b, t) in enumerate(L):
        x, y = 12 + 96 * (i % 2), 66 + 89 * (i // 2)
        o += (f'<div class="b lieu" style="left:{x}mm;top:{y}mm;width:90mm;height:84mm">{image(d, c)}'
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

# ---------- mai : le maître du ka, l'atoumo, le chantier arrêté ; et trois encarts ----------
BRONZE, BRONZE2, BRONZE3 = '#7A5A36', '#5C4226', '#A17B4C'
def statue_ka(x, y, k=1.0):
    """Une statue de bronze : un tambouyé à califourchon sur son ka, sur un socle. Aucun visage, ce n'est pas un portrait."""
    o = plat('M-34 1A34 4 0 1 0 34 1A34 4 0 1 0-34 1Z', '#10202A', .28) + pose('M-29-9H29V0H-29Z', '#B9AE9A') + pose('M-25-22H25V-9H-25Z', '#D3CAB8') + plat('M-13-19.4H13V-11.6H-13Z', '#7A6E5C')
    o += pose('M-22-37C-22-41-20-43-17-43.6L17-46V-24.6L-17-26C-20-27-22-31-22-35Z', BRONZE2) + pose('M17-46A4.6 10.8 0 1 1 17-24.4A4.6 10.8 0 1 1 17-46Z', BRONZE3) + fil('M-14-43.4V-26.2M4-44.6V-25.4', BRONZE3, 1.3)       # le ka couché
    o += pose('M-15-47C-9-52 3-51 8-46C13-42 12-33 10-27L13-23.4C14-21.8 3-21.8 3.4-23.6L3-38C-4-37-12-38-15-41Z', BRONZE)                                      # la cuisse, le pied
    o += pose('M-14-44C-17-56-15-68-9-74C-4-78 4-77 7-72C10-64 7-52 4-44Q-5-40-14-44Z', BRONZE) + pose('M-3.6-83H4V-73Q0-70.6-3.6-73Z', BRONZE2)
    o += pose('M-7.4-88A8 9 0 1 1 8.6-88A8 9 0 1 1-7.4-88Z', BRONZE) + pose('M-8.6-90C-8.4-101 9.6-101 9.8-90C4-93-3-93-8.6-90Z', BRONZE2)
    o += fil('M5-70L16-58L20-44', BRONZE2, 5.2) + fil('M5-70L16-58L20-44', BRONZE, 3.8) + fil('M-8-70L-1-57L14-49', BRONZE2, 5.4) + fil('M-8-70L-1-57L14-49', BRONZE3, 3.8)
    return _g(o, x, y, k)
def gratte_koui(x, y, k=1.0):
    """La sauterelle « gratte-coui », de côté sur sa brindille : ailes brunes, longues antennes, sans œil."""
    o = fil('M-34 6Q0 2 36 7', '#6B4526', 2.6) + pose('M30 6C36-2 44-3 48 0C44 6 37 9 30 6Z', '#7FA04E')
    o += fil('M-15-3C-23-20-24-20-26 5M-6-2L-10 5M8-2L11 5M14-3L19 5', '#8A5A2E', 1.5)
    o += pose('M20-5C22-12 14-15 6-14L-24-5C-28-3-26 0-22 0L12 1C18 1 20-1 20-5Z', '#A5743C') + pose('M6-14L-25-5.6C-15-1 0-2 10-5Z', '#C39255') + ''.join(fil(f'M{a}-{b}l-6 4', '#8A5A2E', .6) for a, b in ((3, 11), (-3, 9), (-9, 7.4)))
    o += pose('M14-3C12-9 15-13 20-12C25-11 26-5 23-2C20 0 16 0 14-3Z', '#8F6231') + fil('M21-11C26-22 34-26 44-24M20-12C22-24 28-31 38-33', '#5A3C20', .7)
    return _g(o, x, y, k) + ''.join(fil(f'M{x-18*k-i*4*k:.1f} {y-14*k-i*3*k:.1f}q{-4*k:.1f} {-4*k:.1f} {-1*k:.1f} {-10*k:.1f}', '#FFFDF5', 1, .9) for i in range(3))
def fleur_atoumo(x, y, k=1.0):
    """Une grappe d'atoumo, qui pend : boutons de porcelaine au bout rose, deux fleurs ouvertes au cœur jaune et rouge."""
    o = fil('M-14-26C-4-30 4-24 4-14Q5 4 1 20', '#6E8F43', 1.8)
    for a, b, r in ((8, -14, -22), (-2, -9, 24), (9, -4, -22), (-3, 1, 24), (7, 7, -20), (-3, 11, 20), (4, 16, -10), (0, 20, 6)):
        o += f'<g transform="translate({a} {b}) rotate({r})">' + pose('M0-3C3.4-2 4 4 0 8.4C-4 4-3.4-2 0-3Z', '#FFFAF2') + plat('M-2.2 4.4Q0 5.4 2.2 4.4Q1.4 7 0 8.4Q-1.4 7-2.2 4.4Z', '#E58AA0') + '</g>'
    for a, b, r in ((15, -9, -46), (-10, -3, 52)):
        o += f'<g transform="translate({a} {b}) rotate({r})">' + pose('M0-6C5-5 8 3 5 9C2 12-2 12-5 9C-8 3-5-5 0-6Z', '#F6C833') + ''.join(fil(f'M{c}-2L{c*1.6:.1f} 8', '#C9342B', .9) for c in (-2.4, 0, 2.4)) + pose('M-5-6C-2-9 2-9 5-6Q0-2-5-6Z', '#FFFAF2') + '</g>'
    return _g(o, x, y, k)
def touffe_atoumo(x, y, k=1.0):
    """La touffe : de longues tiges arquées, des feuilles en fer de lance sur deux rangs, quelques grappes."""
    o = ''
    for i, (dx, h) in enumerate(((-30, 40), (30, 40), (-18, 52), (19, 53), (-7, 58), (8, 57))):
        o += fil(f'M{dx*.12:.1f} 0Q{dx*.3:.1f} {-h*.7:.1f} {dx} {-h}', '#4F7434', 1.5)
        for j in range(5):
            t = .3 + j*.17; px = 2*(1-t)*t*dx*.3 + t*t*dx + (1-t)**2*dx*.12; py = -2*(1-t)*t*h*.7 - t*t*h
            for s in (-1, 1):
                r = s*(58 - j*7) + dx*.8
                o += f'<g transform="translate({px:.1f} {py:.1f}) rotate({r:.0f})">' + pose('M0 0C-3.6-5-3-14 0-20C3-14 3.6-5 0 0Z', ('#6E9A45', '#5C8638', '#7DAA52')[(i+j) % 3]) + fil('M0-1V-18', '#A9C97C', .5) + '</g>'
    return _g(plat('M-26 1A26 3 0 1 0 26 1A26 3 0 1 0-26 1Z', '#10202A', .22) + o + fleur_atoumo(-33, -31, .42) + fleur_atoumo(31, -30, .42), x, y, k)
def nid_poulbwa(x, y, k=1.0, h=60):
    """Le nid des poux-de-bois : une boule brune collée au tronc, et ses galeries de terre qui descendent."""
    o = pose(f'M-7 0C-5 {-h*.4:.0f}-6 {-h*.8:.0f}-5 {-h}H5C6 {-h*.8:.0f} 5 {-h*.4:.0f} 8 0Z', '#A98256') + ''.join(fil(f'M{a} {-b}v-7', '#8A6540', .6) for a, b in ((-3, 6), (3, 14), (-2, 22), (3, 46), (-3, 50)))
    o += fil('M2-26C-1-20 5-14 2-8S5-3 4 0M-2-24Q-5-14-2-6', '#5A3A22', 1.5)
    o += pose('M-13-36C-14-46-6-52 2-51C12-50 16-42 14-34C12-26 5-22-1-23C-8-24-13-29-13-36Z', '#6B4628') + ''.join(plat(f'M{a} {-b}q2.4-2.4 5-.4q-2 2.8-5 .4Z', '#55361E', .8) for a, b in ((-9, 40), (-2, 45), (5, 40), (-5, 33), (3, 30), (8, 34), (-1, 37)))
    return _g(o, x, y, k)
def chantier(x, y, k=1.0):
    """Le chantier arrêté : un mur à demi monté, l'échafaudage vide, la brouette, la pelle, les chapeaux posés."""
    o = ''
    for j in range(6):
        for i in range(12 - (j > 2)*3 - (j > 4)*2):
            a = -52 + i*9 + (4.5 if j % 2 else 0); o += pose(f'M{a}-{(j+1)*6}h8.4v5.4h-8.4Z', ('#D9CDB4', '#CBBD9F', '#E3D8C2')[(i*2+j) % 3])
    for a in (-46, -8, 30): o += pose(f'M{a}-56h2.6V0h-2.6Z', '#A9713A')
    o += pose('M-52-42H38v3H-52Z', '#8A5A34') + fil('M-45-3L-7-40M-7-3L31-40', '#8A5A34', 1.4)
    for a, b in ((-34, -44), (-18, -44), (18, -44)):
        o += pose(f'M{a-8} {b}Q{a} {b+3.6} {a+8} {b}Q{a} {b-3.4} {a-8} {b}Z', '#E3C68A') + pose(f'M{a-4.4} {b-.6}C{a-4} {b-8} {a+4} {b-8} {a+4.4} {b-.6}Z', '#D9B878') + fil(f'M{a-4.3} {b-1.8}Q{a} {b} {a+4.3} {b-1.8}', '#5A3218', 1)
    o += pose('M58-15H82L76-5H64Z', '#7C8B94') + fil('M80-14L98-19M75-5L78 0', '#5C6A72', 1.8) + pose('M59.4-1A4.6 4.6 0 1 1 68.6-1A4.6 4.6 0 1 1 59.4-1Z', '#3A3F44') + plat('M61.6-1A2.4 2.4 0 1 1 66.4-1A2.4 2.4 0 1 1 61.6-1Z', '#A9B4BA')
    o += f'<g transform="translate(49 0) rotate(9)">' + fil('M0-12V-46', '#A9713A', 1.8) + pose('M-4.6-14H4.6V-5Q0 2-4.6-5Z', '#7C8B94') + fil('M-3-46H3', '#A9713A', 2) + '</g>'
    return _g(plat('M-58 1A80 4 0 1 0 102 1A80 4 0 1 0-58 1Z', '#10202A', .2) + o, x, y, k)
def abeille(x, y, k=1.0, r=0):
    o = pose('M-1-3C-6-12-14-12-13-7C-12-3-6-2-1-3Z', '#EAF2F4') + pose('M2-3C1-13 9-15 10-10C10-6 6-3 2-3Z', '#EAF2F4')
    o += pose('M-11 0C-10-5-4-6 2-4.6C6-3.6 6 3.6 2 4.6C-4 6-10 5-11 0Z', '#D98E1F') + ''.join(fil(f'M{a}-4.6Q{a+1.4} 0 {a} 4.6', '#3E2A16', 1.7) for a in (-7.6, -4, -.4)) + pose('M3-3.6C7-5 11-3 11 0S7 5 3 3.6Z', '#5A3E1E') + fil('M9.6-3Q12-6 14-6', '#3E2A16', .8)
    return _g(o, x, y, k, r)
def essaim(x, y, k=1.0):
    """L'essaim en grappe sous sa branche, et des éclaireuses qui dansent autour."""
    o = pose('M-34-19Q0-26 36-18L36-14.6Q0-21-34-15.6Z', '#8A5A34') + pose('M26-18C32-27 42-27 45-23C41-17 33-15 26-18Z', '#7FA04E') + pose('M-30-17C-36-27-45-26-47-21C-43-16-36-14-30-17Z', '#6E8F43')
    o += pose('M-15-20C-19-8-14 10-1 17C12 11 18-7 14-20Q0-23-15-20Z', '#A8691C')
    for i in range(42):
        a = -12 + (i % 6)*4.6 + (i // 6 % 2)*2; b = -16 + (i // 6)*5 + (i*7 % 3); l = 15 - max(0, b)*.72
        if abs(a) < l - 2: o += f'<g transform="translate({a} {b}) rotate({(i*67 + i*i*13) % 180})">' + plat('M-2.8 0A2.8 1.7 0 1 1 2.8 0A2.8 1.7 0 1 1-2.8 0Z', ('#E0A030', '#C27F22', '#F0B84A')[i % 3]) + plat('M-.7-1.6h1.2v3.2h-1.2Z', '#4A3016') + '</g>'
    return _g(o + abeille(-27, 1, .46, -20) + abeille(27, 5, .46, 200) + abeille(-24, 16, .4, 30), x, y, k)

# ---------- juin : l'île d'avant, le vétiver, la bananeraie ; et trois encarts ----------
def ile_d_avant(w=186):
    """La Basse-Terre vue de la mer : les montagnes, les nuages, trois rivières qui descendent jusqu'à la plage."""
    o = plat('M-2-2H190V60H-2Z', '#CFE8EE') + pose('M60 14C62 6 74 4 80 9C86 2 104 3 108 11C117 8 126 14 122 19C100 24 76 24 60 19C56 18 57 15 60 14Z', '#FFFDF5')
    o += pose('M-2 48C14 40 26 30 40 28C54 20 70 10 84 12C92 10 100 14 108 21C122 22 136 34 150 36C164 40 178 46 190 50V62H-2Z', '#5C8650') + pose('M-2 54C18 46 34 38 50 40C66 32 78 28 92 33C108 32 124 40 142 44C160 46 176 52 190 54V62H-2Z', '#46713F')
    o += pose('M-2 58C20 52 44 50 62 52C84 47 112 48 132 53C152 52 172 56 190 57V64H-2Z', '#35592F')
    for d in ('M84 24C80 32 90 38 85 46Q82 54 86 63', 'M48 38Q42 46 48 52T44 63', 'M126 40Q133 47 127 54T132 63'): o += fil(d, '#EAF6F8', 2.6) + fil(d, '#6FC0D2', 1.1)
    return o + plat('M-2 61Q50 58 94 61T190 60V71H-2Z', '#E9D5A0')
def pirogue(x, y, k=1.0):
    """La grande pirogue creusée dans un gommier, tirée sur le sable, avec ses pagaies."""
    o = plat('M-44 2A46 3 0 1 0 48 2A46 3 0 1 0-44 2Z', '#10202A', .24) + pose('M-50-13C-36-7-20-6 0-6S36-7 52-15C50-4 40 2 26 2H-26C-40 2-48-4-50-13Z', '#8A5230') + pose('M-50-13C-36-7-20-6 0-6S36-7 52-15C40-10 20-3.4 0-3.4S-38-7-50-13Z', '#5E351C')
    o += fil('M-40-3Q0 1.4 42-4', '#B87B4C', .9) + ''.join(fil(f'M{a}-1L{a+18}-20', '#C79A5E', 1.5) + pose(f'M{a+16.4}-19C{a+17}-26 {a+23}-29 {a+25}-27C{a+25}-22 {a+22}-18 {a+18.6}-17.4Z', '#C79A5E') for a in (-16, 4))
    return _g(o, x, y, k)
def libellule(x, y, k=1.0, r=0):
    """La libellule vue du dessus : quatre ailes, un long corps rouge. Sans yeux dessinés."""
    o = ''.join(pose(d, '#DCEBF0') for d in ('M-1-6C-12-15-30-16-33-11C-32-6-14-3-1-4Z', 'M1-6C12-15 30-16 33-11C32-6 14-3 1-4Z', 'M-1-2C-12-1-28 5-28 9C-24 13-8 6-1 1Z', 'M1-2C12-1 28 5 28 9C24 13 8 6 1 1Z'))
    o += ''.join(fil(d, '#8FB0BC', .5) for d in ('M-3-5L-30-11', 'M3-5L30-11', 'M-3-1L-25 8', 'M3-1L25 8')) + ''.join(plat(f'M{a}-13.4h3v1.8h-3Z', '#7A2E2A') for a in (-29, 26))
    o += pose('M-1.7 1L-1.3 28Q0 31 1.3 28L1.7 1Z', '#C43A33') + ''.join(fil(f'M-1.5 {b}h3', '#8E2420', .6) for b in range(6, 28, 4)) + pose('M-3.6-8C-4 0-2.4 3 0 3S4 0 3.6-8Q0-11-3.6-8Z', '#A92F2A') + pose('M-4-11A4 3.4 0 1 1 4-11A4 3.4 0 1 1-4-11Z', '#8E2420')
    return _g(o, x, y, k, r)
def veti(x, y, k=1.0, prof=34):
    """Le vétiver en coupe : la touffe au-dessus, le sol, et les racines qui descendent tout droit. Le sol est en y = 0."""
    o = ''.join(fil(f'M{i*.8-6:.1f} 0Q{(i-7.5)*1.6:.1f} {-24-(i*7 % 9)} {(i-7.5)*3.4:.1f} {-30-(i*11 % 13)}', ('#6E8F43', '#86A857', '#557537')[i % 3], 1.5) for i in range(16))
    o += ''.join(fil(f'M{i*.9-5.4:.1f} 0C{(i-6)*1.7:.1f} {prof*.3:.0f} {(i-6)*1.1:.1f} {prof*.6:.0f} {(i-6)*1.9:.1f} {prof-(i*5 % 9)}', ('#E8CF9A', '#D9B878', '#F3E0B4')[i % 3], .9) for i in range(13))
    return _g(o, x, y, k)
def armoire(x, y, k=1.0):
    """L'armoire ouverte : trois étagères de linge plié, et un fagot de racines sur chacune."""
    o = plat('M-40 1A40 4 0 1 0 40 1A40 4 0 1 0-40 1Z', '#10202A', .24) + pose('M-24-66H24V0H-24Z', '#8A5230') + plat('M-21-62H21V-4H-21Z', '#4E2D18') + pose('M-27-70H27V-65H-27Z', '#A9683E')
    o += pose('M-24-65L-40-70V4L-24 0Z', '#A9683E') + pose('M24-65L40-70V4L24 0Z', '#A9683E') + fil('M-27-61L-37-64V-36L-27-34ZM-27-30L-37-31V-2L-27-4ZM27-61L37-64V-36L27-34ZM27-30L37-31V-2L27-4Z', '#7A4526', 1)
    for j, C in enumerate((('#FFFDF5', '#C8E3EA', '#FFFDF5'), ('#F2C9A0', '#FFFDF5', '#E9B8B0'), ('#FFFDF5', '#DCE8C8', '#FFFDF5'))):
        b = -43 + j*19.4; o += pose(f'M-21 {b}H21v1.8H-21Z', '#A9683E') + ''.join(pose(f'M-18 {b-4-4*i}Q-19.4 {b-2-4*i}-18 {b-.4-4*i}H3.6V{b-4-4*i}Z', c) for i, c in enumerate(C))
        o += ''.join(fil(f'M{7+(i % 2)} {b-1-i*1.1:.1f}Q13 {b-2.4-i*1.2:.1f} {19-(i % 3)} {b-.8-i*1.2:.1f}', ('#D9B878', '#C79A5E')[i % 2], 1) for i in range(5)) + fil(f'M12.8 {b-7.4}V{b-.6}', '#C41627', 1.3)
    return _g(o, x, y, k)
def sirik_rivye(x, y, k=1.0, petits=True):
    """Le cirique de rivière : carapace brune, pattes et pinces jaune orangé, ses petits tout près. Sans yeux."""
    def un(s):
        o = ''.join(fil(f'M{a*9} {b}L{a*19} {b-7+i*3}L{a*24} {b+5+i*2}', '#D98E2F', 2) for a in (-1, 1) for i, b in enumerate((-3, 1, 4)))
        o += ''.join(fil(f'M{a*10}-6L{a*18}-13', '#D98E2F', 3.4) + pose(f'M{a*15}-14C{a*14}-22 {a*22}-26 {a*27}-21L{a*21.6}-18.4L{a*27}-15C{a*24}-10 {a*17}-10 {a*15}-14Z', '#E8A23C') for a in (-1, 1))
        return o + pose('M-15-4C-14-12 14-12 15-4C15 5 7 9 0 9S-15 5-15-4Z', '#6B3F22') + fil('M-9-5Q0-1 9-5M-6 3Q0 5 6 3', '#8F5C36', 1)
    return _g(un(1) + (''.join(_g(un(1), a, b, .22) for a, b in ((-26, 14), (-12, 17), (4, 15), (19, 17))) if petits else ''), x, y, k)
def bananier(x, y, k=1.0, i=0):
    o = plat('M-9 .6A9 1.4 0 1 0 9 .6A9 1.4 0 1 0-9 .6Z', '#10202A', .22) + pose('M-2.6 0L-1.6-24H1.8L2.8 0Z', '#B0A25A') + fil('M-1.4-4V-20M1-3V-22', '#8A7C3C', .5)
    for r, l in ((-104, 19), (98, 19), (-66, 22), (62, 22), (-28, 23), (24, 24)):
        o += f'<g transform="translate(0 -23) rotate({r + (i*7 % 11) - 5})">' + pose(f'M0 0C-4.4-5-5 {-l+5}-1 {-l}C4 {-l+4} 5-6 0 0Z', ('#6FA04A', '#5C8C3C', '#83B45A')[(int(l)+i) % 3]) + fil(f'M0-1Q.6 {-l*.5:.0f}-.6 {-l+2}', '#B9D48C', .6) + '</g>'
    return _g(o + fil('M1-22Q6-20 6-15', '#8A9A4A', 1) + pose('M3.4-16H8.6L8-8.6Q6-6.6 4-8.6Z', '#A9BE4C') + pose('M5-7.4h2l-.4 3.4Q6-3 5.4-4Z', '#8E3A5A'), x, y, k)
def coupe_bananeraie():
    """De la bananeraie à la mer, en coupe : la pluie, la terre, la rivière, la mer. Les points orange suivent l'eau."""
    o = plat('M-2-2H190V82H-2Z', '#CFE4EA') + pose('M14 10C16 2 30 1 34 7C42 2 54 6 52 12Q33 14 14 10Z', '#8FA3AE') + ''.join(fil(f'M{20+i*5} 14l-1.4 5', '#4F8CA6', 1) for i in range(6))
    o += pose('M-2 38C26 32 60 36 88 44C104 48 112 54 122 60L190 66V82H-2Z', '#6E8F43') + pose('M-2 43C26 37 60 41 87 49C102 53 110 58 120 64L190 80V82H-2Z', '#8A5430') + plat('M-2 60C30 58 70 62 100 68L150 82H-2Z', '#6B3F22', .8)
    o += pose('M84 46C96 48 108 56 124 60L190 60V82H146C124 74 104 64 84 52Z', '#4FA3BC') + plat('M124 60L190 60V82H150C140 74 130 68 124 60Z', '#2E7F9B') + ''.join(fil(f'M{a} {b}q4-2 8 0t8 0', '#BFE3EA', .9) for a, b in ((138, 65), (164, 67), (152, 73), (170, 77)))
    o += ''.join(bananier(a, b, .62, i) for i, (a, b) in enumerate(((7, 38), (23, 37), (39, 37), (55, 38.6), (71, 41.6))))
    for a, b, r in ((9, 47, 1.3), (20, 51, 1.1), (30, 46, 1.4), (42, 52, 1.2), (50, 47, 1.3), (60, 55, 1.1), (68, 50, 1.3), (78, 54, 1.2), (88, 52, 1.1), (96, 55.6, 1.2), (106, 60, 1.1), (118, 64, 1.1), (131, 67, 1), (144, 70.6, 1), (158, 71, .9)): o += plat(f'M{a-r} {b}A{r} {r} 0 1 1 {a+r} {b}A{r} {r} 0 1 1 {a-r} {b}Z', '#FFB02E')
    return o
def kolwoch(x, y, k=1.0, r=0):
    """Le colle-roche : petit poisson trapu, la ventouse sous le ventre, plaqué à la roche. Tête vers le haut si r = -90. Sans œil."""
    o = pose('M-20 0L-30-6Q-27 0-30 5Z', '#B4863E') + pose('M-22-1.6C-10-7 6-9 15-6C21-4 22 2 18 4H-6L-22 2Z', '#8A6B3A') + pose('M-10-6L-4-12L8-11L6-7Z', '#C79A4E') + ''.join(plat(f'M{a}-7l3 0-1 10-3 0Z', '#5E4624', .7) for a in (-12, -5, 2, 9))
    o += pose('M4 3C6 8 14 8 15 3.4Z', '#E3C48A') + pose('M8-2C4-3 1 0 1 3C5 4 9 2 8-2Z', '#D3A85C') + fil('M20 1Q17.4 2.6 16 2', '#4A3518', .8)
    return _g(o, x, y, k, r)

# ---------- décembre 2026 : la mangrove (B1, n° 1), ajouté après parution ----------
def mang_wouj(x, y, k=1.0):
    """Le palétuvier rouge : un tronc court porté par des racines en arche, un houppier rond, des plantules qui pendent. L'eau en y = 0."""
    b, r = '#7A3F2A', '#93503A'; o = ''
    for i, (a, h) in enumerate(((-27, 15), (27, 16), (-19, 20), (20, 19), (-11, 23), (12, 24), (-4, 24), (5, 22))):
        o += fil(f'M{a*.06:.1f} {-h-5}C{a*.5:.1f} {-h-4} {a*.92:.1f} {-h*.7:.1f} {a} 1', (r, b)[i % 2], 2.5 if i < 6 else 2)
    o += fil('M-14-17Q-20-16-22 1M15-17Q21-15 23 1', r, 1.5)
    o += pose('M-3.4-22C-3-32-2.6-38-3-46H3C2.6-38 3-32 3.6-22Z', b) + fil('M0-40L-14-52M0-42L13-53', b, 2)
    o += pose('M-30-47C-37-54-31-64-22-63C-20-73-6-77 1-71C10-78 23-73 23-64C33-64 37-54 30-47C24-42 14-45 8-43C0-40-6-45-13-43C-20-41-26-43-30-47Z', '#3E7A3A')
    f = 'M0 0C-2.6-2-2.6-5.6 0-8C2.6-5.6 2.6-2 0 0Z'
    for i in range(64):
        t = i * 2.39996; q = math.sqrt((i + .5) / 64)
        o += _g(pose(f, ('#5E9A55', '#7DB36A', '#4C8649')[i % 3]), 28 * q * math.cos(t), -56 + 13 * q * math.sin(t), .85, (i * 47) % 360)
    return _g(o + ''.join(pose(f'M{a-.8} {-h}C{a-1.5} {-h+5} {a-.7} {-h+9} {a} {-h+11}C{a+.7} {-h+9} {a+1.5} {-h+5} {a+.8} {-h}Z', '#A7B04A') for a, h in ((-21, 44), (-9, 43), (11, 43), (22, 45))), x, y, k)
def filet_teint(x, y, l=44, h=26):
    """Un filet de pêche teint en brun-rouge, qui sèche entre deux piquets. Le sol en y = 0."""
    c = '#8E3F2C'; t = -h - 4
    dy = lambda a: 3.2 * math.sin(math.pi * a / l)
    o = pose(f'M-1 2L-.8 {t-3}H.8L1 2ZM{l-1} 2L{l-.8} {t-3}H{l+.8}L{l+1} 2Z', '#6B4526')
    n, m = 11, 6; P = lambda i, j: (i * l / n, t + dy(i * l / n) + j * (h - 3) / m)
    for i in range(n):
        for j in range(m):
            (a, b), (e, g), (u, v), (w, z) = P(i + .5, j), P(i + 1, j + .5), P(i + .5, j + 1), P(i, j + .5)
            o += f'<path d="M{a:.1f} {b:.1f}L{e:.1f} {g:.1f}L{u:.1f} {v:.1f}L{w:.1f} {z:.1f}Z" fill="{c}" fill-opacity=".16" stroke="{c}" stroke-width=".55"/>'
    o += fil('M' + 'L'.join(f'{i*l/n:.1f} {t+dy(i*l/n):.1f}' for i in range(n + 1)), '#5C3820', 1.1)
    return _g(o + ''.join(f'<circle cx="{i*l/n:.1f}" cy="{t+dy(i*l/n):.1f}" r="1.3" fill="#E9CF9A"/>' for i in range(1, n, 2)), x, y)
def grandes_marches():
    """Petit-Canal : le grand escalier de pierre qui descend, et à son pied la flamme. Dessin de 90 x 34, sans personnage."""
    o = '<rect width="90" height="34" fill="#BFE0E6"/><path d="M0 20Q24 10 45 9T90 18V34H0Z" fill="#6E8F43"/><path d="M0 26Q14 21 27 23V34H0ZM90 25Q76 20 63 22V34H90Z" fill="#4F7A38"/>'
    for i in range(12):
        a = 7 + i * 1.25; y = 5.5 + i * 2.1
        o += f'<path d="M{45-a:.1f} {y:.1f}H{45+a:.1f}L{45+a+1.2:.1f} {y+2.1:.1f}H{45-a-1.2:.1f}Z" fill="{("#D9CDB2", "#C6B896")[i % 2]}"/><path d="M{45-a-1.2:.1f} {y+2.1:.1f}H{45+a+1.2:.1f}" stroke="#8C7F66" stroke-width=".45"/>'
    o += '<path d="M0 30.6H90V34H0Z" fill="#B7A57F"/>'
    o += pose('M64 33L65 26H75L76 33Z', '#8C867C') + plat('M65 26H75V27.4H65Z', '#6F6A62')
    return o + plat('M62 21A8 8 0 1 0 78 21A8 8 0 1 0 62 21Z', '#FFD774', .4) + pose('M67 26C65.4 22 69 20.6 68.8 16C72.4 18.6 75 22 73 26Z', '#F28A2E') + plat('M68.8 26C68 23.6 70 22.6 70 20.6C71.8 22.4 72.4 24.4 71.4 26Z', '#FFE27A')
def prison_figuier():
    """Petit-Canal : le mur en ruine de l'ancienne prison, et le figuier maudit qui l'enserre. Dessin de 90 x 34."""
    r, q = '#8A6B4C', '#A58561'
    o = '<rect width="90" height="34" fill="#CFE3D2"/><path d="M0 17Q18 9 40 14T90 11V34H0Z" fill="#7F9E4E"/><path d="M0 29Q45 26 90 29V34H0Z" fill="#5E7F3A"/>'
    o += pose('M14 30V13L20 11L25 13.5L33 11H58L63 13L70 11.6L76 15V30Z', '#B9AD97')
    o += ''.join(f'<path d="M{a} {b}h5" stroke="#8C7F66" stroke-width=".4"/>' for a, b in ((17, 16), (25, 19), (18, 23), (28, 26), (62, 17), (68, 21), (63, 26), (70, 27), (31, 15), (56, 28)))
    for a in (20, 64): o += plat(f'M{a} 25V19.6Q{a+3} 16.4 {a+6} 19.6V25Z', '#3A332A') + ''.join(fil(f'M{a+b} 24.8V18.6', '#8C7F66', .5) for b in (1.6, 3, 4.4))
    o += plat('M39 30V20Q44 14.6 49 20V30Z', '#2E2820')
    for d, c, w in (('M43 8C40 15 35 17 33 22S30 28 26 31', r, 2.2), ('M46 8C50 15 54 17 55 22S59 28 63 31', r, 2.2), ('M42 8C36 13 29 14 27 19S21 26 15 31', q, 1.5), ('M47 8C55 13 61 14 62 19S69 26 74 31', q, 1.5), ('M44 8C41 14 39 20 38 31', q, 1.9), ('M45 8C49 14 50 21 51 31', q, 1.9), ('M34 19Q38 21 39 25M54 19Q51 22 50.5 26M28 18Q31 21 32 25M61 18Q58 21 57 25', q, .9)): o += fil(d, c, w)
    o += pose('M40 13L42 2H47L49 13Q45 9.6 40 13Z', r) + pose('M16 5C14-3 26-8 34-5C42-10 56-9 60-4C70-6 78 0 74 6C70 11 61 9 56 7C50 10 40 10 34 7C27 11 18 10 16 5Z', '#3E7A3A')
    f = 'M0 0C-2-1.4-2-4 0-5.6C2-4 2-1.4 0 0Z'
    return o + ''.join(_g(pose(f, ('#5E9A55', '#7DB36A', '#4C8649')[i % 3]), 20 + (i * 37) % 52, 4.4 + (i * 7) % 4, .7, (i * 47) % 360) for i in range(26))

# ---------- les animaux de la mangrove (B1 n° 1) ----------
def krab_a_bab(x, y, k=1.0, c='#6E7FA0', pat='#B5562E'):
    """Le crabe à barbe (Ucides cordatus) : dos bombé, huit pattes rousses frangées de longs poils, deux pinces inégales. Le sol en y = 0, sans œil."""
    from une import eclaircir
    o = plat('M-40 .6A40 2.6 0 1 0 40 .6A40 2.6 0 1 0-40 .6Z', '#10202A', .24)
    for s in (-1, 1):
        for i, (a, h, b) in enumerate(((13, 21, 25), (15, 19, 31), (16, 16, 37))):
            m = a + (b - a) * .55
            o += fil(f'M{s*a} {-10-i}L{s*m:.1f} {-h}L{s*b} 0', pat, 3.2 - i * .3)
            for j in range(9):      # la barbe : des soies pendues sous chaque patte
                t = j / 8; u = m + (b - m) * t * .9; v = -h + h * t * .9
                o += fil(f'M{s*u:.1f} {v:.1f}q{-s*1.4:.1f} 1.6 {-s*2.6:.1f} {min(4.6, -v+.6):.1f}', '#4A2E1C', .55)
    for s, g in ((-1, 1.0), (1, .74)):      # deux pinces, l'une plus forte
        o += fil(f'M{s*15}-13Q{s*24}-14 {s*24}-22', pat, 4.4) + f'<g transform="translate({s*24} -23) scale({s*g} {g})">' + pose('M-5 3C-9-5-6-15 2-18C-1-13 0-10 3-8C4-12 7-14 10-14C12-6 7 4 1 5Z', eclaircir(pat, .18)) + fil('M1-14Q-3-8-1-1', eclaircir(pat, .5), .9) + '</g>'
    o += pose('M-20-12C-19-24-9-28 0-28S19-24 20-12C17-4 9-2 0-2S-17-4-20-12Z', c)
    o += plat('M-16-15C-13-23-6-25.6 1-25.6C-6-22-10-17-11-10Z', eclaircir(c, .4), .7) + fil('M-7-22Q-3-16-6-9M7-22Q3-16 6-9M-4.6-15H4.6', eclaircir(c, -.3), 1)
    return _g(o, x, y, k)
def aigrette(x, y, k=1.0, inv=False):
    """L'aigrette blanche : long cou en S, bec fin, pattes noires. Les pattes en y = 0, sans œil."""
    o = fil('M-1-17L-2 0h4M3-17L5 0h4', '#33302B', 1.1) + pose('M-18-14C-13-23-3-28 5-27C10-25 10-19 5-15C-3-12-11-13-18-14Z', '#FFFEF8')
    o += pose('M2-25C8-30 9-34 5-39C1-45 5-51 11-51C15-51 16-47.6 13-46.6C9-46.6 7-44 9.6-40C14-33 12-26 7-20Z', '#FFFEF8') + pose('M13.4-50L27-47.4L13.2-47Z', '#3A3530') + fil('M-13-15.6Q-4-17 3-23', '#D8D2C0', .8)
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def zuit(x, y, k=1.0, r=0):
    """Une huître de palétuvier, collée à sa racine : une coquille plissée, plus claire au bord."""
    return _g(pose('M0-7C5-7 7-2 5.6 3C4.4 7 1 9-2 7.4C-6 5-7-1-4.6-4.6C-3.4-6.4-2-7 0-7Z', '#B9B2A2') + plat('M0-4.6C3-4.4 4.4-1 3.4 2.4C2.4 5-.6 5.6-2.4 4C-4.4 1.6-4-2.6-2.4-4C-1.6-4.6-1-4.7 0-4.6Z', '#DAD5C6') + fil('M-3.6-3.4Q-5.6.6-3 5M3.4-4Q5.6-.4 4 3.6M-.4-2.6L.4 2.8', '#8E8674', .5), x, y, k, r)
def vie_mangrove(reperes=()):
    """La mangrove en coupe, 186 x 100 : la vase à gauche, l'eau à droite, les racines et ceux qui y vivent. [reperes] : (numéro, x, y)."""
    from pwason import poisson
    o = '<rect width="186" height="100" fill="#CFE3DF"/>' + plat('M0 40C22 30 40 36 60 32S104 28 126 34S166 28 186 34V62H0Z', '#8DB59B') + plat('M0 48C30 42 62 46 92 43S150 42 186 46V64H0Z', '#5F9478')
    o += '<rect x="0" y="58" width="186" height="42" fill="#3D93A8"/>' + plat('M58 58H186V63Q160 60 132 63T58 62Z', '#8CC7CF', .7) + plat('M40 100Q80 88 120 92T186 88V100Z', '#8A6A48') + plat('M66 72Q110 68 186 73V80Q120 75 66 79Z', '#5FAFC0', .35)
    o += pose('M-3 55Q20 51 42 56Q58 60 64 74T80 103H-3Z', '#7A5A3E') + plat('M-3 60Q22 56 40 61Q52 66 57 80T68 103H-3Z', '#654930', .75)
    r = ('#93503A', '#7A3F2A')      # le palétuvier : le tronc au milieu, les racines en arche jusque sous l'eau
    for i, (a, h, b) in enumerate(((78, 30, 94), (147, 30, 93), (88, 32, 92), (139, 32, 93), (98, 34, 92), (131, 34, 93), (108, 36, 92), (121, 36, 93))):
        d = a - 115; o += fil(f'M{115+d*.08:.1f} {h-4}C{115+d*.55:.1f} {h-3} {115+d*.95:.1f} {h+16} {a} {b}', r[i % 2], 3.4 if i < 6 else 2.8)
    o += pose('M110 34C111 22 111 12 110-3H121C120 12 120 22 121 34Z', r[1]) + fil('M112 10L82 2M119 12L160 9', r[1], 3.4)
    for i in range(110):
        a = (i * 61.8) % 190 - 2; h = 9 + 5 * math.sin(a / 13) + 3 * math.sin(a / 5.3)
        if 104 < a < 126: h -= 4
        o += _g(pose('M0 0C-3.4-2.6-3.4-7.4 0-10.6C3.4-7.4 3.4-2.6 0 0Z', ('#3E7A3A', '#5E9A55', '#4C8649', '#2F6636')[i % 4]), a, h - (i % 5) * 3.2, 1.05, (i * 47) % 360)
    o += ''.join(zuit(a, b, c, d) for a, b, c, d in ((84.6, 58, .62, 12), (82.4, 65, .7, -10), (87, 68.6, .56, 20), (81, 72.6, .6, 4), (92.6, 61, .56, 0), (93, 68, .6, -14)))
    o += ''.join(poisson(a, b, c, q, 11, '#F3E3B8', raies=e, inv=f) for a, b, c, q, e, f in ((111, 73, .19, '#E3B23A', 1, False), (118, 80, .17, '#E3B23A', 1, False), (126, 72, .16, '#C65B4A', 0, True), (108, 84, .15, '#C65B4A', 0, False), (136, 80, .17, '#E3B23A', 1, True)))
    o += pose('M156 62Q170 57 189 60V103H168Q158 82 150 74Q148 66 156 62Z', '#7A5A3E')
    o += aigrette(171, 62, .74, True) + krab_a_bab(23, 62, .56) + plat('M46 65.4Q46 62 50.6 62T55.4 65.4Q55 67.6 50.6 67.6T46 65.4Z', '#3A2718')
    return o + ''.join(f'<circle cx="{a}" cy="{b}" r="4.6" fill="#C41627" stroke="#FFFDF5" stroke-width=".7"/><text x="{a}" y="{b+2}" text-anchor="middle" font-family="Source Sans 3" font-weight="700" font-size="5.8" fill="#fff">{n}</text>' for n, a, b in reperes)
