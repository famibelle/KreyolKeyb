package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.io.RandomAccessFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CarillonTest {

    @Test
    fun discretEtNonVide() {
        val pcm = Carillon.echantillons()
        val crete = pcm.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("le carillon doit s'entendre", crete > 3000)
        assertTrue("le carillon doit rester discret", crete < Short.MAX_VALUE * 0.25)
        assertTrue("moins d'une seconde", pcm.size < 44_100)
        assertTrue("finit dans le silence", kotlin.math.abs(pcm.last().toInt()) < 50)
        // Avec -Pplanche, une copie à écouter.
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { ecrireWav(File(it, "22_05_carillon.wav"), pcm) }
    }

    /** Plus la carte est rare, plus le son est long et fort ; le souffle reste en dessous. */
    @Test
    fun uneEchelleParPalier() {
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        val sons = Rarete.values().map { Carillon.echantillons(it) }
        for (i in 1 until sons.size) {
            assertTrue("palier ${Rarete.values()[i]} plus fort", crete(sons[i]) > crete(sons[i - 1]))
            assertTrue("palier ${Rarete.values()[i]} plus long", sons[i].size >= sons[i - 1].size)
        }
        val souffle = Carillon.souffle()
        assertTrue("le souffle sous le commun", crete(souffle) < crete(sons[0]))
        assertTrue("le souffle est bref", souffle.size < 44_100 / 5)
        for (p in sons + listOf(souffle)) assertTrue("finit dans le silence", kotlin.math.abs(p.last().toInt()) < 50)
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { d ->
            Rarete.values().forEachIndexed { i, r -> ecrireWav(File(d, "22_1${i + 1}_${r.name.lowercase()}.wav"), sons[i]) }
            ecrireWav(File(d, "22_10_souffle.wav"), souffle)
        }
    }

    /**
     * L'habillage de la 46.1.0 : chaque geste a un son, et le son existe
     * vraiment. Le piège qu'il garde : un filtre mal réglé rend une suite de
     * zéros, et le geste devient muet sans que rien n'échoue.
     */
    @Test
    fun chaqueGesteAUnSon() {
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        for (g in Sensations.Geste.values()) {
            val parametre = when (g) {
                Sensations.Geste.DECHIRURE -> 0.6f
                Sensations.Geste.MONTEE -> 450f
                else -> 0f
            }
            // Un geste muet (une erreur, une grille bouclée) n'a pas de son,
            // mais il doit alors se sentir : rien du tout ne serait une panne.
            if (g.muet) {
                assertTrue("$g est muet, donc il doit vibrer", g.vibration > 0f)
                continue
            }
            val pcm = Sensations.son(g, parametre)!!
            assertTrue("$g doit s'entendre", crete(pcm) > 600)
            assertTrue("$g doit rester discret", crete(pcm) < Short.MAX_VALUE * 0.25)
            assertTrue("$g finit dans le silence", kotlin.math.abs(pcm.last().toInt()) < 60)
            val ms = pcm.size * 1000 / 44_100
            val plafond = if (g == Sensations.Geste.SERIE || g == Sensations.Geste.MONTEE ||
                g == Sensations.Geste.FIN_SESSION) 1300 else 400
            assertTrue("$g ne dépasse pas $plafond ms (mesuré $ms)", ms <= plafond)
        }
    }

    /**
     * La hiérarchie des volumes, qui est tout l'habillage : le retournement
     * est le son le plus fréquent, donc le plus discret ; une série complétée
     * est le seul événement, donc le plus fort. Un réglage qui inverserait
     * cet ordre s'entendrait comme une appli qui fait du bruit.
     */
    /**
     * Les sons doivent **s'entendre**, pas seulement exister.
     *
     * Le test précédent ne compare que des gestes entre eux : une échelle
     * cohérente mais vingt décibels trop bas le passait au vert, et c'est ce
     * qui est arrivé. Celui-ci mesure les niveaux absolus après la
     * compression de sortie, en RMS, qui est ce que l'oreille suit.
     */
    @Test
    fun lesSonsSEntendentVraiment() {
        fun rms(p: ShortArray): Double {
            if (p.isEmpty()) return 0.0
            var somme = 0.0
            for (x in p) somme += x.toDouble() * x
            return Math.sqrt(somme / p.size) / 32767.0
        }
        val gestes = Sensations.Geste.values().filter { Sensations.son(it, 0.6f) != null }
        assertTrue("aucun geste sonore", gestes.isNotEmpty())
        for (g in gestes) {
            val sortie = Carillon.amplifier(Sensations.son(g, 0.6f)!!)
            val niveau = rms(sortie)
            val db = 20 * Math.log10(niveau.coerceAtLeast(1e-9))
            // -34 dBFS : le plancher en dessous duquel un son d'interface se
            // perd sur un haut-parleur de téléphone dans une pièce normale.
            assertTrue("${g.name} à %.0f dBFS, trop faible pour s'entendre".format(db), db > -34.0)
            // Et jamais saturé : une crête à 1,0 claque sur un petit HP.
            val crete = sortie.maxOf { kotlin.math.abs(it.toInt()) } / 32767f
            assertTrue("${g.name} sature (crête $crete)", crete <= 0.96f)
        }
    }

    /** La compression de sortie ne doit jamais changer l'ordre des volumes. */
    @Test
    fun laCompressionGardeLaHierarchie() {
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        val gestes = Sensations.Geste.values().mapNotNull { g -> Sensations.son(g, 0.6f)?.let { g to it } }
        val avant = gestes.sortedBy { crete(it.second) }.map { it.first }
        val apres = gestes.sortedBy { crete(Carillon.amplifier(it.second)) }.map { it.first }
        assertEquals("la courbe de sortie a réordonné les gestes", avant, apres)
    }

    @Test
    fun uneHierarchieDesVolumes() {
        fun crete(g: Sensations.Geste, p: Float = 0f) =
            Sensations.son(g, p)!!.maxOf { kotlin.math.abs(it.toInt()) }
        val retournement = crete(Sensations.Geste.RETOURNEMENT)
        assertTrue("le retournement est le plus discret",
            retournement < crete(Sensations.Geste.DECHIRURE, 0.6f))
        assertTrue("la déchirure sous le rabat",
            crete(Sensations.Geste.DECHIRURE, 0.6f) < crete(Sensations.Geste.RABAT))
        assertTrue("le rabat sous la révision",
            crete(Sensations.Geste.RABAT) < crete(Sensations.Geste.REVISION_SU))
        assertTrue("une série complétée au-dessus du carillon d'une très rare",
            crete(Sensations.Geste.SERIE) > Carillon.echantillons().maxOf { kotlin.math.abs(it.toInt()) })
        // « Pas su » ne doit jamais sonner plus fort que « Je savais » : le
        // son ne reproche rien à celui qui révise.
        assertTrue("« pas su » sous « je savais »",
            crete(Sensations.Geste.REVISION_MANQUE) <= crete(Sensations.Geste.REVISION_SU))
        // Les jeux se jouent dix minutes : leurs sons passent sous ceux du
        // carnet, et la lettre posée est le son le plus discret de l'appli.
        assertTrue("la lettre d'un jeu sous le retournement d'une carte",
            crete(Sensations.Geste.LETTRE) < retournement)
        assertTrue("le mot trouvé sous le carillon d'une très rare",
            crete(Sensations.Geste.MOT_TROUVE) <
                Carillon.echantillons().maxOf { kotlin.math.abs(it.toInt()) })
        // Le carnet et les jeux ne récompensent pas d'un même son : l'un fête
        // la mémoire, l'autre la trouvaille.
        assertFalse("« mot trouvé » et « je savais » doivent se distinguer",
            Sensations.son(Sensations.Geste.MOT_TROUVE)!!
                .contentEquals(Sensations.son(Sensations.Geste.REVISION_SU)!!))
        // Avec -Pplanche, une copie de chaque son à écouter.
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { d ->
            Sensations.Geste.values().filterNot { it.muet }.forEachIndexed { i, g ->
                val parametre = when (g) {
                    Sensations.Geste.DECHIRURE -> 0.6f
                    Sensations.Geste.MONTEE -> 450f
                    else -> 0f
                }
                ecrireWav(File(d, "22_2%d_%s.wav".format(i + 1, g.name.lowercase())),
                    Sensations.son(g, parametre)!!)
            }
        }
    }

    /** La déchirure se tend : le grain monte avec l'avancement de la fente. */
    @Test
    fun laDechirureSeTend() {
        val debut = Carillon.grainDechirure(0f)
        val fin = Carillon.grainDechirure(1f)
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("le dernier cran s'entend un peu plus", crete(fin) > crete(debut))
        assertTrue("un cran reste un grain", debut.size < 44_100 / 50)
    }

    /**
     * La découverte bout à bout, telle qu'elle s'entendra : la carte qui
     * passe, le claquement du retournement, la montée d'air, puis le
     * carillon d'une très rare. Écrite seulement avec `-Pplanche`, pour
     * juger la suite à l'oreille plutôt que son par son ; les durées sont
     * celles du code.
     *
     * Les trois sons du sachet ([grainDechirure], [rabat], [eclats]) sont
     * là mais ne sont encore joués nulle part : la pochette n'a pas de
     * sachet (idées 23 et 24 de `IDEES-A-EXPLORER.md`, ouvertes). La planche
     * les pose quand même, pour que le propriétaire les juge avant.
     */
    @Test
    fun laSuiteDeLaDecouverte() {
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() } ?: return
        val total = 44_100 * 4
        val piste = ShortArray(total)
        fun poser(pcm: ShortArray, departMs: Int) {
            val depart = 44_100 * departMs / 1000
            for (k in pcm.indices) {
                val i = depart + k
                if (i >= total) break
                piste[i] = (piste[i] + pcm[k]).coerceIn(-32_767, 32_767).toShort()
            }
        }
        // Deux cartes qu'on fait passer, puis celle qu'on ouvre.
        poser(Carillon.souffle(), 200)
        poser(Carillon.souffle(), 700)
        poser(Carillon.retournement(), 1_500)
        poser(Carillon.montee(1_000), 1_500)
        poser(Carillon.echantillons(Rarete.TRES_RARE), 2_500)
        ecrireWav(File(d, "22_00_suite_de_la_decouverte.wav"), piste)
    }

    /** Les trois sons du sachet, à juger avant les idées 23 et 24. */
    @Test
    fun laSuiteDuSachet() {
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() } ?: return
        val total = 44_100 * 2
        val piste = ShortArray(total)
        fun poser(pcm: ShortArray, departMs: Int) {
            val depart = 44_100 * departMs / 1000
            for (k in pcm.indices) {
                val i = depart + k
                if (i >= total) break
                piste[i] = (piste[i] + pcm[k]).coerceIn(-32_767, 32_767).toShort()
            }
        }
        // La main déchire en un peu plus d'une seconde, cinq crans.
        for (i in 0 until 5) poser(Carillon.grainDechirure(i / 4f), 100 + i * 230)
        poser(Carillon.rabat(), 1_280)
        poser(Carillon.eclats(3L), 1_400)
        ecrireWav(File(d, "22_99_suite_du_sachet.wav"), piste)
    }

    /**
     * Le silencieux fait taire, le vibreur non : voir [Carillon.permis].
     */
    @Test
    fun muetEnSilencieuxMaisPasEnVibreur() {
        val ctx = RuntimeEnvironment.getApplication()
        val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0)
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
        assertTrue(Carillon.permis(ctx))
        audio.ringerMode = AudioManager.RINGER_MODE_SILENT
        assertFalse(Carillon.permis(ctx))
        audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
        assertTrue("le vibreur ne doit pas couper les sons des cartes", Carillon.permis(ctx))
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
        assertFalse(Carillon.permis(ctx))
        // Le volume média à zéro fait taire même en vibreur : c'est lui qui
        // gouverne un son répondant à un geste.
        audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
        assertFalse(Carillon.permis(ctx))
    }

    /**
     * Écrit un échantillon **tel qu'il sortira du haut-parleur**, c'est-à-dire
     * après [Carillon.amplifier] : une planche d'écoute qui ne passerait pas
     * par la compression de sortie ferait juger des sons que personne
     * n'entendra. C'est ce décalage qui a laissé passer vingt décibels de
     * trop peu jusqu'au 2026-12-19.
     */
    private fun ecrireWav(f: File, brut: ShortArray) {
        val pcm = Carillon.amplifier(brut)
        f.parentFile?.mkdirs()
        RandomAccessFile(f, "rw").use { r ->
            r.setLength(0)
            fun le32(v: Int) { r.write(byteArrayOf(v.toByte(), (v shr 8).toByte(), (v shr 16).toByte(), (v shr 24).toByte())) }
            fun le16(v: Int) { r.write(byteArrayOf(v.toByte(), (v shr 8).toByte())) }
            r.writeBytes("RIFF"); le32(36 + pcm.size * 2); r.writeBytes("WAVEfmt ")
            le32(16); le16(1); le16(1); le32(44_100); le32(44_100 * 2); le16(2); le16(16)
            r.writeBytes("data"); le32(pcm.size * 2)
            val b = ByteArray(pcm.size * 2)
            pcm.forEachIndexed { i, s -> b[2 * i] = s.toByte(); b[2 * i + 1] = (s.toInt() shr 8).toByte() }
            r.write(b)
        }
    }
}
