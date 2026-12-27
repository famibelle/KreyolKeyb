"""L'eau, en papier découpé : seau, robinet, fontaine, cuvette, linge, et les animaux de la rivière.

Repère : l'objet est posé à y = 0, au milieu. Pas d'yeux sur les animaux (règle du propriétaire).
"""
import math, random
from personnages import pose, plat, fil, ombre
from une import eclaircir
from kako import _g
EAU, EAU2, FER, LAITON, TERRE, BOIS = '#4FB3C9', '#A9E0EA', '#8FA3AE', '#D9A32E', '#C4622D', '#A9743A'
def _sol(r, h=3): return plat(f'M{-r} 0A{r} {h} 0 1 0 {r} 0A{r} {h} 0 1 0-{r} 0Z', '#10202A', .2)
def _ell(x, y, rx, ry, c, o=1): return f'<ellipse cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" fill="{c}"' + (f' opacity="{o}"/>' if o != 1 else '/>')
def _bulles(L): return ''.join(f'<circle cx="{a}" cy="{b}" r="{r}" fill="#FFFFFF" stroke="#BFDDE6" stroke-width=".5"/><circle cx="{a-r*.3:.1f}" cy="{b-r*.3:.1f}" r="{r*.25:.1f}" fill="#E4F4F8"/>' for a, b, r in L)

def gout(x, y, k=1.0, c=EAU):
    """Une goutte : la pointe en haut, 40 de haut."""
    return _g(pose('M0-40C5-28 15-20 15-11A15 14 0 0 1-15-11C-15-20-5-28 0-40Z', c) + plat('M-9-12C-9-17-6-21-4-24C-4-18-5-12-2-6C-6-6-9-8-9-12Z', '#FFFFFF', .55), x, y, k)
def so(x, y, k=1.0, plein=True, c='#4C8FB0'):
    """Le seau, 46 de large, 44 de haut, l'anse levée."""
    o = _sol(20) + fil('M-21-41C-20-66 20-66 21-41', '#5D6B73', 1.8) + pose('M-22-42H22L16 0Q0 3-16 0Z', c) + plat('M8-41H20L14.6-.6Q11 .4 6 1Z', eclaircir(c, -.3), .55) + _ell(0, -42, 22, 5, eclaircir(c, .45)) + _ell(0, -41.6, 20, 4, EAU if plein else eclaircir(c, -.4))
    if plein: o += plat('M-13-42.4Q-4-44.6 6-43', EAU2) + fil('M-13-42.2Q-5-44 4-42.8', '#FFFFFF', .8)
    o += fil('M-20.6-32Q0-28 20.4-32M-18-10Q0-6.6 17.8-10', eclaircir(c, .4), 1) + pose('M-5-64H5V-60H-5Z', BOIS)
    return _g(o, x, y, k)
def robine(x, y, k=1.0, coule='goutte', fuite=False):
    """Le robinet, en laiton ; le bec est à x = -20, y = 0. 70 de large."""
    o = pose('M40-34H46V-6H40Z', '#C9D2D6') + pose('M8-27H41V-13H8Z', LAITON) + pose('M14-27C2-31-12-28-18-20C-23-13-24-8-24-1H-10C-10-8-8-13 0-13H14Z', LAITON) + pose('M-26-3H-8V1H-26Z', '#B9831C')
    o += plat('M12-25C2-28-10-25-15-18C-17-15-18-12-18.6-9C-13-18-6-22 12-21.6Z', '#FFE39A', .8) + pose('M4-38H12V-26H4Z', '#B9831C') + pose('M-8-45C-8-49 6-47 8-45C10-47 24-49 24-45C24-41 10-42 8-41C6-42-8-41-8-45Z', '#C41627')
    if coule == 'goutte': o += gout(-17, 22, .42)
    elif coule: o = pose(f'M-22 0H-12L-13 {coule}H-21Z', EAU) + fil(f'M-19 1V{coule-2}', '#FFFFFF', 1, .8) + o
    if fuite: o += ''.join(fil(f'M{a} {b}q{c} {d} {e} {f}', EAU, 1.6) + gout(a+e, b+f+9, .2) for a, b, c, d, e, f in ((30, -13, 2, 6, 1, 12), (22, -13, -2, 7, -4, 15), (36, -28, 6, -6, 10, -2)))
    return _g(o, x, y, k)
