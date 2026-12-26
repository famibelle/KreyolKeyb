"""Les pages 9 et 10 du A1 (la grande image) et du A2 (le jeu de l'oie). Rien à découper : elles se jouent sur papier et sur un téléphone.

La page 9 est au recto, la page 10 au verso de la même feuille : elles ne se voient jamais ensemble, chacune se lit seule.
La page 10 donne toutes les réponses. [CARTES] : (dessin, mot, sens, phrase) ; [D] : dessin -> svg.
"""
import hashlib, json, os, random, re, subprocess, sys, tempfile
from pathlib import Path
from PIL import Image
from adultes import boite, kr, KR, decor, svg, bois
from personnages import pose, plat

CACHE = Path(__file__).resolve().parent / 'boites.json'      # les boîtes des dessins, mesurées par le navigateur, refaites quand un dessin change
AIR = {'soleil', 'soley', 'lalin', 'zetwal', 'lannuit', 'pluie', 'eau', 'dife', 'mizik', 'lanme'}      # ce qui ne pose pas sur le sol
def mesurer(D):
    """Où commence et finit chaque dessin : on le pose alors sur une étagère sans le voir flotter. Au pixel, car getBBox ignore les découpes."""
    n = Path(sys.argv[0]).resolve().parent.name; tout = json.loads(CACHE.read_text()) if CACHE.exists() else {}; vu = tout.setdefault(n, {})
    cle = {k: hashlib.sha1(re.sub(r'(id="|url\(#)[^")]*', '', d).encode()).hexdigest()[:10] for k, d in D.items()}
    neuf = [k for k in D if vu.get(k, [''])[0] != cle[k]]
    if neuf:
        with tempfile.TemporaryDirectory() as t:
            (Path(t) / 'a.html').write_text('<!DOCTYPE html><meta charset="utf-8"><style>body{margin:0;background:none}svg{display:block}</style>' + ''.join(f'<svg data-n="{k}" viewBox="-150 -128 300 256" width="600" height="512">{D[k]}</svg>' for k in neuf))
            (Path(t) / 'm.js').write_text("const {chromium}=require('playwright');(async()=>{const b=await chromium.launch(),p=await b.newPage({viewport:{width:600,height:512}});await p.goto('file://'+process.argv[2]+'/a.html');"
                "for(const s of await p.$$('svg'))await s.screenshot({path:process.argv[2]+'/'+await s.getAttribute('data-n')+'.png',omitBackground:true});await b.close()})()")
            env = dict(os.environ); env.setdefault('NODE_PATH', subprocess.run(['npm', 'root', '-g'], capture_output=True, text=True).stdout.strip())
            subprocess.run(['node', f'{t}/m.js', t], check=True, env=env)
            for k in neuf:
                a = Image.open(f'{t}/{k}.png').getchannel('A').point(lambda v: 255 if v > 90 else 0).getbbox()      # sans l'ombre légère
                vu[k] = [cle[k], a[0] / 2 - 150, a[1] / 2 - 128, (a[2] - a[0]) / 2, (a[3] - a[1]) / 2]
        CACHE.write_text(json.dumps(dict(sorted(tout.items())), ensure_ascii=False, indent=1) + '\n')
    return {k: vu[k][1:] for k in D}
def poser(d, b, x, y, h, l=99, ombre=True):
    """Le dessin [d], de boîte [b], le pied en (x, y), haut de [h] au plus et large de [l] au plus. Rend le svg et son coin haut gauche."""
    k = min(h / b[3], l / b[2]); w = b[2] * k
    o = f'<ellipse cx="{x+.8:.1f}" cy="{y:.1f}" rx="{w*.46:.1f}" ry="{min(1.5, w*.05):.1f}" fill="#10202A" opacity=".28"/>' if ombre else ''
    return o + f'<g transform="translate({x-(b[0]+b[2]/2)*k:.2f} {y-(b[1]+b[3])*k:.2f}) scale({k:.4f})">{d}</g>', (x - w / 2, y - b[3] * k)

