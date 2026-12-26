package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import java.util.Locale

/**
 * Tout ce qu'une carte affiche, rassemblé une fois.
 *
 * Le mot montré est **celui que le joueur a rencontré**, avec la casse du jeu
 * qui l'a donné, et la glose est celle de la table de traductions.
 *
 * Deux champs du carnet luxembourgeois n'ont pas d'équivalent ici et ne sont
 * pas portés : la famille de flexions, parce que le kréyòl fléchit à peine et
 * qu'aucune source ne livre de familles, et la catégorie grammaticale, que le
 * LOD fournit là-bas et que ni Kreyolopedia ni le Wiktionnaire ne donnent en
 * volume. La place qu'ils occupaient dans le panneau revient au crédit de la
 * phrase, qui, lui, est une obligation.
 */
data class ContenuCarte(
    val carte: CarteMot,
    val rarete: Rarete,
    val rang: Int?,
    val glose: String,
    val exemple: String?,
    val blason: Blasonnement = Blasonnement.AUCUN,
    /**
     * L'auteur ou l'œuvre d'où vient [exemple], taillé pour une ligne.
     *
     * Il accompagne la phrase partout où elle s'affiche, et ce n'est pas une
     * décoration : les phrases sont des extraits d'auteurs guadeloupéens
     * vivants et publiés, et la règle du corpus — déjà celle de *Fraz a
     * twou* — est que la source voyage avec l'extrait.
     */
    val creditExemple: String? = null,
    /**
     * La citation de la source de la glose, en entier : le nom, le lien et la
     * licence, par exemple « Chalviraj Kréyòl Gwadloupéyen ·
     * https://chalviraj.com · CC BY-NC-SA 4.0 ».
     *
     * Le nom seul tenait dans l'onglet sous la plaque, et c'est là qu'il se
     * lisait de travers. La ligne entière descend donc au pied du panneau,
     * avec le crédit de la phrase : voir [CarteCarnet.panneau].
     *
     * Vide quand le mot n'a pas de glose du tout, ce qui ne devrait pas
     * arriver — les cinq jeux ne tirent que dans les mots glosés — mais un
     * carnet repris d'une version antérieure peut en porter.
     */
    val citationSource: String = "",
    /** Le joueur a écrit ce mot au clavier : la carte porte la plume. */
    val plume: Boolean = false,
    /**
     * Les autres façons d'écrire ou de chercher ce mot, pour la recherche du
     * carnet seule : elles ne s'affichent nulle part.
     *
     * Le carnet luxembourgeois met ici la famille de flexions du LOD, que le
     * kréyòl n'a pas (voir `CLAUDE.md`). À sa place, les deux champs que
     * Chalviraj donne et que rien ne lisait encore : `va`, les autres
     * graphies, et `fr`, les clés de recherche françaises. La seconde est la
     * plus utile des deux, parce qu'elle contient 350 mots qu'aucun texte
     * affiché ne porte : qui tape « véranda » trouve ainsi la carte de
     * `galri`, que la glose seule n'aurait pas rendue.
     */
    val autresFormes: List<String> = emptyList()
)

