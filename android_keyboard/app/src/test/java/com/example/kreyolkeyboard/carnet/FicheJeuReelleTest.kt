package com.example.kreyolkeyboard.carnet

import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * La fiche d'un jeu telle que l'écran la calcule vraiment.
 *
 * `FicheJeuTest` mesure la même chose sur les actifs, avec son propre code :
 * c'est utile, mais ça ne voit pas les erreurs de **branchement**. La
 * première version de la fiche lisait les rangs dans la table du carnet, qui
 * ne connaît que les mots déjà gagnés ; les 384 mots de Mokwaré pas encore
 * possédés sortaient sans rang, donc très rares, et la fiche annonçait
 * « 98 % de très rares » et une garantie fausse. Les deux tests d'actifs
 * passaient au vert pendant ce temps-là.
 *
 * Celui-ci appelle donc [FicheJeu.calculer] en vrai, avec un `Context`, et
 * compare ce que l'écran affichera à ce que les actifs disent.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FicheJeuReelleTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun `la fiche de Mokware dit ce que les grilles contiennent`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.MOKWARE)
        assertEquals("391 mots à gagner", 391, s.mots.size)
        assertEquals("8 cartes par grille", 8.0f, s.parGrille!!, 0.2f)

        // La courbe mesurée sur les actifs : 49 / 27 / 15 / 9.
        val attendu = mapOf(
            Rarete.COMMUN to 0.49f, Rarete.PEU_COMMUN to 0.27f,
            Rarete.RARE to 0.15f, Rarete.TRES_RARE to 0.09f
        )
        attendu.forEach { (r, part) ->
            assertEquals("${r.name} : la fiche doit montrer la vraie part", part, s.parts[r]!!, 0.04f)
        }

        // Le garde-fou du bug : une part écrasante sur un seul palier veut
        // dire que les rangs n'ont pas été lus.
        assertTrue(
            "aucun palier ne doit dépasser 60 % : ${s.parts}",
            s.parts.values.none { it > 0.60f }
        )
        assertNull("aucune garantie n'est tenable aujourd'hui", s.garantie)
    }

    @Test
    fun `la fiche de Mo an plas dit ce que les grilles contiennent`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.MO_AN_PLAS)
        assertEquals("439 mots à gagner", 439, s.mots.size)
        assertTrue(
            "aucun palier ne doit dépasser 60 % : ${s.parts}",
            s.parts.values.none { it > 0.60f }
        )
        assertNull("aucune garantie n'est tenable aujourd'hui", s.garantie)
    }

    @Test
    fun `Fraz a twou n'a ni grille ni garantie`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.FRAZ_A_TWOU)
        assertTrue("au moins 200 réponses", s.mots.size >= 200)
        assertNull("pas de cartes par grille : ce jeu n'a pas de grilles", s.parGrille)
        assertNull("pas de garantie sur des phrases à un mot", s.garantie)
        assertEquals("aucune rare", 0f, s.parts[Rarete.RARE]!!, 0.001f)
        assertEquals("aucune très rare", 0f, s.parts[Rarete.TRES_RARE]!!, 0.001f)
    }

    @Test
    fun `les trois autres jeux n'ont pas de fiche`() {
        // Leurs mots sont tirés au hasard du dictionnaire à chaque partie :
        // une fiche ne pourrait rien en dire de vrai.
        listOf(JeuCarte.MOTS_MELES, JeuCarte.MOTS_MELANGES, JeuCarte.MO_AN_KARENAJ).forEach {
            assertTrue("${it.nom} ne doit pas avoir de fiche", it !in FicheJeu.JEUX)
        }
    }
}
