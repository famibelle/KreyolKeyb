package com.example.kreyolkeyboard.voyage

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ce qui vit sur la carte du voyage : un colibri qui butine, un agouti qui
 * traverse le sentier, un garde-bœufs qui passe au-dessus de l'eau, et les
 * ronds des mares.
 *
 * C'est une **vue à part**, posée sur [VueVoyage] et de la même taille, et
 * c'est tout l'intérêt : la route fait plus de quatre mille points de haut et
 * porte quelque deux mille traits de forêt, de sentier et d'eau. Les faire
 * réenregistrer vingt fois par seconde pour un colibri de cinq points aurait
 * coûté la fluidité du défilement. Ici, seule cette vue se redessine, et elle
 * ne dessine que les bêtes de la fenêtre.
 *
 * Elle ne garde aucune image : tout est tracé, et la place de chaque bête
 * vient d'une empreinte de son étape, comme la forêt. En mémoire, cela ne
 * coûte que sa liste de traits, quelques dizaines.
 *
 * Les espèces sont celles de la forêt tropicale de Guadeloupe, et chacune
 * bouge comme la sienne : le colibri est le seul à faire du sur-place, le
 * garde-bœufs bat des ailes sans planer, l'agouti traverse et disparaît sous
 * le couvert. Pas de chauve-souris, pas d'oiseau qui plane sans raison.
 */
class VueFaune(context: Context, private val route: VueVoyage) : View(context) {

    private val d = resources.displayMetrics.density
    private val etapes = Voyage.ETAPES

    /** Le haut et la hauteur de ce qu'on voit, posés par le fragment. */
    var fenetre = 0
    var hauteurFenetre = 0

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val depart = SystemClock.uptimeMillis()
    private var anime = false

    private val plume = Color.parseColor("#FBFAF6")
    private val plumeOmbre = Color.parseColor("#D9D6CC")
    private val colibriCorps = Color.parseColor("#2E7D5B")
    private val colibriGorge = Color.parseColor("#C2185B")
    private val pelage = Color.parseColor("#8A6240")
    private val pelageClair = Color.parseColor("#A9825A")
    private val ombre = Color.parseColor("#22000000")
    private val ride = Color.parseColor("#80FFFFFF")

    private val battement = Runnable { invalidate(); programmer() }

    /** Vingt images par seconde : des bêtes lentes, et trois fois moins de travail. */
    private fun programmer() {
        if (anime) postOnAnimationDelayed(battement, 50L)
    }

    fun demarrer() {
        if (anime) return
        anime = true
        programmer()
    }

