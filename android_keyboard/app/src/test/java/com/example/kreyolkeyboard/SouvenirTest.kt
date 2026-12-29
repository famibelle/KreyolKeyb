package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Fete
import com.example.kreyolkeyboard.carnet.Lieu
import com.example.kreyolkeyboard.carnet.Saison
import com.example.kreyolkeyboard.carnet.Souvenir
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Le calendrier de Guadeloupe des cartes, et le lieu tiré du mot. */
class SouvenirTest {

    @Test
    fun `le careme va de janvier a juin, l'hivernage de juillet a decembre`() {
        for (mois in 1..6) assertEquals(Saison.CAREME, Souvenir.du(2027, mois, 15).saison)
        for (mois in 7..12) assertEquals(Saison.HIVERNAGE, Souvenir.du(2027, mois, 15).saison)
    }

    @Test
    fun `les fetes fixes`() {
        assertEquals(Fete.NOUVEL_AN, Souvenir.du(2027, 1, 1).fete)
        assertEquals(Fete.VINGT_SEPT_MAI, Souvenir.du(2027, 5, 27).fete)
        assertEquals(Fete.TOUSSAINT, Souvenir.du(2027, 11, 1).fete)
        assertEquals(Fete.TOUSSAINT, Souvenir.du(2027, 11, 2).fete)
        assertEquals(Fete.CHANTE_NWEL, Souvenir.du(2027, 12, 1).fete)
        assertEquals(Fete.CHANTE_NWEL, Souvenir.du(2027, 12, 24).fete)
        assertNull(Souvenir.du(2027, 12, 25).fete)
        assertNull(Souvenir.du(2027, 5, 26).fete)
    }

    @Test
    fun `les jours gras suivent Paques`() {
        // Pâques 2027 tombe le 28 mars : mercredi des Cendres le 10 février.
        for (jour in 7..10) assertEquals(Fete.CARNAVAL, Souvenir.du(2027, 2, jour).fete)
        assertNull(Souvenir.du(2027, 2, 6).fete)
        assertNull(Souvenir.du(2027, 2, 11).fete)
        // Pâques 2026 tombait le 5 avril : mardi gras le 17 février.
        assertEquals(Fete.CARNAVAL, Souvenir.du(2026, 2, 17).fete)
    }

    @Test
    fun `un mot montre toujours le meme lieu, quelle que soit sa casse ou sa composition`() {
        assertEquals(Lieu.du("kréyòl"), Lieu.du("KRÉYÒL"))
        assertEquals(Lieu.du("kréyòl"), Lieu.du("kréyòl"))
    }

    @Test
    fun `l'empreinte est figee`() {
        // Changer l'ordre ou le nombre des lieux déplacerait les cartes déjà
        // gagnées : ce test casse avant.
        assertEquals(48, Lieu.values().size)
        assertEquals(48, Lieu.ACTUELS)
        assertEquals(40, Lieu.COURANTS)
        assertEquals(30, Lieu.ANCIENS)
        assertEquals("8576:", Lieu.GRAINE)
        assertEquals(Lieu.values()[Math.floorMod("8576:lanmè".hashCode(), 30)], Lieu.du("lanmè"))
        assertEquals(Lieu.GRANDE_ANSE, Lieu.values()[0])
        assertEquals(Lieu.FIGUIER_MAUDIT, Lieu.values()[14])
        assertEquals(Lieu.MEMORIAL_ACTE, Lieu.values()[29])
        assertEquals(Lieu.DATCHA, Lieu.values()[30])
        assertEquals(Lieu.MAMELLES, Lieu.values()[31])
        assertEquals(listOf(Lieu.TRAIN_CANNE, Lieu.CABROUETS, Lieu.PONT_RIVIERE_SALEE, Lieu.CHALANDS, Lieu.RUE_SCHOELCHER,
            Lieu.HYDRAVION, Lieu.MARCHE_TROIS_RIVIERES, Lieu.COURSE_CANOTS, Lieu.DEPART_PECHE, Lieu.CASE_PAILLE, Lieu.BAINS_DOLE,
            Lieu.FONTAINE_MARCHE, Lieu.RIVIERE_PERES, Lieu.RECOLTE_CACAO, Lieu.MASCARADE, Lieu.TAMBOURS), Lieu.values().drop(32))
    }

    @Test
    fun `les cartes gagnees apres la bascule ont leur propre empreinte, figee`() {
        assertEquals("244:", Lieu.GRAINE_32)
        assertEquals(Lieu.values()[("244:lanmè".hashCode() * -0x61c88647) ushr 27], Lieu.nouveau("lanmè"))
        assertEquals(Lieu.nouveau("kréyòl"), Lieu.nouveau("KRÉYÒL"))
    }

