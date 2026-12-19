package com.example.kreyolkeyboard.gamification

import kotlin.random.Random

/**
 * Le tirage du mot du jour, par bandes de fréquence. Idée 32 de
 * `IDEES-A-EXPLORER.md`, d'après LuxKeyb 45.1.0.
 *
 * Le tirage était uniforme sur les mots glosés. **Mesuré le 2026-12-19** sur
 * les 2 850 formes que les deux tables glosent : 23,5 % de très courantes,
 * 28,1 %, 22,6 % et **25,8 % de très rares**. Un jour sur quatre tombait
 * donc sur un mot qu'on ne lit presque jamais. Le défaut est le même que
 * chez eux, où le tirage uniforme sortait quatre très rares sur cinq, mais
 * bien moins violent : le vivier créole est plat là où le leur a 38 000
 * formes dont une immense queue.
 *
 * Le vivier est coupé en quatre bandes égales dans l'ordre des fréquences du
 * corpus, et la bande est tirée selon [POIDS] : 40 / 30 / 20 / 10. Un mot du
 * jour reste varié, mais trois jours sur quatre il se lit vraiment.
 *
 * **Les bandes sont des quarts du vivier, pas les seuils de `Rarete`.** Ces
 * seuils (800 / 2 000 / 3 500) n'ont pas été remesurés depuis que la table
 * Chalviraj a fait passer le vivier de 622 à 2 850 mots, et leur révision
 * est une question ouverte du propriétaire : ce tirage n'en dépend donc pas.
 */
object MotDuJour {

    /** Le poids de chaque bande, de la plus courante à la plus rare. */
    val POIDS = intArrayOf(4, 3, 2, 1)

    /** La bande tirée, de 0 (la plus courante) à 3. */
    fun bande(alea: Random): Int {
        val total = POIDS.sum()
        var tirage = alea.nextInt(total)
        for (i in POIDS.indices) {
            tirage -= POIDS[i]
            if (tirage < 0) return i
        }
        return POIDS.lastIndex
    }

    /**
     * Le mot du jour parmi [mots], **rangés par fréquence décroissante**
     * (l'ordre de `creole_dict.json`). [proposable] dit si un mot peut
     * s'afficher, c'est-à-dire s'il porte une glose.
     *
     * Le parcours est circulaire **dans la bande** d'abord : une bande sans
     * un seul mot glosé rendrait sinon toujours le premier mot de la
     * suivante. S'il n'y en a aucun dans la bande, le parcours s'étend à
     * tout le vivier, et à défaut le mot tiré est rendu tel quel : sans
     * glose, l'onglet montre un mot du jour muet, jamais rien.
     */
    fun tirer(mots: List<String>, alea: Random, proposable: (String) -> Boolean): String {
        if (mots.isEmpty()) return ""
        val n = mots.size
        val b = bande(alea)
        val debut = n * b / POIDS.size
        val fin = n * (b + 1) / POIDS.size
        val large = (fin - debut).coerceAtLeast(1)
        val depart = debut + alea.nextInt(large)
        for (decalage in 0 until large) {
            val candidat = mots[debut + (depart - debut + decalage) % large]
            if (proposable(candidat)) return candidat
        }
        for (decalage in 0 until n) {
            val candidat = mots[(depart + decalage) % n]
            if (proposable(candidat)) return candidat
        }
        return mots[depart]
    }
}
