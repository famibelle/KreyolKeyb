package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom

/**
 * Céder une carte de la main à la main, par un code QR, **définitivement**.
 *
 * **Depuis la 27.15.0, un seul code** (version 4, « au porteur »). Le donneur
 * ouvre sa carte, touche « Céder » : elle quitte son carnet à cet instant, et
 * un code s'affiche pour cinq minutes, avec son compte à rebours. Le receveur
 * touche « Recevoir », son appareil photo s'ouvre, il scanne, la carte entre.
 * Un geste, un code, un scan.
 *
 * **Ce que ce choix coûte, et qui l'a fait.** Le second code était la seule
 * preuve de réception : une remise ne s'ouvrait que sur le téléphone qui avait
 * fait la demande, donc trois téléphones qui scannaient la même remise ne
 * faisaient qu'une carte. Un code au porteur n'a pas ce retour : deux
 * téléphones qui le scannent dans la fenêtre font deux cartes. Le propriétaire
 * a tranché pour le geste, la fenêtre de cinq minutes étant ce qui borne le
 * risque. Ce qui ne bouge pas : la carte part **avant** d'arriver, donc elle
 * n'est jamais chez le donneur et chez un receveur à la fois.
 *
 * **L'ancien protocole reste lisible**, et les deux côtés savent y retomber,
 * sans quoi aucune carte ne passerait plus vers un téléphone pas encore à
 * jour : le donneur par « L'autre téléphone n'a pas la mise à jour », le
 * receveur par l'écran qui s'affiche quand son scan n'a rien donné. Il est
 * décrit ci-dessous et dans `CESSION-CARTES.md`.
 *
 * ---
 *
 * L'ancien protocole, deux codes QR :
 *
 * Celui qui reçoit commence : il affiche une **demande**, qui porte un jeton
 * tiré au hasard sur son téléphone. Le donneur la scanne ; la carte quitte
 * aussitôt son carnet, et il affiche une **remise** liée à ce jeton. Le
 * receveur la scanne et la carte entre dans le sien. Rien ne passe par
 * Internet.
 *
 * L'ordre est tout l'enjeu. La version 1 (35.0.x) faisait l'inverse : la carte
 * entrait chez le receveur avant de quitter le donneur, qui devait encore
 * scanner une confirmation. Un donneur qui partait avant gardait sa carte, et
 * une même offre scannée par trois téléphones en donnait trois. Ici la carte
 * part d'abord, et la remise ne s'ouvre que sur le téléphone qui a fait la
 * demande. Le prix est inverse : une remise jamais scannée est une carte
 * perdue, pas doublée. C'est pourquoi le donneur la garde, hors de son carnet,
 * jusqu'à ce qu'il dise qu'elle est arrivée ([remisesEnAttente]). Voir
 * `CESSION-CARTES.md` à la racine du dépôt.
 *
 * La partie texte ([demande], [lireDemande], [remise], [lireRemise],
 * [estAncienneVersion]) n'a pas de `Context`, pour être testée sur la JVM.
 */
object Cession {

    /**
     * Propre à ce clavier : le code d'une carte luxembourgeoise ne doit pas
     * se lire ici comme une carte kréyòl, ni l'inverse. Le format est celui de
     * LuxKeyb (v23.0.0, repris de LuxKeyb 36.0.0), préfixe à part.
     */
    private const val PREFIXE = "KREYOLKEYB"
    private const val VERSION = "2"

    /**
     * La version 3 fait voyager le lieu de la carte (voir [Carnet.lieuDe]) :
     * une carte reçue garde le paysage qu'elle avait chez le donneur. Le
     * receveur l'annonce par sa demande, et le donneur répond dans la version
     * de la demande : à un téléphone resté en version 2, une remise qu'il sait
     * lire. Un donneur resté en version 2 ne lit pas une demande en version 3
     * et le dit : sa carte ne part pas, rien ne se perd.
     */
    private const val VERSION_LIEU = "3"

    /**
     * Le code au porteur : il ne nomme aucun destinataire, donc il n'y a plus
     * de jeton à demander. Son jeton est tiré par le **donneur**, et ne sert
     * plus qu'à ce qu'un même code n'entre pas deux fois dans le même carnet.
     */
    private const val VERSION_PORTEUR = "4"

    /**
     * Un code au porteur vaut cinq minutes.
     *
     * C'est la seule chose qui borne la copie : passé ce délai le receveur
     * refuse, et le donneur en montre un nouveau. Assez long pour chercher le
     * carnet de l'autre et viser, assez court pour qu'un code photographié
     * dans la journée ne vaille plus rien. Le refus ne perd aucune carte : la
     * carte attend sous « À remettre », et son code se refait.
     */
    const val VIE_PORTEUR_S = 300L