/**
 * Le rendu d'une carte du carnet.
 *
 * **Pas d'emoji, et une image seulement là où elle est juste.** La mesure qui
 * a fondé cette règle côté luxembourgeois — 1 504 têtes de glose distinctes
 * pour 1 690 substantifs, soit 1,12 mot par dessin — vaut a fortiori sur un
 * vivier de 778 formes. Une
 * bibliothèque d'images ne peut donc pas couvrir la collection, et l'argument
 * qui tenait ici — « un jeu où quelques cartes portent une image et les autres
 * rien du tout se lit comme inachevé » — a été résolu autrement : *toutes* les
 * cartes reçoivent un sujet génératif, le tracé de leur mot, et le dessin est
 * un **surcroît** qui en distingue trois sur cent. Rien n'est inachevé, parce
 * que rien n'est vide ; l'enluminure est une propriété collectionnable de plus,
 * indépendante de la rareté. Voir [Blason] et [Meubles].
 *
 * ## La carte est une carte à jouer, et son ornement monte avec la rareté
 *
 * La disposition suit celle d'une carte de collection, et elle est **fixe** :
 * gemme de coût en débord sur l'angle de l'ouverture, illustration en haut,
 * **plaque du nom en travers du milieu**, agrafe sertie dessous, pastille de
 * nature, panneau de texte, puis un bas de carte qui rassemble ce que le
 * carnet sait de la partie : deux écus, la pastille de provenance et la ligne
 * de série. Rien
 * ne descend quand une phrase du corpus prend trois lignes — c'est ce qui permet
 * de lire une grille de cartes sans en lire aucune.
 *
 * Le mot a mis du temps à trouver sa place. Il a d'abord été une étiquette de
 * métal dans le bandeau du haut, ce qui en faisait la légende de la carte ;
 * il en est le **sujet**. Au milieu, sur une plaque qui mord sur
 * l'illustration, il redevient ce que le joueur a gagné, et tout ce qui
 * l'entoure redevient ce que c'était — une description. Et comme c'est la
 * pièce que l'œil trouve en premier, c'est elle qui porte l'échelle de
 * rareté la plus franche : sa matière, du bois à l'or. Les emplacements sont dans
 * [Ornement] et le tracé dans [CarteOrnee] ; ce fichier ne fait plus que
 * choisir *quoi* poser dans chaque case.
 *
 * Le cadre, lui, s'enrichit palier par palier : étain nu, bronze à rivets,
 * argent à volutes et arche, or à clef de voûte et étincelles. Voir
 * [Ornement] pour la liste exacte de ce que chaque palier ajoute, et pour ce
 * que cette échelle a coûté.
 *
 * ## Ce que la rareté a le droit de dire
 *
 * La règle a **changé**, et il faut le dire franchement. Elle disait : la
 * teinte appartient au mot, donc la rareté ne peut pas prendre une couleur de
 * plus, seulement une matière. Elle dit maintenant : la teinte appartient au
 * mot **à l'intérieur du cadre** — la face et la gemme de coût —, et le métal
 * du cadre appartient au palier.
 *
 * Ce qui autorise les deux à cohabiter, c'est que le métal *encadre* au lieu
 * de recouvrir : quatre valeurs de métal contre trois cent soixante teintes de
 * face, et c'est toujours la face et l'illustration qui remplissent l'œil.
 * Le corollaire d'origine tient toujours, et il porte même plus qu'avant : les
 * communes sont **volontairement nues**. Un palier ne se voit que par
 * contraste, et enrichir les rares sans garder les communes sobres n'aurait
 * déplacé que la moitié de l'écart.
 */
object CarteCarnet {

    private const val ENCRE = 0xFF1B1610.toInt()
    private const val ENCRE_DOUCE = 0xFF4A4234.toInt()
    private const val ENCRE_PALE = 0xFF7A7160.toInt()

    /** Le corps des étiquettes de type, et le plancher où il cesse de céder. */

    /**
     * D'où vient la carte et depuis quand, en une phrase : « Gagnée le
     * 3 novembre 2026 dans Wuertplaz ».
     *
     * Le carnet gardait les deux depuis longtemps ([CarteMot.premiereFois],
     * [CarteMot.origine]), mais ne les disait qu'en images : le médaillon de
     * provenance et la saison du décor ([Souvenir]). Écrites, elles font de
     * chaque carte un petit souvenir, et c'est ce qu'un joueur relit le plus
     * volontiers d'une collection (idée 6 de `IDEES-A-EXPLORER.md`).
     *
     * Le jeu dit est le **premier**, celui qui a fait entrer la carte au
     * carnet : les suivants ne l'ont que revue.
     *
     * La date est écrite **en français**, et non dans la langue du téléphone
     * comme chez LuxKeyb, qui est traduit en cinq langues. Ici tous les textes
     * de l'application sont français : suivre la locale du téléphone donnait
     * « Gagnée le November 3, 2026 », une phrase française avec une date
     * anglaise, relevé par `ProvenanceCarteTest` sur un appareil en anglais.
     *
     * `null` pour une carte sans date de capture : celle qu'on montre à qui
     * ne la possède pas.
     *
     * Pas de tournure « carte en papier » comme chez LuxKeyb : le jeu de
     * cartes imprimé est à eux, et `JeuCarte` n'a pas d'entrée `PAPIER`.
     */
    fun provenance(context: Context, carte: CarteMot): String? {
        if (carte.premiereFois <= 0L) return null
        val langue = Locale.FRENCH
        val date = java.text.SimpleDateFormat(
            android.text.format.DateFormat.getBestDateTimePattern(langue, "dMMMMy"),
            langue
        ).format(java.util.Date(carte.premiereFois))
        return when (val jeu = carte.origine) {
            JeuCarte.ACCUEIL -> context.getString(R.string.carte_provenance_accueil, date)
            JeuCarte.CADEAU -> context.getString(R.string.carte_provenance_cadeau, date)
            // Une carte de surprise n'a pas été gagnée : elle a été glissée
            // au fond de la pochette, sur un mot que le jeu n'a pas montré.
            JeuCarte.SURPRISE -> context.getString(R.string.carte_provenance_surprise, date)
            else -> context.getString(R.string.carte_provenance_jeu, date, jeu.libelle(context))
        }
    }

