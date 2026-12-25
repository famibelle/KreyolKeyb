package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.widget.TextView
import com.example.kreyolkeyboard.crossword.CrosswordGrid
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.crossword.CrosswordWord
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseSession

/** Mo an plas sur la table (27.20.0, d'après `TableWuertplazTest` de LuxKeyb). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableMoAnPlasTest : BancDeTable<SettingsActivity.ChasseCroiseFragment>("plas", { SettingsActivity.ChasseCroiseFragment() }) {

    private val memoire get() = appeler("getMemoire") as SettingsActivity.ChasseCroiseFragment.Partie
    private val partie get() = memoire.session!!
    private val mots get() = partie.grid.words
    private val chips get() = champ<Map<Int, TextView>>("chipsParMot")
    private val message get() = champ<TextView>("tvRetour").text.toString()

    /** Glisse le mot [index] sur la case de sa place qui n'est qu'à elle. */
    private fun poser(index: Int, place: Int = index, photo: () -> Unit = {}) {
        val mot = mots[place]
        val seule = (0 until mot.length).first { partie.grid.motsSur(mot.rowAt(it), mot.colAt(it)).size == 1 }
        val (x, y) = centre(caseDuMot(mot, seule))
        glisser(chips[index]!!, x, y, photo)
        attendre(50)
    }

    @Test
    fun glisserToucherReprendre() {
        capturer(decor, "0_plateau")
        assertTrue("aucun mot ne passe à la ligne", chips.values.all { it.lineCount == 1 })
        // Lâché loin de la grille : le mot revient, et reste choisi.
        val (x, y) = centre(chips[0]!!)
        glisser(chips[0]!!, x + 40, y + 200)
        attendre(600)
        assertFalse(partie.estPose(0))
        assertEquals(0, partie.motChoisi)
        assertEquals(0f, chips[0]!!.translationX, 0.5f)

        // Une place trop courte ou trop longue le refuse.
        val autre = mots.indices.first { mots[it].length != mots[0].length }
        poser(0, autre)
        assertEquals("Ce mot ne peut pas se poser ici.", message)
        attendre(600)

        // Glissé à sa place, il se pose ; touché, il se reprend.
        poser(0) { capturer(decor, "1_glisse") }
        assertTrue(partie.estPose(0))
        assertEquals("aucune carte avant les croisements", 0, memoire.resolus.size)
        capturer(decor, "2_pose")
        caseDuMot(mots[0]).performClick()
        assertFalse(partie.estPose(0))
        assertEquals(1, memoire.retraits)

        // Touché, puis une case touchée : la même chose sans glisser.
        toucher(chips[0]!!)
        assertEquals(0, partie.motChoisi)
        val seule = (0 until mots[0].length).first { partie.grid.motsSur(mots[0].rowAt(it), mots[0].colAt(it)).size == 1 }
        caseDuMot(mots[0], seule).performClick()
        assertTrue(partie.estPose(0))
    }

    @Test
    fun lesMotsGagnesPuisLeBilan() {
        val moitie = mots.size / 2
        mots.indices.forEach { i ->
            poser(i)
            if (i == moitie) { attendre(250); capturer(decor, "3_gagne") }
        }
        assertTrue(memoire.finie)
        assertEquals(mots.size, memoire.resolus.size)
        mots.forEach { assertTrue(it.canonical, Carnet.contient(ctx, it.canonical)) }
        attendre(400)
        capturer(decor, "4_fini")
        appeler("montrerLeBilan")
        attendre(900)
        val textes = bilan("5_bilan")
        assertTrue(textes.contains("Grille bouclée sans une seule reprise."))
        tourner()
        assertTrue(bilan("5_bilan").contains(mots[0].canonical))
    }

    @Test
    fun unMotMalPlaceSeGriseEtSeReprend() {
        // KAY et KAN partagent leur première lettre : l'un entre à la place de l'autre.
        val grille = CrosswordGrid(5, 3, CrosswordDifficulty.FACILE, listOf(
            CrosswordWord("KANKA", "kanka", "un", 0, 0, true),
            CrosswordWord("KAY", "kay", "maison", 0, 0, false),
            CrosswordWord("KAN", "kan", "camp", 0, 3, false)
        ))
        memoire.session = ChasseCroiseSession(grille) { it }
        tourner()
        poser(1, place = 2)
        poser(0)
        attendre(32)
        assertTrue(partie.fautif(2))
        assertTrue(message.startsWith("Un mot n'est pas à sa place"))
        assertTrue("rien n'est gagné sur un mot faux", memoire.resolus.none { it == 2 })
        capturer(decor, "6_mal_place")

        // On le reprend, on le met chez lui : il est prouvé et ne bouge plus.
        caseDuMot(mots[2], 2).performClick()
        assertEquals(1, memoire.retraits)
        poser(1)
        attendre(1_500)
        assertTrue(1 in memoire.resolus)
        caseDuMot(mots[1], 2).performClick()
        assertTrue("un mot gagné ne se reprend pas", partie.estPose(1))
        assertEquals("kay est gagné : il reste en place.", message)
        assertEquals(1, memoire.retraits)
    }

    @Test
    fun laSolutionNeCompteRien() {
        appeler("montrerLaSolution")
        attendre(100)
        capturer(decor, "7_solution")
        assertTrue(memoire.resolus.isEmpty())
        assertFalse(memoire.finie)
        assertTrue(mots.none { Carnet.contient(ctx, it.canonical) })
        assertTrue(bouton("Nouvelle grille").isShown)
    }
}