    @Test
    fun `les cartes gagnees depuis le train de la canne ont leur empreinte, figee`() {
        assertEquals("298063619:", Lieu.GRAINE_ANTAN)
        val h = ("298063619:lanmè".hashCode() * -0x61c88647).toLong() and 0xFFFFFFFFL
        assertEquals(Lieu.values()[((h * 40) shr 32).toInt()], Lieu.courant("lanmè"))
        assertEquals(Lieu.courant("kréyòl"), Lieu.courant("KRÉYÒL"))
        for ((mot, lieu) in listOf("kann" to Lieu.TRAIN_CANNE, "pon" to Lieu.PONT_RIVIERE_SALEE, "avyon" to Lieu.HYDRAVION,
            "machann" to Lieu.MARCHE_TROIS_RIVIERES, "kannòt" to Lieu.COURSE_CANOTS)) assertEquals(mot, lieu, Lieu.courant(mot))
    }

    @Test
    fun `les cartes gagnees depuis le depart pour la peche ont leur empreinte et leurs mots attitres, figes`() {
        assertEquals("24:", Lieu.GRAINE_48)
        val h = ("24:lanmè".hashCode() * -0x61c88647).toLong() and 0xFFFFFFFFL
        assertEquals(Lieu.values()[((h * 48) shr 32).toInt()], Lieu.actuel("lanmè"))
        for ((mot, lieu) in listOf("kann" to Lieu.TRAIN_CANNE, "pwason" to Lieu.DEPART_PECHE, "KAZ" to Lieu.CASE_PAILLE,
            "bengné" to Lieu.BAINS_DOLE, "lajan" to Lieu.FONTAINE_MARCHE, "rivyè" to Lieu.RIVIERE_PERES, "kako" to Lieu.RECOLTE_CACAO,
            "kannaval" to Lieu.MASCARADE, "tanbou" to Lieu.TAMBOURS,
            // Ce que racontent les magazines parus.
            "soup" to Lieu.PLACE_VICTOIRE, "papiyon" to Lieu.MARIE_GALANTE, "klendenden" to Lieu.GRAND_CUL_DE_SAC,
            "pongnèt" to Lieu.CASCADE_ECREVISSES, "kilibibi" to Lieu.DATCHA)) assertEquals(mot, lieu, Lieu.actuel(mot))
    }

    @Test
    fun `une carte gagnee avant une bascule garde son lieu`() {
        val bascule = 1_800_000_000_000L
        val basculeAntan = bascule + 1_000_000L
        val basculeScenes = basculeAntan + 1_000_000L
        val basculeCrabe = basculeScenes + 1_000_000L
        for (mot in listOf("lanmè", "kréyòl", "manjé", "zèl")) {
            assertEquals(Lieu.du(mot), Lieu.pour(mot, bascule - 1, bascule, basculeAntan, basculeScenes, basculeCrabe))
            assertEquals(Lieu.nouveau(mot), Lieu.pour(mot, bascule, bascule, basculeAntan, basculeScenes, basculeCrabe))
            assertEquals(Lieu.nouveau(mot), Lieu.pour(mot, basculeAntan - 1, bascule, basculeAntan, basculeScenes, basculeCrabe))
            assertEquals(Lieu.courant(mot), Lieu.pour(mot, basculeAntan, bascule, basculeAntan, basculeScenes, basculeCrabe))
            assertEquals(Lieu.courant(mot), Lieu.pour(mot, basculeScenes - 1, bascule, basculeAntan, basculeScenes, basculeCrabe))
            assertEquals(Lieu.actuel(mot), Lieu.pour(mot, basculeScenes, bascule, basculeAntan, basculeScenes, basculeCrabe))
            assertTrue(Lieu.du(mot).ordinal < Lieu.ANCIENS)
        }
    }

    @Test
    fun `le crabe rejoint la mangrove, et une carte deja gagnee ne bouge pas`() {
        val t = 1_800_000_000_000L
        fun krab(gagneeLe: Long) = Lieu.pour("krab", gagneeLe, t, t + 1, t + 2, t + 3)
        assertEquals(Lieu.MARIE_GALANTE, krab(t + 2))
        assertEquals(Lieu.GRAND_CUL_DE_SAC, krab(t + 3))
        assertEquals(Lieu.GRAND_CUL_DE_SAC, Lieu.dernier("KRAB"))
        // Aucun autre mot n'a changé de lieu ce jour-là.
        for (mot in listOf("lanmè", "klendenden", "pwason", "zuit")) assertEquals(mot, Lieu.actuel(mot), Lieu.dernier(mot))
    }
}
