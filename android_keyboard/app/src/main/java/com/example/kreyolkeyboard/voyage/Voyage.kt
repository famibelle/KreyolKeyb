package com.example.kreyolkeyboard.voyage

import android.content.Context
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Lieu

/**
 * « Vwayaj », le voyage à travers la Guadeloupe : un ordre proposé entre les
 * six jeux, jalonné par les trente-deux lieux que le carnet peint déjà.
 *
 * Porté du chemin des niveaux de LuxKeyb (leur 59.0.0, repris dans leur
 * 74.7.0), avec trois écarts assumés, chacun imposé par ce que ce projet a et
 * n'a pas :
 *
 * - **Pas d'étoiles.** Les récompenses d'arcade de LuxKeyb (combo, joker,
 *   bonus, jackpot) ne sont pas portées : ce qu'une partie gagne ici, ce sont
 *   des cartes. Une étape retient donc le **meilleur nombre de mots gagnés en
 *   une partie**, qui est une mesure vraie, et elle est franchie dès le
 *   premier.
 * - **Les jalons sont des lieux, pas des régions inventées.** Les six régions
 *   regroupent les lieux de [Lieu] dans l'ordre d'un voyage, de la ville aux
 *   îles ; aucun lieu n'est ajouté ni renommé, et l'ordre de l'énumération
 *   n'est pas touché (il est figé depuis la v23.1.0).
 * - **Pas d'objectif à thème.** Leurs niveaux à thème lisent des champs
 *   sémantiques, qu'aucune source créole ne donne (voir `CLAUDE.md`).
 *
 * Hors du voyage, tout reste ouvert : les jeux et toutes leurs
 * difficultés. Le voyage ne ferme rien, il propose un ordre.
 *
 * Ce qui est gardé tient dans un fichier de préférences à part
 * (`kreyol_voyage_prefs`) : il ne part pas dans le cloud, comme tout le reste
 * (les deux fichiers de règles excluent chaque domaine en entier), et il suit
 * le joueur sur un nouveau téléphone, comme le carnet, car c'est une
 * progression et non une trace de frappe.
 */
object Voyage {

    /**
     * Les six régions, dans l'ordre du voyage. Leur nom dit ce qu'on y
     * traverse, jamais un découpage administratif : « Les lieux de mémoire »
     * tient Fort Delgrès, Matouba et le cimetière de Morne-à-l'Eau, que la
     * géographie seule aurait dispersés.
     */
    enum class Region(val nom: String, val lieux: List<Lieu>) {
        MEMOIRE(
            "Les lieux de mémoire",
            listOf(
                Lieu.PLACE_VICTOIRE, Lieu.MEMORIAL_ACTE, Lieu.MORNE_A_L_EAU,
                Lieu.FORT_DELGRES, Lieu.MATOUBA, Lieu.GRIVELIERE
            )
        ),
        RIVAGES(
            "Les rivages",
            listOf(
                Lieu.GRANDE_ANSE, Lieu.DATCHA, Lieu.POINTE_CHATEAUX,
                Lieu.PORTE_ENFER, Lieu.GRANDE_VIGIE
            )
        ),
        ILETS(
            "La mangrove et les îlets",
            listOf(
                Lieu.ILET_MACOU, Lieu.GRAND_CUL_DE_SAC, Lieu.ILET_GOSIER, Lieu.BOUILLANTE
            )
        ),
        FORET(
            "Le cœur de la forêt",
            listOf(
                Lieu.TRAVERSEE, Lieu.CASCADE_ECREVISSES, Lieu.SAUT_LEZARDE,
                Lieu.GRAND_ETANG, Lieu.ROCHES_GRAVEES, Lieu.FIGUIER_MAUDIT
            )
        ),
        MONTAGNE(
            "La montagne et les eaux chaudes",
            listOf(
                Lieu.RAVINE_CHAUDE, Lieu.SOFAIA, Lieu.CHUTES_CARBET,
                Lieu.BAINS_JAUNES, Lieu.MAMELLES, Lieu.SOUFRIERE
            )
        ),
        ILES(
            "Les îles",
            listOf(
                Lieu.LES_SAINTES, Lieu.MARIE_GALANTE, Lieu.GUEULE_GRAND_GOUFFRE,
                Lieu.DESIRADE, Lieu.PETITE_TERRE
            )
        );

        /** Le numéro de la première étape de la région. */
        val premiere: Int
            get() = values().take(ordinal).sumOf { it.lieux.size } + 1
    }

