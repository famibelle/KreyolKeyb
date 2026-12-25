package com.example.kreyolkeyboard.carnet

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.Encres
import com.example.kreyolkeyboard.Matiere
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.table.Gerbe
import com.example.kreyolkeyboard.table.TableDeJeu

/**
 * Le bilan de fin de partie (27.17.0, d'après LuxKeyb 70.7.0) : les étoiles,
 * le score, trois cases de chiffres, « Relire les phrases », puis les mots de
 * la partie avec leur sens. Commun aux six jeux depuis la 27.21.0.
 *
 * Il vient **après** la pochette, qui a déjà montré les cartes : il ne les
 * recompte pas, il redonne les mots à lire une dernière fois.
 *
 * Deux écarts avec LuxKeyb. Leur bilan prend le fond du dialogue d'Android,
 * gris sombre quand le téléphone est en thème sombre ; celui-ci est une
 * feuille de [Matiere.PAPIER], comme le reste de l'application, avec ses
 * propres boutons. Et il ne garde rien : ni record, ni points, ni série.
 */
object BilanPartie {

    /** Un mot de la partie, et ce qu'il veut dire. */
    data class Mot(val forme: String, val glose: String)

    /** Une case de chiffres : la valeur en grand, son nom dessous. */
    data class Case(val valeur: String, val libelle: String)

    /** Une phrase à relire : complétée, le mot retrouvé, son sens s'il est connu, sa source. */
    data class Phrase(val texte: String, val debut: Int, val mot: String, val glose: String, val source: String)

    /**
     * Les étoiles d'un score : trois sans faute, deux à partir de sept sur
     * dix, une à partir de la moitié.
     */
    fun etoiles(score: Int, total: Int): Int = when {
        total <= 0 || score <= 0 -> 0
        score >= total -> 3
        score * 10 >= total * 7 -> 2
        score * 2 >= total -> 1
        else -> 0
    }

    /** La part des pièces posées qui étaient justes, en pour cent. */
    fun precision(justes: Int, ratees: Int): Int =
        if (justes + ratees <= 0) 0 else Math.round(justes * 100f / (justes + ratees))

    /** Mo an Karénaj : trois étoiles jusqu'au troisième essai, deux jusqu'au cinquième. */
    fun etoilesPourEssais(essais: Int): Int = when {
        essais <= 3 -> 3
        essais <= 5 -> 2
        else -> 1
    }

    /** Les jeux de grille : trois étoiles sans reprise, deux jusqu'à deux. */
    fun etoilesPourReprises(reprises: Int): Int = when {
        reprises <= 0 -> 3
        reprises <= 2 -> 2
        else -> 1
    }

    /**
     * [score] et [sur] nuls : le jeu ne compte pas de points sur un total.
     * [nbEtoiles] nul : pas d'étoiles (une partie perdue, un jeu sans note).
     */
    fun montrer(
        context: Context,
        titre: String,
        message: String,
        score: Int?,
        sur: Int?,
        cases: List<Case>,
        mots: List<Mot>,
        relire: (() -> Unit)?,
        rejouer: () -> Unit,
        fermer: () -> Unit,
        nbEtoiles: Int? = if (score != null && sur != null) etoiles(score, sur) else null,
        couleur: Int = Matiere.couleur(Encres.ORANGE)
    ): Dialog {
        val anime = !Pochette.animationsReduites(context)
        val colonne = colonne(context)

        val rang = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            contentDescription = context.getString(R.string.bilan_etoiles, nbEtoiles ?: 0)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        if (nbEtoiles != null) repeat(3) { i ->
            val pleine = i < nbEtoiles
            rang.addView(TextView(context).apply {
                // La forme dit l'état autant que la couleur : pleine ou creuse.
                text = if (pleine) "★" else "☆"
                textSize = if (i == 1) 50f else 40f
                setTextColor(Matiere.couleur(if (pleine) "#E0A100" else Matiere.BOIS_BORD))
                setPadding(dp(context, 4f), 0, dp(context, 4f), 0)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                if (anime && pleine) {
                    scaleX = 0f
                    scaleY = 0f
                    animate().setStartDelay(200L + i * 220L).scaleX(1f).scaleY(1f)
                        .setDuration(300).setInterpolator(OvershootInterpolator(3f)).start()
                }
            })
        }
        // Une partie perdue n'a pas d'étoiles : trois creuses seraient une note.
        if (nbEtoiles != null) colonne.addView(rang)
        colonne.addView(texte(context, titre, 22f, gras = true, centre = true))
        if (score != null) colonne.addView(
            texte(context, if (sur != null) "$score / $sur" else "$score", 34f, gras = true, centre = true)
        )
        colonne.addView(texte(context, message, 15f, centre = true, encre = Matiere.ENCRE_ATTENUEE))

        val rangee = LinearLayout(context)
        cases.forEachIndexed { i, c ->
            rangee.addView(caseDeChiffre(context, c), LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
            ).apply { if (i > 0) marginStart = dp(context, 8f) })
        }
        if (cases.isNotEmpty()) colonne.addView(rangee, pleineLargeur(context, 14f))

