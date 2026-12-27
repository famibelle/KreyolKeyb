"""Les dessins de « Des citoyens dans la rue » (B1, n° 6), en papier découpé. Pas d'yeux sur les animaux, pas de visage dans la foule."""
from pwason import pose, plat, fil, _g
from une import eclaircir
from antan import marchande
BOIS, BLAN = '#A9713A', '#FFFDF5'

def pankat(x, y, w=40, h=20, k=1.0, texte=(), c='#FFFDF5', enc='#C41627', r=0, t=9):
    """Une pancarte sur son manche ; le pied du manche est en (0, 0), la feuille au-dessus."""
    o = pose('M-1.4-60H1.4V0H-1.4Z', BOIS) + pose(f'M{-w/2}-{60+h/2}H{w/2}V{-60+h/2}H{-w/2}Z', c)
    o += ''.join(f'<text x="0" y="{-60 + (i - (len(texte)-1)/2)*t*1.08 + t*.34:.1f}" text-anchor="middle" font-size="{t}" font-weight="700" fill="{enc}" style="font-family:Lora">{m}</text>' for i, m in enumerate(texte))
    return _g(o, x, y, k, r)

ROBES = (('#6B4630', '#E9DCC0', 'uni', '#C41627'), ('#5A3A28', '#C8D8DC', 'uni', '#F2A81D'), ('#7A5138', '#F2D9A0', 'uni', '#2E6E86'), ('#4E3224', '#D9C7E0', 'uni', '#E0662E'))
def silhouette(x, y, k=1.0, i=0, inv=False, chapeau=True):
    """Une personne de la foule, vue de dos : aucun visage. 100 de haut, les pieds en (0, 0)."""
    peau, robe, _, col = ROBES[i % 4]; f = eclaircir(robe, -.18)
    if i % 2 == 0:
        o = pose('M-15-62C-17-40-20-18-22-6Q0 2 22-6C20-18 17-40 15-62Z', robe) + ''.join(fil(f'M{a*.6:.1f}-52Q{a*.9:.1f}-26 {a*1.2:.1f}-7', f, 1.1, .8) for a in (-12, -4, 5, 13)) + pose('M-15-62C-16-74-10-79 0-79S16-74 15-62Q0-57-15-62Z', col)
    else:
        o = pose('M-12-46H12L10-2H2L0-34L-2-2H-10Z', '#4B463F') + pose('M-15-44C-16-66-13-78 0-79S16-66 15-44Q0-41-15-44Z', robe) + fil('M0-76V-45', f, 1, .7)
    o += pose('M-14-74C-20-68-21-54-19-42L-14.6-42C-15-52-14-62-10-70Z', robe if i % 2 else col) + pose('M14-74C20-68 21-54 19-42L14.6-42C15-52 14-62 10-70Z', robe if i % 2 else col) + pose('M-19-43h4.4l-.4 6h-3.4Z', peau) + pose('M14.6-43H19l-.6 6H15Z', peau)
    o += pose('M-4-86H4V-77H-4Z', peau) + pose('M-8.4-92A8.4 9.4 0 1 1 8.4-92A8.4 9.4 0 1 1-8.4-92Z', '#2A1C16')
    if i % 2 and chapeau: o += pose('M-8.6-95C-8-106 8-106 8.6-95Z', '#D9B878') + pose('M-15.6-94.6Q0-89 15.6-94.6Q0-100-15.6-94.6Z', '#E3C68A') + fil('M-8.4-96.6Q0-93.6 8.4-96.6', '#5A3218', 1.6)
    else: o += pose('M-9-90C-10.6-104 10.6-104 9-90C5-94-5-94-9-90Z', col) + pose('M-2-91L-6-82L0-85L6-82L2-91Z', eclaircir(col, -.2))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">' + plat('M-20 0A20 3 0 1 0 20 0A20 3 0 1 0-20 0Z', '#10202A', .2) + o + '</g>'
def foul(x0, x1, y, k=1.0, n=7, g=0): return ''.join(silhouette(x0 + (x1-x0)*j/(n-1), y + ((j*7+g) % 3)*k*2.4, k*(.94 + ((j*5+g) % 4)*.035), j+g, bool((j+g) % 3 == 0)) for j in range(n))

