package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/**
 * La matière de l'application : le carton de la coque, le papier des cartes,
 * le kraft de ce qui se gagne (27.5.0, porté de LuxKeyb 74.0.0).
 *
 * Elle existe parce que les pages faisaient formulaire à remplir : un fond
 * gris `#F5F5F5`, des cartes blanches carrées, un bandeau bleu vif, des
 * rangées de texte. Ici une page est un objet posé sur une table : un carton
 * autour, du papier dessus, du kraft pour ce qui se gagne, du creux pour ce
 * qui attend.
 *
 * Le papier n'est pas emprunté : les fenêtres des cartes du carnet sont en
 * papier découpé en couches depuis la direction artistique du 2026-11-07, et
 * [KRAFT] est la couleur même du dos des cartes et des vingt-quatre portes de
 * Chanté Nwèl (`carnet.Dechirure.KRAFT`). La coque dit donc la même chose que
 * les cartes. Le madras, lui, reste sur le sachet et ne monte pas ici.
 *
 * **Les couleurs de marque ne bougent pas** : le vert et le bleu Potomitan
 * restent où ils portent un sens, dans le clavier et dans le contenu. Cette
 * matière est le support, jamais un signal.
 *
 * Chaque couleur qui porte du texte cite son contraste, mesuré et non estimé.
 */
object Matiere {

    /** Le carton de la coque, sous les cartes. L'encre y fait 13,74:1. */
    const val FOND = "#EDE6DA"

    /** Le papier d'une carte, posé sur le carton. L'encre y fait 16,09:1. */
    const val PAPIER = "#FBF8F3"

    /** Le fond de ce qui attend : une place vide, une pastille de compte. */
    const val CREUX = "#E9E4DA"

    /** Le filet qui borde le papier et détache la barre du contenu. */
    const val FILET = "#E7E1D6"

    /** L'encre courante : 13,74:1 sur le carton, 16,09:1 sur le papier. */
    const val ENCRE = "#1C1C1C"

    /** Le texte secondaire : 5,15:1 sur le carton, 6,03:1 sur le papier. */
    const val ENCRE_ATTENUEE = "#5F5F5F"

    /** Ce qui est gravé plutôt qu'écrit : 6,71:1 sur le carton. */
    const val GRAVEE = "#4E4E4E"

    /** Le kraft clair d'un tracé posé sur le kraft : 5,53:1 dessus. */
    const val BOIS_CLAIR = "#F3D9A4"

    /** Le kraft doré d'un jeton ou d'une plaque. */
    const val BOIS = "#E6C07B"

    /** Le bord inférieur d'un jeton, qui lui donne son épaisseur. */
    const val BOIS_BORD = "#B8894A"

    /**
     * Le kraft de ce qui se gagne, repris du dos des cartes du carnet
     * (`carnet.Dechirure.KRAFT`) plutôt qu'inventé ici : un seul brun dans
     * l'application. Le blanc y fait 7,61:1.
     */
    const val KRAFT = "#6D4C41"

    fun dp(ctx: Context, v: Float): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v, ctx.resources.displayMetrics
    ).toInt()

    fun couleur(hexa: String): Int = Color.parseColor(hexa)

    /**
     * Une feuille de papier posée sur le carton : fond clair, filet, coins
     * arrondis. C'est la carte de base de tous les écrans.
     */
    fun papier(ctx: Context, rayon: Float = 16f, fond: String = PAPIER): Drawable =
        GradientDrawable().apply {
            cornerRadius = dp(ctx, rayon).toFloat()
            setColor(couleur(fond))
            setStroke(dp(ctx, 1f), couleur(FILET))
        }

    /** Une place vide, creusée dans le carton : ce qui attend son contenu. */
    fun creux(ctx: Context, rayon: Float = 10f): Drawable =
        GradientDrawable().apply {
            cornerRadius = dp(ctx, rayon).toFloat()
            setColor(couleur(CREUX))
        }

    /**
     * Un jeton de kraft : le bord inférieur plus sombre donne l'épaisseur.
     * Pour les médailles, les jalons et les plaques.
     */
    fun bois(ctx: Context, rayon: Float = 12f): Drawable =
        GradientDrawable().apply {
            cornerRadius = dp(ctx, rayon).toFloat()
            setColor(couleur(BOIS))
            setStroke(dp(ctx, 1.5f), couleur(BOIS_BORD))
        }

    /** Une pilule pleine : le seul bouton d'action d'un écran. */
    fun pilule(ctx: Context, fond: String, rayon: Float = 24f): Drawable =
        GradientDrawable().apply {
            cornerRadius = dp(ctx, rayon).toFloat()
            setColor(couleur(fond))
        }

    /**
     * Le surtitre d'une section : capitales espacées, encre atténuée. Il
     * remplace les titres à emoji, qui faisaient autant de rubriques
     * concurrentes sur une même page.
     */
    fun surtitre(ctx: Context, texte: String): TextView = TextView(ctx).apply {
        text = texte.uppercase()
        textSize = 12f
        letterSpacing = 0.1f
        setTypeface(null, Typeface.BOLD)
        setTextColor(couleur(ENCRE_ATTENUEE))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 8f) }
    }

    /**
     * La colonne d'un écran : le carton en fond, les marges de lecture. À
     * utiliser à la place d'un `setBackgroundColor("#F5F5F5")` à la main.
     */
    fun coque(vue: View, marge: Float = 16f) {
        val ctx = vue.context
        vue.setBackgroundColor(couleur(FOND))
        val m = dp(ctx, marge)
        vue.setPadding(m, m, m, m)
    }

    /** Une carte de papier prête à recevoir du contenu. */
    fun carte(ctx: Context, rembourrage: Float = 16f): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        background = papier(ctx)
        val r = dp(ctx, rembourrage)
        setPadding(r, r, r, r)
        gravity = Gravity.START
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 12f) }
    }
}
