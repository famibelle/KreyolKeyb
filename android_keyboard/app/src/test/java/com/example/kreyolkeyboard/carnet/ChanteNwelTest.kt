package com.example.kreyolkeyboard.carnet

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer
import java.util.Calendar

/**
 * Le calendrier de Chanté Nwèl : ses dates, et surtout ses vingt-quatre mots.
 *
 * Test JVM simple, qui lit les actifs livrés comme `CarnetRareteTest` : ce
 * qu'il garde n'a pas besoin d'Android. La règle du carnet d'idées était que
 * les mots sortent des tables de gloses livrées et ne soient jamais écrits à
 * la main ; sans ce test, un mot inventé ou mal accentué ne se verrait qu'au
 * jour où sa case s'ouvre, c'est-à-dire une fois par an.
 */
class ChanteNwelTest {

    private val actifs = File("src/main/assets")

    private fun table(nom: String): Map<String, String> {
        val o = JSONObject(File(actifs, nom).readText())
        val t = if (o.has("translations")) o.getJSONObject("translations") else o
        val out = HashMap<String, String>()
        for (k in t.keys()) {
            val v = t.get(k)
            val g = if (v is JSONObject) v.optString("g", "") else v.toString()
            if (g.isNotBlank()) out[k] = g
        }
        return out
    }

    private fun gloses(): Map<String, String> {
        val m = HashMap<String, String>()
        m.putAll(table("creole_gloses_chalviraj.json"))
        m.putAll(table("creole_translations.json"))
        return m
    }

    private fun dictionnaire(): List<String> {
        val a = org.json.JSONArray(File(actifs, "creole_dict.json").readText())
        return (0 until a.length()).map { a.getJSONArray(it).getString(0) to a.getJSONArray(it).getInt(1) }
            .sortedByDescending { it.second }.map { it.first }
    }

    private fun le(an: Int, mois: Int, jour: Int): Calendar =
        Calendar.getInstance().apply { set(an, mois, jour, 12, 0, 0) }

    @Test
    fun `vingt-quatre cases, vingt-quatre mots distincts`() {
        assertEquals(24, ChanteNwel.MOTS.size)
        assertEquals("deux cases donneraient la même carte", 24, ChanteNwel.MOTS.toSet().size)
        assertTrue("aucun mot vide", ChanteNwel.MOTS.none { it.isBlank() })
    }

    /**
     * La règle du carnet d'idées : aucun des vingt-quatre n'est écrit à la
     * main. Chacun est une forme du dictionnaire livré **et** porte une glose
     * dans l'une des deux tables, sans quoi [Carnet.ajouter] refuserait la
     * carte et la case s'ouvrirait sur rien.
     */
    @Test
    fun `les vingt-quatre mots viennent des actifs livres`() {
        val dico = dictionnaire().toSet()
        val gl = gloses()
        val absents = ChanteNwel.MOTS.filter { it !in dico }
        val sansGlose = ChanteNwel.MOTS.filter { it !in gl }
        assertTrue("hors du dictionnaire livré : $absents", absents.isEmpty())
        assertTrue("sans glose, donc refusés par le carnet : $sansGlose", sansGlose.isEmpty())
    }

    /**
     * L'accent compte : `desanm` n'est pas `désanm`. Le dictionnaire est la
     * référence, et une case écrite sans accent tomberait sur une autre forme
     * ou sur rien du tout.
     */
    @Test
    fun `les mots sont ecrits comme le dictionnaire les ecrit`() {
        val dico = dictionnaire().toSet()
        fun plie(m: String) = Normalizer.normalize(m, Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "").lowercase()
        ChanteNwel.MOTS.forEach { mot ->
            val memePlie = dico.filter { plie(it) == plie(mot) }
            assertTrue("$mot : aucune forme au dictionnaire", memePlie.isNotEmpty())
            assertTrue(
                "$mot n'est pas écrit comme le dictionnaire, qui a $memePlie",
                mot in memePlie
            )
        }
    }

    /** Le dernier jour est Nwèl, et le premier son mois. */
    @Test
    fun `la liste raconte la saison`() {
        assertEquals("désanm", ChanteNwel.MOTS.first())
        assertEquals("nwèl", ChanteNwel.MOTS.last())
    }

    @Test
    fun `les cases s'ouvrent au fil de decembre`() {
        assertEquals(0, ChanteNwel.dernierOuvrable(le(2026, Calendar.NOVEMBER, 30)))
        assertEquals(1, ChanteNwel.dernierOuvrable(le(2026, Calendar.DECEMBER, 1)))
        assertEquals(19, ChanteNwel.dernierOuvrable(le(2026, Calendar.DECEMBER, 19)))
        assertEquals(24, ChanteNwel.dernierOuvrable(le(2026, Calendar.DECEMBER, 24)))
        assertEquals("après le 24, la grille est entière", 24,
            ChanteNwel.dernierOuvrable(le(2026, Calendar.DECEMBER, 31)))
    }

    /**
     * Une case oubliée attend : c'est la doctrine du portage, et elle se
     * traduit par une fenêtre de rattrapage jusqu'au 6 janvier.
     */
    @Test
    fun `une case oubliee attend jusqu'au 6 janvier`() {
        assertEquals(24, ChanteNwel.dernierOuvrable(le(2027, Calendar.JANUARY, 3)))
        assertEquals(24, ChanteNwel.dernierOuvrable(le(2027, Calendar.JANUARY, 6)))
        assertEquals("le 7 janvier, la saison est close", 0,
            ChanteNwel.dernierOuvrable(le(2027, Calendar.JANUARY, 7)))
        assertFalse(ChanteNwel.actif(le(2027, Calendar.JANUARY, 7)))
        assertFalse(ChanteNwel.actif(le(2026, Calendar.JULY, 14)))
        assertTrue(ChanteNwel.actif(le(2026, Calendar.DECEMBER, 1)))
    }

    /**
     * Le calendrier n'est pas un jeu : il ne doit compter nulle part comme
     * tel, sans quoi les six cartes du hub, les séries et la fiche d'un jeu
     * se mettraient à parler d'un septième.
     */
    @Test
    fun `Chante Nwel n'est pas un jeu`() {
        assertFalse(JeuCarte.NWEL in JeuCarte.JEUX)
        assertEquals("un identifiant neuf, jamais réutilisé", JeuCarte.NWEL, JeuCarte.parId("nw"))
        assertEquals(6, JeuCarte.JEUX.size)
    }
}
