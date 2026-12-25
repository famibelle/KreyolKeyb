"""Briques de dessin et de mise en page communes aux numéros du magazine."""
import json, math, random, re, sys
from pathlib import Path
RACINE = Path(__file__).resolve().parents[1]
M = json.loads((Path(__file__).resolve().parent / 'meubles.json').read_text())
ROUGE, CIEL, NUIT, ENCRE = '#ED2939', '#00A1DE', '#003876', '#1A1A1A'
SOLEIL, HERBE, PRE, SAPIN, ORANGE, CREME = '#FFC933', '#6CBF4B', '#A4D65E', '#1E8E4E', '#F58220', '#FFF6E3'
VIOLET, ROSE, BRUN, GRIS = '#7A4FB5', '#F78FB3', '#9A5B2E', '#6B7A8C'
COUL = dict(chat=ORANGE, chien='#C9782E', cheval='#A93A24', poisson=ROUGE, abeille='#E0A100', veau=ENCRE, fourmi=NUIT,
            elephant=GRIS, lapin='#7A6A8E', lion='#E58A00', hirondelle='#123C78')

TRANCHE = '#C98F45'     # le bord des découpes, celui des décors de cartes

# ---------- briques de dessin ----------
def m(nom, x, y, t, c=None, inv=False, bord=True):
    """Une silhouette en papier découpé, comme sur la une. Sans œil : demande du propriétaire."""
    c = c or COUL.get(nom, NUIT)
    if bord:
        import une
        return une.decoupe(nom, x, y, t, c, True, inv)
    k = t / 100
    return f'<path d="{M[nom]}" transform="translate({x} {y}) scale({-k if inv else k} {k})" fill="{c}" fill-rule="evenodd"/>'

def colline(y, amp, c, w=210, h=297, ph=0.0, f=1.0):
    pts = [(x, y + amp * math.sin(x / w * 6.283 * f + ph) + amp * .35 * math.sin(x / w * 13 * f + ph * 2)) for x in range(0, w + 1, 3)]
    p = 'M' + ' '.join(f'{a} {b:.1f}' for a, b in pts) + f'L{w} {h}L0 {h}Z'
    return f'<path d="{p}" transform="translate(0 -1.6)" fill="#24405f" opacity=".2"/><path d="{p}" fill="{TRANCHE}" transform="translate(0 -.8)"/><path d="{p}" fill="{c}"/>'

def nuage(x, y, k=1.0, c='#fff'):
    return f'<g transform="translate({x} {y}) scale({k})"><path d="M-14 6a6 6 0 0 1 1-12 9 9 0 0 1 16-3 7 7 0 0 1 11 5 5 5 0 0 1 0 10Z" fill="#24405f" opacity=".16" transform="translate(1 1.6)"/><path d="M-14 6a6 6 0 0 1 1-12 9 9 0 0 1 16-3 7 7 0 0 1 11 5 5 5 0 0 1 0 10Z" fill="{c}"/></g>'

def soleil(x, y, r):
    ray = ''.join(f'<path d="M{-r*.16:.2f} {-r*1.18:.2f}L0 {-r*1.6:.2f}L{r*.16:.2f} {-r*1.18:.2f}Z" transform="rotate({a})" fill="{SOLEIL}"/>' for a in range(0, 360, 30))
    return f'<g transform="translate({x} {y})">{ray}<circle r="{r}" fill="#fff"/><circle r="{r*.9}" fill="{SOLEIL}"/></g>'

def fleur(x, y, c, h=7):
    p = ''.join(f'<circle cx="{1.7*math.cos(a):.2f}" cy="{1.7*math.sin(a):.2f}" r="1.35" fill="{c}"/>' for a in [i * 1.2566 for i in range(5)])
    return f'<g transform="translate({x} {y})"><path d="M0 0V{h}" stroke="{SAPIN}" stroke-width=".9"/>{p}<circle r="1.1" fill="{SOLEIL}"/></g>'

