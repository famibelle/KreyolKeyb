#!/usr/bin/env python3
"""La mer en papier découpé : poissons, crabe, langouste, chatrou, tortue, nasse, balance, raisinier du bord de mer.

Repère : le centre de la bête en (0, 0), la tête à droite ; les objets posés ont leur pied en (0, 0).
Aucun œil sur les bêtes (règle du propriétaire)."""
import math
from itertools import count
from personnages import pose, plat, fil
from nature import papier
from une import eclaircir
from kako import _g
_N = count()
ROUGE, OR_, BLEU, SABLE_, BOIS_ = '#D2493A', '#E3B23A', '#3F7FA6', '#E8D3A4', '#A9713A'

def poisson(x, y, k=1.0, c=ROUGE, haut=12.0, ventre='#F6C9A8', r=0, inv=False, queue=1.0, raies=0, bosse=0.):
    """Un poisson de 60 de long. [haut] : demi-hauteur du corps ; [bosse] : le front haut de la daurade ; [raies] : bandes sur le dos."""
    h = haut; n = f'pw{next(_N)}'; f = eclaircir(c, -.28)
    corps = f'M30 1C{27} {-h*.62-bosse:.1f} {15+bosse*.6:.1f} {-h-bosse*.7:.1f} 3 {-h:.1f}C-8 {-h:.1f}-18 {-h*.5:.1f}-24-2.4V2.4C-18 {h*.55:.1f}-8 {h*.95:.1f} 4 {h*.95:.1f}C16 {h*.95:.1f} 26 {h*.5:.1f} 30 1Z'
    o = pose(f'M-22 0L-35 {-11*queue:.1f}C-31.5-4-31.5 4-35 {11*queue:.1f}Z', f)                                     # la queue
    o += pose(f'M13 {-h*.86-bosse*.5:.1f}C8 {-h-6:.1f} 0 {-h-6.4:.1f}-13 {-h*.72-2.6:.1f}L-15 {-h*.5:.1f}Z', f) + pose(f'M-3 {h*.86:.1f}L-9 {h+4.4:.1f}L-15 {h*.48:.1f}Z', f)
    o += pose(corps, c) + f'<clipPath id="{n}"><path d="{corps}"/></clipPath><g clip-path="url(#{n})">'
    o += plat(f'M-26 {h*.22:.1f}C-8 {h*.62:.1f} 12 {h*.6:.1f} 31 {h*.1:.1f}V{h+2:.1f}H-26Z', ventre, .85)
    o += ''.join(plat(f'M{a} {-h-6:.1f}h3.4l-2.4 {h+4:.1f}h-2.6Z', f, .55) for a in range(-16, 17, 6)) if raies else ''
    o += ''.join(f'<path d="M{a} {b}q2.4 2.2 0 4.4" fill="none" stroke="{f}" stroke-width=".7" opacity=".55"/>' for j, b in enumerate((-h*.55, -h*.2, h*.12)) for a in range(-14+2*(j % 2), 12, 5)) if not raies else ''
    o += '</g>' + fil(f'M17.4 {-h*.62-bosse*.3:.1f}Q12.6 0 17.4 {h*.6:.1f}', f, 1.1) + pose(f'M12 1C6-1.4 1 1.6-1 6C5 7.4 10 6 12 1Z', f) + fil('M29.4 2Q26.6 3.4 24.8 2.8', f, .8)
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-k if inv else k} {k})">{o}</g>'
vivanno = lambda x, y, k=1.0, **q: poisson(x, y, k, ROUGE, 12.5, '#F7C4AE', **q)
dorad = lambda x, y, k=1.0, **q: poisson(x, y, k, '#4E9A6A', 10.4, '#F2D25A', bosse=5, queue=1.15, **q)
ton = lambda x, y, k=1.0, **q: poisson(x, y, k, '#3B5F80', 9.8, '#DCE4E4', queue=1.1, raies=1, **q)
def balawou(x, y, k=1.0, r=0, inv=False):
    """Long, mince, un bec en aiguille."""
    o = pose('M-26 0L-35-7C-32-2-32 2-35 7Z', '#2F6684') + pose('M-13-3.4L-20-8.4L-22-2.4ZM-13 3.4L-20 8L-22 2.4Z', '#2F6684')
    o += pose('M23 1.6C16-3.8 4-5-10-4.4C-18-4-24-2-27-1.2V1.2C-20 3.6-4 5 8 4.4C16 4 20 3 23 1.6Z', '#4B8FB0') + plat('M-26 .6C-10 1.6 8 1.8 23 1.4C16 4 4 5-8 4.2C-18 3.4-24 2-26 .6Z', '#E4ECE8') + pose('M21 .6L41 2.2L21 3Z', '#E0762E') + fil('M15.6-2.6Q13.4.6 15.6 3.4', '#2F6684', .9)
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-k if inv else k} {k})">{o}</g>'
def krab(x, y, k=1.0, c='#3E7FA8'):
    f = eclaircir(c, -.25); p = '#D8693A'; o = ''
    for s in (-1, 1):
        for a, b, d in ((13, 25, 12), (12, 27, 6), (10, 26, 0)): o += fil(f'M{s*a} {2-d*.3:.1f}L{s*(a+9)} {-5-d*.3+3:.1f}L{s*b} {12-d:.1f}', f, 2.6)
        o += fil(f'M{s*13}-5Q{s*22}-8 {s*22}-15', f, 4) + f'<g transform="translate({s*22} -17) scale({s} 1)">' + pose('M-5 2C-8-6-4-14 3-15C0-11 1-9 3-7.6C4-10 6-12 8-12C10-5 6 3 0 4Z', p) + '</g>'
    o += pose('M-17-3C-15-12-7-14 0-14S15-12 17-3C16 6 8 10 0 10S-16 6-17-3Z', c) + plat('M-13-5C-10-11-4-12 0-12C-6-9-9-5-10 0Z', eclaircir(c, .4), .7) + fil('M-14 3C-8 7 8 7 14 3', f, 1, .6)
    return _g(o, x, y, k)