    fun arreter() {
        anime = false
        removeCallbacks(battement)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (anime) programmer()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(battement)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), route.measuredHeight)
    }

    override fun onDraw(canvas: Canvas) {
        val t = (SystemClock.uptimeMillis() - depart) / 1000f
        val haut = fenetre - route.pas
        val bas = fenetre + (if (hauteurFenetre > 0) hauteurFenetre else height) + route.pas
        for (i in etapes.indices) {
            val y = route.centreY(i)
            if (y < haut || y > bas) continue
            when (route.espece(i)) {
                0, 1 -> colibri(canvas, i, t)
                2 -> agouti(canvas, i, t)
                3 -> if (i % 5 == 3 || i % 4 == 1) gardeBoeufs(canvas, i, t)
                4 -> rondsDeLaMare(canvas, i, t)
            }
        }
    }

    /**
     * Le colibri : il tient en l'air devant une fleur, repart d'un trait vers
     * une autre, et recommence. Ses ailes ne se dessinent pas battue par
     * battue, elles sont un voile : à soixante battements la seconde, aucun
     * écran ne les montrerait autrement.
     */
    private fun colibri(canvas: Canvas, i: Int, t: Float) {
        // Trois balisiers, peints par la route, visités à tour de rôle en six
        // secondes ; l'oiseau tient en l'air juste au-dessus de la fleur.
        val cycle = 6f
        val u = ((t + route.alea(i, 303) * cycle) % cycle) / cycle
        val fleur = (u * 3f).toInt()
        val dans = (u * 3f) - fleur
        val a = route.posteColibri(i, fleur)
        val b = route.posteColibri(i, (fleur + 1) % 3)
        // Le trajet prend le quart du temps, le reste est du sur-place.
        val av = (dans / 0.25f).coerceAtMost(1f)
        val lisse = av * av * (3f - 2f * av)
        // Il se tient au-dessus de la fleur, et non dessus : c'est ce qui
        // donne au bec de quoi plonger dedans.
        val cx = a[0] + (b[0] - a[0]) * lisse + sin(t * 9f) * 0.8f * d
        val cy = a[1] + (b[1] - a[1]) * lisse + cos(t * 11f) * 0.8f * d - 7f * d

        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(cx - 5f * d, cy + 6f * d, cx + 5f * d, cy + 9.5f * d, p)
        p.color = 0x55FFFFFF
        canvas.drawOval(cx - 11f * d, cy - 4.4f * d, cx - 1f * d, cy + 2.6f * d, p)
        canvas.drawOval(cx + 1f * d, cy - 4.4f * d, cx + 11f * d, cy + 2.6f * d, p)
        p.color = colibriCorps
        canvas.drawOval(cx - 4.2f * d, cy - 3f * d, cx + 4.2f * d, cy + 3f * d, p)
        p.color = colibriGorge
        canvas.drawCircle(cx + 1.8f * d, cy + 0.5f * d, 1.7f * d, p)
        // Le bec, dans la fleur quand il boit, vers la suivante quand il y
        // vole : les deux se disent par le même point, celui où il va.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.1f * d
        p.color = colibriCorps
        val ang = kotlin.math.atan2(b[1] - cy, b[0] - cx)
        canvas.drawLine(
            cx, cy, cx + cos(ang) * 7.5f * d, cy + sin(ang) * 7.5f * d, p
        )
    }

    /**
     * L'agouti : il sort du couvert, traverse le sentier à petits bonds et
     * rentre de l'autre côté. Dix secondes de forêt pour quatre de traversée.
     */
    private fun agouti(canvas: Canvas, i: Int, t: Float) {
        val cycle = 14f
        val u = ((t + route.alea(i, 330) * cycle) % cycle)
        if (u > 5f) return
        val av = u / 5f
        // Perpendiculairement au sentier, et sur le sentier : une bête qui
        // traverse coupe le chemin, elle ne le longe pas.
        val s = route.pointSentier(i, 0.3f + route.alea(i, 331) * 0.4f)
        val sens = if (route.alea(i, 332) > 0.5f) 1f else -1f
        val nx = s[3] * sens
        val ny = -s[2] * sens
        val x = s[0] - nx * 52f * d + nx * 104f * d * av
        val y = s[1] - ny * 52f * d + ny * 104f * d * av
        // Les bonds : le corps monte et descend trois fois dans la traversée.
        val bond = kotlin.math.abs(sin(av * 9f)) * 1.6f * d
        val fondu = (kotlin.math.min(av, 1f - av) * 6f).coerceIn(0f, 1f)

        p.style = Paint.Style.FILL
        p.alpha = 255
        p.color = ombre
        p.alpha = (34 * fondu).toInt()
        canvas.drawOval(x - 7f * d, y + 3f * d, x + 7f * d, y + 6.5f * d, p)
        p.color = pelage
        p.alpha = (255 * fondu).toInt()
        canvas.drawOval(x - 7f * d, y - 4f * d - bond, x + 7f * d, y + 3f * d - bond, p)
        p.color = pelageClair
        canvas.drawCircle(x + sens * 7f * d, y - 2.6f * d - bond, 2.8f * d, p)
        p.alpha = 255
    }

    /**
     * Le garde-bœufs : blanc, il traverse la fenêtre au-dessus de l'eau à
     * coups d'ailes lents et continus. Il ne plane pas : seule la frégate le
     * fait, et elle est de la mer.
     */
    private fun gardeBoeufs(canvas: Canvas, i: Int, t: Float) {
        val cycle = 16f
        val u = ((t + route.alea(i, 340) * cycle) % cycle) / cycle
        if (u > 0.62f) return
        val av = u / 0.62f
        val sens = if (route.alea(i, 341) > 0.5f) 1f else -1f
        val x = if (sens > 0) -20f * d + (width + 40f * d) * av
        else width + 20f * d - (width + 40f * d) * av
        val y = route.centreY(i) - route.pas * (0.35f + route.alea(i, 342) * 0.25f) +
            sin(av * 3.2f) * 9f * d
        val battue = sin(t * 4.4f + route.alea(i, 343) * 6f)

        p.style = Paint.Style.FILL
        p.color = ombre
        p.alpha = 26
        canvas.drawOval(x - 8f * d, y + 11f * d, x + 8f * d, y + 15f * d, p)
        p.alpha = 255
        // Le corps, puis les deux ailes, ouvertes ou relevées.
        p.color = plume
        canvas.drawOval(x - 5f * d, y - 2.4f * d, x + 5f * d, y + 2.4f * d, p)
        val aile = Path()
        for (c in intArrayOf(-1, 1)) {
            aile.reset()
            aile.moveTo(x, y - 1f * d)
            aile.quadTo(
                x + c * 7f * d, y - 3f * d + battue * 5f * d,
                x + c * 13f * d, y + 1f * d + battue * 8f * d
            )
            aile.quadTo(x + c * 7f * d, y + 2.4f * d + battue * 3f * d, x, y + 1.4f * d)
            aile.close()
            p.color = if (battue > 0) plumeOmbre else plume
            canvas.drawPath(aile, p)
        }
        p.color = plume
        canvas.drawCircle(x + sens * 5.4f * d, y - 1.4f * d, 2f * d, p)
    }

    /** Les ronds d'une mare : une goutte, trois anneaux qui s'ouvrent et s'effacent. */
    private fun rondsDeLaMare(canvas: Canvas, i: Int, t: Float) {
        val m = route.centreMare(i) ?: return
        val cycle = 5f
        p.style = Paint.Style.STROKE
        for (k in 0 until 3) {
            val u = ((t + route.alea(i, 350 + k) * cycle + k * 1.4f) % cycle) / cycle
            val r = m[2] * (0.1f + 0.75f * u)
            p.strokeWidth = (1.6f - u) * d
            p.color = ride
            p.alpha = ((1f - u) * 150).toInt()
            canvas.drawOval(m[0] - r, m[1] - r * 0.7f, m[0] + r, m[1] + r * 0.7f, p)
        }
        p.alpha = 255
    }
}