    /**
     * Les six jeux qui jalonnent le voyage, dans l'ordre où ils tournent.
     *
     * Lyannaj y tient la place de Mo an Karénaj depuis la 27.36.0 : essayé par
     * des enfants, deviner cinq lettres sans aucun indice de sens les arrêtait,
     * et une étape qu'on ne passe pas ferme toutes les suivantes. Il prend sa
     * place exacte dans la rotation : aucune autre étape ne change de jeu, et
     * une étape déjà franchie le reste. Mo an Karénaj se joue toujours depuis Jé.
     */
    private val JEUX = listOf(
        JeuCarte.MOTS_MELES, JeuCarte.FRAZ_A_TWOU, JeuCarte.MOTS_MELANGES,
        JeuCarte.MOKWARE, JeuCarte.LYANNAJ, JeuCarte.MO_AN_PLAS
    )

    /**
     * Les quatre jeux qui ont une difficulté, et les seuls dont une étape
     * puisse en imposer une.
     *
     * Mots Mêlés et Mots Mélangés tirent toujours au même niveau (leur écran
     * n'offre pas le choix) :
     * leur étape dit donc seulement « une partie de ce jeu ». Ouvrir une
     * difficulté qu'on ne peut ni voir ni rejouer hors du voyage aurait été
     * une promesse que l'écran du jeu dément.
     */
    private val AVEC_PALIER = setOf(
        JeuCarte.FRAZ_A_TWOU, JeuCarte.MOKWARE, JeuCarte.LYANNAJ, JeuCarte.MO_AN_PLAS
    )

    /**
     * La difficulté de chaque étape, région par région : 1 facile, 2 normal,
     * 3 difficile, comme les trois boutons des jeux.
     *
     * La courbe monte de région en région, et chacune, après son étape la plus
     * dure, offre une étape facile pour souffler : c'est la règle de LuxKeyb,
     * la seule qu'il valait la peine de reprendre telle quelle, parce qu'elle
     * vient de l'observation et non d'un barème.
     */
    private val PALIERS: Map<Region, List<Int>> = mapOf(
        Region.MEMOIRE to listOf(1, 1, 2, 2, 1, 2),
        Region.RIVAGES to listOf(1, 2, 2, 1, 2),
        Region.ILETS to listOf(2, 3, 1, 2),
        Region.FORET to listOf(2, 2, 3, 3, 1, 2),
        Region.MONTAGNE to listOf(2, 3, 3, 3, 1, 2),
        Region.ILES to listOf(2, 3, 3, 1, 3)
    )

    /**
     * Une étape : un lieu, un jeu, une difficulté.
     *
     * [palier] est nul pour les deux jeux qui n'ont pas de difficulté
     * (voir [AVEC_PALIER]).
     */
    data class Etape(
        val numero: Int,
        val region: Region,
        val lieu: Lieu,
        val jeu: JeuCarte,
        val palier: Int?,
        /** L'étape facile qui suit la plus dure de sa région. */
        val pourSouffler: Boolean
    ) {
        val nom: String get() = lieu.nom
    }

    val ETAPES: List<Etape> = Region.values().flatMap { region ->
        val paliers = PALIERS.getValue(region)
        region.lieux.mapIndexed { rang, lieu ->
            val numero = region.premiere + rang
            // Les jeux tournent sur tout le voyage, décalés d'une région à
            // l'autre : deux régions ne commencent pas par le même jeu.
            val jeu = JEUX[(numero - 1 + region.ordinal) % JEUX.size]
            Etape(
                numero = numero,
                region = region,
                lieu = lieu,
                jeu = jeu,
                palier = if (jeu in AVEC_PALIER) paliers[rang] else null,
                // Souffler : une étape facile placée juste après une plus
                // dure. Chaque région en a une et une seule.
                pourSouffler = paliers[rang] == 1 && rang > 0 && paliers[rang - 1] > 1
            )
        }
    }

    val taille: Int get() = ETAPES.size

    fun etape(numero: Int): Etape? = ETAPES.getOrNull(numero - 1)

    // ---- Ce qui est gardé : les mots de chaque étape, et l'étape lancée.

    private const val PREFS = "kreyol_voyage_prefs"
    private const val EN_COURS = "en_cours"
    private const val GAIN = "gain"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Le meilleur nombre de mots gagnés en une partie à cette étape. */
    fun mots(ctx: Context, numero: Int): Int = prefs(ctx).getInt("e_$numero", 0)

    fun franchie(ctx: Context, numero: Int): Boolean = mots(ctx, numero) > 0

    /** Les étapes franchies, sur tout le voyage. */
    fun franchies(ctx: Context): Int = ETAPES.count { franchie(ctx, it.numero) }

    fun franchiesDansLaRegion(ctx: Context, region: Region): Int =
        ETAPES.count { it.region == region && franchie(ctx, it.numero) }

