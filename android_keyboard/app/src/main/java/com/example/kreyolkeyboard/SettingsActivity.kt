package com.example.kreyolkeyboard

import android.Manifest
import android.animation.ValueAnimator
import android.content.ClipData
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.view.Window
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kreyolkeyboard.gamification.CreoleLevels
import com.example.kreyolkeyboard.gamification.LevelUpNotifier
import com.example.kreyolkeyboard.gamification.MotDuJour
import android.content.Intent
import android.content.SharedPreferences
import android.database.ContentObserver
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.CountDownTimer
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.*
import kotlin.random.Random
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseData
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseSession
import com.example.kreyolkeyboard.crossword.CrosswordData
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.crossword.CrosswordGrid
import com.example.kreyolkeyboard.crossword.CrosswordSession
import com.example.kreyolkeyboard.wordsearch.WordSearchGenerator
import com.example.kreyolkeyboard.wordsearch.WordSearchPuzzle
import com.example.kreyolkeyboard.wordsearch.WordSearchWord
import com.example.kreyolkeyboard.wordsearch.WordSearchDifficulty
import com.example.kreyolkeyboard.wordsearch.WordSearchThemes
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import com.example.kreyolkeyboard.mokarenaj.MoKarenajData
import com.example.kreyolkeyboard.mokarenaj.MoKarenajRow
import com.example.kreyolkeyboard.mokarenaj.LetterState
import com.example.kreyolkeyboard.mokarenaj.color
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.core.content.FileProvider
import java.io.FileOutputStream
import android.widget.Toast
import android.widget.GridView
import android.widget.ScrollView
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.BoiteFragment
import com.example.kreyolkeyboard.carnet.Booster
import com.example.kreyolkeyboard.carnet.CarteAccueil
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarnetFragment
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.table.Gerbe
import com.example.kreyolkeyboard.table.Glisser
import com.example.kreyolkeyboard.table.Perles
import com.example.kreyolkeyboard.table.TableDeJeu
import com.example.kreyolkeyboard.table.Trou

class SettingsActivity : AppCompatActivity() {
    /**
     * Le jeu ouvert dans l'onglet Jé (rang dans `GamesFragment.jeux`), ou -1.
     *
     * Tenu par l'activité et non par le fragment : c'est elle qui sauvegarde
     * son état à la rotation, et le fragment de l'onglet est recréé à neuf par
     * le pager. Sans cela, tourner le téléphone ramenait au choix des jeux. La
     * partie elle-même repart de zéro : chaque jeu calcule sa grille d'après
     * l'écran à l'ouverture, et une grille de portrait ne tient pas en paysage.
     */
    internal var jeuOuvert = -1

    /** La visite guidée à l'écran, s'il y en a une : voir [lancerVisite]. */
    private var visite: VisiteGuidee.Voile? = null
    private val retourVisite = object : androidx.activity.OnBackPressedCallback(false) {
        override fun handleOnBackPressed() { visite?.passer() }
    }

    /**
     * Un écran qui sait recevoir les touches d'un clavier physique (v23.0.0,
     * repris de LuxKeyb 34.2.0) : Mokwaré s'écrit au clavier, la Boîte de
     * Sonjé se parcourt aux flèches.
     */
    interface JeuAuClavier {
        fun surToucheClavier(event: android.view.KeyEvent): Boolean
    }

    /** Le jeu à l'écran qui sait recevoir les touches d'un clavier physique. */
    var jeuAuClavier: JeuAuClavier? = null

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        // Un champ de texte qui a le focus garde ses touches ; sinon, le jeu
        // ouvert les prend avant la navigation.
        if (currentFocus !is EditText && jeuAuClavier?.surToucheClavier(event) == true) return true
        return super.dispatchKeyEvent(event)
    }

    private var currentTab = 0 // 0 = démarrage, 1 = stats, 2 = mots mêlés, 3 = mots mélangés, 4 = worldle, 5 = guide, 6 = à propos
    private lateinit var viewPager: ViewPager2
    private lateinit var tabBar: LinearLayout
    private lateinit var bottomInstallBanner: LinearLayout

    /**
     * Le bandeau, séparé de la barre des onglets depuis la 27.5.0 : celle-ci
     * est passée en bas de l'écran sur téléphone, le bandeau reste en haut.
     * Les deux se cachent ensemble tant que le clavier n'a pas été activé.
     */
    private lateinit var enTete: LinearLayout

    /**
     * La coque est masquée parce que le clavier n'est pas encore installé :
     * sortir d'une partie ne doit pas la faire réapparaître.
     */
    private var coqueMasqueeParInstallation = false

    /**
     * Étape dépliée dans la carte « Configuration rapide » : null laisse
     * l'ouverture automatique décider (l'étape qui reste à faire), -1 signifie
     * que l'utilisateur les a toutes repliées.
     */
    private var etapeConfigOuverte: Int? = null

    /** Les 3 lignes restent-elles visibles une fois la configuration terminée ? */
    private var detailsConfigDeplies = false

    /**
     * Présence de la pastille de niveau dans la barre d'onglets telle qu'elle
     * est actuellement dessinée, à distinguer de l'état enregistré dans les
     * préférences. Le service de saisie pose la pastille pendant que
     * l'application est en arrière-plan : sans ce repère, [onResume] ne saurait
     * pas si la barre affichée est à jour.
     */
    private var levelBadgeDrawn = false

    /**
     * Demandes faites depuis l'accueil de l'onglet Dékolaj à un autre onglet :
     * le jeu à ouvrir dans Jé (par son nom), le mot à chercher dans le
     * Dictionnaire. Consommées par l'onglet visé à son onResume(), qui est
     * appelé quand il devient l'onglet courant, qu'il existe déjà ou non.
     */
    internal var jeuDemande: String? = null
    /** Avec [jeuDemande] = Sonjé : lancer la séance de révision dès l'ouverture. */
    internal var revisionDemandee = false
    internal var rechercheDemandee: String? = null
    
    // 🔧 FIX CRITIQUE: Scope lié au lifecycle de l'activité
    private val activityScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    companion object {
        const val PRIVACY_POLICY_URL = "https://famibelle.github.io/KreyolKeyb/privacy/privacy-policy.html"

        /** Onglet à ouvrir au démarrage, quand l'activité est lancée depuis le clavier. */
        const val EXTRA_OPEN_TAB = "open_tab"

        /** Largeur du rail d'onglets d'une tablette couchée. */
        const val RAIL_LARGEUR_DP = 104

        /**
         * La sarcelle de la progression, et son encre pâle sur elle. Le
         * `#BFE0E3` de LuxKeyb tombait à 4,27:1 sur ce fond, sous le seuil
         * d'un texte de 14 sp ; celui-ci fait 4,96:1.
         */
        private const val SARCELLE = "#0E6E76"
        private val SARCELLE_PALE = Color.parseColor("#D8EEF0")

        /**
         * Les écrans de texte, ramenés à une colonne centrée sur tablette (voir
         * [LargeurLecture]). Les jeux à grille n'y sont pas : ils ont leurs deux
         * colonnes ([DeuxColonnes]). Le Dictionnaire non plus : il montre sa
         * liste et sa fiche côte à côte.
         */
        private val ECRANS_DE_LECTURE = setOf(
            OnboardingFragment::class.java,
            StatsFragment::class.java,
            AboutFragment::class.java,
            GuideFragment::class.java,
            WordScrambleFragment::class.java,
            MoKarenajFragment::class.java,
            ClozeFragment::class.java,
        )

        /**
         * Pause dans la frappe avant d'ouvrir la fenêtre « Klavyé Kréyòl
         * aktivé ! » (v23.0.0, repris de LuxKeyb 34.4.0). Côté luxembourgeois,
         * à 2,5 s le temps de chercher la lettre suivante suffisait à l'ouvrir,
         * et les touches visées tombaient sur la fenêtre.
         */
        private const val DELAI_FELICITATIONS_MS = 4000L

        /** Partage de l'activation à proposer à la prochaine ouverture. */
        private const val PREF_PARTAGE_EN_ATTENTE = "partage_activation_en_attente"
        const val TAB_JEUX = 1
        /** Le chapitre des trois gestes du clavier, dans la visite de l'application. */
        private const val VISITE_GESTES = "gestes"
        const val TAB_DICO = 2
        const val TAB_STATS = 3

        // Trace d'usage (le dernier jeu ouvert) : un fichier à part, exclu du
        // transfert d'appareil comme du cloud (voir data_extraction_rules.xml)
        private const val ACCUEIL_PREFS = "kreyol_accueil_prefs"
        private const val PREF_DERNIER_JEU_NOM = "dernier_jeu_nom"
        private const val PREF_CORRECTEUR_ACCUEIL_MASQUE = "correcteur_accueil_masque"
        private const val PREF_DERNIER_JEU_EMOJI = "dernier_jeu_emoji"
        /** Nom de la révision dans GamesFragment.jeux : « Réviser maintenant » l'ouvre. */
        private const val JEU_SONJE = "Sonjé"

        /** Code de la demande de permission POST_NOTIFICATIONS (pastille de niveau). */
        private const val REQUEST_NOTIFICATIONS = 4201

        /**
         * Posé par le service de saisie au franchissement d'un palier, effacé
         * quand l'utilisateur affiche enfin ses statistiques. Sert la pastille
         * de la barre d'onglets. Écrit aussi dans KreyolInputMethodServiceRefactored.
         */
        const val PREF_LEVEL_BADGE_PENDING = "level_badge_pending"

        /**
         * Mot-dièse commun à tous les partages sortants, pour que les messages
         * envoyés depuis l'application se retrouvent entre eux sur les réseaux.
         *
         * Toujours placé en dernier, après une ligne vide : collé juste derrière
         * le lien Play Store, certains clients l'aspireraient dans l'URL.
         * Le message inséré par la puce du clavier fait exception, il tient sur
         * une seule ligne au milieu de ce que l'utilisateur écrit.
         */
        const val SHARE_HASHTAG = "#KlavyéKréyòl"

        // Astuces de la carte « Astuce de la semaine ». Chaque entrée décrit
        // une fonctionnalité réellement présente dans l'application : ne rien y
        // ajouter qui ne soit pas vérifiable dans le clavier ou les onglets.
        // ASTUCES.md donne, pour chacune, le code qui la justifie ; toute
        // astuce ajoutée ici doit y être sourcée, et toute astuce dont la
        // source disparaît doit être retirée des deux côtés.
        // Les thèmes (saisie, suggestions, jeux, progression, correcteur) sont
        // volontairement entrelacés : l'index avance d'un cran par semaine,
        // donc deux astuces voisines dans la liste se suivent à l'écran.
        private val WEEKLY_TIPS = listOf(
            "Appuyez longuement sur une lettre pour accéder aux accents et caractères spéciaux (é, è, à, ò, etc.). Glissez le doigt vers celui que vous voulez, puis relâchez.",
            "Touchez un mot de la barre de suggestions pour le compléter d'un coup : l'espace est ajouté automatiquement.",
            "Appui long d'une seconde sur la barre d'espace (le petit 🌐) : vous basculez vers un autre clavier sans quitter votre message.",
            "Chaque mot que vous tapez fait progresser votre niveau dans l'onglet « Kréyòl an mwen ».",
            "Les petits accents affichés dans le coin d'une touche annoncent ce que cache son appui long.",
            "Tapez sans vous soucier des accents : « kreyol » vous propose quand même « kréyòl ».",
            "« é » et « è » ont leur propre touche en bas du clavier, et « ò » la sienne en haut, entre « o » et « p ».",
            "Mo an Karénaj : un mot kréyòl de 5 lettres à deviner en 6 essais. Vert, la lettre est bien placée ; jaune, elle est dans le mot mais ailleurs.",
            "La touche majuscule a trois états : un appui pour une seule majuscule, deux pour le verrouillage, trois pour revenir au normal.",
            "Une lettre oubliée, en trop ou tapée à côté n'empêche pas les suggestions d'arriver : le clavier tolère les fautes de frappe.",
            "Appui long sur la virgule : point-virgule, deux-points, apostrophe. Appui long sur le point : point d'exclamation, point d'interrogation, points de suspension.",
            "Activez le correcteur kréyòl (onglet Dékolaj, sous « Clavier installé ») pour que vos mots créoles ne soient plus soulignés en rouge dans Messages ou Notes.",
            "Le bouton « 123 » ouvre les chiffres et les symboles, euro compris. Le bouton « ABC » ramène aux lettres.",
            "Après un espace, le clavier vous propose la suite probable de votre phrase, d'après les deux mots que vous venez d'écrire.",
            "La touche emoji, en bas à droite, ouvre un panneau de près de 1900 emojis classés par catégories.",
            "Plus vous employez un mot, plus il remonte dans vos suggestions : le clavier s'ajuste à votre façon d'écrire.",
            "« Mots Mélangés », dans l'onglet « Jé », vous donne 10 mots à remettre dans l'ordre contre la montre, avec un bouton « Indice » quand vous bloquez.",
            "Appuyez longuement sur un emoji représentant une personne pour choisir sa couleur de peau.",
            "La suggestion respecte votre casse : commencez le mot par une majuscule, elle arrive avec.",
            "L'onglet « Kréyòl an mwen » vous dit quelle part du dictionnaire kréyòl vous avez déjà employée.",
            "Les digraphes du kréyòl sont en appui long : « ch » sous le c, « dj » sous le d, « tj » sous le t, « ng » et « ny » sous le n.",
            "Le clavier fonctionne entièrement hors ligne : rien de ce que vous tapez ne quitte votre téléphone.",
            "« Mots Mêlés » : selon la difficulté choisie, les mots se cachent aussi en diagonale et à l'envers.",
            "Pour reprendre un mot déjà écrit, replacez simplement le curseur dedans : les suggestions repartent de ce mot.",
            "Un « Mot du jour » vous attend chaque jour en haut de l'onglet « Kréyòl an mwen ».",
            "Les mots kréyòl passent en premier dans les suggestions. Le français prend le relais à partir de 3 lettres si aucun mot créole ne correspond.",
            "La touche Entrée s'adapte au champ où vous écrivez : « Rechercher », « Envoyer », ou simplement un retour à la ligne.",
            "Le classement de vos mots les plus utilisés se trouve dans l'onglet « Kréyòl an mwen ».",
            "Le retour arrière efface un emoji en entier, couleur de peau comprise : plus de caractère cassé à la place.",
            "Sept niveaux jalonnent votre parcours, de Pipirit à Potomitan. Un huitième existe : à vous de le découvrir.",
            "Les suggestions s'appuient sur les textes de Sylviane Telchid, Sonny Rupaire, Max Rippon et d'autres voix du kréyòl, à retrouver dans « À propos », en bas de l'onglet Dékolaj.",
            "La première lettre de chaque phrase prend automatiquement la majuscule, comme sur un clavier classique.",
            "Depuis « Kréyòl an mwen », partagez votre carte de niveau avec votre famille et vos amis.",
            "Le correcteur se choisit dans les réglages Android sous « Clavier », et non sous « Langues ». Le bouton de l'étape 4 vous y mène directement.",
            "Après une mise à jour de l'application, le correcteur peut rester muet jusqu'au redémarrage du téléphone : cela vient d'Android, pas du clavier.",
            "Le guide, en bas de l'onglet Dékolaj, reprend toutes les étapes en images, suivies des questions fréquentes.",
            "« Fraz a twou » vous montre une vraie phrase kréyòl à laquelle il manque un mot : glissez dans le trou le mot qu'a écrit l'auteur, un seul sur quatre.",
            "L'onglet « Dictionnaire » cherche dans les deux sens : tapez « kaz » ou tapez « maison ». Les jeux, eux, vous disent maintenant ce que veut dire le mot qu'ils vous font chercher.",
            "Glissez le doigt le long de la barre d'espace pour promener le curseur lettre par lettre : plus besoin de viser entre deux caractères pour corriger un mot.",
            "Le panneau emoji s'ouvre sur ceux que vous venez d'employer : les 30 derniers vous attendent dans le premier onglet.",
            "Les propositions sont rangées de gauche à droite : la première est celle que le clavier juge la plus probable.",
            "Le son et la vibration des touches se coupent dans l'application, par la ligne « Réglages du clavier » de l'onglet Dékolaj ou l'engrenage en haut à droite, et non dans les réglages du téléphone."
        )
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Sur téléphone, l'appli reste en hauteur (v23.0.0, repris de LuxKeyb
        // 37.1.3) : couché, il laissait trop peu de place, et en révision la
        // carte se réduisait à une icône. Les tablettes gardent les deux sens.
        com.example.kreyolkeyboard.carnet.FigerOrientation.portraitSurTelephone(this)
        super.onCreate(savedInstanceState)

        // Sur tablette, les écrans de texte sont ramenés à une colonne de
        // lecture centrée. Une seule surveillance plutôt qu'un appel dans
        // chaque écran : elle couvre aussi le guide, ouvert dans une feuille.
        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : androidx.fragment.app.FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentViewCreated(
                    fm: androidx.fragment.app.FragmentManager,
                    f: Fragment,
                    v: View,
                    savedInstanceState: Bundle?
                ) {
                    if (f.javaClass in ECRANS_DE_LECTURE) LargeurLecture.borner(v)
                }
            },
            true
        )
        
        // Restaurer l'onglet actif si l'activité a été recréée, ou honorer
        // l'onglet demandé par l'intent (puce de niveau tapée depuis le clavier).
        //
        // Gardé dans une variable locale en plus de currentTab : la mise en page
        // du ViewPager déclenche onPageSelected(), qui réécrit currentTab à 0
        // avant que le post{} plus bas ne le lise. Sans cette copie, l'onglet
        // demandé est systématiquement perdu entre les deux.
        val requestedTab = savedInstanceState?.getInt("currentTab", 0)
            ?: intent?.getIntExtra(EXTRA_OPEN_TAB, 0)
            ?: 0
        currentTab = requestedTab
        jeuOuvert = savedInstanceState?.getInt("jeuOuvert", -1) ?: -1
        
        // Masquer la barre d'action (bandeau noir)
        supportActionBar?.hide()
        
        Log.d("SettingsActivity", "Création de l'activité principale Kréyòl Karukera")
        
        // Layout principal vertical : Tabs en haut, puis ViewPager
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
        }

        // Le bandeau en haut, la barre des destinations en bas (en rail à
        // gauche sur tablette couchée).
        enTete = createAppHeader()
        tabBar = createTabBar()
        
        // ViewPager2 pour le contenu avec navigation swipe
        viewPager = ViewPager2(this).apply {
            id = R.id.onglets
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            adapter = SettingsPagerAdapter(this@SettingsActivity)
            
            // 🎨 Effet de swipe style Tinder
            setPageTransformer(TinderSwipeTransformer())
            
            // Callback pour synchroniser avec la barre d'onglets
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    // Calculer la position réelle (0, 1 ou 2) avec modulo
                    currentTab = position % SettingsPagerAdapter.REAL_COUNT
                    updateTabBar()
                    majBandeauInstallation()
                }
            })
            
            // 🔄 Démarrer au milieu de la plage virtuelle pour permettre le swipe dans les deux sens
            post {
                // Après une rotation, ViewPager2 a déjà rétabli sa page et les
                // fragments qu'elle portait : y sauter à nouveau en créerait
                // une neuve, et le jeu en cours serait perdu.
                if (savedInstanceState != null &&
                    currentItem % SettingsPagerAdapter.REAL_COUNT == requestedTab
                ) return@post
                val startPosition = SettingsPagerAdapter.START_POSITION - (SettingsPagerAdapter.START_POSITION % SettingsPagerAdapter.REAL_COUNT) + requestedTab
                setCurrentItem(startPosition, false)
            }
        }
        
        bottomInstallBanner = createBottomInstallBanner()
        if (navigationLaterale()) {
            mainLayout.addView(enTete)
            mainLayout.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
                addView(tabBar)
                viewPager.layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                )
                addView(viewPager)
            })
            mainLayout.addView(bottomInstallBanner)
        } else {
            mainLayout.addView(enTete)
            mainLayout.addView(viewPager)
            // Le bandeau d'installation se glisse au-dessus de la barre : il
            // ne doit pas la recouvrir, maintenant qu'elle est en bas.
            mainLayout.addView(bottomInstallBanner)
            mainLayout.addView(tabBar)
        }

        // FrameLayout racine : mainLayout en plein écran. Le bandeau
        // d'installation n'y est plus superposé mais empilé au-dessus de la
        // barre des destinations, qui occupe désormais le bas de l'écran.
        val rootLayout = FrameLayout(this).apply {
            // Visible sous la barre de navigation en bord à bord (Android 15+) :
            // sans fond, c'est celui du thème AppCompat, sombre, qui s'y montre.
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            addView(mainLayout, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }

        setContentView(rootLayout)
        // Bord à bord (Android 15+, imposé par targetSdk 35 et plus) : la bande
        // sous la barre d'état est peinte du bleu du bandeau. La marge va sur
        // mainLayout, pas sur le bandeau lui-même : updateTabBar() reconstruit
        // ce dernier à chaque changement d'onglet, et la barre d'onglets est
        // masquée au premier lancement. Le bas, bandeau d'installation compris,
        // s'écarte de la navigation et du clavier. En paysage, le bandeau et les
        // onglets s'étendent sous l'encoche et seul leur contenu s'en écarte.
        BordABord.appliquer(
            rootLayout, haut = mainLayout, couleurHaut = Matiere.couleur(Matiere.FOND),
            lateraux = {
                (0 until tabBar.childCount).map { tabBar.getChildAt(it) } + enTete + viewPager
            }
        )

        recordFunnelStep("funnel_first_open")
        applyFirstRunMode()

        Log.d("SettingsActivity", "Interface avec tabs en haut et swipe cyclique créée avec succès")

        // Le partage reporté passe seul : la demande d'avis et celle des
        // notifications attendent l'ouverture suivante plutôt que de s'empiler.
        val partageMontre = savedInstanceState == null && proposerPartageEnAttente()
        if (!partageMontre) {
            maybeAskForReview()
            maybeAskForNotificationPermission()
        }
        maybeOfferUpdate()

        onBackPressedDispatcher.addCallback(this, retourVisite)
        // Une tablette tournée pendant la visite la reprend à la même étape.
        savedInstanceState?.getInt("visiteEtape", -1)?.takeIf { it >= 0 }?.let { etape ->
            window.decorView.post { lancerVisite(etape) }
        }
    }

    // ────────────────────────────────────────────────────────────────────
    // Visite guidée (23.3.0)
    // ────────────────────────────────────────────────────────────────────

    /**
     * Propose la visite de l'application, une seule fois, quand l'accueil du
     * jour est à l'écran et que rien ne le couvre : ni la pochette de
     * bienvenue, ni un jeu, ni un écran ouvert par-dessus. Les félicitations
     * d'activation passent d'abord ; la pochette rappelle ceci en se fermant.
     */
    private fun proposerVisite() {
        if (visite != null || isFinishing || isDestroyed) return
        val prefs = onboardingPrefs()
        val accueilDuJour = AccueilDuJour.mode(
            prefs.getBoolean("onboarding_completed", false), isKeyboardEnabled(), isKeyboardSelected()
        ) == ModeAccueil.DU_JOUR
        val autreChose = pochetteAccueilOuverte || currentTab != 0 || jeuOuvert != -1 ||
            !prefs.getBoolean("activation_success_card_shown", false) ||
            supportFragmentManager.fragments.any { it is androidx.fragment.app.DialogFragment }
        if (!VisiteGuidee.doitSeLancer(
                prefs.getBoolean(VisiteGuidee.VISITE_APPLICATION, false), accueilDuJour, autreChose
            )) return
        lancerVisite()
    }

    /**
     * La visite de l'application : les quatre onglets, la ligne des réglages,
     * le bandeau du carnet et les trois gestes du clavier. Rien n'est ouvert à
     * la place de l'utilisateur : chaque étape amène l'onglet, puis l'éclaire.
     * [cle] entre directement à un chapitre (« gestes ») : voir [menuVisite].
     */
    fun lancerVisite(depart: Int = 0, cle: String? = null) {
        if (visite != null) return
        val racine = findViewById<FrameLayout>(android.R.id.content) ?: return
        val accueilDuJour = AccueilDuJour.mode(
            onboardingPrefs().getBoolean("onboarding_completed", false), isKeyboardEnabled(), isKeyboardSelected()
        ) == ModeAccueil.DU_JOUR
        fun onglet(i: Int) = { VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_onglet_$i")) }
        fun aller(i: Int): (() -> Unit) -> Unit = { suite ->
            allerAOnglet(i)
            VisiteGuidee.attendre({ currentTab == i && onglet(i)() != null }, puis = suite)
        }
        val etapes = buildList {
            add(VisiteGuidee.Etape(getString(R.string.visite_accueil_titre), getString(R.string.visite_accueil_texte),
                preparer = aller(0), cible = onglet(0)))
            if (accueilDuJour) {
                val reglages = { VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_reglages")) }
                add(VisiteGuidee.Etape(getString(R.string.visite_reglages_titre), getString(R.string.visite_reglages_texte),
                    preparer = { suite ->
                        allerAOnglet(0)
                        // La ligne est souvent sous le pli : l'accueil défile
                        // jusqu'à elle avant qu'on l'éclaire.
                        VisiteGuidee.attendre({ VisiteGuidee.vueDeLaPage(racine, "visite_reglages") != null }) {
                            VisiteGuidee.vueDeLaPage(racine, "visite_reglages")?.let {
                                it.requestRectangleOnScreen(android.graphics.Rect(0, 0, it.width, it.height + enDp(120)), true)
                            }
                            VisiteGuidee.attendre({ reglages() != null }, delaiMs = 1200L) { racine.postDelayed(suite, 200L) }
                        }
                    }, cible = reglages))
            }
            add(VisiteGuidee.Etape(getString(R.string.visite_jeux_titre), getString(R.string.visite_jeux_texte),
                preparer = aller(TAB_JEUX), cible = onglet(TAB_JEUX)))
            add(VisiteGuidee.Etape(getString(R.string.visite_sanble_titre), getString(R.string.visite_sanble_texte),
                preparer = aller(TAB_JEUX),
                cible = { VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_sanble")) }))
            add(VisiteGuidee.Etape(getString(R.string.visite_dico_titre), getString(R.string.visite_dico_texte),
                preparer = aller(TAB_DICO), cible = onglet(TAB_DICO)))
            add(VisiteGuidee.Etape(getString(R.string.visite_progres_titre), getString(R.string.visite_progres_texte),
                preparer = aller(TAB_STATS), cible = onglet(TAB_STATS)))
            add(VisiteGuidee.Etape(getString(R.string.visite_gestes_titre), getString(R.string.visite_gestes_texte),
                cle = VISITE_GESTES, preparer = aller(0)))
            // Le « ? » du bandeau en dernier : la visite finit sur le moyen de
            // la revoir, là où la mère du propriétaire l'avait cherché.
            add(VisiteGuidee.Etape(getString(R.string.visite_aide_titre), getString(R.string.visite_aide_texte),
                cle = "aide", preparer = aller(0),
                cible = { VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_aide")) }))
        }
        val debut = cle?.let { VisiteGuidee.departPour(etapes.map { it.cle }, it) } ?: depart
        retourVisite.isEnabled = true
        visite = VisiteGuidee.Voile(racine, etapes, debut) { _ ->
            // Passée ou finie, elle ne revient pas d'elle-même : « Visite
            // guidée », au pied de Dékolaj, la relance.
            onboardingPrefs().edit().putBoolean(VisiteGuidee.VISITE_APPLICATION, true).apply()
            visite = null
            retourVisite.isEnabled = false
        }.also { it.ouvrir() }
    }

    /**
     * « Revoir la visite » (23.3.1) : un chapitre au choix plutôt que tout
     * rejouer. Pour revoir l'échange de cartes, repasser les sept étapes de
     * l'application puis penser à ouvrir Sanblé, c'était trop demander. Les
     * chapitres des cartes ouvrent le carnet sur sa visite.
     */
    private fun menuVisite() {
        SommaireAide().show(supportFragmentManager, "aide")
    }

    /** Appelé par [SommaireAide], qui est une classe à part. */
    internal fun ouvrirChapitre(rang: Int) {
        when (rang) {
            0 -> lancerVisite()
            1 -> lancerVisite(cle = VISITE_GESTES)
            2 -> CarnetFragment.avecVisite(CarnetFragment.VISITE_COLLECTION)
                .show(supportFragmentManager, "carnet")
            else -> CarnetFragment.avecVisite(CarnetFragment.VISITE_PARTAGE)
                .show(supportFragmentManager, "carnet")
        }
    }

    // ────────────────────────────────────────────────────────────────────
    // Mise à jour depuis l'application
    // ────────────────────────────────────────────────────────────────────

    /**
     * Le gestionnaire de mise à jour de Play, créé à la demande.
     *
     * Il n'existe que pour cet écran : un clavier s'utilise sans jamais ouvrir
     * son application, et le service de saisie n'a ni activité ni droit
     * d'interrompre quelqu'un en train d'écrire. C'est donc ici, et nulle part
     * ailleurs, qu'une mise à jour peut être proposée.
     */
    private val updateManager: AppUpdateManager by lazy {
        AppUpdateManagerFactory.create(this)
    }

    /**
     * Suit l'avancement du téléchargement pour savoir quand proposer
     * l'installation. Retiré dans [onDestroy] : le gestionnaire garde une
     * référence forte sur l'écouteur, qui retiendrait l'activité entière.
     */
    private val updateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) proposerInstallation()
    }

    /**
     * Le retour du dialogue de Play. On n'y fait rien d'autre que tracer :
     * un refus n'appelle aucune insistance, et une acceptation est déjà suivie
     * par [updateListener].
     */
    private val updateLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult()
    ) { resultat ->
        Log.d("SettingsActivity", "Retour du flux de mise à jour: ${resultat.resultCode}")
    }

    /**
     * Propose la mise à jour si Play en connaît une.
     *
     * En mode **FLEXIBLE** : le téléchargement se fait en fond, l'application
     * reste utilisable, et l'installation attend un geste. Le mode IMMEDIATE
     * aurait bloqué l'écran derrière une barre de progression, ce qui est
     * hostile pour quelqu'un venu changer le son des touches.
     *
     * Trois cas où il ne se passe rien, tous silencieux et tous normaux :
     * l'application est à jour ; Play ne répond pas ; ou l'application n'a pas
     * été installée depuis le Play Store. Ce dernier cas n'est pas
     * hypothétique ici : le projet publie ses APK sur GitHub à chaque version,
     * et l'API refuse alors de répondre. Une erreur visible ferait passer une
     * installation parfaitement valide pour un problème.
     */
    private fun maybeOfferUpdate() {
        try {
            updateManager.registerListener(updateListener)
            updateManager.appUpdateInfo.addOnSuccessListener { info ->
                val disponible =
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                if (!disponible) {
                    Log.d("SettingsActivity", "Pas de mise à jour à proposer")
                    return@addOnSuccessListener
                }
                Log.d("SettingsActivity", "Mise à jour disponible: code ${info.availableVersionCode()}")
                updateManager.startUpdateFlowForResult(
                    info,
                    updateLauncher,
                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                )
            }.addOnFailureListener { erreur ->
                Log.d("SettingsActivity", "Mise à jour indisponible: ${erreur.message}")
            }
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur de mise à jour: ${e.message}")
        }
    }

    /**
     * Invite à redémarrer l'application une fois la mise à jour téléchargée.
     *
     * Un bandeau et non une boîte de dialogue : le téléchargement se termine
     * à un moment que la personne n'a pas choisi, souvent au milieu d'autre
     * chose. Il reste affiché jusqu'à ce qu'on le touche, parce qu'un message
     * de quelques secondes se rate.
     */
    private fun proposerInstallation() {
        bandeauEnHaut(
            findViewById(android.R.id.content), "Mise à jour téléchargée", longue = true,
            action = "Installer"
        ) { updateManager.completeUpdate() }
    }

    /**
     * Demande la permission de notification, une seule fois, et seulement une
     * fois le clavier réellement configuré : avant cela l'utilisateur est en
     * pleine installation, et une demande de plus dans ce tunnel déjà long ne
     * serait qu'une occasion supplémentaire d'abandonner.
     *
     * Cette permission ne sert qu'à la pastille de passage de niveau. Refusée,
     * le clavier fonctionne exactement comme avant : voir [LevelUpNotifier],
     * qui ne publie rien sans elle. La demande vient de l'activité parce qu'un
     * service de saisie ne peut pas afficher de dialogue de permission.
     */
    private fun maybeAskForNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (!isKeyboardEnabled() || !isKeyboardSelected()) return
        if (LevelUpNotifier.canNotify(this)) {
            LevelUpNotifier.ensureChannel(this)
            return
        }

        val prefs = getSharedPreferences("kreyol_onboarding_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("notification_permission_asked", false)) return
        prefs.edit().putBoolean("notification_permission_asked", true).apply()

        LevelUpNotifier.ensureChannel(this)
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
    }

    // Mode « première ouverture » : tant que le clavier n'a jamais été activé,
    // la barre d'onglets et le swipe sont masqués pour concentrer sur la
    // configuration. Le flag ne se pose qu'une fois : un utilisateur configuré
    // qui désélectionne plus tard le clavier garde l'accès à tout.
    //
    // Le mode restreint s'arrêtait auparavant à la configuration *complète* —
    // clavier activé **et** sélectionné comme clavier courant. C'était trop
    // tard : quelqu'un qui a activé le clavier puis essayé un autre, ou qu'une
    // mise à jour système a désélectionné, se retrouvait renvoyé dans le
    // tunnel, sans jeux ni statistiques, alors qu'il connaît déjà
    // l'application. Or ces onglets ne dépendent que des actifs livrés et
    // marchent sans clavier installé. La barre revient donc dès l'activation,
    // et ne repart plus.
    private fun onboardingPrefs() =
        getSharedPreferences("kreyol_onboarding_prefs", Context.MODE_PRIVATE)

    // Tunnel d'activation local : horodate chaque jalon du parcours
    // (première ouverture, activation, sélection, premier mot) une seule
    // fois, en SharedPreferences — diagnostic consultable dans À Propos,
    // rien ne quitte le téléphone, cohérent avec la politique « aucune
    // collecte » de l'app
    private fun recordFunnelStep(key: String) {
        val prefs = onboardingPrefs()
        if (!prefs.contains(key)) {
            prefs.edit().putLong(key, System.currentTimeMillis()).apply()
        }
    }

    private fun applyFirstRunMode() {
        if (onboardingPrefs().getBoolean("onboarding_completed", false)) return
        if (isKeyboardEnabled() && isKeyboardSelected()) {
            // Utilisateur déjà configuré (ex. mise à jour de l'app) :
            // poser le flag sans jamais montrer le mode restreint
            onboardingPrefs().edit().putBoolean("onboarding_completed", true).apply()
            return
        }
        if (!aDejaActiveLeClavier()) {
            tabBar.visibility = View.GONE
            enTete.visibility = View.GONE
            coqueMasqueeParInstallation = true
            viewPager.isUserInputEnabled = false
        }
        majBandeauInstallation()
    }

    /**
     * Le clavier a-t-il déjà été activé, maintenant ou par le passé ?
     *
     * `funnel_keyboard_enabled` est horodaté une seule fois, au premier passage
     * à l'état activé : il survit donc à une désactivation, à une mise à jour
     * système qui désélectionne le clavier, ou au détour par un autre clavier.
     */
    private fun aDejaActiveLeClavier(): Boolean =
        isKeyboardEnabled() || onboardingPrefs().contains("funnel_keyboard_enabled")

    /**
     * Rend la navigation dès l'activation, sans attendre la sélection.
     *
     * [onOnboardingCompleted] ne se déclenche qu'à la configuration complète ;
     * sans ce complément, quelqu'un qui active le clavier puis referme le
     * sélecteur système resterait enfermé jusqu'à sa prochaine ouverture de
     * l'application, alors que la condition d'accès est déjà remplie.
     */
    fun revelerNavigationSiClavierActive() {
        majBandeauInstallation()
        if (tabBar.visibility == View.VISIBLE) return
        if (!aDejaActiveLeClavier()) return
        revelerCoque()
        viewPager.isUserInputEnabled = true
    }

    /**
     * Fait apparaître le bandeau et la barre des destinations en fondu.
     *
     * Les deux étaient une seule vue jusqu'à la 27.5.0 ; depuis qu'ils sont
     * séparés, ils doivent se révéler ensemble, sans quoi l'écran
     * d'installation garderait un bandeau sans barre.
     */
    private fun revelerCoque() {
        coqueMasqueeParInstallation = false
        listOf(enTete, tabBar).forEach { vue ->
            if (vue.visibility == View.VISIBLE) return@forEach
            vue.visibility = View.VISIBLE
            vue.alpha = 0f
            vue.animate().alpha(1f).setDuration(400).start()
        }
    }

    /**
     * Une partie prend tout l'écran : le bandeau et la barre des destinations
     * s'effacent le temps du jeu (27.5.0, porté de LuxKeyb 74.4.0).
     *
     * Une grille de Mokwaré ou la table de Mo an plas se jouent au pouce, et
     * les 60 dp de la barre leur manquaient ; surtout, la barre propose de
     * partir ailleurs au moment précis où l'on vient de choisir où être. On
     * revient par la barre « Retour aux jeux » du cadre de jeu, ou par le
     * retour d'Android, qui faisait déjà exactement cela.
     */
    internal fun pleinEcranJeu(actif: Boolean) {
        if (!::enTete.isInitialized) return
        // Tant que le clavier n'est pas actif, la coque est déjà masquée :
        // ne pas la faire réapparaître en sortant d'une partie.
        if (!actif && coqueMasqueeParInstallation) return
        val visible = if (actif) View.GONE else View.VISIBLE
        enTete.visibility = visible
        tabBar.visibility = visible
    }

    /**
     * Le bandeau d'installation ne paraît que sur Dékolaj, et seulement tant
     * que le clavier n'a jamais été configuré.
     *
     * Il était posé une fois pour toutes, ce qui suffisait quand Dékolaj
     * était le seul onglet atteignable avant configuration. Maintenant que les
     * trois le sont, il se superposerait au bas de la grille des Mots Mêlés et
     * de la liste des statistiques — un rappel permanent qui mangerait le
     * contenu qu'il est censé faire découvrir.
     */
    private fun majBandeauInstallation() {
        if (!::bottomInstallBanner.isInitialized) return
        // Une fois le clavier activé, l'étape 2 s'ouvre d'elle-même (sélecteur
        // ouvert au retour des réglages) et sa carte porte son propre bouton :
        // le bandeau ne ferait que doubler l'appel, par-dessus le clavier d'essai.
        val aConfigurer = !onboardingPrefs().getBoolean("onboarding_completed", false) &&
            !isKeyboardEnabled()
        if (aConfigurer && currentTab == 0) {
            bottomInstallBanner.alpha = 1f
            bottomInstallBanner.visibility = View.VISIBLE
        } else {
            bottomInstallBanner.visibility = View.GONE
        }
    }

    // Appelé par l'onboarding quand la configuration vient d'aboutir :
    // pose le flag et révèle la navigation avec un léger fondu
    fun onOnboardingCompleted() {
        val prefs = onboardingPrefs()
        if (!prefs.getBoolean("onboarding_completed", false)) {
            prefs.edit().putBoolean("onboarding_completed", true).apply()
        }
        viewPager.isUserInputEnabled = true
        revelerCoque()
        if (bottomInstallBanner.visibility == View.VISIBLE) {
            bottomInstallBanner.animate().alpha(0f).setDuration(300)
                .withEndAction { bottomInstallBanner.visibility = View.GONE }
                .start()
        }
        // Le clavier d'essai (dictionnaires + moteur de suggestions chargés
        // dans le processus de l'app) n'a plus de raison d'exister une fois
        // la configuration terminée : la carte qui l'hébergeait disparaît
        // du wizard, mais l'objet restait sinon référencé indéfiniment
        demoKeyboardManager?.cleanup()
        demoKeyboardManager = null
        demoEngine = null
        demoEngineReady = false

        // Les félicitations attendent le premier mot. Ouvertes à la sélection du
        // clavier, elles tombaient par-dessus le sélecteur système, puis au
        // moment où l'on touchait le champ d'essai, et l'étape 3 se faisait
        // derrière elles. Si le mot a déjà été écrit (ailleurs, ou avant ce
        // rafraîchissement), elles s'ouvrent tout de suite ; sinon c'est
        // [planifierFelicitations] qui les ouvre, une fois la frappe arrêtée.
        if (aEcritUnMot()) maybeShowActivationSuccessCard()
    }

    /** Écoute du jalon `funnel_first_word`, tenue ici : l'abonnement est faible. */
    private var ecoutePremierMot: SharedPreferences.OnSharedPreferenceChangeListener? = null
    private val minuterieFelicitations = Handler(Looper.getMainLooper())
    private val felicitationsApresPause = Runnable {
        if (!isFinishing && !isDestroyed && aEcritUnMot()) maybeShowActivationSuccessCard()
    }

    /**
     * Ouvre les félicitations après une pause dans la frappe, jamais au
     * milieu : l'étape 3 propose d'écrire « Bonjou tout moun », et une fenêtre
     * ouverte après le premier mot baisserait le clavier avant le second.
     */
    private fun planifierFelicitations() {
        if (onboardingPrefs().getBoolean("activation_success_card_shown", false)) return
        minuterieFelicitations.removeCallbacks(felicitationsApresPause)
        minuterieFelicitations.postDelayed(felicitationsApresPause, DELAI_FELICITATIONS_MS)
    }

    /**
     * Vrai tant que la pochette de bienvenue est à l'écran : le champ d'essai
     * ne doit pas relever le clavier par-dessus.
     */
    var pochetteAccueilOuverte = false

    // Récompense l'utilisateur juste après un parcours d'activation identifié
    // comme un point de friction (réglages système, sélecteur) : un seul
    // affichage, jamais reposé même si l'onboarding se rejoue. La récompense
    // est la carte « kréyòl », versée au carnet et ouverte comme une pochette
    // (v23.0.0, repris de LuxKeyb 26.3.0) ; le partage est proposé à
    // l'ouverture suivante. Le message proposé au partage est fixe, écrit
    // avant que l'utilisateur ait tapé quoi que ce soit avec le clavier :
    // aucun contenu personnel n'est lu.
    private fun maybeShowActivationSuccessCard() {
        val prefs = onboardingPrefs()
        if (prefs.getBoolean("activation_success_card_shown", false)) return
        prefs.edit().putBoolean("activation_success_card_shown", true).apply()

        // L'onboarding lève le clavier sur le champ d'essai, et la fenêtre
        // rétrécie coupait la carte sous la plaque du nom : le sens, qui est
        // ce qu'on offre, restait caché.
        pochetteAccueilOuverte = true
        currentFocus?.clearFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(window.decorView.windowToken, 0)

        val ctx = applicatifDansLaLangue()
        Thread {
            val neuve = CarteAccueil.offrir(ctx)
            TranslationDictionary.charger(ctx)
            TranslationDictionary.chargerExemples(ctx)
            val contenu = Carnet.cartes(ctx).firstOrNull { it.forme == CarteAccueil.FORME }
                ?.let { CarteCarnet.contenu(ctx, it) }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (contenu == null) {
                    pochetteAccueilOuverte = false
                    reporterPartage()
                    return@runOnUiThread
                }
                Booster.ouvrir(
                    hote = findViewById(android.R.id.content),
                    jeu = JeuCarte.ACCUEIL,
                    contenus = listOf(contenu),
                    nouvelles = if (neuve) setOf(CarteAccueil.FORME) else emptySet(),
                    animations = !Pochette.animationsReduites(ctx),
                    surCarnet = { CarnetFragment().show(supportFragmentManager, "carnet") },
                    surFin = {
                        pochetteAccueilOuverte = false
                        reporterPartage()
                        window.decorView.postDelayed({ proposerVisite() }, 600L)
                    }
                )
            }
        }.start()
    }

    /**
     * Le partage n'est plus proposé dans la foulée de la pochette : c'était la
     * deuxième fenêtre de suite avant même d'avoir vraiment écrit. Il l'est à
     * l'ouverture suivante de l'application, une seule fois, et prend alors la
     * place des demandes d'avis et de notifications, pour ne pas les empiler.
     */
    private fun reporterPartage() {
        onboardingPrefs().edit().putBoolean(PREF_PARTAGE_EN_ATTENTE, true).apply()
    }

    /** Vrai si la fenêtre de partage a été montrée. */
    private fun proposerPartageEnAttente(): Boolean {
        val prefs = onboardingPrefs()
        if (!prefs.getBoolean(PREF_PARTAGE_EN_ATTENTE, false)) return false
        // « aktivé ! » au-dessus de la carte « Revenir au clavier » se
        // contredirait : le partage attend que le clavier soit de retour.
        if (!isKeyboardEnabled() || !isKeyboardSelected()) return false
        prefs.edit().remove(PREF_PARTAGE_EN_ATTENTE).apply()
        AlertDialog.Builder(this)
            .setTitle("🎉 Klavyé Kréyòl aktivé !")
            .setMessage("Bravo, ou fè'y ! Klavyé Kréyòl paré pou maké an kréyòl asi tout aplikasyon aw." +
                "\n\nLa carte « ${CarteAccueil.FORME} » est dans votre carnet.")
            .setPositiveButton("Partager la nouvelle") { _, _ -> shareActivationSuccess() }
            .setNegativeButton("Plus tard", null)
            .setCancelable(true)
            .show()
        return true
    }

    // Partage natif (chooser Android), message pré-rédigé et fixe : célèbre
    // l'activation, pas un contenu écrit par l'utilisateur
    private fun shareActivationSuccess() {
        val message = "Mwen viré ka maké an kréyòl ! Mwen aktivé Klavyé Kréyòl Karukéra 🎉\n" +
            "Sé on klavyé Android gratui ki ba'w sigjesyon mo an kréyòl Gwadloup.\n\n" +
            "Télécharge-le gratuitement :\n" +
            "https://play.google.com/store/apps/details?id=$packageName" +
            "&referrer=utm_source%3Din_app_share%26utm_campaign%3Dactivation_success\n\n" +
            SHARE_HASHTAG
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(intent, "Partager Klavyé Kréyòl Karukéra"))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur partage activation: ${e.message}")
            Toast.makeText(this, "Impossible de partager pour le moment", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Demande d'avis Google Play (In-App Review), déclenchée seulement après
     * un vrai usage du clavier (flag posé par le service IME) et à partir de
     * la 2ᵉ ouverture de l'app — le moment où l'utilisateur revient de lui-même.
     * L'API Play limite elle-même la fréquence d'affichage ; on ne tente
     * qu'une fois pour ne pas consommer le quota inutilement.
     */
    private fun maybeAskForReview() {
        // Mêmes clés que dans KreyolInputMethodServiceRefactored
        val prefs = getSharedPreferences("kreyol_onboarding_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("first_real_use_tip_shown", false)) return
        if (prefs.getBoolean("review_flow_requested", false)) return

        val openCount = prefs.getInt("settings_open_count_after_use", 0) + 1
        prefs.edit().putInt("settings_open_count_after_use", openCount).apply()
        if (openCount < 2) return

        try {
            val manager = ReviewManagerFactory.create(this)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    prefs.edit().putBoolean("review_flow_requested", true).apply()
                    manager.launchReviewFlow(this, task.result)
                    Log.d("SettingsActivity", "Flux d'avis Google Play lancé")
                } else {
                    Log.d("SettingsActivity", "Flux d'avis indisponible: ${task.exception?.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur demande d'avis: ${e.message}")
        }
    }
    
    /**
     * La pastille de l'onglet statistiques n'était lue qu'au moment de
     * construire la barre d'onglets, donc uniquement au démarrage à froid.
     * Un palier franchi pendant que l'application dormait dans la pile des
     * tâches restait invisible au retour (constaté sur émulateur le
     * 08/08/2026) — et quand la permission de notification a été refusée,
     * cette pastille est le seul signal qui existe.
     */
    override fun onResume() {
        super.onResume()

        // Une fois par installation : les shaders des cartes se compilent ici,
        // sur un écran immobile, et non au retournement de la première carte.
        com.example.kreyolkeyboard.carnet.ChauffeCartes.planifier(this)

        // Laisse l'accueil se poser avant de proposer la visite.
        window.decorView.postDelayed({ proposerVisite() }, 900L)

        if (::tabBar.isInitialized && hasPendingLevelBadge() != levelBadgeDrawn) {
            Log.d("SettingsActivity", "🔄 Pastille de niveau à rafraîchir au retour au premier plan")
            updateTabBar()
        }

        // Une mise à jour peut avoir fini de se télécharger pendant que
        // l'application était en arrière-plan : l'écouteur a bien reçu
        // l'événement, mais le bandeau est parti avec la vue. Sans cette
        // relance, la mise à jour reste téléchargée et jamais installée.
        try {
            updateManager.appUpdateInfo.addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) proposerInstallation()
            }
        } catch (e: Exception) {
            Log.d("SettingsActivity", "État de mise à jour illisible: ${e.message}")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Sauvegarder l'onglet actif avant que l'activité soit recréée
        outState.putInt("currentTab", currentTab)
        outState.putInt("jeuOuvert", jeuOuvert)
        visite?.let { outState.putInt("visiteEtape", it.etapeCourante) }
        Log.d("SettingsActivity", "💾 Sauvegarde de l'onglet actif: $currentTab")
    }
    
    override fun onDestroy() {
        // 🔧 FIX CRITIQUE: Annuler toutes les coroutines de l'activité
        activityScope.cancel()
        ecoutePremierMot?.let { onboardingPrefs().unregisterOnSharedPreferenceChangeListener(it) }
        ecoutePremierMot = null
        minuterieFelicitations.removeCallbacks(felicitationsApresPause)

        try {
            updateManager.unregisterListener(updateListener)
        } catch (e: Exception) {
            Log.d("SettingsActivity", "Écouteur de mise à jour déjà retiré: ${e.message}")
        }
        Log.d("SettingsActivity", "✅ Coroutines de l'activité annulées proprement")
        
        super.onDestroy()
    }
    
    /**
     * 🔧 FIX CRITIQUE: Ajouter délai avant fermeture pour éviter "Consumer closed input channel"
     * Laisse le temps aux derniers événements tactiles d'être traités
     */
    override fun onBackPressed() {
        // Délai de 100ms pour traiter les événements en cours
        Handler(Looper.getMainLooper()).postDelayed({
            super.onBackPressed()
        }, 100)
    }
    
    // Bandeau d'installation ancré en bas, superposé au contenu de l'onboarding
    // (indépendant du scroll) : rappel visuel permanent tant que le clavier
    // n'est ni activé ni sélectionné. S'ajoute au CTA déjà présent dans la
    // carte de démo (createDemoKeyboardCard) sans le remplacer — même style
    // et même action pour rester cohérent.
    private fun createBottomInstallBanner(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
            setBackgroundColor(Color.parseColor("#0080FF"))
            elevation = 12f
            setPadding(32, 28, 32, 28)
            setOnClickListener { poursuivreInstallation() }

            val label = TextView(this@SettingsActivity).apply {
                text = "Ça vous plaît ? Installez-le →"
                textSize = 15f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            addView(label)
        }
    }

    /**
     * Sur une tablette couchée, les onglets passent dans un rail à gauche
     * (v23.0.0, repris de LuxKeyb 34.2.0).
     *
     * En haut, ils prenaient 70 dp sur les 800 de hauteur, et c'est la hauteur
     * qui manque aux jeux à grille ; la largeur, elle, est en trop. Le bandeau
     * reste en haut, sur toute la largeur.
     */
    private fun navigationLaterale(): Boolean = DeuxColonnes.actives(this)

    /**
     * Le bandeau de l'application, en carton et à l'encre depuis la 27.5.0.
     *
     * C'était un aplat bleu `#0080FF`, hérité de la barre de suggestions du
     * clavier, où le titre blanc faisait 3,80:1, sous le seuil d'un texte
     * courant. Le titre est maintenant posé à l'encre sur le carton de la
     * coque (13,74:1), aligné à gauche comme sur une page, et les deux
     * commandes sont des pastilles de papier : on voit qu'on peut appuyer
     * dessus sans qu'elles crient.
     */
    private fun createAppHeader(): LinearLayout {
        val densite = resources.displayMetrics.density
        val appHeader = LinearLayout(this@SettingsActivity).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            gravity = Gravity.CENTER_VERTICAL
            val marge = Matiere.dp(this@SettingsActivity, 12f)
            setPadding(
                Matiere.dp(this@SettingsActivity, 16f), marge,
                Matiere.dp(this@SettingsActivity, 12f), marge
            )
        }

        val appTitle = TextView(this@SettingsActivity).apply {
            text = "Klavyé Kréyòl"
            textSize = 22f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            // Poids 1 : le titre occupe la place laissée par les deux pastilles.
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        /** Une commande du bandeau : une pastille de papier de 48 dp. */
        fun pastille(etiquette: String, description: String, action: () -> Unit) =
            FrameLayout(this@SettingsActivity).apply {
                tag = etiquette
                background = Matiere.papier(this@SettingsActivity, rayon = 24f)
                contentDescription = description
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
                val zone = (48 * densite).toInt()
                layoutParams = LinearLayout.LayoutParams(zone, zone).apply {
                    marginStart = Matiere.dp(this@SettingsActivity, 8f)
                }
            }

        // Le « ? » de la visite guidée (23.4.0) : demandé par la mère du
        // propriétaire, qui cherchait l'aide là où la placent la plupart des
        // applications plutôt qu'au pied de Dékolaj. Il ouvre le même menu de
        // chapitres que la ligne « Visite guidée ». Le point d'interrogation
        // est écrit, et non dessiné : c'est le seul signe de l'application
        // que tout le monde lit de la même façon.
        appHeader.addView(pastille("visite_aide", getString(R.string.visite_revoir)) {
            menuVisite()
        }.apply {
            addView(TextView(this@SettingsActivity).apply {
                text = "?"
                textSize = 19f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                gravity = Gravity.CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            })
        })

        // Les réglages du clavier vivent derrière cet engrenage, dans leur
        // propre écran : c'est la convention Android. Icône vectorielle et non
        // l'emoji ⚙️, que la police du système dessine à sa façon ; le tracé
        // est teinté à l'encre, le même sur tous les appareils.
        appHeader.addView(pastille("visite_reglages", "Réglages du clavier") {
            startActivity(Intent(this@SettingsActivity, KeyboardSettingsActivity::class.java))
        }.apply {
            addView(ImageView(this@SettingsActivity).apply {
                setImageResource(R.drawable.ic_settings_gear)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                imageTintList = android.content.res.ColorStateList.valueOf(
                    Matiere.couleur(Matiere.ENCRE)
                )
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                val marge = (12 * densite).toInt()
                setPadding(marge, marge, marge, marge)
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            })
        })

        appHeader.addView(appTitle, 0)
        return appHeader
    }

    /**
     * La barre des quatre destinations.
     *
     * Depuis la 27.5.0 elle est **en bas** sur téléphone, à portée du pouce,
     * et ne porte plus le bandeau : celui-ci est posé séparément en haut de
     * l'écran. Sur tablette couchée, elle reste le rail vertical de gauche
     * ([DeuxColonnes]), et le bandeau garde sa place au-dessus.
     */
    private fun createTabBar(): LinearLayout {
        val rail = navigationLaterale()
        return LinearLayout(this).apply {
            orientation = if (rail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            layoutParams = if (rail) {
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            } else {
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            setBackgroundColor(Matiere.couleur(Matiere.FOND))

            // Le filet qui détache la barre du contenu. En bas de l'écran il
            // passe au-dessus d'elle ; dans le rail, à sa droite. Plus
            // d'élévation : une ombre portée sous une barre de carton la
            // ferait flotter.
            val separator = View(this@SettingsActivity).apply {
                layoutParams = if (rail) {
                    LinearLayout.LayoutParams(
                        Matiere.dp(this@SettingsActivity, 1f),
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )
                } else {
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        Matiere.dp(this@SettingsActivity, 1f)
                    )
                }
                setBackgroundColor(Matiere.couleur(Matiere.FILET))
            }

            // Container pour les onglets
            val tabContainer = LinearLayout(this@SettingsActivity).apply {
                orientation = if (rail) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                // Hauteur suivant le contenu, et non 140 px figés : l'emoji seul en
                // réclamait 165 (60 dp), donc le libellé de chaque onglet était rogné
                // hors de la vue et la barre n'identifiait sept destinations que par
                // des emojis nus.
                layoutParams = if (rail) {
                    LinearLayout.LayoutParams(
                        (RAIL_LARGEUR_DP * resources.displayMetrics.density).toInt(),
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )
                } else {
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                gravity = if (rail) Gravity.CENTER_HORIZONTAL or Gravity.TOP else Gravity.CENTER
                val marge = Matiere.dp(this@SettingsActivity, 6f)
                if (rail) setPadding(0, Matiere.dp(this@SettingsActivity, 8f), 0, 0)
                else setPadding(marge, marge, marge, marge)
            }

            // Tab Dékolaj (« Démarrage » jusqu'en 22.4.0, mot kréyòl donné par le
            // propriétaire du projet). Tant que le clavier n'est pas actif,
            // l'onglet mène l'installation ; ensuite il montre la journée :
            // cartes à revoir, mot du jour, dernier jeu, progression.
            tabContainer.addView(createTab(0, R.drawable.ic_onglet_dekolaj, "Dékolaj"))

            // Tab Jé : les six jeux et le carnet derrière une seule
            // destination. Ils occupaient trois onglets sur sept, soit 43 % de
            // la barre, pour une activité que l'on choisit une fois par session.
            tabContainer.addView(createTab(TAB_JEUX, R.drawable.ic_onglet_je, "Jé"))

            // Tab Dictionnaire : le seul onglet qui ne joue à rien. On y cherche
            // un mot, dans un sens ou dans l'autre, et on lit ce qu'il veut
            // dire. Libellé français faute de mieux : aucune des sources du
            // projet n'atteste de forme kréyòl pour « dictionnaire », et on
            // n'en invente pas.
            tabContainer.addView(
                createTab(TAB_DICO, R.drawable.ic_onglet_dictionnaire, "Dictionnaire")
            )

            // Tab Statistiques
            tabContainer.addView(
                createTab(TAB_STATS, R.drawable.ic_onglet_progres, "Kréyòl an mwen")
            )

            // Guide et À Propos ne sont plus des onglets : ce sont des pages de
            // référence que l'on lit une fois, pas des destinations
            // quotidiennes. Elles s'ouvrent depuis le pied de l'onglet
            // Dékolaj, en plein écran (voir SheetFragment).

            if (rail) {
                addView(tabContainer)
                addView(separator)
            } else {
                addView(separator)
                addView(tabContainer)
            }
        }
    }
    
    /** Préférences partagées avec le service de saisie pour la progression. */
    private fun gamificationPrefs() =
        getSharedPreferences("kreyol_gamification_prefs", Context.MODE_PRIVATE)

    /** Un palier a-t-il été franchi sans que l'utilisateur ait rouvert ses statistiques ? */
    private fun hasPendingLevelBadge(): Boolean =
        gamificationPrefs().getBoolean(PREF_LEVEL_BADGE_PENDING, false)

    /**
     * Un onglet : le dessin au-dessus du mot, sur une tuile de kraft quand il
     * est actif.
     *
     * L'emoji a disparu en 27.5.0 : quatre emojis de familles différentes
     * (une maison en couleur, une manette grise, des livres, un graphique) ne
     * faisaient pas une barre, et chaque téléphone les dessinait à sa façon.
     * Quatre tracés à l'encre, de la même main, les remplacent. L'actif se lit
     * à trois signes et non à la seule couleur : la tuile de kraft, le mot en
     * gras et en blanc (7,61:1), le dessin en kraft clair (5,53:1).
     */
    private fun createTab(tabIndex: Int, icone: Int, label: String): LinearLayout {
        val actif = tabIndex == currentTab
        val densite = resources.displayMetrics.density
        return LinearLayout(this).apply {
            tag = "visite_onglet_$tabIndex"
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val h = Matiere.dp(this@SettingsActivity, 6f)
            setPadding(
                h, Matiere.dp(this@SettingsActivity, 8f), h,
                Matiere.dp(this@SettingsActivity, 6f)
            )
            layoutParams = if (navigationLaterale()) {
                // Dans le rail : empilés en haut, chacun à sa hauteur.
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (4 * densite).toInt()
                    marginStart = Matiere.dp(this@SettingsActivity, 6f)
                    marginEnd = Matiere.dp(this@SettingsActivity, 6f)
                }
            } else {
                // Hauteur imposée, et non suivant le contenu : « Kréyòl an
                // mwen » passe à la ligne là où « Jé » tient sur une, et sans
                // cela sa tuile serait la seule à descendre jusqu'en bas.
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    .apply { marginStart = 1; marginEnd = 1 }
            }
            // Le plancher des quatre, quelle que soit la police du système.
            minimumHeight = Matiere.dp(this@SettingsActivity, 60f)
            // La tuile de l'onglet actif, en kraft : celui du dos des cartes.
            background = if (actif) Matiere.pilule(this@SettingsActivity, Matiere.KRAFT, 14f)
                else null
            val encre = Matiere.couleur(if (actif) Matiere.BOIS_CLAIR else Matiere.ENCRE_ATTENUEE)

            val iconeVue = ImageView(this@SettingsActivity).apply {
                setImageResource(icone)
                scaleType = ImageView.ScaleType.FIT_CENTER
                imageTintList = android.content.res.ColorStateList.valueOf(encre)
                val cote = (26 * densite).toInt()
                layoutParams = LinearLayout.LayoutParams(cote, cote)
            }

            // Label du tab
            val labelView = TextView(this@SettingsActivity).apply {
                text = label
                // 11sp : quatre onglets se partagent la largeur au lieu de
                // sept. Vérifié à 360 dp : les quatre libellés tiennent encore
                // sur une ligne, « Kréyòl an mwen » compris. À police système
                // agrandie il passe sur deux lignes, ce que le garde-fou
                // ci-dessous autorise ; il n'est jamais rogné.
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding(0, Matiere.dp(this@SettingsActivity, 3f), 0, 0)
                // Un libellé plus long que sa colonne doit passer à la ligne ou
                // se terminer en points de suspension, jamais repousser ses
                // voisins.
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(if (actif) Color.WHITE else encre)
                setTypeface(null, if (actif) Typeface.BOLD else Typeface.NORMAL)
            }

            // Pastille de niveau non vu : le franchissement d'un palier n'est
            // célébré qu'au dessin du contenu de l'onglet statistiques. Sans ce
            // repère, quelqu'un qui ouvre l'application et reste sur Dékolaj
            // ne saurait jamais qu'il a quelque chose à y voir.
            if (tabIndex == TAB_STATS && hasPendingLevelBadge()) {
                levelBadgeDrawn = true
                addView(FrameLayout(this@SettingsActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    addView(iconeVue)
                    addView(View(this@SettingsActivity).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            (10 * densite).toInt(), (10 * densite).toInt()
                        ).apply { gravity = Gravity.TOP or Gravity.END }
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.OVAL
                            setColor(Color.parseColor("#FF8C00"))
                            // Cerclée de ce qu'elle a derrière elle, pour se
                            // détacher du dessin aussi bien sur la tuile que
                            // sur le carton.
                            setStroke(
                                (2 * densite).toInt(),
                                Matiere.couleur(if (actif) Matiere.KRAFT else Matiere.FOND)
                            )
                        }
                    })
                })
            } else {
                if (tabIndex == TAB_STATS) levelBadgeDrawn = false
                addView(iconeVue)
            }
            addView(labelView)

            setOnClickListener { allerAOnglet(tabIndex) }
        }
    }
    
    /**
     * Reconstruit la barre après un changement d'onglet, pour que l'onglet actif
     * change d'aspect.
     *
     * Elle recopiait auparavant toute la construction de [createTabBar], et les deux
     * copies ont divergé : l'engrenage des réglages et la correction de hauteur des
     * onglets n'existaient que dans l'original, donc ne s'affichaient jamais, cette
     * fonction étant appelée dès le premier changement d'onglet. Une seule
     * construction fait désormais autorité.
     */
    private fun updateTabBar() {
        tabBar.removeAllViews()
        val fraiche = createTabBar()
        val enfants = (0 until fraiche.childCount).map { fraiche.getChildAt(it) }
        fraiche.removeAllViews() // une vue ne peut pas avoir deux parents
        enfants.forEach { tabBar.addView(it) }
        // Les enfants neufs n'ont pas encore l'écart de l'encoche (paysage).
        BordABord.ecarterLateralement(enfants)
    }

    // Onglet 1 : Dékolaj (installation, puis accueil du jour)
    fun createOnboardingContent(): LinearLayout {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val isEnabled = isKeyboardEnabled()
        val isSelected = isKeyboardSelected()
        // Distingue le tout premier setup d'un retour après désélection
        // (mise à jour système, changement de clavier...) : le ton et
        // l'habillage diffèrent, mais les étapes restent les mêmes
        val hasCompletedBefore = onboardingPrefs().getBoolean("onboarding_completed", false)

        // Toute reconstruction complète de l'onglet (retour au premier plan,
        // changement détecté dans les réglages système) rend la main à
        // l'ouverture automatique : c'est l'étape qui reste à faire qui doit
        // être dépliée, pas celle que l'utilisateur avait ouverte à la main
        // deux écrans plus tôt.
        etapeConfigOuverte = null

        // 🔍 Log pour déboguer l'état du clavier
        Log.d("SettingsActivity", "📋 État du clavier: isEnabled=$isEnabled, isSelected=$isSelected")

        // Jalons du tunnel d'activation (horodatés une seule fois)
        if (isEnabled) recordFunnelStep("funnel_keyboard_enabled")
        if (isSelected) recordFunnelStep("funnel_keyboard_selected")

        // Nudge « activation inachevée » : l'utilisateur est allé dans les
        // réglages mais le clavier n'est toujours pas activé — le cas le
        // plus fréquent est l'abandon au second des deux avertissements
        // système (qui annule silencieusement l'activation)
        val settingsVisitAt = onboardingPrefs().getLong("settings_visit_at", 0L)
        if (isEnabled && settingsVisitAt != 0L) {
            onboardingPrefs().edit().remove("settings_visit_at").apply()
        }
        val showIncompleteNudge = !isEnabled && settingsVisitAt != 0L
        if (showIncompleteNudge) recordFunnelStep("funnel_settings_return_no_enable")

        // Retour au clavier après un détour : l'utilisateur a déjà configuré
        // l'application, le clavier est toujours installé, mais ce n'est plus
        // lui qui s'ouvre. C'est l'état où l'on se retrouve après un appui
        // long sur la barre d'espace suivi d'un choix dans le sélecteur
        // système — et l'observation de terrain qui a motivé cette carte est
        // que personne n'en revient tout seul.
        //
        // Android interdit à un clavier de se remettre en service lui-même :
        // un IME peut demander à partir (showInputMethodPicker), jamais à
        // revenir. Une fois l'autre clavier actif, il n'y a plus rien à
        // chercher dans le clavier, et le seul chemin de retour passe par
        // l'application ou par la petite icône de la barre de navigation. La
        // carte est donc placée en tête, avant même la configuration rapide.
        val clavierEndormi = hasCompletedBefore && isEnabled && !isSelected
        if (clavierEndormi) {
            mainLayout.addView(creerClavierEndormi())
            mainLayout.addView(createSpacing(16))
        }

        // Accueil du jour (22.5.0, repris de LuxKeyb 29.4.0). Une fois le
        // clavier installé et l'installation déjà menée à terme une fois,
        // l'onglet ne s'ouvre plus sur la configuration, faite pour de bon, mais
        // sur ce qui fait revenir : les cartes à revoir, le mot du jour, le
        // dernier jeu, la progression. Tout ce qui concerne la configuration
        // passe dans un volet replié, sous une seule ligne. Tant que le clavier
        // n'est pas actif, rien ne change.
        val modeDuJour = AccueilDuJour.mode(hasCompletedBefore, isEnabled, isSelected) == ModeAccueil.DU_JOUR
        val cible: LinearLayout = if (!modeDuJour) mainLayout else LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, enDp(12), 0, 0)
        }
        if (modeDuJour) {
            mainLayout.addView(creerAccueilDuJour())
            // Le correcteur était rangé dans le volet replié ci-dessous, que
            // personne ne rouvre une fois le clavier installé : un utilisateur
            // configuré ne le découvrait jamais. Android interdit de le choisir
            // à sa place, donc on le lui propose ici, jusqu'à ce qu'il le fasse
            // ou qu'il dise « plus tard ».
            if (!isSpellCheckerSelected() &&
                !onboardingPrefs().getBoolean(PREF_CORRECTEUR_ACCUEIL_MASQUE, false)) {
                mainLayout.addView(carteCorrecteurAccueil())
            }
            mainLayout.addView(createSpacing(8))
            mainLayout.addView(ligneReglagesClavier())
            mainLayout.addView(ligneConfiguration(cible))
            mainLayout.addView(cible)
            mainLayout.addView(createSpacing(16))
        }

        // Bandeau de réussite : le clavier est utilisable dès qu'il est
        // activé et sélectionné, avant même que l'utilisateur ait écrit quoi
        // que ce soit. Son texte le dit alors sans prétendre que la
        // configuration est terminée, sinon il contredirait l'anneau 2/3.
        if (isEnabled && isSelected) {
            cible.addView(createReadyBanner(aEcritUnMot()))
            cible.addView(createSpacing(12))
            if (!modeDuJour) cible.addView(ligneReglagesClavier())
        }

        // Carte de configuration, isolée dans son propre conteneur : déplier
        // une étape ne reconstruit qu'elle, et ne refait pas le clavier
        // d'essai (rechargement des dictionnaires, perte du texte déjà tapé
        // dedans).
        val conteneurConfig = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        remplirCarteConfig(conteneurConfig, isEnabled, isSelected, hasCompletedBefore, showIncompleteNudge)
        // Clavier endormi : la carte de configuration redirait avec un anneau
        // 1/3 ce que la page vient de dire. Il n'y a qu'une chose à faire, et
        // l'écran tient alors en une hauteur, sans défilement.
        if (!clavierEndormi) {
            cible.addView(conteneurConfig)
            cible.addView(createSpacing(24))
        }

        // Essai du clavier : un vrai clavier interactif avec suggestions
        // bilingues, à essayer sans rien installer. Il ouvrait l'onglet, pour
        // que la motivation précède la mécanique, mais il occupait alors toute
        // la hauteur visible et repoussait sous la ligne de flottaison le
        // bouton qui ouvre les réglages Android : l'action attendue de
        // l'utilisateur ne se voyait plus sans faire défiler. Il passe donc
        // sous la carte de configuration, où il reste la première chose que
        // l'on rencontre en descendant. Inutile pour un utilisateur qui
        // revient après une désélection : il connaît déjà.
        if ((!isEnabled || !isSelected) && !hasCompletedBefore) {
            cible.addView(createDemoKeyboardCard())
            cible.addView(createSpacing(24))
        }

        // Correcteur orthographique : fonctionnalité indépendante des 3 étapes
        // critiques (fonctionne même sans avoir activé le clavier Kréyòl),
        // sortie du parcours numéroté pour ne pas laisser croire à une
        // "étape 4" alors que la barre de progression annonce 3 étapes
        val extrasTitle = TextView(this).apply {
            text = "🚀 Pou ay pli lwen (optionnel)"
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        if (!clavierEndormi) {
            cible.addView(extrasTitle)

            cible.addView(createSpellCheckerCard())
            cible.addView(createSpacing(24))
        }

        // Bascule d'un clavier à l'autre : l'aller et le retour n'utilisent
        // pas le même geste (chemins vérifiés à l'émulateur), et c'est le
        // retour vers le kréyòl qui bloque les utilisateurs, l'appui long sur
        // la barre d'espace des autres claviers ne changeant que leur propre
        // langue. Affiché une fois la configuration terminée, au moment où la
        // question se pose vraiment.
        if (isEnabled && isSelected) {
            val switchCard = createRoundedCard("#E3F2FD")

            val switchTitle = TextView(this).apply {
                text = "🔄 Passer du français au kréyòl, et l'inverse"
                textSize = 18f
                setTextColor(Color.parseColor("#0D47A1"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 12)
            }

            val switchIntro = TextView(this).apply {
                text = "Klavyé Kréyòl ne remplace pas vos autres claviers : il s'ajoute à la " +
                        "liste, et vous passez de l'un à l'autre en deux secondes."
                textSize = 14f
                setTextColor(Color.parseColor("#1565C0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 12)
            }

            val switchAwayTitle = TextView(this).apply {
                text = "➡️ Quitter le kréyòl"
                textSize = 15f
                setTextColor(Color.parseColor("#0D47A1"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 4)
            }

            val switchAway = TextView(this).apply {
                text = "Appuyez une seconde sur la barre d'espace du clavier créole (le 🌐 dans " +
                        "son coin le rappelle), puis touchez le clavier voulu."
                textSize = 14f
                setTextColor(Color.parseColor("#1565C0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 12)
            }

            val switchBackTitle = TextView(this).apply {
                text = "⬅️ Revenir au kréyòl"
                textSize = 15f
                setTextColor(Color.parseColor("#0D47A1"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 4)
            }

            val switchBack = TextView(this).apply {
                text = "Le geste n'est pas le même : ailleurs, l'appui long sur la barre d'espace " +
                        "ne change que la langue de ce clavier. Touchez plutôt l'icône de clavier " +
                        "en bas de l'écran, dans la barre de navigation."
                textSize = 14f
                setTextColor(Color.parseColor("#1565C0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 12)
            }

            val switchNote = TextView(this).apply {
                text = "Le choix vaut pour toutes vos applications et survit au redémarrage. " +
                        "Sans icône de clavier en bas, le bouton ci-dessous ouvre le même sélecteur."
                textSize = 13f
                setTextColor(Color.parseColor("#5C6BC0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 16)
            }

            val switchButton = Button(this).apply {
                text = "Ouvrir le sélecteur de claviers"
                textSize = 15f
                setBackgroundColor(Color.parseColor("#0080FF"))
                setTextColor(Color.WHITE)
                setPadding(24, 16, 24, 16)
                setOnClickListener { openInputMethodPicker() }
            }

            switchCard.addView(switchTitle)
            switchCard.addView(switchIntro)
            switchCard.addView(switchAwayTitle)
            switchCard.addView(switchAway)
            switchCard.addView(switchBackTitle)
            switchCard.addView(switchBack)
            switchCard.addView(switchNote)
            switchCard.addView(switchButton)

            cible.addView(switchCard)
            cible.addView(createSpacing(16))
        }

        // Section "Astuce" si tout est configuré
        if (isEnabled && isSelected) {
            val tipCard = createRoundedCard("#FFF9E6")
            
            val tipHeader = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 0, 0, 8)
            }
            
            val tipIcon = TextView(this).apply {
                text = "💡"
                textSize = 24f
                setPadding(0, 0, 12, 0)
            }
            
            val tipTitle = TextView(this).apply {
                text = "Astuce de la semaine"
                textSize = 16f
                setTextColor(Color.parseColor("#F57C00"))
                setTypeface(null, Typeface.BOLD)
            }
            
            tipHeader.addView(tipIcon)
            tipHeader.addView(tipTitle)
            
            val tipText = TextView(this).apply {
                text = getTipOfTheWeek()
                textSize = 14f
                setTextColor(Color.parseColor("#666666"))
                setLineSpacing(0f, 1.3f)
            }
            
            tipCard.addView(tipHeader)
            tipCard.addView(tipText)
            
            mainLayout.addView(tipCard)
            mainLayout.addView(createSpacing(16))
            
            // Lien vers statistiques
            val statsLinkCard = createRoundedCard("#E8F5E9")
            
            val statsLinkLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            
            val statsIcon = TextView(this).apply {
                text = "📊"
                textSize = 32f
                setPadding(0, 0, 16, 0)
            }
            
            val statsTextContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }
            
            val statsTitle = TextView(this).apply {
                text = "Découvrez vos statistiques"
                textSize = 16f
                setTextColor(Color.parseColor("#2E7D32"))
                setTypeface(null, Typeface.BOLD)
            }
            
            val statsDesc = TextView(this).apply {
                text = "Suivez votre progression et montez en niveau !"
                textSize = 13f
                setTextColor(Color.parseColor("#558B2F"))
            }
            
            statsTextContainer.addView(statsTitle)
            statsTextContainer.addView(statsDesc)
            
            val statsArrow = TextView(this).apply {
                text = "→"
                textSize = 24f
                setTextColor(Color.parseColor("#2E7D32"))
            }
            
            statsLinkLayout.addView(statsIcon)
            statsLinkLayout.addView(statsTextContainer)
            statsLinkLayout.addView(statsArrow)
            
            statsLinkCard.addView(statsLinkLayout)
            statsLinkCard.setOnClickListener {
                // Et non `currentItem = 1` : le pager est cyclique, et la
                // position absolue 1 est le bord gauche de la plage virtuelle.
                // Le contenu affiché était bien celui des statistiques, mais on
                // atterrissait là où il n'y a plus rien à balayer vers la
                // gauche. On vise la position la plus proche du bon onglet.
                allerAOnglet(TAB_STATS)
            }

            // L'accueil du jour a sa propre carte de progression
            if (!modeDuJour) mainLayout.addView(statsLinkCard)
        }

        // Guide et À Propos ont quitté la barre d'onglets : ce sont des pages
        // qu'on lit une fois, et elles y coûtaient deux septièmes de la largeur
        // à chaque ouverture de l'application. Elles atterrissent ici, en pied
        // de l'écran de configuration, qui est déjà l'endroit où l'on vient
        // quand on cherche à comprendre plutôt qu'à jouer.
        mainLayout.addView(createSpacing(8))
        mainLayout.addView(createReferenceLink(
            "📖", "Guide d'utilisation",
            "Réglages, correcteur, astuces de saisie",
            SheetFragment.PAGE_GUIDE
        ))
        mainLayout.addView(createSpacing(8))
        mainLayout.addView(createReferenceLink(
            "ℹ️", "À propos",
            "Version, sources des données, licences",
            SheetFragment.PAGE_A_PROPOS
        ))
        // La visite se revoit d'ici, chapitre par chapitre : voir [menuVisite].
        mainLayout.addView(createSpacing(8))
        mainLayout.addView(createReferenceLink(
            "🧭", getString(R.string.visite_revoir),
            getString(R.string.visite_revoir_resume),
            page = null
        ) { menuVisite() })
        mainLayout.addView(createSpacing(16))

        return mainLayout
    }

    // ===== Accueil du jour (onglet Dékolaj) =====

    private fun accueilPrefs() = getSharedPreferences(ACCUEIL_PREFS, Context.MODE_PRIVATE)

    /**
     * Retient le dernier jeu ouvert, pour la carte « Rejouer » de l'accueil.
     * Un fichier de préférences à part, exclu de toute sauvegarde et du
     * transfert d'appareil : c'est une trace d'usage, elle ne quitte pas le
     * téléphone.
     */
    internal fun retenirDernierJeu(emoji: String, nom: String) {
        accueilPrefs().edit()
            .putString(PREF_DERNIER_JEU_NOM, nom)
            .putString(PREF_DERNIER_JEU_EMOJI, emoji)
            .apply()
    }

    /** Ouvre l'onglet Jé, et le jeu [nom] dedans s'il est donné. */
    private fun ouvrirJeux(nom: String? = null) {
        jeuDemande = nom
        revisionDemandee = false
        allerAOnglet(TAB_JEUX)
    }

    /** Ouvre Sonjé avec sa séance de révision déjà lancée. */
    private fun lancerRevisionDepuisAccueil() {
        jeuDemande = JEU_SONJE
        revisionDemandee = true
        allerAOnglet(TAB_JEUX)
    }

    /**
     * Une carte de l'accueil. Sans couleur donnée, c'est une feuille de papier
     * posée sur le carton ([Matiere.papier]), filet compris : le blanc pur des
     * cartes d'avant la 27.5.0 ne se détachait plus du carton, et un bloc de
     * couleur par sujet faisait autant de rubriques concurrentes.
     */
    private fun carteAccueil(fond: Int? = null): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(enDp(18), enDp(16), enDp(18), enDp(16))
        background = if (fond == null) Matiere.papier(this@SettingsActivity) else
            GradientDrawable().apply {
                cornerRadius = enDp(16).toFloat()
                setColor(fond)
            }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = enDp(12) }
        isClickable = true
        isFocusable = true
    }

    private fun texteAccueil(texte: CharSequence, taille: Float, couleur: Int, gras: Boolean = false) =
        TextView(this).apply {
            text = texte
            textSize = taille
            setTextColor(couleur)
            if (gras) setTypeface(null, Typeface.BOLD)
            setLineSpacing(0f, 1.15f)
        }

    private fun boutonAccueil(libelle: String, fond: Int, encre: Int, action: () -> Unit) =
        Button(this).apply {
            text = libelle
            textSize = 15f
            isAllCaps = false
            setTextColor(encre)
            background = GradientDrawable().apply {
                cornerRadius = enDp(22).toFloat()
                setColor(fond)
            }
            setPadding(enDp(20), enDp(8), enDp(20), enDp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(12) }
            setOnClickListener { action() }
        }

    /**
     * L'accueil d'un utilisateur installé.
     *
     * Jusqu'à la 27.5.0 il portait quatre cartes, les cartes à revoir en
     * tête sur un aplat violet, puis le mot du jour, le dernier jeu et la
     * progression. Trois choses ont changé en 27.6.0, portées de LuxKeyb
     * 74.1.0 :
     *
     * - **le mot du jour passe en tête** : c'est le geste du jour, celui pour
     *   lequel on ouvre l'application, et il prend deux secondes ;
     * - **les cartes à revoir se montrent** au lieu de s'annoncer. L'aplat
     *   violet disait « 6 cartes à revoir » sans en montrer une seule, alors
     *   que ce sont elles qu'on vient chercher, et que l'accueil est le seul
     *   endroit où le carnet se voit sans qu'on l'ouvre. Voir [sectionARevoir] ;
     * - **la progression quitte l'accueil** : elle est le sujet entier de
     *   « Kréyòl an mwen », et sa carte restait sur ses points de suspension
     *   le temps que le fichier d'usage soit lu, ce qui laissait une carte
     *   vide en bas de l'écran.
     *
     * Le mot du jour lit le fichier d'usage : il se remplit sur un fil à part
     * pour ne pas figer l'onglet à chaque retour, qui le reconstruit (LuxKeyb
     * y a perdu 8 secondes d'écran vide sur un émulateur lent). L'esquisse
     * s'affiche tout de suite.
     */
    private fun creerAccueilDuJour(): LinearLayout {
        val colonne = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)

        // La date seule en titre : aucune source du projet ne donne de
        // salutation kréyòl à mettre ici, et on n'en invente pas.
        colonne.addView(texteAccueil(
            SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)
                .format(Date()).replaceFirstChar { it.uppercase() },
            24f, encre, gras = true
        ).apply { setPadding(0, 0, 0, enDp(14)) })

        // 1. Le mot du jour, rempli en arrière-plan
        val tvMot = texteAccueil("…", 30f, encre, gras = true)
        val tvGlose = texteAccueil("", 16f, gris).apply { visibility = View.GONE }
        // Cachée tant que la pochette est scellée : sous « À déchirer », elle
        // promettrait la fiche d'un mot qu'on ne connaît pas encore.
        // Bleu assombri en 27.6.0 : sur le papier, le #1976D2 d'avant tombait
        // à 4,34:1, sous le seuil d'un texte de 14 sp. Celui-ci fait 5,42:1.
        val tvVersDico = texteAccueil("Voir dans le dictionnaire ›", 14f, Color.parseColor("#1565C0")).apply {
            setPadding(0, enDp(8), 0, 0)
            visibility = View.GONE
        }
        // La pochette scellée, montrée au lieu d'être dite (27.20.0) : le
        // sachet de madras et les trois faits qu'on peut donner sans déflorer
        // le mot. Voir [sceller].
        val zoneScellee = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            // Largeur imposée : en wrap_content, la colonne à poids se mesure
            // à sa largeur désirée puis se fait rogner, et le texte est coupé.
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            visibility = View.GONE
        }
        // Ce que la carte ajoute une fois ouverte : la phrase d'auteur et son
        // crédit, les pastilles de rareté et de source, le mot voisin. Voir
        // [devoilerLeMotDuJour].
        val zoneExtras = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        // Le mot du jour se montre comme une carte du carnet une fois sa
        // pochette ouverte : voir [devoilerLeMotDuJour].
        val zoneVignetteMot = FrameLayout(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(10) }
        }
        val carteMot = carteAccueil().apply {
            // Surtitre à l'encre atténuée depuis la 27.6.0 : l'orange #FF8C00
            // d'avant faisait 2,20:1 sur le papier, illisible à 12 sp, et il
            // criait plus fort que le mot qu'il annonce.
            addView(Matiere.surtitre(this@SettingsActivity, "Mot du jour").apply {
                (layoutParams as LinearLayout.LayoutParams).bottomMargin = enDp(4)
            })
            addView(zoneScellee)
            addView(tvMot)
            addView(zoneVignetteMot)
            addView(tvGlose)
            addView(zoneExtras)
            addView(tvVersDico)
        }
        colonne.addView(carteMot)

        // 2. Les cartes à revoir, montrées plutôt qu'annoncées.
        colonne.addView(sectionARevoir())

        // 3. Le dernier jeu. « Rejouer » et non « Reprendre » : le jeu repart
        // d'une partie neuve.
        val nomJeu = accueilPrefs().getString(PREF_DERNIER_JEU_NOM, null)
        val emojiJeu = accueilPrefs().getString(PREF_DERNIER_JEU_EMOJI, null)
        colonne.addView(carteAccueil().apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(texteAccueil(emojiJeu ?: "🎮", 30f, encre).apply {
                setPadding(0, 0, enDp(14), 0)
            })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                if (nomJeu != null) {
                    addView(texteAccueil("Rejouer à $nomJeu", 18f, encre, gras = true))
                    addView(texteAccueil("Votre dernier jeu", 14f, gris))
                } else {
                    addView(texteAccueil("Choisir un jeu", 18f, encre, gras = true))
                    addView(texteAccueil("Six jeux pour apprendre les mots", 14f, gris))
                }
            })
            addView(texteAccueil("›", 26f, gris))
            setOnClickListener { ouvrirJeux(nomJeu) }
        })

        // 4. Le magazine, en grand depuis la 27.20.0 : voir [carteMagazine].
        colonne.addView(carteMagazine())

        // La progression a quitté l'accueil en 27.6.0 : elle est le sujet
        // entier de « Kréyòl an mwen », et sa carte restait sur ses points de
        // suspension le temps que le fichier d'usage soit lu.

        Thread {
            val (mot, _) = getWordOfTheDay()
            val entree = TranslationDictionary.entree(this, mot)
            val glose = entree?.glose
            val ouverte = MotDuJour.estOuverte(this, mot)
            val rarete = com.example.kreyolkeyboard.carnet.Rarete.pourRang(
                com.example.kreyolkeyboard.carnet.Carnet.rang(this, mot)
            )
            // Tout ce que les actifs savent de ce mot, lu ici : les gloses,
            // les phrases du corpus, les compteurs de frappe et le paysage.
            val vu = MotDuJourVu(
                mot = mot,
                glose = glose,
                rarete = rarete,
                source = entree?.libelleSource ?: "",
                voisin = entree?.complement?.voisins?.firstOrNull(),
                phrase = TranslationDictionary.exemples(this, mot).firstOrNull(),
                foisEcrit = com.example.kreyolkeyboard.carnet.PreuveDeFrappe.foisEcrite(this, mot)
            )
            val vignette = if (ouverte) vignetteDuMotDuJour(mot) else null
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (ouverte) devoilerLeMotDuJour(
                    carteMot, tvMot, tvGlose, tvVersDico, zoneVignetteMot,
                    zoneScellee, zoneExtras, vu, vignette
                )
                else sceller(
                    carteMot, tvMot, tvGlose, tvVersDico, zoneVignetteMot,
                    zoneScellee, zoneExtras, vu
                )
            }
        }.start()

        // Sur une tablette couchée, les cartes tiennent en deux rangées sous
        // la date (v23.0.0, repris de LuxKeyb 34.2.0).
        if (DeuxColonnes.actives(this)) DeuxColonnes.parPaires(colonne, 1)

        return colonne
    }

    /** Une pastille de l'accueil : un mot court sur une pilule de couleur. */
    private fun pastilleAccueil(texte: String, fond: String, encre: Int) =
        TextView(this).apply {
            text = texte
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            background = Matiere.pilule(this@SettingsActivity, fond, 10f)
            setPadding(enDp(8), enDp(2), enDp(8), enDp(3))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = enDp(6) }
        }

    /** Le filet qui sépare deux lignes d'une même carte. */
    private fun filetAccueil(hautMarge: Int = 13, basMarge: Int = 11) = View(this).apply {
        setBackgroundColor(Matiere.couleur(Matiere.FILET))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, enDp(1)
        ).apply { topMargin = enDp(hautMarge); bottomMargin = enDp(basMarge) }
    }

    /**
     * La carte du magazine sur l'accueil (27.20.0).
     *
     * Elle était une ligne : une couverture de 34 × 48 dp, « Lire le magazine »,
     * « Gratuit, un numéro par mois », un chevron. À cette taille une
     * couverture n'est plus une image, c'est une tache, et la carte disait
     * qu'un magazine existe sans dire ce qu'il y a dedans ce mois-ci. Elle
     * prend maintenant la couverture en 96 dp, le titre du numéro, et un
     * bouton qui dit quoi faire. Mesuré sur la maquette : sur un écran de
     * 844 dp, les cinq cartes tiennent encore sans défiler.
     *
     * **Deux états, et le second parle de vous** :
     *
     * - un numéro commencé et pas fini ([Magazine.derniereLecture]) : la carte
     *   propose de le reprendre, page à l'appui, et la parution du mois passe
     *   en une ligne sous un filet. Un numéro lu jusqu'au bout ne se reprend
     *   pas, l'accueil revient alors à la couverture ;
     * - sinon : le numéro du mois, avec une pastille « Nouveau » **tant qu'il
     *   n'a pas été ouvert**. Une pastille qui reste allumée après coup
     *   apprend à ne plus la croire.
     *
     * Tout ce qui lit les actifs ou les préférences se fait sur un fil, comme
     * le mot du jour et les cartes à revoir : la liste, les couvertures et la
     * page retenue. L'esquisse (la place creusée et deux lignes) est posée
     * d'emblée, sinon l'accueil montre un trou le temps d'un démarrage à
     * froid.
     */
    private fun carteMagazine(): View {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val carte = carteAccueil()
        carte.addView(Matiere.surtitre(this, "Le magazine").apply {
            (layoutParams as LinearLayout.LayoutParams).bottomMargin = enDp(8)
        })
        val esquisse = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(View(this@SettingsActivity).apply {
                background = Matiere.creux(this@SettingsActivity, 3f)
                layoutParams = LinearLayout.LayoutParams(enDp(96), enDp(136)).apply {
                    rightMargin = enDp(14)
                }
            })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil("Lire le magazine", 19f, encre, gras = true))
                addView(texteAccueil("Gratuit, un numéro par mois", 13f, gris))
            })
        }
        carte.addView(esquisse)

        Thread {
            val numeros = Magazine.numeros(this)
            val dernier = numeros.firstOrNull()
            val reprise = Magazine.derniereLecture(this)
            val imageDernier = dernier?.let { Magazine.couverture(this, it) }
            val imageReprise = reprise?.let { Magazine.couverture(this, it.numero) }
            val nouveau = dernier != null && !Magazine.estOuvert(this, dernier)
            runOnUiThread {
                if (isFinishing || isDestroyed || dernier == null) return@runOnUiThread
                carte.removeView(esquisse)
                if (reprise != null && reprise.numero.id != dernier.id) {
                    remplirReprise(carte, reprise, imageReprise, dernier, imageDernier, nouveau)
                } else if (reprise != null) {
                    remplirReprise(carte, reprise, imageReprise, null, null, false)
                } else {
                    remplirNumeroDuMois(carte, dernier, imageDernier, nouveau, numeros.size)
                }
            }
        }.start()
        return carte
    }

    /** La couverture d'un numéro, posée ou en attente. */
    private fun couvertureMagazine(image: Bitmap?, largeur: Int, hauteur: Int, margeDroite: Int) =
        ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_XY
            if (image != null) setImageBitmap(image)
            else background = Matiere.creux(this@SettingsActivity, 3f)
            layoutParams = LinearLayout.LayoutParams(enDp(largeur), enDp(hauteur)).apply {
                rightMargin = enDp(margeDroite)
            }
        }

    /** Le numéro du mois : couverture en grand, niveau, titre, « Lire ». */
    private fun remplirNumeroDuMois(
        carte: LinearLayout, n: Magazine.Numero, image: Bitmap?, nouveau: Boolean, total: Int
    ) {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(couvertureMagazine(image, 96, 136, 14))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    addView(pastilleAccueil(n.niveau, Matiere.KRAFT, Color.WHITE))
                    if (nouveau) addView(pastilleAccueil("Nouveau", "#27864D", Color.WHITE))
                })
                addView(texteAccueil(n.titre, 19f, encre, gras = true).apply {
                    setPadding(0, enDp(6), 0, 0)
                })
                addView(texteAccueil("${n.sousTitre()} · gratuit", 13f, gris))
                addView(boutonAccueil("Lire", Matiere.couleur("#27864D"), Color.WHITE) {
                    ouvrirLeMagazine(n, 1)
                })
            })
        })
        carte.addView(texteAccueil("Tous les numéros ($total) ›", 14f, Matiere.couleur("#1565C0")).apply {
            setPadding(0, enDp(10), 0, 0)
            setOnClickListener { EcranMagazine().show(supportFragmentManager, "magazine") }
        })
        carte.setOnClickListener { EcranMagazine().show(supportFragmentManager, "magazine") }
        carte.contentDescription = "Le magazine. ${n.annonce()}"
    }

    /** Un numéro commencé : où l'on s'est arrêté, et de quoi continuer. */
    private fun remplirReprise(
        carte: LinearLayout, lecture: Magazine.Lecture, image: Bitmap?,
        paru: Magazine.Numero?, imageParu: Bitmap?, nouveau: Boolean
    ) {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val n = lecture.numero
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(couvertureMagazine(image, 72, 102, 14))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil("Reprendre ${n.titre}", 19f, encre, gras = true))
                addView(texteAccueil(
                    "Page ${lecture.page} sur ${n.pages} · ${n.niveau} · ${n.numero}", 13f, gris
                ).apply { setPadding(0, enDp(4), 0, 0) })
                // La barre est un graphique, pas un texte : la ligne au-dessus
                // dit déjà la page, et c'est elle que lit TalkBack.
                addView(LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    background = Matiere.creux(this@SettingsActivity, 4f)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, enDp(7)
                    ).apply { topMargin = enDp(9) }
                    addView(View(this@SettingsActivity).apply {
                        background = GradientDrawable().apply {
                            cornerRadius = enDp(4).toFloat()
                            setColor(Matiere.couleur("#27864D"))
                        }
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.MATCH_PARENT, lecture.avance
                        )
                    })
                    addView(View(this@SettingsActivity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.MATCH_PARENT, 1f - lecture.avance
                        )
                    })
                })
                addView(boutonAccueil("Continuer", Matiere.couleur("#27864D"), Color.WHITE) {
                    ouvrirLeMagazine(n, lecture.page)
                })
            })
        })
        carte.setOnClickListener { ouvrirLeMagazine(n, lecture.page) }
        carte.contentDescription =
            "Reprendre ${n.titre}, page ${lecture.page} sur ${n.pages}"

        // La parution du mois, en une ligne : elle ne vole pas la place de la
        // lecture en cours, mais elle ne se cache pas non plus.
        if (paru == null) return
        carte.addView(filetAccueil())
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(couvertureMagazine(imageParu, 30, 42, 11))
            // Deux lignes courtes plutôt qu'une longue : entre la vignette et
            // la pastille il reste 217 dp, et « La marchande de poisson vient
            // de paraître » s'y fait rogner au lieu de passer à la ligne.
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil(paru.titre, 13f, encre, gras = true))
                addView(texteAccueil("vient de paraître", 12f, gris))
            })
            if (nouveau) addView(pastilleAccueil("Nouveau", "#27864D", Color.WHITE))
            setOnClickListener { EcranMagazine().show(supportFragmentManager, "magazine") }
        })
    }

    /**
     * Ouvre un numéro : directement à sa page s'il est sur le téléphone, et
     * sinon l'écran du magazine, qui sait le télécharger et dire où ça en est.
     */
    private fun ouvrirLeMagazine(n: Magazine.Numero, page: Int) {
        if (Magazine.estTelecharge(this, n)) {
            LecteurMagazine.pour(n, page).show(supportFragmentManager, "lecture")
        } else {
            EcranMagazine().show(supportFragmentManager, "magazine")
        }
    }

    /**
     * Les cartes à revoir aujourd'hui, montrées plutôt qu'annoncées (27.6.0,
     * porté de LuxKeyb 74.1.0).
     *
     * Jusque-là l'accueil disait « 6 cartes à revoir » sur un aplat violet.
     * On ne voyait pas une seule carte, alors que ce sont elles qu'on vient
     * chercher, et c'est le seul endroit de l'application où le carnet se
     * montre sans qu'on l'ouvre. Trois vignettes, les mêmes que celles du
     * carnet et du calendrier ([CarteCarnet.vignette]), et le compte à droite
     * du surtitre pour celles qui ne tiennent pas.
     *
     * Elles se préparent sur un fil : [CarteCarnet.contenu] lit les gloses,
     * les exemples et le paysage du lieu, ce qui figerait l'onglet à chaque
     * retour. D'où les places creusées posées d'emblée, sans lesquelles
     * l'accueil montre un trou entre son surtitre et son bouton.
     */
    private fun sectionARevoir(): View {
        val bloc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(4); bottomMargin = enDp(12) }
        }
        val file = Carnet.file(this)
        val total = Carnet.taille(this)
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val violet = Carnet.COULEUR

        // Rien à revoir : une carte de papier, et l'invitation à en gagner.
        if (file.isEmpty()) {
            bloc.addView(carteAccueil().apply {
                if (total > 0) {
                    addView(texteAccueil("✅  Rien à revoir aujourd'hui", 20f, encre, gras = true))
                    addView(texteAccueil(
                        if (total == 1) "1 carte dans votre carnet."
                        else "${nombre(total)} cartes dans votre carnet.", 14f, gris))
                    addView(boutonAccueil("Gagner d'autres cartes", violet, Color.WHITE) { ouvrirJeux() })
                } else {
                    addView(texteAccueil("📚  Votre carnet est vide", 20f, encre, gras = true))
                    addView(texteAccueil(
                        "Chaque mot trouvé dans un jeu devient une carte à revoir.", 14f, gris))
                    addView(boutonAccueil("Jouer", violet, Color.WHITE) { ouvrirJeux() })
                }
                setOnClickListener { ouvrirJeux() }
            })
            return bloc
        }

        // Le compte est celui de la file du jour, plafonnée comme dans
        // l'onglet Jé : jamais l'arriéré.
        val dues = Carnet.aRevoir(this)
        bloc.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(Matiere.surtitre(this@SettingsActivity, "À revoir aujourd'hui").apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            })
            addView(texteAccueil(
                if (dues == 1) "1 carte" else "$dues cartes", 14f, gris, gras = true))
        })

        // Trois vignettes de front, au plus : au-delà elles deviennent des
        // timbres où le mot ne se lit plus.
        val montrees = file.take(3)
        val ecart = enDp(10)
        // La largeur utile : l'écran (moins le rail sur tablette) moins les
        // marges de la colonne de l'accueil. Sur tablette couchée, les cartes
        // de l'accueil sont ensuite réparties en deux colonnes
        // ([DeuxColonnes.parPaires]) : ce bloc n'aura que la moitié, et sans
        // en tenir compte les trois vignettes déborderaient de la sienne.
        val colonnes = if (DeuxColonnes.actives(this)) 2 else 1
        val largeur = (LargeurLecture.largeurEcran(this) - enDp(32)) / colonnes - enDp(6) * (colonnes - 1)
        val cote = ((largeur - ecart * (montrees.size - 1)) / montrees.size).coerceAtMost(enDp(150))
        val rangee = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, cote
            ).apply { topMargin = enDp(2) }
        }
        montrees.indices.forEach { i ->
            rangee.addView(
                View(this).apply { background = Matiere.creux(this@SettingsActivity, 14f) },
                LinearLayout.LayoutParams(cote, cote).apply { if (i > 0) marginStart = ecart }
            )
        }
        bloc.addView(rangee)

        bloc.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(10) }
            addView(texteAccueil("Quelques minutes suffisent.", 14f, gris).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            })
            addView(boutonAccueil("Réviser maintenant", violet, Color.WHITE) {
                lancerRevisionDepuisAccueil()
            }.apply { (layoutParams as LinearLayout.LayoutParams).topMargin = 0 })
        })

        val ctx = applicationContext
        Thread {
            TranslationDictionary.charger(ctx)
            Carnet.preparer(ctx)
            val contenus = montrees.map { CarteCarnet.contenu(ctx, it) }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                rangee.removeAllViews()
                contenus.forEachIndexed { i, contenu ->
                    rangee.addView(
                        CarteCarnet.vignette(this, contenu, cote).apply {
                            setOnClickListener { lancerRevisionDepuisAccueil() }
                        },
                        LinearLayout.LayoutParams(cote, cote).apply {
                            if (i > 0) marginStart = ecart
                        }
                    )
                }
            }
        }.start()
        return bloc
    }

    /** « Encore N mots avant X » : voir [AccueilDuJour.phraseProgression]. */
    private fun phraseProgression(motsDecouverts: Int): String =
        AccueilDuJour.phraseProgression(motsDecouverts, getTotalDictionaryWords())

    /**
     * Barre de progression vers le palier suivant, ou `null` au plus haut
     * niveau. Partagée par l'accueil et « Kréyòl an mwen », qui doivent montrer
     * la même chose.
     */
    private fun creerBarreNiveau(motsDecouverts: Int): View? {
        val index = getCurrentLevelIndex(motsDecouverts)
        if (index == CreoleLevels.MAX_INDEX) return null
        val seuils = calculateGaussianThresholds()
        val depuis = seuils[index]
        val etape = (seuils[index + 1] - depuis).coerceAtLeast(1)
        val fait = (motsDecouverts - depuis).coerceIn(0, etape)
        return ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = etape
            progress = fait
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#0E6E76"))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#DDE6E7"))
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, enDp(10)).apply {
                topMargin = enDp(8); bottomMargin = enDp(8)
            }
            contentDescription = "${nombre(fait)} mots sur ${nombre(etape)} jusqu'au niveau suivant"
        }
    }

    /**
     * Invitation au correcteur sur l'accueil, pour qui a installé le clavier
     * sans jamais ouvrir le volet de configuration. Un toucher ouvre
     * directement le bon écran d'Android ; « Plus tard » la retire de
     * l'accueil, la carte complète restant dans le volet.
     */
    private fun carteCorrecteurAccueil(): LinearLayout {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val bleu = Color.parseColor("#0080FF")
        val coupe = isSpellCheckerChosenButOff()
        val carte = carteAccueil()
        return carte.apply {
            addView(texteAccueil("🔤  Fini le trait rouge sous vos mots", 18f, encre, gras = true))
            addView(texteAccueil(
                if (coupe) "La correction orthographique est coupée dans Android. " +
                    "Rallumez-la pour que vos mots kréyòl soient reconnus partout."
                else "Android souligne vos mots kréyòl dans Messages, Notes et " +
                    "ailleurs. Choisissez notre correcteur pour qu'il les reconnaisse.",
                14f, gris).apply { setPadding(0, enDp(4), 0, 0) })
            // L'avertissement d'Android parle de mots de passe et de cartes
            // bancaires : dit d'avance, il fait moins peur.
            if (!coupe) addView(texteAccueil(
                "Android affichera un avertissement, comme pour tout correcteur. " +
                    "Le nôtre ne conserve rien et n'envoie rien.",
                12f, Color.parseColor("#9E9E9E")).apply { setPadding(0, enDp(6), 0, 0) })
            // Le bouton ouvre un écran d'Android qui ne dit pas quoi y faire.
            // Son interrupteur du haut est déjà allumé sur la plupart des
            // téléphones, et tout se joue sur « Correcteur par défaut », une
            // ligne du bas qui porte une roue dentée et se lit comme un réglage
            // du correcteur déjà en place. Le mode d'emploi existait, mais il
            // était resté dans createSpellCheckerCard(), replié derrière « ⓘ Ce
            // qu'Android va vous demander », quand cette carte-ci est celle que
            // l'accueil montre : l'utilisateur arrivait devant l'écran sans
            // rien pour le guider et repartait sans avoir choisi.
            if (!coupe) addView(texteAccueil(
                "Dans l'écran qui s'ouvre :\n" +
                    "1. touchez « Correcteur par défaut », tout en bas\n" +
                    "2. choisissez « Correcteur Kreyòl Karukéra »\n" +
                    "3. confirmez l'avertissement d'Android",
                13f, gris).apply { setPadding(0, enDp(10), 0, 0) })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, enDp(12), 0, 0)
                addView(boutonAccueil(if (coupe) "Rallumer" else "Activer", bleu, Color.WHITE) {
                    openSpellCheckerSettings()
                }.apply { (layoutParams as LinearLayout.LayoutParams).topMargin = 0 })
                addView(texteAccueil("Plus tard", 15f, gris).apply {
                    setPadding(enDp(20), enDp(12), enDp(20), enDp(12))
                    setOnClickListener {
                        onboardingPrefs().edit()
                            .putBoolean(PREF_CORRECTEUR_ACCUEIL_MASQUE, true).apply()
                        (carte.parent as? ViewGroup)?.removeView(carte)
                    }
                })
            })
            setOnClickListener { openSpellCheckerSettings() }
        }
    }

    /**
     * La ligne qui remplace, sur l'accueil du jour, toute la configuration :
     * elle la déplie et la replie sur place.
     */
    /**
     * Accès aux réglages du clavier depuis l'accueil, en clair.
     *
     * L'engrenage du bandeau ne suffisait pas : un avis Play Store du 19/10/2026
     * demandait s'il était possible de couper le son et la vibration, réglages
     * qui existaient depuis la 10.11.7. Le premier réflexe est de les chercher
     * dans les réglages du téléphone, qui ne gouvernent le plus souvent que le
     * clavier du constructeur ; la ligne nomme donc ces deux-là d'abord.
     */
    private fun ligneReglagesClavier(): LinearLayout =
        carteAccueil(Color.WHITE).apply {
            tag = "visite_reglages"
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            contentDescription = "Réglages du clavier : son, vibration, thème, suggestions"
            addView(ImageView(this@SettingsActivity).apply {
                setImageResource(R.drawable.ic_settings_gear)
                setColorFilter(Color.parseColor("#0080FF"))
                layoutParams = LinearLayout.LayoutParams(enDp(24), enDp(24)).apply {
                    marginEnd = enDp(12)
                }
            })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil("Réglages du clavier", 16f, Color.parseColor("#1C1C1C"), gras = true))
                addView(texteAccueil("Son et vibration des touches, thème, suggestions", 13f,
                    Color.parseColor("#6B6B6B")))
            })
            addView(texteAccueil("›", 22f, Color.parseColor("#6B6B6B")))
            setOnClickListener {
                startActivity(Intent(this@SettingsActivity, KeyboardSettingsActivity::class.java))
            }
        }

    private fun ligneConfiguration(volet: LinearLayout): LinearLayout {
        val fleche = texteAccueil("›", 22f, Color.parseColor("#6B6B6B"))
        return carteAccueil(Color.WHITE).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(texteAccueil("✅", 20f, Color.BLACK).apply { setPadding(0, 0, enDp(12), 0) })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil("Clavier installé", 16f, Color.parseColor("#1C1C1C"), gras = true))
                addView(texteAccueil("Configuration, correcteur, changer de clavier", 13f,
                    Color.parseColor("#6B6B6B")))
            })
            addView(fleche)
            setOnClickListener {
                val ouvrir = volet.visibility != View.VISIBLE
                volet.visibility = if (ouvrir) View.VISIBLE else View.GONE
                fleche.rotation = if (ouvrir) 90f else 0f
            }
        }
    }

    /**
     * Ligne d'accès à une page de référence, ouverte en plein écran.
     *
     * Volontairement plus discrète que les cartes de configuration au-dessus :
     * ces deux pages ne demandent aucune action, elles répondent à une question
     * que l'utilisateur ne se pose pas encore.
     */
    private fun createReferenceLink(
        emoji: String,
        titre: String,
        resume: String,
        page: String?,
        action: (() -> Unit)? = null
    ): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.WHITE)
        setPadding(20, 18, 20, 18)
        isClickable = true
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        addView(TextView(this@SettingsActivity).apply {
            text = emoji
            textSize = 22f
            setPadding(0, 0, 18, 0)
        })
        addView(LinearLayout(this@SettingsActivity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            addView(TextView(this@SettingsActivity).apply {
                text = titre
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#1C1C1C"))
            })
            addView(TextView(this@SettingsActivity).apply {
                text = resume
                textSize = 13f
                setTextColor(Color.parseColor("#888888"))
            })
        })
        addView(TextView(this@SettingsActivity).apply {
            text = "›"
            textSize = 24f
            setTextColor(Color.parseColor("#BBBBBB"))
        })

        setOnClickListener {
            if (page != null) SheetFragment.pour(page).show(supportFragmentManager, "sheet_$page")
            else action?.invoke()
        }
    }

    /**
     * Amène le pager sur un onglet, en restant dans le cycle courant.
     *
     * Le ViewPager répète les onglets sur une longue plage virtuelle pour que
     * le balayage puisse tourner dans les deux sens indéfiniment ; une position
     * absolue n'a donc de sens que relativement à celle où l'on se trouve.
     *
     * Le défilement n'est animé que d'un onglet à son voisin : au-delà,
     * ViewPager2 s'arrête en chemin, et la barre affichait l'onglet demandé
     * pendant que le contenu était celui d'un autre.
     */
    internal fun allerAOnglet(onglet: Int) {
        val position = viewPager.currentItem
        val actuel = position % SettingsPagerAdapter.REAL_COUNT
        val avant = (onglet - actuel + SettingsPagerAdapter.REAL_COUNT) % SettingsPagerAdapter.REAL_COUNT
        val arriere = (actuel - onglet + SettingsPagerAdapter.REAL_COUNT) % SettingsPagerAdapter.REAL_COUNT
        val cible = if (avant <= arriere) position + avant else position - arriere
        viewPager.setCurrentItem(cible, avant.coerceAtMost(arriere) <= 1)
    }

    /** Conversion en pixels d'une dimension exprimée en dp. */
    private fun enDp(valeur: Int): Int = (valeur * resources.displayMetrics.density).toInt()

    /** Entier avec l'espace des milliers : « 5 296 » et non « 5296 ». */
    private fun nombre(n: Int): String = AccueilDuJour.nombre(n)

    /**
     * Une couleur `#RRGGBB` reprise avec l'opacité demandée.
     *
     * Concaténer les deux chaînes — `"$couleur20"` — ne donne pas ce qu'on
     * croit : `Color.parseColor` lit huit chiffres comme `#AARRGGBB`, si bien
     * que `"#4CAF50" + "20"` devient un alpha de 0x4C sur le brun `#AF5020`.
     * L'astuce se lit comme un ajout de transparence et produit une autre
     * teinte, opaque.
     */
    fun avecOpacite(couleur: String, alpha: Int): Int =
        (alpha shl 24) or (Color.parseColor(couleur) and 0x00FFFFFF)

    /**
     * Un mot a-t-il déjà été écrit avec le clavier ? Le jalon est posé par le
     * service de saisie au premier mot validé, y compris dans le champ de test
     * de l'application : c'est donc le seul signal honnête pour cocher la
     * troisième étape, qui n'est pas un réglage mais un essai.
     */
    private fun aEcritUnMot(): Boolean = onboardingPrefs().contains("funnel_first_word")

    /**
     * Carte à coins arrondis, réservée à l'onglet Dékolaj. [createCard] reste
     * la carte carrée utilisée par tous les autres onglets : les arrondir tous
     * d'un coup dépasserait ce qui a été demandé ici.
     */
    private fun createRoundedCard(backgroundColor: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(18), enDp(18), enDp(18), enDp(18))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(16).toFloat()
                setColor(Color.parseColor(backgroundColor))
            }
        }
    }

    /**
     * Anneau « n/3 » : arc proportionnel au nombre d'étapes faites, chiffre au
     * centre. Il remplace l'ancienne barre de progression, qui disait où on en
     * était mais pas ce qu'il restait.
     */
    private class ProgressRingView(context: Context, private val total: Int) : View(context) {
        var done: Int = 0
            set(value) {
                field = value
                invalidate()
            }

        private val densite = context.resources.displayMetrics.density
        private val piste = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f * densite
            color = Color.parseColor("#E8EAED")
        }
        private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f * densite
            strokeCap = Paint.Cap.ROUND
        }
        private val encre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 15f * densite
            typeface = Typeface.DEFAULT_BOLD
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val marge = piste.strokeWidth / 2f
            val cadre = android.graphics.RectF(marge, marge, width - marge, height - marge)
            val couleur = Color.parseColor(if (done >= total) "#4CAF50" else "#0080FF")
            arc.color = couleur
            encre.color = couleur
            canvas.drawArc(cadre, 0f, 360f, false, piste)
            if (done > 0) {
                canvas.drawArc(cadre, -90f, 360f * done / total, false, arc)
            }
            val ligneDeBase = height / 2f - (encre.descent() + encre.ascent()) / 2f
            canvas.drawText("$done/$total", width / 2f, ligneDeBase, encre)
        }
    }

    /**
     * Bandeau vert de réussite. Deux textes distincts selon que l'utilisateur
     * a déjà écrit un mot ou non : afficher « Tout est prêt » au-dessus d'un
     * anneau qui affiche 2/3 ferait dire deux choses différentes au même écran.
     */
    private fun createReadyBanner(aDejaEcrit: Boolean): LinearLayout {
        val banner = createRoundedCard("#4CAF50").apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val icone = TextView(this).apply {
            text = "✅"
            textSize = 24f
            setPadding(0, 0, enDp(14), 0)
        }

        val textes = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        }

        val titre = TextView(this).apply {
            tag = "bandeau_pret_titre"
            text = if (aDejaEcrit) "Tout est prêt !" else "Clavier en place !"
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }

        val sousTitre = TextView(this).apply {
            tag = "bandeau_pret_sous_titre"
            text = if (aDejaEcrit) "Vous pouvez taper en kréyòl partout."
                   else "Écrivez un mot pour terminer la configuration."
            textSize = 13f
            setTextColor(Color.parseColor("#E8F5E9"))
            setPadding(0, enDp(2), 0, 0)
        }

        textes.addView(titre)
        textes.addView(sousTitre)
        banner.addView(icone)
        banner.addView(textes)
        return banner
    }

    /**
     * (Re)construit la carte de configuration dans son conteneur. Passer par le
     * conteneur plutôt que par un rafraîchissement complet de l'onglet évite de
     * reconstruire le clavier d'essai à chaque fois qu'une étape se déplie.
     */
    private fun remplirCarteConfig(
        conteneur: LinearLayout,
        isEnabled: Boolean,
        isSelected: Boolean,
        hasCompletedBefore: Boolean,
        showIncompleteNudge: Boolean
    ) {
        conteneur.removeAllViews()
        conteneur.addView(
            createQuickSetupCard(isEnabled, isSelected, hasCompletedBefore, showIncompleteNudge) {
                remplirCarteConfig(conteneur, isEnabled, isSelected, hasCompletedBefore, showIncompleteNudge)
            }
        )
    }

    /**
     * Carte « Configuration rapide » : une ligne compacte par étape, et une
     * seule dépliée à la fois — celle qui reste à faire, sauf si l'utilisateur
     * en ouvre une autre.
     *
     * Le repli est piloté par l'état, jamais systématique : la description de
     * l'étape en cours, l'avertissement Android et le rappel des deux
     * validations successives sont ce qui fait passer l'utilisateur à travers
     * les réglages système. Les réduire à un chevron ferait gagner de la place
     * là où le tunnel se joue.
     */
    private fun createQuickSetupCard(
        isEnabled: Boolean,
        isSelected: Boolean,
        hasCompletedBefore: Boolean,
        showIncompleteNudge: Boolean,
        onRebuild: () -> Unit
    ): LinearLayout {
        val card = createRoundedCard("#FFFFFF")

        val etape3Faite = isEnabled && isSelected && aEcritUnMot()
        val faites = listOf(isEnabled, isSelected, etape3Faite).count { it }
        val toutFait = faites == 3

        // === En-tête : titre, état, anneau ===
        val entete = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val textesEntete = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        }

        val titre = TextView(this).apply {
            text = "Configuration rapide"
            textSize = 18f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
        }

        val sousTitre = TextView(this).apply {
            text = when {
                toutFait -> "Les 3 étapes sont faites."
                isEnabled && isSelected -> "Plus qu'à l'essayer."
                // Sans « sans doute après une mise à jour » : la cause la plus
                // fréquente est un détour volontaire par un autre clavier, et
                // annoncer un incident système à quelqu'un qui a simplement
                // changé de clavier l'envoie chercher au mauvais endroit.
                hasCompletedBefore && isEnabled -> "Le clavier kréyòl n'est plus celui qui s'affiche quand vous écrivez."
                hasCompletedBefore -> "Le clavier kréyòl n'est plus actif sur ce téléphone."
                isEnabled -> "Plus qu'une étape."
                else -> "3 étapes pour taper en kréyòl partout."
            }
            textSize = 13f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, enDp(3), enDp(12), 0)
            setLineSpacing(0f, 1.25f)
        }

        val anneau = ProgressRingView(this, 3).apply {
            done = faites
            contentDescription = "$faites étapes sur 3 terminées"
            layoutParams = LinearLayout.LayoutParams(enDp(52), enDp(52))
        }

        textesEntete.addView(titre)
        textesEntete.addView(sousTitre)
        entete.addView(textesEntete)
        entete.addView(anneau)
        card.addView(entete)

        // Une fois les 3 étapes faites, la carte n'a plus rien à demander :
        // elle se replie sur son en-tête et laisse la place au reste de
        // l'onglet, au lieu de garder trois lignes cochées en haut de l'écran
        // pour toujours.
        if (toutFait && !detailsConfigDeplies) {
            card.addView(TextView(this).apply {
                text = "Voir les 3 étapes"
                textSize = 14f
                setTextColor(Color.parseColor("#0080FF"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, enDp(14), 0, 0)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    detailsConfigDeplies = true
                    onRebuild()
                }
            })
            return card
        }

        // === Étape dépliée : celle qui reste à faire, sauf choix contraire ===
        val etapeParDefaut = when {
            !isEnabled -> 0
            !isSelected -> 1
            !etape3Faite -> 2
            else -> -1
        }
        val ouverte = etapeConfigOuverte ?: etapeParDefaut

        fun basculer(index: Int): () -> Unit = {
            etapeConfigOuverte = if (ouverte == index) -1 else index
            onRebuild()
        }

        fun corps(): LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(40), 0, 0, enDp(16))
        }

        fun texte(contenu: String): TextView = TextView(this).apply {
            text = contenu
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, enDp(12))
        }

        fun encart(fond: String, encre: String, contenu: String): TextView = TextView(this).apply {
            text = contenu
            textSize = 13f
            setTextColor(Color.parseColor(encre))
            setLineSpacing(0f, 1.3f)
            setPadding(enDp(12), enDp(12), enDp(12), enDp(12))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(10).toFloat()
                setColor(Color.parseColor(fond))
            }
        }

        // Le libellé porte le fait que le bouton quitte l'application : un
        // chevron seul laisserait croire à une navigation interne, alors que
        // ces deux étapes se terminent dans les réglages Android.
        fun bouton(libelle: String, action: () -> Unit): Button = Button(this).apply {
            text = libelle
            textSize = 15f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setPadding(enDp(20), enDp(14), enDp(20), enDp(14))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(10).toFloat()
                setColor(Color.parseColor("#0080FF"))
            }
            setOnClickListener { action() }
        }

        // === Étape 1 : activer le clavier ===
        val corps1 = corps().apply {
            addView(texte("Trouvez « Klavyé Kréyòl Karukéra » dans l'écran qui s'ouvre, " +
                    "activez l'interrupteur, puis revenez ici."))
            when {
                showIncompleteNudge -> addView(encart("#FFF3E0", "#BF360C",
                    "💡 Presque ! Validez bien les 2 avertissements Android l'un après " +
                    "l'autre : s'arrêter au premier annule l'activation."))
                !isEnabled -> addView(encart("#FFF8E1", "#5D4037",
                    "ℹ️ Android affiche un avertissement de sécurité, le même pour tous les " +
                    "claviers tiers : appuyez sur OK (deux fois si un second message suit), " +
                    "puis sur Retour. Klavyé Kréyòl ne collecte aucune donnée."))
            }
            if (!isEnabled) {
                addView(TextView(this@SettingsActivity).apply {
                    text = "Lire la politique de confidentialité"
                    textSize = 13f
                    setTextColor(Color.parseColor("#0080FF"))
                    setTypeface(null, Typeface.BOLD)
                    setPadding(0, enDp(10), 0, 0)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { openPrivacyPolicy() }
                })
            }
            addView(createSpacing(12))
            addView(bouton(
                if (isEnabled) "Rouvrir les réglages Android ↗" else "Ouvrir les réglages Android ↗"
            ) { openKeyboardSettings() })
        }

        val ligne1 = createSetupRow(
            numero = 1,
            faite = isEnabled,
            verrouillee = false,
            titre = "Activer le clavier",
            sousTitre = if (isEnabled) "Le clavier est activé." else "Dans les réglages Android.",
            ouverte = ouverte == 0,
            contenu = corps1,
            onToggle = basculer(0)
        )

        // === Étape 2 : sélectionner le clavier ===
        val corps2 = corps().apply {
            addView(texte("Choisissez « Klavyé Kréyòl Karukéra » dans la liste des claviers " +
                    "qui s'affiche. Si vous ne le voyez pas, faites défiler : il est souvent " +
                    "tout en bas. Vos autres claviers restent installés."))
            addView(bouton("Ouvrir le sélecteur de claviers ↗") { openInputMethodPicker() })
        }

        val ligne2 = createSetupRow(
            numero = 2,
            faite = isSelected,
            verrouillee = !isEnabled,
            titre = "Sélectionner le clavier",
            sousTitre = when {
                isSelected -> "Klavyé Kréyòl est sélectionné."
                !isEnabled -> "Terminez d'abord l'étape 1."
                else -> "Choisissez-le dans la liste."
            },
            ouverte = ouverte == 1,
            contenu = corps2,
            onToggle = basculer(1)
        )

        // === Étape 3 : essayer le clavier ===
        val champTest = EditText(this).apply {
            tag = "onboarding_test_field"
            hint = "Koumansé maké on bèl kréyòl isit..."
            // Sans correcteur système : celui de Gboard, encore choisi à ce
            // stade, soulignait en rouge les mots kréyòl que l'étape demande
            // d'écrire. Notre clavier ignore ce drapeau et propose ses
            // suggestions comme ailleurs. Multiligne : sans ce drapeau,
            // l'indication tiendrait sur une ligne coupée et Entrée deviendrait
            // « Terminé ».
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                    android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            textSize = 16f
            setPadding(enDp(14), enDp(14), enDp(14), enDp(14))
            minHeight = enDp(56)
            setTextColor(Color.parseColor("#1C1C1C"))
            setHintTextColor(Color.parseColor("#999999"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(10).toFloat()
                setColor(Color.parseColor("#F7F7F7"))
                setStroke(enDp(1), Color.parseColor("#E0E0E0"))
            }
            // Force le scroll vers ce champ quand il obtient le focus
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    // Délai : laisser le clavier s'ouvrir avant de recadrer
                    Handler(Looper.getMainLooper()).postDelayed({
                        view.parent?.requestChildFocus(view, view)
                    }, 300)
                }
            }
        }

        val corps3 = corps().apply {
            addView(texte("Écrivez « Bonjou tout moun » et regardez les suggestions vous aider."))
            addView(champTest)
        }

        val ligne3 = createSetupRow(
            numero = 3,
            faite = etape3Faite,
            verrouillee = !isEnabled || !isSelected,
            titre = "Essayer le clavier",
            sousTitre = when {
                etape3Faite -> "Vous avez écrit vos premiers mots."
                !isEnabled || !isSelected -> "Terminez les étapes 1 et 2."
                else -> "Écrivez un mot pour vérifier."
            },
            ouverte = ouverte == 2,
            contenu = corps3,
            onToggle = basculer(2)
        )

        // La troisième étape se coche pendant la frappe, sans reconstruire la
        // carte : reconstruire ferait perdre le focus et refermerait le clavier
        // au premier mot écrit. Le jalon lu est celui du service de saisie, donc
        // la pastille ne s'allume pas sur un texte collé ou tapé avec un autre
        // clavier — et ne se rallume pas à faux au rafraîchissement suivant.
        //
        // Le texte du champ change avant que le service n'ait posé son jalon :
        // relire le jalon à chaque frappe laissait l'étape à 2/3 après le
        // premier mot, et ne la cochait qu'au deuxième. On écoute donc le jalon
        // lui-même ; le service tourne dans le même processus, l'écoute est
        // prévenue dès son écriture. Les frappes, elles, repoussent les
        // félicitations.
        if (!etape3Faite) {
            fun cocher() {
                if (anneau.done >= 3) return
                marquerEtapeFaite(ligne3)
                anneau.done = 3
                sousTitre.text = "Les 3 étapes sont faites."
                window.decorView.findViewWithTag<TextView>("bandeau_pret_titre")
                    ?.text = "Tout est prêt !"
                window.decorView.findViewWithTag<TextView>("bandeau_pret_sous_titre")
                    ?.text = "Vous pouvez taper en kréyòl partout."
            }
            ecoutePremierMot?.let { onboardingPrefs().unregisterOnSharedPreferenceChangeListener(it) }
            ecoutePremierMot = SharedPreferences.OnSharedPreferenceChangeListener { _, cle ->
                if (cle == "funnel_first_word" && aEcritUnMot()) {
                    cocher()
                    planifierFelicitations()
                }
            }.also { onboardingPrefs().registerOnSharedPreferenceChangeListener(it) }
            champTest.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: android.text.Editable?) {
                    if (s.isNullOrEmpty() || !aEcritUnMot()) return
                    cocher()
                    planifierFelicitations()
                }
            })
        }

        card.addView(createSpacing(6))
        card.addView(ligne1)
        card.addView(createSetupSeparator())
        card.addView(ligne2)
        card.addView(createSetupSeparator())
        card.addView(ligne3)

        if (toutFait) {
            card.addView(TextView(this).apply {
                text = "Masquer le détail"
                textSize = 14f
                setTextColor(Color.parseColor("#0080FF"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, enDp(12), 0, 0)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    detailsConfigDeplies = false
                    onRebuild()
                }
            })
        }

        return card
    }

    /**
     * Une ligne d'étape : pastille d'état, titre, sous-titre d'une ligne, et
     * son contenu déplié en dessous. Verrouillée, la ligne est grisée et sans
     * chevron — pas de cadenas : c'est une icône de plus pour dire ce que le
     * gris dit déjà.
     */
    private fun createSetupRow(
        numero: Int,
        faite: Boolean,
        verrouillee: Boolean,
        titre: String,
        sousTitre: String,
        ouverte: Boolean,
        contenu: View?,
        onToggle: () -> Unit
    ): LinearLayout {
        val bloc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val ligne = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            // 56 dp : au-delà des 48 dp de cible tactile minimale, la ligne
            // reste confortable à viser pour une main qui tremble
            minimumHeight = enDp(56)
            setPadding(0, enDp(12), 0, enDp(12))
            contentDescription = when {
                faite -> "$titre, étape terminée"
                verrouillee -> "$titre, étape verrouillée"
                else -> titre
            }
            if (!verrouillee) {
                isClickable = true
                isFocusable = true
                setOnClickListener { onToggle() }
            }
        }

        val pastille = TextView(this).apply {
            tag = "pastille_etape"
            text = if (faite) "✓" else numero.toString()
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(when {
                faite -> Color.WHITE
                verrouillee -> Color.parseColor("#9E9E9E")
                else -> Color.parseColor("#0080FF")
            })
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(when {
                    faite -> "#4CAF50"
                    verrouillee -> "#F0F0F0"
                    else -> "#E3F2FD"
                }))
            }
            layoutParams = LinearLayout.LayoutParams(enDp(28), enDp(28)).apply {
                rightMargin = enDp(12)
            }
        }

        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        }

        colonne.addView(TextView(this).apply {
            text = titre
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (verrouillee) "#9E9E9E" else "#1C1C1C"))
        })

        colonne.addView(TextView(this).apply {
            text = sousTitre
            textSize = 13f
            setTextColor(Color.parseColor(if (verrouillee) "#BDBDBD" else "#666666"))
            setPadding(0, enDp(2), enDp(8), 0)
        })

        val chevron = TextView(this).apply {
            text = "›"
            textSize = 22f
            setTextColor(Color.parseColor("#B0B0B0"))
            rotation = if (ouverte) 90f else 0f
            visibility = if (verrouillee) View.INVISIBLE else View.VISIBLE
        }

        ligne.addView(pastille)
        ligne.addView(colonne)
        ligne.addView(chevron)
        bloc.addView(ligne)

        if (ouverte && !verrouillee && contenu != null) {
            bloc.addView(contenu)
        }

        return bloc
    }

    /** Filet de séparation entre deux lignes, aligné sur le texte. */
    private fun createSetupSeparator(): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 1
        ).apply { leftMargin = enDp(40) }
        setBackgroundColor(Color.parseColor("#EEEEEE"))
    }

    /** Passe la pastille d'une ligne d'étape au vert, sans reconstruire la carte. */
    private fun marquerEtapeFaite(ligne: View) {
        val pastille = ligne.findViewWithTag<TextView>("pastille_etape") ?: return
        pastille.text = "✓"
        pastille.setTextColor(Color.WHITE)
        (pastille.background as? GradientDrawable)?.setColor(Color.parseColor("#4CAF50"))
    }

    // Fonction pour créer une card d'étape
    /**
     * Carte du correcteur orthographique. Elle emprunte l'habillage des étapes
     * de configuration (badge, icône, titre) mais pas leur mécanique : ce n'est
     * pas une étape du parcours numéroté, et sa mise en page diverge sur trois
     * points.
     *
     * La carte entière est la cible de clic, signalée par un chevron : un
     * bouton pleine largeur donnait à une fonction optionnelle le même poids
     * visuel qu'aux trois étapes qui, elles, conditionnent l'usage du clavier.
     *
     * Ne reste visible que la promesse, plus l'avertissement qu'Android
     * affichera. Ce dernier ne peut pas être replié : le dialogue système
     * prévient que le correcteur « peut collecter tout le texte que vous tapez,
     * y compris des données personnelles comme les mots de passe », et c'est là
     * que l'utilisateur non prévenu abandonne. Une ligne le désamorce.
     *
     * La marche à suivre, elle, se déplie à la demande, sous un intitulé qui
     * annonce ce qu'on y trouve : elle ne sert qu'une fois l'écran système
     * ouvert, où la sélection se fait dans un sous-menu (« Correcteur par
     * défaut ») que rien ne signale.
     */
    private fun createSpellCheckerCard(): LinearLayout {
        val estActif = isSpellCheckerSelected()
        val coupe = isSpellCheckerChosenButOff()
        val card = createRoundedCard("#FFFFFF")

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 12)
        }

        val badgeView = TextView(this).apply {
            text = "✚"
            textSize = 20f
            setTextColor(Color.parseColor(if (estActif) "#4CAF50" else "#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 8, 12, 8)
            setBackgroundColor(Color.parseColor(if (estActif) "#E8F5E9" else "#E3F2FD"))
        }

        val iconText = TextView(this).apply {
            text = "🔤"
            textSize = 24f
            setPadding(16, 0, 12, 0)
        }

        val titleText = TextView(this).apply {
            text = "Corriger l'orthographe partout"
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val marqueur = TextView(this).apply {
            text = if (estActif) "✓" else "›"
            textSize = if (estActif) 24f else 34f
            setTextColor(Color.parseColor(if (estActif) "#4CAF50" else "#757575"))
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 0, 4, 0)
        }

        header.addView(badgeView)
        header.addView(iconText)
        header.addView(titleText)
        header.addView(marqueur)

        val descText = TextView(this).apply {
            // Le bénéfice s'énonce par ce qu'il apporte, pas par ce qu'il
            // supprime, mais le trait rouge reste nommé : c'est à lui que
            // l'utilisateur reconnaît la gêne qu'il subit tous les jours.
            text = if (estActif) {
                "Vos mots kréyòl sont reconnus dans Messages, Notes et ailleurs, " +
                    "sans trait rouge dessous."
            } else if (coupe) {
                "Le correcteur kréyòl est bien choisi, mais la correction " +
                    "orthographique est coupée dans Android. Touchez ici pour la rallumer."
            } else {
                "Faites reconnaître vos mots kréyòl dans Messages, Notes et " +
                    "ailleurs, sans trait rouge dessous."
            }
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 0, 0, if (estActif) 0 else 12)
        }

        card.addView(header)
        card.addView(descText)

        if (estActif) return card

        val avertissement = TextView(this).apply {
            text = "Android vous préviendra qu'un correcteur peut lire le texte saisi. " +
                "Le nôtre le compare au dictionnaire de l'application, sans rien " +
                "conserver ni rien envoyer."
            textSize = 13f
            setTextColor(Color.parseColor("#9E9E9E"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 0, 0, 12)
        }
        // Déjà choisi et seulement coupé : Android ne repose pas la question.
        if (!coupe) card.addView(avertissement)

        val details = TextView(this).apply {
            text = if (coupe) "Dans l'écran qui s'ouvre, allumez l'interrupteur " +
                "« Utiliser le correcteur orthographique »." else "Dans l'écran qui s'ouvre :\n" +
                "1. allumez « Utiliser le correcteur orthographique » s'il est éteint\n" +
                "2. touchez « Correcteur par défaut »\n" +
                "3. choisissez « Correcteur Kreyòl Karukéra »\n" +
                "4. confirmez l'avertissement d'Android"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, 12)
            visibility = View.GONE
        }

        val lien = TextView(this).apply {
            text = "ⓘ  Ce qu'Android va vous demander"
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
            setOnClickListener {
                val ouvert = details.visibility == View.VISIBLE
                details.visibility = if (ouvert) View.GONE else View.VISIBLE
                text = if (ouvert) "ⓘ  Ce qu'Android va vous demander" else "▲  Masquer"
            }
        }

        card.addView(details)
        card.addView(lien)

        card.isClickable = true
        card.setOnClickListener { openSpellCheckerSettings() }

        return card
    }

    private fun createStepCard(
        badge: String,
        isCompleted: Boolean,
        isLocked: Boolean,
        icon: String,
        title: String,
        description: String,
        buttonText: String,
        buttonEnabled: Boolean,
        buttonAction: () -> Unit
    ): LinearLayout {
        val card = createRoundedCard("#FFFFFF")
        
        // Appliquer une opacité si verrouillé
        if (isLocked) {
            card.alpha = 0.6f
        }
        
        // Header avec numéro et icône
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 12)
        }
        
        val badgeView = TextView(this).apply {
            text = badge
            textSize = 20f
            setTextColor(
                when {
                    isLocked -> Color.parseColor("#999999")
                    isCompleted -> Color.parseColor("#4CAF50")
                    else -> Color.parseColor("#0080FF")
                }
            )
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 8, 12, 8)
            setBackgroundColor(
                when {
                    isLocked -> Color.parseColor("#F5F5F5")
                    isCompleted -> Color.parseColor("#E8F5E9")
                    else -> Color.parseColor("#E3F2FD")
                }
            )
        }
        
        val iconText = TextView(this).apply {
            text = icon
            textSize = 24f
            setPadding(16, 0, 12, 0)
        }
        
        val titleText = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(if (isLocked) Color.parseColor("#999999") else Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        if (isCompleted) {
            val checkIcon = TextView(this).apply {
                text = "✓"
                textSize = 24f
                setTextColor(Color.parseColor("#4CAF50"))
                setTypeface(null, Typeface.BOLD)
            }
            header.addView(badgeView)
            header.addView(iconText)
            header.addView(titleText)
            header.addView(checkIcon)
        } else if (isLocked) {
            val lockIcon = TextView(this).apply {
                text = "🔒"
                textSize = 20f
            }
            header.addView(badgeView)
            header.addView(iconText)
            header.addView(titleText)
            header.addView(lockIcon)
        } else {
            header.addView(badgeView)
            header.addView(iconText)
            header.addView(titleText)
        }
        
        val descText = TextView(this).apply {
            text = description
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 0, 0, 16)
            setLineSpacing(0f, 1.3f)
        }
        
        val button = Button(this).apply {
            text = buttonText
            textSize = 15f
            setBackgroundColor(
                when {
                    isLocked -> Color.parseColor("#EEEEEE")
                    isCompleted -> Color.parseColor("#E0E0E0")
                    buttonEnabled -> Color.parseColor("#0080FF")
                    else -> Color.parseColor("#BDBDBD")
                }
            )
            setTextColor(
                when {
                    isLocked -> Color.parseColor("#999999")
                    isCompleted -> Color.parseColor("#757575")
                    else -> Color.WHITE
                }
            )
            setPadding(24, 16, 24, 16)
            this.isEnabled = buttonEnabled && !isCompleted && !isLocked
            setOnClickListener {
                if (!isCompleted && !isLocked) {
                    buttonAction()
                }
            }
        }
        
        card.addView(header)
        card.addView(descText)
        card.addView(button)
        
        return card
    }
    
    // Onglet 3 : À Propos
    fun createAboutContent(): LinearLayout {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        // Mission
        val missionCard = createCard("#FFFFFF")
        
        val missionTitle = TextView(this).apply {
            text = "🌟 Notre Mission"
            textSize = 20f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        
        val missionText = TextView(this).apply {
            text = "Ce clavier a été spécialement conçu pour préserver et promouvoir le Kréyòl Guadeloupéen (Karukéra). " +
                    "Il met à disposition de tous un outil moderne pour écrire dans notre belle langue créole avec :\n\n" +
                    "💡 Suggestions de mots en Kréyòl\n" +
                    "🌈 Design aux couleurs de la Guadeloupe\n" +
                    "🪘 Identité guadeloupéenne forte"
            textSize = 16f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.3f)
        }
        
        missionCard.addView(missionTitle)
        missionCard.addView(missionText)
        mainLayout.addView(missionCard)
        mainLayout.addView(createSpacing(16))

        // Partage
        val shareCard = createCard("#E8F5FF")

        val shareTitle = TextView(this).apply {
            text = "📣 Ba kréyòl-la lanmou a-w !"
            textSize = 18f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }

        val shareText = TextView(this).apply {
            text = "Ce clavier grandit grâce au bouche-à-oreille. Partage-le avec ta famille " +
                    "et tes amis créolophones : chaque partage aide notre langue à exister davantage " +
                    "sur les téléphones."
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 0, 0, 16)
        }

        val shareButton = Button(this).apply {
            text = "📤 Partager l'application"
            textSize = 15f
            setBackgroundColor(Color.parseColor("#0080FF"))
            setTextColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
            setOnClickListener { shareApp() }
        }

        val rateButton = Button(this).apply {
            text = "⭐ Noter l'application"
            textSize = 15f
            setBackgroundColor(Color.parseColor("#FFB300"))
            setTextColor(Color.parseColor("#333333"))
            setPadding(24, 24, 24, 24)
            setOnClickListener { openPlayStoreListing() }
        }

        val shareProverb = TextView(this).apply {
            text = "« Dé mòn pa ka jwenn, mé dé moun toujou ka jwenn »"
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.ITALIC)
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.3f)
        }

        shareCard.addView(shareTitle)
        shareCard.addView(shareText)
        shareCard.addView(shareButton)
        shareCard.addView(createSpacing(12))
        shareCard.addView(rateButton)
        shareCard.addView(createSpacing(16))
        shareCard.addView(shareProverb)
        mainLayout.addView(shareCard)
        mainLayout.addView(createSpacing(16))

        // Sources littéraires
        val sourcesCard = createCard("#F0F8E8")
        
        val sourcesTitle = TextView(this).apply {
            text = "📚 Sources littéraires"
            textSize = 18f
            setTextColor(Color.parseColor("#228B22"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        
        val sourcesText = TextView(this).apply {
            text = "Les suggestions de mots en Kréyòl sont construites sur les travaux des défenseurs du Kréyòl :\n\n" +
                    "✍️ Sylviane Telchid, Sonny Rupaire, Robert Fontes, Max Rippon, Alain Rutil, Alain Vérin, Katel, " +
                    "Esnard Boisdur, Pierre Édouard Décimus, Corinne Famibelle\n\n" +
                    "Grâce à leurs riches contributions, ce clavier vous propose des suggestions authentiques et fidèles à notre créole guadeloupéen.\n\n" +
                    // Obligation de licence : Lexique est CC BY-SA 4.0, et
                    // l'attribution doit voyager avec ce qu'elle couvre. Même
                    // règle que les deux tables de gloses.
                    "🇫🇷 La seconde rangée de suggestions et le correcteur français reposent sur " +
                    "Lexique 3.83 (New, B., Pallier, C., Brysbaert, M., Ferrand, L. — lexique.org), " +
                    "sous licence CC BY-SA 4.0."
            textSize = 14f
            setTextColor(Color.parseColor("#2F5233"))
            setLineSpacing(0f, 1.3f)
        }
        
        sourcesCard.addView(sourcesTitle)
        sourcesCard.addView(sourcesText)
        mainLayout.addView(sourcesCard)
        mainLayout.addView(createSpacing(16))
        
        // Informations app
        val infoCard = createCard("#F8F9FA")
        
        val infoTitle = TextView(this).apply {
            text = "ℹ️ Informations"
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#333333"))
            setPadding(0, 0, 0, 24)
        }

        val versionText = TextView(this).apply {
            text = "Version : ${BuildConfig.VERSION_NAME}\n" +
                    "© Potomitan™ - Clavier Kréyòl Karukéra\n\n" +
                    "Fait avec ❤️ pour la Guadeloupe\n" +
                    "Préservons notre langue créole pour les générations futures !"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.3f)
            gravity = Gravity.CENTER
        }
        
        infoCard.addView(infoTitle)
        infoCard.addView(versionText)
        mainLayout.addView(infoCard)
        mainLayout.addView(createSpacing(16))

        // Confidentialité
        val privacyCard = createCard("#FFF8E1")

        val privacyTitle = TextView(this).apply {
            text = "🔒 Confidentialité"
            textSize = 18f
            setTextColor(Color.parseColor("#5D4037"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }

        val privacyText = TextView(this).apply {
            text = "Zéro collecte de données personnelles : ce clavier fonctionne entièrement " +
                    "en local, rien de ce que vous tapez ne quitte votre téléphone."
            textSize = 14f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.3f)
        }

        val privacyLink = TextView(this).apply {
            text = "Lire la politique de confidentialité"
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 12, 0, 0)
            setOnClickListener { openPrivacyPolicy() }
        }

        privacyCard.addView(privacyTitle)
        privacyCard.addView(privacyText)
        privacyCard.addView(privacyLink)
        mainLayout.addView(privacyCard)
        mainLayout.addView(createSpacing(16))

        // Tunnel d'activation : diagnostic local du parcours de configuration
        mainLayout.addView(createFunnelCard())

        return mainLayout
    }

    // ═══ Clavier d'essai du wizard ═══
    // Un vrai clavier Kréyòl interactif (les mêmes composants que l'IME :
    // KeyboardLayoutManager + SuggestionEngine) branché sur un champ de
    // démonstration : l'utilisateur essaie les suggestions bilingues AVANT
    // d'accepter les avertissements système. Aucune activation requise,
    // tout tourne dans l'activité.
    private var demoEngine: SuggestionEngine? = null
    private var demoEngineReady = false
    private var demoKeyboardManager: KeyboardLayoutManager? = null

    private fun createDemoKeyboardCard(): LinearLayout {
        val card = createRoundedCard("#FFFFFF")

        val title = TextView(this).apply {
            text = "🎹 Essayez-le tout de suite !"
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 4)
        }
        val caption = TextView(this).apply {
            text = "Tapez « bonjou » et touchez une suggestion : rien à installer pour essayer"
            textSize = 13f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 0, 0, 12)
        }

        val demoField = EditText(this).apply {
            hint = "Éséyé maké kréyòl isit ..."
            // Ne jamais ouvrir le clavier système (Gboard) sur ce champ :
            // c'est le clavier d'essai ci-dessous qui écrit dedans
            showSoftInputOnFocus = false
            // Sans correcteur système : il soulignerait les mots créoles en
            // rouge, à rebours de ce que la démo veut montrer
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            textSize = 16f
            setPadding(16, 16, 16, 16)
            minHeight = 90
            setBackgroundColor(Color.parseColor("#F9F9F9"))
            setTextColor(Color.parseColor("#1C1C1C"))
            setHintTextColor(Color.parseColor("#999999"))
        }

        val suggestionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 12, 0, 4)
            minimumHeight = 110
        }

        // Pont entre le « aha » et l'action : la démo crée la motivation
        // mais ne la convertissait pas encore — l'utilisateur devait
        // comprendre seul qu'il fallait redescendre vers l'étape 1. Ce
        // bouton apparaît au premier signe d'engagement (première touche
        // pressée) et enchaîne directement vers l'activation système
        var installCtaShown = false
        val installCta = Button(this).apply {
            text = "Ça vous plaît ? Installez-le →"
            textSize = 15f
            isAllCaps = false
            setBackgroundColor(Color.parseColor("#0080FF"))
            setTextColor(Color.WHITE)
            setPadding(24, 20, 24, 20)
            // INVISIBLE (pas GONE) dès la création : réserve sa place tout de
            // suite pour que son apparition ne décale jamais le clavier situé
            // juste en dessous. Un décalage au premier caractère tapé ferait
            // rater les touches suivantes, frappées de mémoire par l'utilisateur
            // (repro confirmée en test automatisé : les taps suivants
            // atterrissaient sur ce bouton une fois révélé, ouvrant les
            // réglages système en pleine frappe)
            visibility = View.INVISIBLE
            alpha = 0f
            setOnClickListener { poursuivreInstallation() }
        }

        fun revealInstallCta() {
            recordFunnelStep("funnel_demo_first_key")
            if (!installCtaShown) {
                installCtaShown = true
                installCta.visibility = View.VISIBLE
                installCta.animate().alpha(1f).setDuration(300).start()
            }
        }

        val keyboardContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#ECEFF1"))
        }

        // Moteur partagé entre les refreshs du wizard : dictionnaires
        // chargés une seule fois
        val engine = demoEngine ?: SuggestionEngine(this).also { created ->
            demoEngine = created
            activityScope.launch {
                created.initialize()
                created.enableBilingualSupport()
                demoEngineReady = true
            }
        }

        fun cursor(): Int =
            demoField.selectionStart.let { if (it >= 0) it else demoField.text.length }

        fun currentWord(): String =
            demoField.text.toString().substring(0, cursor())
                .takeLastWhile { it.isLetter() || it == '\'' || it == '-' }

        fun clearChips() = suggestionsRow.removeAllViews()

        fun refreshSuggestions() {
            val word = currentWord()
            if (word.isNotEmpty() && demoEngineReady) {
                engine.generateBilingualSuggestions(word)
            } else {
                clearChips()
            }
        }

        engine.setSuggestionListener(object : SuggestionEngine.SuggestionListener {
            override fun onSuggestionsReady(suggestions: List<String>) {}
            override fun onBilingualSuggestionsReady(suggestions: List<BilingualSuggestion>) {
                clearChips()
                suggestions.take(3).forEach { suggestion ->
                    val chip = TextView(this@SettingsActivity).apply {
                        text = suggestion.word
                        textSize = 15f
                        setTextColor(Color.WHITE)
                        setTypeface(null, Typeface.BOLD)
                        setPadding(28, 14, 28, 14)
                        background = android.graphics.drawable.GradientDrawable().apply {
                            cornerRadius = 40f
                            setColor(suggestion.getColor())
                        }
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { rightMargin = 12 }
                        setOnClickListener {
                            val pos = cursor()
                            val word = currentWord()
                            val start = (pos - word.length).coerceAtLeast(0)
                            demoField.text.replace(start, pos, suggestion.word + " ")
                            clearChips()
                            revealInstallCta()
                        }
                    }
                    suggestionsRow.addView(chip)
                }
            }
            override fun onDictionaryLoaded(wordCount: Int) {}
            override fun onNgramModelLoaded() {}
            override fun onFrenchDictionaryLoaded(wordCount: Int) {}
            override fun onModeChanged(newMode: SuggestionEngine.SuggestionMode) {}
        })

        demoKeyboardManager?.cleanup()
        val manager = KeyboardLayoutManager(this)
        demoKeyboardManager = manager
        // Mirroir local de l'état shift (le manager n'expose pas de getter) :
        // cycle minuscules → majuscule ponctuelle → verrouillage → minuscules
        var demoCapital = false
        var demoCapsLock = false

        fun insertText(t: String) {
            demoField.text.insert(cursor(), t)
        }

        manager.setInteractionListener(object : KeyboardLayoutManager.KeyboardInteractionListener {
            override fun onKeyPress(key: String) {
                when (key) {
                    "⌫" -> {
                        val pos = cursor()
                        if (pos > 0) demoField.text.delete(pos - 1, pos)
                    }
                    "⏎" -> insertText("\n")
                    "⇧" -> {
                        when {
                            !demoCapital && !demoCapsLock -> demoCapital = true
                            demoCapital && !demoCapsLock -> demoCapsLock = true
                            else -> { demoCapital = false; demoCapsLock = false }
                        }
                        manager.updateKeyboardStates(manager.isNumericMode(), manager.isEmojiMode(), demoCapital, demoCapsLock)
                        manager.updateKeyboardDisplay()
                    }
                    "123", "ABC" -> {
                        manager.switchKeyboardMode()
                        manager.applyMode()
                    }
                    "EMOJI" -> {
                        manager.switchToEmojiMode()
                        manager.applyMode()
                    }
                    else -> {
                        insertText(if (demoCapital || demoCapsLock) key.uppercase() else key)
                        if (demoCapital && !demoCapsLock) {
                            demoCapital = false
                            manager.updateKeyboardStates(manager.isNumericMode(), manager.isEmojiMode(), false, false)
                            manager.updateKeyboardDisplay()
                        }
                        revealInstallCta()
                    }
                }
                refreshSuggestions()
            }
            // Pas de popup d'accents en démo : é, è et ò sont déjà des touches directes
            override fun onLongPress(key: String, button: View) {}
            override fun onKeyRelease() {}
        })
        keyboardContainer.addView(manager.createKeyboardLayout())

        card.addView(title)
        card.addView(caption)
        card.addView(demoField)
        card.addView(suggestionsRow)
        card.addView(installCta)
        card.addView(createSpacing(8))
        card.addView(keyboardContainer)
        return card
    }

    // Carte diagnostic du tunnel d'activation : quand chaque jalon a été
    // franchi (données 100 % locales). Sert à comprendre où le parcours
    // accroche quand un utilisateur montre son téléphone, sans télémétrie
    private fun createFunnelCard(): LinearLayout {
        val card = createCard("#F8F9FA")

        val title = TextView(this).apply {
            text = "🔎 Diagnostic d'activation"
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        card.addView(title)

        val prefs = onboardingPrefs()
        val firstOpen = prefs.getLong("funnel_first_open", 0L)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)

        fun funnelLine(label: String, key: String): String {
            val ts = prefs.getLong(key, 0L)
            return when {
                ts == 0L -> "$label : pas encore"
                firstOpen == 0L || ts <= firstOpen -> "$label : ${dateFormat.format(Date(ts))}"
                else -> {
                    val minutes = (ts - firstOpen) / 60000
                    val delta = when {
                        minutes < 1 -> "moins d'une minute après l'ouverture"
                        minutes < 60 -> "$minutes min après l'ouverture"
                        minutes < 1440 -> "${minutes / 60} h après l'ouverture"
                        else -> "${minutes / 1440} j après l'ouverture"
                    }
                    "$label : $delta"
                }
            }
        }

        val lines = TextView(this).apply {
            text = listOf(
                if (firstOpen == 0L) "Première ouverture : pas encore"
                else "Première ouverture : ${dateFormat.format(Date(firstOpen))}",
                funnelLine("Premier essai (clavier de démo)", "funnel_demo_first_key"),
                funnelLine("Clavier activé", "funnel_keyboard_enabled"),
                funnelLine("Retour sans avoir activé", "funnel_settings_return_no_enable"),
                funnelLine("Clavier sélectionné", "funnel_keyboard_selected"),
                funnelLine("Premier mot tapé", "funnel_first_word")
            ).joinToString("\n")
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.5f)
        }
        card.addView(lines)

        val note = TextView(this).apply {
            text = "Ces horodatages restent sur votre téléphone."
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            setPadding(0, 8, 0, 0)
        }
        card.addView(note)

        return card
    }

    fun createGuideContent(): LinearLayout {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val guideTitle = TextView(this).apply {
            text = "📖 Guide de l'utilisateur"
            textSize = 20f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        mainLayout.addView(guideTitle)
        mainLayout.addView(createSpacing(8))

        addGuideSection(
            mainLayout, "#E3F2FD", "📲 Installation et activation",
            "Le clavier doit être activé puis sélectionné avant de pouvoir l'utiliser, comme " +
                    "n'importe quel clavier tiers sur Android. Ces étapes interactives sont aussi " +
                    "disponibles dans l'onglet « Dékolaj » ; voici à quoi elles ressemblent."
        )

        addGuideSection(
            mainLayout, "#FFFFFF", "1️⃣ Ouvrir les paramètres de clavier",
            "Depuis l'onglet Dékolaj, le bouton « Ouvrir les réglages Android » mène directement " +
                    "à l'écran système « Clavier à l'écran », où « Klavyé Kréyòl Karukéra » apparaît " +
                    "à côté des autres claviers installés, interrupteur éteint."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_settings, "Écran système listant les claviers, interrupteur à activer")

        addGuideSection(
            mainLayout, "#FFF8E1", "2️⃣ Valider les avertissements Android",
            "En activant l'interrupteur, Android affiche un avertissement générique montré pour " +
                    "tous les claviers tiers, suivi d'une seconde note sur le redémarrage du téléphone. " +
                    "Klavyé Kréyòl ne collecte aucune donnée : appuyez sur OK aux deux pour continuer, " +
                    "puis revenez à l'application avec le bouton retour."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_warning, "Avertissement système affiché pour tout clavier tiers")

        addGuideSection(
            mainLayout, "#FFFFFF", "3️⃣ Sélectionner le clavier",
            "De retour dans l'application, l'étape 1 est cochée automatiquement et l'étape 2 se " +
                    "débloque. Le bouton « Ouvrir le sélecteur de claviers » ouvre la liste des claviers " +
                    "actifs : touchez « Klavyé Kréyòl Karukéra » pour en faire le clavier utilisé."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_picker, "Sélecteur système de mode de saisie")

        addGuideSection(
            mainLayout, "#F0F8E8", "✅ Configuration terminée",
            "Ces deux étapes faites, le clavier Kréyòl s'affiche partout où vous tapez, y compris " +
                    "dans le champ d'essai de l'onglet Dékolaj. Un appui long sur la barre d'espace " +
                    "permet de rebasculer vers un autre clavier à tout moment."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_done, "Les trois étapes cochées, clavier actif dans le champ d'essai")

        addGuideSection(
            mainLayout, "#FFFFFF", "✍️ Le clavier en trois gestes",
            "Le clavier démarre sur les lettres, et la première lettre d'un message prend " +
                    "d'elle-même une majuscule. Trois gestes suffisent ensuite :\n" +
                    "1. Touchez un mot proposé au-dessus des lettres : il s'écrit en entier, " +
                    "espace compris.\n" +
                    "2. Appuyez longtemps sur une lettre pour ses accents : é, è, ò…\n" +
                    "3. Glissez le doigt sur la barre d'espace, vers la gauche ou la droite, " +
                    "pour déplacer le curseur et reprendre un mot plus haut."
        )

        addGuideSection(
            mainLayout, "#F0F8E8", "🔤 Accents et caractères spéciaux",
            "Appuyez longuement sur une lettre pour faire apparaître ses variantes accentuées " +
                    "(é, è, à, ò...) et caractères spéciaux du kréyòl. La fenêtre reste ouverte quand " +
                    "vous relâchez : touchez l'accent voulu pour l'insérer."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_accents, "Popup d'accents sur la lettre e")

        addGuideSection(
            mainLayout, "#FFFFFF", "💡 Les mots proposés",
            "Dès que vous tapez, le clavier propose des mots au-dessus des lettres. Les mots " +
                    "kréyòl sont en vert. À partir de trois lettres, une seconde rangée en bleu " +
                    "propose aussi des mots français. Le mot le plus probable est à gauche. " +
                    "Une petite faute de frappe, deux lettres inversées ou une touche voisine, " +
                    "n'empêche pas le bon mot d'être proposé."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_suggestions, "Barre de suggestions active")

        addGuideSection(
            mainLayout, "#F0F8E8", "⚙️ Les réglages du clavier",
            "La roue dentée en haut de l'écran, ou la ligne « Réglages du clavier » de " +
                    "l'accueil, ouvre tout ce qui touche à la frappe : le son et la vibration " +
                    "des touches, le thème clair ou sombre, les mots français. Ces réglages sont " +
                    "dans l'application, et non dans ceux du téléphone.\n\n" +
                    "Vous y trouvez aussi trois aides à l'écriture, que vous pouvez couper :\n" +
                    "• « Rétablir les accents » : un mot tapé sans accent (« pale ») reçoit ses " +
                    "accents (« palé »). Le clavier ne remplace jamais un mot par un autre, et " +
                    "un retour arrière juste après rend le mot tel que vous l'aviez tapé.\n" +
                    "• « Deux espaces posent un point » en fin de phrase.\n" +
                    "• « Ponctuation collée au mot » : une virgule ou un point tapé juste " +
                    "après un mot proposé se colle à ce mot."
        )

        addGuideSection(
            mainLayout, "#FFFFFF", "✅ Correction orthographique partout",
            "Activez le correcteur Kréyòl dans les paramètres système : onglet Dékolaj, " +
                    "« Clavier installé », carte « Corriger l'orthographe partout », sous « Pou ay pli lwen ». Vos mots créoles " +
                    "et français cessent alors d'être soulignés en rouge dans Messages, Notes et " +
                    "les autres applications."
        )

        addGuideSection(
            mainLayout, "#F0F8E8", "🔢 Chiffres et symboles",
            "Le bouton « 123 » en bas à gauche du clavier bascule vers les chiffres et symboles usuels. " +
                    "La ponctuation de base (virgule, point, apostrophe) reste accessible directement " +
                    "sur le clavier alphabétique."
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_numeric, "Mode chiffres et symboles")

        addGuideSection(
            mainLayout, "#FFFFFF", "📚 Chercher un mot",
            "L'onglet « Dictionnaire » cherche dans les deux sens : tapez « kaz » ou tapez " +
                    "« maison ». Touchez un mot pour lire sa fiche : son sens en français et, " +
                    "quand il y en a, des phrases d'auteurs où il apparaît. Un appui long sur " +
                    "un mot de la liste le copie."
        )

        addGuideSection(
            mainLayout, "#F0F8E8", "🎮 Jouer avec les mots",
            "L'onglet « Jé » réunit six jeux de mots en kréyòl :\n" +
                    "• Mots Mêlés : retrouvez les mots cachés dans la grille.\n" +
                    "• Mots Mélangés : remettez les lettres dans l'ordre.\n" +
                    "• Mo an Karénaj : devinez le mot de 5 lettres en 6 essais.\n" +
                    "• Fraz a twou : complétez la phrase à laquelle il manque un mot.\n" +
                    "• Mokwaré : écrivez les mots dans la grille, d'après leur sens.\n" +
                    "• Mo an plas : casez les mots donnés dans la grille vide. Celui-là se " +
                    "joue même sans connaître le kréyòl, puisque les mots vous sont donnés.\n\n" +
                    "Chaque jeu vous dit ce que veut dire le mot trouvé."
        )

        addGuideSection(
            mainLayout, "#FFFFFF", "🃏 Vos cartes, dans Sanblé",
            "Chaque mot gagné dans un jeu devient une carte. Pour les voir, touchez « Ouvrir » " +
                    "sur le bandeau Sanblé, en haut de l'onglet « Jé ». Touchez une carte pour " +
                    "l'ouvrir en grand.\n\n" +
                    "Une carte montre un lieu de Guadeloupe, le mot gravé sur sa plaque, son sens " +
                    "en français et, souvent, la phrase d'un auteur où il apparaît. L'heure du " +
                    "paysage dit la rareté du mot : le matin pour un mot courant, la nuit pour un " +
                    "mot très rare. Le décor garde la saison où vous l'avez gagné.\n\n" +
                    "Le bouton « ? » en haut de Sanblé vous fait visiter une carte, partie par partie."
        )

        addGuideSection(
            mainLayout, "#F0F8E8", "🔁 Revoir ses cartes avec Sonjé",
            "« Sonjé », le premier jeu de l'onglet « Jé », vous fait revoir vos cartes de temps " +
                    "en temps, pour que les mots restent. Vous voyez le mot et cherchez son sens, " +
                    "puis vous touchez « Retourner la carte » et répondez « Je savais » ou « Pas su ». " +
                    "Une carte bien sue revient de plus en plus tard, jusqu'à être apprise. " +
                    "L'accueil vous dit chaque jour combien de cartes sont à revoir.\n\n" +
                    "Un mot que vous avez écrit vous-même avec le clavier compte comme su : " +
                    "sa carte avance sans question."
        )

        addGuideSection(
            mainLayout, "#FFFFFF", "🤝 Partager, céder, recevoir une carte",
            "Sur une carte ouverte :\n" +
                    "• « 📤 Partager » envoie une image de la carte par message ou sur les réseaux, " +
                    "avec le lien pour installer le clavier. La carte reste dans votre carnet.\n" +
                    "• « 🤝 Céder » la donne à quelqu'un, de la main à la main. La carte quitte " +
                    "votre carnet pour le sien, définitivement ; ce que vous en avez appris reste " +
                    "avec vous.\n\n" +
                    "Pour donner une carte, les deux téléphones côte à côte :\n" +
                    "1. La personne qui reçoit touche « 🎁 Recevoir » en haut de son carnet : son " +
                    "téléphone affiche un code.\n" +
                    "2. La personne qui donne ouvre la carte, touche « Céder », puis « Scanner son " +
                    "code », et vise ce code.\n" +
                    "3. Son téléphone affiche à son tour un code, que l'autre scanne. C'est fait.\n\n" +
                    "La première fois, le téléphone demande l'accès à l'appareil photo : il ne " +
                    "sert qu'à lire ces codes. Rien ne passe par internet."
        )

        addGuideSection(
            mainLayout, "#F0F8E8", "🏆 Progression",
            "Chaque mot que vous tapez fait progresser votre maîtrise du kréyòl, visible dans l'onglet " +
                    "« Kréyòl an mwen ». Sept niveaux culturels jalonnent le parcours : Pipirit, Ti moun, " +
                    "Débrouya, An mitan, Kompè Lapen, Kompè Zamba, Potomitan. Un huitième existe, " +
                    "à vous de le trouver."
        )

        val faqCard = createCard("#FFF8E1")
        val faqTitle = TextView(this).apply {
            text = "❓ Questions fréquentes"
            textSize = 18f
            setTextColor(Color.parseColor("#5D4037"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        val faqText = TextView(this).apply {
            text = "Comment revoir la visite guidée ?\n" +
                    "→ En bas de l'onglet Dékolaj, touchez « Visite guidée » et choisissez un " +
                    "chapitre : les onglets et les réglages, le clavier en trois gestes, les " +
                    "cartes, partager et échanger une carte. Le « ? » en haut à gauche de " +
                    "l'écran ouvre le même choix. Dans Sanblé, le bouton « ? » " +
                    "présente les cartes à tout moment.\n\n" +
                    "Comment couper le son ou la vibration des touches ?\n" +
                    "→ Roue dentée en haut de l'écran, ou ligne « Réglages du clavier » de " +
                    "l'accueil. Les réglages du téléphone ne gouvernent souvent que le clavier " +
                    "du constructeur.\n\n" +
                    "Le clavier créole n'apparaît pas quand je tape ?\n" +
                    "→ Vérifiez qu'il est bien sélectionné (pas seulement activé) : onglet Dékolaj, " +
                    "étape 2, ou touchez l'icône de clavier de la barre de navigation, en bas de " +
                    "l'écran, pendant que vous écrivez.\n\n" +
                    "Comment revenir à un autre clavier ponctuellement ?\n" +
                    "→ Appui long sur la barre d'espace du clavier créole, puis choisissez un autre " +
                    "clavier dans la liste. Le retour au kréyòl passe par l'icône de clavier de la " +
                    "barre de navigation : sur les autres claviers, l'appui long sur la barre " +
                    "d'espace ne change que leur propre langue.\n\n" +
                    "Mes données sont-elles envoyées quelque part ?\n" +
                    "→ Non : le clavier fonctionne entièrement en local, sans accès à internet. " +
                    "Vos cartes restent dans le téléphone ; une image de carte ne part que si " +
                    "vous la partagez vous-même."
            textSize = 14f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.3f)
        }
        val faqPrivacyLink = TextView(this).apply {
            text = "Lire la politique de confidentialité"
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 12, 0, 0)
            setOnClickListener { openPrivacyPolicy() }
        }
        faqCard.addView(faqTitle)
        faqCard.addView(faqText)
        faqCard.addView(faqPrivacyLink)
        mainLayout.addView(faqCard)

        return mainLayout
    }

    private fun addGuideSection(parent: LinearLayout, backgroundColor: String, title: String, body: String) {
        val card = createCard(backgroundColor)
        val titleView = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        val bodyView = TextView(this).apply {
            text = body
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.3f)
        }
        card.addView(titleView)
        card.addView(bodyView)
        parent.addView(card)
        parent.addView(createSpacing(16))
    }

    private fun addGuideImage(parent: LinearLayout, drawableResId: Int, description: String) {
        val card = createCard("#FFFFFF")
        val image = ImageView(this).apply {
            setImageResource(drawableResId)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = description
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val caption = TextView(this).apply {
            text = description
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        card.addView(image)
        card.addView(caption)
        parent.addView(card)
        parent.addView(createSpacing(16))
    }

    // Helpers pour créer les éléments UI
    private fun createCard(backgroundColor: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.parseColor(backgroundColor))
        }
    }
    
    private fun createSpacing(heightDp: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (heightDp * resources.displayMetrics.density).toInt()
            )
        }
    }
    
    private fun createChecklistItem(isChecked: Boolean, title: String, description: String): LinearLayout {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }
        
        val checkbox = TextView(this).apply {
            text = if (isChecked) "✅" else "⚠️"
            textSize = 24f
            setPadding(0, 0, 16, 0)
        }
        
        val textContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        val titleText = TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(if (isChecked) Color.parseColor("#228B22") else Color.parseColor("#FF6B35"))
            setTypeface(null, Typeface.BOLD)
        }
        
        val descText = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.2f)
        }
        
        textContainer.addView(titleText)
        textContainer.addView(descText)
        
        item.addView(checkbox)
        item.addView(textContainer)
        
        return item
    }
    
    private fun createGuideCard(icon: String, title: String, description: String): LinearLayout {
        val card = createCard("#FFFFFF")
        
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        
        val iconText = TextView(this).apply {
            text = icon
            textSize = 28f
            setPadding(0, 0, 16, 0)
        }
        
        val titleText = TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        header.addView(iconText)
        header.addView(titleText)
        
        val descText = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 8, 0, 0)
        }
        
        card.addView(header)
        card.addView(descText)
        
        return card
    }
    

    // Fonction pour vérifier si le clavier est activé
    fun isKeyboardEnabled(): Boolean {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledIMEs = imm.enabledInputMethodList
        val myPackageName = packageName
        
        return enabledIMEs.any { it.packageName == myPackageName }
    }
    
    // Fonction pour vérifier si le clavier est sélectionné comme clavier actif
    fun isKeyboardSelected(): Boolean {
        try {
            val currentIme = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            )
            return currentIme?.contains(packageName) == true
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur vérification clavier sélectionné: ${e.message}")
            return false
        }
    }
    
    // Notre correcteur travaille-t-il vraiment ? Il faut qu'il soit choisi ET
    // que l'interrupteur général « Utiliser le correcteur » soit allumé : choisi
    // mais coupé, il ne souligne rien, et la carte annonçait pourtant « actif ».
    fun isSpellCheckerSelected(): Boolean = isSpellCheckerChosen() && isSpellCheckingOn()

    private fun isSpellCheckerChosen(): Boolean {
        return try {
            val current = Settings.Secure.getString(contentResolver, "selected_spell_checker")
            current?.contains(packageName) == true
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur vérification correcteur sélectionné: ${e.message}")
            false
        }
    }

    // Absent sur une installation neuve : Android le considère alors allumé.
    private fun isSpellCheckingOn(): Boolean = try {
        Settings.Secure.getString(contentResolver, "spell_checker_enabled") != "0"
    } catch (e: Exception) {
        true
    }

    /** Choisi, mais l'interrupteur général l'empêche de travailler. */
    fun isSpellCheckerChosenButOff(): Boolean = isSpellCheckerChosen() && !isSpellCheckingOn()

    // Fonction pour ouvrir les paramètres où choisir le correcteur orthographique
    private fun openSpellCheckerSettings() {
        // ACTION_INPUT_METHOD_SETTINGS ouvre la liste des CLAVIERS, pas le
        // sélecteur de correcteur orthographique. Le seul point d'entrée public
        // vers cet écran est ce composant Settings (standard AOSP depuis
        // Android 4.2), avec repli sur l'écran clavier si absent sur certains ROM.
        try {
            val intent = Intent().apply {
                setClassName("com.android.settings", "com.android.settings.Settings\$SpellCheckersSettingsActivity")
                // Sans FLAG_ACTIVITY_NEW_TASK : voir openKeyboardSettings().
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture écran correcteur, repli sur les paramètres clavier: ${e.message}")
            try {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                // Seul cas où un Toast d'instruction reste utile : l'écran de
                // repli n'est pas celui attendu, la carte de l'étape 4 ne
                // décrit donc pas ce que l'utilisateur a sous les yeux
                Toast.makeText(this,
                    "Dans 'Langues et saisie', ouvrez 'Vérification orthographique' et choisissez 'Correcteur Kreyòl Karukéra'",
                    Toast.LENGTH_LONG
                ).show()
            } catch (ex: Exception) {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                } catch (ex2: Exception) {
                    Toast.makeText(this, "Impossible d'ouvrir les paramètres", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Ce qui reste à faire pour installer le clavier, depuis les boutons qui ne
     * savent pas où en est l'utilisateur (bandeau du bas, bouton du clavier
     * d'essai) : ils renvoyaient tous à l'étape 1, y compris quand elle était
     * faite.
     */
    private fun poursuivreInstallation() {
        if (isKeyboardEnabled()) openInputMethodPicker() else openKeyboardSettings()
    }

    // Ouvre les paramètres de clavier système, directement. Il y avait avant un
    // écran « Avant de continuer » montrant une capture de l'avertissement
    // d'Android : retiré en 23.0.0 (comme LuxKeyb en 34.4.0), parce que la
    // capture, nette, ressemblait plus à une vraie fenêtre que la vraie, grisée
    // par le thème sombre, et qu'on touchait le « OK » de l'image sans que rien
    // ne se passe. La carte de l'étape 1 dit la même chose avant le départ. Pas
    // de Toast non plus : il s'affichait par-dessus l'écran système, sans
    // garantie de durée.
    private fun openKeyboardSettings() {
        try {
            // Horodater le départ vers les réglages : si l'utilisateur
            // revient sans avoir activé le clavier (abandon au premier des
            // deux avertissements, ligne pas trouvée...), l'onboarding
            // affiche une carte d'encouragement ciblée
            onboardingPrefs().edit()
                .putLong("settings_visit_at", System.currentTimeMillis()).apply()
            // Pas de FLAG_ACTIVITY_NEW_TASK : l'écran des réglages doit
            // s'empiler sur l'appli, pour que Retour y ramène. Avec ce
            // drapeau, Samsung le posait dans la tâche Réglages déjà ouverte,
            // par-dessus ce qu'on y avait laissé, et Retour menait à un ancien
            // écran (« Correction orthographique ») au lieu de l'étape 2.
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            // Tentative de surlignage de la ligne IME dans l'écran système :
            // extra non documenté, respecté par les Settings AOSP/Pixel,
            // ignoré silencieusement ailleurs (pas d'effet de bord).
            intent.putExtra(
                ":settings:fragment_args_key",
                "$packageName/com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored"
            )
            startActivity(intent)
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture paramètres clavier: ${e.message}")
            // Fallback vers paramètres généraux
            try {
                val intent = Intent(Settings.ACTION_SETTINGS)
                startActivity(intent)
            } catch (ex: Exception) {
                Toast.makeText(this, "Impossible d'ouvrir les paramètres", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun openPrivacyPolicy() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture politique de confidentialité: ${e.message}")
            Toast.makeText(this, "Impossible d'ouvrir la politique de confidentialité", Toast.LENGTH_SHORT).show()
        }
    }

    // Ouvre la fiche Play Store pour noter l'app (complément de l'In-App Review, soumis à quota)
    private fun openPlayStoreListing() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        } catch (e: Exception) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
            } catch (ex: Exception) {
                Log.e("SettingsActivity", "Erreur ouverture fiche Play Store: ${ex.message}")
                Toast.makeText(this, "Play Store indisponible", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fonction pour partager l'application (bouche-à-oreille)
    private fun shareApp() {
        val message = "Mwen ka sèvi épi Klavyé Kréyòl Karukéra pou maké kréyòl asi téléfòn an mwen !\n" +
                "Sé on klavyé Android gratui ki ba'w sigjesyon mo an kréyòl Gwadloup.\n\n" +
                "Télécharge-le gratuitement :\n" +
                "https://play.google.com/store/apps/details?id=$packageName" +
                "&referrer=utm_source%3Din_app_share%26utm_campaign%3Dlaunch10k\n\n" +
                SHARE_HASHTAG
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(intent, "Partager Klavyé Kréyòl Karukéra"))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur partage application: ${e.message}")
            Toast.makeText(this, "Impossible de partager pour le moment", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Carte « Revenir au clavier kréyòl », en tête de l'onglet Dékolaj quand
     * le clavier est installé mais qu'un autre est en service.
     *
     * Elle existe parce qu'Android ne laisse pas un clavier se réactiver
     * lui-même : `showInputMethodPicker()` ne fonctionne que depuis le clavier
     * courant ou depuis une activité au premier plan. Une fois parti, le
     * clavier ne peut plus rien pour l'utilisateur ; seule l'application le
     * peut, et encore faut-il qu'elle le propose au lieu de rejouer un tunnel
     * de configuration en trois étapes à quelqu'un qui a tout configuré.
     *
     * Le clavier n'est ni désinstallé ni désactivé dans cet état, et le texte
     * le dit : la seule chose à faire est de le rechoisir. Un seul bouton,
     * pleine largeur, et l'autre chemin — l'icône de la barre de navigation —
     * rappelé en dessous pour la fois d'après, puisque c'est celui qui marche
     * sans quitter l'application où l'on écrit.
     *
     * Rien à rafraîchir à la main : [OnboardingFragment] observe
     * `DEFAULT_INPUT_METHOD` et reconstruit l'onglet dès que le choix est fait,
     * ce qui fait disparaître la carte et apparaître le bandeau de réussite.
     *
     * Les tailles de texte sont au-dessus de celles des autres cartes de
     * l'onglet : c'est l'écran que lit quelqu'un qui a perdu son clavier et qui
     * ne sait pas pourquoi, et rien d'utile n'y descend sous 16 sp.
     */
    /**
     * « Votre clavier dort » (27.11.0, porté de LuxKeyb 74.2.0).
     *
     * Android interdit à un clavier de se remettre en service lui-même : une
     * fois qu'un autre clavier est actif, le seul chemin de retour passe par
     * cette page, et l'observation de terrain est que personne n'en revient
     * tout seul. Elle portait une carte orange, trois paragraphes et un bouton
     * bleu. Le titre dit maintenant l'état, trois jalons disent où l'on en
     * est, une note de papier montre le nom à chercher dans la liste
     * d'Android, et un seul bouton agit.
     *
     * **La ligne dessinée ne porte ni bouton radio ni coche** : la liste
     * d'Android n'a pas la même forme d'un téléphone à l'autre. Ce qui ne
     * change pas, c'est le nom à chercher.
     */
    private fun creerClavierEndormi(): LinearLayout {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val vert = "#27864D"

        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        colonne.addView(texteAccueil("Votre clavier kréyòl dort", 24f, encre, gras = true))
        colonne.addView(texteAccueil(
            "Il est toujours installé. C'est un autre clavier qui s'ouvre " +
                "quand vous écrivez : il suffit de rechoisir le nôtre.",
            16f, gris
        ).apply { setPadding(0, 0, 0, enDp(12)) })

        // Les trois jalons de l'activation. Le point plein marque celui qui
        // reste à faire : on voit d'un coup d'œil où l'on en est.
        colonne.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, enDp(16))
            fun jalon(texte: String, etat: Int) {
                addView(View(this@SettingsActivity).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        when (etat) {
                            0 -> setColor(Color.parseColor(vert))
                            1 -> setColor(Matiere.couleur(Matiere.KRAFT))
                            else -> {
                                setColor(Color.TRANSPARENT)
                                setStroke(enDp(2), Matiere.couleur(Matiere.FILET))
                            }
                        }
                    }
                    layoutParams = LinearLayout.LayoutParams(enDp(14), enDp(14)).apply {
                        marginEnd = enDp(6)
                    }
                })
                // Les trois libellés gardent la même encre lisible : c'est la
                // pastille, pas un gris pâle, qui dit où l'on en est.
                addView(
                    texteAccueil(texte, 15f, gris, gras = etat == 1),
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = enDp(18) }
                )
            }
            jalon("Installé", 0)
            jalon("À rechoisir", 1)
            jalon("Correcteur", 2)
        })

        // La note de papier : la ligne à toucher, dessinée comme Android la
        // montrera. C'est la seule chose à retenir.
        colonne.addView(Matiere.carte(this).apply {
            addView(texteAccueil("Dans la liste qui s'ouvre, touchez :", 16f, encre))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = GradientDrawable().apply {
                    cornerRadius = enDp(12).toFloat()
                    setColor(Color.WHITE)
                    setStroke(enDp(2), Color.parseColor(vert))
                }
                setPadding(enDp(12), enDp(10), enDp(12), enDp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = enDp(10); bottomMargin = enDp(10) }
                addView(ImageView(this@SettingsActivity).apply {
                    setImageResource(R.mipmap.ic_launcher)
                    layoutParams = LinearLayout.LayoutParams(enDp(28), enDp(28)).apply {
                        marginEnd = enDp(12)
                    }
                })
                addView(texteAccueil("Klavyé Kréyòl Karukera", 16f, encre))
            })
            addView(texteAccueil(
                "Le nom peut être présenté différemment selon le téléphone. " +
                    "C'est le nom qui compte.", 14f, gris
            ))
        })

        // Le seul bouton de l'écran.
        colonne.addView(Button(this).apply {
            text = "Rechoisir le clavier kréyòl"
            textSize = 18f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = Matiere.pilule(this@SettingsActivity, vert, 28f)
            stateListAnimator = null
            minHeight = enDp(56)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(6) }
            setOnClickListener { openInputMethodPicker() }
        })
        colonne.addView(texteAccueil(
            "Sans passer par ici : touchez la petite icône de clavier en bas " +
                "de l'écran pendant que vous écrivez. Le même choix s'ouvre.",
            14f, gris
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, enDp(10), 0, enDp(18))
        })

        // Le clavier lui-même, endormi : la disposition par défaut en gris,
        // sous la page. Il est là, il attend.
        colonne.addView(texteAccueil("Il attend", 14f, gris).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 0, 0, enDp(10))
        })
        colonne.addView(ClavierEndormi(this), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        return colonne
    }

    /** L'ancienne carte orange, gardée pour mémoire : plus personne ne l'appelle. */
    @Suppress("unused")
    private fun createRetourClavierCard(): LinearLayout {
        val card = createRoundedCard("#FFF3E0")

        val titre = TextView(this).apply {
            text = "⌨️ Revenir au clavier kréyòl"
            textSize = 19f
            setTextColor(Color.parseColor("#E65100"))
            setTypeface(null, Typeface.BOLD)
            setLineSpacing(0f, 1.25f)
            setPadding(0, 0, 0, enDp(10))
        }

        val explication = TextView(this).apply {
            text = "En ce moment, c'est un autre clavier qui s'ouvre quand vous écrivez. " +
                    "Le clavier kréyòl est toujours installé sur votre téléphone : " +
                    "il suffit de le rechoisir."
            textSize = 16f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, enDp(16))
        }

        val bouton = Button(this).apply {
            text = "Choisir le clavier kréyòl"
            textSize = 17f
            // Le thème AppCompat met les Button en capitales dans un contexte
            // d'activité : les autres appels à l'action de l'onglet n'en sont
            // pas, celui-ci n'a pas à détonner.
            isAllCaps = false
            setBackgroundColor(Color.parseColor("#0080FF"))
            setTextColor(Color.WHITE)
            minHeight = enDp(56)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { openInputMethodPicker() }
        }

        val autreChemin = TextView(this).apply {
            text = "Sans passer par ici : pendant que vous écrivez, touchez la petite icône de " +
                    "clavier en bas de l'écran, dans la barre de navigation. Le même choix s'ouvre."
            textSize = 16f
            setTextColor(Color.parseColor("#795548"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, enDp(14), 0, 0)
        }

        card.addView(titre)
        card.addView(explication)
        card.addView(bouton)
        card.addView(autreChemin)
        return card
    }

    // Ouvre le sélecteur de clavier système, immédiatement. Ne pas ajouter de
    // Toast d'instruction ici : sa gravité est ignorée depuis API 30, il
    // s'affiche en bas par-dessus le sélecteur et masque l'entrée à choisir ;
    // l'instruction est déjà portée par la carte de l'étape 2, visible
    // derrière le dialogue.
    private fun openInputMethodPicker() {
        try {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture sélecteur clavier: ${e.message}")
            Toast.makeText(this, 
                "Impossible d'ouvrir le sélecteur. Touchez l'icône de clavier en bas de l'écran, " +
                    "dans la barre de navigation, pendant que vous écrivez.", 
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    fun createStatsContent(): LinearLayout {
        Log.d("SettingsActivity", "Création du contenu des statistiques")
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 0)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        val stats = loadVocabularyStats()
        Log.d("SettingsActivity", "Stats chargées: ${stats.wordsDiscovered} mots découverts, ${stats.totalUsages} utilisations")
        
        // Container principal
        val statsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(16), enDp(10), enDp(16), enDp(24))
        }

        // Le titre de la page, puis un surtitre par sujet : l'onglet
        // enchaînait six blocs de même poids sans jamais dire de quoi il
        // parle (27.7.0, porté de LuxKeyb 74.6.0).
        statsContainer.addView(TextView(this).apply {
            text = "Kréyòl an mwen"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Matiere.couleur(Matiere.ENCRE))
        })
        statsContainer.addView(Matiere.surtitre(this, "Ce que vous écrivez"))

        // === Niveau - Badge minimaliste ===
        val level = getCurrentLevel(stats.wordsDiscovered)
        val levelParts = level.split(" ")
        val levelEmoji = levelParts[0]
        val levelName = if (levelParts.size > 1) levelParts.drop(1).joinToString(" ") else ""
        
        // Calcul des mots restants pour le niveau suivant
        val (nextLevelName, wordsRemaining) = getNextLevelInfo(stats.wordsDiscovered)

        // L'utilisateur consulte enfin sa progression : la pastille de l'onglet
        // a rempli son office, on l'éteint et on redessine la barre.
        if (hasPendingLevelBadge()) {
            gamificationPrefs().edit().putBoolean(PREF_LEVEL_BADGE_PENDING, false).apply()
            if (::tabBar.isInitialized) tabBar.post { updateTabBar() }
        }

        // La notification et la pastille d'icône disent « il y a quelque chose à
        // voir ici » : cet écran est précisément ce quelque chose. setAutoCancel
        // ne les efface qu'au tap sur la notification, si bien que l'utilisateur
        // arrivé par le lanceur gardait une pastille sur son écran d'accueil
        // après avoir déjà tout vu.
        LevelUpNotifier.clear(this)

        // Célébration + carte partageable si un niveau vient d'être franchi
        maybeCelebrateLevelUp(stats.wordsDiscovered, levelEmoji, levelName)

        // 🔍 DEBUG: Log pour vérifier les calculs
        val thresholdsDebug = calculateGaussianThresholds()
        Log.d("SettingsActivity", "📊 DEBUG Niveau: wordsDiscovered=${stats.wordsDiscovered}, " +
                "levelName=$levelName, nextLevelName=$nextLevelName, wordsRemaining=$wordsRemaining")
        Log.d("SettingsActivity", "📊 DEBUG Seuils: ${thresholdsDebug.joinToString(", ")}")
        
        val levelContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = enDp(16).toFloat()
                setColor(Color.parseColor(SARCELLE))
            }
            setPadding(enDp(18), enDp(16), enDp(18), enDp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        // 22.5.0 (repris de LuxKeyb 29.3.0) : l'écran s'ouvrait sur « 0.0% » en
        // très gros et « 7 mots découverts sur les 5296 mots » : pour qui
        // débute, lire qu'il ne sait rien. On montre d'abord le niveau, puis le
        // chemin jusqu'au palier suivant, seul objectif à portée ; la part du
        // dictionnaire entier passe en petit, sans pourcentage tant qu'il ne
        // dépasse pas 1 %.
        val levelBadge = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val levelEmojiText = TextView(this).apply {
            text = levelEmoji
            textSize = 34f
            setPadding(0, 0, enDp(10), 0)
        }

        val levelNameText = TextView(this).apply {
            text = levelName
            textSize = 26f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        levelBadge.addView(levelEmojiText)
        levelBadge.addView(levelNameText)
        // Le rang en chiffre, dans son anneau. Les huit paliers ne se
        // nomment pas tous d'eux-mêmes, et le huitième reste un secret :
        // le chiffre dit où l'on en est sans le nommer.
        levelBadge.addView(TextView(this).apply {
            text = "${getCurrentLevelIndex(stats.wordsDiscovered) + 1}"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(enDp(2), 0x66FFFFFF)
            }
            layoutParams = LinearLayout.LayoutParams(enDp(46), enDp(46))
        })
        levelContainer.addView(levelBadge)

        creerBarreNiveau(stats.wordsDiscovered)?.let { barre ->
            // Sur la sarcelle, la piste grise et le remplissage sarcelle
            // disparaissaient l'un dans l'autre.
            (barre as? ProgressBar)?.apply {
                progressTintList =
                    android.content.res.ColorStateList.valueOf(Matiere.couleur(Matiere.BOIS))
                progressBackgroundTintList =
                    android.content.res.ColorStateList.valueOf(0x33000000)
            }
            levelContainer.addView(FrameLayout(this).apply { addView(barre) })
        }

        val progressMessage = TextView(this).apply {
            text = phraseProgression(stats.wordsDiscovered)
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(0, enDp(4), 0, enDp(2))
        }
        levelContainer.addView(progressMessage)

        val totalWords = stats.totalWords
        val part = if (totalWords > 0) stats.wordsDiscovered * 100.0 / totalWords else 0.0
        val percentageLabel = TextView(this).apply {
            val mots = "${nombre(stats.wordsDiscovered)} mot${if (stats.wordsDiscovered > 1) "s" else ""} " +
                "découvert${if (stats.wordsDiscovered > 1) "s" else ""} " +
                "sur les ${nombre(totalWords)} du dictionnaire kréyòl"
            text = if (part >= 1.0) "$mots (${part.toInt()} %)" else mots
            textSize = 14f
            setTextColor(SARCELLE_PALE)
            setPadding(0, 0, 0, enDp(12))
        }
        levelContainer.addView(percentageLabel)

        // Partage permanent de la carte de niveau. Jusqu'ici, shareLevelCard()
        // n'était atteignable que par le bouton de la boîte de célébration :
        // répondre « Plus tard » perdait la carte définitivement, puisque le
        // palier était déjà marqué comme célébré et que la boîte ne
        // réapparaissait jamais. L'astuce qui promet de partager sa carte
        // « depuis Kréyòl an mwen » décrit désormais quelque chose qui existe.
        val shareLevelButton = Button(this).apply {
            text = "📤 Partager ma carte de niveau"
            textSize = 15f
            isAllCaps = false
            setTextColor(Color.parseColor(SARCELLE))
            background = Matiere.pilule(this@SettingsActivity, "#FFFFFF", 22f)
            stateListAnimator = null
            setPadding(enDp(20), enDp(10), enDp(20), enDp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                try {
                    shareLevelCard(
                        buildLevelCardBitmap(levelEmoji, levelName, stats.wordsDiscovered),
                        levelName
                    )
                } catch (e: Exception) {
                    Log.e("SettingsActivity", "Erreur partage carte de niveau: ${e.message}")
                    Toast.makeText(
                        this@SettingsActivity,
                        "Impossible de partager pour le moment",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        levelContainer.addView(shareLevelButton)

        // === Mot du Jour - Design épuré ===
        val (wordOfDay, usageCount) = getWordOfTheDay()
        
        val wordContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(enDp(16), enDp(20), enDp(16), enDp(20))
            background = Matiere.papier(this@SettingsActivity, 16f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(12) }
        }
        
        // Surtitre à l'encre atténuée : l'orange #FF8C00 faisait 2,20:1 sur
        // le papier, illisible à 12 sp.
        val wordLabel = Matiere.surtitre(this, "Mot du jour").apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, enDp(6))
        }
        
        val wordText = TextView(this).apply {
            text = wordOfDay
            textSize = 48f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        
        val wordUsage = TextView(this).apply {
            text = if (usageCount > 0) "utilisé $usageCount fois" else "nouveau mot à découvrir"
            textSize = 14f
            // #999999 faisait 2,69:1 sur le papier ; l'encre atténuée 6,03:1.
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            gravity = Gravity.CENTER
        }
        
        // La traduction est annoncée plutôt que posée sous le mot : « chaussure »
        // seul, sous un mot kréyòl, ne dit pas dans quelle langue on le lit.
        val wordGloss = TranslationDictionary.traduire(this, wordOfDay)?.let { glose ->
            TextView(this).apply {
                text = "en français : $glose"
                textSize = 16f
                setTextColor(Color.parseColor("#666666"))
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 16)
            }
        }

        wordContainer.addView(wordLabel)
        wordContainer.addView(wordText)
        wordGloss?.let { wordContainer.addView(it) }
        wordContainer.addView(wordUsage)
        
        // === Top 5 - Liste simple ===
        val top5Container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 0, 24, 40)
        }
        
        val top5Title = TextView(this).apply {
            text = "Mots les plus utilisés"
            textSize = 16f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        
        top5Container.addView(top5Title)
        
        stats.topWords.take(5).forEachIndexed { index, word ->
            val wordRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 0, 0, 16)
            }
            
            val rank = TextView(this).apply {
                text = "${index + 1}."
                textSize = 20f
                setTextColor(Color.parseColor("#FF8C00"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 16, 0)
            }
            
            // Le mot et sa glose forment une colonne, pour que la traduction
            // s'aligne sous le mot et non entre lui et son compteur.
            val wordName = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
                addView(TextView(this@SettingsActivity).apply {
                    text = word.first
                    textSize = 20f
                    setTextColor(Color.parseColor("#1C1C1C"))
                })
                TranslationDictionary.traduire(this@SettingsActivity, word.first)?.let { glose ->
                    addView(TextView(this@SettingsActivity).apply {
                        text = glose
                        textSize = 13f
                        setTextColor(Color.parseColor("#999999"))
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                    })
                }
            }

            val wordCount = TextView(this).apply {
                text = "${word.second}"
                textSize = 20f
                setTextColor(Color.parseColor("#999999"))
                gravity = Gravity.END
            }
            
            wordRow.addView(rank)
            wordRow.addView(wordName)
            wordRow.addView(wordCount)
            top5Container.addView(wordRow)
        }
        
        // === Statistiques - Grille 2x2 ===
        val statsGridContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 40, 24, 40)
        }
        
        val statsGridTitle = TextView(this).apply {
            text = "Statistiques globales"
            textSize = 16f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 32)
        }
        
        statsGridContainer.addView(statsGridTitle)
        
        // Ligne unique: Découverts | Utilisations
        val statsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 32)
        }
        
        statsRow.addView(createStatBlock("${stats.wordsDiscovered}", "Mots découverts"))
        statsRow.addView(createStatBlock("${stats.totalUsages}", "Utilisations"))
        
        statsGridContainer.addView(statsRow)
        
        // === Mots à Découvrir ===
        val wordsToDiscoverContainer = createWordListSection(
            "🌟 Mots à Découvrir",
            stats.wordsToDiscover,
            "#2196F3"
        )
        
        // === Mots Découverts ===
        val discoveredWordsContainer = createWordListSection(
            "🔍 Mots Découverts (${stats.discoveredWordsList.size})",
            stats.discoveredWordsList,
            "#4CAF50"
        )
        
        // Assembler.
        //
        // L'onglet empilait six blocs de même poids : le niveau, les titres,
        // le mot du jour, deux listes de mots, les plus employés et un couple
        // de chiffres. On lisait tout ou rien, et sa propre progression se
        // cherchait. Il tient maintenant en trois sujets, et les listes
        // attendent derrière leur chevron.
        statsContainer.addView(levelContainer)
        statsContainer.addView(wordContainer)
        statsContainer.addView(Matiere.surtitre(this, "Vos mots"))
        statsContainer.addView(carteDeVosMots(stats, listOf(
            wordsToDiscoverContainer, top5Container, discoveredWordsContainer
        )))
        statsContainer.addView(ligneDesTitres())
        
        mainLayout.addView(statsContainer)
        
        return mainLayout
    }
    
    /**
     * « Vos mots » : les deux chiffres, puis la première ligne des mots
     * découverts et un chevron qui ouvre les listes entières.
     *
     * Les trois listes (à découvrir, les plus employés, découverts) prenaient
     * trois écrans sur une page où l'on vient voir sa progression. Elles sont
     * gardées telles quelles, derrière la ligne qui les annonce.
     */
    private fun carteDeVosMots(stats: VocabularyStats, listes: List<View>): View {
        val carte = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Matiere.papier(this@SettingsActivity, 16f)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = enDp(12) }
        }
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(createStatBlock("${stats.wordsDiscovered}", "Mots découverts"))
            addView(createStatBlock("${stats.totalUsages}", "Utilisations"))
        })
        carte.addView(View(this).apply {
            setBackgroundColor(Matiere.couleur(Matiere.FILET))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, enDp(1)
            ).apply { topMargin = enDp(8) }
        })
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, enDp(12), 0, enDp(12))
            isClickable = true
            setOnClickListener { ouvrirLesListesDeMots(listes) }
            addView(TextView(this@SettingsActivity).apply {
                text = stats.discoveredWordsList.take(5).joinToString(" \u00b7 ")
                    .ifBlank { "Aucun mot pour le moment" }
                textSize = 16f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            })
            addView(TextView(this@SettingsActivity).apply {
                text = "\u203a"
                textSize = 20f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            })
        })
        return carte
    }

    /** Les trois listes de mots, en plein écran, telles qu'elles étaient. */
    private fun ouvrirLesListesDeMots(listes: List<View>) {
        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(16), enDp(8), enDp(16), enDp(24))
            listes.forEach { vue ->
                (vue.parent as? ViewGroup)?.removeView(vue)
                addView(vue)
            }
        }
        AlertDialog.Builder(this)
            .setTitle("Vos mots")
            // Le cadre du dialogue suit le thème du système : sur un
            // téléphone en sombre, ces listes, dessinées pour du papier, se
            // retrouvaient sur du noir. On pose le papier dessous.
            .setView(ScrollView(this).apply {
                setBackgroundColor(Matiere.couleur(Matiere.PAPIER))
                addView(colonne)
            })
            .setPositiveButton("Fermer", null)
            .show()
    }

    /** « Mes titres », en une ligne : le compte et un chevron. */
    private fun ligneDesTitres(): View {
        val titres = com.example.kreyolkeyboard.carnet.Titre.values().size
        val ligne = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = Matiere.papier(this@SettingsActivity, 16f)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isClickable = true
        }
        val textes = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }
        textes.addView(TextView(this).apply {
            text = "🏅  Mes titres"
            textSize = 16f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
        })
        val detail = TextView(this).apply {
            text = "…"
            textSize = 14f
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
        }
        textes.addView(detail)
        ligne.addView(textes)
        ligne.addView(TextView(this).apply {
            text = "\u203a"
            textSize = 20f
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
        })
        ligne.setOnClickListener {
            AlertDialog.Builder(this)
                .setView(ScrollView(this).apply {
                    setBackgroundColor(Matiere.couleur(Matiere.PAPIER))
                    addView(com.example.kreyolkeyboard.carnet.Titres.section(this@SettingsActivity))
                })
                .setPositiveButton("Fermer", null)
                .show()
        }
        // Les titres lisent les rangs de fréquence : hors du fil principal.
        Thread {
            val obtenus = com.example.kreyolkeyboard.carnet.Titres.obtenus(this).size
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    detail.text = "$obtenus gagné${if (obtenus > 1) "s" else ""} sur $titres"
                }
            }
        }.start()
        return ligne
    }

    private fun createStatBlock(number: String, label: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            
            val numText = TextView(this@SettingsActivity).apply {
                text = number
                textSize = 36f
                setTextColor(Color.parseColor("#1C1C1C"))
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 8)
            }
            
            val labelText = TextView(this@SettingsActivity).apply {
                text = label
                textSize = 12f
                setTextColor(Color.parseColor("#999999"))
                gravity = Gravity.CENTER
            }
            
            addView(numText)
            addView(labelText)
        }
    }
    
    private fun createWordListSection(title: String, words: List<String>, accentColor: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 0)
            
            // Titre de la section
            val sectionTitle = TextView(this@SettingsActivity).apply {
                text = title
                textSize = 24f  // Augmenté de 1.5x (16f * 1.5)
                setTextColor(Color.parseColor("#1C1C1C"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 16)
            }
            addView(sectionTitle)
            
            if (words.isEmpty()) {
                // Message si aucun mot
                val emptyMessage = TextView(this@SettingsActivity).apply {
                    text = "Aucun mot dans cette catégorie pour le moment"
                    textSize = 21f  // Augmenté de 1.5x (14f * 1.5)
                    setTextColor(Color.parseColor("#999999"))
                    setTypeface(null, Typeface.ITALIC)
                    setPadding(16, 12, 16, 12)
                    setBackgroundColor(Matiere.couleur(Matiere.FOND))
                }
                addView(emptyMessage)
            } else {
                // Conteneur pour les mots avec scroll
                val scrollView = ScrollView(this@SettingsActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        450 // Hauteur maximale augmentée de 1.5x (300 * 1.5)
                    )
                }
                
                // Container avec retour à la ligne automatique (FlowLayout simulé)
                val wordsContainer = LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(12, 12, 12, 12)
                    setBackgroundColor(Color.parseColor("#FAFAFA"))
                }
                
                // Créer des lignes dynamiques qui s'adaptent à la largeur
                var currentRow = LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 6
                    }
                }
                wordsContainer.addView(currentRow)
                
                var currentRowWidth = 0
                // Calculer la largeur disponible: largeur écran - padding container (24) - padding statsContainer (48) - marges (24)
                // La largeur du contenu, et non celle de l'écran : sur tablette
                // l'onglet est ramené à une colonne (voir LargeurLecture).
                val screenWidth = LargeurLecture.largeur(this@SettingsActivity) - 96
                
                words.forEach { word ->
                    // Créer le chip du mot
                    val wordChip = TextView(this@SettingsActivity).apply {
                        text = word
                        textSize = 19.5f  // Augmenté de 1.5x (13f * 1.5)
                        setTextColor(Color.parseColor(accentColor))
                        setPadding(15, 7, 15, 7)  // Augmenté de 1.5x (10, 5, 10, 5)
                        setBackgroundColor(avecOpacite(accentColor, 0x20))
                        setSingleLine(true)
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            rightMargin = 5
                            bottomMargin = 5
                        }
                    }
                    
                    // Mesurer la largeur du mot avant de l'ajouter
                    wordChip.measure(
                        View.MeasureSpec.UNSPECIFIED,
                        View.MeasureSpec.UNSPECIFIED
                    )
                    val wordWidth = wordChip.measuredWidth + 10 // +marge droite + espace sécurité
                    
                    // Si le mot ne rentre pas dans la ligne actuelle, créer une nouvelle ligne
                    if (currentRowWidth + wordWidth > screenWidth && currentRowWidth > 0) {
                        currentRow = LinearLayout(this@SettingsActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.START or Gravity.CENTER_VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = 6
                            }
                        }
                        wordsContainer.addView(currentRow)
                        currentRowWidth = 0
                    }
                    
                    currentRow.addView(wordChip)
                    currentRowWidth += wordWidth
                }
                
                scrollView.addView(wordsContainer)
                addView(scrollView)
            }
        }
    }
    
    // === Fonctions de chargement de données ===
    
    data class VocabularyStats(
        val totalWords: Int,
        val wordsDiscovered: Int,
        val totalUsages: Int,
        val topWords: List<Pair<String, Int>>,
        val coveragePercentage: Float,
        val discoveredWordsList: List<String>,
        val wordsToDiscover: List<String>
    )
    
    private fun loadVocabularyStats(): VocabularyStats {
        Log.d("SettingsActivity", "🔍 Chargement des statistiques du vocabulaire")
        return try {
            // Toujours charger le total depuis le dictionnaire source
            val totalDictWords = getTotalDictionaryWords()
            
            // Essayer le fichier avec usage
            val usageFile = File(filesDir, "creole_dict_with_usage.json")
            Log.d("SettingsActivity", "📂 Fichier usage existe: ${usageFile.exists()}")
            Log.d("SettingsActivity", "📂 Chemin fichier: ${usageFile.absolutePath}")
            
            if (usageFile.exists()) {
                val jsonString = usageFile.readText()
                Log.d("SettingsActivity", "📄 Contenu fichier (${jsonString.length} chars): ${jsonString.take(200)}...")
                val jsonObject = JSONObject(jsonString)
                Log.d("SettingsActivity", "🔑 Clés JSON trouvées: ${jsonObject.keys().asSequence().toList().size}")
                
                var wordsDiscovered = 0
                var totalUsages = 0
                val wordUsages = mutableListOf<Pair<String, Int>>()
                val discoveredWords = mutableListOf<String>()
                
                val motsTrouves = mutableListOf<String>()
                jsonObject.keys().forEach { word ->
                    // Gérer les deux formats possibles
                    val userCount = try {
                        val rawValue = jsonObject.get(word)
                        when (rawValue) {
                            is Int -> {
                                // Format simplifié: "mot": 1
                                rawValue
                            }
                            is JSONObject -> {
                                // Format complet: "mot": {"frequency": X, "user_count": Y}
                                rawValue.optInt("user_count", 0)
                            }
                            else -> 0
                        }
                    } catch (e: Exception) {
                        Log.e("SettingsActivity", "Erreur lecture '$word': ${e.message}")
                        0
                    }
                    
                    if (userCount > 0) {
                        totalUsages += userCount
                        wordUsages.add(Pair(word, userCount))
                        motsTrouves.add("$word($userCount)")

                        // Un mot est "découvert" dès qu'il a été utilisé au moins une fois
                        // (même définition que CreoleDictionaryWithUsage.getDiscoveredWordsCount())
                        wordsDiscovered++
                        // Tous les mots, « sé », « ka », « an » compris. La
                        // liste écartait les mots de moins de trois lettres
                        // alors que le compteur les comptait : la page
                        // affichait « 7 mots découverts » au-dessus d'une
                        // liste de cinq, et le niveau se calcule sur sept.
                        // Les plus courts des mots kréyòl sont aussi les plus
                        // employés : « sé » est le troisième du corpus.
                        discoveredWords.add(word)
                    }
                }
                
                Log.d("SettingsActivity", "Mots avec usage > 0: ${motsTrouves.joinToString(", ")}")
                Log.d("SettingsActivity", "Total: $totalDictWords mots, Usage: $totalUsages, Découverts: $wordsDiscovered")
                
                val topWords = wordUsages.sortedByDescending { it.second }.take(5)
                val coverage = if (totalDictWords > 0) (wordsDiscovered.toFloat() / totalDictWords * 100) else 0f
                
                // Générer les mots à découvrir (utilisations <= 2 et longueur >= 3)
                val wordsToDiscoverCandidates = jsonObject.keys().asSequence().toList().filter { word ->
                    val count = jsonObject.optInt(word, 0)
                    count <= 2 && word.length >= 3
                }
                val wordsToDiscoverList = wordsToDiscoverCandidates.shuffled().take(5)
                
                return VocabularyStats(
                    totalDictWords,
                    wordsDiscovered,
                    totalUsages,
                    topWords,
                    coverage,
                    discoveredWords.sorted(),
                    wordsToDiscoverList
                )
            }
            
            // Sinon créer un fichier vide pour la première installation
            val emptyUsageObject = JSONObject()
            usageFile.writeText(emptyUsageObject.toString())
            
            // Retourner des statistiques avec le vrai total de mots du dictionnaire
            return VocabularyStats(
                totalWords = totalDictWords,
                wordsDiscovered = 0,
                totalUsages = 0,
                topWords = emptyList(),
                coveragePercentage = 0f,
                discoveredWordsList = emptyList(),
                wordsToDiscover = emptyList()
            )
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur chargement stats: ${e.message}")
            VocabularyStats(0, 0, 0, emptyList(), 0f, emptyList(), emptyList())
        }
    }
    
    // Niveaux : la logique vit désormais dans gamification/CreoleLevels.kt, pour
    // que le service de saisie puisse détecter un passage de niveau au moment
    // où l'utilisateur tape. Les méthodes ci-dessous restent des raccourcis
    // locaux qui fournissent la taille du dictionnaire.

    private fun getCurrentLevel(wordsDiscovered: Int): String =
        CreoleLevels.labelFor(wordsDiscovered, getTotalDictionaryWords())

    private fun getNextLevelInfo(wordsDiscovered: Int): Pair<String, Int> =
        CreoleLevels.nextLevelInfo(wordsDiscovered, getTotalDictionaryWords())

    /**
     * Index du niveau actuel (0 = Pipirit ... 7 = Benzo), même logique que getCurrentLevel()
     */
    private fun getCurrentLevelIndex(wordsDiscovered: Int): Int =
        CreoleLevels.indexFor(wordsDiscovered, getTotalDictionaryWords())

    /**
     * Affiche la célébration de passage de niveau avec carte partageable.
     * Ne se déclenche que sur une progression réelle : au premier passage,
     * le niveau courant est mémorisé silencieusement (pas de célébration
     * rétroactive pour un utilisateur existant).
     */
    private fun maybeCelebrateLevelUp(wordsDiscovered: Int, levelEmoji: String, levelName: String) {
        try {
            val prefs = getSharedPreferences("kreyol_gamification_prefs", Context.MODE_PRIVATE)
            val currentIndex = getCurrentLevelIndex(wordsDiscovered)
            val lastCelebrated = prefs.getInt("last_celebrated_level_index", -1)

            if (lastCelebrated == -1) {
                prefs.edit().putInt("last_celebrated_level_index", currentIndex).apply()
                return
            }
            if (currentIndex <= lastCelebrated) return

            prefs.edit().putInt("last_celebrated_level_index", currentIndex).apply()

            val cardBitmap = buildLevelCardBitmap(levelEmoji, levelName, wordsDiscovered)

            val preview = ImageView(this).apply {
                setImageBitmap(cardBitmap)
                adjustViewBounds = true
                setPadding(32, 24, 32, 8)
            }

            AlertDialog.Builder(this)
                .setTitle("🎉 Bravo ! Ou vansé !")
                .setMessage("Ou rivé nivo $levelName ! Partage ta carte pour montrer ton niveau en kréyòl.")
                .setView(preview)
                .setPositiveButton("Partager 📤") { _, _ -> shareLevelCard(cardBitmap, levelName) }
                .setNegativeButton("Plus tard", null)
                .show()
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur célébration de niveau: ${e.message}")
        }
    }

    /**
     * Dessine la carte de niveau partageable (1080×1350, format portrait réseaux sociaux)
     */
    private fun buildLevelCardBitmap(levelEmoji: String, levelName: String, wordsDiscovered: Int): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = width / 2f

        // Fond dégradé mer des Caraïbes
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.parseColor("#0E6E76"), Color.parseColor("#052E33"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Soleil décoratif en haut à droite
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#33F6E9D2")
        }
        canvas.drawCircle(width - 120f, 130f, 190f, sunPaint)

        // Eyebrow
        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3AE5E")
            textSize = 42f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("NIVO AN MWEN AN KRÉYÒL", cx, 240f, eyebrowPaint)

        // Emoji du niveau
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 280f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(levelEmoji, cx, 620f, emojiPaint)

        // Nom du niveau
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 116f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(levelName, cx, 790f, namePaint)

        // Compteur de mots
        val statsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DDEEEE")
            textSize = 54f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$wordsDiscovered mo kréyòl découvert !", cx, 900f, statsPaint)

        // Séparateur
        val linePaint = Paint().apply { color = Color.parseColor("#33FFFFFF"); strokeWidth = 3f }
        canvas.drawLine(cx - 220f, 1010f, cx + 220f, 1010f, linePaint)

        // Pied de carte
        val footerBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 56f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Klavyé Kréyòl Karukéra", cx, 1120f, footerBoldPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A9D4D6")
            textSize = 42f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Klavyé gratui asi Google Play", cx, 1195f, footerPaint)

        return bitmap
    }

    /**
     * Enregistre la carte dans le cache et ouvre le sélecteur de partage
     * (image + texte avec lien tracké utm_source=level_share)
     */
    private fun shareLevelCard(bitmap: Bitmap, levelName: String) {
        try {
            val imagesDir = File(cacheDir, "images").apply { mkdirs() }
            val imageFile = File(imagesDir, "nivo_kreyol.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", imageFile)

            val message = "An rivé nivo $levelName asi Klavyé Kréyòl Karukéra ! É vou menm, ki nivo a'w ?\n" +
                    "Télécharge le clavier gratuitement :\n" +
                    "https://play.google.com/store/apps/details?id=$packageName" +
                    "&referrer=utm_source%3Dlevel_share%26utm_campaign%3Dlaunch10k\n\n" +
                    SHARE_HASHTAG

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, message)
                // Le flag FLAG_GRANT_READ_URI_PERMISSION ne s'applique qu'à l'URI
                // porté par setData()/ClipData, pas à EXTRA_STREAM seul. Sans ClipData,
                // sous Android 14 l'aperçu du sélecteur ET l'app cible (ex. Messages)
                // reçoivent un SecurityException et l'image ne s'attache pas (le partage
                // retombe en SMS texte). On expose donc l'URI via ClipData pour que la
                // permission de lecture soit bien propagée.
                clipData = ClipData.newUri(contentResolver, "nivo_kreyol.png", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Partager ma carte de niveau"))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur partage carte de niveau: ${e.message}")
            Toast.makeText(this, "Impossible de partager la carte", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Calcule les seuils de niveau de façon dynamique selon la taille du dictionnaire
     *
     * Progression motivante basée sur des pourcentages du dictionnaire total:
     * - Pipirit (début): 0% - démarrage
     * - Ti moun: 1.5% - premiers pas (rapide à atteindre!)
     * - Débrouya: 5% - débrouillard
     * - An mitan: 12% - au milieu du chemin
     * - Kompè Lapen: 25% - bon niveau
     * - Kompè Zamba: 45% - niveau avancé
     * - Potomitan: 70% - expert
     * - Benzo: 100% - maître absolu (tous les mots!)
     * 
     * Avantages:
     * - S'adapte automatiquement à la croissance du dictionnaire
     * - Progression douce au début (1.5% pour Ti moun)
     * - Écarts progressifs entre niveaux (motivant!)
     * - Benzo reste l'objectif ultime (100%)
     * 
     * Exemples pour 3680 mots:
     * - Ti moun: 55 mots, Débrouya: 184 mots, An mitan: 442 mots
     * - Kompè Lapen: 920 mots, Kompè Zamba: 1656 mots
     * - Potomitan: 2576 mots, Benzo: 3680 mots
     * 
     * @return IntArray avec 8 seuils calculés dynamiquement
     */
    private fun calculateGaussianThresholds(): IntArray =
        CreoleLevels.thresholds(getTotalDictionaryWords())
    
    /**
     * Récupère le nombre total de mots dans le dictionnaire
     * Utilise un cache pour éviter de relire le fichier à chaque fois
     */
    private var cachedTotalWords: Int? = null
    
    private fun getTotalDictionaryWords(): Int {
        // Retourner depuis le cache si disponible
        cachedTotalWords?.let { return it }
        
        return try {
            // Toujours charger le dictionnaire source depuis assets
            // car creole_dict_with_usage.json peut être vide (nouveau install)
            val jsonString = assets.open("creole_dict.json").bufferedReader().use { it.readText() }
            val jsonArray = org.json.JSONArray(jsonString)
            val count = jsonArray.length()
            
            cachedTotalWords = count
            Log.d("SettingsActivity", "📊 Total mots dictionnaire: $count")
            count
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur comptage mots: ${e.message}")
            14722 // Fallback sur la valeur connue du dictionnaire complet
        }
    }
    
    // Adapter pour ViewPager2 avec swipe cyclique
    private class SettingsPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
        companion object {
            const val REAL_COUNT = 4 // Nombre réel d'onglets (jeux regroupés)
            const val VIRTUAL_COUNT = Int.MAX_VALUE // Nombre virtuel pour simuler l'infini
            const val START_POSITION = VIRTUAL_COUNT / 2 // Position de départ au milieu
        }

        override fun getItemCount(): Int = VIRTUAL_COUNT

        override fun createFragment(position: Int): Fragment {
            // Utiliser le modulo pour revenir aux vraies pages
            val realPosition = position % REAL_COUNT
            return when (realPosition) {
                0 -> OnboardingFragment()
                1 -> GamesFragment()
                2 -> DictionaryFragment()
                3 -> StatsFragment()
                else -> OnboardingFragment()
            }
        }
    }
    
    // Fragment pour le démarrage / onboarding
    class OnboardingFragment : Fragment() {
        private var rootView: ScrollView? = null

        // Observe les réglages système du clavier au lieu de les sonder
        // toutes les 2 secondes : réaction immédiate quand l'utilisateur
        // active ou sélectionne le clavier (notamment pendant que le
        // sélecteur système est affiché par-dessus l'activité, qui reste
        // resumed), et plus de Handler périodique qui tourne à vide.
        private val settingsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                val activity = activity as? SettingsActivity ?: return
                val wasEnabled = lastKnownEnabled
                val wasSelected = lastKnownSelected
                val changed = shouldRefresh(
                    activity.isKeyboardEnabled(),
                    activity.isKeyboardSelected(),
                    activity.isSpellCheckerSelected()
                )
                if (changed) {
                    refreshContent()
                    chainNextStep(wasEnabled, wasSelected)
                    confirmerCorrecteurSiActive()
                }
            }
        }

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            rootView = ScrollView(activity).apply {
                isFillViewport = true
                isVerticalScrollBarEnabled = true
            }
            refreshContent()
            return rootView!!
        }
        
        override fun onResume() {
            super.onResume()
            // Rafraîchir pour rattraper les changements survenus pendant que
            // le fragment était masqué (ex. activation dans les réglages
            // système), puis observer les réglages en continu
            val wasEnabled = lastKnownEnabled
            val wasSelected = lastKnownSelected
            refreshContent()
            chainNextStep(wasEnabled, wasSelected)
            confirmerCorrecteurSiActive()

            val resolver = requireContext().contentResolver
            resolver.registerContentObserver(
                Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD), false, settingsObserver)
            resolver.registerContentObserver(
                Settings.Secure.getUriFor(Settings.Secure.ENABLED_INPUT_METHODS), false, settingsObserver)
            resolver.registerContentObserver(
                Settings.Secure.getUriFor("selected_spell_checker"), false, settingsObserver)
            resolver.registerContentObserver(
                Settings.Secure.getUriFor("spell_checker_enabled"), false, settingsObserver)
        }

        override fun onPause() {
            super.onPause()
            requireContext().contentResolver.unregisterContentObserver(settingsObserver)
        }

        private var lastKnownEnabled = false
        private var lastKnownSelected = false
        private var lastKnownSpellCheckerOn = false

        // État du correcteur au dernier passage, null avant le premier : sans
        // cela, ouvrir l'application avec un correcteur déjà actif afficherait
        // la confirmation à chaque fois.
        private var correcteurConnu: Boolean? = null

        /**
         * Dit « c'est bon » quand le correcteur vient de passer actif, en
         * général au retour de l'écran système où l'utilisateur l'a choisi.
         * Sans ce mot, il revient sans savoir si sa manipulation a marché.
         */
        private fun confirmerCorrecteurSiActive() {
            val avant = correcteurConnu
            correcteurConnu = lastKnownSpellCheckerOn
            if (avant == false && lastKnownSpellCheckerOn) {
                Toast.makeText(requireContext(),
                    "✓ Correcteur activé : vos mots kréyòl sont reconnus partout.",
                    Toast.LENGTH_LONG).show()
            }
        }

        private fun shouldRefresh(currentEnabled: Boolean, currentSelected: Boolean, currentSpellCheckerOn: Boolean): Boolean {
            val hasChanged = currentEnabled != lastKnownEnabled || currentSelected != lastKnownSelected || currentSpellCheckerOn != lastKnownSpellCheckerOn
            lastKnownEnabled = currentEnabled
            lastKnownSelected = currentSelected
            lastKnownSpellCheckerOn = currentSpellCheckerOn
            return hasChanged
        }

        private fun refreshContent() {
            val activity = requireActivity() as SettingsActivity
            lastKnownEnabled = activity.isKeyboardEnabled()
            lastKnownSelected = activity.isKeyboardSelected()
            lastKnownSpellCheckerOn = activity.isSpellCheckerSelected()
            rootView?.removeAllViews()
            rootView?.addView(activity.createOnboardingContent())
            if (lastKnownEnabled && lastKnownSelected) {
                // Configuration aboutie : révéler la navigation (idempotent)
                activity.onOnboardingCompleted()
            } else {
                // Activé mais pas encore sélectionné : la navigation revient
                // quand même, elle ne dépend que de l'activation.
                activity.revelerNavigationSiClavierActive()
            }
            Log.d("SettingsActivity", "🔄 Contenu de l'onboarding rafraîchi (enabled=$lastKnownEnabled, selected=$lastKnownSelected, spellChecker=$lastKnownSpellCheckerOn)")
        }

        // Enchaîne automatiquement l'étape suivante quand une action système
        // vient d'aboutir, pour économiser des taps de navigation : clavier
        // sélectionné → focus sur le champ de test (le clavier Kréyòl
        // apparaît aussitôt) ; clavier activé (retour des réglages système)
        // → ouverture directe du sélecteur. À appeler après refreshContent(),
        // qui met à jour lastKnownEnabled/lastKnownSelected. Le délai initial
        // laisse l'utilisateur voir l'étape passer au vert avant la suite.
        private fun chainNextStep(wasEnabled: Boolean, wasSelected: Boolean) {
            when {
                !wasSelected && lastKnownSelected -> rootView?.postDelayed({
                    runWhenWindowFocused { focusTestField() }
                }, 400)
                !wasEnabled && lastKnownEnabled -> rootView?.postDelayed({
                    runWhenWindowFocused {
                        (activity as? SettingsActivity)?.openInputMethodPicker()
                    }
                }, 400)
            }
        }

        // showInputMethodPicker() et showSoftInput() sont ignorés par le
        // système tant que la fenêtre n'a pas repris le focus après le retour
        // des réglages (InputMethodManagerService rejette les clients non
        // courants, vu dans logcat : « Ignoring showInputMethodPickerFromClient »).
        // On attend donc le focus fenêtre, plus une courte marge pour que le
        // système réenregistre l'activité comme client de saisie courant.
        private fun runWhenWindowFocused(attemptsLeft: Int = 10, action: () -> Unit) {
            if (!isAdded) return
            if (requireActivity().hasWindowFocus()) {
                rootView?.postDelayed({ if (isAdded) action() }, 150)
            } else if (attemptsLeft > 0) {
                rootView?.postDelayed({ runWhenWindowFocused(attemptsLeft - 1, action) }, 200)
            }
        }

        private fun focusTestField() {
            if ((activity as? SettingsActivity)?.pochetteAccueilOuverte == true) return
            val field = rootView?.findViewWithTag<EditText>("onboarding_test_field") ?: return
            field.requestFocus()
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
        }
    }
    
    // Fragment pour l'à propos
    class AboutFragment : Fragment() {
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val scrollView = ScrollView(activity)
            scrollView.addView(activity.createAboutContent())
            return scrollView
        }
    }

    // Fragment pour le guide de l'utilisateur
    class GuideFragment : Fragment() {
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val scrollView = ScrollView(activity)
            scrollView.addView(activity.createGuideContent())
            return scrollView
        }
    }

    // Fragment pour les statistiques
    class StatsFragment : Fragment() {
        private var scrollView: ScrollView? = null

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            Log.d("SettingsActivity", "Création de la vue StatsFragment")
            val activity = requireActivity() as SettingsActivity

            // Créer le SwipeRefreshLayout pour le Pull-to-Refresh
            val swipeRefreshLayout = androidx.swiperefreshlayout.widget.SwipeRefreshLayout(activity).apply {
                setColorSchemeColors(
                    Color.parseColor("#0080FF"), // Bleu principal
                    Color.parseColor("#4CAF50"), // Vert
                    Color.parseColor("#FF9800")  // Orange
                )
                setProgressBackgroundColorSchemeColor(Color.WHITE)

                // Configurer l'action de rafraîchissement
                setOnRefreshListener {
                    Log.d("SettingsActivity", "🔄 Pull-to-Refresh déclenché")

                    // Afficher un message
                    Toast.makeText(activity, "Actualisation des statistiques...", Toast.LENGTH_SHORT).show()

                    // Attendre un peu puis recréer l'activité
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        Log.d("SettingsActivity", "🔄 Rechargement de l'activité après pull-to-refresh")
                        activity.recreate() // Redémarre complètement l'activité
                    }, 500) // Attendre 500ms
                }
            }

            val scrollView = ScrollView(activity).apply {
                setBackgroundColor(Color.WHITE)
                isFillViewport = true
            }
            this.scrollView = scrollView
            val statsContent = activity.createStatsContent()
            scrollView.addView(statsContent)

            // Ajouter le ScrollView dans le SwipeRefreshLayout
            swipeRefreshLayout.addView(scrollView)
            
            Log.d("SettingsActivity", "StatsFragment créé avec Pull-to-Refresh")
            return swipeRefreshLayout
        }

        override fun onResume() {
            super.onResume()
            // Recharge les stats à chaque retour au premier plan (ex. après une session de
            // frappe) : sans ce rafraîchissement, l'onglet réaffiche les chiffres capturés à
            // sa création jusqu'à un pull-to-refresh manuel ou un redémarrage de l'activité.
            val activity = requireActivity() as? SettingsActivity ?: return
            val container = scrollView ?: return
            container.removeAllViews()
            container.addView(activity.createStatsContent())
        }

        override fun onDestroyView() {
            super.onDestroyView()
            scrollView = null
        }
    }
    
    /**
     * Astuce de la semaine : l'index suit le numéro de semaine plutôt qu'un
     * tirage aléatoire seedé sur la date (comme [getWordOfTheDay]), pour que la
     * liste soit parcourue en entier et que deux semaines de suite ne retombent
     * jamais sur la même astuce. Le décalage de fuseau est ajouté pour que le
     * changement se fasse à minuit local et non à minuit UTC.
     *
     * Le +3 cale la bascule sur le lundi : le jour 0 de l'ère Unix étant un
     * jeudi, sans lui l'astuce changerait en plein milieu de semaine.
     */
    private fun getTipOfTheWeek(): String {
        val calendar = Calendar.getInstance()
        val localMillis = calendar.timeInMillis +
                calendar.get(Calendar.ZONE_OFFSET) + calendar.get(Calendar.DST_OFFSET)
        val dayIndex = TimeUnit.MILLISECONDS.toDays(localMillis)
        val weekIndex = (dayIndex + 3) / 7
        return WEEKLY_TIPS[(weekIndex % WEEKLY_TIPS.size).toInt()]
    }

    /**
     * Le mot du jour dans sa pochette : on la déchire pour le découvrir
     * (idée 31 de `IDEES-A-EXPLORER.md`, d'après LuxKeyb 45.1.0).
     *
     * Leur phrase vaut ici mot pour mot : « c'est le seul rituel quotidien
     * qui ne donne rien ». Une carte qui affiche son mot d'emblée se lit en
     * passant ; un sachet à ouvrir se prend.
     *
     * La pochette est **gardée par mot et non par date** : oubliée, elle
     * attend, et personne ne perd rien à ne pas ouvrir l'appli un jour. Pas
     * de jours de suite comptés, pas de notification.
     */
    /**
     * Ce que les actifs savent du mot du jour, lu une fois sur le fil de
     * fond : la glose, la rareté, la source de la glose, un mot voisin, une
     * phrase du corpus et le nombre de fois que le mot a été écrit au
     * clavier. La carte scellée et la carte ouverte y puisent toutes les
     * deux, chacune ce qu'elle peut dire.
     */
    private data class MotDuJourVu(
        val mot: String,
        val glose: String?,
        val rarete: com.example.kreyolkeyboard.carnet.Rarete,
        val source: String,
        val voisin: String?,
        val phrase: TranslationDictionary.Exemple?,
        val foisEcrit: Int
    )

    /**
     * Les nombres en toutes lettres, jusqu'à vingt : « de neuf lettres » se
     * lit, « de 9 lettres » se compte. Aucun mot du dictionnaire ne dépasse,
     * et au-delà le chiffre fait l'affaire.
     */
    private fun enLettres(n: Int): String = when (n) {
        1 -> "une"; 2 -> "deux"; 3 -> "trois"; 4 -> "quatre"; 5 -> "cinq"
        6 -> "six"; 7 -> "sept"; 8 -> "huit"; 9 -> "neuf"; 10 -> "dix"
        11 -> "onze"; 12 -> "douze"; 13 -> "treize"; 14 -> "quatorze"
        15 -> "quinze"; 16 -> "seize"; 17 -> "dix-sept"; 18 -> "dix-huit"
        19 -> "dix-neuf"; 20 -> "vingt"
        else -> n.toString()
    }

    /**
     * Ce qu'on peut dire d'un mot sans le dire (27.20.0).
     *
     * Trois faits, tous tirés des actifs livrés et des compteurs de l'appareil :
     * son rang de fréquence, sa longueur, et s'il a déjà été écrit au clavier.
     * Aucun ne révèle le mot, et chacun donne une raison de déchirer la
     * pochette, là où la carte ne disait que « Votre mot du jour est dans sa
     * pochette ».
     */
    private fun indiceDuMot(vu: MotDuJourVu): String {
        val rarete = getString(vu.rarete.libelle).lowercase(Locale.FRENCH)
        val frappe = if (vu.foisEcrit == 0) "que vous n'avez jamais écrit"
        else "que vous avez déjà écrit"
        return "Un mot $rarete, de ${enLettres(vu.mot.length)} lettres, $frappe."
    }

    /**
     * Le mot du jour dans sa pochette : on la déchire pour le découvrir
     * (idée 31 de `IDEES-A-EXPLORER.md`, d'après LuxKeyb 45.1.0).
     *
     * Leur phrase vaut ici mot pour mot : « c'est le seul rituel quotidien
     * qui ne donne rien ». Une carte qui affiche son mot d'emblée se lit en
     * passant ; un sachet à ouvrir se prend.
     *
     * La pochette est **gardée par mot et non par date** : oubliée, elle
     * attend, et personne ne perd rien à ne pas ouvrir l'appli un jour. Pas
     * de jours de suite comptés, pas de notification.
     *
     * **Depuis la 27.20.0 la pochette se montre** ([SachetMadras]) au lieu de
     * s'annoncer en texte. Le sachet de madras est déjà dessiné dans
     * l'application, c'est celui qu'on déchire après une partie, et il dit en
     * une image ce que « ✂ À déchirer » disait mal sur une carte vide. À
     * côté, l'indice ([indiceDuMot]) et un bouton qui nomme le geste.
     */
    private fun sceller(
        carte: LinearLayout, tvMot: TextView, tvGlose: TextView, tvVersDico: TextView,
        zoneVignette: FrameLayout, zoneScellee: LinearLayout, zoneExtras: LinearLayout,
        vu: MotDuJourVu
    ) {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        tvMot.visibility = View.GONE
        tvGlose.visibility = View.GONE
        tvVersDico.visibility = View.GONE
        zoneVignette.visibility = View.GONE
        zoneExtras.visibility = View.GONE
        zoneScellee.removeAllViews()
        zoneScellee.addView(SachetMadras(this).apply {
            layoutParams = LinearLayout.LayoutParams(enDp(100), enDp(130)).apply {
                rightMargin = enDp(16)
            }
        })
        zoneScellee.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            addView(texteAccueil("Votre mot du jour est dans sa pochette", 19f, encre, gras = true))
            addView(texteAccueil(indiceDuMot(vu), 13f, gris).apply {
                setPadding(0, enDp(6), 0, 0)
            })
            addView(boutonAccueil("Déchirer", Matiere.couleur("#27864D"), Color.WHITE) {
                dechirerLaPochette(carte, tvMot, tvGlose, tvVersDico, zoneVignette, zoneScellee, zoneExtras, vu)
            })
        })
        zoneScellee.visibility = View.VISIBLE
        carte.contentDescription = "Mot du jour. ${indiceDuMot(vu)} Déchirer la pochette."
        carte.setOnClickListener {
            dechirerLaPochette(carte, tvMot, tvGlose, tvVersDico, zoneVignette, zoneScellee, zoneExtras, vu)
        }
    }

    /** Le sachet déchiré, et la carte complétée quand le disque a répondu. */
    private fun dechirerLaPochette(
        carte: LinearLayout, tvMot: TextView, tvGlose: TextView, tvVersDico: TextView,
        zoneVignette: FrameLayout, zoneScellee: LinearLayout, zoneExtras: LinearLayout,
        vu: MotDuJourVu
    ) {
        val racine = findViewById<ViewGroup>(android.R.id.content) ?: return
        com.example.kreyolkeyboard.carnet.Dechirure.poser(
            racine, 1, !com.example.kreyolkeyboard.carnet.Pochette.animationsReduites(this), vu.rarete,
            MotDuJour.TITRE_POCHETTE
        ) {
            MotDuJour.marquerOuverte(this, vu.mot)
            // La vignette lit les gloses, les exemples et le paysage :
            // jamais sur le fil principal, et la carte d'accueil se
            // complète quand elle arrive.
            Thread {
                val v = vignetteDuMotDuJour(vu.mot)
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    devoilerLeMotDuJour(
                        carte, tvMot, tvGlose, tvVersDico, zoneVignette,
                        zoneScellee, zoneExtras, vu, v
                    )
                }
            }.start()
        }
    }

    /**
     * La carte du mot du jour, telle que le carnet la dessinerait.
     *
     * **Elle n'entre pas au carnet**, et c'est la seule chose à ne pas
     * changer ici. Une carte offerte chaque jour sans jouer est la « pochette
     * de la semaine » que `IDEES-A-EXPLORER.md` écarte : elle saturerait les
     * casiers de Sonjé avec des mots que personne n'a cherchés, et elle
     * retirerait aux six jeux la seule chose qu'ils donnent. Le mot du jour
     * montre donc à quoi **ressemblerait** sa carte, et le mot reste à
     * gagner.
     *
     * De là, deux cas et une règle :
     *
     * - le mot **est déjà au carnet** : c'est sa vraie carte, avec sa barre
     *   de révision, sa plume et le jeu qui l'a donnée ;
     * - il **n'y est pas** : la même carte, mais sans provenance (aucun jeu
     *   ne l'a donnée) et sans boîte. La vignette ne peint ni numéro ni
     *   compteur, donc rien d'autre n'a besoin d'être neutralisé.
     *
     * **Lit les actifs : hors du fil principal.**
     */
    private fun vignetteDuMotDuJour(mot: String): View? = try {
        val possedee = com.example.kreyolkeyboard.carnet.Carnet.cartes(this)
            .firstOrNull { it.forme == mot }
        val carte = possedee ?: com.example.kreyolkeyboard.carnet.CarteMot(
            forme = mot,
            premiereFois = System.currentTimeMillis(),
            rencontres = 0,
            numero = 0,
            jeux = emptySet(),
            boite = 0
        )
        val contenu = com.example.kreyolkeyboard.carnet.CarteCarnet.contenu(this, carte)
        // Une carte sans glose ne se dessine pas : le carnet lui-même les
        // refuse ([Carnet.ajouter]), et une vignette vide ne dirait rien.
        if (contenu.glose.isEmpty()) null
        else com.example.kreyolkeyboard.carnet.CarteCarnet.vignette(this, contenu, enDp(168))
    } catch (e: Exception) {
        Log.e("SettingsActivity", "Vignette du mot du jour impossible", e)
        null
    }

    /**
     * Le mot du jour une fois sa pochette ouverte.
     *
     * La vignette porte le mot et son sens ; depuis la 27.20.0 la carte dit en
     * plus ce que les actifs savent et que rien n'affichait : **la phrase du
     * corpus avec son crédit**, la rareté et la source de la glose en
     * pastilles, et un mot voisin quand Chalviraj en donne un (1 123 mots en
     * portent). La phrase n'est là qu'un jour sur quatre : mesuré sur le
     * vivier glosé, 42 % de la bande la plus courante ont une phrase et 6 %
     * de la plus rare, soit 24 % une fois pondéré par le tirage de
     * [MotDuJour]. C'est pourquoi la vignette reste le socle de la carte et
     * la phrase un surcroît, jamais l'inverse.
     *
     * Le crédit accompagne la phrase partout où elle s'affiche : ce sont des
     * extraits d'auteurs, et la source voyage avec l'extrait.
     */
    private fun devoilerLeMotDuJour(
        carte: LinearLayout, tvMot: TextView, tvGlose: TextView, tvVersDico: TextView,
        zoneVignette: FrameLayout, zoneScellee: LinearLayout, zoneExtras: LinearLayout,
        vu: MotDuJourVu, vignette: View?
    ) {
        val mot = vu.mot
        val glose = vu.glose
        zoneScellee.visibility = View.GONE
        tvVersDico.visibility = View.VISIBLE
        zoneVignette.removeAllViews()
        if (vignette != null) {
            // La carte porte déjà le mot gravé sur sa plaque et son sens
            // dessous : le répéter en texte au-dessus ferait tout en double.
            tvMot.visibility = View.GONE
            tvGlose.visibility = View.GONE
            val cote = enDp(168)
            zoneVignette.addView(vignette, FrameLayout.LayoutParams(cote, cote))
            zoneVignette.visibility = View.VISIBLE
        } else {
            tvMot.visibility = View.VISIBLE
            tvMot.text = mot
            zoneVignette.visibility = View.GONE
            if (glose != null) {
                tvGlose.text = "en français : $glose"
                tvGlose.visibility = View.VISIBLE
            } else {
                tvGlose.visibility = View.GONE
            }
        }
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        zoneExtras.removeAllViews()
        vu.phrase?.let { ex ->
            zoneExtras.addView(texteAccueil(ex.phrase, 17f, encre).apply {
                setPadding(0, enDp(12), 0, 0)
            })
            if (ex.credit.isNotEmpty()) {
                zoneExtras.addView(texteAccueil(ex.credit, 11f, gris).apply {
                    setPadding(0, enDp(5), 0, 0)
                })
            }
        }
        val pastilles = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(10) }
            addView(pastilleAccueil(getString(vu.rarete.libelle), Matiere.CREUX, encre))
            if (vu.source.isNotEmpty()) addView(pastilleAccueil(vu.source, Matiere.CREUX, encre))
        }
        zoneExtras.addView(pastilles)
        vu.voisin?.let {
            zoneExtras.addView(texteAccueil("Mot voisin : $it", 13f, gris).apply {
                setPadding(0, enDp(8), 0, 0)
            })
        }
        zoneExtras.visibility = View.VISIBLE
        carte.contentDescription = null
        carte.setOnClickListener {
            rechercheDemandee = mot
            allerAOnglet(TAB_DICO)
        }
    }

    /**
     * Les mots du dictionnaire, rangés par fréquence décroissante, gardés
     * une fois pour la session.
     *
     * Le tirage lisait les clés de `creole_dict_with_usage.json`, et cet
     * ordre-là n'en est pas un : `JSONObject.keys()` rend les clés dans
     * l'ordre d'une table de hachage. Tant que le tirage était uniforme ça
     * ne se voyait pas ; le tirage par bandes ([MotDuJour]) a besoin du
     * rang, donc de l'ordre du dictionnaire. Le fichier d'usage garde son
     * rôle : dire combien de fois le mot a été écrit.
     */
    private var motsParFrequence: List<String>? = null

    internal fun motsParFrequence(): List<String> = motsParFrequence ?: try {
        val json = assets.open("creole_dict.json").bufferedReader().use { it.readText() }
        val tableau = org.json.JSONArray(json)
        val mots = ArrayList<String>(tableau.length())
        for (i in 0 until tableau.length()) mots.add(tableau.getJSONArray(i).getString(0))
        mots
    } catch (e: Exception) {
        Log.e("SettingsActivity", "Dictionnaire illisible pour le mot du jour", e)
        emptyList()
    }.also { motsParFrequence = it }

    /**
     * Le mot du jour et le nombre de fois qu'il a été écrit au clavier.
     *
     * Le même toute la journée : la graine est la date. Le tirage passe par
     * [MotDuJour], qui pondère les bandes de fréquence, et ne garde qu'un
     * mot glosé — le mot s'affiche avec sa traduction, et sans ce filtre la
     * ligne « en français » resterait vide sous un mot de quarante-huit
     * points.
     */
    internal fun getWordOfTheDay(): Pair<String, Int> {
        return try {
            val mots = motsParFrequence()
            if (mots.isEmpty()) return Pair("Bonjou", 0)

            val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val alea = Random(dateString.hashCode().toLong())
            val mot = MotDuJour.tirer(mots, alea) { TranslationDictionary.estProposable(this, it) }
            if (mot.isEmpty()) return Pair("Bonjou", 0)

            Pair(mot, foisEcrit(mot))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur mot du jour: ${e.message}")
            Pair("Bonjou", 0)
        }
    }

    /** Combien de fois ce mot a été écrit au clavier, 0 si on ne sait pas. */
    private fun foisEcrit(mot: String): Int = try {
        val fichier = File(filesDir, "creole_dict_with_usage.json")
        if (!fichier.exists()) 0 else {
            when (val brut = JSONObject(fichier.readText()).opt(mot)) {
                is Int -> brut
                is JSONObject -> brut.optInt("user_count", 0)
                else -> 0
            }
        }
    } catch (e: Exception) {
        0
    }

    /**
     * 🎨 Transformateur personnalisé pour effet Tinder Swipe
     * 
     * Caractéristiques :
     * - Rotation de -15° à +15° selon la direction du swipe
     * - Translation verticale : la carte se soulève légèrement
     * - Scale : la carte rétrécit un peu en s'éloignant
     * - Fade out progressif
     * - Élévation : la page courante est au-dessus
     */
    private class TinderSwipeTransformer : ViewPager2.PageTransformer {
        override fun transformPage(page: View, position: Float) {
            page.apply {
                when {
                    position < -1 -> { // [-Infinity,-1)
                        // Page complètement à gauche, hors écran
                        alpha = 0f
                        translationX = 0f
                        translationY = 0f
                        rotation = 0f
                        scaleX = 1f
                        scaleY = 1f
                    }
                    position <= 1 -> { // [-1,1]
                        // Page visible ou en transition
                        
                        // 🎯 Effet Tinder : rotation + translation + scale
                        val absPosition = Math.abs(position)
                        
                        // Rotation de -15° à +15° selon la direction du swipe
                        rotation = -15f * position
                        
                        // Translation verticale : la carte se soulève légèrement
                        translationY = -Math.abs(position) * 50f
                        
                        // Translation horizontale pour accentuer le mouvement
                        translationX = position * width * 0.3f
                        
                        // Scale : la carte rétrécit un peu en s'éloignant
                        val scale = 1f - absPosition * 0.2f
                        scaleX = scale
                        scaleY = scale
                        
                        // Alpha : fade out progressif
                        alpha = 1f - absPosition * 0.5f
                        
                        // Élévation : la page courante est au-dessus
                        elevation = (1f - absPosition) * 10f
                    }
                    else -> { // (1,+Infinity]
                        // Page complètement à droite, hors écran
                        alpha = 0f
                        translationX = 0f
                        translationY = 0f
                        rotation = 0f
                        scaleX = 1f
                        scaleY = 1f
                    }
                }
            }
        }
    }
    
    // Fragment pour les mots mêlés
    class WordSearchFragment : Fragment() {

        /**
         * Ce qui doit survivre à une rotation : la grille, ses cases trouvées et
         * le score (v23.0.0, repris de LuxKeyb 34.1.0). Tourner le téléphone
         * recrée l'écran ; le ViewModel survit à la recréation et disparaît avec
         * le jeu quand on le ferme.
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var puzzle: WordSearchPuzzle? = null
            val casesTrouvees = mutableSetOf<Int>()
            var startTime: Long = 0
            var wordsFound = 0
            var score = 0
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var currentPuzzle: WordSearchPuzzle?
            get() = memoire.puzzle
            set(valeur) { memoire.puzzle = valeur }
        private var startTime: Long
            get() = memoire.startTime
            set(valeur) { memoire.startTime = valeur }
        private var wordsFound: Int
            get() = memoire.wordsFound
            set(valeur) { memoire.wordsFound = valeur }

        /** Ce que la grille en cours a versé au carnet, et ce qui y était neuf. */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null
        private lateinit var gridView: GridView
        private lateinit var wordsListContainer: LinearLayout
        private lateinit var tvTheme: TextView
        private lateinit var tvScore: TextView
        
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            
            // ScrollView pour permettre le défilement si nécessaire
            return ScrollView(activity).apply {
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                
                val mainLayout = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(8, 8, 8, 8) // Réduction du padding de 16 à 8
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    
                    // En-tête avec thème et score
                    val headerLayout = LinearLayout(activity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        setPadding(8, 4, 8, 8) // Réduction du padding
                        gravity = Gravity.CENTER_VERTICAL
                        
                        tvTheme = TextView(activity).apply {
                            text = "⏳ Chargement..."
                            textSize = 16f
                            setTextColor(Color.parseColor("#9C27B0"))
                            setTypeface(null, Typeface.BOLD)
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            )
                        }
                        addView(tvTheme)
                        
                        tvScore = TextView(activity).apply {
                            text = "⭐ 0"
                            textSize = 16f
                            setTextColor(Color.parseColor("#FF9800"))
                            setTypeface(null, Typeface.BOLD)
                            gravity = Gravity.END
                        }
                        addView(tvScore)
                    }
                    addView(headerLayout)
                    
                    // Grille de mots mêlés
                    gridView = GridView(activity).apply {
                        // Calculer la taille disponible pour la grille
                        val screenWidth = LargeurLecture.largeurEcran(activity)
                        val deuxColonnes = DeuxColonnes.actives(activity)
                        val availableWidth = ((screenWidth - 48) *
                            (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)).toInt()
                        
                        // La grille est toujours 8x8
                        val gridSize = 8
                        // Calculer la taille d'une cellule en fonction de la largeur
                        var cellSize = availableWidth / gridSize
                        // Sur tablette, la largeur seule donnait des cases de
                        // trois centimètres et une grille plus haute que
                        // l'écran : la hauteur borne aussi. Un téléphone
                        // couché avait le même défaut, en pire : une seule
                        // rangée visible. Debout, il garde sa grille.
                        val configuration = resources.configuration
                        if (configuration.smallestScreenWidthDp >= 600 ||
                            configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                            val budgetHauteur = (resources.displayMetrics.heightPixels *
                                (if (deuxColonnes) DeuxColonnes.PART_HAUTEUR else 0.5f)).toInt()
                            cellSize = minOf(cellSize, budgetHauteur / gridSize)
                        }
                        // Hauteur de la grille = 8 cellules + espacements + padding
                        val gridHeight = (cellSize * gridSize) + (4 * (gridSize - 1)) + 24
                        
                        layoutParams = if (cellSize * gridSize < availableWidth) {
                            LinearLayout.LayoutParams(gridHeight, gridHeight)
                                .apply { gravity = Gravity.CENTER_HORIZONTAL }
                        } else {
                            LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                gridHeight
                            )
                        }
                        setPadding(12, 12, 12, 12)
                        stretchMode = GridView.STRETCH_COLUMN_WIDTH
                        setBackgroundColor(Matiere.couleur(Matiere.FOND)) // Fond gris très clair
                        verticalSpacing = 4 // Espacement vertical entre les lignes
                        horizontalSpacing = 4 // Espacement horizontal entre les colonnes
                        
                        // 🔧 FIX: Gérer les touches au niveau de la GridView pour permettre le swipe entre cellules
                        setOnTouchListener { view, event ->
                            // Demander au parent de ne pas intercepter les événements
                            parent?.requestDisallowInterceptTouchEvent(true)
                            
                            // Calculer quelle cellule est touchée
                            val position = pointToPosition(event.x.toInt(), event.y.toInt())
                            
                            if (position != android.widget.AdapterView.INVALID_POSITION) {
                                val adapter = adapter as? WordSearchGridAdapter
                                adapter?.handleTouchEvent(position, event, view)
                            }
                            
                            // Réactiver l'interception après ACTION_UP ou ACTION_CANCEL
                            if (event.action == android.view.MotionEvent.ACTION_UP ||
                                event.action == android.view.MotionEvent.ACTION_CANCEL) {
                                parent?.requestDisallowInterceptTouchEvent(false)
                            }
                            
                            true // Consommer l'événement
                        }
                    }
                    addView(gridView)
                    
                    // Bouton nouvelle grille
                    val btnNewGame = Button(activity).apply {
                        text = "🔄 Nouvelle Grille"
                        textSize = 14f
                        setTextColor(Color.WHITE)
                        setBackgroundColor(Color.parseColor("#9C27B0"))
                        setPadding(24, 10, 24, 10) // Réduction du padding vertical
                        setTypeface(null, Typeface.BOLD)
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            setMargins(0, 8, 0, 8) // Réduction des marges de 16 à 8
                        }
                        setOnClickListener {
                            generateNewPuzzle()
                        }
                    }
                    addView(btnNewGame)
                    
                    // Liste des mots à trouver
                    val wordsTitle = TextView(activity).apply {
                        text = "📝 Mots à trouver :"
                        textSize = 14f // Réduction de 16 à 14
                        setTextColor(Color.parseColor("#333333"))
                        setTypeface(null, Typeface.BOLD)
                        setPadding(8, 4, 8, 4) // Réduction du padding
                    }
                    addView(wordsTitle)
                    
                    wordsListContainer = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(8, 4, 8, 8) // Réduction du padding
                        setBackgroundColor(Color.parseColor("#FFFFFF"))
                    }
                    addView(wordsListContainer)

                    // Tablette couchée : la grille à gauche, le reste à droite
                    // (v23.0.0, repris de LuxKeyb 34.1.0).
                    if (DeuxColonnes.actives(activity)) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(headerLayout),
                            aGauche = listOf(gridView)
                        )
                    }
                }
                
                addView(mainLayout)
                
                // Générer la première grille après que la vue soit créée, ou
                // redessiner celle qu'une rotation a laissée en mémoire
                post {
                    // Le post() s'exécute au prochain passage de la boucle de messages :
                    // si l'utilisateur a déjà changé d'onglet entre-temps, le fragment
                    // n'est plus attaché et requireActivity()/requireContext() planterait.
                    if (isAdded) {
                        val enCours = currentPuzzle
                        if (enCours != null) {
                            displayPuzzle(enCours)
                            updateScore(0)
                        } else {
                            generateNewPuzzle()
                        }
                    }
                }
            }
        }

        private fun generateNewPuzzle() {
            try {
                val activity = requireActivity() as SettingsActivity

                // Une nouvelle grille repart d'un bilan vide : la pochette ne
                // doit montrer que ce que la partie qui vient de finir a donné.
                enleverPochette()
                gagnes.clear()
                neuves.clear()
                memoire.casesTrouvees.clear()
                memoire.score = 0

                // Générer une nouvelle grille 8x8 avec des mots aléatoires du dictionnaire
                currentPuzzle = WordSearchGenerator.generatePuzzle(
                    context = activity,
                    theme = "kreyol", // Thème unique
                    gridSize = 8,
                    difficulty = WordSearchDifficulty.NORMAL
                )

                // Afficher la grille
                displayPuzzle(currentPuzzle!!)

                // Réinitialiser
                startTime = System.currentTimeMillis()
                wordsFound = 0
                updateScore(0)

                Log.d("WordSearchFragment", "Nouvelle grille générée: ${currentPuzzle?.words?.size} mots")

            } catch (e: Exception) {
                Log.e("WordSearchFragment", "Erreur génération: ${e.message}", e)
                // context (nullable) au lieu de requireContext() : si le fragment vient
                // justement d'être détaché, ce bloc catch ne doit pas planter à son tour.
                context?.let { Toast.makeText(it, "Erreur lors de la génération", Toast.LENGTH_SHORT).show() }
            }
        }
        
        private fun displayPuzzle(puzzle: WordSearchPuzzle) {
            val activity = requireActivity() as SettingsActivity
            
            // Configurer l'adaptateur de la grille
            val adapter = WordSearchGridAdapter(activity, puzzle, memoire.casesTrouvees)
            adapter.setOnWordFoundListener { word ->
                onWordFound(word)
            }
            gridView.adapter = adapter
            gridView.numColumns = puzzle.gridSize
            
            // Afficher le titre simple sans thème
            tvTheme.text = "🎯 Mots Créoles"
            
            // Afficher la liste des mots
            displayWordsList(puzzle.words)
        }
        
        private fun displayWordsList(words: List<WordSearchWord>) {
            wordsListContainer.removeAllViews()
            val activity = requireActivity() as SettingsActivity
            
            words.forEach { word ->
                val wordView = TextView(activity).apply {
                    text = if (word.isFound) "✅ ${word.word.uppercase()}" else "📝 ${word.word.uppercase()}"
                    textSize = 14f
                    setPadding(12, 8, 12, 0)
                    setTextColor(if (word.isFound) Color.parseColor("#4CAF50") else Color.parseColor("#333333"))
                    setTypeface(null, if (word.isFound) Typeface.BOLD else Typeface.NORMAL)
                }
                wordsListContainer.addView(wordView)

                // La glose est montrée dès le départ, pas seulement une fois le
                // mot trouvé : la liste donne déjà le mot en toutes lettres,
                // elle ne cache rien. C'est en le cherchant dans la grille
                // qu'on a le temps de lire ce qu'il veut dire.
                TranslationDictionary.traduire(activity, word.word)?.let { glose ->
                    wordsListContainer.addView(TextView(activity).apply {
                        text = glose
                        textSize = 11f
                        setPadding(28, 0, 12, 8)
                        setTextColor(Color.parseColor("#999999"))
                        maxLines = 2
                        ellipsize = android.text.TextUtils.TruncateAt.END
                    })
                }
            }
        }
        
        private fun onWordFound(word: String) {
            wordsFound++
            
            // Mettre à jour la liste
            val trouve = currentPuzzle?.words?.find { it.word.equals(word, ignoreCase = true) }
            trouve?.isFound = true
            displayWordsList(currentPuzzle?.words ?: emptyList())

            encarter(trouve?.canonical)
            
            // Calculer les points
            val points = word.length * 10
            updateScore(points)
            
            // Vérifier si tous les mots sont trouvés
            // Toast.setGravity() est ignoré par le système depuis Android 11 : on utilise
            // un bandeau (vue applicative, pas une fenêtre système) pour l'ancrer en haut
            // et éviter qu'il ne recouvre le mot qui vient de passer en vert dans la liste.
            val message = if (wordsFound == currentPuzzle?.words?.size) {
                "🎉 Félicitations ! Tous les mots trouvés !"
            } else {
                "✅ Mot trouvé : $word (+$points pts)"
            }
            bandeauEnHaut(requireView(), message, longue = wordsFound == currentPuzzle?.words?.size)

            if (wordsFound == currentPuzzle?.words?.size) {
                view?.let { v ->
                    for (t in listOf(0L, 85L, 170L)) {
                        com.example.kreyolkeyboard.carnet.Sensations.jouer(v, com.example.kreyolkeyboard.carnet.Sensations.Geste.GRILLE_FINIE, delai = t)
                    }
                }
                ouvrirPochette()
            } else {
                view?.let { com.example.kreyolkeyboard.carnet.Sensations.jouer(it, com.example.kreyolkeyboard.carnet.Sensations.Geste.MOT_TROUVE) }
            }
        }

        /**
         * Verse au carnet un mot **trouvé dans la grille**.
         *
         * Le mot était donné d'avance ici : ce qui se gagne n'est pas son sens
         * mais sa graphie, repérée lettre à lettre. C'est tout de même une
         * rencontre, et le carnet les garde toutes. La forme versée est celle
         * du dictionnaire, pas la capitale de la grille.
         */
        private fun encarter(forme: String?) {
            val ctx = context ?: return
            if (forme.isNullOrBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.MOTS_MELES)) neuves.add(forme)
            gagnes.add(forme)
        }

        /** La pochette, une fois la grille complète. */
        private fun ouvrirPochette() {
            val grille = currentPuzzle
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MOTS_MELES,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { currentPuzzle === grille },
                surVue = { pochette = it }
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            super.onDestroyView()
            enleverPochette()
        }

        private fun updateScore(points: Int) {
            memoire.score += points
            tvScore.text = "⭐ ${memoire.score}"
        }
    }
    
    // Fragment pour le jeu de mots mélangés
    class WordScrambleFragment : Fragment() {
        private var rootView: ScrollView? = null
        
        private lateinit var tvScore: TextView
        private lateinit var tvWordNumber: TextView
        private lateinit var gridScrambled: GridView
        private lateinit var gridAnswer: GridView
        private lateinit var btnValidate: Button
        private lateinit var btnSkip: Button
        private lateinit var btnHint: Button
        private lateinit var btnClear: Button
        private lateinit var progressBar: ProgressBar
        
        private var scrambledAdapter: com.example.kreyolkeyboard.wordscramble.ScrambledLettersAdapter? = null
        private var answerAdapter: com.example.kreyolkeyboard.wordscramble.AnswerLettersAdapter? = null
        
        /**
         * Ce qui doit survivre à une rotation : la série de mots, le mot en
         * cours avec ses lettres déjà placées, et le score (v23.0.0, repris de
         * LuxKeyb 34.1.0). Même raison que pour les Mots Mêlés, voir
         * [WordSearchFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var currentWord: String = ""
            var scrambledLetters: List<Char> = listOf()
            val currentAnswer = mutableListOf<Char?>()
            val selectedPositions = mutableListOf<Int>()
            var gameWords: List<String> = listOf()
            var currentWordIndex = 0
            var wordsCorrect = 0
            var score = 0
            var difficulty = com.example.kreyolkeyboard.wordscramble.ScrambleDifficulty.NORMAL
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var currentWord: String
            get() = memoire.currentWord
            set(valeur) { memoire.currentWord = valeur }
        private var scrambledLetters: List<Char>
            get() = memoire.scrambledLetters
            set(valeur) { memoire.scrambledLetters = valeur }
        private val currentAnswer get() = memoire.currentAnswer
        private val selectedPositions get() = memoire.selectedPositions
        private var gameWords: List<String>
            get() = memoire.gameWords
            set(valeur) { memoire.gameWords = valeur }
        private var currentWordIndex: Int
            get() = memoire.currentWordIndex
            set(valeur) { memoire.currentWordIndex = valeur }
        private var wordsCorrect: Int
            get() = memoire.wordsCorrect
            set(valeur) { memoire.wordsCorrect = valeur }
        private var score: Int
            get() = memoire.score
            set(valeur) { memoire.score = valeur }

        /** Ce que la manche a versé au carnet, et ce qui y était neuf. */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null
        private var difficulty: com.example.kreyolkeyboard.wordscramble.ScrambleDifficulty
            get() = memoire.difficulty
            set(valeur) { memoire.difficulty = valeur }
        
        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            
            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                isFillViewport = true
                
                val mainLayout = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(32, 16, 32, 16)
                    
                    // En-tête avec score
                    val headerLayout = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                        setBackgroundColor(Color.WHITE)
                        setPadding(24, 24, 24, 24)
                        elevation = 8f
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 32
                        
                        tvScore = TextView(activity).apply {
                            text = "Score: 0"
                            textSize = 24f
                            setTypeface(null, Typeface.BOLD)
                            gravity = Gravity.CENTER
                            setTextColor(Color.parseColor("#4CAF50"))
                        }
                        addView(tvScore)
                    }
                    addView(headerLayout)
                    
                    // Numéro du mot et progression
                    val progressLayout = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.VERTICAL
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 32
                        
                        tvWordNumber = TextView(activity).apply {
                            text = "Mot 1/10"
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#333333"))
                            setPadding(0, 0, 0, 16)
                        }
                        addView(tvWordNumber)
                        
                        progressBar = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                16
                            )
                            max = 10
                            progress = 0
                        }
                        addView(progressBar)
                    }
                    addView(progressLayout)
                    
                    // Titre
                    val title = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        text = "🔤 Remets les lettres dans l'ordre !"
                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        gravity = Gravity.CENTER
                        setTextColor(Color.parseColor("#1976D2"))
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 32
                    }
                    addView(title)
                    
                    // Label lettres disponibles
                    val labelScrambled = TextView(activity).apply {
                        text = "Lettres disponibles :"
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#333333"))
                        setPadding(0, 0, 0, 16)
                    }
                    addView(labelScrambled)
                    
                    // Grille des lettres mélangées
                    gridScrambled = GridView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        numColumns = 5
                        verticalSpacing = 16
                        horizontalSpacing = 16
                        stretchMode = GridView.STRETCH_COLUMN_WIDTH
                        gravity = Gravity.CENTER
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 48
                        
                        setOnItemClickListener { _, _, position, _ ->
                            if (!selectedPositions.contains(position)) {
                                addLetterToAnswer(position)
                            }
                        }
                    }
                    addView(gridScrambled)
                    
                    // Label réponse
                    val labelAnswer = TextView(activity).apply {
                        text = "Ta réponse :"
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#333333"))
                        setPadding(0, 0, 0, 16)
                    }
                    addView(labelAnswer)
                    
                    // Grille de la réponse
                    gridAnswer = GridView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        numColumns = 5
                        verticalSpacing = 16
                        horizontalSpacing = 16
                        stretchMode = GridView.STRETCH_COLUMN_WIDTH
                        gravity = Gravity.CENTER
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 48
                        
                        setOnItemClickListener { _, _, position, _ ->
                            removeLetterFromAnswer(position)
                        }
                    }
                    addView(gridAnswer)
                    
                    // Boutons d'action ligne 1
                    val buttonRow1 = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 24
                        
                        btnClear = Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply { setMargins(8, 0, 8, 0) }
                            text = "🔄 Effacer"
                            setBackgroundColor(Color.parseColor("#FF9800"))
                            setTextColor(Color.WHITE)
                            setOnClickListener { clearAnswer() }
                        }
                        addView(btnClear)
                        
                        btnHint = Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply { setMargins(8, 0, 8, 0) }
                            text = "💡 Indice"
                            setBackgroundColor(Color.parseColor("#FFC107"))
                            setTextColor(Color.WHITE)
                            setOnClickListener { showHint() }
                        }
                        addView(btnHint)
                    }
                    addView(buttonRow1)
                    
                    // Boutons d'action ligne 2
                    val buttonRow2 = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                        
                        btnValidate = Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply { setMargins(8, 0, 8, 0) }
                            text = "✅ Valider"
                            setBackgroundColor(Color.parseColor("#4CAF50"))
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            isEnabled = false
                            setOnClickListener { validateAnswer() }
                        }
                        addView(btnValidate)
                        
                        btnSkip = Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply { setMargins(8, 0, 8, 0) }
                            text = "⏭️ Passer"
                            setBackgroundColor(Color.parseColor("#9E9E9E"))
                            setTextColor(Color.WHITE)
                            setOnClickListener { skipWord() }
                        }
                        addView(btnSkip)
                    }
                    addView(buttonRow2)
                }
                
                addView(mainLayout)

                post {
                    // Même précaution que WordSearchFragment.generateNewPuzzle() :
                    // ce post() peut s'exécuter après que l'utilisateur a changé
                    // d'onglet, auquel cas le fragment n'est plus attaché.
                    if (isAdded) {
                        if (gameWords.isEmpty()) {
                            startNewGame()
                        } else {
                            // Après une rotation : le même mot, avec les
                            // lettres déjà placées.
                            progressBar.max = gameWords.size
                            if (currentWordIndex < gameWords.size) afficherMot()
                        }
                    }
                }
            }

            return rootView!!
        }
        
        private fun startNewGame() {
            score = 0
            currentWordIndex = 0
            wordsCorrect = 0
            enleverPochette()
            gagnes.clear()
            neuves.clear()
            
            gameWords = com.example.kreyolkeyboard.wordscramble.WordScrambleData.loadWords(requireContext(), difficulty)
            
            if (gameWords.isEmpty()) {
                Toast.makeText(requireContext(), "Erreur de chargement", Toast.LENGTH_SHORT).show()
                return
            }
            
            progressBar.max = gameWords.size
            loadNextWord()
        }
        
        private fun loadNextWord() {
            if (currentWordIndex >= gameWords.size) {
                endGame()
                return
            }
            
            currentWord = gameWords[currentWordIndex]
            var allScrambledLetters = com.example.kreyolkeyboard.wordscramble.WordScrambleData.scrambleWord(currentWord)
            
            currentAnswer.clear()
            selectedPositions.clear()
            repeat(currentWord.length) { currentAnswer.add(null) }
            
            // Pré-remplir la première et la dernière lettre
            if (currentWord.isNotEmpty()) {
                currentAnswer[0] = currentWord[0]
                if (currentWord.length > 1) {
                    currentAnswer[currentWord.length - 1] = currentWord[currentWord.length - 1]
                }
                
                // Retirer la première et dernière lettre des lettres mélangées
                val lettersToRemove = mutableListOf<Char>()
                lettersToRemove.add(currentWord[0])
                if (currentWord.length > 1) {
                    lettersToRemove.add(currentWord[currentWord.length - 1])
                }
                
                scrambledLetters = allScrambledLetters.toMutableList().apply {
                    lettersToRemove.forEach { letter ->
                        remove(letter)
                    }
                }
            } else {
                scrambledLetters = allScrambledLetters
            }

            afficherMot()
        }

        /**
         * Dessine le mot en cours tel que la partie le tient : lettres mêlées,
         * lettres déjà placées, score. Séparé de [loadNextWord] pour qu'une
         * rotation redessine le même mot au lieu d'en tirer un autre.
         */
        private fun afficherMot() {
            scrambledAdapter = com.example.kreyolkeyboard.wordscramble.ScrambledLettersAdapter(requireContext(), scrambledLetters)
            answerAdapter = com.example.kreyolkeyboard.wordscramble.AnswerLettersAdapter(requireContext(), currentAnswer)
            
            gridScrambled.adapter = scrambledAdapter
            gridAnswer.adapter = answerAdapter
            
            gridScrambled.numColumns = minOf(scrambledLetters.size, 5)
            gridAnswer.numColumns = minOf(currentWord.length, 5)
            
            // Ajuster la hauteur des grilles
            val numRowsScrambled = (scrambledLetters.size + 4) / 5
            val numRowsAnswer = (currentWord.length + 4) / 5
            gridScrambled.layoutParams.height = numRowsScrambled * 136 // 120 + 16 spacing
            gridAnswer.layoutParams.height = numRowsAnswer * 136
            
            tvWordNumber.text = "Mot ${currentWordIndex + 1}/${gameWords.size}"
            tvScore.text = "Score: $score"
            progressBar.progress = currentWordIndex
            selectedPositions.forEach { scrambledAdapter?.markAsSelected(it) }
            btnValidate.isEnabled = currentAnswer.isNotEmpty() && currentAnswer.all { it != null }
        }

        
        private fun addLetterToAnswer(position: Int) {
            val emptyIndex = currentAnswer.indexOfFirst { it == null }
            if (emptyIndex != -1) {
                currentAnswer[emptyIndex] = scrambledLetters[position]
                selectedPositions.add(position)
                
                scrambledAdapter?.markAsSelected(position)
                answerAdapter?.updateLetters(currentAnswer)
                view?.let { com.example.kreyolkeyboard.carnet.Sensations.jouer(it, com.example.kreyolkeyboard.carnet.Sensations.Geste.LETTRE) }
                
                if (currentAnswer.all { it != null }) {
                    btnValidate.isEnabled = true
                }
            }
        }
        
        /**
         * Rend au vivier la lettre d'une case touchée.
         *
         * Les cases 0 et dernière portent la première et la dernière lettre du
         * mot, données d'avance : elles ne viennent d'aucune tuile et ne se
         * reprennent pas. Pour les autres, la correspondance est celle que
         * [addLetterToAnswer] installe en remplissant toujours le premier
         * trou : la k-ième tuile consommée occupe la k-ième case intérieure,
         * et les lettres placées forment donc un bloc collé à gauche.
         *
         * C'est cette correspondance que l'ancienne version perdait, deux fois
         * dans la même méthode : elle lisait `selectedPositions` avec l'indice
         * de la case, décalé de un puisque la case 0 ne vient d'aucune tuile,
         * et elle tassait ensuite vers la gauche *toutes* les lettres non
         * vides, dernière lettre du mot comprise, qui se retrouvait au milieu
         * de la réponse, le mot devenant impossible à reconstituer.
         */
        private fun removeLetterFromAnswer(position: Int) {
            val derniere = currentWord.length - 1
            if (position <= 0 || position >= derniere) return
            if (currentAnswer[position] == null) return

            val rangInterieur = position - 1
            val interieur = currentAnswer.subList(1, derniere).filterNotNull().toMutableList()
            if (rangInterieur >= interieur.size || rangInterieur >= selectedPositions.size) return

            // Retirer la k-ième lettre ramène les suivantes d'un cran, des
            // deux côtés à la fois : les cases et les tuiles consommées
            // restent en vis-à-vis.
            interieur.removeAt(rangInterieur)
            selectedPositions.removeAt(rangInterieur)
            for (case in 1 until derniere) {
                currentAnswer[case] = interieur.getOrNull(case - 1)
            }

            scrambledAdapter?.clearSelections()
            selectedPositions.forEach { scrambledAdapter?.markAsSelected(it) }
            answerAdapter?.updateLetters(currentAnswer)
            btnValidate.isEnabled = false
        }
        
        private fun validateAnswer() {
            val answer = currentAnswer.filterNotNull().joinToString("")
            val juste = answer.equals(currentWord, ignoreCase = true)
            view?.let {
                com.example.kreyolkeyboard.carnet.Sensations.jouer(
                    it,
                    if (juste) com.example.kreyolkeyboard.carnet.Sensations.Geste.MOT_TROUVE else com.example.kreyolkeyboard.carnet.Sensations.Geste.ESSAI_RATE
                )
            }

            if (answer.equals(currentWord, ignoreCase = true)) {
                score += 100

                // La traduction n'arrive qu'une fois le mot reconstitué : la
                // donner avant reviendrait à donner la réponse.
                val glose = TranslationDictionary.libelle(
                    requireContext(), currentWord, prefixe = " — "
                )
                Toast.makeText(
                    requireContext(), "✅ Correct! +100 pts$glose", Toast.LENGTH_SHORT
                ).show()

                wordsCorrect++
                encarter(currentWord)
                currentWordIndex++
                loadNextWord()
            } else {
                Toast.makeText(requireContext(), "❌ Essaie encore!", Toast.LENGTH_SHORT).show()
                clearAnswer()
            }
        }
        
        private fun skipWord() {
            val glose = TranslationDictionary.libelle(
                requireContext(), currentWord, prefixe = " — "
            )
            Toast.makeText(
                requireContext(), "Le mot était: $currentWord$glose", Toast.LENGTH_SHORT
            ).show()
            currentWordIndex++
            loadNextWord()
        }
        
        private fun showHint() {
            val firstEmpty = currentAnswer.indexOfFirst { it == null }
            if (firstEmpty != -1) {
                val correctLetter = currentWord[firstEmpty]
                
                // La tuile se cherche par son **rang**, jamais par sa lettre.
                // `indexOf(it)` dans le test rendait toujours la position de
                // la *première* tuile portant cette lettre : une fois celle-ci
                // placée, toutes ses jumelles étaient déclarées prises et
                // l'indice ne remplissait plus rien. Un mot à lettre double
                // (`manyòkann`, deux N) bloquait donc la partie, sans message.
                val posInScrambled = scrambledLetters.indices.firstOrNull { rang ->
                    scrambledLetters[rang] == correctLetter && rang !in selectedPositions
                } ?: -1

                if (posInScrambled != -1) {
                    addLetterToAnswer(posInScrambled)
                    score -= 20
                    tvScore.text = "Score: $score"
                    Toast.makeText(requireContext(), "Indice (-20 pts)", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        private fun clearAnswer() {
            currentAnswer.clear()
            selectedPositions.clear()
            repeat(currentWord.length) { currentAnswer.add(null) }
            
            // Re-pré-remplir la première et dernière lettre
            if (currentWord.isNotEmpty()) {
                currentAnswer[0] = currentWord[0]
                if (currentWord.length > 1) {
                    currentAnswer[currentWord.length - 1] = currentWord[currentWord.length - 1]
                }
            }
            
            scrambledAdapter?.clearSelections()
            answerAdapter?.updateLetters(currentAnswer)
            btnValidate.isEnabled = false
        }
        
        /**
         * La fin de manche : les cartes d'abord, le score ensuite.
         *
         * L'`AlertDialog` est une fenêtre à part : ouvert en même temps que la
         * pochette, il la recouvrirait. Les cartes se regardent, puis le score
         * se lit.
         */
        private fun endGame() {
            val manche = gameWords
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MOTS_MELANGES,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { gameWords === manche },
                surVue = { pochette = it },
                surFin = { if (isAdded && gameWords === manche) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            AlertDialog.Builder(requireContext())
                .setTitle("🎉 Partie terminée!")
                .setMessage("Score final: $score\nMots réussis: $wordsCorrect/${gameWords.size}")
                .setPositiveButton("Rejouer") { _, _ ->
                    startNewGame()
                }
                .setNegativeButton("OK", null)
                .show()
        }

        /**
         * Verse au carnet un mot **remis dans l'ordre**.
         *
         * Un mot passé ne compte pas : sa réponse a été montrée, pas trouvée.
         */
        private fun encarter(forme: String) {
            val ctx = context ?: return
            if (forme.isBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.MOTS_MELANGES)) neuves.add(forme)
            gagnes.add(forme)
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            super.onDestroyView()
            enleverPochette()
            rootView = null
        }
    }

    // Fragment pour le Mo an Karénaj : deviner un mot kréyòl de 5 lettres en 6 essais
    class MoKarenajFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var gridBoard: LinearLayout
        private lateinit var editGuess: EditText
        private lateinit var btnSubmit: Button
        private lateinit var tvAttempts: TextView
        private lateinit var legendContainer: LinearLayout

        /**
         * Ce qui doit survivre à une rotation : le mot à trouver, les essais
         * déjà joués et le mot en cours de frappe (v23.0.0, repris de LuxKeyb
         * 34.1.0 et 34.2.0). Même raison que pour les Mots Mêlés, voir
         * [WordSearchFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var targetWord: String = ""
            var currentAttempt = 0
            var gameOver = false
            val rows = mutableListOf<MoKarenajRow>()
            val letterBestState = mutableMapOf<Char, LetterState>()
            var saisie: String = ""
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var targetWord: String
            get() = memoire.targetWord
            set(valeur) { memoire.targetWord = valeur }
        private var currentAttempt: Int
            get() = memoire.currentAttempt
            set(valeur) { memoire.currentAttempt = valeur }
        private var pochette: View? = null
        private var gameOver: Boolean
            get() = memoire.gameOver
            set(valeur) { memoire.gameOver = valeur }
        private val rows get() = memoire.rows
        private val letterBestState get() = memoire.letterBestState

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Matiere.couleur(Matiere.FOND))

                val mainLayout = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(32, 16, 32, 16)

                    // Titre + compteur d'essais sur la même ligne (gain de place vertical)
                    val headerRow = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 12

                        val title = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            )
                            text = "🟩 Mo an Karénaj"
                            textSize = 18f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#1976D2"))
                        }
                        addView(title)

                        tvAttempts = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            text = "Essai 1/${MoKarenajData.MAX_ATTEMPTS}"
                            textSize = 14f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#333333"))
                        }
                        addView(tvAttempts)
                    }
                    addView(headerRow)

                    // Grille de la partie (6 essais x 5 lettres) : un simple LinearLayout,
                    // pas une GridView — une GridView (AbsListView) vole le geste de scroll
                    // vertical à la ScrollView parente même quand elle est en lecture seule.
                    gridBoard = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 16 }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(gridBoard)

                    // Légende des lettres essayées : sur une seule ligne avec son label,
                    // juste sous la grille, pour rester visible au-dessus du clavier virtuel.
                    val legendRow = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 16

                        val legendTitle = TextView(activity).apply {
                            text = "Lèt ou ja maké :"
                            textSize = 14f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#333333"))
                            setPadding(0, 0, 12, 0)
                        }
                        addView(legendTitle)

                        legendContainer = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.HORIZONTAL
                        }
                        val legendScroll = HorizontalScrollView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            )
                            addView(legendContainer)
                        }
                        addView(legendScroll)
                    }
                    addView(legendRow)

                    // Saisie de la proposition (le champ porte directement son propre libellé en hint)
                    val inputRow = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = 16

                        editGuess = EditText(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply { setMargins(0, 0, 16, 0) }
                            hint = "Maké mo la isit, an ${MoKarenajData.WORD_LENGTH} lèt"
                            setHintTextColor(Color.parseColor("#9E9E9E"))
                            textSize = 18f
                            setTextColor(Color.parseColor("#212121"))
                            setTypeface(null, Typeface.BOLD)
                            gravity = Gravity.CENTER
                            letterSpacing = 0.08f
                            setPadding(16, 24, 16, 24)
                            background = android.graphics.drawable.GradientDrawable().apply {
                                cornerRadius = 12f
                                setColor(Color.WHITE)
                                setStroke(4, Color.parseColor("#2196F3"))
                            }
                            filters = arrayOf(android.text.InputFilter.LengthFilter(MoKarenajData.WORD_LENGTH))
                            setSingleLine(true)
                            isAllCaps = true // après setSingleLine() : sinon la transformation majuscules est écrasée
                            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
                            // Entrée d'un clavier physique valide aussi : elle arrive
                            // sans action, en simple touche.
                            setOnEditorActionListener { _, actionId, event ->
                                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE ||
                                    (event?.keyCode == android.view.KeyEvent.KEYCODE_ENTER &&
                                        event.action == android.view.KeyEvent.ACTION_DOWN)
                                ) {
                                    submitGuess()
                                    true
                                } else false
                            }
                        }
                        addView(editGuess)

                        btnSubmit = Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.MATCH_PARENT
                            )
                            text = "✅ Valider"
                            setBackgroundColor(Color.parseColor("#4CAF50"))
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            setOnClickListener { submitGuess() }
                        }
                        addView(btnSubmit)
                    }
                    addView(inputRow)

                    // Bouton nouvelle partie
                    val btnNewGame = Button(activity).apply {
                        text = "🔄 Fè on dòt pati"
                        textSize = 14f
                        setTextColor(Color.WHITE)
                        setBackgroundColor(Color.parseColor("#9C27B0"))
                        setPadding(24, 10, 24, 10)
                        setTypeface(null, Typeface.BOLD)
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { setMargins(0, 16, 0, 8) }
                        setOnClickListener { startNewGame() }
                    }
                    addView(btnNewGame)

                    // Règles du jeu, sous la zone de jeu
                    val rulesCard = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = 16 }
                        background = android.graphics.drawable.GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.WHITE)
                        }

                        val rulesTitle = TextView(activity).apply {
                            text = "📜 Règles du jeu"
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#1976D2"))
                            setPadding(0, 0, 0, 12)
                        }
                        addView(rulesTitle)

                        val rulesText = TextView(activity).apply {
                            text = "Devine le mot kréyòl de ${MoKarenajData.WORD_LENGTH} lettres en ${MoKarenajData.MAX_ATTEMPTS} essais maximum.\n\n" +
                                "Après chaque essai, la couleur des lettres t'indique :\n" +
                                "🟩 Vert : bonne lettre, bonne position\n" +
                                "🟨 Orange : la lettre est dans le mot, mais mal placée\n" +
                                "⬜ Gris : la lettre n'est pas dans le mot\n\n" +
                                "Le mot proposé doit exister dans le dictionnaire Kréyòl."
                            textSize = 14f
                            setTextColor(Color.parseColor("#333333"))
                        }
                        addView(rulesText)
                    }
                    addView(rulesCard)
                }

                addView(mainLayout)

                post {
                    // Même précaution que les autres jeux : si l'utilisateur a déjà
                    // changé d'onglet, le fragment n'est plus attaché.
                    if (isAdded) {
                        if (targetWord.isEmpty()) startNewGame() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        private fun renderBoard() {
            val activity = requireActivity()
            gridBoard.removeAllViews()
            rows.forEach { row ->
                val rowLayout = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 6 }
                }
                row.letters.forEachIndexed { index, letter ->
                    val state = row.states[index]
                    val cell = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(0, 88, 1f).apply {
                            if (index > 0) marginStart = 6
                        }
                        gravity = Gravity.CENTER
                        text = letter?.toString()?.uppercase() ?: ""
                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(if (state == LetterState.EMPTY) Color.parseColor("#333333") else Color.WHITE)
                        setBackgroundColor(state.color())
                    }
                    rowLayout.addView(cell)
                }
                gridBoard.addView(rowLayout)
            }
        }

        private fun startNewGame() {
            val activity = requireActivity()
            targetWord = MoKarenajData.pickRandomWord(activity)
            currentAttempt = 0
            gameOver = false
            letterBestState.clear()
            rows.clear()
            repeat(MoKarenajData.MAX_ATTEMPTS) {
                rows.add(
                    MoKarenajRow(
                        letters = List(MoKarenajData.WORD_LENGTH) { null },
                        states = List(MoKarenajData.WORD_LENGTH) { LetterState.EMPTY }
                    )
                )
            }
            renderBoard()
            memoire.saisie = ""
            editGuess.setText("")
            editGuess.isEnabled = true
            btnSubmit.isEnabled = true
            tvAttempts.text = "Essai ${currentAttempt + 1}/${MoKarenajData.MAX_ATTEMPTS}"
            legendContainer.removeAllViews()
        }

        /** Redessine la partie qu'une rotation a laissée en mémoire. */
        private fun reprendre() {
            renderBoard()
            dessinerLegende()
            editGuess.setText(memoire.saisie)
            editGuess.setSelection(memoire.saisie.length)
            editGuess.isEnabled = !gameOver
            btnSubmit.isEnabled = !gameOver
            tvAttempts.text = "Essai ${minOf(currentAttempt + 1, MoKarenajData.MAX_ATTEMPTS)}/${MoKarenajData.MAX_ATTEMPTS}"
        }

        private fun submitGuess() {
            if (gameOver) return
            val activity = requireActivity()
            val guess = editGuess.text.toString().trim().lowercase()

            if (guess.length != MoKarenajData.WORD_LENGTH) {
                showTopMessage("Mo la dwèt ni ${MoKarenajData.WORD_LENGTH} lèt")
                return
            }
            if (!MoKarenajData.isValidWord(activity, guess)) {
                // Le mot reste dans le champ : il a la bonne longueur, une
                // lettre à changer suffit peut-être.
                view?.let { com.example.kreyolkeyboard.carnet.Sensations.jouer(it, com.example.kreyolkeyboard.carnet.Sensations.Geste.ESSAI_RATE) }
                showTopMessage("❌ Mo la sa pa adan diktyonè kréyòl")
                return
            }

            val states = MoKarenajData.evaluateGuess(targetWord, guess)
            rows[currentAttempt] = MoKarenajRow(guess.toList(), states)
            renderBoard()
            updateLegend(guess, states)

            val won = states.all { it == LetterState.CORRECT }
            // Un essai qui ne gagne pas n'est pas une faute : il renseigne. Il
            // a donc le tic d'une lettre posée, pas la secousse d'un refus ;
            // seule une saisie que le jeu rejette en reçoit une.
            view?.let {
                com.example.kreyolkeyboard.carnet.Sensations.jouer(it, if (won) com.example.kreyolkeyboard.carnet.Sensations.Geste.MOT_TROUVE else com.example.kreyolkeyboard.carnet.Sensations.Geste.LETTRE)
            }
            currentAttempt++

            when {
                won -> {
                    gameOver = true
                    endGame(true)
                }
                currentAttempt >= MoKarenajData.MAX_ATTEMPTS -> {
                    gameOver = true
                    endGame(false)
                }
                else -> {
                    editGuess.setText("")
                    tvAttempts.text = "Essai ${currentAttempt + 1}/${MoKarenajData.MAX_ATTEMPTS}"
                }
            }
        }

        // Toast.setGravity() est ignoré depuis Android 11 : ancré en haut par un
        // bandeau pour ne pas se faire masquer par le clavier virtuel (même piste
        // que WordSearchFragment).
        private fun showTopMessage(message: String) {
            bandeauEnHaut(requireView(), message, longue = false)
        }

        private fun updateLegend(guess: String, states: List<LetterState>) {
            guess.forEachIndexed { index, letter ->
                val newState = states[index]
                val existing = letterBestState[letter]
                if (existing == null || statePriority(newState) > statePriority(existing)) {
                    letterBestState[letter] = newState
                }
            }
            dessinerLegende()
        }

        private fun dessinerLegende() {
            val activity = requireActivity()
            legendContainer.removeAllViews()
            letterBestState.entries.sortedBy { it.key }.forEach { (letter, state) ->
                val chip = TextView(activity).apply {
                    text = letter.toString().uppercase()
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setBackgroundColor(state.color())
                    setPadding(24, 16, 24, 16)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 8, 0) }
                }
                legendContainer.addView(chip)
            }
        }

        private fun statePriority(state: LetterState): Int = when (state) {
            LetterState.CORRECT -> 3
            LetterState.PRESENT -> 2
            LetterState.ABSENT -> 1
            LetterState.EMPTY -> 0
        }

        /**
         * La fin de partie.
         *
         * **Une seule carte est en jeu, et elle ne se gagne qu'en trouvant.**
         * Un mot perdu a été montré, pas deviné : il donne son sens — ce que le
         * jeu enseigne — mais pas sa carte. C'est la même règle que la
         * « Solution » de Mokwaré.
         */
        private fun endGame(won: Boolean) {
            editGuess.isEnabled = false
            btnSubmit.isEnabled = false

            val mot = targetWord
            val neuve = won && Carnet.ajouter(requireContext(), mot, JeuCarte.MO_AN_KARENAJ)

            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MO_AN_KARENAJ,
                formes = if (won) listOf(mot) else emptyList(),
                neuves = if (neuve) setOf(mot) else emptySet(),
                encoreValide = { targetWord == mot },
                surVue = { pochette = it },
                surFin = { if (isAdded && targetWord == mot) montrerLeBilan(won, mot) }
            )
        }

        private fun montrerLeBilan(won: Boolean, mot: String) {
            // La partie se termine sur le mot ; c'est le seul moment où sa
            // traduction ne gâche rien, et le seul où elle sert à quelque
            // chose.
            val glose = TranslationDictionary.libelle(
                requireContext(), mot, prefixe = "\n\nEn français : "
            )

            AlertDialog.Builder(requireContext())
                .setTitle(if (won) "🎉 Bravo !" else "😔 Domaj !")
                .setMessage(
                    (if (won) "Ou touvé mo-a an $currentAttempt èsèy : ${mot.uppercase()}"
                    else "Mo la té : ${mot.uppercase()}") + glose
                )
                .setPositiveButton("Rejouer") { _, _ -> startNewGame() }
                .setNegativeButton("OK", null)
                .show()
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            // Le mot en cours de frappe, pour le retrouver après une rotation.
            if (::editGuess.isInitialized) memoire.saisie = editGuess.text.toString()
            super.onDestroyView()
            enleverPochette()
            rootView = null
        }
    }

    /**
     * Fragment « Fraz a twou » : une phrase authentique dont un mot manque, et
     * quatre tuiles de bois. Les phrases, la réponse et les leurres viennent
     * tels quels de l'actif ; ce fragment ne fait que présenter et compter.
     *
     * Depuis la 27.17.0 (d'après LuxKeyb 70.5.0 à 70.7.0) c'est une table et
     * non plus un questionnaire. Une tuile se glisse ou se touche ; celle qui
     * n'entre pas revient et s'éteint, sans rouge ni son, et l'on réessaie ;
     * la phrase suivante vient seule. Un mot trouvé **après un essai** complète
     * la phrase sans point ni carte : il a été cherché par élimination, comme
     * une réponse manquée l'était avant.
     *
     * Le combo, le joker et les bonus tirés au hasard de LuxKeyb ne sont pas
     * portés : décision du propriétaire, 2026-12-24.
     */
    class ClozeFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var tvScore: TextView
        private lateinit var tvProgress: TextView
        private lateinit var perles: Perles
        private lateinit var tvSentence: TextView
        private lateinit var tvSource: TextView
        /** Le mot retrouvé et son sens, sous la phrase. */
        private lateinit var tvGlose: TextView
        private lateinit var grilleTuiles: LinearLayout
        /** « Phrase suivante » pour un lecteur d'écran, « Rejouer » après le bilan. */
        private lateinit var btnSuite: Button
        private lateinit var difficultyRow: LinearLayout

        private val tuiles = mutableListOf<Button>()

        /** Le trou de la phrase en cours, et sa place dans le texte. */
        private var trou: Trou? = null
        private var debutTrou = 0

        /** Une tuile vole vers le trou, ou en revient : on attend. */
        private var enVol = false

        /** La phrase suivante, programmée après une bonne réponse. */
        private var avance: Runnable? = null
        private var bilan: android.app.Dialog? = null
        private var phrases: android.app.Dialog? = null

        /**
         * Ce qui doit survivre à une rotation : la manche, la question en
         * cours, les essais, les perles et la fin de partie (v23.0.0, repris
         * de LuxKeyb 34.1.0). Même raison que pour les Mots Mêlés, voir
         * [WordSearchFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var round: List<ClozeQuestion> = emptyList()
            var questionIndex = 0
            var score = 0
            var answered = false
            var difficulty = ClozeDifficulty.NORMALE
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
            /** Les tuiles de la question en cours qui ne sont pas entrées. */
            val essais = mutableListOf<Int>()
            /** Toutes celles de la manche, pour la précision du bilan. */
            var ratees = 0
            /** Une perle par question. */
            val perles = mutableListOf<Perles.Etat>()
            /** La dernière phrase est passée : pochette, puis bilan. */
            var finie = false
            /** Le joueur a refermé le bilan : une rotation ne le rouvre pas. */
            var bilanFerme = false
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var round: List<ClozeQuestion>
            get() = memoire.round
            set(valeur) { memoire.round = valeur }
        private var questionIndex: Int
            get() = memoire.questionIndex
            set(valeur) { memoire.questionIndex = valeur }
        private var score: Int
            get() = memoire.score
            set(valeur) { memoire.score = valeur }
        private var answered: Boolean
            get() = memoire.answered
            set(valeur) { memoire.answered = valeur }

        /** Ce que la manche a versé au carnet, et ce qui y était neuf. */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null
        private var difficulty: ClozeDifficulty
            get() = memoire.difficulty
            set(valeur) { memoire.difficulty = valeur }

        /** L'orange du jeu, dans la version qui porte du texte : voir [Encres]. */
        private val couleurJeu = Color.parseColor(Encres.ORANGE)

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            val mainLayout = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
                clipChildren = false
            }

            mainLayout.addView(TableDeJeu.enTete(
                activity, "📝 Fraz a twou", couleurJeu,
                regles = { montrerRegles() },
                nouvelle = { demanderNouvellePartie(difficulty) }
            ))

            // La difficulté porte sur la fréquence du mot masqué, pas sur le
            // nombre de propositions.
            difficultyRow = TableDeJeu.segments(activity)
            ClozeDifficulty.values().forEach { niveau ->
                difficultyRow.addView(TableDeJeu.segment(activity).apply {
                    text = niveau.label
                    tag = niveau
                    setOnClickListener { demanderNouvellePartie(niveau) }
                })
            }
            mainLayout.addView(difficultyRow)

            tvProgress = TextView(activity).apply {
                textSize = 13f
                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                maxLines = 1
            }
            perles = Perles(activity, couleurJeu)
            tvScore = TextView(activity).apply {
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                maxLines = 1
            }
            mainLayout.addView(TableDeJeu.ligneProgression(activity, tvProgress, perles, tvScore))

            // Le tapis : la phrase en carte blanche, le sens du mot, les tuiles.
            val tapis = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12f) }
                TableDeJeu.poserTapis(this, couleurJeu)
                // Une tuile qui vole vers le trou sort de sa grille.
                clipChildren = false
                clipToPadding = false
                // Après une bonne réponse, toucher la table appelle la suite.
                setOnClickListener { passer() }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }

            val carte = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12f) }
                setPadding(dp(16f), dp(16f), dp(16f), dp(12f))
                TableDeJeu.carte(this)
            }
            tvSentence = TextView(activity).apply {
                textSize = 20f
                setLineSpacing(0f, 1.45f)
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            }
            carte.addView(tvSentence)
            // La source est affichée phrase par phrase : ce sont des extraits
            // d'œuvres d'auteurs identifiés, pas du texte anonyme.
            tvSource = TextView(activity).apply {
                textSize = 12f
                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                setPadding(0, dp(10f), 0, 0)
            }
            carte.addView(tvSource)
            tapis.addView(carte)

            tvGlose = TextView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = dp(12f) }
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
                background = GradientDrawable().apply {
                    cornerRadius = dp(16f).toFloat()
                    setColor(Color.WHITE)
                    setStroke(dp(1f), Color.parseColor(TableDeJeu.FILET))
                }
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
                visibility = View.INVISIBLE
            }
            tapis.addView(tvGlose)

            // Les tuiles, deux par deux sous le pouce, dessinées au-dessus de
            // la carte de la phrase, qui a son élévation.
            grilleTuiles = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                clipChildren = false
                clipToPadding = false
                translationZ = dp(4f).toFloat()
            }
            repeat(4) { position ->
                val tuile = TableDeJeu.tuileBois(activity)
                Glisser.brancher(
                    tuile,
                    cible = { boiteDuTrou() },
                    survol = { vise -> trou?.let { it.vise = vise; tvSentence.invalidate() } },
                    poser = { poserTuile(position) },
                    actif = { peutJouer() },
                    prise = { view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) } }
                )
                tuiles.add(tuile)
            }
            tapis.addView(grilleTuiles)
            mainLayout.addView(tapis)

            btnSuite = TableDeJeu.boutonPlein(activity, getString(R.string.cloze_suivante), couleurJeu).apply {
                visibility = View.GONE
            }
            mainLayout.addView(btnSuite)

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                addView(mainLayout)
                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded && rootView != null) {
                        if (round.isEmpty()) startNewRound() else reprendre()
                    }
                }
            }
            return rootView!!
        }

        /** Les règles et les crédits du corpus, derrière le « ? ». */
        private fun montrerRegles() {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.jeu_regles))
                .setMessage(
                    "Chaque phrase est une phrase kréyòl réelle, à laquelle il manque un mot. " +
                        "Glissez une tuile dans le trou, ou touchez-la. Une seule est le mot " +
                        "qu'a écrit l'auteur : les trois autres sont des mots que le corpus " +
                        "atteste au même endroit, elles sonnent donc juste tant qu'on ne lit " +
                        "pas toute la phrase.\n\n" +
                        "Une tuile qui n'entre pas s'éteint, et vous réessayez. Le mot trouvé " +
                        "du premier coup compte un point et rejoint votre carnet quand son " +
                        "sens est connu.\n\n" +
                        "La difficulté porte sur la fréquence du mot manquant : courant en " +
                        "« Facile », rare en « Difficile ».\n\n" +
                        "Phrases extraites du corpus :\n" + ClozeData.attribution(requireContext())
                )
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }

        /**
         * Une nouvelle partie ne jette pas celle en cours sans le demander :
         * l'icône et les segments sont en haut, là où la main passe.
         */
        private fun demanderNouvellePartie(niveau: ClozeDifficulty) {
            val commencee = round.isNotEmpty() && !memoire.finie &&
                (questionIndex > 0 || answered || memoire.essais.isNotEmpty())
            if (!commencee) {
                difficulty = niveau
                startNewRound()
                return
            }
            // La phrase suivante n'arrive pas pendant que la question est posée.
            annulerAvance()
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.jeu_nouvelle_partie) + " ?")
                .setMessage(getString(R.string.jeu_abandonner))
                .setPositiveButton(getString(R.string.jeu_nouvelle_partie)) { _, _ ->
                    difficulty = niveau
                    startNewRound()
                }
                .setNegativeButton(getString(R.string.jeu_continuer)) { d, _ -> d.cancel() }
                .setOnCancelListener { if (isAdded && answered && !memoire.finie) programmerAvance() }
                .show()
        }

        private fun startNewRound() {
            annulerAvance()
            enVol = false
            enleverPochette()
            round = ClozeData.newRound(requireActivity(), difficulty)
            questionIndex = 0
            score = 0
            answered = false
            gagnes.clear()
            neuves.clear()
            memoire.essais.clear()
            memoire.ratees = 0
            memoire.perles.clear()
            repeat(round.size) { memoire.perles += Perles.Etat.A_VENIR }
            memoire.finie = false
            memoire.bilanFerme = false
            highlightDifficulty()
            if (round.isEmpty()) showMissingAsset() else renderQuestion()
        }

        /** Redessine la manche qu'une rotation a laissée en mémoire. */
        private fun reprendre() {
            highlightDifficulty()
            renderQuestion()
            memoire.essais.forEach { TableDeJeu.peindreTuile(tuiles[it], TableDeJeu.EtatTuile.ETEINTE) }
            if (!answered) return
            montrerReponse()
            when {
                !memoire.finie -> programmerAvance()
                memoire.bilanFerme -> proposerDeRejouer()
                // La pochette ne se rouvre pas : ses cartes sont au carnet.
                else -> montrerLeBilan()
            }
        }

        private fun highlightDifficulty() {
            for (i in 0 until difficultyRow.childCount) {
                val bouton = difficultyRow.getChildAt(i) as Button
                TableDeJeu.marquerSegment(bouton, bouton.tag == difficulty, couleurJeu)
                bouton.isSelected = bouton.tag == difficulty
            }
        }

        /**
         * Sans l'actif, le jeu ne se rabat pas sur des phrases de secours : il
         * le dit. Un jeu de dépannage jouable masquerait une livraison cassée.
         */
        private fun showMissingAsset() {
            tvSentence.text = "Les phrases de Fraz a twou n'ont pas pu être chargées."
            tvSource.text = ""
            tvProgress.text = ""
            tvScore.text = ""
            tvGlose.visibility = View.GONE
            grilleTuiles.visibility = View.GONE
            btnSuite.visibility = View.GONE
        }

        /** Pose la question en cours, vierge ; ne touche à aucun décompte. */
        private fun renderQuestion() {
            val question = round[questionIndex]
            tvProgress.text = "Question ${questionIndex + 1} / ${round.size}"
            tvScore.text = "$score / ${round.size}"
            tvSource.text = question.source
            tvSentence.text = sentenceWithBlank(question)
            tvSentence.contentDescription =
                question.before + " " + getString(R.string.cloze_vide) + " " + question.after
            tvGlose.visibility = View.INVISIBLE
            btnSuite.visibility = View.GONE
            grilleTuiles.visibility = View.VISIBLE
            poserLesTuiles(question.options)
            majPerles()
        }

        /**
         * Pose les tuiles deux par deux. Le mot le plus long de l'actif a
         * douze lettres et la tuile rétrécit son texte : rien ne se coupe.
         */
        private fun poserLesTuiles(propositions: List<String>) {
            val ctx = requireContext()
            grilleTuiles.removeAllViews()
            tuiles.forEach { (it.parent as? ViewGroup)?.removeView(it) }
            propositions.take(tuiles.size).chunked(2).forEachIndexed { l, paire ->
                val ligne = LinearLayout(ctx).apply {
                    clipChildren = false
                    clipToPadding = false
                }
                paire.forEachIndexed { c, mot ->
                    val tuile = tuiles[l * 2 + c]
                    Glisser.remettre(tuile)
                    tuile.text = mot
                    TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.LIBRE)
                    ligne.addView(tuile, LinearLayout.LayoutParams(0, TableDeJeu.dp(ctx, 60f), 1f).apply {
                        if (c > 0) marginStart = TableDeJeu.dp(ctx, 10f)
                    })
                }
                grilleTuiles.addView(ligne, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { if (l > 0) topMargin = TableDeJeu.dp(ctx, 10f) })
            }
        }

        private fun majPerles() =
            perles.montrer(memoire.perles.toList(), if (answered) -1 else questionIndex)

        private fun peutJouer(): Boolean = round.isNotEmpty() && !answered && !enVol

        /** La boîte du trou, en coordonnées de fenêtre. */
        private fun boiteDuTrou(): android.graphics.RectF? =
            if (trou == null) null else Trou.boite(tvSentence, debutTrou)

        /** La phrase avec son trou creusé, de la largeur du plus long mot proposé. */
        private fun sentenceWithBlank(question: ClozeQuestion): CharSequence {
            val creux = Trou(requireContext(), question.options, couleurJeu)
            trou = creux
            debutTrou = question.before.length
            return SpannableString(question.before + "\uFFFC" + question.after).apply {
                setSpan(creux, debutTrou, debutTrou + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        /** La tuile [position] vole jusqu'au trou, puis la réponse se juge. */
        private fun poserTuile(position: Int) {
            if (!peutJouer() || position in memoire.essais) return
            val boite = boiteDuTrou()
            if (boite == null || Pochette.animationsReduites(requireContext())) {
                juger(position)
                return
            }
            enVol = true
            val question = questionIndex
            Glisser.voler(tuiles[position], boite, anime = true) {
                // Une nouvelle partie a pu remplacer la manche pendant le vol.
                if (enVol && isAdded && rootView != null && question == questionIndex) {
                    enVol = false
                    juger(position)
                }
            }
        }

        private fun juger(position: Int) {
            if (answered || round.isEmpty()) return
            val question = round[questionIndex]
            val racine = view ?: return

            if (question.options.getOrNull(position) != question.answer) {
                // Elle n'entre pas : la tuile revient et s'éteint, on réessaie.
                // Ni rouge ni son, juste la secousse muette d'un essai raté.
                memoire.essais += position
                memoire.ratees++
                Sensations.jouer(racine, Sensations.Geste.ESSAI_RATE)
                eteindre(position)
                return
            }

            answered = true
            val duPremierCoup = memoire.essais.isEmpty()
            memoire.perles[questionIndex] =
                if (duPremierCoup) Perles.Etat.JUSTE else Perles.Etat.APRES_ESSAI
            if (duPremierCoup) {
                score++
                encarter(question.answer)
            }
            Sensations.jouer(
                racine, if (duPremierCoup) Sensations.Geste.MOT_TROUVE else Sensations.Geste.LETTRE
            )
            montrerReponse()
            if (duPremierCoup) recompenser()
            programmerAvance()
        }

        private fun eteindre(position: Int) {
            val tuile = tuiles[position]
            // Une tuile éteinte ne se joue plus dès maintenant, pas à son retour.
            enVol = true
            val question = questionIndex
            Glisser.refuser(tuile, anime = !Pochette.animationsReduites(requireContext())) {
                if (enVol && isAdded && question == questionIndex) {
                    enVol = false
                    TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.ETEINTE)
                }
            }
        }

        /**
         * La phrase complétée. Séparé du décompte des points pour qu'une
         * rotation le redessine sans les compter deux fois.
         */
        private fun montrerReponse() {
            val question = round[questionIndex]
            trou?.mot = question.answer
            tvSentence.invalidate()
            tvSentence.contentDescription = question.completed
            tvScore.text = "$score / ${round.size}"
            tuiles.forEachIndexed { i, tuile ->
                if (question.options.getOrNull(i) == question.answer) {
                    Glisser.remettre(tuile)
                    TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.VIDE)
                }
            }
            // La récompense est la leçon. Les réponses sans glose connue
            // s'affichent sans : la phrase complétée suffit.
            val sens = TranslationDictionary.traduire(requireContext(), question.answer)
            if (sens != null) {
                tvGlose.text = SpannableString("${question.answer} · $sens").apply {
                    setSpan(ForegroundColorSpan(Color.parseColor(Encres.VERT)), 0, question.answer.length, 0)
                    setSpan(StyleSpan(Typeface.BOLD), 0, question.answer.length, 0)
                }
                tvGlose.visibility = View.VISIBLE
            }
            majPerles()
        }

        /** La gerbe de papier au trou, et le point qui file vers le score. */
        private fun recompenser() {
            if (Pochette.animationsReduites(requireContext())) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            val boite = boiteDuTrou() ?: return
            Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
            Gerbe.envoler(hote, "+1", boite, tvScore)
        }

        /**
         * La phrase suivante vient seule, plus tard quand un sens est à lire ;
         * un toucher sur la table l'appelle plus tôt. Avec un lecteur d'écran,
         * rien ne bouge sans qu'on le demande : un bouton prend la place.
         */
        private fun programmerAvance() {
            annulerAvance()
            if (lecteurDecran()) {
                btnSuite.text = getString(R.string.cloze_suivante)
                btnSuite.setOnClickListener { goToNextQuestion() }
                btnSuite.visibility = View.VISIBLE
                return
            }
            val r = Runnable {
                avance = null
                if (isAdded && answered) goToNextQuestion()
            }
            avance = r
            rootView?.postDelayed(r, if (tvGlose.visibility == View.VISIBLE) 2_400L else 1_700L)
        }

        private fun annulerAvance() {
            avance?.let { rootView?.removeCallbacks(it) }
            avance = null
        }

        private fun lecteurDecran(): Boolean =
            (context?.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)
                ?.isTouchExplorationEnabled == true

        private fun passer() {
            if (avance != null) goToNextQuestion()
        }

        private fun goToNextQuestion() {
            annulerAvance()
            if (memoire.finie) return
            if (questionIndex + 1 >= round.size) {
                endRound()
                return
            }
            questionIndex++
            answered = false
            memoire.essais.clear()
            renderQuestion()
        }

        /**
         * La fin de manche : les cartes d'abord, le bilan ensuite. Un mot
         * trouvé du premier coup verse sa carte, un mot trouvé par élimination
         * non, exactement comme le mot perdu de Mo an Karénaj.
         */
        private fun endRound() {
            val manche = round
            memoire.finie = true
            btnSuite.visibility = View.GONE
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.FRAZ_A_TWOU,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { round === manche },
                surVue = { pochette = it },
                surFin = { if (isAdded && round === manche) montrerLeBilan() }
            )
        }

        /** Verse au carnet une réponse **trouvée**. */
        private fun encarter(forme: String) {
            val ctx = context ?: return
            if (forme.isBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.FRAZ_A_TWOU)) neuves.add(forme)
            gagnes.add(forme)
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        private fun montrerLeBilan() {
            val ctx = context ?: return
            val total = round.size
            bilan?.dismiss()
            bilan = BilanPartie.montrer(
                context = ctx,
                titre = if (score * 2 >= total) "Bravo !" else "Encore un effort",
                message = when {
                    score == total -> "Sans faute, tout du premier coup."
                    score == 0 -> "Aucun mot du premier coup cette fois."
                    score == 1 -> "Un mot trouvé du premier coup."
                    else -> "$score mots trouvés du premier coup."
                },
                score = score,
                sur = total,
                cases = listOf(
                    BilanPartie.Case(
                        "${BilanPartie.precision(total, memoire.ratees)}\u00A0%", getString(R.string.bilan_precision)
                    ),
                    BilanPartie.Case(
                        "${memoire.perles.count { it == Perles.Etat.APRES_ESSAI }}", getString(R.string.bilan_apres_essai)
                    ),
                    BilanPartie.Case("${neuves.size}", getString(R.string.bilan_cartes_neuves))
                ),
                mots = gagnes.distinct().mapNotNull { mot ->
                    TranslationDictionary.traduire(ctx, mot)?.let { BilanPartie.Mot(mot, it) }
                },
                relire = { relireLesPhrases() },
                rejouer = { if (isAdded) startNewRound() },
                fermer = {
                    memoire.bilanFerme = true
                    if (isAdded && rootView != null) proposerDeRejouer()
                }
            )
        }

        private fun relireLesPhrases() {
            val ctx = context ?: return
            phrases = BilanPartie.montrerPhrases(ctx, round.map { q ->
                BilanPartie.Phrase(
                    q.completed, q.before.length, q.answer,
                    TranslationDictionary.traduire(ctx, q.answer).orEmpty(), q.source
                )
            })
        }

        /** Le bilan refermé, la table reste sur la dernière phrase : de quoi repartir. */
        private fun proposerDeRejouer() {
            btnSuite.text = getString(R.string.bilan_rejouer)
            btnSuite.setOnClickListener { startNewRound() }
            btnSuite.visibility = View.VISIBLE
        }

        override fun onDestroyView() {
            super.onDestroyView()
            annulerAvance()
            enVol = false
            phrases?.dismiss()
            bilan?.dismiss()
            phrases = null
            bilan = null
            enleverPochette()
            tuiles.clear()
            rootView = null
        }
    }

    /**
     * Fragment « Mokwaré » : une grille de mots croisés numérotée, ses
     * définitions en français, et un pavé de lettres pour y répondre.
     *
     * C'est le seul jeu qui demande d'**écrire** le kréyòl. Trois conséquences
     * sur l'écran :
     *
     * - Le pavé de lettres est fourni par le jeu et non par le clavier système,
     *   mais il en reprend la disposition (AZERTY kréyòl) : le joueur tape
     *   dessus tous les jours, ses doigts savent où sont les lettres. Il
     *   promeut É, È et Ò en touches visibles, là où le clavier laisse `ò` en
     *   appui long : si le joueur ne peut pas écrire « kréyòl » d'un doigt, la
     *   seule chose que le jeu lui apprend est de laisser tomber l'accent.
     * - La grille est en capitales, comme toute grille de mots croisés ; le mot
     *   trouvé est rappelé dans sa forme du dictionnaire, avec sa définition,
     *   comme mémo de vocabulaire.
     * - Rien n'est corrigé lettre à lettre. Une case fausse ne se signale
     *   qu'une fois son mot entièrement rempli, sinon le jeu dicte la réponse.
     * - **Le pavé est épinglé sous la zone défilante, pas dedans.** C'est ce
     *   qui lui permet de tenir ses 48 dp de haut sans être chassé de l'écran
     *   par une grille de onze rangées : la grille défile dans ce qui reste,
     *   le pavé ne bouge jamais. Les deux boutons destructifs sont à l'autre
     *   bout du défilement, sous la liste des définitions.
     */
    class CrosswordFragment : Fragment(), JeuAuClavier {

        private companion object {
            /**
             * Hauteur d'une touche du pavé, et écart entre deux touches.
             *
             * 48 dp est le minimum tactile Android, et c'est aussi ce que
             * mesurent les touches du clavier de l'application : 48 dp de haut,
             * pour un pas de 51,6 dp. Le pavé du jeu ne doit pas être plus
             * petit que celui sur lequel le joueur écrit tous les jours.
             *
             * Jusqu'à la 20.0.1 il l'était : les touches faisaient 30,2 dp de
             * haut, soit 37 % de moins que le clavier et bien en dessous du
             * minimum, parce que le rembourrage vertical était écrit en pixels
             * bruts (`setPadding(0, 12, 0, 12)`). Douze pixels valent 4,4 dp
             * sur un écran à 440 dpi, et 3,4 dp sur un écran plus dense. D'où
             * [dp], utilisé partout où une dimension touche au doigt.
             */
            const val HAUTEUR_TOUCHE_DP = 48
            const val ECART_TOUCHES_DP = 4
        }

        private var rootView: LinearLayout? = null

        private lateinit var tvProgres: TextView
        private lateinit var tvDefinition: TextView
        private lateinit var tvNumero: TextView
        private lateinit var tvRetour: TextView
        private lateinit var conteneurGrille: LinearLayout
        private lateinit var conteneurPave: LinearLayout
        private lateinit var conteneurHorizontal: LinearLayout
        private lateinit var conteneurVertical: LinearLayout
        private lateinit var ligneDifficulte: LinearLayout

        /**
         * Ce qui doit survivre à une rotation : la partie, pas l'écran
         * (v23.0.0, repris de LuxKeyb 34.1.0).
         *
         * Tourner le téléphone recrée tout l'écran, et la grille en cours
         * repartait de zéro avec ses mots déjà trouvés. Le ViewModel survit à
         * la recréation ; il disparaît avec le jeu quand on le ferme.
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var session: CrosswordSession? = null
            var difficulte = CrosswordDifficulty.NORMALE
            val resolus = mutableSetOf<Int>()
            val cartesNeuves = mutableSetOf<Int>()
            var solutionAffichee = false
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var session: CrosswordSession?
            get() = memoire.session
            set(valeur) { memoire.session = valeur }
        private var difficulte: CrosswordDifficulty
            get() = memoire.difficulte
            set(valeur) { memoire.difficulte = valeur }

        /** Fond de chaque case jouable, indexé par ligne × largeur + colonne. */
        private val fondsCase = mutableMapOf<Int, GradientDrawable>()
        private val lettresCase = mutableMapOf<Int, TextView>()
        private val lignesDefinition = mutableMapOf<Int, TextView>()

        /** Mots déjà trouvés, pour ne féliciter qu'une fois. */
        private val resolus get() = memoire.resolus

        /**
         * Vrai dès que « Solution » a rempli la grille.
         *
         * Sert à ne pas demander confirmation pour la grille suivante : après
         * une solution, [resolus] contient tous les mots sans que le joueur en
         * ait trouvé un seul, et il n'a rien à perdre.
         */
        private var solutionAffichee: Boolean
            get() = memoire.solutionAffichee
            set(valeur) { memoire.solutionAffichee = valeur }

        /** Emplacements dont la carte était neuve, pour le bilan de la pochette. */
        private val cartesNeuves get() = memoire.cartesNeuves
        private var pochette: View? = null

        /** Dimension en pixels, depuis une valeur en dp. Voir [HAUTEUR_TOUCHE_DP]. */
        private fun dp(valeur: Int): Int =
            (valeur * resources.displayMetrics.density).toInt()

        private val couleurNeutre = Color.parseColor("#1976D2")
        private val couleurJuste = Color.parseColor("#4CAF50")
        private val couleurFausse = Color.parseColor("#E53935")
        private val couleurInerte = Color.parseColor("#BDBDBD")
        private val fondCase = Color.WHITE
        private val fondMotChoisi = Color.parseColor("#E3F2FD")
        private val fondCaseChoisie = Color.parseColor("#90CAF9")
        private val fondJuste = Color.parseColor("#C8E6C9")
        private val fondJusteChoisi = Color.parseColor("#A5D6A7")
        private val fondFaux = Color.parseColor("#FFCDD2")

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            // La zone défilante, qui prend toute la place que le pavé ne prend
            // pas. Le pavé, lui, est épinglé dessous et ne défile jamais.
            //
            // C'est ce qui permet aux touches de faire leurs 48 dp : tant que
            // tout tenait dans une seule ScrollView, agrandir le pavé le
            // poussait hors de l'écran sur les grandes grilles, et il fallait
            // faire défiler entre chaque lettre. Épinglé, il est toujours là,
            // et c'est la grille qui défile dans ce qui reste quand elle est
            // trop haute (11 rangées en Difficile).
            val defilement = ScrollView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )

                val colonne = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(8), dp(4), dp(8), dp(6))

                    val entete = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 8 }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL

                        addView(TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            text = "🧩 Mokwaré"
                            textSize = 18f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                        })

                        tvProgres = TextView(activity).apply {
                            textSize = 14f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#333333"))
                        }
                        addView(tvProgres)
                    }
                    addView(entete)

                    ligneDifficulte = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10) }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                    }
                    CrosswordDifficulty.values().forEach { niveau ->
                        ligneDifficulte.addView(Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            ).apply { setMargins(dp(4), 0, dp(4), 0) }
                            text = niveau.label
                            textSize = 13f
                            isAllCaps = false
                            // Ces trois-là annulaient le minimum tactile d'un
                            // Button (minHeight = 0 hérité du portage) pour
                            // tomber à 26 dp, alors qu'un appui y jette la
                            // grille en cours. Elles reviennent à 48 dp.
                            minHeight = dp(HAUTEUR_TOUCHE_DP)
                            minimumHeight = dp(HAUTEUR_TOUCHE_DP)
                            setPadding(0, dp(4), 0, dp(4))
                            setTextColor(Color.WHITE)
                            tag = niveau
                            setOnClickListener {
                                demanderNouvelleGrille(niveau)
                            }
                        })
                    }
                    addView(ligneDifficulte)

                    // La définition du mot sélectionné, en grand et au-dessus de
                    // la grille. C'est le choix qui remplace les cases-flèches :
                    // une définition écrite dans une case de trente pixels ne se
                    // lit pas, et la reléguer sous la grille obligerait à faire
                    // défiler l'écran entre chaque lettre.
                    val carteDefinition = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 10 }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(20, 14, 20, 14)
                        background = GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.WHITE)
                        }

                        tvNumero = TextView(activity).apply {
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                            setPadding(0, 0, 14, 0)
                        }
                        addView(tvNumero)

                        tvDefinition = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            textSize = 16f
                            setLineSpacing(0f, 1.2f)
                            setTextColor(Color.parseColor("#212121"))
                        }
                        addView(tvDefinition)
                    }
                    addView(carteDefinition)

                    // La grille, ligne par ligne. Un LinearLayout et non une
                    // GridView : celle-ci vole le geste de défilement vertical
                    // à la ScrollView parente, même en lecture seule.
                    conteneurGrille = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = 14 }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(conteneurGrille)

                    tvRetour = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 10 }
                        textSize = 14f
                        gravity = Gravity.CENTER
                        setTypeface(null, Typeface.BOLD)
                        setLineSpacing(0f, 1.2f)
                        visibility = View.INVISIBLE
                        // La ligne garde sa place même vide : sans cela, la
                        // grille et le pavé sautent d'un cran à chaque mot
                        // trouvé, et le doigt tombe à côté de la touche visée.
                        text = " "
                    }
                    addView(tvRetour)

                    val carteDefinitions = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 16 }
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        background = GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.WHITE)
                        }

                        addView(TextView(activity).apply {
                            text = "➡️ Horizontalement"
                            textSize = 15f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                            setPadding(0, 0, 0, 8)
                        })
                        conteneurHorizontal = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = 14 }
                            orientation = LinearLayout.VERTICAL
                        }
                        addView(conteneurHorizontal)

                        addView(TextView(activity).apply {
                            text = "⬇️ Verticalement"
                            textSize = 15f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                            setPadding(0, 0, 0, 8)
                        })
                        conteneurVertical = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.VERTICAL
                        }
                        addView(conteneurVertical)
                    }
                    addView(carteDefinitions)

                    // Les deux boutons sont ici, sous la liste des définitions,
                    // et non plus contre le pavé.
                    //
                    // Ils y étaient à 7 dp de la touche ⌫, avec une aire huit
                    // fois plus grande qu'une touche et « Solution » exactement
                    // sous ⌫. Or ⌫ est la touche que l'on frappe quand on vient
                    // de se tromper, donc sans viser : le pouce qui la manquait
                    // vers le bas révélait la grille entière, sans retour
                    // possible. Les deux sont destructifs, « Nouvelle grille »
                    // jetant la progression, donc les deux s'éloignent, et les
                    // deux demandent confirmation quand il y a quelque chose à
                    // perdre.
                    val ligneBoutons = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(16) }
                        orientation = LinearLayout.HORIZONTAL

                        addView(Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            ).apply { rightMargin = dp(8) }
                            text = "🔄 Nouvelle grille"
                            textSize = 13f
                            isAllCaps = false
                            setBackgroundColor(Color.parseColor("#C2185B"))
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            setOnClickListener { demanderNouvelleGrille() }
                        })
                        addView(Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            text = "💡 Solution"
                            textSize = 13f
                            isAllCaps = false
                            setBackgroundColor(couleurInerte)
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            setOnClickListener { demanderLaSolution() }
                        })
                    }
                    addView(ligneBoutons)

                    val carteRegles = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        background = GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.WHITE)
                        }

                        addView(TextView(activity).apply {
                            text = "📜 Règles du jeu"
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                            setPadding(0, 0, 0, 12)
                        })
                        addView(TextView(activity).apply {
                            text = "Chaque définition est le sens français d'un mot " +
                                "kréyòl : à vous de l'écrire dans la grille, lettre " +
                                "par lettre et accents compris. Le pavé reprend la " +
                                "disposition du clavier kréyòl, avec É, È et Ò en " +
                                "touches directes.\n\n" +
                                "Touchez une case pour choisir un mot, touchez-la de " +
                                "nouveau pour passer à l'autre sens. Une faute ne se " +
                                "voit qu'une fois le mot entièrement écrit.\n\n" +
                                "La grille est en capitales, comme toutes les grilles " +
                                "de mots croisés. Chaque mot trouvé rappelle son " +
                                "orthographe et son sens.\n\n" +
                                "La difficulté porte sur la taille de la grille et le " +
                                "nombre de mots."
                            textSize = 14f
                            setLineSpacing(0f, 1.2f)
                            setTextColor(Color.parseColor("#333333"))
                        })
                        addView(TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { topMargin = 16 }
                            text = "Définitions et vocabulaire :\n" +
                                CrosswordData.attribution(activity)
                            textSize = 11f
                            setTextColor(Color.parseColor("#757575"))
                        })
                    }
                    addView(carteRegles)

                    // Tablette couchée : la définition et la grille à gauche,
                    // les listes et les boutons à droite ; le pavé reste
                    // épinglé dessous (v23.0.0, repris de LuxKeyb 34.1.0).
                    if (DeuxColonnes.actives(activity)) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(entete, ligneDifficulte),
                            aGauche = listOf(carteDefinition, conteneurGrille)
                        )
                    }
                }

                addView(colonne)
            }

            rootView = LinearLayout(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))

                addView(defilement)

                // Le pavé, épinglé. Son fond est un ton plus sombre que celui
                // de la page et un filet le borde en haut : c'est une surface
                // fixe posée sous le contenu, comme un clavier, et non un bloc
                // qui se serait arrêté là au fil du défilement.
                conteneurPave = LinearLayout(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(6), dp(8), dp(6), dp(8))
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#EDEDED"))
                        setStroke(dp(1), Color.parseColor("#DADADA"))
                    }
                }
                addView(conteneurPave)
                construirePave(activity)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded) {
                        val enCours = session
                        if (enCours == null) {
                            nouvelleGrille()
                        } else {
                            // Après une rotation : la même grille, ses lettres
                            // et ses mots trouvés, redessinée pour cet écran.
                            surlignerDifficulte()
                            construireGrille(activity, enCours.grid)
                            construireDefinitions(activity, enCours.grid)
                            rafraichir()
                        }
                    }
                }
            }

            return rootView!!
        }

        /**
         * Le pavé de saisie : trois rangées dans la disposition du clavier de
         * l'application, plus l'effacement.
         *
         * Construit une fois pour toutes, il ne dépend pas de la grille. Voir
         * [CrosswordData.LETTRES] pour ce que cette disposition reprend au
         * clavier et les deux points où elle s'en écarte.
         */
        /**
         * Un clavier physique écrit dans la grille comme le pavé (v23.0.0,
         * repris de LuxKeyb 34.2.0). Seules les lettres du pavé passent : une
         * lettre que la grille ne peut pas porter ne doit rien écrire.
         */
        override fun surToucheClavier(event: android.view.KeyEvent): Boolean {
            if (event.action != android.view.KeyEvent.ACTION_DOWN) return false
            if (event.keyCode == android.view.KeyEvent.KEYCODE_DEL) {
                session?.effacer()
                apresSaisie()
                return true
            }
            val code = event.unicodeChar
            if (code == 0 || code and android.view.KeyCharacterMap.COMBINING_ACCENT != 0) return false
            val lettre = code.toChar().uppercaseChar()
            if (CrosswordData.LETTRES.none { lettre in it }) return false
            session?.ecrire(lettre)
            apresSaisie()
            return true
        }

        override fun onPause() {
            (activity as? SettingsActivity)?.let { if (it.jeuAuClavier === this) it.jeuAuClavier = null }
            super.onPause()
        }

        override fun onResume() {
            super.onResume()
            (activity as? SettingsActivity)?.jeuAuClavier = this
        }

        private fun construirePave(activity: SettingsActivity) {
            CrosswordData.LETTRES.forEachIndexed { rang, rangee ->
                val ligne = LinearLayout(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(ECART_TOUCHES_DP) }
                    orientation = LinearLayout.HORIZONTAL
                }
                rangee.forEach { lettre ->
                    ligne.addView(toucheDuPave(activity, lettre.toString()) {
                        session?.ecrire(lettre)
                        apresSaisie()
                    })
                }
                // La dernière rangée porte une lettre de moins que les autres :
                // le retour arrière y prend la place libre, les trois rangées
                // font dix touches et se retrouvent de largeur égale. Il est à
                // droite, comme le ⌫ de la rangée 3 du clavier.
                if (rang == CrosswordData.LETTRES.lastIndex) {
                    ligne.addView(toucheDuPave(activity, "⌫") {
                        session?.effacer()
                        apresSaisie()
                    })
                }
                conteneurPave.addView(ligne)
            }
        }

        private fun toucheDuPave(
            activity: SettingsActivity,
            libelle: String,
            poids: Float = 1f,
            action: () -> Unit
        ) = TextView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, poids
            ).apply { setMargins(dp(2), 0, dp(2), 0) }
            text = libelle
            textSize = 18f
            gravity = Gravity.CENTER
            // La hauteur vient de minHeight et non du rembourrage : à grande
            // échelle de police système le libellé grandit et la touche suit,
            // au lieu d'être rognée. Le rembourrage ne sert qu'à ne pas coller
            // la lettre au bord quand cela arrive.
            minHeight = dp(HAUTEUR_TOUCHE_DP)
            minimumHeight = dp(HAUTEUR_TOUCHE_DP)
            setPadding(0, dp(4), 0, dp(4))
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#212121"))
            background = GradientDrawable().apply {
                cornerRadius = 8f * resources.displayMetrics.density
                setColor(Color.WHITE)
                setStroke(dp(1), Color.parseColor("#C4C4C4"))
            }
            isClickable = true
            setOnClickListener {
                // Le pavé de Mokwaré est le seul endroit des jeux où l'on
                // écrit : il a le même tic qu'une lettre posée ailleurs.
                com.example.kreyolkeyboard.carnet.Sensations.jouer(this, com.example.kreyolkeyboard.carnet.Sensations.Geste.LETTRE)
                action()
            }
        }

        /**
         * « Nouvelle grille », avec confirmation s'il y a quelque chose à
         * perdre.
         *
         * Une grille vierge ne demande rien : ajouter une question à un geste
         * sans conséquence l'apprend à être expédié, et la confirmation qui
         * compte vraiment finirait par l'être aussi. Une grille révélée par
         * « Solution » ne demande rien non plus, puisque le joueur n'y a rien
         * trouvé lui-même.
         */
        private fun demanderNouvelleGrille(
            nouveauNiveau: CrosswordDifficulty? = null
        ) {
            val appliquer = {
                if (nouveauNiveau != null) difficulte = nouveauNiveau
                nouvelleGrille()
            }
            val trouves = session?.motsJustes() ?: 0
            if (trouves == 0 || solutionAffichee) {
                appliquer()
                return
            }
            AlertDialog.Builder(requireActivity())
                .setTitle("Changer de grille ?")
                .setMessage(
                    if (trouves == 1) "Vous avez trouvé 1 mot sur cette grille. " +
                        "Il sera perdu."
                    else "Vous avez trouvé $trouves mots sur cette grille. " +
                        "Ils seront perdus."
                )
                .setPositiveButton("Changer") { _, _ -> appliquer() }
                .setNegativeButton("Continuer", null)
                .show()
        }

        /**
         * « Solution », toujours avec confirmation.
         *
         * C'est le seul correctif qui rende l'erreur rattrapable : éloigner le
         * bouton du pavé rend l'appui accidentel plus rare, il ne le rend pas
         * réversible. Remplir la grille ne se défait pas.
         */
        private fun demanderLaSolution() {
            val partie = session ?: return
            if (partie.termine()) return
            AlertDialog.Builder(requireActivity())
                .setTitle("Afficher la solution ?")
                .setMessage(
                    "Toutes les cases seront remplies et cette grille ne " +
                        "comptera pas."
                )
                .setPositiveButton("Afficher") { _, _ -> montrerLaSolution() }
                .setNegativeButton("Annuler", null)
                .show()
        }

        private fun nouvelleGrille() {
            val activity = requireActivity()
            val grille = CrosswordData.newGrid(activity, difficulte)
            resolus.clear()
            solutionAffichee = false
            enleverPochette()
            cartesNeuves.clear()
            surlignerDifficulte()
            // Sans cela « Solution affichée, cette grille ne compte pas »
            // survit au changement de grille et accuse la suivante.
            tvRetour.visibility = View.INVISIBLE

            if (grille == null) {
                session = null
                conteneurGrille.removeAllViews()
                conteneurHorizontal.removeAllViews()
                conteneurVertical.removeAllViews()
                tvProgres.text = ""
                tvNumero.text = ""
                tvDefinition.text = "Aucune grille disponible : l'actif " +
                    "creole_crossword.json manque à l'application."
                return
            }

            val nouvelle = CrosswordSession(grille)
            session = nouvelle
            // On commence sur le 1, pas sur le premier mot du fichier : celui-ci
            // est le mot d'amorce du générateur, qui peut porter n'importe quel
            // numéro et laisse croire que la grille commence au milieu.
            nouvelle.selectionnerMot(maxOf(0, grille.numeros.indexOf(1)))
            construireGrille(requireActivity() as SettingsActivity, grille)
            construireDefinitions(requireActivity() as SettingsActivity, grille)
            rafraichir()
        }

        private fun surlignerDifficulte() {
            for (i in 0 until ligneDifficulte.childCount) {
                val bouton = ligneDifficulte.getChildAt(i) as Button
                bouton.setBackgroundColor(
                    if (bouton.tag == difficulte) couleurNeutre else couleurInerte
                )
            }
        }

        /**
         * Dessine la grille.
         *
         * Le côté d'une case se déduit de la largeur de l'écran et du nombre de
         * colonnes : une taille fixe déborderait sur les grandes grilles, et
         * laisserait la moitié de l'écran vide sur les petites.
         */
        private fun construireGrille(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurGrille.removeAllViews()
            fondsCase.clear()
            lettresCase.clear()

            val densite = resources.displayMetrics.density
            val disponible = ((LargeurLecture.largeurEcran(activity) - (48 * 2)) *
                (if (DeuxColonnes.actives(activity)) DeuxColonnes.PART_GRILLE else 1f)).toInt()
            val cote = minOf(disponible / grille.width, (44 * densite).toInt())

            for (r in 0 until grille.height) {
                val ligne = LinearLayout(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.HORIZONTAL
                }

                for (c in 0 until grille.width) {
                    val cadre = FrameLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(cote, cote).apply {
                            setMargins(1, 1, 1, 1)
                        }
                    }

                    if (grille.estCaseJouable(r, c)) {
                        val fond = GradientDrawable().apply {
                            cornerRadius = 3f * densite
                            setColor(fondCase)
                            setStroke((1f * densite).toInt(), Color.parseColor("#9E9E9E"))
                        }
                        cadre.background = fond

                        grille.numerosParCase[r * grille.width + c]?.let { numero ->
                            cadre.addView(TextView(activity).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    FrameLayout.LayoutParams.WRAP_CONTENT
                                ).apply { gravity = Gravity.START or Gravity.TOP }
                                text = numero.toString()
                                textSize = 8f
                                setPadding((2 * densite).toInt(), 0, 0, 0)
                                setTextColor(Color.parseColor("#757575"))
                            })
                        }

                        val lettre = TextView(activity).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                            gravity = Gravity.CENTER
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#212121"))
                        }
                        cadre.addView(lettre)

                        cadre.isClickable = true
                        cadre.setOnClickListener {
                            session?.selectionner(r, c)
                            rafraichir()
                        }

                        fondsCase[r * grille.width + c] = fond
                        lettresCase[r * grille.width + c] = lettre
                    }

                    ligne.addView(cadre)
                }
                conteneurGrille.addView(ligne)
            }
        }

        private fun construireDefinitions(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurHorizontal.removeAllViews()
            conteneurVertical.removeAllViews()
            lignesDefinition.clear()

            listOf(true to conteneurHorizontal, false to conteneurVertical)
                .forEach { (horizontal, conteneur) ->
                    grille.definitions(horizontal).forEach { index ->
                        val mot = grille.words[index]
                        val vue = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(4) }
                            text = "${grille.numeros[index]}. ${mot.clue} " +
                                "(${mot.length} lettres)"
                            textSize = 15f
                            setLineSpacing(0f, 1.15f)
                            // Toucher une définition sélectionne son mot :
                            // c'est une cible tactile, pas une ligne de texte,
                            // et elle tenait dans 17 dp de haut.
                            minHeight = dp(HAUTEUR_TOUCHE_DP)
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(dp(4), dp(4), dp(4), dp(4))
                            isClickable = true
                            setOnClickListener {
                                session?.selectionnerMot(index)
                                rafraichir()
                            }
                        }
                        lignesDefinition[index] = vue
                        conteneur.addView(vue)
                    }
                }
        }

        /**
         * Appelé après chaque touche du pavé : rafraîchit, puis dit ce qui vient
         * d'être trouvé.
         *
         * Le message n'apparaît qu'au moment où un mot devient juste, et il
         * rappelle la forme du dictionnaire et le sens : un mémo de vocabulaire,
         * puisque c'est ce qu'apprend le jeu.
         */
        private fun apresSaisie() {
            val partie = session ?: return
            val grille = partie.grid

            val nouveaux = grille.words.indices.filter {
                it !in resolus && partie.motJuste(it)
            }
            resolus.addAll(nouveaux)
            encarter(nouveaux)
            if (nouveaux.isNotEmpty()) {
                view?.let { com.example.kreyolkeyboard.carnet.Sensations.jouer(it, com.example.kreyolkeyboard.carnet.Sensations.Geste.MOT_TROUVE) }
            }
            // Un mot achevé rend la main au suivant : sans cela le pavé continue
            // d'écrire dans un mot déjà juste, et le joueur doit viser une case
            // pour repartir.
            if (partie.motSelectionne in resolus && !partie.termine()) {
                avancerAuMotSuivant(partie)
            }
            rafraichir()

            when {
                partie.termine() -> {
                    tvRetour.text = "🎉 Grille terminée : ${grille.words.size} mots sur " +
                        "${grille.words.size} !"
                    tvRetour.setTextColor(couleurJuste)
                    tvRetour.visibility = View.VISIBLE
                    // Trois secousses et aucun son : la pochette qui suit a
                    // les siens (voir [Sensations.Geste.GRILLE_FINIE]).
                    view?.let { v ->
                        for (t in listOf(0L, 85L, 170L)) {
                            com.example.kreyolkeyboard.carnet.Sensations.jouer(v, com.example.kreyolkeyboard.carnet.Sensations.Geste.GRILLE_FINIE, delai = t)
                        }
                    }
                    ouvrirPochette()
                }
                nouveaux.isNotEmpty() -> {
                    val mot = grille.words[nouveaux.first()]
                    tvRetour.text = "✅ ${mot.canonical} : ${mot.clue}"
                    tvRetour.setTextColor(couleurJuste)
                    tvRetour.visibility = View.VISIBLE
                }
                else -> {
                    val choisi = partie.motSelectionne
                    if (choisi >= 0 && partie.motRempli(choisi) && !partie.motJuste(choisi)) {
                        tvRetour.text = "❌ Ce n'est pas le mot attendu : effacez et " +
                            "reprenez."
                        tvRetour.setTextColor(couleurFausse)
                        tvRetour.visibility = View.VISIBLE
                    } else {
                        tvRetour.visibility = View.INVISIBLE
                    }
                }
            }
        }

        /**
         * Verse au carnet les mots qui viennent d'être écrits.
         *
         * Mokwaré est le seul jeu où le joueur **écrit** le mot lui-même, à
         * partir de sa seule définition : la carte s'y mérite plus qu'ailleurs.
         * Elle se prend sur la forme canonique — la grille, elle, est tout en
         * capitales, et ni les accents ni la casse du dictionnaire n'y
         * survivent.
         *
         * Une grille révélée ne verse rien : `reveler()` remplit les cases sans
         * que personne les ait trouvées.
         */
        private fun encarter(nouveaux: List<Int>) {
            if (nouveaux.isEmpty() || solutionAffichee) return
            val ctx = context ?: return
            val grille = session?.grid ?: return
            nouveaux.forEach { emplacement ->
                val forme = grille.words[emplacement].canonical
                if (Carnet.ajouter(ctx, forme, JeuCarte.MOKWARE)) {
                    cartesNeuves.add(emplacement)
                }
            }
        }

        /** La pochette, une fois la grille entièrement trouvée. */
        private fun ouvrirPochette() {
            val partie = session ?: return
            val grille = partie.grid
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MOKWARE,
                formes = resolus.sorted().map { grille.words[it].canonical },
                neuves = cartesNeuves.mapTo(HashSet()) { grille.words[it].canonical },
                encoreValide = { session === partie },
                surVue = { pochette = it }
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        /**
         * Passe au premier mot encore faux, dans l'ordre des numéros. Le tour
         * est circulaire : après le dernier on revient au début, parce que les
         * mots trouvés ne le sont pas dans l'ordre de la grille.
         */
        private fun avancerAuMotSuivant(partie: CrosswordSession) {
            val grille = partie.grid
            val ordre = grille.words.indices.sortedWith(
                compareBy({ grille.numeros[it] }, { !grille.words[it].across })
            )
            val depuis = ordre.indexOf(partie.motSelectionne)
            for (pas in 1..ordre.size) {
                val candidat = ordre[(depuis + pas) % ordre.size]
                if (!partie.motJuste(candidat)) {
                    partie.selectionnerMot(candidat)
                    return
                }
            }
        }

        private fun montrerLaSolution() {
            val partie = session ?: return
            partie.reveler()
            solutionAffichee = true
            resolus.addAll(partie.grid.words.indices)
            rafraichir()
            tvRetour.text = "💡 Solution affichée, cette grille ne compte pas."
            tvRetour.setTextColor(Color.parseColor("#757575"))
            tvRetour.visibility = View.VISIBLE
        }

        /** Repeint la grille, la définition courante et les listes. */
        private fun rafraichir() {
            val partie = session ?: return
            val grille = partie.grid

            val choisi = partie.motSelectionne
            val mot = grille.words.getOrNull(choisi)

            for (r in 0 until grille.height) {
                for (c in 0 until grille.width) {
                    val cle = r * grille.width + c
                    val fond = fondsCase[cle] ?: continue
                    val vue = lettresCase[cle] ?: continue

                    val lettre = partie.lettreAt(r, c)
                    vue.text = lettre?.toString() ?: ""

                    val dansLeMot = mot != null && mot.indexOf(r, c) >= 0
                    val caseCourante = dansLeMot &&
                        mot!!.indexOf(r, c) == partie.caseSelectionnee
                    // Une faute ne se montre qu'une fois le mot rempli : le
                    // signaler à la frappe reviendrait à dicter la réponse
                    // lettre par lettre.
                    val revelee = grille.motsSur(r, c).any { partie.motRempli(it) }
                    val fausse = revelee && partie.caseFausse(r, c)
                    val juste = grille.motsSur(r, c).any {
                        partie.motRempli(it) && partie.motJuste(it)
                    }

                    // Un mot trouvé reste vert de bout en bout, curseur compris :
                    // laisser la dernière case en bleu donnait un mot vert à
                    // une case près, qu'on lit comme une faute.
                    fond.setColor(
                        when {
                            fausse -> fondFaux
                            juste && caseCourante -> fondJusteChoisi
                            juste -> fondJuste
                            caseCourante -> fondCaseChoisie
                            dansLeMot -> fondMotChoisi
                            else -> fondCase
                        }
                    )
                    vue.setTextColor(
                        if (fausse) couleurFausse else Color.parseColor("#212121")
                    )
                }
            }

            if (mot != null) {
                tvNumero.text = "${grille.numeros[choisi]} " +
                    if (mot.across) "➡️" else "⬇️"
                tvDefinition.text = "${mot.clue}  ·  ${mot.length} lettres"
            }

            lignesDefinition.forEach { (index, vue) ->
                val trouve = index in resolus
                vue.setTextColor(
                    when {
                        trouve -> Color.parseColor("#9E9E9E")
                        index == choisi -> couleurNeutre
                        else -> Color.parseColor("#333333")
                    }
                )
                vue.setTypeface(null, if (index == choisi) Typeface.BOLD else Typeface.NORMAL)
            }

            tvProgres.text = "${partie.motsJustes()} / ${grille.words.size} mots"
        }

        override fun onDestroyView() {
            super.onDestroyView()
            enleverPochette()
            fondsCase.clear()
            lettresCase.clear()
            lignesDefinition.clear()
            rootView = null
        }
    }

    /**
     * Onglet « Jé » : le choix des jeux, puis le jeu choisi.
     *
     * Ce fragment ne joue à rien lui-même. Il montre une carte par jeu et, au
     * tap, installe le fragment du jeu dans son propre conteneur. Aucun pager
     * imbriqué : les jeux comportent des grilles qui se manipulent au doigt
     * (le glissé des Mots Mêlés, notamment), et un second ViewPager leur aurait
     * disputé chaque geste horizontal.
     *
     * Le retour au choix passe par [androidx.activity.OnBackPressedCallback]
     * plutôt que par l'override d'`onBackPressed` de l'activité : le rappel
     * n'est actif que pendant qu'un jeu est ouvert, si bien que le bouton
     * Retour continue de quitter l'application partout ailleurs, sans que
     * l'activité ait à savoir ce que ses onglets contiennent.
     */
    class GamesFragment : Fragment() {

        private var rootView: LinearLayout? = null
        private var conteneurJeu: FrameLayout? = null
        private var barreRetour: LinearLayout? = null
        private var grilleChoix: View? = null

        private var tvCarnetTotal: TextView? = null
        private var tvCarnetRevision: TextView? = null
        private var tvCarnetDetail: TextView? = null

        private val retourAuChoix = object : androidx.activity.OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = fermerLeJeu()
        }

        private data class Jeu(
            val emoji: String,
            val nom: String,
            val resume: String,
            val couleur: String,
            val fabrique: () -> Fragment
        )

        private val jeux = listOf(
            // La révision en tête : c'est la seule carte qui ait quelque chose
            // à faire aujourd'hui plutôt qu'à n'importe quel moment. Le
            // septième jeu annoncé étant arrivé, la cale de la rangée impaire
            // ressert : sept cartes laissent la dernière rangée à moitié vide.
            Jeu("📚", "Sonjé", "Révisez vos cartes à intervalle régulier",
                "#5E35B1") { BoiteFragment() },
            Jeu("🎲", "Mots Mêlés", "Retrouvez les mots cachés dans la grille",
                "#9C27B0") { WordSearchFragment() },
            Jeu("🔤", "Mots Mélangés", "Remettez les lettres dans l'ordre",
                "#1976D2") { WordScrambleFragment() },
            Jeu("🟩", "Mo an Karénaj", "Devinez le mot de 5 lettres en 6 essais",
                "#4CAF50") { MoKarenajFragment() },
            Jeu("📝", "Fraz a twou", "Complétez la phrase à laquelle il manque un mot",
                "#FF8C00") { ClozeFragment() },
            Jeu("🧩", "Mokwaré", "Écrivez les mots dans la grille, d'après leur sens",
                "#C2185B") { CrosswordFragment() },
            Jeu("🔡", "Mo an plas", "Casez les mots donnés dans la grille vide",
                "#00796B") { ChasseCroiseFragment() }
        )

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }

            barreRetour = construireBarreRetour(activity).also {
                it.visibility = View.GONE
                colonne.addView(it)
            }

            grilleChoix = construireGrilleChoix(activity).also { colonne.addView(it) }

            conteneurJeu = FrameLayout(activity).apply {
                id = R.id.conteneur_jeu
                visibility = View.GONE
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }
            colonne.addView(conteneurJeu)

            requireActivity().onBackPressedDispatcher
                .addCallback(viewLifecycleOwner, retourAuChoix)

            prechargerLesGloses(activity)

            rootView = colonne
            // Après une rotation, on rouvre le jeu qui était ouvert, et le
            // même : le système l'a restauré dans son cadre, avec sa partie.
            activity.jeuOuvert.takeIf { it in jeux.indices }?.let { i ->
                val restaure = childFragmentManager.findFragmentById(R.id.conteneur_jeu)
                if (restaure != null) ouvrirLeJeu(jeux[i], restaure) else ouvrirLeJeu(jeux[i])
            }
            return colonne
        }

        /**
         * Charge la table de gloses et les phrases du carnet, en fond, dès que
         * l'onglet s'ouvre.
         *
         * Depuis la 21.0.0 tout mot gagné passe par `Carnet.ajouter`, qui
         * refuse ce qui n'a pas de glose : la table est donc sur le chemin
         * d'une bonne réponse dans les cinq jeux. Mokwaré est le cas qui
         * l'impose — c'est le seul jeu qui ne consultait jamais les gloses, et
         * sans ce préchargement le premier mot trouvé ferait analyser 1,2 Mo de
         * JSON sur le fil principal, au moment précis où la grille s'anime.
         *
         * Les deux chargements sont idempotents et synchronisés : l'appeler à
         * chaque ouverture de l'onglet ne coûte rien après la première fois.
         */
        private fun prechargerLesGloses(activity: SettingsActivity) {
            val ctx = activity.applicationContext
            Thread {
                TranslationDictionary.charger(ctx)
                TranslationDictionary.chargerExemples(ctx)
            }.start()
        }

        private fun construireBarreRetour(activity: SettingsActivity) =
            LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.WHITE)
                setPadding(16, 12, 16, 12)
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                addView(TextView(activity).apply {
                    text = "‹  Tous les jeux"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#1976D2"))
                })
                setOnClickListener { fermerLeJeu() }
            }

        private fun construireGrilleChoix(activity: SettingsActivity): View {
            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 24, 20, 24)
            }

            colonne.addView(TextView(activity).apply {
                text = "Jé"
                textSize = 24f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setPadding(enDp(2), 0, enDp(2), enDp(2))
            })
            // Deux lignes de présentation sont devenues une : les vignettes
            // disent de quoi chaque jeu a l'air, et ce qu'elles ne disent pas
            // est sur la fiche, à une touche du ⓘ.
            colonne.addView(TextView(activity).apply {
                text = "Chaque partie gagnée donne une carte."
                textSize = 14f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setLineSpacing(0f, 1.25f)
                setPadding(enDp(2), 0, enDp(2), enDp(14))
            })

            colonne.addView(banniereCarnet(activity))
            // Le calendrier de Chanté Nwèl, du 1er décembre au 6 janvier :
            // idée 33 de `IDEES-A-EXPLORER.md`. Sous la bannière du carnet
            // plutôt que dans le carnet, et pour une raison mécanique : le
            // carnet s'ouvre en dialogue, donc une pochette lancée depuis
            // l'intérieur s'accrocherait au contenu de l'activité, c'est-à-dire
            // **derrière** lui. Ici, l'onglet est le contenu de l'activité et
            // la pochette d'une case s'ouvre comme celle d'une partie.
            banniereNwel(activity)?.let { colonne.addView(it) }

            // Deux cartes par ligne : une carte pleine largeur pour chacun
            // aurait poussé les derniers jeux hors de l'écran, là où on ne les
            // découvre plus. Une ligne incomplète (le nombre de jeux est
            // impair) reçoit une cale de même poids, faute de quoi sa carte
            // s'étirerait sur toute la largeur. Quatre par ligne sur une
            // tablette couchée : les sept jeux y tiennent alors sur un écran,
            // au lieu de cartes de 50 cm de large qu'il fallait faire défiler.
            colonne.addView(Matiere.surtitre(activity, "Les sept jeux").apply {
                (layoutParams as? LinearLayout.LayoutParams)?.topMargin = enDp(16)
            })

            val parLigne = if (DeuxColonnes.actives(activity)) 4 else 2
            jeux.chunked(parLigne).forEach { paire ->
                colonne.addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = enDp(12) }
                    paire.forEachIndexed { rang, jeu ->
                        addView(carteJeu(activity, jeu, marginDroite = rang < parLigne - 1))
                    }
                    repeat(parLigne - paire.size) {
                        addView(View(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                            )
                        })
                    }
                })
            }

            // La bannière ajoute une ligne au-dessus des cartes : sans
            // défilement, la dernière rangée de jeux tombe sous le bord sur un
            // écran court, et rien ne le signalerait. Le poids fait prendre à
            // la vue la hauteur restante et jamais plus, sinon les cartes se
            // centrent au lieu de commencer en haut.
            return ScrollView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
                addView(colonne)
            }
        }

        /**
         * La bannière du carnet, au-dessus des cinq jeux.
         *
         * Le carnet est ce qui relie les cinq parties entre elles, et la seule
         * chose qui reste quand la partie est finie : il est donc en tête,
         * pleine largeur, au-dessus des jeux plutôt qu'à côté d'eux. Le mettre
         * au fond d'un jeu obligerait à en avoir fini une partie pour le
         * découvrir.
         *
         * Elle n'affiche que ce qui se lit **sans toucher aux actifs** : le
         * total et les jeux représentés sortent des préférences. Les raretés
         * demanderaient le balayage de `creole_dict.json`, qui n'a rien à faire
         * sur le fil principal à l'ouverture d'un onglet — elles sont dans le
         * carnet lui-même, à une touche d'ici.
         */
        /**
         * « ✨ Chanté Nwèl · 19 cases à ouvrir », ou rien hors saison.
         *
         * C'est le seul endroit qui parle du calendrier : pas de
         * notification, pas de pastille sur l'icône, pas de compte de jours
         * de suite. Une case oubliée attend jusqu'au 6 janvier, donc rien
         * n'a besoin de rappeler quoi que ce soit.
         */
        private fun banniereNwel(activity: SettingsActivity): View? {
            val texte = com.example.kreyolkeyboard.carnet.ChanteNwel.bandeau(activity)
                ?: return null
            val d = resources.displayMetrics.density
            fun dp(v: Float) = (v * d).toInt()
            return TextView(activity).apply {
                text = texte
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(0xFFFFE9A8.toInt())
                setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(18f) }
                background = GradientDrawable().apply {
                    cornerRadius = 16f * d
                    setColor(0xFF1C3D2B.toInt())
                }
                isClickable = true
                setOnClickListener {
                    val hote = activity.findViewById<ViewGroup>(android.R.id.content)
                        ?: return@setOnClickListener
                    com.example.kreyolkeyboard.carnet.ChanteNwel.montrer(
                        this@GamesFragment, hote,
                        !com.example.kreyolkeyboard.carnet.Pochette.animationsReduites(activity),
                        surNouvelle = { text = com.example.kreyolkeyboard.carnet.ChanteNwel.bandeau(activity) ?: text }
                    )
                }
            }
        }

        private fun banniereCarnet(activity: SettingsActivity): View {
            val d = resources.displayMetrics.density
            fun dp(v: Float) = (v * d).toInt()
            val accent = Carnet.COULEUR

            return LinearLayout(activity).apply {
                tag = "visite_sanble"
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(18f) }
                background = GradientDrawable().apply {
                    cornerRadius = 16f * d
                    setColor(accent)
                }

                addView(TextView(activity).apply {
                    text = "📔"
                    textSize = 34f
                    setPadding(0, 0, dp(14f), 0)
                })

                addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                    addView(TextView(activity).apply {
                        text = "Sanblé"
                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                    })
                    tvCarnetTotal = TextView(activity).apply {
                        textSize = 13f
                        setTextColor(0xFFE8E0FF.toInt())
                        setLineSpacing(0f, 1.2f)
                    }
                    addView(tvCarnetTotal)
                    // Ce qui est dû aujourd'hui, sous le total. Se lit dans les
                    // préférences comme le reste de la bannière : la règle
                    // tient, rien ici ne touche aux actifs.
                    tvCarnetRevision = TextView(activity).apply {
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setPadding(0, dp(4f), 0, 0)
                    }
                    addView(tvCarnetRevision)
                    tvCarnetDetail = TextView(activity).apply {
                        textSize = 13f
                        setPadding(0, dp(4f), 0, 0)
                    }
                    addView(tvCarnetDetail)
                })

                addView(TextView(activity).apply {
                    text = "Ouvrir  ›"
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(accent)
                    setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
                    background = GradientDrawable().apply {
                        cornerRadius = 20f * d
                        setColor(Color.WHITE)
                    }
                })

                isClickable = true
                setOnClickListener {
                    CarnetFragment().show(parentFragmentManager, "carnet")
                }
                majBanniereCarnet()
            }
        }

        /**
         * Remet la bannière à jour.
         *
         * Appelée à la construction et à chaque retour sur le menu : une partie
         * qui vient de se finir a presque toujours changé le total, et une
         * bannière figée ferait mentir la seule chose qu'elle affiche.
         */
        private fun majBanniereCarnet() {
            val ctx = context ?: return
            val total = Carnet.taille(ctx)
            tvCarnetTotal?.text = when (total) {
                0 -> "Les mots que vous gagnez deviennent des cartes."
                1 -> "1 carte collectée"
                else -> "$total cartes collectées"
            }
            // Le décompte est celui de la file, donc plafonné : la bannière
            // annonce ce que la prochaine session contient, jamais l'arriéré.
            // Promettre « 213 cartes à revoir » est la façon de n'en faire
            // réviser aucune.
            val dues = Carnet.aRevoir(ctx)
            tvCarnetRevision?.apply {
                if (dues == 0) {
                    visibility = View.GONE
                } else {
                    visibility = View.VISIBLE
                    text = if (dues == 1) "🔁  1 carte à revoir aujourd'hui"
                    else "🔁  $dues cartes à revoir aujourd'hui"
                    setTextColor(Color.WHITE)
                }
            }
            val jeux = Carnet.jeuxRepresentes(ctx)
            tvCarnetDetail?.apply {
                if (jeux.isEmpty()) {
                    text = "Les six jeux y versent."
                    setTextColor(0xFFCFC2F0.toInt())
                } else {
                    // Les emojis des jeux qui ont déjà donné une carte : la
                    // collection se lit d'un coup d'œil comme une carte de
                    // progression, sans compter ni classer.
                    text = jeux.joinToString(" ") { it.emoji } +
                        "   ${jeux.size}/${JeuCarte.JEUX.size} jeux"
                    setTextColor(0xFFE8E0FF.toInt())
                }
            }
        }

        override fun onResume() {
            super.onResume()
            majBanniereCarnet()
            // Un jeu demandé depuis l'accueil (« Rejouer », « Réviser maintenant »)
            val activite = activity as? SettingsActivity ?: return
            activite.jeuDemande?.let { nom ->
                val revision = activite.revisionDemandee
                activite.jeuDemande = null
                activite.revisionDemandee = false
                jeux.firstOrNull { it.nom == nom }?.let { jeu ->
                    if (revision && nom == JEU_SONJE) ouvrirLeJeu(jeu, BoiteFragment.pourRevision())
                    else ouvrirLeJeu(jeu)
                }
            }
        }

        /**
         * Une tuile du hub : la vignette peinte du jeu, son nom sur la plaque
         * de kraft, et le ⓘ de sa fiche dans le coin (27.9.0, porté de
         * LuxKeyb 74.3.0).
         *
         * La tuile perd son résumé : l'image dit ce que le jeu demande, et le
         * texte complet reste à une touche, sur la fiche. Un jeu sans scène
         * garde l'ancienne carte blanche.
         */
        private fun carteJeu(activity: SettingsActivity, jeu: Jeu, marginDroite: Boolean): View {
            val d = resources.displayMetrics.density
            val scene = VignetteJeu.scenePour(jeu.nom)
                ?: return carteJeuSansVignette(activity, jeu, marginDroite)
            val fiche = com.example.kreyolkeyboard.carnet.JeuCarte.JEUX
                .firstOrNull {
                    it.nom == jeu.nom && it in com.example.kreyolkeyboard.carnet.FicheJeu.JEUX
                }

            return FrameLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (marginDroite) rightMargin = (12 * d).toInt() }
                addView(
                    VignetteJeu(activity, jeu.nom, scene, Color.parseColor(jeu.couleur)),
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                    )
                )
                // Le ⓘ de la fiche, dans le coin de la plaque : il doit rester
                // touchable sans que le doigt ouvre le jeu.
                fiche?.let { carte ->
                    addView(TextView(activity).apply {
                        text = "ⓘ"
                        textSize = 17f
                        setTextColor(Color.WHITE)
                        gravity = Gravity.CENTER
                        contentDescription = activity.getString(R.string.jeu_fiche_titre)
                        setPadding((12 * d).toInt(), (8 * d).toInt(), (12 * d).toInt(), (8 * d).toInt())
                        setOnClickListener {
                            com.example.kreyolkeyboard.carnet.FicheJeu.montrer(
                                activity, carte, jeu.resume
                            )
                        }
                    }, FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM or Gravity.END
                    ))
                }
                isClickable = true
                setOnClickListener { ouvrirLeJeu(jeu) }
            }
        }

        /** L'ancienne carte blanche, pour un jeu qui n'aurait pas de vignette. */
        private fun carteJeuSansVignette(
            activity: SettingsActivity,
            jeu: Jeu,
            marginDroite: Boolean
        ): View =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(16, 24, 16, 24)
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 16f * resources.displayMetrics.density
                    setStroke(
                        (1.5f * resources.displayMetrics.density).toInt(),
                        activity.avecOpacite(jeu.couleur, 0x55)
                    )
                }
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (marginDroite) rightMargin = 16 }

                addView(TextView(activity).apply {
                    text = jeu.emoji
                    textSize = 40f
                    gravity = Gravity.CENTER
                })
                addView(TextView(activity).apply {
                    text = jeu.nom
                    textSize = 17f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor(jeu.couleur))
                    setPadding(0, 8, 0, 4)
                })
                addView(TextView(activity).apply {
                    text = jeu.resume
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor("#777777"))
                    setLineSpacing(0f, 1.2f)
                })

                // « Ce qu'on y gagne › » : la fiche du jeu, pour les trois
                // dont les mots sont livrés et non tirés (idées 29 et 30).
                // Une ligne à part plutôt qu'un appui long : un geste que
                // personne ne devine n'ouvre rien.
                com.example.kreyolkeyboard.carnet.JeuCarte.JEUX
                    .firstOrNull { it.nom == jeu.nom && it in com.example.kreyolkeyboard.carnet.FicheJeu.JEUX }
                    ?.let { carte ->
                        addView(TextView(activity).apply {
                            text = activity.getString(R.string.jeu_fiche_titre) + " ›"
                            textSize = 12f
                            gravity = Gravity.CENTER
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor(jeu.couleur))
                            setPadding(0, 10, 0, 0)
                            isClickable = true
                            setOnClickListener {
                                com.example.kreyolkeyboard.carnet.FicheJeu.montrer(activity, carte, jeu.resume)
                            }
                        })
                    }

                isClickable = true
                setOnClickListener { ouvrirLeJeu(jeu) }
            }

        private fun enDp(valeur: Int): Int =
            (valeur * resources.displayMetrics.density).toInt()

        private fun ouvrirLeJeu(jeu: Jeu, fragment: Fragment = jeu.fabrique()) {
            val conteneur = conteneurJeu ?: return
            // Sonjé a sa propre carte sur l'accueil : seul un jeu devient
            // « votre dernier jeu »
            if (jeu.nom != JEU_SONJE) (activity as? SettingsActivity)?.retenirDernierJeu(jeu.emoji, jeu.nom)
            (activity as? SettingsActivity)?.jeuOuvert = jeux.indexOf(jeu)
            if (!fragment.isAdded) {
                childFragmentManager.beginTransaction().apply {
                    // Un seul jeu à la fois dans le cadre.
                    childFragmentManager.fragments.forEach { remove(it) }
                    add(conteneur.id, fragment)
                }.commit()
            }
            grilleChoix?.visibility = View.GONE
            conteneur.visibility = View.VISIBLE
            barreRetour?.visibility = View.VISIBLE
            // Le bandeau et la barre des destinations s'effacent : on sort par
            // « Retour aux jeux » ou par le retour d'Android (27.5.0).
            (activity as? SettingsActivity)?.pleinEcranJeu(true)
            retourAuChoix.isEnabled = true
        }

        private fun fermerLeJeu() {
            val conteneur = conteneurJeu ?: return
            (activity as? SettingsActivity)?.jeuOuvert = -1
            childFragmentManager.findFragmentById(conteneur.id)?.let {
                childFragmentManager.beginTransaction().remove(it).commit()
            }
            conteneur.visibility = View.GONE
            barreRetour?.visibility = View.GONE
            grilleChoix?.visibility = View.VISIBLE
            (activity as? SettingsActivity)?.pleinEcranJeu(false)
            retourAuChoix.isEnabled = false
        }

        override fun onDestroyView() {
            super.onDestroyView()
            rootView = null
            conteneurJeu = null
            barreRetour = null
            grilleChoix = null
        }
    }

    class ChasseCroiseFragment : Fragment() {

        private var rootView: ScrollView? = null

        // Les confettis de fin de grille sont posés dans le cadre de contenu de
        // l'activité (android.R.id.content), au-dessus de tout : ils ne
        // défilent pas et ne décalent rien. Suivi ici pour être retirés.
        private var confetti: ConfettiView? = null

        /** La pochette de fin de grille, posée au même endroit. */
        private var pochette: View? = null

        private lateinit var tvProgres: TextView
        private lateinit var tvRetour: TextView
        private lateinit var conteneurGrille: LinearLayout
        private lateinit var conteneurMots: LinearLayout
        private lateinit var titreGagnes: TextView
        private lateinit var boutonCarnet: TextView
        private lateinit var conteneurGagnes: LinearLayout
        private lateinit var ligneDifficulte: LinearLayout

        /**
         * Ce qui doit survivre à une rotation : la grille, ses mots posés et
         * gagnés, le décompte des retraits (v23.0.0, repris de LuxKeyb 34.1.0).
         * Même raison que pour Mokwaré, voir [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var session: ChasseCroiseSession? = null
            var difficulte = CrosswordDifficulty.NORMALE
            val resolus = mutableSetOf<Int>()
            val cartesNeuves = mutableSetOf<Int>()
            var retraits = 0
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var session: ChasseCroiseSession?
            get() = memoire.session
            set(valeur) { memoire.session = valeur }
        private var difficulte: CrosswordDifficulty
            get() = memoire.difficulte
            set(valeur) { memoire.difficulte = valeur }

        private val fondsCase = mutableMapOf<Int, GradientDrawable>()
        private val lettresCase = mutableMapOf<Int, TextView>()
        private val chipsParMot = mutableMapOf<Int, TextView>()

        /** Mots déjà verrouillés, pour ne récompenser qu'une fois. */
        private val resolus get() = memoire.resolus

        /**
         * Lignes de « Ce que vous avez gagné » déjà portées à l'écran : sert à
         * n'animer l'entrée que des nouvelles, la liste étant reconstruite en
         * entier à chaque rafraîchissement.
         */
        private val gagnesAffiches = mutableSetOf<Int>()

        /**
         * Nombre de mots repris de la grille dans la partie en cours. Un mot
         * gagné ne se reprend plus, donc ceci ne compte que les tâtonnements —
         * c'est la note de fin de grille.
         */
        private var retraits: Int
            get() = memoire.retraits
            set(valeur) { memoire.retraits = valeur }

        /**
         * Emplacements dont le mot est entré au carnet pour la première fois
         * — jamais rencontré dans aucune partie précédente. C'est ce qui
         * distingue « nouveau » de « revu » dans la liste des sens gagnés, et
         * c'est le seul frisson que la collection ait à offrir.
         */
        private val cartesNeuves get() = memoire.cartesNeuves

        private val couleurNeutre = Color.parseColor("#00796B")
        private val couleurJuste = Color.parseColor("#4CAF50")
        private val couleurFausse = Color.parseColor("#E53935")
        private val couleurInerte = Color.parseColor("#BDBDBD")
        private val fondCase = Color.WHITE
        private val fondPose = Color.parseColor("#E0F2F1")
        private val fondPossible = Color.parseColor("#B2DFDB")
        private val fondJuste = Color.parseColor("#C8E6C9")
        private val fondFaux = Color.parseColor("#FFCDD2")

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Matiere.couleur(Matiere.FOND))

                val colonne = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(24, 10, 24, 16)

                    val entete = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 8 }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL

                        addView(TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            text = "🔡 Mo an plas"
                            textSize = 18f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                        })

                        tvProgres = TextView(activity).apply {
                            textSize = 14f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#333333"))
                        }
                        addView(tvProgres)
                    }
                    addView(entete)

                    ligneDifficulte = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 10 }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                    }
                    CrosswordDifficulty.values().forEach { niveau ->
                        ligneDifficulte.addView(Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            ).apply { setMargins(4, 0, 4, 0) }
                            text = niveau.label
                            textSize = 12f
                            isAllCaps = false
                            minHeight = 0
                            minimumHeight = 0
                            setPadding(0, 14, 0, 14)
                            setTextColor(Color.WHITE)
                            tag = niveau
                            setOnClickListener {
                                difficulte = niveau
                                nouvelleGrille()
                            }
                        })
                    }
                    addView(ligneDifficulte)

                    // La ligne de récompense, au-dessus de la grille : c'est ce
                    // que le joueur gagne, et c'est la seule chose que ce jeu
                    // enseigne. Elle garde sa place même vide, sinon la grille
                    // saute d'un cran à chaque mot verrouillé et le doigt tombe
                    // à côté de la case visée.
                    //
                    // Hauteur figée à deux lignes — minLines ET maxLines — pour
                    // que la carte ne change jamais la mise en page, quel que
                    // soit le message : « 🔥 3 mots d'un coup ! » tient sur une
                    // ligne, les formes sur la seconde, et une glose trop
                    // longue est tronquée plutôt que de pousser la grille (sans
                    // quoi c'est l'appui suivant qui paie le décalage et tombe
                    // sur la mauvaise case). Le texte complet des sens gagnés
                    // reste lisible dans « Ce que vous avez gagné ».
                    tvRetour = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 10 }
                        textSize = 15f
                        gravity = Gravity.CENTER
                        setTypeface(null, Typeface.BOLD)
                        setLineSpacing(0f, 1.2f)
                        setPadding(16, 14, 16, 14)
                        minLines = 2
                        maxLines = 2
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        background = GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.WHITE)
                        }
                        visibility = View.INVISIBLE
                        text = " "
                    }
                    addView(tvRetour)

                    // Un LinearLayout et non une GridView : celle-ci vole le
                    // geste de défilement vertical à la ScrollView parente,
                    // même en lecture seule (même piège que Mokwaré).
                    conteneurGrille = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = 14 }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(conteneurGrille)

                    conteneurMots = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 14 }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(conteneurMots)

                    // Les sens gagnés, qui s'accumulent au lieu de passer.
                    //
                    // Le bandeau du haut annonce, il ne conserve pas : plusieurs
                    // mots se verrouillent souvent d'un coup, et « Grille
                    // terminée » recouvrait le dernier lot. Mesuré sur les 284
                    // grilles livrées, vingt ordres de pose chacune : 58,8 % des
                    // mots ne montraient jamais leur traduction. Or c'est la
                    // seule chose que ce jeu enseigne, donc la récompense doit
                    // rester lisible après coup. La liste grandit vers le bas,
                    // sous les pastilles : elle ne déplace ni la grille ni les
                    // mots à poser, dont les appuis suivants dépendent.
                    //
                    // La ligne porte aussi l'entrée du carnet, et c'est
                    // délibérément là : le bouton dit « cette liste a une
                    // maison permanente » à l'endroit exact où la liste vit.
                    // Il reste visible même quand rien n'a encore été gagné,
                    // pour qu'un joueur qui revient retrouve sa collection
                    // sans avoir à finir une grille d'abord.
                    titreGagnes = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        )
                        text = "📖 Ce que vous avez gagné"
                        textSize = 15f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(couleurNeutre)
                        visibility = View.INVISIBLE
                    }

                    boutonCarnet = TextView(activity).apply {
                        text = "📔 Carnet"
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                        setPadding(20, 10, 20, 10)
                        background = GradientDrawable().apply {
                            cornerRadius = 20f * resources.displayMetrics.density
                            setColor(couleurNeutre)
                        }
                        isClickable = true
                        setOnClickListener { ouvrirCarnet() }
                    }

                    addView(LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 8 }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(titreGagnes)
                        addView(boutonCarnet)
                    })

                    conteneurGagnes = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 14 }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(conteneurGagnes)

                    val ligneBoutons = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 16 }
                        orientation = LinearLayout.HORIZONTAL

                        addView(Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            ).apply { rightMargin = 8 }
                            text = "🔄 Nouvelle grille"
                            textSize = 13f
                            isAllCaps = false
                            setBackgroundColor(Color.parseColor("#00796B"))
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            setOnClickListener { nouvelleGrille() }
                        })
                        addView(Button(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            text = "💡 Solution"
                            textSize = 13f
                            isAllCaps = false
                            setBackgroundColor(couleurInerte)
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            setOnClickListener { montrerLaSolution() }
                        })
                    }
                    addView(ligneBoutons)

                    val carteRegles = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        background = GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.WHITE)
                        }

                        addView(TextView(activity).apply {
                            text = "📜 Règles du jeu"
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurNeutre)
                            setPadding(0, 0, 0, 12)
                        })
                        addView(TextView(activity).apply {
                            text = "Tous les mots vous sont donnés : il s'agit de " +
                                "trouver leur place. Touchez un mot de la liste, " +
                                "puis une case de la grille : les emplacements où " +
                                "il peut aller s'éclairent. Touchez un mot déjà " +
                                "posé pour le reprendre.\n\n" +
                                "Un mot qui contredirait une lettre déjà écrite ne " +
                                "se pose pas : c'est le crayon, pas une correction.\n\n" +
                                "Quand tous les croisements d'un mot sont posés, il " +
                                "se verrouille et vous donne son sens en français. " +
                                "C'est la récompense, et c'est pourquoi elle " +
                                "n'arrive qu'à ce moment-là. Un mot gagné passe au " +
                                "vert et ne se reprend plus ; son sens reste " +
                                "lisible sous la liste des mots.\n\n" +
                                "Aucune connaissance du kréyòl n'est " +
                                "nécessaire pour jouer : la déduction porte sur les " +
                                "longueurs et les croisements. La difficulté suit la " +
                                "taille de la grille et le nombre de mots qui " +
                                "partagent une même longueur."
                            textSize = 14f
                            setLineSpacing(0f, 1.2f)
                            setTextColor(Color.parseColor("#333333"))
                        })
                        addView(TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { topMargin = 16 }
                            text = "Traductions et vocabulaire :\n" +
                                ChasseCroiseData.attribution(activity)
                            textSize = 11f
                            setTextColor(Color.parseColor("#757575"))
                        })
                    }
                    addView(carteRegles)

                    // Tablette couchée : la grille à gauche, la liste des mots
                    // et les boutons à droite (v23.0.0, repris de LuxKeyb 34.1.0).
                    if (DeuxColonnes.actives(activity)) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(entete, ligneDifficulte),
                            aGauche = listOf(tvRetour, conteneurGrille)
                        )
                    }
                }

                addView(colonne)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded) {
                        val enCours = session
                        if (enCours == null) {
                            nouvelleGrille()
                        } else {
                            // Après une rotation : la même grille, redessinée
                            // pour cet écran. Les lignes gagnées ne s'animent
                            // pas une seconde fois.
                            gagnesAffiches.addAll(resolus)
                            surlignerDifficulte()
                            majBoutonCarnet()
                            construireGrille(activity, enCours.grid)
                            construireListe(activity, enCours)
                            rafraichir()
                        }
                    }
                }
            }

            return rootView!!
        }

        private fun nouvelleGrille() {
            val activity = requireActivity() as SettingsActivity
            val grille = ChasseCroiseData.newGrid(activity, difficulte)
            resolus.clear()
            gagnesAffiches.clear()
            cartesNeuves.clear()
            retraits = 0
            enleverConfettis()
            enleverPochette()
            surlignerDifficulte()
            majBoutonCarnet()
            titreGagnes.animate().cancel()
            titreGagnes.scaleX = 1f
            titreGagnes.scaleY = 1f
            tvRetour.animate().cancel()
            tvRetour.alpha = 1f
            tvRetour.translationY = 0f
            tvRetour.scaleX = 1f
            tvRetour.scaleY = 1f
            tvRetour.visibility = View.INVISIBLE

            if (grille == null) {
                session = null
                conteneurGrille.removeAllViews()
                conteneurMots.removeAllViews()
                conteneurGagnes.removeAllViews()
                titreGagnes.visibility = View.GONE
                tvProgres.text = ""
                annoncer(
                    "Aucune grille disponible : l'actif " +
                        "creole_chassecroise.json manque à l'application.",
                    couleurFausse
                )
                return
            }

            session = ChasseCroiseSession(grille) { it.shuffled() }
            construireGrille(activity, grille)
            construireListe(activity, session!!)
            rafraichir()
        }

        private fun surlignerDifficulte() {
            for (i in 0 until ligneDifficulte.childCount) {
                val bouton = ligneDifficulte.getChildAt(i) as Button
                bouton.setBackgroundColor(
                    if (bouton.tag == difficulte) couleurNeutre else couleurInerte
                )
            }
        }

        /**
         * Dessine la grille.
         *
         * Le côté d'une case se déduit de la largeur de l'écran et du nombre de
         * colonnes, borné aussi par une part de la hauteur : sans cette
         * troisième borne, une grille de onze lignes pousse la liste des mots
         * hors de l'écran — et sans la liste, ce jeu n'existe pas.
         */
        private fun construireGrille(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurGrille.removeAllViews()
            fondsCase.clear()
            lettresCase.clear()

            // Le balayage de verrouillage fait légèrement grossir une case
            // au-delà de sa ligne : sans cela elle serait rognée en haut et
            // en bas. Purement visuel, aucun effet sur la mise en page.
            conteneurGrille.clipChildren = false
            conteneurGrille.clipToPadding = false

            val densite = resources.displayMetrics.density
            val deuxColonnes = DeuxColonnes.actives(activity)
            val disponible = ((LargeurLecture.largeurEcran(activity) - (48 * 2)) *
                (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)).toInt()
            // En deux colonnes, la liste n'est plus sous la grille : elle
            // reprend la hauteur qu'elle occupait.
            val budgetHauteur = (resources.displayMetrics.heightPixels *
                (if (deuxColonnes) DeuxColonnes.PART_HAUTEUR else 0.38f)).toInt()
            val cote = minOf(
                disponible / grille.width,
                budgetHauteur / grille.height,
                (44 * densite).toInt()
            )

            for (r in 0 until grille.height) {
                val ligne = LinearLayout(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.HORIZONTAL
                }

                for (c in 0 until grille.width) {
                    val cadre = FrameLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(cote, cote).apply {
                            setMargins(1, 1, 1, 1)
                        }
                    }

                    if (grille.estCaseJouable(r, c)) {
                        val fond = GradientDrawable().apply {
                            cornerRadius = 3f * densite
                            setColor(fondCase)
                            setStroke((1f * densite).toInt(), Color.parseColor("#9E9E9E"))
                        }
                        cadre.background = fond

                        val lettre = TextView(activity).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                            gravity = Gravity.CENTER
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor("#212121"))
                        }
                        cadre.addView(lettre)

                        cadre.isClickable = true
                        cadre.setOnClickListener { toucherCase(r, c) }

                        fondsCase[r * grille.width + c] = fond
                        lettresCase[r * grille.width + c] = lettre
                    }

                    ligne.addView(cadre)
                }
                ligne.clipChildren = false
                ligne.clipToPadding = false
                conteneurGrille.addView(ligne)
            }
        }

        /**
         * La liste des mots, groupée par longueur et rangée par longueur
         * croissante — c'est ainsi qu'on joue : on cherche d'abord ce qui a la
         * bonne taille.
         *
         * Le retour à la ligne est calculé à la mesure du texte plutôt que sur
         * un nombre fixe de pastilles : « ASS » et « MËTTELPUNKT » n'occupent
         * pas la même largeur, et trois par ligne laisserait la moitié de
         * l'écran vide sur les mots courts.
         */
        private fun construireListe(activity: SettingsActivity, partie: ChasseCroiseSession) {
            conteneurMots.removeAllViews()
            chipsParMot.clear()

            val grille = partie.grid
            val densite = resources.displayMetrics.density
            // En deux colonnes, la liste n'a que la colonne de droite.
            val largeurDispo = ((LargeurLecture.largeurEcran(activity) - (48 * 2)) *
                (if (DeuxColonnes.actives(activity)) 1f - DeuxColonnes.PART_GRILLE else 1f)).toInt()
            val ecart = (8 * densite).toInt()

            partie.liste
                .groupBy { grille.words[it].length }
                .toSortedMap()
                .forEach { (longueur, mots) ->
                    conteneurMots.addView(TextView(activity).apply {
                        text = "$longueur lettres"
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#757575"))
                        setPadding(2, 4, 0, 6)
                    })

                    var ligne = ligneDeMots(activity)
                    var reste = largeurDispo
                    mots.forEach { index ->
                        val texte = grille.words[index].answer
                        val chip = chipMot(activity, texte, index)
                        val largeur =
                            (chip.paint.measureText(texte) + 40 * densite).toInt()
                        if (largeur > reste && ligne.childCount > 0) {
                            conteneurMots.addView(ligne)
                            ligne = ligneDeMots(activity)
                            reste = largeurDispo
                        }
                        ligne.addView(chip)
                        reste -= largeur + ecart
                        chipsParMot[index] = chip
                    }
                    if (ligne.childCount > 0) conteneurMots.addView(ligne)
                }
        }

        private fun ligneDeMots(activity: SettingsActivity) = LinearLayout(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
        }

        private fun chipMot(activity: SettingsActivity, texte: String, index: Int) =
            TextView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 8; bottomMargin = 8 }
                text = texte
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(22, 12, 22, 12)
                setTextColor(Color.parseColor("#212121"))
                background = GradientDrawable().apply {
                    cornerRadius = 8f * resources.displayMetrics.density
                    setColor(Color.WHITE)
                    setStroke(
                        (1f * resources.displayMetrics.density).toInt(),
                        Color.parseColor("#D0D0D0")
                    )
                }
                isClickable = true
                setOnClickListener {
                    val partie = session ?: return@setOnClickListener
                    if (partie.estPose(index)) return@setOnClickListener
                    partie.choisir(index)
                    tvRetour.visibility = View.INVISIBLE
                    rafraichir()
                }
            }

        /**
         * Une case touchée : on pose le mot choisi, ou on retire celui qui est
         * là.
         *
         * Une case peut appartenir à deux emplacements, l'horizontal et le
         * vertical. On prend le premier qui accepte le mot choisi — l'ambiguïté
         * est rare, parce qu'elle demande que les deux emplacements aient la
         * même longueur *et* acceptent le même mot, et le joueur la lève en
         * touchant une autre case du mot visé.
         *
         * Un mot gagné ne se retire plus : le geste est refusé et dit
         * pourquoi, plutôt que de ne rien faire — un appui sans effet se lit
         * comme une panne.
         */
        private fun toucherCase(r: Int, c: Int) {
            val partie = session ?: return
            val emplacements = partie.grid.motsSur(r, c)

            if (partie.motChoisi >= 0) {
                val cible = emplacements.firstOrNull {
                    partie.peutPoser(it, partie.motChoisi)
                }
                if (cible == null) {
                    annoncer("Ce mot ne peut pas se poser ici.", couleurFausse)
                    return
                }
                view?.let { com.example.kreyolkeyboard.carnet.Sensations.jouer(it, com.example.kreyolkeyboard.carnet.Sensations.Geste.LETTRE) }
                partie.poser(cible)
                apresCoup()
                return
            }

            val occupe = emplacements.firstOrNull { it in partie.occupes } ?: return
            if (partie.retirer(occupe)) {
                retraits++
                tvRetour.visibility = View.INVISIBLE
                rafraichir()
            } else {
                annoncer(
                    "🔒 ${partie.grid.words[occupe].canonical} est gagné : " +
                        "il reste en place.",
                    couleurNeutre
                )
            }
        }

        /**
         * Appelé après chaque pose : rafraîchit, puis dit ce qui vient d'être
         * gagné.
         *
         * La glose n'apparaît qu'ici, au verrouillage, et le mot est rappelé
         * sous sa forme canonique parce que la grille est tout en capitales.
         *
         * Le rappel s'arrête là. La forme canonique porte les accents que la
         * grille perd, et c'est tout ce qu'elle apprend : le kréyòl ne met de
         * majuscule qu'aux noms propres, que le vivier écarte, donc il n'y a
         * pas de casse à rappeler — le fork luxembourgeois, lui, doit le faire
         * pour ses substantifs.
         */
        private fun apresCoup() {
            val partie = session ?: return
            val grille = partie.grid

            val nouveaux = grille.words.indices.filter {
                it !in resolus && partie.verrouille(it)
            }
            resolus.addAll(nouveaux)
            encarter(nouveaux)
            rafraichir()

            when {
                partie.termine() -> {
                    balayerMots(nouveaux)
                    retourHaptique(fort = true)
                    // Une note douce : trois paliers, tous félicitants. Elle
                    // suit les tâtonnements ([retraits]), pas le chrono — le
                    // jeu n'est pas contre la montre.
                    val (etoiles, mention) = when {
                        retraits == 0 -> 3 to "sans une seule reprise"
                        retraits <= 2 -> 2 to "bien joué"
                        else -> 1 to "grille bouclée"
                    }
                    annoncerCarte(
                        "🎉 Grille terminée — ${grille.words.size} mots\n" +
                            "⭐".repeat(etoiles) + "  $mention",
                        couleurJuste
                    )
                    lancerConfettis()
                    ouvrirPochette()
                    annoncerA11y(
                        "Grille terminée, ${grille.words.size} mots placés, " +
                            "$etoiles étoiles sur 3."
                    )
                }
                nouveaux.isNotEmpty() -> celebrerGains(nouveaux)
                grille.words.indices.any { partie.fautif(it) } -> {
                    annoncer(
                        "❌ Un mot est à la mauvaise place. Retirez-le et " +
                            "reprenez.",
                        couleurFausse
                    )
                }
                else -> tvRetour.visibility = View.INVISIBLE
            }
        }

        /**
         * Verse au carnet les mots qui viennent d'être gagnés.
         *
         * C'est le seul point d'entrée de la collection permanente : un mot
         * n'y entre qu'une fois **verrouillé**, c'est-à-dire prouvé par ses
         * croisements. Un mot simplement posé, ou posé puis repris, ne compte
         * pas — la carte se gagne comme la glose se gagne.
         *
         * La forme versée est la forme canonique, celle que le joueur lit dans
         * la liste et que la table des gloses sait traduire ; la grille, elle,
         * est tout en capitales.
         */
        private fun encarter(nouveaux: List<Int>) {
            if (nouveaux.isEmpty()) return
            val ctx = context ?: return
            val grille = session?.grid ?: return
            nouveaux.forEach { emplacement ->
                val forme = grille.words[emplacement].canonical
                if (Carnet.ajouter(ctx, forme, JeuCarte.MO_AN_PLAS)) {
                    cartesNeuves.add(emplacement)
                }
            }
            majBoutonCarnet()
        }

        private fun majBoutonCarnet() {
            val ctx = context ?: return
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        private fun ouvrirCarnet() = Pochette.montrerLeCarnet(this)

        /**
         * La pochette de fin de grille.
         *
         * Elle n'arrive qu'après une grille **gagnée** : « Solution » ne passe
         * pas par ici, ne verse rien au carnet, et n'ouvre donc pas de
         * pochette. Le reste — le chargement en fond, le délai plancher, la
         * vue hôte — appartient à [Pochette], qui le fait pour les sept jeux.
         */
        private fun ouvrirPochette() {
            val partie = session ?: return
            val grille = partie.grid
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MO_AN_PLAS,
                formes = resolus.map { grille.words[it].canonical },
                neuves = cartesNeuves.mapTo(HashSet()) { grille.words[it].canonical },
                delai = Pochette.DELAI,
                encoreValide = { session === partie },
                surVue = { pochette = it }
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        /**
         * La récompense d'un ou plusieurs mots verrouillés d'un coup.
         *
         * Le verrouillage est le seul moment où ce jeu enseigne, et un joueur a
         * signalé qu'il passait inaperçu : les cases changeaient d'un vert pâle
         * à un autre, sans mouvement ni son. Ici on le ponctue — balayage des
         * cases du mot, retour haptique, carte qui entre en scène — et on
         * distingue le coup double : plusieurs mots d'un coup est l'événement
         * le plus gratifiant de la partie, il mérite une carte à part (orange)
         * et un retour haptique plus appuyé. Le détail des sens va, comme
         * avant, dans « Ce que vous avez gagné » ; la carte ne fait que fêter.
         */
        private fun celebrerGains(nouveaux: List<Int>) {
            val grille = session?.grid ?: return
            val combo = nouveaux.size > 1
            balayerMots(nouveaux)
            retourHaptique(fort = combo)

            if (combo) {
                val formes = nouveaux.take(3)
                    .joinToString(" · ") { grille.words[it].canonical }
                val suite = if (nouveaux.size > 3) " +${nouveaux.size - 3}" else ""
                annoncerCarte(
                    "🔥 ${nouveaux.size} mots d'un coup !\n$formes$suite",
                    Color.parseColor("#FB8C00")
                )
                annoncerA11y(
                    nouveaux.size.toString() + " mots gagnés : " +
                        nouveaux.joinToString(", ") {
                            "${grille.words[it].canonical}, ${grille.words[it].clue}"
                        }
                )
            } else {
                val mot = grille.words[nouveaux.first()]
                annoncerCarte("✅ ${mot.canonical} : ${mot.clue}", couleurJuste)
                annoncerA11y("Mot gagné : ${mot.canonical}, ${mot.clue}")
            }
        }

        /**
         * Balaye les cases des mots donnés : chaque case s'allume en vert vif
         * avec un léger rebond, l'une après l'autre dans le sens du mot, et les
         * mots s'enchaînent. On lit un courant qui parcourt le mot.
         *
         * Purement visuel : aucune vue n'est ajoutée ni retirée, seules la
         * couleur du fond et l'échelle de la case bougent, et un unique
         * `rafraichir()` en fin de course remet chaque case à sa couleur
         * d'état réelle. Sauté quand les animations système sont coupées.
         */
        private fun balayerMots(emplacements: List<Int>) {
            val partie = session ?: return
            val grille = partie.grid
            if (emplacements.isEmpty() || animationsReduites()) return
            val vif = Color.parseColor("#69F0AE")
            var pas = 0L
            emplacements.forEach { emplacement ->
                val mot = grille.words.getOrNull(emplacement) ?: return@forEach
                for (i in 0 until mot.length) {
                    val cle = mot.rowAt(i) * grille.width + mot.colAt(i)
                    val fond = fondsCase[cle] ?: continue
                    val cadre = lettresCase[cle]?.parent as? View ?: continue
                    tvRetour.postDelayed({
                        if (!isAdded || session !== partie) return@postDelayed
                        fond.setColor(vif)
                        cadre.scaleX = 0.8f
                        cadre.scaleY = 0.8f
                        cadre.animate()
                            .scaleX(1f).scaleY(1f)
                            .setInterpolator(OvershootInterpolator(2.5f))
                            .setDuration(280)
                            .start()
                    }, pas)
                    pas += 45L
                }
                pas += 120L
            }
            tvRetour.postDelayed(
                { if (isAdded && session === partie) rafraichir() },
                pas + 260L
            )
        }

        /**
         * Un retour haptique sur le verrouillage. `fort` (coup double, grille
         * terminée) rejoue l'impulsion deux fois de plus. Passe par
         * `performHapticFeedback`, qui ne demande aucune permission et suit le
         * réglage haptique du système ; rien à faire pour le désactiver.
         */
        private fun retourHaptique(fort: Boolean) {
            val v = rootView ?: return
            // Un mot verrouillé s'entend ; un coup double se sent plus fort
            // sans sonner deux fois, deux carillons qui se chevauchent ne font
            // qu'une bouillie. Voir [Sensations.Geste.GRILLE_FINIE].
            com.example.kreyolkeyboard.carnet.Sensations.jouer(v, com.example.kreyolkeyboard.carnet.Sensations.Geste.MOT_TROUVE)
            if (fort) {
                com.example.kreyolkeyboard.carnet.Sensations.jouer(v, com.example.kreyolkeyboard.carnet.Sensations.Geste.GRILLE_FINIE, delai = 110L)
            }
        }

        /**
         * La carte de récompense : fond plein de la couleur donnée, texte
         * blanc, et une entrée en scène (fondu + léger rebond) pour qu'on la
         * voie apparaître. `annoncer` reste pour les messages neutres, sur
         * fond blanc et sans animation.
         */
        private fun annoncerCarte(texte: String, couleurFond: Int) {
            tvRetour.animate().cancel()
            tvRetour.text = texte
            tvRetour.setTextColor(Color.WHITE)
            (tvRetour.background as? GradientDrawable)?.setColor(couleurFond)
            tvRetour.visibility = View.VISIBLE
            if (animationsReduites()) {
                tvRetour.alpha = 1f
                tvRetour.translationY = 0f
                tvRetour.scaleX = 1f
                tvRetour.scaleY = 1f
                return
            }
            tvRetour.alpha = 0f
            tvRetour.translationY = 14f
            tvRetour.scaleX = 0.96f
            tvRetour.scaleY = 0.96f
            tvRetour.animate()
                .alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setInterpolator(OvershootInterpolator(1.7f))
                .setDuration(300)
                .start()
        }

        private fun annoncerA11y(texte: String) {
            rootView?.announceForAccessibility(texte)
        }

        /** Vrai si l'utilisateur a coupé les animations système. */
        private fun animationsReduites(): Boolean = try {
            Settings.Global.getFloat(
                requireContext().contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (e: Exception) {
            false
        }

        /** Un petit rebond d'échelle, pour attirer l'œil sur un compteur qui bouge. */
        private fun pop(v: View) {
            v.animate().cancel()
            v.scaleX = 1f
            v.scaleY = 1f
            v.animate().scaleX(1.14f).scaleY(1.14f).setDuration(110)
                .withEndAction {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(170)
                        .setInterpolator(OvershootInterpolator(3f)).start()
                }.start()
        }

        /**
         * L'entrée d'une ligne fraîchement gagnée dans « Ce que vous avez
         * gagné » : elle glisse depuis la gauche et un fond vert s'éteint sur
         * elle, le temps qu'on la repère.
         */
        private fun animerEntreeLigne(v: TextView) {
            v.alpha = 0f
            v.translationX = -24f
            v.animate().alpha(1f).translationX(0f).setDuration(300)
                .setInterpolator(OvershootInterpolator(1.4f)).start()

            val surligne = Color.parseColor("#B2DFDB")
            val fond = GradientDrawable().apply {
                cornerRadius = 8f * resources.displayMetrics.density
                setColor(surligne)
            }
            v.background = fond
            v.setPadding(10, 6, 10, 6)
            ValueAnimator.ofArgb(surligne, Color.TRANSPARENT).apply {
                duration = 1100
                startDelay = 220
                addUpdateListener { fond.setColor(it.animatedValue as Int) }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        v.background = null
                        v.setPadding(0, 0, 0, 0)
                    }
                })
                start()
            }
        }

        /**
         * Les confettis de fin de grille : posés dans le cadre de contenu de
         * l'activité, au-dessus de tout, sans défilement ni décalage. Sautés
         * quand les animations système sont coupées.
         */
        private fun lancerConfettis() {
            if (animationsReduites()) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content)
                ?: return
            enleverConfettis()
            val vue = ConfettiView(hote.context)
            vue.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            vue.isClickable = false
            confetti = vue
            hote.addView(vue)
            vue.demarrer { enleverConfettis() }
        }

        private fun enleverConfettis() {
            confetti?.let {
                it.stopper()
                (it.parent as? ViewGroup)?.removeView(it)
            }
            confetti = null
        }

        private fun annoncer(texte: String, couleur: Int) {
            tvRetour.animate().cancel()
            tvRetour.alpha = 1f
            tvRetour.translationY = 0f
            tvRetour.scaleX = 1f
            tvRetour.scaleY = 1f
            (tvRetour.background as? GradientDrawable)?.setColor(Color.WHITE)
            tvRetour.text = texte
            tvRetour.setTextColor(couleur)
            tvRetour.visibility = View.VISIBLE
        }

        private fun montrerLaSolution() {
            val partie = session ?: return
            partie.reveler()
            resolus.addAll(partie.grid.words.indices)
            rafraichir()
            annoncer(
                "💡 Solution affichée : cette grille ne compte pas.",
                Color.parseColor("#757575")
            )
        }

        /** Repeint la grille, les pastilles et le compteur. */
        private fun rafraichir() {
            val partie = session ?: return
            val grille = partie.grid

            fun casesDe(emplacement: Int): List<Int> {
                val mot = grille.words[emplacement]
                return (0 until mot.length).map {
                    mot.rowAt(it) * grille.width + mot.colAt(it)
                }
            }

            val gagnees = grille.words.indices
                .filter { partie.verrouille(it) }.flatMap { casesDe(it) }.toSet()
            val fautives = grille.words.indices
                .filter { partie.fautif(it) }.flatMap { casesDe(it) }.toSet()
            // Les emplacements où le mot choisi pourrait aller. C'est ce qui
            // rend le geste « toucher un mot puis une case » lisible : sans
            // cela, le joueur vise à l'aveugle et le refus lui paraît
            // arbitraire.
            val possibles = if (partie.motChoisi >= 0)
                partie.emplacementsPossibles(partie.motChoisi)
                    .flatMap { casesDe(it) }.toSet()
            else emptySet()

            for (r in 0 until grille.height) {
                for (c in 0 until grille.width) {
                    val cle = r * grille.width + c
                    val fond = fondsCase[cle] ?: continue
                    val vue = lettresCase[cle] ?: continue

                    val lettre = partie.lettreAt(r, c)
                    vue.text = lettre?.toString() ?: ""

                    fond.setColor(
                        when {
                            cle in fautives -> fondFaux
                            cle in gagnees -> fondJuste
                            cle in possibles -> fondPossible
                            lettre != null -> fondPose
                            else -> fondCase
                        }
                    )
                    vue.setTextColor(
                        if (cle in fautives) couleurFausse
                        else Color.parseColor("#212121")
                    )
                }
            }

            chipsParMot.forEach { (index, chip) ->
                val pose = partie.estPose(index)
                val choisi = index == partie.motChoisi
                // Un mot gagné se distingue d'un mot seulement posé : le
                // premier est acquis et ne bougera plus, le second peut
                // encore être repris. Les deux étaient gris, donc rien ne
                // disait lesquels étaient encore en jeu.
                val gagne = partie.grid.words.indices.any {
                    partie.motDe(it) == index && partie.verrouille(it)
                }
                (chip.background as? GradientDrawable)?.apply {
                    setColor(
                        when {
                            gagne -> fondJuste
                            pose -> Color.parseColor("#EEEEEE")
                            choisi -> fondPossible
                            else -> Color.WHITE
                        }
                    )
                    setStroke(
                        ((if (choisi) 2f else 1f) * resources.displayMetrics.density).toInt(),
                        if (choisi) couleurNeutre else Color.parseColor("#D0D0D0")
                    )
                }
                chip.setTextColor(
                    when {
                        gagne -> couleurNeutre
                        pose -> Color.parseColor("#9E9E9E")
                        else -> Color.parseColor("#212121")
                    }
                )
                chip.paintFlags = if (pose) {
                    chip.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    chip.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                }
            }

            tvProgres.text = "${partie.motsJustes()} / ${grille.words.size} mots"
            rafraichirGagnes(partie)
        }

        /**
         * Reconstruit la liste des sens gagnés.
         *
         * L'ordre est celui des verrouillages, que [resolus] conserve puisque
         * `mutableSetOf` est un LinkedHashSet : l'ordre d'obtention raconte la
         * partie, là où l'ordre de la grille ne dit rien. C'est aussi pourquoi
         * l'ordre vit ici et non dans la partie, dont l'ensemble des gagnés est
         * un HashSet.
         *
         * La liste ne perd jamais une ligne : un mot gagné ne se retire plus
         * (voir `ChasseCroiseSession.retirer`), donc ce qui est versé est
         * acquis. Elle est tout de même reconstruite à chaque rafraîchissement
         * plutôt que tenue par ajouts, pour que l'affichage n'ait qu'une seule
         * source de vérité.
         */
        private fun rafraichirGagnes(partie: ChasseCroiseSession) {
            val ctx = context ?: return
            conteneurGagnes.removeAllViews()

            val n = resolus.size
            // INVISIBLE et non GONE : le bouton du carnet partage sa ligne, et
            // la ligne ne doit pas se replier quand le titre s'efface.
            titreGagnes.visibility = if (n == 0) View.INVISIBLE else View.VISIBLE
            // Le compteur vit dans le titre : c'est là que l'œil va quand la
            // liste grandit, et il n'ajoute aucune vue à la mise en page.
            titreGagnes.text = "📖 Ce que vous avez gagné · $n"

            var duNeuf = false
            resolus.forEach { index ->
                val mot = partie.grid.words[index]
                val nouveau = index !in gagnesAffiches
                if (nouveau) {
                    gagnesAffiches.add(index)
                    duNeuf = true
                }
                // « ✨ » signale une carte que le carnet n'avait jamais vue,
                // toutes parties confondues. Sans ce repère, la vingtième
                // rencontre de « Haus » se lit comme la première.
                val marque = if (index in cartesNeuves) "✨ " else ""
                val ligne = SpannableString("$marque${mot.canonical} : ${mot.clue}")
                ligne.setSpan(
                    StyleSpan(Typeface.BOLD), marque.length,
                    marque.length + mot.canonical.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                ligne.setSpan(
                    ForegroundColorSpan(couleurNeutre), marque.length,
                    marque.length + mot.canonical.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                val tv = TextView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 7 }
                    text = ligne
                    textSize = 14f
                    setLineSpacing(0f, 1.15f)
                    setTextColor(Color.parseColor("#333333"))
                }
                conteneurGagnes.addView(tv)
                if (nouveau && !animationsReduites()) animerEntreeLigne(tv)
            }
            if (duNeuf && !animationsReduites()) pop(titreGagnes)
        }

        override fun onDestroyView() {
            super.onDestroyView()
            enleverConfettis()
            enleverPochette()
            fondsCase.clear()
            lettresCase.clear()
            chipsParMot.clear()
            rootView = null
        }

        /**
         * Les confettis de fin de grille.
         *
         * Un `ValueAnimator` fait tomber une quarantaine de rectangles pendant
         * ~1,8 s, chacun avec sa vitesse, sa dérive et sa rotation, en
         * s'effaçant sur la fin. Aucune dépendance, aucune image : `onDraw`
         * seul. La vue se retire d'elle-même à la fin (voir [demarrer]).
         */
        private class ConfettiView(context: Context) : View(context) {

            private class Bout(
                val x0: Float, val vx: Float,
                val vy: Float, val delai: Float,
                val rot0: Float, val vrot: Float,
                val cote: Float, val couleur: Int
            )

            private val bouts = ArrayList<Bout>()
            private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
            private var t = 0f
            private var anim: ValueAnimator? = null

            private val palette = intArrayOf(
                Color.parseColor("#00796B"), Color.parseColor("#4CAF50"),
                Color.parseColor("#80CBC4"), Color.parseColor("#FFB74D"),
                Color.parseColor("#A5D6A7"), Color.parseColor("#26A69A")
            )

            fun demarrer(surFin: () -> Unit) {
                val d = resources.displayMetrics.density
                val w = if (width > 0) width
                    else resources.displayMetrics.widthPixels
                val alea = java.util.Random()
                bouts.clear()
                repeat(42) {
                    bouts.add(
                        Bout(
                            x0 = alea.nextFloat() * w,
                            vx = (alea.nextFloat() - 0.5f) * 240f * d,
                            vy = (900f + alea.nextFloat() * 700f) * d,
                            delai = alea.nextFloat() * 0.35f,
                            rot0 = alea.nextFloat() * 360f,
                            vrot = (alea.nextFloat() - 0.5f) * 900f,
                            cote = (5f + alea.nextFloat() * 6f) * d,
                            couleur = palette[alea.nextInt(palette.size)]
                        )
                    )
                }
                anim?.cancel()
                anim = ValueAnimator.ofFloat(0f, 1.8f).apply {
                    duration = 1800
                    addUpdateListener { t = it.animatedValue as Float; invalidate() }
                    addListener(object : android.animation.AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: android.animation.Animator) {
                            surFin()
                        }
                    })
                    start()
                }
            }

            fun stopper() {
                anim?.cancel()
                anim = null
            }

            override fun onDraw(canvas: Canvas) {
                val h = height.toFloat()
                for (b in bouts) {
                    val u = (t - b.delai).coerceAtLeast(0f)
                    if (u <= 0f) continue
                    val x = b.x0 + b.vx * u
                    val y = 0.5f * b.vy * u * u          // chute accélérée
                    if (y - b.cote > h) continue
                    pinceau.color = b.couleur
                    pinceau.alpha =
                        (255 * (1f - (t / 1.8f)).coerceIn(0f, 1f)).toInt()
                    canvas.save()
                    canvas.rotate(b.rot0 + b.vrot * u, x, y)
                    canvas.drawRect(
                        x - b.cote / 2, y - b.cote / 2,
                        x + b.cote / 2, y + b.cote / 2, pinceau
                    )
                    canvas.restore()
                }
            }
        }
    }

    // Fragment « Dictionnaire » : un champ de saisie et une liste de résultats.
    // C'est le seul onglet qui ne joue à rien — on y cherche un mot, dans un
    // sens ou dans l'autre, et on lit ce qu'il veut dire.
    class DictionaryFragment : Fragment() {

        private var rootView: ScrollView? = null
        private lateinit var champRecherche: EditText

        /**
         * Le panneau de droite où s'ouvre la fiche, sur tablette en paysage
         * seulement ; ailleurs elle reste une fenêtre ancrée en bas (v23.0.0,
         * repris de LuxKeyb 34.1.0).
         *
         * Côte à côte, on parcourt les résultats sans ouvrir et fermer une
         * fenêtre à chaque mot : c'est ce que le grand écran apporte à un
         * dictionnaire.
         */
        private var panneauFiche: FrameLayout? = null

        /** La fiche ouverte dans le panneau, pour la retrouver après une rotation. */
        class FicheOuverte : androidx.lifecycle.ViewModel() {
            var entree: TranslationDictionary.Entree? = null
        }

        private val ficheOuverte by lazy {
            androidx.lifecycle.ViewModelProvider(this)[FicheOuverte::class.java]
        }
        private lateinit var conteneurResultats: LinearLayout

        /** L'écran d'arrivée, montré tant que le champ est vide (27.8.0). */
        private lateinit var accueilDico: LinearLayout

        /**
         * Le bleu de la carte du mot du jour, et son encre pâle sur lui.
         * Mesurés : le blanc fait 8,63:1 et ce bleu pâle 6,79:1.
         */
        private val BLEU_DICO = "#0D47A1"
        private val BLEU_DICO_PALE = "#D6E6F7"

        /** L'écran d'arrivée est en train de se préparer sur un fil de fond. */
        private var accueilEnPreparation = false
        private lateinit var tvEtat: TextView

        // La recherche parcourt toute la table : à la vitesse de frappe, c'est
        // une dizaine de parcours par mot tapé. On attend 200 ms de silence
        // avant de chercher, ce qui ramène cela à un seul.
        private val delaiRecherche = Handler(Looper.getMainLooper())
        private var rechercheEnAttente: Runnable? = null

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            // La fiche montre désormais les phrases du corpus, qui vivent dans
            // un actif de 188 Ko. Le charger ici, sur un fil à part, évite que
            // le premier mot touché paie l'analyse sur le fil principal ; le
            // carnet fait de même en ouvrant sa collection. L'appel est
            // idempotent et porte son propre verrou.
            val ctxExemples = activity.applicationContext
            Thread { TranslationDictionary.chargerExemples(ctxExemples) }.start()

            val racine = ScrollView(activity).apply {
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                isFillViewport = true
            }

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
            }

            colonne.addView(TextView(activity).apply {
                text = "Dictionnaire"
                textSize = 24f
                setTypeface(null, Typeface.BOLD)
                // L'orange #FF8C00 faisait 2,20:1 sur le carton.
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setPadding(0, 0, 0, enDp(2))
            })

            // Le chargement se fait ici et non à la première frappe : analyser
            // l'actif entre la frappe et les résultats se verrait.
            TranslationDictionary.charger(activity)

            colonne.addView(TextView(activity).apply {
                text = "Kréyòl ou français : la recherche fonctionne dans les deux sens."
                textSize = 14f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setLineSpacing(0f, 1.2f)
                setPadding(0, 0, 0, enDp(14))
            })

            champRecherche = EditText(activity).apply {
                hint = "kaz, maison, dlo, eau…"
                textSize = 18f
                // Couleurs explicites : sur fond blanc imposé, la couleur de
                // texte héritée du thème est elle-même claire, et le champ
                // paraissait vide alors qu'il contenait la requête.
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setHintTextColor(Color.parseColor("#9A9384"))
                setSingleLine(true)
                imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
                setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
                background = Matiere.creux(activity, 14f)
                compoundDrawablePadding = enDp(10)
                setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_recherche, 0, 0, 0
                )
                compoundDrawableTintList = android.content.res.ColorStateList.valueOf(
                    Matiere.couleur(Matiere.ENCRE_ATTENUEE)
                )
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                addTextChangedListener(object : android.text.TextWatcher {
                    override fun afterTextChanged(s: android.text.Editable?) {
                        rechercheEnAttente?.let { delaiRecherche.removeCallbacks(it) }
                        val requete = s?.toString() ?: ""
                        val tache = Runnable { if (isAdded) afficherResultats(requete) }
                        rechercheEnAttente = tache
                        delaiRecherche.postDelayed(tache, 200)
                    }

                    override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                    override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                })
            }
            colonne.addView(champRecherche)

            // L'écran d'arrivée : ce qu'on voit tant qu'on n'a rien tapé.
            // Un dictionnaire ouvert sur un champ vide ne dit pas ce qu'il
            // sait ; celui-ci montre le mot du jour et deux portes d'entrée.
            accueilDico = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = enDp(16) }
            }
            colonne.addView(accueilDico)

            tvEtat = TextView(activity).apply {
                textSize = 15f
                setTextColor(Color.parseColor("#999999"))
                setPadding(4, 20, 4, 8)
                setLineSpacing(0f, 1.25f)
            }
            colonne.addView(tvEtat)

            conteneurResultats = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            colonne.addView(conteneurResultats)

            // Les trois sources demandent leur citation : ce n'est pas une
            // politesse, c'est la condition de la réutilisation. C'est aussi ce
            // qui dit d'où sort la traduction qu'on lit, et donc jusqu'où on
            // peut lui faire confiance. Le texte vient des actifs eux-mêmes, et
            // chaque ligne porte sa propre licence : elles ne sont pas toutes
            // les mêmes. Chalviraj vient en tête, elle fournit quatre gloses
            // sur cinq. Les trois demandent en revanche le même partage à
            // l'identique, d'où la dernière ligne, qui reste au singulier.
            colonne.addView(TextView(activity).apply {
                text = "Traductions issues de :\n" +
                        TranslationDictionary.attribution(activity) +
                        "\nPartage à l'identique."
                textSize = 12f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setLineSpacing(0f, 1.2f)
                setPadding(4, 28, 4, 8)
            })

            racine.addView(colonne)
            rootView = racine

            afficherResultats("")
            if (!DeuxColonnes.actives(activity)) {
                panneauFiche = null
                return racine
            }

            // Tablette en paysage : la liste à gauche, la fiche à droite.
            val panneau = FrameLayout(activity).apply {
                setBackgroundColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                )
            }
            panneauFiche = panneau
            val choisie = ficheOuverte.entree
            if (choisie != null) montrerDansLePanneau(activity, choisie) else inviterAuChoix(activity)

            return LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                addView(racine, LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                ))
                addView(panneau)
            }
        }

        /** Le panneau vide : il dit à quoi il sert plutôt que de rester blanc. */
        private fun inviterAuChoix(activity: SettingsActivity) {
            val panneau = panneauFiche ?: return
            panneau.removeAllViews()
            panneau.addView(TextView(activity).apply {
                text = "Touchez un mot de la liste pour ouvrir sa fiche ici."
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#999999"))
                setLineSpacing(0f, 1.25f)
                setPadding(48, 48, 48, 48)
            }, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }

        private fun montrerDansLePanneau(
            activity: SettingsActivity,
            entree: TranslationDictionary.Entree
        ) {
            val panneau = panneauFiche ?: return
            ficheOuverte.entree = entree
            panneau.removeAllViews()
            panneau.addView(contenuFiche(activity, entree, null))
        }

        override fun onResume() {
            super.onResume()
            // Un mot demandé depuis l'accueil (le mot du jour) : le champ le
            // reçoit, la recherche part comme si on l'avait tapé.
            val activite = activity as? SettingsActivity ?: return
            activite.rechercheDemandee?.let { mot ->
                activite.rechercheDemandee = null
                champRecherche.setText(mot)
                champRecherche.setSelection(mot.length)
            }
        }

        /**
         * Affiche les résultats d'une requête, ou l'invite quand elle est vide.
         *
         * Le cas « rien trouvé » mérite une explication plutôt qu'un vide : le
         * clavier connaît 5 296 mots et la table n'en glose que 513. Sans ce
         * message, quelqu'un qui cherche « sé » — le troisième mot le plus
         * fréquent du kréyòl — croit l'application cassée, alors qu'aucune
         * source libre ne le traduit.
         */
        private fun afficherResultats(requete: String) {
            val activity = activity as? SettingsActivity ?: return
            conteneurResultats.removeAllViews()

            // Rien de tapé : l'écran d'arrivée prend la place de la liste.
            accueilDico.visibility =
                if (requete.isBlank()) View.VISIBLE else View.GONE
            if (requete.isBlank()) {
                tvEtat.text = ""
                tvEtat.setOnClickListener(null)
                tvEtat.setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                construireAccueil(activity)
                return
            }

            // Débarrassée de ce que le clavier ou le doigt ajoutent autour du
            // mot : « kaz. » cherchait « kaz. » et ne trouvait rien
            val nettoyee = TranslationDictionary.nettoyerRequete(requete)
            if (nettoyee.length < 2) {
                tvEtat.text = "Entrez au moins deux lettres. " +
                        "${TranslationDictionary.taille(activity)} mots traduits."
                return
            }

            val resultats = TranslationDictionary.rechercher(activity, nettoyee)
            if (resultats.isEmpty()) {
                tvEtat.text = "Aucun résultat pour « $nettoyee ».\n" +
                        "Le dictionnaire est encore jeune : beaucoup de mots " +
                        "kréyòl n'ont pas encore de traduction publiée sous " +
                        "licence libre."
                return
            }

            tvEtat.text = if (resultats.size == 1) "1 résultat"
                          else "${resultats.size} résultats"

            resultats.forEachIndexed { rang, entree ->
                conteneurResultats.addView(ligneResultat(activity, entree, rang))
            }
        }

        /**
         * L'écran d'arrivée du dictionnaire (27.8.0, porté de LuxKeyb 74.5.0).
         *
         * Il ne montre que ce que les actifs portent vraiment : la glose, la
         * nature quand Chalviraj la donne, et une phrase d'auteur avec son
         * crédit. Ni prononciation, ni niveau, ni enregistrement : nous ne les
         * avons pas, et un dictionnaire qui invente ces lignes-là ne vaut plus
         * rien.
         */
        private fun construireAccueil(activity: SettingsActivity) {
            if (accueilDico.childCount > 0 || accueilEnPreparation) return
            accueilEnPreparation = true
            // Ce qui ne demande rien aux actifs paraît tout de suite : les
            // gloses et les 188 Ko de phrases s'analysent encore pendant que
            // le ViewPager construit cet onglet à côté de l'accueil.
            garnirAccueil(activity)
            // Tout ce qui lit les actifs se fait à côté, et seules les vues
            // reviennent : chercher une fiche ici, sur le fil principal,
            // attendrait le verrou de `charger`.
            val ctx = activity.applicationContext
            Thread {
                val forme = activity.getWordOfTheDay().first
                    .takeIf { MotDuJour.estOuverte(ctx, it) }
                val duJour = forme?.let { TranslationDictionary.entree(ctx, it) }
                val phrase = duJour?.let {
                    TranslationDictionary.chargerExemples(ctx)
                    TranslationDictionary.exemples(ctx, it.mot).firstOrNull()
                }
                val cartes = com.example.kreyolkeyboard.carnet.Carnet.cartes(ctx).size
                activity.runOnUiThread {
                    if (!isAdded) return@runOnUiThread
                    // La carte du mot du jour passe en tête, la porte des
                    // cartes juste avant le conseil, qui ferme l'écran.
                    if (duJour != null) {
                        accueilDico.addView(carteMotDuJour(activity, duJour, phrase), 0)
                    }
                    if (cartes > 0) accueilDico.addView(
                        porteDesCartes(activity, cartes),
                        maxOf(0, accueilDico.childCount - 1)
                    )
                }
            }.start()
        }

        /** Ce que l'écran d'arrivée montre sans rien lire : les portes. */
        private fun garnirAccueil(activity: SettingsActivity) {
            val ctx = activity.applicationContext

            accueilDico.addView(Matiere.surtitre(activity, "Par où commencer").apply {
                (layoutParams as? LinearLayout.LayoutParams)?.topMargin = enDp(20)
            })

            accueilDico.addView(porte(
                activity,
                "Les mots les plus courants",
                "Ceux que vous lirez et entendrez partout"
            ) {
                val mots = activity.motsParFrequence().take(300)
                    .mapNotNull { TranslationDictionary.entree(ctx, it) }
                    .filter { it.glose.isNotBlank() }
                    .take(40)
                afficherListe(activity, "Les mots les plus courants", mots)
            })

            accueilDico.addView(TextView(activity).apply {
                text = "Touchez un mot pour ouvrir sa fiche ; appui long pour le copier."
                textSize = 13f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setLineSpacing(0f, 1.2f)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = enDp(14) }
            })
        }

        /** La porte des mots gagnés dans les jeux, quand il y en a. */
        private fun porteDesCartes(activity: SettingsActivity, cartes: Int): View {
            val ctx = activity.applicationContext
            return porte(
                activity,
                "Les mots de vos cartes",
                "$cartes carte${if (cartes > 1) "s" else ""} dans Sanblé"
            ) {
                val mots = com.example.kreyolkeyboard.carnet.Carnet.cartes(ctx)
                    .sortedByDescending { it.premiereFois }.take(40)
                    .mapNotNull { TranslationDictionary.entree(ctx, it.forme) }
                afficherListe(activity, "Les mots de vos cartes", mots)
            }
        }

        /** Une porte d'entrée : un titre, une ligne de détail, un chevron. */
        private fun porte(
            activity: SettingsActivity,
            titre: String,
            detail: String,
            action: () -> Unit
        ): View = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = Matiere.papier(activity, 14f)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = enDp(10) }
            isClickable = true
            setOnClickListener { action() }
            addView(LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                addView(TextView(activity).apply {
                    text = titre
                    textSize = 16f
                    setTextColor(Matiere.couleur(Matiere.ENCRE))
                })
                addView(TextView(activity).apply {
                    text = detail
                    textSize = 14f
                    setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                })
            })
            addView(TextView(activity).apply {
                text = "\u203a"
                textSize = 20f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            })
        }

        /** Une liste toute faite, à la place des résultats d'une recherche. */
        private fun afficherListe(
            activity: SettingsActivity,
            titre: String,
            entrees: List<TranslationDictionary.Entree>
        ) {
            accueilDico.visibility = View.GONE
            conteneurResultats.removeAllViews()
            // Le titre de la liste ramène à l'écran d'arrivée : le champ est
            // vide, rien d'autre ne l'y ramènerait.
            tvEtat.text = "\u2039  " + titre
            tvEtat.setTextColor(Matiere.couleur(Matiere.ENCRE))
            tvEtat.setOnClickListener {
                tvEtat.setOnClickListener(null)
                afficherResultats("")
            }
            entrees.forEachIndexed { rang, entree ->
                conteneurResultats.addView(ligneResultat(activity, entree, rang))
            }
            rootView?.post { rootView?.fullScroll(View.FOCUS_UP) }
        }

        /**
         * Le mot du jour, en grand, une fois sa pochette ouverte à l'accueil.
         *
         * Avant qu'elle le soit, rien ici : le mot se découvre sur Dékolaj, et
         * le dictionnaire n'a pas à vendre la mèche.
         */
        private fun carteMotDuJour(
            activity: SettingsActivity,
            entree: TranslationDictionary.Entree,
            phrase: TranslationDictionary.Exemple?
        ): View {
            val bleu = Color.parseColor(BLEU_DICO)
            val pale = Color.parseColor(BLEU_DICO_PALE)
            return LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply {
                    cornerRadius = enDp(16).toFloat()
                    setColor(bleu)
                }
                setPadding(enDp(18), enDp(16), enDp(18), enDp(16))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                isClickable = true
                setOnClickListener { ouvrirFiche(activity, entree) }

                addView(TextView(activity).apply {
                    text = "MOT DU JOUR"
                    textSize = 12f
                    letterSpacing = 0.1f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(pale)
                })
                addView(TextView(activity).apply {
                    text = entree.mot
                    textSize = 34f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setPadding(0, enDp(6), 0, 0)
                })
                if (entree.glose.isNotBlank()) addView(TextView(activity).apply {
                    text = entree.glose
                    textSize = 18f
                    setTextColor(pale)
                    setLineSpacing(0f, 1.15f)
                })
                entree.complement?.nature?.takeIf { it.isNotBlank() }?.let { nature ->
                    addView(TextView(activity).apply {
                        text = nature
                        textSize = 14f
                        setTextColor(pale)
                        setPadding(0, enDp(2), 0, 0)
                    })
                }
                // La phrase est l'extrait d'un auteur : son crédit la suit,
                // c'est une obligation et non une politesse.
                phrase?.let { ex ->
                    addView(TextView(activity).apply {
                        text = ex.phrase
                        textSize = 16f
                        setTextColor(Color.WHITE)
                        setLineSpacing(0f, 1.2f)
                        setPadding(0, enDp(14), 0, 0)
                    })
                    if (ex.credit.isNotBlank()) addView(TextView(activity).apply {
                        text = ex.credit
                        textSize = 13f
                        setTextColor(pale)
                    })
                }
                addView(TextView(activity).apply {
                    text = "Ouvrir la fiche"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setPadding(0, enDp(16), 0, 0)
                })
            }
        }

        private fun enDp(valeur: Int): Int =
            (valeur * resources.displayMetrics.density).toInt()

        private fun ligneResultat(
            activity: SettingsActivity,
            entree: TranslationDictionary.Entree,
            rang: Int
        ): View = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 16, 20, 16)
            // Une ligne sur deux légèrement teintée : la liste peut compter
            // quarante entrées, et rien d'autre ne sépare une glose du mot
            // suivant.
            setBackgroundColor(
                if (rang % 2 == 0) Color.WHITE else Color.parseColor("#FAFAFA")
            )
            isClickable = true
            setOnClickListener { ouvrirFiche(activity, entree) }
            // L'appui long garde la copie à un seul geste : c'est l'action
            // courante, et la faire passer par la fiche coûterait deux taps à
            // qui veut seulement coller un mot ailleurs.
            setOnLongClickListener { copierMot(activity, entree.mot); true }

            addView(LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                addView(TextView(activity).apply {
                    text = entree.mot
                    textSize = 19f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#1C1C1C"))
                })
                addView(TextView(activity).apply {
                    text = entree.glose
                    textSize = 16f
                    setTextColor(Color.parseColor("#555555"))
                    setPadding(0, 4, 0, 0)
                })
            })

            // Le chevron des liens de référence de l'onglet Dékolaj : c'est
            // déjà, ailleurs dans l'application, ce qui annonce qu'une ligne
            // ouvre quelque chose.
            addView(TextView(activity).apply {
                text = "›"
                textSize = 22f
                setTextColor(Color.parseColor("#BBBBBB"))
                setPadding(20, 0, 0, 0)
            })
        }

        /**
         * Fiche d'un mot : son sens, sa prononciation, ses exemples, sa source.
         *
         * Déployée d'emblée et sans position repliée : une feuille inférieure
         * repliée cachait les boutons sur un petit écran ou avec une police
         * système agrandie, sans que rien n'indique qu'il fallait la tirer.
         */
        private fun ouvrirFiche(
            activity: SettingsActivity,
            entree: TranslationDictionary.Entree
        ) {
            if (panneauFiche != null) {
                montrerDansLePanneau(activity, entree)
                return
            }
            // Une Dialog ordinaire ancrée en bas, et non un BottomSheetDialog :
            // Material y appelle Window.setStatusBarColor et
            // setNavigationBarColor, obsolètes depuis Android 15, et la Play
            // Console le signale. Le contenu défile déjà dans un ScrollView, qui
            // prend la hauteur de l'écran s'il la dépasse : plus de position
            // repliée à gérer.
            val dialogue = Dialog(activity)
            dialogue.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialogue.setContentView(contenuFiche(activity, entree, dialogue))
            dialogue.window?.apply {
                setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setGravity(Gravity.BOTTOM)
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            }
            dialogue.show()
        }

        private fun contenuFiche(
            activity: SettingsActivity,
            entree: TranslationDictionary.Entree,
            /** `null` quand la fiche est dans le panneau d'une tablette : rien à fermer. */
            dialogue: Dialog?
        ): View {
            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
                setPadding(40, 36, 40, 44)
            }

            colonne.addView(TextView(activity).apply {
                text = entree.mot
                textSize = 30f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#1C1C1C"))
            })

            // La prononciation ne vient que de Kreyolopedia, dont les fiches
            // sont écrites à la main. Elle est rare et se pose sous le mot,
            // sans titre : un intitulé de section pour six caractères pèserait
            // plus que ce qu'il annonce.
            if (entree.phonetique.isNotEmpty()) {
                colonne.addView(TextView(activity).apply {
                    text = entree.phonetique
                    textSize = 16f
                    setTextColor(Color.parseColor("#999999"))
                    setPadding(0, 6, 0, 0)
                })
            }

            // La nature du mot et son registre, quand la source les donne.
            // L'export les écrit en kréyòl (`non`, `vèb`) et le générateur les
            // rend en français : un « non » posé sous un mot se lirait comme
            // une négation. Rare, 5 % des mots glosés, mais gratuit.
            val etiquettes = listOfNotNull(
                entree.complement?.nature?.takeIf { it.isNotEmpty() },
                entree.complement?.registre?.takeIf { it.isNotEmpty() }
            )
            if (etiquettes.isNotEmpty()) {
                colonne.addView(TextView(activity).apply {
                    text = etiquettes.joinToString(" · ")
                    textSize = 14f
                    setTextColor(Color.parseColor("#8A8A8A"))
                    setPadding(0, 10, 0, 0)
                })
            }

            colonne.addView(titreSection(activity, "EN FRANÇAIS", 30))

            // Le générateur assemble les acceptions avec « , » ; rien ne lui
            // interdit d'en produire une qui contienne elle-même une virgule.
            // Découper là est donc une heuristique : au pire une acception
            // s'affiche sur deux lignes, jamais aucune n'est perdue.
            entree.glose.split(", ").filter { it.isNotBlank() }.forEach { sens ->
                colonne.addView(TextView(activity).apply {
                    text = "•  $sens"
                    textSize = 17f
                    setTextColor(Color.parseColor("#333333"))
                    setPadding(0, 0, 0, 8)
                    setLineSpacing(0f, 1.15f)
                })
            }

            // La définition entière quand la glose l'a raccourcie : « gwoka »
            // se glose « musique » sur une ligne de liste, mais la fiche a la
            // place de dire les chants et les danses. Le champ ne voyage dans
            // l'actif que lorsqu'il apporte quelque chose, la section
            // disparaît donc d'elle-même pour les mille formes dont la glose
            // est déjà toute la définition.
            if (entree.definition.isNotEmpty()) {
                colonne.addView(titreSection(activity, "DÉFINITION", 26))
                colonne.addView(TextView(activity).apply {
                    text = entree.definition
                    textSize = 16f
                    setTextColor(Color.parseColor("#333333"))
                    setLineSpacing(0f, 1.25f)
                })
            }

            // Une glose dit ce qu'un mot veut dire, jamais comment il s'emploie :
            // « kaz = maison » ne fait pas deviner « an ka rété adan an ti kaz ».
            // Ces phrases-là sont écrites pour cela.
            //
            // Deux réserves les portent, et la fiche n'en lisait qu'une. Le
            // champ `x` de la table de gloses n'illustre que **26** des 2 850
            // mots glosés, si bien que la section ne paraissait presque
            // jamais ; `creole_exemples.json` en porte 1 149 sur **479** mots,
            // et seule la carte du carnet les lisait (`CarteCarnet`). Les lire
            // toutes les deux fait passer la fiche de 26 mots illustrés à 479,
            // sans un octet d'actif en plus.
            //
            // Une phrase du corpus arrive avec son crédit, et il s'affiche :
            // c'est l'extrait d'un auteur, pas une phrase d'exercice, et la
            // carte le montre déjà pour la même raison. Les phrases du champ
            // `x` viennent de la fiche du dictionnaire source, que la ligne
            // SOURCE nomme plus bas : elles n'ont pas de crédit propre.
            // Trois réserves désormais, et la fiche n'en lisait qu'une.
            // Chalviraj passe devant parce qu'elle seule traduit ses phrases :
            // une phrase qu'on ne comprend pas n'illustre rien.
            val phrases =
                (entree.complement?.exemples ?: emptyList()).map {
                    Triple(it.phrase, it.traduction, entree.libelleSourceComplement)
                } +
                entree.exemples.map { Triple(it, "", "") } +
                TranslationDictionary.exemples(activity, entree.mot)
                    .map { Triple(it.phrase, "", it.credit) }
            // Le corpus livre parfois deux fois la même phrase à un mot près :
            // « An kay òwganizé on bwè é manjé bòdlanmè » et « … bòrivyè »
            // illustrent `manjé` toutes les deux. La carte n'en montrait qu'une
            // et ne voyait pas le problème ; la fiche les montre toutes, donc
            // elle doit trancher. Cinq premiers mots identiques, une fois les
            // accents et la ponctuation écartés, valent doublon : c'est assez
            // long pour ne pas confondre deux vraies phrases, assez court pour
            // attraper celles qui ne diffèrent que par leur fin.
            val vues = HashSet<String>()
            val montrees = phrases.filter { (phrase, _, _) ->
                val cle = AccentTolerantMatcher.normalize(phrase)
                    .split(Regex("[^\\p{L}\\p{N}]+"))
                    .filter { it.isNotEmpty() }
                    .take(5)
                    .joinToString(" ")
                cle.isEmpty() || vues.add(cle)
            }
                // Trois au plus : au-delà, la fiche devient une anthologie et
                // la ligne SOURCE, qui est une obligation, sort de l'écran.
                .take(3)
            if (montrees.isNotEmpty()) {
                colonne.addView(titreSection(
                    activity,
                    if (montrees.size == 1) "EXEMPLE" else "EXEMPLES",
                    26
                ))
                // Chacune sur son fond, séparées d'un vrai intervalle : côte à
                // côte sur le blanc de la fiche, deux phrases se lisent comme
                // un seul paragraphe.
                montrees.forEachIndexed { rang, (phrase, traduction, credit) ->
                    colonne.addView(LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        background = GradientDrawable().apply {
                            cornerRadius = 12f
                            setColor(Color.parseColor("#F6F7F8"))
                        }
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            if (rang < montrees.size - 1) bottomMargin = 14
                        }
                        addView(TextView(activity).apply {
                            text = phrase
                            textSize = 16f
                            setTextColor(Color.parseColor("#333333"))
                            setLineSpacing(0f, 1.25f)
                        })
                        // La traduction sous la phrase, en retrait de ton :
                        // les deux lignes se répondent sans se disputer.
                        if (traduction.isNotEmpty()) {
                            addView(TextView(activity).apply {
                                text = traduction
                                textSize = 15f
                                setTextColor(Color.parseColor("#5A6B63"))
                                setLineSpacing(0f, 1.25f)
                                setPadding(0, 6, 0, 0)
                            })
                        }
                        if (credit.isNotEmpty()) {
                            addView(TextView(activity).apply {
                                text = credit
                                textSize = 13f
                                setTextColor(Color.parseColor("#777777"))
                                setPadding(0, 8, 0, 0)
                            })
                        }
                    })
                }
            }

            // Les mots voisins : ce que la source range comme synonymes,
            // réduit par le générateur à ceux qui sont eux-mêmes au
            // dictionnaire, donc qui ouvrent une fiche. « Voisins » et non
            // « synonymes » : `abiyé` (habiller) y renvoie `lenj` (le linge),
            // qui est du même domaine sans être le même sens.
            val voisins = entree.complement?.voisins ?: emptyList()
            if (voisins.isNotEmpty()) {
                colonne.addView(titreSection(activity, "MOTS VOISINS", 26))
                // Les pastilles se touchent : leurs mesures sont donc en dp,
                // converties ici, et non en pixels bruts comme le reste de ce
                // fichier. À 440 dpi un `setPadding(26, 16, …)` donne une
                // pastille de 27 dp de haut, soit un peu plus de la moitié du
                // minimum tactile d'Android ; c'est la même erreur que le pavé
                // de Mokwaré avait emportée en 20.0.0.
                val densite = activity.resources.displayMetrics.density
                fun dp(valeur: Float) = (valeur * densite).toInt()
                colonne.addView(FlexLigne(activity).apply {
                    ecart = dp(8f)
                    voisins.forEach { voisin ->
                        addView(TextView(activity).apply {
                            text = voisin
                            textSize = 16f
                            setTextColor(Color.parseColor("#0E6E76"))
                            setPadding(dp(16f), 0, dp(16f), 0)
                            minHeight = dp(48f)
                            minWidth = dp(48f)
                            gravity = Gravity.CENTER
                            background = GradientDrawable().apply {
                                cornerRadius = dp(24f).toFloat()
                                setColor(Color.parseColor("#EAF3F3"))
                            }
                            isClickable = true
                            setOnClickListener {
                                val cible = TranslationDictionary.entree(activity, voisin)
                                if (cible != null) {
                                    // La fiche d'où l'on part se ferme : sans
                                    // cela les fenêtres s'empilent et le
                                    // bouton Retour les défait une à une.
                                    dialogue?.dismiss()
                                    ouvrirFiche(activity, cible)
                                }
                            }
                        })
                    }
                })
            }

            // Les autres graphies que la source donne pour la même entrée.
            // Elles ne disent **rien** de la norme orthographique : sur les
            // 2 092 couples de l'export, 33 seulement ne diffèrent que par
            // les accents. Le reste est d'une autre nature (`latansyon` pour
            // `atansyon`), d'où le libellé neutre.
            val graphies = entree.complement?.graphies ?: emptyList()
            if (graphies.isNotEmpty()) {
                colonne.addView(titreSection(activity, "AUSSI ÉCRIT", 26))
                colonne.addView(TextView(activity).apply {
                    text = graphies.joinToString(" · ")
                    textSize = 16f
                    setTextColor(Color.parseColor("#333333"))
                    setLineSpacing(0f, 1.25f)
                })
            }

            // CE MOT ET VOUS : la table d'identité, réduite à ce que le
            // kréyòl donne vraiment. Idée 20 de `IDEES-A-EXPLORER.md`. Le
            // LOD donne à LuxKeyb le genre, le pluriel, la conjugaison,
            // l'API phonétique et les niveaux A1/A2 ; ici rien de cela
            // n'existe, et se le fabriquer serait inventer. Restent trois
            // faits que l'application tient pour vrais et ne montrait nulle
            // part ensemble : à quel point le mot est courant dans le corpus,
            // combien de fois on l'a écrit au clavier, et s'il est au carnet.
            //
            // Comme OÙ LE GAGNER, calculée hors du fil principal : elle lit
            // les rangs du dictionnaire (1,2 Mo) et le fichier d'usage.
            val identite = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE
            }
            colonne.addView(identite)

            // VOTRE CHEMIN AVEC CE MOT : la courbe des révisions. Idée 19 de
            // `IDEES-A-EXPLORER.md`. Elle vit ici et non au dos de la carte,
            // qui tient dans sa hauteur sans défiler (idée 15) : une courbe
            // de 150 dp l'en ferait sortir. La fiche, elle, défile.
            val chemin = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE
            }
            colonne.addView(chemin)

            Thread {
                val lignes = runCatching { lignesIdentite(activity, entree.mot) }.getOrNull()
                val courbe = runCatching { donneesCourbe(activity, entree.mot) }.getOrNull()
                identite.post {
                    if (!lignes.isNullOrEmpty()) {
                        identite.addView(titreSection(activity, activity.getString(R.string.identite_titre), 30))
                        lignes.forEach { (nom, valeur) ->
                            identite.addView(ligneIdentite(activity, nom, valeur))
                        }
                        identite.visibility = View.VISIBLE
                    }
                    if (courbe != null) {
                        val (pas, points, accent) = courbe
                        chemin.addView(titreSection(activity, activity.getString(R.string.fiche_revisions_titre), 30))
                        chemin.addView(
                            com.example.kreyolkeyboard.carnet.CourbeRevision(
                                activity, points, pas,
                                com.example.kreyolkeyboard.carnet.Sonje.aujourdHui(), accent
                            ),
                            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, -2)
                        )
                        chemin.visibility = View.VISIBLE
                    }
                }
            }.start()

            // OÙ LE GAGNER : les grilles et les phrases livrées qui portent
            // le mot, en barres. Idée 18 de `IDEES-A-EXPLORER.md`. Les trois
            // actifs se lisent hors du fil principal, et la section n'apparaît
            // qu'une fois comptée : un titre suivi d'un vide se lirait comme
            // une réponse.
            val ouLeGagner = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE
            }
            colonne.addView(ouLeGagner)
            val motCherche = entree.mot
            Thread {
                val comptes = runCatching {
                    com.example.kreyolkeyboard.carnet.OuTrouver.comptesMot(activity, motCherche)
                }.getOrNull() ?: return@Thread
                ouLeGagner.post {
                    if (comptes.isEmpty()) return@post
                    ouLeGagner.addView(titreSection(activity, activity.getString(R.string.ou_trouver_titre), 30))
                    comptes.forEach { ouLeGagner.addView(barreOuTrouver(activity, it)) }
                    ouLeGagner.visibility = View.VISIBLE
                }
            }.start()

            colonne.addView(titreSection(activity, "SOURCE", 26))
            colonne.addView(TextView(activity).apply {
                // La licence vient de l'entrée : les trois sources n'ont pas
                // la même, et l'écrire en dur afficherait CC BY-SA sous une
                // glose de Chalviraj, qui est en CC BY-NC-SA.
                text = entree.libelleSource + " · " + entree.licence
                textSize = 15f
                setTextColor(Color.parseColor("#555555"))
            })

            colonne.addView(LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 30, 0, 0)

                addView(boutonFiche(
                    activity, "Copier le mot",
                    Color.parseColor("#FF8C00"), Color.WHITE, null
                ) {
                    copierMot(activity, entree.mot)
                    dialogue?.dismiss()
                }.apply {
                    (layoutParams as LinearLayout.LayoutParams).bottomMargin = 20
                })

                // Le lien n'apparaît que si l'on sait sur quel article il
                // tombe. Un mot atteint par les traductions n'a pas de page à
                // lui : l'envoyer sur `wiktionary.org/wiki/<mot>` mènerait à
                // une page absente, ou pire, à un homographe d'une autre
                // langue.
                val url = entree.url
                if (url.isNotEmpty()) {
                    addView(boutonFiche(
                        activity, "Voir sur ${entree.libelleSource} ↗",
                        Color.WHITE, Color.parseColor("#2C7A8C"),
                        Color.parseColor("#B9D6DD")
                    ) {
                        ouvrirLien(activity, url)
                        dialogue?.dismiss()
                    })
                }

                // Le mot est déjà gagné : la fiche mène à sa carte. Idée 17
                // de `IDEES-A-EXPLORER.md`, le retour du lien que le dos de
                // la carte pose vers ici. Rien quand le mot n'est pas au
                // carnet : un bouton qui ouvrirait une collection où le mot
                // ne figure pas ne dirait rien de vrai.
                if (com.example.kreyolkeyboard.carnet.Carnet.contient(activity, entree.mot)) {
                    addView(boutonFiche(
                        activity, "📒  Voir ma carte dans Sanblé",
                        Color.WHITE, Color.parseColor("#5E35B1"),
                        Color.parseColor("#D1C4E9")
                    ) {
                        dialogue?.dismiss()
                        com.example.kreyolkeyboard.carnet.CarnetFragment
                            .surLaCarte(entree.mot)
                            .show(activity.supportFragmentManager, "carnet")
                    }.apply {
                        (layoutParams as LinearLayout.LayoutParams).topMargin = 20
                    })
                }
            })

            return ScrollView(activity).apply {
                addView(colonne)
                // Affichage bord à bord (Android 15) : la fenêtre passe sous la
                // barre de navigation, le bas de la fiche doit la contourner.
                clipToPadding = false
                ViewCompat.setOnApplyWindowInsetsListener(this) { vue, insets ->
                    val barres = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    vue.setPadding(0, 0, 0, barres.bottom)
                    insets
                }
            }
        }

        /**
         * Les lignes de CE MOT ET VOUS, dans l'ordre : ce que le corpus dit
         * du mot, ce que le clavier en sait, ce que le carnet en garde.
         * Une ligne absente plutôt qu'une ligne vide : « Tapé 0 fois » se
         * lirait comme un reproche.
         *
         * **Lit des fichiers : hors du fil principal.**
         */
        private fun lignesIdentite(
            activity: SettingsActivity, mot: String
        ): List<Pair<String, String>> {
            val lignes = ArrayList<Pair<String, String>>(3)

            // Le mot dans le corpus, en mots et non en rang : la courbe de
            // rareté n'a pas été remesurée depuis la table Chalviraj (voir
            // `CLAUDE.md`), et une phrase vieillit mieux qu'un nombre.
            val rang = com.example.kreyolkeyboard.carnet.Carnet.rang(activity, mot)
            if (rang != null) {
                val palier = com.example.kreyolkeyboard.carnet.Rarete.pourRang(rang)
                lignes += activity.getString(R.string.identite_corpus) to
                    com.example.kreyolkeyboard.carnet.FicheDuMot.phraseRarete(activity, palier)
            }

            val fois = com.example.kreyolkeyboard.carnet.PreuveDeFrappe.foisEcrite(activity, mot)
            if (fois > 0) lignes += activity.getString(R.string.identite_clavier) to
                activity.resources.getQuantityString(R.plurals.identite_fois, fois, fois)

            com.example.kreyolkeyboard.carnet.Carnet.cartes(activity)
                .firstOrNull { it.forme == mot }
                ?.let { carte ->
                    com.example.kreyolkeyboard.carnet.CarteCarnet.provenance(activity, carte)
                        ?.let { lignes += activity.getString(R.string.identite_carnet) to it }
                }
            return lignes
        }

        /**
         * Les révisions de [mot] pour [CourbeRevision], ou `null` quand il
         * n'y en a aucune : une carte gagnée hier n'a pas de chemin, et une
         * courbe à un point ne dirait rien.
         *
         * **Lit les préférences : hors du fil principal.**
         */
        private fun donneesCourbe(
            activity: SettingsActivity, mot: String
        ): Triple<List<com.example.kreyolkeyboard.carnet.HistoriqueRevision.Pas>, List<Pair<Int, Int>>, Int>? {
            val carte = com.example.kreyolkeyboard.carnet.Carnet.cartes(activity)
                .firstOrNull { it.forme == mot } ?: return null
            val pas = com.example.kreyolkeyboard.carnet.HistoriqueRevision.lire(activity, mot)
            if (pas.isEmpty()) return null
            val gagnee = com.example.kreyolkeyboard.carnet.Sonje.aujourdHui(carte.premiereFois)
            val points = com.example.kreyolkeyboard.carnet.HistoriqueRevision.points(pas, gagnee)
            val accent = com.example.kreyolkeyboard.carnet.Rarete.pourRang(
                com.example.kreyolkeyboard.carnet.Carnet.rang(activity, mot)
            ).couleur
            return Triple(pas, points, accent)
        }

        /** Une ligne de CE MOT ET VOUS : l'intitulé à gauche, le fait à droite. */
        private fun ligneIdentite(activity: SettingsActivity, nom: String, valeur: String): View {
            val d = activity.resources.displayMetrics.density
            return LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, (5 * d).toInt(), 0, (5 * d).toInt())
                addView(TextView(activity).apply {
                    text = nom
                    textSize = 15f
                    setTextColor(Color.parseColor("#8A8A8A"))
                }, LinearLayout.LayoutParams((104 * d).toInt(), -2))
                addView(TextView(activity).apply {
                    text = valeur
                    textSize = 15f
                    setTextColor(Color.parseColor("#333333"))
                }, LinearLayout.LayoutParams(0, -2, 1f))
            }
        }

        /**
         * La barre d'un jeu : sa ligne (« 🧩 Mokwaré : 2 grilles »), puis la
         * part du jeu qui porte le mot, en barre et en pourcentage, avec le
         * total (« sur 180 »). Portée de LuxKeyb `FicheComplete.barre`.
         *
         * Une barre minuscule reste visible (1,5 % au moins) : deux grilles
         * sur cent quatre-vingts, ça se trouve quand même, et une barre de
         * zéro pixel dirait le contraire.
         */
        private fun barreOuTrouver(
            activity: SettingsActivity, c: com.example.kreyolkeyboard.carnet.OuTrouver.Compte
        ): View {
            val d = activity.resources.displayMetrics.density
            val locale = java.util.Locale.FRANCE
            val part = if (c.total > 0) c.n.toFloat() / c.total else 0f
            val pourcent = java.text.NumberFormat.getPercentInstance(locale).apply {
                maximumFractionDigits = if (part < 0.1f) 1 else 0
            }.format(part)
            val bloc = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, (2 * d).toInt(), 0, (8 * d).toInt())
            }
            bloc.addView(TextView(activity).apply {
                text = com.example.kreyolkeyboard.carnet.OuTrouver.ligne(activity, c)
                textSize = 15f
                setTextColor(Color.parseColor("#333333"))
            })
            val vue = part.coerceIn(0.015f, 1f)
            val fond = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                background = GradientDrawable().apply {
                    cornerRadius = 5 * d
                    setColor(Color.parseColor("#ECE6D8"))
                }
                addView(View(activity).apply {
                    background = GradientDrawable().apply {
                        cornerRadius = 5 * d
                        setColor(c.jeu.couleur)
                    }
                }, LinearLayout.LayoutParams(0, -1, vue))
                addView(View(activity), LinearLayout.LayoutParams(0, -1, 1f - vue))
            }
            bloc.addView(LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, (4 * d).toInt(), 0, 0)
                addView(fond, LinearLayout.LayoutParams(0, (10 * d).toInt(), 1f))
                addView(TextView(activity).apply {
                    text = pourcent + " " + activity.getString(
                        R.string.ou_trouver_sur,
                        java.text.NumberFormat.getIntegerInstance(locale).format(c.total)
                    )
                    textSize = 12f
                    setTextColor(Color.parseColor("#8A8A8A"))
                    gravity = Gravity.END
                    maxLines = 1
                    setPadding((10 * d).toInt(), 0, 0, 0)
                }, LinearLayout.LayoutParams((112 * d).toInt(), -2))
            })
            return bloc
        }

        /**
         * Intitulé d'une section de la fiche. Toutes se ressemblent au pixel
         * près ; seul l'espace au-dessus de la première diffère, la fiche
         * ouvrant sur le mot en 30sp.
         */
        private fun titreSection(
            activity: SettingsActivity,
            libelle: String,
            marge: Int
        ): TextView = TextView(activity).apply {
            text = libelle
            textSize = 11f
            letterSpacing = 0.12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#AAAAAA"))
            setPadding(0, marge, 0, 10)
        }

        /**
         * Bouton de la fiche. `isAllCaps = false` : le thème AppCompat force la
         * capitale sur les boutons d'une activité, ce qui donnerait « COPIER LE
         * MOT » à côté de libellés en casse normale partout ailleurs.
         */
        private fun boutonFiche(
            activity: SettingsActivity,
            libelle: String,
            fond: Int,
            encre: Int,
            bordure: Int?,
            action: () -> Unit
        ): Button = Button(activity).apply {
            text = libelle
            isAllCaps = false
            textSize = 16f
            setTextColor(encre)
            background = GradientDrawable().apply {
                cornerRadius = 14f
                setColor(fond)
                bordure?.let { setStroke(3, it) }
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { action() }
        }

        private fun copierMot(activity: SettingsActivity, mot: String) {
            val presse = activity.getSystemService(Context.CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager
            presse.setPrimaryClip(ClipData.newPlainText("Dictionnaire", mot))
            // Android 13+ confirme lui-même la copie : un second message ferait doublon.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Toast.makeText(activity, "« $mot » copié", Toast.LENGTH_SHORT).show()
            }
        }

        private fun ouvrirLien(activity: SettingsActivity, url: String) {
            try {
                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                // Un appareil sans navigateur n'est pas une panne de l'onglet :
                // la fiche reste lisible, seul le lien ne mène nulle part.
                Log.e("SettingsActivity", "Lien injoignable: ${e.message}")
            }
        }

        override fun onDestroyView() {
            super.onDestroyView()
            rechercheEnAttente?.let { delaiRecherche.removeCallbacks(it) }
            rootView = null
            panneauFiche = null
        }
    }

    /**
     * Enveloppe plein écran pour les pages de référence — Guide, À Propos —
     * sorties de la barre d'onglets.
     *
     * Un [androidx.fragment.app.DialogFragment] plutôt qu'une Activity : les
     * deux pages existent déjà sous forme de Fragment, et les héberger ici
     * évite deux déclarations de manifeste et deux cycles de vie de plus pour
     * un contenu qu'on ouvre et qu'on referme.
     */
    /**
     * Le sommaire de l'aide : un écran de la matière commune (27.13.0, porté
     * de LuxKeyb 74.10.0).
     *
     * C'était la boîte de dialogue grise du système, et la dernière de
     * l'application : quatre lignes de texte nu posées au milieu de l'écran,
     * sans un mot sur ce que chacune montre, et pour tout bouton « ANNULER »
     * en majuscules. Les quatre chapitres n'ont pas bougé : ils prennent le
     * carton, le papier des cartes, un emoji et un chevron, et la visite
     * entière passe en tête sur une pilule verte, parce que c'est ce qu'il
     * faut faire la première fois qu'on ouvre l'aide.
     *
     * Le guide écrit et À propos rejoignent le sommaire : c'est l'aide, et
     * ils vivaient au pied de Dékolaj, qu'il faut d'abord trouver.
     *
     * Plein écran comme [SheetFragment], et pour la même raison : six lignes
     * et trois groupes, un dialogue les couperait.
     */
    class SommaireAide : androidx.fragment.app.DialogFragment() {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        }

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activite = requireActivity() as SettingsActivity
            val ctx = activite
            fun dp(v: Float) = (v * resources.displayMetrics.density).toInt()
            val encre = Matiere.couleur(Matiere.ENCRE)
            val attenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)

            val colonne = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
            }

            val entete = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(4f), dp(4f), dp(16f), dp(4f))
                addView(TextView(ctx).apply {
                    text = "‹"
                    textSize = 30f
                    setTextColor(encre)
                    setPadding(dp(16f), 0, dp(16f), dp(6f))
                    isClickable = true
                    isFocusable = true
                    contentDescription = getString(R.string.fermer)
                    setOnClickListener { dismiss() }
                })
                addView(TextView(ctx).apply {
                    text = getString(R.string.aide_titre)
                    textSize = 22f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(encre)
                })
            }
            colonne.addView(entete)

            val liste = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12f), dp(4f), dp(12f), dp(12f))
            }

            // L'action qu'on recommande à qui ouvre l'aide pour la première
            // fois : le vert Potomitan, le seul aplat de l'écran. Le blanc y
            // mesure 4,56:1 à 17 sp gras.
            liste.addView(TextView(ctx).apply {
                text = "▶\uFE0F  " + getString(R.string.aide_toute_la_visite)
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = Matiere.pilule(ctx, "#27864D", 24f)
                setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(4f), dp(4f), dp(4f), dp(6f)) }
                setOnClickListener {
                    dismiss()
                    activite.ouvrirChapitre(0)
                }
            })
            liste.addView(TextView(ctx).apply {
                text = getString(R.string.aide_visite_resume)
                textSize = 13f
                setTextColor(attenuee)
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(16f) }
            })

            fun ligne(emoji: String, titre: String, action: () -> Unit) =
                LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    minimumHeight = dp(52f)
                    setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
                    isClickable = true
                    isFocusable = true
                    addView(TextView(ctx).apply {
                        text = emoji
                        textSize = 19f
                        width = dp(46f)
                    })
                    addView(TextView(ctx).apply {
                        text = titre
                        textSize = 16f
                        setTextColor(encre)
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        )
                    })
                    addView(TextView(ctx).apply {
                        text = "›"
                        textSize = 20f
                        setTextColor(attenuee)
                    })
                    setOnClickListener {
                        dismiss()
                        action()
                    }
                }

            fun groupe(titre: Int, lignes: List<View>) {
                liste.addView(Matiere.surtitre(ctx, getString(titre)).apply {
                    setPadding(dp(8f), dp(6f), dp(8f), 0)
                })
                liste.addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    background = Matiere.papier(ctx, 16f)
                    setPadding(0, dp(4f), 0, dp(4f))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(14f) }
                    lignes.forEachIndexed { i, vue ->
                        // Un filet entre deux lignes, retiré du bord gauche
                        // pour passer sous le texte et non sous l'emoji.
                        if (i > 0) addView(View(ctx).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, dp(1f)
                            ).apply { setMargins(dp(60f), 0, dp(14f), 0) }
                            setBackgroundColor(Matiere.couleur(Matiere.FILET))
                        })
                        addView(vue)
                    }
                })
            }

            groupe(R.string.aide_groupe_visite, listOf(
                ligne("\uD83D\uDCF1", getString(R.string.visite_chapitre_onglets)) {
                    activite.ouvrirChapitre(0)
                },
                ligne("\u270B", getString(R.string.visite_chapitre_gestes)) {
                    activite.ouvrirChapitre(1)
                },
                ligne("\uD83C\uDCCF", getString(R.string.visite_chapitre_cartes)) {
                    activite.ouvrirChapitre(2)
                },
                ligne("\uD83E\uDD1D", getString(R.string.visite_chapitre_echange)) {
                    activite.ouvrirChapitre(3)
                }
            ))
            groupe(R.string.aide_groupe_lire, listOf(
                ligne("\uD83D\uDCD6", getString(R.string.aide_guide_complet)) {
                    SheetFragment.pour(SheetFragment.PAGE_GUIDE)
                        .show(activite.supportFragmentManager, "sheet_${SheetFragment.PAGE_GUIDE}")
                },
                ligne("\u2139\uFE0F", getString(R.string.aide_a_propos)) {
                    SheetFragment.pour(SheetFragment.PAGE_A_PROPOS)
                        .show(activite.supportFragmentManager, "sheet_${SheetFragment.PAGE_A_PROPOS}")
                }
            ))

            val defilement = ScrollView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
                addView(liste)
            }
            colonne.addView(defilement)

            val pied = LinearLayout(ctx).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(6f), 0, dp(12f))
                addView(TextView(ctx).apply {
                    text = getString(R.string.fermer)
                    textSize = 16f
                    setTextColor(encre)
                    background = Matiere.creux(ctx, 24f)
                    setPadding(dp(44f), dp(12f), dp(44f), dp(12f))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { dismiss() }
                })
            }
            colonne.addView(pied)

            BordABord.appliquer(
                colonne, haut = entete, bas = pied,
                couleurHaut = Matiere.couleur(Matiere.FOND),
                lateraux = { listOf(entete, defilement, pied) }
            )
            return colonne
        }

        override fun onStart() {
            super.onStart()
            dialog?.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    class SheetFragment : androidx.fragment.app.DialogFragment() {

        /** Celui de l'activité est privé, et celui-ci sert à l'en-tête. */
        private fun enDp(valeur: Int): Int =
            (valeur * resources.displayMetrics.density).toInt()

        companion object {
            private const val ARG_PAGE = "page"
            const val PAGE_GUIDE = "guide"
            const val PAGE_A_PROPOS = "a_propos"

            fun pour(page: String) = SheetFragment().apply {
                arguments = Bundle().apply { putString(ARG_PAGE, page) }
            }
        }

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        }

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val page = arguments?.getString(ARG_PAGE) ?: PAGE_GUIDE

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
            }

            // L'en-tête sur le carton, comme le sommaire qui ouvre ces deux
            // pages : le bandeau `#0080FF` y portait un titre blanc à 3,80:1,
            // et faisait une bande vive entre deux écrans de papier.
            colonne.addView(LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                setPadding(enDp(16), enDp(10), enDp(12), enDp(10))
                addView(TextView(activity).apply {
                    text = if (page == PAGE_GUIDE) "📖  Guide" else "ℹ️  À propos"
                    textSize = 20f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Matiere.couleur(Matiere.ENCRE))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                })
                addView(TextView(activity).apply {
                    text = "✕"
                    textSize = 20f
                    setTextColor(Matiere.couleur(Matiere.ENCRE))
                    gravity = Gravity.CENTER
                    background = Matiere.pilule(activity, Matiere.PAPIER, 24f)
                    minWidth = enDp(44)
                    minHeight = enDp(44)
                    contentDescription = getString(R.string.fermer)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { dismiss() }
                })
            })

            val hote = FrameLayout(activity).apply {
                id = View.generateViewId()
                // Le fond des deux pages : en paysage, la bande de l'encoche
                // est ce fond-là, et une bande blanche longeait le gris.
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }
            colonne.addView(hote)
            // Fenêtre plein écran : bord à bord comme l'activité sous Android 15.
            BordABord.appliquer(
                colonne, haut = colonne.getChildAt(0),
                couleurHaut = Matiere.couleur(Matiere.FOND),
                lateraux = { listOf(colonne.getChildAt(0), colonne.getChildAt(1)) }
            )

            if (savedInstanceState == null) {
                childFragmentManager.beginTransaction()
                    .replace(
                        hote.id,
                        if (page == PAGE_GUIDE) GuideFragment() else AboutFragment()
                    )
                    .commit()
            }

            return colonne
        }

        override fun onStart() {
            super.onStart()
            // Sans cela le dialogue s'ajuste à son contenu et laisse le fond de
            // l'activité visible sur les bords : ces deux pages sont de la
            // lecture longue, elles méritent tout l'écran.
            dialog?.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }
}

/**
 * Message bref ancré en haut de l'écran, à la place de la Snackbar de Material.
 *
 * La bibliothèque Material a été retirée (portage de LuxKeyb 27.0.0) : même
 * inutilisés, ses composants restaient dans le dex (R8 garde
 * `MaterialDatePicker` par un layout interne) et y laissaient
 * `Window.setStatusBarColor` / `setNavigationBarColor`, obsolètes depuis
 * Android 15, que la Play Console signale. Ce bandeau est une simple vue posée
 * dans le contenu de l'activité, comme l'était la Snackbar.
 *
 * Avec [action], il reste affiché jusqu'à ce qu'on le touche, et le toucher
 * déclenche [surAction] : c'est l'invitation à installer une mise à jour, qui
 * ne doit pas s'effacer d'elle-même.
 */
internal fun bandeauEnHaut(
    ancre: View,
    message: String,
    longue: Boolean,
    action: String? = null,
    surAction: (() -> Unit)? = null
) {
    val racine = ancre.rootView.findViewById<ViewGroup>(android.R.id.content) as? FrameLayout ?: return
    val densite = ancre.resources.displayMetrics.density
    val marge = (8 * densite).toInt()
    val bandeau = TextView(ancre.context).apply {
        text = if (action == null) message else "$message   ·   ${action.uppercase()}"
        textSize = 14f
        setTextColor(Color.WHITE)
        setPadding((16 * densite).toInt(), (14 * densite).toInt(), (16 * densite).toInt(), (14 * densite).toInt())
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#323232"))
            cornerRadius = 4 * densite
        }
        elevation = 6 * densite
        alpha = 0f
    }
    // Bord à bord (Android 15+) : le contenu commence sous la barre d'état, le
    // bandeau doit s'en écarter pour ne pas recouvrir l'heure. Les encarts de la
    // fenêtre comptent la barre d'état même quand le système a déjà écarté le
    // contenu (avant Android 15), d'où la soustraction de sa position réelle.
    val barres = ViewCompat.getRootWindowInsets(ancre)?.getInsets(
        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
    )
    val position = IntArray(2).also { racine.getLocationInWindow(it) }
    racine.addView(bandeau, FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.TOP
    ).apply {
        setMargins(
            marge + maxOf(0, (barres?.left ?: 0) - position[0]),
            marge + maxOf(0, (barres?.top ?: 0) - position[1]),
            marge + maxOf(0, (barres?.right ?: 0) - (racine.rootView.width - position[0] - racine.width)),
            marge
        )
    })
    bandeau.animate().alpha(1f).setDuration(150).start()
    val retirer = {
        bandeau.animate().alpha(0f).setDuration(150).withEndAction {
            racine.removeView(bandeau)
        }.start()
    }
    if (action != null) {
        bandeau.setOnClickListener { retirer(); surAction?.invoke() }
    } else {
        bandeau.postDelayed({ retirer() }, if (longue) 2750L else 1500L)
    }
}