def fontenn(x, y, k=1.0, coule=True):
    """La borne-fontaine de pierre, 60 de large, 92 de haut ; le bec est à gauche."""
    P = '#D8CDB6'; o = _sol(38, 4)
    o += pose('M-30-14H30L27 0H-27Z', '#B9AC92') + _ell(0, -14, 30, 5.4, '#E6DDC9') + _ell(0, -13.6, 26, 4, EAU)
    o += pose('M-13-80H13V-14Q0-10-13-14Z', P) + pose('M-18-86H18L14-79H-14Z', '#C4B89E') + pose('M-15-86C-15-96 15-96 15-86Z', P) + pose('M-3-99A3 3 0 0 1 3-99L2-93H-2Z', '#C4B89E')
    o += ''.join(fil(f'M-12.6 {a}H12.6', '#B5A88C', .7) for a in (-66, -52, -38, -24)) + plat('M7-79H12.6V-13L7-12Z', '#A89A7C', .35)
    o += (pose('M-23-45C-27-34-27-26-25.4-14H-21.4C-22.6-26-22-34-20.4-44Z', EAU) + fil('M-23.6-42C-25.6-32-25.2-24-23.8-15', '#FFFFFF', .9, .9) if coule else '') + pose('M-11-52C-18-53-24-50-25-44H-19C-18-47-15-48-11-47Z', '#5D6B73') + pose('M-14-54H-9V-45H-14Z', '#47545B')
    return _g(o, x, y, k)
def ja(x, y, k=1.0):
    """La jarre de terre cuite, 44 de large, 56 de haut."""
    o = _sol(18) + pose('M-10-52H10L9-45C20-42 24-30 21-18C19-8 14-2 11 0H-11C-14-2-19-8-21-18C-24-30-20-42-9-45Z', TERRE) + _ell(0, -52, 11, 2.8, eclaircir(TERRE, .3)) + _ell(0, -51.6, 8.6, 1.9, '#5A2A12')
    o += plat('M-15-34C-18-26-16-16-12-9C-13-20-12-30-9-39Z', '#E79A66', .7) + fil('M-20.6-30Q0-25 20.8-30M-21.4-22Q0-17 21.4-22', '#8E3F18', 1) + plat('M12-42C20-36 21-22 15-8C24-18 25-36 12-42Z', '#8E3F18', .5)
    return _g(o, x, y, k)
def barik(x, y, k=1.0):
    """Le tonneau qui garde l'eau de pluie, 48 de large, 62 de haut."""
    o = _sol(24) + pose('M-20-60H20C26-42 26-18 20 0H-20C-26-18-26-42-20-60Z', BOIS) + ''.join(fil(f'M{a}-59Q{a*1.28:.1f}-30 {a} -1', '#7A4E22', .9) for a in (-13, -6.5, 0, 6.5, 13)) + pose('M-22.6-49H22.6L23.6-43H-23.6Z', '#5D6B73') + pose('M-23.6-18H23.6L22.6-12H-22.6Z', '#5D6B73')
    o += _ell(0, -60, 20, 4.6, '#7A4E22') + _ell(0, -59.6, 17.6, 3.6, EAU) + fil('M-9-60Q0-61.6 8-60', '#FFFFFF', .8)
    return _g(o, x, y, k)
def boutey_dlo(x, y, k=1.0):
    o = _sol(11, 2.4) + pose('M-5-58H5V-48C10-44 11-38 11-32V-2Q11 0 9 0H-9Q-11 0-11-2V-32C-11-38-10-44-5-48Z', '#BFE6EE') + plat('M-10-34Q0-37 10-34V-2.4Q10-1 8.6-1H-8.6Q-10-1-10-2.4Z', EAU, .85) + pose('M-6-63H6V-56H-6Z', '#1F6FA0') + fil('M-7-42V-6', '#FFFFFF', 1.6, .8)
    return _g(o, x, y, k)
def ve(x, y, k=1.0):
    """Le verre d'eau, 30 de large, 42 de haut."""
    o = _sol(12, 2.4) + pose('M-15-42H15L11 0H-11Z', '#DDF1F5') + plat('M-13-31Q0-34 13-31L10.2-2H-10.2Z', EAU, .85) + _ell(0, -42, 15, 2.8, '#F4FCFE') + _ell(0, -31.4, 13, 2.2, EAU2) + fil('M-10-38L-7.6-6', '#FFFFFF', 1.6, .85)
    return _g(o, x, y, k)
