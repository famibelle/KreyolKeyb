package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import com.example.kreyolkeyboard.carnet.Dechirure

/**
 * Le sachet de madras, en petit, posé dans une carte d'écran (27.20.0).
 *
 * La carte du mot du jour annonçait sa pochette en texte : « ✂ À déchirer »
 * au-dessus d'une ligne, sur une carte de papier vide. Or le sachet est déjà
 * dessiné dans l'application, c'est lui qu'on déchire après une partie, et le
 * montrer dit en une image ce que deux lignes disaient mal.
 *
 * **Le tissage est celui de [Dechirure], et sa table de bandes est partagée,
 * jamais recopiée** ([Dechirure.MADRAS]) : les cinq couleurs sont relevées sur
 * le madras de la lettre de décembre 2026, et une seconde table qui dériverait
 * de celle-là donnerait deux madras dans la même application. Comme là-bas, la
 * chaîne est opaque, la trame translucide pour que les croisements foncent
 * d'eux-mêmes, les largeurs sont en dp pour que le carreau garde sa taille
 * d'un téléphone à une tablette, et un fil blanc borde chaque bande verte.
 *
 * Le tissu est peint **une fois** dans une image, puis posé en nuance
 * ([BitmapShader]) : c'est la leçon de la pochette, où `clipPath` coûtait
 * 22 ms l'appel. Ici il n'y a ni animation ni inclinaison, mais une carte
 * d'accueil se redessine à chaque défilement de la colonne.
 *
 * Le titre va sur une **étiquette de papier crème**, comme sur la pochette :
 * de l'or sur du safran ne se lit pas.
 */
class SachetMadras(context: Context, private val etiquette: String = "Mot du jour") : View(context) {

    private val d = resources.displayMetrics.density
    private var tissu: Bitmap? = null
    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = 0x33000000
    }
    private val encreEtiquette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Dechirure.KRAFT
        textSize = 12f * d
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    init {
        contentDescription = "Pochette scellée du mot du jour"
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        tissu?.recycle()
        tissu = if (w > 0 && h > 0) tisser(w, h) else null
    }

    /** La chaîne, la trame, et le volume du sachet par-dessus. */
    private fun tisser(w: Int, h: Int): Bitmap {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val m = Paint()
        m.color = Dechirure.MADRAS_SAFRAN
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), m)
        var x = 0f
        var i = 0
        while (x < w) {
            val (col, large) = Dechirure.MADRAS[i % Dechirure.MADRAS.size]
            val l = large * d
            if (col != Dechirure.MADRAS_SAFRAN) {
                m.color = col; m.alpha = 255
                c.drawRect(x, 0f, minOf(x + l, w.toFloat()), h.toFloat(), m)
                if (col == Dechirure.MADRAS_VERT) {
                    m.color = Color.WHITE; m.alpha = 204
                    c.drawRect(x - 2f * d, 0f, x, h.toFloat(), m)
                }
            }
            x += l; i++
        }
        var y = 0f
        i = Dechirure.DECALAGE_TRAME
        while (y < h) {
            val (col, large) = Dechirure.MADRAS[i % Dechirure.MADRAS.size]
            val l = large * d
            if (col != Dechirure.MADRAS_SAFRAN) {
                m.color = col; m.alpha = 128
                c.drawRect(0f, y, w.toFloat(), minOf(y + l, h.toFloat()), m)
                if (col == Dechirure.MADRAS_VERT) {
                    m.color = Color.WHITE; m.alpha = 128
                    c.drawRect(0f, y - 2f * d, w.toFloat(), y, m)
                }
            }
            y += l; i++
        }
        return b
    }

    override fun onDraw(canvas: Canvas) {
        val t = tissu ?: return
        val w = width.toFloat()
        val h = height.toFloat()
        val r = 5f * d
        pinceau.shader = BitmapShader(t, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(RectF(0f, 0f, w, h), r, r, pinceau)
        pinceau.shader = null

        // La ligne pointillée de la déchirure, et son filet sombre : sur le
        // madras, le pointillé blanc seul se perdait dans les bandes claires.
        val yD = h * 0.17f
        val pointille = Paint()
        pointille.color = Color.WHITE
        pointille.alpha = 230
        var xp = 3f * d
        while (xp < w - 2f * d) {
            canvas.drawRect(xp, yD, minOf(xp + 3f * d, w - 2f * d), yD + 1.6f * d, pointille)
            xp += 7f * d
        }
        pointille.color = 0x55000000
        canvas.drawRect(3f * d, yD + 1.6f * d, w - 3f * d, yD + 2.4f * d, pointille)

        // L'étiquette de papier, rétrécie jusqu'à tenir : « Chanté Nwèl » est
        // plus long que « Mot du jour ».
        val marge = 7f * d
        encreEtiquette.textSize = 12f * d
        while (encreEtiquette.measureText(etiquette) > w - 2 * marge - 10f * d &&
            encreEtiquette.textSize > 7f * d
        ) {
            encreEtiquette.textSize -= 0.5f * d
        }
        val largeur = encreEtiquette.measureText(etiquette) + 14f * d
        val hauteur = encreEtiquette.textSize + 8f * d
        val cy = h * 0.40f
        val etiq = RectF((w - largeur) / 2f, cy - hauteur / 2f, (w + largeur) / 2f, cy + hauteur / 2f)
        pinceau.color = 0xFFF6ECD8.toInt()
        canvas.drawRoundRect(etiq, 3f * d, 3f * d, pinceau)
        canvas.drawText(
            etiquette, w / 2f,
            cy + encreEtiquette.textSize * 0.36f, encreEtiquette
        )

        canvas.drawRoundRect(RectF(0.5f * d, 0.5f * d, w - 0.5f * d, h - 0.5f * d), r, r, bord)
    }
}