def langouste(x, y, k=1.0, r=0):
    """Vue de dessus, la tête à droite, les deux longues antennes ; pas de pinces, c'est une langouste."""
    c, f, cl = '#C6452E', '#8E2A1E', '#EE9A5A'; o = ''
    o += ''.join(fil(f'M20 {s*3}C32 {s*7} 40 {s*13} 47 {s*12}C54 {s*11} 60 {s*7} 66 {s*13}', f, 1.7) for s in (-1, 1))
    o += ''.join(fil(f'M{a} {s*6}L{a+b} {s*15}L{a+b+3} {s*20}', f, 1.9) for s in (-1, 1) for a, b in ((14, 5), (8, 1), (2, -3), (-3, -6)))
    o += pose('M-30 0C-34-9-44-11-47-6L-44 0L-47 6C-44 11-34 9-30 0Z', c) + fil('M-31 0H-45M-31-1.4L-43-6.4M-31 1.4L-43 6.4', f, .8)
    for i in range(5): o += pose(f'M{-7-5*i} {-7.4+i*.6:.1f}Q{-12.4-5*i} {-6.4+i*.6:.1f} {-13-5*i} {-5.6+i*.6:.1f}V{5.6-i*.6:.1f}Q{-12.4-5*i} {6.4-i*.6:.1f} {-7-5*i} {7.4-i*.6:.1f}Z', c) + plat(f'M{-10.4-5*i}-3.6V-1.4M0 0', cl) + f'<circle cx="{-10-5*i}" cy="-3" r=".9" fill="{cl}"/><circle cx="{-10-5*i}" cy="3" r=".9" fill="{cl}"/>'
    o += pose('M24 0C22-5 17-9 7-9C-2-9-7-6-7.6 0C-7 6-2 9 7 9C17 9 22 5 24 0Z', c) + plat('M20-2C16-6 9-7 3-6.6C-2-6-4-4-4.6-1.6C3-3 12-3 20-2Z', cl, .5) + ''.join(f'<circle cx="{a}" cy="{b}" r=".8" fill="{cl}"/>' for a, b in ((14, 3), (8, 5), (2, 3), (10, 0), (4, -2))) + pose('M20-4L27-6L23-1.6ZM20 4L27 6L23 1.6Z', f)
    return _g(o, x, y, k, r)