    /** Une demande attend une semaine : assez pour une remise faite plus tard dans la journée. */
    const val VIE_DEMANDE_S = 7 * 24 * 3600L

    /** Une remise jamais confirmée reste trente jours sous « À remettre », puis s'oublie. */
    const val VIE_REMISE_S = 30 * 24 * 3600L

    /** Une remise ; [lieu] est le [Lieu.ordinal] de la carte, `null` pour une remise en version 2. */
    data class Remise(val jeton: String, val forme: String, val nombre: Int?, val depuis: Long = 0L, val lieu: Int? = null)

    /** Une demande lue : son jeton, et si le receveur sait recevoir le lieu de la carte. */
    data class Demande(val jeton: String, val avecLieu: Boolean) {
        /**
         * Le lieu à écrire dans la remise, ou `null` pour une remise sans
         * lieu, que tous savent lire. Une version d'avant le train de la canne
         * refuserait un lieu qu'elle ne connaît pas, et la carte avec : on ne
         * le lui envoie pas.
         */
        fun lieuPour(lieu: Lieu): Int? = lieu.ordinal.takeIf {
            avecLieu && (it < LIEUX_V3 || jeton.startsWith(MARQUE_SCENES) || it < LIEUX_ANTAN && jeton.startsWith(MARQUE_ANTAN))
        }
    }

    /** Les lieux que lit un téléphone qui a la version 3 du code, mais pas encore le train de la canne. */
    private const val LIEUX_V3 = 32

    /** Et ceux que lit un téléphone qui a le train de la canne, mais pas encore le départ pour la pêche. */
    private const val LIEUX_ANTAN = 40

    /**
     * Le début du jeton d'un receveur qui connaît les quarante lieux. Le
     * dire par une version 4 aurait rendu sa demande illisible pour les
     * téléphones pas encore à jour ; un jeton, eux, ils le recopient.
     */
    private const val MARQUE_ANTAN = "3333"

    /** Le même, pour les quarante-huit. Il commence par [MARQUE_ANTAN], que lisent les versions d'avant. */
    private const val MARQUE_SCENES = MARQUE_ANTAN + "4444"

    private val alea = SecureRandom()

    fun nouveauJeton(): String = buildString {
        append(MARQUE_SCENES)
        repeat(4) { append("%02x".format(alea.nextInt(256))) }
    }

    // ------------------------------------------------- le code au porteur

    /**
     * Le texte d'un code au porteur. Le lieu y est toujours écrit : ce code
     * n'est lu que par une version qui connaît les quarante lieux, celle qui
     * sait le lire. Un lieu trop récent pour elle est oublié, la carte passe. La forme vient en dernier, elle peut contenir « : ».
     */
    fun porteur(r: Remise): String = listOf(
        PREFIXE, "P", VERSION_PORTEUR, r.jeton, r.depuis.toString(),
        r.nombre?.toString() ?: "", (r.lieu ?: -1).toString(), r.forme
    ).joinToString(":")

    /** Un code au porteur, ou `null`. [Remise.depuis] y porte l'instant de sa fabrication. */
    fun lirePorteur(texte: String): Remise? {
        val t = texte.trim()
        if (!t.startsWith("$PREFIXE:P:$VERSION_PORTEUR:")) return null
        val parts = t.split(":", limit = 8)
        if (parts.size != 8) return null
        val jeton = parts[3].takeIf { estJeton(it) } ?: return null
        val depuis = parts[4].toLongOrNull() ?: return null
        val nombre = if (parts[5].isEmpty()) null else parts[5].toIntOrNull() ?: return null
        val lieu = parts[6].toIntOrNull()?.takeIf { it in -1..255 } ?: return null
        val forme = parts[7].takeIf { it.isNotBlank() && it.length <= 64 } ?: return null
        // Un lieu qu'une version plus récente a ajouté : la carte passe quand même, sans lui.
        return Remise(jeton, forme, nombre, depuis, lieu.takeIf { it in Lieu.values().indices })
    }

    /**
     * Vrai si le code n'a plus cours. L'écart compte **dans les deux sens** :
     * un code daté du futur vient d'un téléphone dont l'horloge est fausse, et
     * le croire sur parole ouvrirait une fenêtre sans fin.
     */
    fun porteurPerime(r: Remise, maintenant: Long = secondes()): Boolean =
        kotlin.math.abs(maintenant - r.depuis) > VIE_PORTEUR_S

