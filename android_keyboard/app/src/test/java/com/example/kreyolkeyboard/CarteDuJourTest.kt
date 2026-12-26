package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.CarteMot
import com.example.kreyolkeyboard.carnet.FicheDuMot
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.VoileGlissable
import com.example.kreyolkeyboard.gamification.MotDuJour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * Toucher le mot du jour ouvert ouvre **sa carte**, pas la fiche du
 * Dictionnaire (27.26.0), et la carte d'un mot qu'on n'a pas gagné ne se
 * donne jamais pour une carte du carnet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "fr-w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CarteDuJourTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private fun ouvrir(): SettingsActivity {
        ctx.getSharedPreferences("kreyol_onboarding_prefs", Context.MODE_PRIVATE).edit().clear()
            .putBoolean("onboarding_completed", true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true)
            .putBoolean("activation_success_card_shown", true).commit()
        val service = KreyolInputMethodServiceRefactored::class.java.name
        val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        shadowOf(imm).setEnabledInputMethodInfoList(
            listOf(InputMethodInfo(ctx.packageName, service, "Klavyé Kréyòl", null))
        )
        Settings.Secure.putString(
            ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD, "${ctx.packageName}/$service"
        )
        val a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        // Le mot du jour et sa vignette se remplissent sur un fil à part.
        repeat(40) { Thread.sleep(25); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
        return a
    }

    private fun vues(v: View): Sequence<View> = sequence {
        yield(v)
        if (v is ViewGroup) for (i in 0 until v.childCount) yieldAll(vues(v.getChildAt(i)))
    }

    /** La vue, mesurée, posée et gardée en image avec `-Pplanche=<dossier>`. */
    private fun planche(v: View, nom: String) {
        v.measure(
            View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY)
        )
        v.layout(0, 0, 600, 900)
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) } ?: return
        d.mkdirs()
        val b = Bitmap.createBitmap(600, 900, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(d, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<String> =
        vues(v).filterIsInstance<TextView>().map { it.text.toString() }.toList()

    @Test
    fun `toucher le mot du jour ouvre sa carte et non le dictionnaire`() {
        val mot = ouvrir().getWordOfTheDay().first
        MotDuJour.marquerOuverte(ctx, mot)

        val a = ouvrir()
        val racine = a.findViewById<View>(android.R.id.content)
        val carte = vues(racine).first {
            it.contentDescription?.toString()?.startsWith("Mot du jour, ") == true
        }
        assertTrue("la pochette est ouverte", carte.contentDescription.toString().contains(mot))

        carte.performClick()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2))

        val voile = vues(racine).filterIsInstance<VoileGlissable>().firstOrNull()
        assertTrue("la carte s'ouvre par-dessus l'accueil", voile != null)
        assertNull("le Dictionnaire n'est pas demandé", a.rechercheDemandee)

        // Une carte qu'on n'a pas gagnée ne se partage pas et n'a pas de date.
        val dansLeVoile = textes(voile!!)
        assertFalse("pas de partage", dansLeVoile.any { it == ctx.getString(R.string.carte_partager) })
        assertFalse("pas de cession", dansLeVoile.any { it == ctx.getString(R.string.carte_ceder) })
        assertFalse("pas de provenance", dansLeVoile.any { it.startsWith("Gagnée") })
    }

    @Test
    fun `le dos d'un apercu ne montre ni numero ni provenance`() {
        val carte = CarteMot(
            forme = "dlo", premiereFois = System.currentTimeMillis(), rencontres = 0,
            numero = 0, jeux = emptySet(), boite = 0
        )
        val contenu = CarteCarnet.contenu(ctx, carte)
        val vue = FicheDuMot.vue(ctx, contenu, 600, 900, apercu = true) {}
        planche(vue, "dos_apercu")
        val dos = textes(vue)

        assertTrue("il dit qu'elle reste à gagner", dos.any { it.contains("RESTE À GAGNER") })
        assertFalse("pas de numéro de série", dos.any { it.contains("n° 0") })
        assertFalse("pas de case « votre carte »", dos.any { it.contains("VOTRE CARTE") })
        assertFalse("pas de jauge de révision", dos.any { it.contains("Niveau") })
    }

    /**
     * La face d'un aperçu : le médaillon dit que la carte reste à gagner, et
     * ne nomme aucun jeu, puisque aucun ne l'a donnée (27.29.0). Les planches
     * `monture_apercu` et `monture_gagnee` montrent les deux montures.
     */
    @Test
    fun `le medaillon d'un apercu dit qu'elle reste a gagner`() {
        val pasGagnee = CarteMot(
            forme = "dlo", premiereFois = 0L, rencontres = 0,
            numero = 0, jeux = emptySet(), boite = 0
        )
        val vue = CarteCarnet.complete(ctx, CarteCarnet.contenu(ctx, pasGagnee), apercu = true)
        planche(vue, "monture_apercu")
        val voix = vues(vue).mapNotNull { it.contentDescription?.toString() }
        assertTrue("le médaillon se dit", voix.any { it == ctx.getString(R.string.carte_a_gagner_voix) })
        assertFalse("aucun jeu n'est nommé", voix.any { it.startsWith("Gagnée à") })

        val gagnee = CarteMot(
            forme = "dlo", premiereFois = System.currentTimeMillis(), rencontres = 3,
            numero = 7, jeux = setOf(JeuCarte.MOKWARE), boite = 2
        )
        val vue2 = CarteCarnet.complete(ctx, CarteCarnet.contenu(ctx, gagnee))
        planche(vue2, "monture_gagnee")
        val voix2 = vues(vue2).mapNotNull { it.contentDescription?.toString() }
        assertTrue("le jeu se dit", voix2.any { it.contains("Mokwaré") })
        assertFalse("elle n'est pas à gagner", voix2.any { it == ctx.getString(R.string.carte_a_gagner_voix) })
    }

    @Test
    fun `le dos d'une carte gagnee garde ses deux cases`() {
        val carte = CarteMot(
            forme = "dlo", premiereFois = System.currentTimeMillis(), rencontres = 3,
            numero = 7, jeux = setOf(JeuCarte.MOTS_MELES), boite = 2
        )
        val contenu = CarteCarnet.contenu(ctx, carte)
        val vue = FicheDuMot.vue(ctx, contenu, 600, 900) {}
        planche(vue, "dos_gagnee")
        val dos = textes(vue)

        assertEquals("n° 007", dos.first { it.startsWith("n° ") })
        assertTrue(dos.any { it.contains("VOTRE CARTE") })
        assertTrue(dos.any { it.contains("Niveau 2 sur") })
        assertFalse(dos.any { it.contains("RESTE À GAGNER") })
    }
}
