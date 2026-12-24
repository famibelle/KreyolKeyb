package com.example.kreyolkeyboard.carnet

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * L'écran d'un échange : un code QR, ce qu'il faut en faire, des boutons.
 *
 * Le code est dessiné en grand, sur fond blanc, sans rien qui le recouvre :
 * c'est un autre téléphone qui doit le lire, parfois de biais.
 *
 * Depuis la 27.15.0 il porte aussi le compte à rebours du code au porteur
 * ([minuterie]), une troisième action facultative pour retomber sur l'ancien
 * protocole, et il sait s'afficher **sans code** : un code périmé laisse la
 * place au pavé gris qui le dit, plutôt qu'à un carré que rien n'empêcherait
 * de scanner.
 */
internal class VueCession(private val hote: FrameLayout) {

    private val ctx = hote.context
    private val d = ctx.resources.displayMetrics.density
    private var voile: FrameLayout? = null

    val ouverte: Boolean get() = voile != null

    fun montrer(
        titre: String,
        etapes: String,
        code: String?,
        principal: String,
        surPrincipal: () -> Unit,
        secondaire: String,
        surSecondaire: () -> Unit,
        tertiaire: String? = null,
        surTertiaire: (() -> Unit)? = null,
        /** Les secondes restantes, relues à chaque seconde, et quoi faire à zéro. */
        minuterie: Pair<() -> Long, () -> Unit>? = null
    ) {
        fermer()
        fun dp(v: Float) = (v * d).toInt()
        val v = FrameLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xE6000000.toInt())
            isClickable = true // le voile ne laisse rien passer au carnet dessous
        }
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22f), dp(22f), dp(22f), dp(18f))
            background = GradientDrawable().apply {
                cornerRadius = 20f * d
                setColor(Color.WHITE)
            }
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER
            ).apply { setMargins(dp(20f), dp(20f), dp(20f), dp(20f)) }
        }
        colonne.addView(TextView(ctx).apply {
            text = titre
            textSize = 19f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Carnet.COULEUR)
            gravity = Gravity.CENTER
        })

        val cote = minOf(ctx.resources.displayMetrics.widthPixels, ctx.resources.displayMetrics.heightPixels) -
            dp(100f)
        if (code != null) colonne.addView(ImageView(ctx).apply {
            setImageBitmap(Cession.codeQR(code, cote))
            contentDescription = titre
            layoutParams = LinearLayout.LayoutParams(cote, cote).apply {
                topMargin = dp(14f); bottomMargin = dp(10f)
            }
        }) else colonne.addView(TextView(ctx).apply {
            // La place du code, sans le code : l'écran garde sa taille, et
            // rien ne reste à viser.
            text = "⏳"
            textSize = 56f
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#EEEEEE"))
            layoutParams = LinearLayout.LayoutParams(cote, cote / 2).apply {
                topMargin = dp(14f); bottomMargin = dp(10f)
            }
        })

        // Le compte à rebours, sous le code : c'est lui qui dit que le code
        // ne vaut pas toute la journée.
        if (minuterie != null) {
            val (reste, surFin) = minuterie
            val vue = TextView(ctx).apply {
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(Carnet.COULEUR)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8f) }
            }
            colonne.addView(vue)
            val battement = object : Runnable {
                override fun run() {
                    if (vue.parent == null) return
                    val s = reste()
                    vue.text = ctx.getString(
                        com.example.kreyolkeyboard.R.string.porteur_reste, s / 60, s % 60
                    )
                    if (s <= 0L) surFin() else vue.postDelayed(this, 1000L)
                }
            }
            vue.post(battement)
        }

        colonne.addView(TextView(ctx).apply {
            text = etapes
            textSize = 14.5f
            setLineSpacing(0f, 1.2f)
            setTextColor(Color.parseColor("#424242"))
        })

        colonne.addView(bouton(principal, plein = true, action = surPrincipal).apply {
            (layoutParams as LinearLayout.LayoutParams).topMargin = dp(18f)
        })
        colonne.addView(bouton(secondaire, plein = false, action = surSecondaire))
        if (tertiaire != null && surTertiaire != null) colonne.addView(
            bouton(tertiaire, plein = false, action = surTertiaire).apply {
                textSize = 13.5f
                setTextColor(Color.parseColor("#757575"))
            }
        )

        v.addView(colonne)
        voile = v
        hote.addView(v)
        FigerOrientation.tantQue(v)
        v.alpha = 0f
        v.animate().alpha(1f).setDuration(160).start()
    }

    private fun bouton(libelle: String, plein: Boolean, action: () -> Unit) = TextView(ctx).apply {
        text = libelle
        textSize = 15f
        setTypeface(null, Typeface.BOLD)
        gravity = Gravity.CENTER
        setTextColor(if (plein) Color.WHITE else Carnet.COULEUR)
        val v = (12 * d).toInt()
        setPadding(v, v, v, v)
        if (plein) background = GradientDrawable().apply {
            cornerRadius = 24f * d
            setColor(Carnet.COULEUR)
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = (6 * d).toInt() }
    }

    fun fermer() {
        val v = voile ?: return
        voile = null
        v.animate().alpha(0f).setDuration(140).withEndAction { hote.removeView(v) }.start()
    }

    /** Pour le bouton Retour : rend vrai si un échange était à l'écran. */
    fun fermerSiOuverte(): Boolean {
        if (!ouverte) return false
        fermer()
        return true
    }
}
