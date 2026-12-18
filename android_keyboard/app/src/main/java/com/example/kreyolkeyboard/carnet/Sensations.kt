package com.example.kreyolkeyboard.carnet

import android.view.View
import com.example.kreyolkeyboard.KeyFeedback
import com.example.kreyolkeyboard.KeyboardPreferences

/**
 * L'habillage du carnet : un geste, un son, une vibration, décidés **ici** et
 * pas aux quatorze endroits qui les déclenchent.
 *
 * Idée 21 de `IDEES-A-EXPLORER.md`, portée de LuxKeyb 46.1.0 et 46.2.0, et
 * **à porter avant tout le reste du son** : chez eux le son vivait dans
 * [Carillon] et la vibration dans [KeyFeedback], appelés séparément, si bien
 * qu'un geste nouveau n'héritait de rien et qu'il fallait penser aux deux.
 * Ici le carnet n'avait aucun son du tout avant la 27.21.0.
 *
 * Trois matières, et rien d'autre : le **film** (bruit filtré) pour ce qu'on
 * froisse, déchire ou fait glisser ; le **métal** (la clochette) pour ce qui se
 * découvre, rareté, palier, série ; l'**air** pour ce qui passe d'un état à
 * l'autre. Trois règles : rien ne dépasse 400 ms sauf la très rare et la
 * série, tout reste sous les sons du système, et aucun son ne sanctionne
 * jamais une erreur.
 *
 * Deux interrupteurs, et ils ne sont pas le même : la vibration suit le
 * réglage « Vibration » du clavier, puisqu'elle passe par
 * [KeyFeedback.onRevelation] ; le son suit « Sons des cartes »
 * ([KeyboardPreferences.sonsCartes]) et se tait de toute façon quand le
 * téléphone est en silencieux ou en vibreur ([Carillon.permis]). Quelqu'un
 * peut vouloir taper en silence et entendre quand même ce qu'il gagne.
 *
 * La découverte d'une carte n'est pas ici : sa cérémonie est une partition de
 * plusieurs secousses étalées dans le temps, écrite dans `Booster.vibrer`, et
 * son carillon reste appelé à côté. Ce qui est ici, c'est tout le reste.
 */
object Sensations {

    /**
     * Un geste du carnet. [vibration] est la force passée à
     * [KeyFeedback.onRevelation], de 0 (rien) à 1 ; les valeurs disent la
     * hiérarchie du geste, pas la puissance du moteur : un cran de déchirure
     * est un frôlement, une série complétée est un événement.
     */
    enum class Geste(val vibration: Float, val muet: Boolean = false) {
        /** Un cran de déchirure : le paramètre est l'avancement, de 0 à 1. */
        DECHIRURE(0.12f),

        /** Le rabat du sachet qui se détache et s'envole. */
        RABAT(0.55f),

        /** Les éclats qui retombent, juste après le rabat. */
        ECLATS(0.15f),

        /**
         * La montée d'air pendant le retournement d'une carte qui se
         * découvre : le paramètre est la durée du retournement, en
         * millisecondes. Aucune vibration : la cérémonie de la découverte a
         * déjà la sienne, et deux moteurs qui parlent en même temps font du
         * bruit, pas du relief.
         */
        MONTEE(0f),

        /** Une carte qu'on retourne, partout où elle se retourne. */
        RETOURNEMENT(0.10f),

        /** Une carte qu'on fait passer dans la pochette ou dans le lecteur. */
        FEUILLETAGE(0.05f),

        /** Un casier qui s'ouvre en éventail. */
        EVENTAIL(0.08f),

        /** « Je savais » : deux notes qui montent. */
        REVISION_SU(0.30f),

        /** « Pas su » : une note seule, jamais un buzzer. */
        REVISION_MANQUE(0.12f),

        /** Le bilan de fin de session. */
        FIN_SESSION(0.45f),

        /** Une série complétée. */
        SERIE(0.85f),

        // --- Les jeux (46.2.0). Une partie dure dix minutes et une carte se
        // découvre en trois secondes : les gestes des jeux sont donc plus
        // discrets que ceux du carnet, et **une erreur ne sonne pas**.

