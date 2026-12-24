package com.example.kreyolkeyboard.carnet

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import java.util.Random

/**
 * L'habit des cartes de la série « An tan lontan » ([Serie.ANTAN]), l'édition
 * spéciale demandée par le propriétaire le 2026-12-24 : une carte postale
 * qu'on aurait gardée, dans le cadre de métal de son palier.
 *
 * Quatre signes, et le métal n'en est pas : il dit la rareté, comme sur les
 * autres cartes.
 *
 * - la **face** est un vieux papier piqué, au lieu de la teinte du mot ;
 * - la fenêtre porte la **marge dentelée** des tirages d'époque ;
 * - la scène est **jaunie** ([voile]), sans perdre ses couleurs ni son heure ;
 * - un **cachet de poste** est frappé sur le panneau de la carte ouverte
 *   ([Ornement.dessinerCachetAntan]). La vignette s'en passe : à 80 dp ses
 *   lettres seraient une tache.
 */
internal object Antan {

    /** La largeur de la marge blanche autour de la photo, en unités de carte. */
    private const val MARGE = 5.5f
    private const val DENT = 1.7f
    private const val PAS = 3.9f

    private const val BLANC_JAUNI = 0xFFF8EFD9.toInt()

    fun degradeFace(rarete: Rarete, vignette: Boolean): LinearGradient {
        val haut = if (vignette) Ornement.HAUTEUR_VIGNETTE else Ornement.HAUTEUR
        val bord = 12f + rarete.ordinal * 2f
        return LinearGradient(
            0f, bord, 0f, haut - bord,
            intArrayOf(0xFFF3E3BF.toInt(), 0xFFEBD5A8.toInt(), 0xFFD6B981.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }

    /**
     * Les piqûres du vieux papier, les mêmes pour un même mot : elles tombent
     * sous la fenêtre et le panneau comme partout, qui les recouvrent.
     */
    fun piqures(c: Canvas, p: Paint, mot: String, rarete: Rarete, vignette: Boolean) {
        val haut = if (vignette) Ornement.HAUTEUR_VIGNETTE else Ornement.HAUTEUR
        val bord = 15f + rarete.ordinal * 2f
        val hasard = Random(mot.hashCode().toLong())
        p.shader = null
        p.style = Paint.Style.FILL
        repeat(if (vignette) 26 else 60) {
            val r = 0.5f + hasard.nextFloat() * hasard.nextFloat() * 2.6f
            p.color = ((24 + hasard.nextInt(38)) shl 24) or 0x8A5A24
            c.drawCircle(
                bord + r + hasard.nextFloat() * (Ornement.LARGEUR - 2 * (bord + r)),
                bord + r + hasard.nextFloat() * (haut - 2 * (bord + r)), r, p
            )
        }
    }

    private val jauni = Paint().apply {
        color = 0xFFF4DDB2.toInt()
        xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
    }

    /** Le jaunissement de la photo, multiplié : les ombres restent sombres. */
    fun voile(c: Canvas, zone: RectF) = c.drawRect(zone, jauni)

    /** Le bord dentelé d'un tirage ancien, tracé une fois par carte. */
    class Marge(zone: RectF, private val decoupe: Path, arche: Boolean) {
        private val papier = Path().apply {
            val dedans = Ornement.cheminFenetre(RectF(zone).apply { inset(MARGE, MARGE) }, arche)
            // L'anneau, puis une dent ronde tous les PAS sur son bord intérieur.
            // `set`, et non `addPath` : `op` rend un tracé pair-impair, dont
            // `addPath` perdrait la règle, et l'anneau se remplirait.
            set(decoupe)
            op(dedans, Path.Op.DIFFERENCE)
            val mesure = PathMeasure(dedans, true)
            val n = (mesure.length / PAS).toInt()
            val pos = FloatArray(2)
            val dents = Path()
            for (i in 0 until n) {
                mesure.getPosTan(mesure.length * i / n, pos, null)
                dents.addCircle(pos[0], pos[1], DENT, Path.Direction.CW)
            }
            op(dents, Path.Op.UNION)
        }
        private val encre = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BLANC_JAUNI }
        private val ombre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x50301C08
            maskFilter = BlurMaskFilter(1.6f, BlurMaskFilter.Blur.NORMAL)
        }

        fun dessiner(c: Canvas) {
            c.save()
            c.clipPath(decoupe)
            c.save()
            c.translate(0.6f, 1.1f)
            c.drawPath(papier, ombre)
            c.restore()
            c.drawPath(papier, encre)
            c.restore()
        }
    }
}
