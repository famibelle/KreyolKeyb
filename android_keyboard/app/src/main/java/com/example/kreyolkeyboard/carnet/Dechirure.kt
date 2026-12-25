package com.example.kreyolkeyboard.carnet

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import com.example.kreyolkeyboard.R
import kotlin.math.abs
import kotlin.math.max

/**
 * La pochette scellée d'une carte en papier, qu'on déchire du doigt avant de
 * voir ses cartes. Idées 23 et 25 de `IDEES-A-EXPLORER.md`, portées de
 * LuxKeyb (son état au `3129870d`).
 *
 * On glisse le doigt le long des pointillés ; la bande du haut se détache à
 * mesure, puis s'envole, et la pochette ordinaire ([Booster]) prend le
 * relais. Un simple appui déchire tout seul, pour qui ne glisse pas ou ne le
 * peut pas, et avec les animations réduites la pochette s'ouvre sans
 * attendre.
 *
 * Elle précède **chaque partie gagnée** : « la récompense se prend, elle ne
 * se reçoit pas ». LuxKeyb l'avait d'abord écartée, le retournement étant
 * déjà la récompense, puis le propriétaire l'a demandée le lendemain pour
 * tous les jeux. La carte d'accueil, elle, passe directement par [Booster] :
 * elle est offerte, pas gagnée.
 *
 * **Elle est en papier kraft, pas en film plastique.** Leur 45.2.0 l'a
 * repeinte en sachet de kiosque, brillant, à soudures cannelées et fente de
 * suspension. C'est un changement de matière, et la matière de ce carnet est
 * le papier : les trente paysages sont des feuilles découpées à grain et
 * tranche de kraft (voir la skill `direction-artistique`). Le sachet
 * plastifié reste l'idée 24, ouverte, et c'est au propriétaire de trancher.
 *
 * **Depuis le 2026-12-19, ce papier est imprimé madras**, à la demande du
 * propriétaire. Les couleurs ne sont pas choisies ici : elles sont relevées
 * sur l'image de madras de la lettre de décembre (les boules et le ruban),
 * safran dominant, rouge, or, orange et vert, avec les fils blancs. Trois
 * traitements ont été rendus et comparés avant le choix : le ruban de madras
 * sur le kraft, les bandes larges en papier découpé, et le tissu entier, qui
 * l'emporte parce que c'est le seul qu'on reconnaît sans qu'on l'explique.
 *
 * Le madras **s'arrête au sachet** : [KRAFT] habille toujours les vingt-quatre
 * portes du calendrier ([ChanteNwel]) et le dos de la carte qui monte de la
 * pochette.
 *
 * Le nom est passé sur une étiquette de papier crème, celle qu'on colle sur
 * un paquet : en or sur le safran, « Sanblé » ne se lisait plus.
 *
 * Le sachet ne porte pas le nom d'un jeu : une partie gagnée à n'importe
 * lequel des six ouvre la même pochette. Il porte celui de la collection,
 * **Sanblé**, forme attestée dans `creole_translations.json`.
 */