def chatou(x, y, k=1.0, c='#9A5A78'):
    f, cl = eclaircir(c, -.25), eclaircir(c, .45); o = ''
    B = ((-14, 'M-6 2C-16 6-26 2-31 9C-34 14-29 17-27 13'), (-8, 'M-5 5C-12 12-20 12-21 20C-21 25-15 25-16 20'), (0, 'M-2 6C-5 14-9 18-6 24C-3 28 0 24-2 21'), (0, 'M2 6C5 14 4 20 8 24C12 27 14 22 11 20'), (8, 'M5 5C12 12 20 10 23 18C24 23 18 24 18 19'), (14, 'M6 2C16 6 26 1 32 7C35 12 30 16 28 12'))
    for _, d in B: o += fil(d, '#10202A', 5.8, .14) + fil(d, f, 5.2) + fil(d, c, 4.2)
    o += pose('M-9 5C-13-2-14-14-9-21C-4-27 5-27 10-21C15-14 13-2 9 5C4 9-4 9-9 5Z', c) + plat('M-7 0C-10-7-9-16-4-21C-5-14-5-7-3 0Z', cl, .5)
    o += ''.join(f'<circle cx="{a}" cy="{b}" r="1" fill="{cl}" opacity=".8"/>' for a, b in ((4, -18), (7, -12), (3, -8), (-22, 7), (-18, 13), (21, 7), (17, 12), (-5, 16), (6, 15)))
    return _g(o, x, y, k)
def lanbi(x, y, k=1.0, r=0):
    """La coquille du lambi : la spire à gauche, le pavillon rose ouvert."""
    c = '#E7C79A'; o = pose('M-32-4L-24-10L-22-15L-14-13L-9-19L0-15L7-20L14-14C24-14 31-6 31 4C30 13 21 18 10 17C-4 17-18 9-32-4Z', c)
    o += fil('M-24-9.6C-21-6-20-2-20 3M-14-13C-10-8-9 2-10 9M0-15C4-9 4-4 2 0', '#A9793F', 1, .75)
    o += pose('M-9 3C-2-5 12-9 22-7C29-4 30 5 25 10C17 16 3 14-9 3Z', '#F1A79C') + plat('M-5 4C4 0 14-1 24 1C22 8 13 11 4 9C0 8-3 6-5 4Z', '#D9706C') + plat('M15-7C21-7 26-4 27 1C24-3 19-5 13-5.4Z', '#FBE0D6', .9)
    return _g(o, x, y, k, r)
def tortue(x, y, k=1.0, r=0, inv=False):
    """La tortue verte qui nage, de trois quarts : la tête à droite."""
    p, f, e = '#7E9A5A', '#4E6A3E', '#5A6B34'; n = f'pw{next(_N)}'
    o = pose('M-24 3C-31 2-37 6-39 12C-33 13-27 11-22 7Z', p) + pose('M-22-4C-29-8-34-8-38-5C-34-1-28 1-22 0Z', p) + pose('M13-9C15-18 11-28 3-33C2-26 3-16 5-9Z', eclaircir(p, -.15))
    o += pose('M22-5C28-10 36-11 40-7C43-3 42 2 38 4C32 6 26 4 22 3Z', p) + ''.join(plat(d, f, .55) for d in ('M31-8.6L35-9L36-5.6L32-5Z', 'M27-6L30-7L31-4L28-2.6Z', 'M33-3.6L37-4L37.4-1L33.6-.6Z', 'M28-1L32-1.4L32 2L28.6 2Z')) + fil('M42-1Q38.4 1.6 35.4 1', f, .8)
    dos = 'M-26 1C-24-11-12-17 0-17C13-17 23-11 25-1C22 8 11 12-1 12C-13 12-23 8-26 1Z'
    o += pose(dos, e) + f'<clipPath id="{n}"><path d="{dos}"/></clipPath><g clip-path="url(#{n})">'
    for a, b, l in ((-15, -5, 1), (-3, -6, 1.1), (9, -5.4, 1), (-20, -15, .9), (-9, -16, 1), (3, -16.6, 1), (15, -14.6, .9), (-21, 6, .9), (-9, 5.6, 1), (3, 5.6, 1), (15, 5, .9)):
        o += plat(f'M{a-5.6*l:.1f} {b}L{a-2.6*l:.1f} {b-5*l:.1f}H{a+2.6*l:.1f}L{a+5.6*l:.1f} {b}L{a+2.6*l:.1f} {b+5*l:.1f}H{a-2.6*l:.1f}Z', '#A08A3E') + plat(f'M{a-3.6*l:.1f} {b}L{a-1.6*l:.1f} {b-3.4*l:.1f}H{a+1.6*l:.1f}L{a:.1f} {b}Z', '#D2BC68', .8)
    o += '</g>' + fil('M-26 1C-23 8-13 12-1 12C11 12 22 8 25-1', '#C9B46A', 1.6)
    o += pose('M15 4C20 8 20 20 8 32C3 30 1 20 5 10Z', p) + ''.join(plat(d, f, .55) for d in ('M10 11L14 11.4L13.4 15.6L9.4 15Z', 'M8.4 17L12.6 17.6L11 21.6L7.4 21Z', 'M7 23L10 23.4L8.8 27L6.6 26Z'))
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-k if inv else k} {k})">{o}</g>'
def nas(x, y, k=1.0):
    """La nasse, posée : un cadre de bois et du grillage, l'entrée devant."""
    n = f'pw{next(_N)}'; c = 'M-28-24L-16-32H30L28-4L18 0H-28Z'
    o = f'<ellipse cx="0" cy="0" rx="32" ry="2.6" fill="#10202A" opacity=".24"/>' + plat(c, '#C9B98C', .35) + f'<clipPath id="{n}"><path d="{c}"/></clipPath><g clip-path="url(#{n})">' + ''.join(fil(f'M{a}-34L{a+34} 2M{a+34}-34L{a} 2', '#6E6A5A', .7, .85) for a in range(-64, 34, 6)) + '</g>'
    o += pose('M-9-17H3V-7H-9Z', '#5A3A1E') + plat('M-7-15H1V-9H-7Z', '#2A1A10')
    o += ''.join(fil(d, '#8E5E30', 2.4) for d in ('M-28-24H18V0H-28Z', 'M-28-24L-16-32H30L18-24', 'M30-32L28-4L18 0')) + ''.join(fil(d, '#C98F55', .7) for d in ('M-28-24.6H18', 'M-16-32.6H30'))
    return _g(o, x, y, k)
