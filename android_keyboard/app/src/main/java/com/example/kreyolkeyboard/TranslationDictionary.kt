package com.example.kreyolkeyboard

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * 📖 TranslationDictionary — glose française des mots kréyòl
 *
 * Deux actifs, trois sources, deux licences. `creole_translations.json` vient
 * de `generate_translations.py` et de deux sources en CC BY-SA 4.0,
 * Kreyolopedia et le Wiktionnaire francophone ;
 * `creole_gloses_chalviraj.json` vient de `generate_gloses_chalviraj.py` et de
 * Chalviraj, en CC BY-NC-SA 4.0. Les deux fichiers partagent ce lecteur et le
 * même schéma d'entrée, mais pas leur licence : CC BY-SA interdit d'ajouter
 * une restriction à un dérivé, donc ils ne seront jamais fusionnés. Rien
 * n'est traduit ici : ce fichier ne fait que lire et chercher.
 *
 * **Le clavier lui-même ne s'en sert pas.** Un dictionnaire de traduction n'a
 * rien à faire dans le service de saisie, où il coûterait de la mémoire à
 * chaque ouverture du clavier pour un usage nul. Il n'est chargé que par
 * l'onglet Dictionnaire, l'onglet « Kréyòl an mwen » et les quatre jeux.
 *
 * Les deux tables glosent 3 353 formes, dont 2 208 viennent de Chalviraj.
 * Elles couvrent 2 870 des 5 296 mots du dictionnaire de fréquences, soit
 * 86 % des occurrences du corpus, contre 622 mots et 42 % avant que la
 * troisième source arrive. Le repli d'accents de [parFormePliee] rattrape des
 * formes que les clés exactes ratent, `kòlè` trouvant `kolé` et `evè`
 * trouvant `èvè` ; le reste ne sert qu'à la recherche, les jeux ne tirant que
 * dans le dictionnaire.
 *
 * `sé`, troisième mot le plus fréquent du kréyòl, n'était glosé par aucune des
 * deux premières sources et recevait au repli la glose de `sè`, « sœur ».
 * Chalviraj le traite, et [entree] cherche l'exact avant de plier : c'est ce
 * couple-là qui règle le cas, pas le repli seul.
 *
 * Ce qui reste sans glose n'est pas du bruit, et la couverture montera quand
 * les sources grandiront, pas quand ce fichier changera.
 *
 * @author Médhi Famibelle - Potomitan™
 */
object TranslationDictionary {

    private const val ASSET = "creole_translations.json"

    /**
     * La seconde table, celle de Chalviraj, lue **en complément** de la
     * première et avec le même analyseur.
     *
     * Deux fichiers et non un, et ce n'est pas un choix d'architecture :
     * `creole_translations.json` est un dérivé CC BY-SA 4.0, Chalviraj est en
     * CC BY-NC-SA 4.0, et CC BY-SA interdit d'ajouter une restriction à un
     * dérivé. Les réunir annoncerait une licence fausse sur l'une des deux
     * moitiés. Chaque fichier porte donc sa licence et son attribution, et
     * c'est [attribution] qui recompose les trois lignes de crédit.
     */
    private const val ASSET_CHALVIRAJ = "creole_gloses_chalviraj.json"
    private const val ASSET_EXEMPLES = "creole_exemples.json"
    private const val TAG = "TranslationDictionary"

    /** Code de source écrit dans chaque entrée par le générateur. */
    private const val SOURCE_KREYOLOPEDIA = "K"
    private const val SOURCE_WIKTIONNAIRE = "W"
    private const val SOURCE_TRADUCTION = "T"
    private const val SOURCE_CHALVIRAJ = "C"

    /** Glose corrigée à la main par le projet : aucun article à ouvrir. */
    private const val SOURCE_PROJET = "P"

    /**
     * Corrections faites à la main, qui ne dépendent pas de la table générée.
     *
     * L'actif est régénéré à chaque build à partir du Wiktionnaire, qui range
     * sous « parce que » sept formes sans les hiérarchiser. Le classement à
     * rang égal (le mot le plus court d'abord) mettait alors `pas` en tête,
     * alors que la forme du kréyòl guadeloupéen est `padavwa`. Chercher le sens
     * français ci-dessous place donc la forme indiquée avant les autres. Clé :
     * le sens exact tapé ; valeur : la forme kréyòl. Les deux sont comparés
     * sans casse ni accents, comme le reste de la recherche.
     */
    internal val FORMES_PRIORITAIRES: Map<String, String> = mapOf(
        "parce que" to "padavwa"
    )

