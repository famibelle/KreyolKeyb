"""Les gens d'« An tan lontan », en pied et en papier découpé : la rubrique de la vie d'autrefois.

Le vêtement, la charge et le geste viennent des cartes postales anciennes. Les visages sont inventés :
on ne redessine jamais une personne photographiée. Même repère que personnages.py ; les pieds sont à y = 92.
"""
from personnages import *
BOIS, OSIER = '#A9743A', '#C9853A'
def raies(c, pas=4.4, w=.9):
    """Une étoffe à rayures. Rend (la définition, la couleur à employer)."""
    import personnages as P
    P._n += 1; i = f'ray{P._n}'
    return f'<defs><pattern id="{i}" width="{pas}" height="{pas}" patternUnits="userSpaceOnUse"><rect width="{pas}" height="{pas}" fill="{c}"/><rect width="{w}" height="{pas}" fill="{eclaircir(c, -.3)}" opacity=".6"/></pattern></defs>', f'url(#{i})'
def pois(c, k='#C41627'):
    import personnages as P
    P._n += 1; i = f'poi{P._n}'
    return f'<defs><pattern id="{i}" width="6" height="6" patternUnits="userSpaceOnUse"><rect width="6" height="6" fill="{c}"/><circle cx="1.5" cy="1.5" r=".95" fill="{k}"/><circle cx="4.5" cy="4.5" r=".95" fill="{k}"/></pattern></defs>', f'url(#{i})'
def etoffe(d, t, c): return ombre(d) + f'<path d="{d}" fill="{t}" stroke="{eclaircir(c, .3)}" stroke-width=".3"/>'

def marchande(peau, robe, tissu, coiffe, charge='', tablier=None, chale=None, forme='ronde', age=False, large=True):
    """Une femme debout, pieds nus, robe longue, tête attachée ; une main tient la charge, l'autre est sur la hanche."""
    dt, t = tissu; dc, m = coiffe; pf = eclaircir(peau, -.14); f = eclaircir(robe, -.2); ff = eclaircir(robe, -.38)
    o = '<ellipse cx="0" cy="92" rx="25" ry="3.2" fill="#10202A" opacity=".32"/>' + dt + dc
    for x, s, c in ((8.4, 1, pf), (-6.4, 1, peau)): o += pose(f'M{x-3} 78L{x-2.6} 88Q{x-3.4} 91.6 {x-1} 92H{x+7*s}Q{x+8.4*s} 90.4 {x+5*s} 89L{x+2.8} 87L{x+3} 78Z', c)
    o += bras((13, -10.8), (25, 4.6), (12.4, 18.6), f, 'repos', pf, r=(4.6, 3.9, 2.9))
    o += cou(peau, 4.6)
    jupe = 'M-11.4 18C-15 34-21 60-23.4 80Q-12 86.4 0 84.4T23.6 80C21.4 60 15.6 34 11.6 18Z'
    o += etoffe(jupe, t, robe) + ''.join(fil(f'M{a} 24Q{a*1.35:.1f} 50 {b} 80', ff, .5, .45) for a, b in ((-8, -17), (-3.4, -8), (3, 6), (7.6, 15)))
    o += plat('M11.6 18C15.6 34 21.4 60 23.6 80Q18.6 83.4 14 84C14 60 11 38 7 20Z', ff, .32)
    haut = 'M-6.8-19.4C-10.2-17.2-15.4-17-17.6-12.2C-18.6-7-14.6 0-13 7L-11.8 20.4Q0 23.6 12 20.4L13 7C14.4 0 17.8-7 16.6-11.6C15-16.4 9.8-17.2 6.8-19.4Q0-10.6-6.8-19.4Z'
    o += etoffe(haut, t, robe) + plat('M13 7C14.4 0 17.8-7 16.6-11.6Q12.6 0 9.4 10L10 21L12 20.4Z', ff, .35)
    if tablier: o += pose('M-10.6 19.4Q0 23 10.8 19.4L15 70Q0 75-15.6 70Z', tablier, 0) + fil('M-7.6 25Q-9.6 46-10.6 69M7.6 25Q9 46 10.4 69', eclaircir(tablier, -.18), .45, .7)
    o += pose('M-12.2 16.6Q0 20.6 12.2 16.6L12.4 21Q0 25-12.4 21Z', tablier or f, .2)
    if chale: o += pose('M-9.4-18.4L-15-14Q-8-3 .4 9.6Q8-3 14.4-13.6L9-18.2Q4-9 .2-4Q-4.6-10-9.4-18.4Z', chale) + fil('M-11-15.4Q-5-5 .2 4.4M10.8-15.2Q6-6 .8 1.6', eclaircir(chale, -.3), .4, .7)
    else: o += fil('M-6.8-19.4Q0-10.6 6.8-19.4', ff, .5)
    v = visage(peau, '#2A170E', '#8E2F33', '#2A1A14', age=age, forme=forme, nez=1.35, pleines=True, joue='#C2452E')
    tete_ = 'M-8.4-40.6C-11-46-9.4-52.6-3.6-54.6C2.4-56.4 9.4-54 10.2-48.6C10.6-46.2 9.8-44.4 8.7-43.2Q.6-48.4-8.4-40.6Z'
    noeud = 'M-7.6-45.6L-14.6-49.4L-13.4-42.6L-15.6-37.4L-7.8-41.4Z'
    v += ''.join(ombre(d) + f'<path d="{d}" fill="{m}" stroke="#FFF3D0" stroke-width=".3" stroke-linejoin="round"/>' for d in (noeud, tete_)) + fil('M-8-42.4Q-2-50.6 9.6-46.6M-5.4-52Q1-50.6 7.4-53', '#5A2A10', .42, .55) + creole(-6.7, -33.2, 1.7)
    o += tete(v) + (f'<g transform="translate(1 -52.6)">{charge}</g>' if charge else '')
    main_ = ((-28, -25), (-19.6, -43.4), 14) if large else ((-27.4, -25.6), (-15.6, -42), 22)      # une charge étroite se tient plus près de la tête
    return o + bras((-13.8, -10.8), main_[0], main_[1], robe, 'prise', peau, r=(4.6, 3.8, 2.8), miroir=True, tour=main_[2])