def arozwa(x, y, k=1.0):
    """L'arrosoir, le bec à droite. 74 de large."""
    c = '#3F8A5C'; o = _sol(24) + fil('M-20-32C-42-34-40-4-20-6', eclaircir(c, -.25), 4) + pose('M16-14L44-40L48-36L18-4Z', c) + pose('M40-44L53-33L50-30L37-41Z', eclaircir(c, -.25)) + pose('M-22-36H20V0H-22Z', c) + fil('M-18-36C-14-52 12-52 16-36', eclaircir(c, -.25), 3.4) + _ell(-1, -36, 21, 3.6, eclaircir(c, .4)) + _ell(-1, -35.7, 17, 2.4, EAU) + plat('M9-34H19V-1H9Z', eclaircir(c, -.3), .4)
    o += ''.join(fil(f'M{48+a} {-33+b}q{3+a*.2:.1f} 6 {4+a*.3:.1f} {13+a}', EAU, 1.3) for a, b in ((-4, 3), (0, 0), (3, -3)))
    return _g(o, x, y, k)
def lapli(x, y, k=1.0, n=9):
    """Le nuage et sa pluie, 70 de large."""
    r = random.Random(4); o = ''.join(fil(f'M{-26+j*52/(n-1):.1f} {4+r.uniform(-1, 5):.1f}l-3 {r.uniform(9, 14):.1f}', EAU, 1.7) for j in range(n)) + ''.join(fil(f'M{-22+j*46/(n-1):.1f} {24+r.uniform(-1, 5):.1f}l-2.4 {r.uniform(6, 10):.1f}', EAU, 1.5) for j in range(n-1))
    return _g(o + pose('M-26 0C-38 0-38-17-26-18C-25-31-7-35 0-26C8-34 25-29 25-17C38-17 38 0 26 0Z', '#7F95A6') + plat('M-27-4C-32-6-32-13-25-14C-22-25-8-29-1-20C-9-20-15-14-14-9C-20-10-25-8-27-4Z', '#B4C3CE', .8), x, y, k)
# ---------- le linge
def _mousse(l, y): return _bulles([(a, y - (j % 3) * 1.6, 3.2 + (j * 5 % 4) * .7) for j, a in enumerate(range(-l, l + 1, 5))])
def kuvet(x, y, k=1.0, linge=True):
    """La cuvette de savon, 74 de large, 36 de haut."""
    o = _sol(30) + (pose('M-20-22C-22-30-17-37-9-35C-5-41 3-39 6-35C13-38 21-32 19-22Z', '#2E8FB3') + fil('M-13-24C-14-29-11-33-6-34M-3-24C-4-30 0-34 5-35M8-24C8-29 11-32 15-33', '#1C6787', 1) + pose('M17-29C24-30 31-26 33-16L26-15C25-21 21-24 16-24Z', '#2E8FB3') if linge else '') + _mousse(26, -24)
    o += pose('M-37-24H37L28-2Q0 3-28-2Z', '#E8EEF0') + pose('M-39-27H39V-23H-39Z', '#C9D6DB') + plat('M18-23H34L27-3Q21 0 14 0Z', '#9FB2BB', .55) + fil('M-31-12Q0-7 31-12', '#1F6FA0', 1.6)
    return _g(o, x, y, k)
def savon(x, y, k=1.0):
    o = _sol(20) + pose('M-20-6L-13-17H21L15-6Z', '#F0D79A') + pose('M-20-6H15V4H-20Z', '#D9B65E') + pose('M15-6L21-17V-7L15 4Z', '#B9933E') + fil('M-10-10H11M-8-13H13', '#C9A54E', 1) + _bulles([(-16, -22, 3.4), (-7, -27, 5), (6, -24, 3.6), (16, -28, 2.6), (1, -34, 2.4)])
    return _g(o, x, y, k)