def meri(x, y, k=1.0):
    """La maison commune, sa galerie et son drapeau. 80 de large, 66 de haut."""
    o = plat('M-44 1A44 3 0 1 0 44 1A44 3 0 1 0-44 1Z', '#10202A', .2) + pose('M-34-40H34V0H-34Z', '#F2E3C0') + ''.join(pose(f'M{a}-17H{a+9}V0H{a}Z', '#6A4225') + pose(f'M{a}-36H{a+9}V-24H{a}Z', '#0E7C86') for a in (-28, -4.5, 19))
    o += pose('M-38-22H38V-19H-38Z', '#A9713A') + ''.join(pose(f'M{a}-22h2.4V0h-2.4Z', '#FFFDF5') + pose(f'M{a}-40h2.4v18h-2.4Z', '#FFFDF5') for a in (-38, -14, 11.6, 35.6)) + pose('M-42-39L-20-56H20L42-39Z', '#C4302B')
    o += fil('M0-56V-74', '#5A3218', 1.6) + pose('M.8-74H6V-64H.8Z', '#1F4E9A') + pose('M6-74H11V-64H6Z', '#FFFDF5') + pose('M11-74H16.4V-64H11Z', '#C41627')
    return _g(o, x, y, k)
def irn(x, y, k=1.0):
    """L'urne, et le bulletin qui tombe dedans."""
    o = plat('M-26 1A26 3 0 1 0 26 1A26 3 0 1 0-26 1Z', '#10202A', .2) + pose('M-11-52L9-55L12-32H-8Z', '#FFFDF5') + ''.join(fil(f'M{-6+i*.6} {-47+i*5}l12-1.4', '#8FA6B0', 1.2) for i in range(3)) + pose('M-24-34H24V0H-24Z', '#8FC7DA') + plat('M-20-30H-14V-4H-20Z', '#FFFFFF', .5) + pose('M-26-38H26V-32H-26Z', '#3F4850') + plat('M-13-36.6H13V-34.6H-13Z', '#10202A') + ''.join(plat(f'M{a} {b}l12 2l-1 6l-12-2Z', '#FFFDF5', .95) for a, b in ((-12, -10), (0, -9), (-6, -15), (6, -16)))
    return _g(o, x, y, k)
def fey(x, y, k=1.0, noms=False):
    """La feuille que l'on écrit, puis que l'on signe."""
    o = pose('M-18-44H18V0H-18Z', '#FFFDF5') + ''.join(fil(f'M-13 {a}H{b}', '#8FA6B0', 1.4) for a, b in ((-38, 9), (-33, 13), (-28, 5)))
    if noms: o += ''.join(fil(f'M{a} {b}q2-5 4 0t4-1t4 .6', c, 1.4) for a, b, c in ((-13, -20, '#C41627'), (2, -18, '#1F4E9A'), (-12, -12, '#1F6B5A'), (3, -9, '#C41627'), (-13, -4, '#1F4E9A')))
    else: o += fil('M-13-23H11', '#8FA6B0', 1.4)
    o += _g(pose('M-2 0L0 6L2 0V-26H-2Z', '#F2A81D') + plat('M-1 3L0 6L1 3Z', '#20262A') + pose('M-2-30H2V-26H-2Z', '#C41627'), 14, -16, 1, 34)
    return _g(o, x, y, k)

def kann(x, y, k=1.0, n=5, fleche=False):
    """Une touffe de canne à sucre : tiges à nœuds, longues feuilles retombantes. 100 de haut."""
    o = plat('M-20 1A20 3 0 1 0 20 1A20 3 0 1 0-20 1Z', '#10202A', .2)
    for j in range(n):
        a = (j - (n-1)/2); h = 62 + (j*13 % 17); c = ('#B7A53C', '#A8963A', '#C2B04A')[j % 3]; t = ''
        for s, l, y0, q in ((-1, 34, .98, '#4F8A3A'), (1, 36, .94, '#63A046'), (-1, 26, .8, '#437F48'), (1, 28, .76, '#4F8A3A'), (1, 20, 1.04, '#7DB548'), (-1, 18, 1.06, '#7DB548')):
            t += pose(f'M-1 {-h*y0:.1f}C{s*l*.3:.1f} {-h*y0-l*.7:.1f} {s*l*.8:.1f} {-h*y0-l*.6:.1f} {s*l} {-h*y0+l*.1:.1f}C{s*l*.72:.1f} {-h*y0-l*.38:.1f} {s*l*.34:.1f} {-h*y0-l*.4:.1f} 1.6 {-h*y0+3:.1f}Z', q)
        t += pose(f'M-2.4 0L-2 {-h}H2L2.4 0Z', c) + ''.join(fil(f'M-2.2 {-b}Q0 {-b+1.2} 2.2 {-b}', '#6A5A1E', 1) for b in range(8, h-3, 9))
        if fleche: t += fil(f'M0 {-h}V{-h-30}', '#8E7347', 1.2) + pose(f'M0 {-h-46}C5 {-h-38} 7 {-h-26} 1 {-h-14}C-5 {-h-26}-4 {-h-38} 0 {-h-46}Z', '#D9CDE0')
        o += _g(t, a*7, 0, 1, a*4.6)
    return _g(o, x, y, k)
