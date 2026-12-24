"""Six maquettes « an tan lontan » pour les prochains numéros : rien n'est relu, rien n'est à publier.

    python3 magazine/maquettes/antan.py <dossier de sortie>      # num1 à num6, un index.html chacun

Les dessins sont neufs. Le livre qui a donné les sujets est protégé : ni texte, ni photo, ni visage repris."""
import sys
from pathlib import Path
MAG=Path(__file__).resolve().parent.parent; sys.path.insert(0,str(MAG))
from adultes import *
import adultes
ICI=Path(sys.argv[1]).resolve(); ICI.mkdir(parents=True,exist_ok=True)
for n in ('decors','polices','ornements'):
    if not (ICI/n).exists(): (ICI/n).symlink_to(MAG/n)
adultes.CSS+='''
.kr,.voc td:first-child,.bul{color:#B31224}
.projet{position:absolute;right:12mm;bottom:5mm;font-size:9.5pt;color:#6B6150;font-weight:600}
.etape{position:relative}.etape .lgd{position:absolute;left:0;top:74mm;width:90mm}.etape .n{position:absolute;left:3mm;top:3mm;width:9mm;height:9mm;background:var(--acc);color:#FFF8E6;font:700 15pt/9mm Lora;text-align:center;z-index:2}
.lgd p{margin:0}.lgd .kr{font-size:14.4pt;line-height:1.2;display:block}.lgd small{font-size:12pt;line-height:1.25;color:#4A4234}
.av{width:100%;border-collapse:collapse;font-size:14.4pt;line-height:1.2}.av th{text-align:left;font:700 13pt SS;padding:0 0 2mm;color:var(--acc)}.av td{padding:2.6mm 4mm 2.6mm 0;border-top:.25mm solid var(--fil);width:50%;vertical-align:top}.av small{display:block;font-size:11.4pt;color:#4A4234;font-weight:400}
.papl{background:#FFFDF2;box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.18);border:.3mm solid #D9C9A5;padding:7mm 9mm}.papl p{font-size:15pt;line-height:1.42;margin:0 0 2.4mm;color:#3A2A18;font-weight:600}
.cri p{margin:0}.cri .kr{font-family:Lora;font-size:19pt;line-height:1.15;display:block}.cri small{font-size:12.4pt;color:#4A4234}
body .page .projet.g{right:auto;left:12mm}.hab{white-space:nowrap;font-size:14pt}
'''
FIN='<p class="projet">Maquette : kréyòl et faits à relire</p>'
def page(n,serie,p,suite,i): 
    d=ICI/f'num{n}'; d.mkdir(exist_ok=True); ecrire(d,[p+(FIN.replace('projet','projet g') if i%2 else FIN) if i>1 else p],'Klavyé Kréyòl, '+serie.upper(),[suite],serie,[i])
LIG='<p class="lig"><i></i></p>'

# 1 la une du B1
page(1,'b1',couverture(('#4A2444','#FFD98A','#FFF3E0'),'Niveau B1','Le magazine pour discuter en kréyòl guadeloupéen','N° 2 · Mensuel · Gratuit','La canne, an tan lontan',['Du champ à l\'usine','Le travail : hier et aujourd\'hui','Faire parler nos grands-parents'],'train_canne',98,'').replace('object-fit:cover','object-fit:cover;object-position:96% 100%').replace('width:210mm;height:297mm;object-fit','width:210mm;height:203mm;object-fit'),('',''),1)

