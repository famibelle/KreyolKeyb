"""Les dessins de la case (A2, n° 6), en papier découpé. Pas d'yeux sur les bêtes.

Sauf mention, le pied du dessin est en (0, 0) et l'échelle 1 fait quelques dizaines d'unités.
"""
from pwason import pose, plat, fil, _g
from une import eclaircir
BOIS, BOIS2, FER, FER2 = '#A9713A', '#7A4E26', '#5E6A74', '#3F4850'
def _sol(r, h=3): return plat(f'M{-r} 1A{r} {h} 0 1 0 {r} 1A{r} {h} 0 1 0-{r} 1Z', '#10202A', .2)

def tab(x, y, k=1.0, nappe='#C41627'):
    o = _sol(38) + ''.join(pose(f'M{a}-34h5l-1 34h-3Z', c) for a, c in ((-24, BOIS2), (19, BOIS2), (-34, BOIS), (29, BOIS)))
    o += pose('M-38-40H38V-34H-38Z', BOIS) + pose('M-26-41H26L22-26Q11-22 0-26T-22-26Z', nappe) + fil('M-24-31Q-12-27 0-31T24-31', '#FFF3DC', 1.2)
    return _g(o, x, y, k)
def chez(x, y, k=1.0, inv=False):
    o = _sol(16, 2.4) + pose('M-13-22h4V0h-4Z', BOIS) + pose('M9-22h4V0H9Z', BOIS2) + pose('M-13-52h4v30h-4Z', BOIS) + pose('M9-52h4v30H9Z', BOIS) + pose('M-14-26H15V-20H-14Z', '#D9A55E') + pose('M-10-50H10V-45H-10Z', '#C98F45') + pose('M-10-40H10V-35H-10Z', '#C98F45') + fil('M-9-10H10', BOIS2, 2)
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{o}</g>'
def kabann(x, y, k=1.0, drap='#2E8FB3'):
    o = _sol(46) + pose('M-46-44h6V0h-6Z', BOIS2) + pose('M40-28h6V0h-6Z', BOIS2) + pose('M-46-40H-40V-14H-46Z', BOIS) + pose('M-41-16H42V-8H-41Z', BOIS) + pose('M-41-26Q0-30 42-25V-15H-41Z', '#FFFDF5')
    o += pose('M-39-33Q-30-37-19-32L-18-25Q-28-23-39-25Z', '#FFFDF5') + pose('M-16-28Q14-31 42-26V-11Q14-8-16-11Z', drap) + ''.join(fil(f'M{a}-28.6v17.8', '#FFF3DC', 1.5, .85) for a in (-6, 6, 18, 30))
    return _g(o, x, y, k)
def lanp(x, y, k=1.0, feu=True):
    """La lampe à pétrole : 46 de haut."""
    o = (plat('M-22-32A22 22 0 1 0 22-32A22 22 0 1 0-22-32Z', '#FFE08A', .4) if feu else '') + _sol(12, 2) + pose('M-10-3H10L7 0H-7Z', FER) + pose('M-3-8H3V-3H-3Z', FER) + pose('M-11-16Q0-20 11-16Q12-8 0-7Q-12-8-11-16Z', '#C98F45') + pose('M-5-21H5V-17H-5Z', FER)
    o += plat('M-5-21C-11-29-8-34-4-38V-46H4V-38C8-34 11-29 5-21Z', '#FFFDF5', .82) + fil('M-5-21C-11-29-8-34-4-38V-46H4V-38C8-34 11-29 5-21', '#8FA6B0', .9)
    if feu: o += plat('M0-37C4-31 4-25 0-23C-4-25-4-31 0-37Z', '#F28C28') + plat('M0-31C2-28 2-25 0-24C-2-25-2-28 0-31Z', '#FFE08A')
    return _g(o, x, y, k)
