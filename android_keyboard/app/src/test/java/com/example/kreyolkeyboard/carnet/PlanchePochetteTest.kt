package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import android.widget.FrameLayout
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * La planche de relecture de la pochette scellée ([Dechirure]) : le sachet
 * au repos, à demi déchiré, et au moment où la bande s'envole.
 *
 * Comme [PlancheFenetresTest], c'est un outil plus qu'un test : le dessin y
 * est fait par le vrai code sur un vrai canevas (le rendu natif de
 * Robolectric), sans appareil ni émulateur. Ce qui est **vérifié** à chaque
 * exécution tient en une ligne : les trois états doivent différer, sans quoi
 * la déchirure ne se voit pas.
 *
 *     ./gradlew :app:testDebugUnitTest --tests '*PlanchePochette*' -Pplanche=<dossier>
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlanchePochetteTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    // Rendu à la densité x3 (`qualifiers`) : le sachet fait les mêmes dp, mais
    // la planche est lisible quand on la relit, et sert de capture pour la
    // page Nouveautés. À densité 1, le carreau du madras ne se voyait qu'à la
    // loupe.
    private val L = 440 * 3
    private val H = 780 * 3

    private fun rendre(pochette: Dechirure): Bitmap {
        pochette.measure(
            View.MeasureSpec.makeMeasureSpec(L, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY)
        )
        pochette.layout(0, 0, L, H)
        val bmp = Bitmap.createBitmap(L, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#1A1420"))
        pochette.draw(c)
        return bmp
    }

    private fun empreinte(b: Bitmap): Int {
        var somme = 0
        for (y in 0 until b.height step 7) for (x in 0 until b.width step 7) {
            somme = somme * 31 + b.getPixel(x, y)
        }
        return somme
    }

    @Test
    fun lesTroisEtatsDeLaPochette() {
        val ctx = RuntimeEnvironment.getApplication()
        val hote = FrameLayout(ctx)
        val etats = listOf(
            "pochette_repos" to Triple(0f, 0f, 0f),
            "pochette_dechiree" to Triple(0.55f, 0f, 0f),
            "pochette_envol" to Triple(1f, 0.6f, 0.35f)
        )
        val empreintes = HashSet<Int>()
        for ((nom, e) in etats) {
            val pochette = Dechirure.poser(hote, 3, animations = true, meilleure = Rarete.RARE, picto = JeuCarte.MOTS_MELANGES.emoji) {}
            pochette.instantFige = 1400L
            pochette.phaseFigee = 0.45f
            pochette.figer(e.first, e.second, e.third)
            val bmp = rendre(pochette)
            empreintes += empreinte(bmp)
            dossier?.let { d ->
                d.mkdirs()
                File(d, "$nom.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            hote.removeView(pochette)
        }
        // Le garde-fou : trois états identiques voudraient dire que `figer`
        // ne figure plus rien, et la déchirure serait invisible sans qu'un
        // seul test échoue.
        assertTrue("les trois états de la pochette doivent différer", empreintes.size == 3)
        dossier?.let { println("PLANCHES pochette : 3 images dans $it") }
    }

    /**
     * Le sachet est en madras, et le madras est un **tissage de plusieurs
     * couleurs**, pas une teinte.
     *
     * C'est le seul garde-fou qui sépare le sachet d'aujourd'hui de celui
     * d'hier : un kraft uni, un safran uni ou un dégradé passeraient tous les
     * autres tests de la pochette sans qu'une ligne rougisse. On mesure sur
     * les pixels **saturés** de l'image, c'est-à-dire le sachet moins son
     * fond sombre, son étiquette crème et sa consigne blanche : il faut du
     * rouge, du vert et du jaune-orangé en quantité dans les trois cas. Le
     * kraft de la version 27.2.0 échouait sur le vert, qu'il n'avait pas.
     *
     * Mesuré sur le sachet au repos : **23,7 % de rouge, 50,1 % de
     * jaune-orangé, 3,2 % de vert**. Le vert était à 7,1 % avant la 27.22.0 :
     * le tissu n'a pas changé, mais les cartes, la mer et les bandeaux
     * comptent désormais parmi les pixels saturés. Les seuils sont posés bien en dessous :
     * ils disent « cette couleur est là », pas « le motif n'a pas bougé d'un
     * pixel », sans quoi la moindre retouche de la séquence rougirait.
     */
    @Test
    fun leSachetEstUnTissageDePlusieursCouleurs() {
        val ctx = RuntimeEnvironment.getApplication()
        val hote = FrameLayout(ctx)
        val pochette = Dechirure.poser(hote, 3, animations = true, meilleure = Rarete.RARE, picto = JeuCarte.MOTS_MELANGES.emoji) {}
        pochette.instantFige = 1400L
        pochette.phaseFigee = 0.45f
        pochette.figer(0f, 0f, 0f)
        val bmp = rendre(pochette)

        var satures = 0
        var rouges = 0
        var verts = 0
        var jaunes = 0
        val hsv = FloatArray(3)
        for (y in 0 until bmp.height) for (x in 0 until bmp.width) {
            Color.colorToHSV(bmp.getPixel(x, y), hsv)
            if (hsv[1] < 0.35f || hsv[2] < 0.25f) continue
            satures++
            val t = hsv[0]
            when {
                t < 20f || t > 340f -> rouges++
                t in 25f..70f -> jaunes++
                t in 80f..170f -> verts++
            }
        }
        assertTrue("le sachet n'a presque aucun pixel coloré", satures > bmp.width * bmp.height / 20)
        val part = { n: Int -> 100f * n / satures }
        assertTrue("pas de rouge dans le madras : ${part(rouges)} %", part(rouges) > 10f)
        assertTrue("pas de jaune dans le madras : ${part(jaunes)} %", part(jaunes) > 35f)
        assertTrue("pas de vert dans le madras : ${part(verts)} %", part(verts) > 2f)
        hote.removeView(pochette)
    }

    /**
     * La pochette du mot du jour (idée 31) : une seule carte, et son nom
     * gravé à la place de celui de la collection. Le corps du titre suit sa
     * longueur, et c'est ce que cette planche sert à relire : « Mot du
     * jour » fait deux fois « Sanblé ».
     */
    @Test
    fun laPochetteDuMotDuJour() {
        val ctx = RuntimeEnvironment.getApplication()
        val hote = FrameLayout(ctx)
        val pochette = Dechirure.poser(
            hote, 1, animations = true, meilleure = Rarete.PEU_COMMUN,
            titre = com.example.kreyolkeyboard.gamification.MotDuJour.TITRE_POCHETTE,
            picto = com.example.kreyolkeyboard.SachetMadras.PICTO
        ) {}
        pochette.instantFige = 1400L
        pochette.phaseFigee = 0.45f
        val bmp = rendre(pochette)
        dossier?.let { d ->
            d.mkdirs()
            File(d, "pochette_mot_du_jour.png").outputStream()
                .use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            // Le petit sachet de l'accueil : le même objet, à plat.
            val petit = com.example.kreyolkeyboard.SachetMadras.peindre(ctx, "Mot du jour", "carte", 300, 426)
            File(d, "pochette_accueil.png").outputStream()
                .use { petit.compress(Bitmap.CompressFormat.PNG, 100, it) }
            println("PLANCHE mot du jour dans $d")
        }
        hote.removeView(pochette)
    }
}
