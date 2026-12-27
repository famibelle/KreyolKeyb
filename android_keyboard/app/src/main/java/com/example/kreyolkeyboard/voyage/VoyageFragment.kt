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
 * « Vwayaj » : le voyage à travers la Guadeloupe, page de l'onglet « Kréyòl an
 * mwen » depuis la 27.35.0.
 *
 * **La carte tient toute la page depuis la 27.36.0**, et tout se pose sur
 * elle : le titre et les étapes franchies sur une étiquette de papier en
 * haut, la fiche de l'étape choisie sur une feuille en bas, « Jouer » à sa
 * droite. Avant, l'en-tête et la fiche étaient deux bandes qui l'encadraient,
 * et il ne restait que 297 dp de route sur les 923 de l'écran (« la partie
 * vwayaj est trop courte », le propriétaire, 2026-12-27, sur une maquette de
 * trois variantes) ; la route en a maintenant 633, et elle continue sous la
 * feuille au lieu de s'arrêter à son bord.
 *
 * Trois choses que cela impose :
 *
 * - **Ce qui est posé prend le doigt sur sa zone.** L'étiquette est en haut à
 *   gauche, pas au milieu, pour ne pas couvrir le panneau de région que la
 *   route dessine elle-même ; et la feuille du bas laisse le jalon courant
 *   visible, puisque [VueVoyage.defilementVers] le place aux 68 % de la
 *   fenêtre et qu'elle en couvre les 16 derniers.
 * - **La fiche tient en une ligne**, donc le bouton dit « Jouer », « Rejouer »
 *   ou « Fermé », et ce qu'il faut franchir avant se lit au-dessus de lui,
 *   avec le jeu et les mots gagnés.
 * - **Le sous-titre a disparu de l'écran** : « votre voyage à travers la
 *   Guadeloupe » est la description de l'étiquette, pour qui lit l'écran à
 *   voix haute.
 *
 * « Jouer » ouvre le jeu de l'étape à sa difficulté, dans l'onglet Jé ; au
 * retour, l'onglet rouvre sur le voyage, qui montre ce que la partie a donné.
 *
 * Il n'a plus de chevron de sortie : il est la page, il n'y a rien à fermer.
 */
class VoyageFragment : Fragment() {

    private var vue: VueVoyage? = null
    private var defilement: ScrollView? = null
    private var faune: VueFaune? = null
    /** Les deux papiers posés sur la carte, que la nuit assombrit avec elle. */
    private var etiquette: View? = null
    private var tvTitre: TextView? = null
    private var fiche: View? = null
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

        val cadre = FrameLayout(ctx).apply {
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        vue = VueVoyage(ctx).apply { surEtape = { numero -> choisir(numero) } }
        // Les bêtes vivent dans leur propre vue, posée sur la route : elle
        // seule se redessine vingt fois par seconde, et la route, qui porte
        // deux mille traits sur quatre mille points de haut, ne bouge pas.
        faune = VueFaune(ctx, vue!!).apply {
            surTrouvaille = { numero -> soulever(numero) }
        }
        // La route tient le cadre entier, d'un bord à l'autre, et ses coins
        // du haut suivent ceux de la coque. En bas elle court jusque sous la
        // feuille de l'étape : c'est ce qui dit qu'elle continue.
        defilement = ScrollView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
            clipToOutline = true
            // Ce qui est posé sur la carte ne doit pas enfermer ses deux
            // bouts : la route garde de quoi passer sous l'étiquette et
            // au-dessus de la feuille, sinon le premier jalon, qui est tout
            // en bas de trente-deux, reste à moitié caché par la fiche.
            clipToPadding = false
            setPadding(0, dp(58f), 0, dp(104f))
            background = GradientDrawable().apply {
                cornerRadii = floatArrayOf(18f * d, 18f * d, 18f * d, 18f * d, 0f, 0f, 0f, 0f)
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
                faune?.fenetre = y - paddingTop
                faune?.hauteurFenetre = height
            }
        }
        cadre.addView(defilement)

