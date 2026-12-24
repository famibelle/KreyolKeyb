package com.example.kreyolkeyboard.table

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.widget.LinearLayout

/**
 * La progression d'une manche en perles (27.17.0, porté de LuxKeyb 70.5.0), à la place de
 * la barre fine : une perle par question, creusée tant qu'elle est à venir,
 * cerclée de la couleur du jeu pour la question en cours, pleine de la
 * couleur du jeu pour une réponse juste du premier coup, de bois pour un
 * mot retrouvé après un essai. On compte d'un coup d'œil ce qu'on a réussi.
 *
 * Rien ne s'y lit en couleur seule : le compteur « 3 / 10 » reste à côté.
 */
class Perles(ctx: Context, private val couleurJeu: Int) : View(ctx) {

    enum class Etat { A_VENIR, JUSTE, APRES_ESSAI }

    private var etats: List<Etat> = emptyList()
    private var courante = -1
    private val dp = resources.displayMetrics.density
    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        layoutParams = LinearLayout.LayoutParams(0, (16 * dp).toInt(), 1f).apply {
            marginStart = (10 * dp).toInt(); marginEnd = (10 * dp).toInt()
        }
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** Montre [etats], la perle [courante] cerclée (-1 : aucune). */
    fun montrer(etats: List<Etat>, courante: Int) {
        this.etats = etats
        this.courante = courante
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val n = etats.size
        if (n == 0) return
        val ecart = 5 * dp
        val diametre = minOf(height - 2 * dp, (width - 2 * dp - ecart * (n - 1)) / n)
        val r = diametre / 2
        val cy = height / 2f
        for (i in 0 until n) {
            val cx = r + i * (diametre + ecart) + dp
            when (etats[i]) {
                Etat.A_VENIR -> {
                    pinceau.style = Paint.Style.FILL
                    pinceau.color = Color.parseColor(TableDeJeu.CREUX)
                    canvas.drawCircle(cx, cy, r, pinceau)
                }
                Etat.JUSTE -> {
                    pinceau.style = Paint.Style.FILL
                    pinceau.color = TableDeJeu.ombre(couleurJeu)
                    canvas.drawCircle(cx, cy, r, pinceau)
                    pinceau.color = couleurJeu
                    canvas.drawCircle(cx, cy - dp, r - dp, pinceau)
                }
                Etat.APRES_ESSAI -> {
                    pinceau.style = Paint.Style.FILL
                    pinceau.color = Color.parseColor(TableDeJeu.BOIS_BORD)
                    canvas.drawCircle(cx, cy, r, pinceau)
                    pinceau.color = Color.parseColor(TableDeJeu.BOIS)
                    canvas.drawCircle(cx, cy - dp, r - dp, pinceau)
                }
            }
            if (i == courante) {
                pinceau.style = Paint.Style.STROKE
                pinceau.strokeWidth = 2 * dp
                pinceau.color = couleurJeu
                canvas.drawCircle(cx, cy, r - dp, pinceau)
            }
        }
    }
}
