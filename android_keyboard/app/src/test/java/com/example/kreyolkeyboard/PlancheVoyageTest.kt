package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.TextView
import com.example.kreyolkeyboard.voyage.Nuit
import com.example.kreyolkeyboard.voyage.Voyage
import com.example.kreyolkeyboard.voyage.VoyageFragment
import org.junit.After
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
import java.util.Calendar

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
        ilEst(10)
    }

    /** La planche change avec l'heure : un test ne doit pas en dépendre. */
    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
    }

    private fun ilEst(heure: Int, minute: Int = 0) {
        Nuit.maintenant = {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, heure); set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
        }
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

    /** Les bornes : 18 h 30 et 6 h, et le rendez-vous qui y mène. */
    @Test
    fun laNuitTombeA18h30EtSeLeveA6h() {
        for ((h, m, nuit) in listOf(
            Triple(5, 59, true), Triple(6, 0, false), Triple(12, 0, false),
            Triple(18, 29, false), Triple(18, 30, true), Triple(0, 0, true)
        )) {
            ilEst(h, m)
            assertEquals("à $h h $m", nuit, Nuit.ilFaitNuit())
        }
        ilEst(18, 0); assertEquals(30 * 60_000L, Nuit.avantLaBascule())
        ilEst(23, 0); assertEquals(7 * 3_600_000L, Nuit.avantLaBascule())
        ilEst(5, 0); assertEquals(3_600_000L, Nuit.avantLaBascule())
    }

    /**
     * La planche suit l'heure à l'ouverture, et bascule sous les yeux de qui
     * la regarde : à 18 h 29 il fait jour, une minute après il fait nuit.
     */
    @Test
    fun laPlancheSuitLHeureDuTelephone() {
        ilEst(18, 29)
        val vue = ecran()
        val route = descendre(vue) { it is com.example.kreyolkeyboard.voyage.VueVoyage }
            as com.example.kreyolkeyboard.voyage.VueVoyage
        val faune = descendre(vue) { it is com.example.kreyolkeyboard.voyage.VueFaune }
            as com.example.kreyolkeyboard.voyage.VueFaune
        assertEquals("il fait encore jour", false, route.nuit)
        fun clarte(): Int {
            val b = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
            vue.draw(Canvas(b))
            // Au bord de la carte, à mi-hauteur : du paysage, jamais un jeton.
            return android.graphics.Color.green(b.getPixel(4, vue.height / 2))
        }
        val jour = clarte()
        ilEst(18, 30)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
            .idleFor(java.time.Duration.ofSeconds(61))
        assertEquals("la nuit n'est pas tombée sur la route", true, route.nuit)
        assertEquals("les bêtes n'ont pas suivi", true, faune.nuit)
        assertTrue("la planche ne s'est pas assombrie", clarte() < jour * 0.6f)
        // L'étiquette et la fiche suivent, et tout ce qu'elles portent se lit
        // encore (4,5:1, le seuil du texte courant).
        val lus = listOf("Vwayaj", "0 / ${Voyage.taille}", "ÉTAPE 1", Voyage.etape(1)!!.nom, Voyage.etape(1)!!.jeu.nom)
        for (mot in lus) {
            val t = texte(vue, mot)
            assertNotNull("« $mot » manque", t)
            assertTrue(
                "« $mot » ne se lit pas la nuit",
                androidx.core.graphics.ColorUtils.calculateContrast(t!!.currentTextColor, Nuit.papier) >= 4.5
            )
        }
        // Le papier lui-même : un point de la fiche, à son bord gauche.
        val b = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(b))
        val d = resources().displayMetrics.density
        assertEquals("la fiche est restée claire", Nuit.papier,
            b.getPixel((16 * d).toInt(), vue.height - (40 * d).toInt()))
        assertEquals("l'étiquette est restée claire", Nuit.papier,
            b.getPixel((18 * d).toInt(), (30 * d).toInt()))
    }

    /**
     * Un colibri a toujours ses fleurs : il ne vit qu'en forêt et en
     * montagne, là où la route peint des balisiers.
     */
    @Test
    fun pasDeColibriSansBalisier() {
        val route = com.example.kreyolkeyboard.voyage.VueVoyage(ctx)
        val chez = Voyage.ETAPES.map { it.numero - 1 }.filter { route.aUnColibri(it) }
        assertTrue("plus aucun colibri sur la planche", chez.size >= 4)
        chez.forEach {
            assertTrue(
                "un colibri sans fleur à l'étape ${it + 1}",
                route.terrain(it) in listOf(
                    com.example.kreyolkeyboard.voyage.VueVoyage.Terrain.FORET,
                    com.example.kreyolkeyboard.voyage.VueVoyage.Terrain.MONTAGNE
                )
            )
        }
    }

    @Test
    fun planche() {
        if (dossier == null) return
        File(dossier, "maquette").mkdirs()
        garder(ecran(), "voyage_depart.png")

        // Les mêmes étapes de jour et de nuit, tout le long de la route.
        for (etape in intArrayOf(3, 7, 10, 14, 18, 21, 25, 31)) for (heure in intArrayOf(10, 21)) {
            Voyage.ETAPES.forEach { if (it.numero < etape && Voyage.mots(ctx, it.numero) == 0) franchir(it.numero) }
            // Le gain reste à dire à une étape, pour voir aussi sa couleur.
            if (etape == 10) franchir(9) else Voyage.prendreGain(ctx)
            ilEst(heure)
            garder(ecran(), "voyage_%02d_%s.png".format(etape, if (heure == 10) "jour" else "nuit"))
        }
        ilEst(10)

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
        assertNotNull("la bannière du voyage manque", texte(vh, "sur 32"))
        garder(vh, "voyage_hub.png")
        activite!!.supportFragmentManager.beginTransaction().remove(hub).commitNow()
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
