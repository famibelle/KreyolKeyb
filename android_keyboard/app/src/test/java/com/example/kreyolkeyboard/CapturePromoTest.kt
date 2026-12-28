package com.example.kreyolkeyboard

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.fragment.app.FragmentActivity
import com.example.kreyolkeyboard.carnet.Booster
import com.example.kreyolkeyboard.carnet.Carillon
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.CarteOrnee
import com.example.kreyolkeyboard.carnet.Dechirure
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.LecteurCartes
import com.example.kreyolkeyboard.carnet.Lieu
import com.example.kreyolkeyboard.carnet.Ornement
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.lyannaj.LyannajFragment
import com.example.kreyolkeyboard.lyannaj.LyannajSession
import com.example.kreyolkeyboard.lyannaj.Roue
import com.example.kreyolkeyboard.lyannaj.RoueDeLettres
import com.example.kreyolkeyboard.voyage.Nuit
import com.example.kreyolkeyboard.voyage.Voyage
import com.example.kreyolkeyboard.voyage.VoyageFragment
import com.example.kreyolkeyboard.voyage.VueVoyage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import java.util.Calendar

/**
 * Les écrans et les sons de la vidéo de promotion, rendus par le vrai code,
 * sans téléphone. Méthode reprise de LuxKeyb (`CapturePromoEcransTest`). Voir
 * `KreyolKeybPlayStore/graphics/video/README.md`.
 *
 *     ./gradlew :app:testDebugUnitTest --tests '*CapturePromo*' -Pplanche=<dossier> -PplancheCartes
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapturePromoTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun preparer() {
        assumeTrue(dossier != null && System.getProperty("planche.cartes") != null)
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        Nuit.maintenant = { Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 10) } }
    }

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
    }

    private fun attendre(ms: Long) = repeat(((ms + 15) / 16).toInt()) { looper.idleFor(Duration.ofMillis(16)) }

    /** Le temps d'un calcul fait sur un autre fil. */
    private fun souffler() = repeat(12) { attendre(48); Thread.sleep(12) }

    private fun fichier(nom: String) = File(dossier, nom).apply { parentFile!!.mkdirs() }

    private fun capturer(v: View, nom: String, fond: Int = Color.WHITE, haut: Int = 0, hauteur: Int = v.height) {
        val b = Bitmap.createBitmap(v.width, hauteur, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(fond); translate(0f, -haut.toFloat()) }.let { v.draw(it) }
        fichier("$nom.jpg").outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 96, it) }
        b.recycle()
    }

    private fun vues(v: View): List<View> =
        listOf(v) + ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { vues(g.getChildAt(it)) } }.orEmpty())

    private fun toucher(v: View, action: Int, x: Float, y: Float, debut: Long) {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        v.dispatchTouchEvent(e)
        e.recycle()
    }

    // ------------------------------------------------------------ le clavier

    /**
     * « An kréyòl nou ka palé », mot par mot dans les propositions (`t`, `p`),
     * puis « , an kreyol » lettre à lettre : l'espace remet les accents.
     */
    @Test
    fun clavier() {
        val service = Robolectric.buildService(KreyolInputMethodServiceRefactored::class.java).create().get()
        val pret = KreyolInputMethodServiceRefactored::class.java.getDeclaredField("isInitialized")
            .apply { isAccessible = true }
        val fin = System.currentTimeMillis() + 60_000
        while (!pret.getBoolean(service) && System.currentTimeMillis() < fin) { attendre(16); Thread.sleep(10) }
        assertTrue("le moteur est chargé", pret.getBoolean(service))
        attendre(500)
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val d = activite.resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()

        // Un champ de message tout simple, qui n'imite aucune messagerie.
        val ecran = LinearLayout(activite).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        ecran.addView(View(activite), LinearLayout.LayoutParams(-1, 0, 1f))
        val champ = EditText(activite).apply {
            textSize = 21f
            setTextColor(0xFF1C2624.toInt())
            background = GradientDrawable().apply { setColor(0xFFF1EFE8.toInt()); cornerRadius = 24 * d }
            setPadding(dp(18), dp(14), dp(18), dp(14))
            minLines = 2
            gravity = android.view.Gravity.TOP
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            isCursorVisible = false
        }
        ecran.addView(champ, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(12), dp(12), dp(12), dp(12)) })
        val info = EditorInfo()
        val connexion = champ.onCreateInputConnection(info)
        info.packageName = "promo"
        for (nom in listOf("mInputConnection", "mStartedInputConnection")) {
            InputMethodService::class.java.getDeclaredField(nom).apply { isAccessible = true }.set(service, connexion)
        }
        InputMethodService::class.java.getDeclaredField("mInputEditorInfo")
            .apply { isAccessible = true }.set(service, info)
        val clavier = service.onCreateInputView()!!
        ecran.addView(clavier, LinearLayout.LayoutParams(-1, -2))
        activite.setContentView(ecran)
        champ.requestFocus()
        service.onStartInput(info, false)
        service.onStartInputView(info, false)
        attendre(600)

        val journal = StringBuilder()
        var n = 0
        var selection = 0
        fun puces() = vues(clavier).filterIsInstance<Button>().filter { it.isShown && it.tag == null }
        fun entiere(v: View) = Rect().let { v.getGlobalVisibleRect(it) && it.width() == v.width }
        fun place(v: View): Pair<Int, Int> {
            val o = IntArray(2).also { v.getLocationInWindow(it) }
            val e = IntArray(2).also { ecran.getLocationInWindow(it) }
            return o[0] - e[0] + v.width / 2 to o[1] - e[1] + v.height / 2
        }
        val haut = place(champ).second - champ.height / 2 - dp(12)
        fun photo(genre: String, ou: Pair<Int, Int>?) {
            // Le thème des vrais téléphones n'écrit pas les boutons en capitales ;
            // celui du banc de rendu, si.
            vues(clavier).filterIsInstance<Button>().forEach { it.isAllCaps = false }
            attendre(32)
            val vues = puces().filter { it.getGlobalVisibleRect(Rect()) }.joinToString(",") { it.text }
            journal.append("$n\t${ou?.first ?: -1}\t${(ou?.second ?: 0) - haut}\t$genre\t${champ.text}\t$vues\n")
            capturer(ecran, "clavier/%02d".format(n++), haut = haut, hauteur = ecran.height - haut)
        }
        fun appuyer(v: View, genre: String) {
            val ou = place(v)
            val t = SystemClock.uptimeMillis()
            toucher(v, MotionEvent.ACTION_DOWN, v.width / 2f, v.height / 2f, t)
            attendre(48)
            toucher(v, MotionEvent.ACTION_UP, v.width / 2f, v.height / 2f, t)
            looper.idle()
            val s = champ.selectionStart
            service.onUpdateSelection(selection, selection, s, s, -1, -1)
            selection = s
            souffler()
            photo(genre, ou)
        }
        fun touche(cle: String): View = vues(clavier).first { it.tag == cle && it.isShown && it.width > 0 }

        photo("depart", null)
        for (mot in "An kréyòl nou ka palé".split(" ")) {
            var ecrit = 0
            while (true) {
                val p = puces().firstOrNull { it.text.toString() == mot && entiere(it) }
                if (p != null) { appuyer(p, "puce"); break }
                assertTrue("« $mot » n'est jamais proposé", ecrit < mot.length)
                appuyer(touche(mot[ecrit++].lowercase()), "touche")
            }
        }
        for (c in ", an kreyol ") appuyer(touche(c.toString()), if (c == ' ') "espace" else "touche")
        assertEquals("An kréyòl nou ka palé, an kréyòl ", champ.text.toString())
        fichier("clavier/journal.txt").writeText(journal.toString())
    }

    // -------------------------------------------------------- le dictionnaire

    @Test
    fun dictionnaire() {
        val intent = Intent(ctx, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_OPEN_TAB, 2)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java, intent).setup().get()
        attendre(700)
        souffler()
        val decor = activite.window.decorView
        val champ = vues(decor).filterIsInstance<EditText>().first { it.isShown }
        champ.isCursorVisible = false
        capturer(decor, "dico/00")
        val mot = "ananas"
        for (n in 1..mot.length) {
            champ.setText(mot.take(n))
            champ.setSelection(n)
            souffler()
            capturer(decor, "dico/%02d".format(n))
        }
        val fragment = activite.supportFragmentManager.fragments
            .filterIsInstance<SettingsActivity.DictionaryFragment>().first()
        val vue = SettingsActivity.DictionaryFragment::class.java.getDeclaredMethod(
            "contenuFiche", SettingsActivity::class.java,
            TranslationDictionary.Entree::class.java, android.app.Dialog::class.java
        ).apply { isAccessible = true }.invoke(
            fragment, activite, TranslationDictionary.entree(activite, "zannanna"), android.app.Dialog(activite)
        ) as View
        val hote = FrameLayout(activite)
        activite.setContentView(hote)
        hote.addView(vue, ViewGroup.LayoutParams(-1, -2))
        attendre(400)
        capturer(vue, "dico/fiche")
    }

    // --------------------------------------------------------------- Lyannaj

    /** « klavyé » tracé d'un doigt, une image tous les trentièmes de seconde. */
    @Test
    fun lyannaj() {
        Carnet.vider(ctx)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = LyannajFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "lyannaj").commitNow()
        souffler()
        val classe = LyannajFragment::class.java
        val partie = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as LyannajFragment.Partie
        // Une roue que le jeu compose vraiment (LyannajData.composer, niveau Normal).
        partie.difficulte = CrosswordDifficulty.values()[1]
        partie.session = LyannajSession(
            Roue("klavyé", "véklya".toList(), listOf("kay", "vlé", "lavé", "valé", "klavyé"), emptySet())
        )
        partie.choisi = "klavyé"
        classe.getDeclaredMethod("installer").apply { isAccessible = true }.invoke(fragment)
        attendre(500)
        val roue = classe.getDeclaredField("roue").apply { isAccessible = true }.get(fragment) as RoueDeLettres
        val decor = activite.window.decorView
        val points = "klavyé".map { partie.session!!.ordre.indexOf(it) }.map { roue.xDe(it) to roue.yDe(it) }
        val origine = IntArray(2).also { roue.getLocationInWindow(it) }
        val journal = StringBuilder()
        var n = 0
        fun photo(x: Float, y: Float, pose: Boolean) {
            journal.append("$n ${(origine[0] + x).toInt()} ${(origine[1] + y).toInt()} ${if (pose) 1 else 0}\n")
            capturer(decor, "lyannaj/%03d".format(n++))
            attendre(33)
        }
        val (x0, y0) = points[0]
        repeat(12) { photo(x0, y0, false) }
        val debut = SystemClock.uptimeMillis()
        toucher(roue, MotionEvent.ACTION_DOWN, x0, y0, debut)
        repeat(5) { photo(x0, y0, true) }
        val cx = roue.width / 2f
        val cy = roue.height / 2f
        points.zipWithNext().forEach { (a, b) ->
            // D'une lettre à l'autre par l'intérieur de la roue, sans en frôler une autre.
            for (k in 1..11) {
                val u = k / 11f
                val s = u * u * (3 - 2 * u)
                val creux = 0.5f * 4 * s * (1 - s)
                val x = (a.first + (b.first - a.first) * s).let { it + (cx - it) * creux }
                val y = (a.second + (b.second - a.second) * s).let { it + (cy - it) * creux }
                toucher(roue, MotionEvent.ACTION_MOVE, x, y, debut)
                photo(x, y, true)
            }
        }
        val (x1, y1) = points.last()
        toucher(roue, MotionEvent.ACTION_UP, x1, y1, debut)
        assertEquals(setOf("klavyé"), partie.session!!.trouves)
        repeat(66) { photo(x1, y1, false) }
        fichier("lyannaj/journal.txt").writeText(journal.toString())
    }

    // ------------------------------------------------- la pochette et sa carte

    @Test
    @Config(qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun pochette() {
        val p = Dechirure(ctx, 1, true, Rarete.RARE, picto = JeuCarte.LYANNAJ.emoji) {}
        p.measure(View.MeasureSpec.makeMeasureSpec(822, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1846, View.MeasureSpec.EXACTLY))
        p.layout(0, 0, 822, 1846)
        p.phaseFigee = 2f
        var n = 0
        fun photo() = capturer(p, "sachet/%03d".format(n++), Color.BLACK)
        for (i in 0 until 30) {
            val a = 2 * Math.PI * i / 42
            p.instantFige = i * 33L
            p.incliner(0.5f * kotlin.math.sin(a).toFloat(), 0.25f * kotlin.math.sin(a).toFloat())
            photo()
        }
        // Les durées sont celles de l'application (550 ms d'envol, 1,1 s de sortie).
        for (i in 1..27) { p.figer(i / 27f, 0f); photo() }
        for (i in 1..16) { p.figer(1f, i / 16f); photo() }
        for (i in 1..30) { p.figer(1f, 1f, i / 33f); photo() }
    }

    /** La carte se retourne avec sa cérémonie, puis penche sous le doigt. */
    @Test
    @Config(qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun carte() {
        KeyboardPreferences.setSonsCartes(ctx, false)
        TranslationDictionary.charger(ctx)
        TranslationDictionary.chargerExemples(ctx)
        Carnet.vider(ctx)
        // La carte se gagne après l'installation, pas au même instant : c'est
        // cette date qui choisit son paysage. `vider` marque le carnet comme
        // lu sans lire ces dates : on le relit donc, comme à un vrai lancement.
        Carnet::class.java.getDeclaredField("charge").apply { isAccessible = true }.setBoolean(Carnet, false)
        Carnet.charger(ctx)
        attendre(2000)
        Carnet.ajouter(ctx, "klavyé", JeuCarte.LYANNAJ)
        val contenu = CarteCarnet.contenu(ctx, Carnet.cartes(ctx).single())
        assertEquals(Rarete.RARE, contenu.rarete)
        assertEquals(Lieu.actuel("klavyé"), Carnet.lieuDe(Carnet.cartes(ctx).single()))
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val decor = activite.window.decorView
        Booster.ouvrir(
            activite.findViewById(android.R.id.content), JeuCarte.LYANNAJ, listOf(contenu),
            setOf(contenu.carte.forme), animations = true, surCarnet = {}, surFin = {}
        )
        var n = 0
        fun photo() {
            attendre(33)
            Thread.sleep(12)
            capturer(decor, "carte/%03d".format(n++), Color.BLACK)
        }
        repeat(150) { photo() }

        // Dans le carnet : là, et là seulement, la carte s'incline sous un
        // pouce qui reste posé un quart de seconde.
        val carnet = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val page = carnet.window.decorView
        val lecteur = LecteurCartes(carnet.findViewById(android.R.id.content), listOf(contenu), 0)
        lecteur.ouvrir()
        val limite = System.currentTimeMillis() + 20_000
        while (!lecteur.posee && System.currentTimeMillis() < limite) { attendre(48); Thread.sleep(10) }
        assertTrue(lecteur.posee)
        attendre(500)
        n = 0
        val carte = lecteur.carteMontree!!
        val o = IntArray(2).also { carte.getLocationInWindow(it) }
        val journal = StringBuilder()
        val debut = SystemClock.uptimeMillis()
        fun pouce(i: Double): Pair<Float, Float> {
            val u = ((i - 10) / 56).coerceIn(0.0, 1.0)
            return o[0] + carte.width * (0.5f + 0.4f * kotlin.math.sin(2 * Math.PI * u).toFloat()) to
                o[1] + carte.height * 0.74f
        }
        for (i in 0..66) {
            val (x, y) = pouce(i.toDouble())
            if (i == 0) toucher(page, MotionEvent.ACTION_DOWN, x, y, debut)
            else for (demi in listOf(-0.5, 0.0)) pouce(i + demi).let { toucher(page, MotionEvent.ACTION_MOVE, it.first, it.second, debut) }
            attendre(33)
            Thread.sleep(12)
            capturer(page, "pouce/%03d".format(n++), Color.BLACK)
            journal.append("${x.toInt()} ${y.toInt()} ${carte.rotationY}\n")
        }
        fichier("pouce/journal.txt").writeText(journal.toString())
    }

    /** Deux vraies cartes et leur dos, détourés, pour la partie sur la table. */
    @Test
    fun table() {
        TranslationDictionary.charger(ctx)
        TranslationDictionary.chargerExemples(ctx)
        Carnet::class.java.getDeclaredField("charge").apply { isAccessible = true }.setBoolean(Carnet, false)
        Carnet.charger(ctx)
        attendre(2000)
        val mots = mapOf("kaz" to "kaz", "zannanna" to "zannanna")
        for ((mot, nom) in mots) {
            Carnet.ajouter(ctx, mot, JeuCarte.LYANNAJ)
            val contenu = CarteCarnet.contenu(ctx, Carnet.cartes(ctx).first { it.forme == mot })
            println("carte $mot ${contenu.rarete} ${contenu.glose}")
            val carte = CarteCarnet.complete(ctx, contenu).also { (it as? CarteOrnee)?.enTheatre() }
            carte.measure(View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            carte.layout(0, 0, carte.measuredWidth, carte.measuredHeight)
            detourer(carte.measuredWidth, carte.measuredHeight, "table/$nom") { carte.draw(it) }
        }
        val logo = android.graphics.BitmapFactory.decodeResource(ctx.resources, R.drawable.logo_potomitan)
        detourer(900, 1320, "table/dos") {
            it.scale(3f, 3f)
            Ornement.dosOrne(it, Rarete.COMMUN, Carnet.COULEUR, "Sanblé", logo)
        }
    }

    private fun detourer(l: Int, h: Int, nom: String, dessin: (Canvas) -> Unit) {
        val b = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        dessin(Canvas(b))
        fichier("$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        b.recycle()
    }

    // ------------------------------------------------------------- le voyage

    /** La route entière, à chaque halte de la vidéo (`<étapes franchies>_<bande>`), en bandes de 1500 px. */
    @Test
    fun voyage() {
        for (fini in listOf(0, 1, 8, 17, 27, 32)) {
            val prefs = ctx.getSharedPreferences("kreyol_voyage_prefs", Context.MODE_PRIVATE).edit().clear()
            for (e in Voyage.ETAPES) if (e.numero <= fini) prefs.putInt("e_${e.numero}", 4)
            prefs.commit()
            val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
            val fragment = VoyageFragment()
            activite.supportFragmentManager.beginTransaction()
                .add(android.R.id.content, fragment, "voyage").commitNow()
            attendre(640)
            val vue = vues(fragment.requireView()).filterIsInstance<VueVoyage>().first()
            fichier("voyage/place.txt").writeText(
                Voyage.ETAPES.joinToString("\n") { "${vue.centreX(it.numero - 1)} ${vue.centreY(it.numero - 1)} ${it.nom}" } + "\n"
            )
            for ((i, haut) in (0 until vue.height step 1500).withIndex()) {
                capturer(vue, "voyage/%02d_%02d".format(fini, i), haut = haut, hauteur = minOf(1500, vue.height - haut))
            }
        }
    }

    // -------------------------------------------------------------- les sons

    /** Les sons de `Carillon`, tels qu'ils sortent du haut-parleur. */
    @Test
    fun sons() {
        val c = Carillon
        val sons = mutableMapOf(
            "tic" to c.tic(), "mot_trouve" to c.motTrouve(), "reussite" to c.reussite(),
            "fin_session" to c.finSession(), "serie" to c.serie(), "souffle" to c.souffle(),
            "eventail" to c.eventail(), "retournement" to c.retournement(), "montee" to c.montee(700),
            "rabat" to c.rabat(), "eclats" to c.eclats(3L)
        )
        for (r in Rarete.values()) sons["carte_${r.name.lowercase()}"] = c.echantillons(r)
        for (i in 0..6) sons["dechirure_$i"] = c.grainDechirure(i / 6f)
        for ((nom, brut) in sons) {
            val pcm = c.amplifier(brut)
            val b = ByteBuffer.allocate(44 + pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            b.put("RIFF".toByteArray()).putInt(36 + pcm.size * 2).put("WAVEfmt ".toByteArray())
            b.putInt(16).putShort(1).putShort(1).putInt(44_100).putInt(88_200).putShort(2).putShort(16)
            b.put("data".toByteArray()).putInt(pcm.size * 2)
            pcm.forEach { b.putShort(it) }
            fichier("sons/$nom.wav").writeBytes(b.array())
        }
    }
}