# ---------- A1 : la grande image ----------
def etagere(y, h=9, c=('#C98F45', '#A9713A')):
    """Une planche en pleine largeur, et sa tranche."""
    return f'<path d="M-2 {y+h}H188V{y+h+3}H-2Z" fill="#10202A" opacity=".28"/>' + bois(f'M-2 {y-3}H188V{y+1.5}H-2Z', c[0]) + bois(f'M-2 {y+1.5}H188V{y+h}H-2Z', c[1])
def fond(y, c, h=70):
    """Ce qui ferme l'étal sous une planche : on ne voit pas les corps au travers."""
    return f'<path d="M0 {y}H186V{y+h}H0Z" fill="{c}"/>' + ''.join(f'<path d="M{x} {y}V{y+h}" stroke="#10202A" stroke-width=".5" opacity=".16"/>' for x in range(15, 186, 26))
def numeros_de(CARTES, graine):
    n = list(range(1, len(CARTES) + 1)); random.Random(graine).shuffle(n); return {c[0]: i for c, i in zip(CARTES, n)}
def pastille(n, x, y): return f'<circle cx="{x+.4:.1f}" cy="{y+.6:.1f}" r="4.3" fill="#10202A" opacity=".35"/><circle cx="{x:.1f}" cy="{y:.1f}" r="4.2" fill="#C41627" stroke="#FFFDF5" stroke-width=".8"/><text x="{x:.1f}" y="{y+1.9:.1f}" text-anchor="middle" font-size="5.4" font-weight="700" fill="#fff">{n}</text>'
def grande_image(titre, CARTES, D, graine, lieu, couches, points={}, pos='50% 50%', haut=100):
    """[couches] : du fond vers l'avant, du svg ou un objet (dessin, x, pied, hauteur, option). [points] : ce que l'on montre du doigt, dessin -> (x, y, bout du trait)."""
    B, N = mesurer(D), numeros_de(CARTES, graine); o, past, vus = '', '', set(points)
    for c in couches:
        if isinstance(c, str): o += c; continue
        n, x, y, h, *q = c; q = q[0] if q else {}
        s, (gx, gy) = poser(D[n], B[n], x, y, h, q.get('l', 99), q.get('ombre', True)); o += s; vus.add(n)
        past += pastille(N[n], max(6, gx + q.get('dx', 0)), max(6, gy + 2 + q.get('dy', 0)))
    assert vus == {c[0] for c in CARTES}, vus ^ {c[0] for c in CARTES}
    past += ''.join((f'<path d="M{x} {y}L{a} {b}" stroke="#FFFDF5" stroke-width="2"/><path d="M{x} {y}L{a} {b}" stroke="#C41627" stroke-width="1"/>' if (a, b) != (x, y) else '') + pastille(N[n], x, y) for n, (x, y, a, b) in points.items())
    mots = sorted((c[1] for c in CARTES), key=lambda w: w)
    return (f'<div class="rub seul">{titre}</div><div class="b" style="left:12mm;top:21.5mm;width:186mm;font-size:14.4pt;line-height:1.25">Douze mots se cachent dans cette image. Dites-les à voix haute, et trouvez leur numéro.</div>'
        + f'<div class="b" style="left:12mm;top:30mm;width:186mm;height:180mm;overflow:hidden">{decor(lieu, f"position:absolute;left:0;top:0;width:100%;height:{haut}%", pos)}{svg("0 0 186 180", o + past, "position:absolute;inset:0;width:100%;height:100%")}</div>'
        + boite(12, 219, 186, 62, '<h2><span class="cr">✎</span> Quel numéro ?</h2><div class="gi">' + ''.join(f'<p><b class="kr">{kr(w)}</b><i></i></p>' for w in mots) + '</div><p style="margin:1mm 0 0;font-size:12pt">Les réponses sont à la page suivante.</p>', 'exo'))
