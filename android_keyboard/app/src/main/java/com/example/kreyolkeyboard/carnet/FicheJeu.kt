package com.example.kreyolkeyboard.carnet

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseData
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.crossword.CrosswordData

/**
 * La fiche d'un jeu : ce qu'on peut y gagner, avant d'y jouer.
 *
 * Idées 29 et 30 de `IDEES-A-EXPLORER.md`, portées de LuxKeyb. Chez eux
 * comme ici, la rareté d'une carte est la fréquence de son mot dans le
 * corpus, pas un tirage : les chiffres sont **fixes** et se calculent sur
 * les actifs livrés. Rien à cacher, rien à expliquer.
 *
 * - quatre pavés : les mots à gagner, ceux déjà au carnet, les cartes d'une
 *   grille en moyenne, la carte la plus rare ;
 * - la part de chaque palier parmi les mots du jeu, en barres, chaque barre
 *   avec son symbole **et** sa couleur (idée 29) ;
 * - une garantie, affichée seulement si **toutes** les grilles la tiennent,
 *   et `FicheJeuTest` le revérifie sur les actifs à chaque exécution (idée
 *   30). Une régénération qui la rendrait fausse casse le test : c'est tout
 *   l'intérêt d'une promesse, elle doit pouvoir être démentie.
 *
 * **Seuls les trois jeux aux mots fixes ont une fiche** : Mokwaré, Mo an
 * plas et Fraz a twou, qui lisent une grille ou une phrase livrée. Les trois
 * autres tirent leurs mots au hasard dans le dictionnaire à chaque partie,
 * et une fiche ne pourrait rien en dire de vrai.
 *
 * **Ce que la répartition montre est inconfortable, et c'est voulu.** Les
 * seuils de [Rarete] (800 / 2 000 / 3 500) ont été mesurés quand 622 mots
 * portaient une glose ; depuis la table Chalviraj le vivier en compte 2 850,
 * et les quatre paliers y sont presque à égalité. Les barres ne mentent pas,
 * elles rendent visible une courbe à remesurer, qui jusqu'ici ne se voyait
 * nulle part. Voir le point G de `IDEES-A-EXPLORER.md`.
 *
 * Lit les grilles et les phrases : **hors du fil principal**.
 */
object FicheJeu {

    /** Les jeux qui ont une fiche : ceux dont les mots sont livrés, pas tirés. */
    val JEUX = setOf(JeuCarte.MOKWARE, JeuCarte.MO_AN_PLAS, JeuCarte.FRAZ_A_TWOU)

    data class Stats(
        val jeu: JeuCarte,
        /** Les mots que le jeu peut faire gagner. */
        val mots: Set<String>,
        /** Combien sont déjà au carnet. */
        val possedes: Int,
        /** Les cartes d'une grille, en moyenne ; `null` pour un jeu sans grilles. */
        val parGrille: Float?,
        /** La part de chaque palier parmi [mots], de 0 à 1. */
        val parts: Map<Rarete, Float>,
        /** Le mot le plus rare du jeu (le rang le plus haut), et son palier. */
        val plusRare: Pair<String, Rarete>?,
        /** Le palier que **chaque** grille contient au moins une fois, au-dessus du commun ; sinon `null`. */
        val garantie: Rarete?
    )

    /**
     * Le palier le plus haut que chaque grille de [grilles] contient au moins
     * une fois, `null` si c'est le commun.
     *
     * Le commun n'est pas une promesse : dire « chaque grille contient au
     * moins une carte commune » n'apprend rien à personne, puisque c'est le
     * palier le plus bas. Une garantie qui ne peut pas être fausse n'est pas
     * une garantie.
     */
    fun garantie(grilles: List<List<Rarete>>): Rarete? {
        if (grilles.isEmpty()) return null
        val minimum = grilles.minOf { g -> g.maxOfOrNull { it.ordinal } ?: 0 }
        return Rarete.values()[minimum].takeIf { it != Rarete.COMMUN }
    }

