"""Le style des trois magazines : la première de couverture, l'ouverture des pages, les sujets en papier.

Une feuille de couleur, celle du numéro, est posée sur un paysage des cartes. Elle porte le titre et
les accroches ; sous son bord découpé, un seul grand sujet en papier. Ni plaque, ni gemme, ni cadre.
Les bêtes n'ont pas d'œil (demande du propriétaire).
"""
import base64, re
from commun import *
GRAIN = 'data:image/jpeg;base64,' + base64.b64encode((Path(__file__).resolve().parent / 'ornements/grain.jpg').read_bytes()).decode()
DEFS = ('<defs><filter id="uflou" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur stdDeviation="1.7"/></filter>'
        f'<pattern id="ugrain" width="34" height="34" patternUnits="userSpaceOnUse"><image href="{GRAIN}" width="34" height="34"/></pattern></defs>')
_n = 0
def sol(x, y, rx, ry=3): return f'<ellipse cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" fill="#0C1A10" opacity=".42" filter="url(#uflou)"/>'
def eclaircir(c, t):
    if len(c) == 4: c = '#' + ''.join(2 * z for z in c[1:])
    v = [int(c[i:i + 2], 16) for i in (1, 3, 5)]; cible = 255 if t > 0 else 20
    return '#' + ''.join(f'{round(a + (cible - a) * abs(t)):02X}' for a in v)
def decoupe(nom, x, y, t, c, leger=False, inv=False, clair=.42):
    """Un sujet en papier : l'ombre, la tranche de kraft, l'arête qui prend la lumière, l'aplat, ses pièces collées, le grain.

    [leger] : sans flou ni grain, pour les pages intérieures (le PDF reste vectoriel)."""
    global _n; _n += 1; d = M[nom]; k = t / 100; e = min(.55 / k, 1.6)          # l'arête garde la même épaisseur à toutes les tailles
    details, dessous = DETAILS[nom](c) if nom in DETAILS else ('', '')
    ombre = (f'<path d="{d}" transform="translate({3.2/k:.2f} {2.4/k:.2f})" fill="#10202A" opacity=".4" fill-rule="evenodd" filter="url(#uflou)"/>' if not leger else
             ''.join(f'<path d="{d}" transform="translate({-q if inv else q:.1f} {q*.9:.1f})" fill="#10202A" opacity=".13" fill-rule="evenodd"/>' for q in (min(.7/k, 2), min(1.2/k, 3.4))))
    grain = '' if leger else '<rect x="-60" y="-60" width="120" height="120" fill="url(#ugrain)" opacity=".13" style="mix-blend-mode:multiply"/>'
    return (f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})"><defs><clipPath id="ud{_n}"><path d="{d}" clip-rule="evenodd"/></clipPath></defs>{dessous}{ombre}'
            f'<path d="{d}" transform="translate({min(.5/k, .9):.2f} {min(.9/k, 1.5):.2f})" fill="{TRANCHE}" fill-rule="evenodd"/><path d="{d}" fill="{eclaircir(c, clair)}" fill-rule="evenodd"/>'
            f'<g clip-path="url(#ud{_n})"><path d="{d}" transform="translate({e:.2f} {e:.2f})" fill="{c}" fill-rule="evenodd"/>{details}{grain}</g></g>')
def colle(d, c, o=1):
    """Une pièce de papier plus petite, collée sur le sujet : son ombre, puis elle."""
    return f'<path d="{d}" transform="translate(.5 .8)" fill="#1A0D00" opacity=".28"/><path d="{d}" fill="{c}" opacity="{o}"/>'
def _ananas(c):
    f = eclaircir(c, -.32)
    croix = ''.join(f'<path d="M{x} -14L{x+46} 54M{x+46} -14L{x} 54" stroke="{f}" stroke-width="1.6" fill="none" opacity=".75"/>' for x in range(-62, 24, 9))
    return croix + colle('M-60-62H60V-12Q0-16-60-12Z', '#2F7D3B') + '<path d="M0-12L0-56M-6-13L-18-46M6-13L18-46M-10-13L-32-34M10-13L32-34" stroke="#1B5528" stroke-width="1.6" fill="none"/>' + colle('M-19 6Q-20 24-12 40Q-18 26-14 6Z', '#FFE28A', .6), ''
