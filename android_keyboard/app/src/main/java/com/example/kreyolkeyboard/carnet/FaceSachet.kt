package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.exp

/**
 * Ce qui ne bouge pas sur le sachet de [Dechirure], rendu une fois en images.
 *
 * Porté de LuxKeyb (27.22.0), à la demande du propriétaire : « prends ce
 * sachet en modèle mais garde le madras ». Le modèle donne la construction :
 * une soudure de métal brossé avec sa fente de suspension, le nom en grand,
 * un bandeau, l'éventail de dos devant un paysage de papier, une pastille qui
 * compte les cartes. Ce qui est d'ici :
 *
 * - le film est **le madras** ([Dechirure.MADRAS]), pas un rouge uni ; les
 *   rayons derrière l'éventail l'éclairent sans le cacher ;
 * - le paysage est **la pointe des Châteaux**, sa croix et son écume, là où
 *   le modèle met un château fort et des collines ;
 * - tout ce qui est imprimé est en français, ou le nom de la collection.
 *
 * Tout est rendu quand le sachet prend sa taille, dans des images un peu plus
 * grandes que lui ([marge]) pour que les plans puissent glisser, et rendu à la
 * mémoire quand il quitte l'écran : rien ne se recalcule à chaque image. Le
 * contour pincé est **peint dedans** une fois pour toutes, sur un canevas
 * logiciel, où un découpage ne coûte rien ; à l'écran on ne découpe jamais
 * autrement qu'en rectangle (voir [Dechirure.dessinerPochette]).
 *
 * Les coordonnées sont celles d'un sachet de 280 × 420 : [x] et [y] les
 * ramènent à la taille réelle.
 */
