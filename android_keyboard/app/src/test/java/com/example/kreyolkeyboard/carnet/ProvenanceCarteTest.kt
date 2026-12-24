package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar

/**
 * La phrase sous la carte ouverte : d'où elle vient et depuis quand. Voir
 * [CarteCarnet.provenance].
 *
 * L'application n'a qu'une langue, le français, donc pas d'épreuve par
 * locale comme chez LuxKeyb : ce qui est vérifié ici, c'est le choix de la
 * tournure selon la provenance, et le fait qu'une carte sans date n'en ait
 * aucune.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProvenanceCarteTest {

    /** Le 3 novembre 2026 à midi, heure du téléphone. */
    private val troisNovembre: Long = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.NOVEMBER, 3, 12, 0)
    }.timeInMillis

    private fun carte(vararg jeux: JeuCarte, quand: Long = troisNovembre) = CarteMot(
        forme = "kaz",
        premiereFois = quand,
        rencontres = 1,
        numero = 1,
        jeux = linkedSetOf(*jeux)
    )

    private fun provenance(c: CarteMot) =
        CarteCarnet.provenance(RuntimeEnvironment.getApplication(), c)

    @Test
    fun `le jeu qui a fait entrer la carte`() {
        assertEquals(
            "Gagnée le 3 novembre 2026 dans Mokwaré",
            provenance(carte(JeuCarte.MOKWARE))
        )
    }

    /**
     * Les jeux suivants n'ont que revu la carte : la phrase nomme celui qui
     * l'a fait entrer, et `jeux` est un ensemble ordonné pour cette raison.
     */
    @Test
    fun `seul le premier jeu compte`() {
        assertEquals(
            "Gagnée le 3 novembre 2026 dans Mots Mélangés",
            provenance(carte(JeuCarte.MOTS_MELANGES, JeuCarte.MOKWARE, JeuCarte.MO_AN_PLAS))
        )
    }

    @Test
    fun `les provenances qui ne sont pas des jeux`() {
        assertEquals(
            "Offerte en bienvenue le 3 novembre 2026",
            provenance(carte(JeuCarte.ACCUEIL))
        )
        assertEquals(
            "Reçue en cadeau le 3 novembre 2026",
            provenance(carte(JeuCarte.CADEAU))
        )
        // La carte de plus n'a pas été gagnée : son mot n'a pas été montré
        // par la partie. Voir [Surprise].
        assertEquals(
            "Glissée en surprise le 3 novembre 2026",
            provenance(carte(JeuCarte.SURPRISE))
        )
    }

    @Test
    fun `une carte que personne ne possede n'a pas de provenance`() {
        assertNull(provenance(carte(JeuCarte.CADEAU, quand = 0L)))
    }
}
