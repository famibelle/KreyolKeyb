package com.example.kreyolkeyboard.table

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.crossword.CrosswordGrid
import com.example.kreyolkeyboard.crossword.CrosswordWord

/**
 * La grille de Mokwaré et de Mo an plas (27.20.0, d'après LuxKeyb 71.0.0 et
 * 71.3.0) : des cases en relief de [cote] pixels, posées sur le tapis du jeu.
 * Elle ne fait que dessiner ; ce qu'une case vaut, chaque jeu le dit par
 * [peindre].
 *
 * Un LinearLayout et non une GridView : celle-ci vole le geste de défilement
 * vertical à la ScrollView parente, même en lecture seule.
 */
@SuppressLint("ViewConstructor")
class PlateauDeCases(
    ctx: Context,
    private val grille: CrosswordGrid,
    cote: Int,
    numeros: Boolean,
    toucher: (Int, Int) -> Unit
) : LinearLayout(ctx) {

    private val faces = HashMap<Int, GradientDrawable>()
    private val lettres = HashMap<Int, TextView>()

    init {
        orientation = VERTICAL
        // La vague soulève une case au-delà de sa ligne : sans cela elle
        // serait rognée en haut et en bas.
        clipChildren = false
        clipToPadding = false
        for (r in 0 until grille.height) {
            val ligne = LinearLayout(ctx).apply {
                orientation = HORIZONTAL
                clipChildren = false
                clipToPadding = false
            }
            for (c in 0 until grille.width) {
                val cadre = FrameLayout(ctx)
                if (grille.estCaseJouable(r, c)) equiper(cadre, r, c, cote, numeros, toucher)
                ligne.addView(cadre, LayoutParams(cote, cote).apply { setMargins(1, 1, 1, 1) })
            }
            addView(ligne)
        }
    }

    private fun equiper(
        cadre: FrameLayout, r: Int, c: Int, cote: Int, numeros: Boolean, toucher: (Int, Int) -> Unit
    ) {
        val cle = r * grille.width + c
        val (fond, face) = TableDeJeu.caseDeGrille(context)
        cadre.background = fond
        val lettre = TextView(context).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextSize(TypedValue.COMPLEX_UNIT_PX, cote * 0.52f)
            setTypeface(null, Typeface.BOLD)
            // La face s'arrête 2 dp au-dessus de son bord.
            setPadding(0, 0, 0, TableDeJeu.dp(context, 2f))
        }
        cadre.addView(lettre, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))
        if (numeros) grille.numerosParCase[cle]?.let { numero ->
            cadre.addView(TextView(context).apply {
                text = numero.toString()
                setTextSize(TypedValue.COMPLEX_UNIT_PX, minOf(cote * 0.28f, TableDeJeu.dp(context, 10f).toFloat()))
                includeFontPadding = false
                setPadding(TableDeJeu.dp(context, 2f), TableDeJeu.dp(context, 1f), 0, 0)
                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
            }, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.START or Gravity.TOP
            ))
        }
        cadre.setOnClickListener { toucher(r, c) }
        faces[cle] = face
        lettres[cle] = lettre
    }

    /** Écrit [lettre] dans la case, sur [fond], à l'[encre]. */
    fun peindre(r: Int, c: Int, lettre: Char?, fond: Int, encre: Int) {
        val cle = r * grille.width + c
        faces[cle]?.setColor(fond)
        lettres[cle]?.apply {
            text = lettre?.toString() ?: ""
            setTextColor(encre)
        }
    }

    /** Les cases de [mot], de la première lettre à la dernière. */
    fun cases(mot: CrosswordWord): List<View> = (0 until mot.length).mapNotNull {
        lettres[mot.rowAt(it) * grille.width + mot.colAt(it)]?.parent as? View
    }

    /** La case sous le point ([x], [y]) de l'écran, ligne et colonne, ou `null`. */
    fun caseSous(x: Float, y: Float): Pair<Int, Int>? {
        if (x.isNaN()) return null
        val o = IntArray(2)
        for ((cle, lettre) in lettres) {
            val cadre = lettre.parent as? View ?: continue
            cadre.getLocationOnScreen(o)
            if (x >= o[0] && x < o[0] + cadre.width && y >= o[1] && y < o[1] + cadre.height) {
                return (cle / grille.width) to (cle % grille.width)
            }
        }
        return null
    }
}
