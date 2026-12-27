package com.example.kreyolkeyboard.voyage

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import java.util.Calendar

/**
 * La nuit sur la planche du voyage : de 18 h 30 à 6 h, à l'heure du téléphone
 * (demande du propriétaire, 2026-12-27).
 *
 * Les bornes sont celles de la Guadeloupe, où le soleil se couche entre
 * 17 h 35 et 18 h 50 et se lève entre 5 h 35 et 6 h 40 toute l'année : une
 * heure fixe suffit, sans position ni calcul. C'est l'heure du téléphone et
 * non celle de l'île, pour que la planche s'assombrisse quand il fait nuit
 * chez la personne qui la regarde.
 */
internal object Nuit {

    /** La tombée du jour et le lever, en minutes depuis minuit. */
    const val TOMBEE = 18 * 60 + 30
    const val LEVER = 6 * 60

    /** L'horloge, remplaçable par les tests. */
    var maintenant: () -> Calendar = { Calendar.getInstance() }

    private fun minute(c: Calendar) = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)

    fun ilFaitNuit(c: Calendar = maintenant()): Boolean = minute(c).let { it >= TOMBEE || it < LEVER }

    /** Combien de millisecondes avant que le jour tombe ou se lève. */
    fun avantLaBascule(c: Calendar = maintenant()): Long {
        val m = minute(c)
        val borne = when {
            m < LEVER -> LEVER
            m < TOMBEE -> TOMBEE
            else -> LEVER + 24 * 60
        }
        return (borne - m) * 60_000L - c.get(Calendar.SECOND) * 1000L - c.get(Calendar.MILLISECOND)
    }

    /**
     * Le clair de lune : les couleurs du jour à demi éteintes, puis tirées
     * vers le bleu.
     *
     * Un filtre posé sur les pinceaux, et non une seconde palette : la route
     * a quatre-vingts teintes, et une couleur ajoutée plus tard aurait
     * manqué sa jumelle de nuit sans que rien ne le dise. Il ne coûte pas de
     * calque : sur une couleur unie, il se réduit à une autre couleur unie.
     * Aucun décalage dans la matrice, donc le noir des ombres reste noir.
     */
    val filtre = ColorMatrixColorFilter(
        ColorMatrix().apply {
            setSaturation(0.72f)
            postConcat(ColorMatrix().apply { setScale(0.26f, 0.39f, 0.49f, 1f) })
        }
    )

    /** Le papier des étiquettes et leur encre : clair sur sombre, la nuit. */
    val papier = Color.parseColor("#1B2A38")
    val encre = Color.parseColor("#F3EBD8")
    val encreAttenuee = Color.parseColor("#AEB8BF")
    /** Le vert du gain, éclairci : celui du jour s'éteint sur le papier de nuit. */
    val vert = Color.parseColor("#6FD39A")
    /** Le fond derrière la route, vu à ses deux bouts. */
    val fond = Color.parseColor("#1F2F3C")
    /** Une flamme, une ampoule, une fenêtre : la même lumière chaude. */
    val lampe = Color.parseColor("#FFD27A")
    val lune = Color.parseColor("#E6EEF5")
}
