"""Hors-série du 31 décembre : quatre pages pour souhaiter la bonne année en kréyòl.

    python3 magazine/fabriquer.py hs-n01

Les formules de vœux sont écrites pour le magazine : le corpus n'en contient pas. À faire relire avant de publier."""
import sys, random
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages = []
AN = 2027

def lucioles(n, x0, y0, x1, y1, graine):
    """Des lucioles, chacune dans son halo. Pas de feu d'artifice : le ciel reste calme."""
    r = random.Random(graine); o = ''
    for _ in range(n):
        x, y, t = r.uniform(x0, x1), r.uniform(y0, y1), r.uniform(.6, 1.1)
        o += f'<g transform="translate({x:.1f} {y:.1f})" fill="#FFE27A"><circle r="{3.6*t:.2f}" opacity=".13"/><circle r="{1.9*t:.2f}" opacity=".3"/><circle r="{.75*t:.2f}" fill="#FFF6C8"/></g>'
    return o
def table(y):
    """La table du 31 : une nappe de madras, des fruits et des verres."""
    nappe = f'<path d="M-4 {y}H214V300H-4Z" fill="#F4E9D2"/>' + ''.join(f'<path d="M{x} {y}V300" stroke="{c}" stroke-width="{l}" opacity=".8"/>' for x0, c, l in ((4, '#C41627', 5), (13, '#1F6B3A', 2.4), (19, '#F2B632', 2.4)) for x in range(x0, 214, 26))
    nappe += ''.join(f'<path d="M-4 {q}H214" stroke="{c}" stroke-width="{l}" opacity=".55"/>' for q, c, l in ((y + 9, '#C41627', 5), (y + 17, '#1F6B3A', 2.4), (y + 23, '#F2B632', 2.4), (y + 34, '#C41627', 5)))
    bord = f'<path d="M-4 {y-1}H214V{y+4}H-4Z" fill="#10202A" opacity=".4" filter="url(#uflou)"/>'
    fruits = [('koko', 7, 20, '#6A4225', .46), ('ananas', 56, 31, '#E08A1E', .53), ('mango', 106, 19, '#E8A02E', .44), ('banane', 156, 24, '#F2B632', .4), ('koko', 205, 20, '#6A4225', .46)]
    return bord + nappe + f'<path d="M-4 {y}H214" stroke="#FFFBF0" stroke-width="1"/>' + ''.join(sol(x, y + 6, t * .34, 1.6) + decoupe(n, x, y + 6 - t * b, t, c) for n, x, t, c, b in fruits)

# 1 couverture
pages.append(couverture(('#16264F', '#FFE08A', '#FFF3D6'), 'Spécial', 'Le magazine du kréyòl guadeloupéen', '31 décembre 2026 · Gratuit', 'Les vœux en kréyòl', ['Souhaiter la bonne année', 'Dire ses résolutions', 'Une carte à remplir et à envoyer'], 'place_victoire_nuit', 88,
    pp(LUDO, 31, 250, 1.12) + pp(TITIN, 81, 250, 1.12) + pp(ALBE, 131, 250, 1.12, inv=True) + pp(NINA, 181, 250, 1.12, inv=True) + table(250) + lucioles(16, 6, 122, 204, 178, 4)))