    fun contenu(context: Context, carte: CarteMot): ContenuCarte {
        val entree = TranslationDictionary.entree(context, carte.forme)
        // La phrase du corpus d'abord : c'est un extrait d'auteur
        // guadeloupéen, et c'est ce que la carte montre depuis la 21.0.0.
        // À défaut, celle du dictionnaire source, reprise le 2026-12-06 :
        // 87 mots glosés en ont une là et aucune au corpus, qui restaient
        // nus sur leur carte avec leur seule glose. Sa traduction française
        // ne descend pas ici : le panneau a une hauteur fixe, déjà partagée
        // entre la glose, la phrase, son crédit et la citation de licence.
        // La fiche du Dictionnaire, elle, a la place et la montre.
        val duCorpus = TranslationDictionary.exemples(context, carte.forme).firstOrNull()
        val deLaSource = entree?.complement?.exemples?.firstOrNull()
        val phraseMontree = duCorpus?.phrase ?: deLaSource?.phrase
        val creditPhrase = duCorpus?.credit?.ifEmpty { null }
            ?: deLaSource?.let { entree.complement?.libelleSource }
        return ContenuCarte(
            carte = carte,
            rarete = Carnet.rarete(context, carte),
            rang = Carnet.rang(context, carte.forme),
            glose = entree?.glose.orEmpty(),
            exemple = phraseMontree,
            // La clé du blason est la forme elle-même : sans familles de
            // flexions, il n'y a pas de représentant à qui déléguer le
            // rangement, contrairement au carnet luxembourgeois.
            blason = Armorial.pour(context, carte.forme, carte.forme),
            creditExemple = creditPhrase,
            citationSource = entree?.citation.orEmpty(),
            plume = PreuveDeFrappe.aLaPlume(context, carte.forme),
            autresFormes = entree?.complement?.let { it.graphies + it.clesFrancaises }.orEmpty()
        )
    }

    /**
     * La vignette de la grille du carnet : le cadre, l'illustration, le mot.
     *
     * Elle ne porte **pas** le texte de la carte ouverte, et c'est délibéré :
     * à 160 dp, un panneau de glose, une phrase et une ligne de série
     * deviendraient six lignes de quatre pixels que personne ne lit, tout en
     * écrasant l'ornement qui, lui, se lit encore très bien à cette taille.
     * Une très rare se reconnaît à sa dorure, pas à une pastille.
     *
     * Ce qui reste, c'est le strict nécessaire pour choisir quelle carte
     * ouvrir : le mot, son sens en une ligne coupée, et le ou les jeux qui
     * l'ont donnée. La barre de Leitner est peinte sur le cadre.
     */
    fun vignette(context: Context, c: ContenuCarte, cote: Int): View {
        val carte = CarteOrnee(
            context, c.carte.forme, c.rarete, vignette = true, blason = c.blason,
            souvenir = Souvenir.de(c.carte.premiereFois), lieu = Carnet.lieuDe(c.carte)
        )
            .avecBoite(c.carte.boite)
            .avecPlume(c.plume)

        carte.posee(
            ligne(context, c.carte.forme, taille = 18f, couleur = ENCRE, gras = true),
            Ornement.NOM_VIGNETTE
        )

        // L'emoji du jeu plutôt que son nom : à cette taille, un nom de jeu
        // prendrait toute la ligne et chasserait le sens, qui est ce que la
        // carte apprend.
        val provenance = c.carte.jeux.joinToString("") { it.emoji }
        carte.posee(
            ligne(
                context,
                "$provenance ${c.glose.ifEmpty { "—" }}",
                taille = 11.5f, couleur = ENCRE_DOUCE, gras = false
            ),
            Ornement.GLOSE_VIGNETTE
        )
        return carte
    }