    /**
     * Une phrase d'exemple **avec sa traduction**, venue de Chalviraj.
     *
     * Les phrases du corpus (`creole_exemples.json`) sont des extraits
     * d'auteurs : elles ont un crédit mais jamais de traduction, parce que
     * personne ne les a traduites. Celles-ci sont écrites et traduites par le
     * dictionnaire source, qui est donc leur crédit à lui seul.
     */
    data class ExempleBilingue(val phrase: String, val traduction: String)

    /**
     * Ce que Chalviraj dit d'un mot **en plus de sa glose**.
     *
     * Repris le 2026-12-06, quand l'auteur a confirmé que son accord couvrait
     * tout l'export. Un complément peut rejoindre une entrée que Chalviraj
     * glose, ou une entrée glosée en CC BY-SA : `manjé` est glosé par
     * Kreyolopedia et illustré par Chalviraj, et c'est le cas le plus
     * fréquent. [source] dit donc d'où vient le complément, qui n'est pas
     * forcément d'où vient la glose, et l'écran doit nommer les deux.
     */
    data class Complement(
        val source: String = SOURCE_CHALVIRAJ,
        val nature: String = "",
        val registre: String = "",
        val exemples: List<ExempleBilingue> = emptyList(),
        val voisins: List<String> = emptyList(),
        val graphies: List<String> = emptyList(),
        /** Mots français que la fiche n'écrit pas : ils servent à trouver, pas à lire. */
        val clesFrancaises: List<String> = emptyList(),
        val reference: String = ""
    ) {
        val vide: Boolean
            get() = nature.isEmpty() && registre.isEmpty() && exemples.isEmpty() &&
                voisins.isEmpty() && graphies.isEmpty() && clesFrancaises.isEmpty()

        /** Le nom de la source, tel qu'il crédite une phrase sur une carte. */
        val libelleSource: String
            get() = when (source) {
                SOURCE_KREYOLOPEDIA -> "Kreyolopedia"
                SOURCE_CHALVIRAJ -> "Chalviraj"
                else -> "Wiktionnaire"
            }
    }