    /** Les secondes qu'il reste à un code, zéro s'il est fini. */
    fun resteAuPorteur(r: Remise, maintenant: Long = secondes()): Long =
        (r.depuis + VIE_PORTEUR_S - maintenant).coerceIn(0L, VIE_PORTEUR_S)

    // ---------------------------------------------------------- les textes

    fun demande(jeton: String): String = listOf(PREFIXE, "D", VERSION_LIEU, jeton).joinToString(":")

    /** Un code de demande, en version 2 ou 3, ou `null`. */
    fun lireDemande(texte: String): Demande? {
        val parts = texte.trim().split(":")
        if (parts.size != 4 || parts[0] != PREFIXE || parts[1] != "D" || parts[2] !in setOf(VERSION, VERSION_LIEU)) return null
        val jeton = parts[3].takeIf { estJeton(it) } ?: return null
        return Demande(jeton, avecLieu = parts[2] == VERSION_LIEU)
    }

    /**
     * Le texte du code de remise, en version 3 si elle porte un lieu, en
     * version 2 sinon. La forme vient en dernier : rien ne l'empêche de
     * contenir « : ».
     */
    fun remise(r: Remise): String =
        if (r.lieu == null) listOf(PREFIXE, "C", VERSION, r.jeton, r.nombre?.toString() ?: "", r.forme).joinToString(":")
        else listOf(PREFIXE, "C", VERSION_LIEU, r.jeton, r.nombre?.toString() ?: "", r.lieu.toString(), r.forme).joinToString(":")

    /** Une remise lue sur un code, en version 2 ou 3, ou `null` si ce n'en est pas une ou si elle est mal formée. */
    fun lireRemise(texte: String): Remise? {
        val t = texte.trim()
        val avecLieu = t.startsWith("$PREFIXE:C:$VERSION_LIEU:")
        val n = if (avecLieu) 7 else 6
        val parts = t.split(":", limit = n)
        if (parts.size != n || parts[0] != PREFIXE || parts[1] != "C" || parts[2] != (if (avecLieu) VERSION_LIEU else VERSION)) return null
        val jeton = parts[3].takeIf { estJeton(it) } ?: return null
        val nombre = if (parts[4].isEmpty()) null else parts[4].toIntOrNull() ?: return null
        val lieu = if (avecLieu) parts[5].toIntOrNull()?.takeIf { it in Lieu.values().indices } ?: return null else null
        val forme = parts[n - 1].takeIf { it.isNotBlank() && it.length <= 64 } ?: return null
        return Remise(jeton, forme, nombre, lieu = lieu)
    }

    /**
     * Vrai pour un code de la version 1 : l'autre téléphone a une version qui
     * échange encore dans l'ancien ordre, et il faut le lui dire plutôt que
     * « ce n'est pas une carte ».
     */
    fun estAncienneVersion(texte: String): Boolean {
        val t = texte.trim()
        return t.startsWith("$PREFIXE:O:1:") || t.startsWith("$PREFIXE:R:1:")
    }

    private fun estJeton(s: String) = s.length == 16 && s.all { it in '0'..'9' || it in 'a'..'f' }

    // ---------------------------------------------------------- le receveur

    private const val PREFS = "carnet_cession"
    private const val CLE_DEMANDES = "demandes"
    private const val CLE_RECUS = "recus"
    private const val CLE_REMISES = "remises"
    /** Assez pour qu'un même code ne s'importe pas deux fois, sans grossir sans fin. */
    private const val MEMOIRE_RECUS = 200
    private const val MEMOIRE_DEMANDES = 20

    /**
     * Une nouvelle demande, notée comme en attente. Les jetons vivent dans
     * leur propre fichier de préférences, hors sauvegarde ; ils ne disent rien
     * d'autre qu'un hasard tiré sur ce téléphone.
     */
    fun nouvelleDemande(context: Context, maintenant: Long = secondes()): String {
        val jeton = nouveauJeton()
        val gardees = (demandesValides(lire(context, CLE_DEMANDES), maintenant) + (jeton to maintenant))
            .takeLast(MEMOIRE_DEMANDES)
        ecrire(context, CLE_DEMANDES, gardees.joinToString(",") { (j, t) -> "$j@$t" })
        return jeton
    }

    /** Vrai si [jeton] est une demande de ce téléphone qui attend encore sa remise. */
    fun demandeEnAttente(context: Context, jeton: String, maintenant: Long = secondes()): Boolean =
        demandesValides(lire(context, CLE_DEMANDES), maintenant).any { it.first == jeton }

