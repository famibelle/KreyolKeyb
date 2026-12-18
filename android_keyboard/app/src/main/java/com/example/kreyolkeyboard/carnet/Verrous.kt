package com.example.kreyolkeyboard.carnet

import android.content.Context

/**
 * Les cartes verrouillées : celles qu'on ne veut pas céder par erreur.
 *
 * Céder une carte la retire du carnet (voir [Cession]) : c'est le seul geste
 * du carnet qui fasse perdre quelque chose. Le verrou, repris du « Verrouiller »
 * de Kyara (idée 7 de `IDEES-A-EXPLORER.md`), protège une carte à laquelle
 * on tient : tant qu'elle est verrouillée, « Céder » refuse, et il faut lever
 * le verrou d'un geste délibéré avant de pouvoir la donner.
 *
 * Rangé à part du fichier des cartes, comme les plumes de [PreuveDeFrappe] :
 * le verrou est une préférence du joueur, pas une propriété de la carte, et
 * il ne suit pas la carte quand elle change de téléphone.
 */
object Verrous {

    private const val PREFS = "carnet_verrous"
    private const val CLE = "formes"

    private fun lire(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(CLE, emptySet()) ?: emptySet()

    /** La carte de forme [forme] est-elle verrouillée ? */
    fun est(context: Context, forme: String): Boolean = forme in lire(context)

    /** Verrouille [forme] si elle ne l'est pas, la déverrouille sinon. Rend le nouvel état. */
    fun basculer(context: Context, forme: String): Boolean {
        val formes = lire(context).toMutableSet()
        val verrouillee = if (forme in formes) { formes.remove(forme); false } else { formes.add(forme); true }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(CLE, formes).apply()
        return verrouillee
    }
}
