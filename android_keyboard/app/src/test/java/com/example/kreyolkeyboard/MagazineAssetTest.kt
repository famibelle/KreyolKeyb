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

    /**
     * Le lecteur monté dans une activité, à la taille donnée.
     *
     * Posé dans le contenu plutôt qu'en dialogue : Robolectric n'a pas de
     * fenêtre à cacher, et c'est l'écran lui-même qu'on veut mesurer.
     */
    private fun lecteur(l: Int, h: Int): View {
        val n = Magazine.numeros(ctx).first()
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val lecteur = LecteurMagazine.pour(n)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, lecteur, "lecture").commitNow()
        val vue = lecteur.requireView()
        vue.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        )
        vue.layout(0, 0, l, h)
        // Pas d'`idle()` ici : l'écran couché pose une animation qui se
        // reprogramme à chaque trame, et la boucle ne rendrait jamais la
        // main. Les rangées, elles, sont construites pendant la mise en
        // page, donc il n'y a rien à attendre.
        return vue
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

    private fun texte(vue: View, morceau: String): android.widget.TextView? =
        descendre(vue) { it is android.widget.TextView && it.text.contains(morceau) }
            as android.widget.TextView?

    /** Les pages d'une rangée du lecteur, visibles ou non. */
    private fun pages(vue: View): List<View> {
        val l = ArrayList<View>()
        fun parcourir(v: View) {
            if (v.javaClass.simpleName == "VuePage") l.add(v)
            if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) parcourir(v.getChildAt(i))
            }
        }
        parcourir(vue)
        return l
    }

    /**
     * Debout une page, couché la double page : c'est la façon de tenir
     * l'écran qui décide, pas la taille de l'appareil, donc une tablette
     * donne les deux selon le sens où on la tient.
     *
     * La rangée est comptée plutôt que le compteur lu : la couverture reste
     * seule des deux côtés, et c'est la rangée qui porte le pliage.
     */
    @Test
    @Config(qualifiers = "fr-w800dp-h1280dp-port-xhdpi")
    fun deboutLeLecteurMontreUneSeulePage() {
        val d = ctx.resources.displayMetrics.density
        val vue = lecteur((800 * d).toInt(), (1280 * d).toInt())
        assertEquals("une page par rangée", 1, pages(vue).size)
        assertNotNull("le compteur dit une page seule", texte(vue, "1 / "))
    }

    @Test
    @Config(qualifiers = "fr-w1280dp-h800dp-land-xhdpi")
    fun coucheLeLecteurOuvreDeuxPages() {
        val d = ctx.resources.displayMetrics.density
        val vue = lecteur((1280 * d).toInt(), (800 * d).toInt())
        val rangee = pages(vue)
        assertEquals("deux pages par rangée", 2, rangee.size)
        // La couverture reste seule, comme sur le site : la seconde place
        // s'efface pour la laisser au milieu.
        assertEquals("la couverture reste seule", View.GONE, rangee[1].visibility)
        assertNotNull("le compteur dit la page 1", texte(vue, "1 / "))
    }

    /**
     * Le plein écran se prend d'un toucher et se rend **au pincement**, le
     * geste par lequel on referme une photo. Sans ce retour, il n'y aurait
     * plus rien à toucher pour en sortir.
     */
    @Test
    fun lePleinEcranSeRendAuPincement() {
        val d = ctx.resources.displayMetrics.density
        val vue = lecteur((360 * d).toInt(), (800 * d).toInt())
        val bouton = descendre(vue) { it.contentDescription == "Plein écran" }
            ?: error("pas de bouton plein écran")
        val enTete = bouton.parent as View
        assertEquals(View.VISIBLE, enTete.visibility)
        bouton.performClick()
        assertEquals("l'en-tête s'efface", View.GONE, enTete.visibility)

        val page = descendre(vue) { it.javaClass.simpleName == "VuePage" }
            ?: error("pas de page")
        pincer(page)
        assertEquals("l'en-tête revient", View.VISIBLE, enTete.visibility)
    }

    /** Deux doigts qui se rapprochent, sur la vue donnée. */
    private fun pincer(vue: View) {
        val t = android.os.SystemClock.uptimeMillis()
        val props = arrayOf(
            android.view.MotionEvent.PointerProperties().apply { id = 0 },
            android.view.MotionEvent.PointerProperties().apply { id = 1 }
        )
        fun coords(x1: Float, x2: Float) = arrayOf(
            android.view.MotionEvent.PointerCoords().apply { x = x1; y = 300f },
            android.view.MotionEvent.PointerCoords().apply { x = x2; y = 300f }
        )
        fun envoyer(action: Int, n: Int, x1: Float, x2: Float, dt: Long) {
            val e = android.view.MotionEvent.obtain(
                t, t + dt, action, n, props, coords(x1, x2),
                0, 0, 1f, 1f, 0, 0,
                android.view.InputDevice.SOURCE_TOUCHSCREEN, 0
            )
            vue.dispatchTouchEvent(e)
            e.recycle()
        }
        envoyer(android.view.MotionEvent.ACTION_DOWN, 1, 100f, 100f, 0)
        envoyer(
            android.view.MotionEvent.ACTION_POINTER_DOWN or (1 shl 8), 2,
            100f, 900f, 10
        )
        envoyer(android.view.MotionEvent.ACTION_MOVE, 2, 200f, 800f, 30)
        envoyer(android.view.MotionEvent.ACTION_MOVE, 2, 300f, 700f, 50)
        envoyer(android.view.MotionEvent.ACTION_MOVE, 2, 420f, 520f, 70)
        envoyer(
            android.view.MotionEvent.ACTION_POINTER_UP or (1 shl 8), 2,
            420f, 520f, 90
        )
        envoyer(android.view.MotionEvent.ACTION_UP, 1, 420f, 420f, 100)
    }

    /** L'écran lui-même, pour la relecture : il n'est gardé qu'avec `-Pplanche`. */
    /**
     * L'accueil « du jour », construit par réflexion comme dans [planche] :
     * son mode dépend de l'état du clavier dans le système, que ce test n'a
     * pas à simuler. Le contenu arrive de fils de fond (liste, couvertures,
     * mot du jour), donc on attend qu'un texte apparaisse plutôt que de
     * dormir un temps fixe.
     */
    private fun accueil(attendu: String): View {
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val vue = SettingsActivity::class.java
            .getDeclaredMethod("creerAccueilDuJour").apply { isAccessible = true }
            .invoke(activite) as View
        repeat(60) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            if (texte(vue, attendu) != null) return vue
            Thread.sleep(100)
        }
        return vue
    }

    @Test
    fun laCarteDuMagazineMontreLeNumeroDuMois() {
        val n = Magazine.numeros(ctx).first()
        val vue = accueil(n.titre)
        assertNotNull("le titre du numéro du mois manque", texte(vue, n.titre))
        assertNotNull("le bouton Lire manque", texte(vue, "Lire"))
        // La pastille « Nouveau » tant que le numéro n'a pas été ouvert.
        assertNotNull("la pastille Nouveau manque", texte(vue, "Nouveau"))
    }

    @Test
    fun laPastilleNouveauSEteintUneFoisLeNumeroOuvert() {
        val n = Magazine.numeros(ctx).first()
        Magazine.noterLecture(ctx, n, n.pages)
        assertTrue(Magazine.estOuvert(ctx, n))
        val vue = accueil(n.titre)
        assertEquals("« Nouveau » survit à la lecture", null, texte(vue, "Nouveau"))
    }

    @Test
    fun unNumeroCommenceSeReprend() {
        // Un autre numéro que celui du mois, arrêté en cours de route : la
        // carte doit proposer de le reprendre et dire où l'on en est.
        val n = Magazine.numeros(ctx).drop(1).first()
        Magazine.noterLecture(ctx, n, 7)
        val lecture = Magazine.derniereLecture(ctx)
        assertNotNull("la lecture n'est pas retenue", lecture)
        assertEquals(7, lecture!!.page)
        val vue = accueil("Reprendre")
        assertNotNull("« Reprendre » manque", texte(vue, "Reprendre ${n.titre}"))
        assertNotNull("la page manque", texte(vue, "Page 7 sur ${n.pages}"))
        assertNotNull("le bouton Continuer manque", texte(vue, "Continuer"))
    }

    @Test
    fun unNumeroFiniNeSeReprendPas() {
        val n = Magazine.numeros(ctx).drop(1).first()
        Magazine.noterLecture(ctx, n, n.pages)
        assertEquals("un numéro lu jusqu'au bout se reprendrait", null, Magazine.derniereLecture(ctx))
    }

    /**
     * La pochette scellée du mot du jour : le sachet de madras, l'indice et le
     * bouton. Elle remplaçait un « ✂ À déchirer » sur une carte vide.
     */
    @Test
    fun laPochetteDuMotDuJourSeMontre() {
        val vue = accueil("Déchirer")
        assertNotNull("le bouton Déchirer manque", texte(vue, "Déchirer"))
        assertNotNull(
            "le sachet de madras manque",
            descendre(vue) { it is SachetMadras }
        )
        // L'indice dit trois choses vraies sans nommer le mot.
        assertNotNull("l'indice manque", texte(vue, "lettres,"))
    }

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
        // Hauteur libre, et non bornée à l'écran : l'accueil vit dans une
        // colonne qui défile, et une mesure en AT_MOST écrase la dernière
        // carte dans ce qui reste, ce qui montrerait un défaut qui n'existe
        // pas (bouton sans texte, ligne rognée).
        accueil.measure(
            View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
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
