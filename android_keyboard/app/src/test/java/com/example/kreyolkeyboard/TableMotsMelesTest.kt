package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.view.MotionEvent
import android.view.View
import android.widget.GridView
import com.example.kreyolkeyboard.wordsearch.CouleursDesMots
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import com.example.kreyolkeyboard.wordsearch.WordSearchWord

/** Les Mots Mêlés au surligneur (27.20.0, d'après `GeluleWuertsichTest` de LuxKeyb). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableMotsMelesTest : BancDeTable<SettingsActivity.WordSearchFragment>("meles", { SettingsActivity.WordSearchFragment() }) {

    private val memoire get() = appeler("getMemoire") as SettingsActivity.WordSearchFragment.Partie
    private val grille get() = champ<GridView>("gridView")
    private val puzzle get() = memoire.puzzle!!
    private fun teinte(case: Int) = appeler("teinte", case) as Int?

    private fun geste(action: Int, case: View) {
        val (x, y) = case.x + case.width / 2f to case.y + case.height / 2f
        val e = MotionEvent.obtain(0L, 0L, action, x, y, 0)
        grille.dispatchTouchEvent(e)
        e.recycle()
        attendre(16)
    }

    private fun tracer(cases: List<Int>, photo: String? = null) {
        geste(MotionEvent.ACTION_DOWN, grille.getChildAt(cases.first()))
        cases.drop(1).forEach { geste(MotionEvent.ACTION_MOVE, grille.getChildAt(it)) }
        if (photo != null) capturer(decor, photo)
        geste(MotionEvent.ACTION_UP, grille.getChildAt(cases.last()))
    }

    private fun cases(mot: WordSearchWord) = mot.cases(puzzle.gridSize)

    @Test
    fun chaqueMotPrendSaCouleur() {
        capturer(decor, "0_plateau")
        val (un, deux) = puzzle.words
        tracer(cases(un), "1_trace")
        attendre(200)
        capturer(decor, "2_trouve")
        assertEquals(listOf(0), memoire.ordre)
        assertEquals(0, teinte(cases(un).first()))
        assertEquals(un.word.length * 10, memoire.score)
        assertTrue(Carnet.contient(ctx, un.canonical))
        attendre(1_500)

        // À rebours aussi, et dans sa propre couleur.
        tracer(cases(deux).reversed())
        attendre(1_500)
        assertEquals(listOf(0, 1), memoire.ordre)
        assertNotEquals(CouleursDesMots.fond(0), CouleursDesMots.fond(1))
        capturer(decor, "3_deux_mots")

        // Retracé, un mot trouvé ne compte pas deux fois ; c'est un tracé pour rien.
        val score = memoire.score
        tracer(cases(un))
        assertEquals(score, memoire.score)
        assertEquals(1, memoire.ratees)

        // Une rotation garde les mots et leurs couleurs.
        tourner()
        assertEquals(1, teinte(cases(deux).last { it !in cases(un) }))
        assertTrue(grille.adapter is WordSearchGridAdapter)
        capturer(decor, "4_apres_rotation")
    }

    @Test
    fun leSystemeReprendLeGeste() {
        val mot = puzzle.words.first()
        cases(mot).forEachIndexed { i, c ->
            geste(if (i == 0) MotionEvent.ACTION_DOWN else MotionEvent.ACTION_MOVE, grille.getChildAt(c))
        }
        geste(MotionEvent.ACTION_CANCEL, grille.getChildAt(cases(mot).last()))
        assertTrue("un geste annulé ne trouve rien", memoire.ordre.isEmpty())
        assertEquals(0, memoire.ratees)
    }

    @Test
    fun leBilan() {
        puzzle.words.toList().forEach { tracer(cases(it)); attendre(100) }
        assertTrue(memoire.finie)
        appeler("montrerLeBilan")
        attendre(900)
        val textes = bilan("5_bilan")
        assertTrue(textes.contains("${memoire.score}"))
        puzzle.words.forEach { assertTrue(it.canonical, textes.contains(it.canonical)) }
    }
}