def _mango(c):
    return colle('M-60-60H4C-10-24-24 6-10 44H-60Z', '#C93A2B', .8) + colle('M12-34L18-70H70V-20Q36-28 12-34Z', '#2F7D3B') + '<path d="M17-40Q34-52 52-49" stroke="#1B5528" stroke-width="1.4" fill="none"/>' + colle('M26-8Q36 6 24 20Q30 6 26-8Z', '#FFF3C4', .8), ''
def _koko(c):
    return colle('M0-30C21-30 36-16 36 4S21 38 0 38-36 24-36 4-21-30 0-30Z', '#FFFDF5') + colle('M0-15C14-15 24-6 24 6S14 27 0 27-24 18-24 6-14-15 0-15Z', '#CFE6E3') + '<path d="M-14 4Q-8-6 4-6" stroke="#fff" stroke-width="2.4" fill="none" stroke-linecap="round"/><path d="M-42-4L-38-8M-43 8L-38 6M-39 20L-34 17M42-4L38-8M43 8L38 6" stroke="#4A2A12" stroke-width="1.8"/>', ''
def _tanbou(c):
    cordes = ''.join(f'<path d="M{a}-34L{b} 10" stroke="#FFF3D0" stroke-width="1.7"/>' for a, b in ((-27, -34), (-14, -24), (-14, -8), (0, -8), (0, 8), (14, 8), (14, 24), (27, 34)))
    return cordes + colle('M-60 8H60V14H-60Z', eclaircir(c, -.35)) + '<path d="M-60 40Q0 48 60 40" stroke="#F2B632" stroke-width="3.4" fill="none"/>' + colle('M-28-39A28 9.6 0 0 1 28-39A28 9.6 0 0 1-28-39Z', '#F4E1B8') + '<ellipse cx="0" cy="-39" rx="20" ry="5.6" fill="none" stroke="#C9A96C" stroke-width="1"/>', ''
def _bokit(c):
    return colle('M-60 4H60V13H-60Z', '#6BA53A') + colle('M-47 9Q-36 18-25 10T-3 11T19 10T47 9V16H-47Z', '#C4302B') + colle('M-46 13Q-30 20-14 14T18 15T46 13V19H-46Z', '#FFF3DC') + '<path d="M-40-14Q-22-30 2-29" stroke="#FFF0C8" stroke-width="3" fill="none" stroke-linecap="round" opacity=".55"/>', ''
def _krab(c):
    f = eclaircir(c, -.35)
    return colle('M-22 14Q0 26 22 14Q14 25 0 25T-22 14Z', eclaircir(c, .35)) + f'<path d="M-14 2Q-8 7-6 13M14 2Q8 7 6 13M0-6V4" stroke="{f}" stroke-width="2" fill="none" stroke-linecap="round"/>' + colle('M22-50Q30-60 34-52L30-34Q22-38 22-50Z M42-50L48-32Q44-24 38-26Z', eclaircir(c, .3)) , ''
def _saintoise(c):
    """La coque, puis une bande de couleur sur les voiles blanches."""
    return colle('M-60 28H60V60H-60Z', c) + colle('M-60 33Q0 41 60 28V32Q0 45-60 37Z', '#FFF8E6') + colle('M-18-60H-2L4 27H-60Z', '#FFFDF5') + '<path d="M3-62V28" stroke="#6A4225" stroke-width="4"/>' + colle('M8.6-56H60V26.6H8.6Z', '#FFFDF5') + colle('M-34 8L2-4V6L-44 18Z', '#F2A81D') + colle('M8.6 0L40 8L46 18L8.6 11Z', '#F2A81D') + '<path d="M2-34L-20-2M2-14L-34 14" stroke="#D9D2BE" stroke-width=".9"/>', ''
