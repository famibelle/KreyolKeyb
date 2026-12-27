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
import kotlin.math.cos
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

    /**
     * La nuit : les pinceaux du paysage passent sous le clair de lune de
     * [Nuit.filtre], et ce qui éclaire (fenêtres, bougies, lanternes, jeton
     * en cours) se peint par-dessus, hors du filtre.
     */
    internal var nuit = false
        set(valeur) { if (field != valeur) { field = valeur; invalidate() } }

    /** Appelée avec le numéro de l'étape touchée. */
    var surEtape: ((Int) -> Unit)? = null

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity
    /** Lue par [VueFaune], qui place ses bêtes sur les mêmes jalons. */
    internal val pas = 124f * d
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
    /** Un jeton fermé la nuit : éteint, mais son cadenas se lit encore. */
    private val creuxDeNuit = Color.parseColor("#7C8790")

    /**
     * La terre du sentier : chaude là où l'on est passé, pâlie et reprise par
     * l'herbe là où l'on n'a pas encore marché.
     */
    private val terre = Color.parseColor("#C9A273")
    private val terreBord = Color.parseColor("#A8824F")
    private val terreClaire = Color.parseColor("#DCBE94")
    private val terreEndormie = Color.parseColor("#D7CDBA")
    private val terreEndormieBord = Color.parseColor("#BFB49E")

    /**
     * L'eau douce de la forêt : une rivière plus claire au milieu, où le
     * courant file, et sa berge de sable. Ce n'est pas le lagon des cartes :
     * une eau de rivière descend de la montagne et porte du limon.
     */
    private val eau = Color.parseColor("#9BC6CB")
    private val eauClaire = Color.parseColor("#BFDFE1")
    private val eauProfonde = Color.parseColor("#7FAEB6")
    private val berge = Color.parseColor("#DCCFB4")
    private val eauLagon = Color.parseColor("#A6D6D8")
    private val eauLagonClair = Color.parseColor("#CDE9E8")
    private val sable = Color.parseColor("#E6DAB9")
    private val paletuvierSombre = Color.parseColor("#4E7A52")
    private val paletuvierVert = Color.parseColor("#6B9A62")
    private val racineBois = Color.parseColor("#8A6A46")
    private val courbeNiveau = Color.parseColor("#2F1A3F2E")
    private val roche = Color.parseColor("#B3ACA0")
    private val rocheClaire = Color.parseColor("#C8C2B6")
    private val brousseHaute = Color.parseColor("#7E9C6A")
    private val brousseSeche = Color.parseColor("#A8AE79")
    private val pierre = Color.parseColor("#C3B9A6")
    private val pierreBord = Color.parseColor("#9C907C")
    private val vapeur = Color.parseColor("#FFFFFF")
    private val solMontagne = Color.parseColor("#E4E6DA")
    private val mer = Color.parseColor("#7FB8C9")
    private val merClaire = Color.parseColor("#9ACBD8")
    private val ecume = Color.parseColor("#F3FAFA")
    private val ecumeEteinte = Color.parseColor("#C9DEE2")
    private val coque = Color.parseColor("#9C7B50")
    private val voile = Color.parseColor("#F6F1E4")
    private val sablePlage = Color.parseColor("#EFE2C2")
    private val sableFoule = Color.parseColor("#E0CDA4")
    private val sablePas = Color.parseColor("#CDB68C")
    private val laisse = Color.parseColor("#B59A6E")
    private val raisinier = Color.parseColor("#9BB06B")
    private val herbeSeche = Color.parseColor("#EBE3C8")
    private val herbeBlonde = Color.parseColor("#C9B984")
    private val calcaire = Color.parseColor("#DAD3C4")
    private val calcaireOmbre = Color.parseColor("#C2BAA8")
    private val buissonSec = Color.parseColor("#9AA874")
    private val buissonSel = Color.parseColor("#7F9466")
    private val terreSeche = Color.parseColor("#D8C49B")
    private val orniere = Color.parseColor("#BCA67E")
    private val pave = Color.parseColor("#E7E2D8")
    private val quai = Color.parseColor("#CFC7B6")
    private val ruePavee = Color.parseColor("#D5CEC0")
    private val jointPave = Color.parseColor("#B9B0A0")
    private val trottoir = Color.parseColor("#EFEBE2")
    private val toitRouge = Color.parseColor("#B55B46")
    private val toitGris = Color.parseColor("#9AA0A4")
    private val toitVert = Color.parseColor("#6E8F6B")
    private val faitage = Color.parseColor("#44FFFFFF")
    private val terreRouge = Color.parseColor("#DFC3A4")
    private val canneVerte = Color.parseColor("#AFC489")
    private val canneMure = Color.parseColor("#C9C288")
    private val sillon = Color.parseColor("#22000000")
    private val tombe = Color.parseColor("#F4F1E8")
    private val damier = Color.parseColor("#3B3B3B")
    private val flamboyant = Color.parseColor("#C0392B")
    private val granitNoir = Color.parseColor("#3A3A38")
    private val resille = Color.parseColor("#AAF2EFE6")
    private val falaise = Color.parseColor("#5A5753")
    private val soufre = Color.parseColor("#6B6354")

    /** Trois verts de canopée, du plus clair (loin du sentier) au plus sombre. */
    private val feuillages = intArrayOf(
        Color.parseColor("#CBDDB4"), Color.parseColor("#AECB93"), Color.parseColor("#8FB375")
    )
    private val ombreFeuillage = Color.parseColor("#1A3F2E14")
    private val fleurBalisier = Color.parseColor("#C0392B")

    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val point = Paint(Paint.ANTI_ALIAS_FLAG)
    private val voie = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val bosquet = Paint(Paint.ANTI_ALIAS_FLAG)
    /** Ce qui éclaire : jamais sous le filtre de nuit. */
    private val feu = Paint(Paint.ANTI_ALIAS_FLAG)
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

    /**
     * Les terrains que le voyage traverse : la planche n'est pas une forêt
     * d'un bout à l'autre, on passe la mangrove, la montagne, la mer.
     *
     * Le terrain est celui de l'étape que l'on **quitte** : le tronçon qui
     * mène au jalon suivant est peint dans le terrain de son départ, et la
     * bascule tombe donc sur un jalon, comme la bascule des régions.
     */
    internal enum class Terrain { VILLE, PLAINE, MORNE_SEC, PLAGE, MANGROVE, FORET, MONTAGNE, MER }

    internal fun terrain(i: Int): Terrain = when (i + 1) {
        12, 13, 14, 15 -> Terrain.MANGROVE
        22, 23, 24, 25, 26, 27 -> Terrain.MONTAGNE
        28, 29, 30, 31, 32 -> Terrain.MER
        7, 8 -> Terrain.PLAGE
        4, 9, 10, 11 -> Terrain.MORNE_SEC
        1, 2 -> Terrain.VILLE
        3 -> Terrain.PLAINE
        else -> Terrain.FORET
    }

    override fun onDraw(canvas: Canvas) {
        val e = etat ?: return
        profils.clear()
        clairDeLune(nuit)
        dessinerRegions(canvas)
        dessinerSols(canvas)
        dessinerEaux(canvas)
        dessinerForet(canvas)
        dessinerSentier(canvas, e)
        dessinerReperes(canvas)
        clairDeLune(false)
        if (nuit) dessinerLanternes(canvas, e)
        etapes.indices.forEach { dessinerEtape(canvas, e, it) }
        dessinerPanneaux(canvas, e)
    }

    /** Pose ou retire le filtre de nuit sur les pinceaux du paysage. */
    private fun clairDeLune(pose: Boolean) {
        val f = if (pose) Nuit.filtre else null
        for (pinceau in arrayOf(fond, voie, bosquet, jeton)) pinceau.colorFilter = f
    }

    /** Une petite lumière chaude et son halo, hors du filtre de nuit. */
    private fun lumiere(canvas: Canvas, x: Float, y: Float, r: Float) {
        feu.color = Nuit.lampe
        feu.alpha = 26
        canvas.drawCircle(x, y, r * 4.6f, feu)
        feu.alpha = 54
        canvas.drawCircle(x, y, r * 2.6f, feu)
        feu.alpha = 255
        canvas.drawCircle(x, y, r, feu)
    }

    /**
     * Les lanternes du chemin déjà fait.
     *
     * Le jour, ce chemin se distingue par sa terre chaude ; la nuit éteint
     * cet écart, et le chemin qu'on n'a pas marché, plus pâle, se serait
     * même vu davantage. Les lanternes le disent mieux que la terre : c'est
     * éclairé jusqu'où l'on est allé.
     */
    private fun dessinerLanternes(canvas: Canvas, e: Etat) {
        val vue = canvas.clipBounds
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        for (i in 0 until etapes.size - 1) {
            if (e.mots[i] <= 0) continue
            if (centreY(i) < vue.top - pas || centreY(i + 1) > vue.bottom + pas) continue
            val mesure = PathMeasure(tronçon(i), false)
            for (k in 0 until 3) {
                // Entre les deux jetons, et sous l'étiquette du suivant.
                mesure.getPosTan(mesure.length * (0.27f + k * 0.14f), pos, tan)
                val cote = if (k % 2 == 0) 1f else -1f
                val ecart = (sentier * 0.5f + 3f * d) * cote
                lumiere(canvas, pos[0] + tan[1] * ecart, pos[1] - tan[0] * ecart, 1.9f * d)
            }
        }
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
            if (terrain(i) == Terrain.MANGROVE) { ponton(canvas, i, chemin, passe); continue }
            if (terrain(i) == Terrain.MONTAGNE) { sentierDePierres(canvas, i, chemin, passe); continue }
            if (terrain(i) == Terrain.MER) { sillage(canvas, i, chemin, passe); continue }
            if (terrain(i) == Terrain.PLAGE) { sentierDeSable(canvas, i, chemin, passe); continue }
            if (terrain(i) == Terrain.MORNE_SEC) { pisteSeche(canvas, i, chemin, passe); continue }
            if (terrain(i) == Terrain.VILLE) { rue(canvas, i, chemin, passe); continue }
            if (terrain(i) == Terrain.PLAINE) { pisteSeche(canvas, i, chemin, passe); continue }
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
            // Le petit pont, là où le sentier franchit une rivière : des
            // planches en travers et deux longerons. Sans lui, le sentier
            // plongeait dans l'eau et en ressortait.
            if (i % 5 == 3) pont(canvas, i, chemin, passe)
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

    // ---------------------------------------------------- les repères de lieu

    /**
     * Le signe d'un lieu, peint à côté de son jalon.
     *
     * **La carte reste une carte** : le repère fait quelques millimètres et
     * se lit comme un signe, jamais comme une miniature du paysage que
     * montre la fenêtre des cartes du carnet. Sinon les deux se
     * concurrencent, et la fenêtre perd ce qui fait son effet, qui est
     * d'être la seule à montrer le lieu pour de vrai.
     *
     * Neuf lieux en portent un, ceux qui se reconnaissent d'en haut à une
     * forme et à une seule. Le damier de Morne-à-l'Eau en est le dixième,
     * déjà peint : il fait à lui seul l'identité de sa zone.
     */
    private fun dessinerReperes(canvas: Canvas) {
        val vue = canvas.clipBounds
        for (i in etapes.indices) {
            val y = centreY(i)
            if (y < vue.top - pas || y > vue.bottom + pas) continue
            val x = xRepere(i)
            if (x < 24f * d || x > width - 24f * d) continue
            when (i + 1) {
                2 -> repereMemorial(canvas, x, y)
                9 -> repereCroix(canvas, x, y)
                19 -> repereEtang(canvas, x, y, i)
                24 -> repereChute(canvas, x, y)
                26 -> repereMamelles(canvas, x, y)
                27 -> repereSoufriere(canvas, x, y)
                29 -> repereMoulin(canvas, x, y)
                30 -> repereGouffre(canvas, x, y)
                31 -> rephare(canvas, x, y)
            }
        }
    }

    /** Où se pose le repère de l'étape [i], à la hauteur de son jalon. */
    internal fun xRepere(i: Int): Float {
        val cote = if (centreX(i) > width / 2f) -1f else 1f
        return centreX(i) + cote * (if (terrain(i) == Terrain.MER) 48f else 56f) * d
    }

    /** De quel côté le repère d'une étape se pose, 0 si elle n'en a pas. */
    private fun aUnRepere(i: Int): Float = when (i + 1) {
        2, 9, 19, 24, 26, 27, 29, 30, 31 ->
            if (centreX(i) > width / 2f) -1f else 1f
        else -> 0f
    }

    /** L'ombre commune à tous les repères : ils sont posés sur la carte. */
    private fun ombreRepere(canvas: Canvas, x: Float, y: Float, r: Float) {
        jeton.color = ombreFeuillage
        canvas.drawOval(x - r, y - r * 0.4f + 3f * d, x + r, y + r * 0.5f + 3f * d, jeton)
    }

    /** Le Mémorial ACTe : le volume sombre et sa résille de rubans clairs. */
    private fun repereMemorial(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 17f * d)
        jeton.color = granitNoir
        canvas.drawRoundRect(x - 17f * d, y - 10f * d, x + 17f * d, y + 10f * d, 4f * d, 4f * d, jeton)
        // La résille : des rubans larges et espacés. Serrés, le bâtiment
        // devenait une bande de roulement.
        voie.color = resille
        voie.strokeWidth = 2.2f * d
        for (k in 0 until 3) {
            val dx = -14f * d + k * 12f * d
            canvas.drawLine(x + dx, y + 9f * d, x + dx + 14f * d, y - 9f * d, voie)
            canvas.drawLine(x + dx, y - 9f * d, x + dx + 14f * d, y + 9f * d, voie)
        }
    }

    /** La croix de la Pointe des Châteaux, sur son rocher. */
    private fun repereCroix(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 12f * d)
        jeton.color = calcaireOmbre
        val roche = Path().apply {
            moveTo(x - 12f * d, y + 7f * d)
            lineTo(x - 5f * d, y - 3f * d)
            lineTo(x + 4f * d, y - 1f * d)
            lineTo(x + 12f * d, y + 7f * d)
            close()
        }
        canvas.drawPath(roche, jeton)
        voie.color = granitNoir
        voie.strokeWidth = 2.4f * d
        canvas.drawLine(x, y - 16f * d, x, y - 1f * d, voie)
        canvas.drawLine(x - 4.5f * d, y - 12f * d, x + 4.5f * d, y - 12f * d, voie)
    }

    /** Le Grand Étang : le lac dans sa cuvette, vu d'en haut. */
    private fun repereEtang(canvas: Canvas, x: Float, y: Float, i: Int) {
        ombreRepere(canvas, x, y, 25f * d)
        jeton.color = feuillages[2]
        canvas.drawOval(x - 25f * d, y - 17f * d, x + 25f * d, y + 17f * d, jeton)
        jeton.color = berge
        canvas.drawOval(x - 21f * d, y - 14f * d, x + 21f * d, y + 14f * d, jeton)
        jeton.color = eauProfonde
        canvas.drawOval(x - 18f * d, y - 12f * d, x + 18f * d, y + 12f * d, jeton)
        jeton.color = eau
        canvas.drawOval(x - 14f * d, y - 8.5f * d, x + 15f * d, y + 9f * d, jeton)
        // Les deux langues de marais de la rive droite, en touffes rondes.
        jeton.color = feuillages[1]
        for (k in 0 until 4) {
            canvas.drawCircle(x + (9f + k * 4f) * d, y + (3f - k * 3f) * d, 3.2f * d, jeton)
        }
    }

    /** Les chutes du Carbet : le rideau blanc sur la face noire. */
    private fun repereChute(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 14f * d)
        jeton.color = falaise
        canvas.drawRoundRect(x - 14f * d, y - 14f * d, x + 14f * d, y + 6f * d, 3f * d, 3f * d, jeton)
        jeton.color = ecume
        val rideau = Path().apply {
            moveTo(x - 4.5f * d, y - 13f * d)
            lineTo(x + 4.5f * d, y - 13f * d)
            lineTo(x + 7f * d, y + 5f * d)
            lineTo(x - 7f * d, y + 5f * d)
            close()
        }
        canvas.drawPath(rideau, jeton)
        // L'écume du pied, en bande bosselée : en perles, elle fait un collier.
        canvas.drawOval(x - 11f * d, y + 2f * d, x + 11f * d, y + 10f * d, jeton)
        jeton.color = eauClaire
        canvas.drawOval(x - 7f * d, y + 4f * d, x + 7f * d, y + 8.5f * d, jeton)
    }

    /** Les Mamelles : deux mornes ronds côte à côte, en courbes. */
    private fun repereMamelles(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 20f * d)
        voie.strokeWidth = 1.8f * d
        for (cote in floatArrayOf(-1f, 1f)) {
            val cx = x + cote * 10f * d
            jeton.color = brousseHaute
            canvas.drawCircle(cx, y, 10f * d, jeton)
            voie.color = courbeNiveau
            canvas.drawCircle(cx, y, 6.5f * d, voie)
            canvas.drawCircle(cx, y, 3f * d, voie)
        }
    }

    /** La Soufrière : la couronne du dôme et sa fumerolle. */
    private fun repereSoufriere(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 18f * d)
        jeton.color = roche
        canvas.drawCircle(x, y, 21f * d, jeton)
        jeton.color = rocheClaire
        canvas.drawCircle(x, y, 15f * d, jeton)
        // Le cratère : une bouche sombre, pas un œil. Un disque noir au
        // milieu d'un cercle gris se lisait comme une cible.
        jeton.color = soufre
        canvas.drawOval(x - 7f * d, y - 4.5f * d, x + 7f * d, y + 4.5f * d, jeton)
        voie.color = courbeNiveau
        voie.strokeWidth = 1.6f * d
        canvas.drawCircle(x, y, 18f * d, voie)
        fond.color = vapeur
        for (k in 0 until 4) {
            fond.alpha = 190 - k * 38
            val r = (8f + k * 6f) * d
            canvas.drawOval(x - r, y - 12f * d - k * 9f * d - r * 0.45f,
                x + r, y - 12f * d - k * 9f * d + r * 0.45f, fond)
        }
        fond.alpha = 255
    }

    /** Le moulin de Marie-Galante : la tour et ses quatre ailes, vues d'en haut. */
    private fun repereMoulin(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 15f * d)
        voie.color = boisBord
        voie.strokeWidth = 2.6f * d
        for (k in 0 until 4) {
            val a = k * 1.5708f + 0.4f
            canvas.drawLine(x, y, x + cos(a) * 15f * d, y + sin(a) * 15f * d, voie)
        }
        jeton.color = calcaireOmbre
        canvas.drawCircle(x, y, 7.5f * d, jeton)
        jeton.color = calcaire
        canvas.drawCircle(x, y, 5f * d, jeton)
    }

    /** La Gueule Grand Gouffre : le trou dans le plateau, au ras de la falaise. */
    private fun repereGouffre(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 15f * d)
        jeton.color = calcaire
        canvas.drawOval(x - 15f * d, y - 10f * d, x + 15f * d, y + 10f * d, jeton)
        jeton.color = calcaireOmbre
        canvas.drawOval(x - 11f * d, y - 7f * d, x + 11f * d, y + 7f * d, jeton)
        jeton.color = granitNoir
        canvas.drawOval(x - 8.5f * d, y - 5f * d, x + 8.5f * d, y + 5f * d, jeton)
        // L'eau, au fond du trou, par où la mer entre.
        jeton.color = mer
        canvas.drawOval(x - 5f * d, y + 0.5f * d, x + 6f * d, y + 4.5f * d, jeton)
    }

    /** Le phare de la Désirade : la tour blanche et son faisceau. */
    private fun rephare(canvas: Canvas, x: Float, y: Float) {
        ombreRepere(canvas, x, y, 11f * d)
        // La nuit le faisceau tourne : c'est [VueFaune] qui le peint.
        if (!nuit) {
            jeton.color = vapeur
            jeton.alpha = 130
            val faisceau = Path().apply {
                moveTo(x, y - 6f * d)
                lineTo(x + 26f * d, y - 16f * d)
                lineTo(x + 26f * d, y + 4f * d)
                close()
            }
            canvas.drawPath(faisceau, jeton)
            jeton.alpha = 255
        }
        jeton.color = calcaire
        canvas.drawRect(x - 4.5f * d, y - 10f * d, x + 4.5f * d, y + 8f * d, jeton)
        jeton.color = toitRouge
        canvas.drawRect(x - 5.5f * d, y - 14f * d, x + 5.5f * d, y - 10f * d, jeton)
        jeton.color = calcaireOmbre
        canvas.drawRect(x - 7f * d, y + 8f * d, x + 7f * d, y + 11f * d, jeton)
    }

    // ------------------------------------------------ la ville et la plaine

    /**
     * La ville vue d'en haut : des îlots de cases à toits de tôle, et des
     * arbres plantés en rang le long des rues.
     *
     * Les toits sont rouges, gris ou verts, comme ceux qu'on voit du morne :
     * un bloc uni se lirait comme un entrepôt.
     */
    private fun couvertVille(canvas: Canvas, i: Int) {
        val haut = centreY(i) - pas
        val x = centreX(i)
        for (k in 0 until 14) {
            val cote = if (k % 2 == 0) -1f else 1f
            val ecart = width * (0.12f + alea(i, 1700 + k) * 0.3f)
            val cx = x + cote * ecart
            val cy = haut + pas * alea(i, 1710 + k)
            if (cx < 0f || cx > width * 0.76f) continue
            val l = (17f + alea(i, 1720 + k) * 16f) * d
            val h = (13f + alea(i, 1730 + k) * 12f) * d
            jeton.color = ombreFeuillage
            canvas.drawRect(cx - l / 2 + 2f * d, cy - h / 2 + 3f * d,
                cx + l / 2 + 2f * d, cy + h / 2 + 3f * d, jeton)
            jeton.color = when ((alea(i, 1740 + k) * 3f).toInt()) {
                0 -> toitRouge
                1 -> toitGris
                else -> toitVert
            }
            canvas.drawRect(cx - l / 2, cy - h / 2, cx + l / 2, cy + h / 2, jeton)
            // Le faîtage, qui dit que c'est un toit et non une dalle.
            voie.color = faitage
            voie.strokeWidth = 1.6f * d
            canvas.drawLine(cx - l / 2 + 2f * d, cy, cx + l / 2 - 2f * d, cy, voie)
            // La nuit, deux cases sur trois ont une lampe sous l'auvent, au
            // bord du toit : d'en haut, une fenêtre ne se voit pas.
            if (nuit && alea(i, 1780 + k) > 0.33f) {
                lumiere(canvas, cx + (alea(i, 1790 + k) - 0.5f) * l * 0.6f, cy + h / 2 + 1f * d, 1.8f * d)
            }
        }
        // Les amandiers pays de la place, en rang.
        for (k in 0 until 5) {
            val cx = width * (0.08f + alea(i, 1750 + k) * 0.62f)
            val cy = haut + pas * ((0.1f + k * 0.2f + alea(i, 1760 + k) * 0.06f))
            val r = (8f + alea(i, 1770 + k) * 4f) * d
            bosquet.color = ombreFeuillage
            canvas.drawCircle(cx + 1f * d, cy + 2f * d, r, bosquet)
            bosquet.color = feuillages[2]
            canvas.drawCircle(cx, cy, r, bosquet)
        }
    }

    /**
     * La plaine : au bord des cannes, la colline des tombes de Morne-à-l'Eau,
     * en damier noir et blanc, et quelques flamboyants.
     */
    private fun couvertPlaine(canvas: Canvas, i: Int) {
        val haut = centreY(i) - pas
        val x = centreX(i)
        // Les tombes, en terrasses, du côté où le sentier laisse la place.
        val cote = if (x > width / 2f) -1f else 1f
        val bx = x + cote * width * 0.26f
        val by = haut + pas * 0.52f
        // Quatre terrasses bien espacées : serrées, les tombes se
        // chevauchaient et le damier se lisait comme un tas de dés.
        for (rang in 0 until 4) {
            val y = by + rang * 16f * d
            val n = 4 - rang / 2
            for (j in 0 until n) {
                val cx = bx + (j - (n - 1) / 2f) * 19f * d + (rang % 2) * 9f * d
                jeton.color = ombreFeuillage
                canvas.drawRect(cx - 7f * d + 1f * d, y - 7f * d + 2f * d,
                    cx + 7f * d + 1f * d, y + 2f * d, jeton)
                jeton.color = tombe
                canvas.drawRect(cx - 7f * d, y - 7f * d, cx + 7f * d, y, jeton)
                // Le damier : deux carreaux sombres suffisent à le dire.
                jeton.color = damier
                canvas.drawRect(cx - 7f * d, y - 7f * d, cx - 2.5f * d, y - 3.5f * d, jeton)
                canvas.drawRect(cx - 2.5f * d, y - 3.5f * d, cx + 2f * d, y, jeton)
                // La croix du pignon.
                voie.color = damier
                voie.strokeWidth = 1.4f * d
                canvas.drawLine(cx, y - 11f * d, cx, y - 7f * d, voie)
                canvas.drawLine(cx - 2f * d, y - 9.6f * d, cx + 2f * d, y - 9.6f * d, voie)
                // La bougie du soir, au pied de la tombe, comme dans la
                // fenêtre des cartes.
                if (nuit) lumiere(canvas, cx + 4f * d, y + 1f * d, 1.2f * d)
            }
        }
        // Deux flamboyants au bord du champ.
        for (k in 0 until 3) {
            val cx = x - cote * width * (0.14f + alea(i, 1800 + k) * 0.2f)
            val cy = haut + pas * (0.15f + alea(i, 1810 + k) * 0.7f)
            val r = (9f + alea(i, 1820 + k) * 5f) * d
            bosquet.color = ombreFeuillage
            canvas.drawCircle(cx + 1f * d, cy + 2f * d, r, bosquet)
            // Le flamboyant est un arbre en fleurs, pas une tache rouge :
            // un houppier vert, semé de grappes.
            bosquet.color = feuillages[2]
            canvas.drawOval(cx - r * 1.15f, cy - r * 0.68f, cx + r * 1.15f, cy + r * 0.68f, bosquet)
            if (k == 1) {
                bosquet.color = flamboyant
                for (j in 0 until 7) {
                    val a = alea(i, 1830 + j) * 6.2832f
                    val d2 = r * (0.2f + alea(i, 1840 + j) * 0.75f)
                    canvas.drawCircle(cx + cos(a) * d2, cy + sin(a) * d2 * 0.6f, 2.2f * d, bosquet)
                }
            }
        }
    }

    /** En ville, le sentier est une rue pavée, bordée de ses trottoirs. */
    private fun rue(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        voie.color = ombreFeuillage
        voie.strokeWidth = sentier + 7f * d
        canvas.save(); canvas.translate(0f, 2f * d)
        canvas.drawPath(chemin, voie)
        canvas.restore()
        voie.color = trottoir
        voie.strokeWidth = sentier + 6f * d
        canvas.drawPath(chemin, voie)
        voie.color = if (passe) ruePavee else terreEndormie
        voie.strokeWidth = sentier
        canvas.drawPath(chemin, voie)
        if (!passe) return
        // Les pavés, en travers : la rue ne se lit pas sans eux.
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        voie.color = jointPave
        voie.strokeWidth = 1.2f * d
        val demi = sentier * 0.5f
        var s = 6f * d
        while (s < mesure.length) {
            mesure.getPosTan(s, pos, tan)
            canvas.drawLine(
                pos[0] + tan[1] * demi, pos[1] - tan[0] * demi,
                pos[0] - tan[1] * demi, pos[1] + tan[0] * demi, voie
            )
            s += 8f * d
        }
    }

    // ------------------------------------------------------- les mornes secs

    /**
     * Le morne sec : calcaire affleurant, buissons ronds et rares, touffes
     * d'herbe blonde. C'est la Pointe des Châteaux et la Grande Vigie, où
     * presque rien ne pousse haut.
     */
    private fun couvertMorneSec(canvas: Canvas, i: Int) {
        val haut = centreY(i) - pas
        // Le calcaire : des plaques claires aux bords irréguliers, posées à
        // plat. Elles portent l'ombre, sinon on les prend pour des flaques.
        for (k in 0 until 7) {
            val cx = width * (0.02f + alea(i, 1400 + k) * 0.96f)
            val cy = haut + pas * alea(i, 1410 + k)
            val r = (10f + alea(i, 1420 + k) * 22f) * d
            bosquet.color = ombreFeuillage
            canvas.drawOval(cx - r + 1.5f * d, cy - r * 0.4f + 2f * d,
                cx + r + 1.5f * d, cy + r * 0.4f + 2f * d, bosquet)
            bosquet.color = if (alea(i, 1430 + k) > 0.5f) calcaire else calcaireOmbre
            val dalle = Path().apply {
                moveTo(cx - r, cy - r * 0.08f)
                lineTo(cx - r * 0.5f, cy - r * 0.4f)
                lineTo(cx + r * 0.42f, cy - r * 0.38f)
                lineTo(cx + r, cy + r * 0.05f)
                lineTo(cx + r * 0.4f, cy + r * 0.4f)
                lineTo(cx - r * 0.56f, cy + r * 0.34f)
                close()
            }
            canvas.drawPath(dalle, bosquet)
        }
        // Les buissons : ronds, bas, espacés, d'un vert éteint par le sel.
        for (k in 0 until 8) {
            val cx = width * (-0.02f + alea(i, 1440 + k) * 1.04f)
            val cy = haut + pas * alea(i, 1450 + k)
            val r = (6f + alea(i, 1460 + k) * 8f) * d
            bosquet.color = ombreFeuillage
            canvas.drawCircle(cx + 1f * d, cy + 2f * d, r, bosquet)
            bosquet.color = if (alea(i, 1470 + k) > 0.55f) buissonSec else buissonSel
            canvas.drawCircle(cx, cy, r, bosquet)
            canvas.drawCircle(cx - r * 0.55f, cy - r * 0.35f, r * 0.6f, bosquet)
            canvas.drawCircle(cx + r * 0.5f, cy + r * 0.2f, r * 0.5f, bosquet)
        }
        // Les touffes d'herbe sèche, en lanières courtes.
        voie.color = herbeBlonde
        voie.strokeWidth = 1.6f * d
        for (k in 0 until 14) {
            val cx = width * alea(i, 1480 + k % 10) + (k * 37f * d) % (width * 0.9f)
            val cy = haut + pas * ((alea(i, 1490 + k % 10) + k * 0.13f) % 1f)
            for (j in 0 until 3) {
                val a = -1.57f + (j - 1) * 0.5f + (alea(i, 1500 + k % 10) - 0.5f) * 0.4f
                canvas.drawLine(cx, cy, cx + cos(a) * 6f * d, cy + sin(a) * 6f * d, voie)
            }
        }
    }

    /** Sur le morne, le sentier est une piste de terre sèche, à deux ornières. */
    private fun pisteSeche(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        voie.color = ombreFeuillage
        voie.strokeWidth = sentier + 3f * d
        canvas.save(); canvas.translate(0f, 2f * d)
        canvas.drawPath(chemin, voie)
        canvas.restore()
        voie.color = if (passe) terreSeche else terreEndormie
        voie.strokeWidth = sentier
        canvas.drawPath(chemin, voie)
        if (!passe) return
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        // Les deux ornières, continues : c'est ce qui dit la piste.
        voie.color = orniere
        voie.strokeWidth = 2.6f * d
        for (cote in floatArrayOf(1f, -1f)) {
            val trace = Path()
            var t = 0f
            var premier = true
            while (t <= mesure.length) {
                mesure.getPosTan(t, pos, tan)
                val e = sentier * 0.24f * cote
                val x = pos[0] + tan[1] * e
                val y = pos[1] - tan[0] * e
                if (premier) { trace.moveTo(x, y); premier = false } else trace.lineTo(x, y)
                t += 10f * d
            }
            canvas.drawPath(trace, voie)
        }
        // Quelques pierres dans la poussière.
        bosquet.color = calcaireOmbre
        for (k in 0 until 6) {
            val t = mesure.length * (0.1f + 0.15f * k + alea(i, 1510 + k) * 0.04f)
            mesure.getPosTan(t, pos, tan)
            val cote = if (alea(i, 1520 + k) > 0.5f) 1f else -1f
            val ecart = sentier * 0.5f + (2f + alea(i, 1530 + k) * 5f) * d
            canvas.drawCircle(
                pos[0] + tan[1] * ecart * cote, pos[1] - tan[0] * ecart * cote,
                (1.8f + alea(i, 1540 + k) * 2f) * d, bosquet
            )
        }
    }

    // ---------------------------------------------------------- les plages

    /**
     * Le bord de mer : raisiniers bord de mer couchés par le vent du côté de
     * la terre, et quelques amandiers pays.
     *
     * Jamais de cocotier ni rien qui en ait la silhouette, comme dans la
     * fenêtre des cartes.
     */
    private fun couvertPlage(canvas: Canvas, i: Int) {
        val haut = centreY(i) - pas
        for (k in 0 until 9) {
            // Rien ne pousse sur le sable mouillé : la végétation commence
            // après la laisse d'algues.
            val cx = width * (0.44f + alea(i, 1350 + k) * 0.6f)
            val cy = haut + pas * alea(i, 1360 + k)
            val r = (9f + alea(i, 1370 + k) * 11f) * d
            bosquet.color = ombreFeuillage
            canvas.drawCircle(cx + 1.5f * d, cy + 2.5f * d, r, bosquet)
            bosquet.color = if (alea(i, 1380 + k) > 0.6f) raisinier else feuillages[2]
            // Le raisinier est un buisson bas et large, incliné à l'opposé de
            // la mer : c'est le vent qui lui donne sa forme.
            canvas.drawOval(cx - r * 1.3f, cy - r * 0.72f, cx + r * 1.1f, cy + r * 0.72f, bosquet)
            canvas.drawCircle(cx + r * 0.45f, cy - r * 0.4f, r * 0.55f, bosquet)
            canvas.drawCircle(cx - r * 0.6f, cy + r * 0.25f, r * 0.5f, bosquet)
        }
    }

    /** Sur la plage, le sentier est une trace de pas dans le sable sec. */
    private fun sentierDeSable(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        voie.color = ombreFeuillage
        voie.strokeWidth = sentier + 3f * d
        canvas.save(); canvas.translate(0f, 2f * d)
        canvas.drawPath(chemin, voie)
        canvas.restore()
        voie.color = if (passe) sableFoule else terreEndormie
        voie.strokeWidth = sentier
        canvas.drawPath(chemin, voie)
        if (!passe) return
        // Les pas, en quinconce : une trace continue ferait une route.
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        jeton.color = sablePas
        var s = 10f * d
        var k = 0
        while (s < mesure.length - 8f * d) {
            mesure.getPosTan(s, pos, tan)
            val cote = if (k % 2 == 0) 1f else -1f
            val e = sentier * 0.2f * cote
            val px = pos[0] + tan[1] * e
            val py = pos[1] - tan[0] * e
            canvas.save()
            canvas.translate(px, py)
            canvas.rotate(Math.toDegrees(kotlin.math.atan2(tan[1], tan[0]).toDouble()).toFloat())
            canvas.drawOval(-3.4f * d, -2f * d, 3.4f * d, 2f * d, jeton)
            canvas.restore()
            s += 13f * d
            k++
        }
    }

    // ------------------------------------------------------ la mer et les îles

    /**
     * Les îles : chaque jalon de mer est posé sur une terre, et quelques
     * îlets de plus flottent au large.
     *
     * Sans elles, le jeton d'une étape flotterait sur l'eau, et le voyage
     * dirait qu'on se rend à pied au milieu du canal des Saintes.
     */
    /** Le rayon de l'île qui porte le jalon : le sillage s'y arrête. */
    internal fun rayonIle(i: Int): Float = (46f + alea(i, 1200) * 14f) * d

    private fun couvertMer(canvas: Canvas, i: Int) {
        // L'île du jalon, sous le jeton : sable, verdure et son ourlet d'écume.
        // Celle qui porte un repère s'allonge vers lui : posé sur l'eau, le
        // moulin ou le phare flottait.
        val r = aUnRepere(i)
        ile(
            canvas, centreX(i) + r * 20f * d, centreY(i), rayonIle(i), i, 0,
            if (r == 0f) 1f else 1.5f
        )
        // Deux îlets au plus, et petits : à quatre, la mer n'était plus une
        // traversée mais un semis de taches.
        for (p in ilets(i)) ile(canvas, p[0], p[1], p[2], i, p[3].toInt())
        // La saintoise, au large : une coque fine et sa voile triangulaire.
        // Elle se tient à l'écart des îles, sinon on la croit échouée.
        if (i % 2 == 0) {
            val bx = width * (0.12f + alea(i, 1240) * 0.72f)
            val by = centreY(i) - pas * (0.28f + alea(i, 1241) * 0.44f)
            val libre = hypot(bx - centreX(i), by - centreY(i)) > rayonIle(i) + 30f * d &&
                ilets(i).none { hypot(bx - it[0], by - it[1]) < it[2] + 26f * d }
            if (libre) {
                jeton.color = ecume
                canvas.drawOval(bx - 11f * d, by + 1f * d, bx + 11f * d, by + 5.5f * d, jeton)
                jeton.color = voile
                val v = Path().apply {
                    moveTo(bx - 1f * d, by + 1.5f * d)
                    lineTo(bx - 1f * d, by - 13f * d)
                    lineTo(bx + 7f * d, by + 1.5f * d)
                    close()
                }
                canvas.drawPath(v, jeton)
                jeton.color = coque
                val c = Path().apply {
                    moveTo(bx - 9f * d, by + 1.5f * d)
                    quadTo(bx, by + 6f * d, bx + 9f * d, by + 1.5f * d)
                    close()
                }
                canvas.drawPath(c, jeton)
            }
        }
    }

    /**
     * Les îlets du large d'une étape : x, y, rayon et numéro.
     *
     * Ils se calculent à part parce que la saintoise doit s'en écarter : un
     * bateau posé sur un îlet a l'air échoué.
     */
    internal fun ilets(i: Int): List<FloatArray> {
        val l = ArrayList<FloatArray>(2)
        for (k in 1 until 3) {
            val cx = width * (0.08f + alea(i, 1210 + k) * 0.84f)
            val cy = centreY(i) - pas * (0.3f + alea(i, 1220 + k) * 0.55f)
            if (hypot(cx - centreX(i), cy - centreY(i)) < pas * 0.6f) continue
            l.add(floatArrayOf(cx, cy, (10f + alea(i, 1230 + k) * 13f) * d, k.toFloat()))
        }
        return l
    }

    /** Une île vue d'en haut : l'ourlet d'écume, le sable, la verdure. */
    private fun ile(canvas: Canvas, cx: Float, cy: Float, r: Float, i: Int, k: Int,
                    etire: Float = 1f) {
        val large = (1f + (alea(i, 1250 + k) - 0.5f) * 0.6f) * etire
        jeton.color = ecume
        canvas.drawOval(cx - r * large - 3f * d, cy - r / large - 3f * d,
            cx + r * large + 3f * d, cy + r / large + 3f * d, jeton)
        jeton.color = sable
        canvas.drawOval(cx - r * large, cy - r / large, cx + r * large, cy + r / large, jeton)
        jeton.color = ombreFeuillage
        canvas.drawOval(cx - r * large * 0.74f + 1.5f * d, cy - r / large * 0.74f + 2f * d,
            cx + r * large * 0.74f + 1.5f * d, cy + r / large * 0.74f + 2f * d, jeton)
        jeton.color = if (alea(i, 1260 + k) > 0.5f) feuillages[1] else feuillages[2]
        canvas.drawOval(cx - r * large * 0.74f, cy - r / large * 0.74f,
            cx + r * large * 0.74f, cy + r / large * 0.74f, jeton)
        for (j in 0 until 3) {
            val a = alea(i, 1270 + k * 3 + j) * 6.2832f
            val d2 = r * 0.5f
            canvas.drawCircle(cx + cos(a) * d2, cy + sin(a) * d2 * 0.7f, r * 0.34f, jeton)
        }
    }

    /**
     * En mer, le chemin n'est plus un sentier mais un **sillage** : des traits
     * d'écume qui s'espacent derrière le bateau.
     *
     * Une bande de terre posée sur l'eau se serait lue comme une digue, et
     * c'est bien d'une traversée qu'il s'agit.
     */
    private fun sillage(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        voie.color = if (passe) ecume else ecumeEteinte
        // Le sillage part du bord de l'île et s'arrête au bord de l'autre :
        // tracé d'un centre à l'autre, il traversait les deux terres.
        val quai = rayonIle(i) + 6f * d
        val quaiFin = (if (i + 1 < etapes.size && terrain(i + 1) == Terrain.MER)
            rayonIle(i + 1) else 0f) + 6f * d
        var s = quai
        var k = 0
        while (s < mesure.length - quaiFin) {
            val long = (14f + alea(i, 1280 + k % 9) * 10f) * d
            mesure.getPosTan(s, pos, tan)
            val x0 = pos[0]; val y0 = pos[1]
            mesure.getPosTan(minOf(s + long, mesure.length), pos, tan)
            voie.strokeWidth = (if (passe) 7f else 4.5f) * d
            canvas.drawLine(x0, y0, pos[0], pos[1], voie)
            // Les deux traînées de bord, plus fines : une seule ligne se lit
            // comme un trait de crayon, pas comme un sillage.
            voie.strokeWidth = 2f * d
            for (cote in floatArrayOf(1f, -1f)) {
                val e = 9f * d * cote
                canvas.drawLine(
                    x0 + tan[1] * e, y0 - tan[0] * e,
                    pos[0] + tan[1] * e, pos[1] - tan[0] * e, voie
                )
            }
            s += long + (13f + alea(i, 1290 + k % 9) * 9f) * d
            k++
        }
    }

    // --------------------------------------- la montagne et les eaux chaudes

    /**
     * La montagne : des courbes de niveau, de la roche qui affleure, une
     * végétation rase, et la vapeur des sources chaudes.
     *
     * C'est une carte, donc la pente se dit comme sur une carte : par des
     * courbes. Un relief ombré se lirait comme un nuage, et une montagne en
     * cône est interdite ici comme dans la fenêtre des cartes.
     */
    private fun couvertMontagne(canvas: Canvas, i: Int) {
        val haut = centreY(i) - pas
        // Les courbes de niveau. Trois par étape, bien creusées : à cinq,
        // régulières, la planche se lisait comme du papier réglé.
        voie.color = courbeNiveau
        voie.strokeWidth = 1.8f * d
        for (k in 0 until 3) {
            val y = haut + pas * (0.14f + k * 0.3f + alea(i, 900 + k) * 0.08f)
            val creux = pas * (0.14f + alea(i, 910 + k) * 0.2f)
            val sens = if (alea(i, 915 + k) > 0.5f) 1f else -1f
            val courbe = Path().apply {
                moveTo(-10f * d, y + creux * 0.5f * sens)
                cubicTo(
                    width * 0.2f, y - creux * sens, width * 0.42f, y + creux * 0.9f * sens,
                    width * 0.6f, y - creux * 0.5f * sens
                )
                quadTo(width * 0.85f, y - creux * 1.2f * sens, width + 10f * d, y - creux * 0.3f * sens)
            }
            canvas.drawPath(courbe, voie)
        }
        // La roche qui affleure : des dalles grises aux bords cassés.
        for (k in 0 until 5) {
            val cx = width * (0.04f + alea(i, 920 + k) * 0.92f)
            val cy = haut + pas * alea(i, 930 + k)
            val r = (14f + alea(i, 940 + k) * 20f) * d
            bosquet.color = ombreFeuillage
            canvas.drawOval(cx - r + 2f * d, cy - r * 0.42f + 2.5f * d, cx + r + 2f * d, cy + r * 0.42f + 2.5f * d, bosquet)
            bosquet.color = if (alea(i, 950 + k) > 0.5f) roche else rocheClaire
            val dalle = Path().apply {
                moveTo(cx - r, cy)
                lineTo(cx - r * 0.55f, cy - r * 0.42f)
                lineTo(cx + r * 0.3f, cy - r * 0.46f)
                lineTo(cx + r, cy - r * 0.05f)
                lineTo(cx + r * 0.5f, cy + r * 0.44f)
                lineTo(cx - r * 0.5f, cy + r * 0.38f)
                close()
            }
            canvas.drawPath(dalle, bosquet)
        }
        // La végétation rase : des touffes basses, de plus en plus rares vers
        // le sommet, et quelques balisiers pour le colibri.
        val sommet = i + 1 >= 27
        for (k in 0 until if (sommet) 5 else 10) {
            val cx = width * (-0.02f + alea(i, 960 + k) * 1.04f)
            val cy = haut + pas * alea(i, 970 + k)
            val r = (7f + alea(i, 980 + k) * 7f) * d
            bosquet.color = ombreFeuillage
            canvas.drawCircle(cx + 1f * d, cy + 2f * d, r, bosquet)
            bosquet.color = if (alea(i, 990 + k) > 0.5f) brousseHaute else brousseSeche
            canvas.drawOval(cx - r * 1.2f, cy - r * 0.7f, cx + r * 1.2f, cy + r * 0.7f, bosquet)
            canvas.drawCircle(cx - r * 0.5f, cy - r * 0.3f, r * 0.6f, bosquet)
        }
        if (aUnColibri(i)) for (k in 0 until 3) {
            val f = posteColibri(i, k)
            balisier(canvas, f[0], f[1], i, k)
        }
        // La vapeur des eaux chaudes : Ravine Chaude, Sofaïa, les Bains
        // Jaunes et la Soufrière. En bouffées qui s'étalent, jamais en
        // colonne : deux colonnes minces font des cheminées.
        if ((i + 1) in intArrayOf(22, 23, 25, 27)) {
            // La source est au bord du sentier, du côté où il s'écarte : la
            // vapeur perdue dans un coin ne disait rien du lieu.
            val sur = pointSentier(i, 0.55f)
            val cote = if (sur[0] > width / 2f) -1f else 1f
            val bx = sur[0] + cote * width * 0.17f
            val by = sur[1]
            fond.color = vapeur
            for (k in 0 until 5) {
                val r = (9f + k * 4.5f + alea(i, 1010 + k) * 6f) * d
                val vx = bx + (alea(i, 1020 + k) - 0.5f) * 18f * d
                val vy = by - k * 9f * d
                fond.alpha = (120 - k * 18).coerceAtLeast(26)
                canvas.drawOval(vx - r, vy - r * 0.52f, vx + r, vy + r * 0.52f, fond)
            }
            fond.alpha = 255
        }
    }

    /**
     * En montagne le sentier est un chemin de pierres : plus étroit, bordé de
     * cailloux, avec des marches là où ça monte raide.
     */
    private fun sentierDePierres(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        voie.color = ombreFeuillage
        voie.strokeWidth = sentier * 0.82f + 4f * d
        canvas.save(); canvas.translate(0f, 2f * d)
        canvas.drawPath(chemin, voie)
        canvas.restore()
        voie.color = if (passe) pierreBord else terreEndormieBord
        voie.strokeWidth = sentier * 0.82f + 2f * d
        canvas.drawPath(chemin, voie)
        voie.color = if (passe) pierre else terreEndormie
        voie.strokeWidth = sentier * 0.82f
        canvas.drawPath(chemin, voie)
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        // Les marches, en travers : c'est ce qui dit la pente.
        voie.color = if (passe) pierreBord else terreEndormieBord
        voie.strokeWidth = 2f * d
        val demi = sentier * 0.4f
        var s = mesure.length * 0.08f
        var k = 0
        while (s < mesure.length * 0.95f) {
            mesure.getPosTan(s, pos, tan)
            canvas.drawLine(
                pos[0] + tan[1] * demi, pos[1] - tan[0] * demi,
                pos[0] - tan[1] * demi, pos[1] + tan[0] * demi, voie
            )
            s += (20f + alea(i, 1030 + k % 8) * 14f) * d
            k++
        }
        // Les cailloux du bord.
        bosquet.color = if (passe) pierreBord else terreEndormieBord
        bosquet.alpha = 170
        for (j in 0 until 7) {
            val t = mesure.length * (0.08f + 0.13f * j + alea(i, 1040 + j) * 0.04f)
            mesure.getPosTan(t, pos, tan)
            val cote = if (alea(i, 1050 + j) > 0.5f) 1f else -1f
            val ecart = demi + (3f + alea(i, 1060 + j) * 5f) * d
            canvas.drawCircle(
                pos[0] + tan[1] * ecart * cote, pos[1] - tan[0] * ecart * cote,
                (2f + alea(i, 1070 + j) * 2.4f) * d, bosquet
            )
        }
        bosquet.alpha = 255
        if (i % 5 == 3) pont(canvas, i, chemin, passe)
    }

    // ------------------------------------------------- la mangrove et ses eaux

    /**
     * La bande d'eau d'une étape de mangrove : le **tronçon qu'elle quitte**,
     * du jalon suivant au sien.
     *
     * Et non un demi-pas de part et d'autre du jalon : le ponton couvre les
     * tronçons, et l'eau calée sur les jalons le laissait courir une
     * demi-étape sur la terre ferme, au-delà du dernier palétuvier.
     */
    private fun bandeLagon(i: Int): FloatArray =
        floatArrayOf(centreY(i) - pas, centreY(i))

    /**
     * Le lagon : une nappe d'eau sur toute la largeur, avec ses hauts-fonds
     * de sable et ses rides.
     *
     * Elle est peinte **sous** le couvert, comme la rivière de la forêt, et
     * son bord extérieur ondule là où la zone commence et finit : une nappe
     * qui s'arrête au carré se lit comme un rectangle bleu, pas comme un
     * rivage.
     */
    private fun dessinerSols(canvas: Canvas) {
        val vue = canvas.clipBounds
        // Le sol de la montagne, d'abord : une teinte froide sur le papier de
        // la région, qui sans elle se lisait comme du sable. Il se peint ici,
        // avec les lagons, et non avec le couvert : plus tard, il recouvrait
        // le torrent de son étape.
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.MONTAGNE) continue
            val haut = centreY(i) - pas
            if (centreY(i) < vue.top - pas || haut > vue.bottom + pas) continue
            fond.color = solMontagne
            canvas.drawRect(0f, haut, width.toFloat(), centreY(i), fond)
        }
        // La mer : une nappe profonde, ses bandes plus claires et l'écume du
        // large. Comme le lagon, elle couvre le tronçon, d'un jalon à l'autre.
        // La plage : la mer tient tout un bord, le sable court le long du
        // rivage, et la terre sèche reste du côté du sentier. C'est la côte
        // sous le vent, donc la mer est à gauche, la même d'une étape à
        // l'autre : une mer qui change de côté ne serait plus une côte.
        // La ville : le pavé, et la baie qui tient le bord droit, puisque
        // c'est par la mer qu'on arrive à Pointe-à-Pitre.
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.VILLE) continue
            val haut = centreY(i) - pas
            if (centreY(i) < vue.top - pas || haut > vue.bottom + pas) continue
            fond.color = pave
            canvas.drawRect(0f, haut, width.toFloat(), centreY(i), fond)
            val xq = width * 0.78f + (alea(i, 1600) - 0.5f) * 20f * d
            fond.color = mer
            canvas.drawRect(xq, haut, width.toFloat(), centreY(i), fond)
            // Le quai : une bande de pierre le long de l'eau.
            fond.color = quai
            canvas.drawRect(xq - 7f * d, haut, xq, centreY(i), fond)
            voie.color = merClaire
            voie.strokeWidth = 2.4f * d
            for (k in 0 until 4) {
                val y = haut + pas * (0.12f + k * 0.24f + alea(i, 1610 + k) * 0.06f)
                canvas.drawLine(xq + 8f * d, y, width.toFloat(), y + 1.5f * d, voie)
            }
        }
        // La plaine à cannes : des planches de canne en rangs, sur la terre.
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.PLAINE) continue
            val haut = centreY(i) - pas
            if (centreY(i) < vue.top - pas || haut > vue.bottom + pas) continue
            fond.color = terreRouge
            canvas.drawRect(0f, haut, width.toFloat(), centreY(i), fond)
            for (k in 0 until 5) {
                val y = haut + pas * (0.06f + k * 0.19f)
                val h = pas * (0.09f + alea(i, 1620 + k) * 0.05f)
                fond.color = if (alea(i, 1630 + k) > 0.5f) canneVerte else canneMure
                val xg = -10f * d + width * alea(i, 1640 + k) * 0.1f
                val xd = width + 10f * d - width * alea(i, 1650 + k) * 0.12f
                canvas.drawRect(xg, y, xd, y + h, fond)
                // Les sillons, qui donnent le sens du rang. Espacés et
                // pâles : serrés et contrastés, la planche se lisait comme
                // un code-barres.
                voie.color = sillon
                voie.strokeWidth = 1.2f * d
                var x = xg + 10f * d
                while (x < xd) {
                    canvas.drawLine(x, y + 2f * d, x, y + h - 2f * d, voie)
                    x += 16f * d
                }
            }
        }
        // Le morne sec : une herbe blonde sur le papier de la région.
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.MORNE_SEC) continue
            val haut = centreY(i) - pas
            if (centreY(i) < vue.top - pas || haut > vue.bottom + pas) continue
            fond.color = herbeSeche
            canvas.drawRect(0f, haut, width.toFloat(), centreY(i), fond)
        }
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.PLAGE) continue
            val b = bandeLagon(i)
            if (b[1] < vue.top - pas || b[0] > vue.bottom + pas) continue
            // Le rivage passe d'une bande à l'autre par le **même** point :
            // calculé par étape, il laissait une marche en travers de la mer
            // à chaque jalon.
            val xr = width * 0.3f
            val bas = xr + (alea(i, 1300) - 0.5f) * 30f * d
            val sommet = xr + (alea(i + 1, 1300) - 0.5f) * 30f * d
            val rive = Path().apply {
                moveTo(-10f * d, b[1])
                lineTo(bas, b[1])
                cubicTo(
                    bas + 26f * d, b[1] - (b[1] - b[0]) * 0.35f,
                    sommet - 30f * d, b[0] + (b[1] - b[0]) * 0.35f,
                    sommet, b[0]
                )
                lineTo(-10f * d, b[0])
                close()
            }
            // Le sable d'abord, plus large que la mer : c'est lui le rivage.
            fond.color = sablePlage
            val plage = Path(rive)
            canvas.save()
            canvas.translate(34f * d, 0f)
            canvas.drawPath(plage, fond)
            canvas.restore()
            fond.color = mer
            canvas.drawPath(rive, fond)
            // L'ourlet d'écume suit la **courbe** du rivage, et non le
            // contour fermé de la nappe, qui traçait un trait blanc en
            // travers de la mer à chaque jalon.
            val trait = Path().apply {
                moveTo(bas, b[1])
                cubicTo(
                    bas + 26f * d, b[1] - (b[1] - b[0]) * 0.35f,
                    sommet - 30f * d, b[0] + (b[1] - b[0]) * 0.35f,
                    sommet, b[0]
                )
            }
            voie.color = ecume
            voie.strokeWidth = 4f * d
            canvas.drawPath(trait, voie)
            // Les lanières de mer, parallèles au rivage.
            voie.color = merClaire
            voie.strokeWidth = 3f * d
            canvas.save()
            canvas.clipPath(rive)
            for (k in 0 until 3) {
                canvas.save()
                canvas.translate(-(10f + k * 22f + alea(i, 1310 + k) * 10f) * d, 0f)
                canvas.drawPath(trait, voie)
                canvas.restore()
            }
            canvas.restore()
            // La laisse d'algues, en paquets inégaux : en tirets réguliers,
            // elle se lisait comme un marquage de route.
            jeton.color = laisse
            for (k in 0 until 7) {
                val y = b[0] + (b[1] - b[0]) * (0.06f + k * 0.13f + alea(i, 1320 + k) * 0.04f)
                val x = xr + (28f + alea(i, 1330 + k) * 14f) * d
                val l = (5f + alea(i, 1340 + k) * 9f) * d
                canvas.drawOval(x - l, y - 2f * d, x + l, y + 2f * d, jeton)
            }
        }
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.MER) continue
            val b = bandeLagon(i)
            if (b[1] < vue.top - pas || b[0] > vue.bottom + pas) continue
            val debut = i == 0 || terrain(i - 1) != Terrain.MER
            val nappe = Path().apply {
                moveTo(-10f * d, b[1])
                if (debut) rivage(this, b[1], i, 1100) else lineTo(width + 10f * d, b[1])
                lineTo(width + 10f * d, b[0])
                lineTo(-10f * d, b[0])
                close()
            }
            fond.color = mer
            canvas.drawPath(nappe, fond)
            canvas.save()
            canvas.clipPath(nappe)
            // Deux bandes plus claires, pas trois : en rangs serrés, la mer
            // se lisait comme un store.
            fond.color = merClaire
            fond.alpha = 150
            for (k in 0 until 2) {
                val y = b[0] + (b[1] - b[0]) * (0.22f + k * 0.42f + alea(i, 1110 + k) * 0.1f)
                val h = (9f + alea(i, 1120 + k) * 10f) * d
                canvas.drawRect(-10f * d, y, width + 10f * d, y + h, fond)
            }
            fond.alpha = 255
            // L'écume du large : des traits courts, jamais alignés, sinon la
            // mer se lit comme un store.
            voie.color = ecume
            voie.alpha = 190
            voie.strokeWidth = 2f * d
            for (k in 0 until 6) {
                val cx = width * alea(i, 1130 + k)
                val cy = b[0] + (b[1] - b[0]) * alea(i, 1140 + k)
                val l = (6f + alea(i, 1150 + k) * 9f) * d
                canvas.drawLine(cx - l, cy, cx + l, cy + 1.2f * d, voie)
            }
            voie.alpha = 255
            canvas.restore()
        }
        for (i in etapes.indices) {
            if (terrain(i) != Terrain.MANGROVE) continue
            val b = bandeLagon(i)
            if (b[1] < vue.top - pas || b[0] > vue.bottom + pas) continue
            // Le rivage du départ est au pied de la première étape d'eau, et
            // celui de l'arrivée au jalon où la terre reprend.
            val debut = i == 0 || terrain(i - 1) != Terrain.MANGROVE
            val fin = i == etapes.size - 1 || terrain(i + 1) != Terrain.MANGROVE
            val nappe = Path().apply {
                moveTo(-10f * d, b[1])
                if (debut) rivage(this, b[1], i, 600) else lineTo(width + 10f * d, b[1])
                lineTo(width + 10f * d, b[0])
                if (fin) rivageRetour(this, b[0], i, 620) else lineTo(-10f * d, b[0])
                close()
            }
            fond.color = eauLagon
            canvas.drawPath(nappe, fond)
            canvas.save()
            canvas.clipPath(nappe)
            // Les hauts-fonds : du sable qu'on voit au travers, jamais un
            // banc posé sur l'eau, donc en clair et aux bords mous.
            fond.color = sable
            for (k in 0 until 3) {
                val cx = width * (0.1f + alea(i, 630 + k) * 0.8f)
                val cy = b[0] + (b[1] - b[0]) * (0.15f + alea(i, 640 + k) * 0.7f)
                val r = (26f + alea(i, 650 + k) * 34f) * d
                canvas.drawOval(cx - r, cy - r * 0.42f, cx + r, cy + r * 0.42f, fond)
            }
            // Les rides, en traits courts par-dessus l'eau et le sable.
            voie.color = eauLagonClair
            voie.strokeWidth = 2f * d
            for (k in 0 until 9) {
                val cx = width * alea(i, 660 + k)
                val cy = b[0] + (b[1] - b[0]) * alea(i, 670 + k)
                val l = (10f + alea(i, 680 + k) * 16f) * d
                canvas.drawLine(cx - l, cy, cx + l, cy + 1.5f * d, voie)
            }
            canvas.restore()
        }
    }

    /** Un rivage qui ondule, de gauche à droite. */
    private fun rivage(chemin: Path, y: Float, i: Int, sel: Int) {
        val n = 5
        for (k in 0 until n) {
            val x1 = (width + 20f * d) * (k + 1) / n - 10f * d
            val creux = (6f + alea(i, sel + k) * 12f) * d * (if (k % 2 == 0) -1f else 1f)
            chemin.quadTo(x1 - width / (2f * n), y + creux, x1, y)
        }
    }

    /** Le même, dans l'autre sens : un chemin fermé se parcourt en boucle. */
    private fun rivageRetour(chemin: Path, y: Float, i: Int, sel: Int) {
        val n = 5
        for (k in 0 until n) {
            val x1 = (width + 20f * d) * (n - k - 1) / n - 10f * d
            val creux = (6f + alea(i, sel + k) * 12f) * d * (if (k % 2 == 0) 1f else -1f)
            chemin.quadTo(x1 + width / (2f * n), y + creux, x1, y)
        }
    }

    /**
     * Les palétuviers : des touffes sombres posées sur l'eau, chacune cernée
     * de sa frange de racines.
     *
     * C'est la frange qui dit « mangrove » : sans elle, une touffe verte sur
     * de l'eau se lit comme un arbre tombé dedans.
     */
    private fun couvertMangrove(canvas: Canvas, i: Int) {
        val x = centreX(i)
        for (k in 0 until 11) {
            val bord = k < 6
            val gauche = if (bord) k % 2 == 0 else x > width / 2f
            val cx: Float
            val r: Float
            if (bord) {
                val dehors = k < 3
                val marge = if (dehors) width * (-0.05f + alea(i, 700 + k) * 0.06f)
                else width * (0.1f + alea(i, 700 + k) * 0.08f)
                cx = if (gauche) marge else width - marge
                r = (if (dehors) 22f + alea(i, 710 + k) * 14f else 13f + alea(i, 710 + k) * 10f) * d
            } else {
                val ecart = width * (0.2f + alea(i, 720 + k) * 0.17f)
                cx = if (gauche) x - ecart else x + ecart
                r = (10f + alea(i, 730 + k) * 12f) * d
            }
            // Les palétuviers tiennent dans la bande d'eau de leur étape.
            val cy = centreY(i) - pas * alea(i, 740 + k)
            if (cx < -width * 0.15f || cx > width * 1.15f) continue
            paletuvier(canvas, cx, cy, r, i, k)
        }
    }

    private fun paletuvier(canvas: Canvas, cx: Float, cy: Float, r: Float, i: Int, k: Int) {
        // La frange de racines, sous la touffe : de petits arceaux dans l'eau.
        voie.color = racineBois
        voie.strokeWidth = 1.8f * d
        for (j in 0 until 6) {
            val a = 3.14f + j * 0.52f + alea(i, 750 + k) * 0.3f
            val bx = cx + cos(a) * r * 0.82f
            val by = cy + sin(a) * r * 0.5f + r * 0.42f
            val arc = Path().apply {
                moveTo(bx - 3f * d, by + 4f * d)
                quadTo(bx, by - 2f * d, bx + 3f * d, by + 4f * d)
            }
            canvas.drawPath(arc, voie)
        }
        bosquet.color = ombreFeuillage
        canvas.drawCircle(cx + 1.5f * d, cy + 3f * d, r, bosquet)
        bosquet.color = if (alea(i, 760 + k) > 0.45f) paletuvierVert else paletuvierSombre
        val large = 1f + (alea(i, 770 + k) - 0.5f) * 0.5f
        canvas.drawOval(cx - r * large, cy - r / large, cx + r * large, cy + r / large, bosquet)
        for (j in 0 until 3) {
            val a = alea(i, 780 + k * 3 + j) * 6.2832f
            val d2 = r * (0.5f + alea(i, 790 + k * 3 + j) * 0.45f)
            canvas.drawCircle(cx + cos(a) * d2, cy + sin(a) * d2 * 0.75f, r * 0.52f, bosquet)
        }
    }

    /**
     * Le ponton : sur l'eau, le sentier de terre devient des planches, posées
     * en travers sur deux longerons et leurs pieux.
     *
     * La terre battue y manquerait ce que la zone entière dit : on ne marche
     * pas dans la mangrove, on passe au-dessus.
     */
    private fun ponton(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        val demi = sentier * 0.56f
        // L'ombre du tablier sur l'eau, décalée : elle dit la hauteur.
        voie.color = ombreFeuillage
        voie.strokeWidth = demi * 2f
        canvas.save(); canvas.translate(2.5f * d, 4f * d)
        canvas.drawPath(chemin, voie)
        canvas.restore()
        var s = 0f
        var k = 0
        while (s < mesure.length) {
            mesure.getPosTan(s, pos, tan)
            canvas.save()
            canvas.translate(pos[0], pos[1])
            canvas.rotate(Math.toDegrees(kotlin.math.atan2(tan[1], tan[0]).toDouble()).toFloat())
            jeton.color = if (passe) bois else Color.parseColor("#D9CDB4")
            canvas.drawRect(-2.3f * d, -demi, 2.3f * d, demi, jeton)
            canvas.restore()
            s += 6.4f * d
            k++
        }
        // Les deux longerons, et un pieu de loin en loin.
        voie.color = boisBord
        voie.strokeWidth = 2.2f * d
        for (cote in floatArrayOf(1f, -1f)) {
            val rail = Path()
            var t = 0f
            var premier = true
            while (t <= mesure.length) {
                mesure.getPosTan(t, pos, tan)
                val rx = pos[0] + tan[1] * demi * cote
                val ry = pos[1] - tan[0] * demi * cote
                if (premier) { rail.moveTo(rx, ry); premier = false } else rail.lineTo(rx, ry)
                t += 10f * d
            }
            canvas.drawPath(rail, voie)
        }
        jeton.color = racineBois
        var t = mesure.length * 0.2f
        while (t < mesure.length) {
            mesure.getPosTan(t, pos, tan)
            canvas.drawCircle(pos[0] + tan[1] * demi, pos[1] - tan[0] * demi, 2.4f * d, jeton)
            canvas.drawCircle(pos[0] - tan[1] * demi, pos[1] + tan[0] * demi, 2.4f * d, jeton)
            t += mesure.length * 0.3f
        }
    }

    /**
     * Le pont de planches du franchissement : il est posé là où le sentier
     * coupe la rivière, cherché en parcourant le tronçon jusqu'au point le
     * plus proche du fil de l'eau.
     */
    private fun pont(canvas: Canvas, i: Int, chemin: Path, passe: Boolean) {
        val mRiv = PathMeasure(cheminRiviere(i), false)
        val mSent = PathMeasure(chemin, false)
        val a = FloatArray(2)
        val b = FloatArray(2)
        val tan = FloatArray(2)
        var meilleur = -1f
        var ecartMin = Float.MAX_VALUE
        var s = 0f
        while (s <= mSent.length) {
            mSent.getPosTan(s, a, null)
            var t = 0f
            while (t <= mRiv.length) {
                mRiv.getPosTan(t, b, null)
                val e = hypot(a[0] - b[0], a[1] - b[1])
                if (e < ecartMin) { ecartMin = e; meilleur = s }
                t += 12f * d
            }
            s += 6f * d
        }
        if (meilleur < 0f || ecartMin > 14f * d) return
        mSent.getPosTan(meilleur, a, tan)
        canvas.save()
        canvas.translate(a[0], a[1])
        canvas.rotate(Math.toDegrees(kotlin.math.atan2(tan[1], tan[0]).toDouble()).toFloat())
        val demi = sentier * 0.62f
        jeton.color = ombreFeuillage
        canvas.drawRect(-17f * d, -demi - 1f * d, 17f * d, demi + 4f * d, jeton)
        jeton.color = if (passe) bois else Color.parseColor("#D9CDB4")
        var px = -16f * d
        while (px < 16f * d) {
            canvas.drawRect(px, -demi, px + 4.2f * d, demi, jeton)
            px += 6.2f * d
        }
        jeton.color = boisBord
        canvas.drawRect(-16.5f * d, -demi - 1.6f * d, 16.5f * d, -demi + 0.8f * d, jeton)
        canvas.drawRect(-16.5f * d, demi - 0.8f * d, 16.5f * d, demi + 1.6f * d, jeton)
        canvas.restore()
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
     * Les eaux de la forêt : une rivière tous les cinq jalons, une mare tous
     * les quatre, posées comme les touffes, par empreinte de l'étape.
     *
     * Elles passent **sous** la forêt : une rivière dont les berges
     * disparaissent sous les arbres se lit comme un cours d'eau dans le
     * sous-bois, là où une rivière posée par-dessus ferait un ruban peint sur
     * les feuilles. Le sentier, lui, passe par-dessus : il la franchit sur un
     * petit pont de planches, dessiné avec lui.
     */
    private fun dessinerEaux(canvas: Canvas) {
        val vue = canvas.clipBounds
        for (i in etapes.indices) {
            val y = centreY(i)
            if (y < vue.top - pas * 1.5f || y > vue.bottom + pas * 1.5f) continue
            // Une rivière et une mare sont des eaux de forêt : elles n'ont
            // rien à faire dans un lagon, qui est déjà de l'eau.
            // La montagne a ses torrents, mais pas de mare : l'eau n'y
            // stagne pas, elle descend.
            if (terrain(i) != Terrain.FORET && terrain(i) != Terrain.MONTAGNE) continue
            if (i % 5 == 3) riviere(canvas, i)
            if (i % 4 == 1 && terrain(i) == Terrain.FORET) mare(canvas, i)
        }
    }

    /** Le fil d'une rivière, d'un bord à l'autre, à mi-chemin de deux étapes. */
    private fun cheminRiviere(i: Int): Path {
        val y = centreY(i) - pas * (0.42f + alea(i, 200) * 0.16f)
        val a = pas * 0.16f
        return Path().apply {
            moveTo(-20f * d, y + a * (alea(i, 201) - 0.5f))
            cubicTo(
                width * 0.3f, y - a, width * 0.45f, y + a,
                width * 0.62f, y + a * (alea(i, 202) - 0.5f)
            )
            quadTo(width * 0.85f, y - a * 0.8f, width + 20f * d, y + a * (alea(i, 203) - 0.5f))
        }
    }

    private fun riviere(canvas: Canvas, i: Int) {
        val chemin = cheminRiviere(i)
        val large = (16f + alea(i, 204) * 8f) * d
        voie.color = berge
        voie.strokeWidth = large + 7f * d
        canvas.drawPath(chemin, voie)
        voie.color = eauProfonde
        voie.strokeWidth = large
        canvas.drawPath(chemin, voie)
        voie.color = eau
        voie.strokeWidth = large - 3f * d
        canvas.drawPath(chemin, voie)
        // Le fil du courant, par morceaux : une eau vive n'est pas un ruban.
        voie.color = eauClaire
        voie.strokeWidth = large * 0.2f
        val mesure = PathMeasure(chemin, false)
        val pos = FloatArray(2)
        var s = 0f
        var k = 0
        while (s < mesure.length) {
            val long = (20f + alea(i, 210 + k) * 26f) * d
            mesure.getPosTan(s, pos, null)
            val x0 = pos[0]; val y0 = pos[1]
            mesure.getPosTan(minOf(s + long, mesure.length), pos, null)
            canvas.drawLine(x0, y0 + (alea(i, 220 + k) - 0.5f) * large * 0.3f, pos[0], pos[1], voie)
            s += long + (14f + alea(i, 230 + k) * 16f) * d
            k++
        }
    }

    /**
     * Le centre et le rayon de la mare de l'étape [i], ou `null` s'il n'y en
     * a pas : [VueFaune] y pose ses ronds, et doit les poser au même endroit.
     */
    internal fun centreMare(i: Int): FloatArray? {
        if (i % 4 != 1) return null
        val x = centreX(i)
        val cx = if (x > width / 2f) x - width * (0.24f + alea(i, 240) * 0.1f)
        else x + width * (0.24f + alea(i, 240) * 0.1f)
        val r = (24f + alea(i, 242) * 16f) * d
        if (cx < r || cx > width - r) return null
        return floatArrayOf(cx, centreY(i) - pas * (0.2f + alea(i, 241) * 0.3f), r)
    }

    /** Une mare, du côté que le sentier laisse libre. */
    private fun mare(canvas: Canvas, i: Int) {
        val m = centreMare(i) ?: return
        val cx = m[0]; val cy = m[1]; val r = m[2]
        val contour = Path()
        // Une mare n'est pas un disque : quatre ovales qui se chevauchent.
        for (k in 0 until 4) {
            val a = k / 4f * 6.2832f
            val rk = r * (0.62f + alea(i, 250 + k) * 0.3f)
            val dx = kotlin.math.cos(a) * r * 0.32f
            val dy = kotlin.math.sin(a) * r * 0.22f
            contour.addOval(cx + dx - rk, cy + dy - rk * 0.72f, cx + dx + rk, cy + dy + rk * 0.72f, Path.Direction.CW)
        }
        bosquet.color = berge
        canvas.save()
        canvas.scale(1.14f, 1.14f, cx, cy)
        canvas.drawPath(contour, bosquet)
        canvas.restore()
        bosquet.color = eauProfonde
        canvas.drawPath(contour, bosquet)
        bosquet.color = eau
        canvas.save()
        canvas.scale(0.88f, 0.86f, cx, cy)
        canvas.drawPath(contour, bosquet)
        canvas.restore()
        // Les rides ne sont pas peintes ici : [VueFaune] les ouvre une à une
        // par-dessus, et deux rides immobiles sous des ronds qui s'ouvrent
        // faisaient une eau à deux vitesses.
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
            if (terrain(i) == Terrain.MANGROVE) { couvertMangrove(canvas, i); continue }
            if (terrain(i) == Terrain.MONTAGNE) { couvertMontagne(canvas, i); continue }
            if (terrain(i) == Terrain.MER) { couvertMer(canvas, i); continue }
            if (terrain(i) == Terrain.PLAGE) { couvertPlage(canvas, i); continue }
            if (terrain(i) == Terrain.MORNE_SEC) { couvertMorneSec(canvas, i); continue }
            if (terrain(i) == Terrain.VILLE) { couvertVille(canvas, i); continue }
            if (terrain(i) == Terrain.PLAINE) { couvertPlaine(canvas, i); continue }
            // **La forêt tropicale ferme le couvert** (propriétaire,
            // 2026-12-26 : « extrêmement dense et touffu, vu de la canopée on
            // ne voit quasiment aucune zone de clairière »). Les houppiers
            // sont semés sur une grille serrée qui couvre toute la bande, et
            // non plus en touffes de bord laissant voir le papier entre
            // elles. Le sentier est peint par-dessus : c'est lui qui ouvre la
            // seule trouée, comme une trace coupée dans le couvert.
            val hautBande = centreY(i) - pas
            val basBande = centreY(i) + if (i == 0) pas else 0f
            val maille = 26f * d
            var ligne = 0
            var cy = hautBande - maille
            while (cy < basBande + maille) {
                // Un rang sur deux décalé d'une demi-maille : alignés, les
                // houppiers se lisent comme un verger.
                val decal = if (ligne % 2 == 0) 0f else maille * 0.5f
                var colonne = 0
                var cx = -maille + decal
                while (cx < width + maille) {
                    val k = ligne * 23 + colonne
                    val px = cx + (alea(i, 300 + k % 97) - 0.5f) * maille * 0.8f
                    val py = cy + (alea(i, 400 + k % 89) - 0.5f) * maille * 0.8f
                    // Les houppiers débordent largement de leur maille, donc
                    // le couvert se referme sur lui-même.
                    val r = (19f + alea(i, 500 + k % 83) * 13f) * d
                    cx += maille
                    colonne++
                    if (py < hautBande - maille || py > basBande + maille) continue
                    // Rien ne pousse dans l'eau : la mare et la rivière gardent
                    // leur trouée, car c'est par là que le jour entre.
                    if (dansUneMare(px, py, r)) continue
                    if (surUneRiviere(px, py, r)) continue
                    touffe(canvas, px, py, r, i, k % 61)
                }
                cy += maille * 0.8f
                ligne++
            }
            // Quelques géants émergents, plus larges et plus sombres : une
            // canopée d'un seul calibre se lit comme une éponge.
            for (k in 0 until 5) {
                val px = width * (-0.05f + alea(i, 600 + k) * 1.1f)
                val py = hautBande + (basBande - hautBande) * alea(i, 610 + k)
                val r = (34f + alea(i, 620 + k) * 12f) * d
                if (dansUneMare(px, py, r) || surUneRiviere(px, py, r)) continue
                touffe(canvas, px, py, r, i, 70 + k)
            }
            // Les balisiers, là où un colibri vient butiner.
            if (aUnColibri(i)) for (k in 0 until 3) {
                val f = posteColibri(i, k)
                balisier(canvas, f[0], f[1], i, k)
            }
        }
    }

    /**
     * La touffe tomberait-elle sur une rivière voisine ?
     *
     * Une rivière ouvre le couvert pour de bon : c'est par là que le jour
     * entre dans la forêt. Sous une canopée fermée, un cours d'eau peint
     * dessous ne se verrait simplement plus.
     */
    private fun surUneRiviere(cx: Float, cy: Float, r: Float): Boolean {
        for (j in etapes.indices) {
            if (j % 5 != 3) continue
            if (terrain(j) != Terrain.FORET && terrain(j) != Terrain.MONTAGNE) continue
            val profil = profilRiviere(j)
            val k = ((cx / width) * (PROFIL - 1)).toInt().coerceIn(0, PROFIL - 1)
            if (kotlin.math.abs(profil[k] - cy) < 14f * d + r * 0.45f) return true
        }
        return false
    }

    /**
     * La hauteur de la rivière d'une étape, échantillonnée en travers de
     * l'écran.
     *
     * Mesurer le vrai chemin pour chaque houppier coûterait une mesure de
     * courbe par touffe ; trente-trois points suffisent à dire où l'eau
     * passe. Le tableau se refait à chaque trame, la vue ne se redessinant
     * qu'au défilement.
     */
    private fun profilRiviere(j: Int): FloatArray = profils.getOrPut(j) {
        val mesure = PathMeasure(cheminRiviere(j), false)
        val pos = FloatArray(2)
        FloatArray(PROFIL) { k ->
            mesure.getPosTan(mesure.length * k / (PROFIL - 1f), pos, null)
            pos[1]
        }
    }

    private val profils = HashMap<Int, FloatArray>()
    private val PROFIL = 33

    /** La touffe tomberait-elle dans une mare voisine ? */
    private fun dansUneMare(cx: Float, cy: Float, r: Float): Boolean {
        for (j in etapes.indices) {
            val m = centreMare(j) ?: continue
            if (kotlin.math.abs(m[1] - cy) > pas * 1.2f) continue
            if (hypot(m[0] - cx, m[1] - cy) < m[2] * 1.15f + r * 0.55f) return true
        }
        return false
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
     * L'espèce qui vit à l'étape [i] : 0 et 1 le colibri, 2 l'agouti, 3 le
     * garde-bœufs au-dessus de l'eau, 4 les ronds de la mare, 5 rien.
     *
     * La route et [VueFaune] la lisent toutes deux : l'une peint les
     * balisiers du colibri, l'autre l'oiseau qui les visite, et une fleur
     * sans visiteur ou un visiteur sans fleur se verrait tout de suite.
     */
    internal fun espece(i: Int): Int = (alea(i, 300) * 6f).toInt().coerceIn(0, 5)

    /**
     * Le colibri ne vit que là où la route peint ses balisiers : la forêt et
     * la montagne, sauf le sommet de la Soufrière. Ailleurs il tenait en
     * l'air devant un toit ou de la terre sèche, sans fleur, et c'est la
     * moitié de ce qui le faisait prendre pour une mouche.
     */
    internal fun aUnColibri(i: Int): Boolean = !sousUnPanneau(i) && when (terrain(i)) {
        Terrain.FORET -> espece(i) !in 2..4
        Terrain.MONTAGNE -> espece(i) !in 2..4 && i + 1 < 27
        else -> false
    }

    /**
     * Le tronçon qui part de l'étape [i] porte-t-il le panneau de la région
     * suivante ? Rien n'y vole ni n'y ondule : les bêtes se dessinent
     * par-dessus la route, et passeraient sur ce qui est écrit.
     */
    internal fun sousUnPanneau(i: Int): Boolean =
        i + 1 < etapes.size && etapes[i + 1].region != etapes[i].region

    /** Les trois fleurs que visite le colibri de l'étape [i]. */
    internal fun posteColibri(i: Int, k: Int): FloatArray {
        val x = centreX(i)
        val cote = if (x > width / 2f) -1f else 1f
        val base = x + cote * width * (0.2f + alea(i, 301) * 0.14f)
        val y0 = centreY(i) - pas * (0.25f + alea(i, 302) * 0.3f)
        return floatArrayOf(
            base + (alea(i, 310 + k) - 0.5f) * 44f * d,
            y0 + (alea(i, 320 + k) - 0.5f) * 40f * d
        )
    }

    /** Un point du sentier entre l'étape [i] et la suivante, et sa direction. */
    internal fun pointSentier(i: Int, u: Float): FloatArray {
        val mesure = PathMeasure(tronçon(i), false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        mesure.getPosTan(mesure.length * u, pos, tan)
        return floatArrayOf(pos[0], pos[1], tan[0], tan[1])
    }

    /**
     * Les balisiers du colibri : il en est le pollinisateur, et c'est pour
     * cela qu'on en peint partout où il passe, comme dans la fenêtre des
     * cartes. Une fleur en peigne, rouge, posée sur le sous-bois.
     */
    private fun balisier(canvas: Canvas, x: Float, y: Float, i: Int, k: Int) {
        bosquet.color = feuillages[2]
        canvas.drawOval(x - 5f * d, y - 3f * d, x + 5f * d, y + 3f * d, bosquet)
        bosquet.color = fleurBalisier
        val sens = if (alea(i, 360 + k) > 0.5f) 1f else -1f
        for (j in 0 until 3) {
            val bx = x + sens * (j - 1) * 2.6f * d
            val by = y - j * 2.2f * d
            canvas.drawRoundRect(
                bx - 2.4f * d, by - 1.3f * d, bx + 2.4f * d, by + 1.3f * d,
                1.2f * d, 1.2f * d, bosquet
            )
        }
    }

    /**
     * Un nombre entre 0 et 1, toujours le même pour un couple ([i], [k]) : la
     * forêt ne bouge pas d'une trame à l'autre, et aucun tirage n'est gardé.
     */
    internal fun alea(i: Int, k: Int): Float {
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

        // La nuit, l'étape en cours est une lampe : c'est elle qu'on cherche.
        if (nuit && ici) {
            feu.color = Nuit.lampe
            for (k in 0 until 4) {
                feu.alpha = 22 + k * 10
                canvas.drawCircle(x, y, r + (34f - k * 8f) * d, feu)
            }
            feu.alpha = 255
        }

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
            !ouverte -> if (nuit) creuxDeNuit else creux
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
        nom.color = when {
            nuit -> if (ouverte) Nuit.encre else Nuit.encreAttenuee
            else -> if (ouverte) encre else encreAttenuee
        }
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
        jeton.color = if (nuit) Nuit.papier else Matiere.couleur(Matiere.PAPIER)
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
