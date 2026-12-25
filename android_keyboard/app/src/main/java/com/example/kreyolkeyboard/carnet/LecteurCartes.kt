package com.example.kreyolkeyboard.carnet

import android.content.Context
import com.example.kreyolkeyboard.R
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes

/**
 * La carte entière, posée au-dessus de l'écran d'où on l'ouvre, et **retournée
 * pour arriver** : c'est le geste qui fait la carte à collectionner.
 *
 * Partagée par le carnet et la boîte de Leitner, qui avaient chacun la leur et
 * ont divergé : celle de la boîte, à la largeur de l'écran dans un défilement,
 * ne montrait sur tablette que l'illustration.
 *
 * Elle tient entière sur l'écran. On passe à la voisine d'un glissé de côté,
 * des flèches sur tablette ou de celles d'un clavier ([feuilleter]), dans
 * l'ordre de [cartes] ; un glissé vers le haut ou le bas, ou un toucher à côté,
 * la repose. Sur la carte elle-même, seul un geste vif feuillette ou repose :
 * un doigt qui glisse lentement l'incline ([VoileGlissable]).
 * [surChangement] dit à l'appelant quelle carte est montrée, pour
 * que l'éventail de la boîte suive.
 */
internal class LecteurCartes(
    private val hote: FrameLayout,
    private val cartes: List<ContenuCarte>,
    private var rang: Int,
    private val surChangement: (Int) -> Unit = {},
    private val surFermeture: () -> Unit = {},
    /**
     * Céder la carte montrée à un autre téléphone (`CESSION-CARTES.md`).
     * `null` là où la cession n'a pas de sens, comme la boîte de révision :
     * le bouton n'apparaît pas.
     */
    private val surCeder: ((ContenuCarte) -> Unit)? = null,
    /**
     * « Voir toute la fiche » au dos de la carte : ouvre la fiche du
     * Dictionnaire, plus riche que le dos depuis la 26.2.0 (tous les sens,
     * les phrases du corpus, les mots voisins, les autres graphies, les
     * sources). `null` pour ne pas proposer le bouton.
     */
    private val surFicheComplete: ((ContenuCarte) -> Unit)? = null,
    /**
     * La carte n'est pas au carnet : c'est l'aperçu de celle que le mot
     * donnerait. Le mot du jour l'ouvre ainsi, et le carnet jamais.
     *
     * Une carte qu'on n'a pas gagnée ne se partage pas et n'a ni date ni
     * numéro : son dos le dit, plutôt que de montrer des cases vides (voir
     * [FicheDuMot.vue]).
     */
    private val apercu: Boolean = false
) {
    private val ctx = hote.context
    private val d = ctx.resources.displayMetrics.density
    private val tablette = ctx.resources.configuration.smallestScreenWidthDp >= 600

    private var voile: VoileGlissable? = null
    /** Le dos de la carte montrée, construit au premier retournement : voir [FicheDuMot]. */
    private var dos: View? = null
    /** La carte montrée est-elle sur son dos ? */
    var retournee = false
        private set
    private var enRetournement = false
    internal var demiTour: android.animation.ValueAnimator? = null
    private var porte: FrameLayout? = null
    private var provenance: TextView? = null
    /** La phrase d'aide des gestes, les premières fois : voir [aide]. */
    private var aideGestes: TextView? = null
    private var flechePrecedente: View? = null
    private var flecheSuivante: View? = null

    val ouvert: Boolean get() = voile != null

    /** La carte montrée, et vrai une fois retournée et posée : la visite du carnet l'éclaire par zones. */
    var carteMontree: View? = null
        private set
    var posee = false
        private set
    var boutonPartager: View? = null
        private set
    var boutonCeder: View? = null
        private set
    var boutonVerrou: TextView? = null
        private set

    fun ouvrir() {
        val v = VoileGlissable(ctx) { sensX, sensY ->
            if (sensX != 0 && cartes.size > 1) feuilleter(-sensX) else fermer(sensX, sensY)
        }.apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xCC000000.toInt())
            isClickable = true
            setOnClickListener { fermer() }
        }

        // Le porte-carte est le contenu que le voile fait suivre au doigt.
        val marge = ((if (tablette) 88 else 22) * d).toInt()
        val p = FrameLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            // En bas, la place de la provenance et du bouton de partage : la
            // carte ne passe pas dessous.
            setPadding(marge, (24 * d).toInt(), marge, (112 * d).toInt())
        }
        v.addView(p)
        porte = p

        // Le pied : la provenance de la carte montrée, puis ses boutons.
        val pied = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            ).apply { bottomMargin = (22 * d).toInt() }
        }
        // « Gardez le doigt sur la carte… » : voir [aide].
        aide(marge)?.also { pied.addView(it) }
        // « Gagnée le 3 novembre 2026 dans Wuertplaz » : voir
        // [CarteCarnet.provenance]. Remplie à chaque carte par [poser].
        provenance = TextView(ctx).apply {
            textSize = 13f
            setTextColor(0xF2FFFFFF.toInt())
            // Une ombre sous les lettres : la ligne tombe sur la grille
            // assombrie, à la hauteur des noms des vignettes.
            setShadowLayer(6f * d, 0f, 1f * d, 0xE6000000.toInt())
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(marge, 0, marge, (10 * d).toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }.also { pied.addView(it) }

        // Partager la carte montrée : un geste du joueur, la seule sortie du
        // carnet hors de l'appareil avec la cession. Voir [PartageCarte] et
        // [Cession].
        val boutons = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        // Partager une carte qu'on n'a pas gagnée dirait le contraire de ce
        // que l'image montre : pas de bouton sur un aperçu.
        if (!apercu) boutons.addView(pastille(ctx.getString(R.string.carte_partager)) {
            PartageCarte.partager(ctx, cartes[rang])
        }.also { boutonPartager = it })
        surCeder?.let { ceder ->
            boutons.addView(pastille(ctx.getString(R.string.carte_ceder)) {
                // Une carte verrouillée ne se cède pas : il faut d'abord lever
                // le verrou, d'un geste à part. Voir [Verrous].
                val c = cartes[rang]
                if (Verrous.est(ctx, c.carte.forme)) {
                    android.widget.Toast.makeText(ctx, R.string.carte_verrouillee_ceder, android.widget.Toast.LENGTH_LONG).show()
                } else ceder(c)
            }.apply {
                (layoutParams as LinearLayout.LayoutParams).marginStart = (12 * d).toInt()
                boutonCeder = this
            })
            // Le verrou n'a de sens que là où l'on peut céder.
            boutons.addView(verrou().also { boutonVerrou = it })
        }
        pied.addView(boutons)
        v.addView(pied)

        // Les flèches, sur tablette seulement : un téléphone n'a pas la marge
        // pour les poser sans couvrir la carte, et le glissé y suffit.
        if (tablette && cartes.size > 1) {
            flechePrecedente = fleche("‹", R.string.album_carte_precedente, -1, Gravity.START)
                .also { v.addView(it) }
            flecheSuivante = fleche("›", R.string.album_carte_suivante, 1, Gravity.END)
                .also { v.addView(it) }
        }

        voile = v
        hote.addView(v)
        FigerOrientation.tantQue(v)
        v.alpha = 0f
        v.animate().alpha(1f).setDuration(160).start()
        poser(0)
    }

    /**
     * Le bouton rond du verrou : 🔒 sur une carte verrouillée, 🔓 sinon.
     * Son état se met à jour à chaque carte, dans [montrerVerrou].
     */
    private fun verrou() = TextView(ctx).apply {
        textSize = 18f
        gravity = Gravity.CENTER
        val cote = (46 * d).toInt()
        layoutParams = LinearLayout.LayoutParams(cote, cote).apply { marginStart = (10 * d).toInt() }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            val forme = cartes[rang].carte.forme
            val pose = Verrous.basculer(ctx, forme)
            montrerVerrou()
            android.widget.Toast.makeText(
                ctx, if (pose) R.string.carte_verrou_pose else R.string.carte_verrou_leve,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    /** Le verrou et « Céder » de la carte montrée. */
    private fun montrerVerrou() {
        val bouton = boutonVerrou ?: return
        val verrouillee = Verrous.est(ctx, cartes[rang].carte.forme)
        bouton.text = if (verrouillee) "🔒" else "🔓"
        bouton.contentDescription = ctx.getString(
            if (verrouillee) R.string.carte_deverrouiller else R.string.carte_verrouiller
        )
        bouton.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(if (verrouillee) 0xFFB8860B.toInt() else Carnet.COULEUR)
            setStroke((1.5f * d).toInt(), 0x66FFFFFF)
        }
        // « Céder » pâlit sur une carte verrouillée, sans disparaître : on
        // comprend qu'il existe et pourquoi il ne répond pas.
        boutonCeder?.alpha = if (verrouillee) 0.45f else 1f
    }

    private fun pastille(libelle: String, action: () -> Unit) = TextView(ctx).apply {
        text = libelle
        textSize = 15f
        setTypeface(null, android.graphics.Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        val h = (22 * d).toInt()
        val vert = (11 * d).toInt()
        setPadding(h, vert, h, vert)
        background = GradientDrawable().apply {
            cornerRadius = 24f * d
            setColor(Carnet.COULEUR)
            setStroke((1.5f * d).toInt(), 0x66FFFFFF)
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun fleche(signe: String, @StringRes description: Int, pas: Int, cote: Int) =
        TextView(ctx).apply {
            text = signe
            textSize = 34f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            contentDescription = ctx.getString(description)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x33FFFFFF)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { feuilleter(pas) }
            layoutParams = FrameLayout.LayoutParams(
                (60 * d).toInt(), (60 * d).toInt(), Gravity.CENTER_VERTICAL or cote
            ).apply { marginStart = (14 * d).toInt(); marginEnd = (14 * d).toInt() }
        }

    /**
     * Pose la carte de rang [rang]. [sens] vaut 0 à l'ouverture, qui retourne
     * la carte, et ±1 quand on feuillette, où elle arrive du côté d'où l'on
     * tourne.
     */
    /**
     * Le halo de [rarete] autour de [carte], qui glisse à l'opposé de son
     * inclinaison : la carte penche d'un côté, sa lumière fuit de l'autre,
     * comme une lampe posée derrière elle. Il ne lit que `rotationX` et
     * `rotationY`, à chaque image, sans rien redessiner : un déplacement de
     * couche.
     */
    private fun halo(rarete: Rarete, carte: View): View {
        val course = 18f * d
        return HaloCarte(ctx, rarete, carte).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            val suivre = android.view.ViewTreeObserver.OnPreDrawListener {
                // Borné : pendant le retournement, rotationY passe par 90°.
                val x = -(carte.rotationY / Inclinaison.AMPLITUDE).coerceIn(-1f, 1f) * course +
                    carte.translationX
                // Plus la place de la carte, qui flotte sur trois axes : voir
                // [Inclinaison.balancer]. Sans cela, le halo restait planté
                // pendant que la carte dérivait devant lui.
                val y = (carte.rotationX / Inclinaison.AMPLITUDE).coerceIn(-1f, 1f) * course +
                    carte.translationY
                if (translationX != x) translationX = x
                if (translationY != y) translationY = y
                if (rotation != carte.rotation) rotation = carte.rotation
                // Pendant le retournement, la carte vue de profil n'a pas de
                // halo : il revient avec sa face.
                val a = (1f - kotlin.math.abs(carte.rotationY) / 90f).coerceIn(0f, 1f)
                if (alpha != a) alpha = a
                true
            }
            addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) { v.viewTreeObserver.addOnPreDrawListener(suivre) }
                override fun onViewDetachedFromWindow(v: View) { v.viewTreeObserver.removeOnPreDrawListener(suivre) }
            })
        }
    }

    private fun poser(sens: Int) {
        val p = porte ?: return
        val c = cartes[rang]
        // Une carte qu'on fait passer : le même souffle que dans la pochette.
        if (sens != 0) Sensations.jouer(p, Sensations.Geste.FEUILLETAGE)

        p.removeAllViews()
        p.translationX = 0f
        p.translationY = 0f
        voile?.background?.alpha = 255

        val carte = CarteCarnet.complete(ctx, c, apercu)
        carteMontree = carte
        posee = false
        (carte as? Carton)?.ajusteALaHauteur = true
        (carte as? CarteOrnee)?.avecAmbiance()
        // La carte ne ferme pas : on peut la lire. Un appui bref la retourne
        // sur la fiche du mot ; un doigt qui glisse la laisse à l'inclinaison.
        carte.isClickable = true
        dos = null
        retournee = false
        demiTour?.cancel()
        demiTour = null
        enRetournement = false
        carte.contentDescription = c.carte.forme + ". " + ctx.getString(R.string.dos_voir)
        carte.setOnTouchListener(FicheDuMot.Toucher(ctx) { if (posee) retourner() })
        // Le halo de son palier, derrière elle, comme dans la pochette.
        // Idée 11 de `IDEES-A-EXPLORER.md` : la rareté se voit avant
        // qu'on lise le cadre. Une commune n'en a pas, comme à l'ouverture.
        // Il déborde de la place de la carte, qu'elle remplit en largeur :
        // sans cela, il n'aurait de place qu'au-dessus et au-dessous.
        if (c.rarete.distinguee) {
            // La porte a des marges intérieures, qui rognaient la lueur.
            p.clipToPadding = false
            val deborde = (28 * d).toInt()
            p.addView(halo(c.rarete, carte), FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            ).apply { setMargins(-deborde, -deborde, -deborde, -deborde) })
        }
        p.addView(carte, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.CENTER
        ))

        montrerVerrou()

        provenance?.let { ligne ->
            val texte = if (apercu) null else CarteCarnet.provenance(ctx, c.carte)
            ligne.text = texte
            ligne.visibility = if (texte == null) View.INVISIBLE else View.VISIBLE
        }

        flechePrecedente?.alpha = if (rang > 0) 1f else 0.25f
        flecheSuivante?.alpha = if (rang < cartes.lastIndex) 1f else 0.25f

        carte.cameraDistance = 9000f * d
        // La carte tourne d'un bloc, comme une image : retournement, feuilletage
        // et inclinaison ne changent que l'angle, et sans couche chaque angle
        // refaisait tous ses tracés. Sur un Galaxy A21s (2026-10-12), le
        // retournement passait ainsi sous les 25 images par seconde.
        carte.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        // Pendant qu'elle arrive, la carte ne vit pas : voir [Carton.enPause].
        (carte as? Carton)?.enPause = true
        val armer = {
            // Une fois posée, la carte suit la main : le suivi ne s'arme qu'ici
            // pour ne pas écrire dans `rotationY` pendant le retournement.
            Inclinaison.suivre(carte)
            // Et tant que personne ne la touche, elle flotte un peu.
            Inclinaison.balancer(carte)
            (carte as? Carton)?.sensibleAuDoigt = true
            (carte as? Carton)?.enPause = false
            posee = true
            // Les voisines se préparent une fois la carte arrivée, et non
            // pendant qu'elle arrive : leurs paysages prenaient du calcul au
            // moment même du glissement.
            preparerVoisines(carte.width)
        }
        val lancer = {
            if (sens == 0) {
                // Une carte rare se retourne plus lentement et dépasse légèrement
                // son aplomb avant de se poser : le même geste, mais qui prend son
                // temps.
                carte.rotationY = -85f
                carte.animate().rotationY(0f)
                    .setDuration(if (c.rarete.distinguee) 470L else 360L)
                    .setInterpolator(
                        if (c.rarete.distinguee) OvershootInterpolator(1.4f)
                        else DecelerateInterpolator()
                    )
                    .withEndAction(armer)
                    .start()
            } else {
                carte.translationX = sens * p.width * 0.35f
                carte.rotationY = sens * 35f
                carte.alpha = 0f
                carte.animate().translationX(0f).rotationY(0f).alpha(1f)
                    .setDuration(240L)
                    .setInterpolator(DecelerateInterpolator())
                    .withEndAction(armer)
                    .start()
            }
        }
        // Le paysage et le métal se préparent en fond : la carte reste cachée,
        // puis se retourne d'un seul geste. Voir [CarteOrnee.attendreSaMatiere].
        //
        // Puis une image est dessinée **avant** le geste, la carte de profil
        // ou presque transparente : la toute première carte ouverte coûtait
        // 0,3 s de préparation graphique à cette image-là (Galaxy A21s,
        // 2026-10-12), et cette pause tombait au début du retournement, qui
        // sautait alors son premier tiers.
        val ornee = carte as? CarteOrnee
        chaud = true
        if (ornee != null) {
            carte.visibility = View.INVISIBLE
            ornee.attendreSaMatiere {
                if (sens == 0) carte.rotationY = -89f
                else carte.alpha = 0.01f
                carte.visibility = View.VISIBLE
                apresUneImage {
                    lancer()
                }
            }
        } else lancer()
    }

    /** [action] une fois l'image suivante dessinée. */
    private fun apresUneImage(action: () -> Unit) = uneImagePlusTard { if (ouvert) action() }

    /**
     * Prépare en fond les deux cartes voisines de celle qu'on regarde, pour
     * qu'un glissé de côté n'attende pas leur paysage et leur métal : voir
     * [CarteCarnet.preparer].
     */
    private fun preparerVoisines(largeurPx: Int) {
        val voisines = listOf(rang + 1, rang - 1).filter { it in cartes.indices }.map { cartes[it] }
        if (voisines.isEmpty() || largeurPx <= 0) return
        Thread({
            for (c in voisines) {
                try {
                    CarteCarnet.preparer(ctx, c, largeurPx)
                } catch (e: Throwable) {
                    // La voisine se préparera à son tour, au glissé.
                }
            }
        }, "voisines").apply { priority = Thread.MIN_PRIORITY }.start()
    }

    /** Passe à la carte voisine ; au bout de la liste, la carte revient en place. */
    fun feuilleter(pas: Int) {
        if (!ouvert) return
        val suivant = rang + pas
        if (suivant !in cartes.indices) {
            porte?.animate()?.translationX(0f)?.setDuration(200)?.start()
            voile?.background?.alpha = 255
            return
        }
        rang = suivant
        poser(pas)
        surChangement(rang)
    }

    /** [sensX] ou [sensY] non nul : la carte a été chassée d'un glissé, elle sort par ce côté. */
    fun fermer(sensX: Int = 0, sensY: Int = 0) {
        val v = voile ?: return
        voile = null
        demiTour?.cancel()
        demiTour = null
        val p = porte
        porte = null
        if ((sensX != 0 || sensY != 0) && p != null) {
            p.animate()
                .translationX(sensX * v.width.toFloat())
                .translationY(sensY * v.height.toFloat())
                .setDuration(200).setInterpolator(DecelerateInterpolator()).start()
        }
        v.animate().alpha(0f).setDuration(160)
            .withEndAction { hote.removeView(v) }.start()
        surFermeture()
    }

    /**
     * La phrase d'aide sous la carte : « Gardez le doigt sur la carte pour
     * l'incliner. Glissez de côté pour la suivante. » Les deux gestes
     * existent depuis le portage du théâtre de papier et rien ne les
     * annonçait. Montrée aux [FOIS_AIDE] premières ouvertures du lecteur
     * seulement. Rien quand le téléphone demande des animations réduites,
     * puisque la carte ne s'y incline pas.
     *
     * Le texte de LuxKeyb parle d'abord du retournement sur la fiche du mot,
     * que le carnet créole n'a pas encore : on ne promet ici que ce que la
     * carte sait faire.
     */
    private fun aide(marge: Int): TextView? {
        if (Pochette.animationsReduites(ctx)) return null
        val prefs = ctx.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
        val vues = prefs.getInt(CLE_AIDE, 0)
        if (vues >= FOIS_AIDE) return null
        prefs.edit().putInt(CLE_AIDE, vues + 1).apply()
        return TextView(ctx).apply {
            text = ctx.getString(R.string.carte_aide_gestes)
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.ITALIC)
            setTextColor(0xCCFFFFFF.toInt())
            setShadowLayer(6f * d, 0f, 1f * d, 0xE6000000.toInt())
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(marge, 0, marge, (6 * d).toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            aideGestes = this
        }
    }

    /**
     * Retourne la carte montrée : la face cède la place à la fiche du mot, ou
     * l'inverse, d'un seul demi-tour. Le geste est asymétrique, comme une
     * carte qu'on retourne d'une chiquenaude : un coup sec jusqu'au profil
     * ([COUP_SEC_MS]), puis une longue glissade qui ralentit jusqu'à plat
     * ([GLISSADE_MS]). Voir [angleDemiTour].
     *
     * Pendant le demi-tour seulement, la caméra se rapproche (de celle
     * d'[Inclinaison] à [CAMERA_DEMI_TOUR] au profil) : la carte se lit comme
     * un objet qui tourne, son bord proche plus haut que l'autre, et non
     * comme une image qui rétrécit. À plat, la caméra n'a aucun effet : elle
     * revient donc sans saut.
     */
    fun retourner() {
        val p = porte ?: return
        val carte = carteMontree ?: return
        if (enRetournement || carte.width <= 0) return
        val c = cartes[rang]
        val fiche = dos ?: FicheDuMot.vue(
            ctx, c, carte.width, carte.height,
            surFicheComplete = surFicheComplete?.let { ouvrir -> { ouvrir(c) } },
            apercu = apercu
        ) { retourner() }.also {
            it.cameraDistance = carte.cameraDistance
            it.visibility = View.GONE
            p.addView(it)
            dos = it
        }
        val (part, vient) = if (retournee) fiche to carte else carte to fiche
        enRetournement = true
        Sensations.jouer(carte, Sensations.Geste.RETOURNEMENT)
        if (!retournee) Inclinaison.figer(carte, true)
        // Le retournement est appris : la phrase d'aide s'en va pour de bon.
        aideGestes?.let { a ->
            aideGestes = null
            a.animate().alpha(0f).setDuration(200).withEndAction { a.visibility = View.GONE }.start()
            ctx.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
                .edit().putInt(CLE_AIDE, FOIS_AIDE).apply()
        }
        val anime = !Pochette.animationsReduites(ctx)
        part.animate().cancel()
        vient.animate().cancel()
        val camera = part.cameraDistance
        val proche = CAMERA_DEMI_TOUR * d
        val depart = part.rotationY
        var bascule = false
        val finir = {
            demiTour = null
            if (!bascule) {
                part.visibility = View.INVISIBLE
                part.rotationY = 0f
                vient.visibility = View.VISIBLE
            }
            vient.rotationY = 0f
            part.cameraDistance = camera
            vient.cameraDistance = camera
            retournee = !retournee
            enRetournement = false
            if (!retournee) Inclinaison.figer(carte, false)
            // Le pied ne parle que de la face : au dos, la provenance est
            // dans la fiche.
            provenance?.alpha = if (retournee) 0f else 1f
        }
        if (!anime) { finir(); return }
        val a = android.animation.ValueAnimator.ofFloat(0f, 1f)
        a.duration = COUP_SEC_MS + GLISSADE_MS
        a.interpolator = android.view.animation.LinearInterpolator()
        a.addUpdateListener { va ->
            val angle = angleDemiTour(va.animatedFraction * a.duration)
            // La caméra au plus près quand la carte est de profil.
            val cam = camera + (proche - camera) * kotlin.math.sin(Math.PI * angle / 180.0).toFloat()
            if (angle < 90f) {
                // La carte partait parfois d'un reste d'inclinaison : il
                // s'efface pendant le coup sec.
                part.cameraDistance = cam
                part.rotationY = depart * (1f - angle / 90f) + angle
            } else {
                if (!bascule) {
                    bascule = true
                    part.visibility = View.INVISIBLE
                    part.rotationY = 0f
                    part.cameraDistance = camera
                    vient.visibility = View.VISIBLE
                }
                vient.cameraDistance = cam
                vient.rotationY = angle - 180f
            }
        }
        a.addListener(object : android.animation.AnimatorListenerAdapter() {
            private var annule = false
            override fun onAnimationCancel(animation: android.animation.Animator) { annule = true }
            override fun onAnimationEnd(animation: android.animation.Animator) {
                // Annulé : une autre carte a pris la place, celle-ci est jetée.
                if (!annule) finir()
            }
        })
        demiTour = a
        a.start()
    }

    companion object {
        private const val PREFS = "lecteur_cartes"

        /** Du départ au profil : le coup sec, qui accélère. */
        const val COUP_SEC_MS = 80L

        /** Du profil à plat : la glissade, qui ralentit longtemps. */
        const val GLISSADE_MS = 330L

        /** La caméra au profil, en dp : assez près pour une perspective franche. */
        const val CAMERA_DEMI_TOUR = 3000f

        /**
         * L'angle du demi-tour, de 0 à 180°, [ms] après son départ. De 0 à
         * 90° en [COUP_SEC_MS], en accélérant (carré du temps) ; puis de 90 à
         * 180° en [GLISSADE_MS], en ralentissant (quartique inversée) : la
         * carte arrive vite au profil, où elle ne se voit pas, et passe le
         * plus clair du geste à se poser.
         */
        fun angleDemiTour(ms: Float): Float {
            if (ms <= 0f) return 0f
            if (ms < COUP_SEC_MS) {
                val t = ms / COUP_SEC_MS
                return 90f * t * t
            }
            val u = ((ms - COUP_SEC_MS) / GLISSADE_MS).coerceAtMost(1f)
            val reste = 1f - u
            return 90f + 90f * (1f - reste * reste * reste * reste)
        }

        private const val CLE_AIDE = "aide_gestes_vue"
        /** Le nombre d'ouvertures du lecteur qui montrent la phrase d'aide. */
        const val FOIS_AIDE = 3

        /** Une carte complète a-t-elle déjà été dessinée dans ce processus ? */
        @Volatile
        private var chaud = false

        /**
         * Dessine une fois, presque transparente et sous tout le reste, une
         * carte complète dans [hote], puis la retire.
         *
         * La toute première carte ouverte depuis le lancement de l'appli
         * attendait 0,3 à 0,7 s de préparation graphique avant de se
         * retourner, les suivantes non (Galaxy A21s, 2026-10-12). Le carnet
         * appelle ceci pendant son écran de chargement, où cette attente ne
         * se voit pas.
         */
        fun prechauffer(hote: FrameLayout, c: ContenuCarte) {
            if (chaud) return
            chaud = true
            val ctx = hote.context
            val d = ctx.resources.displayMetrics.density
            val carte = CarteCarnet.complete(ctx, c)
            val ornee = carte as? CarteOrnee ?: return
            ornee.ajusteALaHauteur = true
            ornee.avecAmbiance()
            carte.alpha = 0.01f
            carte.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            carte.setLayerType(View.LAYER_TYPE_HARDWARE, null)
            carte.visibility = View.INVISIBLE
            val marge = (22 * d).toInt()
            hote.addView(carte, 0, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ).apply { setMargins(marge, (24 * d).toInt(), marge, (84 * d).toInt()) })
            ornee.attendreSaMatiere {
                carte.visibility = View.VISIBLE
                uneImagePlusTard { hote.removeView(carte) }
            }
        }
    }
}