internal class FaceSachet(
    private val context: Context,
    /** Ce qu'on ouvre, en haut : la collection, « Mot du jour », « Chanté Nwèl ». */
    private val titre: String,
    private val nombre: Int,
    /** « carte » ou « cartes », accordé par l'appelant. */
    private val mot: String,
    /** Le pictogramme de la provenance, dans le coin ; rien s'il n'y en a pas. */
    private val picto: String?,
    /** La taille d'un dp de tissage, en pixels : plus petite sur la vignette de l'accueil. */
    private val fil: Float
) {
    var largeur = 0f; private set
    var hauteur = 0f; private set
    /** L'unité de la maquette : un point d'un sachet de 280 de large. */
    var k = 0f; private set
    /** Ce que les images débordent du sachet de chaque côté, pour le glissement des plans. */
    var marge = 0f; private set

    /** Le film, les rayons et les bords irisés. */
    var face: Bitmap? = null; private set
    /** Le plan du fond : la mer et la pointe des Châteaux, qui glissent peu. */
    var fond: Bitmap? = null; private set
    /** L'écume de papier de devant, qui glissent plus que l'éventail. */
    var devant: Bitmap? = null; private set
    /** L'ombrage en cylindre et les deux soudures, avec leurs stries au repos. */
    var ombrage: Bitmap? = null; private set
    /** Les stries des soudures en pleine lumière, que [Dechirure] n'allume que sous la lampe (idée 4). */
    var stries: Bitmap? = null; private set
    /** Les textes, les bandeaux, la pastille et le repère du jeu : ce que le voile ne doit pas effacer. */
    var textes: Bitmap? = null; private set
    /** Les plis et le grain du film, en blanc. */
    var plis: Bitmap? = null; private set
    /** L'ombre portée, déjà floutée ; voir [margeOmbre]. */
    var ombre: Bitmap? = null; private set
    var margeOmbre = 0f; private set

    /** Les bandes irisées, dans le repère du sachet, pour leur reflet (idée 11). */
    val bandes = Path()

    /** Le centre de l'éventail, dans le repère du sachet. */
    val eventailX get() = largeur / 2f
    val eventailY get() = y(196f)

    fun x(u: Float) = u * k
    fun y(v: Float) = v / 420f * hauteur

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val police: Typeface by lazy {
        runCatching { Typeface.createFromAsset(context.assets, "fonts/sachet_titre.ttf") }
            .getOrDefault(Typeface.DEFAULT_BOLD)
    }

    /**
     * Rend les images pour un sachet de [l] × [h]. [contour] est le sachet entier,
     * serti et pincé, dans son propre repère ; [ligne] la ligne de déchirure et
     * [basSoudure] le haut de la soudure du bas, depuis le haut du sachet.
     */
    fun preparer(l: Float, h: Float, contour: Path, ligne: Float, basSoudure: Float) {
        liberer()
        largeur = l; hauteur = h; k = l / 280f; marge = x(14f)
        face = image { c -> dessinerFace(c, contour, ligne, basSoudure) }
        fond = image { c -> dessinerPointe(c) }
        devant = image { c -> dessinerDevant(c) }
        ombrage = image { c ->
            dessinerOmbrage(c, contour, ligne, basSoudure)
            c.clipPath(contour)
            dessinerSoudures(c, ligne, basSoudure, false)
        }
        stries = image { c -> c.clipPath(contour); dessinerSoudures(c, ligne, basSoudure, true) }
        textes = image { c -> c.clipPath(contour); dessinerTextes(c, basSoudure) }
        plis = image { c -> dessinerPlis(c, ligne, basSoudure) }
        dessinerOmbre()
    }

    fun liberer() {
        listOf(face, fond, devant, ombrage, stries, textes, plis, ombre).forEach { it?.recycle() }
        face = null; fond = null; devant = null; ombrage = null; stries = null
        textes = null; plis = null; ombre = null
        bandes.reset()
    }

    private fun image(dessin: (Canvas) -> Unit): Bitmap {
        val b = Bitmap.createBitmap(
            (largeur + 2 * marge).toInt().coerceAtLeast(1),
            (hauteur + 2 * marge).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val c = Canvas(b)
        c.translate(marge, marge)
        dessin(c)
        return b
    }

    private fun dessinerFace(c: Canvas, contour: Path, ligne: Float, basSoudure: Float) {
        madras(c)
        // Les rayons derrière l'éventail (idée 12) : clairs une fois sur deux,
        // ils s'éteignent vers les bords et laissent lire le tissage dessous.
        val rayons = Path()
        val r = x(420f)
        val n = 22
        for (i in 0 until n) {
            val a0 = i * 360f / n
            rayons.moveTo(eventailX, eventailY)
            rayons.arcTo(RectF(eventailX - r, eventailY - r, eventailX + r, eventailY + r), a0, 180f / n)
            rayons.close()
        }
        p.shader = RadialGradient(
            eventailX, eventailY, x(260f),
            intArrayOf(Color.argb(190, 255, 244, 214), Color.argb(70, 255, 236, 190), Color.argb(0, 255, 236, 190)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        c.drawPath(rayons, p)
        p.shader = null
        // Les bords irisés : une bande d'écume et une de lagon, en quart de cercle, depuis le coin en haut à gauche
        // et le coin en bas à droite.
        val haut = 0f to ligne
        val bas = largeur to basSoudure
        fun arc(cx: Float, cy: Float, r0: Float, r1: Float, depart: Float): Path {
            val a = Path()
            a.arcTo(RectF(cx - r1, cy - r1, cx + r1, cy + r1), depart, 90f, true)
            a.arcTo(RectF(cx - r0, cy - r0, cx + r0, cy + r0), depart + 90f, -90f)
            a.close()
            a.op(contour, Path.Op.INTERSECT)
            return a
        }
        val blanches = listOf(
            arc(haut.first - x(20f), haut.second, x(40f), x(46f), 0f),
            arc(bas.first + x(20f), bas.second, x(40f), x(46f), 180f)
        )
        val bleues = listOf(
            arc(haut.first - x(20f), haut.second, x(49f), x(54f), 0f),
            arc(bas.first + x(20f), bas.second, x(49f), x(54f), 180f)
        )
        p.color = Color.WHITE
        blanches.forEach { c.drawPath(it, p); bandes.addPath(it) }
        p.color = LAGON
        bleues.forEach { c.drawPath(it, p); bandes.addPath(it) }
    }

    /**
     * Le madras du sachet, le même tissage que partout ([Dechirure.MADRAS]) :
     * la **chaîne** opaque, la **trame** translucide et décalée, si bien que
     * les croisements foncent tout seuls, et un fil blanc au bord de chaque
     * bande verte. Les largeurs sont en [fil] : le carreau garde sa taille à
     * l'œil d'un téléphone à une tablette.
     */
    private fun madras(c: Canvas) {
        val x0 = -marge
        val x1 = largeur + marge
        val y0 = -marge
        val y1 = hauteur + marge
        val m = Paint()
        m.color = Dechirure.MADRAS_SAFRAN
        c.drawRect(x0, y0, x1, y1, m)
        val bandes = Dechirure.MADRAS
        for (chaine in booleanArrayOf(true, false)) {
            var o = if (chaine) x0 else y0
            val fin = if (chaine) x1 else y1
            var i = if (chaine) 0 else Dechirure.DECALAGE_TRAME
            fun bande(de: Float, a: Float) =
                if (chaine) c.drawRect(de, y0, a, y1, m) else c.drawRect(x0, de, x1, a, m)
            while (o < fin) {
                val (teinte, large) = bandes[i % bandes.size]
                val l = large * fil
                if (teinte != Dechirure.MADRAS_SAFRAN) {
                    m.color = teinte; m.alpha = if (chaine) 255 else 128
                    bande(o, o + l)
                    if (teinte == Dechirure.MADRAS_VERT) {
                        m.color = Color.WHITE; m.alpha = if (chaine) 204 else 128
                        bande(o - 2f * fil, o)
                    }
                }
                o += l; i++
            }
        }
    }

    /**
     * Le plan du fond : la mer et la pointe des Châteaux, ses rochers déchirés
     * et la croix sur le plus haut, à droite, là où l'éventail les laisse
     * voir. Le lieu est déjà dans les fenêtres du carnet ([Paysages]).
     */
    private fun dessinerPointe(c: Canvas) {
        // La mer, un horizon net.
        p.color = MER
        c.drawRect(x(-20f), y(206f), x(300f), y(292f), p)
        p.color = LAGON
        c.drawRect(x(-20f), y(206f), x(300f), y(206f) + x(1.6f), p)
        // La pointe : des pans de roche cassés, jamais un cône. Coordonnées
        // en points de la maquette, hauteur au-dessus de l'horizon.
        fun roche(teinte: Int, vararg pts: Pair<Float, Float>) {
            p.color = teinte
            val r = Path().apply {
                moveTo(x(pts.first().first), y(292f))
                pts.forEach { (a, h) -> lineTo(x(a), y(206f) - x(h)) }
                lineTo(x(pts.last().first), y(292f)); close()
            }
            c.drawPath(r, p)
        }
        roche(ROCHE_LOIN, 262f to -3f, 268f to 7f, 276f to 10f, 283f to 22f, 300f to 24f)
        roche(ROCHE, 204f to -8f, 212f to 5f, 219f to 8f, 224f to 25f, 230f to 29f, 234f to 47f, 241f to 58f,
            254f to 59f, 258f to 46f, 263f to 41f, 266f to 22f, 271f to 17f, 274f to 3f, 279f to -6f)
        // Les faces au soleil.
        roche(ROCHE_CLAIRE, 234f to 47f, 241f to 58f, 247f to 58f, 243f to 34f, 247f to 18f, 241f to 2f, 243f to -14f)
        roche(ROCHE_CLAIRE, 212f to 5f, 219f to 8f, 221f to -2f, 217f to -14f)
        // La croix.
        p.color = ECUME
        val cx = x(248f)
        val pied = y(206f) - x(59f)
        c.drawRect(cx - x(1.3f), pied - x(25f), cx + x(1.3f), pied + x(1f), p)
        c.drawRect(cx - x(7f), pied - x(19f), cx + x(7f), pied - x(16.4f), p)
        // À gauche, la Désirade, longue et plate, posée sur l'horizon.
        p.color = ROCHE_LOIN
        c.drawPath(Path().apply {
            moveTo(x(4f), y(206f))
            lineTo(x(12f), y(206f) - x(7f)); lineTo(x(40f), y(206f) - x(8f)); lineTo(x(56f), y(206f)); close()
        }, p)
    }

    /** Le plan de devant : l'écume en papier découpé, qui passe devant le bas de l'éventail. */
    private fun dessinerDevant(c: Canvas) {
        // Trois lames, de la plus lointaine à la plus proche : la vague monte
        // doucement et casse d'un coup, comme un papier qu'on aurait cranté.
        fun lame(teinte: Int, base: Float, creux: Float, pas: Float, depart: Float, bas: Float) {
            val bord = Path().apply {
                var u = depart
                moveTo(x(u), y(base))
                while (u < 304f) {
                    cubicTo(x(u + pas * 0.42f), y(base), x(u + pas * 0.62f), y(base - creux * 0.5f), x(u + pas * 0.72f), y(base - creux))
                    cubicTo(x(u + pas * 1.02f), y(base - creux * 0.95f), x(u + pas * 0.98f), y(base - creux * 0.1f), x(u + pas), y(base))
                    u += pas
                }
            }
            val lame = Path(bord).apply { lineTo(x(304f), y(bas)); lineTo(x(-24f), y(bas)); close() }
            p.color = teinte
            p.setShadowLayer(x(5f), 0f, -x(1.5f), Color.argb(80, 0, 30, 50))
            c.drawPath(lame, p)
            p.clearShadowLayer()
            p.style = Paint.Style.STROKE
            p.strokeWidth = x(1f)
            p.color = Color.argb(150, 150, 130, 100)
            c.drawPath(bord, p)
            p.style = Paint.Style.FILL
        }
        lame(LAGON, 262f, 11f, 62f, -50f, 300f)
        lame(LAGON_CLAIR, 274f, 11f, 74f, -24f, 300f)
        lame(ECUME, 288f, 13f, 68f, -62f, 300f)
    }

    /** L'ombrage en cylindre et la taille pincée (idée 6) : le sachet est bombé, pas plat. */
    private fun dessinerOmbrage(c: Canvas, contour: Path, ligne: Float, basSoudure: Float) {
        p.color = Color.BLACK
        p.shader = LinearGradient(
            0f, 0f, largeur, 0f,
            intArrayOf(
                Color.argb(87, 40, 0, 0), Color.argb(20, 40, 0, 0), Color.argb(26, 255, 255, 255),
                Color.argb(0, 0, 0, 0), Color.argb(31, 40, 0, 0), Color.argb(97, 40, 0, 0)
            ),
            floatArrayOf(0f, 0.1f, 0.3f, 0.55f, 0.88f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(-marge, ligne, largeur + marge, basSoudure, p)
        p.shader = LinearGradient(0f, ligne, 0f, ligne + x(22f), Color.argb(64, 40, 0, 0), 0, Shader.TileMode.CLAMP)
        c.drawRect(-marge, ligne, largeur + marge, ligne + x(22f), p)
        p.shader = LinearGradient(0f, basSoudure - x(22f), 0f, basSoudure, 0, Color.argb(71, 40, 0, 0), Shader.TileMode.CLAMP)
        c.drawRect(-marge, basSoudure - x(22f), largeur + marge, basSoudure, p)
        p.shader = null
        // Le liseré clair le long des bords.
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(1.2f)
        p.color = Color.argb(77, 255, 255, 255)
        c.drawPath(contour, p)
        p.style = Paint.Style.FILL
    }

    /**
     * Les étages de lecture : le nom, le bandeau, et en bas la pastille du
     * nombre. Chaque texte est mesuré et réduit s'il ne tient pas.
     */
    private fun dessinerTextes(c: Canvas, basSoudure: Float) {
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        val utile = largeur - x(28f)
        fun ajuster(taille: Float, texte: String, place: Float = utile) {
            t.textSize = taille
            val w = t.measureText(texte)
            if (w > place) t.textSize = taille * place / w
        }
        fun contourne(texte: String, cx: Float, by: Float, epaisseur: Float) {
            t.style = Paint.Style.STROKE
            t.strokeJoin = Paint.Join.ROUND
            t.strokeWidth = epaisseur
            t.color = ENCRE
            t.setShadowLayer(x(2f), 0f, x(2f), Color.argb(120, 40, 0, 0))
            c.drawText(texte, cx, by, t)
            t.clearShadowLayer()
            t.style = Paint.Style.FILL
            t.color = Color.WHITE
            c.drawText(texte, cx, by, t)
        }
        // 1. Le nom.
        t.typeface = police
        ajuster(x(33f), titre, x(196f))
        contourne(titre, largeur / 2f, y(75f), x(6f))
        // 2. Ce que c'est.
        p.color = Color.argb(199, 38, 20, 12)
        c.drawRect(-marge, y(87f), largeur + marge, y(104f), p)
        p.color = Color.argb(217, 255, 255, 255)
        c.drawRect(-marge, y(87f), largeur + marge, y(87f) + x(0.8f), p)
        c.drawRect(-marge, y(104f) - x(0.8f), largeur + marge, y(104f), p)
        t.typeface = Typeface.DEFAULT_BOLD
        t.letterSpacing = 0.27f
        ajuster(x(9.5f), BANDEAU)
        t.color = Color.WHITE
        c.drawText(BANDEAU, largeur / 2f, y(98.8f), t)
        t.letterSpacing = 0f
        // 3. Le décor : dans [face], [fond] et [devant].
        // 4. Le bandeau bas, ses coins et la pastille du nombre.
        val y0 = y(358f)
        val y1 = y(388f)
        p.color = Color.argb(199, 38, 20, 12)
        c.drawRect(-marge, y0, largeur + marge, y1, p)
        p.color = Color.argb(230, 255, 255, 255)
        c.drawRect(-marge, y0, largeur + marge, y0 + x(1f), p)
        c.drawRect(-marge, y1 - x(1f), largeur + marge, y1, p)
        p.color = assombrir(Dechirure.MADRAS_ROUGE, 0.12f)
        c.drawPath(Path().apply { moveTo(-marge, y(346f)); lineTo(x(42f), basSoudure); lineTo(-marge, basSoudure); close() }, p)
        c.drawPath(Path().apply { moveTo(largeur + marge, y(346f)); lineTo(largeur - x(42f), basSoudure); lineTo(largeur + marge, basSoudure); close() }, p)
        // Le médaillon d'édition, ton sur ton, dans le coin de droite.
        val mx = largeur - x(14f)
        val my = y(381f)
        p.color = Color.argb(140, 150, 10, 25)
        c.drawCircle(mx, my, x(8.5f), p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(0.8f)
        p.color = Color.argb(230, 150, 10, 25)
        c.drawCircle(mx, my, x(6f), p)
        for (i in 0 until 8) {
            val a = i * Math.PI / 4
            val co = kotlin.math.cos(a).toFloat()
            val si = kotlin.math.sin(a).toFloat()
            c.drawLine(mx + co * x(2f), my + si * x(2f), mx + co * x(4.6f), my + si * x(4.6f), p)
        }
        p.style = Paint.Style.FILL
        // La pastille : le chiffre se lit sans lire le mot.
        val chiffre = nombre.toString()
        t.typeface = Typeface.DEFAULT_BOLD
        t.textSize = x(15f)
        val largeurMot = t.measureText(mot)
        val r = x(11.5f)
        val ensemble = 2 * r + x(7f) + largeurMot
        val px = largeur / 2f - ensemble / 2f + r
        val py = (y0 + y1) / 2f
        p.color = Dechirure.MADRAS_ROUGE
        c.drawCircle(px, py, r, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(2.2f)
        p.color = Color.WHITE
        c.drawCircle(px, py, r, p)
        p.style = Paint.Style.FILL
        t.typeface = police
        t.textSize = x(if (chiffre.length > 1) 13f else 16f)
        t.color = Color.WHITE
        c.drawText(chiffre, px, py + t.textSize * 0.35f, t)
        t.typeface = Typeface.DEFAULT_BOLD
        t.textSize = x(15f)
        t.textAlign = Paint.Align.LEFT
        c.drawText(mot, px + r + x(7f), py + x(5.3f), t)
        t.textAlign = Paint.Align.CENTER
        // Le repère de la provenance, dans le coin de la soudure, sur une pastille sombre.
        if (picto != null) {
            p.color = Color.argb(217, 26, 26, 26)
            c.drawRoundRect(largeur - x(44f), x(7f), largeur - x(12f), x(27f), x(5f), x(5f), p)
            t.typeface = Typeface.DEFAULT
            t.textSize = x(13f)
            t.color = Color.WHITE
            c.drawText(picto, largeur - x(28f), x(22f), t)
        }
    }

    /**
     * Les deux soudures (idée 4). En haut, de l'acier brossé, du bord jusqu'aux
     * pointillés ; en bas, le film écrasé, teinté. Deux rangs de stries
     * claires et sombres, et un pli qui ondule à peine. Avec [allumees], les
     * seules stries claires, à pleine force, chacune un peu différente de sa
     * voisine : [Dechirure] les montre sous la lampe seulement, si bien
     * qu'elles s'allument une à une quand la lumière passe.
     */
    private fun dessinerSoudures(c: Canvas, ligne: Float, basSoudure: Float, allumees: Boolean) {
        for (haut in listOf(true, false)) {
            val y0 = if (haut) -marge else basSoudure
            val y1 = if (haut) ligne else hauteur + marge
            if (!allumees) {
                // Opaque : le pinceau garde sinon la transparence du dernier trait.
                p.color = Color.BLACK
                if (haut) {
                    p.shader = LinearGradient(
                        0f, 0f, 0f, ligne,
                        intArrayOf(0xFFC9CFD3.toInt(), 0xFF7E878C.toInt(), 0xFF9AA3A9.toInt(), 0xFF5D666B.toInt()),
                        floatArrayOf(0f, 0.45f, 0.7f, 1f), Shader.TileMode.CLAMP
                    )
                } else p.color = Color.argb(46, 120, 0, 10)
                c.drawRect(-marge, y0, largeur + marge, y1, p)
                p.shader = null
            }
            val ya = (if (haut) 0f else basSoudure) + x(5f)
            val yb = (if (haut) ligne else hauteur) - x(4f)
            val milieu = (ya + yb) / 2f
            for ((a, b) in listOf(ya to milieu - x(1f), milieu + x(1f) to yb)) {
                var sx = x(2f)
                var i = 0
                while (sx < largeur - x(1f)) {
                    if (allumees) {
                        p.color = Color.argb((255 * (0.7f + 0.3f * kotlin.math.sin(i * 1.7f + a / k))).toInt(), 255, 255, 255)
                        c.drawRect(sx, a, sx + x(1.5f), b, p)
                    } else {
                        p.color = Color.argb(36, 255, 255, 255)
                        c.drawRect(sx, a, sx + x(1.5f), b, p)
                        p.color = if (haut) Color.argb(115, 30, 36, 40) else Color.argb(89, 40, 0, 0)
                        c.drawRect(sx + x(1.5f), a, sx + x(3f), b, p)
                    }
                    sx += x(3f); i++
                }
            }
            if (allumees) continue
            // Les deux filets du pli, qui ondulent à peine : un film, pas une règle.
            val yf = if (haut) ligne else basSoudure
            p.style = Paint.Style.STROKE
            p.strokeWidth = x(1f)
            for ((dy, teinte) in listOf(0f to Color.argb(191, 255, 255, 255), 1.4f to Color.argb(115, 60, 0, 0))) {
                val pli = Path()
                var px = 0f
                while (px <= largeur + x(4f)) {
                    val u = px / k
                    val py = yf + x(dy) + x(0.6f * kotlin.math.sin(u * 0.23f) + 0.3f * kotlin.math.sin(u * 0.071f + 1f))
                    if (px == 0f) pli.moveTo(px, py) else pli.lineTo(px, py)
                    px += x(4f)
                }
                p.color = teinte
                c.drawPath(pli, p)
            }
            p.style = Paint.Style.FILL
        }
    }

    /** Les plis et le grain du film (idée 3), tirés au sort avec une graine fixe : la même pochette, les mêmes plis. */
    private fun dessinerPlis(c: Canvas, ligne: Float, basSoudure: Float) {
        val r = java.util.Random(7L)
        var gx = x(1f)
        while (gx < largeur) {
            p.color = Color.argb((26 + r.nextFloat() * 36).toInt(), 255, 255, 255)
            c.drawRect(gx, ligne, gx + x(0.5f), basSoudure, p)
            gx += x(2f + r.nextFloat() * 1.4f)
        }
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        repeat(11) {
            val x0 = x(20f) + r.nextFloat() * (largeur - x(40f))
            val y0 = y(50f) + r.nextFloat() * (hauteur - y(110f))
            val l = x(22f + r.nextFloat() * 40f)
            val a = -0.9 + r.nextFloat() * 1.8
            val x1 = x0 + kotlin.math.cos(a).toFloat() * l
            val y1 = y0 + kotlin.math.sin(a).toFloat() * l
            val cx = (x0 + x1) / 2f + (r.nextFloat() - 0.5f) * x(14f)
            val cy = (y0 + y1) / 2f + (r.nextFloat() - 0.5f) * x(14f)
            val pli = Path().apply { moveTo(x0, y0); quadTo(cx, cy, x1, y1) }
            p.color = Color.argb(90, 90, 0, 0)
            p.strokeWidth = x(1.4f)
            c.save(); c.translate(x(1f), x(1f)); c.drawPath(pli, p); c.restore()
            p.color = Color.argb(242, 255, 255, 255)
            p.strokeWidth = x(0.8f + r.nextFloat() * 0.7f)
            c.drawPath(pli, p)
        }
        p.style = Paint.Style.FILL
        p.strokeCap = Paint.Cap.BUTT
    }

    /** L'ombre portée (idée 8), un rectangle arrondi flouté une seule fois. */
    private fun dessinerOmbre() {
        margeOmbre = x(40f)
        val b = Bitmap.createBitmap(
            (largeur + 2 * margeOmbre).toInt().coerceAtLeast(1),
            (hauteur + 2 * margeOmbre).toInt().coerceAtLeast(1),
            Bitmap.Config.ALPHA_8
        )
        val c = Canvas(b)
        val o = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(107, 0, 0, 0)
            maskFilter = BlurMaskFilter(x(13f), BlurMaskFilter.Blur.NORMAL)
        }
        c.drawRoundRect(
            margeOmbre + x(4f), margeOmbre + x(4f), margeOmbre + largeur - x(4f), margeOmbre + hauteur,
            x(14f), x(14f), o
        )
        ombre = b
    }

    /**
     * La taille pincée sous les soudures (idée 6) : de combien le bord rentre à
     * la hauteur [y], depuis le haut du sachet. Rien dans les soudures.
     */
    fun retrait(y: Float, ligne: Float, basSoudure: Float): Float {
        if (y < ligne || y > basSoudure) return 0f
        val s = x(8f)
        val a = (y - ligne) / s
        val b = (y - basSoudure) / s
        return x(3.2f) * (exp(-a * a) + exp(-b * b))
    }

    companion object {
        /**
         * Le sachet entier en une image, à plat et sans lumière, pour les
         * petites tailles ([com.example.kreyolkeyboard.SachetMadras]) : les
         * mêmes couches que la pochette qu'on déchire, donc le même objet.
         * [dos] est le dos d'une carte, déjà gravé à 86 points de large.
         *
         * Coûteux : hors du fil principal.
         */
        fun aplat(
            context: Context, titre: String, nombre: Int, mot: String, picto: String?,
            largeur: Int, hauteur: Int, dos: (Int) -> Bitmap
        ): Bitmap {
            val l = largeur.toFloat()
            val h = hauteur.toFloat()
            val s = FaceSachet(context, titre, nombre, mot, picto, l / 223f)
            val ligne = h * 0.10f
            val basSoudure = h - h * 24f / 420f
            // Le contour serti et pincé, aux proportions du grand.
            val dent = l * 4f / 223f
            val contour = Path().apply {
                moveTo(0f, 0f)
                val n = 37
                for (i in 0..n) lineTo(l * i / n, if (i % 2 == 0) 0f else dent)
                fun r(v: Float) = l * 3.2f / 280f * (exp(-((v - ligne) / (l * 8f / 280f)).let { it * it }) +
                    exp(-((v - basSoudure) / (l * 8f / 280f)).let { it * it }))
                fun bord(v: Float) = if (v < ligne || v > basSoudure) 0f else r(v)
                var v = dent
                while (v < h - dent) { lineTo(l - bord(v), v); v += 1f }
                for (i in n downTo 0) lineTo(l * i / n, if (i % 2 == 0) h else h - dent)
                v = h - dent
                while (v > dent) { lineTo(bord(v), v); v -= 1f }
                close()
            }
            s.preparer(l, h, contour, ligne, basSoudure)
            val image = Bitmap.createBitmap(largeur, hauteur, Bitmap.Config.ARGB_8888)
            val c = Canvas(image)
            val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            c.clipPath(contour)
            fun poser(b: Bitmap?) { b?.let { c.drawBitmap(it, -s.marge, -s.marge, p) } }
            poser(s.face)
            poser(s.fond)
            val carte = dos(s.x(86f).toInt().coerceAtLeast(1))
            for ((angle, ecart) in Dechirure.ECARTS_EVENTAIL) {
                c.save()
                c.translate(s.eventailX + s.x(ecart), s.eventailY + if (ecart != 0f) s.x(12f) else 0f)
                c.rotate(angle)
                c.drawBitmap(carte, -carte.width / 2f, -carte.height / 2f, p)
                c.restore()
            }
            carte.recycle()
            poser(s.devant)
            poser(s.ombrage)
            poser(s.textes)
            s.liberer()
            // La fente de suspension, puis les pointillés.
            p.color = 0xFF0B0F14.toInt()
            c.drawRoundRect(l / 2f - l * 0.072f, ligne / 2f - l * 0.022f, l / 2f + l * 0.072f, ligne / 2f + l * 0.022f, l * 0.022f, l * 0.022f, p)
            p.color = Color.WHITE
            var x = l * 0.03f
            while (x < l * 0.97f) {
                c.drawRect(x, ligne - l * 0.005f, minOf(x + l * 0.032f, l * 0.97f), ligne + l * 0.005f, p)
                x += l * 0.058f
            }
            return image
        }

        const val BANDEAU = "CARTES À COLLECTIONNER"
        private const val MER = 0xFF0B4F7A.toInt()
        private const val LAGON = 0xFF2FA9B8.toInt()
        private const val LAGON_CLAIR = 0xFFA9DDDB.toInt()
        private const val ECUME = 0xFFFBF6EA.toInt()
        private const val ROCHE = 0xFF5B4636.toInt()
        private const val ROCHE_CLAIRE = 0xFF9A7A58.toInt()
        private const val ROCHE_LOIN = 0xFF4C6473.toInt()
        private const val ENCRE = 0xFF2A130A.toInt()
    }
}
