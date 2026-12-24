package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/**
 * Le clavier endormi : la disposition par défaut, dessinée en gris sous la
 * page qui demande de le réveiller.
 *
 * L'écran dit « votre clavier dort » ; le montrer vaut mieux que l'écrire.
 * C'est le dessin de [MiniClavier], passé en noir et blanc par une matrice de
 * saturation nulle, parce qu'un clavier décoloré se lit comme un clavier
 * éteint sans qu'on ait à le dire.
 *
 * Il ne réagit à rien : ce n'est pas un clavier d'essai, c'est une image.
 */
class ClavierEndormi(context: Context) : View(context) {

    private val mini = MiniClavier(context.resources)
    private val d = context.resources.displayMetrics.density

    /** Saturation nulle, et un voile clair : le clavier dort, il ne crie pas. */
    private val voile = Paint().apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        alpha = 190
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val largeur = MeasureSpec.getSize(widthMeasureSpec)
        // Les quatre rangées, plus la marge que le fond déborde de chaque côté.
        setMeasuredDimension(largeur, (mini.hauteur() + 8f * d).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val zone = RectF(4f * d, 4f * d, width - 4f * d, height - 4f * d)
        val couche = canvas.saveLayer(null, voile)
        mini.dessiner(canvas, zone, mini.placer(zone))
        canvas.restoreToCount(couche)
    }
}
