package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

/**
 * La vignette peinte d'un jeu : une petite scène du jeu sur un aplat de sa
 * couleur, et son nom sur une plaque de kraft.
 *
 * Les cartes du hub portaient un emoji de 40 sp au-dessus de leur titre.
 * Un emoji est dessiné par la police du téléphone : il change d'un appareil à
 * l'autre, il ne dit pas de quoi le jeu a l'air, et des emoji de familles
 * différentes alignés font une liste d'icônes, pas une étagère de jeux. La
 * vignette montre la grille de Mots Mêlés, les lettres de bois de Mots
 * Mélangés, la phrase à trou de Fraz a twou : on reconnaît le jeu avant
 * d'avoir lu son nom.
 *
 * Tout est dessiné dans un repère de référence de 476 × 196 mis à l'échelle de
 * la vue : la vignette est nette à toutes les densités et ne coûte aucune
 * image dans l'APK.
 *
 * **Les mots des scènes sont attestés**, jamais inventés pour l'occasion :
 * `kaz`, `péyi`, `dlo`, `manjé` et `lyann` sont tous au dictionnaire livré et glosés.
 *
 * La plaque est le kraft de [Matiere], le brun de l'application : le blanc y
 * fait 7,61:1. Porté de LuxKeyb 74.3.0, dont la plaque prend leur `ENCRE_BOIS`.
 */
