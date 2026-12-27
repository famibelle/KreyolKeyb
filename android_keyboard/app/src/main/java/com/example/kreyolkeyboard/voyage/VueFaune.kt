package com.example.kreyolkeyboard.voyage

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ce qui vit sur la carte du voyage : un colibri qui butine, une libellule au
 * bord de l'eau, un agouti qui traverse le sentier, un garde-bœufs qui passe
 * au-dessus de l'eau, et les ronds des mares. La nuit ([Nuit]), des lucioles
 * prennent leur place. Les silhouettes sont dans [Volants].
 *
 * C'est une **vue à part**, posée sur [VueVoyage] et de la même taille, et
 * c'est tout l'intérêt : la route fait plus de quatre mille points de haut et
 * porte quelque deux mille traits de forêt, de sentier et d'eau. Les faire
 * réenregistrer vingt fois par seconde pour un colibri de cinq points aurait
 * coûté la fluidité du défilement. Ici, seule cette vue se redessine, et elle
 * ne dessine que les bêtes de la fenêtre.
 *
 * Elle ne garde aucune image : tout est tracé, et la place de chaque bête
 * vient d'une empreinte de son étape, comme la forêt. En mémoire, cela ne
 * coûte que sa liste de traits, quelques dizaines.
 *
 * Les espèces sont celles de la forêt tropicale de Guadeloupe, et chacune
 * bouge comme la sienne : le colibri est le seul oiseau à faire du sur-place, le
 * garde-bœufs bat des ailes sans planer, l'agouti traverse et disparaît sous
 * le couvert. Pas de chauve-souris, pas d'oiseau qui plane sans raison.
 *
 * **La secousse** est celle des cartes du carnet, au mot près : la même
 * accélération linéaire, sans la pesanteur, le même seuil et le même repos de
 * cent vingt millisecondes entre deux coups ([CarteOrnee]). Un coup sec fait
 * détaler l'agouti, lève le garde-bœufs, chasse le colibri de son balisier,
 * ouvre un grand rond sur chaque mare et décroche des feuilles de la canopée.
 * Tout retombe en trois secondes, et rien n'est gardé : la peur est une
 * date, et chaque bête lit l'heure.
 */
class VueFaune(context: Context, private val route: VueVoyage) : View(context) {

    private val d = resources.displayMetrics.density
    private val etapes = Voyage.ETAPES

    /** Le haut et la hauteur de ce qu'on voit, posés par le fragment. */
    var fenetre = 0
    var hauteurFenetre = 0

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val depart = SystemClock.uptimeMillis()
    private var anime = false

    private val plume = Color.parseColor("#FBFAF6")
    private val plumeOmbre = Color.parseColor("#D9D6CC")
    private val pelage = Color.parseColor("#8A6240")
    private val pelageClair = Color.parseColor("#A9825A")
    private val ombre = Color.parseColor("#22000000")
    private val ride = Color.parseColor("#80FFFFFF")
    private val feuilleVerte = Color.parseColor("#8FB375")
    private val feuilleSeche = Color.parseColor("#C8A96B")
    private val lueur = Color.parseColor("#FFF3C4")
    private val feuilleMorte = Color.parseColor("#A9772F")
    private val feuilleHaute = Color.parseColor("#C98A33")
    private val nervure = Color.parseColor("#2F6A3B")
    private val fregateEncre = Color.parseColor("#3A4A52")

    private val volants = Volants(d)

    /**
     * La nuit, les bêtes du jour dorment : le colibri, la libellule, l'agouti,
     * l'aigrette et la frégate laissent la place aux lucioles, à la lune sur
     * l'eau et au phare de la Désirade.
     */
    internal var nuit = false
        set(valeur) { if (field != valeur) { field = valeur; invalidate() } }

    private val battement = Runnable { invalidate(); programmer() }

    private companion object {
        /** Le seuil des cartes du carnet, sans la pesanteur : voir `CarteOrnee`. */
        const val SEUIL_SECOUSSE = 12f
    }

