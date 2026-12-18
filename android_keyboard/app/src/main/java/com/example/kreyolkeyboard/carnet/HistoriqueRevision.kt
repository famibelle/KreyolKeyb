package com.example.kreyolkeyboard.carnet

import android.content.Context

/**
 * Le journal des révisions de chaque carte : le jour, le niveau d'avant et
 * celui d'après. Idée 19 de `IDEES-A-EXPLORER.md`, portée de LuxKeyb 45.1.0.
 *
 * [Carnet] ne garde d'une carte que son niveau et sa prochaine échéance
 * ([Sonje]) : de quoi faire la file, pas de quoi raconter le chemin. Ce
 * journal le raconte, au dos de la carte ([CourbeRevision]) : quand elle a
 * monté, quand elle est retombée.
 *
 * **C'est la seule chose datée que l'application garde de ce que le joueur a
 * fait**, et c'est pourquoi elle a son propre fichier plutôt qu'une place
 * dans celui des cartes : `carnet_revisions.xml` est exclu des deux fichiers
 * de règles de sauvegarde, cloud **et** transfert d'appareil, et
 * `BackupRulesTest` le vérifie. Le carnet suit le joueur sur un nouveau
 * téléphone ; son journal d'apprentissage, non. Ne pas le replier dans
 * `kreyol_carnet_prefs`, qui voyage, lui.
 *
 * Il ne commence qu'à la première révision qui suit sa mise en place : une
 * carte déjà montée avant n'a pas de passé, sa courbe part du niveau qu'elle
 * avait alors.
 */
object HistoriqueRevision {

    private const val PREFS = "carnet_revisions"

    /**
     * Pas plus de révisions gardées par carte : six réussites suffisent à
     * acquérir une carte, et une carte qui retombe souvent en fait au plus
     * quelques dizaines. Les plus anciennes partent d'abord.
     */
    const val MAX = 60

    /** Une révision : le jour ([Sonje.aujourdHui]), le niveau avant et après. */
    data class Pas(val jour: Int, val avant: Int, val apres: Int) {
        val reussie: Boolean get() = apres > avant
    }

    /** « 20435:2:3,20442:3:0 » : compact et lisible à l'œil dans les préférences. */
    fun encoder(pas: List<Pas>): String =
        pas.joinToString(",") { "${it.jour}:${it.avant}:${it.apres}" }

    /** L'inverse de [encoder] ; un morceau illisible est sauté, pas fatal. */
    fun decoder(texte: String?): List<Pas> {
        if (texte.isNullOrEmpty()) return emptyList()
        return texte.split(',').mapNotNull { morceau ->
            val n = morceau.split(':').map { it.toIntOrNull() }
            if (n.size == 3 && n.all { it != null }) Pas(n[0]!!, n[1]!!, n[2]!!) else null
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Ajoute une révision de [forme], appelée par [Carnet.noter]. */
    fun noter(context: Context, forme: String, pas: Pas) {
        val p = prefs(context)
        val liste = (decoder(p.getString(forme, null)) + pas).takeLast(MAX)
        p.edit().putString(forme, encoder(liste)).apply()
    }

    /** Les révisions de [forme], de la plus ancienne à la plus récente. */
    fun lire(context: Context, forme: String): List<Pas> =
        decoder(prefs(context).getString(forme, null))

    /** Oublie [forme] : une carte cédée puis regagnée repart de zéro. */
    fun oublier(context: Context, forme: String) {
        prefs(context).edit().remove(forme).apply()
    }

    /**
     * Les points de la courbe, (jour, niveau) : le niveau d'avant la première
     * révision connue, puis le niveau après chacune. Si la première révision
     * partait du niveau 0 et que [jourGagnee] la précède, la courbe part du
     * jour où la carte a été gagnée : c'est là que son chemin commence.
     */
    fun points(pas: List<Pas>, jourGagnee: Int?): List<Pair<Int, Int>> {
        if (pas.isEmpty()) return emptyList()
        val premier = pas.first()
        val depart =
            if (premier.avant == 0 && jourGagnee != null && jourGagnee < premier.jour) jourGagnee
            else premier.jour
        return listOf(depart to premier.avant) + pas.map { it.jour to it.apres }
    }
}
