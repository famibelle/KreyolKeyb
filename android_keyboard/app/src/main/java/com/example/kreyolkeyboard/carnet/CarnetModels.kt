package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.R
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import android.content.Context
import android.graphics.Color
import android.util.Log
import com.example.kreyolkeyboard.TranslationDictionary
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Les cinq jeux, du point de vue du carnet.
 *
 * Une carte porte **le ou les jeux où elle a été gagnée**, et c'est la seule
 * chose que le carnet sait de sa provenance. L'identifiant court est ce qui
 * part dans les préférences : le nom d'énumération peut changer, le stockage
 * non.
 *
 * Les couleurs et les emoji reprennent, à l'unité près, ceux des cartes du
 * menu `Jé` : un joueur doit reconnaître d'où vient une carte avant d'avoir lu
 * son étiquette.
 */
enum class JeuCarte(
    val id: String,
    val nom: String,
    val emoji: String,
    val couleur: Int
) {
    MOTS_MELES("mm", "Mots Mêlés", "🎲", 0xFF9C27B0.toInt()),
    MOTS_MELANGES("mx", "Mots Mélangés", "🔤", 0xFF1976D2.toInt()),
    MO_AN_KARENAJ("mk", "Mo an Karénaj", "🟩", 0xFF4CAF50.toInt()),
    FRAZ_A_TWOU("ft", "Fraz a twou", "📝", 0xFFFF8C00.toInt()),
    MOKWARE("mw", "Mokwaré", "🧩", 0xFFC2185B.toInt()),
    MO_AN_PLAS("mp", "Mo an plas", "🔡", 0xFF00796B.toInt()),

    /** Pas un jeu : la provenance de la carte offerte à la fin de l'installation. */
    ACCUEIL("ac", "Bienvenue", "👋", 0xFF27864D.toInt()),

    /** Pas un jeu : une carte cédée par un autre téléphone. Voir [Cession]. */
    CADEAU("cd", "Cadeau", "🎁", 0xFFB8860B.toInt()),

    /**
     * Pas un jeu : une case du calendrier de Chanté Nwèl. Voir [ChanteNwel].
     *
     * Ajouté en fin d'énumération, et son `id` est neuf : les cartes déjà
     * gagnées stockent ces identifiants, donc insérer au milieu ou réutiliser
     * un code changerait la provenance de cartes existantes.
     */
    NWEL("nw", "Chanté Nwèl", "✨", 0xFF1C7A4F.toInt()),

    /**
     * Pas un jeu : la carte de plus glissée au fond de la pochette d'une
     * partie, sur un mot que le jeu n'a pas montré. Voir [Surprise].
     *
     * Elle a sa provenance à elle, et non celle du jeu, parce que la fiche
     * d'un jeu compte les mots qu'il peut faire gagner : y verser un mot venu
     * d'ailleurs rendrait ce compte faux. Ajoutée en fin d'énumération avec un
     * `id` neuf, comme [NWEL], parce que les cartes stockent ces identifiants.
     * L'indigo n'est porté par aucun des six jeux ni par le carnet.
     */
    SURPRISE("sp", "Surprise", "🌟", 0xFF303F9F.toInt()),

    /**
     * Pas un jeu : une des six cartes cachées sous les feuilles au bord du
     * sentier du voyage. Voir [com.example.kreyolkeyboard.voyage.Secret].
     *
     * Elle a sa provenance à elle pour la raison de [SURPRISE] : la fiche
     * d'un jeu compte les mots qu'il fait gagner, et celui-ci ne vient
     * d'aucun jeu. Sans elle, `CarteMot.origine` retomberait sur Mokwaré et
     * le médaillon annoncerait un jeu qui n'a rien donné. Ajoutée en fin
     * d'énumération avec un `id` neuf, comme [NWEL] et [SURPRISE], parce que
     * les cartes gagnées stockent ces identifiants. Le brun d'écorce n'est
     * porté par aucune autre provenance.
     */
    TROUVAILLE("tv", "En chemin", "🍃", 0xFF7A5C2E.toInt()),

    /**
     * Un vrai jeu, celui-là, le septième : il est dans [JEUX]. Ajouté en fin
     * d'énumération avec un `id` neuf, comme les provenances ci-dessus, parce
     * que les cartes gagnées stockent ces identifiants. Le rouge brique n'est
     * porté par aucun autre jeu, et fait 5,94:1 sous du blanc.
     */
    LYANNAJ("ly", "Lyannaj", "🔗", 0xFFB23C17.toInt());

    /** Le nom affiché : celui du jeu, ou de la provenance qui n'en est pas un. */
    @Suppress("UNUSED_PARAMETER")
    fun libelle(context: Context): String = nom

    companion object {
        private val PAR_ID = values().associateBy { it.id }
        fun parId(id: String): JeuCarte? = PAR_ID[id]

        /**
         * Les sept vrais jeux, dans l'ordre du hub : tout compteur de jeux
         * part d'ici.
         *
         * La liste est **nommée**, et non filtrée par exclusions. Chaque
         * provenance qui n'est pas un jeu (bienvenue, cadeau, Chanté Nwèl,
         * surprise, trouvaille) devait sinon être retirée à la main, et la
         * sixième à ne pas l'être a fait compter sept jeux à la série et au
         * carnet.
         */
        val JEUX: List<JeuCarte> = listOf(
            MOTS_MELES, MOTS_MELANGES, MO_AN_KARENAJ, FRAZ_A_TWOU, MOKWARE, MO_AN_PLAS, LYANNAJ
        )
    }
}