def arbre(x, y, k=1.0, c=SAPIN):
    return f'<g transform="translate({x} {y}) scale({k})"><path d="M-2.5 0L-1.8-16H1.8L2.5 0Z" fill="{BRUN}"/><path d="M-13-16a8 8 0 0 1 2-14 11 11 0 0 1 21-2 8 8 0 0 1 3 16Z" fill="{TRANCHE}" stroke="{TRANCHE}" stroke-width="1.6"/><path d="M-13-16a8 8 0 0 1 2-14 11 11 0 0 1 21-2 8 8 0 0 1 3 16Z" fill="{c}"/><path d="M-6-26a6 6 0 0 1 8-5M3-21a5 5 0 0 0 6-3" stroke="{TRANCHE}" stroke-width=".9" fill="none" opacity=".5" stroke-linecap="round"/></g>'

def maison(x, y, k=1.0, mur='#FFE3A8', toit=ROUGE):
    return f'<g transform="translate({x} {y}) scale({k})"><rect x="-17" y="-25" width="34" height="25" fill="{mur}" stroke="{TRANCHE}" stroke-width="1.2"/><path d="M-21-24L-13-40H13L21-24Z" fill="{toit}" stroke="{TRANCHE}" stroke-width="1.2" stroke-linejoin="round"/><rect x="-4" y="-14" width="8" height="14" rx="1" fill="{BRUN}"/><rect x="-14" y="-19" width="7" height="7" fill="{CIEL}" stroke="{TRANCHE}"/><rect x="7" y="-19" width="7" height="7" fill="{CIEL}" stroke="{TRANCHE}"/></g>'

def svg(vb, corps, style=''):
    return f'<svg viewBox="{vb}" style="{style}" xmlns="http://www.w3.org/2000/svg">{corps}</svg>'
def plein(corps, vb='0 0 210 297'):
    return svg(vb, corps, 'position:absolute;inset:0;width:100%;height:100%')
def boite(x, y, w, h, html, cls='', st=''):
    return f'<div class="b {cls}" style="left:{x}mm;top:{y}mm;width:{w}mm;height:{h}mm;{st}">{html}</div>'
def carte(n, x, y, l, rot=0):
    k = l / 63
    return (f'<div class="carte" style="left:{x}mm;top:{y}mm;width:{l}mm;height:{l*88/63:.2f}mm;border-radius:{3.2*k:.2f}mm;transform:rotate({rot}deg)">'
            f'<img src="cartes/c{n}.jpg" style="position:absolute;left:{-3*k:.2f}mm;top:{-3*k:.2f}mm;width:{69*k:.2f}mm"></div>')
def tete(titre, sous, c=ROUGE):
    return f'<div class="tete" style="background:{c}">{titre}</div><div class="sous">{sous}</div>'
def vign(nom, c=None, vb='-56 -56 112 112', st='width:22mm;height:22mm'):
    return svg(vb, m(nom, 0, 0, 100, c), st)


# ---------- la carte du numéro ----------
# Une carte rare de l'application par magazine, chacune dans un autre lieu de la Guadeloupe. L'image est
# dessinée par le code de l'application (dessiner.sh) : le lieu et l'heure sont donc les vrais.
# La carte doit être au moins rare (rang au-delà de 2 000, Rarete.SEUIL_PEU_COMMUN) et se gagner dans une
# grille précise de Mo an plas ou de Mokwaré. C'est vérifié ici.
ACTIFS = RACINE / 'android_keyboard/app/src/main/assets'
def carte_du_numero(mot, jeu, niveau, commune=False):
    """[commune] : la seule dispense, pour une carte choisie parce qu'elle montre la scène que le numéro raconte ; la page doit alors dire qu'elle est facile à gagner."""
    rangs = {w: i for i, (w, _) in enumerate(json.loads((ACTIFS / 'creole_dict.json').read_text()), 1)}
    assert commune or rangs[mot] > 2000, mot
    assert mot in json.loads((ACTIFS / 'creole_translations.json').read_text())['translations'], mot
    g = json.loads((ACTIFS / f'creole_{jeu}.json').read_text())['grilles']
    assert any(x['l'] == niveau and any(w['f'] == mot for w in x['mots']) for x in g), mot