def verifier(CARTES, D, graine, jeu):
    B, N = mesurer(D), numeros_de(CARTES, graine); L = sorted(CARTES, key=lambda c: N[c[0]]); o = ''
    for n, w, f, p in L:
        o += f'<tr><td><b class="nn">{N[n]}</b></td><td>{svg("0 0 24 13", poser(D[n], B[n], 12, 12.6, 12, 22, False)[0], "width:24mm;height:13mm")}</td><td><b class="kr">{kr(w)}</b></td><td>{f}</td><td>{KR(p)}</td></tr>'
    return ('<div class="rub seul">Les réponses, et une phrase à dire</div><div class="b" style="left:12mm;top:21.5mm;width:186mm;font-size:14.4pt;line-height:1.25">Lisez chaque ligne. Puis cachez une colonne avec la main, et retrouvez ce qu\'elle disait.</div>'
        + f'<div class="b" style="left:12mm;top:36mm;width:186mm"><table class="gv"><tr><th></th><th></th><th>En kréyòl</th><th>En français</th><th>Une phrase</th></tr>{o}</table></div>'
        + boite(12, 252, 186, 29, f'<h2>À deux</h2><p style="margin:0">{jeu}</p>', 'jaune', 'font-size:12.8pt;line-height:1.26'))

# ---------- A2 : le jeu de l'oie ----------
C, L_, H_, PX, PY = 4, 43.2, 36.4, 47.6, 40.6      # quatre cases par rang, leur taille et leur pas (mm)
def oie(titre, CARTES, D, lieu, defis, evenements, graine, pos='50% 50%'):
    """Vingt-quatre cases en serpent : douze images, six défis, quatre surprises, le départ et l'arrivée."""
    assert (len(CARTES), len(defis), len(evenements)) == (12, 6, 4)
    B, r = mesurer(D), random.Random(graine); im = CARTES[:]; r.shuffle(im); de, ev = list(enumerate(defis, 1)), list(evenements)
    motif = 'IDIEIIDIIEDIIDIEIIDIED'; assert (motif.count('I'), motif.count('D'), motif.count('E')) == (12, 6, 4)
    def centre(i): li, c = divmod(i, C); return 12 + (c if li % 2 == 0 else C - 1 - c) * PX, 38 + li * PY
    pts = [(x + L_ / 2, y + H_ / 2) for x, y in map(centre, range(24))]
    ruban = f'<path d="M' + 'L'.join(f'{x:.1f} {y:.1f}' for x, y in pts) + '" fill="none" stroke="{}" stroke-width="{}" stroke-linejoin="round"/>'
    o = svg('0 0 210 297', ruban.format('#8A5E34', 17) + ruban.format('#E3C68A', 15.4), 'position:absolute;inset:0;width:210mm;height:297mm')
    for i in range(24):
        x, y = centre(i); t = 'X' if i in (0, 23) else motif[i - 1]; num = f'<u>{i+1}</u>'
        if t == 'I': n = im.pop(0)[0]; dedans, cls = num + svg('0 0 40 32', poser(D[n], B[n], 20, 30, 26, 32, n not in AIR)[0], 'position:absolute;left:1.2mm;top:1.6mm;width:40mm;height:32mm'), 'oi'
        elif t == 'D': k, (q, _) = de.pop(0); dedans, cls = f'{num}<b>Défi {k}</b><span>{q}</span>', 'od'
        elif t == 'E': a, b = ev.pop(0); dedans, cls = f'{num}<span>{a}</span><b>{b}</b>', 'oe'
        else: dedans, cls = (f'<strong>{kr("Annou ay !")}</strong><span>Départ</span>' if i == 0 else f'<strong>{kr("Nou rivé !")}</strong><span>Arrivée</span>'), 'ox'
        o += f'<div class="b oc {cls}" style="left:{x:.1f}mm;top:{y:.1f}mm;width:{L_}mm;height:{H_}mm">{dedans}</div>'
    return (f'<div style="position:absolute;inset:0;opacity:.42">{decor(lieu, "width:100%;height:100%;display:block", pos)}</div><div class="rub seul">{titre}</div>'
        + '<div class="b" style="left:12mm;top:21.5mm;width:186mm;font-size:14pt;line-height:1.2;background:#FFFDF7;padding:1mm 2mm">Une image : dites le mot, puis une phrase. Règles et réponses à la page suivante.</div>' + o)
