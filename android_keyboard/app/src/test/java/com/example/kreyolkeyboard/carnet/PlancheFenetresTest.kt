package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.robolectric.RuntimeEnvironment
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Les planches de relecture des fenêtres des cartes : pas un test, un outil,
 * repris de LuxKeyb (`carnet/PlancheCartesTest`). Les lieux y sont dessinés
 * par le vrai code, sur un vrai canevas (le rendu natif de Robolectric), sans
 * appareil ni émulateur : c'est ce qui permet de relire un lieu là où
 * `PlancheLieuxTest` (androidTest) demande un émulateur.
 *
 * Ne tourne que sur demande, avec le dossier où poser les images :
 *
 *     ./gradlew :app:testDebugUnitTest --tests '*PlancheFenetres*' -Pplanche=/chemin/du/dossier [-PplancheLieux=GRANDE_ANSE,DATCHA] [-PplancheBetes] [-PplancheTrames=<n>] [-PplancheCartes] [-PplancheDos]
 *
 * - `fenetres_<lieu>.png` : le lieu à ses quatre heures (une par rareté),
 *   en théâtre de papier (les calques de [Paysages.plans] empilés à plat,
 *   comme sur la carte ouverte), au carême ;
 * - avec `-PplancheBetes` en plus, `betes_<lieu>.png` : la carte ouverte du
 *   lieu au matin à six instants, ses bêtes peintes par [Paysages.Atelier]
 *   comme l'ambiance les repeint à chaque trame ;
 * - avec `-PplancheTrames=<n>` en plus, `trame_<lieu>_<k>.png` : les n
 *   premières trames de la carte ouverte au matin, à dix par seconde, ses
 *   bêtes en mouvement : de quoi monter un GIF pour la page Nouveautés ;
 * - avec `-PplancheCartes` en plus, `cartes.png` : quelques cartes entières
 *   telles que l'image de partage les fige, avec leur vraie phrase d'exemple
 *   (pour relire le mot en gras, [VedetteExemple]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlancheFenetresTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private val L = 400
    private val H = 264

    /** Les lieux des planches : tous, ou ceux de `-PplancheLieux=GRANDE_ANSE,DATCHA`. */
    private fun lieuxChoisis(): List<Lieu> = System.getProperty("planche.lieux")?.takeIf { it.isNotBlank() }
        ?.split(',')?.map { Lieu.valueOf(it.trim()) } ?: Lieu.values().toList()

    /** Le théâtre de papier de la carte ouverte, carte à plat : les calques empilés sans glissement. */
    private fun theatre(lieu: Lieu, heure: Heure, souvenir: Souvenir?): Bitmap? {
        val plans = Paysages.plans(lieu, heure, null, L, H, souvenir) ?: return null
        val out = Bitmap.createBitmap(L, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val k = Paysages.cadrage(L.toFloat(), H.toFloat())
        val p = Paint(Paint.FILTER_BITMAP_FLAG)
        plans.forEachIndexed { i, b ->
            if (i == Paysages.NUAGES) c.drawBitmap(b, k[1], k[2], p)
            else c.drawBitmap(b, -Paysages.marge(i, L).toFloat(), -Paysages.marge(i, H).toFloat(), p)
        }
        return out
    }

    @Test
    fun fenetres() {
        assumeTrue(dossier != null)
        dossier!!.mkdirs()
        val souvenir = Souvenir(Saison.CAREME, null)
        for (lieu in lieuxChoisis()) {
            val cases = Rarete.values().map { r ->
                "${lieu.nom} · ${r.name}" to theatre(lieu, Heure.de(r, null), souvenir)
            }
            planche(cases, 2, File(dossier, "fenetres_${lieu.name.lowercase()}.png"))
        }
    }

    @Test
    fun betes() {
        assumeTrue(dossier != null && System.getProperty("planche.betes") != null)
        dossier!!.mkdirs()
        val heure = Heure.de(Rarete.COMMUN, null)
        val atelier = Paysages.Atelier(heure)
        val k = Paysages.cadrage(L.toFloat(), H.toFloat())
        for (lieu in lieuxChoisis()) {
            val betes = Paysages.BETES[lieu] ?: continue
            val cases = floatArrayOf(0f, 5f, 10f, 15f, 20f, 25f).map { t ->
                val b = theatre(lieu, heure, Souvenir(Saison.CAREME, null)) ?: return@map "t = $t s" to null
                val c = Canvas(b)
                c.translate(k[1], k[2])
                c.scale(k[0], k[0])
                betes.forEachIndexed { i, bete -> atelier.peindre(c, bete, t, i) }
                "${lieu.nom} · t = ${t.toInt()} s" to b
            }
            planche(cases, 3, File(dossier, "betes_${lieu.name.lowercase()}.png"))
        }
    }

    @Test
    fun trames() {
        val n = System.getProperty("planche.trames")?.toIntOrNull()
        assumeTrue(dossier != null && n != null && n > 0)
        dossier!!.mkdirs()
        val heure = Heure.de(Rarete.COMMUN, null)
        val atelier = Paysages.Atelier(heure)
        val k = Paysages.cadrage(L.toFloat(), H.toFloat())
        for (lieu in lieuxChoisis()) {
            val fond = theatre(lieu, heure, Souvenir(Saison.CAREME, null)) ?: continue
            val betes = Paysages.BETES[lieu].orEmpty()
            for (i in 0 until n!!) {
                val b = fond.copy(Bitmap.Config.ARGB_8888, true)
                val c = Canvas(b)
                c.translate(k[1], k[2])
                c.scale(k[0], k[0])
                betes.forEachIndexed { j, bete -> atelier.peindre(c, bete, i / 10f, j) }
                File(dossier, "trame_${lieu.name.lowercase()}_%03d.png".format(i)).outputStream()
                    .use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }

    @Test
    fun cartes() {
        assumeTrue(dossier != null && System.getProperty("planche.cartes") != null)
        dossier!!.mkdirs()
        val ctx = RuntimeEnvironment.getApplication()
        val exemples = JSONObject(File("src/main/assets/creole_exemples.json").readText()).getJSONObject("exemples")
        val gloses = JSONObject(File("src/main/assets/creole_translations.json").readText()).getJSONObject("translations")
        val mots = listOf("lanmè", "solèy", "pyébwa", "mèsi", "lapli", "kouté")
        val cases = mots.mapIndexed { i, mot ->
            val ex = exemples.getJSONArray(mot).getJSONObject(0)
            val glose = gloses.optJSONObject(mot)?.optString("g") ?: gloses.opt(mot)?.toString() ?: ""
            val contenu = ContenuCarte(
                carte = CarteMot(mot, 0L, 1, i + 1), rarete = Rarete.values()[i % 4], rang = null,
                glose = glose, exemple = ex.getString("p"), creditExemple = ex.getString("crd")
            )
            mot to PartageCarte.dessiner(ctx, contenu)
        }
        val l = cases.maxOf { it.second.width }
        val h = cases.maxOf { it.second.height }
        val out = Bitmap.createBitmap(3 * (l + 8), 2 * (h + 8), Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(Color.WHITE)
        cases.forEachIndexed { i, (_, b) -> c.drawBitmap(b, (i % 3) * (l + 8f), (i / 3) * (h + 8f), null) }
        File(dossier, "cartes.png").outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * `dos.png` : le dos d'une pochette aux quatre paliers, pour relire d'un
     * coup d'œil que le métal se distingue et que le dos reste symétrique par
     * demi-tour (porté de LuxKeyb 42.1.0). La vue se mesure et se pose
     * à la main : hors d'une vraie fenêtre, elle n'a aucune taille.
     */
    @Test
    fun dos() {
        assumeTrue(dossier != null && System.getProperty("planche.dos") != null)
        dossier!!.mkdirs()
        val ctx = RuntimeEnvironment.getApplication()
        val l = 300
        val h = (l * Ornement.HAUTEUR / Ornement.LARGEUR).toInt()
        val cases = Rarete.values().map { rarete ->
            val vue = DosDeCarte(ctx, JeuCarte.values().first(), rarete)
            vue.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(l, android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.EXACTLY)
            )
            vue.layout(0, 0, l, h)
            val b = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
            vue.draw(Canvas(b))
            rarete.name to b
        }
        val out = Bitmap.createBitmap(cases.size * (l + 8), h + 30, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 20f; color = Color.BLACK }
        cases.forEachIndexed { i, (titre, b) ->
            val x = i * (l + 8f)
            c.drawText(titre, x + 4f, 22f, p)
            c.drawBitmap(b, x, 28f, null)
        }
        File(dossier, "dos.png").outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun planche(cases: List<Pair<String, Bitmap?>>, colonnes: Int, fichier: File) {
        val lignes = (cases.size + colonnes - 1) / colonnes
        val out = Bitmap.createBitmap(colonnes * (L + 8), lignes * (H + 30), Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 20f; color = Color.BLACK }
        cases.forEachIndexed { i, (titre, b) ->
            val x = (i % colonnes) * (L + 8f)
            val y = (i / colonnes) * (H + 30f)
            c.drawText(titre, x + 4f, y + 22f, p)
            b?.let { c.drawBitmap(it, x, y + 28f, null) }
        }
        fichier.outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
