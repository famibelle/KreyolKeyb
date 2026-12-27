package com.example.kreyolkeyboard.voyage

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.cos
import kotlin.math.sin

/**
 * Les petites bêtes volantes de la planche : le colibri, la libellule et la
 * luciole.
 *
 * Le colibri d'avant était un ovale de huit points entre deux voiles blancs :
 * un corps rond, deux ailes, pas de bec ni de queue qui se voie, c'est la
 * définition d'une mouche (le propriétaire, 2026-12-27). Chacune se reconnaît
 * maintenant à sa silhouette seule :
 *
 * - **le colibri** de profil, avec son bec long et courbe, sa queue et ses
 *   ailes hautes. C'est le colibri madère, à la gorge pourpre et aux ailes
 *   vertes, qui butine justement les balisiers ;
 * - **la libellule** vue d'en haut, quatre ailes en croix et un long
 *   abdomen, rouge rosé comme celles des mares de l'île ;
 * - **la luciole**, une lueur et rien d'autre : c'est tout ce qu'on en voit.
 *
 * Un liseré de papier cerne les deux premières : sur une canopée de trois
 * verts, une bête verte sans contour disparaît.
 *
 * Rien n'est alloué pendant le dessin, les tracés sont faits une fois.
 */
internal class Volants(private val d: Float) {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val lisere = Color.parseColor("#FFFDF6")
    private val ombre = Color.parseColor("#26000000")

    // -------------------------------------------------------- le colibri

    private val madereCorps = Color.parseColor("#33243F")
    private val madereGorge = Color.parseColor("#C2186B")
    private val madereAile = Color.parseColor("#1E8F62")
    private val madereAileClaire = Color.parseColor("#5CC596")
    private val madereQueue = Color.parseColor("#1F7F8C")

    /**
     * Le corps, tête en haut à droite et queue en bas à gauche : c'est la
     * tenue du vol sur place, presque debout devant la fleur. L'origine est
     * à l'épaule, l'unité est le point.
     */
    private val corps = Path().apply {
        moveTo(8.6f, -6.2f)
        cubicTo(7.6f, -9.4f, 3f, -9.6f, 1.6f, -6.4f)
        cubicTo(-0.6f, -3.6f, -4.6f, 0.6f, -7f, 5.6f)
        cubicTo(-3.4f, 6.4f, 2.4f, 4.6f, 4.8f, 0f)
        cubicTo(5.8f, -2.2f, 8.4f, -3.4f, 8.6f, -6.2f)
        close()
    }
    private val gorge = Path().apply {
        moveTo(8.5f, -5.6f)
        cubicTo(6.6f, -5.4f, 4.4f, -4.4f, 3.4f, -2.2f)
        cubicTo(4f, -0.6f, 4.6f, 0.2f, 4.7f, 0.1f)
        cubicTo(5.8f, -2.2f, 8.2f, -3f, 8.5f, -5.6f)
        close()
    }
    private val queue = Path().apply {
        moveTo(-4.6f, 2.4f)
        lineTo(-12.4f, 9.4f)
        lineTo(-9.4f, 10.4f)
        lineTo(-8.2f, 12.2f)
        lineTo(-2.6f, 5.4f)
        close()
    }
    /** Le bec, aussi long que le corps est large, et courbé vers le bas. */
    private val bec = Path().apply {
        moveTo(8.2f, -6.6f)
        quadTo(14f, -6.6f, BEC_X, BEC_Y)
    }
    /** Une aile, l'épaule à l'origine et la pointe vers le haut. */
    private val aile = Path().apply {
        moveTo(1.6f, 0.6f)
        cubicTo(3f, -6f, 0.6f, -12.6f, -5.4f, -17f)
        cubicTo(-7f, -11f, -5.6f, -4f, -2.2f, 0.8f)
        close()
    }

