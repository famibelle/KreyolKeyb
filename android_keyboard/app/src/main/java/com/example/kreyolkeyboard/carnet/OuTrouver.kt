package com.example.kreyolkeyboard.carnet

import android.content.Context
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseData
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.crossword.CrosswordData

/**
 * Où un mot se gagne, et avec quelle chance. Idée 18 de
 * `IDEES-A-EXPLORER.md`, portée de LuxKeyb 45.0.0.
 *
 * Ne dit que ce que le code sait vraiment : les grilles de Mokwaré et de
 * Mo an plas, et les phrases de Fraz a twou, sont livrées dans l'APK et se
 * comptent. Les quatre autres jeux tirent leurs mots au hasard dans le
 * dictionnaire : promettre un mot à Mo an Karénaj serait une promesse qu'on
 * ne tient pas.
 *
 * Lit trois actifs JSON : **hors du fil principal** au premier appel. Les
 * trois jeux les gardent ensuite en mémoire.
 */
object OuTrouver {

    /**
     * Ce qu'un jeu contient d'un mot : [n] grilles ou phrases sur les
     * [total] du jeu.
     */
    data class Compte(val jeu: JeuCarte, val n: Int, val total: Int, val phrases: Boolean)

    /** Les jeux qui contiennent le mot [forme], avec leurs comptes ; vide s'il n'y en a aucun. */
    fun comptesMot(context: Context, forme: String): List<Compte> {
        val mokware = runCatching {
            CrosswordData.loadGrids(context)
                .let { g -> g.count { it.words.any { w -> w.canonical == forme } } to g.size }
        }.getOrDefault(0 to 0)
        val moAnPlas = runCatching {
            ChasseCroiseData.loadGrids(context)
                .let { g -> g.count { it.words.any { w -> w.canonical == forme } } to g.size }
        }.getOrDefault(0 to 0)
        val frazATwou = runCatching {
            ClozeData.loadQuestions(context)
                .let { q -> q.count { it.answer == forme } to q.size }
        }.getOrDefault(0 to 0)
        return listOf(
            Compte(JeuCarte.MOKWARE, mokware.first, mokware.second, false),
            Compte(JeuCarte.MO_AN_PLAS, moAnPlas.first, moAnPlas.second, false),
            Compte(JeuCarte.FRAZ_A_TWOU, frazATwou.first, frazATwou.second, true)
        ).filter { it.n > 0 }
    }

    /** La ligne d'un compte : « 🧩 Mokwaré : 2 grilles ». */
    fun ligne(context: Context, c: Compte): String {
        val res = context.resources
        return c.jeu.emoji + " " + if (c.phrases)
            res.getQuantityString(R.plurals.ou_trouver_phrases, c.n, c.jeu.nom, c.n)
        else res.getQuantityString(R.plurals.ou_trouver_grilles, c.n, c.jeu.nom, c.n)
    }
}