        /** Une lettre posée, traversée ou tapée dans un jeu. */
        LETTRE(0.05f),

        /** Un mot trouvé, verrouillé ou validé dans un jeu. */
        MOT_TROUVE(0.30f),

        /**
         * Un essai qui ne passe pas : une double secousse courte, et **aucun
         * son**. Le joueur apprend une langue ; se tromper fait partie du
         * travail, et un bruit d'échec ne lui apprend rien qu'il ne voie déjà
         * à l'écran.
         */
        ESSAI_RATE(0.18f, muet = true),

        /**
         * Une grille bouclée : trois secousses, et aucun son non plus, parce
         * que la pochette qui s'ouvre juste après a les siens. Deux fanfares
         * qui se chevauchent n'en font pas une plus belle.
         */
        GRILLE_FINIE(0.70f, muet = true),
    }

    /**
     * Le carillon d'une carte qui se découvre, sous le même réglage que le
     * reste : sa partition de vibrations, elle, reste dans `Booster.vibrer`,
     * parce qu'elle s'étale sur près d'une seconde et qu'un seul appel ne
     * saurait la dire.
     */
    fun decouverte(vue: View, rarete: Rarete) {
        val ctx = vue.context ?: return
        if (!KeyboardPreferences.sonsCartes(ctx)) return
        Carillon.jouerEchantillons(ctx) { Carillon.echantillons(rarete) }
    }

    /**
     * Les échantillons du geste. [parametre] n'a de sens que pour
     * [Geste.DECHIRURE] (l'avancement, de 0 à 1) et [Geste.MONTEE] (la durée
     * du retournement, en millisecondes) ; ailleurs il est ignoré.
     *
     * Public pour les tests, qui écoutent sans haut-parleur.
     */
    fun son(geste: Geste, parametre: Float = 0f): ShortArray? = when (geste) {
        Geste.DECHIRURE -> Carillon.grainDechirure(parametre)
        Geste.RABAT -> Carillon.rabat()
        Geste.ECLATS -> Carillon.eclats()
        Geste.MONTEE -> Carillon.montee(parametre.toInt())
        Geste.RETOURNEMENT -> Carillon.retournement()
        Geste.FEUILLETAGE -> Carillon.souffle()
        Geste.EVENTAIL -> Carillon.eventail()
        Geste.REVISION_SU -> Carillon.reussite()
        Geste.REVISION_MANQUE -> Carillon.manque()
        Geste.FIN_SESSION -> Carillon.finSession()
        Geste.SERIE -> Carillon.serie()
        Geste.LETTRE -> Carillon.tic()
        Geste.MOT_TROUVE -> Carillon.motTrouve()
        // Les deux gestes muets : voir leur déclaration.
        Geste.ESSAI_RATE, Geste.GRILLE_FINIE -> null
    }

    /**
     * Joue [geste] sur [vue] : le son et la vibration ensemble, chacun sous son
     * propre réglage. Ne bloque pas ; la synthèse se fait sur un autre fil.
     *
     * [delai] décale les deux, pour un geste qui en suit un autre (les éclats
     * après le rabat). La vue doit être attachée au moment où le délai
     * s'écoule, sinon rien ne part : une pochette fermée entre-temps ne doit
     * pas vibrer dans le vide.
     */
    fun jouer(vue: View, geste: Geste, parametre: Float = 0f, delai: Long = 0L) {
        if (delai > 0L) {
            vue.postDelayed({ if (vue.isAttachedToWindow) jouer(vue, geste, parametre) }, delai)
            return
        }
        if (geste.vibration > 0f && vue.isAttachedToWindow) {
            KeyFeedback.onRevelation(vue, geste.vibration)
        }
        if (geste.muet) return
        val ctx = vue.context ?: return
        if (!KeyboardPreferences.sonsCartes(ctx)) return
        Carillon.jouerEchantillons(ctx) { son(geste, parametre) ?: ShortArray(0) }
    }
}