    /**
     * La carte entière, telle qu'on la regarde quand on l'a choisie.
     *
     * L'ordre est celui d'une carte de collection, et chaque case dit une
     * chose que le carnet connaissait déjà :
     *
     * - la **gemme de coût**, c'est la longueur du mot — le seul chiffre qui
     *   mesure un effort réel ;
     * - **pas d'onglet sous la plaque** : le carnet luxembourgeois y met la
     *   catégorie grammaticale du LOD, que le kréyòl ne donne pas, et la
     *   source du sens y a été essayée avant d'en descendre ; voir [complete] ;
     * - le **médaillon de provenance**, entre les écus, dit la partie qui a
     *   donné la carte : l'emblème du jeu sur un émail de sa couleur, « gagné
     *   à » et son nom en légende. C'est une mention d'inventaire, comme le
     *   numéro de la ligne juste dessous. Il est tracé par la carte
     *   elle-même (voir [Ornement.dessinerMedaillon]), pas posé comme une vue.
     * - les deux **écus** comptent les rencontres et la boîte de révision ;
     * - la **ligne de série** situe la carte dans la collection : son numéro
     *   d'entrée et le rang de fréquence qui a décidé de sa rareté. Le jour
     *   de la capture n'y est plus : il ne se lit que par sa saison, au
     *   poinçon gravé juste après le numéro (voir [Ornement.dessinerSaison]).
     */
    /**
     * Calcule sur le fil appelant, un fil de fond, ce que la carte complète
     * de [c] calculerait à sa première image : son métal, ses rayons et son
     * paysage, à la largeur [largeurPx]. Le lecteur s'en sert pour les deux
     * cartes voisines, si bien qu'on feuillette sans attendre.
     *
     * Le paysage est celui que le lecteur montrera : en plans de théâtre
     * ([CarteOrnee.avecAmbiance]), sauf animations coupées. Préparé à plat,
     * il ne servait à rien : la carte ouverte recalculait ses plans au
     * glissé (repris de LuxKeyb 38.1.0).
     */
    fun preparer(context: Context, c: ContenuCarte, largeurPx: Int) {
        if (largeurPx <= 0) return
        Ornement.metal(context, c.rarete, largeurPx, vignette = false)
        Ornement.rayons(c.rarete, largeurPx, vignette = false)
        Motif(c.carte.forme, c.rarete, Ornement.FENETRE, c.blason, Souvenir.de(c.carte.premiereFois), lieuDeLaCarte = Carnet.lieuDe(c.carte))
            .apply { profondeur = !Pochette.animationsReduites(context) }
            .rendreIci(largeurPx / Ornement.LARGEUR)
    }

    /**
     * Demande le paysage de la vignette de [c], au côté [cote] : voir
     * `CarnetFragment.chargerEnFond`. [pret] est appelé quand il est en cache.
     */
    fun preparerVignette(c: ContenuCarte, cote: Int, pret: () -> Unit) {
        Motif(c.carte.forme, c.rarete, Ornement.FENETRE_VIGNETTE, c.blason, Souvenir.de(c.carte.premiereFois), lieuDeLaCarte = Carnet.lieuDe(c.carte))
            .demanderLieu(cote / Ornement.LARGEUR, pret)
    }