        if (relire != null) {
            colonne.addView(TableDeJeu.boutonContour(
                context, context.getString(R.string.bilan_relire), couleur
            ).apply { setOnClickListener { relire() } }, pleineLargeur(context, 14f))
        }

        if (mots.isNotEmpty()) {
            colonne.addView(Matiere.surtitre(context, context.getString(R.string.bilan_mots)), pleineLargeur(context, 18f))
            mots.forEach { colonne.addView(ligneDuMot(context, it), pleineLargeur(context, 6f)) }
        }

        val dialogue = feuille(context, colonne)
        val pied = LinearLayout(context).apply {
            addView(TableDeJeu.boutonContour(context, context.getString(R.string.fermer), Matiere.couleur(Matiere.ENCRE_ATTENUEE)).apply {
                setOnClickListener { dialogue.cancel() }
            }, LinearLayout.LayoutParams(0, dp(context, 48f), 1f))
            addView(TableDeJeu.boutonPlein(context, context.getString(R.string.bilan_rejouer), couleur).apply {
                setOnClickListener { dialogue.dismiss(); rejouer() }
            }, LinearLayout.LayoutParams(0, dp(context, 48f), 1f).apply { marginStart = dp(context, 10f) })
        }
        poserPied(dialogue, pied)
        // `cancel` et non `dismiss` : une rotation ferme la fenêtre sans que
        // le joueur l'ait voulu, et le bilan doit alors revenir.
        dialogue.setOnCancelListener { fermer() }
        dialogue.show()
        if (nbEtoiles != null && nbEtoiles > 0 && anime) lancerPapiers(dialogue, rang, couleur, 200L + nbEtoiles * 220L)
        return dialogue
    }

    /** « Relire les phrases » : la manche complétée, chaque phrase avec sa source. */
    fun montrerPhrases(context: Context, phrases: List<Phrase>): Dialog {
        val colonne = colonne(context)
        colonne.addView(texte(context, context.getString(R.string.bilan_phrases_titre), 20f, gras = true))
        phrases.forEach { p ->
            colonne.addView(TextView(context).apply {
                text = android.text.SpannableString(p.texte).apply {
                    val fin = p.debut + p.mot.length
                    setSpan(android.text.style.ForegroundColorSpan(Matiere.couleur(Encres.VERT)), p.debut, fin, 0)
                    setSpan(android.text.style.StyleSpan(Typeface.BOLD), p.debut, fin, 0)
                }
                textSize = 17f
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setLineSpacing(0f, 1.2f)
            }, pleineLargeur(context, 16f))
            if (p.glose.isNotBlank()) colonne.addView(texte(context, "${p.mot} · ${p.glose}", 14f))
            // Le crédit suit la phrase partout où elle s'affiche.
            colonne.addView(texte(context, p.source, 12f, encre = Matiere.ENCRE_ATTENUEE))
        }
        val dialogue = feuille(context, colonne)
        poserPied(dialogue, LinearLayout(context).apply {
            addView(TableDeJeu.boutonPlein(context, context.getString(R.string.fermer), Matiere.couleur(Encres.ORANGE)).apply {
                setOnClickListener { dialogue.dismiss() }
            })
        })
        dialogue.show()
        return dialogue
    }

    // --- La feuille ---------------------------------------------------------

    private fun dp(ctx: Context, v: Float) = Matiere.dp(ctx, v)

    private fun colonne(ctx: Context) = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(ctx, 20f), dp(ctx, 16f), dp(ctx, 20f), dp(ctx, 12f))
    }

    /** Une feuille de papier : [colonne] défile, le pied ([poserPied]) reste sous elle. */
    private fun feuille(ctx: Context, colonne: View): Dialog = Dialog(ctx).apply {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        val feuille = LinearLayout(ctx).apply {
            id = R.id.feuille_bilan
            orientation = LinearLayout.VERTICAL
            background = Matiere.papier(ctx, 20f)
            clipToOutline = true
            addView(ScrollView(ctx).apply { addView(colonne) }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        }
        // La feuille prend la hauteur de son contenu, bornée par l'écran : un
        // poids seul la collerait à toute la hauteur, même pour trois lignes.
        val ecran = ctx.resources.displayMetrics
        val largeur = minOf((ecran.widthPixels * 0.92f).toInt(), dp(ctx, 440f))
        colonne.measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val hauteur = minOf(colonne.measuredHeight + dp(ctx, 72f), (ecran.heightPixels * 0.86f).toInt())
        setContentView(feuille, ViewGroup.LayoutParams(largeur, hauteur))
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(largeur, hauteur)
    }

    private fun poserPied(dialogue: Dialog, pied: LinearLayout) {
        val ctx = pied.context
        // Alignés sur leur texte, les deux boutons se décaleraient d'un cheveu
        // et le bas de « Fermer » serait rogné.
        pied.isBaselineAligned = false
        pied.setPadding(dp(ctx, 20f), dp(ctx, 10f), dp(ctx, 20f), dp(ctx, 14f))
        dialogue.findViewById<LinearLayout>(R.id.feuille_bilan).addView(pied, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 72f)
        ))
    }

    private fun pleineLargeur(ctx: Context, haut: Float) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(ctx, haut) }

    private fun texte(
        ctx: Context, t: String, taille: Float, gras: Boolean = false,
        centre: Boolean = false, encre: String = Matiere.ENCRE
    ) = TextView(ctx).apply {
        text = t
        textSize = taille
        if (gras) setTypeface(null, Typeface.BOLD)
        if (centre) gravity = Gravity.CENTER
        setTextColor(Matiere.couleur(encre))
        layoutParams = pleineLargeur(ctx, 2f)
    }

    private fun caseDeChiffre(ctx: Context, c: Case): View = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(ctx, 6f), dp(ctx, 10f), dp(ctx, 6f), dp(ctx, 10f))
        background = Matiere.creux(ctx, 12f)
        contentDescription = "${c.valeur} ${c.libelle}"
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        addView(texte(ctx, c.valeur, 22f, gras = true, centre = true).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        })
        addView(texte(ctx, c.libelle, 12f, centre = true, encre = Matiere.GRAVEE).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        })
    }

    /** Un mot sur sa plaque de bois, et son sens à côté. */
    private fun ligneDuMot(ctx: Context, mot: Mot): View = LinearLayout(ctx).apply {
        gravity = Gravity.CENTER_VERTICAL
        contentDescription = if (mot.glose.isEmpty()) mot.forme else "${mot.forme}, ${mot.glose}"
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        addView(TextView(ctx).apply {
            text = mot.forme
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Matiere.couleur(TableDeJeu.ENCRE_BOIS))
            setPadding(dp(ctx, 10f), dp(ctx, 4f), dp(ctx, 10f), dp(ctx, 5f))
            background = GradientDrawable().apply {
                cornerRadius = dp(ctx, 7f).toFloat()
                setColor(Matiere.couleur(Matiere.BOIS))
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        })
        addView(TextView(ctx).apply {
            text = mot.glose
            textSize = 14f
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            setPadding(dp(ctx, 10f), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        })
    }

    /** Une petite gerbe de papier sous les étoiles, sans bruit. */
    private fun lancerPapiers(dialogue: Dialog, rang: View, couleur: Int, delai: Long) {
        rang.postDelayed({
            val hote = dialogue.findViewById<ViewGroup>(android.R.id.content)
            if (!dialogue.isShowing || hote == null || !rang.isAttachedToWindow) return@postDelayed
            val ou = IntArray(2).also { rang.getLocationInWindow(it) }
            Gerbe.lancer(
                hote, ou[0] + rang.width / 2f, ou[1] + rang.height * 0.8f,
                Gerbe.couleursJuste(couleur), nombre = 24, duree = 1_100L
            )
        }, delai)
    }
}