    /** Les mots de chaque grille (ou de chaque phrase) du jeu [jeu]. */
    fun grillesDe(context: Context, jeu: JeuCarte): List<List<String>> = when (jeu) {
        JeuCarte.MOKWARE -> runCatching {
            CrosswordData.loadGrids(context).map { g -> g.words.map { it.canonical } }
        }.getOrDefault(emptyList())
        JeuCarte.MO_AN_PLAS -> runCatching {
            ChasseCroiseData.loadGrids(context).map { g -> g.words.map { it.canonical } }
        }.getOrDefault(emptyList())
        JeuCarte.FRAZ_A_TWOU -> runCatching {
            ClozeData.loadQuestions(context).map { listOf(it.answer) }
        }.getOrDefault(emptyList())
        else -> emptyList()
    }

    /** Les chiffres du jeu [jeu]. */
    fun calculer(context: Context, jeu: JeuCarte): Stats {
        val grilles = grillesDe(context, jeu)
        val mots = grilles.flatMapTo(LinkedHashSet()) { it }
        // Les rangs sont lus dans le dictionnaire, pas dans la table du
        // carnet, qui ne connaît que les mots déjà gagnés.
        val rangs: Map<String, Int> = Carnet.rangsDe(context, mots)
        fun rarete(m: String) = Rarete.pourRang(rangs[m])
        val formes = Carnet.cartes(context).mapTo(HashSet()) { it.forme }
        // Fraz a twou n'a pas de grilles mais des phrases à un mot : « les
        // cartes d'une grille » n'y veut rien dire, et une garantie sur une
        // liste d'un seul élément ne serait qu'un autre nom pour sa rareté.
        val avecGrilles = jeu != JeuCarte.FRAZ_A_TWOU
        return Stats(
            jeu, mots,
            possedes = mots.count { it in formes },
            parGrille = if (avecGrilles && grilles.isNotEmpty())
                grilles.sumOf { it.distinct().size }.toFloat() / grilles.size else null,
            parts = parts(mots.map { rarete(it) }),
            // Parmi les mots au rang connu : un mot absent du dictionnaire
            // des fréquences compte comme très rare (voir [Rarete.pourRang]),
            // mais ce n'est pas pour autant la carte la plus rare du jeu.
            plusRare = (mots.filter { rangs[it] != null }.maxByOrNull { rangs[it]!! } ?: mots.firstOrNull())
                ?.let { it to rarete(it) },
            garantie = if (avecGrilles) garantie(grilles.map { g -> g.map { rarete(it) } }) else null
        )
    }

    private fun parts(raretes: List<Rarete>): Map<Rarete, Float> {
        val n = raretes.size.coerceAtLeast(1)
        return Rarete.values().associateWith { r -> raretes.count { it == r }.toFloat() / n }
    }