    fun complete(context: Context, c: ContenuCarte, apercu: Boolean = false): View {
        // En aperçu, la carte n'a pas été gagnée : pas de médaillon de jeu
        // ([CarteMot.origine] en inventerait un, faute de jeu dans la carte)
        // et pas de numéro de série. Voir [LecteurCartes].
        val jeu = if (apercu) null else c.carte.origine
        val metal = Ornement.metal(c.rarete)
        val souvenir = Souvenir.de(c.carte.premiereFois)
        val carte = CarteOrnee(
            context, c.carte.forme, c.rarete, vignette = false, blason = c.blason, jeu = jeu,
            intensite = Rarete.intensitePourRang(c.rang),
            souvenir = souvenir, lieu = Carnet.lieuDe(c.carte)
        ).avecBoite(c.carte.boite) // pour le sceau d'une carte apprise
            .avecPlume(c.plume)

        carte.posee(
            ligne(context, "${c.carte.forme.length}", taille = 25f, couleur = Color.WHITE, gras = true),
            Ornement.GEMME
        )
        // Le nom prend toute la plaque, sans rattrapage : elle est centrée sur
        // l'axe de la carte, comme la clef de voûte, l'agrafe et le joyau de
        // rareté. C'est le décalage de 19 unités de l'ancienne plaque du haut
        // qui demandait un emplacement calculé.
        // La police monte avec la rareté, comme la matière de la plaque : voir
        // [PolicesCarnet].
        // Gravé dans la plaque, pas imprimé dessus : voir [MotGrave].
        carte.posee(
            MotGrave(context, c.carte.forme, Ornement.support(c.rarete)).apply {
                setTypeface(PolicesCarnet.pour(context, c.rarete), Typeface.NORMAL)
                tag = floatArrayOf(21f * PolicesCarnet.echelle(c.rarete), 0f)
            },
            Ornement.PLAQUE
        )

        // D'où vient le sens ne se dit plus sous la plaque.
        //
        // La source y tenait l'onglet que le carnet luxembourgeois réserve à
        // la nature du mot — « Substantif », « Verbe ». Le kréyòl n'a pas
        // cette catégorie à donner, et la deviner est hors de portée : lire
        // la nature sur la glose française échoue une fois sur trois (« té »
        // se glose « terre », « manman » « mère », « kat » « quatre »). La
        // source avait donc pris la place libre, et elle s'y lisait comme ce
        // que l'emplacement annonce, une propriété du mot, alors que c'est
        // une provenance, au même titre que le Wiktionnaire (propriétaire,
        // 2026-12-06).
        //
        // Elle est descendue au pied du panneau, citée en entier, à côté du
        // crédit de la phrase qui est la même obligation : voir [panneau].
        // L'onglet, qui n'avait plus rien à porter, a quitté le dessin —
        // le panneau remonte à sa place ([Ornement.PANNEAU]).
        // La provenance n'est pas une vue : c'est le médaillon, tracé par la
        // carte elle-même à partir du jeu. Une vue vide le double pour les
        // lecteurs d'écran, qui ne lisent pas une légende dessinée.
        // En aperçu le médaillon ne nomme aucun jeu : il dit que la carte
        // reste à gagner, et la vue vide dit la même chose, pas autre chose.
        carte.posee(
            View(context).apply {
                contentDescription = jeu?.let {
                if (it == JeuCarte.TROUVAILLE) context.getString(R.string.carte_trouvee_voix)
                else context.getString(R.string.carte_gagne_a, it.libelle(context))
            }
                    ?: context.getString(R.string.carte_a_gagner_voix)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            },
            Ornement.PROVENANCE
        )
        // Le poinçon de saison est gravé, lui aussi : une vue vide le dit.
        souvenir?.let {
            carte.posee(
                View(context).apply {
                    contentDescription = context.getString(R.string.carte_saison, it.nom)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                },
                Ornement.saison(c.rarete)
            )
        }

        // Les écus mordent sur le bas du panneau (375 contre 378) : le texte
        // s'arrête au-dessus, sinon sa dernière ligne passe sous « VUES ».
        carte.posee(
            panneau(context, c),
            RectF(
                Ornement.PANNEAU_TEXTE.left, Ornement.PANNEAU_TEXTE.top,
                Ornement.PANNEAU_TEXTE.right, Ornement.ECU_G.top - 3f
            )
        )

        // VUES gravé, NIVEAU en jauge des six casiers (voir [JaugeNiveau]).
        carte.posee(ChiffreGrave(context, "${c.carte.rencontres}", metal), Ornement.ECU_G_TEXTE)
        val niveau = if (c.carte.acquise) JaugeNiveau.CASES else c.carte.boite
        carte.posee(
            JaugeNiveau(context, niveau, metal.trait).apply {
                contentDescription = context.getString(R.string.carte_ecu_niveau) + " $niveau / ${JaugeNiveau.CASES}"
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            },
            Ornement.ECU_D_TEXTE
        )

        // Le corps de 7,5 est imposé par la bande, qui vit maintenant dans la
        // marge : voir [Ornement.SERIE_G]. C'est celui des libellés d'écu.
        // Le jeu n'y figure plus : le médaillon le dit déjà, par son emblème
        // et son nom. La date non plus : c'est une donnée technique, la carte
        // n'en montre que la saison, sur son cachet (propriétaire, 2026-10-11).
        val serie = context.getString(
            R.string.carte_serie,
            "%03d".format(Locale.ROOT, c.carte.numero)
        )
        if (!apercu) carte.posee(
            ligne(context, serie, taille = 7.5f, couleur = metal.trait, gras = true, ou = Gravity.START),
            Ornement.serieG(c.rarete)
        )
        // Le palier en toutes lettres avant le rang : « 9769ᵉ » seul ne disait
        // pas ce qu'il valait, et la rareté ne se lisait qu'au code des
        // bordures et des heures.
        val rang = c.rang?.let { context.getString(R.string.carte_rang, it + 1) }
            ?: context.getString(R.string.carte_hors_corpus)
        val palier = context.getString(c.rarete.libelle)
        // La rareté est une jauge de quatre étoiles calée à droite
        // ([EtoilesRarete]), le mot du palier juste avant : les symboles
        // ● ◆ ★ ✦ ne se comprenaient pas sans les avoir appris, alors qu'un
        // enfant sait qu'avec plus d'étoiles, c'est plus rare (repris de
        // LuxKeyb 37.8.0).
        val bande = Ornement.serieD(c.rarete)
        val jauge = RectF(bande.right - EtoilesRarete.PLACES * EtoilesRarete.PAS, bande.top, bande.right, bande.bottom)
        carte.posee(
            EtoilesRarete(context, c.rarete.ordinal + 1, metal.trait).apply {
                contentDescription = palier
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            },
            jauge
        )
        carte.posee(
            ligne(context, "$palier · $rang", taille = 7.5f, couleur = metal.trait, gras = true, ou = Gravity.END),
            RectF(bande.left, bande.top, jauge.left - 2.5f, bande.bottom)
        )
        return carte
    }

