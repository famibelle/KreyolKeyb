package com.example.kreyolkeyboard

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * Gestionnaire responsable de la création et du stylisme des layouts de clavier
 * Sépare la logique de création des touches du service principal
 */
class KeyboardLayoutManager(private val context: Context) {
    
    companion object {
        /**
         * Les trois rangées de lettres de la page alphabétique. Elles sont ici et
         * non dans [createAlphabeticLayout] pour que [VoisinsClavier] calcule les
         * touches voisines sur la géométrie réellement affichée.
         */
        internal val RANGEE_1 = arrayOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p")
        internal val RANGEE_2 = arrayOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m")
        internal val RANGEE_3 = arrayOf("⇧", "w", "x", "c", "v", "b", "n", "'", "⌫")

        /** Largeur relative d'une touche dans sa rangée. */
        internal fun poidsTouche(key: String): Float = when (key) {
            " " -> 4.0f      // Barre d'espace plus large
            // v10.11.4 : 1,5 → 1,25 pour financer l'apostrophe ajoutée en rangée 3
            // sans rétrécir les lettres sous la largeur des rangées 1 et 2. Ces deux
            // touches restent les plus larges de leur rangée, ce qui compte : elles
            // sont aux deux extrémités, là où la visée du pouce est la plus mauvaise.
            "⇧", "⌫" -> 1.25f
            else -> 1.0f     // Touches normales
        }

        private const val BUTTON_HEIGHT_DP = 48
        // Sous cette hauteur les touches deviennent difficiles à viser : mieux vaut
        // alors rogner ailleurs que continuer à réduire.
        private const val BUTTON_MIN_HEIGHT_DP = 32
        // En paysage la fenêtre IME ne reçoit qu'environ 359 dp de haut, contre 891
        // en portrait sur le même écran : garder 48 dp par touche y faisait occuper
        // au clavier 87 % de l'écran, ne laissant que 51 dp à l'application. Les
        // touches s'y posent donc directement sur le plancher de visée, la hauteur
        // étant la seule ressource qui manque dans cette orientation, où la largeur
        // laisse au contraire chaque touche deux fois plus large qu'en portrait.
        private const val BUTTON_HEIGHT_LANDSCAPE_DP = BUTTON_MIN_HEIGHT_DP
        // Sur tablette, la hauteur ne manque dans aucune orientation, et un
        // doigt y vise des touches nettement plus larges qu'au téléphone : 48 dp
        // les laissaient deux fois et demie plus larges que hautes en paysage.
        // Les libellés et les aperçus des coins suivent, étant proportionnels.
        private const val BUTTON_HEIGHT_TABLET_DP = 56
        /**
         * Part de la largeur laissée vide au milieu d'un clavier scindé (v23.0.0,
         * repris de LuxKeyb 34.2.0) : sur une tablette de 10 pouces couchée,
         * chaque moitié garde des touches de la largeur de celles d'un
         * téléphone, et le centre, que les pouces n'atteignent pas, reste libre.
         */
        internal const val PART_VIDE_SCINDE = 0.3f

        /**
         * Une rangée coupée en deux : les touches et la place du vide central, en
         * poids. La coupure tombe au milieu de la largeur de la rangée ; la touche
         * qui la chevauche passe à gauche, sauf la barre d'espace, dédoublée pour
         * qu'il y en ait une sous chaque pouce.
         */
        internal fun scinder(keys: Array<String>, poids: (String) -> Float): List<Pair<String?, Float>> {
            val total = keys.sumOf { poids(it).toDouble() }.toFloat()
            val vide = total * PART_VIDE_SCINDE / (1f - PART_VIDE_SCINDE)
            val resultat = mutableListOf<Pair<String?, Float>>()
            var cumul = 0f
            var coupe = false
            for (key in keys) {
                val w = poids(key)
                if (!coupe && cumul + w >= total / 2f) {
                    coupe = true
                    if (key == " " && cumul < total / 2f) {
                        val gauche = total / 2f - cumul
                        resultat += key to gauche
                        resultat += null to vide
                        resultat += key to (w - gauche)
                    } else {
                        resultat += key to w
                        resultat += null to vide
                    }
                } else {
                    resultat += key to w
                }
                cumul += w
            }
            return resultat
        }
        private const val KEYBOARD_ROW_COUNT = 4
        // Padding vertical du bloc de touches, resserré en paysage pour la même
        // raison. Le service s'en sert pour calculer la place laissée aux rangées,
        // d'où l'exposition ici plutôt qu'une valeur écrite des deux côtés.
        private const val VERTICAL_PADDING_DP = 8
        private const val VERTICAL_PADDING_LANDSCAPE_DP = 4
        private const val BUTTON_MARGIN_DP = 2
        private const val CORNER_RADIUS_DP = 8f
        // Taille de police d'une lettre, en part de la hauteur de touche. Elle
        // valait 16 sp fixes, soit 44 px sur les 116 d'une touche en portrait
        // (38 %) : mesuré sur le même écran, Gboard y dessine ses lettres à
        // environ 62 px, presque une fois et demie plus grandes. Proportionnelle
        // comme le padding des icônes, pour ne pas déborder de la touche réduite
        // en paysage (32 dp), où une taille absolue ne laisserait pas la place.
        //
        // Ce qui borne ce rapport est la largeur, pas la hauteur : les jambages
        // passent encore à 0,72 même en paysage, mais le "m" y occupe 78 % de la
        // largeur de touche (mesuré sur un Galaxy A15) et vient toucher les
        // aperçus d'appui long des coins, plus encore sur un écran étroit. À
        // 0,62 il en occupe 66 %, sans collision.
        private const val KEY_TEXT_HEIGHT_RATIO = 0.62f
        // Les libellés de plusieurs caractères ("123", "ABC", "Potomitan™") sont
        // contraints par la largeur de la touche, pas par sa hauteur : les
        // agrandir les ferait tronquer. Ce rapport reprend leur taille d'avant
        // (16 sp × 0,75) rapportée aux 48 dp de la hauteur nominale.
        private const val WIDE_LABEL_TEXT_RATIO = 0.28f
        // La signature Potomitan™ de la barre d'espace n'est pas une commande :
        // elle ne s'appuie pas, elle ne se lit qu'une fois. Elle partageait la
        // taille des libellés de mode ("123", "ABC"), qui eux se visent, ce qui
        // la posait au même niveau de présence que le reste du clavier.
        private const val SPACE_LABEL_TEXT_RATIO = 0.22f
        // La hauteur ne peut pas commander seule : une touche est plus haute que
        // large, et un glyphe large finit par déborder puis se faire remplacer
        // par une ellipse. Ces rapports plafonnent la police à une part de la
        // largeur de touche. 0,90 pour un libellé latin, dont la lettre la plus
        // large ("m") n'occupe que 0,9 em, ce qui ne mord qu'au-delà des écrans
        // étroits ; 0,77 pour l'emoji de la touche 😀, dessiné dans un carré
        // d'environ 1,2 em, qui réclamait plus que sa touche dès la 10.12.3 et
        // s'affichait "…" (signalé le 19/08/2026).
        private const val LABEL_WIDTH_RATIO = 0.90f
        private const val EMOJI_WIDTH_RATIO = 0.77f
        // Padding latéral du bloc de touches, retiré de la largeur d'écran pour
        // savoir ce qui revient réellement à chaque touche.
        private const val KEYBOARD_SIDE_PADDING_DP = 8
        // Aperçus d'appui long dans les coins des touches. Ils valaient 8 sp
        // fixes : 24 px sur un HONOR 200, contre 49 px de hauteur pour la
        // lettre de la même touche depuis que celle-ci suit sa hauteur. Ils
        // suivent désormais la touche eux aussi, en restant assez discrets pour
        // ne pas venir toucher la lettre centrale.
        private const val HINT_TEXT_HEIGHT_RATIO = 0.21f
        private const val SHADOW_RADIUS = 4f
        private const val TAG = "KeyboardLayoutManager"

        // 🌐 Délai pour l'appui long sur la barre d'espace (1 seconde)
        private const val SPACE_LONG_PRESS_DELAY = 1000L

        /**
         * Distance que le doigt parcourt sur la barre d'espace pour déplacer le
         * curseur d'un caractère (v14.0.0).
         *
         * Dix dp est un compromis entre deux contraintes opposées. La barre
         * d'espace ne fait qu'une soixantaine de dp de large, mais le geste ne
         * s'y arrête pas : la vue garde le doigt jusqu'au relâchement, donc la
         * course utile est celle de l'écran, environ 360 dp, soit trente-six
         * caractères. C'est assez pour traverser une ligne de texte sans lever
         * le doigt, et assez peu pour viser une lettre précise, ce qui est le
         * geste que cette fonction existe pour rendre possible.
         */
        private const val SPACE_CURSOR_STEP_DP = 10

        /**
         * Nombre de caractères dont le curseur doit se déplacer pour un
         * déplacement de [deltaPx] du doigt depuis le dernier cran franchi,
         * négatif vers la gauche.
         *
         * `internal` (et non private) pour être testable en JVM sans MotionEvent.
         *
         * La troncature vers zéro est ce qu'on veut des deux côtés : elle rend
         * le geste symétrique, un demi-cran ne déplaçant rien ni à gauche ni à
         * droite. Un arrondi au plus proche avancerait d'un caractère à mi-course
         * et reculerait au retour, ce qui se sent comme un curseur qui hésite.
         */
        internal fun cursorStepsFor(deltaPx: Float, stepPx: Float): Int =
            if (stepPx <= 0f) 0 else (deltaPx / stepPx).toInt()

        /**
         * Vrai en paysage **sur un téléphone** : c'est la hauteur qui y manque,
         * et tout ce qui s'en sert (touches à 32 dp, une seule rangée de
         * suggestions, marges resserrées) répond à ce manque. Une tablette
         * couchée garde 800 dp de haut ; lui appliquer ces économies lui donnait
         * des touches plates et des aperçus de coin illisibles.
         */
        fun isLandscape(context: Context): Boolean =
            context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
                !isTablet(context)

        /** Tablette : plus petit côté d'au moins 600 dp, la convention d'Android. */
        fun isTablet(context: Context): Boolean =
            context.resources.configuration.smallestScreenWidthDp >= 600

        fun verticalPaddingDp(context: Context): Int =
            if (isLandscape(context)) VERTICAL_PADDING_LANDSCAPE_DP else VERTICAL_PADDING_DP
    }
    
