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
import androidx.viewpager2.widget.ViewPager2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * Rien ne se ferme sans le clavier (27.23.0) : les onglets, le balayage et
 * l'accueil du jour sont là à la première ouverture comme quand un autre
 * clavier est choisi. Avec `-Pplanche=<dossier>`, garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "fr-w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AccueilOuvertTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    /** Le titre de la carte compacte quand le clavier n'est pas activé. */
    private val A_ACTIVER = "Votre clavier kréyòl n'est pas encore activé"

    private fun ouvrir(dejaInstalle: Boolean, active: Boolean, choisi: Boolean): SettingsActivity {
        ctx.getSharedPreferences("kreyol_onboarding_prefs", Context.MODE_PRIVATE).edit().clear()
            .putBoolean("onboarding_completed", dejaInstalle)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true)
            .putBoolean("activation_success_card_shown", true).commit()
        val service = KreyolInputMethodServiceRefactored::class.java.name
        val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        shadowOf(imm).setEnabledInputMethodInfoList(
            if (active) listOf(InputMethodInfo(ctx.packageName, service, "Klavyé Kréyòl", null)) else emptyList()
        )
        Settings.Secure.putString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD,
            if (choisi) "${ctx.packageName}/$service" else "autre/.Clavier")
        val a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        // Le mot du jour se remplit sur un fil à part.
        repeat(40) { Thread.sleep(25); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
        return a
    }

    private fun vues(v: View): Sequence<View> = sequence {
        yield(v)
        if (v is ViewGroup) for (i in 0 until v.childCount) yieldAll(vues(v.getChildAt(i)))
    }

    /** Les textes de Dékolaj qui ne sont pas repliés, de haut en bas. */
    private fun textes(a: SettingsActivity): List<String> =
        vues(a.findViewById(android.R.id.content)).filterIsInstance<TextView>()
            .filter { it.isShown }.map { it.text.toString() }.toList()

    private fun verifier(a: SettingsActivity, etat: String) {
        val racine = a.findViewById<View>(android.R.id.content)
        for (i in 0..3) {
            val onglet = vues(racine).firstOrNull { it.tag == "visite_onglet_$i" }
            assertTrue("onglet $i, $etat", onglet?.isShown == true)
        }
        assertTrue("balayage, $etat", vues(racine).filterIsInstance<ViewPager2>().first().isUserInputEnabled)
        val t = textes(a)
        // Les mêmes rubriques dans les quatre états (27.27.0) : rien n'attend
        // plus le clavier, et la configuration est repliée sous une ligne.
        for (attendu in listOf(
            "mot du jour", "jouer", "le magazine", "réglages du clavier",
            "configuration, correcteur, changer de clavier"
        ))
            assertEquals("« $attendu » une fois, $etat", 1, t.count { it.equals(attendu, ignoreCase = true) })
        a.allerAOnglet(1)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertTrue("la barre reste, $etat", vues(racine).first { it.tag == "visite_onglet_0" }.isShown)
    }

    private fun capturer(a: SettingsActivity, nom: String) {
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) } ?: return
        d.mkdirs()
        val v = a.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(d, "ouvert_$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun premiereOuverture() {
        val a = ouvrir(dejaInstalle = false, active = false, choisi = false)
        capturer(a, "1_premiere")
        val t = textes(a)
        // Depuis la 27.27.0 : une carte compacte dit ce qu'il reste à faire,
        // et l'accueil entier la suit. La configuration détaillée est repliée.
        assertTrue("la carte d'activation passe devant",
            t.indexOf(A_ACTIVER) in 0 until t.indexOfFirst { it.equals("mot du jour", true) })
        assertFalse("la configuration est repliée", "Configuration rapide" in t)
        verifier(a, "première ouverture")
    }

    @Test
    fun autreClavierChoisi() {
        val a = ouvrir(dejaInstalle = true, active = true, choisi = false)
        capturer(a, "2_endormi")
        val t = textes(a)
        assertTrue("le retour passe devant",
            t.indexOf("Rechoisir le clavier kréyòl") in 0 until t.indexOfFirst { it.equals("mot du jour", true) })
        assertTrue("le nom tel qu'Android le montre",
            t.any { ctx.getString(R.string.keyboard_name) in it })
        assertFalse("la configuration est repliée", "Configuration rapide" in t)
        verifier(a, "autre clavier")
    }

    @Test
    fun clavierDesactive() {
        val a = ouvrir(dejaInstalle = true, active = false, choisi = false)
        capturer(a, "3_desactive")
        val t = textes(a)
        assertTrue("la carte d'activation est là", A_ACTIVER in t)
        assertFalse("la configuration est repliée", "Configuration rapide" in t)
        verifier(a, "désactivé")
    }

    /**
     * La page entière, clavier pas activé : l'ordre de la maquette du
     * propriétaire (27.27.0). Sur un écran haut, tout y tient d'un coup.
     */
    @Test
    @Config(qualifiers = "fr-w411dp-h1800dp-xhdpi")
    fun pageEntiereSansClavier() {
        val a = ouvrir(dejaInstalle = false, active = false, choisi = false)
        capturer(a, "5_entier")
        val t = textes(a).map { it.lowercase() }
        fun rang(texte: String) = t.indexOfFirst { it.contains(texte) }
            .also { assertTrue("« $texte » est là", it >= 0) }
        // Carnet vide sur un profil neuf : c'est sa carte qui tient la place
        // des cartes à revoir.
        val ordre = listOf(
            A_ACTIVER.lowercase(), "mot du jour", "votre carnet est vide", "jouer",
            "le magazine", "réglages du clavier", "installer le clavier",
            "guide d'utilisation", "à propos"
        ).map { rang(it) }
        assertEquals("dans cet ordre", ordre.sorted(), ordre)
    }

    @Test
    fun clavierPret() {
        val a = ouvrir(dejaInstalle = true, active = true, choisi = true)
        capturer(a, "4_pret")
        assertFalse("la configuration est repliée", "Configuration rapide" in textes(a))
        verifier(a, "prêt")
    }
}