def _hab(q, c):
    p = eclaircir(c, -.28)
    if q == 'chimiz': return pose('M-9 0L-19 6L-14 15L-10 12V34H10V12L14 15L19 6L9 0Q0 5-9 0Z', c) + fil('M0 4V33', p, .7) + ''.join(plat(f'M-.9 {a}h1.8v1.8h-1.8Z', '#FFFDF5') for a in (8, 15, 22, 29))
    if q == 'wob': return pose('M-7 0L-8 12L-18 40Q0 45 18 40L8 12L7 0Q0 6-7 0Z', c) + fil('M-8 13Q0 16 8 13M-5 17L-9 41M5 17L9 41', p, .8)
    if q == 'pantalon': return pose('M-10 0H10L13 42H3L0 14L-3 42H-13Z', c) + fil('M-10 4H10', p, .9)
    if q == 'dra': return pose('M-25 0Q0 4 25 0L24 36Q0 41-24 36Z', c) + ''.join(fil(f'M{a} 3Q{a+2} 20 {a} 37', p, .7, .7) for a in (-15, -5, 6, 16))
    if q == 'mouchwe': return pose('M-9 0Q0 2 9 0L9 17Q0 19-9 17Z', c) + fil('M-6.6 3.6V15M6.6 3.6V15M-7 4.4Q0 6 7 4.4M-7 13.6Q0 15 7 13.6', p, .6)
    return pose('M-13 0Q0 3 13 0V25Q0 28-13 25Z', c) + fil('M-13 19Q0 22 13 19M-13 21.6Q0 24.6 13 21.6', '#FFFDF5', 1)      # sèvyèt
def lenj(x, y, q, c, k=1.0, r=0): return _g(_hab(q, c) + ''.join(pose(f'M{a}-3H{a+2.2}V3H{a}Z', '#E3C48A') for a in (-7.6, 5.4)), x, y, k, r)
def kod_lenj(x0, x1, y, k=1.0, L=(), fleche=5):
    """La corde à linge, de x0 à x1. [L] : (position de 0 à 1, vêtement, couleur)."""
    o = fil(f'M{x0} {y}Q{(x0+x1)/2} {y+2*fleche} {x1} {y}', '#6B4A26', 1.1*k)
    for t, q, c in L: o += lenj(x0 + (x1-x0)*t, y + 4*fleche*t*(1-t), q, c, k, 0)
    return o
def pile(x, y, k=1.0):
    """Le linge plié, repassé."""
    return _g(_sol(22) + ''.join(pose(f'M-{20-j%2} {-5-7*j}Q-{22-j%2} {-1.5-7*j}-{20-j%2} {2-7*j-2}H{20-j%2}V{-6-7*j}H-{18-j%2}Z', c) + fil(f'M-{17} {-2.8-7*j}H{18}', eclaircir(c, -.2), .6) for j, c in enumerate(('#FFFDF5', '#C8E3EA', '#FFFDF5', '#F2C9A0', '#FFFDF5'))), x, y, k)
# ---------- les animaux de l'eau : pas d'yeux
def wasou(x, y, k=1.0, inv=False):
    """La grosse crevette des rivières, vue de côté : rayée, deux longues pinces. 120 de large."""
    C, N, J = '#B98A3C', '#3B2A18', '#E0BC6E'; o = _ell(0, 1, 42, 3, '#10202A', .2)
    for a, b in ((-2, -10), (5, -11), (12, -12)): o += fil(f'M{a} -9L{a-4} 0', '#8E6426', 1.5)                                   # pattes de marche
    o += ''.join(pose(f'M{a}-9Q{a-5}-4 {a-3} 0Q{a+2}-2 {a+4}-9Z', '#9A6E2C') for a in (-14, -21, -28))                          # pattes nageuses
    for dy, op in ((-3, '#8E6426'), (0, C)):                                                                                   # les deux pinces
        o += fil(f'M20 {-12+dy}L36 {-26+dy*2}L50 {-22+dy*3}', op, 2.6) + pose(f'M49 {-25+dy*3}C56 {-31+dy*3} 68 {-30+dy*3} 78 {-25+dy*3}C70 {-26+dy*3} 64 {-25+dy*3} 60 {-22.6+dy*3}C66 {-22+dy*3} 71 {-21+dy*3} 75 {-18+dy*3}C64 {-16+dy*3} 54 {-17+dy*3} 49 {-20+dy*3}Z', '#5E4522' if dy else '#3F5C6E')
    corps = 'M26-20C18-27 4-28-6-25C-20-24-32-19-40-10L-52-7L-50-3L-40-3C-32-9-24-9-12-8C2-6 16-6 24-12Z'
    o += pose('M-38-11L-56-15L-58-9L-46-6L-57-1L-52 3L-38-4Z', '#8E6426') + pose(corps, C) + plat('M24-20C14-25 2-26-8-23C2-22 14-20 25-16Z', J, .8)
    o += ''.join(fil(f'M{a} {b}Q{a-4} {(b+c)/2} {a-2} {c}', N, 1.2, .85) for a, b, c in ((-8, -24.4, -8.4), (-16, -23, -8.6), (-24, -20.6, -8.8), (-32, -16.4, -7)))
    o += fil('M20-17Q8-20-4-18M20-13Q8-13-4-13', N, 1.6, .8) + pose('M24-21L40-27L27-16Z', '#8E6426') + ''.join(fil(d, '#8E4A22', .8) for d in ('M27-18C46-36 62-46 84-46', 'M27-16C44-20 60-36 78-38', 'M27-17Q38-24 45-36'))
    return _g(o, x, y, k) if not inv else f'<g transform="translate({x} {y}) scale({-k} {k})">{o}</g>'
