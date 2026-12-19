package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Les sons du carnet et des jeux, tous synthétisés. Idée 22 de
 * `IDEES-A-EXPLORER.md`, portée de LuxKeyb 46.1.0 et 46.2.0 : une carte rare
 * s'entend avant de se voir, une révision réussie fait deux notes qui
 * montent, une lettre posée fait un tic.
 *
 * Le carillon d'une très rare : quatre notes de clochette montantes (mi, sol
 * dièse, si, mi : un accord majeur), moins d'une seconde, à faible volume.
 * Synthétisé ici plutôt que lu dans un fichier : l'appli n'a aucun son, et
 * quelques lignes de calcul valent mieux qu'un enregistrement dont il
 * faudrait vérifier la licence.
 *
 * **Muet dès que le téléphone l'est** : en silencieux ou en vibreur, rien.
 * Un son qui part dans un bus ou une salle de classe gâcherait la carte
 * qu'il devait fêter.
 *
 * **La porte de l'Adventskalenner n'est pas portée** : il n'y a pas de
 * calendrier de décembre ici (idée 33, ouverte). Les sons du sachet
 * ([grainDechirure], [rabat], [eclats]) le sont, eux : la pochette les
 * emploiera quand les idées 23 et 24 arriveront, et ils ne coûtent rien
 * d'ici là.
 *
 * Rien ici n'imite un feu d'artifice : ce sont du papier, du métal et de
 * l'air. Voir la règle du propriétaire, rappelée dans `CLAUDE.md`.
 */
object Carillon {

    private const val FREQUENCE = 44_100

    /** Le volume de crête, sur 1 : discret, en dessous des sons du système. */
    private const val VOLUME = 0.22f

    /**
     * La compression de sortie, appliquée juste avant de jouer.
     *
     * **Mesuré le 2026-12-19, après que le propriétaire ait signalé ne rien
     * entendre** sur l'A21s, le téléphone hors silencieux et le volume média
     * à 12 sur 15 : il sentait les vibrations, pas les sons. Les crêtes des
     * vingt et un échantillons livrés allaient de 3,4 % à 24 % de la pleine
     * échelle, et le retournement d'une carte, le geste le plus fréquent,
     * sortait à **0,7 % en RMS, soit -43 dBFS**. Un son d'interface se situe
     * vers -20 dBFS : nous étions vingt décibels trop bas. Les constantes
     * venaient de LuxKeyb et n'avaient jamais été écoutées ici.
     *
     * Un gain plat ne pouvait pas réparer ça : 17 dB séparent le plus discret
     * du plus fort, donc le facteur qu'il faut au premier fait saturer le
     * second. La sortie passe donc par une **courbe de puissance**, qui
     * remonte les faibles plus que les forts :
     *
     *     crête' = (crête ^ [EXPOSANT]) × k,  k tel que 0,24 → [PLAFOND]
     *
     * Elle est **strictement croissante**, donc toute la hiérarchie des
     * volumes est conservée au centime près : la lettre reste le son le plus
     * discret, « pas su » reste sous « je savais », et la série reste
     * au-dessus du carillon. `CarillonTest` le revérifie des deux côtés de la
     * courbe.
     */
    private const val EXPOSANT = 0.6
    private const val PLAFOND = 0.75f

