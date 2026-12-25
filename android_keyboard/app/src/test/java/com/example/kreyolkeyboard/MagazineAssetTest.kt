package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import org.junit.Assert.assertEquals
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
 * Les actifs du magazine, écrits par `scripts/generate_magazine_asset.py`
 * depuis la table `NUMEROS` de `docs/feuilleter.html`.
 *
 * Ce que ce test garde : un numéro listé sans sa couverture laisserait un
 * creux gris dans l'écran, et une couverture orpheline pèserait dans l'APK
 * sans jamais s'afficher. Ni l'un ni l'autre ne se voit à la compilation.
 *
 * Avec `-Pplanche=<dossier>`, il garde aussi l'image de l'écran.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MagazineAssetTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun laListeTientDebout() {
        val numeros = Magazine.numeros(ctx)
        assertTrue("liste vide ou tronquée : ${numeros.size}", numeros.size >= 10)
        val niveaux = setOf("A1", "A2", "B1", "Spécial")
        for (n in numeros) {
            assertTrue("identifiant : ${n.id}", Regex("^(a1|a2|b1|hs)-n\\d\\d$").matches(n.id))
            assertTrue("niveau inconnu : ${n.niveau}", n.niveau in niveaux)
            assertTrue("titre vide : ${n.id}", n.titre.isNotBlank())
            assertTrue("pages : ${n.id} = ${n.pages}", n.pages in 4..40)
            // Le mot est « ka », jamais « tambour » (décision du 2026-12-24).
            assertTrue("« tambour » dans ${n.id}", !n.titre.lowercase().contains("tambour"))
        }
        assertEquals("deux fois le même numéro", numeros.size, numeros.map { it.id }.toSet().size)
    }

    @Test
    fun chaqueNumeroAUneCouverture() {
        val numeros = Magazine.numeros(ctx)
        for (n in numeros) {
            val image = Magazine.couverture(ctx, n)
            assertNotNull("couverture absente : ${n.id}", image)
            assertTrue("couverture minuscule : ${n.id}", image!!.width >= 180)
        }
        val fichiers = ctx.assets.list("magazine")!!.filter { it.endsWith(".webp") }.toSet()
        assertEquals(
            "couverture sans numéro dans la liste",
            numeros.map { it.id + ".webp" }.toSet(), fichiers
        )
    }

    @Test
    fun lesAdressesVontAuSite() {
        val n = Magazine.numeros(ctx).first()
        val lecture = Magazine.adresseLecture(n)
        val pdf = Magazine.adressePdf(n)
        assertTrue(lecture, lecture.startsWith("https://famibelle.github.io/KreyolKeyb/feuilleter.html"))
        assertTrue(lecture, lecture.endsWith("#" + n.cle))
        assertTrue(pdf, pdf.startsWith("https://famibelle.github.io/KreyolKeyb/magazine/klavye-kreyol-"))
        assertTrue(pdf, pdf.endsWith(".pdf"))
    }

    @Test
    fun unNumeroEstLaQuandToutesSesPagesYSont() {
        val n = Magazine.numeros(ctx).first()
        assertTrue("rien ne devrait être téléchargé", !Magazine.estTelecharge(ctx, n))
        assertTrue(Magazine.adressePage(n, 1).endsWith("/magazine/pages/${n.id}/01.webp"))
        assertTrue(Magazine.adressePage(n, 12).endsWith("/12.webp"))

        // Un numéro à moitié descendu ne se dit pas téléchargé : l'ouvrir
        // montrerait un magazine troué.
        Magazine.dossier(ctx, n).mkdirs()
        for (p in 1 until n.pages) Magazine.fichierPage(ctx, n, p).writeBytes(byteArrayOf(1))
        assertTrue("il manque une page", !Magazine.estTelecharge(ctx, n))
        Magazine.fichierPage(ctx, n, n.pages).writeBytes(byteArrayOf(1))
        assertTrue("toutes les pages sont là", Magazine.estTelecharge(ctx, n))
        assertEquals(n.pages.toLong(), Magazine.poidsSurLeTelephone(ctx, n))

        Magazine.effacer(ctx, n)
        assertTrue("l'effacement n'a rien laissé", !Magazine.estTelecharge(ctx, n))
        assertEquals(0L, Magazine.poidsSurLeTelephone(ctx, n))
    }

    /** L'écran lui-même, pour la relecture : il n'est gardé qu'avec `-Pplanche`. */
    @Test
    fun planche() {
        if (dossier == null) return
        // Un numéro posé sur le téléphone depuis les pages du site, pour que
        // la planche montre les deux états : le chevron et le petit nuage.
        val pose = Magazine.numeros(ctx).drop(2).first()
        // Le dossier de travail du test est le module, pas la racine : on
        // essaie les deux chemins plutôt que de parier.
        val source = listOf("../../docs/magazine/pages/", "../docs/magazine/pages/", "docs/magazine/pages/")
            .map { File(it + pose.id) }.firstOrNull { it.isDirectory } ?: File("introuvable")
        if (source.isDirectory) {
            Magazine.dossier(ctx, pose).mkdirs()
            for (p in 1..pose.pages) {
                val f = File(source, (if (p < 10) "0" else "") + p + ".webp")
                if (f.exists()) f.copyTo(Magazine.fichierPage(ctx, pose, p), overwrite = true)
            }
        }

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val ecran = EcranMagazine()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, ecran, "magazine").commitNow()
        val vue = ecran.requireView()
        // Les couvertures arrivent d'un fil : les attendre, sinon la planche
        // ne montre que les places creusées.
        Thread.sleep(600)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        val d = ctx.resources.displayMetrics.density
        val l = (360 * d).toInt()
        val h = (800 * d).toInt()
        vue.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        vue.layout(0, 0, l, h)
        val b = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(b))
        File(dossier, "maquette").mkdirs()
        File(dossier, "maquette/magazine_ecran.png").outputStream().use {
            b.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        // L'accueil « du jour », où la carte du magazine vient s'ajouter aux
        // trois autres. Il est construit par réflexion : son mode dépend de
        // l'état du clavier dans le système, que ce test n'a pas à simuler.
        val accueil = SettingsActivity::class.java
            .getDeclaredMethod("creerAccueilDuJour").apply { isAccessible = true }
            .invoke(activite) as View
        Thread.sleep(800)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        accueil.setBackgroundColor(Matiere.couleur(Matiere.FOND))
        accueil.setPadding(
            Matiere.dp(ctx, 16f), Matiere.dp(ctx, 12f),
            Matiere.dp(ctx, 16f), Matiere.dp(ctx, 12f)
        )
        accueil.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST)
        )
        accueil.layout(0, 0, l, accueil.measuredHeight)
        val a = Bitmap.createBitmap(l, accueil.measuredHeight, Bitmap.Config.ARGB_8888)
        accueil.draw(Canvas(a))
        File(dossier, "maquette/magazine_accueil.png").outputStream().use {
            a.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        // La lecture hors ligne, page 1 du numéro posé plus haut.
        if (!Magazine.estTelecharge(ctx, pose)) return
        val lecteur = LecteurMagazine.pour(pose)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, lecteur, "lecture").commitNow()
        val vl = lecteur.requireView()
        vl.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        vl.layout(0, 0, l, h)
        Thread.sleep(900)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        vl.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        vl.layout(0, 0, l, h)
        val c = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        vl.draw(Canvas(c))
        File(dossier, "maquette/magazine_lecture.png").outputStream().use {
            c.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