    /**
     * Note la remise [jeton] comme reçue : sa demande est close et le même code
     * ne s'importera plus.
     */
    fun noterRecue(context: Context, jeton: String, maintenant: Long = secondes()) {
        val demandes = demandesValides(lire(context, CLE_DEMANDES), maintenant).filter { it.first != jeton }
        ecrire(context, CLE_DEMANDES, demandes.joinToString(",") { (j, t) -> "$j@$t" })
        val recus = lire(context, CLE_RECUS).split(",").filter { it.isNotEmpty() }
        ecrire(context, CLE_RECUS, (recus + jeton).takeLast(MEMOIRE_RECUS).joinToString(","))
    }

    fun dejaRecue(context: Context, jeton: String): Boolean = jeton in lire(context, CLE_RECUS).split(",")

    /** Les demandes stockées sous forme `jeton@seconde`, sans les périmées. */
    internal fun demandesValides(brut: String, maintenant: Long): List<Pair<String, Long>> =
        brut.split(",").mapNotNull { e ->
            val (j, t) = e.split("@").takeIf { it.size == 2 } ?: return@mapNotNull null
            val depuis = t.toLongOrNull() ?: return@mapNotNull null
            if (!estJeton(j) || maintenant - depuis > VIE_DEMANDE_S) null else j to depuis
        }

    // ---------------------------------------------------------- le donneur

    /**
     * Les cartes cédées dont le donneur n'a pas encore dit qu'elles étaient
     * arrivées, les plus anciennes d'abord. Elles ne sont plus dans son carnet ;
     * il garde seulement de quoi remontrer leur code.
     */
    fun remisesEnAttente(context: Context, maintenant: Long = secondes()): List<Remise> =
        remisesValides(lire(context, CLE_REMISES), maintenant)

    fun ajouterRemise(context: Context, r: Remise) {
        val toutes = remisesEnAttente(context, r.depuis).filter { it.jeton != r.jeton } + r
        ecrire(context, CLE_REMISES, encoderRemises(toutes))
    }

    /**
     * Un nouveau code pour une carte déjà sortie : nouveau jeton, nouvel
     * instant, même carte. L'ancien code reste lisible le temps qu'il lui
     * restait, ce qui est sans effet : les deux mènent à la même carte, et un
     * carnet qui la reçoit deux fois en fait un doublon, comme un cadeau reçu
     * deux fois.
     */
    fun rafraichirPorteur(context: Context, r: Remise, maintenant: Long = secondes()): Remise {
        val neuve = r.copy(jeton = nouveauJeton(), depuis = maintenant)
        oublierRemise(context, r.jeton)
        ajouterRemise(context, neuve)
        return neuve
    }

    fun oublierRemise(context: Context, jeton: String) {
        ecrire(context, CLE_REMISES, encoderRemises(remisesEnAttente(context).filter { it.jeton != jeton }))
    }

    internal fun encoderRemises(remises: List<Remise>): String = JSONArray().apply {
        remises.forEach { r ->
            put(JSONObject().put("j", r.jeton).put("m", r.forme).put("t", r.depuis).apply {
                r.nombre?.let { put("v", it) }
                r.lieu?.let { put("l", it) }
            })
        }
    }.toString()

    internal fun remisesValides(brut: String, maintenant: Long): List<Remise> = try {
        val t = JSONArray(brut.ifEmpty { "[]" })
        (0 until t.length()).mapNotNull { i ->
            val o = t.getJSONObject(i)
            val r = Remise(
                o.optString("j"), o.optString("m"),
                if (o.has("v")) o.optInt("v") else null, o.optLong("t"),
                if (o.has("l")) o.optInt("l") else null
            )
            r.takeIf { estJeton(it.jeton) && it.forme.isNotEmpty() && maintenant - it.depuis <= VIE_REMISE_S }
        }
    } catch (e: Exception) {
        emptyList()
    }

    internal fun secondes() = System.currentTimeMillis() / 1000

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun lire(context: Context, cle: String) = prefs(context).getString(cle, "").orEmpty()
    private fun ecrire(context: Context, cle: String, valeur: String) {
        // commit et non apply : la carte vient de quitter le carnet, sa remise
        // doit être sur le disque avant qu'on montre quoi que ce soit.
        prefs(context).edit().putString(cle, valeur).commit()
    }

    // ---------------------------------------------------------- le dessin

    /** Le code QR de [texte], en noir sur blanc, [cote] pixels de côté. */
    fun codeQR(texte: String, cote: Int): Bitmap {
        val matrice = QRCodeWriter().encode(
            texte, BarcodeFormat.QR_CODE, cote, cote,
            mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
        )
        val pixels = IntArray(matrice.width * matrice.height) { i ->
            if (matrice.get(i % matrice.width, i / matrice.width)) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, matrice.width, matrice.height, Bitmap.Config.ARGB_8888)
    }
}
