package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.view.View
import android.widget.EditText
import com.example.kreyolkeyboard.mokarenaj.LetterState
import com.example.kreyolkeyboard.mokarenaj.color
import com.example.kreyolkeyboard.mokarenaj.encre

/** Mo an Karénaj sur la table (27.21.0, d'après `TableWuertrietTest` de LuxKeyb). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableMoAnKarenajTest : BancDeTable<SettingsActivity.MoKarenajFragment>("karenaj", { SettingsActivity.MoKarenajFragment() }) {

    private val memoire get() = appeler("getMemoire") as SettingsActivity.MoKarenajFragment.Partie
    private val champMot get() = champ<EditText>("editGuess")
    private val message get() = champ<View>("tvMessage")

    private fun jouer(mot: String) {
        champMot.setText(mot)
        appeler("submitGuess")
    }

    private fun lettresAffichees() = textes(champ("gridBoard")).map { it.text.toString() }.filter { it.length == 1 }

    @Test
    fun onEcritDansLaGrille() {
        capturer(decor, "0_plateau")
        memoire.targetWord = "lanmè"
        champMot.setText("lap")
        attendre(32)
        assertEquals(listOf("L", "A", "P"), lettresAffichees())
        capturer(decor, "1_frappe")

        // Trop court, inconnu, trop long : dit sous la grille, aucun essai compté.
        appeler("submitGuess")
        assertTrue(message.isShown)
        champMot.setText("lapl")
        assertFalse("la frappe efface le refus", message.isShown)
        jouer("zzzzz")
        attendre(32)
        capturer(decor, "2_refus")
        champMot.setText("gwadloup")
        assertTrue(message.isShown)
        assertEquals(0, memoire.currentAttempt)

        jouer("lapli")
        attendre(330)
        capturer(decor, "3_retournement")
        attendre(1_200)
        assertEquals(1, memoire.currentAttempt)
        assertEquals("", champMot.text.toString())
        jouer("lanmè")
        attendre(1_250)
        capturer(decor, "4_trouve")
        assertTrue(memoire.gagnee && memoire.gameOver)
        assertTrue(Carnet.contient(ctx, "lanmè"))
        appeler("montrerLeBilan")
        attendre(900)
        assertTrue(bilan("5_bilan").any { "2 èsèy" in it })
    }

    @Test
    fun unMotPerduNeFaitPasDeCarte() {
        memoire.targetWord = "lanmè"
        repeat(6) { jouer("lapli"); if (it < 5) attendre(1_200) }
        // L'écran tourne pendant que les tuiles se retournent : la fin se joue quand même.
        attendre(100)
        assertTrue(memoire.finEnAttente)
        tourner()
        assertFalse(memoire.finEnAttente)
        assertFalse(Carnet.contient(ctx, "lanmè"))
        attendre(900)
        val textes = bilan("6_perdu")
        assertTrue(textes.contains("Mo la té : LANMÈ"))
        assertFalse("pas d'étoiles sur une partie perdue", textes.any { "★" in it || "☆" in it })
        capturer(decor, "7_fini")
    }

    @Test
    fun lesTuilesSeLisent() {
        LetterState.values().forEach {
            val c = androidx.core.graphics.ColorUtils.calculateContrast(it.encre(), it.color())
            assertTrue("$it : $c", c >= 4.5)
        }
    }
}