def _kaz(c):
    toit = colle('M-60-60H60V-11H-60Z', '#C4302B') + ''.join(f'<path d="M{x*.62} -42L{x}-10" stroke="#8E1E1B" stroke-width="1.3"/>' for x in range(-48, 54, 8))
    return colle('M-36 0H-16V22H-36Z M16 0H36V22H16Z', '#0E7C86') + colle('M-9 0H9V50H-9Z', '#6A4225') + '<path d="M-36 7H-16M-36 14H-16M16 7H36M16 14H36M0 0V48" stroke="#FFF3D0" stroke-width="1.2"/>' + ''.join(f'<path d="M-60 {y}H60" stroke="{eclaircir(c, -.2)}" stroke-width=".9" opacity=".6"/>' for y in range(-6, 48, 7)).replace('M-60', 'M-60') + colle('M-36 0H-16V22H-36Z M16 0H36V22H16Z', '#0E7C86') + colle('M-9 0H9V50H-9Z', '#6A4225') + toit, ''
def _palme(c): return f'<path d="M-50 40C-30 0 0-26 46-30" stroke="{eclaircir(c, .4)}" stroke-width="2" fill="none"/>', ''
def _poisson(c):
    f = eclaircir(c, -.3)
    return colle('M-2-6Q6-24 26-20V-10Q12-10 0-4Z M-50-8L-34 0V8L-50 18Z M12 13H26L14 22Z M-26 10H-10L-20 22Z', f) + colle('M-20 9Q8 15 34 9L30 12Q8 18-14 14Z', '#FFE3C2') + colle('M27-8Q23 1 27 11L29 11Q26 1 29-8Z', f), ''
def _piman(c):
    return colle('M-3-24Q-10-8-4 12Q2 26 1 40Q10 18 6-2Q4-16 3-24Z', eclaircir(c, -.28), .55) + colle('M-19-14Q-26 0-18 10Q-20-2-14-14Z', '#FFF3C4', .8) + colle('M-14-24Q0-12 14-24L4-30L30-60H-10L-4-30Z', '#2F7D3B'), ''
def _sitwon(c):
    pores = ''.join(f'<circle cx="{x}" cy="{y}" r="1.1" fill="{eclaircir(c, -.3)}" opacity=".6"/>' for x, y in ((-24, 6), (-14, 18), (-4, 24), (8, 14), (18, 20), (24, 4), (2, 2), (-10, -2), (14, -8)))
    return colle('M-60 60V8Q-6 52 48 2V60Z', eclaircir(c, -.14), .7) + pores + colle('M-24-8Q-12-24 2-25Q-12-16-18-4Z', '#FFFBE0', .85) + colle('M20-20L20-60H70V-14Q40-18 26-20Z', '#2F7D3B') + '<path d="M25-23L46-39" stroke="#1B5528" stroke-width="1.2"/>', ''
def _fouyapen(c):
    ecailles = ''.join(f'<path d="M{x-5} {y}L{x} {y-4.4}L{x+5} {y}L{x} {y+4.4}Z" fill="none" stroke="{eclaircir(c, -.3)}" stroke-width="1.1" opacity=".75"/>' for j, y in enumerate(range(-20, 52, 5)) for x in range(-45 + (j % 2)*5, 50, 10))
    return ecailles + colle('M-60 60V22Q0 66 60 18V60Z', eclaircir(c, -.25), .45) + colle('M-60-60H60V-26Q24-20 3-25V-20H-3V-25Q-24-20-60-26Z', '#2F7D3B') + '<path d="M2-32L38-46M-2-32L-38-46" stroke="#1B5528" stroke-width="1.4"/>', ''
def _kuiye(c):
    return colle('M27-41Q38-32 27-18Q18-14 14-22Q14-36 27-41Z', eclaircir(c, -.22), .8) + '<path d="M8-8L-24 42" stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity=".7"/>', ''
