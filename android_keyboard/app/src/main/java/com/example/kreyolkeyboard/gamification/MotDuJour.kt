package com.example.kreyolkeyboard.gamification

import android.content.Context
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

    /**
     * Le nom gravé en or sur la pochette du mot du jour (idée 31).
     *
     * En français, comme le libellé « MOT DU JOUR » de la carte : le kréyòl
     * de l'appli ne sort que de formes attestées, et aucune des deux tables
     * de gloses ne donne de composé pour « mot du jour ». LuxKeyb en a forgé
     * un, `Dageswuert`, et l'a mis en attente de relecture ; ici la règle est
     * de ne pas en écrire du tout.
     */
    const val TITRE_POCHETTE = "Mot du jour"

    private const val PREFS = "kreyol_mot_du_jour"
    private const val CLE_MOT = "mot_ouvert"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * La pochette de ce mot a-t-elle déjà été déchirée ?
     *
     * La clé est **le mot**, pas la date : une pochette oubliée attend, et
     * le lendemain la suivante arrive scellée sans qu'aucun compte de jours
     * de suite n'existe nulle part. C'est la règle du calendrier de décembre
     * de LuxKeyb, où une case oubliée attend l'Épiphanie.
     *
     * Le fichier est à part de `kreyol_clavier_prefs` et **hors de la
     * sauvegarde** : savoir quel jour quelqu'un a ouvert sa pochette est une
     * trace d'usage, comme le dernier jeu joué de `kreyol_accueil_prefs`.
     */
    fun estOuverte(context: Context, mot: String): Boolean =
        prefs(context).getString(CLE_MOT, null) == mot

    /** Note que la pochette de ce mot vient d'être ouverte. */
    fun marquerOuverte(context: Context, mot: String) {
        prefs(context).edit().putString(CLE_MOT, mot).apply()
    }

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