    /**
     * Une entrée de la table, telle qu'elle est livrée.
     *
     * [glose] tient sur une ligne sous le mot ; [definition] est vide quand
     * elle n'aurait rien dit de plus. [exemples] et [phonetique] ne viennent
     * que de Kreyolopedia, dont les fiches sont écrites à la main.
     * [complement] est ce que Chalviraj ajoute, qu'il glose le mot ou non.
     */
    data class Entree(
        val mot: String,
        val glose: String,
        val source: String,
        val definition: String = "",
        val phonetique: String = "",
        val exemples: List<String> = emptyList(),
        val reference: String = "",
        val complement: Complement? = null
    ) {
        /**
         * Le nom de la source du complément, quand elle diffère de celle de
         * la glose. Vide sinon : répéter « Chalviraj » sous une glose de
         * Chalviraj n'apprendrait rien.
         */
        val libelleSourceComplement: String
            get() {
                val c = complement ?: return ""
                if (c.source.isEmpty() || c.source == source) return ""
                return when (c.source) {
                    SOURCE_KREYOLOPEDIA -> "Kreyolopedia"
                    SOURCE_CHALVIRAJ -> "Chalviraj"
                    else -> "Wiktionnaire"
                }
            }

        /** Le nom de la source, tel qu'il s'affiche sous une fiche. */
        val libelleSource: String
            get() = when (source) {
                SOURCE_KREYOLOPEDIA -> "Kreyolopedia"
                SOURCE_CHALVIRAJ -> "Chalviraj"
                SOURCE_PROJET -> "Klavyé Kréyòl"
                else -> "Wiktionnaire"
            }

        /**
         * La licence de **cette** glose, à afficher avec son libellé.
         *
         * Elle était écrite en dur à côté du libellé, ce qui était vrai tant
         * que les deux sources partageaient CC BY-SA. Une glose de Chalviraj
         * s'y afficherait sous une licence qui n'est pas la sienne, ce qui est
         * exactement ce que l'attribution est censée empêcher.
         */
        val licence: String
            get() = when (source) {
                SOURCE_CHALVIRAJ -> "CC BY-NC-SA 4.0"
                else -> "CC BY-SA 4.0"
            }

        /**
         * La citation entière de la source : le nom, le lien, la licence.
         *
         * C'est ce qu'affiche une carte du carnet, où la mention doit voyager
         * avec l'image partagée plutôt que de vivre dans une page de crédits.
         * Elle n'est pas réécrite ici : elle est **lue dans l'actif**, parmi
         * les lignes d'`attribution` que le générateur y a mises. Une licence
         * recopiée dans le Kotlin serait une seconde vérité, qui cesserait de
         * l'être le jour où une source changerait la sienne.
         *
         * Le rattrapage ne sert que si un actif perd son attribution : il dit
         * alors le peu qui est sûr, le nom et la licence, plutôt que rien.
         */
        val citation: String
            get() = lignesCredit.firstOrNull { it.startsWith(libelleSource) }
                ?: "$libelleSource · licence $licence"

        /**
         * L'adresse de l'article qui a fourni la glose, ou chaîne vide.
         *
         * Trois formes selon la source, et c'est la raison d'être du code :
         * Kreyolopedia livre l'URL complète de sa fiche ; une page
         * guadeloupéenne du Wiktionnaire porte le mot lui-même comme titre ;
         * un mot atteint par les traductions n'a **pas** de page à lui, et
         * son article est la page française qui le cite. Envoyer ce
         * troisième cas sur `wiktionary.org/wiki/<mot>` mènerait à une page
         * qui n'existe pas, ou pire, à un homographe d'une autre langue.
         *
         * Chalviraj est le cas facile : son export livre l'adresse par mot,
         * et c'est heureux, car aucune règle ne devinerait que la seconde
         * fiche d'un homographe s'appelle `/mo/se-3`.
         */
        val url: String
            get() = when (source) {
                SOURCE_KREYOLOPEDIA, SOURCE_CHALVIRAJ -> reference
                SOURCE_WIKTIONNAIRE -> "https://fr.wiktionary.org/wiki/" + encoder(mot)
                SOURCE_TRADUCTION ->
                    if (reference.isEmpty()) ""
                    else "https://fr.wiktionary.org/wiki/" + encoder(reference)
                else -> ""
            }

        private fun encoder(titre: String): String =
            java.net.URLEncoder.encode(titre.replace(' ', '_'), "UTF-8")
                .replace("+", "_")
    }

    /** Forme telle que livrée par la table → son entrée. */
    private var entrees: Map<String, Entree> = emptyMap()

    /**
     * Même table, clés repliées (casse et accents retirés).
     *
     * Les jeux manipulent tantôt la casse du dictionnaire, tantôt une forme
     * majuscule (la grille de Mots Mêlés) ; et quelqu'un qui cherche « kreyol »
     * doit trouver « kréyòl », comme au clavier. Replier une fois au
     * chargement coûte moins cher que de replier à chaque consultation.
     */
    private var parFormePliee: Map<String, Entree> = emptyMap()

    private var attribution: String = ""

    /**
     * Les lignes de crédit des deux actifs, gardées telles quelles.
     *
     * [attribution] les assemble pour l'écran des réglages ; [Entree.citation]
     * y retrouve celle de sa propre source. Les garder séparées est ce qui
     * permet à une carte de ne citer que ce qu'elle montre : une glose de
     * Chalviraj sous la ligne du Wiktionnaire serait une fausse attribution,
     * et deux licences différentes rendent la confusion coûteuse.
     */
    private var lignesCredit: List<String> = emptyList()
    private var estCharge = false

    /**
     * Formes pliées que l'application peut proposer d'elle-même.
     *
     * Le mot du jour n'en teste que quelques-unes, mais les jeux filtrent leur
     * réserve entière à chaque partie : `filtrerMotsTraduits` parcourt jusqu'à
     * 3 900 mots pour Mots Mêlés. Le calcul est donc fait une fois au
     * chargement. Il se confond aujourd'hui avec les clés de la table — le
     * générateur écarte déjà les gloses égales au mot — mais l'ensemble reste
     * le point de passage unique : si une source se met à en livrer, c'est ici
     * qu'on les arrêtera, pas dans chacun des quatre jeux.
     */
    private var proposables: Set<String> = emptySet()

