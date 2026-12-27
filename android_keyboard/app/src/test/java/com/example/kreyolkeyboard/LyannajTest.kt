package com.example.kreyolkeyboard

import android.content.Context
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.lyannaj.LyannajData
import com.example.kreyolkeyboard.lyannaj.LyannajData.Reglage
import com.example.kreyolkeyboard.lyannaj.LyannajSession
import com.example.kreyolkeyboard.lyannaj.MotJouable
import com.example.kreyolkeyboard.lyannaj.Roue
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Les règles de Lyannaj, et les roues que le dictionnaire livré permet. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LyannajTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun uneLettreNeSertQuUneFois() {
        assertTrue(LyannajData.sEcritAvec("lou", "koulè"))
        assertFalse(LyannajData.sEcritAvec("kouk", "koulè"))
        // L'accent compte : è n'est pas é.
        assertFalse(LyannajData.sEcritAvec("klé", "koulè"))
    }

    @Test
    fun deuxMotsQuUnAccentSepareNeSontPasDemandesEnsemble() {
        val reserve = listOf("épi", "èpi", "pli", "pil", "lis").map { MotJouable(it, 5) }
        val roue = LyannajData.composer(reserve, "èpiléis", Reglage.FACILE, Random(1))!!
        assertFalse("épi" in roue.cibles && "èpi" in roue.cibles)
    }

    @Test
    fun troisIndicesMontrentUnMotSansLeDonner() {
        val s = LyannajSession(Roue("koulè", "koulè".toList(), listOf("lou", "koulè"), setOf("klè")))
        repeat(3) { assertTrue(s.donnerUneLettre("lou")) }
        assertFalse(s.donnerUneLettre("lou"))
        assertEquals(setOf("lou"), s.montres)
        assertEquals(LyannajSession.Verdict.DEJA_TROUVE, s.essayer("lou"))
        assertTrue(s.trouves.isEmpty())
        assertEquals(LyannajSession.Verdict.EN_PLUS, s.essayer("klè"))
        assertEquals(LyannajSession.Verdict.DEJA_EN_PLUS, s.essayer("klè"))
        assertEquals(LyannajSession.Verdict.INCONNU, s.essayer("kè"))
        assertFalse(s.finie)
        assertEquals(LyannajSession.Verdict.TROUVE, s.essayer("koulè"))
        assertTrue(s.finie)
    }

    /** Toutes les roues possibles, sur les actifs livrés : assez nombreuses, et toutes justes. */
    @Test
    fun lesRouesDuDictionnaireLivre() {
        val reserve = LyannajData.reserve(ctx)
        assertTrue("${reserve.size} mots", reserve.size > 1_500)
        Reglage.values().forEach { r ->
            val roues = reserve.filter { it.forme.length == r.lettres && it.frequence >= r.frequenceMin }
                .mapNotNull { LyannajData.composer(reserve, it.forme, r, Random(7)) }
            println("Lyannaj ${r.name} : ${roues.size} roues, ${roues.flatMap { it.cibles }.toSet().size} mots")
            assertTrue("${r.name} : ${roues.size} roues", roues.size >= 100)
            roues.forEach { roue ->
                assertEquals(r.mots, roue.cibles.toSet().size)
                assertEquals(roue.mot.toList().sorted(), roue.lettres.sorted())
                (roue.cibles + roue.enPlus).forEach {
                    assertTrue(it, LyannajData.sEcritAvec(it, roue.mot))
                    assertTrue("$it n'a pas de sens à lui", TranslationDictionary.aUnSensPropre(ctx, it))
                }
                assertTrue((roue.cibles intersect roue.enPlus).isEmpty())
            }
        }
    }

    @Test
    fun deuxRouesDeSuiteNeSeRepetentPas() {
        val tetes = List(20) { LyannajData.tirer(ctx, CrosswordDifficulty.FACILE)!!.mot }
        assertEquals(20, tetes.toSet().size)
    }
}
