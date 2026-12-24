package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.util.Log
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.gamification.MotDuJour
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

/**
 * La carte de plus, glissée au fond de la pochette d'une partie gagnée.
 *
 * Portée de LuxKeyb 75.2.0, où le propriétaire a relevé le défaut le
 * 2026-12-22 : la pochette ne contient **que les mots que le jeu vient de
 * montrer**. Tout l'appareil de la récompense — le sachet scellé qu'on
 * déchire, le dos qui s'allume avant une rare, le carillon du palier — est
 * donc dépensé sur un contenu connu d'avance. Le pire cas est la grille
 * rejouée : aucune carte neuve, et la cérémonie se déroule pour rien.
 *
 * Une carte, une seule, la dernière du paquet, sur un mot que la manche n'a
 * pas montré. Elle ne s'ajoute qu'à une pochette qui contient déjà quelque
 * chose : un paquet vide reste vide, sinon la surprise devient le lot de
 * consolation de qui n'a rien trouvé.
 *
 * **Trois choses portent le reste.**
 *
 * - **Une cascade de réserves, pas un tirage dans le tas.** D'abord un mot
 *   voisin d'un des mots gagnés, c'est-à-dire du même domaine : la surprise a
 *   une raison, elle enseigne, et qui enchaîne les manches récolte le
 *   voisinage de ce qu'il travaille. Ces voisins sont le champ `v` de la
 *   table Chalviraj, livré depuis la 26.2.0 et déjà affiché au bas d'une
 *   fiche : 1 123 mots en portent. À défaut, les bandes de fréquence du mot
 *   du jour ([MotDuJour.tirer]), qui donnent trois mots lisibles sur quatre.
 * - **La rareté ne se tire pas.** Elle reste le rang du mot au corpus. Le
 *   hasard ne choisit que le mot dans une réserve, jamais son palier :
 *   choisir une bande au sort serait tirer une rareté.
 * - **Elle a sa provenance à elle** ([JeuCarte.SURPRISE]), et non celle du
 *   jeu : la fiche d'un jeu compte les mots qu'il peut faire gagner, et y
 *   verser un mot venu d'ailleurs rendrait ce compte faux. Pas
 *   [JeuCarte.CADEAU] non plus, qui veut déjà dire « reçue de quelqu'un ».
 *
 * **La réserve des séries commencées n'est pas portée.** Chez eux, la
 * deuxième réserve est le mot qui manque à une page de thème déjà entamée
 * (« Famille », « Météo »). Nos séries sont celles des paysages, des meubles
 * et des jeux : leur case est une clé de décor que plusieurs mots
 * remplissent, pas un mot. Il n'y a donc rien à y chercher tant qu'aucune
 * série de mots n'existe ici.
 *
 * [choisir] ne dépend pas d'Android et se teste tel quel.
 */
object Surprise {

    private const val TAG = "Surprise"

    private val prechauffee = AtomicBoolean(false)

    /**
     * Charge en fond ce dont [ajouter] aura besoin, dès l'ouverture d'un jeu
     * ([Pochette.bouton], posé par les six).
     *
     * `creole_dict.json` pèse 1,27 Mo. Le lire à la fin de la partie
     * retarderait le sachet d'autant, juste après le dernier mot trouvé,
     * c'est-à-dire au pire moment. Une partie dure plusieurs minutes : le
     * lire à son ouverture ne coûte rien.
     */
    fun prechauffer(context: Context) {
        if (!prechauffee.compareAndSet(false, true)) return
        val ctx = context.applicationContext
        Thread {
            runCatching {
                TranslationDictionary.charger(ctx)
                Vivier.formes(ctx)
            }.onFailure { Log.w(TAG, "Préchauffage : ${it.message}") }
        }.apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
    }

    /**
     * Le mot de la carte de plus, ou `null` si aucune réserve n'a rien à
     * donner.
     *
     * [voisins] sont les mots du même domaine que les mots gagnés, dans
     * l'ordre du gain ; [vivier] toutes les formes **par rang croissant** ;
     * [possedees] les formes du carnet, en minuscules. [proposable] dit si un
     * mot porte une glose, la condition de [Carnet.ajouter].
     *
     * Le hasard ne joue qu'à l'intérieur d'une réserve, et la première
     * réserve qui a quelque chose l'emporte.
     */
    fun choisir(
        voisins: List<String>,
        vivier: List<String>,
        possedees: Set<String>,
        proposable: (String) -> Boolean,
        graine: Long
    ): String? {
        val libre = { forme: String ->
            convient(forme) && forme.lowercase() !in possedees && proposable(forme)
        }
        val voisinsLibres = voisins.asSequence().distinct().filter(libre).toList()
        if (voisinsLibres.isNotEmpty()) {
            return voisinsLibres[Random(graine).nextInt(voisinsLibres.size)]
        }
        // Les bandes du mot du jour : les plus courantes pèsent le plus, sans
        // qu'aucun palier soit annoncé. [MotDuJour.tirer] rend son mot tiré
        // même si rien ne convient, d'où la vérification au retour.
        if (vivier.isEmpty()) return null
        return MotDuJour.tirer(vivier, Random(graine)) { libre(it) }.takeIf { libre(it) }
    }

    /**
     * Une locution ne fait pas une carte de surprise : sans rang au corpus,
     * la carte l'afficherait « très rare » faute de la trouver.
     */
    private fun convient(forme: String) = forme.isNotBlank() && ' ' !in forme

    /**
     * Tire la carte de plus pour une pochette qui vient de verser [gagnees],
     * la verse au carnet et la rend. `null` si rien ne convient.
     *
     * Appelée sur le fil de fond de [Pochette], après que le jeu a versé ses
     * propres cartes : les mots de la manche sont donc déjà au carnet, et ne
     * peuvent pas être tirés deux fois.
     */
    fun ajouter(
        context: Context,
        gagnees: List<String>,
        graine: Long = System.currentTimeMillis()
    ): CarteMot? {
        val possedees = Carnet.cartes(context).mapTo(HashSet()) { it.forme.lowercase() }
        val forme = runCatching {
            choisir(
                voisins = voisins(context, gagnees),
                vivier = Vivier.formes(context),
                possedees = possedees,
                proposable = { TranslationDictionary.estProposable(context, it) },
                graine = graine
            )
        }.onFailure { Log.w(TAG, "Tirage impossible : ${it.message}") }.getOrNull() ?: return null
        if (!Carnet.ajouter(context, forme, JeuCarte.SURPRISE)) return null
        return Carnet.cartes(context).lastOrNull { it.forme == forme }
    }

    /** Les mots voisins des mots gagnés, dans l'ordre du gain. */
    private fun voisins(context: Context, gagnees: List<String>): List<String> =
        gagnees.flatMap { forme ->
            TranslationDictionary.entree(context, forme)?.complement?.voisins ?: emptyList()
        }
}