    @Synchronized
    fun charger(context: Context) {
        if (estCharge) return
        estCharge = true

        val exactes = HashMap<String, Entree>(4096)
        val pliees = HashMap<String, Entree>(4096)

        // La table CC BY-SA d'abord, et cet ordre est porteur. À clé repliée
        // identique le premier arrivé l'emporte : charger Chalviraj d'abord
        // changerait, pour une forme que seul le repli atteint, la glose que
        // l'application sert aujourd'hui. L'ordre inverse n'ajoute que des
        // clés qui n'existaient pas.
        //
        // Cela ne prive de rien les 58 formes que Chalviraj glose
        // *exactement* alors que la première ne les atteignait qu'au repli :
        // [entree] cherche l'exact avant de plier, et `sé` cesse donc
        // d'afficher la glose de `sè`.
        // Les entrées d'appoint de Chalviraj : des mots glosés ailleurs dont
        // elle apporte la phrase, les voisins ou la nature. Récoltées pendant
        // la lecture, appliquées une fois les deux tables en place, parce
        // qu'elles enrichissent une entrée que la première a pu poser.
        val appoints = HashMap<String, Complement>(512)
        val creditsBySa = lireTable(context, ASSET, exactes, pliees, appoints)
        val creditsChalviraj = lireTable(context, ASSET_CHALVIRAJ, exactes, pliees, appoints)
        appliquerAppoints(appoints, exactes, pliees)

        entrees = exactes
        parFormePliee = pliees
        proposables = pliees.keys.toSet()

        // Chalviraj en tête, par contribution et non par ancienneté : elle
        // apporte 2 248 des 2 870 mots du clavier glosés. La citer en dernier
        // serait exact sur la liste et faux sur la proportion.
        lignesCredit = creditsChalviraj + creditsBySa
        attribution = lignesCredit.joinToString("\n")

        Log.d(TAG, "${exactes.size} gloses chargées")
    }

