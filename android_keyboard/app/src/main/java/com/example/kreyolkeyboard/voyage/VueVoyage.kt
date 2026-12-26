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
 * La route du voyage : un sentier de terre qui monte à travers la forêt, vue
 * d'en haut, un jeton par étape, le nom de son lieu dessous, et un panneau de
 * bois à l'entrée de chaque région.
 *
 * Le sentier a remplacé les pointillés (propriétaire, 2026-12-26 : « peux-tu
 * faire en sorte que le chemin soit un sentier dans la forêt »). C'est une
 * carte, donc la forêt se voit **d'en haut**, en houppiers ronds : la règle de
 * la forêt peinte de l'intérieur vaut pour la fenêtre des cartes, qui regarde
 * droit devant. Rien de pointu ni de conique, comme partout ailleurs.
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
    /** La largeur de la terre battue. */
    private val sentier = 15f * d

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

    /**
     * La terre du sentier : chaude là où l'on est passé, pâlie et reprise par
     * l'herbe là où l'on n'a pas encore marché.
     */
    private val terre = Color.parseColor("#C9A273")
    private val terreBord = Color.parseColor("#A8824F")
    private val terreClaire = Color.parseColor("#DCBE94")
    private val terreEndormie = Color.parseColor("#D7CDBA")
    private val terreEndormieBord = Color.parseColor("#BFB49E")

    /** Trois verts de canopée, du plus clair (loin du sentier) au plus sombre. */
    private val feuillages = intArrayOf(
        Color.parseColor("#CBDDB4"), Color.parseColor("#AECB93"), Color.parseColor("#8FB375")
    )
    private val ombreFeuillage = Color.parseColor("#1A3F2E14")

    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val point = Paint(Paint.ANTI_ALIAS_FLAG)
    private val voie = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val bosquet = Paint(Paint.ANTI_ALIAS_FLAG)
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
        dessinerForet(canvas)
        dessinerSentier(canvas, e)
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

    /**
     * Le sentier d'une étape à la suivante : une bande de terre battue, son
     * bord d'ombre, et la trace claire du milieu, là où les pieds passent.
     *
     * Il est tracé morceau par morceau, comme les pointillés avant lui : un
     * seul chemin pour les trente-deux étapes ne permettrait pas de changer de
     * terre à l'endroit exact où le voyage s'arrête.
     */
    private fun dessinerSentier(canvas: Canvas, e: Etat) {
        val vue = canvas.clipBounds
        for (i in 0 until etapes.size - 1) {
            val y0 = centreY(i); val y1 = centreY(i + 1)
            if (maxOf(y0, y1) < vue.top - pas || minOf(y0, y1) > vue.bottom + pas) continue
            val chemin = tronçon(i)
            val passe = e.mots[i] > 0
            // L'ombre du sentier, du côté du bas : la terre est creusée.
            voie.color = ombreFeuillage
            voie.strokeWidth = sentier + 5f * d
            canvas.save(); canvas.translate(0f, 2.5f * d)
            canvas.drawPath(chemin, voie)
            canvas.restore()
            voie.color = if (passe) terreBord else terreEndormieBord
            voie.strokeWidth = sentier + 3f * d
            canvas.drawPath(chemin, voie)
            voie.color = if (passe) terre else terreEndormie
            voie.strokeWidth = sentier
            canvas.drawPath(chemin, voie)
            // La trace du milieu, interrompue : une terre battue n'est pas une
            // route peinte. Elle ne paraît que là où l'on a déjà marché.
            if (passe) {
                voie.color = terreClaire
                voie.strokeWidth = sentier * 0.34f
                val mesure = PathMeasure(chemin, false)
                val pos = FloatArray(2)
                val tan = FloatArray(2)
                var s = 10f * d
                var k = 0
                while (s < mesure.length - 10f * d) {
                    val long = (16f + alea(i, 70 + k) * 18f) * d
                    mesure.getPosTan(s, pos, tan)
                    val x0 = pos[0]; val yA = pos[1]
                    mesure.getPosTan(minOf(s + long, mesure.length), pos, tan)
                    canvas.drawLine(x0, yA, pos[0], pos[1], voie)
                    s += long + (12f + alea(i, 90 + k) * 10f) * d
                    k++
                }
            }
            // Des cailloux au bord, posés à droite ou à gauche selon le pas.
            bosquet.color = if (passe) terreBord else terreEndormieBord
            bosquet.alpha = 150
            val mesure = PathMeasure(chemin, false)
            val pos = FloatArray(2)
            val tan = FloatArray(2)
            for (k in 0 until 5) {
                val s = mesure.length * (0.12f + 0.19f * k + alea(i, 40 + k) * 0.06f)
                mesure.getPosTan(s, pos, tan)
                val cote = if (alea(i, 50 + k) > 0.5f) 1f else -1f
                val ecart = sentier * 0.5f + (2f + alea(i, 60 + k) * 4f) * d
                canvas.drawCircle(
                    pos[0] + tan[1] * ecart * cote, pos[1] - tan[0] * ecart * cote,
                    (1.6f + alea(i, 80 + k) * 1.8f) * d, bosquet
                )
            }
            bosquet.alpha = 255
            // Les fougères du bord : la forêt vient jusqu'à la terre, sinon
            // le sentier se lit comme une route posée sur une pelouse.
            bosquet.color = feuillages[2]
            for (k in 0 until 7) {
                val s2 = mesure.length * (0.06f + 0.135f * k + alea(i, 160 + k) * 0.05f)
                mesure.getPosTan(s2, pos, tan)
                val cote = if (k % 2 == 0) 1f else -1f
                val ecart = sentier * 0.5f + (5f + alea(i, 170 + k) * 5f) * d
                val fx = pos[0] + tan[1] * ecart * cote
                val fy = pos[1] - tan[0] * ecart * cote
                val rf = (4f + alea(i, 180 + k) * 3.5f) * d
                canvas.drawCircle(fx, fy, rf, bosquet)
                canvas.drawCircle(fx + rf * 0.8f * cote, fy - rf * 0.5f, rf * 0.7f, bosquet)
                canvas.drawCircle(fx - rf * 0.3f * cote, fy + rf * 0.8f, rf * 0.6f, bosquet)
            }
        }
    }

    /** La courbe d'une étape à la suivante, celle que suivait le pointillé. */
    private fun tronçon(i: Int): Path {
        val x0 = centreX(i); val y0 = centreY(i)
        val x1 = centreX(i + 1); val y1 = centreY(i + 1)
        return Path().apply {
            moveTo(x0, y0)
            cubicTo(x0, (y0 + y1) / 2, x1, (y0 + y1) / 2, x1, y1)
        }
    }

    /**
     * La forêt autour du sentier : des houppiers ronds vus d'en haut, serrés
     * aux deux bords de l'écran et clairsemés dans les boucles que laisse le
     * chemin. Elle ne monte jamais jusqu'au sentier lui-même, sinon le nom des
     * lieux se lirait sur des feuilles.
     *
     * Chaque touffe est tirée d'une empreinte du numéro de l'étape : elle est
     * donc la même à chaque trame et à chaque ouverture, et rien n'est gardé
     * en mémoire pour une route de plus de quatre mille points de haut. Hors
     * de la fenêtre, rien n'est dessiné.
     */
    private fun dessinerForet(canvas: Canvas) {
        val vue = canvas.clipBounds
        for (i in etapes.indices) {
            val y = centreY(i)
            if (y < vue.top - pas * 1.5f || y > vue.bottom + pas * 1.5f) continue
            val x = centreX(i)
            for (k in 0 until 14) {
                // Huit touffes serrées aux deux bords, en deux rangs qui se
                // recouvrent pour que la forêt s'y ferme, six au large.
                val bord = k < 8
                val gauche = if (bord) k % 2 == 0 else x > width / 2f
                val cx: Float
                val r: Float
                if (bord) {
                    // Le rang du dehors déborde de l'écran : une forêt qui
                    // s'arrête net sur une touffe entière se lit comme un
                    // bosquet posé là.
                    val dehors = k < 4
                    val marge = if (dehors) width * (-0.04f + alea(i, k) * 0.06f)
                    else width * (0.09f + alea(i, k) * 0.07f)
                    cx = if (gauche) marge else width - marge
                    r = (if (dehors) 26f + alea(i, 30 + k) * 16f else 15f + alea(i, 30 + k) * 12f) * d
                } else {
                    // Du côté où le sentier s'éloigne du bord, il reste une
                    // clairière : c'est là que la forêt revient vers le mot.
                    val ecart = width * (0.22f + alea(i, 20 + k) * 0.16f)
                    cx = if (gauche) x - ecart else x + ecart
                    r = (12f + alea(i, 30 + k) * 14f) * d
                }
                val cy = y - pas * (0.5f - alea(i, 10 + k))
                if (cx < -width * 0.15f || cx > width * 1.15f) continue
                touffe(canvas, cx, cy, r, i, k)
            }
        }
    }

    /** Un houppier : quelques disques en grappe, son ombre portée dessous. */
    private fun touffe(canvas: Canvas, cx: Float, cy: Float, r: Float, i: Int, k: Int) {
        bosquet.color = ombreFeuillage
        canvas.drawCircle(cx + 1.5f * d, cy + 3f * d, r, bosquet)
        val teinte = feuillages[((alea(i, 100 + k) * 3f).toInt()).coerceIn(0, 2)]
        bosquet.color = teinte
        // Un houppier n'est pas un rond : légèrement ovale, et chacun dans son
        // sens, sinon la forêt se lit comme une rangée de pois.
        val large = 1f + (alea(i, 190 + k) - 0.5f) * 0.5f
        canvas.drawOval(cx - r * large, cy - r / large, cx + r * large, cy + r / large, bosquet)
        for (j in 0 until 4) {
            val a = (alea(i, 110 + k * 4 + j) * 6.2832f)
            val d2 = r * (0.5f + alea(i, 130 + k * 4 + j) * 0.5f)
            canvas.drawCircle(
                cx + kotlin.math.cos(a) * d2, cy + kotlin.math.sin(a) * d2,
                r * (0.45f + alea(i, 150 + k * 4 + j) * 0.3f), bosquet
            )
        }
    }

    /**
     * Un nombre entre 0 et 1, toujours le même pour un couple ([i], [k]) : la
     * forêt ne bouge pas d'une trame à l'autre, et aucun tirage n'est gardé.
     */
    private fun alea(i: Int, k: Int): Float {
        var h = (i * 73856093) xor (k * 19349663)
        h = h xor (h ushr 13)
        h *= 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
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
        val base = y + r + 16f * d
        // Depuis que le chemin est un sentier dans la forêt, le nom tombe sur
        // de la terre ou sur des feuilles : il lui faut son papier. Une
        // étiquette posée sur la carte, comme le panneau des régions, et non
        // un halo, qui laisserait le vert transparaître entre les lettres.
        val l = nom.measureText(coupe, 0, coupe.length)
        val boite = RectF(
            x - l / 2 - 7f * d, base + nom.ascent() - 3f * d,
            x + l / 2 + 7f * d, base + nom.descent() + 3f * d
        )
        jeton.color = ombreFeuillage
        canvas.drawRoundRect(
            RectF(boite.left, boite.top + 2f * d, boite.right, boite.bottom + 2f * d),
            6f * d, 6f * d, jeton
        )
        jeton.color = Matiere.couleur(Matiere.PAPIER)
        jeton.alpha = if (ouverte) 245 else 215
        canvas.drawRoundRect(boite, 6f * d, 6f * d, jeton)
        jeton.alpha = 255
        canvas.drawText(coupe, 0, coupe.length, x, base, nom)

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