    // État du clavier
    private var isCapitalMode = false
    private var isCapsLock = false
    private var isNumericMode = false // FORCE ALPHABÉTIQUE PAR DÉFAUT

    /**
     * Le champ pour lequel la rangée du bas est composée. Seuls [FieldKind.EMAIL] et
     * [FieldKind.URI] changent quelque chose ; tout autre type garde la rangée
     * habituelle. Les panneaux sont construits une fois et masqués (voir
     * [createKeyboardLayout]) : changer ce type impose donc de reconstruire la vue,
     * ce que fait le service, comme pour un changement de thème.
     */
    var fieldKind: FieldKind = FieldKind.TEXT
        private set

    fun setFieldKind(kind: FieldKind) {
        fieldKind = if (kind == FieldKind.EMAIL || kind == FieldKind.URI) kind else FieldKind.TEXT
    }
    private var isEmojiMode = false
    private val keyboardButtons = mutableListOf<View>() // Changé de TextView à View pour supporter ImageButton

    // Voir applyGuadeloupeStyleToView : seules les ROM Honor / Huawei ont besoin
    // du rendu logiciel par touche, ailleurs il ne fait que ralentir.
    private val forcerRenduLogiciel: Boolean = run {
        val fabricant = android.os.Build.MANUFACTURER?.lowercase().orEmpty()
        fabricant == "honor" || fabricant == "huawei"
    }

    // Hauteur que la fenêtre IME peut réellement accorder aux quatre rangées de
    // touches, renseignée par le service avant chaque création de layout. En
    // paysage cette fenêtre se limite à l'espace entre barre d'état et barre de
    // navigation (288 dp sur un 1080x2400 en 480 dpi) alors que la mise en page
    // nominale en réclame 332 : la rangée du bas (123, espace, entrée…) était
    // coupée en deux, bug signalé le 13/08/2026. Laissé à 0 par le clavier de
    // démonstration des Réglages, qui garde la hauteur nominale.
    private var availableRowsHeightPx = 0

    // Référence optionnelle pour prévisualiser les options d'appui long dans
    // les coins des touches (v8.3.0). Laissé à null par le clavier de démo
    // (SettingsActivity), qui n'a pas d'AccentHandler et n'affiche donc aucun indice.
    var accentHandler: AccentHandler? = null
    
    // 🌐 Handler pour l'appui long personnalisé de la barre d'espace
    private val spaceLongPressHandler = Handler(Looper.getMainLooper())
    private var spaceLongPressRunnable: Runnable? = null
    private var isSpaceLongPressTriggered = false

    // Appui long des touches à accents (v23.0.0, repris de LuxKeyb 29.5.0). Un seul délai, compté depuis
    // l'instant où le doigt se pose et réglable (KeyboardPreferences), au lieu
    // du long-clic natif d'Android suivi des 500 ms d'AccentHandler : près
    // d'une seconde avant de voir « ò », jugé trop long par les utilisateurs.
    // Un seul appui long à la fois : une autre touche posée entre-temps (frappe
    // roulée) annule celui qui était en attente.
    private val appuiLongHandler = Handler(Looper.getMainLooper())
    private var appuiLongEnAttente: Runnable? = null
    private var appuiLongVue: View? = null
    private var appuiLongDeclenche = false

    // Glissement horizontal sur la barre d'espace (v14.0.0). L'ancre n'est pas
    // le point de départ du geste mais le dernier cran franchi : elle avance
    // d'un pas à chaque caractère, de sorte que l'arrondi ne se cumule jamais
    // et qu'un aller-retour du doigt ramène le curseur exactement d'où il vient.
    private var spaceCursorAnchorX = 0f
    private var isSpaceCursorMode = false
    
    init {
        // Garantir que le clavier démarre toujours en mode alphabétique
        ensureAlphabeticMode()
    }
    
    // Callbacks pour l'interaction avec les touches
    interface KeyboardInteractionListener {
        fun onKeyPress(key: String)
        fun onLongPress(key: String, button: View) // Changé de TextView à View
        fun onKeyRelease()

        /**
         * Le doigt glisse sur la barre d'espace : déplacer le curseur de [steps]
         * caractères, négatif vers la gauche (v14.0.0).
         *
         * Corps par défaut vide, pour le seul clavier de démonstration de
         * l'onglet Dékolaj : il pilote un EditText et non un champ distant,
         * et le geste n'y a rien à montrer que la frappe ne montre déjà.
         */
        fun onSpaceCursorMove(steps: Int) {}

        /** Le doigt se lève après un glissement de curseur (v14.0.0). */
        fun onSpaceCursorEnd() {}
    }
    
    private var interactionListener: KeyboardInteractionListener? = null
    
    fun setInteractionListener(listener: KeyboardInteractionListener) {
        this.interactionListener = listener
    }

    /**
     * Déclare la hauteur disponible pour les rangées de touches, marges comprises.
     * À appeler avant createKeyboardLayout() : la hauteur des touches en découle.
     */
    fun setAvailableRowsHeight(heightPx: Int) {
        availableRowsHeightPx = heightPx.coerceAtLeast(0)
    }

    /**
     * Hauteur d'une touche : la hauteur nominale tant qu'elle tient, sinon la part
     * de place restante, sans jamais descendre sous le seuil de visée.
     */
    private fun keyHeightPx(): Int {
        val nominal = dpToPx(
            when {
                isLandscape(context) -> BUTTON_HEIGHT_LANDSCAPE_DP
                isTablet(context) -> BUTTON_HEIGHT_TABLET_DP
                else -> BUTTON_HEIGHT_DP
            }
        )
        if (availableRowsHeightPx <= 0) return nominal
        val verticalMargins = dpToPx(BUTTON_MARGIN_DP) * 2
        val fitted = availableRowsHeightPx / KEYBOARD_ROW_COUNT - verticalMargins
        return fitted.coerceIn(dpToPx(BUTTON_MIN_HEIGHT_DP), nominal)
    }
    
    /**
     * Largeur que la rangée accorde à une touche, marges déduites. Pendant du
     * calcul de hauteur ci-dessus : la taille du libellé se plafonne dessus,
     * sans quoi un glyphe large déborde d'une touche étroite.
     */
    private fun keyWidthPx(weight: Float, totalWeight: Float): Int {
        val disponible = context.resources.displayMetrics.widthPixels -
            dpToPx(KEYBOARD_SIDE_PADDING_DP) * 2
        val part = (disponible * weight / totalWeight).toInt()
        return (part - dpToPx(BUTTON_MARGIN_DP) * 2).coerceAtLeast(1)
    }

    /**
     * Les panneaux alphabétique et numérique coexistent dans un même conteneur :
     * passer de l'un à l'autre bascule leur `visibility` au lieu de reconstruire
     * ~34 touches à chaque appui sur « 123 » (mesuré à 3 ou 4 frames perdues sur
     * A21s, voir PERF_CLAVIER.md). Le panneau emoji est monté à la demande et
     * démonté en sortie, pour que « Récents » soit recalculé à chaque ouverture.
     */
    private var panelHolder: FrameLayout? = null
    private var alphaPanel: View? = null
    private var numericPanel: View? = null
    private var emojiPanel: View? = null
    // Touches de la rangée de contrôle emoji : suivies à part pour ne pas gonfler
    // keyboardButtons d'une ouverture du panneau à l'autre.
    private val emojiPanelButtons = mutableListOf<View>()