def _ze(c):
    return colle('M-40 50V16Q-6 46 40 0V50Z', eclaircir(c, -.16), .7) + colle('M-20 2Q-18-20-6-30Q-12-14-13 4Z', '#FFFFFF', .9), ''
def _boutey(c):
    return colle('M-30 4H30V60H-30Z', '#CFE6F2', .55) + colle('M-30 8H30V34H-30Z', '#FFFDF5') + colle('M-30-60H30V-45H-30Z', '#1F4E9A') + f'<path d="M0 13Q8 22 0 29Q-8 22 0 13Z" fill="#2E8FB3"/><path d="M-13-6V4M-13 38V48" stroke="#fff" stroke-width="2.4" stroke-linecap="round"/>', ''
def _pannye(c):
    f = eclaircir(c, -.3)
    return ''.join(f'<rect x="{x}" y="{y}" width="8" height="4.4" fill="{f}" opacity=".7"/>' for j, y in enumerate(range(-7, 40, 6)) for x in range(-56 + (j % 2)*8, 56, 16)) + colle('M-60-22H60V-9H-60Z', eclaircir(c, .15)) + ''.join(f'<path d="M{x}-20L{x+7}-9" stroke="{f}" stroke-width="1.6"/>' for x in range(-54, 54, 8)), ''
def _soup(c):
    morceaux = ''.join(f'<path d="{d}" fill="{k}"/>' for d, k in (('M-26-10h9v5h-9Z', '#E0662E'), ('M-6-5h8v5h-8Z', '#2F7D3B'), ('M14-11h10v5h-10Z', '#E0662E'), ('M-12-14h7v4h-7Z', '#FFF3C4'), ('M22-3h7v4h-7Z', '#FFF3C4'), ('M4-14h7v4h-7Z', '#2F7D3B')))
    return colle('M-46-6A46 9.6 0 0 1 46-6A46 9.6 0 0 1-46-6Z', '#D98A2B') + morceaux + '<path d="M-44 10Q-36 26-20 30" stroke="#fff" stroke-width="2.6" fill="none" stroke-linecap="round" opacity=".7"/>' + colle('M-60 13Q0 26 60 13V18Q0 31-60 18Z', '#0E5C73', .9), ''
def _kannari(c):
    return colle('M-41-20A41 8.6 0 0 1 41-20A41 8.6 0 0 1-41-20Z', '#3A2114') + colle('M-34-19A34 6 0 0 1 34-19A34 6 0 0 1-34-19Z', '#D98A2B') + colle('M-70 60V26Q0 62 70 20V60Z', eclaircir(c, -.3), .55) + f'<path d="M-49 2Q0 14 49 2" stroke="{eclaircir(c, -.35)}" stroke-width="2" fill="none"/><path d="M-42-4Q-46 14-38 28" stroke="#FFE2C4" stroke-width="3" fill="none" stroke-linecap="round" opacity=".55"/>', ''
DETAILS = {n[1:]: f for n, f in list(globals().items()) if n in ('_ananas', '_mango', '_koko', '_tanbou', '_bokit', '_krab', '_saintoise', '_kaz', '_palme', '_poisson', '_piman', '_sitwon', '_fouyapen', '_kuiye', '_ze', '_boutey', '_soup', '_kannari', '_pannye')}
def route(haut, c='#6E6A63'):
    """Une route en papier au premier plan, son bas-côté et ses tirets."""
    b = lambda q: f'M-4 {haut+q}C40 {haut-4+q} 90 {haut+3+q} 130 {haut-1+q}S190 {haut-4+q} 214 {haut-1+q}'
    return (f'<path d="{b(-5)}V300H-4Z" fill="#10202A" opacity=".45" filter="url(#uflou)"/><path d="{b(-3.4)}V300H-4Z" fill="{TRANCHE}"/><path d="{b(-2.6)}V300H-4Z" fill="#7DB548"/><path d="{b(0.6)}V300H-4Z" fill="#4B463F"/><path d="{b(1.6)}V300H-4Z" fill="{c}"/>'
            f'<path d="{b(1.6)}V300H-4Z" fill="url(#ugrain)" opacity=".3" style="mix-blend-mode:multiply"/><path d="{b(17)}" fill="none" stroke="#F6EEDD" stroke-width="1.5" stroke-dasharray="13 9"/>')

