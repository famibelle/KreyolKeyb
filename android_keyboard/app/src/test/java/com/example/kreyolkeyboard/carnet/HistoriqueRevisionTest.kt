package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L'encodage du journal des révisions et les points de sa courbe se
 * vérifient sans Android. Idée 19 de `IDEES-A-EXPLORER.md`.
 */
class HistoriqueRevisionTest {

    private fun pas(vararg t: Triple<Int, Int, Int>) =
        t.map { HistoriqueRevision.Pas(it.first, it.second, it.third) }

    @Test
    fun `encoder puis decoder rend la meme liste`() {
        val liste = pas(Triple(20435, 2, 3), Triple(20442, 3, 0), Triple(20443, 0, 1))
        assertEquals("20435:2:3,20442:3:0,20443:0:1", HistoriqueRevision.encoder(liste))
        assertEquals(liste, HistoriqueRevision.decoder(HistoriqueRevision.encoder(liste)))
    }

    @Test
    fun `un morceau illisible est saute, pas fatal`() {
        // Une préférence tronquée ou bricolée à la main ne doit pas faire
        // perdre tout le chemin d'une carte.
        assertEquals(
            pas(Triple(20435, 2, 3), Triple(20443, 0, 1)),
            HistoriqueRevision.decoder("20435:2:3,boum,20440:x:1,20443:0:1")
        )
        assertTrue(HistoriqueRevision.decoder(null).isEmpty())
        assertTrue(HistoriqueRevision.decoder("").isEmpty())
    }

    @Test
    fun `sans revision, pas de courbe`() {
        assertTrue(HistoriqueRevision.points(emptyList(), 20430).isEmpty())
    }

    @Test
    fun `la courbe part du niveau d avant la premiere revision`() {
        // Une carte déjà au niveau 2 quand le journal commence : son chemin
        // part de là, pas de zéro, et pas du jour où elle a été gagnée.
        val points = HistoriqueRevision.points(pas(Triple(20435, 2, 3), Triple(20442, 3, 4)), 20400)
        assertEquals(listOf(20435 to 2, 20435 to 3, 20442 to 4), points)
    }

    @Test
    fun `une carte jamais revisee part du jour ou elle a ete gagnee`() {
        val points = HistoriqueRevision.points(pas(Triple(20435, 0, 1)), 20430)
        assertEquals(listOf(20430 to 0, 20435 to 1), points)
    }

    @Test
    fun `le jour gagnee ne recule pas la courbe quand il est posterieur`() {
        // Une carte reçue par QR porte la date de son arrivée : elle ne doit
        // pas tirer la courbe en avant du premier pas connu.
        val points = HistoriqueRevision.points(pas(Triple(20435, 0, 1)), 20440)
        assertEquals(listOf(20435 to 0, 20435 to 1), points)
    }

    @Test
    fun `une revision qui fait retomber la carte n est pas reussie`() {
        assertTrue(HistoriqueRevision.Pas(20435, 2, 3).reussie)
        assertTrue(!HistoriqueRevision.Pas(20435, 3, 0).reussie)
        assertTrue(!HistoriqueRevision.Pas(20435, 3, 3).reussie)
    }
}
