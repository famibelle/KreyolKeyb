"""« Mémoire du pays » et « Le saviez-vous ? » : les deux rubriques communes aux trois séries, depuis janvier 2027.

    import memoire; memoire.brancher()      # les styles
    pages.append(memoire.page(...))         # la page
    pages[i] += memoire.saviez(...)         # l'encart, posé là où une page a de la place

Le sujet change de nature d'une série à l'autre : une plante, un savoir, un lieu, un signe, une croyance.
Chaque fait a sa source dans LIEUX.md. Une croyance s'imprime comme une croyance ; aucune dose, aucune recette de remède.
Pas d'yeux sur les animaux (règle du propriétaire)."""
import math
from pwason import pose, plat, fil, _g

CSS = '''
.sv{position:absolute;overflow:hidden;background:var(--or);box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.25)}.sv svg{position:absolute;left:0;top:0;height:100%}
.sv>div{position:absolute;box-sizing:border-box;padding:3.2mm 4mm 2mm 4.4mm;top:0;right:0;bottom:0}.sv h2{margin:0 0 1mm;font:700 15pt/1.1 Lora;color:var(--acc)}.sv p{margin:0 0 1.1mm;line-height:1.24}
.mem .voc td{padding:.8mm 0}.trou{display:inline-block;width:19mm;border-bottom:.35mm solid #3E2910}'''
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
        + ''.join(f'<div class="nappe" style="left:{x}mm;top:{y}mm;width:{l}mm">{KR(a)}{b}</div>' for a, b, x, y, l in etiquettes)
        + boite(12, 154, 116, 66, f'<h2>{recit[0]}</h2>{recit[1]}', 'clair', f'font-size:{corps};line-height:1.26')
        + boite(134, 154, 64, 66, '<h2>Les mots</h2><table class="voc">' + ''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a, b in mots) + '</table>', 'jaune mem', 'font-size:11.4pt')
        + boite(12, 228, 90, 48, f'<h2>{coin[0]}</h2>{coin[1]}', 'jaune', 'font-size:12pt;line-height:1.25')
        + boite(108, 228, 90, 48, f'<h2><span class="cr">✎</span> {exo[0]}</h2>{exo[1]}', 'exo', 'font-size:12pt;line-height:1.22;padding-top:5.4mm')
        + f'<div class="b" style="left:12mm;top:278.4mm;width:126mm;font-size:9.6pt;line-height:1.2;color:#4A4234"><b>Solutions :</b> {solution}</div>')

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
