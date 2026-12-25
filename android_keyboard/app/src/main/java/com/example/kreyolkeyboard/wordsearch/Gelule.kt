package com.example.kreyolkeyboard.wordsearch

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.widget.GridView

/**
 * Les couleurs des mots trouvés (27.21.0, portées de LuxKeyb 70.8.0) : chaque mot garde la
 * sienne, et la grille devient un patchwork de ce qu'on a trouvé. Un fond
 * pastel et une encre foncée de la même famille, mesurés : le plus faible
 * tient 5,34:1. La liste reprend la même couleur pour le même mot.
 */
object CouleursDesMots {
    private val PAIRES = listOf(
        "#FFF59D" to "#5D4037", // jaune, 8,34:1
        "#F8BBD0" to "#880E4F", // rose, 5,85:1
        "#B3E5FC" to "#01579B", // bleu ciel, 5,47:1
        "#DCEDC8" to "#33691E", // vert anis, 5,34:1
        "#E1BEE7" to "#4A148C", // lilas, 7,19:1
        "#FFE0B2" to "#8D3B00", // orange, 6,00:1
        "#B2DFDB" to "#004D40", // menthe, 6,78:1
        "#FFCCBC" to "#8F2A0D"  // pêche, 5,83:1
    ).map { (f, e) -> Color.parseColor(f) to Color.parseColor(e) }

    /** Le fond du mot de rang [i] dans la grille. */
    fun fond(i: Int): Int = PAIRES[Math.floorMod(i, PAIRES.size)].first

    /** L'encre du mot de rang [i], sur son fond. */
    fun encre(i: Int): Int = PAIRES[Math.floorMod(i, PAIRES.size)].second

    /** Mokwaré saute le rose, qui y est la couleur du mot choisi. */
    private val MOKWARE = intArrayOf(0, 2, 3, 4, 5, 6, 7)

    /** Mo an plas saute la menthe, qui y montre où un mot peut aller. */
    private val MO_AN_PLAS = intArrayOf(0, 1, 2, 3, 4, 5, 7)

    /** L'indice de la paire pour le [rang]-ième mot trouvé de chaque jeu de grille. */
    fun pourMokware(rang: Int): Int = MOKWARE[Math.floorMod(rang, MOKWARE.size)]
    fun pourMoAnPlas(rang: Int): Int = MO_AN_PLAS[Math.floorMod(rang, MO_AN_PLAS.size)]
}

/**
 * La gélule du tracé des Mots Mêlés (27.21.0, portée de LuxKeyb 70.8.0) : au lieu de colorer les cases une
 * à une, une gélule orange pâle s'étire sous le doigt d'une case à l'autre,
 * comme un surligneur. Un mot trouvé la fait virer au vert menthe un court
 * instant avant qu'elle ne s'efface et que le mot prenne sa couleur ; un
 * tracé qui ne donne rien s'efface simplement, sans son ni rouge.
 *
 * Posée par-dessus la grille, de la même taille, elle ne prend jamais le
 * doigt : les touches passent à la grille dessous.
 */
@SuppressLint("ViewConstructor")
class Gelule(context: Context, private val grille: GridView) : View(context) {

    private val d = resources.displayMetrics.density
    private val fond = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val bord = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }

    private val gomme = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
    }

    private var debut = -1
    private var fin = -1
    private var reussie = false
    private var opacite = 1f
    private var animation: ValueAnimator? = null

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** Le tracé en cours, de la case [debut] à la case [fin]. */
    fun tracer(debut: Int, fin: Int) {
        animation?.cancel()
        this.debut = debut
        this.fin = fin
        reussie = false
        opacite = 1f
        invalidate()
    }

    /**
     * Le tracé est rendu. [trouve] : la gélule vire au vert, puis s'efface ;
     * sinon elle s'efface tout de suite. [anime] faux : elle disparaît d'un coup.
     */
    fun lacher(trouve: Boolean, anime: Boolean) {
        animation?.cancel()
        if (!anime || debut < 0) { effacer(); return }
        reussie = trouve
        animation = ValueAnimator.ofFloat(1f, 0f).apply {
            startDelay = if (trouve) 220L else 0L
            duration = if (trouve) 260L else 160L
            addUpdateListener { opacite = it.animatedValue as Float; invalidate() }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (opacite <= 0.01f) effacer()
                }
            })
            start()
        }
        invalidate()
    }

    fun effacer() {
        debut = -1
        fin = -1
        reussie = false
        opacite = 1f
        invalidate()
    }

    /** Le centre de la case [position], dans les coordonnées de la grille. */
    private fun centre(position: Int): Pair<Float, Float>? {
        val case = grille.getChildAt(position - grille.firstVisiblePosition) ?: return null
        return (case.left + case.width / 2f) to (case.top + case.height / 2f)
    }

    override fun onDraw(canvas: Canvas) {
        if (debut < 0 || fin < 0) return
        val a = centre(debut) ?: return
        val b = centre(fin) ?: return
        val cote = grille.getChildAt(0)?.width ?: return
        val epaisseur = cote * 0.84f
        fond.strokeWidth = epaisseur
        bord.strokeWidth = epaisseur
        // Le bord : un trait plus épais dessous, le fond par-dessus.
        val couleurBord = if (reussie) Color.parseColor("#00C853") else Color.parseColor("#FB8C00")
        val couleurFond = if (reussie) Color.parseColor("#69F0AE") else Color.parseColor("#FFB74D")
        bord.color = couleurBord
        bord.alpha = (200 * opacite).toInt()
        bord.strokeWidth = epaisseur + 2.5f * d
        fond.color = couleurFond
        // Translucide : les lettres restent lisibles à travers.
        fond.alpha = (110 * opacite).toInt()
        // Le creux du bord : on efface l'intérieur avant de poser le fond.
        gomme.strokeWidth = epaisseur
        val calque = canvas.saveLayer(null, null)
        canvas.drawLine(a.first, a.second, b.first, b.second, bord)
        canvas.drawLine(a.first, a.second, b.first, b.second, gomme)
        canvas.drawLine(a.first, a.second, b.first, b.second, fond)
        canvas.restoreToCount(calque)
    }
}