def regles(CARTES, D, defis, seul):
    B = mesurer(D)
    mots = ''.join(f'<div>{svg("0 0 18 15", poser(D[n], B[n], 9, 14.4, 13.6, 17, False)[0], "width:18mm;height:15mm;flex:none")}<p><b class="kr">{kr(w)}</b> <span>{f}</span><em class="kr">{kr(p)}</em></p></div>' for n, w, f, p in CARTES)
    return ('<div class="rub seul">Les règles, et les réponses</div>'
        + boite(12, 27, 186, 56, '<h2>Comment jouer</h2><div style="columns:2;column-gap:8mm"><p>À deux ou plus. Un dé, et une pièce ou une graine chacun. Pas de dé ? Votre voisin dit un chiffre, de un à six.</p><p><b>Une image :</b> le mot, puis une phrase.</p><p><b>Un défi :</b> répondez en kréyòl.</p><p>C\'est bon ? Restez là. Sinon, reculez de deux cases. Le premier arrivé gagne.</p><p style="margin:0">' + f'<b>Seul ?</b> {seul}</p></div>', 'jaune', 'font-size:13pt;line-height:1.27')
        + '<div class="b" style="left:12mm;top:89mm;width:186mm"><h2 style="margin:0 0 1mm">Les douze images</h2><div class="om">' + mots + '</div></div>'
        + boite(12, 222, 186, 59, '<h2>Les six défis : une réponse possible</h2><div class="or">' + ''.join(f'<p><b class="nn">{i}</b><span><small>{q}</small><br>{KR(a)}</span></p>' for i, (q, a) in enumerate(defis, 1)) + '</div>', 'clair', 'font-size:12.6pt;line-height:1.2'))
CSS_JEUX = '''
.gi{display:grid;grid-template-columns:repeat(4,1fr);gap:1.6mm 7mm}.gi p{display:flex;align-items:flex-end;gap:2mm;margin:0;font-size:15pt;height:11mm}.gi{margin:-3mm 0 3.4mm}.gi i{flex:1;border-bottom:.35mm solid #4A4234;min-width:8mm}
.gv{width:100%;border-collapse:collapse;font-size:12.8pt;line-height:1.16}.gv th{text-align:left;font-size:11pt;color:#4A4234;padding:0 0 1mm}.gv td{border-top:.25mm solid var(--fil);padding:1.2mm 3mm 1.2mm 0;vertical-align:middle;height:16.6mm}.gv td:nth-child(1){width:9mm}.gv td:nth-child(2){width:28mm}.gv td:nth-child(3){width:35mm;font-size:16pt}.gv td:nth-child(4){width:39mm}
.gv .nn,.or .nn{display:inline-block;width:7mm;height:7mm;line-height:7mm;text-align:center;background:var(--acc);color:#fff;font-size:11.5pt}
.oc{background:#FFFDF7;border:.5mm solid #8A5E34;padding:2mm 2.6mm;display:flex;flex-direction:column;justify-content:center;text-align:center;font-size:12pt;line-height:1.17}.oc u{position:absolute;left:0;top:0;min-width:7mm;padding:0 1mm;height:6.4mm;line-height:6.4mm;background:#3E2910;color:#fff;font-size:11pt;font-weight:700;text-decoration:none;text-align:center;z-index:2}
.oc b{font-size:12.4pt}.od{background:#FBE6B5}.od b{color:#8A1220;margin-bottom:.6mm}.oe{background:#DCEBE4}.oe b{color:#1B5A34;margin-top:.8mm}.ox{background:var(--acc);color:#fff}.ox strong{font:700 17pt/1.1 Lora}.ox span{font-weight:600}
.om{margin-top:4.5mm;display:grid;grid-template-columns:1fr 1fr;gap:0 7mm}.om>div{display:flex;align-items:center;gap:3mm;border-top:.25mm solid var(--fil);height:19.8mm}.om p{margin:0;font-size:12.4pt;line-height:1.18}.om p b{font-size:15.4pt}.om em{display:block;font-style:normal;font-weight:600}
.or{display:grid;grid-template-columns:1fr 1fr;gap:1.8mm 7mm}.or p{display:flex;gap:2.4mm;margin:0}.or .nn{flex:none}
'''
def brancher():
    import adultes
    adultes.CSS += CSS_JEUX
