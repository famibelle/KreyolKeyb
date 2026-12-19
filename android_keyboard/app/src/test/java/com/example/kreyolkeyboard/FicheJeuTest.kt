package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.FicheJeu
import com.example.kreyolkeyboard.carnet.Rarete
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * La fiche d'un jeu (idées 29 et 30), mesurée sur les actifs livrés.
 *
 * Deux choses s'y vérifient, et la seconde est le cœur de l'idée 30 : une
 * promesse affichée dans l'application doit pouvoir être **démentie par un
 * test**, sinon ce n'est pas une promesse mais une décoration.
 *
 * `FicheJeu.garantie` ne rend un palier que si **toutes** les grilles le
 * tiennent. Le résultat est donc calculé, jamais écrit en dur : l'écran ne
 * peut pas mentir. Ce que ce test ajoute, c'est de **figer la mesure du
 * jour**, pour qu'une régénération qui déplacerait la courbe se voie ici
 * plutôt que de dégrader la fiche en silence.
 *
 * **Ce que la mesure dit aujourd'hui : aucune garantie n'est tenable.**
 * 64 des 180 grilles de Mokwaré ne contiennent que des mots communs, et une
 * grille de Mo an plas sur 180 également. La fiche n'affiche donc aucune
 * ligne de garantie, ce qui est le comportement voulu : mieux vaut ne rien
 * promettre que promettre à peu près.
 */
class FicheJeuTest {

    private fun actif(nom: String): String {
        val fichier = File("src/main/assets/$nom")
        assertTrue("$nom manquant", fichier.exists())
        return fichier.readText()
    }

    /** Les formes du dictionnaire dans l'ordre : la position est le rang. */
    private val rangs: Map<String, Int> by lazy {
        val tableau = org.json.JSONArray(actif("creole_dict.json"))
        val m = HashMap<String, Int>(tableau.length())
        for (i in 0 until tableau.length()) m[tableau.getJSONArray(i).getString(0)] = i
        m
    }

    private fun rarete(mot: String) = Rarete.pourRang(rangs[mot])

    /** Les mots de chaque grille d'un actif de grilles. */
    private fun grilles(nom: String): List<List<String>> {
        val tableau = JSONObject(actif(nom)).getJSONArray("grilles")
        return (0 until tableau.length()).map { i ->
            val mots = tableau.getJSONObject(i).getJSONArray("mots")
            (0 until mots.length()).map { k -> mots.getJSONObject(k).getString("f") }
        }
    }

    // ------------------------------------------------------------------
    // Le mécanisme de la garantie, sans actif.
    // ------------------------------------------------------------------

    @Test
    fun `une garantie n'est rendue que si toutes les grilles la tiennent`() {
        // La garantie est le plus bas des meilleurs paliers : ici une grille
        // plafonne à peu commun, donc c'est tout ce qu'on peut promettre,
        // même si l'autre monte jusqu'à très rare.
        val toutes = listOf(
            listOf(Rarete.COMMUN, Rarete.PEU_COMMUN),
            listOf(Rarete.PEU_COMMUN, Rarete.TRES_RARE)
        )
        assertEquals(Rarete.PEU_COMMUN, FicheJeu.garantie(toutes))

        // Toutes montent à rare : la promesse monte avec elles.
        assertEquals(
            Rarete.RARE,
            FicheJeu.garantie(listOf(listOf(Rarete.COMMUN, Rarete.RARE), listOf(Rarete.RARE, Rarete.TRES_RARE)))
        )

        // Une seule grille sans rien au-dessus du commun suffit à tout annuler.
        val uneSeuleFaible = toutes + listOf(listOf(Rarete.COMMUN, Rarete.COMMUN))
        assertNull(FicheJeu.garantie(uneSeuleFaible))
    }

    @Test
    fun `le commun n'est pas une promesse`() {
        // Le palier le plus bas : l'annoncer n'apprendrait rien à personne.
        assertNull(FicheJeu.garantie(listOf(listOf(Rarete.COMMUN), listOf(Rarete.COMMUN))))
    }

    @Test
    fun `sans grilles, pas de garantie`() {
        assertNull(FicheJeu.garantie(emptyList()))
    }

    // ------------------------------------------------------------------
    // La mesure sur les actifs livrés.
    // ------------------------------------------------------------------

    @Test
    fun `aucune garantie n'est tenable sur les grilles livrees`() {
        for (nom in listOf("creole_crossword.json", "creole_chassecroise.json")) {
            val g = grilles(nom)
            assertTrue("$nom : pas de grilles", g.size >= 90)
            val toutesCommunes = g.count { grille -> grille.all { rarete(it) == Rarete.COMMUN } }
            assertTrue(
                "$nom : si plus aucune grille n'est toute commune, la garantie de " +
                    "l'idée 30 devient tenable et la fiche doit l'afficher — relire la mesure " +
                    "dans le KDoc de FicheJeu avant de toucher à ce test",
                toutesCommunes > 0
            )
            assertNull(
                "$nom : la garantie doit rester nulle tant qu'une grille est toute commune",
                FicheJeu.garantie(g.map { grille -> grille.map { rarete(it) } })
            )
        }
    }

    @Test
    fun `la repartition des grilles suit encore l'ancienne courbe`() {
        // Les grilles ont été engendrées sur la table CC BY-SA seule (622 mots
        // glosés), avant Chalviraj : leur vivier suit donc encore la courbe
        // mesurée à l'époque, 42 / 28 / 20 / 10, et non les 23 / 28 / 23 / 26
        // du vivier élargi. C'est ce décalage que le point G de
        // `IDEES-A-EXPLORER.md` demande de trancher ; il se lit ici.
        val attendu = mapOf(
            "creole_crossword.json" to listOf(49, 27, 15, 9),
            "creole_chassecroise.json" to listOf(42, 28, 20, 10)
        )
        for ((nom, parts) in attendu) {
            val mots = grilles(nom).flatten().toSet()
            val n = mots.size
            Rarete.values().forEachIndexed { i, r ->
                val part = 100 * mots.count { rarete(it) == r } / n
                assertTrue(
                    "$nom, ${r.name} : $part % attendu vers ${parts[i]} % " +
                        "(une régénération a déplacé la courbe du jeu)",
                    kotlin.math.abs(part - parts[i]) <= 4
                )
            }
        }
    }

    @Test
    fun `Fraz a twou ne peut pas donner de carte rare`() {
        // Ses réponses sont tirées dans une bande de fréquence (5 à 150), donc
        // aucune ne passe le rang 2 000. Même constat que CarnetRareteTest, vu
        // ici du côté de la fiche : c'est pourquoi ce jeu n'a ni garantie ni
        // ligne « cartes par grille ».
        val items = JSONObject(actif("creole_cloze.json")).getJSONArray("items")
        val reponses = (0 until items.length()).mapTo(HashSet()) { items.getJSONObject(it).getString("a") }
        assertTrue("trop peu de réponses", reponses.size >= 200)
        val rares = reponses.count { rarete(it).ordinal >= Rarete.RARE.ordinal }
        assertEquals("Fraz a twou ne devrait donner aucune carte rare", 0, rares)
    }
}
