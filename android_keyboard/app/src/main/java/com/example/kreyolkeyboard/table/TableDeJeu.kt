package com.example.kreyolkeyboard.table

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.example.kreyolkeyboard.Matiere
import com.example.kreyolkeyboard.R

/**
 * La table de jeu commune (27.17.0, portée de LuxKeyb 68.0.0) : ce qui fait
 * qu'un plateau ressemble à un jeu et non à un formulaire. Un tapis teinté de
 * la couleur du jeu, des places vides **creusées**, des pièces de bois **en
 * relief**, un seul bouton plein par écran, les règles derrière un « ? ».
 *
 * Les couleurs viennent de [Matiere] : le menu et les jeux sont la même table.
 * Fraz a twou l'a inaugurée ; les six jeux s'y jouent depuis la 27.21.0.
 */
object TableDeJeu {

    const val PAPIER = Matiere.PAPIER
    const val CREUX = Matiere.CREUX
    const val FILET = Matiere.FILET
    const val ENCRE = Matiere.ENCRE
    const val ENCRE_ATTENUEE = Matiere.ENCRE_ATTENUEE
    const val GRAVEE = Matiere.GRAVEE
    const val BOIS_CLAIR = Matiere.BOIS_CLAIR
    const val BOIS = Matiere.BOIS
    const val BOIS_BORD = Matiere.BOIS_BORD

    /** Le bord d'une tuile blanche : le beige de l'ombre du papier. */
    const val BORD_BLANC = "#E0D9CC"

    /** Le mot écrit sur une tuile de bois : 8,02:1 dessus. */
    const val ENCRE_BOIS = "#3E2723"

    fun dp(ctx: Context, v: Float): Int = Matiere.dp(ctx, v)

    /** [couleur] posée à [part] sur du blanc : la teinte pâle d'un tapis. */
    fun teinte(couleur: Int, part: Float = 0.08f): Int {
        fun m(c: Int) = (255 + (c - 255) * part).toInt().coerceIn(0, 255)
        return Color.rgb(m(Color.red(couleur)), m(Color.green(couleur)), m(Color.blue(couleur)))
    }

    /** [couleur] assombrie de [part] : le bord inférieur d'une tuile. */
    fun ombre(couleur: Int, part: Float = 0.28f): Int {
        fun m(c: Int) = (c * (1f - part)).toInt().coerceIn(0, 255)
        return Color.rgb(m(Color.red(couleur)), m(Color.green(couleur)), m(Color.blue(couleur)))
    }