    /**
     * Le signal tel qu'il sort du haut-parleur : voir [EXPOSANT].
     *
     * Public parce que la planche d'écoute (`-Pplanche`) doit écrire ce
     * qu'on entendra, pas ce qu'on calcule. Un échantillon vide ou déjà muet
     * ressort inchangé.
     */
    fun amplifier(pcm: ShortArray): ShortArray {
        val crete = pcm.maxOfOrNull { kotlin.math.abs(it.toInt()) } ?: 0
        if (crete == 0) return pcm
        val p = crete / 32767f
        val k = PLAFOND / Math.pow(0.24, EXPOSANT).toFloat()
        val voulu = (Math.pow(p.toDouble(), EXPOSANT).toFloat() * k).coerceAtMost(0.95f)
        val gain = voulu / p
        if (gain <= 1f) return pcm
        return ShortArray(pcm.size) { i ->
            (pcm[i] * gain).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private val NOTES = floatArrayOf(1318.5f, 1661.2f, 1975.5f, 2637.0f)
    private const val ECART_MS = 95
    private const val DUREE_MS = 950

    /**
     * Le téléphone peut-il jouer un son ? Ni silencieux, ni volume média à
     * zéro.
     *
     * **Le mode vibreur ne coupe plus les sons des cartes depuis le
     * 2026-12-19**, sur décision du propriétaire. La sonnerie gouverne les
     * appels et les notifications, c'est-à-dire ce que le téléphone décide
     * de vous imposer ; un carillon de carte répond à un geste que vous
     * venez de faire, et relève du volume **média**, qui a son propre
     * réglage et reste lu ici. Beaucoup de gens vivent en vibreur en
     * permanence : la règle d'avant leur retirait tout ce travail sans
     * qu'ils l'aient jamais demandé.
     *
     * Le silencieux reste respecté sans discussion : il veut dire « pas un
     * bruit », et c'est aussi une demande explicite, pas un état par défaut.
     * Et l'interrupteur « Sons des cartes » reste au-dessus de tout : qui ne
     * veut pas de sons le coupe là, une fois.
     */
    fun permis(context: Context): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return audio.ringerMode != AudioManager.RINGER_MODE_SILENT &&
            audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0
    }

    /**
     * Les échantillons du carillon, en 16 bits mono. Public pour les tests,
     * qui l'écoutent sans haut-parleur.
     */
    fun echantillons(): ShortArray {
        val n = FREQUENCE * DUREE_MS / 1000
        val sortie = FloatArray(n)
        NOTES.forEachIndexed { i, f ->
            val debut = FREQUENCE * ECART_MS * i / 1000
            for (k in debut until n) {
                val t = (k - debut).toFloat() / FREQUENCE
                // Une clochette : la fondamentale, un partiel inharmonique
                // plus bref, une attaque de 4 ms pour ne pas claquer.
                val attaque = (t / 0.004f).coerceAtMost(1f)
                val corps = sin(2 * PI * f * t).toFloat() * exp(-t * 5.5f) +
                    0.35f * sin(2 * PI * f * 2.76f * t).toFloat() * exp(-t * 11f)
                sortie[k] += attaque * corps * (if (i == NOTES.lastIndex) 1f else 0.8f)
            }
        }
        val crete = sortie.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6f)
        val gain = VOLUME / crete
        // Un fondu de sortie sur les 60 dernières millisecondes.
        val fondu = FREQUENCE * 60 / 1000
        return ShortArray(n) { k ->
            val fin = ((n - k).toFloat() / fondu).coerceAtMost(1f)
            (sortie[k] * gain * fin * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /**
     * Une échelle de sons par palier : idée 24 de `IDEES-A-EXPLORER.md`,
     * d'après la piste son de l'ouverture d'un paquet de Kyara (analysée, pas
     * reprise). Plus la carte est rare, plus le son est haut, long et fort, et
     * Kyara n'utilise que des intervalles simples : on en garde le principe,
     * jamais l'enregistrement.
     *
     * - commun : une seule note (do 5), brève et faible ;
     * - peu commun : deux notes à la quinte (ré 5 et la 5) ;
     * - rare : une étincelle aiguë, puis une quinte plus haute (sol 5 et ré 6)
     *   qui résonne ;
     * - très rare : le carillon, l'accord majeur montant de [NOTES].
     */
    fun echantillons(rarete: Rarete): ShortArray = when (rarete) {
        Rarete.COMMUN -> synthetiser(listOf(Note(523.25f, 0, 1f)), dureeMs = 220, volume = 0.07f, amorti = 14f)
        Rarete.PEU_COMMUN -> synthetiser(
            listOf(Note(587.33f, 0, 1f), Note(880f, 0, 0.8f)), dureeMs = 360, volume = 0.11f, amorti = 9f
        )
        Rarete.RARE -> synthetiser(
            // L'étincelle : trois notes très aiguës, très brèves, puis la quinte.
            listOf(
                Note(3135.96f, 0, 0.35f, amorti = 40f), Note(3951.07f, 35, 0.35f, amorti = 40f),
                Note(4698.63f, 70, 0.3f, amorti = 40f),
                Note(783.99f, 130, 1f), Note(1174.66f, 130, 0.8f)
            ),
            dureeMs = 950, volume = 0.17f, amorti = 4.5f
        )
        Rarete.TRES_RARE -> echantillons()
    }

    /** Une note de clochette : sa fréquence, son départ, sa force, et son amorti propre. */
    private class Note(val frequence: Float, val departMs: Int, val force: Float, val amorti: Float? = null)

    private fun synthetiser(notes: List<Note>, dureeMs: Int, volume: Float, amorti: Float): ShortArray {
        val n = FREQUENCE * dureeMs / 1000
        val sortie = FloatArray(n)
        for (note in notes) {
            val debut = FREQUENCE * note.departMs / 1000
            val a = note.amorti ?: amorti
            for (k in debut until n) {
                val t = (k - debut).toFloat() / FREQUENCE
                val attaque = (t / 0.004f).coerceAtMost(1f)
                val corps = sin(2 * PI * note.frequence * t).toFloat() * exp(-t * a) +
                    0.3f * sin(2 * PI * note.frequence * 2.76f * t).toFloat() * exp(-t * a * 2f)
                sortie[k] += attaque * corps * note.force
            }
        }
        return normaliser(sortie, volume)
    }

    /**
     * Un bruit filtré, la matière « film » de l'habillage sonore : tout ce
     * qu'on froisse, déchire ou fait glisser en sort. Un passe-bande à deux
     * pôles sur du bruit blanc, dont le centre peut glisser de [centreDebut]
     * à [centreFin] pendant le son : un balayage vers l'aigu s'entend comme
     * une matière qui se tend, vers le grave comme une matière qui retombe.
     *
     * [graine] fixe le bruit : un son tiré au hasard à chaque fois sonne
     * différemment d'une fois sur l'autre, ce qu'on entend tout de suite
     * comme un défaut sur un geste répété. Seuls les éclats en changent, et
     * c'est voulu.
     */
    private fun bruit(
        dureeMs: Int,
        centreDebut: Float,
        centreFin: Float = centreDebut,
        q: Double = 1.2,
        volume: Float,
        graine: Long = 11L,
        enveloppe: (Float) -> Float = { sin(PI * it).toFloat() }
    ): ShortArray {
        val n = FREQUENCE * dureeMs / 1000
        val r = java.util.Random(graine)
        val sortie = FloatArray(n)
        var x1 = 0.0; var x2 = 0.0; var y1 = 0.0; var y2 = 0.0
        for (k in 0 until n) {
            val t = k.toFloat() / n
            val centre = centreDebut + (centreFin - centreDebut) * t
            val w = 2 * PI * centre / FREQUENCE
            val alpha = kotlin.math.sin(w) / (2 * q)
            val b0 = alpha; val a0 = 1 + alpha
            val a1 = -2 * kotlin.math.cos(w); val a2 = 1 - alpha
            val x = r.nextGaussian()
            val y = (b0 * x - b0 * x2 - a1 * y1 - a2 * y2) / a0
            x2 = x1; x1 = x; y2 = y1; y1 = y
            sortie[k] = y.toFloat() * enveloppe(t)
        }
        return normaliser(sortie, volume)
    }

    /**
     * Le souffle d'une carte qu'on fait passer : un bruit doux autour de
     * 2 kHz, 0,15 s, bien en dessous des sons de révélation (environ 12 dB).
     */
    fun souffle(): ShortArray {
        val n = FREQUENCE * 150 / 1000
        val r = java.util.Random(11L)
        val sortie = FloatArray(n)
        // Un passe-bande à deux pôles centré sur 2 kHz, sur un bruit blanc.
        val w = 2 * PI * 2000.0 / FREQUENCE
        val q = 1.2
        val alpha = kotlin.math.sin(w) / (2 * q)
        val b0 = alpha; val a0 = 1 + alpha; val a1 = -2 * kotlin.math.cos(w); val a2 = 1 - alpha
        var x1 = 0.0; var x2 = 0.0; var y1 = 0.0; var y2 = 0.0
        for (k in 0 until n) {
            val x = r.nextGaussian()
            val y = (b0 * x - b0 * x2 - a1 * y1 - a2 * y2) / a0
            x2 = x1; x1 = x; y2 = y1; y1 = y
            val t = k.toFloat() / n
            // Monte puis retombe : un passage, pas un claquement.
            val enveloppe = kotlin.math.sin(PI * t).toFloat()
            sortie[k] = y.toFloat() * enveloppe
        }
        return normaliser(sortie, 0.05f)
    }

    // ---------------------------------------------------------------------
    // L'habillage du sachet et de la carte (46.1.0). Trois matières, et
    // rien d'autre : le film (bruit filtré), le métal (la clochette de
    // [synthetiser]) et l'air (le souffle). Chaque son a sa vibration
    // jumelle dans [Sensations] : c'est là, et nulle part ailleurs, que les
    // deux sont mis d'accord.
    // ---------------------------------------------------------------------

    /**
     * Un cran de déchirure, celui que le doigt sent déjà tous les cinquièmes.
     * [avance] va de 0 à 1 : le centre monte de 2,6 à 3,8 kHz, parce qu'un
     * film qui se déchire se tend à mesure que la fente s'allonge. Douze
     * millisecondes : un grain, pas un crissement ; c'est leur chapelet qui
     * fait le bruit du sachet, comme à la main.
     */
    fun grainDechirure(avance: Float): ShortArray {
        val a = avance.coerceIn(0f, 1f)
        return bruit(
            dureeMs = 12, centreDebut = 2600f + 1200f * a, centreFin = 3000f + 1200f * a,
            q = 0.9, volume = 0.05f + 0.02f * a, graine = 7L + (a * 5).toLong(),
            enveloppe = { t -> exp(-t * 3.5f) }
        )
    }

    /**
     * Le rabat qui part : un souffle plus clair que celui du feuilletage, qui
     * balaie vers l'aigu puis se tait. C'est la fin du geste, donc le seul
     * bruit de film qui a le droit de s'entendre vraiment.
     */
    fun rabat(): ShortArray = bruit(
        dureeMs = 170, centreDebut = 1500f, centreFin = 4200f, q = 0.8, volume = 0.09f,
        enveloppe = { t -> (t * 4f).coerceAtMost(1f) * exp(-t * 2.2f) }
    )

    /**
     * Les éclats qui retombent : quatre grains très brefs, tirés au hasard
     * dans le temps et dans la hauteur. Le seul son de l'appli qui change
     * d'une fois sur l'autre, parce que des confettis qui retombent toujours
     * pareil ne sont plus des confettis.
     */
    fun eclats(graine: Long = System.nanoTime()): ShortArray {
        val n = FREQUENCE * 280 / 1000
        val r = java.util.Random(graine)
        val sortie = FloatArray(n)
        repeat(4) {
            val depart = (r.nextFloat() * 0.72f * n).toInt()
            val f = 2600f + r.nextFloat() * 2600f
            val force = 0.5f + r.nextFloat() * 0.5f
            for (k in depart until minOf(n, depart + FREQUENCE * 18 / 1000)) {
                val t = (k - depart).toFloat() / FREQUENCE
                sortie[k] += sin(2 * PI * f * t).toFloat() * exp(-t * 90f) * force
            }
        }
        return normaliser(sortie, 0.05f)
    }

    /**
     * La montée d'air qui précède le carillon d'une carte qui se découvre.
     * Jusqu'ici la clochette arrivait sans préparation : le souffle monte
     * pendant le retournement et s'éteint quand elle entre, de sorte que les
     * deux s'entendent comme une seule phrase. [dureeMs] est la durée du
     * retournement, donnée par l'appelant.
     */
    fun montee(dureeMs: Int): ShortArray = bruit(
        dureeMs = dureeMs.coerceIn(200, 1200), centreDebut = 600f, centreFin = 2600f,
        q = 1.6, volume = 0.06f,
        enveloppe = { t -> t * t * (1f - (t - 0.85f).coerceAtLeast(0f) / 0.15f).coerceIn(0f, 1f) }
    )

    /**
     * La carte qu'on retourne : un claquement sec et mat, vingt-huit
     * millisecondes. C'est le son le plus fréquent de l'appli, donc le plus
     * discret de tous : au moindre doute de volume, c'est lui qu'on baisse.
     */
    fun retournement(): ShortArray = bruit(
        dureeMs = 28, centreDebut = 1300f, centreFin = 900f, q = 1.1, volume = 0.045f,
        enveloppe = { t -> exp(-t * 6f) }
    )

    /**
     * L'effeuillage d'un casier : sept grains étalés et légèrement montants.
     * Même matière que la déchirure, beaucoup plus doux : on ouvre un paquet
     * de cartes, on ne l'ouvre pas en force.
     */
    fun eventail(): ShortArray {
        val n = FREQUENCE * 190 / 1000
        val sortie = FloatArray(n)
        val r = java.util.Random(23L)
        repeat(7) { i ->
            val depart = (i * n * 0.12f).toInt()
            val f = 1800f + i * 180f
            for (k in depart until minOf(n, depart + FREQUENCE * 20 / 1000)) {
                val t = (k - depart).toFloat() / FREQUENCE
                sortie[k] += (r.nextGaussian().toFloat() * 0.4f +
                    sin(2 * PI * f * t).toFloat()) * exp(-t * 70f)
            }
        }
        return normaliser(sortie, 0.05f)
    }

    /**
     * « Je savais » : deux notes qui montent à la quinte, très basses en
     * volume. « Pas su » : **une** note, seule, ni grave ni descendante. Celui
     * qui révise se trompe la moitié du temps par construction ; le son ne
     * doit pas le lui reprocher, donc il n'y a ni buzzer, ni chute.
     */
    fun reussite(): ShortArray = synthetiser(
        listOf(Note(587.33f, 0, 1f), Note(880f, 90, 0.9f)),
        dureeMs = 380, volume = 0.10f, amorti = 8f
    )

    fun manque(): ShortArray = synthetiser(
        listOf(Note(587.33f, 0, 1f)), dureeMs = 260, volume = 0.07f, amorti = 11f
    )

    /** La fin d'une session de révision : trois notes qui se résolvent. */
    fun finSession(): ShortArray = synthetiser(
        listOf(Note(523.25f, 0, 1f), Note(659.26f, 110, 0.95f), Note(783.99f, 220, 0.9f)),
        dureeMs = 900, volume = 0.13f, amorti = 5f
    )

    /**
     * Une série complétée : le seul son qui a le droit de durer, parce que
     * c'est le seul vrai événement de la collection. Le carillon des très
     * rares, prolongé d'une quinte en dessous qui tient sous les quatre notes.
     */
    fun serie(): ShortArray = synthetiser(
        listOf(
            Note(329.63f, 0, 0.9f, amorti = 2.2f),
            Note(1318.5f, 0, 1f), Note(1661.2f, 110, 0.95f),
            Note(1975.5f, 220, 0.9f), Note(2637.0f, 330, 0.85f)
        ),
        dureeMs = 1250, volume = 0.24f, amorti = 3.4f
    )

    /**
     * Une lettre posée, traversée ou tapée dans un jeu : plus court et plus
     * mat que le retournement d'une carte, parce qu'une partie en compte des
     * centaines quand une carte ne se retourne qu'une fois. C'est le son le
     * plus discret de l'appli.
     */
    fun tic(): ShortArray = bruit(
        dureeMs = 18, centreDebut = 2200f, centreFin = 1600f, q = 1.0, volume = 0.035f,
        enveloppe = { t -> exp(-t * 7f) }
    )

    /**
     * Un mot trouvé dans un jeu : deux notes qui montent à la quarte. Parentes
     * de celles de la révision ([reussite]) sans être les mêmes : le carnet et
     * les jeux doivent se distinguer à l'oreille, l'un récompense la mémoire,
     * l'autre la trouvaille.
     */
    fun motTrouve(): ShortArray = synthetiser(
        listOf(Note(659.26f, 0, 1f), Note(987.77f, 80, 0.9f)),
        dureeMs = 340, volume = 0.10f, amorti = 9f
    )

    /** Joue [pcm] si le téléphone sonne. Ne bloque pas. */
    fun jouerEchantillons(context: Context, pcm: () -> ShortArray) = lire(context, pcm)

    private fun normaliser(sortie: FloatArray, volume: Float): ShortArray {
        val n = sortie.size
        val crete = sortie.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6f)
        val gain = volume / crete
        val fondu = (FREQUENCE * 40 / 1000).coerceAtMost(n)
        return ShortArray(n) { k ->
            val fin = ((n - k).toFloat() / fondu).coerceAtMost(1f)
            (sortie[k] * gain * fin * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /** Joue le son du palier [rarete], si le téléphone sonne. Ne bloque pas. */
    fun jouer(context: Context, rarete: Rarete) = lire(context) { echantillons(rarete) }

    /** Joue le souffle d'une carte qu'on fait passer, si le téléphone sonne. */
    fun jouerSouffle(context: Context) = lire(context) { souffle() }

    /** Joue le carillon, si le téléphone sonne. Ne bloque pas. */
    fun jouer(context: Context) = jouer(context, Rarete.TRES_RARE)

    private fun lire(context: Context, fabrique: () -> ShortArray) {
        if (!permis(context)) return
        Thread {
            try {
                val pcm = amplifier(fabrique())
                val piste = AudioTrack(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                    AudioFormat.Builder()
                        .setSampleRate(FREQUENCE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                    pcm.size * 2,
                    AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
                piste.write(pcm, 0, pcm.size)
                piste.play()
                val ms = pcm.size * 1000L / FREQUENCE
                Handler(Looper.getMainLooper()).postDelayed({ runCatching { piste.release() } }, ms + 300L)
            } catch (e: Exception) {
                // Pas de son plutôt qu'une pochette qui plante.
                android.util.Log.w("Carillon", "Carillon impossible", e)
            }
        }.start()
    }
}