# ---------- les charges, posées à y = 0 ----------
def tray(l=25, h=8, c=BOIS):
    """Le tray : un plateau de bois à bords relevés."""
    return pose(f'M{-l}-{h}L{-l+6} 0H{l-6}L{l}-{h}Z', c) + plat(f'M{-l}-{h}H{l}L{l-1} {-h+1.8}H{-l+1}Z', eclaircir(c, .28)) + fil(f'M{-l+3.6} {-h*.38:.1f}H{l-3.6}', eclaircir(c, -.3), .4, .7)
def bouteille(x, y, r=0, c='#4B6B3A', k=1.0):
    return f'<g transform="translate({x} {y}) rotate({r}) scale({k})">' + pose('M-3 0V-10Q-3-13.6-1.2-15V-20.6H1.2V-15Q3-13.6 3-10V0Z', c) + plat('M-2.2-1V-9.6Q-2.2-11.6-1.2-12.6V-1Z', '#FFFDF5', .35) + plat('M-1.4-22.4H1.4V-20H-1.4Z', '#C9A66B') + '</g>'
def caisse_de_lait():
    f = pose('M-6-25H7V0H-6Z', '#B9B6A8') + fil('M-6-20H7M-6-14H7', '#8D8A7C', .5)
    return f + ''.join(bouteille(x, -6, r, c) for x, r, c in ((-14, -13, '#E9E4D2'), (-8.6, -5, '#4B6B3A'), (9.6, 5, '#E9E4D2'), (15, 13, '#4B6B3A'))) + pose('M-20-12L-15 0H15L20-12Z', BOIS) + fil('M-18-7H18', eclaircir(BOIS, -.3), .45, .7) + fil('M-8-12L-6.6 0M8-12L6.6 0', eclaircir(BOIS, -.25), .35, .6)
def sorbetiere():
    """Un seau de bois cerclé ; dessous le couvercle, la manivelle qui fait tourner le sorbet."""
    return pose('M-4-27H5V-22H-4Z', '#9AA0A3') + fil('M.6-29.4V-24M.6-29.4H15.4V-23.6', '#10202A', 2.3) + fil('M.6-29.4V-24M.6-29.4H15.4V-23.6', '#8B9094', 1.4) + pose('M13.2-23.8H17.8V-18.6H13.2Z', BOIS) + pose('M-11.6-23L-9.6 0H9.6L11.6-23Z', '#B98246') + ''.join(fil(f'M{x}-22.4L{x*.83:.1f}-.6', '#6E4420', .4, .6) for x in (-7.6, -3.6, .4, 4.4, 8)) + ''.join(fil(f'M{-w}{y}Q0 {y+1.6} {w} {y}', '#5E666B', 1.3) for w, y in ((11.1, -18), (10.1, -6))) + pose('M-12-24.4Q0-22.4 12-24.4V-22Q0-20-12-22Z', '#D8D4C6')
def dame_jeanne():
    """Une grosse bouteille habillée d'osier, pour l'eau."""
    r = ''.join(fil(f'M{-w:.1f} {y}Q0 {y+1.6} {w:.1f} {y}', '#7A4C1E', .5, .7) for y, w in ((-22, 9.4), (-18, 12), (-14, 13), (-10, 13), (-6, 12), (-2.4, 9.8)))
    return pose('M-2.6-32H2.6V-25H-2.6Z', '#9DBFB4') + pose('M-1.8-34.6H1.8V-31H-1.8Z', '#C9A66B') + pose('M-8.4 0C-15-5-15.6-14-11.6-20.4Q-7.6-26 0-26T11.6-20.4C15.6-14 15-5 8.4 0Z', OSIER) + r + ''.join(fil(f'M{x}-25Q{x*2.5:.1f}-12 {x*1.9:.1f}-.6', '#7A4C1E', .35, .5) for x in (-4, -1.6, 1.6, 4))