# 2 souhaiter
VOEUX = [('Bon lanné !', 'Bonne année !'), ('An ka swété-w on bon lanné.', 'Je te souhaite une bonne année. Je vous souhaite une bonne année.'), ('An ka swété-zòt santé é lapé.', 'Je vous souhaite à tous la santé et la paix.'), ('Mèsi, ou menm osi !', 'Merci, vous aussi !')]
SOUHAITS = [('santé', 'la santé'), ('lapé', 'la paix'), ('jwa', 'la joie'), ('chans', 'la chance'), ('kouraj', 'du courage'), ('lanmou', "de l'amour")]
pages.append(rub('Souhaiter', 'Bon lanné !', "Une phrase suffit. Dites-la en regardant la personne, puis attendez sa réponse.", pos='50% 60%')
    + fenetre(12, 62, 186, 74, 'grande_anse_nuit', pp(NINA, 28, 66, .94) + pp(TITIN, 158, 66, .94, inv=True) + lucioles(9, 70, 40, 116, 66, 9), '50% 60%')
    + bulle(kr('Bon lanné, Man Titin !'), 'left:62mm;top:72mm', ('g', 4.4, 'bas', .75)) + bulle(kr('Mèsi, Nina. Ou menm osi !'), 'right:62mm;top:91mm', ('d', 4.4, 'bas', .75))
    + boite(12, 146, 186, 62, '<h2>Quatre phrases pour ce soir</h2><table class="voc">' + ''.join(f'<tr><td style="width:46%">{kr(a)}</td><td>{b}</td></tr>' for a, b in VOEUX) + '</table>', 'clair voeux')
    + boite(12, 218, 112, 63, f'<h2><span class="cr">✎</span> Composez votre vœu</h2><p class="deb">{KR("An ka swété-w")}…</p><div class="choix">' + ''.join(f'<p><b class="kr">{kr(a)}</b><small>{b}</small></p>' for a, b in SOUHAITS) + f'</div><p class="lig"><i></i></p>', 'exo compo')
    + boite(130, 218, 68, 63, f'<h2>À un, à plusieurs</h2><p>{KR("swété-w")} : à une seule personne, tu ou vous.</p><p>{KR("swété-zòt")} : à plusieurs, toute la famille ou tout le quartier.</p><p style="margin:0">{KR("é")} veut dire « et ».</p>', 'jaune', 'font-size:13pt;line-height:1.3'))

# 3 les résolutions
RESO = [(NINA, 'An ké aprann dansé.', "J'apprendrai à danser."), (LUDO, 'An ké manjé plis légim.', 'Je mangerai plus de légumes.'), (TITIN, 'An ké vwè fanmi an mwen pli souvan.', 'Je verrai ma famille plus souvent.'), (ALBE, 'An pé ké fimé ankò.', 'Je ne fumerai plus.')]
EXO = [('An ka aprann kréyòl.', "j'apprends le kréyòl", 'An ké aprann kréyòl.'), ('An ka vwè zanmi an mwen.', 'je vois mes amis', 'An ké vwè zanmi an mwen.'), ('An ka dòmi bonnè.', 'je me couche tôt', 'An ké dòmi bonnè.')]
for *_, r in EXO: kr(r)
pages.append(rub('La règle du numéro', 'Demain commence par ké', f"Une résolution, c'est du futur. En kréyòl, il tient en deux lettres, <b>juste devant</b> le verbe.")
    + ''.join(boite(12 + 47.2 * i, 62, 44.4, 78, f'<div class="mini">{decor("les_saintes_nuit", "position:absolute;inset:0;width:100%;height:100%", "50% 60%")}{svg("0 0 44 44", pp(q, 22, 51, .76), "position:absolute;inset:0;width:100%;height:100%")}</div><p>{KR(a)}</p><small>{b}</small>', 'reso') for i, (q, a, b) in enumerate(RESO))
    + boite(12, 150, 90, 60, f'<h2>Deux formes à retenir</h2><table class="voc"><tr><td>{kr("An ké manjé")}</td><td>je mangerai</td></tr><tr><td>{kr("An pé ké manjé")}</td><td>je ne mangerai pas</td></tr></table><p style="margin:3mm 0 0">Le verbe ne change jamais. Pour dire non, {KR("pé")} se place devant {KR("ké")}.</p>', 'jaune')
    + boite(108, 150, 90, 60, '<h2><span class="cr">✎</span> Passez au futur</h2>' + ''.join(f'<p class="q">{KR(a)} <small>{b}</small></p><p class="lig"><i></i></p>' for a, b, _ in EXO), 'exo futur')
    + boite(12, 220, 186, 46, '<h2><span class="cr">✎</span> Mes trois résolutions</h2>' + ''.join(f'<p class="lig"><b>{i}</b> {KR("An ké")} <i></i></p>' for i in (1, 2, 3)), 'clair mes')
    + boite(12, 269, 150, 12, '<b>Solutions :</b> ' + ' '.join(f'{i}. {r}' for i, (_, _, r) in enumerate(EXO, 1)), '', 'font-size:11pt;line-height:1.3;color:#4A4234'))

