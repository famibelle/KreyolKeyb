package com.example.kreyolkeyboard

import android.content.Context
import android.view.View
import android.view.ViewGroup

/**
 * Une rangée de pastilles qui passe à la ligne quand la largeur manque.
 *
 * Posée pour les « mots voisins » de la fiche du Dictionnaire : leur nombre
 * et leur longueur ne se savent qu'à l'exécution, `kou` en ayant cinq dont
 * deux de deux lettres, et un `LinearLayout` horizontal les pousserait hors
 * de l'écran plutôt que de les replier.
 *
 * Écrit ici plutôt que pris à FlexboxLayout : la dépendance pèse plus que
 * trente lignes, et c'est le seul endroit de l'application qui en a besoin.
 * L'écart entre deux pastilles est le même horizontalement et verticalement,
 * en pixels bruts comme le reste des mises en page de ce projet.
 */
class FlexLigne(context: Context) : ViewGroup(context) {

    /** L'écart entre deux pastilles, dans les deux sens. */
    var ecart: Int = 16

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val largeurMax = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        var x = 0
        var y = 0
        var hauteurRangee = 0

        for (i in 0 until childCount) {
            val enfant = getChildAt(i)
            if (enfant.visibility == View.GONE) continue
            measureChild(enfant, widthMeasureSpec, heightMeasureSpec)
            if (x > 0 && x + enfant.measuredWidth > largeurMax) {
                x = 0
                y += hauteurRangee + ecart
                hauteurRangee = 0
            }
            x += enfant.measuredWidth + ecart
            hauteurRangee = maxOf(hauteurRangee, enfant.measuredHeight)
        }

        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            y + hauteurRangee + paddingTop + paddingBottom
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val largeurMax = (r - l) - paddingLeft - paddingRight
        var x = paddingLeft
        var y = paddingTop
        var hauteurRangee = 0

        for (i in 0 until childCount) {
            val enfant = getChildAt(i)
            if (enfant.visibility == View.GONE) continue
            if (x > paddingLeft && x + enfant.measuredWidth - paddingLeft > largeurMax) {
                x = paddingLeft
                y += hauteurRangee + ecart
                hauteurRangee = 0
            }
            enfant.layout(x, y, x + enfant.measuredWidth, y + enfant.measuredHeight)
            x += enfant.measuredWidth + ecart
            hauteurRangee = maxOf(hauteurRangee, enfant.measuredHeight)
        }
    }
}