    /**
     * Un colibri dont le **bout du bec** est en ([x], [y]) : c'est lui qu'on
     * pose sur la fleur, le reste suit. [sens] vaut 1 quand il regarde à
     * droite, -1 à gauche.
     *
     * Les ailes battent entre deux positions, une à chaque trame, avec le
     * voile des autres battements derrière elles.
     */
    fun colibri(canvas: Canvas, x: Float, y: Float, sens: Float, t: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(sens * d * TAILLE, d * TAILLE)
        canvas.translate(-BEC_X, -BEC_Y)

        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(-9f, 13f, 6f, 17f, p)

        val battue = sin(t * 31f)
        // L'aile du fond, puis tout le corps, puis l'aile de devant.
        ailette(canvas, 26f + battue * 20f, madereAile)
        for (contour in booleanArrayOf(true, false)) {
            p.style = if (contour) Paint.Style.STROKE else Paint.Style.FILL
            p.strokeWidth = 2.4f
            p.color = if (contour) lisere else madereQueue
            canvas.drawPath(queue, p)
            if (!contour) p.color = madereCorps
            canvas.drawPath(corps, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = if (contour) 3f else 1.3f
            canvas.drawPath(bec, p)
        }
        p.style = Paint.Style.FILL
        p.color = madereGorge
        canvas.drawPath(gorge, p)
        p.color = lisere
        canvas.drawCircle(5.6f, -7f, 0.85f, p)
        ailette(canvas, -16f - battue * 24f, madereAileClaire)
        canvas.restore()
    }

    private fun ailette(canvas: Canvas, angle: Float, couleur: Int) {
        canvas.save()
        canvas.translate(0.4f, -3f)
        canvas.rotate(angle)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.8f
        p.color = lisere
        canvas.drawPath(aile, p)
        p.style = Paint.Style.FILL
        p.color = couleur
        canvas.drawPath(aile, p)
        canvas.restore()
    }

    // ------------------------------------------------------ la libellule

    private val libelluleCorps = Color.parseColor("#B3224F")
    private val libelluleAnneau = Color.parseColor("#E8708F")
    private val libelluleTete = Color.parseColor("#5E1530")
    private val libelluleAile = Color.parseColor("#D9F4FBFC")
    private val libelluleNervure = Color.parseColor("#5F7F8C")

    /** Une aile, l'attache à l'origine, étendue vers la droite. */
    private val aileLibellule = Path().apply {
        moveTo(0f, 0f)
        cubicTo(4f, -2.6f, 11f, -3f, 13.6f, -1f)
        cubicTo(14.2f, 0.8f, 9f, 2.2f, 0f, 0.8f)
        close()
    }

    /**
     * Une libellule vue d'en haut, la tête vers [angle] (en degrés, 0 vers la
     * droite). Les quatre ailes restent à plat et tremblent à peine : une
     * libellule ne les replie jamais.
     */
    fun libellule(canvas: Canvas, x: Float, y: Float, angle: Float, t: Float) {
        p.style = Paint.Style.FILL
        canvas.save()
        canvas.translate(x + 3f * d, y + 8f * d)
        canvas.scale(d * TAILLE, d * TAILLE)
        canvas.rotate(angle + 90f)
        p.color = ombre
        canvas.drawOval(-12f, -2f, 12f, 1.6f, p)
        canvas.drawRoundRect(-1.2f, -4f, 1.2f, 14f, 1.2f, 1.2f, p)
        canvas.restore()

        canvas.save()
        canvas.translate(x, y)
        canvas.scale(d * TAILLE, d * TAILLE)
        // Le dessin regarde vers le haut.
        canvas.rotate(angle + 90f)
        val fremir = sin(t * 27f) * 5f
        for (cote in floatArrayOf(1f, -1f)) {
            voilure(canvas, cote, -2.6f, -13f + fremir)
            voilure(canvas, cote, 0.2f, 15f - fremir)
        }
        p.style = Paint.Style.FILL
        // Le liseré, puis l'abdomen long et ses anneaux clairs.
        p.color = lisere
        canvas.drawRoundRect(-1.9f, 0f, 1.9f, 16f, 1.9f, 1.9f, p)
        canvas.drawOval(-3.2f, -5.4f, 3.2f, 3.2f, p)
        p.color = libelluleCorps
        canvas.drawRoundRect(-1.2f, 0f, 1.2f, 15.2f, 1.2f, 1.2f, p)
        canvas.drawOval(-2.5f, -4.6f, 2.5f, 2.6f, p)
        p.color = libelluleAnneau
        for (k in 0 until 4) canvas.drawRect(-1.2f, 4f + k * 2.8f, 1.2f, 4.8f + k * 2.8f, p)
        // Deux gros yeux, qui font toute la tête.
        p.color = libelluleTete
        canvas.drawCircle(-1.5f, -5.6f, 1.8f, p)
        canvas.drawCircle(1.5f, -5.6f, 1.8f, p)
        canvas.restore()
    }

    private fun voilure(canvas: Canvas, cote: Float, y: Float, angle: Float) {
        canvas.save()
        canvas.translate(cote * 1.4f, y)
        canvas.scale(cote, 1f)
        canvas.rotate(angle)
        p.style = Paint.Style.FILL
        p.color = libelluleAile
        canvas.drawPath(aileLibellule, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.7f
        p.color = libelluleNervure
        canvas.drawPath(aileLibellule, p)
        // La tache sombre du bout de l'aile, que toutes portent.
        p.strokeWidth = 1.3f
        canvas.drawLine(10.4f, -1.9f, 12.4f, -1.5f, p)
        canvas.restore()
    }

    // --------------------------------------------------------- la luciole

    private val lueur = Color.parseColor("#D8FF6A")
    private val coeur = Color.parseColor("#FBFFE0")

    /**
     * Une luciole, [eclat] de 0 à 1. Éteinte, elle ne se dessine pas : dans
     * le noir on ne voit pas une luciole, on voit sa lumière.
     */
    fun luciole(canvas: Canvas, x: Float, y: Float, eclat: Float) {
        if (eclat <= 0.02f) return
        p.style = Paint.Style.FILL
        p.color = lueur
        for (k in 0 until 4) {
            p.alpha = (eclat * (22 + k * 20)).toInt()
            canvas.drawCircle(x, y, (11f - k * 2.6f) * d, p)
        }
        p.color = coeur
        p.alpha = (eclat * 255).toInt()
        canvas.drawCircle(x, y, 1.7f * d, p)
        p.alpha = 255
    }

    companion object {
        /** Trente points environ, du bout du bec à la queue. */
        const val TAILLE = 1.15f
        private const val BEC_X = 19f
        private const val BEC_Y = -3.2f

        /** L'angle, en degrés, de ([dx], [dy]) sur l'écran. */
        fun angle(dx: Float, dy: Float): Float =
            Math.toDegrees(kotlin.math.atan2(dy, dx).toDouble()).toFloat()

        /** De [a] vers [b] par le plus court chemin. */
        fun tourner(a: Float, b: Float, u: Float): Float {
            val ecart = ((b - a) % 360f + 540f) % 360f - 180f
            return a + ecart * u
        }

        /** L'éclat d'une luciole : une montée vive, une chute lente, puis le noir. */
        fun pulsation(phase: Float): Float = when {
            phase < 0.12f -> phase / 0.12f
            phase < 0.6f -> { val r = 1f - (phase - 0.12f) / 0.48f; r * r }
            else -> 0f
        }

        /** Un point qui erre lentement autour de l'origine, entre -1 et 1. */
        fun errance(t: Float, graine: Float): Float =
            sin(t * 0.31f + graine * 6.28f) * 0.6f + cos(t * 0.17f + graine * 17f) * 0.4f
    }
}
