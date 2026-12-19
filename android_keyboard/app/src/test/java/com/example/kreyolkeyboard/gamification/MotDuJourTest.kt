package com.example.kreyolkeyboard.gamification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Le tirage par bandes du mot du jour (idée 32 de `IDEES-A-EXPLORER.md`).
 * Ce qui est verrouillé ici, c'est **la pente** : les mots courants doivent
 * sortir plus souvent que les rares, et aucune bande ne doit disparaître.
 * Les poids exacts peuvent bouger, l'ordre non.
 */
class MotDuJourTest {

    /** 4 000 mots, rangés par fréquence : la bande se lit sur l'indice. */
    private val mots = (0 until 4_000).map { "m$it" }

    private fun bandeDe(mot: String) = mot.drop(1).toInt() * MotDuJour.POIDS.size / mots.size

    @Test
    fun `la pente va du courant vers le rare`() {
        val compte = IntArray(4)
        for (jour in 0 until 4_000) {
            compte[bandeDe(MotDuJour.tirer(mots, Random(jour)) { true })]++
        }
        for (i in 1 until 4) {
            assertTrue(
                "la bande $i doit sortir moins que la ${i - 1} : ${compte.toList()}",
                compte[i] < compte[i - 1]
            )
        }
        // Et aucune ne disparaît : un mot rare reste un mot du jour possible.
        assertTrue("toutes les bandes sortent : ${compte.toList()}", compte.all { it > 0 })
    }

    @Test
    fun `une bande sans mot glose ne vide pas le tirage`() {
        // Seule la bande la plus rare porte des gloses : le tirage doit
        // quand même rendre un mot, et toujours un mot glosé.
        val glose = { m: String -> bandeDe(m) == 3 }
        for (jour in 0 until 200) {
            val mot = MotDuJour.tirer(mots, Random(jour), glose)
            assertTrue("$mot devrait être glosé", glose(mot))
        }
    }

    @Test
    fun `sans aucune glose, le mot tire est rendu tel quel`() {
        val mot = MotDuJour.tirer(mots, Random(7)) { false }
        assertTrue("un mot muet plutôt que rien", mot in mots)
    }

    @Test
    fun `le meme jour donne le meme mot`() {
        val a = MotDuJour.tirer(mots, Random(1234)) { true }
        val b = MotDuJour.tirer(mots, Random(1234)) { true }
        assertEquals(a, b)
    }

    @Test
    fun `une liste vide ne casse rien`() {
        assertEquals("", MotDuJour.tirer(emptyList(), Random(1)) { true })
    }
}
