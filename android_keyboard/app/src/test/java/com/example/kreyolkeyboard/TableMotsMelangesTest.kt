package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.widget.TextView
import com.example.kreyolkeyboard.table.Perles

/** Les Mots Mélangés sur la table (27.20.0, d'après `TableWuertmixTest` de LuxKeyb). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableMotsMelangesTest : BancDeTable<SettingsActivity.WordScrambleFragment>("melanges", { SettingsActivity.WordScrambleFragment() }) {

    private val memoire get() = appeler("getMemoire") as SettingsActivity.WordScrambleFragment.Partie
    private val tuiles get() = champ<List<TextView>>("tuiles")
    private val creux get() = champ<List<TextView>>("creux")

    /** La tuile libre qui porte la lettre attendue par le prochain creux. */
    private fun bonne(): Int {
        val trou = memoire.currentAnswer.indexOfFirst { it == null }
        return memoire.scrambledLetters.indices.first {
            it !in memoire.selectedPositions && memoire.scrambledLetters[it] == memoire.currentWord[trou]
        }
    }

    private fun finirLeMot() { while (!memoire.resolu) toucher(tuiles[bonne()]) }

    /** Un mot dont l'intérieur, écrit dans l'ordre des tuiles, est faux. */
    private fun motPiegeux() {
        val mot = "kréyòl"
        memoire.currentWord = mot
        memoire.scrambledLetters = "òyér".toList()
        appeler("viderLaReponse")
        appeler("afficherMot")
        attendre(50)
    }

    @Test
    fun leMotSeVerifieSeul() {
        capturer(decor, "0_plateau")
        motPiegeux()
        // Une lettre glissée dans le mot, puis reprise.
        val (x, y) = centre(creux[2])
        glisser(tuiles[0], x, y) { capturer(decor, "1_glisse") }
        attendre(100)
        assertEquals('ò', memoire.currentAnswer[1])
        toucher(creux[1])
        assertNull(memoire.currentAnswer[1])

        // Le mot faux se secoue et se vide, sans point perdu ; on réessaie.
        tuiles.indices.forEach { toucher(tuiles[it]) }
        assertFalse(memoire.resolu)
        attendre(700)
        assertTrue("les lettres sont revenues", memoire.selectedPositions.isEmpty())
        assertEquals('k', memoire.currentAnswer.first())
        assertEquals('l', memoire.currentAnswer.last())

        finirLeMot()
        assertEquals(100, memoire.score)
        assertEquals(Perles.Etat.APRES_ESSAI, memoire.perles[0])
        assertTrue(Carnet.contient(ctx, "kréyòl"))
        attendre(260)
        capturer(decor, "2_trouve")
        // Le mot suivant vient seul.
        attendre(2_600)
        assertEquals(1, memoire.currentWordIndex)
        assertFalse(memoire.resolu)
    }

    @Test
    fun unMotPasseNeDonneRien() {
        val mot = memoire.currentWord
        toucher(bouton("Passer"))
        assertTrue(memoire.montre)
        capturer(decor, "3_passe")
        assertFalse(Carnet.contient(ctx, mot))
        assertEquals(0, memoire.score)
        attendre(2_700)
        assertEquals(1, memoire.currentWordIndex)
    }

    @Test
    fun lIndiceReprendUneLettreFausse() {
        motPiegeux()
        toucher(tuiles[0])
        toucher(bouton("Indice"))
        assertEquals("la lettre fausse est reprise, la bonne posée", 'r', memoire.currentAnswer[1])
        assertEquals(-20, memoire.score)
        // Toutes les lettres données : le mot est montré, il ne fait pas de carte.
        while (!memoire.resolu) toucher(bouton("Indice"))
        assertFalse(Carnet.contient(ctx, "kréyòl"))
    }

    @Test
    fun uneRotationGardeLesLettresPuisLaFin() {
        motPiegeux()
        toucher(tuiles[bonne()])
        tourner()
        assertEquals(1, memoire.selectedPositions.size)
        assertEquals("R", creux[1].text.toString())
        repeat(memoire.gameWords.size) {
            if (it > 0) finirLeMot() else { finirLeMot() }
            appeler("motSuivant")
        }
        assertTrue(memoire.finie)
        assertEquals(10, memoire.wordsCorrect)
        appeler("montrerLeBilan")
        attendre(900)
        assertTrue(bilan("4_bilan").contains("10 / 10"))
        tourner()
        assertTrue("la rotation rouvre le bilan", bilan("4_bilan").contains("10 / 10"))
    }
}
