package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.widget.TextView

/** Mokwaré sur la table (27.21.0, d'après `TableKraizwuertTest` de LuxKeyb). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableMokwareTest : BancDeTable<SettingsActivity.CrosswordFragment>("mokware", { SettingsActivity.CrosswordFragment() }) {

    private val memoire get() = appeler("getMemoire") as SettingsActivity.CrosswordFragment.Partie
    private val mots get() = memoire.session!!.grid.words
    private val retour get() = champ<TextView>("tvRetour")

    private fun touche(lettre: Char) =
        toucher(textes(champ("conteneurPave")).first { it.text.toString() == lettre.toString() })

    /** Écrit [texte] dans le mot [index], case après case, au pavé. */
    private fun ecrire(index: Int, texte: String = mots[index].answer) {
        memoire.session!!.selectionnerMot(index)
        texte.forEachIndexed { i, c ->
            val s = memoire.session!!
            if (s.motJuste(index)) return
            if (s.lettreAt(mots[index].rowAt(i), mots[index].colAt(i)) != c) {
                if (s.motSelectionne != index || s.caseSelectionnee != i) {
                    s.selectionner(mots[index].rowAt(i), mots[index].colAt(i))
                    if (s.motSelectionne != index) s.selectionner(mots[index].rowAt(i), mots[index].colAt(i))
                }
                touche(c)
            }
        }
    }

    @Test
    fun leMotTrouvePrendSaCouleur() {
        capturer(decor, "0_plateau")
        // Une faute ne se dit qu'une fois le mot entier, sans l'enlever.
        val faux = mots[0].answer.dropLast(1) + if (mots[0].answer.last() == 'A') 'E' else 'A'
        ecrire(0, faux)
        assertTrue(retour.isShown)
        assertEquals(setOf(0), memoire.rates.toSet())
        attendre(32)
        capturer(decor, "1_faute")
        touche('⌫')
        assertFalse(retour.isShown)
        ecrire(0)
        assertEquals(listOf(0), memoire.resolus.toList())
        assertTrue(Carnet.contient(ctx, mots[0].canonical))
        attendre(260)
        capturer(decor, "2_trouve")
        attendre(1_500)
        ecrire(1)
        attendre(1_600)
        capturer(decor, "3_deux_mots")
        val avant = memoire.resolus.toList()
        tourner()
        assertEquals(avant, memoire.resolus.toList())
    }

    @Test
    fun laFinEtLeBilan() {
        mots.indices.forEach { if (it !in memoire.resolus) ecrire(it) }
        assertTrue(memoire.finie)
        // Une grille finie ne s'écrit plus.
        touche('A')
        assertTrue(memoire.session!!.termine())
        appeler("montrerLeBilan")
        attendre(900)
        assertTrue(bilan("4_bilan").contains(mots[0].canonical))
        assertTrue(bouton("Nouvelle grille").isShown)
    }

    @Test
    fun laSolutionNeCompteRien() {
        ecrire(0)
        appeler("montrerLaSolution")
        attendre(1_500)
        capturer(decor, "5_solution")
        assertEquals(1, memoire.resolus.size)
        assertFalse(memoire.finie)
        assertFalse(Carnet.contient(ctx, mots[1].canonical))
        touche('A')
        assertTrue("la solution ne s'écrit plus", memoire.session!!.termine())
        assertFalse(memoire.finie)
    }

    @Test
    @Config(qualifiers = "fr-w360dp-h640dp-xhdpi")
    fun laGrandeGrilleTientEnLargeur() {
        memoire.difficulte = com.example.kreyolkeyboard.crossword.CrosswordDifficulty.DIFFICILE
        appeler("nouvelleGrille")
        attendre(100)
        capturer(decor, "6_difficile")
        val plateau = champ<android.view.View>("plateau")
        assertTrue(plateau.width <= (plateau.parent as android.view.View).width)
        // Les touches gardent leurs 48 dp.
        assertTrue(textes(champ("conteneurPave")).all { it.height >= 96 })
    }
}