/**
 * Sanblé, le carnet : les mots gagnés dans les jeux, et de quoi en faire des
 * cartes à collectionner.
 *
 * Le nom est attesté — `sanblé`, « collectionner, rassembler », dans la table
 * de gloses livrée. Le carnet est repris du Lëtzebuergesch Clavier, qui
 * partage cette base de code, où il répare une récompense qui disparaît avec
 * la grille : un mot dont on vient d'apprendre le sens est lu une fois, puis
 * il s'en va avec la partie. Les cinq jeux enseignaient tout autant et ne
 * gardaient rien.
 *
 * Quatre choix qui portent le reste :
 *
 * - **Il ne fait que grandir, et il survit à l'application.** Une collection
 *   qui repart de zéro à chaque partie n'est pas une collection. Le stockage
 *   est un `SharedPreferences`. Depuis la 22.2.0 les deux fichiers de règles
 *   ferment la sauvegarde dans le nuage (voir `BackupRulesTest`) : seul le
 *   transfert direct vers un nouveau téléphone emporte le carnet, sans serveur
 *   entre les deux. Ce sont des mots de dictionnaire, tirés d'un ensemble fermé
 *   et livré : rien de personnel n'y entre, contrairement au fichier d'usage de
 *   la gamification, qui vit dans `filesDir` et que les deux fichiers excluent
 *   explicitement même du transfert. C'est la même frontière que les emojis
 *   récents : des identifiants d'un jeu livré, jamais du texte libre.
 * - **La rareté est la fréquence, pas une invention.** `creole_dict.json` est
 *   trié par fréquence décroissante : le rang d'une forme *est* sa rareté,
 *   sans qu'il faille fabriquer la moindre statistique. Poser des « points de
 *   vie » sur une vraie langue apprendrait quelque chose de faux ; un rang de
 *   fréquence est vérifiable et se trouve être exactement la mécanique qu'on
 *   cherchait.
 * - **Les rangs sont lus à l'ouverture du carnet, jamais pendant la partie.**
 *   Et par un balayage du texte brut plutôt qu'un `JSONArray` : l'actif fait
 *   5 296 paires, dont l'arbre complet ferait plus de dix mille objets pour les
 *   quelques dizaines de rangs dont le carnet a besoin. Le dictionnaire créole
 *   est vingt fois plus petit que le luxembourgeois, donc le piège est vingt
 *   fois moins cher ici — mais la lecture reste la même, et elle est déjà
 *   écrite.
 * - **Un mot gagné dans deux jeux reste une carte.** Ce sont les mêmes mots :
 *   en faire deux cartes doublerait la collection sans rien lui apprendre. Le
 *   deuxième jeu s'ajoute à la carte, et le compteur de rencontres monte.
 *
 * Ce que le kréyòl change par rapport au portage : il n'y a pas de jeu de
 * nombres (Zuelwuert), donc pas de carte dont la rareté se lise sur autre
 * chose qu'un rang, et le champ `v` du stockage luxembourgeois n'existe pas
 * ici. Le carnet n'a pas non plus d'ancien domaine à reprendre : il naît
 * commun aux cinq jeux.
 */
object Carnet {

    /**
     * La couleur du carnet.
     *
     * Il en fallait une qui n'appartienne à aucun des cinq jeux, pour que la
     * collection ne se lise pas comme celle de l'un d'eux.
     */
    const val COULEUR = 0xFF5E35B1.toInt()

    private const val PREFS = "kreyol_carnet_prefs"
    private const val CLE_CARTES = "cartes"
    private const val CLE_BASCULE = "bascule_lieux"
    private const val CLE_BASCULE_ANTAN = "bascule_lieux_antan"
    private const val CLE_BASCULE_SCENES = "bascule_lieux_scenes"
    private const val CLE_BASCULE_CRABE = "bascule_lieux_crabe"
    private const val ASSET_DICO = "creole_dict.json"
    private const val TAG = "Carnet"

    /** Ordre de capture. La liste ne perd jamais d'entrée. */
    private var cartes: MutableList<CarteMot> = ArrayList()
    private var parForme: MutableMap<String, Int> = HashMap()
    private var charge = false

    /**
     * Le jour (ms) où ce carnet est passé de trente à trente-deux lieux : le
     * premier lancement de la version qui a ajouté la Datcha et les Mamelles.
     * Une carte gagnée avant garde son lieu sur trente, voir [Lieu.pour]. Noté
     * une fois dans les préférences du carnet, il le suit au changement de
     * téléphone. Tant que le carnet n'est pas chargé, tout reste sur trente.
     */
    @Volatile
    private var bascule = Long.MAX_VALUE

    /**
     * De même, le jour où ce carnet est passé à quarante lieux, avec le
     * train de la canne. Un carnet neuf note les deux le même jour.
     */
    @Volatile
    private var basculeAntan = Long.MAX_VALUE

    /** Et le jour où il est passé à quarante-huit, avec les huit scènes suivantes. */
    @Volatile
    private var basculeScenes = Long.MAX_VALUE

    /** Et le jour où sa carte « krab » a rejoint la mangrove, voir [Lieu.dernier]. */
    @Volatile
    private var basculeCrabe = Long.MAX_VALUE