    /**
     * Les étapes dont la carte cachée attend encore, et ce qu'on fait quand
     * un doigt soulève le tas de feuilles. Voir [Secret].
     */
    var caches: Set<Int> = emptySet()
    var insiste = false
    var surTrouvaille: ((Int) -> Unit)? = null

    /** Quand le dernier coup a été donné, et sa force : toute la peur tient là. */
    private var instantSecousse = 0L
    private var forceSecousse = 0f
    private var capteurs: android.hardware.SensorManager? = null

    /**
     * Le geste des cartes, repris tel quel : l'accélération **linéaire**,
     * sans la pesanteur, qu'un téléphone posé ne donne jamais.
     */
    private val ecoute = object : android.hardware.SensorEventListener {
        override fun onSensorChanged(e: android.hardware.SensorEvent) {
            val v = e.values
            val m = kotlin.math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
            if (m < SEUIL_SECOUSSE) return
            secouer(((m - SEUIL_SECOUSSE) / 20f).coerceIn(0.3f, 1f))
        }

        override fun onAccuracyChanged(capteur: android.hardware.Sensor?, precision: Int) = Unit
    }

    /**
     * Un coup, de 0,3 à 1 : la forêt s'affole. Le repos de cent vingt
     * millisecondes est celui des cartes, pour qu'une secousse un peu longue
     * ne compte pas dix fois.
     */
    internal fun secouer(force: Float) {
        val maintenant = SystemClock.uptimeMillis()
        if (maintenant - instantSecousse < 120L) return
        instantSecousse = maintenant
        forceSecousse = force.coerceIn(0f, 1f)
        invalidate()
    }

    /**
     * Ce qu'il reste de la peur, de 1 au coup à 0 trois secondes après.
     * Elle décroît vite au début, comme une bête qui part puis se calme.
     */
    internal fun peur(): Float {
        if (instantSecousse == 0L) return 0f
        val age = (SystemClock.uptimeMillis() - instantSecousse) / 3000f
        if (age >= 1f) return 0f
        val reste = 1f - age
        return reste * reste * forceSecousse
    }

    private fun armer() {
        if (capteurs != null) return
        if (com.example.kreyolkeyboard.carnet.Pochette.animationsReduites(context)) return
        val m = context.getSystemService(Context.SENSOR_SERVICE)
            as? android.hardware.SensorManager ?: return
        val capteur = m.getDefaultSensor(android.hardware.Sensor.TYPE_LINEAR_ACCELERATION) ?: return
        m.registerListener(ecoute, capteur, android.hardware.SensorManager.SENSOR_DELAY_GAME)
        capteurs = m
    }

    private fun desarmer() {
        capteurs?.unregisterListener(ecoute)
        capteurs = null
    }

    /** Vingt images par seconde : des bêtes lentes, et trois fois moins de travail. */
    private fun programmer() {
        if (anime) postOnAnimationDelayed(battement, 50L)
    }

    /**
     * Met la forêt en marche. Si le téléphone a coupé les animations, les
     * bêtes restent où elles sont : elles se dessinent, elles ne bougent pas,
     * et aucun capteur n'est armé.
     */
    fun demarrer() {
        if (anime) return
        if (com.example.kreyolkeyboard.carnet.Pochette.animationsReduites(context)) return
        anime = true
        armer()
        programmer()
    }

    fun arreter() {
        anime = false
        removeCallbacks(battement)
        desarmer()
    }

