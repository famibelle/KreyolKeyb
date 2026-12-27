package com.example.kreyolkeyboard

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.lyannaj.LyannajFragment
import com.example.kreyolkeyboard.lyannaj.LyannajSession
import com.example.kreyolkeyboard.lyannaj.Roue
import com.example.kreyolkeyboard.lyannaj.RoueDeLettres
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lyannaj sur la table, joué par de vrais gestes sur la roue. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableLyannajTest : BancDeTable<LyannajFragment>("lyannaj", { LyannajFragment() }) {

    private val memoire get() = appeler("getMemoire") as LyannajFragment.Partie
    private val roue get() = champ<RoueDeLettres>("roue")
    private val bandeau get() = champ<TextView>("bandeau").text.toString()
    private val session get() = memoire.session!!

    private fun poser() {
        memoire.session = LyannajSession(
            Roue("koulè", "lèkuo".toList(), listOf("klè", "kou", "lou", "koulè"), setOf("koul"))
        )
        memoire.choisi = "klè"
        appeler("installer")
        attendre(50)
    }

    private fun rangs(mot: String): List<Int> {
        val pris = mutableListOf<Int>()
        mot.forEach { c -> pris += session.ordre.indices.first { session.ordre[it] == c && it !in pris } }
        return pris
    }

    private fun evenement(action: Int, x: Float, y: Float, debut: Long): Boolean {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        return roue.dispatchTouchEvent(e).also { e.recycle() }
    }

    /** Trace [mot] d'un seul trait, en passant par le centre de la roue entre deux lettres. */
    private fun tracer(mot: String, photo: String? = null) = tracer(rangs(mot), photo)

    private fun tracer(chemin: List<Int>, photo: String? = null) {
        val debut = SystemClock.uptimeMillis()
        val cx = roue.width / 2f
        val cy = roue.height / 2f
        evenement(MotionEvent.ACTION_DOWN, roue.xDe(chemin[0]), roue.yDe(chemin[0]), debut)
        chemin.drop(1).forEach { i ->
            evenement(MotionEvent.ACTION_MOVE, cx, cy, debut)
            evenement(MotionEvent.ACTION_MOVE, roue.xDe(i), roue.yDe(i), debut)
            attendre(16)
        }
        if (photo != null) capturer(decor, photo)
        evenement(MotionEvent.ACTION_UP, roue.xDe(chemin.last()), roue.yDe(chemin.last()), debut)
        attendre(32)
    }

    private fun toucherLettre(i: Int) {
        val debut = SystemClock.uptimeMillis()
        evenement(MotionEvent.ACTION_DOWN, roue.xDe(i), roue.yDe(i), debut)
        evenement(MotionEvent.ACTION_UP, roue.xDe(i), roue.yDe(i), debut)
        attendre(32)
    }

    @Test
    fun unTraitEcritLeMot() {
        poser()
        capturer(decor, "0_plateau")
        assertTrue(bandeau, bandeau.startsWith("3 lettres : "))
        tracer("kou", "1_trait")
        assertEquals(setOf("kou"), session.trouves)
        assertTrue(Carnet.contient(ctx, "kou"))
        attendre(250)
        capturer(decor, "2_trouve")

        // Un mot qui n'y est pas ne coûte rien.
        tracer("kol")
        assertTrue(bandeau, bandeau.contains("n'est pas dans la grille"))
        assertEquals(1, session.trouves.size)

        // Un mot juste que la grille ne demande pas fait aussi sa carte.
        tracer("koul")
        assertEquals(setOf("koul"), session.enPlus)
        assertTrue(Carnet.contient(ctx, "koul"))

        // Le bandeau revient seul au sens du mot cherché.
        attendre(2_800)
        assertTrue(bandeau, bandeau.startsWith("3 lettres : "))
    }

    @Test
    fun revenirEnArriereDefaitLaDerniereLettre() {
        poser()
        val (k, o, u) = rangs("kou")
        val l = rangs("l").first()
        tracer(listOf(k, o, l, o, u))
        assertEquals(setOf("kou"), session.trouves)
    }

    @Test
    fun onPeutToucherLesLettresUneAUne() {
        poser()
        rangs("kou").forEach { toucherLettre(it) }
        assertEquals("proposé seul une fois complet", setOf("kou"), session.trouves)
        // Un mot que la grille n'attend pas se propose en retouchant la dernière.
        rangs("koul").forEach { toucherLettre(it) }
        assertTrue(session.enPlus.isEmpty())
        toucherLettre(rangs("koul").last())
        assertEquals(setOf("koul"), session.enPlus)
    }

    @Test
    fun horsDesLettresLEcranGardeLeDoigt() {
        poser()
        assertFalse(evenement(MotionEvent.ACTION_DOWN, roue.width / 2f, roue.height / 2f, SystemClock.uptimeMillis()))
    }

    @Test
    fun lIndiceEcritLeMotChoisiSansDonnerDeCarte() {
        poser()
        val indice = champ<View>("btnIndice")
        appeler("choisir", "lou")
        repeat(3) { toucher(indice) }
        assertEquals(setOf("lou"), session.montres)
        assertFalse(Carnet.contient(ctx, "lou"))
        assertEquals("on passe au mot suivant", "klè", memoire.choisi)
    }

    @Test
    fun uneRotationGardeLaPartiePuisLeBilan() {
        poser()
        tracer("klè")
        tourner()
        assertEquals(setOf("klè"), session.trouves)
        listOf("kou", "lou", "koulè").forEach { tracer(it) }
        assertTrue(memoire.finie)
        assertFalse("la roue ne se prend plus", evenement(
            MotionEvent.ACTION_DOWN, roue.xDe(0), roue.yDe(0), SystemClock.uptimeMillis()
        ))
        appeler("montrerLeBilan")
        attendre(900)
        assertTrue(bilan("4_bilan").contains("4 / 4"))
        tourner()
        assertTrue("la rotation rouvre le bilan", bilan("4_bilan").contains("4 / 4"))
    }

    @Test
    fun uneEtapeDuVoyageSOuvreASaDifficulteEtSeFranchit() {
        val etape = com.example.kreyolkeyboard.voyage.Voyage.ETAPES
            .first { it.jeu == com.example.kreyolkeyboard.carnet.JeuCarte.LYANNAJ && it.palier != 1 }
        ctx.getSharedPreferences("kreyol_voyage_prefs", android.content.Context.MODE_PRIVATE).edit().apply {
            (1 until etape.numero).forEach { putInt("e_$it", 1) }
        }.commit()
        com.example.kreyolkeyboard.voyage.Voyage.lancer(ctx, etape.numero)
        val jeu = LyannajFragment()
        activite.supportFragmentManager.beginTransaction()
            .replace(android.R.id.content, jeu, "etape").commitNow()
        fragment = jeu
        attendre(500)
        assertEquals(etape.palier, memoire.difficulte.level)
        session.roue.cibles.forEach { tracer(it) }
        assertTrue(com.example.kreyolkeyboard.voyage.Voyage.franchie(ctx, etape.numero))
    }

    /** Sept lettres et six mots : la roue reste entière à l'écran, ses lettres assez grandes. */
    @Test
    fun leNiveauDifficileTient() {
        memoire.difficulte = com.example.kreyolkeyboard.crossword.CrosswordDifficulty.DIFFICILE
        appeler("nouvelleRoue")
        attendre(100)
        capturer(decor, "3_difficile")
        assertEquals(6, session.roue.cibles.size)
        val pas = Math.hypot((roue.xDe(0) - roue.xDe(1)).toDouble(), (roue.yDe(0) - roue.yDe(1)).toDouble())
        assertTrue("$pas", pas / ctx.resources.displayMetrics.density >= 48)
        assertTrue((fragment.requireView() as ViewGroup).getChildAt(0).height > 0)
    }
}
