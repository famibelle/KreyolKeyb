package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.util.Log

/**
 * Les formes du dictionnaire créole, **rangées par fréquence décroissante**,
 * lues une fois et gardées en mémoire.
 *
 * `creole_dict.json` est une liste de paires `["ka", 12345]` déjà triée : le
 * rang d'une forme y *est* sa rareté ([Rarete.pourRang]). L'onglet d'accueil
 * en tirait déjà le mot du jour, mais par une méthode d'activité
 * (`SettingsActivity.motsParFrequence`) qu'aucun autre écran ne peut appeler.
 * [Surprise] en a besoin loin de là, sur le fil de fond d'une fin de partie.
 *
 * Le fichier pèse 1,27 Mo : la lecture **ne doit jamais** se faire sur le fil
 * principal. [Surprise.prechauffer] s'en charge à l'ouverture d'un jeu.
 */
object Vivier {

    private const val ACTIF = "creole_dict.json"
    private const val TAG = "Vivier"

    @Volatile
    private var formes: List<String>? = null

    /** Les formes, de la plus fréquente à la plus rare. Vide si l'actif est illisible. */
    fun formes(context: Context): List<String> {
        formes?.let { return it }
        synchronized(this) {
            formes?.let { return it }
            val lues = try {
                val texte = context.assets.open(ACTIF).bufferedReader().use { it.readText() }
                val tableau = org.json.JSONArray(texte)
                ArrayList<String>(tableau.length()).apply {
                    for (i in 0 until tableau.length()) add(tableau.getJSONArray(i).getString(0))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Dictionnaire illisible : ${e.message}", e)
                emptyList()
            }
            formes = lues
            return lues
        }
    }
}
