package com.example.kreyolkeyboard.carnet

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ComposeShader
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import com.example.kreyolkeyboard.R
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max

/**
 * La pochette scellée, qu'on déchire du doigt avant de voir ses cartes. Idées
 * 23 et 25 de `IDEES-A-EXPLORER.md`, portées de LuxKeyb.
 *
 * On glisse le doigt le long des pointillés ; la bande du haut se détache à
 * mesure, puis s'envole, et la pochette ordinaire ([Booster]) prend le
 * relais. Un simple appui déchire tout seul, pour qui ne glisse pas ou ne le
 * peut pas, et avec les animations réduites la pochette s'ouvre sans
 * attendre.
 *
 * Elle précède **chaque partie gagnée** : « la récompense se prend, elle ne
 * se reçoit pas ». La carte d'accueil, elle, passe directement par
 * [Booster] : elle est offerte, pas gagnée.
 *
 * **Un sachet de cartes, en madras.** Le propriétaire avait refusé le film
 * plastifié le 2026-12-19 pour garder le papier ; le 2026-12-25 il a donné le
 * sachet de LuxKeyb pour modèle, « mais garde le madras ». La construction
 * est donc la leur ([FaceSachet]) et le tissu reste le nôtre : les cinq
 * couleurs de [MADRAS] sont relevées sur l'image de la lettre de décembre
 * 2026, pas choisies ici.
 *
 * Le madras **s'arrête au sachet** : [KRAFT] habille toujours les vingt-quatre
 * portes du calendrier ([ChanteNwel]) et le dos des cartes.
 *
 * Le nom est celui de la collection, **Sanblé**, forme attestée dans
 * `creole_translations.json` : les six jeux mènent à la même pochette. Seul
 * le petit pictogramme du coin dit d'où elle vient.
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
    /** Le pictogramme de la provenance, dans le coin du sachet ; rien s'il n'y en a pas. */
    private val picto: String? = null,
    private val surOuverte: () -> Unit
) : View(context), android.hardware.SensorEventListener {

    private val d = resources.displayMetrics.density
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
    /** Le filet sombre qui double les pointillés : le blanc seul se perdait sur le madras. */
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
    private val compte = context.resources.getQuantityString(R.plurals.dechirer_cartes, nombre, nombre)

    /**
     * Le logo Potomitan au cœur du médaillon : notre [Ornement.dosOrne]
     * prend une image là où celui de LuxKeyb prend un emoji.
     */
    private val logo: Bitmap? = runCatching {
        android.graphics.BitmapFactory.decodeResource(resources, R.drawable.logo_potomitan)
    }.getOrNull()

    /** Ce qui ne bouge pas sur le sachet, rendu une fois : voir [FaceSachet]. */
    private val sachet = FaceSachet(
        context, titre, nombre,
        context.resources.getQuantityString(R.plurals.sachet_cartes, nombre), picto, d
    )

    init {
        isClickable = true
        contentDescription = "$consigne. $compte"
        setBackgroundColor(0xE6101418.toInt())
        if (!animations) post { finir() }
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val lw = w * 0.62f
        val lh = lw * 1.42f
        corps.set((w - lw) / 2f, (h - lh) / 2f - 20f * d, (w + lw) / 2f, (h + lh) / 2f - 20f * d)
        preparerSachet()
    }

    /**
     * La ligne de déchirure, à 10 % du haut de la pochette : le bas de la
     * soudure du haut, qui descend jusqu'aux pointillés (propriétaire,
     * 2026-12-14). Elle était à 15 % ; la maquette du 2026-12-22 l'a remontée
     * pour laisser la place aux six étages de la face.
     */
    private val ligne get() = corps.top + corps.height() * 0.10f

    /** Le haut de la soudure du bas, à la hauteur de la maquette (24 sur 420). */
    private val basSoudure get() = corps.bottom - corps.height() * 24f / 420f

    // --- La face du sachet (maquette du 2026-12-22, idées 1 à 17 de IDEES-POCHETTE.md) ---

    private val paintFace = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private var shFace: BitmapShader? = null
    private var shFond: BitmapShader? = null
    private var shDevant: BitmapShader? = null
    private var shOmbrage: BitmapShader? = null
    private var shTextes: BitmapShader? = null
    private var shStries: BitmapShader? = null
    private var shPlis: BitmapShader? = null
    private val matrice = Matrix()
    /** Le voile de lumière et son point chaud (idée 2), centrés sur l'origine et déplacés par [matrice]. */
    private var voile: RadialGradient? = null
    /** Les deux reflets en biais, déplacés le long de la diagonale. */
    private var biais: LinearGradient? = null
    /** Le reflet irisé des bords (idée 11), tourné par l'inclinaison. */
    private var irise: SweepGradient? = null
    private val paintIrise = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
    }
    /** Les plis et les stries sous la lampe : refaits seulement quand la lampe a bougé. */
    private var plisAllumes: Shader? = null
    private var striesAllumees: Shader? = null
    private var lampeFaiteX = Float.NaN
    private var lampeFaiteY = Float.NaN
    private val paintOmbre = Paint(Paint.FILTER_BITMAP_FLAG).apply { color = 0xFF3C1E0A.toInt() }

    /**
     * La teinte de la lampe, prise une fois à l'ouverture (idée 5) : blanc
     * bleuté le jour, chaud le soir, bleu la nuit. La pochette ne reste pas
     * ouverte assez longtemps pour changer d'heure.
     */
    private val lampe: Int = run {
        val h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        when {
            h >= 21 || h < 6 -> 0xFFDCE6FF.toInt()
            h >= 16 -> 0xFFFFE8C2.toInt()
            else -> 0xFFF4F8FF.toInt()
        }
    }
    /** La nuit, la lampe éclaire moins (k = 0,7 dans la maquette). */
    private val forceLampe = if (lampe == 0xFFDCE6FF.toInt()) 0.7f else 1f

    /** Les deux moitiés du sachet, refaites seulement quand la déchirure avance. */
    private val cheminBande = Path()
    private val cheminCorps = Path()
    private var cheminsFaits = -1f

    /** Rend la face fixe et les dégradés de la lumière, à la taille du sachet. */
    private fun preparerSachet() {
        if (corps.isEmpty) return
        val l = corps.width()
        val h = corps.height()
        val contour = Path()
        contour.moveTo(0f, 0f)
        sertiLocal(contour, 0f, 0f, l, true)
        val haut = ligne - corps.top
        val bas = basSoudure - corps.top
        var y = 4f * d
        while (y < h - 4f * d) { contour.lineTo(l - sachet.retrait(y, haut, bas), y); y += 3f * d }
        contour.lineTo(l, h)
        sertiLocal(contour, h, l, 0f, false)
        y = h - 4f * d
        while (y > 4f * d) { contour.lineTo(sachet.retrait(y, haut, bas), y); y -= 3f * d }
        contour.close()
        sachet.preparer(l, h, contour, haut, bas)
        fun sh(b: Bitmap?) = b?.let { BitmapShader(it, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP) }
        shFace = sh(sachet.face); shFond = sh(sachet.fond); shDevant = sh(sachet.devant)
        shOmbrage = sh(sachet.ombrage); shTextes = sh(sachet.textes)
        shStries = sh(sachet.stries); shPlis = sh(sachet.plis)
        val t = lampe and 0xFFFFFF
        fun a(v: Float) = ((v * forceLampe * 255).toInt().coerceIn(0, 255) shl 24) or t
        // Le voile (rayon 0,8 de la largeur, 0,35 puis 0,17 à mi-course) et le
        // point chaud (rayon 0,12, 0,85) réunis en un seul dégradé : un seul
        // remplissage par image. Peint en blanc par-dessus, ce qui revient au
        // mode « écran » de la maquette pour une lumière blanche.
        voile = RadialGradient(
            0f, 0f, l * 0.8f,
            intArrayOf(a(0.9f), a(0.29f), a(0.17f), a(0f)),
            floatArrayOf(0f, 0.15f, 0.45f, 1f), Shader.TileMode.CLAMP
        )
        val diag = (l + h) / 2f
        biais = LinearGradient(
            0f, 0f, diag, diag,
            intArrayOf(a(0f), a(0f), a(0.40f), a(0f), a(0f), a(0.60f), a(0f), a(0f)),
            floatArrayOf(0f, 0.285f, 0.36f, 0.435f, 0.515f, 0.55f, 0.585f, 1f),
            Shader.TileMode.CLAMP
        )
        irise = SweepGradient(
            0f, 0f,
            intArrayOf(0x8CFF78A0.toInt(), 0x8CFFE678.toInt(), 0x8C78FFC8.toInt(), 0x9978BEFF.toInt(), 0x8CD28CFF.toInt(), 0x8CFF78A0.toInt()),
            null
        )
        creux = null
        eclatCreux = null
        lampeFaiteX = Float.NaN
        cheminsFaits = -1f
    }

    /** Le serti d'un bord, dans le repère du sachet : voir [serti]. */
    private fun sertiLocal(chemin: Path, y: Float, de: Float, a: Float, haut: Boolean) {
        val pas = 6f * d
        val sens = if (a > de) 1f else -1f
        var x = de
        var i = 0
        while ((a - x) * sens > 0f) {
            chemin.lineTo(x, y + (if (i % 2 == 0) 0f else 4f * d) * (if (haut) 1f else -1f))
            x += pas / 2f * sens; i++
        }
        chemin.lineTo(a, y)
    }

    // --- L'inclinaison du téléphone (idée 1) ---

    private val posture = Posture(this, 0.18f)
    private var capteurs: SensorManager? = null
    /** Le roulis et le tangage retenus, de -1 à 1 : ce qui déplace la lampe. */
    private var roulis = if (animations) 0f else -0.25f
    private var tangage = if (animations) 0f else -0.2f

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (sachet.face == null) preparerSachet()
        if (!animations || Pochette.animationsReduites(context)) return
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val capteur = manager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            ?: return
        manager.registerListener(this, capteur, SensorManager.SENSOR_DELAY_UI)
        capteurs = manager
    }

    override fun onSensorChanged(evenement: SensorEvent) {
        posture.echantillon(evenement.values)
        if (abs(posture.roulis - roulis) < 0.008f && abs(posture.tangage - tangage) < 0.008f) return
        roulis = posture.roulis
        tangage = posture.tangage
        if (!finie) relancer()
    }

    override fun onAccuracyChanged(capteur: Sensor?, precision: Int) = Unit

    /** Pour les captures : penche le téléphone sans capteur. */
    internal fun incliner(roulis: Float, tangage: Float) {
        this.roulis = roulis
        this.tangage = tangage
        invalidate()
    }

    /** Le souffle du reflet, de -0,23 à 0,23 : voir [respirer]. */
    private var souffle = 0f

    /** La lampe, dans le repère du sachet (formules de la maquette, idée 1). */
    private val lampeX get() = corps.width() * (0.42f + 0.95f * roulis + 0.6f * souffle)
    private val lampeY get() = corps.height() * (0.36f + 0.78f * tangage)

    /** Un bruit lent et doux, pour que le sachet bouge comme une main et non comme une boucle (idée 9). */
    private fun bruitDoux(t: Double): Float =
        (0.5 * kotlin.math.sin(t * 1.7 + 0.3) + 0.3 * kotlin.math.sin(t * 2.9 + 1.1) + 0.2 * kotlin.math.sin(t * 4.3 + 2.0)).toFloat()

    // --- Le doigt qui enfonce le film (idée 10) ---

    private var doigtX = 0f
    private var doigtY = 0f
    private val plisDoigt = FloatArray(6)
    private val paintCreux = Paint(Paint.ANTI_ALIAS_FLAG)
    private var creux: RadialGradient? = null
    private var eclatCreux: RadialGradient? = null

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
        if (!animations || finie || doigtPose || avance > 0f) { souffle = 0f; return }
        val t = instant() / 1000.0
        // Trois rythmes premiers entre eux, plus un bruit doux sur chacun
        // (idée 9) : la boucle ne se voit plus.
        val flotte = kotlin.math.sin(2 * Math.PI * t / 3.2).toFloat()
        val penche = kotlin.math.sin(2 * Math.PI * t / 4.6).toFloat()
        val bob = flotte * 4f * (0.8f + 0.25f * bruitDoux(t * 0.7)) + 1.4f * bruitDoux(t * 1.3 + 4)
        c.translate(0f, bob * d)
        c.rotate(penche * 1.2f + 0.5f * bruitDoux(t * 0.9 + 9), corps.centerX(), corps.bottom)
        souffle = kotlin.math.sin(2 * Math.PI * t / 5.4).toFloat() * 0.18f + 0.05f * bruitDoux(t * 0.5 + 2)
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
        // Le sachet étant madras, ce qui s'en détache l'est aussi.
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

    /**
     * L'image suivante du repos, demandée sur la seule zone du sachet.
     *
     * Une pochette est une vue plein écran posée par-dessus le carnet, et
     * redemander toute la vue oblige le téléphone à recomposer tout l'écran,
     * le carnet et ses cartes compris, à chaque battement. Sur le A21s, le
     * dessin ne coûte plus que 3,5 ms sur le fil principal mais la carte
     * graphique en passait 50 par image à refaire ce qu'on ne voit même pas
     * bouger. La zone demandée tient compte du flottement (quelques points)
     * et du tangage (1,2 degré autour du bas du sachet, soit jusqu'à 3 % de
     * sa hauteur en haut).
     */
    private fun relancer() {
        if (corps.isEmpty) { postInvalidateOnAnimation(); return }
        val m = corps.height() * 0.04f + 10f * d + sachet.margeOmbre
        postInvalidateOnAnimation(
            (corps.left - m).toInt(), (corps.top - m).toInt(),
            (corps.right + m).toInt(), (corps.bottom + m).toInt()
        )
    }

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

    /**
     * Le contour d'une moitié : la bande ([haut] au haut du sachet) ou le
     * corps, déchirés en dents de scie le long de la partie déjà ouverte. Le
     * corps a la taille pincée sous les soudures (idée 6).
     */
    private fun contourMoitie(chemin: Path, haut: Float, bas: Float) {
        chemin.reset()
        val dent = 4f * d
        val coupe = corps.left + corps.width() * avance
        if (haut == corps.top) {
            // La bande : sertie en haut, déchirée en bas.
            chemin.moveTo(corps.left, haut)
            serti(chemin, haut, corps.left, corps.right)
            chemin.lineTo(corps.right, bas)
            chemin.lineTo(coupe, bas)
            var x = coupe; var i = 0
            while (x > corps.left) {
                chemin.lineTo(x, bas + if (i % 2 == 0) 0f else dent)
                x -= dent * 1.6f; i++
            }
            chemin.lineTo(corps.left, bas)
        } else {
            // Le corps : déchiré en haut, pincé sur les flancs, serti en bas.
            val h0 = ligne - corps.top
            val b0 = basSoudure - corps.top
            chemin.moveTo(corps.left, haut)
            var x = corps.left; var i = 0
            while (x < coupe) {
                chemin.lineTo(x, haut + if (i % 2 == 0) 0f else dent)
                x += dent * 1.6f; i++
            }
            chemin.lineTo(coupe, haut)
            chemin.lineTo(corps.right, haut)
            var y = haut
            while (y < bas) { chemin.lineTo(corps.right - sachet.retrait(y - corps.top, h0, b0), y); y += 3f * d }
            chemin.lineTo(corps.right, bas)
            serti(chemin, bas, corps.right, corps.left)
            y = bas
            while (y > haut) { chemin.lineTo(corps.left + sachet.retrait(y - corps.top, h0, b0), y); y -= 3f * d }
        }
        chemin.close()
    }

    /**
     * Dessine une moitié du sachet, entre [haut] et [bas] : la face de la
     * maquette du 2026-12-22, validée par le propriétaire.
     *
     * Le contour est **rempli**, jamais découpé : `Canvas.clipPath` coûte
     * environ 22 ms par appel sur un téléphone d'entrée de gamme (A21s,
     * mesuré le 2026-12-14), parce que la carte graphique ne sait découper
     * nativement qu'un rectangle. Chaque couche de [FaceSachet] est donc posée
     * comme le motif d'un pinceau ([BitmapShader]) avec lequel on remplit le
     * contour : même image, dents et déchirure comprises, sans masque. Les
     * deux contours sont gardés d'une image à l'autre tant que la déchirure
     * n'avance pas, pour que le téléphone garde aussi leur tracé en mémoire.
     *
     * Reste un découpage **rectangulaire**, lui gratuit : il sépare les deux
     * moitiés, que trois appels dessinent chacune sans savoir ce que pose
     * l'autre. Sans lui, le haut du sachet restait en place pendant que la
     * bande s'envolait.
     *
     * De bas en haut : l'ombre portée (idée 8), le film et ses rayons, le
     * château, l'éventail et les collines de papier, qui glissent d'autant
     * plus qu'ils sont près (idée 13) ; l'ombrage et les soudures ; les stries
     * sous la lampe (idée 4) ; les textes ; les plis sous la lampe (idée 3) ;
     * les deux reflets en biais et le voile (idées 1 et 2) ; le reflet irisé
     * des bords (idée 11) ; les textes encore, à moitié, pour qu'aucun reflet
     * ne les efface (idée 17) ; la fente ; le creux du doigt (idée 10).
     */
    private fun dessinerPochette(c: Canvas, haut: Float, bas: Float, alpha: Int) {
        val face = shFace ?: return
        if (cheminsFaits != avance) {
            contourMoitie(cheminBande, corps.top, ligne)
            contourMoitie(cheminCorps, ligne, corps.bottom)
            cheminsFaits = avance
        }
        val bande = haut == corps.top
        val chemin = if (bande) cheminBande else cheminCorps
        val l = corps.width()
        val h = corps.height()
        val lx = lampeX
        val ly = lampeY
        val m = sachet.marge
        c.save()
        // L'ombre portée, sous le corps seulement : la bande qui s'envole ne
        // doit pas laisser son ombre derrière elle. Elle part à l'opposé de la
        // lampe.
        if (!bande) sachet.ombre?.let { o ->
            c.save()
            c.clipRect(-width.toFloat(), ligne + 6f * d, 2f * width, 3f * height)
            paintOmbre.alpha = alpha
            c.drawBitmap(
                o,
                corps.left - sachet.margeOmbre - (lx / l - 0.5f) * sachet.x(14f),
                corps.top - sachet.margeOmbre + sachet.x(10f),
                paintOmbre
            )
            c.restore()
        }
        c.clipRect(corps.left - 4f * d, haut, corps.right + 4f * d, bas + 4f * d)
        paintFace.alpha = alpha
        val px = roulis * sachet.x(7f)
        val py = tangage * sachet.x(3f)
        fun peindre(motif: Shader, dx: Float = 0f, dy: Float = 0f) {
            matrice.setTranslate(corps.left - m + dx, corps.top - m + dy)
            motif.setLocalMatrix(matrice)
            paintFace.shader = motif
            c.drawPath(chemin, paintFace)
        }
        peindre(face)
        shFond?.let { peindre(it, px * 0.35f, py * 0.35f) }
        eventail(c, alpha, px * 0.7f, py * 0.7f)
        shDevant?.let { peindre(it, px * 1.15f, py * 1.1f) }
        shOmbrage?.let { peindre(it) }
        allumerLeFilm(lx, ly)
        striesAllumees?.let { st ->
            paintFace.shader = st
            for (soudureHaut in booleanArrayOf(true, false)) {
                val y0 = if (soudureHaut) corps.top else basSoudure
                val y1 = if (soudureHaut) ligne else corps.bottom
                val e = (ly - ((y0 + y1) / 2f - corps.top)) / (h * 0.55f)
                paintFace.alpha = (alpha * 0.86f * forceLampe * exp(-e * e)).toInt()
                c.drawRect(corps.left, y0, corps.right, y1, paintFace)
            }
            paintFace.alpha = alpha
        }
        shTextes?.let { peindre(it) }
        plisAllumes?.let { paintFace.shader = it; c.drawPath(chemin, paintFace) }
        biais?.let { b ->
            val dec = (souffle + (0.35f * roulis + 0.15f * tangage).coerceIn(-0.4f, 0.4f)) * (l + h) / 2f
            matrice.setTranslate(corps.left + dec, corps.top + dec)
            b.setLocalMatrix(matrice)
            paintFace.shader = b
            c.drawPath(chemin, paintFace)
        }
        voile?.let { v ->
            matrice.setTranslate(corps.left + lx, corps.top + ly)
            v.setLocalMatrix(matrice)
            paintFace.shader = v
            c.drawPath(chemin, paintFace)
        }
        if (!bande) irise?.let { ir ->
            c.save()
            c.translate(corps.left, corps.top)
            // Sous la déchirure : les bandes partent de la ligne.
            c.clipRect(-4f * d, ligne - corps.top + 4f * d, l + 4f * d, h)
            matrice.setRotate(Math.toDegrees((roulis * 2.2f + tangage).toDouble()).toFloat())
            matrice.postTranslate(lx, ly)
            ir.setLocalMatrix(matrice)
            paintIrise.shader = ir
            paintIrise.alpha = alpha
            c.drawPath(sachet.bandes, paintIrise)
            c.restore()
        }
        shTextes?.let {
            paintFace.alpha = alpha * 140 / 255
            peindre(it)
            paintFace.alpha = alpha
        }
        paintFace.shader = null
        oeillet(c, alpha)
        if (!bande && doigtPose && !glisse && doigtY > ligne + 8f * d) creuser(c)
        c.restore()
    }

    /**
     * Refait les plis et les stries sous la lampe, quand elle a bougé d'un
     * demi-point : ce sont deux motifs masqués par un dégradé centré sur elle.
     * Au repos, rien n'est refait.
     */
    private fun allumerLeFilm(lx: Float, ly: Float) {
        if (abs(lx - lampeFaiteX) < 0.5f * d && abs(ly - lampeFaiteY) < 0.5f * d) return
        lampeFaiteX = lx
        lampeFaiteY = ly
        val m = sachet.marge
        matrice.setTranslate(corps.left - m, corps.top - m)
        shPlis?.let { pl ->
            pl.setLocalMatrix(matrice)
            val masque = RadialGradient(
                corps.left + lx, corps.top + ly, corps.width() * 0.5f,
                intArrayOf(0xFF000000.toInt(), 0x73000000, 0), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
            )
            plisAllumes = ComposeShader(pl, masque, PorterDuff.Mode.DST_IN)
        }
        shStries?.let { st ->
            st.setLocalMatrix(matrice)
            // exp(-(x/26)²) de la maquette, en neuf paliers.
            val r = sachet.x(26f)
            val masque = LinearGradient(
                corps.left + lx - 2f * r, 0f, corps.left + lx + 2f * r, 0f,
                intArrayOf(0, 0x1B000000, 0x5E000000, 0xC7000000.toInt(), 0xFF000000.toInt(), 0xC7000000.toInt(), 0x5E000000, 0x1B000000, 0),
                floatArrayOf(0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f, 1f), Shader.TileMode.CLAMP
            )
            striesAllumees = ComposeShader(st, masque, PorterDuff.Mode.DST_IN)
        }
    }

    /**
     * Le creux sous le doigt (idée 10) : un anneau sombre du côté opposé à la
     * lampe, un point clair de l'autre, et trois plis qui rayonnent. Il ne
     * vit que le temps d'un appui : dès que le doigt glisse, c'est la
     * déchirure qui parle.
     */
    private fun creuser(c: Canvas) {
        val lx = corps.left + lampeX
        val ly = corps.top + lampeY
        val ox = -(lx - doigtX) / corps.width() * sachet.x(6f)
        val oy = -(ly - doigtY) / corps.height() * sachet.x(6f)
        val r = sachet.x(24f)
        val anneau = creux ?: RadialGradient(
            0f, 0f, r, intArrayOf(0x0D3C0000, 0x663C0000, 0x003C0000), floatArrayOf(0.17f, 0.58f, 1f), Shader.TileMode.CLAMP
        ).also { creux = it }
        val point = eclatCreux ?: RadialGradient(
            0f, 0f, sachet.x(10f), 0x8CFFFFFF.toInt(), 0x00FFFFFF, Shader.TileMode.CLAMP
        ).also { eclatCreux = it }
        paintCreux.style = Paint.Style.FILL
        c.save(); c.translate(doigtX + ox, doigtY + oy)
        paintCreux.shader = anneau
        c.drawCircle(0f, 0f, r, paintCreux)
        c.restore()
        c.save(); c.translate(doigtX - ox, doigtY - oy)
        paintCreux.shader = point
        c.drawCircle(0f, 0f, sachet.x(10f), paintCreux)
        c.restore()
        paintCreux.shader = null
        paintCreux.style = Paint.Style.STROKE
        paintCreux.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 3) {
            val a = plisDoigt[2 * i]
            val co = kotlin.math.cos(a); val si = kotlin.math.sin(a)
            val r0 = sachet.x(9f); val r1 = sachet.x(9f + plisDoigt[2 * i + 1])
            val o = sachet.x(0.8f)
            paintCreux.color = 0x4D460000
            paintCreux.strokeWidth = sachet.x(1.6f)
            c.drawLine(doigtX + co * r0 + o, doigtY + si * r0 + o, doigtX + co * r1 + o, doigtY + si * r1 + o, paintCreux)
            paintCreux.color = 0xB3FFFFFF.toInt()
            paintCreux.strokeWidth = sachet.x(0.9f)
            c.drawLine(doigtX + co * r0, doigtY + si * r0, doigtX + co * r1, doigtY + si * r1, paintCreux)
        }
        paintCreux.style = Paint.Style.FILL
    }

    /**
     * L'œillet de suspension, percé dans la soudure du haut : il laisse voir
     * ce qu'il y a derrière la pochette, comme un vrai trou. Il est dessiné,
     * pas découpé (un `CLEAR` traverserait aussi le voile et montrerait le
     * carnet en pleine lumière).
     */
    private fun oeillet(c: Canvas, alpha: Int) {
        val x = corps.centerX()
        // Au milieu de la soudure du haut, qui va du bord aux pointillés.
        val y = (corps.top + ligne) / 2f
        // La fente de suspension telle qu'elle est percée sur les sachets du
        // commerce : un simple oblong aux bouts ronds. Essayée en trou de
        // serrure (une fente coiffée d'un rond), elle se lisait comme une
        // paire de lunettes à cette taille.
        val l = 32f * d
        val h = 10f * d
        val trou = Path().apply {
            addRoundRect(x - l / 2f, y - h / 2f, x + l / 2f, y + h / 2f, h / 2f, h / 2f, Path.Direction.CW)
        }
        p.shader = null
        p.color = 0xFF0B0F14.toInt()
        p.alpha = alpha * 225 / 255
        c.drawPath(trou, p)
        // Le bourrelet du poinçon, dessous@: la découpe a de l'épaisseur.
        c.save()
        c.translate(0f, 1.3f * d)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.3f * d
        p.color = Color.WHITE
        p.alpha = alpha * 85 / 255
        c.drawPath(trou, p)
        c.restore()
        p.style = Paint.Style.FILL
        p.alpha = alpha
    }

    /**
     * L'éventail de dos de cartes, à la place de l'emblème seul : trois cartes
     * posées en bouquet, celle du milieu bien droite. C'est ce que montrent
     * tous les sachets de cartes : ce qu'il y a dedans.
     */
    private fun eventail(c: Canvas, alpha: Int, dx: Float, dy: Float) {
        // Aux mesures de la maquette : des dos de 86 sur un sachet de 280,
        // écartés de 50 et ouverts de 15 degrés, autour du centre des rayons.
        val l = sachet.x(86f)
        val bmp = dosPret(l)
        val h = bmp.height.toFloat()
        val cx = corps.left + sachet.eventailX + dx
        val cy = corps.top + sachet.eventailY + dy
        val arrondi = l * 14f / Ornement.LARGEUR
        for ((angle, ecart) in ECARTS_EVENTAIL) {
            c.save()
            c.translate(cx + sachet.x(ecart), cy + if (ecart != 0f) sachet.x(12f) else 0f)
            c.rotate(angle)
            c.translate(-l / 2f, -h / 2f)
            // L'ombre du dos sur le film, en deux passes douces.
            paintColonne.style = Paint.Style.FILL
            paintColonne.shader = null
            paintColonne.color = 0xFF280000.toInt()
            paintColonne.alpha = alpha * 40 / 255
            c.drawRoundRect(-sachet.x(2f), sachet.x(1f), l + sachet.x(2f), h + sachet.x(5f), arrondi * 1.4f, arrondi * 1.4f, paintColonne)
            paintColonne.alpha = alpha * 60 / 255
            c.drawRoundRect(0f, sachet.x(2f), l, h + sachet.x(3f), arrondi, arrondi, paintColonne)
            paintDos.alpha = alpha
            c.drawBitmap(bmp, 0f, 0f, paintDos)
            c.restore()
        }
    }

    /**
     * Un dos gravé à la taille demandée, rendu une seule fois.
     *
     * [Ornement.dosOrne] est le dessin le plus cher de l'appli : trois
     * rosaces guillochées, une différence de chemins, la ferronnerie des
     * quatre angles, quarante perles et deux textes sur arc. Mesuré à 24 ms
     * à la taille de l'éventail (Skia en logiciel, 2026-12-14). Le sachet le
     * redessinait **trois fois par image** pendant qu'il respire, et une
     * quatrième, plus grande, pendant que la carte sort : une image coûtait
     * 116 ms au repos, si bien que le flottement avançait cinq fois par
     * seconde au lieu de soixante. Filmé par le propriétaire sur un Redmi,
     * le sachet tenait la même position cinq images de film d'affilée, puis
     * sautait d'un coup.
     *
     * Rien là-dedans ne change d'une image à l'autre : ni la rareté, ni le
     * jeu, ni la taille. On le rend donc une fois dans une image en mémoire,
     * qu'il suffit ensuite de poser. Les deux tailles demandées pèsent
     * ensemble moins de deux mégaoctets, rendues quand le sachet entre en
     * scène et rendues à la mémoire quand il en sort.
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

    private val dosEnBoite = HashMap<Int, Bitmap>()
    private val paintDos = Paint(Paint.FILTER_BITMAP_FLAG)

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        capteurs?.unregisterListener(this)
        capteurs = null
        posture.oublier()
        dosEnBoite.values.forEach { it.recycle() }
        dosEnBoite.clear()
        // Les couches de la face : rendues à la mémoire, refaites si la vue
        // revient (voir [onAttachedToWindow]).
        shFace = null; shFond = null; shDevant = null; shOmbrage = null
        shTextes = null; shStries = null; shPlis = null
        plisAllumes = null; striesAllumees = null
        sachet.liberer()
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
                // Le creux du doigt (idée 10) : trois plis tirés au sort.
                doigtX = ev.x; doigtY = ev.y
                val r = java.util.Random()
                for (i in 0 until 3) {
                    plisDoigt[2 * i] = i * 2.1f + r.nextFloat() * 1.2f
                    plisDoigt[2 * i + 1] = 10f + r.nextFloat() * 8f
                }
                invalidate()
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

        /** Le papier du dos des cartes, partagé avec les portes de [ChanteNwel]. */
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
         * voir [FaceSachet]. Les mêmes valeurs au quart de cette taille donnaient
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
        internal const val NOM_DOS = "SANBLÉ"

        /** L'éventail : l'angle de chaque dos et son écart au centre, en points de la maquette ; celui du milieu en dernier, devant. */
        internal val ECARTS_EVENTAIL = listOf(-15f to -50f, 15f to 50f, 0f to 0f)

        /** Pose la pochette scellée sur [hote], qui s'ouvre dans [surOuverte]. */
        fun poser(
            hote: ViewGroup, nombre: Int, animations: Boolean,
            meilleure: Rarete = Rarete.COMMUN,
            titre: String = TITRE_PAR_DEFAUT,
            picto: String? = null,
            surOuverte: () -> Unit
        ): Dechirure =
            Dechirure(hote.context, nombre, animations, meilleure, titre, picto, surOuverte).also {
                hote.addView(it, ViewGroup.LayoutParams(-1, -1))
                // Voir [FigerOrientation] : une rotation pendant la déchirure
                // recréait l'activité et emportait la pochette avant qu'elle
                // ait rendu ses cartes. Le verrou est rendu au détachement.
                FigerOrientation.tantQue(it)
            }

    }
}
