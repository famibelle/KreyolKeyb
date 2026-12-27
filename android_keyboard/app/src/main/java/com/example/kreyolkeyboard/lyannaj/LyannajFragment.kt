package com.example.kreyolkeyboard.lyannaj

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Space
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kreyolkeyboard.DeuxColonnes
import com.example.kreyolkeyboard.Encres
import com.example.kreyolkeyboard.LargeurLecture
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.table.Gerbe
import com.example.kreyolkeyboard.table.Perles
import com.example.kreyolkeyboard.table.TableDeJeu
import com.example.kreyolkeyboard.voyage.Voyage

/**
 * Fragment « Lyannaj » : on relie d'un trait des lettres posées en rond pour
 * écrire les mots cachés de la grille, sur la table de jeu commune.
 *
 * Le bandeau entre les mots et la roue dit une chose à la fois : le mot qu'on
 * trace, ce qu'il vaut, et sinon le **sens français du mot cherché**. Sans lui
 * le jeu ne serait qu'un anagramme : avec lui, c'est le mot qu'on devine.
 */
class LyannajFragment : Fragment() {

    /** Ce qui doit survivre à une rotation : la partie, pas l'écran. */
    class Partie : ViewModel() {
        var session: LyannajSession? = null
        var difficulte = CrosswordDifficulty.FACILE
        /** Le mot dont le bandeau donne le sens. */
        var choisi: String? = null
        val neuves = mutableSetOf<String>()
        var finie = false
        var bilanFerme = false
    }

    private val memoire by lazy { ViewModelProvider(this)[Partie::class.java] }
    private val session get() = memoire.session

    private var rootView: ScrollView? = null
    private lateinit var tvProgres: TextView
    private lateinit var perles: Perles
    private lateinit var tvEnPlus: TextView
    private lateinit var ligneDifficulte: LinearLayout
    private lateinit var grille: LinearLayout
    private lateinit var bandeau: TextView
    private lateinit var roue: RoueDeLettres
    private lateinit var btnMelanger: View
    private lateinit var btnIndice: View
    private lateinit var btnSuite: Button

    /** Les cases de chaque mot, et le cadre qui les porte. */
    private val cases = HashMap<String, List<TextView>>()
    private val cadres = HashMap<String, View>()

    private var retourAuSens: Runnable? = null
    private var pochette: View? = null
    private var bilan: android.app.Dialog? = null

    private val couleurJeu = JeuCarte.LYANNAJ.couleur