    /** Rangs de fréquence des seules formes du carnet, lus à la demande. */
    private var rangs: Map<String, Int> = emptyMap()
    private var rangsPour: Int = -1

    /** Le jour (ms) noté sous [cle], ou maintenant, noté du même coup, si le carnet ne l'avait pas encore. */
    private fun jourDeBascule(context: Context, cle: String): Long =
        prefs(context).getLong(cle, 0L).takeIf { it > 0L }
            ?: System.currentTimeMillis().also { prefs(context).edit().putLong(cle, it).apply() }

    @Synchronized
    fun charger(context: Context) {
        if (charge) return
        charge = true
        bascule = jourDeBascule(context, CLE_BASCULE)
        basculeAntan = jourDeBascule(context, CLE_BASCULE_ANTAN)
        basculeScenes = jourDeBascule(context, CLE_BASCULE_SCENES)
        basculeCrabe = jourDeBascule(context, CLE_BASCULE_CRABE)
        try {
            val brut = prefs(context).getString(CLE_CARTES, null) ?: return
            val tableau = JSONArray(brut)
            for (i in 0 until tableau.length()) {
                val o = tableau.getJSONObject(i)
                val forme = o.optString("m")
                if (forme.isEmpty()) continue
                parForme[forme] = cartes.size
                cartes.add(
                    CarteMot(
                        forme = forme,
                        premiereFois = o.optLong("d"),
                        rencontres = o.optInt("n", 1),
                        // Stocké depuis la cession : retirer une carte ne doit
                        // pas renuméroter les suivantes. Absent, c'est le rang,
                        // qui est exactement le numéro qu'elle affichait.
                        numero = o.optInt("k", cartes.size + 1),
                        jeux = lireJeux(o.optString("g")),
                        boite = o.optInt("b", 0),
                        jourEcheance = o.optInt("j", Sonje.JAMAIS_PLANIFIEE),
                        lieuRecu = if (o.has("l")) o.optInt("l") else null
                    )
                )
            }
            Log.d(TAG, "${cartes.size} cartes chargées")
        } catch (e: Exception) {
            // Un carnet illisible ne doit pas empêcher de jouer : on repart
            // d'un carnet vide, que la première capture réécrira.
            Log.e(TAG, "Carnet illisible: ${e.message}", e)
            cartes = ArrayList()
            parForme = HashMap()
        }
    }

    /**
     * Les jeux d'une carte stockée.
     *
     * Une provenance vide ou inconnue retombe sur Mokwaré : c'est le jeu qui a
     * amené le carnet, et une carte doit toujours pouvoir dire d'où elle
     * vient.
     */
    private fun lireJeux(brut: String): Set<JeuCarte> {
        if (brut.isEmpty()) return setOf(JeuCarte.MOKWARE)
        val jeux = brut.split(',').mapNotNull { JeuCarte.parId(it) }
        return if (jeux.isEmpty()) setOf(JeuCarte.MOKWARE) else LinkedHashSet(jeux)
    }

    /**
     * Enregistre une rencontre. Retourne vrai si la carte est neuve.
     *
     * Une forme déjà là n'est pas dupliquée : son compteur monte, le jeu
     * s'ajoute à sa provenance, et c'est ce qui permet de dire « nouveau » ou
     * « revu » au bilan de fin de partie.
     *
     * **Un mot sans glose ne devient pas une carte**, et le refus est ici
     * plutôt que dans chacun des cinq jeux, pour la raison qui a déjà fait de
     * `TranslationDictionary.estProposable` un point de passage unique.
     *
     * La règle n'est pas théorique. Quatre jeux tirent déjà dans les seuls
     * mots glosés depuis la 12.0.0, mais Fraz a twou ne tire pas : ses
     * réponses sortent du corpus, et **156 de ses 240 réponses, soit 65 %,
     * n'ont aucune glose**. Sans ce filtre, deux cartes sur trois gagnées à ce
     * jeu porteraient « sens non répertorié » à la place de ce qu'elles sont
     * censées apprendre, et la révision les retournerait pour ne rien montrer.
     * C'est le même raisonnement que le filtre de tirage des jeux : une carte
     * qui ne peut pas dire ce que son mot veut dire n'apprend que l'orthographe.
     *
     * Le prix est connu et assumé : Fraz a twou donne trois fois moins de
     * cartes que ce qu'il fait trouver. Élargir la table de gloses est ce qui
     * le lèvera, pas un assouplissement ici.
     */
    @Synchronized
    fun ajouter(context: Context, forme: String, jeu: JeuCarte, lieuRecu: Lieu? = null): Boolean {
        charger(context)
        if (forme.isBlank()) return false
        if (!TranslationDictionary.estProposable(context, forme)) return false
        val existant = parForme[forme]
        if (existant != null) {
            val c = cartes[existant]
            cartes[existant] = c.copy(
                rencontres = c.rencontres + 1,
                jeux = if (jeu in c.jeux) c.jeux
                else LinkedHashSet(c.jeux).apply { add(jeu) }
            )
            enregistrer(context)
            return false
        }
        parForme[forme] = cartes.size
        cartes.add(
            CarteMot(
                forme = forme,
                premiereFois = System.currentTimeMillis(),
                rencontres = 1,
                numero = (cartes.maxOfOrNull { it.numero } ?: 0) + 1,
                jeux = setOf(jeu),
                lieuRecu = lieuRecu?.ordinal
            )
        )
        enregistrer(context)
        return true
    }

