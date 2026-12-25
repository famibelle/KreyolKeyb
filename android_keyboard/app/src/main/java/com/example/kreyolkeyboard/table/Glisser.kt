package com.example.kreyolkeyboard.table

import android.annotation.SuppressLint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

/**
 * Prendre une tuile et la poser (27.17.0, porté de LuxKeyb 70.5.0) : on la **touche** et
 * elle vole à sa place, ou on la **glisse** du doigt jusqu'à la cible. Les
 * deux gestes mènent au même endroit, et un lecteur d'écran garde le simple
 * appui (le clic de la tuile).
 *
 * Tout passe par les translations de la tuile : elle reste dans sa grille,
 * qui ne doit pas la rogner (`clipChildren = false` jusqu'au tapis) et qui
 * doit se dessiner au-dessus de la carte de la phrase.
 */
object Glisser {

    /**
     * Branche le glisser sur [tuile]. [cible] rend la boîte de la cible en
     * coordonnées de fenêtre ; [survol] dit si la tuile la vise ; [poser] est
     * appelé quand on lâche sur la cible ou qu'on touche sans bouger ;
     * [actif] dit si le jeu accepte un geste maintenant ; [prise] sonne la
     * prise en main.
     */
    @SuppressLint("ClickableViewAccessibility")
    fun brancher(
        tuile: View,
        cible: () -> RectF?,
        survol: (Boolean) -> Unit,
        poser: () -> Unit,
        actif: () -> Boolean,
        prise: () -> Unit = {}
    ) {
        val seuil = ViewConfiguration.get(tuile.context).scaledTouchSlop
        val marge = 24 * tuile.resources.displayMetrics.density
        var x0 = 0f
        var y0 = 0f
        var bouge = false
        var vise = false
        var tenue = false
        fun sur(e: MotionEvent): Boolean {
            val b = cible() ?: return false
            return e.rawX > b.left - marge && e.rawX < b.right + marge &&
                e.rawY > b.top - marge && e.rawY < b.bottom + marge
        }
        tuile.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (!actif() || !v.isEnabled) return@setOnTouchListener false
                    tenue = true
                    bouge = false
                    vise = false
                    x0 = e.rawX
                    y0 = e.rawY
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    v.isPressed = true
                    v.translationY = 2 * v.resources.displayMetrics.density
                    prise()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!tenue) return@setOnTouchListener false
                    val dx = e.rawX - x0
                    val dy = e.rawY - y0
                    if (!bouge && dx * dx + dy * dy < seuil * seuil) return@setOnTouchListener true
                    if (!bouge) {
                        bouge = true
                        v.isPressed = false
                        v.translationZ = 8 * v.resources.displayMetrics.density
                        v.scaleX = 1.06f
                        v.scaleY = 1.06f
                    }
                    v.translationX = dx
                    v.translationY = dy
                    val s = sur(e)
                    if (s != vise) { vise = s; survol(s) }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (!tenue) return@setOnTouchListener false
                    tenue = false
                    v.isPressed = false
                    v.parent?.requestDisallowInterceptTouchEvent(false)
                    if (vise) { vise = false; survol(false) }
                    when {
                        e.actionMasked == MotionEvent.ACTION_CANCEL -> ramener(v)
                        !bouge -> { v.translationY = 0f; if (actif()) poser() }
                        sur(e) && actif() -> poser()
                        else -> ramener(v)
                    }
                    true
                }
                else -> false
            }
        }
        // Le clic reste pour TalkBack et le clavier : il pose la tuile.
        tuile.setOnClickListener { if (actif()) poser() }
    }

    /**
     * Le glisser à cibles multiples (Mo an plas, 27.21.0, porté de LuxKeyb 71.3.0) : la tuile suit le
     * doigt, et c'est l'appelant qui sait ce qu'il y a dessous. [survol]
     * reçoit la position du doigt (coordonnées d'écran) à chaque pas, puis
     * `NaN, NaN` quand le geste finit ; [lacher] reçoit le point où l'on a
     * lâché après avoir glissé, et décide de poser, refuser ou ramener ;
     * [toucher] est l'appui sans bouger, et le clic de TalkBack.
     */
    @SuppressLint("ClickableViewAccessibility")
    fun brancherLibre(
        tuile: View,
        survol: (Float, Float) -> Unit,
        lacher: (Float, Float) -> Unit,
        toucher: () -> Unit,
        actif: () -> Boolean,
        prise: () -> Unit = {}
    ) {
        val seuil = ViewConfiguration.get(tuile.context).scaledTouchSlop
        var x0 = 0f
        var y0 = 0f
        var bouge = false
        var tenue = false
        tuile.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (!actif() || !v.isEnabled) return@setOnTouchListener false
                    tenue = true
                    bouge = false
                    x0 = e.rawX
                    y0 = e.rawY
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                    v.isPressed = true
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!tenue) return@setOnTouchListener false
                    val dx = e.rawX - x0
                    val dy = e.rawY - y0
                    if (!bouge && dx * dx + dy * dy < seuil * seuil) return@setOnTouchListener true
                    if (!bouge) {
                        bouge = true
                        v.isPressed = false
                        v.translationZ = 8 * v.resources.displayMetrics.density
                        v.scaleX = 1.06f
                        v.scaleY = 1.06f
                        prise()
                    }
                    v.translationX = dx
                    v.translationY = dy
                    survol(e.rawX, e.rawY)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (!tenue) return@setOnTouchListener false
                    tenue = false
                    v.isPressed = false
                    v.parent?.requestDisallowInterceptTouchEvent(false)
                    if (bouge) survol(Float.NaN, Float.NaN)
                    when {
                        e.actionMasked == MotionEvent.ACTION_CANCEL -> ramener(v)
                        !bouge -> if (actif()) toucher()
                        actif() -> lacher(e.rawX, e.rawY)
                        else -> ramener(v)
                    }
                    true
                }
                else -> false
            }
        }
        tuile.setOnClickListener { if (actif()) toucher() }
    }

    /**
     * Fait voler [tuile] de là où elle est jusqu'au centre de [cible]
     * (fenêtre), à la hauteur de la cible ; [fin] suit l'atterrissage.
     */
    fun voler(tuile: View, cible: RectF, anime: Boolean, fin: () -> Unit) {
        val ou = IntArray(2).also { tuile.getLocationInWindow(it) }
        // La position de la tuile sans ses translations en cours.
        val gauche = ou[0] - tuile.translationX - tuile.width * (tuile.scaleX - 1) / 2
        val haut = ou[1] - tuile.translationY - tuile.height * (tuile.scaleY - 1) / 2
        val tx = cible.centerX() - (gauche + tuile.width / 2f)
        val ty = cible.centerY() - (haut + tuile.height / 2f)
        val echelle = if (tuile.height > 0) (cible.height() / tuile.height).coerceIn(0.4f, 1f) else 1f
        tuile.translationZ = 8 * tuile.resources.displayMetrics.density
        if (!anime) {
            tuile.translationX = tx; tuile.translationY = ty
            tuile.scaleX = echelle; tuile.scaleY = echelle
            fin()
            return
        }
        tuile.animate().translationX(tx).translationY(ty).scaleX(echelle).scaleY(echelle)
            .setDuration(240).setInterpolator(DecelerateInterpolator(1.6f))
            .withEndAction(fin).start()
    }

    /** Ramène [tuile] à sa place, avec un léger rebond. */
    fun ramener(tuile: View, anime: Boolean = true, fin: () -> Unit = {}) {
        val apres = {
            tuile.translationZ = 0f
            fin()
        }
        if (!anime) {
            remettre(tuile)
            apres()
            return
        }
        tuile.animate().translationX(0f).translationY(0f).scaleX(1f).scaleY(1f).rotation(0f)
            .setDuration(300).setInterpolator(OvershootInterpolator(1.4f))
            .withEndAction(apres).start()
    }

    /**
     * L'essai qui n'entre pas : la tuile se dandine sur le trou, puis
     * retourne à sa place. Ni son ni rouge : la tuile éteinte suffit.
     */
    fun refuser(tuile: View, anime: Boolean, fin: () -> Unit) {
        if (!anime) { ramener(tuile, anime = false, fin = fin); return }
        tuile.animate().rotation(-7f).setDuration(70).withEndAction {
            tuile.animate().rotation(6f).setDuration(90).withEndAction {
                tuile.animate().rotation(-4f).setDuration(80).withEndAction {
                    tuile.animate().rotation(0f).setDuration(70).withEndAction {
                        ramener(tuile, fin = fin)
                    }.start()
                }.start()
            }.start()
        }.start()
    }

    /** Remet [tuile] d'aplomb, sans animation. */
    fun remettre(tuile: View) {
        tuile.animate().cancel()
        tuile.translationX = 0f
        tuile.translationY = 0f
        tuile.translationZ = 0f
        tuile.scaleX = 1f
        tuile.scaleY = 1f
        tuile.rotation = 0f
        tuile.alpha = 1f
    }
}