    private fun dp(v: Float): Int = TableDeJeu.dp(requireContext(), v)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        // Une étape du voyage s'ouvre à sa difficulté.
        if (savedInstanceState == null) Voyage.palierDemande(ctx, JeuCarte.LYANNAJ)
            ?.let { memoire.difficulte = CrosswordDifficulty.fromLevel(it) }
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
            clipChildren = false
        }

        val enTete = TableDeJeu.enTete(
            ctx, "🔗 Lyannaj", couleurJeu,
            regles = { TableDeJeu.montrerRegles(ctx, texteDesRegles()) },
            nouvelle = { demanderNouvelleRoue() }
        )
        colonne.addView(enTete)

        tvProgres = TableDeJeu.compteur(ctx)
        perles = Perles(ctx, couleurJeu)
        tvEnPlus = TableDeJeu.compteur(ctx, gras = true)
        val progression = TableDeJeu.ligneProgression(ctx, tvProgres, perles, tvEnPlus)
        colonne.addView(progression)

        ligneDifficulte = TableDeJeu.segments(ctx)
        CrosswordDifficulty.values().forEach { niveau ->
            ligneDifficulte.addView(TableDeJeu.segment(ctx).apply {
                text = niveau.label
                tag = niveau
                setOnClickListener { if (niveau != memoire.difficulte || memoire.finie) demanderNouvelleRoue(niveau) }
            })
        }
        colonne.addView(ligneDifficulte)

        // Les mots cachés, le bandeau et la roue sur un seul tapis : l'œil va
        // de l'un à l'autre à chaque mot, et tout doit tenir sur un écran.
        val tapis = TableDeJeu.tapis(ctx, couleurJeu)
        grille = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            clipChildren = false
            clipToPadding = false
        }
        tapis.addView(grille, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        bandeau = TextView(ctx).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(14f), dp(4f), dp(14f), dp(4f))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        // Deux lignes réservées : la roue ne bouge pas sous le doigt quand un
        // sens en prend une ou deux.
        tapis.addView(FrameLayout(ctx).apply {
            clipChildren = false
            minimumHeight = dp(56f)
            addView(bandeau, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER
            ))
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(4f); bottomMargin = dp(4f) })

        roue = RoueDeLettres(
            ctx,
            surTrace = { surTrace(it) },
            surMot = { proposer(it) },
            complet = { mot -> session?.let { mot in it.roue.cibles && !it.resolu(mot) } == true }
        )
        btnMelanger = boutonDeCoin(ctx, "🔀", "Mélanger") { melanger() }
        btnIndice = boutonDeCoin(ctx, "💡", "Indice") { donnerUnIndice() }
        // Les deux actions dans les coins que le rond laisse vides.
        val plateau = FrameLayout(ctx).apply {
            addView(roue, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER
            ))
            addView(btnMelanger, FrameLayout.LayoutParams(dp(62f), dp(50f), Gravity.BOTTOM or Gravity.START))
            addView(btnIndice, FrameLayout.LayoutParams(dp(62f), dp(50f), Gravity.BOTTOM or Gravity.END))
        }

        btnSuite = TableDeJeu.boutonPlein(ctx, getString(R.string.bilan_rejouer), couleurJeu).apply {
            visibility = View.GONE
            setOnClickListener { nouvelleRoue() }
        }

        if (DeuxColonnes.actives(ctx)) {
            // Tablette couchée : les mots à gauche, la roue à droite.
            val tapisRoue = TableDeJeu.tapis(ctx, couleurJeu)
            tapisRoue.addView(plateau, pleineLargeur())
            colonne.addView(tapis)
            colonne.addView(tapisRoue)
            colonne.addView(btnSuite)
            DeuxColonnes.repartir(
                colonne, enHaut = listOf(enTete, progression, ligneDifficulte), aGauche = listOf(tapis)
            )
        } else {
            tapis.addView(plateau, pleineLargeur())
            colonne.addView(tapis)
            colonne.addView(btnSuite)
        }

        return ScrollView(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
            addView(colonne)
            this@LyannajFragment.rootView = this
            // Comme les autres jeux : ce post() peut passer après un
            // changement d'onglet, le fragment n'étant plus attaché.
            post {
                if (isAdded && this@LyannajFragment.rootView != null) {
                    if (session == null) nouvelleRoue() else reprendre()
                }
            }
        }
    }

    private fun pleineLargeur() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    /** Un petit bouton blanc, son signe au-dessus de son nom. */
    private fun boutonDeCoin(ctx: Context, signe: String, nom: String, action: () -> Unit): View =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                cornerRadius = dp(14f).toFloat()
                setColor(Color.WHITE)
                setStroke(dp(1.5f), couleurJeu)
            }
            contentDescription = nom
            addView(TextView(ctx).apply {
                text = signe
                textSize = 17f
                includeFontPadding = false
                gravity = Gravity.CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
            addView(TextView(ctx).apply {
                text = nom
                textSize = 11f
                maxLines = 1
                includeFontPadding = false
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setTextColor(couleurJeu)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
            setOnClickListener { action() }
        }

    private fun texteDesRegles(): String =
        "Les mots cachés s'écrivent tous avec les lettres de la roue, chacune ne " +
            "servant qu'une fois par mot. Posez le doigt sur une lettre et glissez " +
            "jusqu'aux suivantes, dans l'ordre : le mot se propose quand vous levez le " +
            "doigt. Revenez en arrière pour défaire la dernière lettre.\n\n" +
            "Vous pouvez aussi toucher les lettres une à une, puis retoucher la dernière.\n\n" +
            "Le bandeau donne le sens français d'un mot. Touchez une autre rangée de " +
            "cases pour lire le sien.\n\n" +
            "« Indice » écrit une lettre du mot choisi. « Mélanger » change l'ordre " +
            "des lettres.\n\n" +
            "Chaque mot trouvé rejoint votre carnet, même s'il n'était pas demandé. " +
            "Un mot que les indices ont écrit en entier ne donne pas de carte.\n\n" +
            "« Lyannaj » veut dire lien, liaison, solidarité.\n\n" +
            "Traductions et vocabulaire :\n" + TranslationDictionary.attribution(requireContext())

    // --- La partie ---------------------------------------------------------

    private fun demanderNouvelleRoue(niveau: CrosswordDifficulty = memoire.difficulte) {
        val s = session
        val commencee = s != null && !memoire.finie &&
            (s.trouves.isNotEmpty() || s.enPlus.isNotEmpty() || s.indices > 0)
        TableDeJeu.demanderNouvellePartie(requireContext(), commencee) {
            if (isAdded) { memoire.difficulte = niveau; nouvelleRoue() }
        }
    }

    private fun nouvelleRoue() {
        val ctx = context ?: return
        annulerRetour()
        enleverPochette()
        val tiree = LyannajData.tirer(ctx, memoire.difficulte)
        if (tiree == null) {
            // Un dictionnaire absent se dit : pas de mots de secours, qui
            // feraient passer une livraison cassée pour un jeu.
            roue.actif = false
            btnMelanger.visibility = View.GONE
            btnIndice.visibility = View.GONE
            bandeau.text = "Les mots du jeu n'ont pas pu être lus."
            return
        }
        memoire.session = LyannajSession(tiree)
        memoire.choisi = tiree.cibles.first()
        memoire.neuves.clear()
        memoire.finie = false
        memoire.bilanFerme = false
        installer()
    }

    private fun reprendre() {
        installer()
        if (memoire.finie) {
            // La pochette ne se rouvre pas : ses cartes sont au carnet.
            if (memoire.bilanFerme) proposerDeRejouer() else montrerLeBilan()
        }
    }

    /** Redessine tout l'écran d'après la partie. */
    private fun installer() {
        val s = session ?: return
        for (i in 0 until ligneDifficulte.childCount) (ligneDifficulte.getChildAt(i) as Button).let {
            TableDeJeu.marquerSegment(it, it.tag == memoire.difficulte, couleurJeu)
            it.isSelected = it.tag == memoire.difficulte
        }
        construireGrille(s)
        roue.montrer(s.ordre)
        roue.actif = !memoire.finie
        val jeu = if (memoire.finie) View.GONE else View.VISIBLE
        btnMelanger.visibility = jeu
        btnIndice.visibility = jeu
        btnSuite.visibility = View.GONE
        peindre()
        montrerLeSens()
    }

    /** Les mots en rangées de cases, deux courts par ligne quand ils y tiennent. */
    private fun construireGrille(s: LyannajSession) {
        val ctx = requireContext()
        grille.removeAllViews()
        cases.clear()
        cadres.clear()
        val ecran = LargeurLecture.largeurEcran(ctx).let { if (DeuxColonnes.actives(ctx)) it / 2 else it }
        val place = ecran - 2 * dp(16f) - 2 * dp(12f)
        val ecart = dp(3f)
        val marge = dp(5f)
        val plusLong = s.roue.cibles.maxOf { it.length }
        val cote = minOf(dp(32f), (place - 2 * marge) / plusLong - ecart)
        fun largeur(mot: String) = mot.length * (cote + ecart) - ecart + 2 * marge
        val entre = dp(6f)

        var ligne: LinearLayout? = null
        var reste = 0
        s.roue.cibles.forEach { mot ->
            val l = largeur(mot)
            if (ligne == null || reste < l + entre) {
                ligne = LinearLayout(ctx).apply {
                    gravity = Gravity.CENTER
                    clipChildren = false
                }
                grille.addView(ligne)
                reste = place - l
            } else {
                ligne!!.addView(Space(ctx), LinearLayout.LayoutParams(entre, 1))
                reste -= l + entre
            }
            val cadre = LinearLayout(ctx).apply {
                setPadding(marge, marge, marge, marge)
                clipChildren = false
                setOnClickListener { choisir(mot) }
            }
            cases[mot] = mot.indices.map { i ->
                TextView(ctx).apply {
                    gravity = Gravity.CENTER
                    textSize = 18f
                    setTypeface(null, Typeface.BOLD)
                    includeFontPadding = false
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    cadre.addView(this, LinearLayout.LayoutParams(cote, dp(38f)).apply {
                        if (i > 0) marginStart = ecart
                    })
                }
            }
            cadres[mot] = cadre
            ligne!!.addView(cadre)
        }
    }

    private fun peindre() {
        val s = session ?: return
        val ctx = context ?: return
        s.roue.cibles.forEach { mot ->
            val trouve = mot in s.trouves
            val donnees = if (s.resolu(mot)) mot.length else s.lettresDonnees(mot)
            cases[mot]?.forEachIndexed { i, case ->
                case.text = if (i < donnees) mot[i].uppercase() else ""
                case.background = if (trouve) TableDeJeu.tuile(ctx, Color.parseColor("#C8E6C9")) else TableDeJeu.creux(ctx, 6f)
                case.setTextColor(Color.parseColor(if (trouve) "#1B5E20" else TableDeJeu.GRAVEE))
                case.setPadding(0, 0, 0, dp(3f))
            }
            cadres[mot]?.apply {
                background = if (mot == memoire.choisi && !memoire.finie) GradientDrawable().apply {
                    cornerRadius = dp(10f).toFloat()
                    setColor(Color.WHITE)
                    setStroke(dp(1.5f), couleurJeu)
                } else null
                // Un fond peut reprendre le rembourrage : on le redonne.
                setPadding(dp(5f), dp(5f), dp(5f), dp(5f))
                contentDescription = when {
                    s.resolu(mot) -> mot
                    donnees > 0 -> "Mot de ${mot.length} lettres, commence par ${mot.take(donnees)}"
                    else -> "Mot de ${mot.length} lettres"
                }
            }
        }
        val faits = s.trouves.size + s.montres.size
        tvProgres.text = "$faits / ${s.roue.cibles.size}"
        perles.montrer(
            // D'abord les mots trouvés, puis ceux que l'indice a aidés.
            s.roue.cibles.filter { s.resolu(it) }
                .map { if (it in s.trouves && s.lettresDonnees(it) == 0) Perles.Etat.JUSTE else Perles.Etat.APRES_ESSAI }
                .sorted() + List(s.roue.cibles.size - faits) { Perles.Etat.A_VENIR },
            -1
        )
        tvEnPlus.text = if (s.enPlus.isEmpty()) "" else "+${s.enPlus.size}"
        tvEnPlus.contentDescription = if (s.enPlus.isEmpty()) null else "${s.enPlus.size} mots en plus"
    }

    private fun choisir(mot: String) {
        if (memoire.finie) return
        memoire.choisi = mot
        roue.effacer()
        peindre()
        montrerLeSens()
    }

    // --- Le bandeau --------------------------------------------------------

    private fun habiller(fond: Int, bord: Int, encre: Int) {
        bandeau.background = GradientDrawable().apply {
            cornerRadius = dp(18f).toFloat()
            setColor(fond)
            setStroke(dp(1f), bord)
        }
        bandeau.setTextColor(encre)
        bandeau.setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
    }

    /** L'état de repos : le sens du mot choisi, ou le mot et son sens s'il est résolu. */
    private fun montrerLeSens() {
        annulerRetour()
        val s = session ?: return
        val ctx = context ?: return
        val mot = memoire.choisi ?: return
        val sens = TranslationDictionary.traduire(ctx, mot)
        habiller(Color.WHITE, Color.parseColor(TableDeJeu.FILET), Color.parseColor(TableDeJeu.ENCRE))
        bandeau.textSize = 15f
        bandeau.setTypeface(null, Typeface.NORMAL)
        bandeau.text = if (s.resolu(mot)) Gerbe.motEtSens(mot, sens) else "${mot.length} lettres : $sens"
    }

    private fun dire(texte: CharSequence) {
        annulerRetour()
        habiller(Color.WHITE, Color.parseColor(TableDeJeu.FILET), Color.parseColor(TableDeJeu.ENCRE))
        bandeau.textSize = 15f
        bandeau.setTypeface(null, Typeface.NORMAL)
        bandeau.text = texte
        val r = Runnable { retourAuSens = null; if (isAdded && rootView != null) montrerLeSens() }
        retourAuSens = r
        rootView?.postDelayed(r, 2_600L)
    }

    private fun annulerRetour() {
        retourAuSens?.let { rootView?.removeCallbacks(it) }
        retourAuSens = null
    }

    private fun surTrace(trace: String) {
        if (trace.isEmpty()) { montrerLeSens(); return }
        annulerRetour()
        habiller(couleurJeu, couleurJeu, Color.WHITE)
        bandeau.textSize = 22f
        bandeau.setTypeface(null, Typeface.BOLD)
        bandeau.text = trace.uppercase()
        Sensations.jouer(roue, Sensations.Geste.LETTRE)
    }

    // --- Les coups ---------------------------------------------------------

    private fun proposer(mot: String) {
        val s = session ?: return
        val ctx = context ?: return
        if (memoire.finie) return
        val sens = TranslationDictionary.traduire(ctx, mot)
        val vert = Color.parseColor(Encres.VERT)
        when (s.essayer(mot)) {
            LyannajSession.Verdict.TROUVE -> {
                encarter(mot)
                if (memoire.choisi == mot || memoire.choisi == null) choisirLeSuivant()
                peindre()
                dire(Gerbe.motEtSens(mot, sens, vert))
                Sensations.jouer(roue, Sensations.Geste.MOT_TROUVE)
                feter(mot)
                if (s.finie) terminer()
            }
            LyannajSession.Verdict.EN_PLUS -> {
                encarter(mot)
                peindre()
                dire(android.text.TextUtils.concat("Un mot en plus ! ", Gerbe.motEtSens(mot, sens, vert)))
                Sensations.jouer(roue, Sensations.Geste.MOT_TROUVE)
                if (!Pochette.animationsReduites(ctx)) Gerbe.sauter(tvEnPlus)
            }
            LyannajSession.Verdict.DEJA_TROUVE, LyannajSession.Verdict.DEJA_EN_PLUS ->
                dire(android.text.TextUtils.concat("Déjà fait : ", Gerbe.motEtSens(mot, sens)))
            LyannajSession.Verdict.INCONNU -> {
                // Ni rouge ni son : le bandeau se secoue, on réessaie.
                dire("« $mot » n'est pas dans la grille")
                Sensations.jouer(roue, Sensations.Geste.ESSAI_RATE)
                if (!Pochette.animationsReduites(ctx)) {
                    val d = resources.displayMetrics.density
                    ObjectAnimator.ofFloat(bandeau, View.TRANSLATION_X, 0f, -8 * d, 6 * d, -4 * d, 0f)
                        .setDuration(280).start()
                }
            }
        }
    }

    private fun choisirLeSuivant() {
        val s = session ?: return
        memoire.choisi = s.roue.cibles.firstOrNull { !s.resolu(it) } ?: memoire.choisi
    }

    private fun feter(mot: String) {
        if (Pochette.animationsReduites(requireContext())) return
        val lettres = cases[mot] ?: return
        Gerbe.vague(lettres, true)
        val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
        val boite = Gerbe.boite(lettres) ?: return
        Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
    }

    private fun melanger() {
        val s = session ?: return
        if (memoire.finie) return
        s.melanger()
        roue.effacer()
        roue.montrer(s.ordre)
    }

    private fun donnerUnIndice() {
        val s = session ?: return
        if (memoire.finie) return
        roue.effacer()
        if (memoire.choisi?.let { s.resolu(it) } != false) choisirLeSuivant()
        val mot = memoire.choisi ?: return
        if (!s.donnerUneLettre(mot)) return
        Sensations.jouer(roue, Sensations.Geste.LETTRE)
        val montre = mot in s.montres
        if (montre) choisirLeSuivant()
        peindre()
        if (montre) dire(Gerbe.motEtSens(mot, TranslationDictionary.traduire(requireContext(), mot))) else montrerLeSens()
        if (s.finie) terminer()
    }

    /** Verse au carnet un mot relié par le joueur. */
    private fun encarter(mot: String) {
        val ctx = context ?: return
        if (Carnet.ajouter(ctx, mot, JeuCarte.LYANNAJ)) memoire.neuves.add(mot)
    }

    // --- La fin ------------------------------------------------------------

    /** Les cartes d'abord, le bilan ensuite, comme dans les autres jeux. */
    private fun terminer() {
        val s = session ?: return
        memoire.finie = true
        roue.actif = false
        btnMelanger.visibility = View.GONE
        btnIndice.visibility = View.GONE
        peindre()
        val gagnes = s.trouves.toList() + s.enPlus
        Voyage.surPartieFinie(requireContext(), JeuCarte.LYANNAJ, memoire.difficulte.level, gagnes.size)
        Sensations.jouer(roue, Sensations.Geste.GRILLE_FINIE)
        enleverPochette()
        Pochette.ouvrir(
            fragment = this,
            jeu = JeuCarte.LYANNAJ,
            formes = gagnes,
            neuves = HashSet(memoire.neuves),
            encoreValide = { session === s },
            surVue = { pochette = it },
            surFin = { if (isAdded && session === s) montrerLeBilan() }
        )
    }

    private fun montrerLeBilan() {
        val ctx = context ?: return
        val s = session ?: return
        val n = s.trouves.size
        bilan?.dismiss()
        bilan = BilanPartie.montrer(
            context = ctx,
            titre = if (n * 2 >= s.roue.cibles.size) "Bravo !" else "Encore un effort",
            message = when {
                n == 0 -> "Aucun mot relié cette fois."
                s.enPlus.isEmpty() -> "La grille est complète."
                s.enPlus.size == 1 -> "La grille est complète, avec un mot en plus."
                else -> "La grille est complète, avec ${s.enPlus.size} mots en plus."
            },
            score = n,
            sur = s.roue.cibles.size,
            cases = listOf(
                BilanPartie.Case("${s.enPlus.size}", getString(R.string.bilan_mots_en_plus)),
                BilanPartie.Case("${s.indices}", getString(R.string.bilan_indices)),
                BilanPartie.Case("${memoire.neuves.size}", getString(R.string.bilan_cartes_neuves))
            ),
            mots = (s.roue.cibles + s.enPlus).map {
                BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it).orEmpty())
            },
            relire = null,
            rejouer = { if (isAdded) nouvelleRoue() },
            fermer = {
                memoire.bilanFerme = true
                if (isAdded && rootView != null) proposerDeRejouer()
            },
            nbEtoiles = if (n == 0) null else BilanPartie.etoilesPourReprises(s.indices),
            couleur = couleurJeu
        )
    }

    private fun proposerDeRejouer() {
        btnSuite.visibility = View.VISIBLE
    }

    private fun enleverPochette() {
        pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
        pochette = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        annulerRetour()
        bilan?.dismiss()
        bilan = null
        enleverPochette()
        cases.clear()
        cadres.clear()
        rootView = null
    }
}
