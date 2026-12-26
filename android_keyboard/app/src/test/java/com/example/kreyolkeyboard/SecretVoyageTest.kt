package com.example.kreyolkeyboard

import android.content.Context
import com.example.kreyolkeyboard.carnet.Lieu

import com.example.kreyolkeyboard.voyage.Secret
import com.example.kreyolkeyboard.voyage.Voyage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Les six cartes cachées du voyage, vérifiées sur les actifs livrés.
 *
 * Ce que le test défend n'est pas le choix des mots, qui appartient au
 * propriétaire, mais les trois promesses que la table fait : chaque mot peut
 * devenir une carte, chaque mot montre le lieu où il dort, et les six caches
 * sont réparties une par région.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SecretVoyageTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun chaqueMotCacheDevientUneCarte() {
        for (cache in Secret.CACHES) {
            assertTrue(
                "${cache.forme} n'a pas de glose : le carnet refuserait la carte",
                TranslationDictionary.estProposable(ctx, cache.forme)
            )
        }
    }

    @Test
    fun chaqueMotMontreLeLieuOuIlDort() {
        for (cache in Secret.CACHES) {
            assertEquals(
                "la carte de ${cache.forme} ne montrerait pas ${cache.lieu.nom}",
                cache.lieu, Lieu.actuel(cache.forme)
            )
        }
    }

    @Test
    fun uneCacheParRegionEtPasDeux() {
        val etapes = Secret.CACHES.map { cache ->
            Voyage.ETAPES.firstOrNull { it.lieu == cache.lieu }
        }
        assertEquals("un lieu de la table a quitté le voyage", 6, etapes.filterNotNull().size)
        val regions = etapes.filterNotNull().map { it.region }
        assertEquals("deux caches dans la même région", 6, regions.toSet().size)
        for (e in etapes.filterNotNull()) {
            assertNotNull("l'étape ${e.numero} ne retrouve pas sa cache", Secret.pourEtape(e.numero))
        }
    }

    @Test
    fun uneEtapeSansCacheNEnInventePas() {
        val avec = Secret.CACHES.mapNotNull { cache ->
            Voyage.ETAPES.firstOrNull { it.lieu == cache.lieu }?.numero
        }.toSet()
        for (e in Voyage.ETAPES) {
            if (e.numero in avec) continue
            assertEquals("l'étape ${e.numero} invente une cache", null, Secret.pourEtape(e.numero))
        }
    }

    @Test
    fun uneCacheTrouveeNeRevientPas() {
        val numero = Voyage.ETAPES.first { it.lieu == Secret.CACHES[0].lieu }.numero
        assertTrue("elle attend d'abord", numero in Secret.aTrouver(ctx))
        Secret.noterTrouvee(ctx, numero)
        assertTrue("elle est trouvée", Secret.trouvee(ctx, numero))
        assertTrue("elle n'attend plus", numero !in Secret.aTrouver(ctx))
    }
}
