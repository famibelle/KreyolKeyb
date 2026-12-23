package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Les paysages et les cartes du magazine, dessinés par le code de l'application.
 * Pas un test : `magazine/dessiner.sh` copie ce fichier dans les tests du carnet,
 * le lance, puis le retire.
 *
 * MAGAZINE_DOSSIER : où poser les images. MAGAZINE_LIEUX : `MARIE_GALANTE:COMMUN,…`.
 * MAGAZINE_MOTS : `mot:MO_AN_PLAS,…`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr", application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DecorsEtCartesTest {
    private val dossier = System.getenv("MAGAZINE_DOSSIER")

    @Test
    fun decors() {
        val lieux = System.getenv("MAGAZINE_LIEUX").orEmpty()
        assumeTrue(dossier != null && lieux.isNotEmpty())
        val zone = Ornement.FENETRE
        val echelle = (System.getenv("MAGAZINE_ECHELLE") ?: "7").toFloat()
        val decoupe = Path().apply { addRect(zone, Path.Direction.CW) }
        for (l in lieux.split(',')) {
            val (lieu, rarete) = l.split(':').let { Lieu.valueOf(it[0]) to Rarete.valueOf(it[1]) }
            val motif = Motif("mo", rarete, zone, souvenir = Souvenir(Saison.CAREME, null), lieuDeLaCarte = lieu).apply { profondeur = true }
            val b = Bitmap.createBitmap((zone.width() * echelle).toInt(), (zone.height() * echelle).toInt(), Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(echelle, echelle); c.translate(-zone.left, -zone.top)
            motif.peindre(c, Paint(Paint.ANTI_ALIAS_FLAG), 0f, decoupe, echelle, avecIris = false, avecSujet = false, regardX = 0f, regardY = 0f)
            File(dossier!!, "${lieu.name.lowercase()}_${rarete.name.lowercase()}.jpg").outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 93, it) }
            b.recycle()
        }
    }

    @Test
    fun cartes() {
        val mots = System.getenv("MAGAZINE_MOTS").orEmpty()
        assumeTrue(dossier != null && mots.isNotEmpty())
        val ctx = RuntimeEnvironment.getApplication()
        val voulus = mots.split(',').map { it.split(':').let { m -> m[0] to JeuCarte.valueOf(m[1]) } }
        Carnet.vider(ctx)
        voulus.forEach { (mot, jeu) -> Carnet.ajouter(ctx, mot, jeu) }
        Carnet.preparer(ctx)
        voulus.forEach { (mot, _) ->
            // Une carte gagnée au carême, hors fête : son lieu est celui des cartes d'aujourd'hui.
            val jour = java.util.Calendar.getInstance().apply { set(2027, java.util.Calendar.APRIL, 10, 12, 0, 0) }.timeInMillis
            val carte = CarteMot(mot, jour, 1, 1, setOf(voulus.first { it.first == mot }.second), lieuRecu = Lieu.nouveau(mot).ordinal)
            val contenu = CarteCarnet.contenu(ctx, carte)
            println("CARTE $mot | ${contenu.rarete} | rang ${contenu.rang} | ${Carnet.lieuDe(carte)} | ${contenu.glose} | ${contenu.exemple} | ${contenu.creditExemple}")
            val v = CarteCarnet.complete(ctx, contenu).also { (it as? CarteOrnee)?.enTheatre() }
            v.measure(View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            v.layout(0, 0, v.measuredWidth, v.measuredHeight)
            val b = Bitmap.createBitmap(v.measuredWidth, v.measuredHeight, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(b))
            File(dossier!!, "$mot.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
