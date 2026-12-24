package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/**
 * Un clavier en miniature, pour choisir son apparence en la voyant plutôt
 * qu'en lisant son nom (27.12.0, porté de LuxKeyb 74.9.0).
 *
 * Les réglages posaient la question en boutons radio, chacun suivi d'un
 * paragraphe : la page se lisait comme un formulaire alors que ce qu'elle
 * règle se voit. Les trois rangées de lettres suffisent à reconnaître un
 * thème.
 *
 * La vignette ne lit aucun réglage : l'écran lui dit quoi peindre et si elle
 * est choisie. Les lettres viennent de [KeyboardLayoutManager], donc une
 * touche ajoutée au vrai clavier apparaît ici sans rien à écrire.
 */
class VignetteClavier(
    context: Context,
    /** `true` pour les touches sombres, `false` pour les claires. */
    private val sombre: Boolean,
    /** La moitié droite en sombre : « comme le téléphone ». */
    private val mixte: Boolean = false
) : View(context) {

    var choisie: Boolean = false
        set(valeur) {
            field = valeur
            invalidate()
        }

    private val d = resources.displayMetrics.density
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lettre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }

    private val rangees = listOf(
        KeyboardLayoutManager.RANGEE_1,
        KeyboardLayoutManager.RANGEE_2,
        KeyboardLayoutManager.RANGEE_3
    ).map { rangee -> rangee.filter { it.length == 1 && it[0].isLetter() } }

    override fun onMeasure(largeur: Int, hauteur: Int) {
        val l = MeasureSpec.getSize(largeur)
        setMeasuredDimension(l, (l * 0.62f).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val r = 10f * d
        // Le fond du clavier, et la moitié sombre de « comme le téléphone ».
        p.color = if (sombre) Color.parseColor("#131313") else Color.parseColor("#F5F5F5")
        canvas.drawRoundRect(RectF(0f, 0f, w, h), r, r, p)
        if (mixte) {
            canvas.save()
            canvas.clipRect(w / 2f, 0f, w, h)
            p.color = Color.parseColor("#131313")
            canvas.drawRoundRect(RectF(0f, 0f, w, h), r, r, p)
            canvas.restore()
        }

        val marge = 8f * d
        val ecart = 3f * d
        val hauteurRangee = (h - 2 * marge - 2 * ecart) / 3f
        rangees.forEachIndexed { i, rangee ->
            if (rangee.isEmpty()) return@forEachIndexed
            val large = (w - 2 * marge) / rangees.maxOf { it.size }
            val debut = marge + ((w - 2 * marge) - large * rangee.size) / 2f
            val y = marge + i * (hauteurRangee + ecart)
            rangee.forEachIndexed { j, cle ->
                val x = debut + j * large
                val box = RectF(x + 1f * d, y, x + large - 1f * d, y + hauteurRangee)
                val nuit = sombre || (mixte && box.centerX() > w / 2f)
                p.color = if (nuit) Color.parseColor("#2B2B2B") else Color.WHITE
                canvas.drawRoundRect(box, 2.5f * d, 2.5f * d, p)
                lettre.color =
                    if (nuit) Color.parseColor("#F0F0F0") else Color.parseColor("#1A1A1A")
                lettre.textSize = minOf(hauteurRangee * 0.62f, large * 0.8f)
                canvas.drawText(
                    cle, box.centerX(),
                    box.centerY() - (lettre.descent() + lettre.ascent()) / 2, lettre
                )
            }
        }

        // Choisie : le cadre de kraft de la matière commune, comme l'onglet actif.
        if (choisie) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f * d
            p.color = Matiere.couleur(Matiere.KRAFT)
            canvas.drawRoundRect(
                RectF(1.5f * d, 1.5f * d, w - 1.5f * d, h - 1.5f * d), r, r, p
            )
            p.style = Paint.Style.FILL
        }
    }
}
