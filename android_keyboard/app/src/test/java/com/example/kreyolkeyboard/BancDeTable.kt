package com.example.kreyolkeyboard

import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.table.PlateauDeCases
import com.example.kreyolkeyboard.crossword.CrosswordWord
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration

/**
 * Le banc des jeux sur la table (27.21.0) : ouvre un jeu dans la vraie
 * activité et le joue par de vrais gestes, animations comprises. Une classe
 * de test par jeu ; avec `-Pplanche=<dossier>`, elles gardent les images.
 */
abstract class BancDeTable<F : Fragment>(private val nom: String, private val fabrique: () -> F) {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val looper = shadowOf(Looper.getMainLooper())
    protected val ctx: Context get() = RuntimeEnvironment.getApplication()

    protected lateinit var activite: SettingsActivity
    protected lateinit var fragment: F
    protected val decor: View get() = activite.window.decorView
    protected val racine: ViewGroup get() = activite.findViewById(android.R.id.content)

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
        fragment = fabrique()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, nom).commitNow()
        attendre(1_000)
    }

    /** Chaque jeu s'ouvre aussi sur une tablette couchée, en deux colonnes. */
    @Test
    @Config(qualifiers = "fr-w1280dp-h800dp-land-mdpi")
    fun surTablette() {
        assertTrue(DeuxColonnes.actives(activite))
        capturer(decor, "9_tablette")
        assertTrue(textes(fragment.requireView()).any { it.isShown && it.width > 0 })
    }

    /** Ce qu'une rotation fait à l'écran : la vue est refaite, la mémoire reste. */
    protected fun tourner() {
        activite.supportFragmentManager.apply {
            beginTransaction().detach(fragment).commitNow()
            beginTransaction().attach(fragment).commitNow()
        }
        attendre(300)
    }

    protected fun appeler(methode: String, vararg arguments: Any?): Any? =
        fragment.javaClass.declaredMethods
            .first { it.name == methode && it.parameterTypes.size == arguments.size }
            .apply { isAccessible = true }.invoke(fragment, *arguments)

    @Suppress("UNCHECKED_CAST")
    protected fun <T> champ(champ: String): T =
        fragment.javaClass.getDeclaredField(champ).apply { isAccessible = true }.get(fragment) as T

    /** Laisse passer [ms], image par image : d'un seul bond, une animation ne verrait qu'une trame. */
    protected fun attendre(ms: Long) = repeat(((ms + 15) / 16).toInt()) { looper.idleFor(Duration.ofMillis(16)) }

    protected fun capturer(v: View, image: String) {
        if (dossier == null) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(Color.parseColor("#757575")) }.let { v.draw(it) }
        File(dossier, nom).mkdirs()
        File(dossier, "$nom/$image.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Le bilan à l'écran, photographié : ses textes. */
    protected fun bilan(image: String): List<String> {
        val dialogue: Dialog? = ShadowDialog.getLatestDialog()
        assertNotNull("un bilan est ouvert", dialogue)
        val v = dialogue!!.findViewById<View>(R.id.feuille_bilan)
        assertNotNull("c'est la feuille du bilan", v)
        v.measure(
            View.MeasureSpec.makeMeasureSpec(v.layoutParams.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.layoutParams.height, View.MeasureSpec.EXACTLY)
        )
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        capturer(v, image)
        return textes(v).map { it.text.toString() }
    }

    private fun geste(v: View, action: Int, x: Float, y: Float, debut: Long) {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        v.dispatchTouchEvent(e)
        e.recycle()
    }

    protected fun centre(v: View): Pair<Float, Float> {
        val o = IntArray(2).also { v.getLocationInWindow(it) }
        return o[0] + v.width / 2f to o[1] + v.height / 2f
    }

    /** Glisse le doigt de [v] à ([x], [y]) ; [photo] est prise juste avant de lâcher. */
    protected fun glisser(v: View, x: Float, y: Float, photo: () -> Unit = {}) {
        val (x0, y0) = centre(v)
        val debut = SystemClock.uptimeMillis()
        geste(v, MotionEvent.ACTION_DOWN, x0, y0, debut)
        for (k in 1..10) {
            geste(v, MotionEvent.ACTION_MOVE, x0 + (x - x0) * k / 10, y0 + (y - y0) * k / 10, debut)
            attendre(16)
        }
        photo()
        geste(v, MotionEvent.ACTION_UP, x, y, debut)
    }

    /** Un appui bref ; un simple bouton le prend par son clic. */
    protected fun toucher(v: View) {
        val (x, y) = centre(v)
        val debut = SystemClock.uptimeMillis()
        geste(v, MotionEvent.ACTION_DOWN, x - ecran(v).first, y - ecran(v).second, debut)
        geste(v, MotionEvent.ACTION_UP, x - ecran(v).first, y - ecran(v).second, debut)
        attendre(32)
    }

    private fun ecran(v: View): Pair<Float, Float> =
        IntArray(2).also { v.getLocationInWindow(it) }.let { it[0].toFloat() to it[1].toFloat() }

    protected fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    protected fun bouton(texte: String): TextView =
        textes(fragment.requireView()).first { it.text.toString() == texte && it.isShown }

    protected fun caseDuMot(mot: CrosswordWord, rang: Int = 0): View =
        champ<PlateauDeCases>("plateau").cases(mot)[rang]
}
