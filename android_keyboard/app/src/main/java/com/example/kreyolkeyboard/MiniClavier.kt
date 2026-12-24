package com.example.kreyolkeyboard

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

/**
 * Le clavier en miniature : la disposition par défaut, ses poids et les
 * couleurs du thème clair, pour que l'image ressemble à ce que l'utilisateur
 * trouvera en tapant.
 *
 * Les rangées et les poids sont lus sur [KeyboardLayoutManager], jamais
 * recopiés : une touche ajoutée au vrai clavier apparaît ici sans qu'on y
 * touche, et une miniature qui mentirait sur la disposition ne servirait à
 * rien.
 *
 * Porté de LuxKeyb 74.2.0, dont la version porte en plus le doigt et les
 * pastilles numérotées de leurs animations de visite, que nous n'avons pas.
 */
class MiniClavier(resources: Resources) {

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity

    /** Les quatre rangées du clavier alphabétique, champ de texte ordinaire. */
    val rangees: List<Array<String>> = listOf(
        KeyboardLayoutManager.RANGEE_1,
        KeyboardLayoutManager.RANGEE_2,
        KeyboardLayoutManager.RANGEE_3,
        arrayOf("123", ",", "é", "-", " ", "è", ".", "EMOJI", "⏎")
    )

    /** Les trois couleurs vives du produit, identiques dans les deux thèmes. */
    val vert = Color.parseColor("#27864D")
    val orange = Color.parseColor("#FF8C00")
    val bleu = Color.parseColor("#1E90FF")

    private val fond = Paint().apply { color = Color.parseColor("#F5F5F5") }
    private val touche = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bordure = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D6D6D6")
        style = Paint.Style.STROKE
        strokeWidth = 0.8f * d
    }
    private val lettre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 10f * sp
    }

    /** Hauteur d'une rangée et écart entre deux rangées. */
    val hauteurRangee = 20f * d
    val ecart = 3f * d

    /** Les touches posées dans [zone], rangée par rangée, dans l'ordre de [rangees]. */
    fun placer(zone: RectF): List<List<Pair<String, RectF>>> = rangees.mapIndexed { i, rangee ->
        val total = rangee.sumOf {
            KeyboardLayoutManager.poidsTouche(it).toDouble()
        }.toFloat()
        val unite = zone.width() / total
        var x = zone.left
        val y = zone.top + i * (hauteurRangee + ecart)
        rangee.map { cle ->
            val l = unite * KeyboardLayoutManager.poidsTouche(cle)
            val r = RectF(x + 1.2f * d, y, x + l - 1.2f * d, y + hauteurRangee)
            x += l
            cle to r
        }
    }

    fun hauteur(rangeesMontrees: Int = rangees.size) =
        rangeesMontrees * hauteurRangee + (rangeesMontrees - 1) * ecart

    /** Le fond du clavier et ses touches ; [alpha] estompe le tout. */
    fun dessiner(
        c: Canvas,
        zone: RectF,
        touches: List<List<Pair<String, RectF>>>,
        alpha: Int = 255
    ) {
        fond.alpha = alpha
        c.drawRect(
            zone.left - 4f * d, zone.top - 4f * d,
            zone.right + 4f * d, zone.bottom + 4f * d, fond
        )
        for (rangee in touches) for ((cle, r) in rangee) {
            val couleur = when (cle) {
                "⏎", "123", "EMOJI" -> vert
                " " -> bleu
                ",", ".", "-", "'" -> orange
                else -> Color.WHITE
            }
            touche.color = couleur
            touche.alpha = alpha
            c.drawRoundRect(r, 3f * d, 3f * d, touche)
            if (couleur == Color.WHITE) {
                bordure.alpha = alpha
                c.drawRoundRect(r, 3f * d, 3f * d, bordure)
            }
            val libelle = when (cle) {
                " " -> ""
                "EMOJI" -> "☺"
                else -> cle
            }
            lettre.color = if (couleur == Color.WHITE) Color.parseColor("#1A1A1A") else Color.WHITE
            lettre.alpha = alpha
            lettre.textSize = (if (libelle.length > 1) 7f else 10f) * sp
            c.drawText(
                libelle, r.centerX(),
                r.centerY() - (lettre.descent() + lettre.ascent()) / 2, lettre
            )
        }
    }
}