def twa_woch(x, y, k=1.0, fume=True):
    """Le canari sur les trois pierres du foyer."""
    r = lambda a, l, h, c: pose(f'M{a-l} 0C{a-l-1} {-h*.7} {a-l*.4} {-h} {a} {-h}C{a+l*.7} {-h} {a+l+1} {-h*.5} {a+l} 0Z', c)
    o = _sol(40) + r(0, 9, 15, '#6B7280') + ''.join(pose(f'M{a}-2Q{a-5}-10 {a+b}-19Q{a+7}-10 {a+4}-2Z', c) for a, b, c in ((-14, -1, '#E0662E'), (10, 2, '#E0662E'), (-4, 1, '#F2B632'), (3, 0, '#F2B632'))) + fil('M-20-2L16-6M20-2L-14-6', '#5A3218', 3.4)
    o += r(-24, 10, 18, '#8D959E') + r(24, 10, 18, '#7D8691') + pose('M-24-40C-32-28-24-14-12-13H12C24-14 32-28 24-40Z', '#A2502A') + plat('M-24-40C-32-28-24-14-12-13H-4C-18-18-22-28-18-40Z', '#C9764A', .7) + pose('M-27-45H27V-39H-27Z', '#B9623A') + pose('M-22-46Q0-55 22-46Z', '#A2502A') + pose('M-4-54H4V-50H-4Z', '#B9623A')
    if fume: o += ''.join(fil(f'M{a}-58C{a-5}-64 {a+5}-69 {a}-76', '#B8B2A4', 2.2, .7) for a in (-8, 3))
    return _g(o, x, y, k)
def bale(x, y, k=1.0, r=12):
    o = pose('M-1.6-78H1.6V-24H-1.6Z', BOIS) + pose('M-5-28H5L13-1Q0 3-13-1Z', '#D9A55E') + ''.join(fil(f'M{a*.36:.1f}-25L{a}-1', '#8E5F2A', .9) for a in (-9, -5, -1, 3, 7, 10)) + pose('M-6-28H6V-23H-6Z', '#C41627')
    return _g(o, x, y, k, r)
def kawo(x, y, k=1.0, braises=True):
    """Le vieux fer à repasser, où l'on mettait les braises. 60 de long, 46 de haut."""
    o = _sol(33) + pose('M-28-7H34Q27-2 20 0H-28Z', FER2) + pose('M-27-22H16C24-21 31-14 34-7H-28Z', FER) + plat('M-25-20H15C20-19 25-16 28-13C14-16-6-16-26-15Z', '#8FA0AB', .75)
    o += pose('M-27-26H15L18-21H-28Z', FER2) + ''.join((plat(f'M{a}-9.4a2.4 2.4 0 1 1 4.8 0a2.4 2.4 0 1 1-4.8 0Z', '#F28C28') + plat(f'M{a+1.2}-9.4a1.2 1.2 0 1 1 2.4 0a1.2 1.2 0 1 1-2.4 0Z', '#FFE08A')) if braises else plat(f'M{a}-9.4a2.4 2.4 0 1 1 4.8 0a2.4 2.4 0 1 1-4.8 0Z', '#20272D') for a in (-22, -12, -2, 8, 18))
    o += pose('M-20-26L-17-42H-13L-15-26Z', FER2) + pose('M8-26L6-42H10L13-26Z', FER2) + pose('M-23-47Q-4-52 16-47Q18-43 16-41Q-4-45-23-41Q-25-44-23-47Z', BOIS)
    return _g(o, x, y, k)
def finet(x, y, k=1.0, c='#0E7C86'):
    v = lambda a, s: pose(f'M{a}-52H{a+s*20}L{a+s*18}-6H{a}Z', c) + ''.join(fil(f'M{a+s*3} {h}H{a+s*16}', eclaircir(c, .4), 1.3) for h in range(-46, -9, 6))
    return _g(pose('M-22-56H22V-2H-22Z', '#FFF3DC') + pose('M-18-52H18V-6H-18Z', '#8FD0E0') + plat('M-18-20Q-6-28 4-20T18-22V-6H-18Z', '#6BA53A') + fil('M0-52V-6M-18-30H18', '#FFF3DC', 2.4) + v(-22, -1) + v(22, 1) + pose('M-25-4H25V1H-25Z', BOIS), x, y, k)
def pot(x, y, k=1.0, c='#C41627'):
    return _g(_sol(20, 2) + pose('M-18-64H18V0H-18Z', '#FFF3DC') + pose('M-14-60H14V0H-14Z', c) + ''.join(fil(f'M{a}-59V-1', eclaircir(c, -.3), 1) for a in (-5, 5)) + pose('M-14-48H14V-44H-14Z', eclaircir(c, -.25)) + pose('M-14-16H14V-12H-14Z', eclaircir(c, -.25)) + plat('M8-30a2 2 0 1 1 4 0a2 2 0 1 1-4 0Z', '#F2B632'), x, y, k)