    /**
     * Le panneau de texte : le sens, la phrase du corpus, son crédit, et la
     * citation de la source du sens.
     *
     * C'est la boîte de texte d'une carte à jouer, et c'est le cœur de
     * celle-ci : sur une carte de jeu ce cadre dit ce que la carte *fait*, ici
     * il dit ce que le mot *veut dire*. Les trois lignes se coupent plutôt que
     * de déborder — la carte a une taille fixe, et une glose à rallonge ne
     * peut pas pousser les écus hors du cadre.
     *
     * **Les deux crédits ne cèdent jamais leur place.** Ce sont les seules
     * lignes qui soient une obligation et non un contenu : une phrase
     * d'auteur affichée sans son auteur n'est pas une carte dégradée, c'est
     * une citation non attribuée, et une glose affichée sans sa source est la
     * même faute doublée d'une infraction de licence. Comme [PanneauTexte]
     * coupe par le bas quand la place manque, la glose est bornée à une ligne
     * dès qu'il y a une phrase, pour que les deux restent sous ce qu'ils
     * créditent. Le panneau y suffit : il a gagné les 18 unités de l'onglet
     * supprimé, et les quatre blocs en demandent 81 sur 128.
     */
    private fun panneau(context: Context, c: ContenuCarte): View =
        PanneauTexte(context).apply {
            orientation = LinearLayout.VERTICAL
            // Un texte court se centre plutôt que de laisser une bande vide en bas.
            gravity = Gravity.CENTER_VERTICAL

            val credit = c.creditExemple?.takeIf { c.exemple != null }

            // Le panneau a une hauteur fixe. Avec une phrase et son crédit, la
            // glose se contente d'une ligne ; sans phrase, elle a les deux.
            addView(bloc(context, c.glose.ifEmpty { "sens non répertorié" }, 15f, ENCRE, 0f).apply {
                setTypeface(null, Typeface.BOLD)
                maxLines = if (c.exemple != null) 1 else 2
            })

            c.exemple?.let { phrase ->
                // Espaces insécables à l'intérieur des guillemets, sinon le
                // chevron fermant part seul à la ligne.
                // Le mot de la carte en gras dans sa phrase : c'est lui qu'on
                // vient voir à l'œuvre (repris de LuxKeyb, voir [VedetteExemple]).
                val illustree = VedetteExemple.enGras("« $phrase »", phrase, c.carte.forme)
                addView(bloc(context, illustree, 12f, ENCRE_DOUCE, 2f).apply {
                    setTypeface(null, Typeface.ITALIC)
                    maxLines = 2
                })
            }

            if (credit != null) {
                // Trois unités d'air : collé à la phrase, le crédit se lisait
                // comme sa troisième ligne.
                addView(bloc(context, credit, 9f, ENCRE_PALE, 3f).apply { maxLines = 1 })
            }

            // La provenance du sens, citée en entier, en pied de panneau.
            //
            // Le nom seul — « Chalviraj » — tenait dans un onglet sous la
            // plaque, à l'emplacement que le carnet luxembourgeois donne à la
            // nature du mot : il s'y lisait comme un attribut du mot et non
            // comme une source, au même titre que le Wiktionnaire
            // (propriétaire, 2026-12-06).
            //
            // En entier, parce que c'est ce que les licences demandent et que
            // la carte est l'endroit où elles le demandent : CC BY-NC-SA 4.0
            // réclame le nom, le lien et la licence **là où la donnée
            // s'affiche**, et une carte se partage en image, où rien d'autre
            // de l'application ne la suit. Deux corps plus bas que le crédit
            // de la phrase, pour qu'elle reste une mention et ne vienne pas
            // concurrencer la glose.
            // Sept unités d'air, deux fois plus que le crédit de la phrase :
            // celui-ci se range sous la phrase qu'il crédite, celle-là est un
            // pied de panneau et doit se détacher de la glose, sans quoi elle
            // se lit comme sa sous-titre.
            if (c.citationSource.isNotEmpty()) {
                addView(bloc(context, c.citationSource, 7f, ENCRE_PALE, 7f).apply { maxLines = 2 })
            }
        }