# ---------- l'ouverture des pages ----------
_police = {}
def largeur(t, pt):
    """Largeur d'un titre en Lora, en mm."""
    from PIL import ImageFont
    f = _police.setdefault('l', ImageFont.truetype(str(Path(__file__).resolve().parent / 'polices/lora-carnet.ttf'), 100))
    return f.getlength(re.sub('<[^>]+>', '', t)) / 100 * pt * .3528
def feuille(d, sens=1):
    """Une feuille de papier de la couleur du magazine : son ombre portée, sa tranche blanche, son grain."""
    return (''.join(f'<path d="{d}" transform="translate(0 {sens*q})" fill="#10202A" opacity=".1"/>' for q in (1.6, 2.3, 3.1, 4)) + f'<path d="{d}" transform="translate(0 {sens*.9})" fill="#FFFDF5"/><path d="{d}" style="fill:var(--pap)"/>')
def ouverture(rubrique, titre, sujet='', haut=33, court=False):
    """Le haut d'une page, comme la une : la feuille de couleur porte le titre et découvre le paysage à droite."""
    pt = 24 if court else 30; yb = 23 if court else haut
    while largeur(titre, pt) > 172: pt -= 1
    x = 12 + largeur(titre, pt) + 7
    d = f'M-4 {yb-1}C{x*.3:.1f} {yb+3} {x*.62:.1f} {yb-2.5} {x-6:.1f} {yb-.5}' + (f'C{x+9:.1f} {yb+1} {x+10:.1f} {yb*.42:.1f} {x+27:.1f} {yb*.3:.1f}S{max(x+45, 200):.1f} {yb*.22:.1f} {max(x+60, 216):.1f} 3' if x < 186 else f'L216 {yb-4}') + 'V-6H-4Z'
    corps = feuille(d)
    if sujet and x < 158:
        nom, c, t = sujet; corps += decoupe(nom, 184, yb - 10, t, c, True)
    return (svg('0 0 210 60', corps, 'position:absolute;left:0;top:0;width:210mm;height:60mm;overflow:visible')
            + f'<div class="rub">{rubrique}</div><h1 class="ht" style="font-size:{pt}pt{";top:9.6mm" if court else ""}">{titre}</h1>')
def bas_de_page(y):
    """La même feuille, posée en bas de la dernière page."""
    d = f'M-4 {y+7}C26 {y-3} 52 {y+5} 78 {y+1}S130 {y-3} 156 {y+2}S196 {y-2} 214 {y+2}V301H-4Z'
    return plein(feuille(d, -1))

BORD = 'M-4 126C26 112 52 118 78 110S130 96 156 102S196 92 214 98'
def couverture(couleur, niveau, sous, infos, titre, accroches, lieu, haut, corps):
    """couleur : le papier, le titre du magazine, le texte. haut : de combien descendre le paysage (mm)."""
    if parution():      # le mois se lit en premier ; « Mensuel » passe dans les mentions légales
        assert 'Mensuel' in infos, infos
        infos = f'<b class="mois">{parution().capitalize()}</b> · ' + infos.replace(' · Mensuel', '')
    fond, encre, txt = couleur; feuille = BORD + 'V-4H-4Z'
    return (f'<img src="../decors/{lieu}.jpg" style="position:absolute;left:0;top:{haut}mm;width:210mm;height:297mm;object-fit:cover">'
            + svg('0 0 210 297', DEFS + f'<path d="{feuille}" transform="translate(1 4)" fill="#10202A" opacity=".55" filter="url(#uflou)"/><path d="{feuille}" transform="translate(0 1.5)" fill="#FFFBF0"/><path d="{feuille}" fill="{fond}"/><path d="{feuille}" fill="url(#ugrain)" opacity=".05" style="mix-blend-mode:multiply"/>'
                  + corps + f'<text x="105" y="50" text-anchor="middle" font-size="38" font-weight="700" textLength="186" lengthAdjust="spacingAndGlyphs" fill="{encre}" style="font-family:Lora">Klavyé Kréyòl</text>', 'position:absolute;inset:0;width:210mm;height:297mm')
            + f'<div class="une" style="color:{txt}"><p class="uhaut"{" style=top:7mm" if issn() else ""}><span>{sous}</span><span>{infos}{"<br>" + issn() if issn() else ""}</span></p><h1>{titre}</h1><p class="uacc2">{"<br>".join(accroches)}</p>'
            + f'<b class="univ" style="background:{encre};color:{fond if fond != "#FFC72E" else "#FFF8E6"}">{niveau}</b></div>')
