package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Lieu
import com.example.kreyolkeyboard.carnet.Rarete
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

/**
 * L'album des paysages peut être rempli : chacune de ses cases (trente
 * lieux, quatre raretés) a au moins un mot du vivier qui y tombe.
 *
 * Une case sans mot serait un album qu'on ne finit jamais, sans que rien ne
 * le dise. C'est le vivier qui décide, pas le code : une régénération du
 * dictionnaire ou des gloses peut vider une case, et ce test la voit.
 */
class PaysagesAlbumTest {

    private fun plier(mot: String): String =
        Normalizer.normalize(mot.lowercase(), Normalizer.Form.NFD).replace("\\p{Mn}+".toRegex(), "")

    private fun actif(nom: String): String {
        val fichier = File("src/main/assets/$nom")
        assertTrue("$nom manquant", fichier.exists())
        return fichier.readText()
    }

    @Test
    fun `chaque case de l'album a au moins un mot`() {
        val table = JSONObject(actif("creole_translations.json")).getJSONObject("translations")
        val glosees = HashSet<String>()
        table.keys().forEach { glosees.add(plier(it)) }
        val dico = JSONArray(actif("creole_dict.json"))
        // Le vivier entier, avec les gloses de Chalviraj : ce qui peut devenir une carte aujourd'hui.
        val chalviraj = JSONObject(actif("creole_gloses_chalviraj.json"))
        val vivier = HashSet(glosees)
        (chalviraj.optJSONObject("translations") ?: chalviraj).keys().forEach { vivier.add(plier(it)) }
        // Les cartes gagnées depuis le départ pour la pêche : tous les lieux.
        val actuelles = HashSet<Pair<Lieu, Rarete>>()
        // Celles gagnées depuis que le crabe a rejoint la mangrove.
        val dernieres = HashSet<Pair<Lieu, Rarete>>()
        // Celles gagnées depuis le train de la canne : quarante lieux.
        val courantes = HashSet<Pair<Lieu, Rarete>>()
        // Les cartes gagnées après la première bascule : trente-deux lieux, cent vingt-huit cases.
        val cases = HashSet<Pair<Lieu, Rarete>>()
        // Celles gagnées avant : les trente premiers lieux, comme avant la Datcha et les Mamelles.
        val anciennes = HashSet<Pair<Lieu, Rarete>>()
        for (i in 0 until dico.length()) {
            val forme = dico.getJSONArray(i).getString(0)
            if (plier(forme) in vivier) {
                courantes += Lieu.courant(forme) to Rarete.pourRang(i)
                actuelles += Lieu.actuel(forme) to Rarete.pourRang(i)
                dernieres += Lieu.dernier(forme) to Rarete.pourRang(i)
            }
            if (plier(forme) in glosees) {
                cases += Lieu.nouveau(forme) to Rarete.pourRang(i)
                anciennes += Lieu.du(forme) to Rarete.pourRang(i)
            }
        }
        val actuellesManquantes = Lieu.values().flatMap { l -> Rarete.values().map { l to it } }.filter { it !in actuelles }
        assertEquals("cases de l'album sans aucun mot : $actuellesManquantes", emptyList<Pair<Lieu, Rarete>>(), actuellesManquantes)
        assertEquals("cases vidées par la dernière bascule", emptySet<Pair<Lieu, Rarete>>(), actuelles - dernieres)
        val courantesManquantes = Lieu.values().take(Lieu.COURANTS).flatMap { l -> Rarete.values().map { l to it } }.filter { it !in courantes }
        assertEquals("cases des quarante lieux sans aucun mot : $courantesManquantes", emptyList<Pair<Lieu, Rarete>>(), courantesManquantes)
        val manquantes = Lieu.values().take(32).flatMap { l -> Rarete.values().map { l to it } }.filter { it !in cases }
        assertEquals("cases des trente-deux lieux sans aucun mot : $manquantes", emptyList<Pair<Lieu, Rarete>>(), manquantes)
        val anciennesManquantes = Lieu.values().take(Lieu.ANCIENS).flatMap { l -> Rarete.values().map { l to it } }.filter { it !in anciennes }
        assertEquals("cases des trente lieux sans aucun mot : $anciennesManquantes", emptyList<Pair<Lieu, Rarete>>(), anciennesManquantes)
    }
}
