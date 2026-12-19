package com.example.kreyolkeyboard

import java.io.File
import java.text.Normalizer
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * La liste devant laquelle la restauration d'accents s'abstient.
 *
 * `AccentRestoration` renonce à accentuer un mot qui est déjà du français :
 * `se`, `le`, `de` sont aussi `sé`, `lé`, `dé` en kréyòl, et réécrire une
 * phrase française serait pire que ne rien faire. Jusqu'ici cette question
 * était posée au **dictionnaire français entier**, qui comptait 662 mots :
 * la confusion ne coûtait rien tant que ce dictionnaire restait minuscule.
 *
 * Elle coûterait cher dès qu'il grandit, et c'est tout l'objet de ce test.
 * Mesuré sur les 2 821 formes accentuées de `creole_dict.json` :
 *
 * | liste consultée | occurrences accentuées abandonnées |
 * |---|---|
 * | les 662 mots-outils | 9,5 % |
 * | Lexique 3.83 (125 653 formes) | 25,1 % |
 *
 * Soit la perte de `té`, `bèl`, `palé`, `gadé`, `mandé`, `rivé`, **sans
 * qu'aucun test n'échoue** et sans qu'aucune ligne de code n'ait l'air
 * fautive. Ce fichier est la seule chose qui s'y oppose : il vérifie que la
 * liste consultée reste courte, et que les mots du quotidien y échappent.
 */
class MotsOutilsFrancaisTest {

    private val actifs = File("src/main/assets")

    private fun motsOutils(): Set<String> {
        val t = JSONObject(File(actifs, "french_mots_outils.json").readText())
            .getJSONArray("mots")
        return (0 until t.length()).mapTo(HashSet()) { t.getString(it).lowercase() }
    }

    private fun nue(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD)
        .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }

    private fun formesAccentuees(): List<Pair<String, Int>> {
        val a = JSONArray(File(actifs, "creole_dict.json").readText())
        return (0 until a.length()).map { a.getJSONArray(it) }
            .map { it.getString(0) to it.getInt(1) }
            .filter { nue(it.first) != it.first }
    }

    @Test
    fun `la liste reste une liste de mots-outils, pas un lexique`() {
        val liste = motsOutils()
        assertTrue("liste vide : la restauration s'appliquerait partout", liste.size > 500)
        // Le jour où quelqu'un y verse Lexique, ce plafond le dira. Le seuil
        // est large : la liste peut gagner des mots-outils oubliés, pas des
        // dizaines de milliers de formes fléchies.
        assertTrue(
            "la liste a ${liste.size} mots : ce n'est plus une liste de mots-outils",
            liste.size <= 3_000
        )
    }

    @Test
    fun `les mots que les deux langues ecrivent pareil sont bien protegees`() {
        val liste = motsOutils()
        // `la`, `ou`, `a`, `me` n'y sont pas et n'ont pas à y être :
        // AccentRestoration.LONGUEUR_MINIMALE les écarte avant d'arriver ici.
        listOf("se", "le", "de", "ne", "ce", "et", "en", "un").forEach {
            assertTrue("$it devrait être protégé", it in liste)
        }
    }

    @Test
    fun `les mots kreyol du quotidien restent corrigeables`() {
        val liste = motsOutils()
        // Chacun est perdu si la restauration consulte le lexique français
        // entier : leur forme nue est un mot français rare ou régional
        // (rive, bel, pale, gade, mande, dot).
        listOf("té", "bèl", "palé", "gadé", "mandé", "rivé", "dòt").forEach {
            assertFalse(
                "$it ne doit pas être traité comme un mot français : sa correction serait abandonnée",
                nue(it).lowercase() in liste
            )
        }
    }

    @Test
    fun `la part d'occurrences abandonnees reste celle d'aujourd'hui`() {
        val liste = motsOutils()
        val accentuees = formesAccentuees()
        val total = accentuees.sumOf { it.second }
        val perdues = accentuees.filter { nue(it.first).lowercase() in liste }.sumOf { it.second }
        val part = 100.0 * perdues / total
        // Mesuré le 2026-12-19 : 9,5 %. Lexique entier en donnerait 25,1 %.
        assertEquals("part d'occurrences accentuées abandonnées", 9.5, part, 1.5)
    }
}
