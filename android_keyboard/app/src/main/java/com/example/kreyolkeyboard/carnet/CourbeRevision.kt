package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.View
import com.example.kreyolkeyboard.R
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * La courbe des révisions d'une carte, au dos de sa fiche. Idée 19 de
 * `IDEES-A-EXPLORER.md`, portée de LuxKeyb 45.1.0 : le niveau, de 0 à
 * « acquise », jour après jour, **en marches d'escalier**, puisqu'un niveau
 * ne change qu'à une révision et tient jusqu'à la suivante.
 *
 * La marche est en ardoise, pour que le vert d'une peu commune ne se
 * confonde pas avec ses points ; le départ, à la couleur de la rareté. Un
 * point vert pour une révision réussie, un rouge pour une carte qui repart
 * du début ; un pointillé tient le dernier niveau jusqu'à aujourd'hui. Sous
 * la courbe, la date du premier point et « aujourd'hui ». Les points
 * viennent de [HistoriqueRevision.points].
 */
class CourbeRevision(
    context: Context,
    private val points: List<Pair<Int, Int>>,
    private val pas: List<HistoriqueRevision.Pas>,
    private val aujourdHui: Int,
    private val accent: Int
) : View(context) {

    private val d = resources.displayMetrics.density
    private val niveaux = Sonje.BOITE_ACQUISE

    private val grille = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFEFE9DA.toInt(); strokeWidth = d
    }
    private val sommet = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = OR; strokeWidth = 1.5f * d
    }
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 3f * d; color = ARDOISE
        strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
    }
    private val tenue = Paint(trait).apply {
        strokeWidth = 2f * d
        pathEffect = DashPathEffect(floatArrayOf(5f * d, 5f * d), 0f)
        alpha = 150
    }
    private val point = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 2f * d; color = 0xFFFFFFFF.toInt()
    }
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF6D6D6D.toInt(); textSize = 11f * d
    }
    private val texteOr = Paint(texte).apply {
        color = 0xFF9A7414.toInt(); typeface = Typeface.DEFAULT_BOLD
    }

    override fun onMeasure(largeur: Int, hauteur: Int) {
        setMeasuredDimension(MeasureSpec.getSize(largeur), (150 * d).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        if (points.isEmpty()) return
        val gauche = 24f * d
        val droite = width - 8f * d
        val haut = 20f * d
        val bas = height - 24f * d
        fun y(niveau: Int) = bas - (bas - haut) * niveau / niveaux
        val debut = points.first().first
        val fin = maxOf(aujourdHui, points.last().first, debut + 1)
        fun x(jour: Int) = gauche + (droite - gauche) * (jour - debut) / (fin - debut).toFloat()

        // Les niveaux : un filet par niveau, celui du sommet en or.
        for (n in 0..niveaux) {
            canvas.drawLine(gauche, y(n), droite, y(n), if (n == niveaux) sommet else grille)
            if (n < niveaux) canvas.drawText(n.toString(), 4f * d, y(n) + 4f * d, texte)
        }
        canvas.drawText(
            context.getString(R.string.fiche_revisions_acquise), gauche, haut - 5f * d, texteOr
        )

        // Les marches : le niveau tient jusqu'à la révision suivante.
        val chemin = Path().apply {
            moveTo(x(points[0].first), y(points[0].second))
            for (i in 1 until points.size) {
                lineTo(x(points[i].first), y(points[i - 1].second))
                lineTo(x(points[i].first), y(points[i].second))
            }
        }
        canvas.drawPath(chemin, trait)
        val dernier = points.last()
        if (aujourdHui > dernier.first) canvas.drawLine(
            x(dernier.first), y(dernier.second), x(aujourdHui), y(dernier.second), tenue
        )

        // Le départ en creux, puis un point par révision.
        point.color = accent
        canvas.drawCircle(x(points[0].first), y(points[0].second), 4.5f * d, point)
        point.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(x(points[0].first), y(points[0].second), 2.2f * d, point)
        for ((i, p) in pas.withIndex()) {
            val cx = x(points[i + 1].first)
            val cy = y(points[i + 1].second)
            point.color = if (p.reussie) VERT else ROUGE
            canvas.drawCircle(cx, cy, 5f * d, point)
            canvas.drawCircle(cx, cy, 5f * d, bord)
        }

        // Les dates : le premier point à gauche, aujourd'hui à droite. En
        // UTC et au milieu du jour : le jour de [Sonje] est un numéro de
        // jour, pas un instant, et le fuseau le ferait glisser d'un cran.
        val format = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.FRANCE).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        canvas.drawText(format.format(Date(debut * JOUR + JOUR / 2)), gauche, height - 5f * d, texte)
        val aDroite = context.getString(R.string.fiche_revisions_aujourdhui)
        canvas.drawText(aDroite, droite - texte.measureText(aDroite), height - 5f * d, texte)
    }

    companion object {
        private const val JOUR = 86_400_000L
        private const val OR = 0xFFD4A62A.toInt()
        private const val ARDOISE = 0xFF4E5D6C.toInt()
        const val VERT = 0xFF2E9E5B.toInt()
        const val ROUGE = 0xFFD0473E.toInt()
    }
}