    /**
     * Le tapis sous le plateau : une carte arrondie teintée de la couleur du
     * jeu, légèrement posée sur le papier. On reconnaît le jeu à sa table.
     */
    fun poserTapis(vue: View, couleurJeu: Int) {
        val ctx = vue.context
        vue.background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 16f).toFloat()
            setColor(teinte(couleurJeu))
        }
        vue.elevation = dp(ctx, 2f).toFloat()
        vue.setPadding(dp(ctx, 12f), dp(ctx, 14f), dp(ctx, 12f), dp(ctx, 14f))
    }

    /**
     * Une case vide, creusée : le fond [CREUX] et une ombre intérieure en
     * haut, comme la cuvette des suggestions du clavier.
     */
    fun creux(ctx: Context, rayon: Float = 8f): Drawable {
        val r = dp(ctx, rayon).toFloat()
        val fond = GradientDrawable().apply { cornerRadius = r; setColor(Color.parseColor(CREUX)) }
        val ombre = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.argb(56, 0, 0, 0), Color.argb(0, 0, 0, 0))
        ).apply { cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f) }
        return LayerDrawable(arrayOf(fond, ombre)).apply {
            setLayerInset(1, 0, 0, 0, 0)
            setLayerGravity(1, Gravity.TOP or Gravity.FILL_HORIZONTAL)
            setLayerHeight(1, dp(ctx, 6f))
        }
    }

    /**
     * Une tuile en relief : le [fond] posé sur un bord inférieur plus
     * foncé, comme une pièce qu'on peut prendre. [contour], s'il est donné,
     * cerne la tuile (la lettre qu'on est en train d'écrire).
     */
    fun tuile(
        ctx: Context,
        fond: Int,
        bord: Int = ombre(fond),
        contour: Int? = null,
        rayon: Float = 8f,
        degrade: Int? = null
    ): Drawable {
        val r = dp(ctx, rayon).toFloat()
        val dessous = GradientDrawable().apply { cornerRadius = r; setColor(bord) }
        val dessus = (if (degrade != null) GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(degrade, fond)
        ) else GradientDrawable().apply { setColor(fond) }).apply {
            cornerRadius = r
            if (contour != null) setStroke(dp(ctx, 1.5f), contour)
        }
        return LayerDrawable(arrayOf(dessous, dessus)).apply {
            setLayerInset(1, 0, 0, 0, dp(ctx, 3f))
        }
    }

    /** Une tuile de bois, qu'on déplace. */
    fun bois(ctx: Context): Drawable = tuile(
        ctx, Color.parseColor(BOIS), Color.parseColor(BOIS_BORD), degrade = Color.parseColor(BOIS_CLAIR)
    )

    /** Le libellé d'un bouton plein, sans l'emoji de tête : il se fondrait dans l'aplat. */
    fun sansEmoji(texte: String): String = texte.dropWhile { !it.isLetterOrDigit() }.trim()

    /**
     * Le seul bouton plein de l'écran : une pilule de la couleur du jeu,
     * texte blanc, sans majuscules forcées. Désactivé, il pâlit et son texte
     * reste lisible (6,03:1 de l'encre atténuée sur le filet).
     */
    fun boutonPlein(ctx: Context, texte: String, couleur: Int): Button = Button(ctx).apply {
        text = sansEmoji(texte)
        isAllCaps = false
        textSize = 16f
        setTypeface(null, Typeface.BOLD)
        stateListAnimator = null
        minHeight = dp(ctx, 48f)
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            color = ColorStateList(
                arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
                intArrayOf(Color.parseColor(FILET), couleur)
            )
        }
        setTextColor(
            ColorStateList(
                arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
                intArrayOf(Color.parseColor(ENCRE_ATTENUEE), Color.WHITE)
            )
        )
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 48f)
        )
    }

    /** Une action secondaire : pilule blanche cernée de [couleur], texte de [couleur]. */
    fun boutonContour(ctx: Context, texte: String, couleur: Int): Button = Button(ctx).apply {
        text = texte
        isAllCaps = false
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        stateListAnimator = null
        minHeight = dp(ctx, 48f)
        minimumHeight = dp(ctx, 48f)
        setPadding(dp(ctx, 8f), 0, dp(ctx, 8f), 0)
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1.5f), couleur)
        }
        setTextColor(couleur)
    }

    /**
     * Une icône ronde de l'en-tête : un cercle blanc de 36 dp, cerné du
     * filet, dans une cible de 48 dp. [description] la dit à TalkBack.
     */
    private fun icone(ctx: Context, dessin: Int, description: String, action: () -> Unit): View =
        ImageView(ctx).apply {
            setImageResource(dessin)
            setColorFilter(Color.parseColor(ENCRE_ATTENUEE), PorterDuff.Mode.SRC_IN)
            val marge = dp(ctx, 6f)
            val creuse = dp(ctx, 7f)
            background = android.graphics.drawable.InsetDrawable(
                GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.WHITE)
                    setStroke(dp(ctx, 1.5f), Color.parseColor(FILET))
                },
                marge
            )
            // Après le fond : un InsetDrawable impose sa marge comme rembourrage.
            setPadding(marge + creuse, marge + creuse, marge + creuse, marge + creuse)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = description
            layoutParams = LinearLayout.LayoutParams(dp(ctx, 48f), dp(ctx, 48f))
            setOnClickListener { action() }
        }

    /**
     * L'en-tête commun : l'emoji et le nom du jeu dans sa couleur (20 sp
     * gras), puis « ? » pour les règles et ↻ pour une nouvelle partie. La sortie
     * reste la barre « Tous les jeux » du cadre, commune à tous les jeux.
     */
    fun enTete(
        ctx: Context,
        nom: String,
        encre: Int,
        regles: () -> Unit,
        nouvelle: () -> Unit
    ): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        addView(TextView(ctx).apply {
            text = nom
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        addView(icone(ctx, R.drawable.ic_regles, ctx.getString(R.string.jeu_regles), regles))
        addView(icone(ctx, R.drawable.ic_nouvelle_partie, ctx.getString(R.string.jeu_nouvelle_partie), nouvelle))
    }

    /** La ligne sous l'en-tête : [gauche], les [perles], [droite]. */
    fun ligneProgression(ctx: Context, gauche: View, perles: View, droite: View): LinearLayout =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(ctx, 2f); bottomMargin = dp(ctx, 8f) }
            addView(gauche)
            addView(perles)
            addView(droite)
        }

    /** Une ligne de texte de la progression : le compteur, atténué, ou le score, en gras. */
    fun compteur(ctx: Context, gras: Boolean = false): TextView = TextView(ctx).apply {
        textSize = if (gras) 14f else 13f
        setTextColor(Color.parseColor(if (gras) ENCRE else ENCRE_ATTENUEE))
        if (gras) setTypeface(null, Typeface.BOLD)
        maxLines = 1
    }

    /** Le tapis du jeu, prêt à recevoir son plateau. */
    fun tapis(ctx: Context, couleurJeu: Int): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 12f) }
        poserTapis(this, couleurJeu)
        clipChildren = false
        clipToPadding = false
    }

    /**
     * Une case de grille : sa face, qu'on recolore, posée sur un bord beige
     * de 2 dp. Rend le fond de la vue et la face.
     */
    fun caseDeGrille(ctx: Context): Pair<Drawable, GradientDrawable> {
        val r = dp(ctx, 4f).toFloat()
        val face = GradientDrawable().apply { cornerRadius = r; setColor(Color.WHITE) }
        val bord = GradientDrawable().apply { cornerRadius = r; setColor(Color.parseColor(BORD_BLANC)) }
        return LayerDrawable(arrayOf(bord, face)).apply { setLayerInset(1, 0, 0, 0, dp(ctx, 2f)) } to face
    }

    /** Les règles et les crédits, derrière le « ? » de l'en-tête. */
    fun montrerRegles(ctx: Context, texte: String) {
        AlertDialog.Builder(ctx)
            .setTitle(ctx.getString(R.string.jeu_regles))
            .setMessage(texte)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    /**
     * Une nouvelle partie ne jette pas celle en cours sans le demander : les
     * icônes sont en haut, là où la main passe. [commencee] faux : rien à
     * perdre, [nouvelle] part tout de suite. [reprise] suit un refus.
     */
    fun demanderNouvellePartie(ctx: Context, commencee: Boolean, reprise: () -> Unit = {}, nouvelle: () -> Unit) {
        if (!commencee) { nouvelle(); return }
        AlertDialog.Builder(ctx)
            .setTitle(ctx.getString(R.string.jeu_nouvelle_partie) + " ?")
            .setMessage(ctx.getString(R.string.jeu_abandonner))
            .setPositiveButton(ctx.getString(R.string.jeu_nouvelle_partie)) { _, _ -> nouvelle() }
            .setNegativeButton(ctx.getString(R.string.jeu_continuer)) { d, _ -> d.cancel() }
            .setOnCancelListener { reprise() }
            .show()
    }

    /** L'état d'une tuile de bois sur la table : voir [peindreTuile]. */
    enum class EtatTuile { LIBRE, ETEINTE, VIDE }

    /**
     * Une tuile de bois qu'on prend et qu'on pose : 60 dp
     * de haut, mot gras 18 sp en encre de bois (8,02:1 sur le bois, 10,05:1
     * sur son reflet clair), qui rétrécit jusqu'à 13 sp pour un mot long
     * plutôt que de se couper.
     */
    fun tuileBois(ctx: Context): Button = Button(ctx).apply {
        textSize = 18f
        setTypeface(null, Typeface.BOLD)
        isAllCaps = false
        maxLines = 1
        stateListAnimator = null
        minHeight = dp(ctx, 60f)
        minimumHeight = dp(ctx, 60f)
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            this, 12, 18, 1, TypedValue.COMPLEX_UNIT_SP
        )
        peindreTuile(this, EtatTuile.LIBRE)
    }

    /**
     * [LIBRE] : la tuile de bois en relief ; [ETEINTE] : un creux, le mot en
     * encre atténuée (5,04:1 sur le creux), pour un essai qui n'est pas entré ;
     * [VIDE] : le creux seul, la place d'une tuile partie dans la phrase.
     */
    fun peindreTuile(bouton: Button, etat: EtatTuile) {
        val ctx = bouton.context
        when (etat) {
            EtatTuile.LIBRE -> {
                bouton.background = bois(ctx)
                bouton.setTextColor(Color.parseColor(ENCRE_BOIS))
            }
            EtatTuile.ETEINTE -> {
                bouton.background = creux(ctx, 10f)
                bouton.setTextColor(Color.parseColor(ENCRE_ATTENUEE))
            }
            EtatTuile.VIDE -> {
                bouton.background = creux(ctx, 10f)
                bouton.setTextColor(Color.TRANSPARENT)
            }
        }
        bouton.isEnabled = etat == EtatTuile.LIBRE
        bouton.setPadding(dp(ctx, 6f), dp(ctx, 6f), dp(ctx, 6f), dp(ctx, 9f))
    }

    /**
     * Le choix de la difficulté : une pilule blanche à segments. Les
     * segments ([segment]) font 42 dp, la pilule 48 dp avec son liseré.
     */
    fun segments(ctx: Context): LinearLayout = LinearLayout(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(ctx, 4f); bottomMargin = dp(ctx, 10f) }
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(ctx, 3f), dp(ctx, 3f), dp(ctx, 3f), dp(ctx, 3f))
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1f), Color.parseColor(FILET))
        }
    }

    fun segment(ctx: Context): Button = Button(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(ctx, 42f), 1f)
        textSize = 13f
        isAllCaps = false
        maxLines = 1
        stateListAnimator = null
        minHeight = 0
        minimumHeight = 0
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(ctx, 4f), 0, dp(ctx, 4f), 0)
    }

    /** Le segment actif : pilule de [couleur], texte blanc ; les autres, encre atténuée sur blanc. */
    fun marquerSegment(bouton: Button, actif: Boolean, couleur: Int) {
        bouton.background = if (actif) GradientDrawable().apply {
            cornerRadius = dp(bouton.context, 21f).toFloat()
            setColor(couleur)
        } else null
        bouton.setTextColor(if (actif) Color.WHITE else Color.parseColor(ENCRE_ATTENUEE))
        bouton.setTypeface(null, if (actif) Typeface.BOLD else Typeface.NORMAL)
    }

    /** La carte blanche posée sur le tapis. */
    fun carte(vue: View) {
        val ctx = vue.context
        vue.background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 12f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1f), Color.parseColor(FILET))
        }
        vue.elevation = dp(ctx, 1f).toFloat()
    }
}