CSS_UNE = ('.une{position:absolute;inset:0}.une p{margin:0}.uhaut{position:absolute;left:12mm;right:12mm;top:11mm;display:flex;align-items:baseline;justify-content:space-between;font-size:12pt;font-weight:600;line-height:1.2}.uhaut span+span{text-align:right}.uhaut .mois{font-size:15pt;font-weight:700}'
           '.une h1{position:absolute;left:12mm;top:60mm;font-family:Lora;font-size:36pt;line-height:1;color:inherit;margin:0;white-space:nowrap}.uacc2{position:absolute;left:12mm;top:78mm;font-size:15pt;font-weight:600;line-height:1.32}'
           '.univ{position:absolute;right:12mm;top:61.5mm;font-size:15pt;line-height:1;font-weight:700;padding:2.2mm 4.6mm}')
PALETTES = dict(n01='--pap:#FFC72E;--ptx:#3A1A08;--acc:#C41627;--exo:#1F6B3A;--ton:#FFF0C4;--or:#FFE08A;--fil:#E9C46A', a1='--pap:#0E5C73;--ptx:#FFF6E0;--acc:#0E5C73;--exo:#C41627;--ton:#E1EEF1;--or:#FBE6B5;--fil:#A9C9D2', a2='--pap:#F4E3BE;--ptx:#33260F;--acc:#B31224;--exo:#2F6B3C;--ton:#F8EDD3;--or:#E6EFD6;--fil:#DCC592', b1='--pap:#4A2444;--ptx:#FFF3E0;--acc:#6B2A5E;--exo:#1F6B5A;--ton:#F4E8F0;--or:#FBE6B5;--fil:#D9BFD2',
                hs='--pap:#16264F;--ptx:#FFF3D6;--acc:#16264F;--exo:#A32A1C;--ton:#E6EAF5;--or:#FBE6B5;--fil:#BCC5DE')
# Ce que la une a changé partout : des aplats, des étiquettes droites, aucun métal, aucun rivet.
CSS_PAPIER = '''
.ht{position:absolute;left:12mm;top:15mm;margin:0;font-family:Lora;font-weight:700;line-height:1;color:var(--ptx)!important;white-space:nowrap}
.rub{position:absolute;left:12mm;right:auto;top:8.6mm;margin:0;padding:0;border:0;background:none;box-shadow:none;font-size:12pt;font-weight:600;line-height:1.2;color:var(--ptx);z-index:2}
.rub.seul{top:8mm;border-radius:0;background:var(--acc);color:#FFF8E6;padding:1.2mm 4mm;font-weight:700}
.dech path:last-child{stroke:none}
.folio{height:9mm;gap:3mm;color:#5A4B33}.folio span{width:auto;min-width:9mm;height:9mm;padding:0 1.6mm;background:var(--acc);color:#FFF8E6;font-size:13pt;text-shadow:none}.folio b{margin:0}
.b.ours>h2:first-child{position:static;transform:none;background:none!important;padding:0!important}
'''