# 2 B1 du champ à l'usine
ET=[('cabrouets','50% 100%','Bèf té ka chayé kann-la.','Les bœufs transportaient la canne. La charrette s\'appelle un cabrouet.'),('chalands','100% 100%','Bato té ka pòté kann-la asi dlo-la.','Des bateaux portaient la canne sur l\'eau.'),('train_canne','100% 100%','Tren-la té ka alé lizin-la.','Le train allait jusqu\'à l\'usine.'),('train_canne','0% 40%','Adan lizin-la, yo té ka fè sik.','Dans l\'usine, on faisait du sucre.')]
def et(i,x,y,l,pos,k,f): return f'<div class="b etape" style="position:absolute;left:{x}mm;top:{y}mm;width:90mm;height:76mm"><b class="n">{i}</b><div style="width:90mm;height:52mm;overflow:hidden;box-shadow:.7mm 1.1mm 0 rgba(16,32,42,.2)">{decor(l,"width:90mm;height:52mm;display:block"+(";transform:scale(1.7);transform-origin:0% 42%" if i==4 else ""),pos)}</div><div class="lgd" style="top:55mm">{"<p>"+KR(k)+"</p>"}<small>{f}</small></div></div>'
page(2,'b1',rub('An tan lontan',"Du champ à l'usine","Avant les camions, la canne faisait un long voyage. Suivez-la, image après image.")
 +''.join(et(i+1,12+96*(i%2),62+78*(i//2),*e) for i,e in enumerate(ET))
 +boite(12,220,90,60,f'<h2>Derrière les images</h2><p>Ce voyage est beau à dessiner. Le travail, lui, était très dur : couper la canne en plein soleil, pour peu d\'argent.</p><p style="margin:0">{KR("té ka")} raconte ce qui se faisait tous les jours, autrefois.</p>','jaune')
 +boite(108,220,90,60,f'<h2><span class="cr">✎</span> À vous de demander</h2><p>Posez cette question à une personne âgée, puis notez sa réponse.</p><p>{KR("Ki travay ou té ka fè ?")}<br><small>Quel travail faisiez-vous ?</small></p>{LIG}','exo'),('cabrouets','Lire'),6)

# 3 A2 avant / maintenant
AV=[('Nou té ka maché.','Nous marchions.','Nou ka pran vwati.','Nous prenons la voiture.'),('Yo té ka ékri lèt.','Ils écrivaient des lettres.','Yo ka voyé on sms.','Ils envoient un SMS.'),('Granmanman té ka rakonté kont.','Grand-mère racontait des contes.','Nou ka gadé télévizyon.','Nous regardons la télévision.')]
EX=[('An ka maché.','je marche'),('Ou ka jwé.','tu joues'),('Yo ka chayé dlo.','ils portent de l\'eau')]
page(3,'a2',rub('An tan lontan','La rue, hier et aujourd\'hui',"Une automobile, des passants, des maisons à balcon : c'est la rue Schœlcher, à Pointe-à-Pitre, au temps des grands-parents.")
 +fenetre(12,62,186,78,'rue_schoelcher',pp(NINA,26,70,.92)+pp(ALBE,96,70,.92,inv=True),'50% 100%').replace('object-position:50% 100%;position','object-position:50% 92%;position')
 +bulle(kr('Ou té ka pran vwati, Albè ?'),'left:58mm;top:80mm;width:36mm',('g',4.4,'bas',.75))
 +boite(12,150,186,68,'<h2>Avant, maintenant</h2><table class="av"><tr><th>'+kr('An tan lontan')+'</th><th>'+kr('Jòdijou')+'</th></tr>'+''.join(f'<tr><td>{KR(a)}<small>{b}</small></td><td>{KR(c)}<small>{d}</small></td></tr>' for a,b,c,d in AV)+'</table>','clair')
 +boite(12,228,70,53,f'<h2>La règle</h2><p>{KR("ka")} : cela se passe maintenant, ou d\'habitude.</p><p style="margin:0">{KR("té ka")} : cela se passait autrefois. Ajoutez {KR("té")}, c\'est tout.</p>','jaune')
 +boite(88,228,110,53,'<h2><span class="cr">✎</span> Remontez le temps</h2>'+''.join(f'<p class="lig" style="margin:0 0 1mm"><span style="white-space:nowrap;width:44mm;flex:none">{KR(a)}</span><i></i><small>{b}</small></p>' for a,b in EX),'exo'),('rue_schoelcher','Comparer'),6)

# 4 A2 la lettre
LET=['Bonjou manman,','An byen. An ka travay toulong jounné, mé an kontan.','Ki nouvèl a zòt ? Ès papa pli byen ?','An ké vin vwè zòt lanné ki ka vini.','An ka bo zòt fò.','Ti Jan']
LET[1]='An byen. An ni on travay é an ka rété Pari.'
page(4,'a2',rub('Lire et écrire',"Une lettre par l'hydravion","Autrefois, le courrier d'outre-mer arrivait par la mer, puis par les airs. L'avion se posait sur l'eau, à Pointe-à-Pitre.")
 +fenetre(12,64,186,74,'hydravion','','50% 60%')
 +boite(12,146,116,76,''.join(f'<p>{kr(t)}</p>' for t in LET),'papl')
 +boite(134,146,64,76,'<h2>Les mots</h2><table class="voc">'+''.join(f'<tr><td>{kr(a)}</td><td>{b}</td></tr>' for a,b in [('on lèt','une lettre'),('lapòs','la poste'),('faktè','le facteur'),('on avyon','un avion'),('nouvèl','des nouvelles')])+'</table>','clair')
 +boite(12,232,186,49,f'<h2><span class="cr">✎</span> Répondez à Ti Jan</h2><p>Dites bonjour, donnez une nouvelle, finissez par {KR("An ka bo-w fò.")}</p>{LIG*2}','exo'),('hydravion','Écrire'),12)

# 5 A1 les marchandes
CR=[('ananas','#E08A1E','Mi bèl zannanna !','Regardez, de beaux ananas !'),('poisson','#E0662E','Pwason fré, vini vwè !','Du poisson frais, venez voir !'),('banane','#F2B632','Bannann ! On éwo kilo-la !','Bananes ! Un euro le kilo !')]
page(5,'a1',rub('Une page à crier','Les cris des marchandes',"Pas de prix affiché, pas de micro : autrefois, la marchande appelait les clients avec sa voix.")
 +fenetre(12,62,186,84,'marche_trois_rivieres',pp(TITIN,50,76,1.0)+pp(LUDO,152,76,1.0,inv=True),'50% 100%')
 +bulle(kr('Vini vwè ! Mi bèl mango !'),'left:78mm;top:90mm',('g',4.4,'bas',.75))+bulle(kr('Ki pri ?'),'right:62mm;top:106mm',('d',4.4,'bas',.75))
 +''.join(boite(12+63.5*i,156,59,64,svg('-70 -58 140 122',decoupe(n,0,2,92,c,True),'width:100%;height:27mm;margin:0 auto 2mm')+f'<p>{KR(k)}</p><small>{f}</small>','clair cri','text-align:center') for i,(n,c,k,f) in enumerate(CR))
 +boite(12,230,112,51,f'<h2><span class="cr">✎</span> Inventez votre cri</h2><p>Que vendez-vous ? Commencez par {KR("Mi bèl")}, puis criez votre phrase à voix haute.</p><p class="lig">{KR("Mi bèl")} <i></i></p>{LIG}','exo')
 +boite(130,230,68,51,f'<h2>Le petit mot</h2><p style="margin:0">{KR("Mi")} montre quelque chose : voici, regardez. {KR("Mi mango !")}, voici des mangues !</p>','jaune'),('marche_trois_rivieres','Jouer'),13)

# 6 A1 les habits
TX,TY,K=105,188,3.55
def et6(x,y,mot,fr,x2,y2,cote):
    ax=x+52 if cote=='g' else x
    return plein(f'<path d="M{ax} {y+8}L{x2} {y2}" stroke="#FFFDF5" stroke-width="1.7"/><path d="M{ax} {y+8}L{x2} {y2}" stroke="#0E5C73" stroke-width=".7"/><circle cx="{x2}" cy="{y2}" r="1.7" fill="#C41627" stroke="#FFFDF5" stroke-width=".6"/>'), boite(x,y,52,16,f'<p style="margin:0;line-height:1.15">{KR(mot)}<br><small style="font-size:12pt">{fr}</small></p>','clair hab','padding:1.5mm 4mm')
L=[et6(142,72,'on mouchwa madras','un foulard de madras',116,103,'d'),et6(16,112,'zanno','des boucles d\'oreilles',89.5,130,'g'),et6(16,144,'on kolyé','un collier',95,156,'g'),et6(142,146,'on chimiz blan','une chemise blanche',122,176,'d')]
page(6,'a1',rub('Les mots','Les habits de Man Titin',"Pour la fête, Man Titin s'habille comme sa grand-mère. Apprenez le nom de chaque chose.")
 +fenetre(12,62,186,130,'marche_trois_rivieres',pp(TITIN,TX-12,TY-59,1.85),'0% 100%')
 +''.join(a for a,_ in L)+''.join(b for _,b in L)
 +boite(12,202,90,79,'<h2>Les couleurs</h2><table class="voc">'+''.join(f'<tr><td><span style="display:inline-block;width:6mm;height:5mm;background:{c};border:.3mm solid #8A5E34;margin-right:2mm;vertical-align:-.6mm"></span>{kr(a)}</td><td>{b}</td></tr>' for a,b,c in [('wouj','rouge','#C41627'),('jòn','jaune','#F2B632'),('vè','vert','#1F6B3A'),('blé','bleu','#24509A'),('blan','blanc','#FFFFFF')])+'</table>','clair')
 +boite(108,202,90,79,f'<h2><span class="cr">✎</span> Décrivez-vous</h2><p>Complétez avec un habit et une couleur.</p><p>{KR("An ni on chimiz blé.")}<br><small>J\'ai une chemise bleue.</small></p><p class="lig">{KR("An ni on")} <i></i></p><p class="lig">{KR("An ni")} <i></i></p>','exo'),('marche_trois_rivieres','Nommer'),7)
