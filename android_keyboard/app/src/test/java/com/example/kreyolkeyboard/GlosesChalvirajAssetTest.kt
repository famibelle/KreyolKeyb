package com.example.kreyolkeyboard

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Contrôles de la seconde table de gloses (`creole_gloses_chalviraj.json`).
 *
 * Elle vient de `Dictionnaires/generate_gloses_chalviraj.py`, hors du build,
 * comme la première. Ce qui s'y joue en plus de ce que `TranslationAssetTest`
 * vérifie déjà tient en deux points, et ce sont les deux qui ont failli passer
 * inaperçus :
 *
 * - **la licence.** Chalviraj est en CC BY-NC-SA 4.0 là où les deux autres
 *   sources sont en CC BY-SA. Un actif qui annoncerait la mauvaise, ou qui
 *   perdrait son attribution, est une infraction que personne ne verrait à
 *   l'écran ;
 * - **la restauration des accents.** Une forme nue glosée est une forme que
 *   `AccentRestoration` laisse tranquille (`aUnSensPropre`). Glosée par
 *   mégarde, `manje` cesserait d'être corrigé en `manjé`, 64 occurrences du
 *   corpus contre 1, et rien ne le dirait.
 */
class GlosesChalvirajAssetTest {

    private fun charger(): JSONObject {
        val fichier = File("src/main/assets/creole_gloses_chalviraj.json")
        assertTrue(
            "creole_gloses_chalviraj.json manquant — lancez " +
                "Dictionnaires/generate_gloses_chalviraj.py",
            fichier.exists()
        )
        return JSONObject(fichier.readText())
    }

    private fun table(): JSONObject = charger().getJSONObject("translations")

    private fun tableBySa(): JSONObject {
        val fichier = File("src/main/assets/creole_translations.json")
        assertTrue("creole_translations.json manquant", fichier.exists())
        return JSONObject(fichier.readText()).getJSONObject("translations")
    }

    /** Le dictionnaire livré, forme → fréquence. */
    private fun dictionnaire(): Map<String, Int> {
        val fichier = File("src/main/assets/creole_dict.json")
        assertTrue("creole_dict.json manquant", fichier.exists())
        val tableau = JSONArray(fichier.readText())
        return (0 until tableau.length()).associate {
            val couple = tableau.getJSONArray(it)
            couple.getString(0) to couple.getInt(1)
        }
    }

    @Test
    fun `l'actif annonce la licence non commerciale et cite sa source`() {
        val racine = charger()
        assertTrue(
            "licence inattendue : ${racine.optString("licence")}",
            racine.optString("licence").contains("CC BY-NC-SA")
        )
        val sources = racine.getJSONArray("attribution")
        val texte = (0 until sources.length()).joinToString(" ") { sources.getString(it) }
        assertTrue("Chalviraj non citée", texte.contains("Chalviraj"))
        // La clause 3 de leurs conditions demande un lien actif, et l'actif est
        // ce qui le transporte jusqu'à l'écran.
        assertTrue("lien vers la source absent", texte.contains("chalviraj.com"))
        assertTrue(
            "licence absente de l'attribution",
            texte.contains("CC BY-NC-SA 4.0")
        )
    }

    @Test
    fun `le volume livre reste au-dessus du plancher`() {
        val table = table()
        // Mesuré à 2 208 formes le 5 décembre 2026 sur un export de 11 560
        // entrées. En dessous de 2 000, c'est l'export qui est tronqué ou le
        // dictionnaire qui a changé de graphie, pas la source qui a maigri.
        assertTrue("seulement ${table.length()} formes glosées", table.length() >= 2000)
    }

