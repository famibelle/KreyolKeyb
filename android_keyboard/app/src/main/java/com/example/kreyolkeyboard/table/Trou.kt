package com.example.kreyolkeyboard.table

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.style.ReplacementSpan
import android.widget.TextView
import com.example.kreyolkeyboard.Encres

/**
 * Le trou d'une phrase à compléter (27.17.0, porté de LuxKeyb 70.5.0) : un creux dans la
 * ligne, de la largeur du plus long des mots proposés, où vient se loger la
 * tuile qu'on y glisse. Il remplace les tirets soulignés d'avant, qui se
 * lisaient comme un champ de formulaire.
 *
 * Trois états : **vide** (le creux de la table, son ombre intérieure en
 * haut), **visé** (une tuile passe au-dessus : il s'entoure de la couleur du
 * jeu) et **rempli** (la tuile verte du mot juste, texte blanc à 5,13:1).
 * La largeur ne change pas d'un état à l'autre : la phrase ne se
 * réorganise pas sous le doigt.
 */
class Trou(
    private val ctx: Context,
    private val propositions: List<String>,
    private val couleurJeu: Int
) : ReplacementSpan() {

    var vise = false
    var mot: String? = null
    var couleurRempli = Color.parseColor(Encres.VERT)

    /** L'agrandissement du trou, pour le rebond d'une tuile qui s'y pose. */
    var echelle = 1f

    private val dp = ctx.resources.displayMetrics.density
    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val ecriture = Paint(Paint.ANTI_ALIAS_FLAG)
    private val boite = RectF()

    private fun largeur(paint: Paint): Float {
        ecriture.set(paint)
        ecriture.typeface = Typeface.create(paint.typeface, Typeface.BOLD)
        val plusLong = propositions.maxOfOrNull { ecriture.measureText(it) } ?: (paint.textSize * 4)
        return maxOf(plusLong, paint.textSize * 3.5f) + 20 * dp
    }

    override fun getSize(
        paint: Paint, text: CharSequence?, start: Int, end: Int, fm: Paint.FontMetricsInt?
    ): Int {
        if (fm != null) {
            paint.getFontMetricsInt(fm)
            // Le trou dépasse la ligne. Entre deux lignes l'interligne le loge ;
            // sur la première et la dernière, `top` et `bottom` lui font la
            // place, sans quoi son bord serait rogné.
            fm.top = minOf(fm.top, fm.ascent - (4 * dp).toInt())
            fm.bottom = maxOf(fm.bottom, fm.descent + (5 * dp).toInt())
        }
        return (largeur(paint) + 4 * dp).toInt()
    }

    override fun draw(
        canvas: Canvas, text: CharSequence?, start: Int, end: Int,
        x: Float, top: Int, y: Int, bottom: Int, paint: Paint
    ) {
        val l = largeur(paint)
        val fmx = paint.fontMetrics
        val haut = y + fmx.ascent - 3 * dp
        val bas = y + fmx.descent + 4 * dp
        val cx = x + 2 * dp + l / 2
        val cy = (haut + bas) / 2
        val demiL = l / 2 * echelle
        val demiH = (bas - haut) / 2 * (if (echelle > 1f) 2f - echelle else echelle)
        boite.set(cx - demiL, cy - demiH, cx + demiL, cy + demiH)
        val r = 9 * dp
        val rempli = mot
        if (rempli == null) {
            fond.shader = null
            fond.color = Color.parseColor(TableDeJeu.CREUX)
            canvas.drawRoundRect(boite, r, r, fond)
            // L'ombre intérieure du haut, comme les cases creusées de la table.
            fond.shader = LinearGradient(
                0f, boite.top, 0f, boite.top + 7 * dp,
                Color.argb(60, 0, 0, 0), Color.argb(0, 0, 0, 0), Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(boite, r, r, fond)
            fond.shader = null
            if (vise) {
                trait.color = couleurJeu
                trait.strokeWidth = 2.5f * dp
                canvas.drawRoundRect(boite, r, r, trait)
            }
        } else {
            fond.shader = null
            fond.color = TableDeJeu.ombre(couleurRempli)
            canvas.drawRoundRect(boite, r, r, fond)
            fond.color = couleurRempli
            boite.bottom -= 3 * dp
            canvas.drawRoundRect(boite, r, r, fond)
            ecriture.set(paint)
            ecriture.typeface = Typeface.create(paint.typeface, Typeface.BOLD)
            ecriture.color = Color.WHITE
            ecriture.textAlign = Paint.Align.CENTER
            canvas.drawText(rempli, cx, y - 1.5f * dp, ecriture)
        }
    }

    companion object {
        /**
         * La boîte du trou dans [tv], en coordonnées de fenêtre, ou `null`
         * avant la mise en page. [debut] est la position du trou dans le texte.
         */
        fun boite(tv: TextView, debut: Int): RectF? {
            val layout = tv.layout ?: return null
            val ligne = layout.getLineForOffset(debut)
            val trou = (tv.text as? android.text.Spanned)
                ?.getSpans(debut, debut + 1, Trou::class.java)?.firstOrNull() ?: return null
            val gauche = layout.getPrimaryHorizontal(debut)
            val largeur = trou.getSize(tv.paint, tv.text, debut, debut + 1, null)
            val base = layout.getLineBaseline(ligne)
            val fm = tv.paint.fontMetrics
            val dp = tv.resources.displayMetrics.density
            val ou = IntArray(2).also { tv.getLocationInWindow(it) }
            val x0 = ou[0] + tv.totalPaddingLeft - tv.scrollX
            val y0 = ou[1] + tv.totalPaddingTop - tv.scrollY
            return RectF(
                x0 + gauche, y0 + base + fm.ascent - 3 * dp,
                x0 + gauche + largeur, y0 + base + fm.descent + 4 * dp
            )
        }
    }
}
