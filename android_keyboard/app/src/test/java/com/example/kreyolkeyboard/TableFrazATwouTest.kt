package com.example.kreyolkeyboard

import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration

/**
 * Fraz a twou au doigt (27.17.0, d'après `GlisserTuileTest` et
 * `BilanWuertlueckTest` de LuxKeyb) : par les vrais gestes et les vraies
 * coordonnées, animations comprises.
 *
 * Avec `-Pplanche=<dossier>`, il garde les images de l'écran.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableFrazATwouTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.ClozeFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private lateinit var activite: SettingsActivity
    private lateinit var fragment: SettingsActivity.ClozeFragment
    private lateinit var memoire: SettingsActivity.ClozeFragment.Partie
    private lateinit var tuiles: List<Button>

    @Before
    fun ouvrir() {
        // Les animations durent leur vraie durée, au lieu de finir d'un coup.
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        TranslationDictionary.charger(ctx)
        activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        fragment = SettingsActivity.ClozeFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "fraz").commitNow()
        attendre(1_500)
        relire()
    }

    /** Reprend les prises sur le fragment affiché, le même ou celui d'après la rotation. */
    private fun relire() {
        memoire = appeler("getMemoire") as SettingsActivity.ClozeFragment.Partie
        @Suppress("UNCHECKED_CAST")
        tuiles = classe.getDeclaredField("tuiles").apply { isAccessible = true }.get(fragment) as List<Button>
    }

    private fun appeler(nom: String): Any? =
        classe.getDeclaredMethod(nom).apply { isAccessible = true }.invoke(fragment)

    /** Laisse passer [ms], image par image : d'un seul bond, une animation ne verrait qu'une trame. */
    private fun attendre(ms: Long) = repeat(((ms + 15) / 16).toInt()) { looper.idleFor(Duration.ofMillis(16)) }
    private fun trou() = appeler("boiteDuTrou") as RectF?
    private fun question() = memoire.round[memoire.questionIndex]
    private fun juste() = question().let { it.options.indexOf(it.answer) }
    private fun fausses() = question().options.indices.filter { it != juste() }

    private fun capturer(v: View, nom: String) {
        if (dossier == null) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(Color.parseColor("#757575")) }.let { v.draw(it) }
        File(dossier, "fraz").mkdirs()
        File(dossier, "fraz/$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun capturer(d: Dialog, nom: String) {
        if (dossier == null) return
        val v = d.findViewById<View>(R.id.feuille_bilan)
        v.measure(
            View.MeasureSpec.makeMeasureSpec(v.layoutParams.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.layoutParams.height, View.MeasureSpec.EXACTLY)
        )
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        capturer(v, nom)
    }

    private fun geste(v: View, action: Int, x: Float, y: Float, debut: Long) {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        v.dispatchTouchEvent(e)
        e.recycle()
    }

    private fun glisser(v: View, x: Float, y: Float, photo: () -> Unit = {}) {
        val o = IntArray(2).also { v.getLocationInWindow(it) }
        val x0 = o[0] + v.width / 2f
        val y0 = o[1] + v.height / 2f
        val debut = SystemClock.uptimeMillis()
        geste(v, MotionEvent.ACTION_DOWN, x0, y0, debut)
        for (k in 1..10) {
            geste(v, MotionEvent.ACTION_MOVE, x0 + (x - x0) * k / 10, y0 + (y - y0) * k / 10, debut)
            attendre(16)
            if (k == 9) photo()
        }
        geste(v, MotionEvent.ACTION_UP, x, y, debut)
    }

    private fun toucher(v: View) {
        val o = IntArray(2).also { v.getLocationInWindow(it) }
        val debut = SystemClock.uptimeMillis()
        geste(v, MotionEvent.ACTION_DOWN, o[0] + v.width / 2f, o[1] + v.height / 2f, debut)
        geste(v, MotionEvent.ACTION_UP, o[0] + v.width / 2f, o[1] + v.height / 2f, debut)
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun glisserToucherLacher() {
        val decor = activite.window.decorView
        capturer(decor, "0_plateau")
        val t = trou()
        assertNotNull("le trou a une place à l'écran", t)
        val fausse = fausses().first()

        // Lâchée loin du trou, elle revient : rien n'est jugé.
        glisser(tuiles[fausse], t!!.centerX(), t.bottom + 400f)
        attendre(600)
        assertEquals(0, memoire.ratees)
        assertEquals(0f, tuiles[fausse].translationX, 0.5f)
        assertTrue(tuiles[fausse].isEnabled)

        // Touchée, elle vole, n'entre pas et s'éteint : on peut réessayer.
        toucher(tuiles[fausse])
        attendre(1_200)
        assertFalse(memoire.answered)
        assertFalse("éteinte", tuiles[fausse].isEnabled)
        assertEquals(1, memoire.ratees)
        capturer(decor, "1_eteinte")

        // La bonne, glissée, complète la phrase, mais sans point ni carte.
        val premiere = question().answer
        val b = trou()!!
        glisser(tuiles[juste()], b.centerX(), b.centerY()) { capturer(decor, "2_glisse") }
        attendre(400)
        assertTrue(memoire.answered)
        assertEquals("trouvé par élimination : pas de point", 0, memoire.score)
        assertFalse(Carnet.contient(ctx, premiere))

        // La phrase suivante vient seule.
        attendre(3_000)
        assertEquals(1, memoire.questionIndex)
        assertFalse(memoire.answered)

        // Trouvée du premier coup : un point, et la carte si le mot est glosé.
        val seconde = question().answer
        toucher(tuiles[juste()])
        val racine = activite.findViewById<ViewGroup>(android.R.id.content)
        val avant = racine.childCount
        var pas = 0
        while (!memoire.answered && pas++ < 60) attendre(16)
        assertTrue("la tuile a volé : $pas images", pas > 3)
        assertEquals("la gerbe et le +1 sont lancés", avant + 2, racine.childCount)
        attendre(160)
        capturer(decor, "3_gerbe")
        attendre(200)
        capturer(decor, "3b_gerbe")
        assertEquals(1, memoire.score)
        assertEquals(TranslationDictionary.traduire(ctx, seconde) != null, Carnet.contient(ctx, seconde))
        attendre(1_000)
        capturer(decor, "4_sens")
        assertEquals("tout s'en va de soi-même", avant, racine.childCount)
        // Un toucher sur la table passe à la suite sans attendre.
        if (memoire.questionIndex == 1) appeler("passer")
        assertEquals(2, memoire.questionIndex)
        assertTrue("les tuiles de la nouvelle phrase se jouent", tuiles.all { it.isEnabled })
    }

    @Test
    fun laPhraseNeBougePasQuandLeMotSyPose() {
        val phrase = classe.getDeclaredField("tvSentence").apply { isAccessible = true }.get(fragment) as TextView
        val avant = trou()!! to phrase.height
        toucher(tuiles[juste()])
        attendre(500)
        assertEquals(avant, trou()!! to phrase.height)
    }

    @Test
    fun laFinDeManche() {
        // Un essai à la deuxième phrase, le reste du premier coup.
        repeat(memoire.round.size) { i ->
            if (i == 1) { toucher(tuiles[fausses().first()]); attendre(1_200) }
            toucher(tuiles[juste()])
            attendre(500)
            if (i < memoire.round.size - 1) appeler("passer")
        }
        assertEquals(9, memoire.score)
        // La pochette a son propre test : on va droit au bilan.
        appeler("annulerAvance")
        memoire.finie = true
        appeler("montrerLeBilan")
        attendre(700)
        val bilan = ShadowDialog.getLatestDialog()
        attendre(3_000)
        capturer(bilan, "5_bilan")
        val lus = textes(bilan.findViewById(R.id.feuille_bilan)).map { it.text.toString() }
        assertTrue(lus.toString(), "9 / 10" in lus)
        assertTrue("10 tuiles entrées sur 11 posées", "91\u00A0%" in lus)

        textes(bilan.findViewById(R.id.feuille_bilan))
            .first { it.text.toString() == ctx.getString(R.string.bilan_relire) }.performClick()
        attendre(300)
        val phrases = ShadowDialog.getLatestDialog()
        assertTrue("le bilan reste dessous", bilan.isShowing && phrases !== bilan)
        val lignes = textes(phrases.findViewById(R.id.feuille_bilan)).map { it.text.toString() }
        memoire.round.forEach { q ->
            assertTrue("« ${q.completed} » se relit", q.completed in lignes)
            assertTrue("avec son crédit", q.source in lignes)
        }
        capturer(phrases, "6_phrases")
        phrases.dismiss()

        // Refermé, le bilan laisse de quoi rejouer.
        bilan.cancel()
        attendre(100)
        assertTrue(memoire.bilanFerme)
        capturer(activite.window.decorView, "7_apres")
        appeler("startNewRound")
        attendre(200)
        assertEquals(0, memoire.score)
        assertFalse(memoire.finie)
    }

    /**
     * Ce qu'une rotation fait à l'écran : la vue est détruite puis refaite, la
     * [SettingsActivity.ClozeFragment.Partie] reste. `ActivityController.recreate()`
     * échoue quand l'horloge des images est figée ; c'est le même chemin de reprise.
     */
    private fun tourner() {
        activite.supportFragmentManager.beginTransaction().detach(fragment).commitNow()
        activite.supportFragmentManager.beginTransaction().attach(fragment).commitNow()
        attendre(1_500)
        relire()
    }

    @Test
    fun uneRotationGardeLaManche() {
        val manche = memoire.round
        val ratee = fausses().first()
        toucher(tuiles[ratee])
        attendre(1_200)
        tourner()
        assertTrue("la même manche", manche === memoire.round)
        assertFalse("la tuile essayée reste éteinte", tuiles[ratee].isEnabled)
        assertTrue("les autres se jouent", tuiles[juste()].isEnabled)
        assertEquals(1, memoire.ratees)

        toucher(tuiles[juste()])
        attendre(300)
        assertTrue(memoire.answered)
        // La réponse n'est pas comptée deux fois, et la suite vient quand même.
        tourner()
        attendre(3_000)
        assertEquals(1, memoire.questionIndex)
        assertEquals(0, memoire.score)

        // Manche finie, bilan refermé : il ne se rouvre pas.
        toucher(tuiles[juste()])
        attendre(500)
        appeler("annulerAvance")
        memoire.finie = true
        memoire.bilanFerme = true
        ShadowDialog.reset()
        tourner()
        assertNull(ShadowDialog.getLatestDialog())
        // Tourné pendant qu'il est ouvert, il revient.
        memoire.bilanFerme = false
        tourner()
        assertNotNull(ShadowDialog.getLatestDialog())
        assertFalse(memoire.bilanFerme)
    }

    @Test
    fun etoilesEtPrecision() {
        assertEquals(listOf(0, 0, 1, 2, 2, 3), listOf(0, 4, 5, 7, 9, 10).map { BilanPartie.etoiles(it, 10) })
        assertEquals(91, BilanPartie.precision(10, 1))
        assertEquals(0, BilanPartie.precision(0, 0))
    }
}