    /** Les mots gagnés sur tout le voyage, un par étape, au mieux. */
    fun motsDuVoyage(ctx: Context): Int = ETAPES.sumOf { mots(ctx, it.numero) }

    /** Ouverte : la première étape, et toute étape dont la précédente est franchie. */
    fun ouverte(ctx: Context, numero: Int): Boolean =
        numero == 1 || (numero in 2..taille && franchie(ctx, numero - 1))

    fun regionOuverte(ctx: Context, region: Region): Boolean = ouverte(ctx, region.premiere)

    /** Là où l'on en est : la première étape ouverte non franchie, sinon la dernière. */
    fun actuelle(ctx: Context): Int =
        ETAPES.firstOrNull { ouverte(ctx, it.numero) && !franchie(ctx, it.numero) }?.numero ?: taille

    /** L'étape lancée depuis le voyage, s'il y en a une en cours. */
    fun enCours(ctx: Context): Etape? = etape(prefs(ctx).getInt(EN_COURS, 0))

    /** Lance [numero] : la prochaine partie de son jeu comptera pour cette étape. */
    fun lancer(ctx: Context, numero: Int) {
        if (etape(numero) != null && ouverte(ctx, numero)) {
            prefs(ctx).edit().putInt(EN_COURS, numero).apply()
        }
    }

    fun quitter(ctx: Context) {
        prefs(ctx).edit().remove(EN_COURS).apply()
    }

    /**
     * La difficulté à ouvrir pour [jeu] quand il est lancé depuis le voyage :
     * 1 facile, 2 normal, 3 difficile, comme les `level` des jeux. Nulle hors
     * du voyage, pour un autre jeu que celui de l'étape, et pour les deux
     * jeux qui n'ont pas de difficulté.
     */
    fun palierDemande(ctx: Context, jeu: JeuCarte): Int? =
        enCours(ctx)?.takeIf { it.jeu == jeu }?.palier

    /**
     * Une partie finie, annoncée par le jeu au moment où il ouvre sa pochette.
     *
     * Elle ne compte que si elle est celle de l'étape en cours et qu'elle a
     * donné au moins un mot : une partie de Lyannaj que les indices ont
     * écrite en entier montre les mots sans les faire trouver, et n'ouvre rien.
     *
     * [palier] est la difficulté **jouée**, nulle pour un jeu qui n'en a pas.
     * Une partie jouée plus dur que l'étape ne demandait compte : ce qu'on a
     * fait là est au moins ce qui était demandé. Jouée plus facile, non.
     *
     * Rend vrai si l'étape a progressé, c'est-à-dire si elle vient d'être
     * franchie ou si cette partie a donné plus de mots que la meilleure.
     */
    fun surPartieFinie(ctx: Context, jeu: JeuCarte, palier: Int?, mots: Int): Boolean {
        if (mots <= 0) return false
        val etape = enCours(ctx) ?: return false
        if (etape.jeu != jeu) return false
        val demande = etape.palier
        if (demande != null && palier != null && palier < demande) return false
        val avant = mots(ctx, etape.numero)
        if (mots <= avant) return false
        prefs(ctx).edit()
            .putInt("e_${etape.numero}", mots)
            .putString(GAIN, "${etape.numero}:$avant:$mots")
            .apply()
        return true
    }

    /**
     * Ce qu'une partie a fait gagner au voyage, à montrer au retour : les mots
     * de l'étape [numero], passés de [avant] à [apres].
     */
    data class Gain(val numero: Int, val avant: Int, val apres: Int) {
        /** L'étape est franchie pour la première fois. */
        val franchie: Boolean get() = avant == 0 && apres > 0

        /** La dernière étape d'une région, franchie : la suivante s'ouvre. */
        val ouvreUneRegion: Boolean
            get() = franchie && etape(numero)?.let { e ->
                e.numero == e.region.premiere + e.region.lieux.size - 1 && e.numero < taille
            } == true

        /** La région qui s'ouvre, s'il y en a une. */
        val region: Region?
            get() = if (ouvreUneRegion) Region.values().getOrNull(
                (etape(numero)?.region?.ordinal ?: 0) + 1
            ) else null
    }

    /** Le dernier gain, rendu une seule fois : il est effacé en le lisant. */
    fun prendreGain(ctx: Context): Gain? {
        val brut = prefs(ctx).getString(GAIN, null) ?: return null
        prefs(ctx).edit().remove(GAIN).apply()
        val parts = brut.split(":").mapNotNull { it.toIntOrNull() }
        if (parts.size != 3) return null
        return Gain(parts[0], parts[1], parts[2])
    }
}