# où est chaque information sur la carte de l'application (en largeurs de carte), et de quel côté sort son repère
REPERES = dict(force=(.05, .126, 'g'), scene=(.85, .42, 'd'), nom=(.16, .69, 'g'), nature=(.335, .86, 'g'), jeu=(.455, 1.363, 'g'), etoiles=(.955, 1.436, 'd'))
def carte_lue(n, x, y, l, reperes):
    """Une carte de l'application bien droite (300 × 440), et des repères numérotés reliés à ce qu'ils expliquent."""
    t = p = ''
    for i, nom in enumerate(reperes, 1):
        a, b, cote = REPERES[nom]; x1, y1 = x + a * l, y + b * l; x0 = x - 7 if cote == 'g' else x + l + 7
        t += f'<path d="M{x0} {y1}H{x1}" stroke="#FFFDF5" stroke-width="1.5"/><path d="M{x0} {y1}H{x1}" stroke="{ROUGE}" stroke-width=".7"/><circle cx="{x1}" cy="{y1}" r="1.3" fill="{ROUGE}" stroke="#FFFDF5" stroke-width=".5"/>'
        p += f'<span class="rep" style="left:{x0-4}mm;top:{y1-4}mm">{i}</span>'
    return f'<img src="cartes/{n}.webp" class="cartapp" style="left:{x}mm;top:{y}mm;width:{l}mm;height:{l*440/300:.2f}mm">' + plein(t) + p
def lecture(textes):
    """La légende des repères, dans le même ordre."""
    return '<div class="lecture">' + ''.join(f'<p><span class="rep">{i}</span><span><b>{a}</b>{b}</span></p>' for i, (a, b) in enumerate(textes, 1)) + '</div>'
def legende(y, textes, corps='10.8pt'):
    """La même légende sur une seule ligne, sous le paysage : la page carte raconte surtout le lieu."""
    return (f'<div style="position:absolute;left:12mm;top:{y}mm;width:186mm;display:flex;justify-content:space-between;font-size:{corps};line-height:1.2">'
            + ''.join(f'<div style="display:flex;gap:2mm;align-items:center"><span class="rep" style="position:static;flex:none">{i}</span><span><b style="display:block">{a}</b>{b}</span></div>' for i, (a, b) in enumerate(textes, 1)) + '</div>')
def reperes_lieu(l, coul):
    """Trois dates ou trois chiffres sur le lieu, chacun vérifié dans une source officielle (magazine/LIEUX.md)."""
    return ''.join(f'<div style="margin:0 0 2.2mm;font-size:11.4pt;line-height:1.2"><b style="display:block;font:700 18pt/1.05 Lora;color:{coul}">{a}</b>{b}</div>' for a, b in l)
# ---------- l'ISSN : un par série, attribué par la BnF, le même à chaque numéro ----------
# Vide tant que la BnF ne l'a pas donné : rien ne s'imprime alors. Ne jamais y mettre un numéro inventé.
ISSN = dict(a1='', a2='', b1='')
def issn():
    """L'ISSN de la série en cours de fabrication, ou rien. Le dernier caractère est une clé : une faute de frappe arrête la fabrication."""
    n = ISSN.get(Path(sys.argv[0]).resolve().parent.name.split('-')[0], '')
    if not n: return ''
    c = n.replace('-', ''); assert re.fullmatch(r'\d{4}-\d{3}[\dX]', n), f'ISSN mal écrit : {n}'
    cle = -sum(int(x) * k for x, k in zip(c, range(8, 1, -1))) % 11
    assert c[7] == ('X' if cle == 10 else str(cle)), f'ISSN faux, clé attendue {cle} : {n}'
    return 'ISSN ' + n
