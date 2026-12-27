package com.example.kreyolkeyboard

import android.content.Context
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Lieu
import com.example.kreyolkeyboard.voyage.Voyage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * « Vwayaj », le voyage à travers la Guadeloupe.
 *
 * Ce que ce test garde, et que rien d'autre ne verrait :
 *
 * - **les trente-deux lieux du carnet sont visités une fois chacun**, et
 *   aucune scène d'« An tan lontan » n'est prise pour un lieu : l'énumération
 *   [Lieu] est figée depuis la v23.1.0 et s'allonge par la fin, donc une
 *   étape qui compterait sur un ordinal se tromperait au prochain ajout ;
 * - **une étape ne compte que la partie qu'elle a demandée** : le jeu de
 *   l'étape, au moins à sa difficulté, et au moins un mot trouvé. Une partie
 *   de Lyannaj écrite par les indices montre les mots sans les faire trouver ;
 * - **l'ordre ne s'ouvre que pas à pas**, ce qui est tout ce que le voyage
 *   impose : hors de lui, les jeux restent ouverts à toutes leurs
 *   difficultés.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VoyageTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun vider() {
        ctx.getSharedPreferences("kreyol_voyage_prefs", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun `le voyage visite chaque lieu du carnet une fois`() {
        val lieux = Voyage.ETAPES.map { it.lieu }
        assertEquals("un lieu visité deux fois", lieux.size, lieux.toSet().size)
        val attendus = Lieu.values().filter { !it.antan }.toSet()
        assertEquals(attendus, lieux.toSet())
        assertEquals(attendus.size, Voyage.taille)
    }

    @Test
    fun `les numeros se suivent et chaque region a son souffle`() {
        Voyage.ETAPES.forEachIndexed { i, etape -> assertEquals(i + 1, etape.numero) }
        Voyage.Region.values().forEach { region ->
            val dedans = Voyage.ETAPES.filter { it.region == region }
            assertEquals(region.lieux.size, dedans.size)
            assertEquals(region.premiere, dedans.first().numero)
            assertEquals(
                "une étape pour souffler, et une seule, dans ${region.nom}",
                1, dedans.count { it.pourSouffler }
            )
        }
    }

    @Test
    fun `seuls les jeux qui ont une difficulte en recoivent une`() {
        val avec = setOf(JeuCarte.FRAZ_A_TWOU, JeuCarte.MOKWARE, JeuCarte.LYANNAJ, JeuCarte.MO_AN_PLAS)
        Voyage.ETAPES.forEach { etape ->
            if (etape.jeu in avec) {
                assertTrue(
                    "étape ${etape.numero} : difficulté hors de 1..3",
                    etape.palier in 1..3
                )
            } else {
                assertNull("étape ${etape.numero} : ce jeu n'a pas de niveaux", etape.palier)
            }
        }
        // Tous les jeux jalonnent le voyage, sauf Mo an Karénaj, trop difficile
        // pour des enfants : Lyannaj a pris sa place.
        assertEquals(JeuCarte.JEUX.toSet() - JeuCarte.MO_AN_KARENAJ, Voyage.ETAPES.map { it.jeu }.toSet())
    }

    @Test
    fun `la premiere etape est ouverte et la suivante attend`() {
        assertTrue(Voyage.ouverte(ctx, 1))
        assertFalse(Voyage.ouverte(ctx, 2))
        assertEquals(1, Voyage.actuelle(ctx))
        franchir(1)
        assertTrue(Voyage.ouverte(ctx, 2))
        assertEquals(2, Voyage.actuelle(ctx))
        assertEquals(1, Voyage.franchies(ctx))
    }

    /** Une étape gagnée quand elle se jouait à Mo an Karénaj reste gagnée. */
    @Test
    fun `changer le jeu d'une etape ne la referme pas`() {
        val etape = Voyage.ETAPES.first { it.jeu == JeuCarte.LYANNAJ }
        ctx.getSharedPreferences("kreyol_voyage_prefs", Context.MODE_PRIVATE)
            .edit().putInt("e_${etape.numero}", 1).commit()
        assertTrue(Voyage.franchie(ctx, etape.numero))
        assertTrue(Voyage.ouverte(ctx, etape.numero + 1))
    }

    @Test
    fun `une partie d'un autre jeu ne franchit rien`() {
        val etape = Voyage.ETAPES.first()
        Voyage.lancer(ctx, 1)
        val autre = JeuCarte.JEUX.first { it != etape.jeu }
        assertFalse(Voyage.surPartieFinie(ctx, autre, etape.palier, 5))
        assertFalse(Voyage.franchie(ctx, 1))
    }

    @Test
    fun `une partie sans mot trouve ne franchit rien`() {
        val etape = Voyage.ETAPES.first()
        Voyage.lancer(ctx, 1)
        assertFalse(Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 0))
        assertFalse(Voyage.franchie(ctx, 1))
    }

    @Test
    fun `une partie jouee plus facile ne compte pas, plus dure si`() {
        val etape = Voyage.ETAPES.first { it.palier == 3 }
        Voyage.lancer(ctx, etape.numero)
        // Elle est fermée tant que la précédente ne l'est pas : on force
        // l'ouverture en franchissant tout ce qui précède.
        assertFalse(Voyage.franchie(ctx, etape.numero))
        (1 until etape.numero).forEach { franchir(it) }
        Voyage.lancer(ctx, etape.numero)
        assertFalse(Voyage.surPartieFinie(ctx, etape.jeu, 2, 4))
        assertTrue(Voyage.surPartieFinie(ctx, etape.jeu, 3, 4))
        assertEquals(4, Voyage.mots(ctx, etape.numero))
    }

    @Test
    fun `une etape garde sa meilleure partie`() {
        val etape = Voyage.ETAPES.first()
        Voyage.lancer(ctx, 1)
        assertTrue(Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 3))
        assertFalse(Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 2))
        assertEquals(3, Voyage.mots(ctx, 1))
        assertTrue(Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 6))
        assertEquals(6, Voyage.mots(ctx, 1))
    }

    @Test
    fun `hors du voyage rien ne compte`() {
        val etape = Voyage.ETAPES.first()
        assertNull(Voyage.palierDemande(ctx, etape.jeu))
        assertFalse(Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 5))
        Voyage.lancer(ctx, 1)
        Voyage.quitter(ctx)
        assertFalse(Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 5))
    }

    @Test
    fun `le gain se lit une seule fois`() {
        franchir(1)
        val gain = Voyage.prendreGain(ctx)
        assertEquals(1, gain?.numero)
        assertTrue(gain?.franchie == true)
        assertNull(Voyage.prendreGain(ctx))
    }

    @Test
    fun `la derniere etape d'une region ouvre la suivante`() {
        val region = Voyage.Region.values().first()
        val derniere = region.premiere + region.lieux.size - 1
        (1..derniere).forEach { franchir(it) }
        val gain = Voyage.prendreGain(ctx)
        assertTrue(gain?.ouvreUneRegion == true)
        assertEquals(Voyage.Region.values()[1], gain?.region)
        assertTrue(Voyage.regionOuverte(ctx, Voyage.Region.values()[1]))
    }

    /** Franchit l'étape [numero] comme une vraie partie le ferait. */
    private fun franchir(numero: Int) {
        val etape = Voyage.etape(numero)!!
        Voyage.lancer(ctx, numero)
        assertTrue(
            "l'étape $numero devrait se franchir",
            Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 2)
        )
        Voyage.quitter(ctx)
    }
}