# 4 la carte
ligne = lambda t, fr: f'<p class="lig"><span class="ou">{t}</span> <i></i><small>{fr}</small></p>'
pages.append('<div class="rub seul">Votre carte de vœux</div>'
    + '<p class="modemploi">Écrivez à la main, prenez la carte en photo, envoyez-la. Imprimée, elle se découpe en suivant le bord.</p>'
    + f'<div class="b cvoeux" style="left:12mm;top:42mm;width:186mm;height:142mm">{decor("grande_anse_nuit", "position:absolute;inset:0;width:100%;height:100%", "50% 75%")}'
    + svg('0 0 186 142', lucioles(14, 8, 30, 178, 62, 21), 'position:absolute;inset:0;width:100%;height:100%')
    + f'<h2>{kr("Bon lanné")} {AN}&nbsp;!</h2><div class="papier4">' + ligne('Pour', 'le nom de la personne') + ligne(KR('An ka swété-w'), 'je te souhaite, je vous souhaite') + ligne(KR('An ké'), 'ma promesse pour cette année') + ligne('De la part de', 'votre nom') + '</div></div>'
    + boite(12, 196, 186, 40, '<div class="inst">' + qr(PLAY + 'hs-n01', 'installer Klavyé Kréyòl Karukera') + f'<div><p><b style="font-size:15pt">Et par message ?</b></p><p>Avec le clavier Klavyé Kréyòl Karukera, la plupart des accents s\'ajoutent tout seuls. Gratuit, pour téléphone Android.</p><p>Trois magazines pour continuer : famibelle.github.io/KreyolKeyb</p></div></div>', 'jaune')
    + mentions(243, 40, SOURCES, 'Lora et Source Sans 3', 12, 186, 'oursclair'))

import adultes; adultes.CSS += '''
.voeux .voc td{font-size:14pt;padding:2.1mm 2mm 2.1mm 0;line-height:1.2}.voeux .voc td:first-child{font-family:Lora;font-size:16pt}.voeux{padding-top:7mm}.kr,.voc td:first-child{color:#B31224}
.compo{padding-top:6mm}.compo .lig{min-height:9mm;margin:0}.futur{padding-top:6mm}.page:nth-of-type(2) .folio{right:auto;left:11mm;flex-direction:row}
.deb{margin:0 0 1.6mm;font-size:16pt}.choix{display:grid;grid-template-columns:repeat(3,1fr);gap:1.6mm 3mm}.choix p{margin:0;background:var(--ton);padding:1.3mm 2.4mm;line-height:1.15}.choix b{font-size:14pt;display:block}.choix small{font-size:11pt;color:#4A4234}
.reso{background:var(--ton)}.reso .mini{position:relative;height:44.4mm;overflow:hidden}.reso p{margin:2.4mm 3mm .8mm;font-size:14.4pt;line-height:1.18}.reso small{display:block;margin:0 3mm;font-size:11.4pt;line-height:1.2;color:#4A4234}
.futur .q{margin:0;font-size:12.8pt;line-height:1.2}.futur .q small{white-space:nowrap;font-size:10.4pt;color:#4A4234}.futur .lig{min-height:7mm;margin:0 0 1.6mm}.mes .lig{min-height:10.4mm;font-size:16pt;margin-bottom:1.4mm}.mes .lig>b:first-child{color:var(--acc);font-family:Lora}
.modemploi{position:absolute;left:12mm;top:24mm;width:186mm;margin:0;font-size:14pt;line-height:1.3;color:#3B3226}
.cvoeux{overflow:hidden;box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.18)}.b.cvoeux>h2:first-of-type{all:unset;position:absolute;left:0;right:0;top:8mm;text-align:center;font-family:Lora;font-weight:700;font-size:38pt;line-height:1;color:#FFF3D6}
.papier4{position:absolute;left:14mm;right:14mm;bottom:9mm;background:#FFFDF5;padding:4mm 8mm 5mm;box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.3)}.papier4 .lig{font-size:15pt;min-height:14mm;margin:0;position:relative;padding-bottom:4.4mm;flex-wrap:nowrap}.papier4 .lig small{position:absolute;right:0;bottom:0;font-size:9.4pt;color:#5A4B33}.papier4 .ou{width:auto;white-space:nowrap}
'''
SUITE = [('', ''), ('les_saintes_nuit', 'Souhaiter'), ('place_victoire_nuit', 'Promettre'), ('', 'Envoyer')]
ecrire(ICI, pages, 'Klavyé Kréyòl, spécial 31 décembre', SUITE, 'hs', range(1, 5))
