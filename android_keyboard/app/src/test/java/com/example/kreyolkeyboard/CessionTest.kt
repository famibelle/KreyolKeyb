package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Cession
import com.example.kreyolkeyboard.carnet.Lieu
import com.example.kreyolkeyboard.carnet.JeuCarte
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le protocole de cession par codes QR, version 2 (`CESSION-CARTES.md`) :
 * le receveur demande, le donneur lâche la carte et remet, le receveur prend.
 *
 * Une faute ici ne casse rien à l'écran : un code mal lu affiche un refus
 * poli, un code trop permissif fait exister une carte deux fois. Les deux se
 * jouent dans ces quelques fonctions de texte.
 */
class CessionTest {

    private val jeton = "0123456789abcdef"

    @Test
    fun uneDemandeSeRelitTelleQuelle() {
        assertEquals(Cession.Demande(jeton, avecLieu = true), Cession.lireDemande(Cession.demande(jeton)))
    }

    /** La demande d'un téléphone resté en version 2 se lit encore : on lui répondra sans lieu. */
    @Test
    fun uneDemandeEnVersion2SeLitSansLieu() {
        assertEquals(Cession.Demande(jeton, avecLieu = false), Cession.lireDemande("KREYOLKEYB:D:2:$jeton"))
    }

    /** Un lieu que l'autre téléphone ne connaît pas encore ne part pas : la carte passe sans lui, au lieu d'être refusée. */
    @Test
    fun leTrainNePartQueVersUnTelephoneQuiLeConnait() {
        val aJour = Cession.lireDemande(Cession.demande(Cession.nouveauJeton()))!!
        assertEquals(Lieu.TRAIN_CANNE.ordinal, aJour.lieuPour(Lieu.TRAIN_CANNE))
        val enVersion3 = Cession.Demande("0123456789abcdef", avecLieu = true)
        assertNull(enVersion3.lieuPour(Lieu.TRAIN_CANNE))
        assertEquals(Lieu.MAMELLES.ordinal, enVersion3.lieuPour(Lieu.MAMELLES))
        assertNull(Cession.Demande("0123456789abcdef", avecLieu = false).lieuPour(Lieu.GRANDE_ANSE))
    }

    /** Le lieu voyage en version 3, et une remise sans lieu reste en version 2, que les anciens lisent. */
    @Test
    fun leLieuVoyageAvecLaCarte() {
        val r = Cession.Remise(jeton, "a:b", 4, lieu = Lieu.DATCHA.ordinal)
        assertTrue(Cession.remise(r).startsWith("KREYOLKEYB:C:3:"))
        assertEquals(r, Cession.lireRemise(Cession.remise(r)))
        assertTrue(Cession.remise(Cession.Remise(jeton, "kaz", null)).startsWith("KREYOLKEYB:C:2:"))
        assertNull(Cession.lireRemise("KREYOLKEYB:C:3:$jeton::${Lieu.values().size}:kaz"))
        assertNull(Cession.lireRemise("KREYOLKEYB:C:3:$jeton::x:kaz"))
    }

    @Test
    fun uneRemiseSeRelitTelleQuelle() {
        val r = Cession.Remise(jeton, "kaz", null)
        assertEquals(r, Cession.lireRemise(Cession.remise(r)))
    }

    /** Les accents, le trait d'union et les deux-points de la forme doivent passer. */
    @Test
    fun lesAccentsEtLesDeuxPointsPassent() {
        for (forme in listOf("kréyòl", "bèlté", "kay-la", "a:b")) {
            assertEquals(forme, Cession.lireRemise(Cession.remise(Cession.Remise(jeton, forme, null)))?.forme)
        }
    }

    /** Un numéral voyage avec sa valeur, sans quoi sa rareté se perd. */
    @Test
    fun unNumeralGardeSaValeur() {
        val lu = Cession.lireRemise(Cession.remise(Cession.Remise(jeton, "kat", 4)))
        assertEquals(4, lu?.nombre)
    }