    @Test
    fun `chaque entree est affichable et porte le code de sa source`() {
        val table = table()
        val cles = table.keys()
        while (cles.hasNext()) {
            val mot = cles.next()
            val entree = table.getJSONObject(mot)

            val glose = entree.optString("g")
            assertTrue("« $mot » : glose vide", glose.isNotBlank())
            assertTrue("« $mot » : glose de ${glose.length} caractères", glose.length <= 120)

            assertEquals(
                "« $mot » : le code de source doit être C",
                "C", entree.optString("s")
            )
            // L'export livre l'adresse de la fiche par mot. C'est le lien que
            // le bouton « Voir sur Chalviraj » suit, et aucune règle ne le
            // devinerait : la seconde fiche d'un homographe s'appelle
            // `/mo/se-3`.
            assertTrue(
                "« $mot » : entrée sans adresse de fiche",
                entree.optString("u").startsWith("https://chalviraj.com/")
            )
        }
    }

    @Test
    fun `aucune glose ne repete le mot qu'elle traduit`() {
        val table = table()
        val cles = table.keys()
        val fautives = mutableListOf<String>()
        while (cles.hasNext()) {
            val mot = cles.next()
            val glose = table.getJSONObject(mot).getString("g")
            val plie = AccentTolerantMatcher.normalize(mot)
            if (glose.split(",").all { AccentTolerantMatcher.normalize(it.trim()) == plie }) {
                fautives.add(mot)
            }
        }
        assertTrue("glosés par eux-mêmes : $fautives", fautives.isEmpty())
    }

    @Test
    fun `la seconde table ne fait que combler les trous de la premiere`() {
        val table = table()
        val bySa = tableBySa()
        val doublons = mutableListOf<String>()
        val cles = table.keys()
        while (cles.hasNext()) {
            val mot = cles.next()
            if (bySa.has(mot)) doublons.add(mot)
        }
        // La table CC BY-SA est la mieux relue et elle garde ses formes :
        // Chalviraj ne vient que pour ce qu'elle ne couvre pas.
        //
        // Un doublon n'est pas dangereux à l'exécution, `lireTable` donnant la
        // priorité à la première table. Il dit autre chose : que la première a
        // été régénérée sans la seconde, qui la consomme. C'est la même chaîne
        // que pour les grilles et les phrases du carnet, et le même remède.
        assertTrue(
            "formes présentes dans les deux tables, la première a été " +
                "régénérée seule — relancez " +
                "Dictionnaires/generate_gloses_chalviraj.py : $doublons",
            doublons.isEmpty()
        )
    }

    @Test
    fun `aucune glose nouvelle n'empeche une restauration d'accent`() {
        val table = table()
        val dico = dictionnaire()

        // Les graphies du dictionnaire regroupées par forme pliée, comme
        // `SuggestionEngine.accentGroups` les tient.
        val groupes = HashMap<String, MutableList<Pair<String, Int>>>()
        for ((forme, frequence) in dico) {
            groupes.getOrPut(AccentTolerantMatcher.normalize(forme)) { mutableListOf() }
                .add(forme to frequence)
        }

        val perdues = mutableListOf<String>()
        val cles = table.keys()
        while (cles.hasNext()) {
            val mot = cles.next()
            // Seule une forme **nue** peut bloquer quelque chose : la règle
            // ne touche jamais un mot où l'utilisateur a tapé un accent.
            if (AccentTolerantMatcher.hasAccents(mot)) continue
            val groupe = groupes[AccentTolerantMatcher.normalize(mot)] ?: continue

            // La vraie règle, appelée deux fois : une fois comme si la forme
            // n'était pas glosée, une fois comme elle l'est maintenant. Si
            // les deux réponses diffèrent, la glose vient de coûter une
            // correction au clavier.
            val avant = AccentRestoration.choisir(mot, groupe, false, false)
            val apres = AccentRestoration.choisir(mot, groupe, false, true)
            if (avant != apres) perdues.add("$mot ($avant → $apres)")
        }
        assertTrue(
            "ces gloses éteignent la restauration des accents : $perdues",
            perdues.isEmpty()
        )
    }
}
