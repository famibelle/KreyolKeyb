package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.TextView
import com.example.kreyolkeyboard.voyage.Voyage
import com.example.kreyolkeyboard.voyage.VoyageFragment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * L'écran du voyage, monté pour de vrai.
 *
 * Il ne suffit pas que le modèle soit juste : la route porte trente-deux
 * jalons et six panneaux, et ce qui s'y casse (un nom de lieu rogné, une
 * fiche sans bouton, un panneau sur un jeton) ne se voit qu'en regardant.
 * Ce test monte le fragment dans une vraie activité, vérifie ce qui doit
 * s'y lire, et garde les planches avec `-Pplanche=<dossier>`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlancheVoyageTest {

    private val dossier: File? =
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun vider() {
        ctx.getSharedPreferences("kreyol_voyage_prefs", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun laFicheDitOuLOnEstEtCeQuOnVaJouer() {
        val vue = ecran()
        val etape = Voyage.ETAPES.first()
        assertNotNull("le titre manque", texte(vue, "Vwayaj"))
        assertNotNull("le lieu de l'étape manque", texte(vue, etape.nom))
        assertNotNull("le jeu de l'étape manque", texte(vue, etape.jeu.nom))
        assertNotNull("le bouton manque", texte(vue, "Jouer"))
        assertNotNull("les étapes franchies manquent", texte(vue, "0 / ${Voyage.taille}"))
    }

    @Test
    fun uneEtapeFranchieSeRejoueEtLaSuivanteSOuvre() {
        franchir(1)
        val vue = ecran()
        val deuxieme = Voyage.etape(2)!!
        // La fiche s'ouvre là où l'on en est, c'est-à-dire sur l'étape 2.
        assertNotNull("l'étape en cours a changé", texte(vue, deuxieme.nom))
        assertNotNull("le gain de la partie n'est pas dit", texte(vue, "Étape 1 franchie"))
        assertNotNull("le total n'a pas bougé", texte(vue, "1 / ${Voyage.taille}"))
    }

    @Test
    fun uneEtapeFermeeNeSeJouePas() {
        val vue = ecran()
        val fragment = dernierFragment!!
        // Toucher une étape loin devant : la fiche la montre fermée.
        val vueVoyage = descendre(vue) { it is com.example.kreyolkeyboard.voyage.VueVoyage }
        assertNotNull("la route manque", vueVoyage)
        (vueVoyage as com.example.kreyolkeyboard.voyage.VueVoyage).surEtape?.invoke(9)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        // Depuis la 27.36.0 le bouton tient en un mot à côté du nom du lieu :
        // ce qu'il faut franchir se lit sur la fiche, au-dessus de lui.
        assertNotNull(
            "une étape fermée devrait le dire",
            texte(fragment.requireView(), "Franchissez l'étape 8")
        )
        val bouton = descendre(fragment.requireView()) {
            it.tag == com.example.kreyolkeyboard.voyage.VoyageFragment.BOUTON
        }
        assertNotNull("le bouton de la fiche manque", bouton)
        assertTrue("le bouton d'une étape fermée devrait être éteint", bouton?.isEnabled == false)
    }

    /**
     * La vue des bêtes est posée sur la route : elle ne doit rien prendre du
     * doigt, ou plus aucun jalon ne s'ouvrirait.
     */
    @Test
    fun laFauneNeMangePasLesTouchers() {
        val vue = ecran()
        val faune = descendre(vue) { it is com.example.kreyolkeyboard.voyage.VueFaune }
            as? com.example.kreyolkeyboard.voyage.VueFaune
        assertNotNull("la vue des bêtes manque", faune)
        assertEquals("ailleurs, elle laisse passer", false, toucher(faune!!, 50f, 50f))
    }

    /**
     * Le tas de feuilles prend le toucher, et lui seul : à deux doigts de
     * large à côté, le jalon dessous doit encore s'ouvrir.
     */
    @Test
    fun seulLeTasDeFeuillesPrendLeToucher() {
        val vue = ecran()
        val faune = descendre(vue) { it is com.example.kreyolkeyboard.voyage.VueFaune }
            as com.example.kreyolkeyboard.voyage.VueFaune
        val numero = com.example.kreyolkeyboard.voyage.Secret.CACHES
            .firstNotNullOf { cache ->
                com.example.kreyolkeyboard.voyage.Voyage.ETAPES
                    .firstOrNull { it.lieu == cache.lieu }?.numero
            }
        var leve = 0
        faune.caches = setOf(numero)
        faune.surTrouvaille = { leve++ }
        val c = faune.positionTas(numero - 1)
        assertEquals("sur le tas", true, toucher(faune, c[0], c[1]))
        assertEquals("il appelle une fois", 1, leve)
        val d = resources().displayMetrics.density
        assertEquals("à côté, ça passe", false, toucher(faune, c[0] + 60f * d, c[1]))
        assertEquals("et rien de plus n'est levé", 1, leve)
    }

    private fun resources() = RuntimeEnvironment.getApplication().resources

    private fun toucher(vue: View, x: Float, y: Float): Boolean {
        val t = android.os.SystemClock.uptimeMillis()
        val appui = android.view.MotionEvent.obtain(
            t, t, android.view.MotionEvent.ACTION_DOWN, x, y, 0
        )
        val pris = vue.dispatchTouchEvent(appui)
        appui.recycle()
        return pris
    }

    /**
     * La secousse réveille la forêt, puis tout se repose : l'image change au
     * coup, et redevient celle du repos trois secondes après.
     *
     * Comparer les pixels est ici le seul contrôle honnête : ce qui bouge
     * n'est pas une vue, c'est un dessin.
     */
    @Test
    fun laSecousseReveilleLaForetPuisToutSeRepose() {
        val vue = ecran()
        val faune = descendre(vue) { it is com.example.kreyolkeyboard.voyage.VueFaune }
            as com.example.kreyolkeyboard.voyage.VueFaune
        fun image(): Bitmap {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            val b = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
            vue.draw(Canvas(b))
            return b
        }
        val repos = image()
        faune.secouer(1f)
        assertEquals("la forêt bouge au coup", false, repos.sameAs(image()))
        assertEquals("la peur est entière", true, faune.peur() > 0.9f)
        // Elle retombe seule : les bêtes reprennent leur train, qui n'est pas
        // celui d'avant le coup, puisque leur horloge a tourné.
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(3200))
        assertEquals("et tout se repose", 0f, faune.peur())
    }

    /**
     * Les huit terrains : chaque étape en a un, et aucun n'est resté
     * inutilisé.
     *
     * Le second point est celui qui compte : un terrain écrit mais jamais
     * attribué serait du code mort peint pour rien, et une étape oubliée
     * retomberait en forêt sans que rien ne le dise.
     */
    @Test
    fun lesHuitTerrainsServentEtChaqueEtapeALeSien() {
        val route = com.example.kreyolkeyboard.voyage.VueVoyage(
            RuntimeEnvironment.getApplication()
        )
        val vus = com.example.kreyolkeyboard.voyage.Voyage.ETAPES
            .map { route.terrain(it.numero - 1) }
        assertEquals("une étape sans terrain", 32, vus.size)
        assertEquals(
            "un terrain n'est attribué à aucune étape",
            com.example.kreyolkeyboard.voyage.VueVoyage.Terrain.values().size,
            vus.toSet().size
        )
        // Les terrains d'eau sont des suites, jamais des étapes isolées : un
        // ponton d'un seul tronçon n'aurait ni départ ni arrivée.
        for (eau in listOf(
            com.example.kreyolkeyboard.voyage.VueVoyage.Terrain.MANGROVE,
            com.example.kreyolkeyboard.voyage.VueVoyage.Terrain.MER
        )) {
            val index = vus.withIndex().filter { it.value == eau }.map { it.index }
            assertEquals(
                "$eau n'est pas d'un seul tenant",
                index.last() - index.first() + 1, index.size
            )
        }
    }

    @Test
    fun planche() {
        if (dossier == null) return
        File(dossier, "maquette").mkdirs()
        garder(ecran(), "voyage_depart.png")

        // Un voyage commencé : neuf étapes franchies, deux régions ouvertes.
        (1..9).forEach { franchir(it) }
        garder(ecran(), "voyage_en_cours.png")

        // Le hub des jeux, où la bannière du voyage vient sous celle du
        // carnet : c'est par là qu'on y entre.
        val hub = SettingsActivity.GamesFragment()
        activite!!.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, hub, "hub").commitNow()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        val vh = hub.requireView()
        val dh = ctx.resources.displayMetrics.density
        vh.measure(
            View.MeasureSpec.makeMeasureSpec((360 * dh).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((800 * dh).toInt(), View.MeasureSpec.EXACTLY)
        )
        vh.layout(0, 0, (360 * dh).toInt(), (800 * dh).toInt())
        assertNotNull("la bannière du voyage manque", texte(vh, "Étape 10 sur 32"))
        garder(vh, "voyage_hub.png")
        activite!!.supportFragmentManager.beginTransaction().remove(hub).commitNow()

        // L'aperçu de « Kréyòl an mwen », construit par réflexion : la carte
        // est privée, et son onglet demande les statistiques d'usage.
        val carte = SettingsActivity::class.java
            .getDeclaredMethod("carteDuVoyage").apply { isAccessible = true }
            .invoke(activite!!) as View
        val d = ctx.resources.displayMetrics.density
        val l = (360 * d).toInt()
        carte.measure(
            View.MeasureSpec.makeMeasureSpec(l - (32 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        carte.layout(0, 0, carte.measuredWidth, carte.measuredHeight)
        val b = Bitmap.createBitmap(carte.measuredWidth, carte.measuredHeight, Bitmap.Config.ARGB_8888)
        b.eraseColor(Matiere.couleur(Matiere.FOND))
        carte.draw(Canvas(b))
        File(dossier, "maquette/voyage_apercu.png").outputStream().use {
            b.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    // ---- Les outils du test.

    private var activite: SettingsActivity? = null
    private var dernierFragment: VoyageFragment? = null

    /** Le fragment du voyage, monté dans une activité et mis en page. */
    private fun ecran(): View {
        val a = activite ?: Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
            .also { activite = it }
        dernierFragment?.let {
            a.supportFragmentManager.beginTransaction().remove(it).commitNow()
        }
        val fragment = VoyageFragment()
        dernierFragment = fragment
        a.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "voyage").commitNow()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        val vue = fragment.requireView()
        val d = ctx.resources.displayMetrics.density
        val l = (360 * d).toInt()
        val h = (800 * d).toInt()
        vue.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        vue.layout(0, 0, l, h)
        // La fenêtre a sa hauteur : la route peut se poser sur l'étape en
        // cours. Dans l'application, la mise en page le déclenche ; ici,
        // elle est faite à la main.
        fragment.placerLeDefilement()
        return vue
    }

    private fun garder(vue: View, nom: String) {
        val b = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(b))
        File(dossier, "maquette/$nom").outputStream().use {
            b.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun franchir(numero: Int) {
        val etape = Voyage.etape(numero)!!
        Voyage.lancer(ctx, numero)
        Voyage.surPartieFinie(ctx, etape.jeu, etape.palier, 2 + numero % 3)
        Voyage.quitter(ctx)
    }

    private fun descendre(vue: View, prise: (View) -> Boolean): View? {
        if (prise(vue)) return vue
        if (vue is android.view.ViewGroup) {
            for (i in 0 until vue.childCount) {
                descendre(vue.getChildAt(i), prise)?.let { return it }
            }
        }
        return null
    }

    private fun texte(vue: View, morceau: String): TextView? =
        descendre(vue) { it is TextView && it.text.contains(morceau) } as TextView?
}
