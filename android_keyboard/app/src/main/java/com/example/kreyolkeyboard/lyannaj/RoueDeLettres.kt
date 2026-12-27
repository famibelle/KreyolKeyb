package com.example.kreyolkeyboard.lyannaj

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.example.kreyolkeyboard.Matiere
import com.example.kreyolkeyboard.table.TableDeJeu
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * La roue de Lyannaj : des lettres de bois posées en rond dans un kwi, la
 * moitié de calebasse, et le trait doré qu'on tire de l'une à l'autre.
 *
 * On glisse d'une lettre à la suivante, et lever le doigt propose le mot ;
 * revenir sur l'avant-dernière lettre défait la dernière. On peut aussi
 * **toucher** les lettres une à une, puis retoucher la dernière pour proposer :
 * c'est le seul chemin d'un lecteur d'écran, et d'une main qui ne glisse pas.
 *
 * Un doigt posé hors des lettres n'est pas pris : l'écran défile encore.
 */
@SuppressLint("ViewConstructor")
class RoueDeLettres(
    context: Context,
    /** Le tracé vient de changer : les lettres reliées, dans l'ordre. */
    private val surTrace: (String) -> Unit,
    /** Le mot est proposé. */
    private val surMot: (String) -> Unit,
    /** Vrai si un mot touché lettre à lettre peut être proposé sans attendre. */
    private val complet: (String) -> Boolean
) : View(context) {

    private val d = resources.displayMetrics.density
    private val seuil = ViewConfiguration.get(context).scaledTouchSlop

    private var lettres: List<Char> = emptyList()
    private val chemin = mutableListOf<Int>()

    /** Le doigt glisse en ce moment, et sa position : le trait va jusqu'à lui. */
    private var glisse = false
    private var tenue = false
    private var xDoigt = 0f
    private var yDoigt = 0f
    private var xDepart = 0f
    private var yDepart = 0f
    /** La lettre touchée était déjà la dernière : la relâcher propose le mot. */
    private var retouche = false

    var actif = true
        set(valeur) { field = valeur; if (!valeur) effacer(); invalidate() }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = OR
    }
    private val encre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        color = Color.parseColor(TableDeJeu.ENCRE_BOIS)
    }
    private val ligne = Path()
    private var fondKwi: Shader? = null

    private val bois = Matiere.couleur(Matiere.BOIS)
    private val boisClair = Matiere.couleur(Matiere.BOIS_CLAIR)
    private val boisBord = Matiere.couleur(Matiere.BOIS_BORD)

    private val aide = object : ExploreByTouchHelper(this) {
        override fun getVirtualViewAt(x: Float, y: Float): Int =
            lettreSous(x, y).let { if (it < 0) HOST_ID else it }

        override fun getVisibleVirtualViews(ids: MutableList<Int>) { ids.addAll(lettres.indices) }

        override fun onPopulateNodeForVirtualView(id: Int, noeud: AccessibilityNodeInfoCompat) {
            val nom = lettres.getOrNull(id)?.uppercase() ?: ""
            val rang = chemin.indexOf(id)
            noeud.contentDescription = if (rang < 0) nom else "$nom, reliée en position ${rang + 1}"
            noeud.className = "android.widget.Button"
            noeud.isEnabled = actif
            noeud.isSelected = rang >= 0
            noeud.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK)
            val r = rayonLettre().toInt()
            val x = xDe(id).toInt()
            val y = yDe(id).toInt()
            @Suppress("DEPRECATION")
            noeud.setBoundsInParent(Rect(x - r, y - r, x + r, y + r))
        }

        override fun onPerformActionForVirtualView(id: Int, action: Int, arguments: Bundle?): Boolean {
            if (action != AccessibilityNodeInfoCompat.ACTION_CLICK || !actif || id !in lettres.indices) return false
            toucher(id, retouche = chemin.lastOrNull() == id)
            return true
        }
    }

    init {
        ViewCompat.setAccessibilityDelegate(this, aide)
    }

    /** Pose [lettres] sur la roue et efface le tracé. */
    fun montrer(lettres: List<Char>) {
        this.lettres = lettres
        chemin.clear()
        glisse = false
        aide.invalidateRoot()
        invalidate()
    }

    fun effacer() {
        if (chemin.isEmpty() && !glisse) return
        chemin.clear()
        glisse = false
        aide.invalidateRoot()
        invalidate()
        surTrace("")
    }

    private fun mot(): String = chemin.map { lettres[it] }.joinToString("")

    // --- La géométrie ------------------------------------------------------

    private fun rayon(): Float = min(width, height) / 2f - 4 * d
    private fun rayonLettre(): Float = rayon() * 0.2f
    private fun angle(i: Int): Double = -PI / 2 + 2 * PI * i / lettres.size.coerceAtLeast(1)

    /** Le centre de la lettre [i], dans la vue. */
    fun xDe(i: Int): Float = width / 2f + rayon() * 0.7f * cos(angle(i)).toFloat()
    fun yDe(i: Int): Float = height / 2f + rayon() * 0.7f * sin(angle(i)).toFloat()

    private fun lettreSous(x: Float, y: Float, marge: Float = 1.3f): Int =
        lettres.indices.firstOrNull { hypot(x - xDe(it), y - yDe(it)) <= rayonLettre() * marge } ?: -1

    override fun onMeasure(largeur: Int, hauteur: Int) {
        val l = MeasureSpec.getSize(largeur)
        val cote = min(l, (COTE_DP * d).toInt())
        setMeasuredDimension(if (MeasureSpec.getMode(largeur) == MeasureSpec.EXACTLY) l else cote, cote)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        fondKwi = RadialGradient(
            w / 2f, h / 2f, rayon().coerceAtLeast(1f),
            intArrayOf(Color.parseColor("#6D4A33"), Color.parseColor("#5A3A27"), Color.parseColor("#432A1B")),
            floatArrayOf(0f, 0.75f, 1f), Shader.TileMode.CLAMP
        )
    }

    // --- Le geste ----------------------------------------------------------

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        aide.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val i = lettreSous(e.x, e.y)
                if (!actif || i < 0) return false
                // Ni le défilement ni les onglets ne prennent le geste.
                parent?.requestDisallowInterceptTouchEvent(true)
                tenue = true
                glisse = false
                xDepart = e.x
                yDepart = e.y
                retouche = chemin.lastOrNull() == i
                if (!retouche) relier(i)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!tenue) return false
                if (!glisse) {
                    if (hypot(e.x - xDepart, e.y - yDepart) < seuil) return true
                    glisse = true
                }
                // Un geste vif saute des lettres entre deux événements : les
                // points intermédiaires sont dans l'historique.
                for (h in 0 until e.historySize) traverser(e.getHistoricalX(h), e.getHistoricalY(h))
                traverser(e.x, e.y)
                xDoigt = e.x
                yDoigt = e.y
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!tenue) return false
                tenue = false
                parent?.requestDisallowInterceptTouchEvent(false)
                val glissait = glisse
                glisse = false
                when {
                    // Un doigt qui a tremblé sur une seule lettre l'a touchée.
                    glissait && chemin.size > 1 -> proposer()
                    else -> finirAppui(retouche)
                }
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (!tenue) return false
                tenue = false
                parent?.requestDisallowInterceptTouchEvent(false)
                effacer()
                return true
            }
        }
        return super.onTouchEvent(e)
    }

    private fun traverser(x: Float, y: Float) {
        // Plus serré qu'à la pose : en passant près d'une lettre on ne la veut pas toujours.
        val i = lettreSous(x, y, 1.05f)
        if (i < 0 || i == chemin.lastOrNull()) return
        if (chemin.size >= 2 && chemin[chemin.size - 2] == i) {
            chemin.removeAt(chemin.size - 1)
            change()
        } else relier(i)
    }

    private fun relier(i: Int) {
        if (i in chemin) return
        chemin += i
        change()
    }

    private fun change() {
        surTrace(mot())
        aide.invalidateRoot()
        invalidate()
    }

    /** Une lettre touchée par un lecteur d'écran, comme du doigt. */
    private fun toucher(i: Int, retouche: Boolean) {
        if (!retouche) relier(i)
        finirAppui(retouche)
    }

    private fun finirAppui(retouche: Boolean) {
        if ((retouche && chemin.size > 1) || complet(mot())) proposer()
        // Retoucher la seule lettre reliée la délie.
        else if (retouche) effacer()
    }

    private fun proposer() {
        val mot = mot()
        chemin.clear()
        aide.invalidateRoot()
        invalidate()
        surMot(mot)
    }

    // --- Le dessin ---------------------------------------------------------

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = rayon()

        // Le kwi : son bord de calebasse, puis l'intérieur sombre.
        p.style = Paint.Style.FILL
        p.color = Color.parseColor("#A9774F")
        canvas.drawCircle(cx, cy, r, p)
        p.shader = fondKwi
        canvas.drawCircle(cx, cy, r - 6 * d, p)
        p.shader = null

        // Le trait, sous les lettres : on lit toujours ce qu'on relie.
        if (chemin.isNotEmpty()) {
            ligne.reset()
            chemin.forEachIndexed { k, i -> if (k == 0) ligne.moveTo(xDe(i), yDe(i)) else ligne.lineTo(xDe(i), yDe(i)) }
            if (glisse) ligne.lineTo(xDoigt, yDoigt)
            trait.strokeWidth = r * 0.085f
            canvas.drawPath(ligne, trait)
        }

        val rl = rayonLettre()
        encre.textSize = rl * 1.15f
        lettres.forEachIndexed { i, c ->
            val x = xDe(i)
            val y = yDe(i)
            val reliee = i in chemin
            p.color = if (reliee) Color.parseColor("#C88719") else boisBord
            canvas.drawCircle(x, y + 3 * d, rl, p)
            p.color = when { reliee -> OR; actif -> bois; else -> boisClair }
            canvas.drawCircle(x, y, rl, p)
            canvas.drawText(c.uppercase(), x, y - (encre.descent() + encre.ascent()) / 2f, encre)
        }
    }

    companion object {
        /** Le côté de la roue : sept lettres y gardent 48 dp de large chacune. */
        const val COTE_DP = 264f
        private val OR = Color.parseColor("#FFC24B")
    }
}