        // L'étiquette du titre, posée en haut à gauche : au milieu elle
        // couvrirait le panneau de région que la route peint elle-même.
        etiquette = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
            background = Matiere.pilule(ctx, Matiere.PAPIER, 14f)
            elevation = 6f * d
            contentDescription = "Vwayaj, votre voyage à travers la Guadeloupe"
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                setMargins(dp(12f), dp(12f), dp(12f), 0)
            }
            tvTitre = TextView(ctx).apply {
                text = "Vwayaj"
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
            }
            addView(tvTitre)
            tvTotal = TextView(ctx).apply {
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setPadding(dp(12f), 0, 0, 0)
            }
            addView(tvTotal)
        }
        cadre.addView(etiquette)

        fiche = ficheEtape(dp = ::dp, d = d)
        cadre.addView(fiche)

        majTout()
        return cadre
    }

    /** La fiche de l'étape choisie, posée sur le bas de la route. */
    private fun ficheEtape(dp: (Float) -> Int, d: Float): View {
        val ctx = requireContext()
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
            background = GradientDrawable().apply {
                setColor(Matiere.couleur(Matiere.PAPIER))
                cornerRadius = 16f * d
            }
            elevation = 10f * d
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
                setMargins(dp(12f), 0, dp(12f), dp(12f))
            }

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
                gravity = Gravity.CENTER_VERTICAL
                cadreVignette = FrameLayout(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        dp(52f), LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = dp(10f) }
                }
                addView(cadreVignette)
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                    tvOu = TextView(ctx).apply {
                        textSize = 11f
                        setTypeface(null, Typeface.BOLD)
                        letterSpacing = 0.06f
                        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                    }
                    addView(tvOu)
                    tvLieu = TextView(ctx).apply {
                        textSize = 17f
                        setTypeface(null, Typeface.BOLD)
                        maxLines = 2
                        setTextColor(Matiere.couleur(Matiere.ENCRE))
                    }
                    addView(tvLieu)
                    tvJeu = TextView(ctx).apply {
                        textSize = 12f
                        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                        setPadding(0, dp(1f), 0, 0)
                    }
                    addView(tvJeu)
                })

                // Le bouton est à côté du nom, et il est court : le texte
                // long d'une étape fermée se lit au-dessus, avec le jeu.
                bouton = TextView(ctx).apply {
                    textSize = 15f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    setPadding(dp(16f), dp(11f), dp(16f), dp(11f))
                    background = Matiere.pilule(ctx, "#27864D", 24f)
                    tag = BOUTON
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = dp(10f) }
                    setOnClickListener { jouer() }
                }
                addView(bouton)
            })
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
        // l'étape se lit ici, sur la fiche. Et comme le bouton tient en un
        // mot depuis la 27.36.0, c'est encore ici que se dit ce qu'il faut
        // franchir avant d'ouvrir l'étape.
        tvJeu?.text = if (!ouverte) "Franchissez l'étape ${etape.numero - 1}" else buildString {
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
                !ouverte -> "Fermé"
                mots > 0 -> "Rejouer"
                else -> "Jouer"
            }
            // Le mot seul ne suffit pas à qui écoute l'écran : la phrase
            // entière dit à quoi et où.
            contentDescription = when {
                !ouverte -> "Étape fermée : franchissez l'étape ${etape.numero - 1}"
                mots > 0 -> "Rejouer ${etape.jeu.nom} à ${etape.nom}"
                else -> "Jouer ${etape.jeu.nom} à ${etape.nom}"
            }
        }
    }

    /**
     * L'étape part dans l'onglet Jé, qui consomme la demande à sa reprise et
     * ouvre le jeu à la difficulté de l'étape. La barre de retour du jeu
     * ramène ici, et le gain s'y lit (voir `GamesFragment.fermerLeJeu`).
     */
    private fun jouer() {
        val ctx = context ?: return
        val etape = Voyage.etape(selection) ?: return
        if (!Voyage.ouverte(ctx, etape.numero)) return
        Voyage.lancer(ctx, etape.numero)
        val activite = activity as? SettingsActivity ?: return
        activite.jeuDemande = etape.jeu.nom
        activite.allerAOnglet(SettingsActivity.TAB_JEUX)
    }

    override fun onResume() {
        super.onResume()
        majTout()
        placerLeDefilement()
        poserLHeure()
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

    /**
     * Le jour ou la nuit, à l'heure du téléphone ([Nuit]), et le rendez-vous
     * suivant : la planche s'assombrit sous les yeux de qui la regarde à la
     * tombée du jour, sans attendre qu'il revienne.
     */
    private fun poserLHeure() {
        val nuit = Nuit.ilFaitNuit()
        vue?.nuit = nuit
        faune?.nuit = nuit
        // Le fond se voit aux deux bouts de la route : du papier blanc au
        // bout d'une planche de nuit ferait un écran allumé.
        (defilement?.background as? GradientDrawable)?.setColor(
            if (nuit) Nuit.fond else Matiere.couleur(Matiere.PAPIER)
        )
        // L'étiquette et la fiche suivent la carte : en papier clair, elles
        // faisaient deux lampes sur la nuit (propriétaire, 2026-12-27).
        val papier = if (nuit) Nuit.papier else Matiere.couleur(Matiere.PAPIER)
        val encre = if (nuit) Nuit.encre else Matiere.couleur(Matiere.ENCRE)
        val attenuee = if (nuit) Nuit.encreAttenuee else Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        for (feuille in listOf(etiquette, fiche)) {
            (feuille?.background as? GradientDrawable)?.setColor(papier)
        }
        for (t in listOf(tvTitre, tvLieu)) t?.setTextColor(encre)
        for (t in listOf(tvTotal, tvOu, tvJeu)) t?.setTextColor(attenuee)
        tvGain?.setTextColor(if (nuit) Nuit.vert else vert)
        defilement?.removeCallbacks(bascule)
        defilement?.postDelayed(bascule, Nuit.avantLaBascule() + 500L)
    }

    private val bascule = Runnable { if (isAdded) poserLHeure() }

    /** Rien ne bat des ailes quand l'écran n'est plus là. */
    override fun onPause() {
        super.onPause()
        defilement?.removeCallbacks(bascule)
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
        // La hauteur qui compte est celle qui reste à voir entre l'étiquette
        // et la feuille : c'est là que le jalon doit tomber.
        fun poser() {
            val degagee = fenetre.height - fenetre.paddingTop - fenetre.paddingBottom
            vue?.let { fenetre.scrollTo(0, it.defilementVers(selection, degagee)) }
            faune?.fenetre = fenetre.scrollY - fenetre.paddingTop
            faune?.hauteurFenetre = fenetre.height
        }
        if (fenetre.height > 0) {
            poser()
            return
        }
        fenetre.viewTreeObserver.addOnGlobalLayoutListener(
            object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (fenetre.height == 0) return
                    fenetre.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    poser()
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
        etiquette = null
        tvTitre = null
        fiche = null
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

        /** L'étiquette du bouton de la fiche, pour le retrouver au test. */
        internal const val BOUTON = "bouton_etape"
    }
}
