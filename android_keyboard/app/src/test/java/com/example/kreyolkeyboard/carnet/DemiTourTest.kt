package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le demi-tour de la carte ouverte est purement géométrique : il se vérifie
 * sans Android. Idée 16 de `IDEES-A-EXPLORER.md`.
 *
 * Ce qui est verrouillé ici, c'est **l'asymétrie** du geste, pas ses durées :
 * la carte doit arriver vite au profil, où elle ne se voit pas, et passer le
 * plus clair du temps à se poser. Un interpolateur symétrique rendrait le
 * retournement mou sans que rien d'autre échoue.
 */
class DemiTourTest {

    private val total = LecteurCartes.COUP_SEC_MS + LecteurCartes.GLISSADE_MS

    @Test
    fun `part de zero et finit a plat`() {
        assertEquals(0f, LecteurCartes.angleDemiTour(0f), 0.001f)
        assertEquals(180f, LecteurCartes.angleDemiTour(total.toFloat()), 0.001f)
        // Au-delà de la fin, l'angle ne repart pas.
        assertEquals(180f, LecteurCartes.angleDemiTour(total * 3f), 0.001f)
        assertEquals(0f, LecteurCartes.angleDemiTour(-50f), 0.001f)
    }

    @Test
    fun `le profil tombe a la fin du coup sec`() {
        assertEquals(90f, LecteurCartes.angleDemiTour(LecteurCartes.COUP_SEC_MS.toFloat()), 0.001f)
    }

    @Test
    fun `l angle ne recule jamais`() {
        var precedent = -1f
        var ms = 0f
        while (ms <= total) {
            val angle = LecteurCartes.angleDemiTour(ms)
            assertTrue("recul à $ms ms : $angle après $precedent", angle >= precedent - 0.001f)
            precedent = angle
            ms += 1f
        }
    }

    @Test
    fun `le geste est asymetrique, vite au profil puis lent a plat`() {
        // Première moitié du temps : la carte a déjà passé le profil et
        // mangé la plus grosse part de la glissade.
        val miTemps = LecteurCartes.angleDemiTour(total / 2f)
        assertTrue("à mi-temps, la carte devrait avoir dépassé le profil : $miTemps", miTemps > 90f)
        // Et le dernier quart du temps ne fait plus que poser la carte :
        // moins de dix degrés sur cent quatre-vingts.
        val dernierQuart = 180f - LecteurCartes.angleDemiTour(total * 0.75f)
        assertTrue("le dernier quart devrait être une pose : $dernierQuart°", dernierQuart < 10f)
    }
}