    /** Ouvre la fiche du jeu [jeu] ; [resume] est la devise de sa carte. */
    fun montrer(context: Context, jeu: JeuCarte, resume: String) {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val colonne = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22f), dp(18f), dp(22f), dp(8f))
            // Fond clair imposé : les encres de la fiche (gris foncés, pavés
            // crème) sont celles du reste de l'application, qui est claire.
            // Sur un téléphone en mode sombre, le dialogue sortait anthracite
            // et les libellés des barres devenaient illisibles. Vu sur l'A21s
            // le 2026-12-19.
            setBackgroundColor(android.graphics.Color.WHITE)
        }
        colonne.addView(TextView(context).apply {
            text = jeu.emoji + "  " + jeu.libelle(context)
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(jeu.couleur)
        })
        colonne.addView(TextView(context).apply {
            text = resume
            textSize = 14f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(0xFF666666.toInt())
            setPadding(0, dp(4f), 0, dp(12f))
        })
        val attente = ProgressBar(context).apply { isIndeterminate = true }
        colonne.addView(
            attente,
            LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { gravity = Gravity.CENTER_HORIZONTAL }
        )
        val dialogue = AlertDialog.Builder(context, android.R.style.Theme_Material_Light_Dialog_Alert)
            .setView(ScrollView(context).apply {
                addView(colonne)
                setBackgroundColor(android.graphics.Color.WHITE)
            })
            .setPositiveButton(android.R.string.ok, null)
            .show()
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val stats = runCatching { calculer(context, jeu) }.getOrNull()
            principal.post {
                if (!dialogue.isShowing) return@post
                colonne.removeView(attente)
                if (stats != null) remplir(context, colonne, stats)
            }
        }.start()
    }

    /** Les pavés, la garantie et les barres, sous l'en-tête de la fiche. */
    internal fun remplir(context: Context, colonne: LinearLayout, s: Stats) {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val locale = java.util.Locale.FRANCE
        val entier = java.text.NumberFormat.getIntegerInstance(locale)
        val decimal = java.text.NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 }

        // Les pavés : un grand chiffre à la couleur du jeu, une légende grise.
        val paves = listOfNotNull(
            entier.format(s.mots.size) to context.getString(R.string.jeu_fiche_mots),
            entier.format(s.possedes) to context.getString(R.string.jeu_fiche_possedes),
            s.parGrille?.let { decimal.format(it) to context.getString(R.string.jeu_fiche_par_grille) },
            s.plusRare?.let { (mot, r) -> (r.symbole + " " + mot) to context.getString(R.string.jeu_fiche_plus_rare) }
        )
        paves.chunked(2).forEach { paire ->
            val ligne = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            paire.forEachIndexed { i, (chiffre, legende) ->
                ligne.addView(LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
                    background = GradientDrawable().apply {
                        cornerRadius = 12 * d
                        setColor(0xFFF7F4EE.toInt())
                    }
                    addView(TextView(context).apply {
                        text = chiffre
                        textSize = if (chiffre.length > 9) 16f else 22f
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(s.jeu.couleur)
                    })
                    addView(TextView(context).apply {
                        text = legende
                        textSize = 12f
                        setTextColor(0xFF777777.toInt())
                    })
                }, LinearLayout.LayoutParams(0, -2, 1f).apply { if (i > 0) leftMargin = dp(10f) })
            }
            if (paire.size == 1) {
                ligne.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f).apply { leftMargin = dp(10f) })
            }
            colonne.addView(ligne, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10f) })
        }

        // La garantie, seulement quand toutes les grilles la tiennent.
        s.garantie?.let { r ->
            colonne.addView(TextView(context).apply {
                text = "✔  " + context.getString(
                    R.string.jeu_fiche_garantie, r.symbole + " " + context.getString(r.libelle)
                )
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(0xFF2E7D32.toInt())
                setPadding(0, dp(2f), 0, dp(10f))
            })
        }

        // La part de chaque palier, en barres : symbole, couleur et chiffre.
        colonne.addView(TextView(context).apply {
            text = context.getString(R.string.jeu_fiche_repartition).uppercase(locale)
            textSize = 12f
            letterSpacing = 0.08f
            setTypeface(null, Typeface.BOLD)
            setTextColor(s.jeu.couleur)
            setPadding(0, dp(8f), 0, dp(6f))
        })
        val pourcent = java.text.NumberFormat.getPercentInstance(locale)
        Rarete.values().reversed().forEach { r ->
            val part = s.parts[r] ?: 0f
            val ligne = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(3f), 0, dp(3f))
            }
            ligne.addView(TextView(context).apply {
                text = r.symbole + " " + context.getString(r.libelle)
                textSize = 13f
                maxLines = 1
                setTextColor(0xFF333333.toInt())
            }, LinearLayout.LayoutParams(dp(104f), -2))
            val fond = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                background = GradientDrawable().apply { cornerRadius = 5 * d; setColor(0xFFECE6D8.toInt()) }
            }
            // Une part non nulle garde un trait visible : à 0,4 % la barre
            // disparaîtrait, et « rien » ne se lit pas comme « presque rien ».
            val vue = part.coerceIn(if (part > 0f) 0.015f else 0f, 1f)
            fond.addView(View(context).apply {
                background = GradientDrawable().apply { cornerRadius = 5 * d; setColor(r.couleur) }
            }, LinearLayout.LayoutParams(0, -1, vue))
            fond.addView(View(context), LinearLayout.LayoutParams(0, -1, 1f - vue))
            ligne.addView(fond, LinearLayout.LayoutParams(0, dp(12f), 1f))
            ligne.addView(TextView(context).apply {
                text = pourcent.format(part)
                textSize = 13f
                gravity = Gravity.END
                setTextColor(0xFF555555.toInt())
            }, LinearLayout.LayoutParams(dp(48f), -2))
            colonne.addView(ligne)
        }
    }
}