def rakoun(x, y, k=1.0, inv=False):
    """Le raton laveur, à quatre pattes, les mains devant lui. Le masque, sans yeux. 100 de large."""
    G, G2, N, B = '#8B8378', '#B0A89B', '#33302E', '#E9E2D3'; o = _ell(2, 1, 42, 3.4, '#10202A', .24)
    q = 'M-28-20C-42-26-56-20-60-8C-61-3-56 0-53-3C-48-12-38-14-27-11Z'; o += pose(q, G2) + ''.join(plat(d, N) for d in ('M-36-22.6C-40-23-43-22.4-45.6-21.4L-41-12.4C-38-12.6-36-12.6-33.6-12.2Z', 'M-50-18.8C-53-16.6-55.6-14-57.4-10.8L-51-6.8C-49.4-9-47.4-10.4-45.4-11.4Z', 'M-59.6-6.4C-60.4-3-57-.8-54-2.6L-53.2-4Z'))
    o += pose('M-22-10L-24-2H-13V-10Z', '#5F5950') + pose('M14-12L18-2H25L24-14Z', '#5F5950')
    o += pose('M-30-14C-31-30-18-40-2-39C12-39 24-34 27-24C27-15 20-9 12-8C2-5-14-5-22-7C-27-8-30-10-30-14Z', G) + plat('M-26-18C-24-32-10-38 4-37C-4-33-6-26-12-22C-17-18-22-17-26-18Z', G2, .75)
    o += ''.join(fil(f'M{a} {b}l-3 3.6', '#6B645A', .8, .7) for a, b in ((-18, -30), (-10, -33), (-2, -32), (6, -33), (-14, -24), (-5, -25), (4, -25), (-20, -18), (-10, -16), (0, -18), (10, -17)))
    o += pose('M-26-13C-26-20-16-23-10-17C-6-11-10-6-14-4L-10-2.4V0H-24C-26-3-26-8-26-13Z', '#7A7267') + pose('M20-20L25-3L33-2.4Q34 0 31 0H20L14-14Z', '#7A7267')
    o += pose('M22-42C19-48 21-53 26-52C30-50 31-46 30-42Z', G) + pose('M41-42C42-48 46-51 49-49C51-46 49-41 46-38Z', G) + plat('M24-43C22-47 24-50 26-49.4C28.4-47.6 28.6-45 28.2-42.6Z', B, .9)
    o += pose('M15-28C14-39 23-45 34-44C44-43 50-37 51-31C56-29 60-26 60-23.6C59-20 53-19 47-18C38-14 26-14 20-18C16-21 15-24 15-28Z', G2)
    o += plat('M20-32C26-37 36-38 47-34C51-32 52-29 50-27C45-24 40-26 36-27C30-22 22-22 18-24C17-28 18-30 20-32Z', N) + plat('M24-36C31-41 41-40 47-35.4C39-38 31-37.6 24-33Z', B) + plat('M38-23C44-26 52-27 59-24.6C58-21 50-20 42-18C38-18 37-21 38-23Z', B) + pose('M56-27.4C59-28.4 61.6-26 61-23.6C59-22 56-23.6 56-27.4Z', '#1F1B1A')
    o += fil('M50-22L60-19M49-20.6L58-15.4', '#F4EFE4', .5, .9)
    return _g(o, x, y, k) if not inv else f'<g transform="translate({x} {y}) scale({-k} {k})">{o}</g>'