    /**
     * L'incrustation ne prend un toucher **que** sur un tas de feuilles : au
     * moindre débordement, plus aucun jalon ne s'ouvrirait sous elle.
     */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return false
        val main = surTrouvaille ?: return false
        for (numero in caches) {
            val i = numero - 1
            if (i < 0 || i >= etapes.size) continue
            val c = positionTas(i)
            if (kotlin.math.hypot(event.x - c[0], event.y - c[1]) > 24f * d) continue
            main(numero)
            return true
        }
        return false
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (anime) { armer(); programmer() }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(battement)
        desarmer()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), route.measuredHeight)
    }

    override fun onDraw(canvas: Canvas) {
        val t = (SystemClock.uptimeMillis() - depart) / 1000f
        val f = peur()
        val haut = fenetre - route.pas
        val bas = fenetre + (if (hauteurFenetre > 0) hauteurFenetre else height) + route.pas
        for (i in etapes.indices) {
            val y = route.centreY(i)
            if (y < haut || y > bas) continue
            if (nuit) laNuit(canvas, i, t, f) else leJour(canvas, i, t, f)
            // Rien ne tombe d'une canopée qu'il n'y a pas.
            if (f > 0f && route.terrain(i) != VueVoyage.Terrain.MANGROVE) {
                feuillesTombees(canvas, i, f)
            }
            if ((i + 1) in caches) tasDeFeuilles(canvas, i, t, f)
        }
    }

    /**
     * Chaque bête chez elle : le colibri visite les balisiers de la forêt,
     * l'agouti court sous le couvert, la libellule tient les mares et les
     * terres ouvertes, et sur l'eau de la mangrove il y a l'aigrette et les
     * rides.
     */
    private fun leJour(canvas: Canvas, i: Int, t: Float, f: Float) {
        when (route.terrain(i)) {
            // Au large, la frégate : elle tourne sur les thermiques en
            // dérivant, plane, et ne donne que de loin en loin deux
            // battements lents. C'est sa manière de voler, et la seule.
            VueVoyage.Terrain.MER, VueVoyage.Terrain.PLAGE -> fregate(canvas, i, t, f)
            VueVoyage.Terrain.MANGROVE -> when (route.espece(i)) {
                0, 1, 2 -> gardeBoeufs(canvas, i, t, f)
                else -> {
                    ridesDuLagon(canvas, i, t, f)
                    libellule(canvas, i, t, f)
                }
            }
            VueVoyage.Terrain.FORET, VueVoyage.Terrain.MONTAGNE -> when {
                route.aUnColibri(i) -> colibri(canvas, i, t, f)
                // Le sommet de la Soufrière reste nu.
                i + 1 >= 27 -> Unit
                route.espece(i) == 2 -> agouti(canvas, i, t, f)
                route.espece(i) == 3 && (i % 5 == 3 || i % 4 == 1) -> gardeBoeufs(canvas, i, t, f)
                else -> libellule(canvas, i, t, f)
            }
            // Rien au-dessus des tombes : leur damier avale la libellule.
            VueVoyage.Terrain.PLAINE -> Unit
            else -> if (route.espece(i) == 2) agouti(canvas, i, t, f) else libellule(canvas, i, t, f)
        }
        if (route.terrain(i) == VueVoyage.Terrain.FORET) rondsDeLaMare(canvas, i, t, f)
    }

    /** Ce qui veille : les lucioles à terre, la lune sur l'eau, le phare. */
    private fun laNuit(canvas: Canvas, i: Int, t: Float, f: Float) {
        when (route.terrain(i)) {
            VueVoyage.Terrain.MER -> {
                clapotis(canvas, i, t, 0f, 1f)
                if (i + 1 == 31) phare(canvas, i, t)
            }
            // La mer tient le bord gauche des plages, et le droit de la ville.
            VueVoyage.Terrain.PLAGE -> clapotis(canvas, i, t, 0f, 0.24f)
            VueVoyage.Terrain.VILLE -> clapotis(canvas, i, t, 0.82f, 1f)
            VueVoyage.Terrain.MANGROVE -> {
                clapotis(canvas, i, t, 0f, 1f)
                lucioles(canvas, i, t, f, 4)
            }
            VueVoyage.Terrain.MORNE_SEC, VueVoyage.Terrain.PLAINE -> lucioles(canvas, i, t, f, 4)
            VueVoyage.Terrain.MONTAGNE -> if (i + 1 < 27) lucioles(canvas, i, t, f, 6)
            VueVoyage.Terrain.FORET -> {
                rondsDeLaMare(canvas, i, t, f)
                lucioles(canvas, i, t, f, 8)
            }
        }
    }

    /**
     * Le colibri : il tient en l'air devant une fleur, le bec dedans, repart
     * d'un trait vers une autre, et recommence.
     */
    private fun colibri(canvas: Canvas, i: Int, t: Float, f: Float) {
        // Trois balisiers, peints par la route, visités à tour de rôle en six
        // secondes.
        val cycle = 6f
        val u = ((t + route.alea(i, 303) * cycle) % cycle) / cycle
        val fleur = (u * 3f).toInt().coerceAtMost(2)
        val dans = (u * 3f) - fleur
        val a = route.posteColibri(i, fleur)
        val b = route.posteColibri(i, (fleur + 1) % 3)
        // Le trajet prend le dernier quart du temps, le reste est du
        // sur-place : il boit d'abord, il part ensuite.
        val av = ((dans - 0.75f) / 0.25f).coerceIn(0f, 1f)
        val lisse = av * av * (3f - 2f * av)
        // Il se place du côté du bord, tourné vers la route : l'inverse le
        // posait sur le sentier et sur les noms de lieux.
        val sens = if (a[0] > width / 2f) -1f else 1f
        // Au coup sec il lâche sa fleur et file vers le couvert, puis
        // revient : il ne disparaît pas, c'est le seul oiseau qui sache
        // reculer et tenir en l'air.
        val fuite = f * 70f * d
        val x = a[0] + (b[0] - a[0]) * lisse + sin(t * 9f) * 0.8f * d - sens * fuite
        val y = a[1] + (b[1] - a[1]) * lisse + cos(t * 11f) * 0.8f * d - 5f * d - fuite * 0.35f
        volants.colibri(canvas, x, y, sens, t)
    }

    /**
     * La libellule : elle file droit, s'arrête net, tourne sur place et
     * repart. Quatre postes autour de la mare quand il y en a une, du côté
     * que le sentier laisse libre sinon.
     */
    private fun libellule(canvas: Canvas, i: Int, t: Float, f: Float) {
        if (route.sousUnPanneau(i)) return
        val cycle = 9f
        val u = ((t + route.alea(i, 303) * cycle) % cycle) / cycle * 4f
        val k = u.toInt().coerceAtMost(3)
        val dans = u - k
        val avant = posteLibellule(i, k + 3)
        val ici = posteLibellule(i, k)
        val apres = posteLibellule(i, k + 1)
        val arrivee = Volants.angle(ici[0] - avant[0], ici[1] - avant[1])
        val depart = Volants.angle(apres[0] - ici[0], apres[1] - ici[1])
        val av = ((dans - 0.78f) / 0.22f).coerceIn(0f, 1f)
        val lisse = av * av * (3f - 2f * av)
        val angle = Volants.tourner(arrivee, depart, ((dans - 0.5f) / 0.25f).coerceIn(0f, 1f))
        val fuite = f * 60f * d
        val x = ici[0] + (apres[0] - ici[0]) * lisse + sin(t * 5f) * 0.6f * d +
            (if (ici[0] > width / 2f) fuite else -fuite)
        val y = ici[1] + (apres[1] - ici[1]) * lisse + cos(t * 4f) * 0.6f * d - fuite * 0.4f
        volants.libellule(canvas, x, y, angle, t)
    }

    private fun posteLibellule(i: Int, k: Int): FloatArray {
        val n = k % 4
        val mare = if (route.terrain(i) == VueVoyage.Terrain.FORET) route.centreMare(i) else null
        val c = mare ?: route.posteColibri(i, 0)
        val a = (n + route.alea(i, 1900 + n) * 0.6f) * 1.5708f
        return floatArrayOf(
            (c[0] + cos(a) * 34f * d).coerceIn(20f * d, width - 20f * d),
            // Jamais plus haut que l'étiquette du lieu suivant.
            maxOf(c[1], route.centreY(i) - route.pas * 0.36f) + sin(a) * 22f * d
        )
    }

    /** Les lucioles d'une étape : chacune erre dans son coin et pulse à son heure. */
    private fun lucioles(canvas: Canvas, i: Int, t: Float, f: Float, combien: Int) {
        for (k in 0 until combien) {
            val g = route.alea(i, 1920 + k)
            val x = width * (0.05f + 0.9f * route.alea(i, 1930 + k)) + Volants.errance(t, g) * 16f * d
            val y = route.centreY(i) - route.pas * route.alea(i, 1940 + k) +
                Volants.errance(t * 0.8f, g + 0.37f) * 12f * d - f * 22f * d
            // De trois à cinq secondes d'un éclat à l'autre ; la secousse
            // les allume toutes.
            val periode = 3f + 2f * route.alea(i, 1950 + k)
            val eclat = Volants.pulsation(((t / periode) + g) % 1f)
            volants.luciole(canvas, x, y, kotlin.math.max(eclat, f))
        }
    }

    /**
     * La lune sur l'eau : de courts traits clairs qui s'allument et
     * s'éteignent sur place, entre les parts [de] et [a] de la largeur.
     */
    private fun clapotis(canvas: Canvas, i: Int, t: Float, de: Float, a: Float) {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 1.5f * d
        p.color = Nuit.lune
        for (k in 0 until if (a - de > 0.5f) 9 else 4) {
            val vif = sin(t * (0.9f + route.alea(i, 1960 + k)) + k * 2.1f)
            if (vif <= 0f) continue
            val x = width * (de + (a - de) * route.alea(i, 1970 + k))
            val y = route.centreY(i) - route.pas * route.alea(i, 1980 + k)
            val l = (3f + 5f * route.alea(i, 1990 + k)) * d
            p.alpha = (vif * 170).toInt()
            canvas.drawLine(x - l, y, x + l, y, p)
        }
        p.alpha = 255
        p.strokeCap = Paint.Cap.BUTT
        p.style = Paint.Style.FILL
    }

    /** Le faisceau du phare, qui fait un tour en huit secondes. */
    private fun phare(canvas: Canvas, i: Int, t: Float) {
        val x = route.xRepere(i)
        val y = route.centreY(i) - 12f * d
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(t * 45f % 360f)
        p.style = Paint.Style.FILL
        p.color = Nuit.lampe
        for (k in 1..3) {
            p.alpha = 34
            faisceau.rewind()
            faisceau.moveTo(0f, 0f)
            faisceau.lineTo(k * 28f * d, -k * 6f * d)
            faisceau.lineTo(k * 28f * d, k * 6f * d)
            faisceau.close()
            canvas.drawPath(faisceau, p)
        }
        canvas.restore()
        p.alpha = 255
        canvas.drawCircle(x, y, 2.6f * d, p)
    }

    private val faisceau = Path()

    /**
     * L'agouti : il sort du couvert, traverse le sentier à petits bonds et
     * rentre de l'autre côté. Dix secondes de forêt pour quatre de traversée.
     */
    private fun agouti(canvas: Canvas, i: Int, t: Float, f: Float) {
        val cycle = 14f
        val u = ((t + route.alea(i, 330) * cycle) % cycle)
        if (u > 5f) return
        // Secoué, il court : la traversée se fait au double, et la peur le
        // pousse d'un coup vers le couvert.
        val av = (u / 5f + f * 0.5f).coerceAtMost(1f)
        // Perpendiculairement au sentier, et sur le sentier : une bête qui
        // traverse coupe le chemin, elle ne le longe pas.
        val s = route.pointSentier(i, 0.3f + route.alea(i, 331) * 0.4f)
        val sens = if (route.alea(i, 332) > 0.5f) 1f else -1f
        val nx = s[3] * sens
        val ny = -s[2] * sens
        val x = s[0] - nx * 52f * d + nx * 104f * d * av
        val y = s[1] - ny * 52f * d + ny * 104f * d * av
        // Les bonds : le corps monte et descend trois fois dans la traversée.
        val bond = kotlin.math.abs(sin(av * 9f)) * 1.6f * d
        val fondu = (kotlin.math.min(av, 1f - av) * 6f).coerceIn(0f, 1f)

        p.style = Paint.Style.FILL
        p.alpha = 255
        p.color = ombre
        p.alpha = (34 * fondu).toInt()
        canvas.drawOval(x - 7f * d, y + 3f * d, x + 7f * d, y + 6.5f * d, p)
        p.color = pelage
        p.alpha = (255 * fondu).toInt()
        canvas.drawOval(x - 7f * d, y - 4f * d - bond, x + 7f * d, y + 3f * d - bond, p)
        p.color = pelageClair
        canvas.drawCircle(x + sens * 7f * d, y - 2.6f * d - bond, 2.8f * d, p)
        p.alpha = 255
    }

    /**
     * Le garde-bœufs : blanc, il traverse la fenêtre au-dessus de l'eau à
     * coups d'ailes lents et continus. Il ne plane pas : seule la frégate le
     * fait, et elle est de la mer.
     */
    private fun gardeBoeufs(canvas: Canvas, i: Int, t: Float, f: Float) {
        val cycle = 16f
        val u = ((t + route.alea(i, 340) * cycle) % cycle) / cycle
        if (u > 0.62f) return
        // Levé par la secousse : il accélère et prend de la hauteur, sans
        // jamais planer, comme bat l'aigrette.
        val av = (u / 0.62f + f * 0.35f).coerceAtMost(1f)
        val sens = if (route.alea(i, 341) > 0.5f) 1f else -1f
        val x = if (sens > 0) -20f * d + (width + 40f * d) * av
        else width + 20f * d - (width + 40f * d) * av
        val y = route.centreY(i) - route.pas * (0.35f + route.alea(i, 342) * 0.25f) +
            sin(av * 3.2f) * 9f * d
        val battue = sin(t * (4.4f + f * 5f) + route.alea(i, 343) * 6f)

        p.style = Paint.Style.FILL
        p.color = ombre
        p.alpha = 26
        canvas.drawOval(x - 8f * d, y + 11f * d, x + 8f * d, y + 15f * d, p)
        p.alpha = 255
        // Le corps, puis les deux ailes, ouvertes ou relevées.
        p.color = plume
        canvas.drawOval(x - 5f * d, y - 2.4f * d, x + 5f * d, y + 2.4f * d, p)
        val aile = Path()
        for (c in intArrayOf(-1, 1)) {
            aile.reset()
            aile.moveTo(x, y - 1f * d)
            aile.quadTo(
                x + c * 7f * d, y - 3f * d + battue * 5f * d,
                x + c * 13f * d, y + 1f * d + battue * 8f * d
            )
            aile.quadTo(x + c * 7f * d, y + 2.4f * d + battue * 3f * d, x, y + 1.4f * d)
            aile.close()
            p.color = if (battue > 0) plumeOmbre else plume
            canvas.drawPath(aile, p)
        }
        p.color = plume
        canvas.drawCircle(x + sens * 5.4f * d, y - 1.4f * d, 2f * d, p)
    }

    /**
     * Une frégate au large : un V arrondi qui dérive et tourne lentement.
     *
     * Elle ne bat des ailes que deux fois de temps en temps, et plane le
     * reste du temps ; à la secousse, elle prend de la hauteur et s'éloigne.
     */
    private fun fregate(canvas: Canvas, i: Int, t: Float, f: Float) {
        // Une par étape : à deux, le ciel se remplissait de V.
        for (k in 0 until 1) {
            val lent = t * 0.07f + route.alea(i, 860 + k)
            val a = lent * 6.2832f
            val rx = width * 0.3f
            val cx = width * (0.2f + route.alea(i, 870 + k) * 0.6f) + cos(a) * rx * 0.5f
            val cy = route.centreY(i) - route.pas * (0.2f + route.alea(i, 880 + k) * 0.6f) +
                sin(a) * 18f * d - f * 30f * d
            // Deux battements lents, puis le plané : le cycle est long.
            val phase = ((t * 0.5f + route.alea(i, 890 + k) * 3f) % 6f)
            val bat = if (phase < 1.2f) sin(phase * 5.2f) * 0.33f else 0f
            val env = (9f + route.alea(i, 895 + k) * 4f) * d
            p.style = Paint.Style.FILL
            p.color = fregateEncre
            p.alpha = 180
            val aile = Path().apply {
                moveTo(cx, cy)
                quadTo(cx - env * 0.6f, cy - env * (0.5f + bat), cx - env, cy - env * (0.1f - bat))
                quadTo(cx - env * 0.55f, cy - env * (0.12f + bat * 0.6f), cx, cy + env * 0.14f)
                quadTo(cx + env * 0.55f, cy - env * (0.12f + bat * 0.6f), cx + env, cy - env * (0.1f - bat))
                quadTo(cx + env * 0.6f, cy - env * (0.5f + bat), cx, cy)
                close()
            }
            canvas.drawPath(aile, p)
            p.alpha = 255
        }
    }

    /**
     * Les rides du lagon : de longs traits qui glissent et s'effacent, là où
     * la mangrove n'a ni mare ni rivière.
     */
    private fun ridesDuLagon(canvas: Canvas, i: Int, t: Float, f: Float) {
        p.style = Paint.Style.STROKE
        p.color = ride
        for (k in 0 until 4) {
            val u = ((t * 0.12f + route.alea(i, 820 + k)) % 1f)
            val x = width * route.alea(i, 830 + k) + u * 26f * d
            val y = route.centreY(i) - route.pas * route.alea(i, 840 + k)
            p.strokeWidth = (1.4f + f * 1.6f) * d
            p.alpha = ((1f - kotlin.math.abs(u - 0.5f) * 2f) * 150).toInt().coerceIn(0, 255)
            val l = (12f + route.alea(i, 850 + k) * 18f) * d
            canvas.drawLine(x - l, y, x + l, y + 1.5f * d, p)
        }
        p.alpha = 255
        p.style = Paint.Style.FILL
    }

    /**
     * Le centre du tas de feuilles de l'étape : au bord du sentier, à
     * mi-chemin entre deux jalons, du côté que l'empreinte décide.
     *
     * La même formule sert au dessin et au toucher : une cible dessinée d'un
     * côté et touchée de l'autre est le défaut qu'on ne voit jamais sur une
     * planche.
     */
    internal fun positionTas(i: Int): FloatArray {
        val sur = route.pointSentier(i, 0.46f)
        val cote = if (route.alea(i, 460) > 0.5f) 1f else -1f
        // En mer il n'y a pas de bord de sentier : le tas est posé sur le
        // sable de l'île du jalon, et non flottant sur l'eau.
        if (route.terrain(i) == VueVoyage.Terrain.MER) {
            val r = route.rayonIle(i)
            return floatArrayOf(
                route.centreX(i) + cote * r * 0.62f,
                route.centreY(i) + r * 0.5f
            )
        }
        // Assez loin du sentier pour que le tas se détache de la terre
        // battue, qui est de la même famille de couleurs que les feuilles.
        // Sur l'eau, il n'y a pas de bord : les feuilles sont tombées sur
        // les planches du ponton.
        val ecart = if (route.terrain(i) == VueVoyage.Terrain.MANGROVE) 13f else 36f
        return floatArrayOf(sur[0] + cote * ecart * d, sur[1])
    }

    /**
     * Un petit tas de feuilles mortes au bord du sentier, qui respire.
     *
     * C'est le seul endroit de la carte où quelque chose bouge sans être une
     * bête : une feuille se soulève et retombe toutes les quelques secondes.
     * Après trois visites sans rien trouver, il luit doucement ([Secret]) ;
     * à la secousse, il s'ouvre un peu plus.
     */
    private fun tasDeFeuilles(canvas: Canvas, i: Int, t: Float, f: Float) {
        val c = positionTas(i)
        // Au repos la feuille du dessus respire ; quand le tas insiste, elle
        // bat plus vite et monte plus haut. Sur du papier pâle, un
        // mouvement se voit mieux qu'une lueur.
        val cadence = if (insiste) 2.1f else 0.9f
        val souffle = (sin(t * cadence + route.alea(i, 470) * 6f) * 0.5f + 0.5f)
        p.style = Paint.Style.FILL
        if (insiste) {
            // Le filet, deuxième signe : un halo chaud, lent, jamais un
            // clignotement.
            p.color = lueur
            p.alpha = (40 + 60 * souffle).toInt()
            canvas.drawCircle(c[0], c[1], 24f * d, p)
            p.alpha = 255
        }
        p.color = ombre
        canvas.drawOval(c[0] - 16f * d, c[1] - 3f * d, c[0] + 16f * d, c[1] + 9f * d, p)
        for (k in 0 until 7) {
            val a = route.alea(i, 480 + k)
            val b = route.alea(i, 490 + k)
            // La feuille du dessus se soulève ; les autres tiennent le tas.
            val leve = if (k == 6) (souffle * (if (insiste) 7f else 3.4f) + f * 9f) * d
            else f * 1.6f * d * b
            val x = c[0] + (a - 0.5f) * 24f * d
            val y = c[1] + (b - 0.5f) * 10f * d - leve
            val r = (4.6f + a * 2.8f) * d
            p.color = when {
                k == 6 -> feuilleHaute
                b > 0.5f -> feuilleMorte
                else -> feuilleSeche
            }
            canvas.save()
            canvas.rotate(a * 360f + leve * 2.5f, x, y)
            canvas.drawOval(x - r, y - r * 0.56f, x + r, y + r * 0.56f, p)
            // La nervure dit « feuille » là où un ovale nu dit « caillou ».
            p.color = nervure
            canvas.drawRect(x - r * 0.8f, y - 0.5f * d, x + r * 0.8f, y + 0.5f * d, p)
            canvas.restore()
        }
    }

    /**
     * Les feuilles décrochées par la secousse : elles tombent de la canopée
     * sur le sentier, en tournant un peu, et se posent.
     *
     * Rien n'est gardé d'une image à l'autre : leur départ, leur dérive et
     * leur vitesse viennent de l'empreinte de l'étape, et leur chute se lit
     * dans ce qu'il reste de la peur.
     */
    private fun feuillesTombees(canvas: Canvas, i: Int, f: Float) {
        val avance = 1f - kotlin.math.sqrt(f)
        p.style = Paint.Style.FILL
        for (k in 0 until 5) {
            val depart = route.alea(i, 370 + k) * 0.3f
            if (avance < depart) continue
            val u = ((avance - depart) / (1f - depart)).coerceIn(0f, 1f)
            val x = route.centreX(i) + (route.alea(i, 380 + k) - 0.5f) * width * 0.6f +
                sin(u * 6f + k) * 7f * d
            val y0 = route.centreY(i) - route.pas * (0.1f + route.alea(i, 390 + k) * 0.7f)
            val y = y0 + u * 46f * d
            val r = (2.6f + route.alea(i, 400 + k) * 1.8f) * d
            p.color = if (route.alea(i, 410 + k) > 0.5f) feuilleSeche else feuilleVerte
            p.alpha = ((1f - u) * 220).toInt().coerceIn(0, 255)
            canvas.save()
            canvas.rotate(u * 260f + k * 40f, x, y)
            canvas.drawOval(x - r, y - r * 0.55f, x + r, y + r * 0.55f, p)
            canvas.restore()
        }
        p.alpha = 255
    }

    /** Les ronds d'une mare : une goutte, trois anneaux qui s'ouvrent et s'effacent. */
    private fun rondsDeLaMare(canvas: Canvas, i: Int, t: Float, f: Float) {
        if (route.sousUnPanneau(i)) return
        val m = route.centreMare(i) ?: return
        val cycle = 5f
        p.style = Paint.Style.STROKE
        // La secousse remue toute la mare : un anneau large part du bord et
        // se referme, par-dessus les ronds du repos.
        if (f > 0f) {
            val r = m[2] * (0.25f + 0.8f * (1f - f))
            p.strokeWidth = 2.4f * f * d
            p.color = ride
            p.alpha = (200 * f).toInt()
            canvas.drawOval(m[0] - r, m[1] - r * 0.7f, m[0] + r, m[1] + r * 0.7f, p)
            p.alpha = 255
        }
        for (k in 0 until 3) {
            val u = ((t + route.alea(i, 350 + k) * cycle + k * 1.4f) % cycle) / cycle
            val r = m[2] * (0.1f + 0.75f * u)
            p.strokeWidth = (1.6f - u) * d
            p.color = ride
            p.alpha = ((1f - u) * 150).toInt()
            canvas.drawOval(m[0] - r, m[1] - r * 0.7f, m[0] + r, m[1] + r * 0.7f, p)
        }
        p.alpha = 255
    }
}
