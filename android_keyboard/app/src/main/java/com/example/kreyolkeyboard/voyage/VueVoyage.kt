package com.example.kreyolkeyboard.voyage

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import com.example.kreyolkeyboard.Matiere
import kotlin.math.hypot
import kotlin.math.sin

/**
 * La route du voyage : une piste en pointillés qui monte, un jeton par étape,
 * le nom de son lieu dessous, et un panneau de bois à l'entrée de chaque
 * région.
 *
 * La première étape est en bas, comme une route qu'on remonte ; le fragment
 * fait défiler jusqu'à l'étape en cours. La vue ne lit **rien** dans les
 * préférences : tout lui est posé dans [etat], comme la vue du chemin de
 * LuxKeyb dont elle est tirée.
 */
class VueVoyage(context: Context) : View(context) {

    /** Ce que la vue affiche, préparé par le fragment. */
    class Etat(
        /** Les mots gagnés à chaque étape, dans l'ordre des numéros. */
        val mots: IntArray,
        val ouvertes: BooleanArray,
        val actuelle: Int,
        val selection: Int,
        /** Le panneau de chaque région, déjà rédigé (« LES RIVAGES · 2 / 5 »). */
        val panneaux: List<String>
    )

    var etat: Etat? = null
        set(valeur) { field = valeur; invalidate() }

    /** Appelée avec le numéro de l'étape touchée. */
    var surEtape: ((Int) -> Unit)? = null

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity
    private val pas = 124f * d
    private val margeHaut = 76f * d
    // De quoi loger, sous la première étape, son nom puis le panneau de la
    // première région : à 72 points, le panneau couvrait le nom du lieu.
    private val margeBas = 112f * d
    private val rayon = 23f * d

    private val etapes = Voyage.ETAPES

    /**
     * Le papier de chaque région. Six teintes claires et voisines : la région
     * se voit sans que la route change de monde, parce que c'est une seule
     * île qu'on traverse.
     */
    private val papiers = listOf(
        "#EFE7DA", "#E3EDEF", "#E4EFE6", "#E8EFE1", "#F0EADF", "#E9EBF1"
    ).map { Color.parseColor(it) }