    @Synchronized
    fun cartes(context: Context): List<CarteMot> {
        charger(context)
        return ArrayList(cartes)
    }

    @Synchronized
    fun taille(context: Context): Int {
        charger(context)
        return cartes.size
    }

    @Synchronized
    fun contient(context: Context, forme: String): Boolean {
        charger(context)
        return forme in parForme
    }

    /** Les valeurs des numéraux au carnet (côté LuxKeyb, pour Zuelwuert) : toujours vide ici. */
    @Synchronized
    fun nombres(context: Context): Set<Int> {
        charger(context)
        return cartes.mapNotNullTo(HashSet()) { it.nombre }
    }

    /** Les jeux dont au moins une carte est au carnet, dans l'ordre du hub. */
    @Synchronized
    fun jeuxRepresentes(context: Context): List<JeuCarte> {
        charger(context)
        val vus = cartes.flatMapTo(HashSet()) { it.jeux }
        return JeuCarte.JEUX.filter { it in vus }
    }

    /**
     * Donne une échéance aux cartes qu'aucune session n'a encore planifiées,
     * en les étalant sur les jours suivants.
     *
     * Appelée à l'ouverture de la révision, donc aussi bien pour la reprise
     * d'un carnet existant que pour les cartes gagnées depuis la dernière
     * session : dans les deux cas le problème est le même, un paquet de cartes
     * qui deviendraient toutes dues le même jour. Voir
     * [Sonje.echeanceDEtalement].
     *
     * Retourne le nombre de cartes planifiées, zéro si rien n'a bougé (le cas
     * courant, qui n'écrit alors pas les préférences).
     */
    @Synchronized
    fun planifier(context: Context, aujourdHui: Int = Sonje.aujourdHui()): Int {
        charger(context)
        var position = 0
        cartes.forEachIndexed { i, c ->
            if (c.jourEcheance == Sonje.JAMAIS_PLANIFIEE) {
                cartes[i] = c.copy(
                    jourEcheance = Sonje.echeanceDEtalement(aujourdHui, position)
                )
                position++
            }
        }
        if (position > 0) enregistrer(context)
        return position
    }

    /** La file de la prochaine session : au plus [Sonje.PLAFOND_SESSION] cartes. */
    @Synchronized
    fun file(context: Context, aujourdHui: Int = Sonje.aujourdHui()): List<CarteMot> {
        charger(context)
        return Sonje.file(cartes, aujourdHui)
    }

    /**
     * Combien de cartes la prochaine session proposerait.
     *
     * C'est la taille de la file, donc un nombre **plafonné** : la bannière
     * annonce ce que la session contient, jamais l'arriéré. Se lit dans les
     * préférences seules, sans toucher aux actifs, ce que la bannière exige.
     */
    @Synchronized
    fun aRevoir(context: Context, aujourdHui: Int = Sonje.aujourdHui()): Int =
        file(context, aujourdHui).size

    /**
     * Enregistre le résultat d'une carte révisée.
     *
     * [reussi] à faux ramène la carte en boîte 0 ; la session, elle, se charge
     * de la repasser avant la fin, sans quoi on quitterait sur un échec jamais
     * rejoué.
     */
    @Synchronized
    fun noter(
        context: Context,
        forme: String,
        verdict: Verdict,
        aujourdHui: Int = Sonje.aujourdHui()
    ) {
        charger(context)
        val index = parForme[forme] ?: return
        val c = cartes[index]
        val boite = Sonje.apresVerdict(c.boite, verdict)
        cartes[index] = c.copy(
            boite = boite,
            jourEcheance = Sonje.echeance(aujourdHui, boite)
        )
        // Le chemin de la carte, pour sa courbe : voir [HistoriqueRevision],
        // rangé à part parce qu'il ne voyage pas avec le carnet.
        HistoriqueRevision.noter(context, forme, HistoriqueRevision.Pas(aujourdHui, c.boite, boite))
        enregistrer(context)
    }

    /**
     * Rareté d'une carte, lue sur le rang de fréquence de sa forme.
     *
     * Les rangs sont chargés à la première demande et remis en cache tant que
     * le carnet ne grandit pas — ouvrir le carnet ne relit donc l'actif qu'une
     * fois.
     */
    @Synchronized
    fun rarete(context: Context, carte: CarteMot): Rarete =
        Rarete.pourRang(rang(context, carte.forme))

    /**
     * Les paliers que le carnet possède déjà, sans compter les formes [sauf] :
     * celles que la pochette en cours vient d'y verser. C'est ce qui dit si
     * une rare est la **première** (voir [Booster.premieres]).
     */
    @Synchronized
    fun paliersPossedes(context: Context, sauf: Set<String>): Set<Rarete> {
        assurerRangs(context)
        return cartes.filter { it.forme !in sauf }.mapTo(HashSet()) { rarete(context, it) }
    }