class VignetteJeu(
    context: Context,
    private val nom: String,
    private val scene: Scene,
    private val fond: Int
) : View(context) {

    enum class Scene { SONJE, MELES, MELANGES, KARENAJ, CLOZE, MOKWARE, AN_PLAS, LYANNAJ }

    companion object {
        private const val REF_L = 476f
        private const val REF_H = 196f

        /** La scène d'un jeu, par son nom ; `null` si le jeu n'en a pas. */
        fun scenePour(nom: String): Scene? = when (nom) {
            "Sonjé" -> Scene.SONJE
            "Mots Mêlés" -> Scene.MELES
            "Mots Mélangés" -> Scene.MELANGES
            "Mo an Karénaj" -> Scene.KARENAJ
            "Fraz a twou" -> Scene.CLOZE
            "Mokwaré" -> Scene.MOKWARE
            "Mo an plas" -> Scene.AN_PLAS
            "Lyannaj" -> Scene.LYANNAJ
            else -> null
        }
    }

    private val d = context.resources.displayMetrics.density
    private val hauteurPlaque = 40f * d

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    private val bois = Matiere.couleur(Matiere.BOIS)
    private val boisBord = Matiere.couleur(Matiere.BOIS_BORD)
    private val kraft = Matiere.couleur(Matiere.KRAFT)
    private val encreBois = Color.parseColor("#4E2B18")
    private val cadre = Path()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val l = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(l, (l * REF_H / REF_L + hauteurPlaque).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val l = width.toFloat()
        val hScene = l * REF_H / REF_L
        val rayon = 16f * d

        cadre.reset()
        cadre.addRoundRect(RectF(0f, 0f, l, height.toFloat()), rayon, rayon, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(cadre)

        // La plaque d'abord : elle porte le nom, et la scène se pose dessus.
        p.color = kraft
        canvas.drawRect(0f, 0f, l, height.toFloat(), p)

        canvas.save()
        canvas.scale(l / REF_L, hScene / REF_H)
        p.color = fond
        canvas.drawRect(0f, 0f, REF_L, REF_H, p)
        when (scene) {
            Scene.SONJE -> sonje(canvas)
            Scene.MELES -> meles(canvas)
            Scene.MELANGES -> melanges(canvas)
            Scene.KARENAJ -> karenaj(canvas)
            Scene.CLOZE -> cloze(canvas)
            Scene.MOKWARE -> mokware(canvas)
            Scene.AN_PLAS -> anPlas(canvas)
            Scene.LYANNAJ -> lyannaj(canvas)
        }
        canvas.restore()

        // Le nom, sur la plaque, réduit jusqu'à tenir : « Mo an Karénaj » est
        // deux fois plus long que « Sonjé ».
        texte.color = Color.WHITE
        var taille = 16f * d
        texte.textSize = taille
        while (taille > 10f * d && texte.measureText(nom) > l - 20f * d) {
            taille -= 1f * d
            texte.textSize = taille
        }
        val milieu = hScene + hauteurPlaque / 2f
        canvas.drawText(nom, l / 2f, milieu - (texte.descent() + texte.ascent()) / 2f, texte)
        canvas.restore()
    }

    // --- les huit scènes, dans le repère 476 × 196 -------------------------

    private fun rect(c: Canvas, x: Float, y: Float, x2: Float, y2: Float, r: Float, couleur: Int) {
        p.style = Paint.Style.FILL
        p.color = couleur
        c.drawRoundRect(x, y, x2, y2, r, r, p)
    }

    private fun contour(
        c: Canvas, x: Float, y: Float, x2: Float, y2: Float,
        r: Float, couleur: Int, ep: Float
    ) {
        p.style = Paint.Style.STROKE
        p.strokeWidth = ep
        p.color = couleur
        c.drawRoundRect(x, y, x2, y2, r, r, p)
        p.style = Paint.Style.FILL
    }

    private fun lettre(c: Canvas, s: String, x: Float, y: Float, taille: Float, couleur: Int) {
        texte.textSize = taille
        texte.color = couleur
        c.drawText(s, x, y - (texte.descent() + texte.ascent()) / 2f, texte)
    }

    /** Trois fiches posées en éventail : les cartes à revoir. */
    private fun sonje(c: Canvas) {
        for ((dx, dy) in listOf(-70f to 10f, 0f to -6f, 70f to 4f)) {
            val cx = REF_L / 2 + dx
            val cy = REF_H / 2 + dy
            rect(c, cx - 52, cy - 58, cx + 52, cy + 58, 8f, Color.parseColor("#F6EEE0"))
            contour(c, cx - 52, cy - 58, cx + 52, cy + 58, 8f, encreBois, 4f)
            p.color = boisBord
            c.drawRect(cx - 30, cy - 23, cx + 30, cy - 17, p)
            p.color = Color.parseColor("#D8C5AE")
            c.drawRect(cx - 30, cy + 1, cx + 12, cy + 7, p)
        }
    }

    /** La grille de Mots Mêlés, « kaz » surligné dedans. */
    private fun meles(c: Canvas) {
        val cote = 58f
        val ox = (REF_L - 6 * cote) / 2
        val oy = 12f
        for (r in 0 until 3) for (col in 0 until 6) {
            val x = ox + col * cote
            val y = oy + r * cote
            rect(c, x + 3, y + 3, x + cote - 3, y + cote - 3, 5f, Color.parseColor("#F3E6F7"))
        }
        rect(c, ox + cote + 6, oy + cote + 6, ox + 4 * cote - 6, oy + 2 * cote - 6,
            26f, Color.parseColor("#FFD08A"))
        "KAZ".forEachIndexed { i, l ->
            lettre(c, l.toString(), ox + (i + 1) * cote + cote / 2, oy + cote + cote / 2,
                30f, Color.parseColor("#7A1C8C"))
        }
    }

    /** Les lettres de bois de Mots Mélangés, « péyi » en désordre. */
    private fun melanges(c: Canvas) {
        val lettres = listOf(
            Triple("Y", -120f, 6f) to -9f, Triple("P", -40f, -10f) to 5f,
            Triple("I", 40f, 8f) to -5f, Triple("É", 120f, -4f) to 8f
        )
        for ((t, angle) in lettres) {
            val (s, dx, dy) = t
            c.save()
            c.rotate(angle, REF_L / 2 + dx, REF_H / 2 + dy)
            val cx = REF_L / 2 + dx
            val cy = REF_H / 2 + dy
            rect(c, cx - 46, cy - 36, cx + 46, cy + 56, 12f, boisBord)
            rect(c, cx - 46, cy - 44, cx + 46, cy + 48, 12f, bois)
            lettre(c, s, cx, cy, 52f, encreBois)
            c.restore()
        }
    }

    /** Les cases vertes et jaunes de Mo an Karénaj, une partie en cours. */
    private fun karenaj(c: Canvas) {
        val cote = 58f
        for (r in 0 until 3) for (col in 0 until 5) {
            val x = REF_L / 2 - 2.5f * cote + col * cote
            val y = 24f + r * cote
            // Deux lettres bien placées en haut, deux mal placées en dessous,
            // la dernière ligne encore vide : une partie, pas un motif.
            val couleur = when {
                r == 0 && (col == 2 || col == 4) -> Color.parseColor("#2E7D32")
                r == 1 && col % 2 == 0 -> Color.parseColor("#F0C020")
                else -> Color.parseColor("#EAF4EA")
            }
            rect(c, x + 4, y + 4, x + cote - 4, y + cote - 4, 6f, couleur)
        }
    }

    /** La phrase à trou de Fraz a twou, et le mot qui va dedans. */
    private fun cloze(c: Canvas) {
        p.color = Color.parseColor("#FFF0DB")
        c.drawRect(40f, 50f, 150f, 62f, p)
        rect(c, 170f, 34f, 300f, 78f, 8f, Color.parseColor("#C86A00"))
        p.color = Color.parseColor("#FFF0DB")
        c.drawRect(320f, 50f, REF_L - 40, 62f, p)
        val cx = REF_L / 2
        rect(c, cx - 66, REF_H - 96, cx + 66, REF_H - 24, 12f, boisBord)
        rect(c, cx - 66, REF_H - 104, cx + 66, REF_H - 32, 12f, bois)
        lettre(c, "dlo", cx, REF_H - 68, 40f, encreBois)
    }

    /** La croix de Mokwaré, « kaz » écrit dedans. */
    private fun mokware(c: Canvas) {
        val cote = 46f
        val ox = REF_L / 2 - 3 * cote
        val oy = 22f
        val pleins = setOf(
            0 to 1, 1 to 0, 1 to 1, 1 to 2, 1 to 3, 1 to 4,
            2 to 1, 3 to 1, 0 to 4, 2 to 4, 3 to 4
        )
        for (r in 0 until 4) for (col in 0 until 6) if ((r to col) in pleins) {
            rect(c, ox + col * cote + 3, oy + r * cote + 3,
                ox + col * cote + cote - 3, oy + r * cote + cote - 3,
                4f, Color.parseColor("#FBF3F6"))
        }
        listOf(0 to "K", 1 to "A", 2 to "Z").forEach { (col, l) ->
            lettre(c, l, ox + col * cote + cote / 2, oy + cote + cote / 2,
                30f, Color.parseColor("#8E0E40"))
        }
    }

    /** La grille vide de Mo an plas, et le mot à caser. */
    private fun anPlas(c: Canvas) {
        val cote = 44f
        val ox = 40f
        val oy = 30f
        for (r in 0 until 4) for (col in 0 until 5) {
            rect(c, ox + col * cote + 3, oy + r * cote + 3,
                ox + col * cote + cote - 3, oy + r * cote + cote - 3, 5f,
                if (col < 3) Color.parseColor("#E7F2F0") else Color.parseColor("#B9D8D3"))
        }
        c.save()
        c.rotate(-6f, REF_L - 130, REF_H - 70)
        rect(c, REF_L - 250, REF_H - 100, REF_L - 20, REF_H - 32, 12f, boisBord)
        rect(c, REF_L - 250, REF_H - 108, REF_L - 20, REF_H - 40, 12f, bois)
        lettre(c, "MANJÉ", REF_L - 135, REF_H - 74, 34f, encreBois)
        c.restore()
    }

    /** Les lettres de Lyannaj dans leur kwi, « lyann » relié d'un trait. */
    private fun lyannaj(c: Canvas) {
        val lettres = listOf(
            Triple("L", 86f, 128f), Triple("Y", 150f, 54f), Triple("A", 236f, 134f),
            Triple("N", 318f, 54f), Triple("N", 390f, 128f)
        )
        p.color = Color.parseColor("#6E2410")
        c.drawOval(22f, 8f, REF_L - 22, REF_H - 6, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 14f
        p.strokeJoin = Paint.Join.ROUND
        p.color = Color.parseColor("#FFC24B")
        val trace = Path()
        lettres.forEachIndexed { i, (_, x, y) -> if (i == 0) trace.moveTo(x, y) else trace.lineTo(x, y) }
        c.drawPath(trace, p)
        p.style = Paint.Style.FILL
        for ((s, x, y) in lettres) {
            p.color = boisBord
            c.drawCircle(x, y + 5, 33f, p)
            p.color = bois
            c.drawCircle(x, y, 33f, p)
            lettre(c, s, x, y, 40f, encreBois)
        }
    }
}