    private val vert = Color.parseColor("#27864D")
    private val encre = Matiere.couleur(Matiere.ENCRE)
    private val encreAttenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
    private val kraft = Matiere.couleur(Matiere.KRAFT)
    private val bois = Matiere.couleur(Matiere.BOIS)
    private val boisBord = Matiere.couleur(Matiere.BOIS_BORD)
    private val creux = Matiere.couleur(Matiere.CREUX)

    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val point = Paint(Paint.ANTI_ALIAS_FLAG)
    private val jeton = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val nom = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 11f * sp
    }
    private val etiquette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        textSize = 12f * sp
        letterSpacing = 0.06f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            (margeHaut + margeBas + (etapes.size - 1) * pas).toInt()
        )
    }

    /** Le centre de l'étape d'indice [i] : la première tout en bas. */
    fun centreY(i: Int): Float = height - margeBas - i * pas
    fun centreX(i: Int): Float = width / 2f + width * 0.24f * sin(i * 1.05f)

    override fun onDraw(canvas: Canvas) {
        val e = etat ?: return
        dessinerRegions(canvas)
        dessinerRoute(canvas, e)
        etapes.indices.forEach { dessinerEtape(canvas, e, it) }
        dessinerPanneaux(canvas, e)
    }

    /** Une bande de papier par région, du bas de sa première étape au haut de sa dernière. */
    private fun dessinerRegions(canvas: Canvas) {
        Voyage.Region.values().forEach { region ->
            val premier = region.premiere - 1
            val dernier = premier + region.lieux.size - 1
            val bas = if (region.ordinal == 0) height.toFloat() else centreY(premier) + pas / 2
            val haut = if (region.ordinal == Voyage.Region.values().size - 1) 0f
            else centreY(dernier) - pas / 2
            fond.color = papiers[region.ordinal % papiers.size]
            canvas.drawRect(0f, haut, width.toFloat(), bas, fond)
        }
    }

    /** Les pointillés d'une étape à la suivante, plus marqués là où l'on est passé. */
    private fun dessinerRoute(canvas: Canvas, e: Etat) {
        val chemin = Path()
        val mesure = PathMeasure()
        val pos = FloatArray(2)
        for (i in 0 until etapes.size - 1) {
            val x0 = centreX(i); val y0 = centreY(i)
            val x1 = centreX(i + 1); val y1 = centreY(i + 1)
            chemin.reset()
            chemin.moveTo(x0, y0)
            chemin.cubicTo(x0, (y0 + y1) / 2, x1, (y0 + y1) / 2, x1, y1)
            mesure.setPath(chemin, false)
            point.color = if (e.mots[i] > 0) boisBord else creux
            // La piste part et s'arrête sous le nom de chaque étape : les
            // noms sont écrits sous les jetons, et des pointillés qui les
            // traversent se lisent comme des lettres cassées.
            var s = rayon + 26f * d
            val fin = mesure.length - rayon - 26f * d
            while (s < fin) {
                mesure.getPosTan(s, pos, null)
                canvas.drawCircle(pos[0], pos[1], 4f * d, point)
                s += 14f * d
            }
        }
    }

    private fun dessinerEtape(canvas: Canvas, e: Etat, i: Int) {
        val etape = etapes[i]
        val x = centreX(i); val y = centreY(i)
        val ouverte = e.ouvertes[i]
        val franchie = e.mots[i] > 0
        val ici = etape.numero == e.actuelle && ouverte
        val r = if (ici) rayon * 1.18f else rayon

        if (etape.numero == e.selection) {
            jeton.color = Color.parseColor("#55B8894A")
            canvas.drawCircle(x, y, r + 9f * d, jeton)
        }

        // L'épaisseur du jeton, comme une pièce de bois posée sur la carte.
        jeton.color = boisBord
        jeton.alpha = if (ouverte) 150 else 70
        canvas.drawCircle(x, y + 2.5f * d, r, jeton)
        jeton.alpha = 255

        jeton.color = when {
            !ouverte -> creux
            franchie -> vert
            else -> Matiere.couleur(Matiere.PAPIER)
        }
        canvas.drawCircle(x, y, r, jeton)
        trait.strokeWidth = (if (ici) 3.5f else 2f) * d
        trait.color = when {
            ici -> vert
            !ouverte -> boisBord
            else -> boisBord
        }
        trait.alpha = if (ici) 255 else 110
        canvas.drawCircle(x, y, r, trait)
        trait.alpha = 255

        if (ouverte) {
            texte.textSize = (if (ici) 18f else 16f) * sp
            texte.color = if (franchie) Color.WHITE else encre
            canvas.drawText(
                etape.numero.toString(), x, y - (texte.descent() + texte.ascent()) / 2, texte
            )
        } else {
            // Un cadenas dessiné, et non l'emoji : chaque téléphone donne à
            // l'emoji la forme et la couleur de sa propre police, et celle-ci
            // n'est jamais celle du papier.
            dessinerCadenas(canvas, x, y, 9f * d)
        }

        // Le nom du lieu sous le jeton : c'est lui qu'on vient voir, le
        // numéro ne dit que l'ordre.
        nom.color = if (ouverte) encre else encreAttenuee
        nom.typeface = if (ici) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val large = width * 0.44f
        val coupe = TextUtils.ellipsize(etape.nom, nom, large, TextUtils.TruncateAt.END)
        canvas.drawText(coupe, 0, coupe.length, x, y + r + 16f * d, nom)

    }

    /** Le cadenas d'une étape fermée, dessiné pour ne dépendre d'aucune police. */
    private fun dessinerCadenas(canvas: Canvas, x: Float, y: Float, taille: Float) {
        jeton.color = boisBord
        trait.color = boisBord
        trait.strokeWidth = taille * 0.26f
        val anse = RectF(x - taille * 0.52f, y - taille * 1.15f, x + taille * 0.52f, y + taille * 0.65f)
        canvas.drawArc(anse, 180f, 180f, false, trait)
        val corps = RectF(x - taille * 0.78f, y - taille * 0.3f, x + taille * 0.78f, y + taille * 0.9f)
        canvas.drawRoundRect(corps, taille * 0.22f, taille * 0.22f, jeton)
    }

    /** Le panneau de bois de chaque région, planté à l'entrée de sa bande. */
    private fun dessinerPanneaux(canvas: Canvas, e: Etat) {
        Voyage.Region.values().forEach { region ->
            val premier = region.premiere - 1
            // Le panneau se plante entre deux étapes, assez bas pour ne pas
            // toucher le nom de la première de sa région, assez haut pour ne
            // pas mordre le jeton de la dernière de la précédente.
            val y = if (region.ordinal == 0) height - 26f * d
            else centreY(premier) + pas * 0.62f
            val ouverte = e.ouvertes[premier]
            val libelle = e.panneaux[region.ordinal]
            val l = etiquette.measureText(libelle) + 28f * d
            val boite = RectF(width / 2f - l / 2, y - 15f * d, width / 2f + l / 2, y + 15f * d)
            jeton.color = if (ouverte) kraft else boisBord
            jeton.alpha = if (ouverte) 255 else 130
            canvas.drawRoundRect(boite, 7f * d, 7f * d, jeton)
            jeton.alpha = 255
            etiquette.color = if (ouverte) Matiere.couleur(Matiere.BOIS_CLAIR) else Color.WHITE
            canvas.drawText(
                libelle, width / 2f, y - (etiquette.descent() + etiquette.ascent()) / 2, etiquette
            )
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                val touchee = etapes.indices.minByOrNull {
                    hypot(event.x - centreX(it), event.y - centreY(it))
                } ?: return false
                if (hypot(event.x - centreX(touchee), event.y - centreY(touchee)) <= rayon * 1.7f) {
                    surEtape?.invoke(etapes[touchee].numero)
                    performClick()
                    return true
                }
            }
        }
        return false
    }

    override fun performClick(): Boolean = super.performClick()

    /**
     * Où faire défiler pour que l'étape [numero] se pose dans le tiers bas de
     * la fenêtre, le chemin déjà parcouru dessous.
     *
     * [hauteurVisible] est celle de la fenêtre, pas celle de la vue : la
     * route fait plus de trois mille points de haut, et s'en servir plaçait
     * la première étape au milieu du voyage.
     */
    fun defilementVers(numero: Int, hauteurVisible: Int): Int =
        (centreY(numero - 1) - hauteurVisible * 0.68f).toInt().coerceAtLeast(0)
}
