package com.example.kreyolkeyboard.voyage

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.Matiere
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VignetteJeu

/**
 * « Vwayaj » : le voyage à travers la Guadeloupe, ouvert depuis sa bannière,
 * dans le cadre des jeux.
 *
 * En haut les étapes franchies, au milieu la route qui défile, en bas la
 * fiche de l'étape choisie et « Jouer ». « Jouer » ouvre le jeu de l'étape à
 * sa difficulté ; au retour, le hub rouvre le voyage, qui montre ce que la
 * partie a donné.
 */
class VoyageFragment : Fragment() {

    private var vue: VueVoyage? = null
    private var defilement: ScrollView? = null
    private var faune: VueFaune? = null
    private var tvTotal: TextView? = null
    private var tvLieu: TextView? = null
    private var tvOu: TextView? = null
    private var tvJeu: TextView? = null
    private var tvGain: TextView? = null
    private var bouton: TextView? = null
    private var cadreVignette: FrameLayout? = null

    /** L'étape dont la fiche est montrée ; par défaut, celle où l'on en est. */
    private var selection = 0

    private val vert = Color.parseColor("#27864D")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        selection = savedInstanceState?.getInt(SELECTION) ?: Voyage.actuelle(ctx)

        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // L'en-tête : la sortie, le titre sur le carton, et les étapes
        // franchies dans leur pastille de papier.
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8f), dp(10f), dp(16f), dp(8f))
            addView(TextView(ctx).apply {
                text = "‹"
                textSize = 26f
                gravity = Gravity.CENTER
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                contentDescription = "Retour aux jeux"
                layoutParams = LinearLayout.LayoutParams(dp(44f), dp(44f))
                setOnClickListener { fermer() }
            })
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                addView(TextView(ctx).apply {
                    text = "Vwayaj"
                    textSize = 22f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Matiere.couleur(Matiere.ENCRE))
                })
                addView(TextView(ctx).apply {
                    text = "Votre voyage à travers la Guadeloupe"
                    textSize = 12f
                    setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                })
            })
            tvTotal = TextView(ctx).apply {
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                background = Matiere.pilule(ctx, Matiere.PAPIER, 20f)
                setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
            }
            addView(tvTotal)
        })

        vue = VueVoyage(ctx).apply { surEtape = { numero -> choisir(numero) } }
        // Les bêtes vivent dans leur propre vue, posée sur la route : elle
        // seule se redessine vingt fois par seconde, et la route, qui porte
        // deux mille traits sur quatre mille points de haut, ne bouge pas.
        faune = VueFaune(ctx, vue!!).apply {
            surTrouvaille = { numero -> soulever(numero) }
        }
        // La route dans sa carte aux coins ronds : à fleur d'écran, le papier
        // des régions touchait l'en-tête et la fiche.
        defilement = ScrollView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { setMargins(dp(12f), 0, dp(12f), dp(12f)) }
            isVerticalScrollBarEnabled = false
            clipToOutline = true
            background = GradientDrawable().apply {
                cornerRadius = 16f * d
                setColor(Matiere.couleur(Matiere.PAPIER))
            }
            addView(android.widget.FrameLayout(ctx).apply {
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
                )
                addView(vue)
                addView(faune)
            })
            // La vue des bêtes ne dessine que ce qui est dans la fenêtre : il
            // lui faut donc savoir où l'on en est du défilement.
            setOnScrollChangeListener { _, _, y, _, _ ->
                faune?.fenetre = y
                faune?.hauteurFenetre = height
            }
        }
        colonne.addView(defilement)

        colonne.addView(ficheEtape(dp = ::dp, d = d))

        majTout()
        return colonne
    }

    /** La fiche de l'étape choisie, toujours sous la route. */
    private fun ficheEtape(dp: (Float) -> Int, d: Float): View {
        val ctx = requireContext()
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14f), dp(12f), dp(14f), dp(14f))
            background = GradientDrawable().apply {
                setColor(Matiere.couleur(Matiere.PAPIER))
                cornerRadii = floatArrayOf(18f * d, 18f * d, 18f * d, 18f * d, 0f, 0f, 0f, 0f)
            }
            elevation = 8f * d

            tvGain = TextView(ctx).apply {
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(vert)
                visibility = View.GONE
                setPadding(0, 0, 0, dp(8f))
            }
            addView(tvGain)

            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                cadreVignette = FrameLayout(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        dp(104f), LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = dp(12f) }
                }
                addView(cadreVignette)
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                    tvOu = TextView(ctx).apply {
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        letterSpacing = 0.06f
                        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                    }
                    addView(tvOu)
                    tvLieu = TextView(ctx).apply {
                        textSize = 19f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Matiere.couleur(Matiere.ENCRE))
                    }
                    addView(tvLieu)
                    tvJeu = TextView(ctx).apply {
                        textSize = 13f
                        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                        setPadding(0, dp(2f), 0, 0)
                    }
                    addView(tvJeu)
                })
            })

            bouton = TextView(ctx).apply {
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(dp(16f), dp(13f), dp(16f), dp(13f))
                background = Matiere.pilule(ctx, "#27864D", 26f)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(12f) }
                setOnClickListener { jouer() }
            }
            addView(bouton)
        }
    }

    private fun choisir(numero: Int) {
        selection = numero
        majFiche()
        vue?.etat = etat()
    }

    /** Tout ce que la vue et la fiche montrent, relu dans les préférences. */
    private fun etat(): VueVoyage.Etat {
        val ctx = requireContext()
        return VueVoyage.Etat(
            mots = IntArray(Voyage.taille) { Voyage.mots(ctx, it + 1) },
            ouvertes = BooleanArray(Voyage.taille) { Voyage.ouverte(ctx, it + 1) },
            actuelle = Voyage.actuelle(ctx),
            selection = selection,
            panneaux = Voyage.Region.values().map { region ->
                val faites = Voyage.franchiesDansLaRegion(ctx, region)
                "${region.nom.uppercase()}  ·  $faites / ${region.lieux.size}"
            }
        )
    }

    private fun majTout() {
        val ctx = context ?: return
        tvTotal?.text = "${Voyage.franchies(ctx)} / ${Voyage.taille}"
        vue?.etat = etat()
        majFiche()
        montrerLeGain()
    }

    /**
     * Ce que la dernière partie a donné au voyage, dit une fois.
     *
     * Pas de fanfare, pas de confettis : la pochette de la partie les a déjà
     * eus, et elle vient tout juste de se refermer.
     */
    private fun montrerLeGain() {
        val ctx = context ?: return
        val gain = Voyage.prendreGain(ctx) ?: return
        val etape = Voyage.etape(gain.numero) ?: return
        val texte = when {
            gain.region != null -> "Étape ${gain.numero} franchie. ${gain.region?.nom} s'ouvre."
            gain.franchie -> "Étape ${gain.numero} franchie : ${etape.nom}."
            else -> "Nouveau record à l'étape ${gain.numero} : ${gain.apres} mots."
        }
        tvGain?.apply {
            text = texte
            visibility = View.VISIBLE
        }
        selection = Voyage.actuelle(ctx)
    }

    private fun majFiche() {
        val ctx = context ?: return
        val etape = Voyage.etape(selection) ?: return
        val ouverte = Voyage.ouverte(ctx, etape.numero)
        tvOu?.text = "ÉTAPE ${etape.numero}  ·  ${etape.region.nom.uppercase()}"
        tvLieu?.text = etape.nom
        val palier = when (etape.palier) {
            1 -> "facile"
            2 -> "normal"
            3 -> "difficile"
            else -> null
        }
        val mots = Voyage.mots(ctx, etape.numero)
        // La route ne porte que les noms de lieux : ce qui s'est passé à
        // l'étape se lit ici, sur la fiche.
        tvJeu?.text = buildString {
            append(etape.jeu.nom)
            if (palier != null) append(", en $palier")
            if (etape.pourSouffler) append("  ·  pour souffler")
            if (mots > 0) append("  ·  ${if (mots > 1) "$mots mots gagnés" else "1 mot gagné"}")
        }

        cadreVignette?.let { cadre ->
            cadre.removeAllViews()
            VignetteJeu.scenePour(etape.jeu.nom)?.let { scene ->
                cadre.addView(
                    VignetteJeu(ctx, etape.jeu.nom, scene, etape.jeu.couleur),
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                    )
                )
            }
        }

        bouton?.apply {
            isEnabled = ouverte
            alpha = if (ouverte) 1f else 0.45f
            text = when {
                !ouverte -> "Franchissez l'étape ${etape.numero - 1}"
                mots > 0 -> "Rejouer cette étape"
                else -> "Jouer"
            }
        }
    }

    private fun jouer() {
        val ctx = context ?: return
        val etape = Voyage.etape(selection) ?: return
        if (!Voyage.ouverte(ctx, etape.numero)) return
        Voyage.lancer(ctx, etape.numero)
        (parentFragment as? SettingsActivity.GamesFragment)?.jouerDepuisLeVoyage(etape.jeu.nom)
    }

    private fun fermer() {
        (parentFragment as? SettingsActivity.GamesFragment)?.fermerLeJeu()
    }

    override fun onResume() {
        super.onResume()
        majTout()
        placerLeDefilement()
        faune?.demarrer()
        val ctx = context ?: return
        Secret.noterVisite(ctx)
        majCaches(ctx)
    }

    /** Ce qui reste caché, et s'il est temps d'y mettre une lueur. */
    private fun majCaches(ctx: android.content.Context) {
        faune?.caches = Secret.aTrouver(ctx)
        faune?.insiste = Secret.insiste(ctx)
    }

    /**
     * Un doigt soulève le tas de feuilles : la carte qui dormait là entre au
     * carnet, et la pochette s'ouvre comme à la fin d'une partie.
     *
     * Le carnet s'écrit sur un fil à lui, comme partout ailleurs : il lit les
     * gloses et le dictionnaire des fréquences, qui n'ont rien à faire sur le
     * fil de l'écran. Et la cache est notée **avant** l'ouverture, pour qu'un
     * second doigt pendant la cérémonie ne redonne pas la même carte.
     */
    private fun soulever(numero: Int) {
        val cache = Secret.pourEtape(numero) ?: return
        val ctx = context?.applicationContext ?: return
        if (Secret.trouvee(ctx, numero)) return
        Secret.noterTrouvee(ctx, numero)
        majCaches(ctx)
        val principal = android.os.Handler(android.os.Looper.getMainLooper())
        Thread {
            val neuve = com.example.kreyolkeyboard.carnet.Carnet.ajouter(
                ctx, cache.forme, com.example.kreyolkeyboard.carnet.JeuCarte.TROUVAILLE
            )
            principal.post {
                if (!isAdded) return@post
                com.example.kreyolkeyboard.carnet.Pochette.ouvrir(
                    this, com.example.kreyolkeyboard.carnet.JeuCarte.TROUVAILLE,
                    listOf(cache.forme),
                    if (neuve) setOf(cache.forme) else emptySet(),
                    delai = 0L,
                    titre = getString(com.example.kreyolkeyboard.R.string.secret_pochette)
                )
            }
        }.start()
    }

    /** Rien ne bat des ailes quand l'écran n'est plus là. */
    override fun onPause() {
        super.onPause()
        faune?.arreter()
    }

    /**
     * La route s'ouvre là où l'on en est, et non au premier jalon, qui est en
     * bas de trente-deux.
     *
     * La fenêtre n'a pas encore de hauteur quand le fragment reprend : on
     * attend la mise en page, une fois, plutôt que de défiler de zéro.
     */
    internal fun placerLeDefilement() {
        val fenetre = defilement ?: return
        if (fenetre.height > 0) {
            vue?.let { fenetre.scrollTo(0, it.defilementVers(selection, fenetre.height)) }
            faune?.fenetre = fenetre.scrollY
            faune?.hauteurFenetre = fenetre.height
            return
        }
        fenetre.viewTreeObserver.addOnGlobalLayoutListener(
            object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (fenetre.height == 0) return
                    fenetre.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    vue?.let { fenetre.scrollTo(0, it.defilementVers(selection, fenetre.height)) }
                    faune?.fenetre = fenetre.scrollY
                    faune?.hauteurFenetre = fenetre.height
                }
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SELECTION, selection)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        vue = null
        defilement = null
        tvTotal = null
        tvLieu = null
        tvOu = null
        tvJeu = null
        tvGain = null
        bouton = null
        cadreVignette = null
    }

    companion object {
        private const val SELECTION = "selection"
    }
}