@SuppressLint("ViewConstructor")
class Dechirure(
    context: Context,
    private val nombre: Int,
    private val animations: Boolean,
    /** Le palier le plus haut de la pochette : la couleur de la lumière qui monte (idée 22). */
    private val meilleure: Rarete = Rarete.COMMUN,
    /**
     * Le nom gravé en or sur le sachet. Par défaut celui de la collection :
     * une pochette de fin de partie ne vient d'aucun jeu en particulier, les
     * six y mènent. Le mot du jour passe le sien (idée 31).
     */
    private val titre: String = NOM_DOS.lowercase().replaceFirstChar { it.uppercase() },
    private val surOuverte: () -> Unit
) : View(context) {

    private val d = resources.displayMetrics.density
    /** Le fond du madras : les bandes se posent dessus, voir [madras]. */
    private val couleur = MADRAS_SAFRAN

    /** Part déchirée, de 0 à 1 ; elle ne revient jamais en arrière. */
    var avance = 0f
        internal set(v) {
            field = v.coerceIn(0f, 1f)
            invalidate()
        }

    /**
     * Envol de la bande, de 0 à 1, une fois la déchirure finie : elle part
     * en haut à droite, opaque, et sort de l'écran. Elle s'effaçait en route,
     * ce qu'un morceau de papier ne fait pas (propriétaire, 2026-12-13).
     */
    private var envol = 0f
    private var finie = false

    private val corps = RectF()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val pointilles = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * d
        color = 0xCCFFFFFF.toInt()
        pathEffect = DashPathEffect(floatArrayOf(7f * d, 6f * d), 0f)
    }
    /** Le filet sombre qui double les pointillés : voir son usage dans [onDraw]. */
    private val filet = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f * d
        color = 0x70000000
        pathEffect = DashPathEffect(floatArrayOf(7f * d, 6f * d), 0f)
    }
    /**
     * La lueur qui court sur les pointillés : idée 19 de
     * `IDEES-A-EXPLORER.md`, reprise de Kyara. Elle montre où glisser sans
     * rien à lire, part du bout de la déchirure et file jusqu'au bord, puis
     * repart après un temps de repos. Elle se tait tant que le doigt est
     * posé (il sait déjà où aller) et n'existe pas avec les animations
     * réduites. Un dégradé centré sur l'origine, déplacé par le canevas : rien
     * à allouer à chaque image.
     */
    private val lueur = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.RadialGradient(
            0f, 0f, RAYON_LUEUR * d,
            intArrayOf(0xFFFFFFFF.toInt(), 0x99FFFFFF.toInt(), 0x00FFFFFF),
            floatArrayOf(0f, 0.28f, 1f),
            android.graphics.Shader.TileMode.CLAMP
        )
    }
    private val origineLueur = android.os.SystemClock.uptimeMillis()
    private var doigtPose = false
    /** Pour les captures : la position de la lueur dans sa course, de 0 à 1. */
    internal var phaseFigee: Float? = null

    private val consigne = context.getString(R.string.dechirer_consigne)

    /**
     * Le logo Potomitan au cœur du médaillon : notre [Ornement.dosOrne]
     * prend une image là où celui de LuxKeyb prend un emoji.
     */
    private val logo: Bitmap? = runCatching {
        android.graphics.BitmapFactory.decodeResource(resources, R.drawable.logo_potomitan)
    }.getOrNull()
    private val compte = context.resources.getQuantityString(R.plurals.dechirer_cartes, nombre, nombre)

    init {
        isClickable = true
        contentDescription = consigne
        setBackgroundColor(0xE6101418.toInt())
        if (!animations) post { finir() }
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val lw = w * 0.62f
        val lh = lw * 1.42f
        corps.set((w - lw) / 2f, (h - lh) / 2f - 20f * d, (w + lw) / 2f, (h + lh) / 2f - 20f * d)
        preparerFace()
    }

    /** La hauteur de la ligne de déchirure, à 15 % du haut de la pochette. */
    private val ligne get() = corps.top + corps.height() * 0.15f

    /**
     * L'heure de l'animation, en millisecondes depuis la pose : l'horloge, ou
     * [instantFige] pour les captures.
     */
    private fun instant(): Long = instantFige ?: (android.os.SystemClock.uptimeMillis() - origineLueur)

    /** Pour les captures : l'heure de l'animation, figée. */
    internal var instantFige: Long? = null

    /**
     * La pochette qui respire : idée 20 de `IDEES-A-EXPLORER.md`, reprise de
     * Kyara. Au repos, elle flotte de quelques points et penche d'un degré, et
     * son reflet glisse : un objet qu'on tient, pas une image. Elle se tient
     * immobile dès que le doigt la touche ou que la déchirure commence, et
     * toujours avec les animations réduites.
     */
    private fun respirer(c: Canvas) {
        if (!animations || finie || doigtPose || avance > 0f) { reflet = 0f; return }
        val t = instant() / 1000.0
        val flotte = kotlin.math.sin(2 * Math.PI * t / 3.2).toFloat()
        val penche = kotlin.math.sin(2 * Math.PI * t / 4.6).toFloat()
        c.translate(0f, flotte * 4f * d)
        c.rotate(penche * 1.2f, corps.centerX(), corps.bottom)
        reflet = kotlin.math.sin(2 * Math.PI * t / 5.4).toFloat() * 0.18f
    }

    /**
     * La déchirure qui brille : idée 21 de `IDEES-A-EXPLORER.md`, d'après la
     * déchirure de Kyara vue image par image. La partie déjà ouverte laisse
     * passer une lumière blanche, comme venue de l'intérieur, et un point plus
     * vif suit le bout de la déchirure, c'est-à-dire le doigt.
     */
    private fun lumiere(c: Canvas, coupe: Float) {
        if (avance <= 0f || envol >= 1f) return
        val force = 1f - envol
        val epais = 5f * d
        paintLumiere.shader = LinearGradient(
            0f, ligne - epais, 0f, ligne + epais,
            intArrayOf(0x00FFFFFF, 0xEEFFFFFF.toInt(), 0x00FFFFFF), null, Shader.TileMode.CLAMP
        )
        paintLumiere.alpha = (255 * force).toInt()
        c.drawRect(corps.left + 2f * d, ligne - epais, coupe, ligne + epais, paintLumiere)
        if (!finie) {
            c.save()
            c.translate(coupe, ligne)
            lueur.alpha = 255
            c.scale(1.3f, 1.3f)
            c.drawCircle(0f, 0f, RAYON_LUEUR * d, lueur)
            c.restore()
        }
    }
    private val paintLumiere = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Un éclat de papier qui vole quand la bande part : voir [creerEclats]. */
    private class Eclat(
        val x: Float, val y: Float, val vx: Float, val vy: Float,
        val angle: Float, val tourne: Float, val taille: Float, val couleur: Int
    )
    private val eclats = ArrayList<Eclat>()
    private val cheminEclat = Path()

    /**
     * Des dizaines d'éclats triangulaires, aux couleurs de la pochette et
     * blancs, jaillissent le long de la ligne vers le haut puis retombent
     * pendant l'envol de la bande, comme chez Kyara.
     */
    private fun creerEclats(graine: Long) {
        eclats.clear()
        val r = java.util.Random(graine)
        // Le sachet étant madras, le papier qui s'en détache l'est aussi : les
        // éclats prennent ses cinq couleurs plutôt qu'un brun décliné.
        val teintes = intArrayOf(
            MADRAS_SAFRAN, MADRAS_ROUGE, MADRAS_OR, MADRAS_ORANGE, MADRAS_VERT, Color.WHITE
        )
        repeat(NOMBRE_ECLATS) {
            eclats += Eclat(
                x = corps.left + r.nextFloat() * corps.width(),
                y = ligne + (r.nextFloat() - 0.5f) * 6f * d,
                vx = (r.nextFloat() - 0.5f) * corps.width() * 1.1f,
                vy = -(0.5f + r.nextFloat() * 0.9f) * corps.height(),
                angle = r.nextFloat() * 360f,
                tourne = (r.nextFloat() - 0.5f) * 900f,
                taille = (4f + r.nextFloat() * 6f) * d,
                couleur = teintes[r.nextInt(teintes.size)]
            )
        }
    }

    private fun dessinerEclats(c: Canvas) {
        if (eclats.isEmpty() || envol <= 0f || envol >= 1f) return
        val t = envol * DUREE_ENVOL / 1000f
        val g = corps.height() * 3.2f
        val alpha = (255 * (1f - envol * envol)).toInt()
        for (e in eclats) {
            val x = e.x + e.vx * t
            val y = e.y + e.vy * t + 0.5f * g * t * t
            c.save()
            c.translate(x, y)
            c.rotate(e.angle + e.tourne * t)
            cheminEclat.reset()
            cheminEclat.moveTo(0f, -e.taille)
            cheminEclat.lineTo(e.taille * 0.8f, e.taille * 0.6f)
            cheminEclat.lineTo(-e.taille * 0.7f, e.taille * 0.5f)
            cheminEclat.close()
            paintLumiere.shader = null
            paintLumiere.color = e.couleur
            paintLumiere.alpha = alpha
            c.drawPath(cheminEclat, paintLumiere)
            c.restore()
        }
    }

    /** Pour les captures : pose la déchirure à un instant donné. */
    internal fun figer(avance: Float, envol: Float, sortie: Float = 0f) {
        this.avance = avance
        if (envol > 0f) {
            finie = true
            if (eclats.isEmpty()) creerEclats(7L)
        }
        this.envol = envol
        this.sortie = sortie
        invalidate()
    }

    /** La sortie des cartes, de 0 à 1, une fois la bande partie : voir [colonne] et [dosSortant]. */
    private var sortie = 0f
    private val paintColonne = Paint(Paint.ANTI_ALIAS_FLAG)

    /**
     * Les cartes qui sortent de la pochette : idée 22 de `IDEES-A-EXPLORER.md`,
     * d'après Kyara vue image par image. Dès que la bande part, une colonne de
     * lumière monte de l'ouverture, à la couleur du palier le plus haut de la
     * pochette, comme [HaloRarete] le fait sur le dos : la lumière annonce la
     * meilleure carte avant qu'on la voie. Puis le dos de la première carte
     * sort, bordé de la même lueur, et la pochette glisse vers le bas en
     * s'effaçant ; [Booster] prend alors le relais.
     *
     * La carte reste **derrière** le corps du début à la fin : c'est la
     * pochette qu'on retire, la carte ne la traverse pas. Elle passait devant
     * à mi-course, quand le corps commençait à tomber, et le tiers encore
     * dedans surgissait d'un coup par-dessus (remarqué par le propriétaire,
     * 2026-12-13).
     */
    private fun colonne(c: Canvas) {
        if (sortie <= 0f) return
        val teinte = if (meilleure == Rarete.COMMUN) Color.WHITE else meilleure.couleur
        // La colonne : elle monte vite, tient, puis s'éteint à la fin.
        val monte = (sortie / 0.25f).coerceIn(0f, 1f)
        val eteint = 1f - ((sortie - 0.8f) / 0.2f).coerceIn(0f, 1f)
        val demi = corps.width() * 0.42f
        val haut = ligne - (ligne + 0f) * monte
        val a = (200 * monte * eteint).toInt()
        paintColonne.shader = LinearGradient(
            0f, ligne, 0f, haut,
            intArrayOf(Color.argb(a, Color.red(teinte), Color.green(teinte), Color.blue(teinte)),
                Color.argb(a / 3, Color.red(teinte), Color.green(teinte), Color.blue(teinte)), 0),
            floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(corps.centerX() - demi, haut, corps.centerX() + demi, ligne, paintColonne)
        // Le cœur plus clair de la colonne.
        paintColonne.shader = LinearGradient(
            0f, ligne, 0f, haut, Color.argb(a, 255, 255, 255), 0, Shader.TileMode.CLAMP
        )
        c.drawRect(corps.centerX() - demi * 0.35f, haut, corps.centerX() + demi * 0.35f, ligne, paintColonne)
        paintColonne.shader = null
    }

    /**
     * Le dos de la première carte, qui monte de l'intérieur : voir [colonne].
     *
     * Elle part juste sous l'ouverture : elle tient alors tout entière dans
     * le corps (1,17 largeur de pochette de haut, pour 1,21 sous la ligne).
     * Elle partait à 15 % de sa hauteur plus bas, et son bas dépassait sous
     * le bord dentelé, ce qui la faisait passer derrière la pochette au lieu
     * d'en sortir. Le dessin est en plus coupé au-dessus du bord : les dents
     * du serti ne laissent rien voir.
     */
    private fun dosSortant(c: Canvas) {
        if (sortie <= 0f) return
        val teinte = if (meilleure == Rarete.COMMUN) Color.WHITE else meilleure.couleur
        val k = ((sortie - 0.1f) / 0.4f).coerceIn(0f, 1f)
        val leve = 1f - (1f - k) * (1f - k) * (1f - k)
        val l = corps.width() * 0.8f
        val h = l * Ornement.HAUTEUR / Ornement.LARGEUR
        val dessus = ligne + h * 0.02f - leve * h * 0.67f
        c.save()
        c.clipRect(0f, 0f, width.toFloat(), corps.bottom - 8f * d)
        c.translate(corps.centerX() - l / 2f, dessus)
        // La lueur du palier autour du dos.
        for (i in 3 downTo 1) {
            paintColonne.style = Paint.Style.STROKE
            paintColonne.strokeWidth = i * 5f * d
            paintColonne.color = teinte
            paintColonne.alpha = (70 / i) * (255 * leve).toInt() / 255
            c.drawRoundRect(0f, 0f, l, h, 14f * d, 14f * d, paintColonne)
        }
        paintColonne.style = Paint.Style.FILL
        paintDos.alpha = 255
        c.drawBitmap(dosPret(l), 0f, 0f, paintDos)
        c.restore()
    }

    private val paintDos = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }

    /** Les dos déjà gravés, par largeur en pixels : voir [dosPret]. */
    private val dosEnBoite = HashMap<Int, Bitmap>()

    /**
     * Un dos gravé à la taille demandée, rendu une seule fois.
     *
     * [Ornement.dosOrne] est le dessin le plus cher de l'appli : trois
     * rosaces guillochées, une différence de chemins, la ferronnerie des
     * quatre angles, quarante perles et deux textes sur arc. LuxKeyb l'a
     * mesuré à 95 ms à cette taille-là (Skia en logiciel, 2026-12-14), et
     * leur sachet le redessinait **à chaque image** pendant que la carte
     * sort : le flottement avançait cinq fois par seconde au lieu de
     * soixante, visible à l'œil sur un Redmi.
     *
     * Rien là-dedans ne change d'une image à l'autre : ni la rareté, ni la
     * taille. On le rend donc une fois dans une image en mémoire, qu'il
     * suffit ensuite de poser, et qu'on rend à la mémoire quand la vue sort.
     * Notre pochette en papier n'a qu'un seul dos là où la leur en a quatre,
     * mais c'est le plus grand, et le correctif vaut pour lui seul.
     */
    private fun dosPret(largeur: Float): Bitmap {
        val l = largeur.toInt().coerceAtLeast(1)
        dosEnBoite[l]?.let { return it }
        val h = (l * Ornement.HAUTEUR / Ornement.LARGEUR).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        val toile = Canvas(bmp)
        toile.scale(l / Ornement.LARGEUR, h / Ornement.HAUTEUR)
        Ornement.dosOrne(toile, meilleure, KRAFT, NOM_DOS, logo)
        dosEnBoite[l] = bmp
        return bmp
    }

    /**
     * L'image suivante du repos, demandée sur la seule zone du sachet.
     *
     * Une pochette est une vue plein écran posée par-dessus le carnet :
     * redemander toute la vue oblige le téléphone à recomposer tout l'écran,
     * les cartes du carnet comprises, à chaque battement du flottement. La
     * zone tient compte du flottement (4 points) et du tangage (1,2 degré
     * autour du bas du sachet, soit 2 % de sa hauteur en haut), plus le rayon
     * de la lueur qui court sur les pointillés.
     */
    private fun relancer() {
        if (corps.isEmpty) { postInvalidateOnAnimation(); return }
        val m = corps.height() * 0.04f + (RAYON_LUEUR + 4f) * d
        postInvalidateOnAnimation(
            (corps.left - m).toInt(), (corps.top - m).toInt(),
            (corps.right + m).toInt(), (corps.bottom + m).toInt()
        )
    }

    /** Le décalage du reflet métallisé, de -0,18 à 0,18 : voir [respirer]. */
    private var reflet = 0f

    override fun onDraw(c: Canvas) {
        if (corps.isEmpty) return
        c.save()
        respirer(c)
        // Les cartes qui sortent, derrière le corps qui les cache encore.
        val chute = ((sortie - 0.5f) / 0.5f).coerceIn(0f, 1f)
        colonne(c)
        dosSortant(c)
        // Le corps : tout ce qui est sous la ligne. Il reste en place pendant
        // que la carte sort, puis tombe, lâché : il part lentement, accélère
        // comme un objet qui chute, pivote un peu comme un sachet vide qui
        // n'est pas rigide, et sort par le bas de l'écran. Opaque jusqu'au
        // bout : il s'effaçait au milieu de l'écran, ce qui se lisait comme un
        // effet et non comme un objet (propriétaire, 2026-12-13). En tombant,
        // il découvre le bas de la carte, qui reste derrière lui : on a tiré
        // la carte, le sachet vide est tombé. Voir [colonne].
        if (chute < 1f) {
            c.save()
            val g = chute * chute
            // De quoi faire passer le bord du haut, coins pivotés compris,
            // sous le bas de la vue.
            val course = height - ligne + corps.width() * 0.25f
            c.translate(-g * corps.width() * 0.06f, g * course)
            c.rotate(-9f * g, corps.centerX(), (ligne + corps.bottom) / 2f)
            p.alpha = 255
            dessinerPochette(c, ligne, corps.bottom, 255)
            c.restore()
        }

        // La bande du haut : la partie déchirée se soulève autour du bout de la
        // déchirure, le reste tient encore.
        val coupe = corps.left + corps.width() * avance
        if (avance < 1f) {
            c.save()
            c.clipRect(coupe, corps.top - 2f * d, corps.right + 2f * d, ligne + 6f * d)
            dessinerPochette(c, corps.top, ligne, 255)
            c.restore()
        }
        if (avance > 0f) {
            c.save()
            // Assez loin pour sortir par le haut ou par la droite, quelle que
            // soit la taille de l'écran : la vue entière en largeur, et la
            // hauteur de la ligne plus celle de la bande en hauteur.
            c.translate(envol * width, -envol * (ligne + corps.height() * 0.3f))
            c.rotate(-10f * avance - 40f * envol, coupe, ligne)
            c.clipRect(corps.left - 2f * d, corps.top - 2f * d, coupe, ligne + 6f * d)
            dessinerPochette(c, corps.top, ligne, 255)
            c.restore()
        }
        // La lumière de l'ouverture et les éclats : idée 21.
        lumiere(c, coupe)
        dessinerEclats(c)
        // Les pointillés qui restent à déchirer.
        if (avance < 1f) {
            val debut = max(coupe, corps.left + 6f * d)
            val fin = corps.right - 6f * d
            // Le blanc seul perdait son contraste sur l'or du madras : un
            // filet sombre dessous le tient sur n'importe quelle bande.
            c.drawLine(debut, ligne + 1.4f * d, fin, ligne + 1.4f * d, filet)
            c.drawLine(debut, ligne, fin, ligne, pointilles)
            if (animations && !finie && !doigtPose && fin > debut) {
                // 70 % de la période à courir, le reste au repos : un rythme
                // qui appelle le geste sans clignoter.
                val phase = phaseFigee ?: ((instant() % PERIODE_LUEUR) / PERIODE_LUEUR.toFloat() / 0.7f)
                if (phase < 1f) {
                    // Doux au départ et à l'arrivée.
                    val k = phase * phase * (3f - 2f * phase)
                    c.save()
                    c.translate(debut + (fin - debut) * k, ligne)
                    lueur.alpha = (255 * kotlin.math.sin(Math.PI * phase).toFloat().coerceIn(0f, 1f)).toInt()
                    c.drawCircle(0f, 0f, RAYON_LUEUR * d, lueur)
                    c.restore()
                }
                if (phaseFigee == null && instantFige == null) relancer()
            }
        }
        c.restore()
        // La consigne, sous la pochette.
        if (!finie) {
            texte.color = Color.WHITE
            texte.textSize = 15f * d
            texte.typeface = Typeface.DEFAULT
            texte.alpha = 230
            lignes(consigne, width * 0.8f).forEachIndexed { i, l ->
                c.drawText(l, width / 2f, corps.bottom + (36f + 20f * i) * d, texte)
            }
        }
    }

    /** Coupe la consigne en lignes qui tiennent dans [largeur]. */
    private fun lignes(t: String, largeur: Float): List<String> {
        val res = mutableListOf<String>()
        var cour = ""
        t.split(' ').forEach { m ->
            val essai = if (cour.isEmpty()) m else "$cour $m"
            if (texte.measureText(essai) > largeur && cour.isNotEmpty()) { res += cour; cour = m } else cour = essai
        }
        if (cour.isNotEmpty()) res += cour
        return res
    }

    /** Dessine la pochette entière, découpée entre [haut] et [bas]. */
    private fun dessinerPochette(c: Canvas, haut: Float, bas: Float, alpha: Int) {
        c.save()
        // Le bord de la bande et du corps : une déchirure en dents de scie le
        // long de la partie déjà ouverte.
        val chemin = Path()
        val dent = 4f * d
        val coupe = corps.left + corps.width() * avance
        val bord = { y: Float, depuisHaut: Boolean ->
            var x = corps.left
            var i = 0
            while (x < coupe) {
                chemin.lineTo(x, y + if (i % 2 == 0) 0f else if (depuisHaut) dent else -dent)
                x += dent * 1.6f; i++
            }
            chemin.lineTo(coupe, y)
        }
        if (haut == corps.top) {
            // La bande : sertie en haut, déchirée en bas.
            chemin.moveTo(corps.left, haut)
            serti(chemin, haut, corps.left, corps.right)
            chemin.lineTo(corps.right, bas)
            chemin.lineTo(coupe, bas)
            val pts = mutableListOf<Pair<Float, Float>>()
            var x = coupe; var i = 0
            while (x > corps.left) {
                pts += x to bas + if (i % 2 == 0) 0f else dent
                x -= dent * 1.6f; i++
            }
            pts.forEach { (px, py) -> chemin.lineTo(px, py) }
            chemin.lineTo(corps.left, bas)
            chemin.close()
        } else {
            // Le corps : déchiré en haut, serti en bas.
            chemin.moveTo(corps.left, haut)
            bord(haut, true)
            chemin.lineTo(corps.right, haut)
            chemin.lineTo(corps.right, bas)
            serti(chemin, bas, corps.right, corps.left)
            chemin.close()
        }
        // Le contour est **rempli**, jamais découpé. `Canvas.clipPath` coûte
        // environ 22 ms par appel sur un téléphone d'entrée de gamme, quelle
        // que soit la forme : la carte graphique ne sait découper nativement
        // qu'un rectangle et fabrique un masque pour tout le reste (mesuré par
        // LuxKeyb sur un A21s le 2026-12-14, 112 images en 5 s par un chemin
        // dentelé comme par un rectangle arrondi, 308 par un `clipRect`). Deux
        // appels par image au repos, trois pendant la déchirure, et le sachet
        // plafonnait à vingt-deux images par seconde chez eux ; le nôtre, qui
        // tisse en plus son madras à chaque image, ne pouvait pas faire mieux.
        //
        // Reste un découpage **rectangulaire**, lui gratuit : il ne dentelle
        // rien, il sépare la bande du haut du corps, puisque les deux moitiés
        // sont dessinées par deux appels qui poseraient chacun la face entière
        // de l'autre. Sans lui, le haut du sachet resterait en place pendant
        // que la bande s'envole.
        c.clipRect(corps.left - 4f * d, haut, corps.right + 4f * d, bas + dent)
        paintFace.shader = shFond
        paintFace.alpha = alpha
        c.drawPath(chemin, paintFace)
        // Le reflet métallisé, en biais : la seule couche qui change d'une
        // image à l'autre, puisqu'elle suit le flottement (voir [respirer]).
        p.shader = LinearGradient(
            corps.left, corps.top, corps.right, corps.top + corps.width(),
            intArrayOf(0x00FFFFFF, 0x40FFFFFF, 0x00FFFFFF),
            floatArrayOf(0.3f + reflet, 0.45f + reflet, 0.6f + reflet), Shader.TileMode.CLAMP
        )
        p.alpha = alpha
        c.drawPath(chemin, p)
        p.shader = null
        paintFace.shader = shDevant
        paintFace.alpha = alpha
        c.drawPath(chemin, paintFace)
        c.restore()
    }

    // ----------------------------------------- la face peinte une fois

    /**
     * Le fond du sachet (le tissage et son étiquette) et son devant (le
     * médaillon, le nom, le compte), rendus **une seule fois** à la taille du
     * sachet, puis posés en texture dans le contour par [dessinerPochette].
     *
     * Rien là-dedans ne change d'une image à l'autre : ni le madras, qui est
     * un tissage de cotes fixes, ni le médaillon, ni les deux textes. Peints
     * à chaque image, ils coûtaient une centaine de rectangles, un découpage
     * rond pour le logo et une ombre portée de texte, le tout deux ou trois
     * fois par image. Même correctif que [dosPret] pour le dos gravé, et même
     * raison : ce qui ne bouge pas se peint une fois.
     *
     * Deux images et non une seule, parce que le reflet qui glisse passe
     * **entre** les deux : sur le tissage, sous le nom.
     */
    private var fondFace: Bitmap? = null
    private var devantFace: Bitmap? = null
    private var shFond: Shader? = null
    private var shDevant: Shader? = null
    // La couleur du fond du madras sous la texture : si l'image n'a pas pu
    // être rendue (mémoire), le sachet est safran uni plutôt que noir.
    private val paintFace = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        .apply { color = couleur }

    /** Rend la face à la taille du sachet. Appelée au premier calibrage de [corps]. */
    private fun preparerFace() {
        rendreLaFace()
        if (corps.isEmpty) return
        val dent = 4f * d
        // Le coin est **arrondi au pixel** : posée à un demi-pixel près, la
        // texture serait rééchantillonnée et tout le tissage perdrait son net.
        val ox = kotlin.math.floor(corps.left - dent)
        val oy = kotlin.math.floor(corps.top - dent)
        val l = kotlin.math.ceil(corps.right + dent - ox).toInt().coerceAtLeast(1)
        val h = kotlin.math.ceil(corps.bottom + dent - oy).toInt().coerceAtLeast(1)
        // Le repère de l'image est celui de la vue, décalé sur ce coin : le
        // dessin ci-dessous garde donc les cotes qu'il avait quand il se
        // peignait à même l'écran.
        fun toile(bmp: Bitmap) = Canvas(bmp).apply { translate(-ox, -oy) }
        val fond = runCatching { Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888) }
            .getOrNull() ?: return
        peindreFond(toile(fond), dent)
        val devant = runCatching { Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888) }
            .getOrNull() ?: return
        peindreDevant(toile(devant))
        val place = Matrix().apply { setTranslate(ox, oy) }
        shFond = BitmapShader(fond, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            .apply { setLocalMatrix(place) }
        shDevant = BitmapShader(devant, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            .apply { setLocalMatrix(place) }
        fondFace = fond
        devantFace = devant
    }

    private fun rendreLaFace() {
        shFond = null
        shDevant = null
        fondFace?.recycle(); fondFace = null
        devantFace?.recycle(); devantFace = null
    }

    /** Le dégradé du papier et le madras qui le couvre. */
    private fun peindreFond(c: Canvas, dent: Float) {
        p.shader = LinearGradient(
            corps.left, corps.top, corps.right, corps.bottom,
            intArrayOf(eclaircir(couleur, 0.25f), couleur, assombrir(couleur, 0.35f)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        p.alpha = 255
        c.drawRect(corps.left, corps.top - dent, corps.right, corps.bottom + dent, p)
        p.shader = null
        madras(c, 255, dent)
    }

    /** Le médaillon, le nom sur son étiquette et le compte des cartes. */
    private fun peindreDevant(c: Canvas) {
        val alpha = 255
        // L'emblème et le nom. LuxKeyb grave le nom de son jeu de cartes
        // imprimées ; ici le sachet ne vient d'aucun jeu en particulier, les
        // six y mènent, alors il porte le nom de la collection.
        // Le logo est opaque sur fond blanc : posé tel quel sur le kraft il
        // fait un autocollant carré. On lui donne une pastille ronde crème
        // cerclée d'or, et on le découpe dedans : ça se lit comme l'étiquette
        // imprimée d'un paquet.
        logo?.let { l ->
            val r = corps.width() * 0.19f
            val cx = corps.centerX()
            val cy = corps.centerY() + corps.width() * 0.02f
            val pastille = Paint(Paint.ANTI_ALIAS_FLAG)
            pastille.color = 0xFFF6EFE2.toInt()
            pastille.alpha = alpha
            c.drawCircle(cx, cy, r, pastille)
            c.save()
            val rond = Path().apply { addCircle(cx, cy, r * 0.92f, Path.Direction.CW) }
            c.clipPath(rond)
            val cote = r * 2f * 0.92f
            paintDos.alpha = alpha
            c.drawBitmap(
                l, android.graphics.Rect(0, 0, l.width, l.height),
                android.graphics.RectF(cx - cote / 2f, cy - cote / 2f, cx + cote / 2f, cy + cote / 2f),
                paintDos
            )
            c.restore()
            pastille.style = Paint.Style.STROKE
            pastille.strokeWidth = 2f * d
            pastille.color = 0xFFD4A62A.toInt()
            pastille.alpha = alpha
            c.drawCircle(cx, cy, r, pastille)
        }
        texte.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        // Le corps suit la longueur : « Sanblé » tient large, « Mot du jour »
        // déborderait du sachet à la même taille.
        texte.textSize = corps.width() * 0.15f * (6f / titre.length.coerceAtLeast(6)).coerceAtLeast(0.62f)
        // Brun d'encre sur l'étiquette crème : l'or d'avant se perdait dans le
        // safran du madras.
        texte.color = 0xFF5A3A1C.toInt()
        texte.alpha = alpha
        c.drawText(titre, corps.centerX(), corps.top + corps.height() * 0.30f, texte)
        texte.typeface = Typeface.DEFAULT_BOLD
        texte.textSize = corps.width() * 0.075f
        texte.color = Color.WHITE
        texte.alpha = alpha
        // Le blanc tient sur le safran, mais pas sur l'or ni sur une bande
        // claire : l'ombre porte le compte quelle que soit la bande dessous.
        texte.setShadowLayer(3.5f * d, 0f, 1.5f * d, 0xAA000000.toInt())
        c.drawText(compte.uppercase(), corps.centerX(), corps.bottom - corps.height() * 0.12f, texte)
        texte.clearShadowLayer()
    }

    /**
     * Le madras imprimé sur le papier du sachet.
     *
     * Un vrai tissage, pas une texture : la **chaîne** (les bandes verticales)
     * est opaque, la **trame** (les horizontales) translucide, si bien que les
     * croisements foncent tout seuls comme le fait un tissu. Les deux lisent la
     * même séquence [MADRAS], la trame décalée de quatre bandes pour que le
     * motif ne se referme pas en damier. Un fil blanc borde chaque bande verte,
     * comme sur l'image de référence.
     *
     * Les largeurs sont en **dp** : le carreau garde la même taille à l'œil
     * d'un téléphone à une tablette, là où une largeur en part du sachet
     * l'aurait grossi avec lui.
     *
     * Appelée depuis [dessinerPochette], donc **deux fois** par image, une pour
     * la bande du haut et une pour le corps, avec le même repère [corps] : le
     * motif se poursuit d'un morceau à l'autre tant que la déchirure n'a pas
     * écarté les deux.
     */
    private fun madras(c: Canvas, alpha: Int, dent: Float) {
        val x0 = corps.left
        val x1 = corps.right
        val y0 = corps.top - dent
        val y1 = corps.bottom + dent
        val m = Paint()
        m.color = MADRAS_SAFRAN
        m.alpha = alpha
        c.drawRect(x0, y0, x1, y1, m)
        var x = x0
        var i = 0
        while (x < x1) {
            val (col, large) = MADRAS[i % MADRAS.size]
            val l = large * d
            if (col != MADRAS_SAFRAN) {
                m.color = col; m.alpha = alpha
                c.drawRect(x, y0, minOf(x + l, x1), y1, m)
                if (col == MADRAS_VERT) {
                    m.color = Color.WHITE; m.alpha = (alpha * 0.8f).toInt()
                    c.drawRect(x - 2f * d, y0, x, y1, m)
                }
            }
            x += l; i++
        }
        var y = y0
        i = DECALAGE_TRAME
        while (y < y1) {
            val (col, large) = MADRAS[i % MADRAS.size]
            val l = large * d
            if (col != MADRAS_SAFRAN) {
                m.color = col; m.alpha = (alpha * 0.5f).toInt()
                c.drawRect(x0, y, x1, minOf(y + l, y1), m)
                if (col == MADRAS_VERT) {
                    m.color = Color.WHITE; m.alpha = (alpha * 0.5f).toInt()
                    c.drawRect(x0, y - 2f * d, x1, y, m)
                }
            }
            y += l; i++
        }
        // Le volume du sachet, rendu par-dessus : le dégradé de [dessinerPochette]
        // est peint sous le madras, qui est opaque et le couvrirait.
        val v = Paint(Paint.ANTI_ALIAS_FLAG)
        v.shader = LinearGradient(
            x0, y0, x1, y1,
            intArrayOf(0x2BFFFFFF, 0x00000000, 0x47000000),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
        v.alpha = alpha
        c.drawRect(x0, y0, x1, y1, v)
        etiquette(c, alpha)
    }

    /**
     * L'étiquette de papier crème qui porte le nom.
     *
     * Elle existe parce que le madras a pris le fond : l'or du titre s'y
     * perdait. Cerclée d'or comme la pastille du logo, pour que les deux se
     * lisent comme deux étiquettes du même paquet. Elle est peinte **avant** le
     * reflet, donc la lumière qui glisse passe dessus comme sur le reste.
     */
    private fun etiquette(c: Canvas, alpha: Int) {
        val w = corps.width()
        val milieu = corps.top + corps.height() * 0.30f
        val r = RectF(
            corps.left + w * 0.07f, milieu - w * 0.155f,
            corps.right - w * 0.07f, milieu + w * 0.055f
        )
        val m = Paint(Paint.ANTI_ALIAS_FLAG)
        m.color = Color.BLACK
        m.alpha = (alpha * 0.22f).toInt()
        c.drawRect(r.left + 3f * d, r.top + 4f * d, r.right + 3f * d, r.bottom + 4f * d, m)
        m.color = 0xFFF6EFE2.toInt()
        m.alpha = alpha
        c.drawRect(r, m)
        m.style = Paint.Style.STROKE
        m.strokeWidth = 1.6f * d
        m.color = 0xFFD4A62A.toInt()
        m.alpha = alpha
        c.drawRect(r, m)
    }

    /** Le bord serti d'un sachet : de petites dents régulières. */
    private fun serti(chemin: Path, y: Float, de: Float, a: Float) {
        val pas = 6f * d
        val sens = if (a > de) 1f else -1f
        val haut = y == corps.top
        var x = de
        var i = 0
        while ((a - x) * sens > 0f) {
            chemin.lineTo(x, y + (if (i % 2 == 0) 0f else 4f * d) * (if (haut) 1f else -1f))
            x += pas / 2f * sens; i++
        }
        chemin.lineTo(a, y)
    }

    private var departX = 0f
    private var departY = 0f
    private var avanceDepart = 0f
    private var glisse = false
    private val seuil = ViewConfiguration.get(context).scaledTouchSlop

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (finie) return true
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                departX = ev.x; departY = ev.y; avanceDepart = avance; glisse = false
                doigtPose = true
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - departX
                if (!glisse && abs(dx) > seuil) glisse = true
                if (glisse) {
                    val avant = avance
                    avance = max(avance, avanceDepart + abs(dx) / (corps.width() * 0.9f))
                    // Un petit cran sous le doigt tous les cinquièmes, et son
                    // grain : le papier se tend à mesure que la fente
                    // s'allonge (voir [Sensations.Geste.DECHIRURE]). Passe par
                    // [Sensations] et non par `performHapticFeedback`, qui
                    // ignore le réglage « Vibration » de l'appli.
                    if ((avant * 5).toInt() != (avance * 5).toInt()) {
                        Sensations.jouer(this, Sensations.Geste.DECHIRURE, avance)
                    }
                    if (avance >= 1f) finir()
                }
            }
            MotionEvent.ACTION_CANCEL -> { doigtPose = false; invalidate() }
            MotionEvent.ACTION_UP -> {
                doigtPose = false
                invalidate()
                if (!glisse) performClick()
                else if (avance > 0.6f) finir()
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        if (!finie) finir()
        return true
    }

    /** Achève la déchirure, fait s'envoler la bande, puis passe la main. */
    private fun finir() {
        if (finie) return
        finie = true
        if (!animations) {
            retirer()
            return
        }
        // Le rabat part, et ses éclats retombent derrière lui.
        Sensations.jouer(this, Sensations.Geste.RABAT)
        Sensations.jouer(this, Sensations.Geste.ECLATS, delai = 120L)
        val reste = 1f - avance
        ValueAnimator.ofFloat(avance, 1f).apply {
            duration = (300 * reste).toLong().coerceAtLeast(1L)
            addUpdateListener { avance = it.animatedValue as Float }
            doOnEnd {
                creerEclats(System.nanoTime())
                ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = DUREE_ENVOL
                    interpolator = AccelerateInterpolator()
                    addUpdateListener { envol = it.animatedValue as Float; invalidate() }
                    doOnEnd {
                        ValueAnimator.ofFloat(0f, 1f).apply {
                            duration = DUREE_SORTIE
                            interpolator = android.view.animation.LinearInterpolator()
                            addUpdateListener { sortie = it.animatedValue as Float; invalidate() }
                            doOnEnd { retirer() }
                            start()
                        }
                    }
                    start()
                }
            }
            start()
        }
    }

    private fun retirer() {
        (parent as? ViewGroup)?.removeView(this)
        surOuverte()
    }

    private fun ValueAnimator.doOnEnd(f: () -> Unit) = addListener(object : android.animation.AnimatorListenerAdapter() {
        override fun onAnimationEnd(animation: android.animation.Animator) = f()
    })

    override fun onDetachedFromWindow() {
        // Les dos gravés et la face du sachet sont rendus à la mémoire :
        // voir [dosPret] et [preparerFace].
        dosEnBoite.values.forEach { it.recycle() }
        dosEnBoite.clear()
        rendreLaFace()
        super.onDetachedFromWindow()
    }

    companion object {
        /** La période de la lueur des pointillés, repos compris, en millisecondes. */
        const val PERIODE_LUEUR = 1800L
        /** L'envol de la bande et la chute des éclats, en millisecondes. */
        const val DUREE_ENVOL = 550L
        private const val NOMBRE_ECLATS = 48
        /** La sortie des cartes et la chute de la pochette, en millisecondes. */
        const val DUREE_SORTIE = 1100L

        /** Le rayon de la lueur, en dp. */
        const val RAYON_LUEUR = 14f

        /** Pose la pochette scellée sur [hote], qui s'ouvre dans [surOuverte]. */
        /** Le kraft du sachet : le brun du papier, pas une couleur de jeu. */
        /** Le papier de la pochette, partagé avec les portes de [ChanteNwel]. */
        internal const val KRAFT = 0xFF6D4C41.toInt()

        // Le madras du sachet. Les cinq couleurs sont **relevées** sur l'image
        // de madras de la lettre de décembre 2026, pas choisies ici.
        internal const val MADRAS_SAFRAN = 0xFFE9940C.toInt()
        internal const val MADRAS_ROUGE = 0xFFCB1A31.toInt()
        internal const val MADRAS_OR = 0xFFE6B71A.toInt()
        internal const val MADRAS_ORANGE = 0xFFE56213.toInt()
        internal const val MADRAS_VERT = 0xFF52812C.toInt()

        /**
         * La séquence de bandes du madras, largeur en dp : des bandes inégales
         * séparées par le safran du fond. Lue par la chaîne et par la trame,
         * voir [madras]. Les mêmes valeurs au quart de cette taille donnaient
         * une texture plutôt qu'un carreau.
         *
         * **Deux bandes vertes et non une.** Avec une seule, le vert tombait à
         * 3,3 % des pixels colorés du sachet, là où le madras de référence en
         * porte 12 %. La trame étant translucide, son vert vire vers la bande
         * qu'elle croise et compte peu : c'est la chaîne qui doit le porter.
         */
        internal val MADRAS = listOf(
            MADRAS_SAFRAN to 15f, MADRAS_ROUGE to 7.6f, MADRAS_SAFRAN to 5f,
            MADRAS_OR to 9.5f, MADRAS_VERT to 8.5f, MADRAS_SAFRAN to 4.8f,
            MADRAS_ORANGE to 8.6f, MADRAS_ROUGE to 3.8f, MADRAS_VERT to 5f,
            MADRAS_OR to 5.7f, MADRAS_SAFRAN to 9f
        )

        /** Le décalage de la trame sur la chaîne, en bandes : sans lui, un damier. */
        internal const val DECALAGE_TRAME = 4

        /** Le nom de la collection : ce que porte un sachet qui ne vient d'aucun jeu. */
        internal val TITRE_PAR_DEFAUT: String
            get() = NOM_DOS.lowercase().replaceFirstChar { it.uppercase() }

        /** Le nom gravé sur le dos que le sachet montre : la collection. */
        private const val NOM_DOS = "SANBLÉ"

        fun poser(
            hote: ViewGroup, nombre: Int, animations: Boolean,
            meilleure: Rarete = Rarete.COMMUN,
            titre: String = TITRE_PAR_DEFAUT,
            surOuverte: () -> Unit
        ): Dechirure =
            Dechirure(hote.context, nombre, animations, meilleure, titre, surOuverte).also {
                hote.addView(it, ViewGroup.LayoutParams(-1, -1))
                // Voir [FigerOrientation] : une rotation pendant la déchirure
                // recréait l'activité et emportait la pochette avant qu'elle
                // ait rendu ses cartes. Le verrou est rendu au détachement.
                FigerOrientation.tantQue(it)
            }

    }
}