def ti_kaz(x, y, k=1.0, mur='#E9C98B', toit='#C4302B', paille=False):
    """La petite case vue de face, 80 de large."""
    o = _sol(44) + pose('M-34-34H34V0H-34Z', mur) + ''.join(fil(f'M-33 {a}H33', eclaircir(mur, -.25), .7) for a in range(-28, 0, 6)) + pose('M-8-27H8V0H-8Z', BOIS2) + ''.join(pose(f'M{a}-26H{a+13}V-13H{a}Z', '#0E7C86') + fil(f'M{a+6.5}-26V-13', '#FFF3DC', 1) for a in (-28, 15))
    if paille: o += pose('M-44-31L-22-62Q0-68 22-62L44-31Q22-26 0-30T-44-31Z', '#C9964A') + ''.join(fil(f'M{a*.5:.0f}-61L{a}-31', c, 1.3) for a, c in zip(range(-40, 41, 5), ('#8E5F2A', '#E3B871')*9))
    else: o += pose('M-42-32L-28-58H28L42-32Z', toit) + ''.join(fil(f'M{a*.68:.1f}-57L{a}-33', eclaircir(toit, -.28), 1.1) for a in range(-35, 36, 7))
    return _g(o, x, y, k)
def bazilik(x, y, k=1.0, pot_=True, fleurs=False):
    """Un pied de basilic : feuilles ovales, bombées, deux par deux. 60 de haut avec son pot."""
    def f(a, b, l, r, c): return _g(pose(f'M0 0C{-l*.42} {-l*.3} {-l*.36} {-l*.8} 0 {-l}C{l*.36} {-l*.8} {l*.42} {-l*.3} 0 0Z', c) + fil(f'M0-1V{-l*.86}', eclaircir(c, .35), .7) + plat(f'M{-l*.2} {-l*.5}q{l*.06} {-l*.2} {l*.16} {-l*.3}', eclaircir(c, .4), .6), a, b, 1, r)
    b = -18 if pot_ else 0; o = _sol(16, 2.2)
    for a, h, p in ((-9, -26, -16), (9, -25, 16), (0, -34, 0)):
        o += fil(f'M0 {b}Q{a*.4:.1f} {b+h*.5:.1f} {a} {b+h}', '#5E8B3C', 2)
        for j, (t, l, c) in enumerate(((.4, 12, '#3F8A3C'), (.72, 12, '#4F9E45'), (1, 11, '#63B050'))):
            for s in (-1, 1): o += f(a*t, b+h*t, l, p + s*(74-j*12), c)
        o += f(a, b+h, 9, p, '#7BC25E')
        if fleurs: o += fil(f'M{a} {b+h-6}v-13', '#7A5A6B', 1.4) + ''.join(plat(f'M{a+s*2.6-1.5} {b+h-9-q}a1.6 1.6 0 1 1 3.2 0a1.6 1.6 0 1 1-3.2 0Z', '#FFFDF5') for q in (0, 4, 8) for s in (-1, 1))
    if pot_: o += pose('M-13-18H13L10 0H-10Z', '#C0632E') + pose('M-15-21H15V-15H-15Z', '#D27A3E')
    return _g(o, x, y, k)
def zandoli(x, y, k=1.0, r=0, inv=False, fanon=True, c='#5FA83A'):
    """L'anolis de profil, posé sur ses quatre pattes : museau pointu, longue queue, fanon jaune. Pas d'œil. 90 de long."""
    f, cl = eclaircir(c, -.28), eclaircir(c, .28)
    pat = lambda a, s, co: fil(f'M{a}-7L{a+s*6}-9L{a+s*8} 0', co, 3) + ''.join(fil(f'M{a+s*8} 0l{s*q}-.2', co, 1.3) for q in (4.4, -2.6)) + fil(f'M{a+s*8} 0l{s*3.4} 1.6', co, 1.2)
    o = pat(18, 1, f) + pat(-10, -1, f)
    if fanon: o += pose('M29-11C27 0 32 6 38 4C43 1 43-6 41-11Z', '#F2B632') + fil('M31-8Q33 0 37 1M35-9Q37-3 40-3', '#E0662E', 1)
    o += pose('M52-13C48-19 41-20 35-18C26-20 12-19 0-16C-16-13-30-7-44-9C-56-11-60-20-54-27C-62-22-62-8-50-4C-34 0-18-4-4-4C10-3 22-4 30-7C36-7 46-9 52-13Z', c)
    o += plat('M52-13C46-9 36-7 30-7C22-4 10-3-4-4C-18-4-34 0-50-4C-34-4-18-8-4-8C12-7 24-10 32-11C40-11 46-12 52-13Z', cl, .8) + fil('M51.4-12.6Q44-11.6 38-12.4', f, .9) + ''.join(plat(f'M{a}-15.4l3.4-.4l-1 3.2l-3-.2Z', f, .5) for a in (-4, 4, 12, 20, 27))
    o += pat(12, 1, c) + pat(-4, -1, c)
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-k if inv else k} {k})">{o}</g>'