def bout_kann(x, y, k=1.0, r=0):
    """Trois tronçons coupés, le cœur clair."""
    b = lambda a, c, l: _g(pose(f'M0-4H{l}A2 4 0 0 1 {l} 4H0Z', '#B7A53C') + ''.join(fil(f'M{q}-4Q{q+1.6} 0 {q} 4', '#6A5A1E', 1) for q in range(11, l, 12)) + pose('M0-4A2 4 0 1 1 0 4A2 4 0 1 1 0-4Z', '#F3EBC4') + ''.join(plat(f'M{p}-.5a.5.5 0 1 1 1 0a.5.5 0 1 1-1 0Z', '#B7A53C') for p in (-1.2, .1)), a, c)
    return _g(b(-22, -4, 44) + b(-16, -12, 40) + b(-25, 4, 46), x, y, k, r)

def pipirit(x, y, k=1.0, inv=False, vol=False):
    """Le pipirit gris : dos gris, dessous blanc, masque noir, gros bec. Pas d'œil. Posé (les pattes en 0, 0) ou en vol (le centre en 0, 0)."""
    G, G2, N = '#8C98A2', '#66727C', '#2A3138'
    if vol:
        o = pose('M-14 4L-36 12L-34 17L-30 14.6L-29 19L-10 11Z', G2) + pose('M2-2C6-20 18-34 34-40C32-30 28-18 12 1Z', G2)
        o += pose('M-16 6C-10-4 6-10 18-8C20 0 12 10-2 12C-8 12-13 10-16 6Z', BLAN) + plat('M-16 6C-10-4 6-10 18-8C16-2 4-1-6 5Z', G) + pose('M15-3C13-10 18-16 25-15C31-14 33-8 30-4C26 0 19 1 15-3Z', G) + plat('M16-2C20 1 26 0 30-4C27-3 22-5 18-6Z', BLAN) + pose('M20-9.6C24-12 30-11 31.6-7.6C28-5.4 23-6 20-9.6Z', N) + pose('M30.6-9.6L41-6.4L30.4-4.6Z', N)
        o += pose('M4-2C-4-20-18-32-36-35C-32-24-22-10-6 3Z', G) + ''.join(fil(f'M{-8-i*6} {-4-i*6}l-9-6', G2, 1) for i in range(4))
    else:
        o = fil('M-1-3V0M4-3V0', N, 1.6) + pose('M-15-12L-30 6L-26 8.6L-23.6 6L-21 9L-8-6Z', G2) + pose('M-16-14C-12-28 0-36 11-34C17-24 12-6 0-2C-8-2-15-6-16-14Z', BLAN) + plat('M-16-14C-12-28 0-36 11-34C8-26-2-20-8-8C-12-9-15-11-16-14Z', G)
        o += pose('M4-30C2-40 8-47 16-46C24-45 27-38 24-32C20-27 9-25 4-30Z', G) + plat('M7-28C13-25 21-27 24-32C20-31 13-31 9-34Z', BLAN) + pose('M11-39.6C15-43 23-42 25-37.6C20-34.6 14-35.4 11-39.6Z', N) + pose('M23.6-40.4L36-36L23.4-33.6Z', N) + pose('M-14-15C-10-25-3-30 4-29C4-20-4-11-18-5Z', G2) + ''.join(fil(f'M{-12+i*3.4:.1f} {-10-i*2.4:.1f}l7-6', '#B9C2C9', .9) for i in range(4))
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def malfini(x, y, k=1.0, inv=False):
    """Le rapace qui passe, bien plus grand. Pas d'œil."""
    o = pose('M-6 2C-22-20-48-32-80-28C-76-22-78-18-72-16C-70-10-64-9-60-6C-40-2-22 4-8 12Z', '#6A4225') + pose('M4 0C16-24 40-40 72-42C70-35 73-31 68-27C67-20 61-18 58-13C40-6 24 2 8 12Z', '#7A4E26')
    o += pose('M-14 6L-46 20L-42 27L-36 24L-35 30L-6 16Z', '#8E5E30') + pose('M-18 9C-8-5 12-10 26-5C26 6 10 17-6 17C-12 16-16 13-18 9Z', '#A9713A') + ''.join(fil(f'M{a} {b}l3 3', '#6A4225', 1.2) for a, b in ((-4, 6), (3, 3), (10, 1), (2, 9), (10, 6)))
    o += pose('M22-3C21-10 28-14 34-12C40-10 41-4 37-1C32 3 25 3 22-3Z', '#7A4E26') + pose('M37.4-8C43-8 45-4 43 1C41-2 38-2 36.6-2Z', '#F2B632')
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
