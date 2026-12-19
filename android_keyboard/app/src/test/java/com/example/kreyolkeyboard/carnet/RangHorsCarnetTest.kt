package com.example.kreyolkeyboard.carnet

import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Le rang d'un mot qu'on ne possède pas.
 *
 * [Carnet.rang] lisait la seule table des cartes gagnées, et un rang absent
 * compte comme très rare ([Rarete.pourRang]). Trois écrans le payaient, tous
 * trouvés le 2026-12-19 :
 *
 * - la pochette du mot du jour sortait **toujours** en très rare, puisque le
 *   mot tiré n'est presque jamais au carnet ;
 * - « CE MOT ET VOUS » taisait sa ligne « dans le corpus » pour tout mot non
 *   possédé, la ligne étant sous un `rang != null` ;
 * - et la carte du mot du jour aurait été dorée tous les jours.
 *
 * Même classe de panne que la fiche du jeu, qui annonçait « 98 % de très
 * rares » (voir [FicheJeuReelleTest]). Ce test regarde donc un carnet
 * **vide**, l'état de presque tout le monde pour presque tous les mots.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class RangHorsCarnetTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun `un mot tres frequent n'est pas tres rare quand on ne l'a pas`() {
        // « sé » est le troisième mot le plus fréquent du corpus.
        val rang = Carnet.rang(ctx, "sé")
        assertNotNull("le rang doit se lire au dictionnaire", rang)
        assertTrue("sé doit être en tête du dictionnaire, lu $rang", rang!! < 50)
        assertEquals(Rarete.COMMUN, Rarete.pourRang(rang))
    }

    @Test
    fun `le rang suit le dictionnaire et non le carnet`() {
        // Le carnet est vide : tout rang lu vient forcément du dictionnaire.
        assertTrue("carnet vide attendu", Carnet.cartes(ctx).isEmpty())
        val mots = listOf("sé", "ka", "moun", "manjé")
        val rangs = mots.map { it to Carnet.rang(ctx, it) }
        rangs.forEach { (mot, r) ->
            assertNotNull("$mot doit avoir un rang", r)
        }
        // Et ces rangs sont ceux du dictionnaire, lus en vrac par l'autre voie.
        val vrac = Carnet.rangsDe(ctx, mots.toSet())
        rangs.forEach { (mot, r) -> assertEquals(mot, vrac[mot], r) }
    }

    @Test
    fun `un mot absent du dictionnaire reste sans rang`() {
        // Rendu `null`, et sans relire l'actif au deuxième appel.
        assertNull(Carnet.rang(ctx, "zzzqqq"))
        assertNull(Carnet.rang(ctx, "zzzqqq"))
    }

    @Test
    fun `la rarete d'une carte non possedee se lit aussi`() {
        val carte = CarteMot(
            forme = "sé", premiereFois = System.currentTimeMillis(),
            rencontres = 0, numero = 0, jeux = emptySet()
        )
        assertEquals(Rarete.COMMUN, Carnet.rarete(ctx, carte))
    }
}