# ---------- le mois de parution : le n° 1 est celui de décembre 2026, puis un numéro par mois et par série ----------
MOIS = 'janvier février mars avril mai juin juillet août septembre octobre novembre décembre'.split()
def parution(dossier=''):
    """« avril 2027 » pour a1-n05. Vide pour un hors-série, qui écrit sa date lui-même. Sans argument : le numéro en cours de fabrication."""
    m = re.fullmatch(r'(?:a1|a2|b1)-n(\d+)', dossier or Path(sys.argv[0]).resolve().parent.name)
    if not m: return ''
    k = 11 + int(m[1]) - 1
    return f'{MOIS[k % 12]} {2026 + k // 12}'
# ---------- la licence : le texte de Médhi, le même partout (le site le reprend en entier) ----------
LICENCE = [("Licence d'utilisation", "Les magazines Klavyé Kréyòl (KreyolKeyb) demeurent la propriété de leur auteur, Médhi Famibelle. Le lecteur bénéficie d'une autorisation gratuite d'usage."),
           ('Permis', 'télécharger les PDF des numéros publiés sur le site officiel ; les imprimer pour sa consultation personnelle.'),
           ('Interdit', "vendre, même partiellement, les fichiers ou les exemplaires imprimés ; modifier les contenus, les couvertures ou les mentions d'auteur."),
           ('Exceptions', 'les photos anciennes, les textes cités et les sources gardent leurs propres droits.')]
# ---------- les mentions légales, les mêmes dans les trois magazines ----------
def mentions(y, h, sources, polices, x=12, w=186, classe='ours'):
    L = [('Éditeur', 'Potomitan™, Médhi Famibelle, Guadeloupe. contact@potomitan.io'),
         *([('Parution', f'{parution()}, mensuel gratuit.')] if parution() else []),
         *([('ISSN', f'<span style="white-space:nowrap">{issn()[5:]}</span> (en ligne).')] if issn() else []),
         ('Sources', sources),
         ('Polices', f'{polices}, licence SIL OFL.'),
         ('Langue', '<b>Le kréyòl est en cours de relecture.</b> Une remarque ? Écrivez-nous.')]
    L += LICENCE
    return boite(x, y, w, h, '<h2>Mentions légales</h2><div class="leg">' + ''.join(f'<p><b>{a} :</b> {b}</p>' for a, b in L) + '</div>', classe)
def qr(texte, but):
    """Un code à scanner ordinaire, vers une adresse."""
    import segno
    m = [list(l) for l in segno.make(texte, error='m', micro=False).matrix]; n = len(m)
    d = ''.join(f'M{x} {y}h1v1h-1z' for y, l in enumerate(m) for x, v in enumerate(l) if v)
    return f'<svg viewBox="-3 -3 {n+6} {n+6}" shape-rendering="crispEdges" role="img" aria-label="Code à scanner pour {but}"><rect x="-3" y="-3" width="{n+6}" height="{n+6}" fill="#fff"/><path d="{d}" fill="#1B1610"/></svg>'
CSS_LEGAL = '.ours>h2:first-child{all:unset;display:block;font-family:Lora;font-weight:700;font-size:13pt;color:#FFF0BC;margin:0 0 1.6mm}.leg{columns:2;column-gap:8mm;font-size:8.6pt;line-height:1.27;color:#F1E9D6}.leg p{margin:0 0 .9mm;break-inside:avoid;font-size:inherit;line-height:inherit}.leg p>b:first-child{color:#FFF0BC}'
CSS_CARTE = CSS_LEGAL + '.flash{float:right;width:31mm;height:31mm;margin:0 0 0 4mm}.cartapp{position:absolute;filter:drop-shadow(0 1mm 1.4mm rgba(0,0,0,.35))}.rep{position:absolute;width:8mm;height:8mm;border-radius:50%;background:#C41627;color:#fff;border:.5mm solid #FFFDF5;font-weight:700;font-size:13pt;line-height:1;display:flex;align-items:center;justify-content:center}.lecture p{display:flex;gap:3mm;margin:0 0 3mm;line-height:1.22}.lecture .rep{position:static;flex:none}.lecture b{display:block}'
