package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Surprise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le tirage de la carte de plus ([Surprise]).
 *
 * Ce qu'il faut tenir : la cascade garde son ordre (le voisinage d'un mot
 * gagné, puis les bandes de fréquence), une forme déjà au carnet n'est jamais
 * tirée, et le dernier recours reste **les bandes** et non le tas. Sur les
 * 2 850 formes glosées, un tirage uniforme donnerait un mot sur quatre qu'on
 * ne lit presque jamais (mesuré le 2026-12-19, voir
 * [com.example.kreyolkeyboard.gamification.MotDuJour]).
 */
class SurpriseTest {

    /** Un vivier rangé par fréquence décroissante, comme `creole_dict.json`. */
    private val vivier = List(400) { "mo$it" }

    private val tout: (String) -> Boolean = { true }

    private fun tirer(
        voisins: List<String> = emptyList(),
        possedees: Set<String> = emptySet(),
        proposable: (String) -> Boolean = tout,
        graine: Long = 7
    ) = Surprise.choisir(voisins, vivier, possedees, proposable, graine)

    @Test
    fun `le voisinage du mot gagne passe avant les bandes`() {
        assertEquals("gaté", tirer(voisins = listOf("gaté")))
    }

    @Test
    fun `une forme deja au carnet n'est jamais tiree`() {
        val mot = tirer(voisins = listOf("gaté"), possedees = setOf("gaté"))
        assertTrue("le voisin possédé est revenu : $mot", mot!!.startsWith("mo"))
    }

    @Test
    fun `la casse ne fait pas passer un mot possede`() {
        // Le carnet est comparé en minuscules : « Gaté » possédé ne doit pas
        // revenir par « gaté ».
        assertNull(
            Surprise.choisir(
                voisins = listOf("Gaté"),
                vivier = emptyList(),
                possedees = setOf("gaté"),
                proposable = tout,
                graine = 7
            )
        )
    }

    @Test
    fun `une locution ne fait pas une carte`() {
        // Sans rang au corpus, la carte l'afficherait « très rare » faute de
        // la trouver.
        assertNull(
            Surprise.choisir(
                voisins = listOf("ba mwen on kou"),
                vivier = emptyList(),
                possedees = emptySet(),
                proposable = tout,
                graine = 7
            )
        )
    }

    @Test
    fun `un mot sans glose n'est jamais tire`() {
        // La condition de [Carnet.ajouter] : une carte qui ne peut pas dire
        // ce qu'elle veut dire n'en est pas une.
        val mot = tirer(voisins = listOf("gaté"), proposable = { it != "gaté" })
        assertTrue(mot!!.startsWith("mo"))
    }

    @Test
    fun `rien a donner rend null`() {
        assertNull(
            Surprise.choisir(
                voisins = emptyList(),
                vivier = emptyList(),
                possedees = emptySet(),
                proposable = tout,
                graine = 7
            )
        )
    }

    @Test
    fun `la meme graine rend la meme carte`() {
        val voisins = listOf("gaté", "kou", "dlo", "péyi")
        assertEquals(tirer(voisins = voisins, graine = 42), tirer(voisins = voisins, graine = 42))
    }

    @Test
    fun `sans voisin, la carte vient des bandes et non du tas`() {
        // Les poids sont 4 / 3 / 2 / 1 sur les quatre quarts du vivier : la
        // première moitié doit sortir bien plus souvent que l'autre, là où un
        // tirage uniforme les donnerait à égalité.
        val rangs = (1L..400L).map { tirer(graine = it)!!.removePrefix("mo").toInt() }
        val premiereMoitie = rangs.count { it < vivier.size / 2 }
        val dernierQuart = rangs.count { it >= vivier.size * 3 / 4 }
        assertTrue(
            "première moitié : $premiereMoitie sur ${rangs.size}",
            premiereMoitie > rangs.size * 55 / 100
        )
        assertTrue(
            "dernier quart : $dernierQuart sur ${rangs.size}",
            dernierQuart < rangs.size * 20 / 100
        )
    }
}