/** [action] une fois l'image suivante dessinée. */
private fun uneImagePlusTard(action: () -> Unit) {
    val ch = android.view.Choreographer.getInstance()
    ch.postFrameCallback { ch.postFrameCallback { action() } }
}

/**
 * Une lueur à la couleur du palier, qui épouse le contour de [carte].
 *
 * Le halo radial de la pochette ([HaloRarete]) est fait pour une carte qui
 * arrive au milieu du noir ; derrière une carte ouverte qui prend toute la
 * largeur, il ne dépassait presque plus. Celle-ci suit le bord : un liseré
 * flou qui déborde du cadre d'une vingtaine de dp.
 *
 * Elle est peinte une fois, en quart de résolution (le flou n'a pas besoin
 * de plus), puis seulement recopiée : rien ne se recalcule quand la carte
 * penche, puisque c'est la vue entière qui glisse.
 */
class HaloCarte(context: Context, private val rarete: Rarete, private val carte: View) : View(context) {

    private var image: android.graphics.Bitmap? = null
    private val cadre = android.graphics.Rect()
    private val cible = android.graphics.RectF()
    private val pinceau = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)

    override fun onDraw(canvas: android.graphics.Canvas) {
        if (carte.width <= 0 || width <= 0) return
        // La carte est sa voisine : ses coordonnées sont celles du parent.
        val r = android.graphics.Rect(carte.left - left, carte.top - top, carte.right - left, carte.bottom - top)
        if (image == null || r != cadre) {
            cadre.set(r)
            image = peindre()
        }
        val b = image ?: return
        cible.set(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawBitmap(b, null, cible, pinceau)
    }

    private fun peindre(): android.graphics.Bitmap? {
        val e = 4f
        val l = (width / e).toInt().coerceAtLeast(1)
        val h = (height / e).toInt().coerceAtLeast(1)
        val b = android.graphics.Bitmap.createBitmap(l, h, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(b)
        val d = resources.displayMetrics.density / e
        val tres = rarete == Rarete.TRES_RARE
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = rarete.couleur
            alpha = if (tres) 235 else 190
            maskFilter = android.graphics.BlurMaskFilter((if (tres) 26f else 20f) * d, android.graphics.BlurMaskFilter.Blur.NORMAL)
        }
        val bord = android.graphics.RectF(cadre.left / e, cadre.top / e, cadre.right / e, cadre.bottom / e)
        bord.inset(-4f * d, -4f * d)
        c.drawRoundRect(bord, 18f * d, 18f * d, p)
        if (tres) {
            // Un second voile, plus large et plus pâle : l'éclat d'une très rare.
            p.color = android.graphics.Color.WHITE
            p.alpha = 70
            p.maskFilter = android.graphics.BlurMaskFilter(44f * d, android.graphics.BlurMaskFilter.Blur.NORMAL)
            c.drawRoundRect(bord, 18f * d, 18f * d, p)
        }
        return b
    }
}
