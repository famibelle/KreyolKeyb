package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.example.kreyolkeyboard.carnet.Dechirure
import com.example.kreyolkeyboard.carnet.FaceSachet
import com.example.kreyolkeyboard.carnet.Ornement
import com.example.kreyolkeyboard.carnet.Rarete

/**
 * Le sachet de madras, en petit, posé dans une carte d'écran (27.20.0).
 *
 * La carte du mot du jour annonçait sa pochette en texte : « ✂ À déchirer »
 * au-dessus d'une ligne, sur une carte de papier vide. Le montrer dit en une
 * image ce que deux lignes disaient mal.
 *
 * **C'est le même sachet que celui qu'on déchire** : depuis la 27.22.0 les
 * deux sont peints par [FaceSachet], ici à plat, en une image. On touche
 * « Déchirer » et l'objet qui s'ouvre est celui qu'on avait sous les yeux.
 *
 * L'image se prépare hors du fil principal (le dos d'une carte est le dessin
 * le plus cher de l'application), puis se pose une fois : une carte d'accueil
 * se redessine à chaque défilement de la colonne.
 */
class SachetMadras(context: Context, private val etiquette: String = "Mot du jour") : View(context) {

    private var image: Bitmap? = null
    /** Le tour de rendu : une image finie après un changement de taille est jetée. */
    private var tour = 0
    private val pinceau = Paint(Paint.FILTER_BITMAP_FLAG)

    init {
        contentDescription = "Pochette scellée du mot du jour"
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        val mien = ++tour
        if (w <= 0 || h <= 0) return
        val ctx = context.applicationContext
        val mot = resources.getQuantityString(R.plurals.sachet_cartes, 1)
        Thread {
            val b = runCatching { peindre(ctx, etiquette, mot, w, h) }.getOrNull() ?: return@Thread
            post { if (mien == tour) { image = b; invalidate() } }
        }.start()
    }

    override fun onDraw(canvas: Canvas) {
        image?.let { canvas.drawBitmap(it, 0f, 0f, pinceau) }
    }

    companion object {
        /** Le sachet du mot du jour, en [w] × [h] pixels. */
        internal fun peindre(ctx: Context, etiquette: String, mot: String, w: Int, h: Int): Bitmap =
            FaceSachet.aplat(ctx, etiquette, 1, mot, PICTO, w, h) { l ->
                val dos = Bitmap.createBitmap(
                    l, (l * Ornement.HAUTEUR / Ornement.LARGEUR).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888
                )
                val c = Canvas(dos)
                c.scale(l / Ornement.LARGEUR, dos.height / Ornement.HAUTEUR)
                val logo = runCatching { BitmapFactory.decodeResource(ctx.resources, R.drawable.logo_potomitan) }.getOrNull()
                Ornement.dosOrne(c, Rarete.COMMUN, Dechirure.KRAFT, Dechirure.NOM_DOS, logo)
                dos
            }

        /** Le soleil qui se lève : le repère du mot du jour sur ses deux sachets. */
        const val PICTO = "🌅"
    }
}
