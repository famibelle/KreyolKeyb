# La vidéo de promotion verticale

50 s, 1080 x 1920, 30 images/s, H.264 + AAC. Rien d'important sous y = 1640 :
Instagram recouvre le bas. Sons de l'application seulement, sans musique.

1. **Les captures.** `CapturePromoTest.kt` rend les vrais écrans et les sons de
   `Carillon` sans téléphone, avec Robolectric. Depuis `android_keyboard/` :

       <gradle> :app:testDebugUnitTest --tests '*CapturePromo*' -Pplanche=<captures> -PplancheCartes

   Le clavier doit proposer ce que propose l'application publiée : la CI
   régénère le dictionnaire, qui diffère donc de celui du dépôt. Travailler dans
   une copie de `android_keyboard/` avec les `assets/` de l'APK publié.
2. **Le badge.** `node badge.js <captures>/badge.png <GoogleSans-500.ttf>`.
   La police vient de fonts.googleapis.com (« Google Sans », 500).
3. **La table.** `table/rendre.js` (mode d'emploi en tête) joue la partie avec
   les vraies cartes « kaz » et « zannanna » et leur dos, rendus à l'étape 1.
   Ce jeu de cartes n'est pas imprimé : la scène ne montre ni boîte ni nom.
4. **Le montage.** `pip install pillow numpy fonttools brotli`, `ffmpeg`, puis
   `python3 promo.py <captures> <sortie.mp4>` (moins d'une minute). Des instants
   ajoutés à la fin donnent des images fixes : `... sortie.mp4 12.5 31`.

Ajoutés au montage, et non capturés : le doigt, sa traînée (première scène
seulement), le soulignement de « kréyòl », la route en miniature du voyage. Les
pluies de papier de Lyannaj et de la pochette sont coupées d'un fondu, pour ne
rien montrer qui ressemble à un feu d'artifice.

La carte ne s'incline sous le pouce que dans le carnet, après un quart de
seconde d'appui (`LecteurCartes`), pas dans la pochette : d'où les deux captures.