    /**
     * Le rang de fréquence d'une forme, **qu'elle soit au carnet ou non**.
     *
     * La table `rangs` ne contient que les mots possédés ([assurerRangs] ne
     * lit que ceux-là), et un rang inconnu compte comme très rare
     * ([Rarete.pourRang]). Trois écrans en souffraient, trouvés le
     * 2026-12-19 en voulant montrer le mot du jour comme une carte :
     *
     * - la **pochette du mot du jour** sortait toujours en très rare, halo
     *   violet compris, puisque le mot tiré n'est presque jamais au carnet ;
     * - « CE MOT ET VOUS », dans la fiche du Dictionnaire, taisait sa ligne
     *   « dans le corpus » pour tout mot non possédé, c'est-à-dire presque
     *   tous : la ligne est sous un `rang != null` ;
     * - et la carte du mot du jour aurait été dorée tous les jours.
     *
     * Les formes hors carnet sont donc lues dans le dictionnaire et gardées
     * à part, dans [rangsHorsCarnet], qui n'est jamais vidé par un ajout de
     * carte : le rang d'un mot ne dépend pas de qui le possède.
     */
    @Synchronized
    fun rang(context: Context, forme: String): Int? {
        assurerRangs(context)
        rangs[forme]?.let { return it }
        rangsHorsCarnet[forme]?.let { return it.takeIf { r -> r >= 0 } }
        // Rendu négatif plutôt qu'absent : une forme absente du dictionnaire
        // ne doit pas relire l'actif à chaque appel. **Le rang 0 est un vrai
        // rang** : c'est le mot le plus fréquent du corpus, « ka ». Un
        // sentinelle à `> 0` le perdait, et « ka » ressortait très rare.
        val lu = lireRangs(context, setOf(forme)).rangs[forme] ?: -1
        rangsHorsCarnet[forme] = lu
        return lu.takeIf { it >= 0 }
    }

    /** Voir [rang] : les rangs de formes qui ne sont pas des cartes. */
    private val rangsHorsCarnet = HashMap<String, Int>()

    /**
     * Les rangs de formes **quelconques**, lus dans le dictionnaire.
     *
     * Ne passe surtout pas par [rang] : la table `rangs` ne contient que les
     * mots que le carnet possède déjà ([assurerRangs] ne lit que ceux-là).
     * Interrogée sur les 391 mots de Mokwaré, elle rendait `null` pour les
     * 384 qui ne sont pas encore des cartes, et [Rarete.pourRang] compte un
     * rang inconnu comme très rare : la fiche du jeu affichait « 98 % de très
     * rares » et une garantie fausse. Vu sur l'A21s le 2026-12-19.
     */
    fun rangsDe(context: Context, formes: Set<String>): Map<String, Int> =
        lireRangs(context, formes).rangs

    /**
     * Retire une carte du carnet : elle a été cédée à un autre téléphone.
     *
     * Le carnet ne faisait que grandir ; la cession, décidée par le
     * propriétaire le 2026-10-10, est la seule façon d'en sortir. Les numéros
     * des autres cartes ne bougent pas, puisqu'ils sont stockés. Voir
     * `CESSION-CARTES.md`. Rend vrai si la carte était là.
     */
    @Synchronized
    fun retirer(context: Context, forme: String): Boolean {
        charger(context)
        val index = parForme[forme] ?: return false
        cartes.removeAt(index)
        parForme = HashMap<String, Int>().apply {
            cartes.forEachIndexed { i, c -> put(c.forme, i) }
        }
        // Le cache des rangs se reconnaît à la taille du carnet : un retrait
        // suivi d'un gain la rendrait identique pour un autre jeu de formes.
        rangsPour = -1
        // Une carte cédée puis regagnée repart de zéro, courbe comprise.
        HistoriqueRevision.oublier(context, forme)
        enregistrer(context)
        return true
    }