    /**
     * Une demande n'est pas une remise, ni l'inverse : sans cela un téléphone
     * pourrait « recevoir » en scannant sa propre demande.
     */
    @Test
    fun demandeEtRemiseNeSeConfondentPas() {
        assertNull(Cession.lireRemise(Cession.demande(jeton)))
        assertNull(Cession.lireDemande(Cession.remise(Cession.Remise(jeton, "kaz", null))))
    }

    @Test
    fun unAutreCodeNestPasUneCarte() {
        for (texte in listOf(
            "https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard",
            "KREYOLKEYB:C:3:$jeton::kaz",
            "KREYOLKEYB:C:2:pasunjeton::kaz",
            "KREYOLKEYB:C:2:$jeton::",
            "KREYOLKEYB:C:2:$jeton:douze:Kaz",
            "KREYOLKEYB:D:2:0123",
            ""
        )) {
            assertNull(texte, Cession.lireRemise(texte))
            assertNull(texte, Cession.lireDemande(texte))
        }
    }

    /** Un téléphone en 35.0.x parle la version 1 : on le reconnaît pour le dire. */
    @Test
    fun laVersionUnEstReconnue() {
        assertTrue(Cession.estAncienneVersion("KREYOLKEYB:O:1:$jeton:1800000000::kaz"))
        assertTrue(Cession.estAncienneVersion("KREYOLKEYB:R:1:$jeton"))
        assertFalse(Cession.estAncienneVersion(Cession.demande(jeton)))
        assertNull(Cession.lireRemise("KREYOLKEYB:O:1:$jeton:1800000000::kaz"))
    }

    @Test
    fun lesJetonsNeSeRepetentPas() {
        val jetons = List(500) { Cession.nouveauJeton() }
        assertEquals(500, jetons.toSet().size)
        assertTrue(jetons.all { it.length == 16 && it.all { c -> c in "0123456789abcdef" } })
    }

    /** Une demande vit une semaine, puis ne peut plus rien recevoir. */
    @Test
    fun lesDemandesPerimeesSOublient() {
        val maintenant = 1_800_000_000L
        val brut = "$jeton@${maintenant - 3600},fedcba9876543210@${maintenant - Cession.VIE_DEMANDE_S - 1},abime"
        assertEquals(listOf(jeton), Cession.demandesValides(brut, maintenant).map { it.first })
    }

    /**
     * Les remises en attente survivent à l'appli fermée : c'est ce qui évite
     * qu'une carte sortie du carnet se perde parce qu'on a fermé l'écran.
     */
    @Test
    fun lesRemisesSeRelisentEtExpirent() {
        val maintenant = 1_800_000_000L
        val gardee = Cession.Remise(jeton, "kat", 4, maintenant - 3600, lieu = Lieu.MAMELLES.ordinal)
        val perimee = Cession.Remise("fedcba9876543210", "kaz", null, maintenant - Cession.VIE_REMISE_S - 1)
        val relues = Cession.remisesValides(Cession.encoderRemises(listOf(gardee, perimee)), maintenant)
        assertEquals(listOf(gardee), relues)
        assertEquals(emptyList<Cession.Remise>(), Cession.remisesValides("pas du json", maintenant))
    }

    /** Le cadeau n'est pas un jeu : il ne compte pas dans la série des six jeux. */
    @Test
    fun leCadeauNestPasUnJeu() {
        assertFalse(JeuCarte.CADEAU in JeuCarte.JEUX)
        assertEquals(6, JeuCarte.JEUX.size)
        assertNotEquals(JeuCarte.CADEAU, JeuCarte.parId("ac"))
        assertEquals(JeuCarte.CADEAU, JeuCarte.parId("cd"))
    }

    /** Le code d'une carte de LuxKeyb ne se lit pas ici comme une carte kréyòl. */
    @Test
    fun unCodeDeLuxKeybNestPasUneCarte() {
        assertNull(Cession.lireRemise("LUXKEYB:C:2:$jeton::Kaz"))
        assertNull(Cession.lireDemande("LUXKEYB:D:2:$jeton"))
    }
}