def zangi(x, y, k=1.0, inv=False):
    """L'anguille, en vague. La tête à droite, sans œil. 130 de large."""
    d = lambda e: f'M-62 {2-e*.2:.1f}C-46-14-34-16-22-8C-10 0 4 6 18-2C30-9 44-14 60-8'
    haut = 'M-64 4C-48-15-34-18-21-10C-9-2 5 3 17-5C30-13 46-17 60-11C65-9 67-6 64-4C54-1 42-2 31 4C16 13-2 13-16 3C-28-5-40-6-64 4Z'
    o = pose('M-50-7C-40-19-28-20-19-13C-8-5 6 0 16-8L18-5C6 4-10 0-22-8C-34-15-44-9-50-7Z', '#4B5B34') + pose(haut, '#6E7A3E') + plat('M-52 0C-38-6-28-4-16 3C-2 13 16 13 31 4C42-2 54-1 63-4C54-3 42-5 30 0C15 7-3 7-16-1C-28-9-42-7-52 0Z', '#D9CE8A', .9) + plat('M-50-6C-36-15-28-12-18-6C-6 1 8 2 20-6C32-13 46-14 57-10C44-12 32-9 21-3C8 4-8 3-20-5C-30-11-38-11-50-6Z', '#8F9A55', .7)
    o += pose('M38-3C36 3 32 5 29 4C30 0 33-3 38-3Z', '#4B5B34') + fil('M57-5.6Q61-5 64.6-6', '#3A4526', .8)
    return _g(o, x, y, k) if not inv else f'<g transform="translate({x} {y}) scale({-k} {k})">{o}</g>'
# ---------- les plantes
def mango(x, y, k=1.0, c='#F2A81D', r=0, joue='#D9482E'):
    """Une mangue pendue par sa queue, 30 de haut."""
    return _g(fil('M0-2V-9', '#5E4A26', 1.4) + pose('M-1-3C8-5 16 4 15 15C14 25 5 31-3 28C-13 25-16 14-12 5C-10 0-6-2-1-3Z', c) + plat('M2-3C10-3 16 5 15 15C14 21 11 25 7 27C11 18 9 6 2-3Z', joue, .75) + plat('M-9 6C-12 12-11 19-8 23C-9 16-8 10-5 4Z', '#FFE7A0', .7), x, y, k, r)
def pye_mango(x, y, k=1.0):
    """Le manguier : une grande boule d'ombre, et ses fruits au bout de longues queues. 120 de haut."""
    r = random.Random(7); o = _ell(0, 1, 50, 4, '#10202A', .22) + pose('M-7-50C-6-28-9-10-15 0H14C9-10 6-28 8-50Z', '#7A4E26') + fil('M-3-46C-3-26-5-12-8-3M3-46C3-28 4-12 7-3', '#5A3618', 1) + pose('M-4-44L-24-66L-20-69L0-52Z', '#7A4E26') + pose('M3-44L24-68L28-65L8-44Z', '#7A4E26')
    B = ((-34, -62, 22), (34, -62, 22), (0, -56, 22), (-22, -84, 23), (22, -84, 23), (0, -96, 22), (-2, -74, 20)); C = ('#2F6539', '#34703F', '#3F7F47', '#3B7A44', '#478A4D', '#559A57', '#4F944F')
    for (a, b, R), c in zip(B, C):
        p = ' '.join(f'{"M" if j == 0 else "L"}{a + (R + (1.6 if j % 2 else -1.2))*math.cos(j*math.pi/11):.1f} {b + (R*.9 + (1.6 if j % 2 else -1.2))*math.sin(j*math.pi/11):.1f}' for j in range(22)); o += pose(p + 'Z', c)
        for _ in range(11):
            t, s = r.uniform(0, 6.28), r.uniform(.1, .78)*R; u, v = a + s*math.cos(t), b + s*.85*math.sin(t); o += plat(f'M{u:.1f} {v:.1f}q3.4 1 4.2 6q-4-.6-4.2-6Z', eclaircir(c, r.choice((.28, -.22))), .8)
    for a, b in ((-42, -50), (-28, -46), (-10, -42), (10, -40), (27, -46), (43, -49), (-16, -70), (16, -68), (36, -74), (-36, -76)): o += fil(f'M{a} {b-8}V{b}', '#8FA04A', .8) + mango(a, b, .24)
    return _g(o, x, y, k)
