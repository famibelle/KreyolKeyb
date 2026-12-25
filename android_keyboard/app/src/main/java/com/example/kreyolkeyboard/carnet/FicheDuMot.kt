package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary

/**
 * Le dos de la carte ouverte. Idée 15 de `IDEES-A-EXPLORER.md`, portée de
 * LuxKeyb 44.1.0 : le dos ne garde que ce qui se lit d'un coup d'œil, le
 * mot, sa nature, sa rareté en une phrase, son premier sens, d'où vient la
 * carte et où en est sa révision.
 *
 * Même taille que la carte, qu'elle remplace le temps d'un retournement : ce
 * n'est pas une fenêtre de plus, c'est l'autre face du même objet.
 *
 * **La rareté est dite en une phrase, sans son rang.** Le recto le porte
 * déjà chiffré, et la courbe de rareté n'a pas été remesurée depuis que la
 * table Chalviraj a fait passer le vivier de 622 à 2 850 mots glosés (voir
 * `CLAUDE.md`) : une phrase vieillit mieux qu'un nombre.
 */
object FicheDuMot {

    private const val ENCRE = 0xFF1C1C1C.toInt()
    private const val TEXTE = 0xFF333333.toInt()
    private const val DOUX = 0xFF6D6D6D.toInt()

    /** La rareté en une phrase, sans le rang qui l'a décidée. */
    internal fun phraseRarete(context: Context, r: Rarete): String = context.getString(
        when (r) {
            Rarete.COMMUN -> R.string.dos_rarete_0
            Rarete.PEU_COMMUN -> R.string.dos_rarete_1
            Rarete.RARE -> R.string.dos_rarete_2
            Rarete.TRES_RARE -> R.string.dos_rarete_3
        }
    )

    /**
     * La pastille de la nature du mot (nom, verbe…), ou `null`.
     *
     * LuxKeyb lit la catégorie grammaticale du LOD ; ici elle vient du champ
     * `n` de Chalviraj, déjà rendu en français par le générateur (le mot
     * `non` de l'export se lirait comme une négation sous un mot). Elle
     * manque pour la plupart des mots, d'où le `null`.
     */
    internal fun pastilleNature(context: Context, mot: String): TextView? {
        val nature = TranslationDictionary.entree(context, mot)
            ?.complement?.nature?.takeIf { it.isNotBlank() } ?: return null
        val d = context.resources.displayMetrics.density
        return TextView(context).apply {
            text = nature
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF37474F.toInt())
            setPadding((10 * d).toInt(), (3 * d).toInt(), (10 * d).toInt(), (3 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 12f * d
                setColor(0xFFECEFF1.toInt())
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (4 * d).toInt() }
        }
    }

