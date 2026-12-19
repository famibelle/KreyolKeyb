package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.applicatifDansLaLangue
import java.util.Calendar
import kotlin.random.Random

/**
 * Le calendrier de **Chanté Nwèl** : une case par jour du 1er au 24 décembre,
 * et derrière chaque case un mot de la saison.
 *
 * Idée 33 de `IDEES-A-EXPLORER.md`, portée de l'`AdventsKalenner` de LuxKeyb
 * le 2026-12-19 sur demande du propriétaire. Ce qui est repris est le
 * mécanisme et sa doctrine ; ce qui ne l'est pas tient en trois points, et
 * chacun répond à une des trois réserves qui l'avaient tenue en attente.
 *
 * **Le nom n'est pas traduit, il existait déjà.** Leur objet est un calendrier
 * de l'Avent ; l'équivalent d'ici est le Chanté Nwèl, et le dépôt le nomme
 * depuis la v23.1.0 : `Souvenir.Fete.CHANTE_NWEL` éclaire les cartes gagnées
 * du 1er au 24 décembre. Le calendrier emprunte donc son nom et sa fenêtre à
 * une fête que le projet connaissait, au lieu d'inventer une tradition. Le
 * décor de la branche `carnet/noel-kreyol` n'est pas tiré ici : ce serait un
 * second chantier sur le même sujet, et les cartes gagnées pendant la saison
 * portent déjà celui de `Souvenir`.
 *
 * **Les portes sont en kraft, pas en rouge et or.** Le papier est celui de la
 * pochette ([Dechirure.KRAFT]), le numéro est gravé comme le mot l'est sur son
 * dos. Un calendrier rouge et or aurait importé une imagerie avec le
 * mécanisme ; le carnet a déjà sa matière.
 *
 * **Une case ouverte ouvre la vraie pochette.** Elle ne verse pas la carte :
 * elle appelle [Pochette.ouvrir], donc on déchire le sachet et les cartes
 * sortent comme après une partie. La récompense se prend, elle ne se reçoit
 * pas, exactement comme pour les six jeux depuis l'idée 23.
 *
 * Ce qui est gardé de leur doctrine, parce qu'elle est juste : **une case
 * oubliée attend**. On peut en ouvrir plusieurs d'un coup, rien n'expire avant
 * le 6 janvier, il n'y a ni notification, ni compte de jours de suite, ni
 * récompense de régularité. Le carnet ne fait que grandir. Les cases ouvertes
 * sont notées par année, sur le téléphone seulement.
 *
 * La place des cases dans la grille change chaque année, pour que chercher le
 * numéro du jour reste un petit jeu ; les mots, eux, sont fixes.
 */
object ChanteNwel {

    /**
     * Le mot de chaque jour, du 1er au 24 décembre.
     *
     * **Aucun n'est écrit à la main** : les vingt-quatre sortent de
     * `creole_dict.json` et portent une glose dans `creole_translations.json`
     * ou dans la table Chalviraj, ce que `ChanteNwelTest` revérifie sur les
     * actifs livrés. C'était la condition posée par le carnet d'idées, et
     * c'est aussi celle de [Carnet.ajouter], qui refuse un mot sans glose.
     *
     * L'ordre raconte la soirée plutôt que l'alphabet : le mois, la lumière,
     * la maison, les gens, la table, ce qu'on y mange, les épices, ce qu'on
     * boit, le tambour, le chant, le chœur qui répond, la danse, et Nwèl.
     * `répondè` est le mot le plus précis de la liste, « qui fait le chœur
     * dans le chant de gwoka » : c'est exactement ce qu'est un Chanté Nwèl.
     *
     * **Quatorze sont communs et dix peu communs, aucun n'est rare**, et c'est
     * attendu : ce sont les mots de la vie de tous les jours, donc les plus
     * fréquents du corpus. Choisir plus rare aurait voulu dire choisir sur le
     * rang plutôt que sur le sens.
     */
    val MOTS = listOf(
        "désanm", "fèt", "zétwal", "limyè", "kaz", "fanmi",
        "vwazen", "zanmi", "konpè", "tab", "manjé", "kochon",
        "bouden", "ziyanm", "patat", "zépis", "kannèl", "ponch",
        "wonm", "tanbou", "chanté", "répondè", "dansé", "nwèl"
    )

    private const val PREFS = "carnet_nwel"
    private const val OR = 0xFFD4A62A.toInt()
    private const val NUIT = 0xFF10261C.toInt()
    private const val SOUS_BOIS = 0xFF1C3D2B.toInt()

    /** L'horloge, remplaçable par les tests. */
    internal var maintenant: () -> Calendar = { Calendar.getInstance() }

    private val Calendar.mois get() = get(Calendar.MONTH)
    private val Calendar.jour get() = get(Calendar.DAY_OF_MONTH)

    /**
     * Du 1er décembre au 6 janvier.
     *
     * Les cases s'ouvrent au fil de décembre, et la fenêtre reste ouverte
     * douze jours de plus : c'est le rattrapage, pas une prolongation de la
     * fête. Une case oubliée le 12 décembre se prend encore le 3 janvier.
     */
    fun actif(c: Calendar = maintenant()): Boolean =
        c.mois == Calendar.DECEMBER || (c.mois == Calendar.JANUARY && c.jour <= 6)