def balans(x, y, k=1.0, charge='', poids=True, penche=0):
    """La balance à deux plateaux ; [charge] se pose sur le plateau de gauche, les poids à droite. [penche] : de combien la gauche descend."""
    L, Q = '#C99A3A', '#7A5A1E'; g, d = -30+penche, -30-penche
    o = f'<ellipse cx="0" cy="0" rx="22" ry="2.4" fill="#10202A" opacity=".24"/>' + pose('M-15 0L-11-5H11L15 0Z', '#5A4A42') + pose('M-2.4-5L-1.6-46H1.6L2.4-5Z', L) + f'<circle cy="-47" r="3" fill="{L}" stroke="{Q}" stroke-width=".5"/>'
    o += fil(f'M-26 {-44+penche}L26 {-44-penche}', Q, 3.2) + fil(f'M-26 {-44.4+penche}L26 {-44.4-penche}', L, 2)
    for a, b, t in ((-26, -44+penche, g+16), (26, -44-penche, d+16)):
        o += fil(f'M{a} {b}L{a-13} {t}M{a} {b}L{a+13} {t}', Q, .7) + (f'<g transform="translate({a} {t})">{charge}</g>' if a < 0 else (_g(pose('M-5 0V-8H5V0Z', '#6B7378') + pose('M-2-8H2V-10.6H-2Z', '#8A9398') + plat('M-4-1V-7H-2V-1Z', '#fff', .3), a-3, t) + _g(pose('M-3 0V-5H3V0Z', '#6B7378'), a+7, t) if poids else '')) + pose(f'M{a-15} {t}H{a+15}Q{a+11} {t+5.4} {a} {t+5.4}T{a-15} {t}Z', L)
    return _g(o, x, y, k)

# ---- le raisinier : feuilles rondes comme des assiettes, nervures rouges, grappes
def feuille_ronde(x, y, k=1.0, r=0, c='#4C8A55'):
    return _g(papier('M0 5C-2.4 6.4-11 5-11-3.4C-11-10.6-5.6-14 0-14S11-10.6 11-3.4C11 5 2.4 6.4 0 5Z', c) + plat('M-9-3.4C-9-9.6-4.6-12.4 0-12.4C-4-8-5-2-4 3C-7 2.4-9 .4-9-3.4Z', eclaircir(c, .25), .7) + fil('M0 8V-12M0 2Q-5 0-9-4M0 2Q5 0 9-4M0-3Q-4-5-7-9M0-3Q4-5 7-9', '#C0503E', .8), x, y, k, r)