def branche_savon(x, y, k=1.0):
    """Le savonnier : une feuille composée, une grappe de fruits ronds et luisants, dont un ouvert sur sa graine noire. 110 de large."""
    o = fil('M-54-30Q-20-44 40-36', '#7A5A34', 3) + fil('M-44-33Q-18-62 34-68', '#6B8A45', 1.8)
    for j, t in enumerate((.12, .32, .52, .72, .9)):
        a, b = -44 + 78*t, -33 - 58*t + 22*t*t
        for s in (-1, 1): o += _g(pose('M0 0C6-5 16-6 27 0C16 5 6 4 0 0Z', ('#4B8A4C', '#5C9C55')[s > 0]) + fil('M2 0H23', '#A8CF8E', .6), a, b, 1 - .1*j, -20 + s*52)
    o += fil('M8-38Q16-24 14-12M14-22L0-8M14-20L30-9', '#7A5A34', 1.4)
    for a, b, c in ((-2, -4, '#C98A2E'), (14, -6, '#B9741F'), (30, -4, '#D59B3C'), (6, 9, '#D59B3C'), (22, 10, '#C98A2E')): o += pose(f'M{a-8.4} {b}A8.4 8.4 0 1 1 {a+8.4} {b}A8.4 8.4 0 1 1 {a-8.4} {b}Z', c) + plat(f'M{a-5} {b-3}a6 6 0 0 1 5-3.4a7 7 0 0 0-3.4 6Z', '#FFE9B0', .9)
    return _g(o + _g(pose('M-13-4C-13 6 3 8 5-2C1 1-9 1-13-4Z', '#B9741F') + plat('M-13-4C-9-8 1-7 5-2C1 1-9 1-13-4Z', '#F4DDA0'), 44, 14) + _g(pose('M-5 0A5 4.6 0 1 1 5 0A5 4.6 0 1 1-5 0Z', '#17130F') + plat('M-3-1.8q1.4-1.6 3.4-1.4q-1.8.6-2.4 2Z', '#fff', .8), 56, 20), x, y, k)
def bwomelya(x, y, k=1.0, fleur=True, dlo=True):
    """L'ananas-bois sur son tronc : une rosette de feuilles qui garde l'eau, et sa hampe rouge. 90 de large."""
    f = lambda r, l, c, w=8: _g(pose(f'M-{w*.5} 0C-{w*.7} {-l*.5} -{w*.3} {-l*.86} 0 {-l}C{w*.3} {-l*.86} {w*.7} {-l*.5} {w*.5} 0Z', c) + fil(f'M0-3V{-l*.88}', eclaircir(c, .4), .8), 0, 0, 1, r)
    o = ''.join(f(r, l, c) for r, l, c in ((-82, 38, '#2F6B3A'), (82, 38, '#2F6B3A'), (-62, 44, '#3B7A44'), (62, 44, '#3B7A44')))
    if fleur: o += fil('M0-8V-56', '#B5322B', 3) + ''.join(pose(f'M0 {b}C{s*4} {b-7} {s*12} {b-10} {s*15} {b-15}C{s*8} {b-15} {s*2} {b-10} 0 {b-5}Z', c) for b, s, c in ((-28, -1, '#C41627'), (-32, 1, '#D9372B'), (-38, -1, '#D9372B'), (-42, 1, '#C41627'), (-48, -1, '#E8562F'), (-51, 1, '#E8562F'))) + pose('M-3-52C-4-60 0-66 0-68C0-66 4-60 3-52Z', '#F2A81D')
    o += ''.join(f(r, l, c, 9) for r, l, c in ((-42, 44, '#4B8A4C'), (42, 44, '#4B8A4C'), (-22, 40, '#5C9C55'), (22, 40, '#5C9C55'))) + pose('M-13-15C-13-4-6 3 0 3S13-4 13-15Q0-10-13-15Z', '#3F7F47')
    if dlo: o += _ell(0, -14.6, 12.4, 3.6, EAU) + fil('M-7-15.2Q-1-17 5-15.6', '#fff', .9)
    return _g(o, x, y, k)