    /**
     * Une ligne posée dans une case : centrée, sur une seule ligne, coupée.
     *
     * La taille est exprimée **en unités de carte** et voyage dans le `tag` ;
     * c'est [CarteOrnee] qui la convertit en pixels une fois qu'il connaît sa
     * largeur réelle. Sans ça, la même carte serait illisible en vignette ou
     * ridicule en grand.
     */
    private fun ligne(
        context: Context,
        contenu: String,
        taille: Float,
        couleur: Int,
        gras: Boolean,
        ou: Int = Gravity.CENTER
    ): TextView = TextView(context).apply {
        text = contenu
        setTextColor(couleur)
        if (gras) setTypeface(null, Typeface.BOLD)
        gravity = ou or Gravity.CENTER_VERTICAL
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        tag = floatArrayOf(taille, 0f)
    }

    /**
     * Le panneau retire ses dernières lignes quand elles ne tiennent pas.
     *
     * Un `LinearLayout` écrase le dernier enfant dans la place restante, qui
     * se retrouve coupé à mi-hauteur. La hauteur réelle d'une ligne dépend de
     * la police du téléphone : mieux vaut perdre la famille (ou la traduction)
     * entière qu'en montrer une demi-ligne.
     */
    private class PanneauTexte(context: Context) : LinearLayout(context) {
        override fun onMeasure(largeurSpec: Int, hauteurSpec: Int) {
            val plafond = MeasureSpec.getSize(hauteurSpec)
            val largeur = MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(largeurSpec), MeasureSpec.EXACTLY)
            val libre = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            var total = 0
            var deborde = false
            for (i in 0 until childCount) {
                val vue = getChildAt(i)
                if (vue.visibility == GONE) continue
                vue.measure(largeur, libre)
                if (deborde || (i > 0 && total + vue.measuredHeight > plafond)) {
                    deborde = true
                    vue.visibility = GONE
                } else {
                    total += vue.measuredHeight
                }
            }
            super.onMeasure(largeurSpec, hauteurSpec)
        }
    }

    /** Une ligne du panneau de texte : elle, a le droit de revenir à la ligne. */
    private fun bloc(
        context: Context,
        contenu: CharSequence,
        taille: Float,
        couleur: Int,
        margeHaute: Float
    ): TextView = TextView(context).apply {
        text = contenu
        setTextColor(couleur)
        setLineSpacing(0f, 1.12f)
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        tag = floatArrayOf(taille, margeHaute)
    }
}
