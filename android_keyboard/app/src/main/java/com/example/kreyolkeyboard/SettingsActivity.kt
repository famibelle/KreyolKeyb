package com.example.kreyolkeyboard

import android.Manifest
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
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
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
import com.example.kreyolkeyboard.lyannaj.LyannajFragment
import com.example.kreyolkeyboard.crossword.CrosswordData
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.crossword.CrosswordGrid
import com.example.kreyolkeyboard.crossword.CrosswordSession
import com.example.kreyolkeyboard.wordsearch.CouleursDesMots
import com.example.kreyolkeyboard.wordsearch.Gelule
import com.example.kreyolkeyboard.wordsearch.WordSearchGenerator
import com.example.kreyolkeyboard.wordsearch.WordSearchPuzzle
import com.example.kreyolkeyboard.wordsearch.WordSearchWord
import com.example.kreyolkeyboard.wordsearch.WordSearchDifficulty
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import com.example.kreyolkeyboard.mokarenaj.MoKarenajData
import com.example.kreyolkeyboard.mokarenaj.MoKarenajRow
import com.example.kreyolkeyboard.mokarenaj.LetterState
import com.example.kreyolkeyboard.mokarenaj.color
import com.example.kreyolkeyboard.mokarenaj.encre
import com.example.kreyolkeyboard.mokarenaj.marque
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
import com.example.kreyolkeyboard.table.PlateauDeCases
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
     * Les deux ne s'effacent que le temps d'une partie ([pleinEcranJeu]).
     */
    private lateinit var enTete: LinearLayout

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
        /** Les deux états de [carteEtapeClavier] : le clavier n'est pas autorisé, ou pas choisi. */
        private const val A_ACTIVER = 1
        private const val A_CHOISIR = 2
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

        /** Le voyage : pas un jeu, l'ordre proposé entre eux. */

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
            "Dans « Kréyòl an mwen », touchez le bandeau de votre niveau : il ouvre vos chiffres, dont la part du dictionnaire kréyòl que vous avez déjà employée.",
            "L'onglet « Kréyòl an mwen » s'ouvre sur votre voyage : la carte dit l'étape où vous en êtes et le jeu qui vous y attend.",
            "Les digraphes du kréyòl sont en appui long : « ch » sous le c, « dj » sous le d, « tj » sous le t, « ng » et « ny » sous le n.",
            "Le clavier fonctionne entièrement hors ligne : rien de ce que vous tapez ne quitte votre téléphone.",
            "« Mots Mêlés » : selon la difficulté choisie, les mots se cachent aussi en diagonale et à l'envers.",
            "Pour reprendre un mot déjà écrit, replacez simplement le curseur dedans : les suggestions repartent de ce mot.",
            "Un « Mot du jour » vous attend chaque jour en haut de l'onglet Dékolaj : touchez-le, sa carte s'ouvre.",
            "Les mots kréyòl passent en premier dans les suggestions. Le français prend le relais à partir de 3 lettres si aucun mot créole ne correspond.",
            "La touche Entrée s'adapte au champ où vous écrivez : « Rechercher », « Envoyer », ou simplement un retour à la ligne.",
            "Le classement de vos mots les plus utilisés est dans « Kréyòl an mwen », derrière le bandeau de votre niveau.",
            "Le retour arrière efface un emoji en entier, couleur de peau comprise : plus de caractère cassé à la place.",
            "Sept niveaux jalonnent votre parcours, de Pipirit à Potomitan. Un huitième existe : à vous de le découvrir.",
            "Les suggestions s'appuient sur les textes de Sylviane Telchid, Sonny Rupaire, Max Rippon et d'autres voix du kréyòl, à retrouver dans « À propos », en bas de l'onglet Dékolaj.",
            "La première lettre de chaque phrase prend automatiquement la majuscule, comme sur un clavier classique.",
            "Depuis « Kréyòl an mwen », touchez votre niveau : vous pourrez partager votre carte de niveau avec votre famille et vos amis.",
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
        // La carte du mot du jour se repose au retour, comme celles du carnet.
        onBackPressedDispatcher.addCallback(this, retourCarteDuJour)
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
        val autreChose = pochetteAccueilOuverte || lecteurDuJour?.ouvert == true || currentTab != 0 || jeuOuvert != -1 ||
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

    // Jusqu'à la 27.22.0, la barre d'onglets et le balayage restaient masqués
    // tant que le clavier n'avait jamais été activé. Le propriétaire a relevé
    // le 2026-12-25 que cela désactivait « plein de fonctions » : les jeux, le
    // carnet et le dictionnaire ne lisent que les actifs livrés et marchent
    // sans clavier. Tout est donc ouvert dès la première seconde, et
    // l'installation garde la tête de Dékolaj au lieu de fermer le reste.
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
        majBandeauInstallation()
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
        val visible = if (actif) View.GONE else View.VISIBLE
        enTete.visibility = visible
        tabBar.visibility = visible
    }

    /**
     * Le bandeau d'installation ne paraît que sur Dékolaj, et seulement tant
     * que le clavier n'a jamais été configuré.
     *
     * Ailleurs, il se superposerait au bas de la grille des Mots Mêlés et de
     * la liste des statistiques : un rappel permanent qui mangerait le contenu
     * qu'on est venu voir.
     */
    fun majBandeauInstallation() {
        if (!::bottomInstallBanner.isInitialized) return
        // Plus jamais visible depuis la 27.27.0 : la carte d'état du clavier
        // ([carteEtapeClavier]) est en tête de l'accueil, avec le même appel
        // et le même bouton, dans le même état. Le bandeau le redisait par
        // dessus le bas de la page, qui porte maintenant le mot du jour, les
        // cartes à revoir et les jeux. La vue reste en place : la retirer
        // toucherait la mise en page de l'activité, et elle ne coûte rien.
        bottomInstallBanner.visibility = View.GONE
    }

    // Appelé par l'onboarding quand la configuration vient d'aboutir :
    // pose le flag et retire le bandeau d'installation
    fun onOnboardingCompleted() {
        val prefs = onboardingPrefs()
        if (!prefs.getBoolean("onboarding_completed", false)) {
            prefs.edit().putBoolean("onboarding_completed", true).apply()
        }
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
        // carte est donc placée en tête, et le reste de l'accueil la suit.
        // L'état du clavier tient en une carte, en tête, et **l'accueil est
        // le même dans les trois cas** (27.27.0, demandé par le propriétaire
        // sur la maquette de LuxKeyb). La 27.23.0 avait déjà ouvert les jeux,
        // les cartes et le dictionnaire sans le clavier, mais tant qu'il
        // n'était pas activé la page d'installation passait devant : carte
        // « Configuration rapide » dépliée, clavier d'essai, correcteur, et
        // le mot du jour arrivait trois écrans plus bas. Tout cela descend
        // sous « Clavier installé », où le volet le garde entier.
        val clavierEndormi = isEnabled && !isSelected
        if (!isEnabled) {
            mainLayout.addView(carteEtapeClavier(A_ACTIVER))
            mainLayout.addView(createSpacing(16))
        } else if (clavierEndormi) {
            mainLayout.addView(carteEtapeClavier(A_CHOISIR))
            mainLayout.addView(createSpacing(16))
        }

        val cible: LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, enDp(12), 0, 0)
        }
        mainLayout.addView(creerAccueilDuJour())
        // Le correcteur était rangé dans le volet replié ci-dessous, que
        // personne ne rouvre une fois le clavier installé : un utilisateur
        // configuré ne le découvrait jamais. Android interdit de le choisir
        // à sa place, donc on le lui propose ici, jusqu'à ce qu'il le fasse
        // ou qu'il dise « plus tard ». Pas avant que le clavier soit prêt :
        // il y a déjà une chose à faire en tête de page.
        if (isEnabled && isSelected && !isSpellCheckerSelected() &&
            !onboardingPrefs().getBoolean(PREF_CORRECTEUR_ACCUEIL_MASQUE, false)) {
            mainLayout.addView(carteCorrecteurAccueil())
        }
        mainLayout.addView(createSpacing(8))
        mainLayout.addView(ligneReglagesClavier())
        mainLayout.addView(ligneConfiguration(cible, isEnabled && isSelected))
        mainLayout.addView(cible)
        mainLayout.addView(createSpacing(16))

        // Bandeau de réussite : le clavier est utilisable dès qu'il est
        // activé et sélectionné, avant même que l'utilisateur ait écrit quoi
        // que ce soit. Son texte le dit alors sans prétendre que la
        // configuration est terminée, sinon il contredirait l'anneau 2/3.
        if (isEnabled && isSelected) {
            cible.addView(createReadyBanner(aEcritUnMot()))
            cible.addView(createSpacing(12))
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
        // 1/3 ce que la carte du haut vient de dire.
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
        if (!isEnabled || !isSelected) {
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

            // L'accueil du jour mène déjà à la progression, et il est là dans
            // tous les cas depuis la 27.27.0 : cette carte ferait doublon.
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
     * L'accueil du jour, montré à tous, clavier installé ou non.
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
        // Le libellé est écrit à l'ouverture : la carte si elle se dessine,
        // le Dictionnaire sinon. Voir [devoilerLeMotDuJour].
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

        // 3. Les jeux, montrés plutôt que nommés : voir [bandeDesJeux].
        colonne.addView(bandeDesJeux())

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
     * La bande des jeux de l'accueil : les sept vignettes peintes, à faire
     * défiler, celle du voyage en tête (portée de LuxKeyb, dont l'accueil
     * ouvre sa rangée par le jeu du niveau en cours).
     *
     * Elle remplace la carte « Rejouer à … », qui disait le nom du dernier
     * jeu sous un emoji de manette : un nom à lire là où le hub, lui, montre
     * depuis la 27.9.0 des scènes peintes qui disent ce que chaque jeu
     * demande. Ce sont les mêmes vignettes qu'ici, à l'échelle d'une bande.
     *
     * L'ordre n'est pas figé, c'est le propos : le jeu de l'étape du voyage
     * vient d'abord, puis le dernier joué, puis l'ordre du hub. Rien ici ne
     * lit un actif ni le fichier d'usage, seulement deux préférences : un
     * onglet qui s'ouvre n'attend pas le disque.
     */
    private fun bandeDesJeux(): View {
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val bloc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = enDp(12) }
        }

        bloc.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(enDp(2), 0, enDp(2), enDp(8))
            addView(
                Matiere.surtitre(this@SettingsActivity, "Jouer"),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(texteAccueil("les huit jeux  ›", 14f, gris, gras = true).apply {
                setOnClickListener { ouvrirJeux() }
            })
        })

        // L'étape en cours du voyage, puis le dernier jeu joué, puis le hub.
        val etape = com.example.kreyolkeyboard.voyage.Voyage.let {
            it.etape(it.actuelle(this))?.jeu?.nom
        }
        val dernier = accueilPrefs().getString(PREF_DERNIER_JEU_NOM, null)
        val tous = jeuxDeLaBande.map { it.first }
        val ordre = (listOfNotNull(etape, dernier).filter { it in tous } + tous).distinct()

        val rangee = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(enDp(2), 0, enDp(2), enDp(4))
        }
        ordre.forEach { nom ->
            val scene = VignetteJeu.scenePour(nom) ?: return@forEach
            val couleur = jeuxDeLaBande.first { it.first == nom }.second
            rangee.addView(
                VignetteJeu(this, nom, scene, couleur).apply {
                    setOnClickListener { ouvrirJeux(nom) }
                },
                LinearLayout.LayoutParams(enDp(128), LinearLayout.LayoutParams.WRAP_CONTENT)
                    .apply { marginEnd = enDp(10) }
            )
        }
        bloc.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(rangee)
        })
        return bloc
    }

    /**
     * Les huit jeux de la bande, dans l'ordre du hub.
     *
     * Sept d'entre eux donnent leur nom et leur couleur par [JeuCarte], qui
     * est la source : seule la révision, qui n'est pas un jeu à cartes, est
     * écrite ici, avec le violet de sa tuile. Le hub (`GamesFragment.jeux`)
     * suit la même liste.
     */
    private val jeuxDeLaBande: List<Pair<String, Int>> by lazy {
        listOf(JEU_SONJE to Color.parseColor("#5E35B1")) +
            JeuCarte.JEUX.map { it.nom to it.couleur }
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
                    addView(boutonAccueil("Gagner une première carte", violet, Color.WHITE) {
                        ouvrirJeux()
                    })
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
    private fun creerBarreNiveau(
        motsDecouverts: Int,
        // Sur la bande de « Kréyòl an mwen », le fond est déjà sarcelle : la
        // barre s'y peint à l'envers, claire sur sombre, ou le chemin fait
        // se confondrait avec le fond et on ne verrait que ce qui reste.
        teinte: String = SARCELLE,
        creux: String = "#DDE6E7"
    ): View? {
        val index = getCurrentLevelIndex(motsDecouverts)
        if (index == CreoleLevels.MAX_INDEX) return null
        val seuils = calculateGaussianThresholds()
        val depuis = seuils[index]
        val etape = (seuils[index + 1] - depuis).coerceAtLeast(1)
        val fait = (motsDecouverts - depuis).coerceIn(0, etape)
        return ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = etape
            progress = fait
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(teinte))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(creux))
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

    /**
     * La ligne qui replie toute la configuration.
     *
     * [pret] dit si le clavier est activé **et** choisi : la coche et le mot
     * « installé » ne s'affichent que là. Avant la 27.27.0 cette ligne
     * n'existait que dans cet état ; elle porte maintenant la configuration
     * dans les trois, et annoncer « Clavier installé » à quelqu'un qui ne l'a
     * pas encore activé contredirait la carte juste au-dessus.
     */
    private fun ligneConfiguration(volet: LinearLayout, pret: Boolean): LinearLayout {
        val fleche = texteAccueil("›", 22f, Color.parseColor("#6B6B6B"))
        return carteAccueil(Color.WHITE).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(texteAccueil(if (pret) "✅" else "⌨️", 20f, Color.BLACK).apply {
                setPadding(0, 0, enDp(12), 0)
            })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil(
                    if (pret) "Clavier installé" else "Installer le clavier, pas à pas",
                    16f, Color.parseColor("#1C1C1C"), gras = true
                ))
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
            "L'onglet « Jé » réunit sept jeux de mots en kréyòl :\n" +
                    "• Mots Mêlés : retrouvez les mots cachés dans la grille.\n" +
                    "• Mots Mélangés : remettez les lettres dans l'ordre.\n" +
                    "• Mo an Karénaj : devinez le mot de 5 lettres en 6 essais.\n" +
                    "• Fraz a twou : complétez la phrase à laquelle il manque un mot.\n" +
                    "• Mokwaré : écrivez les mots dans la grille, d'après leur sens.\n" +
                    "• Mo an plas : casez les mots donnés dans la grille vide. Celui-là se " +
                    "joue même sans connaître le kréyòl, puisque les mots vous sont donnés.\n" +
                    "• Lyannaj : reliez les lettres d'un trait pour écrire les mots cachés.\n\n" +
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
                    "« Kréyòl an mwen », en haut de votre voyage. Sept niveaux culturels jalonnent le parcours : Pipirit, Ti moun, " +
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
     * bleu. Une carte dit maintenant l'état, le nom à chercher, et porte le
     * bouton ; les trois jalons et la note de papier qui montre la ligne
     * d'Android se déplient sous « Comment faire ? » (27.23.0), pour que
     * l'accueil du jour reste à l'écran.
     *
     * **La ligne dessinée ne porte ni bouton radio ni coche** : la liste
     * d'Android n'a pas la même forme d'un téléphone à l'autre. Ce qui ne
     * change pas, c'est le nom à chercher.
     */
    /**
     * La carte d'état du clavier, compacte, en tête de l'accueil (27.27.0,
     * demandée par le propriétaire sur la maquette de LuxKeyb).
     *
     * Une seule carte pour les deux étapes qui restent à faire, parce que
     * c'est le même geste à chaque fois : lire l'état, toucher un bouton,
     * reconnaître le nom du clavier dans l'écran d'Android.
     *
     * - [A_ACTIVER] : le clavier n'est pas encore autorisé dans Android ;
     * - [A_CHOISIR] : il l'est, mais un autre clavier s'ouvre quand on écrit.
     *
     * Ce qu'elle **ne fait pas** : remplacer la configuration détaillée, qui
     * reste entière sous « Clavier installé », et retarder l'accueil, qui la
     * suit dans les deux cas. Jusqu'à la 27.26.0 la page d'activation passait
     * devant tout le reste (carte « Configuration rapide », clavier d'essai,
     * correcteur) et il fallait la dérouler pour atteindre le mot du jour,
     * les jeux ou le magazine.
     */
    private fun carteEtapeClavier(etape: Int): LinearLayout {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val vert = "#27864D"

        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Le mode d'emploi, replié : depuis la 27.23.0 l'accueil suit cette
        // carte, et la page entière d'avant le repoussait hors de l'écran.
        val aide = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        val aActiver = etape == A_ACTIVER
        colonne.addView(Matiere.carte(this).apply {
            addView(texteAccueil(
                if (aActiver) "Votre clavier kréyòl n'est pas encore activé"
                else "Votre clavier kréyòl dort",
                20f, encre, gras = true
            ))
            addView(texteAccueil(
                if (aActiver)
                    "Android demande d'abord de l'autoriser, comme pour tout " +
                        "clavier. Vos autres claviers restent installés."
                else
                    "Un autre clavier s'ouvre quand vous écrivez. Dans la liste, " +
                        "touchez « ${getString(R.string.keyboard_name)} ».",
                16f, gris
            ).apply { setPadding(0, enDp(4), 0, enDp(8)) })
            addView(Button(this@SettingsActivity).apply {
                text = if (aActiver) "Activer le clavier kréyòl" else "Rechoisir le clavier kréyòl"
                textSize = 18f
                isAllCaps = false
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                background = Matiere.pilule(this@SettingsActivity, vert, 28f)
                stateListAnimator = null
                minHeight = enDp(56)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener {
                    if (aActiver) openKeyboardSettings() else openInputMethodPicker()
                }
            })
            addView(texteAccueil("Comment faire ?", 16f, Color.parseColor("#1565C0")).apply {
                gravity = Gravity.CENTER
                minHeight = enDp(48)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val ouvrir = aide.visibility != View.VISIBLE
                    aide.visibility = if (ouvrir) View.VISIBLE else View.GONE
                    text = if (ouvrir) "Refermer l'aide" else "Comment faire ?"
                }
            })
        })
        colonne.addView(aide)

        // Les trois jalons de l'activation. Le point plein marque celui qui
        // reste à faire : on voit d'un coup d'œil où l'on en est.
        aide.addView(LinearLayout(this).apply {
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
            if (aActiver) {
                jalon("À activer", 1)
                jalon("Puis à choisir", 2)
            } else {
                jalon("Installé", 0)
                jalon("À rechoisir", 1)
            }
            jalon("Correcteur", 2)
        })

        // La note de papier : la ligne à toucher, dessinée comme Android la
        // montrera. C'est la seule chose à retenir.
        aide.addView(Matiere.carte(this).apply {
            addView(texteAccueil(
                if (aActiver) "Dans l'écran qui s'ouvre, activez :"
                else "Dans la liste qui s'ouvre, touchez :",
                16f, encre
            ))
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
                addView(texteAccueil(getString(R.string.keyboard_name), 16f, encre))
            })
            addView(texteAccueil(
                if (aActiver)
                    "Android affiche ensuite un avertissement : il est le même " +
                        "pour tous les claviers, quel qu'en soit l'auteur."
                else
                    "Le nom peut être présenté différemment selon le téléphone. " +
                        "C'est le nom qui compte.",
                14f, gris
            ))
        })

        if (!aActiver) aide.addView(texteAccueil(
            "Sans passer par ici : touchez la petite icône de clavier en bas " +
                "de l'écran pendant que vous écrivez. Le même choix s'ouvre.",
            14f, gris
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, enDp(10), 0, enDp(18))
        })

        // Le clavier lui-même, endormi : la disposition par défaut en gris,
        // sous la page. Il est là, il attend.
        aide.addView(texteAccueil(if (aActiver) "Le voici" else "Il attend", 14f, gris).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 0, 0, enDp(10))
        })
        aide.addView(ClavierEndormi(this), LinearLayout.LayoutParams(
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
    
    /**
     * Le bandeau de « Kréyòl an mwen » : le nom de l'onglet, le niveau, la
     * barre jusqu'au palier suivant et les mots découverts, **sous** la carte
     * du voyage depuis la 27.36.0.
     *
     * Il est ce qui reste de la page de chiffres sur un onglet qui ouvre
     * maintenant sur le voyage, et il la rouvre entière d'une touche. Il ne
     * peut pas disparaître : la notification de niveau et la pastille de
     * l'icône visent précisément cet onglet ([LevelUpNotifier]), et sans lui
     * elles mèneraient à une carte qui ne dit pas le niveau.
     *
     * Il tient en une bande : le titre de 24 sp a disparu, parce que l'onglet
     * porte déjà le nom et que les 160 dp du bloc d'avant étaient pris sur la
     * carte, qui n'avait plus que 297 dp sur 923. Le nom revient sur la bande,
     * devant le palier, pour que la page se nomme encore.
     *
     * Les chiffres se lisent dans le fichier d'usage : ils arrivent en fond,
     * comme ceux de l'accueil, pour que la carte défile dès la première image.
     */
    fun bandeauNiveau(): View {
        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(12), enDp(10), enDp(12), enDp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val emoji = TextView(this).apply {
            textSize = 22f
            setPadding(0, 0, enDp(10), 0)
        }
        val nom = TextView(this).apply {
            text = "Kréyòl an mwen"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        val reste = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFDDEEEE.toInt())
        }
        // Les mots découverts passent à droite du palier : sous lui, la
        // phrase entière tombait sur deux lignes et la bande reprenait au
        // voyage ce qu'on venait de lui rendre.
        val compte = TextView(this).apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFDDEEEE.toInt())
        }
        val texte = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(
                    nom,
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                )
                addView(
                    compte,
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = enDp(8) }
                )
            })
            addView(reste)
        }
        val ligne = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = enDp(16).toFloat()
                setColor(Color.parseColor(SARCELLE))
            }
            setPadding(enDp(14), enDp(10), enDp(14), enDp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Mes chiffres"
            setOnClickListener { ouvrirLesChiffres() }
            addView(emoji)
            addView(texte)
            addView(TextView(this@SettingsActivity).apply {
                text = "›"
                textSize = 22f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(enDp(10), 0, 0, 0)
            })
        }
        colonne.addView(ligne)

        Thread {
            val stats = loadVocabularyStats()
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                val parts = getCurrentLevel(stats.wordsDiscovered).split(" ")
                emoji.text = parts[0]
                // Le nom de l'onglet reste sur la bande, devant le palier :
                // le titre de 24 sp qui le disait est parti avec la place
                // qu'il prenait sur la carte.
                val palier = if (parts.size > 1) parts.drop(1).joinToString(" ") else ""
                nom.text =
                    if (palier.isEmpty()) "Kréyòl an mwen" else "Kréyòl an mwen  ·  $palier"
                val pluriel = if (stats.wordsDiscovered > 1) "s" else ""
                compte.text = "${nombre(stats.wordsDiscovered)} mot$pluriel"
                compte.contentDescription =
                    "${nombre(stats.wordsDiscovered)} mot$pluriel découvert$pluriel"
                reste.text = phraseProgression(stats.wordsDiscovered)
                creerBarreNiveau(
                    stats.wordsDiscovered, teinte = Matiere.PAPIER, creux = "#0A5056"
                )?.let { barre ->
                    (barre.layoutParams as FrameLayout.LayoutParams).apply {
                        topMargin = enDp(7)
                        bottomMargin = enDp(1)
                    }
                    texte.addView(FrameLayout(this).apply { addView(barre) })
                }
                // L'utilisateur voit enfin sa progression : la pastille de
                // l'onglet et la notification ont rempli leur office.
                if (hasPendingLevelBadge()) {
                    gamificationPrefs().edit()
                        .putBoolean(PREF_LEVEL_BADGE_PENDING, false).apply()
                    if (::tabBar.isInitialized) tabBar.post { updateTabBar() }
                }
                LevelUpNotifier.clear(this)
                maybeCelebrateLevelUp(stats.wordsDiscovered, parts[0], palier)
            }
        }.start()
        return colonne
    }

    /** La page de chiffres entière, en plein écran, depuis le bandeau. */
    internal fun ouvrirLesChiffres() {
        SheetFragment.pour(SheetFragment.PAGE_CHIFFRES)
            .show(supportFragmentManager, "chiffres")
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
                // Configuration aboutie (idempotent)
                activity.onOnboardingCompleted()
            } else {
                activity.majBandeauInstallation()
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
    /**
     * « Kréyòl an mwen » : le voyage en pleine page, et le bandeau du niveau
     * sous lui (27.35.0 puis 27.36.0, demandés par le propriétaire).
     *
     * L'onglet enchaînait le niveau, le mot du jour et vos mots, et le voyage
     * y était une bande, cinq écrans plus bas. L'onglet répond à « où j'en suis
     * dans mon kréyòl », et la carte y répond mieux qu'un pourcentage : elle
     * prend la page et s'ouvre à l'étape où l'on en est.
     *
     * La 27.35.0 la mettait encore sous le bandeau, et mesure faite elle
     * n'avait que **297 dp sur les 923 de l'écran**, un tiers, parce que le
     * titre et la bande en prenaient 160 avant qu'elle commence (« la partie
     * vwayaj est trop courte », 2026-12-27). Le bandeau est donc passé
     * dessous, en une bande, et le voyage a pris les deux tiers : il porte
     * maintenant son titre et sa fiche d'étape posés sur la carte.
     *
     * Rien n'est perdu : [bandeauNiveau] garde le nom de l'onglet, le niveau,
     * la barre jusqu'au palier suivant et les mots découverts, et rouvre la
     * page de chiffres entière d'une touche.
     *
     * Le voyage n'a qu'une seule maison, celle-ci : la bannière du hub ne fait
     * que renvoyer à cet onglet, et il n'est plus un « ouvrable » du cadre des
     * jeux. Deux exemplaires vivants casseraient le retour et la rotation.
     *
     * Le tirer-pour-rafraîchir est parti avec les chiffres : au-dessus d'une
     * carte qu'on fait défiler il prenait le geste, et il rechargeait
     * l'activité entière.
     */
    class StatsFragment : Fragment() {
        private var bandeau: LinearLayout? = null

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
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

            // La carte d'abord, et le niveau sous elle (27.36.0) : la page
            // répond « où j'en suis dans mon kréyòl » par un chemin, pas par
            // un pourcentage, et le chemin avait 297 dp sur 923.
            val cadre = FrameLayout(activity).apply {
                id = R.id.conteneur_voyage
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
            }
            colonne.addView(cadre)

            bandeau = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                addView(activity.bandeauNiveau())
            }
            colonne.addView(bandeau)

            // Après une rotation, le système a restauré le voyage dans son
            // cadre, avec son étape : on ne le remplace pas.
            if (childFragmentManager.findFragmentById(R.id.conteneur_voyage) == null) {
                childFragmentManager.beginTransaction()
                    .add(
                        R.id.conteneur_voyage,
                        com.example.kreyolkeyboard.voyage.VoyageFragment()
                    )
                    .commit()
            }
            return colonne
        }

        /** Les mots découverts montent dès qu'on tape : le bandeau se refait. */
        override fun onResume() {
            super.onResume()
            val activity = activity as? SettingsActivity ?: return
            val hote = bandeau ?: return
            hote.removeAllViews()
            hote.addView(activity.bandeauNiveau())
        }

        override fun onDestroyView() {
            super.onDestroyView()
            bandeau = null
        }
    }

    /**
     * La page de chiffres entière, ouverte en plein écran par le bandeau de
     * « Kréyòl an mwen » : le niveau, le mot du jour, vos mots et vos titres,
     * tels que [createStatsContent] les écrit depuis la 27.7.0.
     */
    class ChiffresFragment : Fragment() {
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            return ScrollView(activity).apply {
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                isFillViewport = true
                addView(activity.createStatsContent())
            }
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
            layoutParams = LinearLayout.LayoutParams(enDp(100), enDp(142)).apply {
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

    /**
     * Le sachet déchiré, puis **la carte qui en sort, en grand**.
     *
     * Jusqu'en 27.38.0, le dos de la carte montait du sachet puis tout
     * s'effaçait : l'accueil revenait avec sa petite vignette, et la carte
     * qu'on venait de voir sortir ne se retournait jamais. Elle s'ouvre
     * maintenant d'elle-même ([ouvrirLaCarteDuJour]).
     *
     * La vignette lit les gloses, les exemples et le paysage, jamais sur le
     * fil principal : elle se prépare **pendant** la déchirure, pour que
     * l'accueil ne reparaisse pas entre le sachet et la carte. On attend donc
     * les deux, dans l'ordre où ils arrivent.
     */
    private fun dechirerLaPochette(
        carte: LinearLayout, tvMot: TextView, tvGlose: TextView, tvVersDico: TextView,
        zoneVignette: FrameLayout, zoneScellee: LinearLayout, zoneExtras: LinearLayout,
        vu: MotDuJourVu
    ) {
        val racine = findViewById<ViewGroup>(android.R.id.content) ?: return
        var dechiree = false
        var prete = false
        var vignette: View? = null
        // Appelée sur le fil principal seulement, par les deux chemins.
        fun reveler() {
            if (!dechiree || !prete || isFinishing || isDestroyed) return
            devoilerLeMotDuJour(
                carte, tvMot, tvGlose, tvVersDico, zoneVignette,
                zoneScellee, zoneExtras, vu, vignette
            )
            // Un mot sans carte dessinable s'affiche en texte sur l'accueil.
            if (vignette != null) ouvrirLaCarteDuJour()
        }
        com.example.kreyolkeyboard.carnet.Dechirure.poser(
            racine, 1, !com.example.kreyolkeyboard.carnet.Pochette.animationsReduites(this), vu.rarete,
            MotDuJour.TITRE_POCHETTE, picto = SachetMadras.PICTO
        ) {
            MotDuJour.marquerOuverte(this, vu.mot)
            dechiree = true
            reveler()
        }
        Thread {
            val v = vignetteDuMotDuJour(vu.mot)
            runOnUiThread {
                vignette = v
                prete = true
                reveler()
            }
        }.start()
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
        else {
            // Gardé pour le toucher : la carte s'ouvre en grand sans relire
            // les gloses, les exemples ni le carnet. Voir [ouvrirLaCarteDuJour].
            carteDuJour = contenu to (possedee != null)
            com.example.kreyolkeyboard.carnet.CarteCarnet.vignette(this, contenu, enDp(168))
        }
    } catch (e: Exception) {
        Log.e("SettingsActivity", "Vignette du mot du jour impossible", e)
        null
    }

    /**
     * La carte du mot du jour, prête à être ouverte, et si elle est déjà au
     * carnet. Remplie par [vignetteDuMotDuJour], sur le fil de fond.
     */
    @Volatile
    private var carteDuJour: Pair<com.example.kreyolkeyboard.carnet.ContenuCarte, Boolean>? = null

    /** Le lecteur de cartes ouvert depuis l'accueil, s'il y en a un. */
    private var lecteurDuJour: com.example.kreyolkeyboard.carnet.LecteurCartes? = null

    private val retourCarteDuJour = object : androidx.activity.OnBackPressedCallback(false) {
        override fun handleOnBackPressed() { lecteurDuJour?.fermer() }
    }

    /**
     * Toucher le mot du jour ouvre **sa carte**, en grand, comme le carnet
     * l'ouvrirait (27.26.0, demandé par le propriétaire). Elle menait à la
     * fiche du Dictionnaire ; cette fiche reste à un geste, par « Voir toute
     * la fiche » au dos de la carte.
     *
     * Deux cas, celui de la vignette qui est déjà à l'écran :
     *
     * - le mot **est au carnet** : c'est sa vraie carte, avec sa date, son
     *   numéro et sa révision ;
     * - il **n'y est pas** : la même carte en aperçu, sans provenance, sans
     *   numéro et sans partage, et son dos dit qu'elle reste à gagner. Le
     *   mot du jour n'entre pas au carnet, voir [vignetteDuMotDuJour].
     */
    private fun ouvrirLaCarteDuJour() {
        if (lecteurDuJour?.ouvert == true) return
        val (contenu, possedee) = carteDuJour ?: return
        val hote = findViewById<android.widget.FrameLayout>(android.R.id.content) ?: return
        lecteurDuJour = com.example.kreyolkeyboard.carnet.LecteurCartes(
            hote, listOf(contenu), 0,
            surFermeture = {
                lecteurDuJour = null
                retourCarteDuJour.isEnabled = false
            },
            surFicheComplete = { c ->
                lecteurDuJour?.fermer()
                rechercheDemandee = c.carte.forme
                allerAOnglet(TAB_DICO)
            },
            apercu = !possedee
        ).also {
            retourCarteDuJour.isEnabled = true
            it.ouvrir()
        }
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
        // Un mot sans carte dessinable (pas de glose) garde l'ancien chemin :
        // sa fiche du Dictionnaire.
        val saCarte = vignette != null && carteDuJour != null
        tvVersDico.text = if (saCarte) "Ouvrir la carte ›" else "Voir dans le dictionnaire ›"
        carte.contentDescription =
            if (saCarte) "Mot du jour, $mot. Ouvrir la carte."
            else "Mot du jour, $mot. Voir dans le dictionnaire."
        carte.setOnClickListener {
            if (saCarte) ouvrirLaCarteDuJour()
            else {
                rechercheDemandee = mot
                allerAOnglet(TAB_DICO)
            }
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
    
    /**
     * Fragment « Mots Mêlés », sur la table de jeu depuis la 27.21.0 (d'après
     * LuxKeyb 70.2.0 à 70.10.0) : une grille de tuiles sur son tapis violet, un
     * tracé qui s'étire comme un surligneur, et chaque mot trouvé garde sa propre
     * couleur, dans la grille comme dans la liste.
     *
     * Les indices, les bonus tirés au hasard et le carillon qui monte ne sont pas
     * portés, comme pour Fraz a twou : décision du propriétaire, 2026-12-24.
     */
    class WordSearchFragment : Fragment() {

        /**
         * Ce qui doit survivre à une rotation : la grille, ses mots trouvés et
         * le score (v23.0.0, repris de LuxKeyb 34.1.0). Tourner le téléphone
         * recrée l'écran ; le ViewModel survit à la recréation et disparaît avec
         * le jeu quand on le ferme.
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var puzzle: WordSearchPuzzle? = null
            /** Les rangs des mots trouvés, dans l'ordre : le dernier colore les cases partagées. */
            val ordre = mutableListOf<Int>()
            var score = 0
            /** Les tracés d'au moins deux cases qui n'ont rien donné, pour la précision du bilan. */
            var ratees = 0
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
            /** Tous les mots sont trouvés : pochette, puis bilan. */
            var finie = false
            /** Le joueur a refermé le bilan : une rotation ne le rouvre pas. */
            var bilanFerme = false
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var currentPuzzle: WordSearchPuzzle?
            get() = memoire.puzzle
            set(valeur) { memoire.puzzle = valeur }

        /** Ce que la grille en cours a versé au carnet, et ce qui y était neuf. */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null
        private var bilan: android.app.Dialog? = null
        private lateinit var gridView: GridView

        /** La gélule du tracé, par-dessus la grille. */
        private lateinit var gelule: Gelule
        private lateinit var wordsListContainer: LinearLayout
        private lateinit var tvProgres: TextView
        private lateinit var tvScore: TextView
        private lateinit var perles: Perles
        /** « Rejouer », une fois le bilan refermé. */
        private lateinit var btnSuite: Button

        /** Le violet des Mots Mêlés : 6,30:1 sous du blanc. */
        private val couleurJeu = Color.parseColor("#9C27B0")

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            return ScrollView(activity).apply {
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))

                val mainLayout = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    val enTete = TableDeJeu.enTete(
                        activity, "🎲 Mots Mêlés", couleurJeu,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = {
                            TableDeJeu.demanderNouvellePartie(
                                activity, memoire.ordre.isNotEmpty() && !memoire.finie
                            ) { generateNewPuzzle() }
                        }
                    )
                    addView(enTete)

                    // Les mots trouvés, une perle par mot, le score.
                    tvProgres = TableDeJeu.compteur(activity)
                    perles = Perles(activity, couleurJeu)
                    tvScore = TableDeJeu.compteur(activity, gras = true)
                    val progression = TableDeJeu.ligneProgression(activity, tvProgres, perles, tvScore)
                    addView(progression)

                    val deuxColonnes = DeuxColonnes.actives(activity)
                    val tapis = TableDeJeu.tapis(activity, couleurJeu)
                    gridView = GridView(activity).apply {
                        // La largeur utile : l'écran moins les marges du papier
                        // et du tapis.
                        val screenWidth = LargeurLecture.largeurEcran(activity)
                        val availableWidth = ((screenWidth - 2 * dp(16f)) *
                            (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)).toInt() - 2 * dp(12f) -
                            (if (deuxColonnes) dp(12f) else 0)
                        val espace = dp(4f)

                        // La grille est toujours 8x8
                        val gridSize = 8
                        var cellSize = (availableWidth - espace * (gridSize - 1)) / gridSize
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
                        val cote = cellSize * gridSize + espace * (gridSize - 1)
                        layoutParams = FrameLayout.LayoutParams(cote, cote)
                        stretchMode = GridView.STRETCH_COLUMN_WIDTH
                        verticalSpacing = espace
                        horizontalSpacing = espace
                        // Pas de reflet de sélection : la case se colore elle-même.
                        selector = ColorDrawable(Color.TRANSPARENT)

                        // Les touches se gèrent au niveau de la grille pour
                        // permettre le glissement d'une case à l'autre.
                        setOnTouchListener { view, event ->
                            parent?.requestDisallowInterceptTouchEvent(true)
                            val position = pointToPosition(event.x.toInt(), event.y.toInt())
                            val fini = event.action == android.view.MotionEvent.ACTION_UP ||
                                event.action == android.view.MotionEvent.ACTION_CANCEL
                            // Entre deux tuiles, seul le lâcher compte : le tracé
                            // s'arrête alors à sa dernière case.
                            if (fini || position != android.widget.AdapterView.INVALID_POSITION) {
                                (adapter as? WordSearchGridAdapter)?.handleTouchEvent(position, event, view)
                            }
                            if (fini) parent?.requestDisallowInterceptTouchEvent(false)
                            true
                        }
                    }
                    gelule = Gelule(activity, gridView)
                    tapis.addView(FrameLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            gridView.layoutParams.width, gridView.layoutParams.height
                        )
                        addView(gridView)
                        addView(gelule, FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                        ))
                    })
                    addView(tapis)

                    btnSuite = TableDeJeu.boutonPlein(activity, getString(R.string.bilan_rejouer), couleurJeu).apply {
                        (layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(12f)
                        visibility = View.GONE
                        setOnClickListener { generateNewPuzzle() }
                    }
                    addView(btnSuite)

                    // Les mots à trouver, avec leur sens, en carte blanche.
                    wordsListContainer = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
                        TableDeJeu.carte(this)
                        addView(TextView(activity).apply {
                            text = "Mots à trouver"
                            textSize = 14f
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                            setTypeface(null, Typeface.BOLD)
                            setPadding(dp(2f), 0, dp(2f), dp(4f))
                        })
                        addView(wordsListContainer)
                    })

                    // Tablette couchée : la grille à gauche, le reste à droite
                    // (v23.0.0, repris de LuxKeyb 34.1.0).
                    if (deuxColonnes) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(enTete, progression),
                            aGauche = listOf(tapis)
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
                        if (enCours == null) {
                            generateNewPuzzle()
                        } else {
                            displayPuzzle(enCours)
                            when {
                                !memoire.finie -> Unit
                                memoire.bilanFerme -> btnSuite.visibility = View.VISIBLE
                                // La pochette ne se rouvre pas : ses cartes sont au carnet.
                                else -> montrerLeBilan()
                            }
                        }
                    }
                }
            }
        }

        private fun texteDesRegles(): String =
            "Huit rangées de lettres cachent les mots de la liste, à l'horizontale, " +
                "à la verticale ou en diagonale. Posez le doigt sur la première lettre " +
                "d'un mot et glissez jusqu'à la dernière.\n\n" +
                "Le mot trouvé prend sa couleur, dans la grille comme dans la liste, " +
                "et rejoint votre carnet quand son sens est connu. Un tracé qui ne donne " +
                "rien s'efface : vous recommencez.\n\n" +
                "Chaque lettre d'un mot trouvé vaut dix points."

        private fun generateNewPuzzle() {
            try {
                val activity = requireActivity() as SettingsActivity

                // Une nouvelle grille repart d'un bilan vide : la pochette ne
                // doit montrer que ce que la partie qui vient de finir a donné.
                enleverPochette()
                gagnes.clear()
                neuves.clear()
                memoire.ordre.clear()
                memoire.score = 0
                memoire.ratees = 0
                memoire.finie = false
                memoire.bilanFerme = false
                btnSuite.visibility = View.GONE

                // Générer une nouvelle grille 8x8 avec des mots aléatoires du dictionnaire
                val puzzle = WordSearchGenerator.generatePuzzle(
                    context = activity,
                    theme = "kreyol", // Thème unique
                    gridSize = 8,
                    difficulty = WordSearchDifficulty.NORMAL
                )
                currentPuzzle = puzzle
                displayPuzzle(puzzle)

                Log.d("WordSearchFragment", "Nouvelle grille générée: ${puzzle.words.size} mots")

            } catch (e: Exception) {
                Log.e("WordSearchFragment", "Erreur génération: ${e.message}", e)
                // context (nullable) au lieu de requireContext() : si le fragment vient
                // justement d'être détaché, ce bloc catch ne doit pas planter à son tour.
                context?.let { Toast.makeText(it, "Erreur lors de la génération", Toast.LENGTH_SHORT).show() }
            }
        }

        private fun displayPuzzle(puzzle: WordSearchPuzzle) {
            val activity = requireActivity() as SettingsActivity
            val adapter = WordSearchGridAdapter(activity, puzzle) { position -> teinte(position) }
            gelule.effacer()
            adapter.gelule = gelule
            adapter.anime = !Pochette.animationsReduites(activity)
            adapter.setOnWordFoundListener { word -> onWordFound(word) }
            adapter.surTrace = { juste -> if (!juste) memoire.ratees++ }
            gridView.adapter = adapter
            gridView.numColumns = puzzle.gridSize
            displayWordsList(puzzle.words)
        }

        /**
         * Le rang du mot trouvé qui colore la case [position] : le dernier
         * trouvé, quand deux mots se croisent.
         */
        private fun teinte(position: Int): Int? {
            val grille = currentPuzzle ?: return null
            return memoire.ordre.lastOrNull {
                grille.words.getOrNull(it)?.cases(grille.gridSize)?.contains(position) == true
            }
        }

        private fun displayWordsList(words: List<WordSearchWord>) {
            wordsListContainer.removeAllViews()
            val activity = requireActivity() as SettingsActivity
            val d = { v: Float -> TableDeJeu.dp(activity, v) }

            val trouves = words.count { it.isFound }
            tvProgres.text = "$trouves / ${words.size} mots"
            perles.montrer(List(words.size) { if (it < trouves) Perles.Etat.JUSTE else Perles.Etat.A_VENIR }, -1)
            tvScore.text = "${memoire.score} pts"

            // Des puces blanches tant qu'on cherche, puis de la couleur que le
            // mot a dans la grille, barrées : la liste se lit d'un coup d'œil.
            //
            // La glose est montrée dès le départ, pas seulement une fois le
            // mot trouvé : la liste donne déjà le mot en toutes lettres,
            // elle ne cache rien. C'est en le cherchant dans la grille
            // qu'on a le temps de lire ce qu'il veut dire.
            words.forEachIndexed { rang, word ->
                val glose = TranslationDictionary.traduire(activity, word.canonical)
                val mot = word.word.uppercase()
                val debut = if (word.isFound) 2 else 0
                val ligne = SpannableString((if (word.isFound) "✓ " else "") + mot + (glose?.let { "  $it" } ?: ""))
                val finMot = debut + mot.length
                ligne.setSpan(StyleSpan(Typeface.BOLD), 0, finMot, 0)
                if (word.isFound) ligne.setSpan(android.text.style.StrikethroughSpan(), debut, finMot, 0)
                if (glose != null) {
                    ligne.setSpan(android.text.style.RelativeSizeSpan(0.9f), finMot, ligne.length, 0)
                    if (!word.isFound) ligne.setSpan(
                        ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)), finMot, ligne.length, 0
                    )
                }
                wordsListContainer.addView(TextView(activity).apply {
                    text = ligne
                    textSize = 15f
                    setPadding(d(12f), d(6f), d(12f), d(7f))
                    background = GradientDrawable().apply {
                        cornerRadius = d(16f).toFloat()
                        if (word.isFound) setColor(CouleursDesMots.fond(rang)) else {
                            setColor(Color.WHITE)
                            setStroke(d(1.5f), Color.parseColor(TableDeJeu.BORD_BLANC))
                        }
                    }
                    setTextColor(
                        if (word.isFound) CouleursDesMots.encre(rang) else Color.parseColor(TableDeJeu.ENCRE)
                    )
                    contentDescription = listOfNotNull(
                        word.canonical, glose, if (word.isFound) "trouvé" else null
                    ).joinToString(", ")
                }, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = d(3f); bottomMargin = d(3f) })
            }
        }

        private fun onWordFound(word: String) {
            val puzzle = currentPuzzle ?: return
            // Le tracé rend les lettres dans l'ordre des cases : un mot écrit à
            // rebours en ressort retourné.
            val rang = puzzle.words.indexOfFirst {
                !it.isFound && (it.word.equals(word, ignoreCase = true) ||
                    it.word.equals(word.reversed(), ignoreCase = true))
            }
            if (rang < 0) return
            val trouve = puzzle.words[rang]
            trouve.isFound = true
            memoire.ordre += rang
            encarter(trouve.canonical)

            val points = trouve.word.length * 10
            memoire.score += points
            (gridView.adapter as? BaseAdapter)?.notifyDataSetChanged()
            displayWordsList(puzzle.words)
            celebrer(trouve, rang, points)

            if (memoire.ordre.size == puzzle.words.size) {
                memoire.finie = true
                view?.let { v ->
                    for (t in listOf(0L, 85L, 170L)) Sensations.jouer(v, Sensations.Geste.GRILLE_FINIE, delai = t)
                }
                ouvrirPochette()
            } else {
                view?.let { Sensations.jouer(it, Sensations.Geste.MOT_TROUVE) }
            }
        }

        /**
         * Le mot trouvé, fêté là où il est : son étiquette « mot · sens » monte
         * au-dessus de lui dans sa couleur, et ses points vont au score.
         */
        private fun celebrer(mot: WordSearchWord, rang: Int, points: Int) {
            val ctx = context ?: return
            val glose = TranslationDictionary.traduire(ctx, mot.canonical)
            gridView.announceForAccessibility(listOfNotNull(mot.canonical, glose, "trouvé").joinToString(", "))
            if (Pochette.animationsReduites(ctx)) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            val boite = boiteDuMot(mot) ?: return
            val encre = CouleursDesMots.encre(rang)
            val d = resources.displayMetrics.density
            Gerbe.etiquette(hote, boite.centerX(), boite.top - 18 * d, Gerbe.motEtSens(mot.canonical, glose), encre, encre)
            Gerbe.envoler(hote, "+$points", android.graphics.RectF(
                // Les points partent de sous le mot, l'étiquette au-dessus.
                boite.left, boite.bottom + 34 * d, boite.right, boite.bottom + 34 * d
            ), tvScore)
        }

        /** La boîte d'un mot dans la fenêtre, de sa première à sa dernière case. */
        private fun boiteDuMot(mot: WordSearchWord): android.graphics.RectF? {
            val grille = currentPuzzle ?: return null
            return Gerbe.boite(mot.cases(grille.gridSize).map {
                gridView.getChildAt(it - gridView.firstVisiblePosition) ?: return null
            })
        }

        /**
         * Verse au carnet un mot **trouvé dans la grille**.
         *
         * Le mot était donné d'avance ici : ce qui se gagne n'est pas son sens
         * mais sa graphie, repérée lettre à lettre. C'est tout de même une
         * rencontre, et le carnet les garde toutes. La forme versée est celle
         * du dictionnaire, pas la capitale de la grille.
         */
        private fun encarter(forme: String) {
            val ctx = context ?: return
            if (forme.isBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.MOTS_MELES)) neuves.add(forme)
            gagnes.add(forme)
        }

        /** La pochette, une fois la grille complète. */
        private fun ouvrirPochette() {
            val grille = currentPuzzle
            context?.let {
                com.example.kreyolkeyboard.voyage.Voyage.surPartieFinie(it, JeuCarte.MOTS_MELES, null, gagnes.size)
            }
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MOTS_MELES,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { currentPuzzle === grille },
                surVue = { pochette = it },
                surFin = { if (isAdded && currentPuzzle === grille) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            val ctx = context ?: return
            val total = currentPuzzle?.words?.size ?: return
            bilan?.dismiss()
            bilan = BilanPartie.montrer(
                context = ctx,
                titre = "Bravo !",
                message = "Vous avez trouvé tous les mots de la grille.",
                score = null,
                sur = null,
                cases = listOf(
                    BilanPartie.Case("${memoire.score}", getString(R.string.bilan_points)),
                    BilanPartie.Case(
                        "${BilanPartie.precision(total, memoire.ratees)}\u00A0%", getString(R.string.bilan_precision)
                    ),
                    BilanPartie.Case("${neuves.size}", getString(R.string.bilan_cartes_neuves))
                ),
                mots = gagnes.map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it).orEmpty()) },
                relire = null,
                rejouer = { if (isAdded) generateNewPuzzle() },
                fermer = {
                    memoire.bilanFerme = true
                    if (isAdded && view != null) btnSuite.visibility = View.VISIBLE
                },
                couleur = couleurJeu
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            super.onDestroyView()
            bilan?.dismiss()
            bilan = null
            enleverPochette()
        }
    }
    
    /**
     * Fragment « Mots Mélangés », sur la table de jeu depuis la 27.21.0 (d'après
     * LuxKeyb 71.4.0) : des lettres de bois qu'on touche ou qu'on glisse dans les
     * creux du mot. La dernière posée, le mot se vérifie seul ; s'il n'est pas
     * juste, la rangée se secoue, les lettres reviennent, et l'on réessaie.
     *
     * Le sens n'arrive qu'une fois le mot reconstitué, à l'inverse de LuxKeyb :
     * le donner avant reviendrait ici à donner la réponse.
     */
    class WordScrambleFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var tvScore: TextView
        private lateinit var tvWordNumber: TextView
        private lateinit var perles: Perles
        private lateinit var tvSens: TextView
        /** Les creux du mot, sur une seule rangée : un mot coupé en deux ne se lit plus. */
        private lateinit var rangeeReponse: LinearLayout
        /** Les lettres de bois, cinq par rangée. */
        private lateinit var lettres: LinearLayout
        private lateinit var actions: LinearLayout
        /** « Mot suivant » pour un lecteur d'écran, « Rejouer » après le bilan. */
        private lateinit var btnSuite: Button

        private val creux = mutableListOf<TextView>()
        private val tuiles = mutableListOf<TextView>()

        /** Le mot suivant, programmé après un mot trouvé ou passé. */
        private var avance: Runnable? = null

        /** La réponse fausse se secoue : les gestes attendent qu'elle se vide. */
        private var enSecousse = false
        private var pochette: View? = null
        private var bilan: android.app.Dialog? = null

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
            val perles = mutableListOf<Perles.Etat>()
            /** Le mot en cours est trouvé, ou montré après « Passer » : le suivant va venir. */
            var resolu = false
            var montre = false
            /** Le mot en cours a connu un essai faux, et le les cases données par un indice. */
            var essaiSurMot = false
            val indicesSurMot = mutableSetOf<Int>()
            /** Les indices de toute la manche, pour le bilan. */
            var indices = 0
            var finie = false
            var bilanFerme = false
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private val currentWord get() = memoire.currentWord
        private val scrambledLetters get() = memoire.scrambledLetters
        private val currentAnswer get() = memoire.currentAnswer
        private val selectedPositions get() = memoire.selectedPositions
        private val gameWords get() = memoire.gameWords
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves

        /** Le bleu des Mots Mélangés, dans la version qui porte du texte (5,75:1 sur blanc). */
        private val couleurJeu = Color.parseColor("#1565C0")

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
                clipChildren = false
            }

            colonne.addView(TableDeJeu.enTete(
                activity, "🔤 Mots Mélangés", couleurJeu,
                regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                nouvelle = { demanderNouvellePartie() }
            ))

            tvWordNumber = TableDeJeu.compteur(activity)
            perles = Perles(activity, couleurJeu)
            tvScore = TableDeJeu.compteur(activity, gras = true)
            colonne.addView(TableDeJeu.ligneProgression(activity, tvWordNumber, perles, tvScore))

            // Le tapis : la consigne, qui laisse la place au sens, les creux du
            // mot, puis les lettres de bois à y poser.
            val tapis = TableDeJeu.tapis(activity, couleurJeu).apply {
                // Un mot trouvé, un toucher sur la table appelle le suivant.
                setOnClickListener { passer() }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            tvSens = TextView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(14f) }
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                setPadding(dp(14f), dp(7f), dp(14f), dp(7f))
                background = GradientDrawable().apply {
                    cornerRadius = dp(16f).toFloat()
                    setColor(Color.WHITE)
                    setStroke(dp(1f), Color.parseColor(TableDeJeu.FILET))
                }
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }
            tapis.addView(tvSens)
            rangeeReponse = LinearLayout(activity).apply { gravity = Gravity.CENTER }
            tapis.addView(rangeeReponse)
            // Un filet sépare la réponse des lettres à poser.
            tapis.addView(View(activity).apply {
                setBackgroundColor(TableDeJeu.teinte(couleurJeu, 0.2f))
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1f)).apply {
                topMargin = dp(16f); bottomMargin = dp(16f)
            })
            lettres = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                clipChildren = false
                clipToPadding = false
            }
            tapis.addView(lettres, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            colonne.addView(tapis)

            // Les actions, en pilules cernées : aucune ne s'impose.
            actions = LinearLayout(activity).apply {
                listOf<Pair<String, () -> Unit>>(
                    "Effacer" to { if (peutJouer()) clearAnswer() },
                    "Indice" to { showHint() },
                    "Passer" to { skipWord() }
                ).forEachIndexed { i, (nom, action) ->
                    addView(
                        TableDeJeu.boutonContour(activity, nom, couleurJeu).apply { setOnClickListener { action() } },
                        LinearLayout.LayoutParams(0, dp(48f), 1f).apply { if (i > 0) marginStart = dp(8f) }
                    )
                }
            }
            colonne.addView(actions)

            btnSuite = TableDeJeu.boutonPlein(activity, getString(R.string.bilan_rejouer), couleurJeu).apply {
                visibility = View.GONE
            }
            colonne.addView(btnSuite)

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                addView(colonne)
                post {
                    // Même précaution que WordSearchFragment.generateNewPuzzle() :
                    // ce post() peut s'exécuter après que l'utilisateur a changé
                    // d'onglet, auquel cas le fragment n'est plus attaché.
                    if (isAdded && rootView != null) {
                        if (gameWords.isEmpty()) startNewGame() else reprendre()
                    }
                }
            }
            return rootView!!
        }

        private fun texteDesRegles(): String =
            "Les lettres d'un mot kréyòl sont mélangées ; la première et la dernière " +
                "sont déjà à leur place. Touchez les autres dans l'ordre, ou glissez-les " +
                "dans le mot. Touchez une lettre posée pour la reprendre.\n\n" +
                "Le mot se vérifie seul quand il est complet. S'il n'est pas juste, les " +
                "lettres reviennent et vous réessayez.\n\n" +
                "Un mot trouvé vaut 100 points et rejoint votre carnet, avec son sens. " +
                "Un indice pose une lettre et coûte 20 points. Un mot passé, ou dont " +
                "toutes les lettres ont été données, ne donne pas de carte."

        private fun demanderNouvellePartie() {
            val commencee = !memoire.finie && gameWords.isNotEmpty() &&
                (memoire.currentWordIndex > 0 || memoire.resolu || selectedPositions.isNotEmpty())
            // Le mot suivant n'arrive pas pendant que la question est posée.
            annulerAvance()
            TableDeJeu.demanderNouvellePartie(
                requireContext(), commencee,
                reprise = { if (isAdded && memoire.resolu && !memoire.finie) programmerAvance() }
            ) { startNewGame() }
        }

        private fun startNewGame() {
            annulerAvance()
            enSecousse = false
            enleverPochette()
            memoire.score = 0
            memoire.currentWordIndex = 0
            memoire.wordsCorrect = 0
            memoire.indices = 0
            memoire.finie = false
            memoire.bilanFerme = false
            gagnes.clear()
            neuves.clear()

            memoire.gameWords = com.example.kreyolkeyboard.wordscramble.WordScrambleData
                .loadWords(requireContext(), memoire.difficulty)
            if (gameWords.isEmpty()) {
                Toast.makeText(requireContext(), "Erreur de chargement", Toast.LENGTH_SHORT).show()
                return
            }
            memoire.perles.clear()
            repeat(gameWords.size) { memoire.perles += Perles.Etat.A_VENIR }
            loadNextWord()
        }

        private fun loadNextWord() {
            if (memoire.currentWordIndex >= gameWords.size) {
                endGame()
                return
            }
            memoire.currentWord = gameWords[memoire.currentWordIndex]
            memoire.resolu = false
            memoire.montre = false
            memoire.essaiSurMot = false
            memoire.indicesSurMot.clear()
            viderLaReponse()
            // La première et la dernière lettre sont données : seul l'intérieur
            // se mélange.
            memoire.scrambledLetters = com.example.kreyolkeyboard.wordscramble.WordScrambleData
                .scrambleWord(currentWord.substring(1, currentWord.length - 1))
            afficherMot()
        }

        /** La réponse vierge, première et dernière lettre du mot en place. */
        private fun viderLaReponse() {
            currentAnswer.clear()
            selectedPositions.clear()
            currentWord.forEachIndexed { i, c ->
                currentAnswer.add(if (i == 0 || i == currentWord.length - 1) c else null)
            }
        }

        /** Redessine la manche qu'une rotation a laissée en mémoire. */
        private fun reprendre() {
            afficherMot()
            when {
                !memoire.finie -> if (memoire.resolu) programmerAvance()
                memoire.bilanFerme -> proposerDeRejouer()
                // La pochette ne se rouvre pas : ses cartes sont au carnet.
                else -> montrerLeBilan()
            }
        }

        /**
         * Dessine le mot en cours tel que la partie le tient : creux, lettres
         * mêlées, lettres déjà placées, score. Séparé de [loadNextWord] pour qu'une
         * rotation redessine le même mot au lieu d'en tirer un autre.
         */
        private fun afficherMot() {
            val ctx = requireContext()
            val dp = { v: Float -> TableDeJeu.dp(ctx, v) }
            actions.visibility = if (memoire.finie) View.GONE else View.VISIBLE
            btnSuite.visibility = View.GONE

            // Tout le mot sur une rangée : les cases se serrent s'il est long.
            rangeeReponse.removeAllViews()
            creux.clear()
            val largeur = minOf(LargeurLecture.largeurEcran(ctx), dp(LargeurLecture.MAX_DP.toFloat())) -
                2 * dp(16f) - 2 * dp(12f)
            val ecart = if (currentWord.length > 7) dp(3f) else dp(5f)
            val cote = minOf(dp(52f), (largeur - ecart * (currentWord.length - 1)) / currentWord.length)
            currentWord.indices.forEach { i ->
                val case = lettre(ctx, minOf(26f, cote / resources.displayMetrics.density * 0.52f))
                case.setOnClickListener { removeLetterFromAnswer(i) }
                creux += case
                rangeeReponse.addView(case, LinearLayout.LayoutParams(cote, minOf(dp(60f), cote * 60 / 52)).apply {
                    if (i > 0) marginStart = ecart
                })
            }

            lettres.removeAllViews()
            tuiles.clear()
            scrambledLetters.indices.chunked(5).forEachIndexed { r, rang ->
                val ligne = LinearLayout(ctx).apply {
                    gravity = Gravity.CENTER
                    clipChildren = false
                    clipToPadding = false
                }
                rang.forEachIndexed { k, i ->
                    val tuile = lettre(ctx, 26f)
                    Glisser.brancher(
                        tuile,
                        cible = { Gerbe.boite(creux) },
                        survol = {},
                        poser = { addLetterToAnswer(i) },
                        actif = { peutJouer() && i !in selectedPositions },
                        prise = {}
                    )
                    tuiles += tuile
                    ligne.addView(tuile, LinearLayout.LayoutParams(dp(52f), dp(60f)).apply {
                        if (k > 0) marginStart = dp(6f)
                    })
                }
                lettres.addView(ligne, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { if (r > 0) topMargin = dp(8f) })
            }

            tvWordNumber.text = "Mot ${minOf(memoire.currentWordIndex + 1, gameWords.size)} / ${gameWords.size}"
            peindre()
        }

        private fun lettre(ctx: Context, taille: Float) = TextView(ctx).apply {
            gravity = Gravity.CENTER
            textSize = taille
            setTypeface(null, Typeface.BOLD)
            includeFontPadding = false
        }

        /** Repeint les creux, les tuiles, la consigne ou le sens, les perles et le score. */
        private fun peindre() {
            val ctx = requireContext()
            val dp = { v: Float -> TableDeJeu.dp(ctx, v) }
            val derniere = currentWord.length - 1
            creux.forEachIndexed { i, case ->
                val c = currentAnswer.getOrNull(i)
                val donnee = i == 0 || i == derniere
                val trouve = memoire.resolu && !memoire.montre
                case.text = c?.uppercase() ?: ""
                case.background = when {
                    c == null -> TableDeJeu.creux(ctx)
                    // Le mot trouvé : vert pâle, encre vert foncé (5,85:1).
                    trouve -> TableDeJeu.tuile(ctx, Color.parseColor("#C8E6C9"))
                    // Donnée d'avance ou montrée : gravée dans son creux.
                    donnee || memoire.montre -> TableDeJeu.creux(ctx)
                    else -> TableDeJeu.bois(ctx)
                }
                case.setTextColor(Color.parseColor(when {
                    trouve -> "#1B5E20"
                    donnee || memoire.montre -> TableDeJeu.GRAVEE
                    else -> TableDeJeu.ENCRE_BOIS
                }))
                // Après le fond, qui remet le rembourrage à zéro.
                case.setPadding(0, 0, 0, dp(3f))
                case.isClickable = c != null && !donnee && !memoire.resolu
                case.contentDescription = c?.uppercase() ?: "case vide"
            }
            tuiles.forEachIndexed { i, tuile ->
                val prise = i in selectedPositions || memoire.resolu
                Glisser.remettre(tuile)
                tuile.background = if (prise) TableDeJeu.creux(ctx) else TableDeJeu.bois(ctx)
                tuile.text = if (prise) "" else scrambledLetters[i].uppercase()
                tuile.setTextColor(Color.parseColor(TableDeJeu.ENCRE_BOIS))
                tuile.setPadding(0, 0, 0, dp(3f))
                tuile.importantForAccessibility =
                    if (prise) View.IMPORTANT_FOR_ACCESSIBILITY_NO else View.IMPORTANT_FOR_ACCESSIBILITY_YES
            }
            val sens = TranslationDictionary.traduire(ctx, currentWord)
            tvSens.text = if (memoire.resolu) Gerbe.motEtSens(
                currentWord, sens, if (memoire.montre) null else Color.parseColor(Encres.VERT)
            )
                else "Remettez les lettres dans l'ordre"
            tvScore.text = "${memoire.score} pts"
            perles.montrer(memoire.perles.toList(), if (memoire.resolu) -1 else memoire.currentWordIndex)
        }

        private fun peutJouer(): Boolean =
            gameWords.isNotEmpty() && !memoire.resolu && !memoire.finie && !enSecousse

        private fun addLetterToAnswer(position: Int) {
            if (!peutJouer() || position in selectedPositions) return
            val emptyIndex = currentAnswer.indexOfFirst { it == null }
            if (emptyIndex == -1) return
            currentAnswer[emptyIndex] = scrambledLetters[position]
            selectedPositions.add(position)
            peindre()
            if (!Pochette.animationsReduites(requireContext())) Gerbe.sauter(creux[emptyIndex])
            // La dernière lettre posée, le mot se vérifie seul.
            if (currentAnswer.all { it != null }) validateAnswer()
            else view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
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
            if (!peutJouer() || position <= 0 || position >= derniere) return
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
            view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
            peindre()
        }

        private fun validateAnswer() {
            val racine = view ?: return
            val answer = currentAnswer.filterNotNull().joinToString("")
            if (!answer.equals(currentWord, ignoreCase = true)) {
                // Ni rouge ni son : la rangée se secoue, on réessaie.
                memoire.essaiSurMot = true
                Sensations.jouer(racine, Sensations.Geste.ESSAI_RATE)
                racine.announceForAccessibility("Ce n'est pas encore le mot.")
                secouer()
                return
            }

            memoire.score += 100
            memoire.wordsCorrect++
            // Un mot dont chaque lettre a été donnée a été montré, pas trouvé.
            if (memoire.indicesSurMot.size < scrambledLetters.size) encarter(currentWord)
            memoire.perles[memoire.currentWordIndex] =
                if (memoire.essaiSurMot || memoire.indicesSurMot.isNotEmpty()) Perles.Etat.APRES_ESSAI else Perles.Etat.JUSTE
            memoire.resolu = true
            Sensations.jouer(racine, Sensations.Geste.MOT_TROUVE)
            peindre()
            recompenser()
            programmerAvance()
        }

        private fun secouer() {
            if (Pochette.animationsReduites(requireContext())) { clearAnswer(); return }
            enSecousse = true
            val mot = memoire.currentWordIndex
            val d = resources.displayMetrics.density
            android.animation.ObjectAnimator.ofFloat(
                rangeeReponse, View.TRANSLATION_X, 0f, -10 * d, 8 * d, -5 * d, 0f
            ).apply {
                duration = 300
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        if (!enSecousse) return
                        enSecousse = false
                        if (isAdded && rootView != null && mot == memoire.currentWordIndex) clearAnswer()
                    }
                })
                start()
            }
        }

        /** La gerbe de papier au mot, et ses points qui vont au score. */
        private fun recompenser() {
            if (Pochette.animationsReduites(requireContext())) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            val boite = Gerbe.boite(creux) ?: return
            Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
            Gerbe.envoler(hote, "+100", boite, tvScore)
        }

        /**
         * Le mot suivant vient seul, plus tard quand un sens est à lire ; un
         * toucher sur la table l'appelle plus tôt. Avec un lecteur d'écran, rien
         * ne bouge sans qu'on le demande : un bouton prend la place.
         */
        private fun programmerAvance() {
            annulerAvance()
            if ((context?.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)
                    ?.isTouchExplorationEnabled == true) {
                btnSuite.text = "Mot suivant"
                btnSuite.setOnClickListener { motSuivant() }
                btnSuite.visibility = View.VISIBLE
                return
            }
            val r = Runnable {
                avance = null
                if (isAdded && memoire.resolu) motSuivant()
            }
            avance = r
            rootView?.postDelayed(r, 2_400L)
        }

        private fun annulerAvance() {
            avance?.let { rootView?.removeCallbacks(it) }
            avance = null
        }

        private fun passer() {
            if (avance != null) motSuivant()
        }

        private fun motSuivant() {
            annulerAvance()
            if (!memoire.resolu || memoire.finie) return
            memoire.currentWordIndex++
            loadNextWord()
        }

        /** « Passer » montre le mot et son sens, sans point ni carte. */
        private fun skipWord() {
            if (avance != null) { motSuivant(); return }
            if (!peutJouer()) return
            currentAnswer.clear()
            currentWord.forEach { currentAnswer.add(it) }
            memoire.montre = true
            memoire.resolu = true
            peindre()
            programmerAvance()
        }

        private fun showHint() {
            if (!peutJouer()) return
            // Une lettre mal placée avant elle rendrait l'indice inutile : il se
            // pose après les lettres justes, et reprend les autres.
            val fausse = currentAnswer.indices.firstOrNull { i ->
                currentAnswer[i] != null && !currentAnswer[i].toString().equals(currentWord[i].toString(), ignoreCase = true)
            }
            if (fausse != null) while (currentAnswer[fausse] != null) {
                val avant = selectedPositions.size
                removeLetterFromAnswer(fausse)
                if (selectedPositions.size == avant) return
            }
            val firstEmpty = currentAnswer.indexOfFirst { it == null }
            if (firstEmpty == -1) return
            // La tuile se cherche par son **rang**, jamais par sa lettre : un mot
            // à lettre double (`manyòkann`, deux N) bloquait sinon la partie, la
            // première des jumelles étant toujours celle qu'on trouvait.
            val posInScrambled = scrambledLetters.indices.firstOrNull { rang ->
                scrambledLetters[rang] == currentWord[firstEmpty] && rang !in selectedPositions
            } ?: return
            memoire.indicesSurMot += firstEmpty
            memoire.indices++
            memoire.score -= 20
            addLetterToAnswer(posInScrambled)
        }

        private fun clearAnswer() {
            viderLaReponse()
            peindre()
        }

        /**
         * La fin de manche : les cartes d'abord, le bilan ensuite. Les cartes se
         * regardent, puis le score se lit.
         */
        private fun endGame() {
            val manche = gameWords
            memoire.finie = true
            context?.let {
                com.example.kreyolkeyboard.voyage.Voyage.surPartieFinie(
                    it, JeuCarte.MOTS_MELANGES, null, gagnes.size
                )
            }
            // La table garde le dernier mot jusqu'à la prochaine partie.
            memoire.currentWordIndex = gameWords.size - 1
            actions.visibility = View.GONE
            btnSuite.visibility = View.GONE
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
            val ctx = context ?: return
            val n = memoire.wordsCorrect
            bilan?.dismiss()
            bilan = BilanPartie.montrer(
                context = ctx,
                titre = if (n * 2 >= gameWords.size) "Bravo !" else "Encore un effort",
                message = when (n) {
                    gameWords.size -> "Tous les mots remis dans l'ordre."
                    0 -> "Aucun mot remis dans l'ordre cette fois."
                    1 -> "Un mot remis dans l'ordre."
                    else -> "$n mots remis dans l'ordre."
                },
                score = n,
                sur = gameWords.size,
                cases = listOf(
                    BilanPartie.Case("${memoire.score}", getString(R.string.bilan_points)),
                    BilanPartie.Case("${memoire.indices}", getString(R.string.bilan_indices)),
                    BilanPartie.Case("${neuves.size}", getString(R.string.bilan_cartes_neuves))
                ),
                // Les dix mots, passés compris : le sens se relit de toute façon.
                mots = gameWords.map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it).orEmpty()) },
                relire = null,
                rejouer = { if (isAdded) startNewGame() },
                fermer = {
                    memoire.bilanFerme = true
                    if (isAdded && rootView != null) proposerDeRejouer()
                },
                couleur = couleurJeu
            )
        }

        private fun proposerDeRejouer() {
            btnSuite.text = getString(R.string.bilan_rejouer)
            btnSuite.setOnClickListener { startNewGame() }
            btnSuite.visibility = View.VISIBLE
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
            annulerAvance()
            // Une secousse interrompue par une rotation ne doit pas laisser un
            // mot faux et complet, que plus rien ne vérifierait.
            if (enSecousse) { enSecousse = false; viderLaReponse() }
            bilan?.dismiss()
            bilan = null
            enleverPochette()
            creux.clear()
            tuiles.clear()
            rootView = null
        }
    }

    /**
     * Fragment « Mo an Karénaj » : deviner un mot kréyòl de 5 lettres en 6 essais.
     *
     * Sur la table de jeu depuis la 27.21.0 (d'après LuxKeyb 68.0.0) : les lettres
     * s'écrivent directement dans la rangée en cours, le champ de saisie ne se
     * voit plus ; validées, elles se retournent une à une. Les rouleaux, la série
     * de jours et le tirage au sort de LuxKeyb ne sont pas portés.
     */
    class MoKarenajFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var gridBoard: LinearLayout
        private lateinit var editGuess: EditText
        private lateinit var btnSubmit: Button
        private lateinit var tvAttempts: TextView
        private lateinit var perles: Perles
        private lateinit var tvMessage: TextView
        private lateinit var tvInvite: TextView
        private lateinit var legendContainer: LinearLayout

        /** Une case de la grille : son cadre, sa lettre et le signe de son coin. */
        private class Case(val cadre: FrameLayout, val lettre: TextView, val signe: TextView)

        /** Les cases de la rangée en cours, que la frappe remplit. */
        private var ligneEnCours: List<Case> = emptyList()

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
            var gagnee = false
            /** Les tuiles du dernier essai se retournent : la fin reste à jouer. */
            var finEnAttente = false
            /** La carte gagnée n'était pas encore au carnet. */
            var neuve = false
            var bilanFerme = false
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
        private var bilan: android.app.Dialog? = null
        private var gameOver: Boolean
            get() = memoire.gameOver
            set(valeur) { memoire.gameOver = valeur }
        private val rows get() = memoire.rows
        private val letterBestState get() = memoire.letterBestState

        /** Le vert du jeu : 5,13:1 sous du blanc. */
        private val couleurJeu = Color.parseColor(Encres.VERT)

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
            }

            colonne.addView(TableDeJeu.enTete(
                activity, "🟩 Mo an Karénaj", couleurJeu,
                regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                nouvelle = {
                    TableDeJeu.demanderNouvellePartie(activity, currentAttempt > 0 && !gameOver) { startNewGame() }
                }
            ))

            tvAttempts = TableDeJeu.compteur(activity)
            perles = Perles(activity, couleurJeu)
            colonne.addView(TableDeJeu.ligneProgression(activity, tvAttempts, perles, Space(activity)))

            // La grille des essais, sur son tapis : un simple LinearLayout,
            // pas une GridView. Une GridView (AbsListView) vole le geste de scroll
            // vertical à la ScrollView parente même quand elle est en lecture seule.
            val tapis = TableDeJeu.tapis(activity, couleurJeu)
            gridBoard = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                // Les tuiles du mot trouvé grandissent un instant : rien ne les rogne.
                clipChildren = false
                clipToPadding = false
                // Les cases ne s'étirent pas sur une tablette.
                layoutParams = LinearLayout.LayoutParams(
                    minOf(LargeurLecture.largeurEcran(activity) - 2 * dp(16f) - 2 * dp(12f), dp(400f)),
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            tapis.addView(gridBoard)
            tvInvite = TextView(activity).apply {
                text = "Maké mo la isit, an ${MoKarenajData.WORD_LENGTH} lèt"
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                setPadding(0, dp(4f), 0, 0)
            }
            tapis.addView(tvInvite)
            // On écrit avec le clavier du téléphone : toucher le tapis l'ouvre.
            tapis.setOnClickListener { ouvrirLeClavier() }
            colonne.addView(tapis)

            // Les lettres déjà jouées, en petites tuiles : juste sous la grille,
            // pour rester visibles au-dessus du clavier.
            legendContainer = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
            colonne.addView(LinearLayout(activity).apply {
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8f) }
                minimumHeight = dp(36f)
                addView(TextView(activity).apply {
                    text = "Lèt ou ja maké :"
                    textSize = 13f
                    setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                    setPadding(0, 0, dp(8f), 0)
                })
                addView(HorizontalScrollView(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    isHorizontalScrollBarEnabled = false
                    addView(legendContainer)
                })
            })

            // Le champ reste, mais ne se voit plus : c'est lui qui reçoit le
            // clavier, et ses lettres s'écrivent dans la rangée en cours.
            editGuess = EditText(activity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
                alpha = 0f
                background = null
                isCursorVisible = false
                setPadding(0, 0, 0, 0)
                hint = "Maké mo la isit, an ${MoKarenajData.WORD_LENGTH} lèt"
                // Pas de filtre de longueur : il coupait à cinq lettres, sans rien
                // dire, le mot plus long écrit d'un bloc par une suggestion. Le
                // mot trop long est dit sous la grille.
                setSingleLine(true)
                isAllCaps = true // après setSingleLine() : sinon la transformation majuscules est écrasée
                imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE or
                    android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI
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
                addTextChangedListener(object : android.text.TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, debut: Int, avant: Int, apres: Int) {}
                    override fun onTextChanged(s: CharSequence?, debut: Int, avant: Int, nombre: Int) {}
                    override fun afterTextChanged(s: android.text.Editable?) {
                        dire(if (saisie().length > MoKarenajData.WORD_LENGTH) motTropLongOuCourt() else null)
                        ecrireLaLigne()
                    }
                })
            }
            colonne.addView(editGuess)

            // Le refus s'écrit sous la grille et y reste jusqu'à la frappe
            // suivante : les yeux y sont, pas en haut de la fenêtre.
            tvMessage = TextView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8f) }
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
                visibility = View.GONE
            }
            colonne.addView(tvMessage)

            btnSubmit = TableDeJeu.boutonPlein(activity, "Valider", couleurJeu)
            colonne.addView(btnSubmit)

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                addView(colonne)
                post {
                    // Même précaution que les autres jeux : si l'utilisateur a déjà
                    // changé d'onglet, le fragment n'est plus attaché.
                    if (isAdded && rootView != null) {
                        if (targetWord.isEmpty()) startNewGame() else reprendre()
                    }
                }
            }
            return rootView!!
        }

        private fun texteDesRegles(): String =
            "Devinez le mot kréyòl de ${MoKarenajData.WORD_LENGTH} lettres en " +
                "${MoKarenajData.MAX_ATTEMPTS} essais au plus. Touchez la grille pour écrire.\n\n" +
                "Après chaque essai, les tuiles vous renseignent :\n" +
                "• vert et ✓ : la lettre est à sa place ;\n" +
                "• jaune et ↔ : la lettre est dans le mot, mais ailleurs ;\n" +
                "• gris : la lettre n'est pas dans le mot.\n\n" +
                "Le mot proposé doit exister dans le dictionnaire kréyòl. Le mot trouvé " +
                "rejoint votre carnet : trois étoiles jusqu'au troisième essai, deux " +
                "jusqu'au cinquième, une au sixième."

        private fun saisie(): String = editGuess.text.toString().trim()

        private fun motTropLongOuCourt() = "Mo la dwèt ni ${MoKarenajData.WORD_LENGTH} lèt"

        private fun dire(message: String?) {
            tvMessage.text = message.orEmpty()
            tvMessage.visibility = if (message == null) View.GONE else View.VISIBLE
        }

        /** Toucher le tapis ouvre le clavier du téléphone sur le champ invisible. */
        private fun ouvrirLeClavier() {
            if (gameOver) return
            editGuess.requestFocus()
            (context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.showSoftInput(editGuess, InputMethodManager.SHOW_IMPLICIT)
        }

        /**
         * Dessine la grille des essais. La rangée [aRetourner], si elle est donnée,
         * montre encore ses lettres sur des tuiles blanches : [retourner] en
         * découvre les couleurs.
         */
        private fun renderBoard(aRetourner: Int = -1): List<Case> {
            val activity = requireActivity()
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            var attente: List<Case> = emptyList()
            gridBoard.removeAllViews()
            ligneEnCours = emptyList()
            rows.forEachIndexed { rang, row ->
                val enCours = !gameOver && rang == currentAttempt && aRetourner < 0
                val ligne = LinearLayout(activity).apply {
                    setPadding(dp(4f), dp(3f), dp(4f), dp(3f))
                    clipChildren = false
                    clipToPadding = false
                    // La rangée en cours est cerclée du vert du jeu.
                    if (enCours) background = GradientDrawable().apply {
                        cornerRadius = dp(11f).toFloat()
                        setStroke(dp(2f), couleurJeu)
                    }
                }
                val cases = row.letters.mapIndexed { i, lettre ->
                    val case = creerCase(activity)
                    ligne.addView(case.cadre, LinearLayout.LayoutParams(0, dp(54f), 1f).apply {
                        if (i > 0) marginStart = dp(6f)
                    })
                    if (rang == aRetourner) ecrire(case, lettre) else montrer(case, lettre, row.states[i])
                    case
                }
                if (enCours) ligneEnCours = cases
                if (rang == aRetourner) attente = cases
                gridBoard.addView(ligne, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(2f) })
            }
            ecrireLaLigne()
            return attente
        }

        private fun creerCase(ctx: Context): Case {
            val plein = FrameLayout.LayoutParams.MATCH_PARENT
            val lettre = TextView(ctx).apply {
                gravity = Gravity.CENTER
                // La face de la tuile s'arrête 3 dp au-dessus de son bord.
                setPadding(0, 0, 0, TableDeJeu.dp(ctx, 3f))
                includeFontPadding = false
                textSize = 24f
                setTypeface(null, Typeface.BOLD)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val signe = TextView(ctx).apply {
                textSize = 10f
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val cadre = FrameLayout(ctx).apply {
                addView(lettre, FrameLayout.LayoutParams(plein, plein))
                addView(signe, FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP or Gravity.END
                ).apply { topMargin = TableDeJeu.dp(ctx, 1f); marginEnd = TableDeJeu.dp(ctx, 5f) })
            }
            return Case(cadre, lettre, signe)
        }

        /** La case jouée : sa couleur, son encre, son signe, et les mots pour TalkBack. */
        private fun montrer(case: Case, lettre: Char?, etat: LetterState) {
            val ctx = case.cadre.context
            case.cadre.background = if (etat == LetterState.EMPTY) TableDeJeu.creux(ctx)
                else TableDeJeu.tuile(ctx, etat.color())
            case.lettre.text = lettre?.uppercase() ?: ""
            case.lettre.setTextColor(etat.encre())
            case.signe.text = etat.marque().orEmpty()
            case.signe.setTextColor(etat.encre())
            case.cadre.contentDescription = lettre?.uppercase()?.let {
                when (etat) {
                    LetterState.CORRECT -> "$it, à sa place"
                    LetterState.PRESENT -> "$it, dans le mot, mais ailleurs"
                    LetterState.ABSENT -> "$it, pas dans le mot"
                    LetterState.EMPTY -> it
                }
            }
        }

        /** Une lettre qu'on écrit : tuile blanche cernée de vert ; rien : le creux. */
        private fun ecrire(case: Case, lettre: Char?) {
            val ctx = case.cadre.context
            case.lettre.text = lettre?.uppercase() ?: ""
            case.lettre.setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            case.signe.text = ""
            case.cadre.background = if (lettre == null) TableDeJeu.creux(ctx) else TableDeJeu.tuile(
                ctx, Color.WHITE, Color.parseColor(TableDeJeu.BORD_BLANC), contour = couleurJeu
            )
        }

        /** Écrit dans la rangée en cours ce que contient le champ invisible. */
        private fun ecrireLaLigne() {
            val mot = saisie()
            ligneEnCours.forEachIndexed { i, case -> ecrire(case, mot.getOrNull(i)) }
        }

        /** Les tuiles d'un essai se retournent une à une, puis [apres]. */
        private fun retourner(cases: List<Case>, row: MoKarenajRow, apres: () -> Unit) {
            if (Pochette.animationsReduites(requireContext())) {
                cases.forEachIndexed { i, case -> montrer(case, row.letters[i], row.states[i]) }
                view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                apres()
                return
            }
            cases.forEachIndexed { i, case ->
                case.cadre.cameraDistance = 8_000 * resources.displayMetrics.density
                case.cadre.animate().setStartDelay(i * 170L).setDuration(130).rotationX(90f).withEndAction {
                    montrer(case, row.letters[i], row.states[i])
                    if (case.cadre.isAttachedToWindow) Sensations.jouer(case.cadre, Sensations.Geste.LETTRE)
                    case.cadre.rotationX = -90f
                    case.cadre.animate().setStartDelay(0).setDuration(130).rotationX(0f).withEndAction {
                        if (i == cases.lastIndex) apres()
                    }.start()
                }.start()
            }
        }

        private fun startNewGame() {
            targetWord = MoKarenajData.pickRandomWord(requireActivity())
            currentAttempt = 0
            gameOver = false
            memoire.gagnee = false
            memoire.finEnAttente = false
            memoire.neuve = false
            memoire.bilanFerme = false
            enleverPochette()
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
            memoire.saisie = ""
            editGuess.setText("")
            renderBoard()
            dessinerLegende()
            equiper()
        }

        /** Redessine la partie qu'une rotation a laissée en mémoire. */
        private fun reprendre() {
            editGuess.setText(memoire.saisie)
            editGuess.setSelection(memoire.saisie.length)
            renderBoard()
            dessinerLegende()
            equiper()
            when {
                !gameOver -> Unit
                // Les tuiles se retournaient quand l'écran a tourné.
                memoire.finEnAttente -> endGame()
                // La pochette ne se rouvre pas : ses cartes sont au carnet.
                !memoire.bilanFerme -> montrerLeBilan()
            }
        }

        /** Le compteur, le champ et le bouton, selon que la partie est en cours ou finie. */
        private fun equiper() {
            val max = MoKarenajData.MAX_ATTEMPTS
            tvAttempts.text = "Essai ${minOf(currentAttempt + if (gameOver) 0 else 1, max)} / $max"
            perles.montrer(List(max) { rang ->
                when {
                    rang >= currentAttempt -> Perles.Etat.A_VENIR
                    memoire.gagnee && rang == currentAttempt - 1 -> Perles.Etat.JUSTE
                    else -> Perles.Etat.APRES_ESSAI
                }
            }, if (gameOver) -1 else currentAttempt)
            editGuess.isEnabled = !gameOver
            tvInvite.visibility = if (gameOver) View.GONE else View.VISIBLE
            btnSubmit.text = if (gameOver) "Fè on dòt pati" else "Valider"
            btnSubmit.setOnClickListener { if (gameOver) startNewGame() else submitGuess() }
            btnSubmit.isEnabled = !memoire.finEnAttente
        }

        private fun submitGuess() {
            if (gameOver) return
            val activity = requireActivity()
            val guess = saisie().lowercase()

            if (guess.length != MoKarenajData.WORD_LENGTH) {
                dire(motTropLongOuCourt())
                return
            }
            if (!MoKarenajData.isValidWord(activity, guess)) {
                // Le mot reste dans la rangée : il a la bonne longueur, une
                // lettre à changer suffit peut-être.
                view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
                dire("Mo la sa pa adan diktyonè kréyòl")
                return
            }

            val states = MoKarenajData.evaluateGuess(targetWord, guess)
            val row = MoKarenajRow(guess.toList(), states)
            val rang = currentAttempt
            rows[rang] = row
            noterLesLettres(guess, states)
            currentAttempt++
            memoire.gagnee = states.all { it == LetterState.CORRECT }
            gameOver = memoire.gagnee || currentAttempt >= MoKarenajData.MAX_ATTEMPTS
            memoire.finEnAttente = gameOver
            editGuess.setText("")
            val mot = targetWord
            // La partie est déjà comptée ; les tuiles ne font que la montrer.
            val cases = renderBoard(aRetourner = rang)
            equiper()
            retourner(cases, row) {
                if (!isAdded || rootView == null || targetWord != mot || currentAttempt != rang + 1) return@retourner
                dessinerLegende()
                when {
                    memoire.finEnAttente -> {
                        if (memoire.gagnee) feter(cases)
                        endGame()
                    }
                    // Un essai qui ne gagne pas n'est pas une faute : il renseigne.
                    else -> renderBoard()
                }
            }
        }

        /** Le mot trouvé : la vague passe sur ses tuiles, avec une petite gerbe de papier. */
        private fun feter(cases: List<Case>) {
            view?.let { Sensations.jouer(it, Sensations.Geste.MOT_TROUVE) }
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) return
            Gerbe.vague(cases.map { it.cadre }, true)
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            val boite = Gerbe.boite(cases.map { it.cadre }) ?: return
            Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
        }

        private fun noterLesLettres(guess: String, states: List<LetterState>) {
            guess.forEachIndexed { index, letter ->
                val newState = states[index]
                val existing = letterBestState[letter]
                if (existing == null || statePriority(newState) > statePriority(existing)) {
                    letterBestState[letter] = newState
                }
            }
        }

        private fun dessinerLegende() {
            val activity = requireActivity()
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            legendContainer.removeAllViews()
            letterBestState.entries.sortedBy { it.key }.forEach { (letter, state) ->
                legendContainer.addView(TextView(activity).apply {
                    text = letter.uppercase()
                    textSize = 15f
                    gravity = Gravity.CENTER
                    includeFontPadding = false
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(state.encre())
                    background = TableDeJeu.tuile(activity, state.color(), rayon = 6f)
                    setPadding(0, 0, 0, dp(3f))
                }, LinearLayout.LayoutParams(dp(30f), dp(34f)).apply { marginEnd = dp(5f) })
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
         * Un mot perdu a été montré, pas deviné : il donne son sens (ce que le
         * jeu enseigne) mais pas sa carte. C'est la même règle que la
         * « Solution » de Mokwaré.
         */
        private fun endGame() {
            val gagnee = memoire.gagnee
            val mot = targetWord
            memoire.finEnAttente = false
            btnSubmit.isEnabled = true
            (context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.hideSoftInputFromWindow(editGuess.windowToken, 0)
            memoire.neuve = gagnee && Carnet.ajouter(requireContext(), mot, JeuCarte.MO_AN_KARENAJ)
            context?.let {
                com.example.kreyolkeyboard.voyage.Voyage.surPartieFinie(
                    it, JeuCarte.MO_AN_KARENAJ, null, if (gagnee) 1 else 0
                )
            }

            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MO_AN_KARENAJ,
                formes = if (gagnee) listOf(mot) else emptyList(),
                neuves = if (memoire.neuve) setOf(mot) else emptySet(),
                encoreValide = { targetWord == mot && gameOver },
                surVue = { pochette = it },
                surFin = { if (isAdded && targetWord == mot && gameOver) montrerLeBilan() }
            )
        }

        /**
         * La partie se termine sur le mot ; c'est le seul moment où sa traduction
         * ne gâche rien, et le seul où elle sert à quelque chose.
         */
        private fun montrerLeBilan() {
            val ctx = context ?: return
            val mot = targetWord
            val gagnee = memoire.gagnee
            bilan?.dismiss()
            bilan = BilanPartie.montrer(
                context = ctx,
                titre = if (gagnee) "Bravo !" else "Domaj !",
                message = if (gagnee) "Ou touvé mo-a an $currentAttempt èsèy : ${mot.uppercase()}"
                    else "Mo la té : ${mot.uppercase()}",
                score = null,
                sur = null,
                cases = emptyList(),
                mots = listOf(BilanPartie.Mot(mot, TranslationDictionary.traduire(ctx, mot).orEmpty())),
                relire = null,
                rejouer = { if (isAdded) startNewGame() },
                fermer = { memoire.bilanFerme = true },
                nbEtoiles = if (gagnee) BilanPartie.etoilesPourEssais(currentAttempt) else null,
                couleur = couleurJeu
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            // Le mot en cours de frappe, pour le retrouver après une rotation.
            if (::editGuess.isInitialized) memoire.saisie = editGuess.text.toString()
            super.onDestroyView()
            bilan?.dismiss()
            bilan = null
            enleverPochette()
            ligneEnCours = emptyList()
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
            // Une étape du voyage s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.voyage.Voyage
                .palierDemande(requireContext(), JeuCarte.FRAZ_A_TWOU)
                ?.let { difficulty = ClozeDifficulty.fromLevel(it) }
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
            context?.let {
                com.example.kreyolkeyboard.voyage.Voyage.surPartieFinie(
                    it, JeuCarte.FRAZ_A_TWOU, difficulty.level, gagnes.size
                )
            }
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
     *   le pavé ne bouge jamais. « Solution » est à l'autre bout du
     *   défilement, sous la liste des définitions.
     *
     * Sur la table de jeu depuis la 27.21.0 (d'après LuxKeyb 71.0.0). Les
     * indices de LuxKeyb ne sont pas portés.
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
        private lateinit var perles: Perles
        private lateinit var tvDefinition: TextView
        private lateinit var tvNumero: TextView
        private lateinit var tvRetour: TextView
        private lateinit var tapis: LinearLayout
        private lateinit var conteneurPave: LinearLayout
        private lateinit var conteneurHorizontal: LinearLayout
        private lateinit var conteneurVertical: LinearLayout
        private lateinit var ligneDifficulte: LinearLayout
        private lateinit var btnSolution: Button
        private lateinit var btnSuite: Button
        private var plateau: PlateauDeCases? = null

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
            /** Les mots trouvés, dans l'ordre : leur rang est leur couleur. */
            val resolus = linkedSetOf<Int>()
            /** Les mots écrits en entier au moins une fois avec une faute. */
            val rates = mutableSetOf<Int>()
            val cartesNeuves = mutableSetOf<Int>()
            var solutionAffichee = false
            var finie = false
            var bilanFerme = false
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

        private val lignesDefinition = mutableMapOf<Int, TextView>()

        /** Mots déjà trouvés, pour ne féliciter qu'une fois. */
        private val resolus get() = memoire.resolus

        /**
         * Vrai dès que « Solution » a rempli la grille : elle ne compte plus, ne
         * s'écrit plus, et changer de grille ne demande plus rien.
         */
        private var solutionAffichee: Boolean
            get() = memoire.solutionAffichee
            set(valeur) { memoire.solutionAffichee = valeur }

        /** Emplacements dont la carte était neuve, pour le bilan de la pochette. */
        private val cartesNeuves get() = memoire.cartesNeuves
        private var pochette: View? = null
        private var bilan: android.app.Dialog? = null

        /** Dimension en pixels, depuis une valeur en dp. Voir [HAUTEUR_TOUCHE_DP]. */
        private fun dp(valeur: Int): Int =
            (valeur * resources.displayMetrics.density).toInt()

        /** Le rose de Mokwaré : 5,87:1 sous du blanc. */
        private val couleurJeu = Color.parseColor("#C2185B")
        private val fondMotChoisi = Color.parseColor("#FCE4EC")
        private val fondCaseChoisie = Color.parseColor("#F8BBD0")
        /** Une case fausse, une fois le mot écrit : grisée, jamais rouge ; plus foncée sous le curseur. */
        private val fondFaux = Color.parseColor("#E3E3E3")
        private val fondFauxChoisi = Color.parseColor("#D0D0D0")

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Une étape du voyage s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.voyage.Voyage
                .palierDemande(requireContext(), JeuCarte.MOKWARE)
                ?.let { difficulte = CrosswordDifficulty.fromLevel(it) }
            val activity = requireActivity() as SettingsActivity

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(2), dp(10), dp(12))
            }

            val enTete = TableDeJeu.enTete(
                activity, "🧩 Mokwaré", couleurJeu,
                regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                nouvelle = { demanderNouvelleGrille() }
            )
            colonne.addView(enTete)

            tvProgres = TableDeJeu.compteur(activity)
            perles = Perles(activity, couleurJeu)
            val progression = TableDeJeu.ligneProgression(activity, tvProgres, perles, Space(activity))
            colonne.addView(progression)

            ligneDifficulte = TableDeJeu.segments(activity)
            CrosswordDifficulty.values().forEach { niveau ->
                ligneDifficulte.addView(TableDeJeu.segment(activity).apply {
                    text = niveau.label
                    tag = niveau
                    setOnClickListener { demanderNouvelleGrille(niveau) }
                })
            }
            colonne.addView(ligneDifficulte)

            // La définition du mot sélectionné, en grand et au-dessus de
            // la grille. C'est le choix qui remplace les cases-flèches :
            // une définition écrite dans une case de trente pixels ne se
            // lit pas, et la reléguer sous la grille obligerait à faire
            // défiler l'écran entre chaque lettre.
            val carteDefinition = LinearLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(9), dp(14), dp(10))
                TableDeJeu.carte(this)

                tvNumero = TextView(activity).apply {
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(couleurJeu)
                    setPadding(0, 0, dp(10), 0)
                }
                addView(tvNumero)

                tvDefinition = TextView(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                    textSize = 16f
                    setLineSpacing(0f, 1.2f)
                    setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                }
                addView(tvDefinition)
            }
            colonne.addView(carteDefinition)

            // La grille, sur son tapis ; [construireGrille] l'y pose.
            tapis = TableDeJeu.tapis(activity, couleurJeu).apply {
                setPadding(dp(6), dp(10), dp(6), dp(6))
                (layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(10)
            }
            tvRetour = TextView(activity).apply {
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                setPadding(dp(6), dp(6), dp(6), 0)
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
                visibility = View.INVISIBLE
                // La ligne garde sa place même vide : sans cela, ce qui est
                // dessous saute d'un cran à chaque message, et le doigt tombe
                // à côté de ce qu'il visait.
                text = " "
            }
            colonne.addView(tapis)

            // Après « Solution », ou le bilan refermé : le seul bouton plein.
            btnSuite = TableDeJeu.boutonPlein(activity, "Nouvelle grille", couleurJeu).apply {
                (layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(10)
                visibility = View.GONE
                setOnClickListener { nouvelleGrille() }
            }
            colonne.addView(btnSuite)

            colonne.addView(LinearLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(10), dp(10), dp(8))
                TableDeJeu.carte(this)

                fun titre(texte: String) = TextView(activity).apply {
                    text = texte
                    textSize = 15f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(couleurJeu)
                    setPadding(dp(4), dp(2), 0, dp(2))
                }
                fun liste() = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }

                addView(titre("→ Horizontalement"))
                conteneurHorizontal = liste()
                addView(conteneurHorizontal)
                addView(titre("↓ Verticalement"))
                conteneurVertical = liste()
                addView(conteneurVertical)
            })

            // « Solution » est ici, sous la liste des définitions, et non contre
            // le pavé. Elle y était à 7 dp de la touche ⌫, celle que l'on frappe
            // quand on vient de se tromper, donc sans viser : le pouce qui la
            // manquait vers le bas révélait la grille entière, sans retour
            // possible. Elle demande aussi confirmation.
            btnSolution = TableDeJeu.boutonContour(activity, "Solution", couleurJeu).apply {
                setOnClickListener { demanderLaSolution() }
            }
            colonne.addView(btnSolution, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
            ))

            // Tablette couchée : la définition et la grille à gauche,
            // les listes et le bouton à droite ; le pavé reste
            // épinglé dessous (v23.0.0, repris de LuxKeyb 34.1.0).
            if (DeuxColonnes.actives(activity)) {
                DeuxColonnes.repartir(
                    colonne,
                    enHaut = listOf(enTete, progression, ligneDifficulte),
                    aGauche = listOf(carteDefinition, tapis)
                )
            }

            rootView = LinearLayout(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))

                // La zone défilante, qui prend toute la place que le pavé ne prend
                // pas. Le pavé, lui, est épinglé dessous et ne défile jamais.
                //
                // C'est ce qui permet aux touches de faire leurs 48 dp : tant que
                // tout tenait dans une seule ScrollView, agrandir le pavé le
                // poussait hors de l'écran sur les grandes grilles, et il fallait
                // faire défiler entre chaque lettre. Épinglé, il est toujours là,
                // et c'est la grille qui défile dans ce qui reste quand elle est
                // trop haute (11 rangées en Difficile).
                addView(ScrollView(activity).apply { addView(colonne) }, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                ))

                // Le pavé, épinglé : la teinte du tapis, un filet en haut. C'est
                // une surface fixe posée sous le contenu, comme un clavier, et non
                // un bloc qui se serait arrêté là au fil du défilement.
                addView(View(activity).apply {
                    setBackgroundColor(TableDeJeu.teinte(couleurJeu, 0.25f))
                }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)))
                conteneurPave = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(6), dp(8), dp(6), dp(8))
                    setBackgroundColor(TableDeJeu.teinte(couleurJeu))
                }
                addView(conteneurPave, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ))
                construirePave(activity)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded && rootView != null) {
                        if (session == null) nouvelleGrille() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        /** Après une rotation : la même grille, ses lettres et ses mots trouvés. */
        private fun reprendre() {
            val grille = session?.grid ?: return
            val activity = requireActivity() as SettingsActivity
            surlignerDifficulte()
            construireGrille(activity, grille)
            construireDefinitions(activity, grille)
            rafraichir()
            when {
                solutionAffichee -> dire("Solution affichée, cette grille ne compte pas.")
                // La pochette ne se rouvre pas : ses cartes sont au carnet.
                memoire.finie && !memoire.bilanFerme -> montrerLeBilan()
            }
        }

        private fun texteDesRegles(): String =
            "Chaque définition est le sens français d'un mot kréyòl : à vous de l'écrire " +
                "dans la grille, lettre par lettre et accents compris. Le pavé reprend la " +
                "disposition du clavier kréyòl, avec É, È et Ò en touches directes.\n\n" +
                "Touchez une case pour choisir un mot, touchez-la de nouveau pour passer à " +
                "l'autre sens. Une faute ne se voit qu'une fois le mot entièrement écrit : " +
                "les cases à reprendre se grisent.\n\n" +
                "Chaque mot trouvé prend sa couleur, rappelle son orthographe et son sens, " +
                "et rejoint votre carnet. Une grille révélée par « Solution » ne compte pas.\n\n" +
                "Trois étoiles sans un mot à reprendre, deux jusqu'à deux mots. La difficulté " +
                "porte sur la taille de la grille et le nombre de mots.\n\n" +
                "Définitions et vocabulaire :\n" + CrosswordData.attribution(requireContext())

        /**
         * Un clavier physique écrit dans la grille comme le pavé (v23.0.0,
         * repris de LuxKeyb 34.2.0). Seules les lettres du pavé passent : une
         * lettre que la grille ne peut pas porter ne doit rien écrire.
         */
        override fun surToucheClavier(event: android.view.KeyEvent): Boolean {
            if (event.action != android.view.KeyEvent.ACTION_DOWN) return false
            if (event.keyCode == android.view.KeyEvent.KEYCODE_DEL) {
                effacer()
                return true
            }
            val code = event.unicodeChar
            if (code == 0 || code and android.view.KeyCharacterMap.COMBINING_ACCENT != 0) return false
            val lettre = code.toChar().uppercaseChar()
            if (CrosswordData.LETTRES.none { lettre in it }) return false
            ecrire(lettre)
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

        /** Une grille finie ou révélée ne s'écrit plus. */
        private fun peutEcrire() = session != null && !memoire.finie && !solutionAffichee

        private fun ecrire(lettre: Char) {
            if (!peutEcrire()) return
            session?.ecrire(lettre)
            apresSaisie()
        }

        private fun effacer() {
            if (!peutEcrire()) return
            session?.effacer()
            apresSaisie()
        }

        /**
         * Le pavé de saisie : trois rangées dans la disposition du clavier de
         * l'application, plus l'effacement.
         *
         * Construit une fois pour toutes, il ne dépend pas de la grille. Voir
         * [CrosswordData.LETTRES] pour ce que cette disposition reprend au
         * clavier et les deux points où elle s'en écarte.
         */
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
                    ligne.addView(toucheDuPave(activity, lettre.toString()) { ecrire(lettre) })
                }
                // La dernière rangée porte une lettre de moins que les autres :
                // le retour arrière y prend la place libre, les trois rangées
                // font dix touches et se retrouvent de largeur égale. Il est à
                // droite, comme le ⌫ de la rangée 3 du clavier.
                if (rang == CrosswordData.LETTRES.lastIndex) {
                    ligne.addView(toucheDuPave(activity, "⌫") { effacer() }.apply {
                        contentDescription = "Effacer"
                    })
                }
                conteneurPave.addView(ligne)
            }
        }

        private fun toucheDuPave(
            activity: SettingsActivity,
            libelle: String,
            action: () -> Unit
        ) = TextView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(dp(2), 0, dp(2), 0) }
            text = libelle
            textSize = 18f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            background = TableDeJeu.tuile(activity, Color.WHITE, TableDeJeu.teinte(couleurJeu, 0.3f))
            // La hauteur vient de minHeight et non du rembourrage : à grande
            // échelle de police système le libellé grandit et la touche suit,
            // au lieu d'être rognée. Le rembourrage ne sert qu'à ne pas coller
            // la lettre au bord quand cela arrive, et la centre sur la face de la
            // tuile. Il vient après le fond, qui remettrait le sien.
            minHeight = dp(HAUTEUR_TOUCHE_DP)
            minimumHeight = dp(HAUTEUR_TOUCHE_DP)
            setPadding(0, dp(4), 0, dp(7))
            isClickable = true
            setOnClickListener {
                // Le pavé de Mokwaré est le seul endroit des jeux où l'on
                // écrit : il a le même tic qu'une lettre posée ailleurs.
                Sensations.jouer(this, Sensations.Geste.LETTRE)
                action()
            }
        }

        /**
         * « Nouvelle grille », avec confirmation s'il y a quelque chose à
         * perdre.
         *
         * Une grille vierge ne demande rien : ajouter une question à un geste
         * sans conséquence l'apprend à être expédié, et la confirmation qui
         * compte vraiment finirait par l'être aussi. Une grille finie, ou révélée
         * par « Solution », ne demande rien non plus.
         */
        private fun demanderNouvelleGrille(
            nouveauNiveau: CrosswordDifficulty? = null
        ) {
            val appliquer = {
                if (nouveauNiveau != null) difficulte = nouveauNiveau
                nouvelleGrille()
            }
            val trouves = resolus.size
            if (trouves == 0 || solutionAffichee || memoire.finie) {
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
                .setNegativeButton(getString(R.string.jeu_continuer), null)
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
            if (!peutEcrire()) return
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
            val activity = requireActivity() as SettingsActivity
            val grille = CrosswordData.newGrid(activity, difficulte)
            resolus.clear()
            memoire.rates.clear()
            solutionAffichee = false
            memoire.finie = false
            memoire.bilanFerme = false
            enleverPochette()
            cartesNeuves.clear()
            surlignerDifficulte()
            // Sans cela « Solution affichée, cette grille ne compte pas »
            // survit au changement de grille et accuse la suivante.
            dire(null)

            if (grille == null) {
                session = null
                tapis.removeAllViews()
                plateau = null
                conteneurHorizontal.removeAllViews()
                conteneurVertical.removeAllViews()
                tvProgres.text = ""
                perles.montrer(emptyList(), -1)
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
            construireGrille(activity, grille)
            construireDefinitions(activity, grille)
            rafraichir()
        }

        private fun surlignerDifficulte() {
            for (i in 0 until ligneDifficulte.childCount) {
                val bouton = ligneDifficulte.getChildAt(i) as Button
                TableDeJeu.marquerSegment(bouton, bouton.tag == difficulte, couleurJeu)
            }
        }

        /**
         * Pose la grille sur son tapis, et la ligne de message dessous.
         *
         * Le côté d'une case se déduit de la largeur de l'écran et du nombre de
         * colonnes : une taille fixe déborderait sur les grandes grilles, et
         * laisserait la moitié de l'écran vide sur les petites.
         */
        private fun construireGrille(activity: SettingsActivity, grille: CrosswordGrid) {
            val deuxColonnes = DeuxColonnes.actives(activity)
            val colonne = (LargeurLecture.largeurEcran(activity) - 2 * dp(10)) *
                (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)
            val disponible = colonne.toInt() - 2 * dp(6) - (if (deuxColonnes) dp(12) else 0)
            // Chaque case a un pixel de marge de chaque côté.
            val cote = minOf(disponible / grille.width - 2, dp(44))
            tapis.removeAllViews()
            plateau = PlateauDeCases(activity, grille, cote, numeros = true) { r, c ->
                session?.selectionner(r, c)
                rafraichir()
            }
            tapis.addView(plateau, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            tapis.addView(tvRetour, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        private fun construireDefinitions(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurHorizontal.removeAllViews()
            conteneurVertical.removeAllViews()
            lignesDefinition.clear()

            listOf(true to conteneurHorizontal, false to conteneurVertical)
                .forEach { (horizontal, conteneur) ->
                    grille.definitions(horizontal).forEach { index ->
                        val vue = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(4) }
                            textSize = 15f
                            setLineSpacing(0f, 1.15f)
                            // Toucher une définition sélectionne son mot :
                            // c'est une cible tactile, pas une ligne de texte,
                            // et elle tenait dans 17 dp de haut.
                            minHeight = dp(HAUTEUR_TOUCHE_DP)
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(dp(10), dp(4), dp(10), dp(4))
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

        /** Le message sous la grille ; `null` l'efface sans rendre sa place. */
        private fun dire(message: CharSequence?) {
            tvRetour.text = message ?: " "
            tvRetour.visibility = if (message == null) View.INVISIBLE else View.VISIBLE
        }

        /**
         * Appelé après chaque touche du pavé : rafraîchit, puis dit ce qui vient
         * d'être trouvé.
         *
         * Le mot n'est nommé qu'au moment où il devient juste, sous la forme du
         * dictionnaire et avec son sens : un mémo de vocabulaire, puisque c'est
         * ce qu'apprend le jeu.
         */
        private fun apresSaisie() {
            val partie = session ?: return
            val grille = partie.grid

            val nouveaux = grille.words.indices.filter {
                it !in resolus && partie.motJuste(it)
            }
            resolus.addAll(nouveaux)
            encarter(nouveaux)
            val ecrit = partie.motSelectionne
            // Un mot achevé rend la main au suivant : sans cela le pavé continue
            // d'écrire dans un mot déjà juste, et le joueur doit viser une case
            // pour repartir.
            if (partie.motSelectionne in resolus && !partie.termine()) {
                avancerAuMotSuivant(partie)
            }
            memoire.finie = partie.termine()
            rafraichir()

            when {
                nouveaux.isNotEmpty() -> {
                    feter(nouveaux)
                    if (memoire.finie) {
                        // Trois secousses et aucun son : la pochette qui suit a
                        // les siens (voir [Sensations.Geste.GRILLE_FINIE]).
                        view?.let { v ->
                            for (t in listOf(0L, 85L, 170L)) Sensations.jouer(v, Sensations.Geste.GRILLE_FINIE, delai = t)
                        }
                        ouvrirPochette()
                    }
                }
                memoire.finie -> ouvrirPochette()
                ecrit >= 0 && partie.motRempli(ecrit) && !partie.motJuste(ecrit) -> {
                    if (memoire.rates.add(ecrit)) {
                        view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
                    }
                    dire("Pas encore : reprenez les cases grisées.")
                }
                else -> dire(null)
            }
        }

        /**
         * Le mot trouvé, fêté là où il est : la vague passe sur ses cases, une
         * petite gerbe de papier, et son étiquette « mot · sens » monte.
         */
        private fun feter(nouveaux: List<Int>) {
            val grille = session?.grid ?: return
            val racine = view ?: return
            Sensations.jouer(racine, Sensations.Geste.MOT_TROUVE)
            val mot = grille.words[nouveaux.last()]
            racine.announceForAccessibility("Mot trouvé : ${mot.canonical}, ${mot.clue}")
            val ctx = context ?: return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content)
            val cases = plateau?.cases(mot).orEmpty()
            val boite = Gerbe.boite(cases)
            if (Pochette.animationsReduites(ctx) || hote == null || boite == null) {
                dire(Gerbe.motEtSens(mot.canonical, mot.clue, Color.parseColor(Encres.VERT)))
                return
            }
            dire(null)
            nouveaux.forEach { Gerbe.vague(plateau?.cases(grille.words[it]).orEmpty(), true) }
            Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
            val encre = CouleursDesMots.encre(CouleursDesMots.pourMokware(resolus.indexOf(nouveaux.last())))
            Gerbe.etiquette(hote, boite.centerX(), boite.top - dp(18), Gerbe.motEtSens(mot.canonical, mot.clue), encre, encre)
        }

        /**
         * Verse au carnet les mots qui viennent d'être écrits.
         *
         * Mokwaré est le seul jeu où le joueur **écrit** le mot lui-même, à
         * partir de sa seule définition : la carte s'y mérite plus qu'ailleurs.
         * Elle se prend sur la forme canonique : la grille, elle, est tout en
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

        /** La pochette, une fois la grille entièrement trouvée, puis le bilan. */
        private fun ouvrirPochette() {
            val partie = session ?: return
            val grille = partie.grid
            context?.let {
                com.example.kreyolkeyboard.voyage.Voyage.surPartieFinie(
                    it, JeuCarte.MOKWARE, difficulte.level, resolus.size
                )
            }
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MOKWARE,
                formes = resolus.sorted().map { grille.words[it].canonical },
                neuves = cartesNeuves.mapTo(HashSet()) { grille.words[it].canonical },
                encoreValide = { session === partie },
                surVue = { pochette = it },
                surFin = { if (isAdded && session === partie) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            val ctx = context ?: return
            val grille = session?.grid ?: return
            bilan?.dismiss()
            bilan = BilanPartie.montrer(
                context = ctx,
                titre = "Bravo !",
                message = "Grille terminée.",
                score = null,
                sur = null,
                cases = listOf(
                    BilanPartie.Case("${grille.words.size}", getString(R.string.bilan_mots_trouves)),
                    BilanPartie.Case("${memoire.rates.size}", getString(R.string.bilan_apres_essai)),
                    BilanPartie.Case("${cartesNeuves.size}", getString(R.string.bilan_cartes_neuves))
                ),
                mots = resolus.map { BilanPartie.Mot(grille.words[it].canonical, grille.words[it].clue) },
                relire = null,
                rejouer = { if (isAdded) nouvelleGrille() },
                fermer = { memoire.bilanFerme = true },
                nbEtoiles = BilanPartie.etoilesPourReprises(memoire.rates.size),
                couleur = couleurJeu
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
            rafraichir()
            dire("Solution affichée, cette grille ne compte pas.")
        }

        /** Repeint la grille, la définition courante et les listes. */
        private fun rafraichir() {
            val partie = session ?: return
            val grille = partie.grid
            val figee = solutionAffichee || memoire.finie

            val choisi = partie.motSelectionne
            val mot = grille.words.getOrNull(choisi)
            // La couleur d'un mot est son rang de découverte. Un mot dont le
            // joueur vient d'effacer une lettre la perd, le temps de la récrire.
            val rangs = resolus.withIndex()
                .filter { partie.motJuste(it.value) }
                .associate { it.value to CouleursDesMots.pourMokware(it.index) }

            for (r in 0 until grille.height) {
                for (c in 0 until grille.width) {
                    if (!grille.estCaseJouable(r, c)) continue
                    val ici = grille.motsSur(r, c)
                    val dansLeMot = !figee && mot != null && mot.indexOf(r, c) >= 0
                    val caseCourante = dansLeMot && mot!!.indexOf(r, c) == partie.caseSelectionnee
                    // Une faute ne se montre qu'une fois le mot rempli : la
                    // signaler à la frappe reviendrait à dicter la réponse
                    // lettre par lettre.
                    val fausse = ici.any { partie.motRempli(it) } && partie.caseFausse(r, c)
                    // Deux mots trouvés se croisent : le dernier donne la couleur.
                    val rang = ici.filter { it in rangs }.maxByOrNull { resolus.indexOf(it) }?.let { rangs[it] }
                    val (fond, encre) = when {
                        fausse -> (if (caseCourante) fondFauxChoisi else fondFaux) to Color.parseColor(TableDeJeu.GRAVEE)
                        rang != null -> CouleursDesMots.fond(rang) to CouleursDesMots.encre(rang)
                        caseCourante -> fondCaseChoisie to Color.parseColor(TableDeJeu.ENCRE)
                        dansLeMot -> fondMotChoisi to Color.parseColor(TableDeJeu.ENCRE)
                        else -> Color.WHITE to Color.parseColor(TableDeJeu.ENCRE)
                    }
                    plateau?.peindre(r, c, partie.lettreAt(r, c), fond, encre)
                }
            }

            if (mot != null) {
                tvNumero.text = "${grille.numeros[choisi]} ${if (mot.across) "→" else "↓"}"
                tvNumero.contentDescription = "${grille.numeros[choisi]}, " +
                    if (mot.across) "horizontalement" else "verticalement"
                tvDefinition.text = "${mot.clue}  ·  ${mot.length} lettres"
            }

            lignesDefinition.forEach { (index, vue) ->
                val ligne = grille.words[index]
                val rang = rangs[index]
                // Trouvée, la ligne prend la couleur de son mot dans la grille et
                // dit le mot ; après « Solution », elle le dit sans couleur.
                val dit = rang != null || solutionAffichee
                val debut = "${grille.numeros[index]}. "
                val texte = SpannableString(
                    if (dit) "$debut${ligne.canonical} · ${ligne.clue}"
                    else "$debut${ligne.clue} (${ligne.length} lettres)"
                )
                if (dit) texte.setSpan(StyleSpan(Typeface.BOLD), debut.length, debut.length + ligne.canonical.length, 0)
                vue.text = texte
                val selection = index == choisi && !figee
                vue.setTextColor(when {
                    rang != null -> CouleursDesMots.encre(rang)
                    selection -> couleurJeu
                    else -> Color.parseColor(TableDeJeu.ENCRE)
                })
                vue.setTypeface(null, if (selection) Typeface.BOLD else Typeface.NORMAL)
                vue.background = if (rang == null && !selection) null else GradientDrawable().apply {
                    cornerRadius = dp(10).toFloat()
                    setColor(if (rang != null) CouleursDesMots.fond(rang) else fondMotChoisi)
                }
                vue.setPadding(dp(10), dp(4), dp(10), dp(4))
            }

            val trouves = resolus.size
            tvProgres.text = "$trouves / ${grille.words.size} mots"
            perles.montrer(List(grille.words.size) { if (it < trouves) Perles.Etat.JUSTE else Perles.Etat.A_VENIR }, -1)
            btnSolution.visibility = if (figee) View.GONE else View.VISIBLE
            btnSuite.visibility = if (figee) View.VISIBLE else View.GONE
            // Plus rien à écrire : le pavé rend sa place à la grille.
            conteneurPave.visibility = if (figee) View.GONE else View.VISIBLE
        }

        override fun onDestroyView() {
            super.onDestroyView()
            bilan?.dismiss()
            bilan = null
            enleverPochette()
            plateau = null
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
        private var tvVoyageProgres: TextView? = null
        private var tvBarreRetour: TextView? = null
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
            // à faire aujourd'hui plutôt qu'à n'importe quel moment.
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
                "#00796B") { ChasseCroiseFragment() },
            Jeu("🔗", "Lyannaj", "Reliez les lettres d'un trait pour trouver les mots",
                "#B23C17") { LyannajFragment() }
        )

        /**
         * Tout ce qui s'ouvre dans le cadre : les huit jeux.
         *
         * Le voyage s'y ouvrait aussi, par sa bannière. Depuis la 27.35.0 il
         * est la page de « Kréyòl an mwen » et n'a plus qu'une maison : la
         * bannière n'est qu'un renvoi vers cet onglet, et les parties qu'une
         * étape lance reviennent là-bas ([fermerLeJeu]).
         */
        private val ouvrables: List<Jeu> get() = jeux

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
            val ouvrable = ouvrables
            val ouvert = activity.jeuOuvert.takeIf { it in ouvrable.indices }
            ouvert?.let { i ->
                val restaure = childFragmentManager.findFragmentById(R.id.conteneur_jeu)
                if (restaure != null) ouvrirLeJeu(ouvrable[i], restaure) else ouvrirLeJeu(ouvrable[i])
            }
            // Rien d'ouvert ni demandé : aucune étape du voyage n'est en
            // cours, et la prochaine partie jouée librement ne compte pour
            // aucune. La demande vient du voyage, qui a déjà lancé son étape :
            // l'effacer ici ferait jouer l'étape pour rien.
            if (ouvert == null && activity.jeuDemande == null) {
                com.example.kreyolkeyboard.voyage.Voyage.quitter(activity)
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
                tvBarreRetour = TextView(activity).apply {
                    text = "‹  Tous les jeux"
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#1976D2"))
                }
                addView(tvBarreRetour)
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
            colonne.addView(banniereVoyage(activity))

            // Deux cartes par ligne : une carte pleine largeur pour chacun
            // aurait poussé les derniers jeux hors de l'écran, là où on ne les
            // découvre plus. Une ligne incomplète (un nombre de jeux
            // impair) reçoit une cale de même poids, faute de quoi sa carte
            // s'étirerait sur toute la largeur. Quatre par ligne sur une
            // tablette couchée : les huit jeux y tiennent alors sur un écran,
            // au lieu de cartes de 50 cm de large qu'il fallait faire défiler.
            colonne.addView(Matiere.surtitre(activity, "Les huit jeux").apply {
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
                    text = "Les sept jeux y versent."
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

        /**
         * La bannière du voyage, sous celle du carnet.
         *
         * Comme elle, elle ne lit que des préférences : les étapes franchies
         * et le lieu où l'on en est. Rien ici ne touche aux actifs, un onglet
         * qui s'ouvre n'a pas à attendre le disque.
         */
        private fun banniereVoyage(activity: SettingsActivity): View {
            val d = resources.displayMetrics.density
            fun dp(v: Float) = (v * d).toInt()
            val accent = Color.parseColor("#27864D")
            return LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(18f) }
                background = GradientDrawable().apply {
                    cornerRadius = 16f * d
                    setColor(accent)
                }
                addView(TextView(activity).apply {
                    text = "🗺️"
                    textSize = 30f
                    setPadding(0, 0, dp(14f), 0)
                })
                addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                    addView(TextView(activity).apply {
                        text = "Vwayaj"
                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                    })
                    tvVoyageProgres = TextView(activity).apply {
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                    }
                    addView(tvVoyageProgres)
                    addView(TextView(activity).apply {
                        text = "Un jeu par étape, de lieu en lieu."
                        textSize = 13f
                        setTextColor(0xFFC9E7D4.toInt())
                        setPadding(0, dp(2f), 0, 0)
                    })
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
                // Le voyage vit dans « Kréyòl an mwen » : la bannière y mène.
                setOnClickListener {
                    (activity as? SettingsActivity)?.allerAOnglet(TAB_STATS)
                }
                majBanniereVoyage()
            }
        }

        private fun majBanniereVoyage() {
            val ctx = context ?: return
            val v = com.example.kreyolkeyboard.voyage.Voyage
            val etape = v.etape(v.actuelle(ctx))
            tvVoyageProgres?.text =
                "Étape ${etape?.numero ?: 1} sur ${v.taille}" +
                    (etape?.let { "  ·  ${it.nom}" } ?: "")
        }

        override fun onResume() {
            super.onResume()
            majBanniereCarnet()
            majBanniereVoyage()
            // Un jeu demandé depuis l'accueil (« Rejouer », « Réviser maintenant »)
            val activite = activity as? SettingsActivity ?: return
            // Aucune partie en cours et aucune demandée : si une étape du
            // voyage traînait, elle ne doit pas s'emparer de la prochaine
            // partie jouée librement depuis le hub.
            if (activite.jeuDemande == null && activite.jeuOuvert == -1) {
                com.example.kreyolkeyboard.voyage.Voyage.quitter(activite)
            }
            activite.jeuDemande?.let { nom ->
                val revision = activite.revisionDemandee
                activite.jeuDemande = null
                activite.revisionDemandee = false
                ouvrables.firstOrNull { it.nom == nom }?.let { jeu ->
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
            // Sonjé a sa propre carte sur l'accueil, et le voyage n'est pas
            // une partie à reprendre : seul un jeu devient « votre dernier
            // jeu »
            if (jeu.nom != JEU_SONJE) {
                (activity as? SettingsActivity)?.retenirDernierJeu(jeu.emoji, jeu.nom)
            }
            (activity as? SettingsActivity)?.jeuOuvert = ouvrables.indexOf(jeu)
            // Un jeu lancé depuis le voyage y ramène, et la barre le dit.
            val depuisLeVoyage =
                com.example.kreyolkeyboard.voyage.Voyage.enCours(requireContext()) != null
            tvBarreRetour?.text =
                if (depuisLeVoyage) "‹  Retour au voyage" else "‹  Tous les jeux"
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

        /**
         * Public, et non `private` : le voyage ferme son propre écran par le
         * chevron de son en-tête.
         */
        fun fermerLeJeu() {
            val conteneur = conteneurJeu ?: return
            // La fin d'une étape ramène au voyage, qui montre ce qu'elle a
            // donné, plutôt qu'au choix des jeux. Depuis la 27.35.0 le voyage
            // est dans « Kréyòl an mwen » : on y retourne une fois le cadre
            // rangé, pour que son fragment reprenne et lise le gain.
            val ctx = context
            val etapeEnCours = ctx != null &&
                com.example.kreyolkeyboard.voyage.Voyage.enCours(ctx) != null
            if (ctx != null && etapeEnCours) {
                com.example.kreyolkeyboard.voyage.Voyage.quitter(ctx)
            }
            (activity as? SettingsActivity)?.jeuOuvert = -1
            // Le hub redevient visible sans repasser par onResume : les deux
            // bannières se remettraient à jour au prochain onglet, trop tard
            // pour la partie qu'on vient de finir.
            majBanniereCarnet()
            majBanniereVoyage()
            childFragmentManager.findFragmentById(conteneur.id)?.let {
                childFragmentManager.beginTransaction().remove(it).commit()
            }
            conteneur.visibility = View.GONE
            barreRetour?.visibility = View.GONE
            grilleChoix?.visibility = View.VISIBLE
            (activity as? SettingsActivity)?.pleinEcranJeu(false)
            retourAuChoix.isEnabled = false
            if (etapeEnCours) (activity as? SettingsActivity)?.allerAOnglet(TAB_STATS)
        }

        override fun onDestroyView() {
            super.onDestroyView()
            rootView = null
            conteneurJeu = null
            barreRetour = null
            grilleChoix = null
            tvVoyageProgres = null
            tvBarreRetour = null
        }
    }

    /**
     * Fragment « Mo an plas » : la grille est vide, les mots sont donnés, et le
     * joueur cherche leur place. Le seul jeu qui se joue sans savoir un mot de
     * kréyòl ; le sens est la récompense.
     *
     * Sur la table de jeu depuis la 27.21.0 (d'après LuxKeyb 71.3.0) : les mots
     * sont des tuiles de bois, qu'on glisse dans la grille, ou qu'on touche avant
     * de toucher une case. Les confettis plein écran et le « coup double » sont
     * partis avec l'ancien écran.
     */
    class ChasseCroiseFragment : Fragment() {

        private var rootView: ScrollView? = null

        /** La pochette de fin de grille, posée dans le cadre de l'activité. */
        private var pochette: View? = null
        private var bilan: android.app.Dialog? = null

        private lateinit var tvProgres: TextView
        private lateinit var perles: Perles
        private lateinit var tvRetour: TextView
        private lateinit var tapis: LinearLayout
        private lateinit var conteneurMots: LinearLayout
        private lateinit var titreGagnes: TextView
        private lateinit var boutonCarnet: TextView
        private lateinit var conteneurGagnes: LinearLayout
        private lateinit var ligneDifficulte: LinearLayout
        private lateinit var btnSolution: Button
        private lateinit var btnSuite: Button
        private var plateau: PlateauDeCases? = null

        /**
         * Ce qui doit survivre à une rotation : la grille, ses mots posés et
         * gagnés, le décompte des retraits (v23.0.0, repris de LuxKeyb 34.1.0).
         * Même raison que pour Mokwaré, voir [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var session: ChasseCroiseSession? = null
            var difficulte = CrosswordDifficulty.NORMALE
            /** Les mots gagnés, dans l'ordre : leur rang est leur couleur. */
            val resolus = linkedSetOf<Int>()
            val cartesNeuves = mutableSetOf<Int>()
            var retraits = 0
            var solutionAffichee = false
            var finie = false
            var bilanFerme = false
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

        private val chipsParMot = mutableMapOf<Int, TextView>()

        /** L'emplacement sous le doigt pendant qu'on glisse un mot, ou -1. */
        private var visee = -1

        /** Mots déjà verrouillés, pour ne récompenser qu'une fois. */
        private val resolus get() = memoire.resolus

        /**
         * Nombre de mots repris de la grille dans la partie en cours. Un mot
         * gagné ne se reprend plus, donc ceci ne compte que les tâtonnements :
         * c'est la note de fin de grille.
         */
        private var retraits: Int
            get() = memoire.retraits
            set(valeur) { memoire.retraits = valeur }

        /**
         * Emplacements dont le mot est entré au carnet pour la première fois,
         * jamais rencontré dans aucune partie précédente. C'est ce qui
         * distingue « nouveau » de « revu » dans la liste des sens gagnés.
         */
        private val cartesNeuves get() = memoire.cartesNeuves

        /** Le bleu-vert de Mo an plas : 5,32:1 sous du blanc. */
        private val couleurJeu = Color.parseColor("#00796B")
        private val fondPose = Color.parseColor("#E0F2F1")
        private val fondPossible = Color.parseColor("#B2DFDB")
        private val fondVise = Color.parseColor("#80CBC4")
        /** Un mot mal placé : grisé, jamais rouge. */
        private val fondFaux = Color.parseColor("#E3E3E3")

        private fun dp(valeur: Int): Int = (valeur * resources.displayMetrics.density).toInt()

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Une étape du voyage s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.voyage.Voyage
                .palierDemande(requireContext(), JeuCarte.MO_AN_PLAS)
                ?.let { difficulte = CrosswordDifficulty.fromLevel(it) }
            val activity = requireActivity() as SettingsActivity

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(2), dp(14), dp(16))
            }

            val enTete = TableDeJeu.enTete(
                activity, "🔡 Mo an plas", couleurJeu,
                regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                nouvelle = { demanderNouvelleGrille() }
            )
            colonne.addView(enTete)

            tvProgres = TableDeJeu.compteur(activity)
            perles = Perles(activity, couleurJeu)
            val progression = TableDeJeu.ligneProgression(activity, tvProgres, perles, Space(activity))
            colonne.addView(progression)

            ligneDifficulte = TableDeJeu.segments(activity)
            CrosswordDifficulty.values().forEach { niveau ->
                ligneDifficulte.addView(TableDeJeu.segment(activity).apply {
                    text = niveau.label
                    tag = niveau
                    setOnClickListener { demanderNouvelleGrille(niveau) }
                })
            }
            colonne.addView(ligneDifficulte)

            // La grille, sur son tapis ; [construireGrille] l'y pose, avec
            // dessous la ligne qui dit quoi faire ou ce qui coince. Hauteur
            // figée à deux lignes (minLines ET maxLines) : un message ne
            // déplace jamais la liste des mots, dont l'appui suivant dépend.
            tapis = TableDeJeu.tapis(activity, couleurJeu).apply {
                setPadding(dp(8), dp(12), dp(8), dp(8))
            }
            tvRetour = TextView(activity).apply {
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(6), dp(6), 0)
                minLines = 2
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }
            colonne.addView(tapis)

            btnSuite = TableDeJeu.boutonPlein(activity, "Nouvelle grille", couleurJeu).apply {
                (layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(10)
                visibility = View.GONE
                setOnClickListener { nouvelleGrille() }
            }
            colonne.addView(btnSuite)

            conteneurMots = LinearLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                orientation = LinearLayout.VERTICAL
            }
            colonne.addView(conteneurMots)

            // Les sens gagnés, qui s'accumulent au lieu de passer.
            //
            // L'étiquette au-dessus du mot annonce, elle ne conserve pas :
            // plusieurs mots se verrouillent souvent d'un coup. Mesuré sur les
            // 284 grilles alors livrées, vingt ordres de pose chacune : 58,8 %
            // des mots ne montraient jamais leur traduction. Or c'est la
            // seule chose que ce jeu enseigne, donc la récompense doit
            // rester lisible après coup. La liste grandit vers le bas,
            // sous les tuiles : elle ne déplace ni la grille ni les
            // mots à poser, dont les appuis suivants dépendent.
            //
            // La ligne porte aussi l'entrée du carnet, et c'est
            // délibérément là : le bouton dit « cette liste a une
            // maison permanente » à l'endroit exact où la liste vit.
            // Il reste visible même quand rien n'a encore été gagné,
            // pour qu'un joueur qui revient retrouve sa collection
            // sans avoir à finir une grille d'abord.
            colonne.addView(LinearLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(8), dp(10), dp(10))
                TableDeJeu.carte(this)

                addView(LinearLayout(activity).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    titreGagnes = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        )
                        textSize = 15f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                    }
                    addView(titreGagnes)
                    boutonCarnet = TextView(activity).apply {
                        text = "Carnet"
                        textSize = 14f
                        gravity = Gravity.CENTER
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(couleurJeu)
                        minHeight = dp(48)
                        setPadding(dp(12), 0, dp(4), 0)
                        isClickable = true
                        setOnClickListener { Pochette.montrerLeCarnet(this@ChasseCroiseFragment) }
                    }
                    addView(boutonCarnet)
                })
                conteneurGagnes = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
                addView(conteneurGagnes)
            })

            btnSolution = TableDeJeu.boutonContour(activity, "Solution", couleurJeu).apply {
                setOnClickListener { demanderLaSolution() }
            }
            colonne.addView(btnSolution, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
            ))

            // Tablette couchée : la grille à gauche, la liste des mots
            // et le bouton à droite (v23.0.0, repris de LuxKeyb 34.1.0).
            if (DeuxColonnes.actives(activity)) {
                DeuxColonnes.repartir(
                    colonne,
                    enHaut = listOf(enTete, progression, ligneDifficulte),
                    aGauche = listOf(tapis)
                )
            }

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                addView(colonne)

                // Une tuile qu'on glisse sort de sa rangée, de la liste et de sa
                // colonne : aucun de ces cadres ne la rogne, et tous passent
                // au-dessus du tapis (2 dp).
                var cadre: ViewGroup? = conteneurMots
                while (cadre != null && cadre !== this) {
                    cadre.clipChildren = false
                    cadre.clipToPadding = false
                    if (cadre !== colonne) cadre.elevation = 3 * resources.displayMetrics.density
                    cadre = cadre.parent as? ViewGroup
                }

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded && rootView != null) {
                        if (session == null) nouvelleGrille() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        /** Après une rotation : la même grille, redessinée pour cet écran. */
        private fun reprendre() {
            val partie = session ?: return
            val activity = requireActivity() as SettingsActivity
            surlignerDifficulte()
            majBoutonCarnet()
            construireGrille(activity, partie.grid)
            construireListe(activity, partie)
            dire(null)
            rafraichir()
            // La pochette ne se rouvre pas : ses cartes sont au carnet.
            if (memoire.finie && !memoire.bilanFerme) montrerLeBilan()
        }

        private fun texteDesRegles(): String =
            "Tous les mots vous sont donnés : il s'agit de trouver leur place. Glissez un " +
                "mot jusqu'à la grille, ou touchez-le puis touchez une case : les " +
                "emplacements où il peut aller s'éclairent. Touchez un mot déjà posé pour " +
                "le reprendre.\n\n" +
                "Un mot qui contredirait une lettre déjà écrite ne se pose pas. Un mot posé " +
                "au mauvais endroit se grise quand ses croisements sont là : reprenez-le.\n\n" +
                "Quand tous les croisements d'un mot sont posés, il prend sa couleur et vous " +
                "donne son sens en français. C'est la récompense : il ne se reprend plus, et " +
                "il rejoint votre carnet. Une grille révélée par « Solution » ne compte pas.\n\n" +
                "Aucune connaissance du kréyòl n'est nécessaire pour jouer : la déduction " +
                "porte sur les longueurs et les croisements. Trois étoiles sans reprendre un " +
                "seul mot, deux jusqu'à deux reprises.\n\n" +
                "Traductions et vocabulaire :\n" + ChasseCroiseData.attribution(requireContext())

        /** Une grille finie ou révélée ne se joue plus. */
        private fun peutJouer() = session != null && !memoire.finie && !memoire.solutionAffichee

        private fun demanderNouvelleGrille(nouveauNiveau: CrosswordDifficulty? = null) {
            TableDeJeu.demanderNouvellePartie(
                requireContext(), peutJouer() && session?.occupes?.isNotEmpty() == true
            ) {
                if (nouveauNiveau != null) difficulte = nouveauNiveau
                nouvelleGrille()
            }
        }

        private fun nouvelleGrille() {
            val activity = requireActivity() as SettingsActivity
            val grille = ChasseCroiseData.newGrid(activity, difficulte)
            resolus.clear()
            cartesNeuves.clear()
            retraits = 0
            visee = -1
            memoire.solutionAffichee = false
            memoire.finie = false
            memoire.bilanFerme = false
            enleverPochette()
            surlignerDifficulte()
            majBoutonCarnet()

            if (grille == null) {
                session = null
                plateau = null
                tapis.removeAllViews()
                tapis.addView(tvRetour)
                conteneurMots.removeAllViews()
                conteneurGagnes.removeAllViews()
                titreGagnes.text = ""
                tvProgres.text = ""
                perles.montrer(emptyList(), -1)
                dire(
                    "Aucune grille disponible : l'actif " +
                        "creole_chassecroise.json manque à l'application."
                )
                return
            }

            val nouvelle = ChasseCroiseSession(grille) { it.shuffled() }
            session = nouvelle
            construireGrille(activity, grille)
            construireListe(activity, nouvelle)
            dire(null)
            rafraichir()
        }

        private fun surlignerDifficulte() {
            for (i in 0 until ligneDifficulte.childCount) {
                val bouton = ligneDifficulte.getChildAt(i) as Button
                TableDeJeu.marquerSegment(bouton, bouton.tag == difficulte, couleurJeu)
            }
        }

        /**
         * Pose la grille sur son tapis.
         *
         * Le côté d'une case se déduit de la largeur de l'écran et du nombre de
         * colonnes, borné aussi par une part de la hauteur : sans cette
         * troisième borne, une grille de onze lignes pousse la liste des mots
         * hors de l'écran, et sans la liste, ce jeu n'existe pas.
         */
        private fun construireGrille(activity: SettingsActivity, grille: CrosswordGrid) {
            val deuxColonnes = DeuxColonnes.actives(activity)
            val colonne = (LargeurLecture.largeurEcran(activity) - 2 * dp(14)) *
                (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)
            val disponible = colonne.toInt() - 2 * dp(8) - (if (deuxColonnes) dp(12) else 0)
            // En deux colonnes, la liste n'est plus sous la grille : elle
            // reprend la hauteur qu'elle occupait.
            val budgetHauteur = (resources.displayMetrics.heightPixels *
                (if (deuxColonnes) DeuxColonnes.PART_HAUTEUR else 0.38f)).toInt()
            // Chaque case a un pixel de marge de chaque côté.
            val cote = minOf(disponible / grille.width - 2, budgetHauteur / grille.height - 2, dp(44))
            tapis.removeAllViews()
            plateau = PlateauDeCases(activity, grille, cote, numeros = false) { r, c -> toucherCase(r, c) }
            tapis.addView(plateau, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            tapis.addView(tvRetour, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        /**
         * La liste des mots, groupée par longueur et rangée par longueur
         * croissante : c'est ainsi qu'on joue, on cherche d'abord ce qui a la
         * bonne taille.
         *
         * Le retour à la ligne est calculé à la mesure du texte plutôt que sur
         * un nombre fixe de tuiles : trois par ligne laisserait la moitié de
         * l'écran vide sur les mots courts.
         */
        private fun construireListe(activity: SettingsActivity, partie: ChasseCroiseSession) {
            conteneurMots.removeAllViews()
            chipsParMot.clear()

            val grille = partie.grid
            val deuxColonnes = DeuxColonnes.actives(activity)
            // En deux colonnes, la liste n'a que la colonne de droite.
            val largeurDispo = ((LargeurLecture.largeurEcran(activity) - 2 * dp(14)) *
                (if (deuxColonnes) 1f - DeuxColonnes.PART_GRILLE else 1f)).toInt() -
                (if (deuxColonnes) dp(12) else 0)
            val ecart = dp(8)

            var ligne = ligneDeMots(activity)
            var reste = largeurDispo
            partie.liste
                .groupBy { grille.words[it].length }
                .toSortedMap()
                .forEach { (longueur, mots) ->
                    // Tout se suit, l'étiquette devant ses mots : une rangée par
                    // longueur poussait la fin de la liste hors de l'écran, d'où
                    // un mot ne se glisse plus jusqu'à la grille.
                    var etiquette: TextView? = TextView(activity).apply {
                        text = "$longueur lettres"
                        textSize = 13f
                        gravity = Gravity.CENTER_VERTICAL
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                    }
                    mots.forEach { index ->
                        val chip = chipMot(activity, grille.words[index].answer, index)
                        chipsParMot[index] = chip
                        // L'étiquette et le premier mot du groupe ne se séparent pas.
                        val bloc = listOfNotNull(etiquette, chip)
                        etiquette = null
                        val largeur = bloc.sumOf {
                            it.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
                            it.measuredWidth + ecart
                        }
                        if (largeur > reste && ligne.childCount > 0) {
                            conteneurMots.addView(ligne)
                            ligne = ligneDeMots(activity)
                            reste = largeurDispo
                        }
                        bloc.forEach {
                            ligne.addView(it, LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT, dp(48)
                            ).apply { rightMargin = ecart; bottomMargin = dp(6) })
                        }
                        reste -= largeur
                    }
                }
            if (ligne.childCount > 0) conteneurMots.addView(ligne)
        }

        private fun ligneDeMots(activity: SettingsActivity) = LinearLayout(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            isBaselineAligned = false
            clipChildren = false
            clipToPadding = false
        }

        /** Un mot en tuile de bois : on le touche pour le choisir, ou on le glisse jusqu'à sa place. */
        private fun chipMot(activity: SettingsActivity, texte: String, index: Int) =
            TextView(activity).apply {
                text = texte
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                includeFontPadding = false
                maxLines = 1
                minWidth = dp(48)
                setPadding(dp(13), 0, dp(13), dp(3))
                Glisser.brancherLibre(
                    this,
                    survol = { x, y -> viser(index, x, y) },
                    lacher = { x, y -> lacher(this, index, x, y) },
                    toucher = {
                        session?.choisir(index)
                        dire(null)
                        rafraichir()
                    },
                    actif = { peutJouer() && session?.estPose(index) == false },
                    prise = {
                        if (session?.motChoisi != index) session?.choisir(index)
                        dire(null)
                        rafraichir()
                        view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                    }
                )
            }

        /** L'emplacement de la case ([x], [y]) de l'écran qui accepte le mot [index], ou -1. */
        private fun emplacementSous(index: Int, x: Float, y: Float): Int {
            val partie = session ?: return -1
            val (r, c) = plateau?.caseSous(x, y) ?: return -1
            return partie.grid.motsSur(r, c).firstOrNull { partie.peutPoser(it, index) } ?: -1
        }

        /** Pendant le glissé : l'emplacement visé s'éclaire plus fort que les autres. */
        private fun viser(index: Int, x: Float, y: Float) {
            val cible = emplacementSous(index, x, y)
            if (cible == visee) return
            visee = cible
            rafraichir()
        }

        /** Le mot est lâché : il se pose, il est refusé, ou il revient sans un mot. */
        private fun lacher(tuile: View, index: Int, x: Float, y: Float) {
            val partie = session ?: return
            val cible = emplacementSous(index, x, y)
            if (cible >= 0) {
                Glisser.remettre(tuile)
                poser(partie, cible)
                return
            }
            if (plateau?.caseSous(x, y) != null) refuser()
            // Lâché à côté, le mot reste choisi : une case touchée le posera.
            Glisser.ramener(tuile, !Pochette.animationsReduites(requireContext()))
            rafraichir()
        }

        private fun refuser() {
            dire("Ce mot ne peut pas se poser ici.")
            view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
        }

        private fun poser(partie: ChasseCroiseSession, cible: Int) {
            view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
            partie.poser(cible)
            apresCoup()
        }

        /**
         * Une case touchée : on pose le mot choisi, ou on retire celui qui est
         * là.
         *
         * Une case peut appartenir à deux emplacements, l'horizontal et le
         * vertical. On prend le premier qui accepte le mot choisi : l'ambiguïté
         * est rare, parce qu'elle demande que les deux emplacements aient la
         * même longueur *et* acceptent le même mot, et le joueur la lève en
         * touchant une autre case du mot visé.
         *
         * Un mot gagné ne se retire plus : le geste est refusé et dit
         * pourquoi, plutôt que de ne rien faire ; un appui sans effet se lit
         * comme une panne.
         */
        private fun toucherCase(r: Int, c: Int) {
            val partie = session ?: return
            if (!peutJouer()) return
            val emplacements = partie.grid.motsSur(r, c)

            if (partie.motChoisi >= 0) {
                val cible = emplacements.firstOrNull { partie.peutPoser(it, partie.motChoisi) }
                if (cible == null) refuser() else poser(partie, cible)
                return
            }

            val occupes = emplacements.filter { it in partie.occupes }
            // Un mot repris se choisit parmi ceux qu'on peut encore reprendre.
            val occupe = occupes.firstOrNull { !partie.verrouille(it) } ?: occupes.firstOrNull() ?: return
            if (partie.retirer(occupe)) {
                retraits++
                dire(null)
                rafraichir()
            } else {
                dire("${partie.grid.words[occupe].canonical} est gagné : il reste en place.")
            }
        }

        /**
         * Appelé après chaque pose : rafraîchit, puis dit ce qui vient d'être
         * gagné.
         *
         * La glose n'apparaît qu'ici, au verrouillage, et le mot est rappelé
         * sous sa forme canonique parce que la grille est tout en capitales.
         */
        private fun apresCoup() {
            val partie = session ?: return
            val grille = partie.grid

            val nouveaux = grille.words.indices.filter {
                it !in resolus && partie.verrouille(it)
            }
            resolus.addAll(nouveaux)
            encarter(nouveaux)
            memoire.finie = partie.termine()
            dire(null)
            rafraichir()

            if (nouveaux.isNotEmpty()) feter(nouveaux)
            when {
                memoire.finie -> {
                    view?.let { v ->
                        for (t in listOf(0L, 85L, 170L)) Sensations.jouer(v, Sensations.Geste.GRILLE_FINIE, delai = t)
                    }
                    ouvrirPochette()
                }
                grille.words.indices.any { partie.fautif(it) } ->
                    dire("Un mot n'est pas à sa place : touchez-le pour le reprendre.")
            }
        }

        /**
         * Les mots qui viennent de se verrouiller, fêtés là où ils sont : la vague
         * passe sur leurs cases, une petite gerbe de papier, et l'étiquette
         * « mot · sens » de chacun monte, l'une après l'autre.
         */
        private fun feter(nouveaux: List<Int>) {
            val partie = session ?: return
            val racine = view ?: return
            val mots = nouveaux.map { partie.grid.words[it] }
            Sensations.jouer(racine, Sensations.Geste.MOT_TROUVE)
            racine.announceForAccessibility(
                "Gagné : " + mots.joinToString(" ; ") { "${it.canonical}, ${it.clue}" }
            )
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) {
                dire(Gerbe.motEtSens(mots.last().canonical, mots.last().clue, Color.parseColor(Encres.VERT)))
                return
            }
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            nouveaux.forEachIndexed { i, emplacement ->
                racine.postDelayed({
                    if (!isAdded || rootView == null || session !== partie) return@postDelayed
                    val mot = partie.grid.words[emplacement]
                    val cases = plateau?.cases(mot).orEmpty()
                    val boite = Gerbe.boite(cases) ?: return@postDelayed
                    Gerbe.vague(cases, true)
                    if (i == 0) Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
                    val encre = CouleursDesMots.encre(CouleursDesMots.pourMoAnPlas(resolus.indexOf(emplacement)))
                    Gerbe.etiquette(
                        hote, boite.centerX(), boite.top - dp(18),
                        Gerbe.motEtSens(mot.canonical, mot.clue), encre, encre
                    )
                }, i * 600L)
            }
        }

        /**
         * Verse au carnet les mots qui viennent d'être gagnés.
         *
         * C'est le seul point d'entrée de la collection permanente : un mot
         * n'y entre qu'une fois **verrouillé**, c'est-à-dire prouvé par ses
         * croisements. Un mot simplement posé, ou posé puis repris, ne compte
         * pas : la carte se gagne comme la glose se gagne.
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

        /**
         * La pochette de fin de grille, puis le bilan.
         *
         * Elle n'arrive qu'après une grille **gagnée** : « Solution » ne passe
         * pas par ici, ne verse rien au carnet, et n'ouvre donc pas de
         * pochette. Le reste (le chargement en fond, le délai plancher, la
         * vue hôte) appartient à [Pochette], qui le fait pour tous les jeux.
         */
        private fun ouvrirPochette() {
            val partie = session ?: return
            val grille = partie.grid
            context?.let {
                com.example.kreyolkeyboard.voyage.Voyage.surPartieFinie(
                    it, JeuCarte.MO_AN_PLAS, difficulte.level, resolus.size
                )
            }
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.MO_AN_PLAS,
                formes = resolus.map { grille.words[it].canonical },
                neuves = cartesNeuves.mapTo(HashSet()) { grille.words[it].canonical },
                delai = Pochette.DELAI,
                encoreValide = { session === partie },
                surVue = { pochette = it },
                surFin = { if (isAdded && session === partie) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            val ctx = context ?: return
            val grille = session?.grid ?: return
            bilan?.dismiss()
            bilan = BilanPartie.montrer(
                context = ctx,
                titre = "Bravo !",
                message = if (retraits == 0) "Grille bouclée sans une seule reprise." else "Grille bouclée.",
                score = null,
                sur = null,
                cases = listOf(
                    BilanPartie.Case("${grille.words.size}", getString(R.string.bilan_mots_places)),
                    BilanPartie.Case("$retraits", getString(R.string.bilan_reprises)),
                    BilanPartie.Case("${cartesNeuves.size}", getString(R.string.bilan_cartes_neuves))
                ),
                mots = resolus.map { BilanPartie.Mot(grille.words[it].canonical, grille.words[it].clue) },
                relire = null,
                rejouer = { if (isAdded) nouvelleGrille() },
                fermer = { memoire.bilanFerme = true },
                nbEtoiles = BilanPartie.etoilesPourReprises(retraits),
                couleur = couleurJeu
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        /** Le message sous la grille ; `null` remet la consigne, ou l'état de la grille. */
        private fun dire(message: CharSequence?) {
            tvRetour.text = message ?: when {
                memoire.solutionAffichee -> "Solution affichée : cette grille ne compte pas."
                memoire.finie -> "Grille terminée."
                session?.motChoisi ?: -1 >= 0 -> "Touchez sa place dans la grille."
                else -> "Glissez un mot dans la grille, ou touchez-le puis touchez sa place."
            }
        }

        /** « Solution » demande confirmation, comme dans Mokwaré : elle ne se défait pas. */
        private fun demanderLaSolution() {
            if (!peutJouer()) return
            AlertDialog.Builder(requireActivity())
                .setTitle("Afficher la solution ?")
                .setMessage("Toutes les cases seront remplies et cette grille ne comptera pas.")
                .setPositiveButton("Afficher") { _, _ -> montrerLaSolution() }
                .setNegativeButton("Annuler", null)
                .show()
        }

        private fun montrerLaSolution() {
            val partie = session ?: return
            partie.reveler()
            memoire.solutionAffichee = true
            dire(null)
            rafraichir()
        }

        /** Repeint la grille, les tuiles et le compteur. */
        private fun rafraichir() {
            val partie = session ?: return
            val grille = partie.grid
            val figee = memoire.finie || memoire.solutionAffichee

            // La couleur d'un mot gagné est son rang ; deux mots qui se croisent,
            // le dernier la donne.
            val rangs = resolus.withIndex().associate { it.value to it.index }
            val fautifs = if (figee) emptySet() else grille.words.indices.filter { partie.fautif(it) }.toSet()
            // Les emplacements où le mot choisi pourrait aller. C'est ce qui
            // rend le geste « toucher un mot puis une case » lisible : sans
            // cela, le joueur vise à l'aveugle et le refus lui paraît
            // arbitraire.
            val possibles = if (partie.motChoisi >= 0 && !figee)
                partie.emplacementsPossibles(partie.motChoisi).toSet() else emptySet()
            val encre = Color.parseColor(TableDeJeu.ENCRE)

            for (r in 0 until grille.height) {
                for (c in 0 until grille.width) {
                    if (!grille.estCaseJouable(r, c)) continue
                    val ici = grille.motsSur(r, c)
                    val lettre = partie.lettreAt(r, c)
                    val rang = ici.mapNotNull { rangs[it] }.maxOrNull()?.let { CouleursDesMots.pourMoAnPlas(it) }
                    val (fond, teinte) = when {
                        visee >= 0 && visee in ici -> fondVise to encre
                        ici.any { it in fautifs } && rang == null -> fondFaux to Color.parseColor(TableDeJeu.GRAVEE)
                        ici.any { it in possibles } && rang == null -> fondPossible to encre
                        rang != null -> CouleursDesMots.fond(rang) to CouleursDesMots.encre(rang)
                        lettre != null && !memoire.solutionAffichee -> fondPose to encre
                        else -> Color.WHITE to encre
                    }
                    plateau?.peindre(r, c, lettre, fond, teinte)
                }
            }

            chipsParMot.forEach { (index, chip) -> peindreChip(partie, index, chip) }

            val trouves = resolus.size
            tvProgres.text = "$trouves / ${grille.words.size} mots"
            perles.montrer(List(grille.words.size) { if (it < trouves) Perles.Etat.JUSTE else Perles.Etat.A_VENIR }, -1)
            btnSolution.visibility = if (figee) View.GONE else View.VISIBLE
            btnSuite.visibility = if (figee) View.VISIBLE else View.GONE
            rafraichirGagnes(partie)
        }

        /**
         * La tuile d'un mot : en bois tant qu'elle est à poser, cernée quand elle
         * est choisie, creuse et barrée une fois posée (on peut encore la
         * reprendre), de la couleur du mot une fois gagnée.
         */
        private fun peindreChip(partie: ChasseCroiseSession, index: Int, chip: TextView) {
            val ctx = chip.context
            val rang = resolus.indexOfFirst { partie.motDe(it) == index }
            val pose = partie.estPose(index)
            val (fond, encre) = when {
                rang >= 0 -> CouleursDesMots.pourMoAnPlas(rang).let {
                    TableDeJeu.tuile(ctx, CouleursDesMots.fond(it)) to CouleursDesMots.encre(it)
                }
                pose -> TableDeJeu.creux(ctx) to Color.parseColor(TableDeJeu.GRAVEE)
                index == partie.motChoisi -> TableDeJeu.tuile(
                    ctx, Color.parseColor(TableDeJeu.BOIS), Color.parseColor(TableDeJeu.BOIS_BORD), contour = couleurJeu
                ) to Color.parseColor(TableDeJeu.ENCRE_BOIS)
                else -> TableDeJeu.bois(ctx) to Color.parseColor(TableDeJeu.ENCRE_BOIS)
            }
            chip.background = fond
            // Après le fond, qui remet le sien.
            chip.setPadding(dp(13), 0, dp(13), dp(3))
            chip.setTextColor(encre)
            chip.paintFlags = if (pose) chip.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                else chip.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            chip.contentDescription = chip.text.toString() + when {
                rang >= 0 -> ", gagné"
                pose -> ", posé"
                index == partie.motChoisi -> ", choisi"
                else -> ""
            }
        }

        /**
         * Reconstruit la liste des sens gagnés.
         *
         * L'ordre est celui des verrouillages, que [resolus] conserve : l'ordre
         * d'obtention raconte la partie, là où l'ordre de la grille ne dit rien.
         *
         * La liste ne perd jamais une ligne : un mot gagné ne se retire plus
         * (voir `ChasseCroiseSession.retirer`), donc ce qui est versé est
         * acquis. Elle est tout de même reconstruite à chaque rafraîchissement
         * plutôt que tenue par ajouts, pour que l'affichage n'ait qu'une seule
         * source de vérité.
         */
        private fun rafraichirGagnes(partie: ChasseCroiseSession) {
            val ctx = context ?: return
            titreGagnes.text = if (resolus.isEmpty()) "Les mots gagnés" else "Ce que vous avez gagné · ${resolus.size}"
            if (conteneurGagnes.childCount == resolus.size && conteneurGagnes.tag === partie) return
            conteneurGagnes.tag = partie
            conteneurGagnes.removeAllViews()
            resolus.forEachIndexed { rang, index ->
                val mot = partie.grid.words[index]
                conteneurGagnes.addView(TextView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(3); bottomMargin = dp(3) }
                    text = Gerbe.motEtSens(mot.canonical, mot.clue)
                    textSize = 15f
                    val couleur = CouleursDesMots.pourMoAnPlas(rang)
                    setTextColor(CouleursDesMots.encre(couleur))
                    setPadding(dp(12), dp(6), dp(12), dp(7))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(16).toFloat()
                        setColor(CouleursDesMots.fond(couleur))
                    }
                })
            }
        }

        override fun onDestroyView() {
            super.onDestroyView()
            bilan?.dismiss()
            bilan = null
            enleverPochette()
            visee = -1
            plateau = null
            chipsParMot.clear()
            rootView = null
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
            const val PAGE_CHIFFRES = "chiffres"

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
                    text = when (page) {
                        PAGE_GUIDE -> "📖  Guide"
                        PAGE_CHIFFRES -> "📊  Mes chiffres"
                        else -> "ℹ️  À propos"
                    }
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
                        when (page) {
                            PAGE_GUIDE -> GuideFragment()
                            PAGE_CHIFFRES -> ChiffresFragment()
                            else -> AboutFragment()
                        }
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
