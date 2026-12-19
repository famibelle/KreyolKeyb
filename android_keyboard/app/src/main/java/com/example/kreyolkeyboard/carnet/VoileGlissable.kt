package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ScrollView
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sign

/**
 * Le voile d'une carte ouverte depuis l'éventail : on la chasse dans n'importe
 * quel sens pour revenir aux cartes, comme on repose une carte sur la pile.
 *
 * Le voile retient tous les gestes dès l'appui : sans cela, le glissé latéral
 * remontait jusqu'au pager des onglets, qui changeait d'onglet par-dessus la
 * carte au lieu de rendre l'éventail.
 *
 * Le geste vertical n'est pris que quand la carte ne peut plus défiler dans ce
 * sens : une glose plus haute que l'écran se lit d'abord jusqu'au bout, et c'est
 * le glissé suivant qui la renvoie. Le geste latéral est pris dès qu'il se
 * déclare, la carte ne défilant jamais de côté. L'appui simple reste un clic,
 * qui referme aussi.
 *
 * Sur une carte qui se laisse incliner ([Carton.sensibleAuDoigt]), c'est la
 * vitesse qui départage (2026-12-12, à la demande du propriétaire, qui
 * changeait de carte en voulant la pencher) : un doigt qui glisse lentement
 * prend la carte en main et l'incline, un geste vif la chasse comme ailleurs.
 * Hors de la carte, tout glissé la chasse. L'appui maintenu un quart de
 * seconde la met toujours en main ([Carton.prendreEnMain]).
 *
 * [surEnvol] reçoit le sens du jet sur chaque axe, l'un des deux restant nul :
 * (-1, 0) vers la gauche, (1, 0) vers la droite, (0, -1) vers le haut, (0, 1)
 * vers le bas.
 */
