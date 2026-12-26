package com.example.kreyolkeyboard.voyage

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import com.example.kreyolkeyboard.Matiere

/**
 * Le voyage en une bande, pour « Kréyòl an mwen » (porté de LuxKeyb 74.7.0).
 *
 * La route entière est un écran à elle seule : trente-deux jalons sur six
 * régions, qu'on parcourt du pouce. Ici on n'en montre que les abords de
 * l'étape en cours, assez pour reconnaître où l'on en est et donner envie
 * d'ouvrir. La vue ne lit rien dans les préférences : les jalons lui sont
 * posés, comme à [VueVoyage].
 */
class ApercuVoyage(context: Context) : View(context) {

    /** Les jalons montrés, du plus ancien au plus récent. */
    class Jalon(
        val numero: Int,
        val mots: Int,
        val ouverte: Boolean,
        val actuelle: Boolean,
        val lieu: String
    )

    var jalons: List<Jalon> = emptyList()
        set(valeur) { field = valeur; invalidate() }

    /** Le nom de la région de l'étape en cours, sur son panneau de bois. */
    var region: String = ""
        set(valeur) { field = valeur; invalidate() }

    private val d = resources.displayMetrics.density
    private val encre = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onMeasure(largeur: Int, hauteur: Int) {
        setMeasuredDimension(MeasureSpec.getSize(largeur), (116 * d).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val jalons = jalons.ifEmpty { return }
        val h = height.toFloat()
        // Assez de marge pour que le premier jeton ne morde pas le coin
        // arrondi de la bande.
        val marge = 26f * d
        val pas = (width - 2 * marge) / (jalons.size - 1).coerceAtLeast(1)
        val y = h * 0.58f

        encre.color = Color.parseColor("#F3EDE1")
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), h), 12f * d, 12f * d, encre)

        trait.color = Matiere.couleur(Matiere.BOIS_BORD)
        trait.alpha = 110
        for (i in 0 until jalons.size - 1) {
            val x1 = marge + i * pas
            var x = x1 + 16f * d
            while (x < x1 + pas - 16f * d) {
                canvas.drawCircle(x, y, 2.2f * d, trait)
                x += 9f * d
            }
        }

        jalons.forEachIndexed { i, jalon ->
            val x = marge + i * pas
            val r = if (jalon.actuelle) 21f * d else 15f * d
            // L'épaisseur du jeton, comme une pièce posée.
            encre.color = Matiere.couleur(Matiere.BOIS_BORD)
            encre.alpha = if (jalon.actuelle) 190 else 90
            canvas.drawCircle(x, y + 2.5f * d, r, encre)
            encre.alpha = 255
            encre.color = when {
                jalon.mots > 0 -> Color.parseColor("#27864D")
                jalon.actuelle -> Matiere.couleur(Matiere.PAPIER)
                jalon.ouverte -> Color.parseColor("#EDE3C8")
                else -> Color.parseColor("#E4DECD")
            }
            canvas.drawCircle(x, y, r, encre)

            encre.textAlign = Paint.Align.CENTER
            if (jalon.actuelle) {
                encre.color =
                    if (jalon.mots > 0) Color.WHITE else Matiere.couleur(Matiere.ENCRE)
                encre.textSize = 16f * d
                encre.isFakeBoldText = true
                canvas.drawText("${jalon.numero}", x, y + 6f * d, encre)
                // Le lieu de l'étape en cours, sous son jeton : c'est lui
                // qu'on reconnaît, pas le numéro.
                encre.color = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
                encre.textSize = 11f * d
                encre.isFakeBoldText = false
                // Au départ du voyage, l'étape en cours est le premier jeton
                // de la bande : son nom, centré sous lui, sortait par la
                // gauche. Il reste dans la bande.
                val nom = coupe(jalon.lieu, pas * 1.6f)
                val demi = encre.measureText(nom) / 2f
                val xNom = x.coerceIn(demi + 6f * d, width - demi - 6f * d)
                canvas.drawText(nom, xNom, y + r + 15f * d, encre)
            } else {
                encre.color =
                    if (jalon.mots > 0) Color.WHITE else Matiere.couleur(Matiere.ENCRE_ATTENUEE)
                encre.textSize = 12f * d
                encre.isFakeBoldText = false
                canvas.drawText("${jalon.numero}", x, y + 4f * d, encre)
            }
        }

        // Le panneau de la région, planté au-dessus du jalon en cours.
        val courant = jalons.indexOfFirst { it.actuelle }.takeIf { it >= 0 } ?: return
        if (region.isBlank()) return
        encre.textSize = 12f * d
        encre.isFakeBoldText = true
        encre.textAlign = Paint.Align.CENTER
        val largeurTexte = encre.measureText(region.uppercase())
        var x = marge + courant * pas
        val demi = largeurTexte / 2 + 12f * d
        x = x.coerceIn(demi + 4f * d, width - demi - 4f * d)
        val haut = 8f * d
        val bas = haut + 24f * d
        encre.color = Matiere.couleur(Matiere.BOIS_BORD)
        canvas.drawRect(x - 2f * d, bas, x + 2f * d, y - 14f * d, encre)
        encre.color = Matiere.couleur(Matiere.BOIS)
        canvas.drawRoundRect(RectF(x - demi, haut, x + demi, bas), 4f * d, 4f * d, encre)
        encre.color = Matiere.couleur(Matiere.ENCRE)
        canvas.drawText(region.uppercase(), x, bas - 7f * d, encre)
    }

    /** Le nom du lieu, raccourci à la largeur qu'il a sous son jeton. */
    private fun coupe(texte: String, large: Float): String {
        if (encre.measureText(texte) <= large) return texte
        var court = texte
        while (court.length > 4 && encre.measureText("$court…") > large) {
            court = court.dropLast(1)
        }
        return "$court…"
    }
}
