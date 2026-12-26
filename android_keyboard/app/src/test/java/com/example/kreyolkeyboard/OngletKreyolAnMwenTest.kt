package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.kreyolkeyboard.voyage.Voyage
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * L'onglet « Kréyòl an mwen » depuis la 27.35.0 : le bandeau du niveau, puis
 * le voyage en pleine page.
 *
 * Ce que ce test garde, c'est la promesse du bandeau. L'onglet ouvre sur une
 * carte, et la notification de niveau comme la pastille de l'icône visent cet
 * onglet : si le bandeau disparaissait, elles mèneraient à un sentier qui ne
 * dit pas le niveau. Il vérifie donc que les deux cohabitent, et garde la
 * planche avec `-Pplanche=<dossier>`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OngletKreyolAnMwenTest {

    private val dossier: File? =
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun leBandeauDuNiveauEtLaCarteDuVoyageCohabitent() {
        val vue = ecran()
        assertNotNull("le titre de l'onglet manque", texte(vue, "Kréyòl an mwen"))
        assertNotNull("la carte du voyage manque", texte(vue, "Vwayaj"))
        val etape = Voyage.ETAPES.first()
        assertNotNull("l'étape où l'on en est manque", texte(vue, etape.nom))
        assertNotNull("de quoi jouer l'étape manque", texte(vue, "Jouer"))
        // Le niveau arrive du fichier d'usage, en fond.
        assertTrue(
            "le bandeau ne dit pas le niveau",
            tousLesTextes(vue).any { it.startsWith("Encore ") || it.contains("plus haut niveau") }
        )
    }

    @Test
    fun leBandeauOuvreLesChiffres() {
        val vue = ecran()
        val bandeau = vues(vue).firstOrNull { it.contentDescription == "Mes chiffres" }
        assertNotNull("le bandeau n'ouvre pas la page de chiffres", bandeau)
        assertTrue("le bandeau ne se touche pas", bandeau!!.isClickable)
    }

    @Test
    fun planche() {
        if (dossier == null) return
        File(dossier, "maquette").mkdirs()
        val vue = ecran()
        val b = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(b))
        File(dossier, "maquette/onglet_mwen.png").outputStream().use {
            b.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun ecran(): View {
        val a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.StatsFragment()
        a.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "mwen").commitNow()
        val vue = fragment.requireView()
        val d = ctx.resources.displayMetrics.density
        val l = (360 * d).toInt()
        val h = (800 * d).toInt()
        // Les chiffres viennent d'un fil de fond : on lui laisse le temps, et
        // on vide la file du fil principal à chaque tour.
        val boucle = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        repeat(60) {
            boucle.idle()
            if (tousLesTextes(vue).any { t -> t.startsWith("Encore ") }) return@repeat
            Thread.sleep(25)
        }
        boucle.idle()
        vue.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        vue.layout(0, 0, l, h)
        return vue
    }

    private fun vues(v: View): List<View> =
        listOf(v) + if (v is ViewGroup) (0 until v.childCount).flatMap { vues(v.getChildAt(it)) }
        else emptyList()

    private fun tousLesTextes(v: View): List<String> =
        vues(v).filterIsInstance<TextView>().map { it.text.toString() }

    private fun texte(v: View, attendu: String): TextView? =
        vues(v).filterIsInstance<TextView>().firstOrNull { it.text.toString().contains(attendu) }
}