internal class VoileGlissable(
    context: Context,
    private val surEnvol: (Int, Int) -> Unit
) : FrameLayout(context) {

    /** [CARTE] : le geste est laissé à la carte, qui l'incline. */
    private enum class Axe { AUCUN, VERTICAL, HORIZONTAL, CARTE }

    private val seuil = ViewConfiguration.get(context).scaledTouchSlop
    private val vitesseJet = 900f * resources.displayMetrics.density
    /**
     * Sur la carte, la vitesse au départ du doigt sous laquelle il l'incline
     * au lieu de la chasser. Un doigt qui explore la carte va à 100 ou
     * 250 dp/s ; un geste pour feuilleter part bien au-delà de 500.
     */
    private val vitesseFeuilleter = 500f * resources.displayMetrics.density
    private var x0 = 0f
    private var y0 = 0f
    private var axe = Axe.AUCUN
    private var suivi: VelocityTracker? = null

    /** La carte inclinable sous le doigt posé, ou `null` : voir [lentSurLaCarte]. */
    private var carte: Carton? = null
    /** Le dernier instant où le doigt était encore au repos, et son écart d'alors. */
    private var tRepos = 0L
    private var ecartRepos = 0f

    private val contenu: View? get() = if (childCount > 0) getChildAt(0) else null

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) {
            x0 = e.rawX
            y0 = e.rawY
            axe = Axe.AUCUN
            suivi?.recycle()
            suivi = VelocityTracker.obtain()
            tRepos = e.eventTime
            ecartRepos = 0f
            carte = if (Pochette.animationsReduites(context)) null else cartonSous(e.rawX, e.rawY, this)
        } else if (e.actionMasked == MotionEvent.ACTION_MOVE) {
            val ecart = hypot(e.rawX - x0, e.rawY - y0)
            if (ecart <= seuil / 3f) {
                tRepos = e.eventTime
                ecartRepos = ecart
            }
        }
        // Coordonnées brutes : la carte suit le doigt, des coordonnées locales
        // mesureraient son propre déplacement.
        val brut = MotionEvent.obtain(e).apply { setLocation(e.rawX, e.rawY) }
        suivi?.addMovement(brut)
        brut.recycle()
        val pris = super.dispatchTouchEvent(e)
        // Après super : un ViewGroup remet ce drapeau à zéro à chaque appui.
        if (e.actionMasked == MotionEvent.ACTION_DOWN) {
            parent?.requestDisallowInterceptTouchEvent(true)
        }
        return pris
    }

    private fun axeDeclare(e: MotionEvent): Axe {
        val dx = e.rawX - x0
        val dy = e.rawY - y0
        if (lentSurLaCarte(e, dx, dy)) {
            carte?.prendreEnMain()
            return Axe.CARTE
        }
        if (abs(dy) > seuil && abs(dy) > 1.5f * abs(dx)) {
            val defile = contenu as? ScrollView
            val bloque = defile?.canScrollVertically(if (dy < 0) 1 else -1) != true
            return if (bloque) Axe.VERTICAL else Axe.AUCUN
        }
        if (abs(dx) > seuil && abs(dx) > 1.5f * abs(dy)) return Axe.HORIZONTAL
        return Axe.AUCUN
    }

    /**
     * Le doigt a quitté son point d'appui sur une carte inclinable, et
     * lentement. La vitesse se mesure depuis le dernier instant où il était
     * encore au repos, pas depuis l'appui : un doigt posé qui attend avant de
     * partir n'en devient pas lent pour autant.
     */
    private fun lentSurLaCarte(e: MotionEvent, dx: Float, dy: Float): Boolean {
        if (carte == null) return false
        val ecart = hypot(dx, dy)
        if (ecart <= seuil) return false
        val duree = (e.eventTime - tRepos).coerceAtLeast(1L)
        val vitesse = (ecart - ecartRepos) / duree * 1000f
        return vitesse < vitesseFeuilleter
    }

    override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_MOVE && axe == Axe.AUCUN) {
            axe = axeDeclare(e)
        }
        return axe == Axe.HORIZONTAL || axe == Axe.VERTICAL
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (axe == Axe.AUCUN && e.actionMasked == MotionEvent.ACTION_MOVE) {
            axe = axeDeclare(e)
            if (axe != Axe.AUCUN) {
                // L'appui commencé sur le voile ne doit plus devenir un clic.
                super.onTouchEvent(MotionEvent.obtain(e).apply { action = MotionEvent.ACTION_CANCEL })
            }
        }
        if (axe == Axe.AUCUN || axe == Axe.CARTE) return super.onTouchEvent(e)

        val horizontal = axe == Axe.HORIZONTAL
        val d = if (horizontal) e.rawX - x0 else e.rawY - y0
        when (e.actionMasked) {
            MotionEvent.ACTION_MOVE -> suivre(d, horizontal)
            MotionEvent.ACTION_UP -> {
                suivi?.computeCurrentVelocity(1000)
                val v = (if (horizontal) suivi?.xVelocity else suivi?.yVelocity) ?: 0f
                val etendue = if (horizontal) width else height
                val loin = abs(d) > etendue * 0.18f
                val jet = abs(v) > vitesseJet && sign(v) == sign(d)
                if ((loin || jet) && d != 0f) {
                    val s = sign(d).toInt()
                    if (horizontal) surEnvol(s, 0) else surEnvol(0, s)
                } else {
                    rappeler()
                }
                finir()
            }
            MotionEvent.ACTION_CANCEL -> {
                rappeler()
                finir()
            }
        }
        return true
    }

    /** Le [Carton] inclinable, visible, sous le point d'écran ([x], [y]). */
    private fun cartonSous(x: Float, y: Float, v: View): Carton? {
        if (!v.isShown) return null
        if (v is Carton) {
            if (!v.sensibleAuDoigt) return null
            val o = IntArray(2)
            v.getLocationOnScreen(o)
            val dedans = x >= o[0] && x < o[0] + v.width && y >= o[1] && y < o[1] + v.height
            return if (dedans) v else null
        }
        if (v is ViewGroup) {
            for (i in v.childCount - 1 downTo 0) cartonSous(x, y, v.getChildAt(i))?.let { return it }
        }
        return null
    }

    private fun suivre(d: Float, horizontal: Boolean) {
        val etendue = (if (horizontal) width else height).coerceAtLeast(1)
        if (horizontal) contenu?.translationX = d else contenu?.translationY = d
        val part = (abs(d) / etendue).coerceIn(0f, 1f)
        background?.alpha = (255 * (1f - part)).toInt()
    }

    private fun rappeler() {
        contenu?.animate()?.translationX(0f)?.translationY(0f)?.setDuration(200)
            ?.setInterpolator(DecelerateInterpolator())?.start()
        background?.alpha = 255
    }

    private fun finir() {
        axe = Axe.AUCUN
        suivi?.recycle()
        suivi = null
    }
}