    /**
     * Construit le conteneur du clavier : les panneaux alpha et numérique, prêts
     * tous les deux, seul celui du mode courant visible. À appeler une fois, à la
     * création de la vue de saisie ; les bascules de mode passent ensuite par
     * [applyMode].
     */
    fun createKeyboardLayout(): View {
        Log.d("KeyboardLayoutManager", "🎯 createKeyboardLayout - isNumericMode: $isNumericMode")

        keyboardButtons.clear()
        emojiPanelButtons.clear()

        val holder = FrameLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val alpha = buildPanel { createAlphabeticLayout(it) }
        val numeric = buildPanel { createNumericLayout(it) }
        holder.addView(alpha)
        holder.addView(numeric)

        alphaPanel = alpha
        numericPanel = numeric
        panelHolder = holder
        emojiPanel = null
        applyMode()
        return holder
    }

    /** Enveloppe une série de rangées dans le conteneur vertical à padding du clavier. */
    private fun buildPanel(remplir: (LinearLayout) -> Unit): LinearLayout {
        val verticalPaddingPx = dpToPx(verticalPaddingDp(context))
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dpToPx(KEYBOARD_SIDE_PADDING_DP), verticalPaddingPx,
                dpToPx(KEYBOARD_SIDE_PADDING_DP), verticalPaddingPx
            )
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }
        remplir(panel)
        return panel
    }

    /**
     * Affiche le panneau du mode courant, masque les autres. Remplace la
     * reconstruction complète du clavier qui avait lieu à chaque bascule.
     * Idempotent : peut être appelée à chaque `onModeChanged`.
     *
     * Alpha et numérique se masquent en `INVISIBLE` et non `GONE` : les deux
     * ont la même hauteur (quatre rangées), donc rien ne bouge, et la liste
     * d'affichage du panneau masqué reste enregistrée. La bascule n'est alors
     * qu'un redessin, pas une remise en page suivie d'un ré-enregistrement.
     * Le panneau emoji, lui, a une autre hauteur : on le retire vraiment.
     */
    fun applyMode() {
        val holder = panelHolder ?: return
        if (isEmojiMode) rebuildEmojiPanel(holder) else dropEmojiPanel(holder)
        val alphaVisible = !isNumericMode && !isEmojiMode
        alphaPanel?.visibility = if (alphaVisible) View.VISIBLE else View.INVISIBLE
        numericPanel?.visibility = if (isNumericMode && !isEmojiMode) View.VISIBLE else View.INVISIBLE
        emojiPanel?.visibility = if (isEmojiMode) View.VISIBLE else View.GONE
    }

    private fun rebuildEmojiPanel(holder: FrameLayout) {
        dropEmojiPanel(holder)
        val avant = keyboardButtons.size
        val panel = buildPanel { createEmojiLayout(it) }
        emojiPanelButtons.addAll(keyboardButtons.subList(avant, keyboardButtons.size))
        emojiPanel = panel
        holder.addView(panel)
    }

    private fun dropEmojiPanel(holder: FrameLayout) {
        emojiPanel?.let { holder.removeView(it) }
        emojiPanel = null
        if (emojiPanelButtons.isNotEmpty()) {
            keyboardButtons.removeAll(emojiPanelButtons.toSet())
            emojiPanelButtons.clear()
        }
    }
    
    /**
     * Crée le layout alphabétique (AZERTY créole)
     */
    private fun createAlphabeticLayout(mainLayout: LinearLayout) {
        // v10.11.3 : "ò" retiré de cette rangée, qui repasse à 10 touches. Elle en
        // portait 11, ce qui la rendait la plus étroite du clavier alors qu'elle est
        // la plus frappée : mesuré sur Pixel 5, 29,1 dp par touche (4,6 mm) contre
        // 32,4 dp en rangée 2 et 37,0 dp en rangée 3, pour 48,9 % de la frappe ici
        // (fréquences des lettres pondérées par celles des mots de creole_dict.json)
        // contre 23,4 % et 17,5 %. La largeur était donc inversement proportionnelle
        // à l'usage. Sans "ò", chaque touche de la rangée passe à 32,4 dp (5,1 mm),
        // soit 3,3 dp de plus, et les deux rangées de dix touches deviennent
        // identiques (mesuré après coup avec scripts/geo_puces.py, la géométrie
        // rendue ne se déduisant pas des constantes).
        // "ò" ne pesant que 1,24 % des lettres frappées et restant accessible en
        // appui long sur "o" (AccentHandler, où il figure en tête, et affiché dans
        // l'indice de coin de la touche), l'échange se fait contre un appui long sur
        // un caractère rare. Même raisonnement que é et è, dédiés en rangée 4 où ils
        // ne coûtent aucune largeur aux lettres.
        val row1 = RANGEE_1
        val row2 = RANGEE_2
        // v10.11.4 : l'apostrophe redevient une touche visible, ici et non en
        // rangée 4. Cette rangée est celle qui peut le mieux se le permettre : ses
        // touches sont les plus larges du clavier (37,0 dp mesurés, contre 32,4 en
        // rangées 1 et 2 et 28,7 en rangée 4) et elle ne porte que 17,5 % de la
        // frappe. Le financement vient du poids de ⇧ et ⌫, ramené de 1,5 à 1,25
        // (getKeyWeight) : lettres et apostrophe à 34,7 dp, ⇧ et ⌫ à 43,4 dp, donc
        // tout reste plus large que les lettres des deux rangées du dessus, et la
        // barre d'espace n'est pas touchée.
        //
        // La v9.1.0 avait retiré cette touche au motif de « 0 occurrence dans
        // creole_dict.json ». Le constat est exact mais ne mesurait pas le bon
        // corpus : l'orthographe GEREC écrit l'élision avec un trait d'union
        // ("ba-w", "an-nou"), donc un dictionnaire de mots créoles ne peut pas
        // contenir d'apostrophe. En français, que ce clavier écrit aussi et pour
        // lequel il propose des suggestions, elle vaut 5,5 caractères pour mille
        // (prose du dépôt, 152 000 caractères), soit autant que la virgule (6,5) et
        // le point (7,1), qui ont tous deux une touche dédiée.
        //
        // Elle reste sous l'appui long de "," (AccentHandler), comme é et è restent
        // sous celui de "e" malgré leur touche dédiée.
        val row3 = RANGEE_3
        // v8.6.0 : "-" ajouté en touche dédiée (21,7% des mots créoles en
        // contiennent un, fréquence cumulée supérieure à celle de "ò")
        // v9.1.0 : "'" retiré (0 occurrence dans creole_dict.json, contre 1088
        // mots pour "-") au profit d'une touche emoji dédiée ; l'apostrophe
        // reste accessible en appui long sur "," (AccentHandler).
        //
        // Dans un champ d'adresse, é et è cèdent la place à ce qu'une adresse exige
        // (arobase et tiret bas pour un courriel, barre oblique et tiret bas pour
        // une adresse web), dans les mêmes emplacements : aucune touche ne change
        // de largeur, et personne n'écrit du kréyòl dans une adresse. Sans cela,
        // l'arobase n'existait que sous « 123 ».
        val row4 = when (fieldKind) {
            FieldKind.EMAIL -> arrayOf("123", ",", "@", "-", " ", "_", ".", "EMOJI", "⏎")
            FieldKind.URI -> arrayOf("123", ",", "/", "-", " ", "_", ".", "EMOJI", "⏎")
            else -> arrayOf("123", ",", "é", "-", " ", "è", ".", "EMOJI", "⏎")
        }
        
        mainLayout.addView(createKeyboardRow(row1))
        mainLayout.addView(createKeyboardRow(row2))
        mainLayout.addView(createKeyboardRow(row3))
        mainLayout.addView(createKeyboardRow(row4))
    }
    
    /**
     * Crée le layout numérique
     */
    private fun createNumericLayout(mainLayout: LinearLayout) {
        val row1 = arrayOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        // v22.4.0 (repris de LuxKeyb 29.3.0) : « % » prend la place de « & »,
        // qui passe dessous en appui long. « % » n'était atteignable nulle part,
        // « & » ne sert guère qu'aux sigles. Les autres symboles absents d'une
        // page unique (« _ », « $ », « ° », crochets, accolades…) sont en appui
        // long, voir AccentHandler.
        val row2 = arrayOf("-", "/", ":", ";", "(", ")", "€", "%", "@", "\"")
        // v10.12.15 : "#" ajouté. C'est la seule page de symboles du clavier (il
        // n'y a pas de seconde page comme le "=\<" de Gboard), donc son absence
        // signifiait qu'aucun hashtag ne pouvait être écrit sans changer de
        // clavier. La rangée 3 n'avait que 9 touches contre 10 aux rangées 1 et 2 :
        // la dixième aligne simplement leurs largeurs, sans rétrécir aucune touche
        // en deçà de ce qui existe déjà ailleurs. Placé en 9e colonne, sous "@" de
        // la rangée du dessus, l'autre caractère des identifiants et des réseaux.
        val row3 = arrayOf("=", ".", ",", "?", "!", "'", "+", "*", "#", "⌫")
        val row4 = arrayOf("ABC", "EMOJI", " ", "⏎")

        mainLayout.addView(createKeyboardRow(row1))
        mainLayout.addView(createKeyboardRow(row2))
        mainLayout.addView(createKeyboardRow(row3))
        mainLayout.addView(createKeyboardRow(row4))
    }

    /**
     * Crée le layout emoji : jeu exhaustif (~1900 emojis de base, Unicode
     * 16.0, tons de peau en appui long) organisé en catégories avec onglets,
     * chaque catégorie défilant verticalement, le swipe latéral changeant de
     * catégorie (EmojiPickerView, RecyclerView/ViewPager2 virtualisés).
     * Accessible depuis le clavier alphabétique et depuis le mode 123.
     *
     * Reconstruit à chaque entrée en mode emoji (voir [rebuildEmojiPanel]) : la
     * catégorie « Récents » y est figée à la construction, la reconstruire est ce
     * qui la tient à jour d'une ouverture à l'autre.
     */
    private fun createEmojiLayout(mainLayout: LinearLayout) {
        val controlRow = arrayOf("ABC", "⌫", " ", "⏎")

        val picker = EmojiPickerView(context, accentHandler).apply {
            onEmojiSelected = { emoji ->
                // Noté ici et non dans la vue : le panneau reste une vue, et
                // EmojiRecents écarte de lui-même les champs sensibles.
                EmojiRecents.enregistrer(context, emoji)
                interactionListener?.onKeyPress(emoji)
            }
        }

        mainLayout.addView(picker)
        mainLayout.addView(createKeyboardRow(controlRow))
    }
    
    /**
     * Crée une rangée de touches
     */
    private fun createKeyboardRow(keys: Array<String>): LinearLayout {
        val rowLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            // Un LinearLayout horizontal aligne par défaut ses enfants sur la
            // ligne de base de leur texte : une touche au libellé plus petit
            // que ses voisines se retrouve poussée vers le bas pour que les
            // deux lignes de base coïncident. C'est ce qui décalait « 123 » et
            // « ABC », seuls libellés à taille réduite de leur rangée. Les
            // touches doivent s'aligner sur leur cadre, pas sur leur texte.
            isBaselineAligned = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, dpToPx(2), 0, dpToPx(2))
            }
        }
        
        // Sur une tablette couchée, réglage allumé : un vide au milieu, sans
        // touche, qui renvoie chaque moitié contre son bord.
        val touches: List<Pair<String?, Float>> =
            if (rangeesScindees()) scinder(keys, ::poidsTouche) else keys.map { it to getKeyWeight(it) }
        val totalWeight = touches.sumOf { it.second.toDouble() }.toFloat()

        for ((key, weight) in touches) {
            if (key == null) {
                rowLayout.addView(View(context).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, weight)
                })
                continue
            }
            // createKeyButton() alimente déjà keyboardButtons avec la touche
            // interactive brute (avant l'éventuel enrobage des indices de coin) ;
            // un second ajout ici dupliquait chaque touche dans la liste.
            val button = createKeyButton(key, totalWeight, weight)
            rowLayout.addView(button)
        }
        
        return rowLayout
    }
    
    /**
     * Crée un bouton de touche individuel (Button ou ImageButton selon le type)
     */
    private fun createKeyButton(key: String, totalWeight: Float, poids: Float = getKeyWeight(key)): View {
        // Déterminer si on utilise une icône Material Design
        val useIcon = key in listOf("⌫", "⏎", "⇧")
        
        val button: View = if (useIcon) {
            // Créer un ImageButton pour les touches avec icônes
            android.widget.ImageButton(context).apply {
                // Définir l'icône selon la touche
                setImageResource(when (key) {
                    "⌫" -> R.drawable.ic_backspace
                    "⏎" -> iconeEntree().first
                    "⇧" -> if (isCapsLock) R.drawable.ic_shift_caps
                           else if (isCapitalMode) R.drawable.ic_shift_on
                           else R.drawable.ic_shift_off
                    else -> R.drawable.ic_backspace // Fallback
                })
                
                // Teinter l'icône en blanc pour visibilité sur fond coloré
                setColorFilter(Color.WHITE)
                
                // Padding de l'icône, différent selon la touche et proportionnel à la
                // hauteur de touche : écrit en dur, il mangeait la même hauteur sur une
                // touche réduite, et l'icône y devenait deux fois plus petite qu'en
                // portrait (constaté en paysage, 12 dp de flèche dans une touche de 36).
                // Les rapports reprennent les valeurs d'origine, rapportées aux 48 dp
                // de la hauteur nominale.
                val iconPaddingRatio = when (key) {
                    // Entrée : 8 dp jusqu'en 10.12.8. Sa touche est la plus
                    // étroite des trois porteuses d'icône (poids 1 contre 1,25
                    // pour shift et retour arrière) et sa flèche la plus large :
                    // c'est donc la largeur qui borne sa mise à l'échelle, et le
                    // padding y coûte deux fois, en largeur comme en hauteur.
                    // Réduit à 4 dp, il laisse la flèche remplir la touche comme
                    // ses voisines remplissent les leurs.
                    "⏎" -> 4f / BUTTON_HEIGHT_DP
                    "⌫" -> 10f / BUTTON_HEIGHT_DP // Padding moyen pour Backspace
                    // Shift : 12 dp jusqu'en 10.12.6, ce qui le faisait paraître
                    // plus petit que ses voisines une fois les lettres agrandies
                    // (36 px de flèche contre 51 pour la corbeille et 54 pour un
                    // « b », mesurés sur un Galaxy A15). Deux causes cumulées :
                    // le plus fort padding des trois icônes, et un tracé qui
                    // n'occupe que 62 % de la hauteur de son cadre là où celui
                    // de la corbeille en remplit près de 80. Le padding
                    // compense la différence de tracé.
                    else -> 6f / BUTTON_HEIGHT_DP
                }
                val iconPadding = (keyHeightPx() * iconPaddingRatio).toInt()
                setPadding(iconPadding, iconPadding, iconPadding, iconPadding)
                if (key == "⏎") appliquerPaddingEntree(this)
                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                
                // Description pour accessibilité
                contentDescription = when (key) {
                    "⌫" -> "Supprimer"
                    "⏎" -> descriptionEntree()
                    "⇧" -> "Majuscule"
                    else -> key
                }
                
                // Stocker la clé dans le tag pour identification
                tag = key
                
                // Calcul du poids selon le type de touche
                val weight = poids
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    keyHeightPx(),
                    weight
                ).apply {
                    setMargins(
                        dpToPx(BUTTON_MARGIN_DP), 0, 
                        dpToPx(BUTTON_MARGIN_DP), 0
                    )
                }
            }
        } else {
            // Créer un Button classique pour les autres touches
            Button(context).apply {
                text = getDisplayText(key)
                // La touche brute est mémorisée ici, comme sur les ImageButton :
                // getKeyFromButton() la relisait depuis le libellé affiché, ce
                // qui ne survit pas aux touches dont le libellé diffère de la
                // touche (" " → "Potomitan™", "EMOJI" → "😀", "ABC"). Voir le
                // commentaire de getKeyFromButton().
                tag = key
                // « 123 » et « ABC » ne tiennent pas en pleine taille dans la
                // largeur d'une touche en portrait : le libellé se renvoyait à la
                // ligne et sa seconde ligne débordait sous le bas de la touche
                maxLines = 1
                // Le thème AppCompat d'une activité impose textAllCaps=true
                // aux Button : les touches doivent refléter exactement l'état
                // shift, quel que soit le contexte (IME ou clavier d'essai)
                isAllCaps = false
                // Button a une élévation/StateListAnimator implicite qui le
                // fait dessiner par-dessus ses voisins ajoutés après lui dans
                // un FrameLayout, quel que soit l'ordre d'ajout (constaté en
                // testant les indices d'appui long v8.3.0 : un enfant ajouté
                // après restait invisible tant que ceci n'était pas neutralisé).
                elevation = 0f
                stateListAnimator = null
                // Taille de police dérivée de la hauteur de touche, en pixels :
                // le clavier doit rester lisible sans dépendre de l'échelle de
                // police du système, qui pourrait faire déborder la lettre de sa
                // touche. Les libellés longs (Potomitan™ sur l'espace, les modes
                // "123" et "ABC") gardent leur taille réduite, sans quoi ils ne
                // tiennent plus sur une seule ligne dans une touche étroite.
                val labelRatio = when (key) {
                    " " -> SPACE_LABEL_TEXT_RATIO
                    "123", "ABC" -> WIDE_LABEL_TEXT_RATIO
                    else -> KEY_TEXT_HEIGHT_RATIO
                }
                val widthRatio = if (key == "EMOJI") EMOJI_WIDTH_RATIO else LABEL_WIDTH_RATIO
                val taillePx = minOf(
                    keyHeightPx() * labelRatio,
                    keyWidthPx(poids, totalWeight) * widthRatio
                )
                setTextSize(TypedValue.COMPLEX_UNIT_PX, taillePx)
                // Même raison que pour les puces de suggestion : la réserve de
                // police au-dessus de la lettre est plus épaisse que celle du
                // dessous, ce qui pose le caractère trop bas dans sa touche.
                includeFontPadding = false
                // Graisse normale : à la taille de police calculée ci-dessus, le
                // gras d'origine couvrait un tiers de pixels sombres en plus
                // (6,5 % contre 4,7 % sur les trois rangées de lettres, mesuré
                // sur émulateur 440 dpi) et refermait les contreformes du g et
                // du m. Les touches sont déjà séparées par leur fond et leur
                // ombre : la lettre n'a pas besoin d'être épaissie pour se viser.
                setTypeface(typeface, Typeface.NORMAL)
                // Le style Button par défaut apporte 30 px de padding sur chaque
                // bord, hérités de son fond d'origine. L'apparence des touches
                // vient entièrement du GradientDrawable posé plus bas, et ce
                // padding ne fait que rogner le texte : sur une touche réduite en
                // paysage il ne restait que 45 px pour une ligne de 57, coupant
                // les jambages (q, g, j, p, y) ; en portrait c'est lui qui
                // tronquait le libellé « 123 » en « 12 ».
                setPadding(0, 0, 0, 0)
                minHeight = 0
                minWidth = 0
                
                // Calcul du poids selon le type de touche
                val weight = poids
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    keyHeightPx(),
                    weight
                ).apply {
                    setMargins(
                        dpToPx(BUTTON_MARGIN_DP), 0, 
                        dpToPx(BUTTON_MARGIN_DP), 0
                    )
                }
            }
        }
        
        // Application du style Guadeloupe
        applyGuadeloupeStyleToView(button, key)
        
        // Ajouter le bouton à la liste de suivi
        keyboardButtons.add(button)
        
        // Configuration des événements tactiles
        setupButtonInteractions(button, key)

        // Aperçu des options d'appui long dans les coins de la touche (v8.3.0)
        val hints = accentHandler?.takeIf { it.hasAccents(key) }?.getCornerHintsForKey(key)
        if (!hints.isNullOrEmpty()) {
            return wrapWithLongPressHints(button, hints, key)
        }

        // 🌐 Indice visuel : l'appui long sur la barre d'espace change de clavier
        // système (voir setupSpaceLongPress). Seulement sur l'IME réel
        // (accentHandler non nul) : le clavier de démo des Réglages n'a pas de
        // fenêtre système pour ouvrir le sélecteur de claviers.
        if (key == " " && accentHandler != null) {
            return wrapWithSpaceGlobeHint(button)
        }

        return button
    }

    /**
     * Superpose un petit indice 🌐 dans le coin de la barre d'espace, pour rendre
     * découvrable l'appui long sans ajouter de touche dédiée qui réduirait la
     * largeur des touches déjà denses de la rangée du bas.
     */
    private fun wrapWithSpaceGlobeHint(inner: View): FrameLayout {
        val outerParams = inner.layoutParams
        inner.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        val hint = TextView(context).apply {
            text = "🌐"
            setTextSize(TypedValue.COMPLEX_UNIT_PX, keyHeightPx() * HINT_TEXT_HEIGHT_RATIO * 1.2f)
            // Reste à 0xCC, plus franc que la signature depuis la 10.12.9 : celle-ci
            // ne dit rien à faire, l'indice si.
            setTextColor(Color.parseColor("#CCFFFFFF"))
            isClickable = false
            isFocusable = false
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.END
            ).apply {
                setMargins(0, dpToPx(2), dpToPx(4), 0)
            }
        }
        return FrameLayout(context).apply {
            layoutParams = outerParams
            addView(inner)
            addView(hint)
        }
    }

    /**
     * Enveloppe une touche dans un FrameLayout pour superposer, en haut et en
     * bas du côté droit, un aperçu des deux premières options d'appui long. La
     * touche d'origine garde exactement sa zone tactile, son style et son
     * ancrage pour la popup d'accents (le FrameLayout se contente de prendre sa
     * place dans la rangée) ; keyboardButtons ne référence jamais ce
     * FrameLayout, seulement la touche brute qu'il contient.
     */
    private fun wrapWithLongPressHints(inner: View, hints: List<String>, key: String): FrameLayout {
        val outerParams = inner.layoutParams
        inner.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )

        val hintColor = hintColorFor(key)

        return FrameLayout(context).apply {
            layoutParams = outerParams
            addView(inner)
            addView(createHintLabel(hints[0], Gravity.TOP or Gravity.END, hintColor))
            if (hints.size > 1) {
                addView(createHintLabel(hints[1], Gravity.BOTTOM or Gravity.END, hintColor))
            }
        }
    }

    /**
     * Couleur d'un indice de coin : celle des deux encres, sombre ou blanche,
     * qui contraste le plus avec le fond de la touche.
     *
     * Elle ne peut être ni figée en gris foncé (invisible sur l'orange des
     * touches « , » et « . »), ni recopiée du libellé : le libellé de ces
     * touches est blanc, or du blanc sur cet orange plafonne à 2:1 quand du
     * sombre atteint 5:1. Un fond de milieu de gamme porte mieux une encre
     * sombre qu'une encre claire, et seul le calcul de contraste le voit.
     */
    private fun hintColorFor(key: String): Int {
        val fond = keyBackgroundColors(key).let { melangerCouleurs(it.first(), it.last()) }
        val sombre = Color.parseColor("#333333")
        val encre = if (contraste(sombre, fond) >= contraste(Color.WHITE, fond)) sombre else Color.WHITE
        // Un fond blanc laisse une marge de contraste telle que l'indice peut
        // rester discret ; sur un fond coloré cette marge est déjà consommée, et
        // à cette taille de glyphe l'anti-crénelage en mange encore une part :
        // mesuré sur capture, l'atténuation y coûtait un point de contraste.
        val alpha = if (contraste(encre, fond) > 8f) 0x99 else 0xFF
        return Color.argb(alpha, Color.red(encre), Color.green(encre), Color.blue(encre))
    }

    /** Moyenne de deux couleurs, pour juger un dégradé sur sa teinte médiane. */
    private fun melangerCouleurs(a: Int, b: Int): Int = Color.rgb(
        (Color.red(a) + Color.red(b)) / 2,
        (Color.green(a) + Color.green(b)) / 2,
        (Color.blue(a) + Color.blue(b)) / 2
    )

    /** Rapport de contraste WCAG entre deux couleurs opaques, de 1 à 21. */
    private fun contraste(a: Int, b: Int): Float {
        val la = luminanceRelative(a)
        val lb = luminanceRelative(b)
        return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
    }

    private fun luminanceRelative(couleur: Int): Float {
        fun canal(v: Int): Float {
            val c = v / 255f
            return if (c <= 0.03928f) c / 12.92f else Math.pow(((c + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
        }
        return 0.2126f * canal(Color.red(couleur)) +
               0.7152f * canal(Color.green(couleur)) +
               0.0722f * canal(Color.blue(couleur))
    }

    private fun createHintLabel(hintText: String, gravity: Int, textColor: Int): TextView {
        return TextView(context).apply {
            text = hintText
            setTextSize(TypedValue.COMPLEX_UNIT_PX, keyHeightPx() * HINT_TEXT_HEIGHT_RATIO)
            setTextColor(textColor)
            isClickable = false
            isFocusable = false
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                gravity
            ).apply {
                setMargins(0, dpToPx(2), dpToPx(3), dpToPx(2))
            }
        }
    }
    
    /**
     * Dégradé de fond d'une touche, du haut vers le bas. Extrait de
     * applyGuadeloupeStyleToView() pour que hintColorFor() puisse interroger la
     * même source : la lisibilité d'un indice de coin se juge contre le fond sur
     * lequel il est posé, pas contre le libellé de la touche.
     */
    private fun keyBackgroundColors(key: String): IntArray = keyBackground(key).couleurs()

    /**
     * Fond d'une touche, dans la palette du thème en cours.
     *
     * Le vert tropical (Entrée et changements de mode), l'orange caraïbe (la
     * ponctuation) et le bleu caraïbe (la barre d'espace) sont les mêmes en clair
     * et en sombre : ce sont les couleurs produit de la charte, et c'est à elles
     * que le clavier se reconnaît. Seules les touches non colorées basculent, du
     * blanc à l'anthracite.
     */
    private fun keyBackground(key: String): KeyboardTheme.Degrade {
        val p = KeyboardTheme.palette()
        return when (key) {
            "⇧" -> when {
                isCapsLock -> p.toucheCaps
                isCapitalMode -> p.toucheMaj
                else -> p.toucheAccentuee
            }
            "⌫" -> p.toucheSuppr
            "⏎", "123", "ABC", "EMOJI" -> p.vert
            ",", ".", "'", "-" -> p.orange
            // Touches créoles dédiées, sur la même nuance que le shift au repos
            "à", "è", "ò", "é", "ù", "ì", "ç" -> p.toucheAccentuee
            " " -> p.bleu
            else -> p.touche
        }
    }

    /**
     * Encre d'une touche, choisie sur le fond et non sur la touche.
     *
     * C'est exactement ce qu'il faut pour un thème : les trois couleurs produit ne
     * bougeant pas d'un thème à l'autre, leurs encres non plus, et seul le cas des
     * touches non colorées suit la palette.
     */
    private fun keyForeground(key: String): Int {
        val p = KeyboardTheme.palette()
        return when (keyBackground(key)) {
            p.vert, p.orange, p.bleu -> p.encreSurCouleur
            p.toucheMaj, p.toucheCaps -> p.encreAttenuee
            else -> p.encre
        }
    }

    /**
     * Applique le style visuel spécifique à la Guadeloupe (supporte Button et ImageButton)
     */
    private fun applyGuadeloupeStyleToView(view: View, key: String) {
        val drawable = GradientDrawable().apply {
            cornerRadius = dpToPx(CORNER_RADIUS_DP.toInt()).toFloat()
            
            setColors(keyBackgroundColors(key))
            orientation = GradientDrawable.Orientation.TOP_BOTTOM
            
            // Bordure subtile, qui détache la touche du fond du clavier. Elle
            // compte davantage en thème sombre, où l'écart entre les deux est
            // plus faible qu'entre le blanc d'une touche et le gris du fond.
            setStroke(dpToPx(1), KeyboardTheme.palette().bordure)
        }
        
        view.background = drawable
        
        // Couleur du texte (seulement pour Button, pas ImageButton)
        if (view is Button) {
            view.setTextColor(when (key) {
                // Potomitan™ : 0xCC jusqu'en 10.12.8, soit un blanc encore franc
                // sur le bleu de l'espace. Ramené à 0x73, le mot reste lisible de
                // près sans revendiquer le regard pendant la frappe. Le bleu ne
                // bougeant pas d'un thème à l'autre, cette signature non plus.
                " " -> Color.parseColor("#73FFFFFF")
                else -> keyForeground(key)
            })
            
            // Ombre portée pour l'effet de profondeur.
            // L'espace en est exempté : son ombre détourait la signature sur le
            // bleu et lui rendait la présence que l'alpha vient de lui retirer.
            if (key != " ") {
                // setShadowLayer() sous rendu accéléré matériellement rendait le
                // texte invisible selon le pilote GPU (signalé Honor 200 / Magic
                // UI, commit caa64aca). Le calque logiciel écarte ce bug mais fait
                // re-rastériser chaque touche à chaque (re)construction : ~18 ms
                // d'upload GPU sur A21s (PERF_CLAVIER.md). On le réserve donc aux
                // familles concernées et on garde l'ombre partout.
                if (forcerRenduLogiciel) {
                    view.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                }
                view.setShadowLayer(SHADOW_RADIUS, 0f, dpToPx(1).toFloat(), Color.parseColor("#40000000"))
            }
        }
        
        // Teinte de l'icône pour ImageButton : même encre que le libellé d'une
        // touche de même fond (shift et retour arrière suivent le thème, la
        // flèche d'Entrée reste blanche sur son vert).
        if (view is android.widget.ImageButton) {
            view.setColorFilter(keyForeground(key))
        }
    }
    
    /**
     * Applique le style visuel spécifique à la Guadeloupe (compatibilité avec ancien code)
     */
    private fun applyGuadeloupeStyle(button: Button, key: String) {
        applyGuadeloupeStyleToView(button, key)
    }
    
    /**
     * Configure les interactions tactiles pour un bouton
     */
    private fun setupButtonInteractions(button: View, key: String) {
        // Le son de frappe est joué explicitement par KeyFeedback, avec l'effet propre
        // à la touche. Sans cette ligne, performClick() y ajouterait son clic
        // d'interface générique et chaque touche sonnerait deux fois.
        button.isSoundEffectsEnabled = false

        // 🌐 Appui long personnalisé pour la barre d'espace (1 seconde)
        if (key == " ") {
            // Pas de setOnClickListener ici : setupSpaceLongPress() gère déjà le clic
            // court via son OnTouchListener. Les deux coexistant provoquaient un double
            // appel à onKeyPress() (l'OnTouchListener ne consomme jamais l'événement, donc
            // le clic natif se déclenchait aussi) → double espace inséré à chaque frappe.
            button.setOnLongClickListener(null) // Désactiver le listener par défaut
            setupSpaceLongPress(button, key)
            // Le globe est dessiné, pas tactile : sans cette action, un lecteur
            // d'écran n'aurait aucun moyen d'atteindre le changement de clavier,
            // que seul l'appui long d'une seconde déclenche.
            if (accentHandler != null) {
                ViewCompat.addAccessibilityAction(
                    button, context.getString(R.string.touche_changer_clavier)
                ) { _, _ ->
                    interactionListener?.onLongPress(key, button)
                    true
                }
            }
        } else if (accentHandler?.hasAccents(key) == true) {
            button.setOnClickListener {
                interactionListener?.onKeyPress(key)
            }
            // Pas de long-clic natif : son délai, fixé par le système, s'ajoutait
            // au nôtre. Le minuteur vit dans addAccentKeyTouch.
            button.isLongClickable = false
            addAccentKeyTouch(button, key)
            // Sans long-clic natif, TalkBack perdrait son action « appui long »
            // sur ces touches : elle est redéclarée ici, et ouvre la popup.
            ViewCompat.replaceAccessibilityAction(
                button,
                AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_LONG_CLICK,
                "Autres caractères"
            ) { vue, _ ->
                interactionListener?.onLongPress(key, vue)
                true
            }
        } else {
            button.setOnClickListener {
                interactionListener?.onKeyPress(key)
            }
            button.setOnLongClickListener {
                interactionListener?.onLongPress(key, button)
                true
            }
            // Animation tactile pour les touches autres que la barre d'espace
            addTouchAnimation(button, key)
        }
    }
    
    /**
     * 🌐 Gestes de la barre d'espace : appui court, appui long d'une seconde
     * (sélecteur de claviers) et, depuis la v14.0.0, glissement horizontal pour
     * déplacer le curseur.
     *
     * Les trois cohabitent dans un seul `OnTouchListener` parce qu'ils se
     * départagent : passé le seuil de glissement, le timer d'appui long est
     * annulé et le relâchement n'insère plus d'espace. Poser le curseur en
     * traversant un mot ne doit pas laisser un espace derrière soi.
     *
     * Le listener rend `false` partout, comme avant : `View.onTouchEvent`
     * consomme alors le ACTION_DOWN parce que la vue est cliquable, ce qui
     * garantit que les ACTION_MOVE et le ACTION_UP continuent d'arriver ici
     * même quand le doigt a quitté la barre. C'est ce qui donne au geste toute
     * la largeur de l'écran plutôt que la seule largeur de la touche.
     */
    private fun setupSpaceLongPress(button: View, key: String) {
        val slopPx = android.view.ViewConfiguration.get(context).scaledTouchSlop
        val stepPx = dpToPx(SPACE_CURSOR_STEP_DP).toFloat()

        button.setOnTouchListener { view, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    annulerAppuiLongEnAttente()
                    isSpaceLongPressTriggered = false
                    isSpaceCursorMode = false
                    spaceCursorAnchorX = event.x
                    
                    // Animation d'appui (100ms)
                    view.animate()
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .setDuration(100)
                        .start()
                    
                    KeyFeedback.onKeyPress(view, key)
                    
                    // Démarrer le timer de 1 seconde pour l'appui long
                    spaceLongPressRunnable = Runnable {
                        isSpaceLongPressTriggered = true
                        Log.d(TAG, "⏱️ Appui long 1s détecté sur barre d'espace")
                        interactionListener?.onLongPress(key, button)
                    }
                    spaceLongPressHandler.postDelayed(spaceLongPressRunnable!!, SPACE_LONG_PRESS_DELAY)
                    
                    false
                }
                android.view.MotionEvent.ACTION_MOVE -> {
                    if (!isSpaceCursorMode) {
                        // Le seuil est celui du système (scaledTouchSlop) et non une
                        // valeur maison : c'est la distance en dessous de laquelle
                        // Android considère qu'un doigt n'a pas bougé, et la prendre
                        // telle quelle évite de déclencher un glissement sur le
                        // tremblement qui accompagne un appui long volontaire.
                        if (kotlin.math.abs(event.x - spaceCursorAnchorX) > slopPx) {
                            isSpaceCursorMode = true
                            spaceLongPressRunnable?.let { spaceLongPressHandler.removeCallbacks(it) }
                            // L'ancre repart du point courant : sans cela le curseur
                            // sauterait du seuil déjà parcouru dès le premier cran.
                            spaceCursorAnchorX = event.x
                            releaseKeyScale(view)
                            Log.d(TAG, "↔️ Glissement du curseur engagé sur la barre d'espace")
                        }
                    } else {
                        val steps = cursorStepsFor(event.x - spaceCursorAnchorX, stepPx)
                        if (steps != 0) {
                            spaceCursorAnchorX += steps * stepPx
                            KeyFeedback.onCursorStep(view)
                            interactionListener?.onSpaceCursorMove(steps)
                        }
                    }
                    false
                }
                android.view.MotionEvent.ACTION_UP -> {
                    // Annuler le timer si relâché avant 1 seconde
                    spaceLongPressRunnable?.let { spaceLongPressHandler.removeCallbacks(it) }
                    
                    releaseKeyScale(view)
                    
                    interactionListener?.onKeyRelease()
                    
                    when {
                        // Un glissement n'écrit rien : il a déplacé le curseur
                        isSpaceCursorMode -> {
                            isSpaceCursorMode = false
                            interactionListener?.onSpaceCursorEnd()
                        }
                        // Si relâché rapidement (pas d'appui long), c'est un clic normal
                        !isSpaceLongPressTriggered -> interactionListener?.onKeyPress(key)
                    }
                    
                    false
                }
                android.view.MotionEvent.ACTION_CANCEL -> {
                    // Annuler le timer en cas d'annulation
                    spaceLongPressRunnable?.let { spaceLongPressHandler.removeCallbacks(it) }
                    
                    releaseKeyScale(view)
                    
                    interactionListener?.onKeyRelease()
                    if (isSpaceCursorMode) {
                        isSpaceCursorMode = false
                        interactionListener?.onSpaceCursorEnd()
                    }
                    false
                }
                else -> false
            }
        }
    }

    /** Animation de relâchement (120 ms), commune aux fins de geste de l'espace. */
    private fun releaseKeyScale(view: View) {
        view.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(120)
            .start()
    }
    
    /**
     * Animation d'appui, vibration et son de frappe sur un bouton de touche.
     *
     * Le retour part sur ACTION_DOWN, à l'instant où le doigt se pose, comme sur
     * tous les claviers : la frappe se sent et s'entend avant le relâchement. La
     * touche est passée pour que le son soit celui de sa nature (espace,
     * suppression, entrée ou frappe standard).
     */
    private fun addTouchAnimation(view: View, key: String) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    annulerAppuiLongEnAttente()

                    // Animation d'appui (100ms comme l'original)
                    v.animate()
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .setDuration(100)
                        .start()
                    
                    KeyFeedback.onKeyPress(v, key)
                    
                    false
                }
                android.view.MotionEvent.ACTION_UP, 
                android.view.MotionEvent.ACTION_CANCEL -> {
                    // Animation de relâchement (120ms comme l'original)
                    v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(120)
                        .start()
                    
                    interactionListener?.onKeyRelease()
                    false
                }
                else -> false
            }
        }
    }
    
    /**
     * Gestes d'une touche à accents : appui court, ou appui long qui ouvre la
     * popup d'accents (v23.0.0, repris de LuxKeyb 29.5.0).
     *
     * Le minuteur part sur ACTION_DOWN, avec le délai choisi dans les réglages
     * (0,3 s par défaut). Il est abandonné si le doigt se lève avant, s'il sort
     * de la touche, ou si une autre touche est posée entre-temps.
     *
     * Quand la popup s'est ouverte, le relâchement ne doit pas écrire en plus
     * la lettre de base. Le long-clic natif s'en chargeait en consommant le
     * geste ; ici, le relâchement est converti en ACTION_CANCEL pour la touche,
     * qui perd son état enfoncé sans déclencher son clic.
     */
    private fun addAccentKeyTouch(view: View, key: String) {
        val slopPx = android.view.ViewConfiguration.get(context).scaledTouchSlop

        view.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    annulerAppuiLongEnAttente()

                    v.animate()
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .setDuration(100)
                        .start()

                    KeyFeedback.onKeyPress(v, key)

                    appuiLongVue = v
                    appuiLongDeclenche = false
                    val tache = Runnable {
                        appuiLongEnAttente = null
                        appuiLongDeclenche = true
                        KeyFeedback.onLongPress(v)
                        interactionListener?.onLongPress(key, v)
                    }
                    appuiLongEnAttente = tache
                    appuiLongHandler.postDelayed(
                        tache, KeyboardPreferences.delaiAppuiLong(context).ms
                    )
                    false
                }
                android.view.MotionEvent.ACTION_MOVE -> {
                    // Même tolérance que le long-clic natif : la touche, plus la
                    // marge sous laquelle Android tient un doigt pour immobile.
                    val horsDeLaTouche = event.x < -slopPx || event.y < -slopPx ||
                            event.x > v.width + slopPx || event.y > v.height + slopPx
                    if (appuiLongVue === v && horsDeLaTouche) {
                        annulerAppuiLongEnAttente()
                    }
                    false
                }
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    releaseKeyScale(v)

                    val popupOuverte = appuiLongVue === v && appuiLongDeclenche
                    if (appuiLongVue === v) {
                        annulerAppuiLongEnAttente()
                        appuiLongVue = null
                        appuiLongDeclenche = false
                    }
                    interactionListener?.onKeyRelease()

                    if (popupOuverte && event.action == android.view.MotionEvent.ACTION_UP) {
                        val annulation = android.view.MotionEvent.obtain(event).apply {
                            action = android.view.MotionEvent.ACTION_CANCEL
                        }
                        v.onTouchEvent(annulation)
                        annulation.recycle()
                        true
                    } else {
                        false
                    }
                }
                else -> false
            }
        }
    }

    /** Abandonne l'appui long en attente, sans toucher à une popup déjà ouverte. */
    private fun annulerAppuiLongEnAttente() {
        appuiLongEnAttente?.let { appuiLongHandler.removeCallbacks(it) }
        appuiLongEnAttente = null
    }

    /**
     * Met à jour l'affichage du clavier selon l'état actuel
     */
    
    /**
     * Met à jour les états internes du clavier
     */
    /**
     * Action de la touche Entrée dans le champ courant, telle que la calcule
     * [InputProcessor.actionEntree] ; `null` pour un retour à la ligne.
     */
    private var actionEntree: Int? = null

    /**
     * Icône et paddings horizontal et vertical (en dp, rapportés à la hauteur
     * nominale) de la touche Entrée. Elle n'a pas la même largeur partout :
     * étroite sur les lettres (poids 1), large sur la page 123. Sur les lettres
     * l'icône est bornée par la largeur, et un padding de 10 dp comme celui de
     * la corbeille réduisait la loupe à un point ; sur la page 123 elle est
     * bornée par la hauteur, et 5 dp y faisaient une coche énorme (constaté sur
     * Pixel 9, côté LuxKeyb). D'où deux marges : étroite sur les côtés, large en
     * haut et en bas. La flèche de retour garde ses 4 dp tout autour.
     */
    private fun iconeEntree(): Triple<Int, Float, Float> = when (actionEntree) {
        EditorInfo.IME_ACTION_SEARCH -> Triple(R.drawable.ic_enter_search, 6f, 12f)
        EditorInfo.IME_ACTION_SEND -> Triple(R.drawable.ic_enter_send, 5f, 12f)
        EditorInfo.IME_ACTION_GO,
        EditorInfo.IME_ACTION_NEXT -> Triple(R.drawable.ic_enter_next, 6f, 12f)
        EditorInfo.IME_ACTION_DONE -> Triple(R.drawable.ic_enter_done, 5f, 13f)
        else -> Triple(R.drawable.ic_keyboard_return, 4f, 4f)
    }

    private fun appliquerPaddingEntree(bouton: View) {
        val (_, cotes, hautBas) = iconeEntree()
        val h = (keyHeightPx() * cotes / BUTTON_HEIGHT_DP).toInt()
        val v = (keyHeightPx() * hautBas / BUTTON_HEIGHT_DP).toInt()
        bouton.setPadding(h, v, h, v)
    }

    private fun descriptionEntree(): String = when (actionEntree) {
        EditorInfo.IME_ACTION_SEARCH -> "Rechercher"
        EditorInfo.IME_ACTION_SEND -> "Envoyer"
        EditorInfo.IME_ACTION_GO -> "Aller"
        EditorInfo.IME_ACTION_NEXT -> "Suivant"
        EditorInfo.IME_ACTION_DONE -> "Terminé"
        else -> "Entrée"
    }

    /**
     * Change l'icône de la touche Entrée sur les panneaux déjà construits : le
     * service garde la vue d'une saisie à l'autre, et un champ de recherche peut
     * succéder à un champ de message sans reconstruction. Les deux panneaux
     * (lettres et 123) ont chacun leur touche Entrée, toutes deux mises à jour.
     */
    fun definirActionEntree(action: Int?) {
        if (action == actionEntree) return
        actionEntree = action
        val icone = iconeEntree().first
        keyboardButtons.filter { getKeyFromButton(it) == "⏎" }.forEach { bouton ->
            if (bouton is android.widget.ImageButton) {
                bouton.setImageResource(icone)
                appliquerPaddingEntree(bouton)
                bouton.contentDescription = descriptionEntree()
            }
        }
    }

    fun updateKeyboardStates(isNumeric: Boolean, isEmoji: Boolean, isCapital: Boolean, isCapsLock: Boolean) {
        Log.e("SHIFT_REAL_DEBUG", "🚨 UPDATING KEYBOARD STATES! isCapital=$isCapital, isCapsLock=$isCapsLock")
        this.isNumericMode = isNumeric
        this.isEmojiMode = isEmoji
        this.isCapitalMode = isCapital
        this.isCapsLock = isCapsLock
    }

    fun updateKeyboardDisplay() {
        Log.e("SHIFT_REAL_DEBUG", "🚨🚨🚨 updateKeyboardDisplay() CALLED! 🚨🚨🚨")
        
        val shiftButtons = keyboardButtons.filter { getKeyFromButton(it) == "⇧" }
        Log.e("SHIFT_REAL_DEBUG", "🔢 NOMBRE DE BOUTONS SHIFT TROUVÉS: ${shiftButtons.size}")
        Log.e("SHIFT_REAL_DEBUG", "📊 ÉTAT ACTUEL: isCapitalMode=$isCapitalMode, isCapsLock=$isCapsLock")
        
        keyboardButtons.forEach { button ->
            val key = getKeyFromButton(button)
            
            // Mise à jour du style pour la touche Shift
            if (key == "⇧") {
                Log.e("SHIFT_REAL_DEBUG", "🚨 UPDATING SHIFT BUTTON! isCapitalMode=$isCapitalMode, isCapsLock=$isCapsLock")
                
                // Si c'est un ImageButton, mettre à jour l'icône
                if (button is android.widget.ImageButton) {
                    val newIcon = if (isCapsLock) R.drawable.ic_shift_caps
                                  else if (isCapitalMode) R.drawable.ic_shift_on
                                  else R.drawable.ic_shift_off
                    button.setImageResource(newIcon)
                    // Le fond doit suivre l'état au même titre que l'icône :
                    // applyGuadeloupeStyleToView() prévoit un dégradé gris pour
                    // la majuscule enclenchée, mais seule la branche Button
                    // ci-dessous restylait la touche : shift étant une
                    // ImageButton, ce gris n'était jamais rendu et le fond
                    // restait blanc dans les trois états.
                    applyGuadeloupeStyleToView(button, key)
                    Log.e("SHIFT_REAL_DEBUG", "🎨 ICON UPDATED TO: ${if (isCapsLock) "CAPS" else if (isCapitalMode) "ON" else "OFF"}")
                } else if (button is Button) {
                    // Si c'est un Button classique, mettre à jour le texte
                    button.text = getDisplayText(key)
                    applyGuadeloupeStyle(button, key)
                }
                
                Log.e("SHIFT_REAL_DEBUG", "🚨 SHIFT STYLE APPLIED!")
            } else if (button is Button) {
                // Pour les autres touches, mettre à jour le texte normalement
                button.text = getDisplayText(key)
            }
        }
    }
    
    /**
     * Commute entre les modes majuscule/minuscule
     */
    fun toggleCapsMode(): Boolean {
        when {
            !isCapitalMode && !isCapsLock -> {
                isCapitalMode = true
                isCapsLock = false
            }
            isCapitalMode && !isCapsLock -> {
                isCapitalMode = true
                isCapsLock = true
            }
            else -> {
                isCapitalMode = false
                isCapsLock = false
            }
        }
        // ❌ SUPPRIMÉ: updateKeyboardDisplay() - déjà appelé par InputProcessor
        Log.e("SHIFT_REAL_DEBUG", "🚨 toggleCapsMode: isCapital=$isCapitalMode, isCapsLock=$isCapsLock")
        return isCapitalMode
    }
    
    /**
     * Commute entre mode alphabétique et numérique. Depuis le layout emoji, la
     * touche "ABC" partage ce même point d'entrée : dans ce cas on revient à
     * l'alphabétique (pas un toggle numérique, qui rouvrirait le mode 123).
     */
    fun switchKeyboardMode(): Boolean {
        if (isEmojiMode) {
            isEmojiMode = false
            isNumericMode = false
        } else {
            isNumericMode = !isNumericMode
        }
        return isNumericMode
    }
    
    /**
     * Retourne l'état actuel du mode numérique sans le modifier
     */
    fun isNumericMode(): Boolean {
        return isNumericMode
    }

    /**
     * Retourne l'état actuel du mode emoji sans le modifier
     */
    fun isEmojiMode(): Boolean {
        return isEmojiMode
    }

    /**
     * Active le layout emoji (accessible depuis le mode 123)
     */
    fun switchToEmojiMode() {
        isEmojiMode = true
        isNumericMode = false
        Log.d("KeyboardLayoutManager", "😀 MODE EMOJI ACTIVÉ")
    }

    /**
     * Force le mode alphabétique (pour l'initialisation)
     */
    fun switchKeyboardModeToAlphabetic() {
        isNumericMode = false
        isEmojiMode = false
        Log.d("KeyboardLayoutManager", "🔤 MODE FORCÉ À ALPHABÉTIQUE")
    }

    /**
     * Garantit que le clavier démarre en mode alphabétique
     */
    private fun ensureAlphabeticMode() {
        isNumericMode = false
        isEmojiMode = false
        isCapitalMode = false
        isCapsLock = false
        Log.d("KeyboardLayoutManager", "🚀 INITIALISATION : Mode alphabétique garanti")
    }
    
    /**
     * Force publiquement le retour au mode alphabétique
     */
    fun forceAlphabeticMode() {
        ensureAlphabeticMode()
        Log.d("KeyboardLayoutManager", "🔄 FORCE : Retour au mode alphabétique")
    }
    
    /**
     * Nettoie les ressources
     */
    fun cleanup() {
        annulerAppuiLongEnAttente()
        appuiLongVue = null
        keyboardButtons.forEach { button ->
            cleanupView(button)
        }
        keyboardButtons.clear()
        emojiPanelButtons.clear()
        panelHolder = null
        alphaPanel = null
        numericPanel = null
        emojiPanel = null
        interactionListener = null
    }
    
    // Méthodes utilitaires privées
    
    private fun getDisplayText(key: String): String {
        return when (key) {
            " " -> "Potomitan™"
            "⇧" -> "⇧"
            "⌫" -> "⌫"
            "⏎" -> "⏎"
            "123" -> if (isNumericMode) "ABC" else "123"
            // Les rangées des modes 123 et EMOJI déclarent littéralement "ABC"
            // pour le retour à l'alphabétique ; sans cette branche elle tombait
            // dans le `else` et s'affichait "abc", en basculant en "ABC" au
            // gré du shift, un état qui ne la concerne pas.
            "ABC" -> "ABC"
            "EMOJI" -> "😀"
            // Caractères accentués créoles - respecter le mode majuscule/minuscule
            "à", "è", "ò", "é", "ù", "ì", "ç" -> if (isCapitalMode) key.uppercase() else key
            else -> if (isCapitalMode) key.uppercase() else key.lowercase()
        }
    }
    
    private fun getKeyWeight(key: String): Float = poidsTouche(key)

    /** Le réglage « clavier scindé », tel que lu dans les préférences. */
    private var scinde = false

    /** Retient le réglage ; `true` quand il change, la vue est alors à refaire. */
    fun definirScinde(nouveau: Boolean): Boolean {
        if (nouveau == scinde) return false
        scinde = nouveau
        return true
    }

    /** Coupé en deux pour de vrai : réglage allumé, tablette, tenue couchée. */
    private fun rangeesScindees(): Boolean =
        scinde && isTablet(context) &&
            context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun calculateRowWeight(keys: Array<String>): Float {
        return keys.sumOf { getKeyWeight(it).toDouble() }.toFloat()
    }

    
    /**
     * Touche brute portée par une vue. Le tag fait foi : le libellé affiché ne
     * permet pas de la retrouver dès qu'il en diffère (" " → "Potomitan™",
     * "EMOJI" → "😀", "123" → "ABC" en mode numérique). Relire le libellé
     * renvoyait alors une fausse touche à getDisplayText(), qui la traitait
     * comme une lettre et la passait en majuscules au gré du shift.
     * Le repli sur le texte reste pour les vues créées hors createKeyButton().
     */
    private fun getKeyFromButton(button: View): String {
        (button.tag as? String)?.let { return it }
        return when (button) {
            is Button -> button.text.toString().lowercase()
            else -> ""
        }
    }
    
    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
    
    private fun cleanupView(view: View) {
        view.setOnClickListener(null)
        view.setOnLongClickListener(null)
        view.setOnTouchListener(null)
        view.background = null
        
        // Nettoyer les animations en cours
        view.animate().cancel()
        view.clearAnimation()
        
        // Nettoyer les références du parent
        (view.parent as? ViewGroup)?.removeView(view)
    }
}