def grappe(x, y, k=1.0, vert=False):
    o = fil('M0-8V24', '#7A5A34', 1.2)
    for i in range(7):
        for s in (-1, 1): o += f'<circle cx="{s*(3.3-i*.3):.1f}" cy="{i*3.7+(1.6 if s > 0 else 0):.1f}" r="3.3" fill="{("#9AB85A", "#7FA24A")[i % 2] if vert or i > 4 else ("#7A3A6A", "#5E2A56")[(i+(s > 0)) % 2]}" stroke="#10202A" stroke-opacity=".18" stroke-width=".5"/><circle cx="{s*(3.3-i*.3)-1:.1f}" cy="{i*3.7+(1.6 if s > 0 else 0)-1:.1f}" r=".9" fill="#fff" opacity=".5"/>'
    return _g(o, x, y, k)
def rezinier(x, y, k=1.0, fruits=True):
    """L'arbre du bord de mer : un tronc couché par le vent, une boule de feuilles rondes. 60 de haut."""
    o = '<ellipse cx="4" cy="0" rx="26" ry="3" fill="#10202A" opacity=".22"/>' + pose('M-9 0C-6-10-10-18-3-26L-14-40L-9-42L1-30C6-36 10-42 18-46L21-42C14-36 9-28 7-20C5-12 4-6 6 0Z', '#9A7A5A') + fil('M-3-2C-1-12-4-18 2-25', '#C4A484', 1.2, .8)
    P = [(-26, -36, -30), (-16, -30, -14), (-4, -34, 6), (10, -32, 16), (24, -36, 34), (33, -44, 44), (-30, -47, -44), (-20, -46, -18), (-8, -48, -6), (6, -47, 8), (20, -50, 22), (-23, -57, -26), (-11, -60, -8), (3, -61, 6), (16, -60, 18), (28, -55, 34)]
    for i, (a, b, t) in enumerate(P):
        if fruits and i == 6: o += grappe(-20, -28, .5) + grappe(16, -30, .56) + grappe(1, -28, .44, True)
        o += feuille_ronde(a, b, .82, t, ('#3F7A4A', '#5A9A5C', '#4C8A55', '#B8583A')[3 if i == 13 else i % 3])
    return _g(o, x, y, k)
def chadwon(x, y, k=1.0):
    o = ''.join(fil(f'M{9*math.cos(a):.1f} {9*math.sin(a):.1f}L{(19+3*(i%2))*math.cos(a):.1f} {(19+3*(i%2))*math.sin(a):.1f}', ('#3E3348', '#5A4A68')[i % 2], 1.3) for i, a in enumerate(2*math.pi*j/36 for j in range(36)))
    return _g(o + pose('M12 0A12 12 0 1 1-12 0A12 12 0 1 1 12 0Z', '#4A3C56') + ''.join(f'<circle cx="{r*math.cos(a):.1f}" cy="{r*math.sin(a):.1f}" r=".8" fill="#8E7AA0"/>' for r in (4, 8) for a in (2*math.pi*j/r/1.2 for j in range(int(r*1.2)))), x, y, k)
def kannot(x, y, k=1.0, c='#2F7DA6'):
    """Le canot de pêche, posé sur l'eau en (0, 0) : 80 de long."""
    o = plat('M-36 1H36L30 4H-28Z', '#10202A', .22) + pose('M-38-15C-20-10 16-10 42-20C38-8 32-1 26 2H-26C-33-2-37-8-38-15Z', c) + plat('M-38-15C-20-10 16-10 42-20L40.4-15.6C16-6.4-20-6.4-37.4-10.6Z', '#F3C44A') + plat('M-35-6C-18-2 14-2 34-8L32-5.4C14 .4-18 .4-33.6-3.4Z', '#FFFDF5', .85)
    return _g(o, x, y, k)
def vagues(w=60, k=1.0, x=0, y=0):
    return _g(''.join(pose('M-40 %d' % b + 'q5-7 10 0'*8 + f'V{b+13}H-40Z', c) for b, c in ((-12, '#2E8FB3'), (-1, '#3FA6C0'), (10, '#7CC7CF'))), x, y, k)