    /** Remet le carnet à zéro. N'existe que pour les tests et le débogage. */
    @Synchronized
    fun vider(context: Context) {
        cartes = ArrayList()
        parForme = HashMap()
        rangs = emptyMap()
        rangsPour = -1
        charge = true
        prefs(context).edit().remove(CLE_CARTES).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * Le lieu que montre [carte] : celui qu'elle avait chez le donneur si elle
     * a été reçue, sinon celui de son mot, sur trente lieux si elle a été
     * gagnée avant la bascule, sur trente-deux, quarante puis quarante-huit après.
     */
    fun lieuDe(carte: CarteMot): Lieu =
        carte.lieuRecu?.let { Lieu.values().getOrNull(it) } ?: Lieu.pour(
            carte.forme, carte.premiereFois, bascule, basculeAntan, basculeScenes, basculeCrabe)

    private fun enregistrer(context: Context) {
        val tableau = JSONArray()
        cartes.forEach {
            val o = JSONObject()
                .put("m", it.forme)
                .put("d", it.premiereFois)
                .put("n", it.rencontres)
                .put("g", it.jeux.joinToString(",") { j -> j.id })
                .put("k", it.numero)
            it.nombre?.let { v -> o.put("v", v) }
            // La révision n'écrit que ces deux entiers, et c'est ce qui tient
            // la promesse de [PreuveDeFrappe] : une échéance repoussée parce
            // que le mot a été écrit au clavier est indiscernable d'une
            // échéance repoussée par une carte réussie. Aucun compteur de
            // frappe n'entre dans un domaine sauvegardé.
            if (it.boite != 0) o.put("b", it.boite)
            if (it.jourEcheance != Sonje.JAMAIS_PLANIFIEE) o.put("j", it.jourEcheance)
            it.lieuRecu?.let { l -> o.put("l", l) }
            tableau.put(o)
        }
        prefs(context).edit().putString(CLE_CARTES, tableau.toString()).apply()
    }

    /**
     * Lit les rangs et répare au passage la casse des cartes versées en
     * minuscules (voir [suspectesDeCasse]). Lit le dictionnaire : **hors du fil principal**, avant de
     * lister les cartes, pour que l'écran montre déjà le carnet réparé.
     */
    @Synchronized
    fun preparer(context: Context) = assurerRangs(context)

    private fun assurerRangs(context: Context) {
        charger(context)
        if (rangsPour == cartes.size) return
        if (cartes.isEmpty()) {
            rangsPour = 0
            rangs = emptyMap()
            return
        }
        val formes = cartes.filter { it.nombre == null }.mapTo(HashSet()) { it.forme }
        val lecture = lireRangs(context, formes, suspectesDeCasse(cartes))
        if (lecture.canoniques.isNotEmpty()) {
            val reparees = fusionnerCasse(cartes) { lecture.canoniques[it] }
            if (reparees.size != cartes.size || reparees.zip(cartes).any { (a, b) -> a.forme != b.forme }) {
                Log.d(TAG, "Casse réparée : ${cartes.size} → ${reparees.size} cartes")
                cartes = ArrayList(reparees)
                parForme = HashMap<String, Int>().apply {
                    cartes.forEachIndexed { i, c -> put(c.forme, i) }
                }
                enregistrer(context)
            }
        }
        rangsPour = cartes.size
        rangs = lecture.rangs
    }

    /**
     * Les cartes versées en minuscules alors que le dictionnaire écrit le mot
     * autrement.
     *
     * Côté LuxKeyb, Wuertriet versait « affer » là où les autres jeux versent
     * « Affer » : deux cartes pour un mot, la seconde sans rang. Le dictionnaire
     * kréyòl est tout en minuscules, si bien qu'aucune forme ne se répare ici
     * en pratique ; la réparation est gardée telle quelle pour suivre le code
     * partagé avec LuxKeyb, et parce qu'elle ne coûte rien (le même balayage
     * lit les rangs). Ce ne sont que des suspectes, et seul le dictionnaire
     * peut trancher : voir [fusionnerCasse].
     */
    internal fun suspectesDeCasse(cartes: List<CarteMot>): Set<String> =
        cartes.filter { c ->
            c.nombre == null && c.forme == c.forme.lowercase() &&
                (JeuCarte.MO_AN_KARENAJ in c.jeux || JeuCarte.CADEAU in c.jeux)
        }.mapTo(HashSet()) { it.forme }

    /**
     * Rend à leur forme du dictionnaire les cartes versées en minuscules, en
     * fusionnant celles qui existaient déjà sous cette forme.
     *
     * [canonique] donne, pour une forme absente telle quelle du dictionnaire,
     * celle qui y figure (« affer » → « Affer »), et `null` pour toute autre :
     * un vrai mot en minuscules (« froen » à côté de « Froen ») n'est jamais
     * touché.
     *
     * La carte fusionnée garde la place et le numéro de la plus ancienne, la
     * première rencontre, la somme des rencontres, les jeux des deux dans
     * l'ordre où ils l'ont donnée, et la révision la plus avancée : un joueur
     * ne doit rien perdre de ce qu'il a fait sur l'une ou l'autre.
     */
    internal fun fusionnerCasse(
        cartes: List<CarteMot>,
        canonique: (String) -> String?
    ): List<CarteMot> {
        val renommees = cartes.map { c ->
            if (c.nombre != null) c else canonique(c.forme)?.let { c.copy(forme = it) } ?: c
        }
        val parForme = LinkedHashMap<String, CarteMot>()
        renommees.sortedBy { it.numero }.forEach { c ->
            parForme[c.forme] = parForme[c.forme]?.let { ancienne ->
                val avancee = if (c.boite > ancienne.boite) c else ancienne
                ancienne.copy(
                    premiereFois = minOf(ancienne.premiereFois, c.premiereFois),
                    rencontres = ancienne.rencontres + c.rencontres,
                    jeux = LinkedHashSet(ancienne.jeux).apply { addAll(c.jeux) },
                    nombre = ancienne.nombre ?: c.nombre,
                    boite = avancee.boite,
                    jourEcheance = avancee.jourEcheance
                )
            } ?: c
        }
        // L'ordre de capture d'origine, celui de la liste stockée.
        val gardees = parForme.values.associateBy { it.numero }
        return renommees.mapNotNull { c -> gardees[c.numero]?.takeIf { it.forme == c.forme } }
    }

    private class LectureDico(val rangs: Map<String, Int>, val canoniques: Map<String, String>)

    /**
     * Le rang de chaque forme demandée dans `creole_dict.json`.
     *
     * L'actif est un tableau de paires `[["ka", 1800], ["an", 1388], …]`
     * trié par fréquence décroissante : le rang est la position, et il suffit
     * de compter les ouvertures de paire en relevant la chaîne de tête. On
     * balaye donc le texte une fois, sans construire le moindre objet JSON —
     * voir la note de classe. Les formes du dictionnaire ne contiennent ni
     * guillemet ni contre-oblique, la lecture est donc sûre telle quelle.
     *
     * Le même balayage relève la forme du dictionnaire des [suspectes] de
     * [suspectesDeCasse] qu'il ne connaît pas telles quelles, avec son rang :
     * la réparation ne coûte donc aucune lecture de plus.
     */
    private fun lireRangs(
        context: Context,
        formes: Set<String>,
        suspectes: Set<String> = emptySet()
    ): LectureDico {
        if (formes.isEmpty()) return LectureDico(emptyMap(), emptyMap())
        return try {
            val texte = BufferedReader(
                InputStreamReader(context.assets.open(ASSET_DICO))
            ).use { it.readText() }

            val trouves = HashMap<String, Int>(formes.size)
            val enMajuscule = HashMap<String, String>()
            var i = 0
            var rang = 0
            val n = texte.length
            while (i < n && (suspectes.isNotEmpty() || trouves.size < formes.size)) {
                // Début d'une paire : le premier guillemet qui suit un '['.
                val crochet = texte.indexOf('[', i)
                if (crochet < 0) break
                val ouvre = texte.indexOf('"', crochet)
                if (ouvre < 0) break
                val ferme = texte.indexOf('"', ouvre + 1)
                if (ferme < 0) break
                val forme = texte.substring(ouvre + 1, ferme)
                if (forme in formes) trouves[forme] = rang
                if (suspectes.isNotEmpty()) {
                    val minuscule = forme.lowercase()
                    // La plus fréquente l'emporte : le tableau est trié.
                    if (minuscule != forme && minuscule in suspectes && minuscule !in enMajuscule) {
                        enMajuscule[minuscule] = forme
                        trouves.putIfAbsent(forme, rang)
                    }
                }
                rang++
                i = ferme + 1
            }
            // Une suspecte que le dictionnaire connaît telle quelle est un vrai mot.
            val canoniques = enMajuscule.filterKeys { it !in trouves }
            LectureDico(trouves, canoniques)
        } catch (e: Exception) {
            // Sans rangs, tout est « commun » : le carnet reste consultable,
            // il perd seulement sa hiérarchie.
            Log.e(TAG, "Rangs illisibles: ${e.message}", e)
            LectureDico(emptyMap(), emptyMap())
        }
    }
}

/**
 * Une carte du carnet.
 *
 * [numero] est l'ordre de capture, celui qu'affiche le pied de carte : la
 * collection se raconte dans l'ordre où on l'a faite, pas dans celui du
 * dictionnaire. [jeux] garde les jeux où la carte a été gagnée, dans l'ordre
 * où ils l'ont donnée : le premier est celui qui l'a fait entrer au carnet.
 */
data class CarteMot(
    val forme: String,
    val premiereFois: Long,
    val rencontres: Int,
    val numero: Int,
    val jeux: Set<JeuCarte> = setOf(JeuCarte.MOKWARE),
    /**
     * La valeur d'un numéral, côté LuxKeyb (jeu Zuelwuert). Toujours `null` ici :
     * le kréyòl n'a pas de jeu de nombres. Gardé pour que le code partagé avec
     * LuxKeyb (séries, fusion des doublons) reste le même des deux côtés.
     */
    val nombre: Int? = null,
    val boite: Int = 0,
    val jourEcheance: Int = Sonje.JAMAIS_PLANIFIEE,
    /** Le lieu ([Lieu.ordinal]) d'une carte reçue, tel qu'il était chez le donneur ; `null` sinon. */
    val lieuRecu: Int? = null
) {
    /** Le jeu qui a fait entrer la carte au carnet. */
    val origine: JeuCarte get() = jeux.firstOrNull() ?: JeuCarte.MOKWARE

    /** La carte a franchi toutes les boîtes : elle ne revient plus. */
    val acquise: Boolean get() = boite >= Sonje.BOITE_ACQUISE
}

/**
 * Les quatre paliers de rareté, lus sur le rang de fréquence.
 *
 * Les seuils sont **mesurés sur le vivier créole, jamais transposés**. Le
 * dictionnaire luxembourgeois compte 38 442 formes et pose ses paliers à
 * 3 000 / 6 500 / 9 000 ; le dictionnaire kréyòl en compte 5 296, et y
 * recopier ces nombres rendrait toutes les cartes communes.
 *
 * Le vivier du carnet est ce que [Carnet.ajouter] accepte, c'est-à-dire les
 * **622 formes glosées** du dictionnaire (voir sa note : une carte muette
 * n'est pas une carte). Sur ce vivier, 800 / 2 000 / 3 500 donnent
 * 42 / 28 / 20 / 10 % — la courbe d'un jeu de cartes, où le commun domine et
 * où la dernière catégorie se mérite. Le carnet luxembourgeois obtient
 * 37 / 34 / 20 / 8 % avec les siens.
 *
 * Deux conséquences mesurées, à connaître avant de toucher aux seuils :
 *
 * - **Fraz a twou ne donne jamais de carte rare, et c'est structurel.** Ses
 *   réponses sont choisies dans une bande de fréquence (5 ≤ freq ≤ 150), donc
 *   aucune ne dépasse le rang 1 800 : de ses 138 réponses encartables, 97 %
 *   sont communes et le reste peu commun. Le jeu qui fait le plus travailler
 *   la langue est celui qui donne les cartes les plus modestes.
 * - **Mokwaré est le pourvoyeur de rares** (49 / 27 / 15 / 9 % sur ses 391
 *   formes), parce que ses grilles tirent dans tout ce qui est glosé et
 *   écrivable au pavé.
 *
 * Un rang inconnu (forme absente du dictionnaire de fréquences) est traité
 * comme le plus rare : c'est la lecture juste, une forme que le corpus ne
 * connaît pas est plus rare que tout ce qu'il connaît.
 */
enum class Rarete(
    @StringRes val libelle: Int,
    val symbole: String,
    val couleur: Int,
    /** « 5 très rares » : la légende du compte en tête du carnet. */
    @PluralsRes val compte: Int
) {
    COMMUN(R.string.rarete_commun, "●", 0xFF78909C.toInt(), R.plurals.rarete_compte_commun),
    PEU_COMMUN(R.string.rarete_peu_commun, "◆", 0xFF43A047.toInt(), R.plurals.rarete_compte_peu_commun),
    RARE(R.string.rarete_rare, "★", 0xFF1E88E5.toInt(), R.plurals.rarete_compte_rare),
    TRES_RARE(R.string.rarete_tres_rare, "✦", 0xFF8E24AA.toInt(), R.plurals.rarete_compte_tres_rare);

    /**
     * Le symbole, répété autant de fois que le palier est haut.
     *
     * La couleur seule ne suffit pas à séparer les paliers : le vert de
     * *Peu commun* et le bleu-gris de *Commun* se confondent en deutéranopie,
     * et une vignette de 160 dp ne laisse pas la place à un libellé. Compter
     * des symboles, en revanche, se fait sans couleur — c'est la convention
     * de tous les jeux de cartes, et elle ne coûte que trois caractères.
     */
    val insigne: String get() = symbole.repeat(ordinal + 1)

    /**
     * Le palier a-t-il droit aux marques réservées aux cartes rares ?
     *
     * Un seul endroit décide, parce que ces marques — le coin, le double
     * filet, le halo, l'éclat — doivent toutes apparaître au même palier :
     * une carte qui gagne le coin mais pas le halo se lit comme un bug.
     */
    val distinguee: Boolean get() = this == RARE || this == TRES_RARE

    companion object {
        const val SEUIL_COMMUN = 800
        const val SEUIL_PEU_COMMUN = 2000
        const val SEUIL_RARE = 3500

        /**
         * L'intensité de la gemme d'un mot, de 0 (fréquent) à 1 (rare).
         *
         * Le palier est discret, quatre valeurs, alors que le rang est
         * continu : le plus haut palier va du 3 500ᵉ mot aux hors-corpus, et
         * seul le petit numéro du bas de carte distingue le 3 500ᵉ du 5 000ᵉ.
         * La gemme comble ce trou sans rien inventer : la teinte reste celle
         * du champ du mot, et seuls la saturation et l'éclat suivent le rang.
         *
         * La courbe est **monotone à travers les paliers** : un mot à 3 499
         * n'est jamais plus vif qu'un mot à 3 500, sinon la gemme
         * contredirait le métal. Elle est affine par morceaux, avec un nœud à
         * chaque seuil, donc un palier occupe toujours la même plage de
         * vivacité. Le dernier nœud est la taille du dictionnaire livré :
         * au-delà, et hors corpus, la gemme est à son maximum.
         */
        fun intensitePourRang(rang: Int?): Float {
            if (rang == null) return 1f
            for (i in 1 until NOEUDS_RANG.size) {
                if (rang < NOEUDS_RANG[i]) {
                    val t = (rang - NOEUDS_RANG[i - 1]).toFloat() /
                            (NOEUDS_RANG[i] - NOEUDS_RANG[i - 1])
                    return NOEUDS_INTENSITE[i - 1] +
                            t * (NOEUDS_INTENSITE[i] - NOEUDS_INTENSITE[i - 1])
                }
            }
            return 1f
        }

        private val NOEUDS_RANG =
            intArrayOf(0, SEUIL_COMMUN, SEUIL_PEU_COMMUN, SEUIL_RARE, 5_300)
        private val NOEUDS_INTENSITE = floatArrayOf(0f, 0.30f, 0.55f, 0.75f, 1f)

        fun pourRang(rang: Int?): Rarete = when {
            rang == null -> TRES_RARE
            rang < SEUIL_COMMUN -> COMMUN
            rang < SEUIL_PEU_COMMUN -> PEU_COMMUN
            rang < SEUIL_RARE -> RARE
            else -> TRES_RARE
        }
    }
}

/**
 * Une couleur ramenée vers le blanc.
 *
 * Les dégradés du carnet — le dos d'une carte, le cadre d'une très rare, le
 * halo qui la précède — se fabriquent tous à partir d'une seule couleur, celle
 * du jeu ou celle du palier. Les deux fonctions ci-dessous sont ce qui en tire
 * une famille : la même teinte, une fois levée, une fois posée.
 */
internal fun eclaircir(couleur: Int, part: Float): Int = Color.rgb(
    (Color.red(couleur) + (255 - Color.red(couleur)) * part).toInt(),
    (Color.green(couleur) + (255 - Color.green(couleur)) * part).toInt(),
    (Color.blue(couleur) + (255 - Color.blue(couleur)) * part).toInt()
)

/** Une couleur ramenée vers le noir. Voir [eclaircir]. */
internal fun assombrir(couleur: Int, part: Float): Int = Color.rgb(
    (Color.red(couleur) * (1 - part)).toInt(),
    (Color.green(couleur) * (1 - part)).toInt(),
    (Color.blue(couleur) * (1 - part)).toInt()
)
