package com.example.kreyolkeyboard.voyage

import android.content.Context
import com.example.kreyolkeyboard.carnet.Lieu

/**
 * Les six cartes cachées du voyage : une par région, sous les feuilles au
 * bord du sentier.
 *
 * Elles ne remplacent aucune partie. Les cartes se gagnent en jouant, et
 * c'est ce qui les rend précieuses ; si l'on pouvait en récolter en tapotant
 * le décor, les jeux deviendraient facultatifs. Six sur les six cent
 * vingt-deux mots glosés, et jamais plus.
 *
 * **Chaque mot montre le lieu où il est caché.** [Lieu.actuel] dit déjà quel
 * paysage porte quel mot ; la table ci-dessous l'a lu à l'envers, une fois
 * pour toutes, et retient un mot rare dont la scène est justement un lieu de
 * la région. La carte trouvée à la Soufrière montre la Soufrière, et le
 * souvenir du chemin tient dans l'image.
 *
 * Rien ici n'invente de kréyòl : les six formes sont au dictionnaire livré
 * et portent une glose, ce que [com.example.kreyolkeyboard.carnet.Carnet.ajouter]
 * vérifie de toute façon avant d'accepter une carte.
 */
object Secret {

    /** Un mot caché, et le lieu dont il porte la scène. */
    data class Cache(val lieu: Lieu, val forme: String)

    /**
     * Les six, dans l'ordre des régions. Le rang au dictionnaire est donné
     * pour mémoire : tous passent 2 000, donc aucune de ces cartes n'est
     * commune.
     */
    val CACHES = listOf(
        Cache(Lieu.FORT_DELGRES, "loraj"),        // orage, rang 2593
        Cache(Lieu.DATCHA, "salad-lanmè"),        // algue, rang 2968
        Cache(Lieu.ILET_MACOU, "malfini"),        // aigle, rang 3004
        Cache(Lieu.FIGUIER_MAUDIT, "kongolio"),   // mille-pattes, rang 3022
        Cache(Lieu.SOUFRIERE, "anbafèy"),         // en secret, rang 2073
        Cache(Lieu.MARIE_GALANTE, "réken")        // requin, rang 2963
    )

    /** Le numéro de l'étape qui cache ce mot, ou 0 si le lieu a disparu du voyage. */
    private fun numero(cache: Cache): Int =
        Voyage.ETAPES.firstOrNull { it.lieu == cache.lieu }?.numero ?: 0

    /** La cache de cette étape, s'il y en a une. */
    fun pourEtape(numero: Int): Cache? =
        CACHES.firstOrNull { numero(it) == numero }

    private const val PREFS = "kreyol_voyage_prefs"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Vrai si la carte de cette étape a déjà été trouvée. */
    fun trouvee(ctx: Context, numero: Int): Boolean =
        prefs(ctx).getBoolean("cache_$numero", false)

    fun noterTrouvee(ctx: Context, numero: Int) {
        prefs(ctx).edit().putBoolean("cache_$numero", true).apply()
    }

    /** Les étapes dont la carte attend encore. */
    fun aTrouver(ctx: Context): Set<Int> =
        CACHES.map { numero(it) }.filter { it > 0 && !trouvee(ctx, it) }.toSet()

    /**
     * Le filet : un œuf de Pâques que personne ne trouve est du travail perdu.
     *
     * À partir de la troisième ouverture de l'écran sans avoir rien trouvé, le
     * tas de feuilles se met à luire doucement. Le secret reste un secret,
     * mais il finit par se laisser prendre.
     */
    fun noterVisite(ctx: Context) {
        val p = prefs(ctx)
        p.edit().putInt(VISITES, p.getInt(VISITES, 0) + 1).apply()
    }

    fun insiste(ctx: Context): Boolean = prefs(ctx).getInt(VISITES, 0) >= 3

    private const val VISITES = "visites_voyage"
}