    /** L'année du calendrier : celle de son mois de décembre. */
    private fun annee(c: Calendar) = c.get(Calendar.YEAR) - if (c.mois == Calendar.JANUARY) 1 else 0

    /** Le dernier jour qu'on peut ouvrir aujourd'hui (0 hors saison). */
    fun dernierOuvrable(c: Calendar = maintenant()): Int = when {
        !actif(c) -> 0
        c.mois == Calendar.JANUARY -> 24
        else -> c.jour.coerceAtMost(24)
    }

    fun ouvertes(context: Context, c: Calendar = maintenant()): Set<Int> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet("ouvertes_${annee(c)}", emptySet())!!
            .mapNotNull { it.toIntOrNull() }.toSet()

    private fun noterOuverte(context: Context, jour: Int, c: Calendar) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cle = "ouvertes_${annee(c)}"
        p.edit().putStringSet(cle, p.getStringSet(cle, emptySet())!! + jour.toString()).apply()
    }

    /** Les cases qu'on peut ouvrir et qui ne le sont pas encore. */
    fun aOuvrir(context: Context, c: Calendar = maintenant()): Int {
        val o = ouvertes(context, c)
        return (1..dernierOuvrable(c)).count { it !in o }
    }

    /** Le texte du bandeau du carnet, ou `null` hors saison. */
    fun bandeau(context: Context): String? {
        val c = maintenant()
        if (!actif(c)) return null
        val n = aOuvrir(context, c)
        return if (n > 0) context.resources.getQuantityString(R.plurals.nwel_bandeau, n, n)
        else context.getString(R.string.nwel_bandeau_tout, ouvertes(context, c).size)
    }

    /**
     * Ouvre le calendrier par-dessus [hote].
     *
     * [surNouvelle] est appelé quand une case vient de verser sa carte au
     * carnet, pour que l'écran qui appelle se rafraîchisse. La carte d'une
     * case déjà ouverte se montre ici même, sans repasser par l'appelant :
     * le lecteur s'accroche au voile du calendrier, donc on revient aux
     * cases en refermant la carte, et pas à l'écran de dessous.
     */
    fun montrer(
        fragment: Fragment,
        hote: ViewGroup,
        animations: Boolean,
        surNouvelle: (String) -> Unit
    ): View {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val c = maintenant()
        val principal = Handler(Looper.getMainLooper())

        val voile = FrameLayout(ctx).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(NUIT, SOUS_BOIS)
            )
            // Sans cela, un toucher à côté d'une case passe à l'écran dessous.
            isClickable = true
        }
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16f), dp(20f), dp(16f), dp(24f))
        }
        // La fenêtre est bord à bord : sans cet écart, le titre passe sous la
        // barre d'état et la dernière rangée sous celle de navigation.
        ViewCompat.getRootWindowInsets(hote)?.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )?.let { b ->
            colonne.setPadding(
                colonne.paddingLeft + b.left, colonne.paddingTop + b.top,
                colonne.paddingRight + b.right, colonne.paddingBottom + b.bottom
            )
        }
        voile.addView(ScrollView(ctx).apply {
            isFillViewport = true
            addView(colonne)
        }, FrameLayout.LayoutParams(-1, -1))

        colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.nwel_titre)
            textSize = 26f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setTextColor(OR)
            gravity = Gravity.CENTER
        })
        colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.nwel_explication)
            textSize = 14f
            setTextColor(0xE6FFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(8f), dp(6f), dp(8f), dp(16f))
        })

        val grille = GridLayout(ctx).apply { columnCount = 4 }
        colonne.addView(grille, LinearLayout.LayoutParams(-2, -2))
        colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.fermer)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(OR)
            gravity = Gravity.CENTER
            setPadding(dp(24f), dp(22f), dp(24f), dp(10f))
            setOnClickListener { hote.removeView(voile) }
        })

        val largeur = hote.width.takeIf { it > 0 } ?: ctx.resources.displayMetrics.widthPixels
        val cote = ((largeur - dp(32f)) / 4 - dp(8f)).coerceAtMost(dp(110f))

        // La place de chaque jour dans la grille : la même toute la saison,
        // différente d'une année à l'autre.
        val ordre = (1..24).shuffled(Random(annee(c)))
        val contenus = HashMap<String, ContenuCarte>()
        var enCours = false
        lateinit var remplir: () -> Unit

        /**
         * Une porte du calendrier : le kraft de la pochette, le numéro gravé
         * en or. Fermée, elle est éteinte et sans relief.
         */
        fun porte(jour: Int, ouvrable: Boolean) = TextView(ctx).apply {
            text = jour.toString()
            gravity = Gravity.CENTER
            textSize = if (ouvrable) 30f else 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setTextColor(if (ouvrable) OR else 0x80D4A62A.toInt())
            setShadowLayer(2f, 0f, 1f, 0x66000000)
            background = GradientDrawable().apply {
                cornerRadius = dp(10f).toFloat()
                setColor(if (ouvrable) Dechirure.KRAFT else 0xFF40302A.toInt())
                setStroke(dp(if (ouvrable) 2f else 1f), if (ouvrable) OR else 0x55D4A62A)
            }
            if (ouvrable) elevation = dp(6f).toFloat()
        }

        fun ouvrir(jour: Int) {
            if (enCours) return
            enCours = true
            val forme = MOTS[jour - 1]
            val ctxA = ctx.applicatifDansLaLangue()
            Thread {
                val neuve = Carnet.ajouter(ctxA, forme, JeuCarte.NWEL)
                noterOuverte(ctxA, jour, c)
                principal.post {
                    enCours = false
                    if (!fragment.isAdded) return@post
                    // La case verse sa carte comme un jeu la verserait : on
                    // déchire le sachet, les cartes sortent. Pas de délai, il
                    // n'y a pas de bilan de partie à lire avant.
                    Pochette.ouvrir(
                        fragment, JeuCarte.NWEL, listOf(forme),
                        if (neuve) setOf(forme) else emptySet(),
                        delai = 0L,
                        titre = ctxA.getString(R.string.nwel_pochette),
                        surFin = {
                            surNouvelle(forme)
                            chargerVignettes(ctxA, c, contenus, principal, remplir)
                        }
                    )
                }
            }.start()
        }

        remplir = {
            grille.removeAllViews()
            val ouv = ouvertes(ctx, c)
            val dernier = dernierOuvrable(c)
            ordre.forEach { jour ->
                val case = FrameLayout(ctx).apply {
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = cote; height = cote
                        setMargins(dp(4f), dp(4f), dp(4f), dp(4f))
                    }
                }
                val forme = MOTS[jour - 1]
                val contenu = contenus[forme]
                when {
                    jour in ouv && contenu != null -> {
                        case.addView(
                            CarteCarnet.vignette(ctx, contenu, cote),
                            FrameLayout.LayoutParams(cote, cote)
                        )
                        case.addView(TextView(ctx).apply {
                            text = jour.toString()
                            textSize = 11f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(NUIT)
                            gravity = Gravity.CENTER
                            background = GradientDrawable().apply {
                                shape = GradientDrawable.OVAL
                                setColor(OR)
                            }
                        }, FrameLayout.LayoutParams(dp(20f), dp(20f), Gravity.TOP or Gravity.START))
                        case.contentDescription = "$jour · $forme"
                        case.setOnClickListener {
                            LecteurCartes(voile, listOf(contenu), 0).ouvrir()
                        }
                    }
                    // Ouverte, mais sa vignette n'est pas encore revenue du
                    // fil de fond : une porte éteinte plutôt qu'un trou.
                    jour in ouv ->
                        case.addView(porte(jour, false).apply { text = "…" }, FrameLayout.LayoutParams(-1, -1))
                    jour <= dernier -> {
                        val p = porte(jour, true)
                        case.addView(p, FrameLayout.LayoutParams(-1, -1))
                        if (animations) p.animate().scaleX(1.05f).scaleY(1.05f).setDuration(700)
                            .withEndAction { p.animate().scaleX(1f).scaleY(1f).setDuration(700).start() }
                            .start()
                        case.contentDescription = jour.toString()
                        case.setOnClickListener { ouvrir(jour) }
                    }
                    else -> {
                        case.addView(porte(jour, false), FrameLayout.LayoutParams(-1, -1))
                        case.setOnClickListener {
                            Toast.makeText(
                                ctx, ctx.getString(R.string.nwel_pas_encore, jour), Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                grille.addView(case)
            }
        }
        remplir()
        chargerVignettes(ctx.applicatifDansLaLangue(), c, contenus, principal, remplir)

        hote.addView(voile, ViewGroup.LayoutParams(-1, -1))
        // Voir [FigerOrientation] : une rotation recrée l'activité et
        // emporterait le calendrier, case ouverte comprise.
        FigerOrientation.tantQue(voile)
        return voile
    }

    /**
     * Les vignettes des cases déjà ouvertes, lues en fond : elles demandent le
     * dictionnaire des gloses et les phrases d'exemple, soit deux cents kilos
     * d'actifs à analyser, ce qui n'a rien à faire sur le fil principal.
     */
    private fun chargerVignettes(
        ctxA: Context,
        c: Calendar,
        contenus: HashMap<String, ContenuCarte>,
        principal: Handler,
        remplir: () -> Unit
    ) {
        val ouv = ouvertes(ctxA, c)
        if (ouv.isEmpty()) return
        Thread {
            TranslationDictionary.charger(ctxA)
            TranslationDictionary.chargerExemples(ctxA)
            Carnet.preparer(ctxA)
            val formes = ouv.map { MOTS[it - 1] }.toSet()
            val trouves = Carnet.cartes(ctxA).filter { it.forme in formes }
                .associate { it.forme to CarteCarnet.contenu(ctxA, it) }
            principal.post {
                contenus.putAll(trouves)
                remplir()
            }
        }.start()
    }
}