    /**
     * Le dos, qui tient dans la carte sans défiler :
     *
     * - en haut, le palier en pastille et le numéro de la carte, comme au
     *   pied du recto ;
     * - le mot en grand, sa nature, sa rareté en une phrase, son premier sens ;
     * - deux cases côte à côte : d'où vient la carte, et où elle en est de sa
     *   révision (une jauge d'un cran par niveau) ; en [apercu], une seule
     *   case, qui dit que la carte reste à gagner ;
     * - en bas, « Voir toute la fiche » quand [surFicheComplete] est donné.
     *
     * Le défilement reste possible, pour un très petit écran ou une police
     * agrandie, mais la carte n'en a pas besoin.
     */
    fun vue(
        context: Context, c: ContenuCarte, largeur: Int, hauteur: Int,
        surFicheComplete: (() -> Unit)? = null,
        apercu: Boolean = false,
        surToucher: () -> Unit
    ): View {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val res = context.resources
        val accent = c.rarete.couleur
        val papier = 0xFFF3EEE2.toInt()

        val colonne = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(16f), dp(20f), dp(12f))
        }

        fun titre(texte: String, haut: Float = 14f) = TextView(context).apply {
            text = texte
            textSize = 11f
            letterSpacing = 0.08f
            setTypeface(null, Typeface.BOLD)
            setTextColor(accent)
            setPadding(0, dp(haut), 0, dp(4f))
        }

        // Le palier et le numéro de la carte.
        colonne.addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(context).apply {
                text = c.rarete.symbole + "  " + context.getString(c.rarete.libelle)
                textSize = 12.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(dp(10f), dp(3f), dp(12f), dp(3f))
                background = GradientDrawable().apply {
                    cornerRadius = 12f * d
                    setColor(accent)
                }
            })
            addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            // Une carte qu'on n'a pas gagnée n'a pas de numéro de série :
            // « n° 000 » en annoncerait un.
            if (!apercu) addView(TextView(context).apply {
                text = context.getString(
                    R.string.carte_serie, "%03d".format(java.util.Locale.ROOT, c.carte.numero)
                )
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(DOUX)
            })
        })

        // Le mot, sa nature et sa rareté en une phrase.
        colonne.addView(TextView(context).apply {
            text = c.carte.forme
            textSize = 30f
            setTypeface(Typeface.SERIF, Typeface.BOLD)
            setTextColor(ENCRE)
            setPadding(0, dp(10f), 0, 0)
        })
        pastilleNature(context, c.carte.forme)?.let { colonne.addView(it) }
        colonne.addView(TextView(context).apply {
            text = phraseRarete(context, c.rarete)
            textSize = 14f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(DOUX)
            setPadding(0, dp(8f), 0, 0)
        })

        // Le premier sens, en grand : les autres sont dans la fiche du
        // Dictionnaire, qui les montre déjà tous.
        val sens = c.glose.split(", ").firstOrNull { it.isNotBlank() }
        if (sens != null) {
            colonne.addView(titre(context.getString(R.string.dos_en_francais), haut = 16f))
            colonne.addView(TextView(context).apply {
                text = sens
                textSize = 18f
                setTextColor(TEXTE)
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            })
        }

        // Deux cases : d'où vient la carte, où en est sa révision.
        fun case(nom: String) = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10f), dp(2f), dp(10f), dp(10f))
            background = GradientDrawable().apply {
                cornerRadius = 10f * d
                setColor(papier)
            }
            addView(titre(nom, haut = 8f))
        }
        fun ligne(texte: String, taille: Float, couleur: Int) = TextView(context).apply {
            text = texte
            textSize = taille
            setTextColor(couleur)
            setLineSpacing(0f, 1.1f)
        }
        val carteCase = case(context.getString(R.string.dos_case_carte)).apply {
            CarteCarnet.provenance(context, c.carte)?.let { addView(ligne(it, 13f, TEXTE)) }
            val vues = c.carte.rencontres.coerceAtLeast(1)
            addView(ligne(res.getQuantityString(R.plurals.dos_rencontres, vues, vues), 12f, DOUX).apply {
                setPadding(0, dp(4f), 0, 0)
            })
        }
        val boite = c.carte.boite.coerceIn(0, Sonje.BOITE_ACQUISE)
        val revisionCase = case(context.getString(R.string.dos_case_revision)).apply {
            // La jauge : un cran par niveau, pleins jusqu'au niveau atteint.
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                for (i in 0 until Sonje.BOITE_ACQUISE) {
                    addView(View(context).apply {
                        background = GradientDrawable().apply {
                            cornerRadius = 3f * d
                            setColor(if (i < boite) accent else 0xFFDDD5C3.toInt())
                        }
                    }, LinearLayout.LayoutParams(0, dp(8f), 1f).apply {
                        if (i > 0) marginStart = dp(3f)
                    })
                }
                contentDescription = context.getString(R.string.dos_niveau, boite, Sonje.BOITE_ACQUISE)
                setPadding(0, dp(2f), 0, dp(6f))
            })
            if (boite >= Sonje.BOITE_ACQUISE) {
                addView(ligne(context.getString(R.string.dos_case_acquise), 13f, TEXTE))
            } else {
                addView(ligne(context.getString(R.string.dos_case_niveau, boite, Sonje.BOITE_ACQUISE), 13f, TEXTE))
                if (c.carte.jourEcheance != Sonje.JAMAIS_PLANIFIEE) {
                    val dans = c.carte.jourEcheance - Sonje.aujourdHui()
                    addView(ligne(when {
                        dans <= 0 -> context.getString(R.string.dos_prochaine_aujourdhui)
                        dans == 1 -> context.getString(R.string.dos_prochaine_demain)
                        else -> res.getQuantityString(R.plurals.dos_prochaine_dans, dans, dans)
                    }, 12f, DOUX).apply { setPadding(0, dp(4f), 0, 0) })
                }
            }
        }
        // En aperçu, les deux cases ne diraient rien de vrai : ni date, ni
        // jeu d'origine, ni niveau de révision. Une seule case le dit, et
        // dit du même coup comment la gagner.
        colonne.addView(if (apercu) case(context.getString(R.string.dos_apercu_titre)).apply {
            addView(ligne(context.getString(R.string.dos_apercu_texte), 13f, TEXTE))
        } else LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(carteCase, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
            addView(revisionCase, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                marginStart = dp(8f)
            })
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(18f) })

        // Le bas de la carte : le bouton reste au pied, quelle que soit la place.
        colonne.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))

        if (surFicheComplete != null) colonne.addView(TextView(context).apply {
            text = context.getString(R.string.fiche_voir_tout)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
            background = GradientDrawable().apply {
                cornerRadius = 22f * d
                setColor(accent)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(16f) }
            isClickable = true
            setOnClickListener { surFicheComplete() }
        })
        colonne.addView(TextView(context).apply {
            text = "↻  " + context.getString(R.string.dos_revenir)
            textSize = 12f
            setTextColor(DOUX)
            gravity = Gravity.CENTER
            setPadding(0, dp(10f), 0, 0)
        })

        val defile = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            // La colonne remplit la carte : le bouton tombe au pied.
            isFillViewport = true
            addView(colonne)
            setOnTouchListener(Toucher(context, surToucher))
        }
        return FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(largeur, hauteur, Gravity.CENTER)
            background = GradientDrawable().apply {
                cornerRadius = 16f * d
                setColor(0xFFFBF6EA.toInt())
                setStroke(dp(3f), accent)
            }
            clipToOutline = true
            elevation = 6f * d
            setPadding(dp(3f), dp(3f), dp(3f), dp(3f))
            addView(defile, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }
    }

    /**
     * Un appui bref et immobile : le seul geste qui retourne la carte. Un
     * doigt qui glisse (défilement, inclinaison, feuilletage) n'est pas un
     * appui. Ne consomme rien, pour laisser le geste à qui le veut.
     */
    class Toucher(context: Context, private val surAppui: () -> Unit) : View.OnTouchListener {
        private val ecart = android.view.ViewConfiguration.get(context).scaledTouchSlop
        private var x = 0f
        private var y = 0f
        private var t = 0L
        private var bouge = false

        override fun onTouch(v: View, e: android.view.MotionEvent): Boolean {
            when (e.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    x = e.rawX; y = e.rawY; t = e.eventTime; bouge = false
                }
                android.view.MotionEvent.ACTION_MOVE ->
                    if (kotlin.math.abs(e.rawX - x) > ecart || kotlin.math.abs(e.rawY - y) > ecart) bouge = true
                android.view.MotionEvent.ACTION_UP ->
                    // Sous le quart de seconde qui met la carte en main ([Carton]).
                    if (!bouge && e.eventTime - t < 220) surAppui()
            }
            return false
        }
    }
}