    /**
     * Verse une table dans les deux index et rend ses lignes de crédit.
     *
     * Un actif illisible n'est pas fatal et ne doit pas emporter l'autre :
     * une glose manquante dégrade l'affichage, elle ne casse aucun jeu, les
     * mots restent jouables et ne sont simplement plus traduits. C'est aussi
     * ce qui permet de livrer les deux fichiers séparément, ou de retirer le
     * second sans toucher au code.
     */
    private fun lireTable(
        context: Context,
        actif: String,
        exactes: MutableMap<String, Entree>,
        pliees: MutableMap<String, Entree>,
        appoints: MutableMap<String, Complement>
    ): List<String> {
        try {
            val contenu = BufferedReader(
                InputStreamReader(context.assets.open(actif))
            ).use { it.readText() }

            val racine = JSONObject(contenu)
            val table = racine.getJSONObject("translations")

            val cles = table.keys()
            while (cles.hasNext()) {
                val mot = cles.next()
                val brut = table.getJSONObject(mot)
                val exemples = brut.optJSONArray("x")
                val entree = Entree(
                    mot = mot,
                    glose = brut.getString("g"),
                    source = brut.optString("s", SOURCE_TRADUCTION),
                    definition = brut.optString("d", ""),
                    phonetique = brut.optString("p", ""),
                    exemples = if (exemples == null) emptyList() else
                        (0 until exemples.length()).map { exemples.getString(it) },
                    reference = brut.optString("u", ""),
                    complement = lireComplement(brut).takeIf { !it.vide }
                )
                // La première table garde ses formes : elle est la mieux
                // relue, et Chalviraj ne vient que combler les trous.
                if (!exactes.containsKey(mot)) exactes[mot] = entree
                // Premier arrivé, premier servi : chaque fichier est trié par
                // fréquence décroissante, donc à graphie repliée identique
                // (« sé » et « se ») c'est la forme la plus courante qui sert.
                // (putIfAbsent est API 24, minSdk vaut 21)
                val cle = AccentTolerantMatcher.normalize(mot)
                if (!pliees.containsKey(cle)) pliees[cle] = entree
            }

            // La section d'appoint, si l'actif en a une : des mots glosés
            // par l'autre table, dont celle-ci apporte le reste.
            val appoint = racine.optJSONObject("complements")
            if (appoint != null) {
                val motsAppoint = appoint.keys()
                while (motsAppoint.hasNext()) {
                    val mot = motsAppoint.next()
                    val lu = lireComplement(appoint.getJSONObject(mot))
                    if (!lu.vide) appoints[mot] = lu
                }
            }

            val sources = racine.optJSONArray("attribution")
            return if (sources == null) emptyList() else
                (0 until sources.length()).map { sources.getString(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Actif $actif illisible: ${e.message}", e)
            return emptyList()
        }
    }

    /** Les champs d'appoint d'une entrée brute, vides par défaut. */
    private fun lireComplement(brut: JSONObject): Complement {
        fun liste(cle: String): List<String> {
            val tableau = brut.optJSONArray(cle) ?: return emptyList()
            return (0 until tableau.length()).map { tableau.getString(it) }
        }
        val phrases = brut.optJSONArray("ex")
        return Complement(
            source = brut.optString("s", SOURCE_CHALVIRAJ),
            nature = brut.optString("n", ""),
            registre = brut.optString("ul", ""),
            exemples = if (phrases == null) emptyList() else
                (0 until phrases.length()).mapNotNull {
                    val o = phrases.getJSONObject(it)
                    val phrase = o.optString("p")
                    val traduction = o.optString("f")
                    if (phrase.isEmpty()) null else ExempleBilingue(phrase, traduction)
                },
            voisins = liste("v"),
            graphies = liste("va"),
            clesFrancaises = liste("fr"),
            reference = brut.optString("u", "")
        )
    }

    /**
     * Pose les compléments sur les entrées déjà chargées.
     *
     * Une même instance d'[Entree] figure dans les deux index, sous sa graphie
     * et sous sa graphie pliée ; `copy` en fabrique une autre, donc les deux
     * cases sont réécrites, et seulement si elles portaient bien l'originale.
     * Une clé pliée peut appartenir à un autre mot (`sé` et `se`), et l'écraser
     * donnerait à celui-ci la phrase du voisin.
     */
    private fun appliquerAppoints(
        appoints: Map<String, Complement>,
        exactes: MutableMap<String, Entree>,
        pliees: MutableMap<String, Entree>
    ) {
        for ((mot, appoint) in appoints) {
            val cle = AccentTolerantMatcher.normalize(mot)
            val existante = exactes[mot] ?: pliees[cle] ?: continue
            // Une entrée que Chalviraj glose porte déjà le sien, plus complet.
            if (existante.complement != null) continue
            val enrichie = existante.copy(complement = appoint)
            if (exactes[mot] === existante) exactes[mot] = enrichie
            if (pliees[cle] === existante) pliees[cle] = enrichie
        }
    }

    /**
     * Une phrase du corpus qui montre un mot au travail, avec son crédit.
     *
     * [credit] est ce qui s'affiche sous la phrase, au dos d'une carte du
     * carnet : un nom d'auteur ou un titre, taillé par le générateur pour
     * tenir sur une ligne. [source] est la référence bibliographique entière,
     * gardée parce que l'attribution doit rester exacte dans l'actif même
     * quand l'écran ne peut pas la montrer en entier.
     */
    data class Exemple(
        val phrase: String,
        val credit: String,
        val source: String
    )

    /**
     * Les phrases, indexées deux fois comme les gloses le sont.
     *
     * [exemplesExacts] garde la graphie livrée, [exemplesPlies] la graphie
     * repliée. Les 479 mots illustrés ne font que 401 clés repliées : `bo` et
     * `bò` s'y confondent alors que ce sont deux entrées du dictionnaire. La
     * table exacte est ce qui rend à chacune ses propres phrases, la table
     * repliée ce qui permet à une carte gagnée dans Mots Mêlés, donc en
     * capitales, de retrouver les siennes.
     */
    private var exemplesExacts: Map<String, List<Exemple>> = emptyMap()
    private var exemplesPlies: Map<String, List<Exemple>> = emptyMap()
    private var exemplesCharges = false

    /**
     * Charge `creole_exemples.json`, les phrases d'exemple du carnet.
     *
     * Séparé de [charger] parce que les deux actifs ne servent pas les mêmes
     * écrans : la glose est lue par le clavier, les jeux et le mot du jour,
     * la phrase seulement par une carte ouverte. Le carnet appelle donc les
     * deux, le reste de l'application la première.
     *
     * **À appeler hors du fil principal** : 188 Ko à analyser.
     */
    @Synchronized
    fun chargerExemples(context: Context) {
        if (exemplesCharges) return
        exemplesCharges = true

        try {
            val contenu = BufferedReader(
                InputStreamReader(context.assets.open(ASSET_EXEMPLES))
            ).use { it.readText() }

            val table = JSONObject(contenu).getJSONObject("exemples")
            val exacts = HashMap<String, List<Exemple>>(table.length())
            val plies = HashMap<String, List<Exemple>>(table.length())
            val cles = table.keys()
            while (cles.hasNext()) {
                val mot = cles.next()
                val liste = table.getJSONArray(mot)
                val phrases = ArrayList<Exemple>(liste.length())
                for (i in 0 until liste.length()) {
                    val o = liste.getJSONObject(i)
                    val phrase = o.optString("p")
                    if (phrase.isEmpty()) continue
                    phrases.add(
                        Exemple(
                            phrase = phrase,
                            credit = o.optString("crd"),
                            source = o.optString("src")
                        )
                    )
                }
                if (phrases.isEmpty()) continue
                exacts[mot] = phrases
                // Premier arrivé, premier servi sur la clé repliée, comme pour
                // les gloses : le générateur écrit dans l'ordre du
                // dictionnaire, donc c'est la forme la plus fréquente qui
                // répond pour les graphies qui se confondent.
                val cle = AccentTolerantMatcher.normalize(mot)
                if (!plies.containsKey(cle)) plies[cle] = phrases
            }
            exemplesExacts = exacts
            exemplesPlies = plies
            Log.d(TAG, "${exacts.size} mots illustrés, ${plies.size} clés repliées")
        } catch (e: Exception) {
            // Une carte sans phrase reste une carte : elle montre sa glose et
            // rien d'autre, ce qui est l'état de 143 mots du vivier de toute
            // façon. L'actif absent ne doit pas éteindre le carnet.
            Log.e(TAG, "Actif $ASSET_EXEMPLES illisible: ${e.message}", e)
            exemplesExacts = emptyMap()
            exemplesPlies = emptyMap()
        }
    }

    /**
     * Les phrases d'un mot, la meilleure d'abord, ou une liste vide.
     *
     * Demande [chargerExemples] au passage : un appelant qui oublie de
     * précharger paiera l'analyse sur son fil plutôt que de n'avoir rien.
     */
    fun exemples(context: Context, mot: String): List<Exemple> {
        chargerExemples(context)
        if (mot.isEmpty()) return emptyList()
        return exemplesExacts[mot]
            ?: exemplesPlies[AccentTolerantMatcher.normalize(mot)]
            ?: emptyList()
    }

    /** L'entrée d'un mot, ou null s'il n'en a pas. */
    fun entree(context: Context, mot: String): Entree? {
        charger(context)
        if (mot.isEmpty()) return null
        return entrees[mot] ?: parFormePliee[AccentTolerantMatcher.normalize(mot)]
    }

    /** Glose française d'un mot, ou null s'il n'en a pas. */
    fun traduire(context: Context, mot: String): String? = entree(context, mot)?.glose

    /**
     * Vrai si [mot] est glosé **tel qu'il est écrit**, accents compris.
     *
     * Contrairement à [entree], aucun repli sur la forme pliée : c'est tout
     * l'intérêt ici. `bo` (le baiser) est glosé et `bef` ne l'est pas, alors que
     * le repli les rattacherait l'un à `bò` et l'autre à `bèf`. La restauration
     * des accents s'en sert pour savoir si une forme sans accent porte un sens à
     * elle, ou n'est que la graphie nue d'un mot accentué (voir
     * [AccentRestoration]).
     */
    fun aUnSensPropre(context: Context, mot: String): Boolean {
        charger(context)
        return mot.isNotEmpty() && entrees.containsKey(mot)
    }

    /**
     * Glose prête à afficher à côté du mot, ou chaîne vide.
     * Le tiret cadratin sépare mieux que les parenthèses sur une seule ligne.
     */
    fun libelle(context: Context, mot: String, prefixe: String = "— "): String {
        val glose = traduire(context, mot) ?: return ""
        return "$prefixe$glose"
    }

    /**
     * Vrai si l'application peut proposer ce mot d'elle-même.
     *
     * C'est le point de passage unique du mot du jour et des quatre jeux :
     * un mot sans glose laisse une ligne vide là où le joueur attend un sens,
     * et fait passer le jeu pour cassé.
     */
    fun estProposable(context: Context, mot: String): Boolean {
        charger(context)
        return AccentTolerantMatcher.normalize(mot) in proposables
    }

    /**
     * Restreint une réserve de mots à ceux qui portent une glose. C'est ce qui
     * alimente le tirage des jeux ; la table complète, elle, reste consultable.
     *
     * Le repli n'est pas décoratif : si une régénération du dictionnaire ou un
     * actif manquant vidait la table, filtrer rendrait les jeux injouables sans
     * le moindre message. En dessous de [minimum] mots on rend donc la liste
     * d'origine, non traduite mais jouable.
     *
     * Les réserves mesurées le 5 septembre 2026 vont de 93 mots (Mo an
     * Karénaj, cinq lettres) à 380 (Mots Mêlés) : toutes très au-dessus du
     * seuil, qui ne se déclenche donc que sur panne.
     */
    fun filtrerMotsTraduits(
        context: Context,
        mots: List<String>,
        minimum: Int = 50
    ): List<String> {
        charger(context)
        val traduits = mots.filter { estProposable(context, it) }
        return if (traduits.size >= minimum) traduits else mots
    }

    /**
     * Cherche dans les deux sens : un mot kréyòl comme un mot français.
     *
     * Qui ouvre un dictionnaire ne sait pas toujours de quel côté il se tient :
     * il tape « maison » aussi souvent que « kaz ». Distinguer deux champs
     * aurait demandé de lui poser la question ; les deux sens partagent donc le
     * même champ, et le classement fait le tri.
     *
     * Le sens de la requête est **déduit, pas demandé** : si une glose vaut
     * exactement ce qui est tapé, alors ce qui est tapé est du français, et les
     * mots dont c'est le sens passent devant.
     *
     * Cette passe préalable n'est pas un raffinement. Le kréyòl a le français
     * pour langue lexificatrice : « liv » se glose « livre », et « livre » est
     * aussi une forme kréyòl. Sans elle, chercher « livre » remonterait
     * l'homographe avant le mot qu'on cherchait. Le même piège attend
     * « chat », « pou », « si ».
     *
     * Cinq rangs, du plus sûr au plus lâche : la glose exacte quand la requête
     * est française, la forme kréyòl exacte, le préfixe kréyòl, la glose où la
     * requête **commence un mot**, puis la glose où elle n'est qu'un morceau.
     * À rang égal, le mot le plus court d'abord.
     *
     * Ce dernier rang est séparé du précédent pour la même raison que chez le
     * clavier luxembourgeois, où la confusion des deux rendait les mots courts
     * inutilisables : « eau » y ramenait « beaucoup » et « nouveau » avant
     * « Waasser ». Ces résultats ne sont pas écartés, seulement relégués.
     */
    /**
     * Requête débarrassée de ce que le clavier ou le doigt ajoutent autour du
     * mot : espace posé après une suggestion, point, virgule, guillemets.
     * « kaz . » cherchait « kaz . » et ne trouvait rien. L'intérieur est gardé
     * tel quel, espaces réduits à un : les gloses françaises en ont (« pomme de
     * terre »), et le tiret ou l'apostrophe d'un mot (« an-nou », « l'eau »)
     * restent à leur place.
     *
     * Une parenthèse fermante qui referme une ouvrante de la requête reste
     * aussi : la table a une forme « kalòj (a poul) », qu'un nettoyage aveugle
     * aurait changée en « kalòj (a poul ».
     */
    internal fun nettoyerRequete(requete: String): String {
        val debut = requete.indexOfFirst { it.isLetterOrDigit() }
        if (debut < 0) return ""
        var fin = requete.indexOfLast { it.isLetterOrDigit() } + 1
        while (fin < requete.length && requete[fin] == ')' &&
            requete.substring(debut, fin).count { it == '(' } >
            requete.substring(debut, fin).count { it == ')' }
        ) fin++
        return requete.substring(debut, fin).replace(Regex("\\s+"), " ")
    }

    /** Une entrée et ses textes repliés, calculés une fois par recherche. */
    private data class Indexee(
        val entree: Entree,
        val formePliee: String,
        val glosePliee: String,
        val clesPliees: List<String>
    )

    fun rechercher(context: Context, requete: String, maximum: Int = 40): List<Entree> {
        charger(context)
        val pliee = AccentTolerantMatcher.normalize(nettoyerRequete(requete))
        if (pliee.isEmpty()) return emptyList()

        // Repliés une fois par recherche, pas une fois par entrée et par rang.
        // Les clés françaises de Chalviraj entrent ici : ce sont des mots que
        // la fiche n'écrit pas (« abattoir », « accueil », « agouti ») et que
        // la recherche ne pouvait donc pas trouver, puisqu'elle ne lisait que
        // le texte affiché.
        val index = entrees.values.map {
            Indexee(it, AccentTolerantMatcher.normalize(it.mot),
                AccentTolerantMatcher.normalize(it.glose),
                it.complement?.clesFrancaises
                    ?.map { cle -> AccentTolerantMatcher.normalize(cle) }
                    ?: emptyList())
        }

        fun sensExact(glosePliee: String) =
            glosePliee.split(",").any { it.trim() == pliee }

        val requeteFrancaise = index.any { sensExact(it.glosePliee) }
        val rangFormeExacte = if (requeteFrancaise) 1 else 0

        val prioritaire = FORMES_PRIORITAIRES.entries
            .firstOrNull { AccentTolerantMatcher.normalize(it.key) == pliee }
            ?.let { AccentTolerantMatcher.normalize(it.value) }

        val trouves = ArrayList<Pair<Int, Entree>>()
        for ((entree, formePliee, glosePliee, clesPliees) in index) {
            val rang = when {
                // N'arrive que si la requête est française : sinon aucune glose
                // ne lui est exactement égale.
                sensExact(glosePliee) -> 0
                formePliee == pliee -> rangFormeExacte
                // Un terme français de la source, pris en entier, vaut un sens
                // exact : « abattoir » ne désigne qu'un mot.
                clesPliees.any { it == pliee } -> 1
                formePliee.startsWith(pliee) -> 2
                debuteUnMot(glosePliee, pliee) -> 3
                glosePliee.contains(pliee) -> 4
                // Un début de terme français passe après le texte affiché :
                // ce qu'on lit à l'écran explique mieux un résultat que ce
                // qu'on ne lit pas.
                clesPliees.any { debuteUnMot(it, pliee) } -> 5
                else -> continue
            }
            trouves.add(rang to entree)
        }

        return trouves
            .sortedWith(compareBy(
                { it.first },
                { if (prioritaire != null &&
                    AccentTolerantMatcher.normalize(it.second.mot) == prioritaire) 0 else 1 },
                { it.second.mot.length },
                { it.second.mot }
            ))
            .take(maximum)
            .map { it.second }
    }

    /**
     * La requête commence-t-elle un mot du texte ?
     *
     * Écrit à la main plutôt qu'avec une expression régulière : la boucle
     * tourne sur toute la table à chaque frappe, et compiler un motif par
     * recherche coûterait plus que la recherche elle-même. Un mot commence là
     * où le caractère précédent n'est pas une lettre — les deux textes sont
     * déjà repliés en minuscules sans accents.
     */
    private fun debuteUnMot(texte: String, motif: String): Boolean {
        var depuis = 0
        while (true) {
            val i = texte.indexOf(motif, depuis)
            if (i < 0) return false
            if (i == 0 || !texte[i - 1].isLetter()) return true
            depuis = i + 1
        }
    }

    /**
     * Crédits des trois sources, tels qu'ils voyagent dans les actifs
     * eux-mêmes, Chalviraj en tête et chaque ligne portant sa licence.
     *
     * Citer la source n'est pas une politesse, c'est la condition de la
     * réutilisation, et la clause 3 de Chalviraj demande en outre que la
     * mention paraisse là où la donnée s'affiche. Ce texte s'affiche en pied
     * de l'onglet Dictionnaire et dans les règles des deux jeux de grilles ;
     * ne pas le retirer.
     */
    fun attribution(context: Context): String {
        charger(context)
        return attribution
    }

    /** Nombre de formes glosées, pour l'en-tête de l'onglet. */
    fun taille(context: Context): Int {
        charger(context)
        return entrees.size
    }
}

/**
 * Le contexte de l'application, pour les écrans qui chargent les gloses sur un
 * fil de fond sans retenir l'activité.
 *
 * Côté LuxKeyb, il prend aussi la langue de l'interface, que l'utilisateur
 * peut choisir ; ce clavier n'a qu'une langue d'interface, le contexte de
 * l'application suffit. Le nom est gardé pour que le code du carnet, partagé
 * avec LuxKeyb, reste le même des deux côtés.
 */
fun android.content.Context.applicatifDansLaLangue(): android.content.Context = applicationContext
