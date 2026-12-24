package com.example.kreyolkeyboard.carnet

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Ce qui bouge dans la fenêtre de la carte ouverte : le temps qu'il faisait
 * le jour où on l'a gagnée.
 *
 * Le paysage dit déjà la saison, immobile (voir [Habillage]) ; l'ambiance la
 * fait vivre. L'hiver d'abord, en prototype (2026-10-12) : une boule à neige.
 *
 * ## Où, et où jamais
 *
 * Sur une carte montrée seule, celle du lecteur ou de la pochette de fin de
 * jeu, dans la fenêtre, devant le paysage et derrière le métal. Jamais dans
 * la grille : trente-six cartes qui
 * neigent ensemble coûteraient le défilement, et c'est la même règle que
 * l'inclinaison, qui ne descend pas non plus dans la grille. Rien quand le
 * téléphone demande des animations réduites.
 *
 * ## Ce que ça coûte
 *
 * Quelques dizaines de disques par image. C'est devenu raisonnable avec les
 * couches fixes de la carte ([CarteOrnee]) : sans elles, chaque image de
 * neige aurait rejoué tout le cadre.
 *
 * Tout est en unités de carte, dans le repère de la fenêtre, et le hasard est
 * semé par le mot : une carte neige toujours de la même façon.
 */
abstract class Ambiance(protected val zone: RectF, graine: Int) {

    private var etat = graine xor 0x5DEECE6

    // Par les champs et non par width()/height() : les tests tournent sur la
    // JVM, où les méthodes de RectF ne rendent que zéro.
    protected val largeur: Float get() = zone.right - zone.left
    protected val hauteur: Float get() = zone.bottom - zone.top

    /** Un tirage dans [0, 1[, reproductible d'une ouverture à l'autre. */
    protected fun hasard(): Float {
        etat = etat * 1103515245 + 12345
        return ((etat ushr 8) and 0xFFFF) / 65536f
    }

    /**
     * Le vrai bas, dans le plan de l'écran, en unités de pesanteur : voir
     * [Posture.basX]. (0, 1) téléphone droit, (0, 0) posé à plat.
     */
    open fun orienter(basX: Float, basY: Float) = Unit

    /** Une secousse de force [force], dans ]0, 1]. */
    open fun secouer(force: Float) = Unit

    /**
     * Où regarde l'œil, de -1 à 1 sur chaque axe : ce qui décale les plans du
     * lieu ([Paysages.GLISSEMENT]). Ce qui se tient sur un plan glisse avec lui.
     */
    open fun regarder(x: Float, y: Float) = Unit

    /** Fait avancer l'ambiance de [dt] secondes. */
    abstract fun avancer(dt: Float)

    /** La dessine, en unités de carte, le canevas déjà découpé à la fenêtre. */
    abstract fun dessiner(c: Canvas, p: Paint)

    companion object {
        /**
         * L'ambiance d'un souvenir, ou `null` sans souvenir. La fête l'emporte
         * sur la saison ; le carême dépend de l'heure de la carte : rien ne
         * tombe le jour, des lucioles le soir et la nuit ([nuit], les deux
         * paliers hauts). L'hivernage pleut.
         *
         * Les oiseaux de l'été n'en sont plus (2026-11-02) : sur la carte en
         * plans, ils sont posés sur le carton des nuages et voyagent avec lui
         * (voir [Motif]) ; le rendu à plat les garde peints ([Habillage]).
         */
        fun pour(souvenir: Souvenir?, zone: RectF, graine: Int, nuit: Boolean = false,
                 oiseaux: Boolean = false, lieu: Lieu? = null, heure: Heure? = null): Ambiance? {
            // Les bêtes peintes du lieu bougent quand le lieu est rendu en
            // plans, c'est-à-dire sans elles : jamais un jour de fête, où il
            // reste à plat et les garde peintes.
            val betes = if (oiseaux && lieu != null && heure != null && souvenir?.fete == null &&
                Paysages.BETES[lieu] != null) BetesDuLieu(zone, lieu, heure) else null
            val volants = lieu?.let { Faune.de(it, zone, graine, nuit) }
            // Les lucioles de la forêt la nuit ne s'ajoutent pas à celles que
            // le Nouvel An ou le carême de nuit apportent déjà : un seul essaim.
            val lucioles = souvenir?.fete == Fete.NOUVEL_AN ||
                (souvenir?.fete == null && souvenir?.saison == Saison.CAREME && nuit)
            val essaim = if (lucioles && volants is Lucioles) null else volants
            val faune = when {
                betes == null -> essaim
                essaim == null -> betes
                else -> Ensemble(betes, essaim)
            }
            val fete = when (souvenir?.fete) {
                // Jamais de feu d'artifice : une nuit calme et ses lucioles.
                Fete.NOUVEL_AN -> Lucioles(zone, graine)
                Fete.CARNAVAL -> Tournoyants(zone, graine, Tournoyants.CONFETTIS)
                // Les flambeaux de la veillée : des braises qui montent, rien qui éclate.
                Fete.VINGT_SEPT_MAI -> Braises(zone, graine)
                Fete.TOUSSAINT -> Lumieres(zone, graine)
                // Rien d'ajouté pour les Chanté Nwèl, et c'est le pendant de
                // ce que `Habillage` a changé le 2026-12-19 : « les
                // guirlandes ne sont pas une décoration de Noël en Guadeloupe
                // et l'option passait par des plantes et fleurs typiques de
                // la saison et de culture » (propriétaire). Les points dorés
                // qui scintillent sont une guirlande électrique sous sa forme
                // animée : les retirer de la peinture et les laisser clignoter
                // n'aurait rien changé. La fête se lit désormais aux touffes
                // d'anthurium, de balisier et de pois d'Angole peintes au
                // premier plan, et décembre est un mois d'hivernage, donc
                // l'averse ci-dessous tombe quand même.
                Fete.CHANTE_NWEL -> null
                null -> null
            }
            // Un jour de fête de l'hivernage, la carte ouverte reste à plat
            // mais il y pleut quand même : l'averse tombe ici, devant les
            // lumières, au lieu d'être peinte (voir Habillage.dessus).
            val temps = when {
                fete != null && oiseaux && souvenir?.saison == Saison.HIVERNAGE -> Ensemble(Pluie(zone, graine), fete)
                fete != null -> fete
                else -> when (souvenir?.saison) {
                    Saison.HIVERNAGE -> Pluie(zone, graine)
                    Saison.CAREME -> {
                        // Plus d'aigrettes de pissenlit le jour (2026-11-09) :
                        // venues des prés de LuxKeyb, elles n'ont rien de
                        // guadeloupéen. Le carême garde ses garde-bœufs le
                        // jour et ses lucioles le soir.
                        val air = if (nuit) Lucioles(zone, graine) else null
                        // Un lieu qui a sa faune volante la fait voler à la
                        // place des oiseaux génériques : deux vols se
                        // gêneraient. Les bêtes posées ne comptent pas.
                        // En pleine nuit (très rare) les garde-bœufs dorment.
                        val vol = if (oiseaux && volants == null && heure?.nuit != true) Oiseaux(zone, graine) else null
                        when {
                            air == null -> vol
                            vol == null -> air
                            else -> Ensemble(vol, air)
                        }
                    }
                    null -> null
                }
            }
            // La nuit, les étoiles de la carte ouverte scintillent, fête ou
            // non : le ciel peint pour elle n'en porte pas (Paysages.rendu).
            val ciel = if (oiseaux && heure?.nuit == true) Etoiles(zone, graine) else null
            // L'eau des douches de Sofaïa et de la chute du Carbet tombe quand
            // le lieu est rendu en plans.
            val enPlans = oiseaux && souvenir?.fete == null && Paysages.PAPIER
            val eau = when {
                enPlans && lieu == Lieu.SOFAIA -> Douches(zone, graine)
                enPlans && lieu == Lieu.CHUTES_CARBET -> Cascade(zone, graine)
                // Le filet de la paroi coule aussi ; une secousse fait tomber des feuilles
                // de la forêt, qui font des ronds dans le bassin.
                enPlans && lieu == Lieu.SAUT_LEZARDE -> Ensemble(Cascade(zone, graine, Paysages.CHUTE_LEZARDE, penche = Paysages.PENCHE_LEZARDE),
                    Cascade(zone, graine + 1, Paysages.FILET_LEZARDE),
                    // Des éclats de lumière sur l'eau claire du bassin, comme sur un lagon.
                    Reflets(zone, graine + 3, nuit = heure?.nuit == true, eau = Paysages.EAU_LEZARDE, eclatsDuJour = 22,
                        rive = { y -> Paysages.bordLezarde(y, true) }, devant = { y -> Paysages.bordLezarde(y, false) }),
                    Petales(zone, graine + 2, Paysages.FORET_LEZARDE, intArrayOf(0xFFF0C838.toInt(), 0xFFE09030.toInt()),
                        sol0 = 51f, sens = 1f, plan = Paysages.MILIEU, chute = 12f, elan = 0.5f, feuille = true,
                        grandeur = 1.6f, surLEau = { x, y -> Paysages.dansLeBassinLezarde(x, y) }))
                enPlans && lieu == Lieu.CASCADE_ECREVISSES -> Cascade(zone, graine, Paysages.CHUTE_ECREVISSES, Paysages.BASSIN_ECREVISSES)
                enPlans && lieu == Lieu.RAVINE_CHAUDE -> Vapeurs(zone, graine)
                enPlans && lieu == Lieu.SOUFRIERE -> Vapeurs(zone, graine, Paysages.FUMEE_SOUFRIERE, plan = 3, nappe = null,
                    force = 0.55f, taille = 0.5f)
                enPlans && lieu == Lieu.GRANDE_ANSE -> Ensemble(Reflets(zone, graine, nuit = heure?.nuit == true,
                    eau = Paysages.EAU_GRANDE_ANSE, eclatsDuJour = 18,
                    rive = { y -> Paysages.rivageGrandeAnse(y) + 2.5f + 1.5f * (y - 34f) / 32f },
                    devant = { y -> if (y < Paysages.FEUILLAGE_GRANDE_ANSE[0]) 102f else Paysages.FEUILLAGE_GRANDE_ANSE[1] }),
                    Ecume(zone, graine))
                // Un lac au calme : peu d'éclats, entre ses deux rives de forêt.
                // Une secousse fait tomber des feuilles des lisières, qui font des ronds sur l'eau,
                // et lève les garde-bœufs de la canopée, le jour.
                enPlans && lieu == Lieu.GRAND_ETANG -> {
                    val eau = { x: Float, y: Float -> x > Paysages.etangVuGauche(y) && x < Paysages.etangVuDroite(y) }
                    val feuilles = intArrayOf(0xFFF0C838.toInt(), 0xFFE09030.toInt())
                    Ensemble(Reflets(zone, graine, nuit = heure?.nuit == true,
                        eau = Paysages.EAU_ETANG, eclatsDuJour = 14,
                        rive = { y -> Paysages.etangVuGauche(y) + 1.5f }, devant = { y -> Paysages.etangVuDroite(y) - 1.5f }),
                        Petales(zone, graine + 1, Paysages.LISIERE_ETANG_GAUCHE, feuilles, sol0 = 46f, sens = 1f,
                            plan = Paysages.MILIEU, chute = 10f, elan = 0.6f, feuille = true, grandeur = 1.6f, surLEau = eau),
                        Petales(zone, graine + 2, Paysages.LISIERE_ETANG_DROITE, feuilles, sol0 = 38f, sens = -1f,
                            plan = Paysages.MILIEU, chute = 9f, elan = 0.6f, feuille = true, grandeur = 1.6f, surLEau = eau),
                        if (heure?.nuit == true) Ensemble() else GardeBoeufs(zone, graine + 3))
                }
                enPlans && lieu == Lieu.LES_SAINTES -> Reflets(zone, graine, nuit = heure?.nuit == true,
                    eau = Paysages.EAU_SAINTES, eclatsDuJour = 24)
                // Une secousse fait tomber des feuilles de bambou dans le bassin, qui y font des ronds.
                enPlans && lieu == Lieu.BAINS_JAUNES -> Ensemble(Vapeurs(zone, graine, Paysages.VAPEURS_BAINS, plan = 3,
                    nappe = floatArrayOf(2f, 30f, 36f, 10f), force = 0.6f),
                    Petales(zone, graine + 1, Paysages.BAMBOUS_BAINS, intArrayOf(0xFFE0C848.toInt(), 0xFFB8C040.toInt()),
                        sol0 = 32f, sens = 1f, plan = Paysages.MILIEU, chute = 30f, elan = 0.5f, feuille = true,
                        grandeur = 1.5f, surLEau = { x, y -> Paysages.dansLeBassin(x, y) }),
                    // Le jour, la secousse fait détaler des mangoustes sur le chemin (propriétaire, 2026-11-10).
                    if (heure?.nuit == true) Ensemble() else Mangoustes(zone, graine + 2))
                enPlans && lieu == Lieu.POINTE_CHATEAUX -> Vagues(zone, graine)
                enPlans && lieu == Lieu.DESIRADE -> Ressac(zone, graine, phare = heure?.allume == true)
                // La houle s'engouffre dans la passe et une vague lèche la plage.
                enPlans && lieu == Lieu.PORTE_ENFER -> Ensemble(
                    Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_PORTE_ENFER, eclatsDuJour = 26,
                        rive = { y -> Paysages.rivePorteEnfer(y) + 1f }),
                    Embruns(zone, graine + 1, nuit = heure?.nuit == true, points = Paysages.RESSAC_PORTE_ENFER),
                    Lame(zone, graine + 2, nuit = heure?.nuit == true))
                // La houle se brise sur le récif, une vague lèche la plage, le phare tourne le soir.
                enPlans && lieu == Lieu.PETITE_TERRE -> Ensemble(
                    Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_PETITE_TERRE, eclatsDuJour = 22),
                    Brisants(zone, graine + 1, nuit = heure?.nuit == true),
                    Lame(zone, graine + 2, nuit = heure?.nuit == true, bord = Paysages::bordPlagePetiteTerre, debut = 36f),
                    if (heure?.allume == true) Phare(zone, graine + 3, Paysages.PHARE_PETITE_TERRE, Paysages.MILIEU - 1) else Ensemble())
                // La houle entre par la porte du trou ; à la secousse, la mer s'y engouffre et jaillit.
                enPlans && lieu == Lieu.GUEULE_GRAND_GOUFFRE -> Ensemble(
                    Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_GOUFFRE, eclatsDuJour = 30, plan = 2,
                        devant = { y -> Paysages.xCoteGouffre(y) - 2f }),
                    Gouffre(zone, graine + 1, nuit = heure?.nuit == true))
                enPlans && lieu == Lieu.GRANDE_VIGIE -> Ensemble(
                    Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_VIGIE, eclatsDuJour = 26,
                        devant = { y -> if (y < 34f) 9f else 52f }),
                    Embruns(zone, graine + 1, nuit = heure?.nuit == true))
                // Une vague lèche le sable du rivage, le phare de l'îlet tourne le soir.
                enPlans && lieu == Lieu.ILET_GOSIER -> Ensemble(
                    Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_GOSIER, eclatsDuJour = 26),
                    Lame(zone, graine + 1, nuit = heure?.nuit == true, bord = Paysages::bordPlageGosier),
                    if (heure?.allume == true) Phare(zone, graine + 2, Paysages.PHARE_GOSIER, Paysages.MILIEU) else Ensemble())
                enPlans && lieu == Lieu.GRAND_CUL_DE_SAC -> {
                    val reflets = Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_CUL_DE_SAC, eclatsDuJour = 20)
                    // La secousse fait lever les aigrettes de la voûte de palétuviers (le jour), et tomber ses feuilles jaunies sur l'eau.
                    if (heure == null) reflets else {
                        val jaunes = intArrayOf(Paysages.aLHeure(0xFFD8C040.toInt(), heure), Paysages.aLHeure(0xFFB4B030.toInt(), heure))
                        Ensemble(reflets,
                            Petales(zone, graine + 1, Paysages.FEUILLAGE_CUL_DE_SAC, jaunes, sol0 = 50f, sens = -1f,
                                plan = Paysages.MILIEU, chute = 24f, feuille = true, grandeur = 1.4f,
                                surLEau = { _, y -> y > 39f }),
                            if (heure.nuit) Ensemble() else GardeBoeufs(zone, graine + 2, Paysages.DORTOIR_CUL_DE_SAC))
                    }
                }
                // Le vieux mur s'effrite et les feuilles mortes du sol se soulèvent.
                enPlans && lieu == Lieu.MEMORIAL_ACTE -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_ACTE, eclatsDuJour = 18, plan = 4,
                    devant = Paysages::quaiActe)
                enPlans && lieu == Lieu.FIGUIER_MAUDIT && heure != null -> Ensemble(
                    Gravats(zone, graine, intArrayOf(Paysages.aLHeure(0xFF8A8670.toInt(), heure), Paysages.aLHeure(0xFF6A6650.toInt(), heure))),
                    Petales(zone, graine, Paysages.FEUILLES_FIGUIER,
                        intArrayOf(Paysages.aLHeure(0xFFD0A868.toInt(), heure), Paysages.aLHeure(0xFFB08848.toInt(), heure)),
                        sol0 = 56f, sens = 1f, plan = Paysages.DEVANT, chute = 8f, elan = 0.5f, feuille = true, envol = 2f,
                        grandeur = 1.6f))
                // Une secousse fait voler des feuilles sèches de la charge du cabrouet.
                enPlans && lieu == Lieu.CABROUETS && heure != null -> Petales(zone, graine, Paysages.CHARGE_CABROUET,
                    intArrayOf(Paysages.aLHeure(0xFFD8C565.toInt(), heure), Paysages.aLHeure(0xFFA9A83F.toInt(), heure)),
                    sol0 = 58f, sens = -1f, plan = Paysages.DEVANT, chute = 8f, elan = 0.6f, feuille = true, envol = 2f, grandeur = 1.4f)
                // Le remorqueur fume, la rivière brille ; l'eau brille aussi sous le pont, l'hydravion et les canots.
                enPlans && lieu == Lieu.CHALANDS -> Ensemble(
                    Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_CHALANDS, eclatsDuJour = 12, plan = Paysages.DEVANT),
                    Vapeurs(zone, graine + 1, Paysages.FUMEE_CHALANDS, plan = Paysages.DEVANT, nappe = null, force = 0.8f))
                enPlans && lieu == Lieu.PONT_RIVIERE_SALEE -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_PONT, eclatsDuJour = 12, plan = Paysages.DEVANT)
                enPlans && lieu == Lieu.HYDRAVION -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_HYDRAVION, eclatsDuJour = 16, plan = Paysages.DEVANT)
                enPlans && lieu == Lieu.COURSE_CANOTS -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_CANOTS, eclatsDuJour = 18, plan = Paysages.DEVANT)
                enPlans && lieu == Lieu.DEPART_PECHE -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_PECHE, eclatsDuJour = 10, plan = Paysages.DEVANT)
                enPlans && lieu == Lieu.BAINS_DOLE -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_DOLE, eclatsDuJour = 12, plan = Paysages.DEVANT)
                enPlans && lieu == Lieu.RIVIERE_PERES -> Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_PERES, eclatsDuJour = 16, plan = Paysages.DEVANT)
                // La locomotive fume ; une secousse fait voler des feuilles sèches du chargement de cannes.
                enPlans && lieu == Lieu.TRAIN_CANNE && heure != null -> Ensemble(
                    Vapeurs(zone, graine, Paysages.FUMEE_TRAIN, plan = Paysages.DEVANT, nappe = null, force = 0.8f),
                    Petales(zone, graine + 1, Paysages.CHARGE_TRAIN,
                        intArrayOf(Paysages.aLHeure(0xFFD8C565.toInt(), heure), Paysages.aLHeure(0xFFA9A83F.toInt(), heure)),
                        sol0 = 58f, sens = -1f, plan = Paysages.DEVANT, chute = 16f, elan = 0.6f, feuille = true, grandeur = 1.4f))
                // Des feuilles que la secousse détache de la voûte tombent sur la route.
                enPlans && lieu == Lieu.TRAVERSEE && heure != null -> Petales(zone, graine, Paysages.VOUTE_TRAVERSEE,
                    intArrayOf(Paysages.aLHeure(0xFFB09A3A.toInt(), heure), Paysages.aLHeure(0xFF7A9A3A.toInt(), heure)),
                    sol0 = 48f, sens = 1f, plan = Paysages.MILIEU, chute = 14f, elan = 0.4f, feuille = true, grandeur = 1.3f)
                // La paruline s'envole et revient sur l'oratoire, le bananier bat, le massif devant la
                // case s'agite (BetesDuLieu) ; des feuilles se détachent du grand arbre et tombent sur
                // le jardin et la cour. Au repos, une feuille tombe de temps en temps, seule.
                enPlans && lieu == Lieu.GRIVELIERE && heure != null -> Petales(zone, graine, Paysages.HOUPPIER_GRIVELIERE,
                    intArrayOf(Paysages.aLHeure(0xFF6E9A3A.toInt(), heure), Paysages.aLHeure(0xFFB09A3A.toInt(), heure)),
                    sol0 = 46f, sens = 1f, plan = Paysages.MILIEU, chute = 10f, elan = 0.4f, feuille = true, grandeur = 1.7f,
                    auRepos = 6f)
                // L'anoli file derrière sa pierre, l'herbe du glacis ondule (BetesDuLieu) ; des feuilles
                // se détachent du grand arbre au-dessus du mémorial, une seule de temps en temps au repos.
                enPlans && lieu == Lieu.FORT_DELGRES && heure != null -> Petales(zone, graine, Paysages.HOUPPIER_FORT,
                    intArrayOf(Paysages.aLHeure(0xFF5E8A3A.toInt(), heure), Paysages.aLHeure(0xFFB09A3A.toInt(), heure)),
                    sol0 = 38f, sens = 1f, plan = Paysages.MILIEU, chute = 9f, elan = 0.4f, feuille = true, grandeur = 1.6f,
                    auRepos = 8f)
                // Des feuilles mortes que la secousse détache de la voûte.
                enPlans && lieu == Lieu.ROCHES_GRAVEES && heure != null -> Petales(zone, graine, Paysages.VOUTE_ROCHES,
                    intArrayOf(Paysages.aLHeure(0xFFB08A3A.toInt(), heure), Paysages.aLHeure(0xFF8A9A3A.toInt(), heure)),
                    sol0 = 49f, sens = 1f, plan = Paysages.MILIEU, chute = 5f, elan = 0.4f, feuille = true)
                enPlans && lieu == Lieu.ILET_MACOU -> {
                    val reflets = Reflets(zone, graine, nuit = heure?.nuit == true, eau = Paysages.EAU_MACOU, eclatsDuJour = 8)
                    // Les feuilles jaunies des palétuviers, qu'une secousse fait tomber sur l'eau.
                    if (heure == null) reflets else {
                        val jaunes = intArrayOf(Paysages.aLHeure(0xFFD8C040.toInt(), heure), Paysages.aLHeure(0xFFB4B030.toInt(), heure))
                        Ensemble(reflets,
                            Petales(zone, graine, Paysages.FEUILLAGE_MACOU_GAUCHE, jaunes, sol0 = 47.4f, sens = 1f,
                                plan = Paysages.MILIEU, chute = 10f, feuille = true),
                            Petales(zone, graine + 1, Paysages.FEUILLAGE_MACOU_DROITE, jaunes, sol0 = 47.4f, sens = -1f,
                                plan = Paysages.MILIEU, chute = 10f, feuille = true))
                    }
                }
                enPlans && lieu == Lieu.MORNE_A_L_EAU && heure != null -> {
                    // Les fleurs du flamboyant, que la secousse emporte loin sur le cimetière.
                    val fleurs = Petales(zone, graine, Paysages.FLAMBOYANT_MORNE,
                        intArrayOf(Paysages.aLHeure(0xFFE8401E.toInt(), heure), Paysages.aLHeure(0xFFF26A2A.toInt(), heure)),
                        sol0 = 47f, sens = 1f, plan = Paysages.DEVANT, chute = 12f, elan = 2.4f)
                    if (heure.allume) Ensemble(Bougies(zone, graine), fleurs) else fleurs
                }
                enPlans && lieu == Lieu.PLACE_VICTOIRE && heure != null -> RueVictoire(zone, heure)
                enPlans && lieu == Lieu.MARIE_GALANTE && heure != null -> Petales(zone, graine, Paysages.BOUGAINVILLIER,
                    intArrayOf(Paysages.aLHeure(0xFFD0407A.toInt(), heure), Paysages.aLHeure(0xFFE0609A.toInt(), heure)),
                    sol0 = 55.6f, sens = 1f, plan = Paysages.MILIEU)
                enPlans && lieu == Lieu.BOUILLANTE && heure != null -> Ensemble(Reflets(zone, graine, nuit = heure.nuit),
                    Vapeurs(zone, graine, Paysages.VAPEURS_BOUILLANTE, plan = Paysages.MILIEU, nappe = null,
                        force = 0.4f, taille = 0.7f),
                    Petales(zone, graine, Paysages.FLAMBOYANT_BOUILLANTE,
                        intArrayOf(Paysages.aLHeure(0xFFE8401E.toInt(), heure), Paysages.aLHeure(0xFFF26A2A.toInt(), heure)),
                        sol0 = 50f, sens = -1f, plan = Paysages.DEVANT, chute = 9f))
                else -> null
            }
            return listOfNotNull(ciel, eau, faune, temps).let {
                when (it.size) {
                    0 -> null
                    1 -> it[0]
                    else -> Ensemble(*it.toTypedArray())
                }
            }
        }
    }
}

/**
 * Ce qui tombe dans une boule à neige : vers le vrai bas, et soulevé par une
 * secousse. La neige et les feuilles en héritent ; chacune dit seulement sa
 * vitesse, son balancement et son dessin.
 *
 * ## Le vrai bas
 *
 * On tombe vers le sol, pas vers le bas de l'écran : téléphone penché, en
 * biais ; tête en bas, on remonte l'écran. C'est la pesanteur absolue et non
 * le repos relatif du reflet, si bien qu'une carte tenue penchée garde sa
 * chute penchée, comme une boule qu'on tiendrait de travers. Posé à plat, le
 * téléphone n'a plus de bas dans le plan de l'écran : tout descend alors
 * doucement vers le bas de la carte plutôt que de flotter figé.
 *
 * ## La secousse
 *
 * Un coup sec lance chaque élément à contre-pesanteur, un peu de travers, et
 * l'élan s'éteint en deux secondes environ : tout tourbillonne, remonte, puis
 * retombe. Les éléments proches partent plus fort que les lointains.
 *
 * ## La profondeur
 *
 * Chaque élément tire une profondeur, de 0 (loin) à 1 (près), qui fixe sa
 * taille, sa vitesse et son opacité : c'est ce décalage qui donne de la
 * profondeur à une fenêtre plate. Et chacun balance à sa propre cadence : à
 * une cadence commune, l'ensemble ondulait comme un rideau.
 */
private abstract class Chute(
    zone: RectF,
    graine: Int,
    protected val n: Int,
    vitesseMin: Float,
    vitesseMax: Float,
    ampleurMin: Float,
    ampleurMax: Float,
    cadenceMin: Float,
    cadenceMax: Float
) : Ambiance(zone, graine) {

    protected val x = FloatArray(n)
    protected val y = FloatArray(n)
    protected val profondeur = FloatArray(n)
    private val vitesse = FloatArray(n)
    private val phase = FloatArray(n)
    private val ampleur = FloatArray(n)
    private val cadence = FloatArray(n)
    private val elanX = FloatArray(n)
    private val elanY = FloatArray(n)
    protected var temps = 0f
        private set

    /**
     * La chute, lissée : direction et force ensemble (longueur 0,35 à plat,
     * 1 debout). Lisser le vecteur et non sa seule direction est ce qui
     * permet le demi-tour : une direction lissée puis renormalisée ne
     * passait jamais de (0, 1) à (0, -1), le téléphone retourné gardait sa
     * neige tombant vers le bas de l'écran.
     */
    private var chuteX = 0f
    private var chuteY = 1f
    private var cibleX = 0f
    private var cibleY = 1f

    /** La direction de chute, unitaire, pour le balancement et la secousse. */
    protected var dirX = 0f
        private set
    protected var dirY = 1f
        private set

    init {
        for (i in 0 until n) {
            val p = hasard()
            profondeur[i] = p
            vitesse[i] = vitesseMin + p * (vitesseMax - vitesseMin) * 0.85f + hasard() * (vitesseMax - vitesseMin) * 0.15f
            ampleur[i] = ampleurMin + hasard() * (ampleurMax - ampleurMin)
            cadence[i] = cadenceMin + hasard() * (cadenceMax - cadenceMin)
            phase[i] = hasard() * 2f * PI.toFloat()
            x[i] = zone.left + hasard() * largeur
            y[i] = zone.top + hasard() * hauteur
        }
    }

    override fun orienter(basX: Float, basY: Float) {
        val m = sqrt(basX * basX + basY * basY).coerceAtMost(1f)
        // À plat, un reste de chute vers le bas de la carte : rien ne doit
        // jamais flotter immobile.
        val vx = basX
        val vy = basY + PLANCHER * (1f - m)
        val l = sqrt(vx * vx + vy * vy).coerceAtLeast(1e-4f)
        val force = PLANCHER + (1f - PLANCHER) * m
        cibleX = vx / l * force
        cibleY = vy / l * force
    }

    override fun secouer(force: Float) {
        val f = force.coerceIn(0f, 1f)
        for (i in 0 until n) {
            // À contre-pesanteur, et de travers : un tourbillon, pas un bloc.
            val angle = (hasard() - 0.5f) * 2.2f
            val c = cos(angle)
            val s = sin(angle)
            val ux = -dirX * c + dirY * s
            val uy = -dirY * c - dirX * s
            val v = ELAN * f * (0.55f + 0.45f * profondeur[i]) * (0.6f + 0.4f * hasard())
            elanX[i] += ux * v
            elanY[i] += uy * v
            // Une secousse dure plusieurs échantillons : sans plafond, leurs
            // élans s'additionneraient en tempête.
            val e = sqrt(elanX[i] * elanX[i] + elanY[i] * elanY[i])
            if (e > ELAN * 1.2f) {
                elanX[i] *= ELAN * 1.2f / e
                elanY[i] *= ELAN * 1.2f / e
            }
        }
    }

    override fun avancer(dt: Float) {
        temps += dt
        val k = (dt * LISSAGE).coerceAtMost(1f)
        chuteX += (cibleX - chuteX) * k
        chuteY += (cibleY - chuteY) * k
        val l = sqrt(chuteX * chuteX + chuteY * chuteY)
        if (l > 1e-3f) {
            dirX = chuteX / l
            dirY = chuteY / l
        }
        val frein = exp(-dt * FREIN)
        val marge = 6f
        for (i in 0 until n) {
            x[i] += (chuteX * vitesse[i] + elanX[i]) * dt
            y[i] += (chuteY * vitesse[i] + elanY[i]) * dt
            elanX[i] *= frein
            elanY[i] *= frein
            // Sortie d'un bord, retour par le bord opposé, à une place neuve :
            // la chute peut maintenant aller dans tous les sens.
            when {
                y[i] > zone.bottom + marge -> { y[i] = zone.top - marge; x[i] = zone.left + hasard() * largeur }
                y[i] < zone.top - marge -> { y[i] = zone.bottom + marge; x[i] = zone.left + hasard() * largeur }
            }
            when {
                x[i] > zone.right + marge -> { x[i] = zone.left - marge; y[i] = zone.top + hasard() * hauteur }
                x[i] < zone.left - marge -> { x[i] = zone.right + marge; y[i] = zone.top + hasard() * hauteur }
            }
        }
    }

    /** Le balancement de l'élément [i] à l'instant, dans [-1, 1]. */
    protected fun oscillation(i: Int): Float = sin(temps * cadence[i] + phase[i])

    override fun dessiner(c: Canvas, p: Paint) {
        p.shader = null
        p.style = Paint.Style.FILL
        // Le balancement se fait en travers de la chute.
        val px = -dirY
        val py = dirX
        for (i in 0 until n) {
            val b = oscillation(i) * ampleur[i]
            dessinerUn(c, p, i, x[i] + px * b, y[i] + py * b)
        }
        p.alpha = 255
        p.style = Paint.Style.FILL
    }

    /** Dessine l'élément [i], déjà balancé, en ([fx], [fy]). */
    protected abstract fun dessinerUn(c: Canvas, p: Paint, i: Int, fx: Float, fy: Float)

    private companion object {
        /** La part de chute qui reste téléphone à plat. */
        const val PLANCHER = 0.35f

        /** Vers la nouvelle chute en un tiers de seconde environ : ça a du poids. */
        const val LISSAGE = 3f

        /** L'élan d'une secousse franche, en unités de carte par seconde. */
        const val ELAN = 140f

        /** L'extinction de l'élan : divisé par e en 0,6 s, éteint en deux secondes. */
        const val FREIN = 1.6f
    }
}

/**
 * La neige : des disques, trois profondeurs, lente exprès. Une neige pressée
 * se lit comme de la pluie.
 *
 * Depuis le chantier gouache (2026-11-02), des flocons de papier : une petite
 * ombre, le liseré du carton kraft, puis le disque blanc (skill
 * `direction-artistique` : ce qui est matière devient papier peint).
 */
private class Neige(zone: RectF, graine: Int) :
    Chute(zone, graine, FLOCONS, 5f, 16f, 1.5f, 4.5f, 0.55f, 1.35f) {

    private val r = FloatArray(n) { 0.55f + profondeur[it] * 1.05f }
    private val alpha = IntArray(n) { (150 + profondeur[it] * 105).toInt() }

    override fun dessinerUn(c: Canvas, p: Paint, i: Int, fx: Float, fy: Float) {
        // L'ombre, puis le liseré de kraft sous le flocon : sans un liseré, la
        // neige disparaissait sur les ciels d'hiver clairs du matin et de
        // l'après-midi, blanc sur blanc.
        p.color = OMBRE_PAPIER
        p.alpha = alpha[i] / 4
        c.drawCircle(fx + 0.25f, fy + 0.35f, r[i] + 0.3f, p)
        p.color = KRAFT
        p.alpha = alpha[i]
        c.drawCircle(fx, fy, r[i] + 0.3f, p)
        p.color = 0xFFFFFFFF.toInt()
        p.alpha = alpha[i]
        c.drawCircle(fx, fy, r[i], p)
    }

    private companion object {
        const val FLOCONS = 46
    }
}

/**
 * L'averse de l'hivernage : des traits fins et rapides, alignés sur la chute.
 * Rapide exprès, à l'inverse de la neige : c'est la vitesse qui fait lire de
 * la pluie. Le trait suit le vrai bas, si bien qu'une carte penchée pleut en
 * biais.
 */
private class Pluie(zone: RectF, graine: Int) :
    Chute(zone, graine, GOUTTES, 70f, 120f, 0.2f, 0.6f, 0.5f, 1.0f) {

    private val longueur = FloatArray(n) { 2.2f + profondeur[it] * 3.2f }
    private val alpha = IntArray(n) { (70 + profondeur[it] * 110).toInt() }

    override fun dessinerUn(c: Canvas, p: Paint, i: Int, fx: Float, fy: Float) {
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.28f + profondeur[i] * 0.22f
        p.strokeCap = Paint.Cap.ROUND
        p.color = TEINTE
        p.alpha = alpha[i]
        c.drawLine(fx, fy, fx - dirX * longueur[i], fy - dirY * longueur[i], p)
        p.style = Paint.Style.FILL
    }

    private companion object {
        const val GOUTTES = 60
        const val TEINTE = 0xFFDCE6F2.toInt()
    }
}

/**
 * Ce qui tournoie en tombant : feuilles d'automne, pétales de printemps,
 * confettis du Carnaval. Une même boule à neige, un
 * [Style] par saison.
 *
 * L'élément penche dans le sens où il glisse, et se retourne sur lui-même en
 * tombant (sa largeur passe par zéro), ce qui suffit à le faire lire en trois
 * dimensions. Un fin contour sombre le détache d'un paysage de même teinte.
 *
 * Chaque teinte est dessinée une fois dans une petite image, que la carte
 * graphique fait ensuite tourner : tracées comme des chemins, les feuilles
 * étaient redécoupées à chaque angle.
 *
 * Depuis le chantier gouache (2026-11-02, maquette `automne.html`), ce sont
 * des pièces de **papier peint** ([Style.papier]) : une petite ombre, le
 * papier kraft découpé, la gouache aux couleurs vives posée un peu en
 * retrait du bord, puis la nervure ; le revers est d'un ton plus sombre.
 */
private class Tournoyants(zone: RectF, graine: Int, private val style: Style) :
    Chute(
        zone, graine, style.nombre, style.vitesseMin, style.vitesseMax,
        style.ampleurMin, style.ampleurMax, 0.7f, 1.3f
    ) {

    /**
     * L'allure d'une saison. [forme] est dessinée dans [cadre], en unités
     * d'élément, pointe vers le haut ; [taille] est sa demi-longueur en
     * unités de carte, du plus lointain au plus proche.
     */
    class Style(
        val nom: String,
        val nombre: Int,
        val vitesseMin: Float,
        val vitesseMax: Float,
        val ampleurMin: Float,
        val ampleurMax: Float,
        val tailleMin: Float,
        val tailleMax: Float,
        val teintes: IntArray,
        val contour: Int,
        val cadre: RectF,
        val tige: Boolean,
        val forme: () -> android.graphics.Path,
        /** Une pièce de papier découpé : un bord de kraft autour de la gouache. */
        val papier: Boolean = true
    ) {
        /** Deux images par teinte : la face, puis le revers, plus sombre. */
        internal val sprites = arrayOfNulls<android.graphics.Bitmap>(teintes.size * 2)
        internal val chemin by lazy { forme() }
        /** Le même, décalé là où tombe son ombre. */
        internal val ombre by lazy { forme().apply { offset(0.18f, 0.28f) } }
    }

    private val taille = FloatArray(n) { style.tailleMin + profondeur[it] * (style.tailleMax - style.tailleMin) }
    private val teinte = IntArray(n)
    private val vrille = FloatArray(n)
    private val pente = FloatArray(n)
    private val alpha = IntArray(n) { (175 + profondeur[it] * 80).toInt() }

    init {
        for (i in 0 until n) {
            teinte[i] = (hasard() * style.teintes.size).toInt().coerceAtMost(style.teintes.size - 1)
            vrille[i] = 1.2f + hasard() * 2.2f
            pente[i] = hasard() * 360f
        }
    }

    override fun dessinerUn(c: Canvas, p: Paint, i: Int, fx: Float, fy: Float) {
        val o = oscillation(i)
        // Penché vers où il glisse, et autour de la direction de chute.
        val chute = Math.toDegrees(atan2(dirX.toDouble(), dirY.toDouble())).toFloat()
        val angle = pente[i] * 0.25f - chute + o * 38f
        val retourne = cos(temps * vrille[i] + pente[i])
        val t = taille[i]
        c.save()
        c.translate(fx, fy)
        c.rotate(angle)
        c.scale(t * (0.25f + 0.75f * abs(retourne)), t)
        val revers = retourne < 0f
        val image = if (c.isHardwareAccelerated) sprite(teinte[i], revers) else null
        p.alpha = alpha[i]
        if (image != null) {
            p.isFilterBitmap = true
            c.drawBitmap(image, null, style.cadre, p)
            p.isFilterBitmap = false
        } else {
            peindre(c, p, style.teintes[teinte[i]], alpha[i], revers)
        }
        c.restore()
    }

    private fun peindre(c: Canvas, p: Paint, couleur: Int, a: Int, revers: Boolean) {
        p.style = Paint.Style.FILL
        // L'ombre de la pièce sur ce qu'il y a derrière.
        p.color = OMBRE_PAPIER
        p.alpha = a / 4
        c.drawPath(style.ombre, p)
        val gouache = if (revers) Heure.melange(couleur, 0xFF000000.toInt(), 0.18f) else couleur
        if (style.papier) {
            // Le papier kraft, puis la gouache, un peu en retrait du bord.
            p.color = KRAFT
            p.alpha = a
            c.drawPath(style.chemin, p)
            c.save()
            c.scale(0.86f, 0.9f)
            p.color = gouache
            p.alpha = a
            c.drawPath(style.chemin, p)
            c.restore()
        } else {
            p.color = gouache
            p.alpha = a
            c.drawPath(style.chemin, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.05f
            p.color = KRAFT
            p.alpha = a
            c.drawPath(style.chemin, p)
        }
        if (style.tige) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.08f
            p.color = NERVURE
            p.alpha = a * 140 / 255
            c.drawLine(0f, -0.85f, 0f, 1.15f, p)
        }
        p.style = Paint.Style.FILL
    }

    /** La petite image de la teinte [k], face ou [revers], faite au premier besoin et partagée. */
    private fun sprite(k: Int, revers: Boolean): android.graphics.Bitmap? {
        val rang = k * 2 + (if (revers) 1 else 0)
        style.sprites[rang]?.let { return it }
        return try {
            val cadre = style.cadre
            val l = 48
            val h = (l * (cadre.bottom - cadre.top) / (cadre.right - cadre.left)).toInt().coerceIn(16, 96)
            val b = android.graphics.Bitmap.createBitmap(l, h, android.graphics.Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(l / (cadre.right - cadre.left), h / (cadre.bottom - cadre.top))
            c.translate(-cadre.left, -cadre.top)
            peindre(c, Paint(Paint.ANTI_ALIAS_FLAG), style.teintes[k], 255, revers)
            style.sprites[rang] = b
            b
        } catch (e: Throwable) {
            null
        }
    }

    companion object {
        private fun cadre(l: Float, t: Float, r: Float, b: Float) =
            RectF().apply { left = l; top = t; right = r; bottom = b }

        /** Une feuille de hêtre, pointe en haut, d'une unité de demi-longueur. */
        private fun feuille() = android.graphics.Path().apply {
            moveTo(0f, -1f)
            cubicTo(0.75f, -0.55f, 0.7f, 0.55f, 0f, 1f)
            cubicTo(-0.7f, 0.55f, -0.75f, -0.55f, 0f, -1f)
            close()
        }

        /** Un pétale de cerisier : arrondi, et échancré à son bout. */
        private fun petale() = android.graphics.Path().apply {
            moveTo(0f, 1f)
            cubicTo(-0.9f, 0.4f, -0.8f, -0.8f, -0.25f, -1f)
            lineTo(0f, -0.75f)
            lineTo(0.25f, -1f)
            cubicTo(0.8f, -0.8f, 0.9f, 0.4f, 0f, 1f)
            close()
        }

        /**
         * Un confetti : un petit rectangle, tracé point par point. Ajouté
         * d'un bloc par `addRect`, il laissait l'image vide sur un Galaxy
         * A21s (2026-10-12) : les confettis (alors ceux de la Schueberfouer, côté LuxKeyb) étaient
         * invisibles. Toutes les formes d'ici sont donc tracées à la main.
         */
        private fun confetti() = android.graphics.Path().apply {
            moveTo(-0.45f, -1f)
            lineTo(0.45f, -1f)
            lineTo(0.45f, 1f)
            lineTo(-0.45f, 1f)
            close()
        }

        /** Les feuilles d'automne, aux couleurs vives de la maquette `automne.html`. */
        val FEUILLES = Style(
            "feuilles", 16, 4f, 10f, 5f, 11f, 3.4f, 6.6f,
            intArrayOf(
                0xFFE8632A.toInt(), // orange vif
                0xFFF2A33A.toInt(), // safran
                0xFFC8402F.toInt(), // rouge
                0xFFD98A2B.toInt(), // ocre
                0xFFF6C445.toInt()  // jaune
            ),
            0xFF4E2E14.toInt(), cadre(-0.85f, -1.1f, 1.05f, 1.4f), true, ::feuille
        )

        val PETALES = Style(
            "pétales", 22, 3f, 8f, 4f, 9f, 1.8f, 3.4f,
            intArrayOf(0xFFF8BBD0.toInt(), 0xFFFFFFFF.toInt(), 0xFFF48FB1.toInt(), 0xFFFCE4EC.toInt()),
            0xFFAD5C7A.toInt(), cadre(-0.95f, -1.05f, 1.15f, 1.35f), false, ::petale
        )

        val CONFETTIS = Style(
            "confettis", 30, 6f, 14f, 3f, 7f, 1.7f, 2.9f,
            intArrayOf(
                0xFFED2939.toInt(), 0xFF00A1DE.toInt(), 0xFFFFD54F.toInt(),
                0xFF66BB6A.toInt(), 0xFFAB47BC.toInt(), 0xFFFFFFFF.toInt()
            ),
            0xFF333333.toInt(), cadre(-0.5f, -1.05f, 0.7f, 1.35f), false, ::confetti
        )
    }
}

/**
 * Les lucioles d'un soir d'été : elles ne tombent pas, elles errent, chacune
 * sur sa courbe, et s'allument puis s'éteignent à leur rythme. La pesanteur
 * ne les tire que de loin ; une secousse les éparpille, puis elles reprennent
 * leur errance.
 */
private class Lucioles(zone: RectF, graine: Int) : Ambiance(zone, graine) {

    private val n = 14
    private val x = FloatArray(n) { zone.left + hasard() * largeur }
    private val y = FloatArray(n) { zone.top + hasard() * hauteur }
    private val cap = FloatArray(n) { hasard() * 2f * PI.toFloat() }
    private val virage = FloatArray(n) { (hasard() - 0.5f) * 1.6f }
    private val allure = FloatArray(n) { 3f + hasard() * 4f }
    private val pouls = FloatArray(n) { 0.6f + hasard() * 0.9f }
    private val phase = FloatArray(n) { hasard() * 6.28f }
    private val elanX = FloatArray(n)
    private val elanY = FloatArray(n)
    private var basX = 0f
    private var basY = 1f
    private var temps = 0f

    override fun orienter(basX: Float, basY: Float) {
        this.basX = basX
        this.basY = basY
    }

    override fun secouer(force: Float) {
        for (i in 0 until n) {
            val a = hasard() * 6.28f
            val v = 60f * force.coerceIn(0f, 1f) * (0.5f + 0.5f * hasard())
            elanX[i] = cos(a) * v
            elanY[i] = sin(a) * v
        }
    }

    override fun avancer(dt: Float) {
        temps += dt
        val frein = exp(-dt * 1.6f)
        for (i in 0 until n) {
            // Une courbe qui change de sens de temps en temps.
            cap[i] += (virage[i] + sin(temps * 0.4f + phase[i]) * 0.9f) * dt
            x[i] += (cos(cap[i]) * allure[i] + basX * 1.5f + elanX[i]) * dt
            y[i] += (sin(cap[i]) * allure[i] + basY * 1.5f + elanY[i]) * dt
            elanX[i] *= frein
            elanY[i] *= frein
            // Elles restent dans la fenêtre : au bord, demi-tour.
            if (x[i] < zone.left + 2f || x[i] > zone.right - 2f) {
                cap[i] = PI.toFloat() - cap[i]
                x[i] = x[i].coerceIn(zone.left + 2f, zone.right - 2f)
                elanX[i] = -elanX[i]
            }
            if (y[i] < zone.top + 2f || y[i] > zone.bottom - 2f) {
                cap[i] = -cap[i]
                y[i] = y[i].coerceIn(zone.top + 2f, zone.bottom - 2f)
                elanY[i] = -elanY[i]
            }
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        p.shader = null
        p.style = Paint.Style.FILL
        for (i in 0 until n) {
            // Allumée une partie du temps seulement, et jamais tout à fait éteinte.
            val l = ((sin(temps * pouls[i] * 2f + phase[i]) + 0.35f) / 1.35f).coerceIn(0.08f, 1f)
            p.color = HALO
            p.alpha = (70 * l).toInt()
            c.drawCircle(x[i], y[i], 3.2f, p)
            p.color = COEUR
            p.alpha = (255 * l).toInt()
            c.drawCircle(x[i], y[i], 0.9f, p)
        }
        p.alpha = 255
    }

    private companion object {
        const val HALO = 0xFFD4E157.toInt()
        const val COEUR = 0xFFFFF9C4.toInt()
    }
}

/**
 * Les braises des flambeaux du 27 mai : elles montent du bas de la fenêtre, contre la
 * pesanteur, en vacillant, et pâlissent en montant. C'est la même boule à
 * neige, à l'envers : une vitesse négative fait remonter vers le haut vrai.
 */
private class Braises(zone: RectF, graine: Int) :
    Chute(zone, graine, 26, -16f, -7f, 1f, 3f, 1.5f, 3.2f) {

    private val r = FloatArray(n) { 0.45f + profondeur[it] * 0.75f }

    override fun dessinerUn(c: Canvas, p: Paint, i: Int, fx: Float, fy: Float) {
        // Plus pâle en haut de la fenêtre, et vacillante.
        val hauteurRelative = ((fy - zone.top) / hauteur).coerceIn(0f, 1f)
        val vacille = 0.7f + 0.3f * oscillation(i)
        val a = (255 * (0.25f + 0.75f * hauteurRelative) * vacille).toInt().coerceIn(0, 255)
        p.color = HALO
        p.alpha = a / 3
        c.drawCircle(fx, fy, r[i] * 2.4f, p)
        p.color = if (i % 3 == 0) JAUNE else ORANGE
        p.alpha = a
        c.drawCircle(fx, fy, r[i], p)
    }

    private companion object {
        const val HALO = 0xFFFF7043.toInt()
        const val ORANGE = 0xFFFFA726.toInt()
        const val JAUNE = 0xFFFFF176.toInt()
    }
}

/**
 * Des points dorés fixes qui scintillent : les bougies de la Toussaint.
 *
 * Servait aussi aux Chanté Nwèl jusqu'au 2026-12-19, où le propriétaire a
 * rappelé que la guirlande n'est pas une décoration de Noël en Guadeloupe.
 * Ne pas l'y remettre : voir le commentaire de `Fete.CHANTE_NWEL` dans
 * [Ambiance.pour] et `Habillage.fleursDeSaison`.
 */
private class Lumieres(zone: RectF, graine: Int) : Ambiance(zone, graine) {

    private val n = 12
    private val x = FloatArray(n) { zone.left + 6f + hasard() * (largeur - 12f) }
    private val y = FloatArray(n) { zone.top + hauteur * (0.45f + hasard() * 0.5f) }
    private val pouls = FloatArray(n) { 1.2f + hasard() * 1.8f }
    private val phase = FloatArray(n) { hasard() * 6.28f }
    private var temps = 0f

    override fun avancer(dt: Float) {
        temps += dt
    }

    override fun dessiner(c: Canvas, p: Paint) {
        p.shader = null
        p.style = Paint.Style.FILL
        for (i in 0 until n) {
            val l = 0.45f + 0.55f * ((sin(temps * pouls[i] + phase[i]) + 1f) / 2f)
            p.color = HALO
            p.alpha = (90 * l).toInt()
            c.drawCircle(x[i], y[i], 2.6f, p)
            p.color = COEUR
            p.alpha = (255 * l).toInt()
            c.drawCircle(x[i], y[i], 0.8f, p)
        }
        p.alpha = 255
    }

    private companion object {
        const val HALO = 0xFFFFC107.toInt()
        const val COEUR = 0xFFFFF8E1.toInt()
    }
}

/**
 * Les hérons garde-bœufs d'un ciel de carême, blancs, qui rentrent au dortoir
 * en file lâche : ils traversent la fenêtre tous dans le même sens, d'un
 * battement lent et continu, sans planer. C'est le vol de cet oiseau, et
 * c'est l'oiseau blanc qu'on voit traverser le ciel le soir en Guadeloupe.
 * Jusqu'au 2026-10-19 c'étaient des oiseaux sans espèce qui faisaient du
 * surplace, ce qu'aucun oiseau ne fait sauf le colibri (propriétaire).
 *
 * Quand la file est sortie, une autre entre de l'autre côté après une
 * pause. La pesanteur et les secousses ne les touchent pas.
 */
private class Oiseaux(zone: RectF, graine: Int) : Ambiance(zone, graine) {

    // Un pixel de la maquette, en unités de carte : la boîte de 100 de large
    // couvre la fenêtre, et la maquette en comptait 4,8 pixels par unité.
    private val px = largeur / 100f / 4.8f
    private val n = 5
    private val sens = if (hasard() < 0.5f) 1f else -1f
    // La file : chaque oiseau en retrait et un peu plus bas que le précédent.
    private val retrait = FloatArray(n) { it * (9f + hasard() * 5f) * px }
    private val ecart = FloatArray(n) { (it * 2.2f + (hasard() - 0.5f) * 3f) * px }
    private val t = FloatArray(n) { (3.4f + hasard() * 1.2f) * px }
    private val phase = FloatArray(n) { hasard() * 6.28f }
    private val vitesse = (5.5f + hasard() * 1.5f) * largeur / 100f
    private val haut = zone.top + hauteur * (0.1f + hasard() * 0.15f)
    private var tete = 0f
    private val trait = 1.3f * px
    private val chemin = android.graphics.Path()
    private var temps = 0f

    private val longueur: Float get() = retrait[n - 1] + 10f * px

    init {
        tete = hasard() * largeur
    }

    override fun avancer(dt: Float) {
        temps += dt
        tete += vitesse * dt
        // La file entière est sortie : une autre entre, après une pause d'une demi-largeur.
        if (tete - longueur > largeur * 1.5f) tete = -largeur * 0.1f
    }

    override fun dessiner(c: Canvas, p: Paint) {
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = trait
        p.strokeCap = Paint.Cap.ROUND
        p.color = COULEUR
        for (i in 0 until n) {
            val avance = tete - retrait[i]
            val x = if (sens > 0f) zone.left + avance else zone.right - avance
            val y = haut + ecart[i] + sin(temps * 0.6f + phase[i]) * 0.6f * px
            // Un battement lent et continu, deux et demi par seconde, ample.
            val aile = 0.7f + 0.5f * sin(temps * 2.5f * 2f * PI.toFloat() + phase[i])
            val ti = t[i]
            chemin.rewind()
            chemin.moveTo(x - ti, y - ti * (1.2f - aile))
            chemin.quadTo(x - ti * 0.4f, y - ti * aile, x, y)
            chemin.quadTo(x + ti * 0.4f, y - ti * aile, x + ti, y - ti * (1.2f - aile))
            c.drawPath(chemin, p)
        }
        p.style = Paint.Style.FILL
    }

    private companion object {
        const val COULEUR = 0xE6FFFFFF.toInt()
    }
}

/**
 * Les hérons garde-bœufs qui se tiennent dans la canopée du Grand Étang,
 * qu'une secousse fait lever (propriétaire, 2026-11-10) : ils jaillissent des
 * cimes ([Paysages.DORTOIR_ETANG]) l'un après l'autre, montent d'abord
 * presque droit, puis filent vers le bord de la fenêtre de leur côté, d'un
 * battement continu, sans planer, comme ceux du carême. Ils ne reviennent
 * pas ; la canopée en cache d'autres pour la secousse suivante.
 *
 * Les aigrettes de la voûte de palétuviers du Grand Cul-de-Sac Marin font de
 * même depuis leur [dortoir].
 */
private class GardeBoeufs(zone: RectF, graine: Int, private val dortoir: FloatArray = Paysages.DORTOIR_ETANG) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val n = dortoir.size / 2
    private val x = FloatArray(n)
    private val y = FloatArray(n)
    private val vx = FloatArray(n)
    private val vy = FloatArray(n)
    private val retard = FloatArray(n)
    private val phase = FloatArray(n)
    /** Depuis quand chaque oiseau a pris peur, retard compris, ou -1 s'il est dans les cimes. */
    private val age = FloatArray(n) { -1f }
    private val chemin = Path()
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        val combien = (4f + force * 4f).toInt()
        var k = 0
        for (i in 0 until n) {
            if (k >= combien) break
            if (age[i] >= 0f) continue
            x[i] = dortoir[2 * i] + (hasard() - 0.5f) * 3f
            y[i] = dortoir[2 * i + 1] + (hasard() - 0.5f) * 1.5f
            val cote = if (x[i] < 50f) -1f else 1f
            vx[i] = cote * (2f + hasard() * 2f)
            vy[i] = -8f - hasard() * 3f
            retard[i] = hasard() * 0.8f
            phase[i] = hasard() * 6.28f
            age[i] = 0f
            k++
        }
    }

    override fun avancer(dt: Float) {
        for (i in 0 until n) {
            if (age[i] < 0f) continue
            age[i] += dt
            if (age[i] < retard[i]) continue
            // L'élan du départ retombe en une montée douce, et il prend de la vitesse vers son bord.
            vy[i] += (-2.5f - vy[i]) * 1.4f * dt
            vx[i] = (vx[i] * (1f + 1.2f * dt)).coerceIn(-13f, 13f)
            x[i] += vx[i] * dt
            y[i] += vy[i] * dt
            if (x[i] < -8f || x[i] > 108f || y[i] < -6f) age[i] = -1f
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        if (age.all { it < 0f }) return
        val e = cadre[0]
        val g = Paysages.GLISSEMENT[Paysages.MILIEU]
        c.save()
        c.translate(zone.left + cadre[1] + g * largeur * regardX, zone.top + cadre[2] + g * hauteur * regardY)
        c.scale(e, e)
        p.shader = null
        p.strokeCap = Paint.Cap.ROUND
        for (i in 0 until n) {
            val vol = age[i] - retard[i]
            if (age[i] < 0f || vol < 0f) continue
            val sens = if (vx[i] < 0f) -1f else 1f
            // Il sort des cimes : il se découvre en un quart de seconde.
            val vu = (vol / 0.25f).coerceIn(0f, 1f)
            // Un battement continu, deux et demi par seconde, l'aile de -1 (basse) à 1 (haute).
            val aile = sin(vol * 2.5f * 2f * PI.toFloat() + phase[i])
            c.save()
            c.scale(TAILLE, TAILLE, x[i], y[i])
            oiseau(c, p, x[i], y[i], sens, aile, vu)
            c.restore()
        }
        c.restore()
        p.style = Paint.Style.FILL
    }

    /** Un garde-bœuf de profil, vers [sens] : corps blanc, bec jaune, pattes sombres en arrière, l'aile à [aile]. */
    private fun oiseau(c: Canvas, p: Paint, x: Float, y: Float, sens: Float, aile: Float, vu: Float) {
        val a = (vu * 255f).toInt()
        fun aileA(dx: Float, col: Int) {
            chemin.rewind()
            chemin.moveTo(x - sens * 0.5f + dx, y - 0.1f)
            chemin.quadTo(x - sens * 0.2f + dx, y - 1.2f * aile, x - sens * 0.9f + dx, y - 2f * aile)
            chemin.lineTo(x + sens * 0.4f + dx, y - 0.1f)
            chemin.close()
            p.style = Paint.Style.FILL
            p.color = col
            p.alpha = a
            c.drawPath(chemin, p)
        }
        // L'aile lointaine, plus grise, un peu en retrait.
        aileA(sens * 0.3f, 0xFFD6D6CE.toInt())
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.13f
        p.color = 0xFF5E5648.toInt()
        p.alpha = a
        c.drawLine(x - sens * 0.8f, y + 0.1f, x - sens * 1.7f, y + 0.25f, p)
        p.strokeWidth = 0.15f
        p.color = 0xFFE8B030.toInt()
        p.alpha = a
        c.drawLine(x + sens * 1.15f, y - 0.3f, x + sens * 1.65f, y - 0.2f, p)
        p.style = Paint.Style.FILL
        p.color = 0xFFFFFFFF.toInt()
        p.alpha = a
        c.drawOval(x - 0.95f, y - 0.4f, x + 0.95f, y + 0.4f, p)
        c.drawCircle(x + sens * 0.95f, y - 0.32f, 0.32f, p)
        aileA(0f, 0xFFFFFFFF.toInt())
        // Un fil gris autour du corps, pour qu'il se lise aussi sur le ciel pâle.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.07f
        p.color = 0xFF9A9A90.toInt()
        p.alpha = a / 2
        c.drawOval(x - 0.95f, y - 0.4f, x + 0.95f, y + 0.4f, p)
        c.drawPath(chemin, p)
    }

    private companion object {
        /** Un garde-bœuf à cette échelle se lit sur la canopée sans cacher le lac. */
        const val TAILLE = 1.8f
    }
}

/**
 * Les petites mangoustes des Bains Jaunes, qu'une secousse fait détaler
 * (propriétaire, 2026-11-10) : deux, l'une derrière l'autre, jaillissent de
 * la forêt sous le garde-corps, filent en travers du chemin de pavés, la
 * première se dresse un instant sur ses pattes de derrière pour regarder,
 * puis elles filent vers le bout du chemin et se perdent dans la forêt. Le
 * jour seulement : la nuit, c'est le raton laveur qui rôde. Leurs parcours
 * sont dans [Paysages.MANGOUSTES_BAINS], sur le plan du milieu.
 */
private class Mangoustes(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val trajets = Paysages.MANGOUSTES_BAINS
    /** Depuis quand elles détalent, ou -1. */
    private var course = -1f
    private val chemin = Path()
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        if (course < 0f) course = 0f
    }

    override fun avancer(dt: Float) {
        if (course < 0f) return
        course += dt
        if (course > RETARD * (trajets.size - 1) + FILE + DRESSEE + FUIT) course = -1f
    }

    override fun dessiner(c: Canvas, p: Paint) {
        if (course < 0f) return
        val e = cadre[0]
        val g = Paysages.GLISSEMENT[Paysages.MILIEU]
        c.save()
        c.translate(zone.left + cadre[1] + g * largeur * regardX, zone.top + cadre[2] + g * hauteur * regardY)
        c.scale(e, e)
        p.shader = null
        for ((k, t) in trajets.withIndex()) {
            val f = course - k * RETARD
            if (f < 0f) continue
            // Le départ, l'arrêt à mi-chemin, l'arrivée dans la forêt : x, y, taille.
            val (x0, y0, x1, y1, x2, y2) = t
            val dressee = k == 0 && f in FILE..FILE + DRESSEE
            val (x, y, u) = when {
                f < FILE -> (f / FILE).let { Triple(x0 + (x1 - x0) * it, y0 + (y1 - y0) * it, it) }
                f < FILE + DRESSEE -> Triple(x1, y1, 1f)
                else -> ((f - FILE - DRESSEE) / FUIT).coerceAtMost(1f).let { Triple(x1 + (x2 - x1) * it, y1 + (y2 - y1) * it, 1f + it) }
            }
            // Plus petite à mesure qu'elle s'éloigne, et elle s'efface dans les feuilles au bout.
            val taille = 2.5f - 0.7f * u
            val vue = if (f > FILE + DRESSEE + FUIT * 0.75f) ((FILE + DRESSEE + FUIT - f) / (FUIT * 0.25f)).coerceIn(0f, 1f) else 1f
            val sens = if ((if (f < FILE) x1 - x0 else x2 - x1) < 0f) -1f else 1f
            mangouste(c, p, x, y, taille, sens, f, dressee, vue)
        }
        c.restore()
        p.style = Paint.Style.FILL
    }

    /**
     * Une petite mangouste de profil, tête vers [sens] : le corps long et
     * bas, gris-brun tiqueté, le museau pointu, la queue longue qui
     * s'effile ; les pattes courtes qui galopent, ou dressée sur celles de
     * derrière, le nez en l'air.
     */
    private fun mangouste(c: Canvas, p: Paint, x: Float, y: Float, s: Float, sens: Float, f: Float, dressee: Boolean, vue: Float) {
        val a = (vue * 255f).toInt()
        val pelage = 0xFF5A4630.toInt()
        c.save()
        c.translate(x, y)
        c.scale(sens * s, s)
        if (dressee) c.rotate(-62f, -1.2f, 0f)
        val galop = if (dressee) 0f else sin(f * 30f)
        // La queue, qui traîne derrière et s'effile.
        chemin.rewind()
        chemin.moveTo(-1.3f, -0.45f)
        chemin.quadTo(-2.6f, -0.2f - galop * 0.15f, -3.6f, 0.1f)
        chemin.quadTo(-2.6f, 0.15f, -1.2f, 0.05f)
        chemin.close()
        p.style = Paint.Style.FILL
        p.color = pelage
        p.alpha = a
        c.drawPath(chemin, p)
        // Les pattes, deux par deux, en ciseaux au galop.
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 0.28f
        p.color = 0xFF3E3022.toInt()
        p.alpha = a
        c.drawLine(0.8f, 0f, 0.8f + galop * 0.5f, 0.75f, p)
        c.drawLine(-0.8f, 0f, -0.8f - galop * 0.5f, 0.75f, p)
        // Le corps, la tête et le museau.
        p.style = Paint.Style.FILL
        p.color = pelage
        p.alpha = a
        c.drawOval(-1.5f, -0.75f - galop * 0.12f, 1.4f, 0.25f - galop * 0.12f, p)
        c.drawOval(0.9f, -1.1f, 2.1f, -0.15f, p)
        chemin.rewind()
        chemin.moveTo(1.9f, -0.95f); chemin.lineTo(2.75f, -0.45f); chemin.lineTo(1.9f, -0.3f); chemin.close()
        c.drawPath(chemin, p)
        // Le dos plus clair, tiqueté, l'œil et l'oreille.
        p.color = 0xFF8C7450.toInt()
        p.alpha = a
        c.drawOval(-1.2f, -0.75f - galop * 0.12f, 1.1f, -0.35f - galop * 0.12f, p)
        p.color = 0xFF2A2420.toInt()
        p.alpha = a
        c.drawCircle(1.85f, -0.8f, 0.11f, p)
        c.drawCircle(2.72f, -0.47f, 0.09f, p)
        p.color = 0xFF6A5A46.toInt()
        p.alpha = a
        c.drawCircle(1.25f, -1.05f, 0.18f, p)
        c.restore()
    }

    private companion object {
        /** La course jusqu'à mi-chemin, le temps dressée, la fuite vers la forêt ; l'écart entre deux mangoustes. */
        const val FILE = 1.1f
        const val DRESSEE = 1f
        const val FUIT = 1.6f
        const val RETARD = 0.45f
    }
}

private operator fun FloatArray.component6() = this[5]

/** Plusieurs ambiances l'une sur l'autre, la première dessous. */
/**
 * Les étoiles d'une nuit de carte, qui scintillent : chacune à sa place dans
 * le ciel peint ([Paysages.ETOILES]), chacune à son rythme, et la lumière
 * qui vacille plus qu'elle ne s'éteint, comme à travers l'air chaud des
 * tropiques. Elles glissent avec le plan du fond quand la carte penche.
 */
private class Etoiles(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val n = Paysages.ETOILES.size / 4
    private val cadence = FloatArray(n) { 0.6f + hasard() * 1.6f }
    private val phase = FloatArray(n) { hasard() * 2f * PI.toFloat() }
    // Quelques-unes seulement vacillent fort ; les autres respirent à peine.
    private val ampleur = FloatArray(n) { if (hasard() < 0.3f) 0.75f else 0.35f }
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        val e0 = Paysages.ETOILES
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[0] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[0] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        p.shader = null
        for (i in 0 until n) {
            // Deux sinus de cadences différentes : un scintillement, pas un battement régulier.
            val s = 0.5f + 0.32f * sin(temps * cadence[i] * 2f * PI.toFloat() + phase[i]) +
                0.18f * sin(temps * cadence[i] * 5.3f + phase[i] * 1.7f)
            val eclat = e0[i * 4 + 3] * (1f - ampleur[i] * (1f - s))
            p.color = Paysages.COULEUR_ETOILE
            p.alpha = (eclat.coerceIn(0f, 1f) * 255f).toInt()
            c.drawCircle(e0[i * 4], e0[i * 4 + 1], e0[i * 4 + 2], p)
        }
        c.restore()
    }
}

private class Ensemble(private vararg val parts: Ambiance) : Ambiance(RectF(), 0) {
    override fun orienter(basX: Float, basY: Float) = parts.forEach { it.orienter(basX, basY) }
    override fun secouer(force: Float) = parts.forEach { it.secouer(force) }
    override fun regarder(x: Float, y: Float) = parts.forEach { it.regarder(x, y) }
    override fun avancer(dt: Float) = parts.forEach { it.avancer(dt) }
    override fun dessiner(c: Canvas, p: Paint) {
        for (a in parts) a.dessiner(c, p)
    }
}

/**
 * La faune d'un lieu, qui vit sur la carte ouverte quel que soit le jour où
 * elle a été gagnée. Les espèces viennent de la référence du propriétaire
 * (`horoscope-ia/lib/private/faune_guadeloupe_ref.md`, 2026-10-19) :
 *
 * - **la frégate superbe** plane au-dessus des lieux de mer, le jour ;
 * - **le colibri** butine les balisiers des lieux de forêt, le jour : c'est
 *   lui qui pollinise le balisier, et le dessin met les deux ensemble ;
 * - **les lucioles** les remplacent la nuit en forêt, lentes, leur lumière
 *   qui s'allume et s'éteint. Ce furent des molosses, des chauves-souris en
 *   zigzag, jusqu'à ce que le propriétaire y voie des cordes d'Halloween
 *   (2026-10-20) : ne pas les remettre.
 *
 * Les lieux de terre ouverte (Marie-Galante, Morne-à-l'Eau, la place de la
 * Victoire, les autres scènes d'antan) n'en ont pas : leur saison suffit.
 */
internal object Faune {
    private val MER = setOf(Lieu.GRANDE_ANSE, Lieu.LES_SAINTES, Lieu.POINTE_CHATEAUX,
        Lieu.DESIRADE, Lieu.BOUILLANTE, Lieu.ILET_MACOU, Lieu.GRANDE_VIGIE, Lieu.PORTE_ENFER,
        Lieu.PETITE_TERRE, Lieu.ILET_GOSIER, Lieu.GRAND_CUL_DE_SAC, Lieu.GUEULE_GRAND_GOUFFRE,
        Lieu.FORT_DELGRES, Lieu.MEMORIAL_ACTE, Lieu.DATCHA, Lieu.HYDRAVION,
        Lieu.MARCHE_TROIS_RIVIERES, Lieu.COURSE_CANOTS, Lieu.DEPART_PECHE)
    private val FORET = setOf(Lieu.MAMELLES, Lieu.SOUFRIERE, Lieu.CHUTES_CARBET, Lieu.SOFAIA,
        Lieu.RAVINE_CHAUDE, Lieu.ROCHES_GRAVEES, Lieu.FIGUIER_MAUDIT, Lieu.GRAND_ETANG,
        Lieu.BAINS_JAUNES, Lieu.CASCADE_ECREVISSES, Lieu.SAUT_LEZARDE, Lieu.TRAVERSEE,
        Lieu.GRIVELIERE, Lieu.MATOUBA)

    fun de(lieu: Lieu, zone: RectF, graine: Int, nuit: Boolean): Ambiance? = when {
        lieu in MER && !nuit -> Fregates(zone, graine)
        lieu in FORET && !nuit -> Colibri(zone, graine)
        lieu in FORET -> Lucioles(zone, graine)
        else -> null
    }
}

/**
 * L'eau chaude qui tombe des douches de Sofaïa : sur chaque filet peint
 * ([Paysages.DOUCHES]), depuis son pommeau sous le tuyau, des gouttes claires qui accélèrent en tombant, et à
 * leur pied des ronds qui s'élargissent et s'effacent sur l'eau sombre. Le
 * bassin est sur le plan de devant : l'eau glisse avec lui quand on penche.
 */
private class Douches(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val n = Paysages.DOUCHES.size
    private val periode = FloatArray(n) { 0.55f + hasard() * 0.25f }
    private val phase = FloatArray(n) { hasard() }
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[4] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[4] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        Paysages.DOUCHES.forEachIndexed { i, (x, bas) ->
            val haut = Paysages.doucheHaut(x)
            val chute = bas - haut
            // La perspective : les filets du fond sont plus courts, leurs gouttes plus fines.
            val k = chute / (Paysages.doucheBas(23f) - Paysages.doucheHaut(23f))
            // Trois gouttes par filet, également espacées dans le cycle.
            for (k in 0 until 3) {
                val t = ((temps / periode[i] + phase[i] + k / 3f) % 1f)
                val y = haut + chute * t * t
                val l = (0.6f + 1.6f * t) * k
                p.strokeWidth = 0.42f * k
                p.color = 0xE6FFFFFF.toInt()
                c.drawLine(x, (y - l).coerceAtLeast(haut), x, y, p)
            }
            // Deux ronds par filet, décalés d'un demi-cycle.
            for (k in 0 until 2) {
                val t = ((temps / (periode[i] * 1.6f) + phase[i] + k / 2f) % 1f)
                val r = (0.5f + 2.2f * t) * k
                p.strokeWidth = 0.22f * k
                p.color = (((1f - t) * 170f).toInt() shl 24) or 0xDDEEEA
                c.drawOval(x - r, bas + 0.5f - r * 0.32f, x + r, bas + 0.5f + r * 0.32f, p)
            }
        }
        p.style = Paint.Style.FILL
        c.restore()
    }
}

/**
 * L'eau de la chute du Carbet ([Paysages.CHUTE_CARBET]) ou du Saut de la
 * Lézarde ([Paysages.CHUTE_LEZARDE]) : des traînées
 * blanches qui dévalent le rideau peint en accélérant et s'écartent un peu
 * vers le pied, où l'écume bouillonne en bouffées qui gonflent et
 * s'effacent. La chute est sur le plan du milieu et glisse avec lui. Une
 * secousse fait bouillonner le pied plus fort et en jaillir une gerbe de
 * gouttes qui retombent dans le bassin.
 */
private class Cascade(zone: RectF, graine: Int, private val eau: FloatArray = Paysages.CHUTE_CARBET,
                      private val bassin: FloatArray? = null, private val rang: Int = Paysages.MILIEU,
                      /** De combien le pied de la chute est décalé de sa tête, pour une chute qui penche. */
                      private val penche: Float = 0f) : Ambiance(zone, graine) {
    /** Le bassin rond, s'il y en a un : les ronds qui partent du pied de la chute y restent. */
    private val ovale = bassin?.let { (g, h, d, b) -> Path().apply { addOval(RectF(g, h, d, b), Path.Direction.CW) } }
    // Calée comme le calque de son plan, qui déborde de la fenêtre pour pouvoir glisser :
    // sur le fond, avec le cadrage de la fenêtre seule, le filet de gauche du Saut de la
    // Lézarde tombait trois unités à côté du filet peint.
    private val mx = Paysages.marge(rang, largeur.toInt()).toFloat()
    private val my = Paysages.marge(rang, hauteur.toInt()).toFloat()
    private val cadre = Paysages.cadrage(largeur + 2f * mx, hauteur + 2f * my)
    private val n = 22
    private val voie = FloatArray(n) { hasard() - 0.5f }
    private val periode = FloatArray(n) { 0.7f + hasard() * 0.5f }
    private val phase = FloatArray(n) { hasard() }
    private val epaisseur = FloatArray(n) { 0.3f + hasard() * 0.35f }
    private val bouffees = 6
    private val decalage = FloatArray(bouffees) { hasard() - 0.5f }
    private val rythme = FloatArray(bouffees) { 0.9f + hasard() * 0.6f }
    private val gouttes = 14
    private val gx = FloatArray(gouttes)
    private val gy = FloatArray(gouttes)
    private val gvx = FloatArray(gouttes)
    private val gvy = FloatArray(gouttes)
    /** Depuis quand la gerbe est partie, ou -1 ; et sa force. */
    private var gerbe = -1f
    private var forceGerbe = 0f
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        val (x0, _, bas, w) = eau
        val x = x0 + penche
        gerbe = 0f
        forceGerbe = force
        for (k in 0 until gouttes) {
            gx[k] = x + (hasard() - 0.5f) * w
            gy[k] = bas - 0.5f
            gvx[k] = (hasard() - 0.5f) * (6f + 8f * force)
            gvy[k] = -(5f + hasard() * 7f * force)
        }
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (gerbe < 0f) return
        gerbe += dt
        if (gerbe > GERBE) { gerbe = -1f; return }
        for (k in 0 until gouttes) {
            gvy[k] += 22f * dt
            gx[k] += gvx[k] * dt
            gy[k] += gvy[k] * dt
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val (x, haut, bas, w) = eau
        val e = cadre[0]
        c.save()
        c.translate(zone.left - mx + cadre[1] + Paysages.GLISSEMENT[rang] * largeur * regardX,
            zone.top - my + cadre[2] + Paysages.GLISSEMENT[rang] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        val chute = bas - haut
        for (i in 0 until n) {
            val t = (temps / periode[i] + phase[i]) % 1f
            val v = t * t * 0.6f + t * 0.4f
            val y = haut + chute * v
            val l = 1.5f + 3.5f * v
            // Dans le rideau peint, qui va de 0,7 à 1,1 fois la largeur.
            val ecart = w * (0.7f + 0.4f * v)
            val fx = x + penche * v + voie[i] * ecart * 0.6f
            // Fondu à l'entrée (sous la brume) et au pied (dans l'écume).
            val alpha = (minOf(t / 0.15f, (1f - t) / 0.2f, 1f) * 220f).toInt().coerceIn(0, 255)
            // Sur un rideau blanc, une traînée blanche ne se voit pas : deux
            // sur trois sont d'un bleu d'eau, la troisième d'un blanc d'écume.
            p.strokeWidth = epaisseur[i]
            p.color = (alpha shl 24) or (if (i % 3 == 0) 0xFFFFFF else 0x7DB8B2)
            c.drawLine(fx, (y - l).coerceAtLeast(haut), fx, y, p)
        }
        if (ovale != null) {
            // Des ronds partent du pied de la chute et s'élargissent dans le bassin.
            c.save()
            c.clipPath(ovale)
            p.strokeWidth = 0.3f
            for (k in 0 until RONDS) {
                val t = (temps / 3.2f + k / RONDS.toFloat()) % 1f
                val rx = w * 0.5f + t * 30f
                p.color = (((1f - t) * 150f).toInt() shl 24) or 0xFFFFFF
                c.drawOval(x - rx, bas - rx * 0.28f, x + rx, bas + rx * 0.28f, p)
            }
            c.restore()
        }
        p.style = Paint.Style.FILL
        // Le pied bouillonne plus fort le temps de la gerbe.
        val bouillon = if (gerbe >= 0f) 1f + forceGerbe * 0.9f * exp(-gerbe * 1.4f) else 1f
        for (j in 0 until bouffees) {
            val t = (temps / rythme[j] + j / bouffees.toFloat()) % 1f
            // Plafonnée : sous un rideau large, des bouffées à sa mesure faisaient des boules.
            val r = minOf(w, 6f) * (0.25f + 0.4f * t) * bouillon
            p.color = (((1f - t) * 200f).toInt() shl 24) or 0xFFFFFF
            c.drawCircle(x + penche + decalage[j] * w * 1.1f, bas - 0.4f - t * 1.6f * bouillon, r, p)
        }
        if (gerbe >= 0f) {
            val a = ((1f - gerbe / GERBE) * 230f).toInt().coerceIn(0, 255)
            for (k in 0 until gouttes) {
                // Une goutte retombée dans le bassin n'est plus qu'un rond qui s'efface.
                if (gy[k] > bas + 2f) continue
                p.color = (a shl 24) or (if (k % 3 == 0) 0xBFE4E0 else 0xFFFFFF)
                c.drawCircle(gx[k], gy[k], 0.35f + (k % 3) * 0.12f, p)
            }
        }
        c.restore()
    }

    private companion object {
        /** Combien de temps vit la gerbe d'une secousse, en secondes. */
        const val GERBE = 1.8f
        /** Combien de ronds à la fois dans un bassin rond. */
        const val RONDS = 3
    }
}

/**
 * La vapeur du bassin de Ravine Chaude ([Paysages.VAPEURS_RAVINE]), ou plus
 * légère celle des Bains Jaunes ([Paysages.VAPEURS_BAINS]) : par-dessus
 * chaque fumée peinte, des bouffées pâles montent lentement en grossissant,
 * ondulent un peu et s'effacent ; et au ras de l'eau, des nappes glissent
 * d'un bord à l'autre du bassin. Les nappes comptent le plus : le dessin du
 * mot, devant, cache presque toujours le haut des fumées, jamais l'eau sous
 * lui. Doux exprès : une eau tiède qui fume, pas une marmite.
 */
private class Vapeurs(
    zone: RectF, graine: Int,
    private val sources: Array<FloatArray> = Paysages.VAPEURS_RAVINE,
    private val plan: Int = 4,
    private val nappe: FloatArray? = floatArrayOf(30f, 36f, 57.2f, 4f),
    private val force: Float = 1f,
    private val taille: Float = 1f
) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val parSource = 5
    private val periode = FloatArray(sources.size * parSource) { 3.2f + hasard() * 1.6f }
    private val onde = FloatArray(periode.size) { hasard() * 6.28f }
    private val nappes = 6
    private val vitesse = FloatArray(nappes) { (0.9f + hasard() * 0.9f) * (if (hasard() < 0.5f) -1f else 1f) }
    private val depart = FloatArray(nappes) { hasard() }
    private val ligne = FloatArray(nappes) { hasard() }
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[plan] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[plan] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        sources.forEachIndexed { s, (x, pied, haut, w, derive) ->
            for (k in 0 until parSource) {
                val i = s * parSource + k
                val t = (temps / periode[i] + k / parSource.toFloat()) % 1f
                val y = pied - (pied - haut) * 1.3f * t
                val bx = x + derive * t * t + sin(temps * 1.1f + onde[i]) * 1.1f * t
                val r = w * (0.5f + 1.3f * t) * taille
                p.color = ((sin(PI.toFloat() * t) * 150f * force).toInt() shl 24) or 0xFFFFFF
                c.drawCircle(bx, y, r, p)
            }
        }
        // Les nappes, au ras de l'eau du bassin ([nappe] : x, largeur, y, hauteur).
        if (nappe != null) for (k in 0 until nappes) {
            val u = ((depart[k] + temps * vitesse[k] / 40f) % 1f + 1f) % 1f
            val nx = nappe[0] + nappe[1] * u
            val ny = nappe[2] + ligne[k] * nappe[3] - sin(PI.toFloat() * u) * 1.2f
            val alpha = (sin(PI.toFloat() * u) * 130f * force).toInt()
            p.color = (alpha shl 24) or 0xFFFFFF
            val rx = 4f + 2.5f * ligne[k]
            c.drawOval(nx - rx, ny - 0.9f, nx + rx, ny + 0.9f, p)
        }
        c.restore()
    }
}

/**
 * La mer de la Pointe des Châteaux : l'écume qui jaillit par à-coups le long
 * du rivage ([Paysages.RIVAGE_CHATEAUX], plan du milieu), les embruns
 * arrachés à la crête de la grosse vague ([Paysages.VAGUE_CHATEAUX], plan
 * de devant), et des lignes d'écume qui roulent du bas vers le rivage en
 * rapetissant avec la distance.
 */
private class Vagues(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val jets = floatArrayOf(6f, 18f, 31f, 38f, 45f, 52f, 64f, 78f, 90f)
    private val rythmeJet = FloatArray(jets.size) { 2.2f + hasard() * 1.4f }
    private val phaseJet = FloatArray(jets.size) { hasard() }
    private val nEmbruns = 12
    private val placeEmbrun = FloatArray(nEmbruns) { hasard() }
    private val rythmeEmbrun = FloatArray(nEmbruns) { 1.1f + hasard() * 0.9f }
    private val nRouleaux = 8
    private val xRouleau = FloatArray(nRouleaux) { 4f + hasard() * 92f }
    private val rythmeRouleau = FloatArray(nRouleaux) { 6f + hasard() * 4f }
    private val phaseRouleau = FloatArray(nRouleaux) { hasard() }
    private val longueur = FloatArray(nRouleaux) { 2.5f + hasard() * 3f }
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
    }

    private fun blanc(t: Float, force: Float) = ((t.coerceIn(0f, 1f) * force).toInt() shl 24) or 0xFFFFFF

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        p.style = Paint.Style.FILL
        // Le plan du milieu : le rivage.
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[3] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[3] * hauteur * regardY)
        c.scale(e, e)
        val rive = Paysages.RIVAGE_CHATEAUX
        jets.forEachIndexed { i, x ->
            val t = (temps / rythmeJet[i] + phaseJet[i]) % 1f
            // La mer frappe plus fort sous la pointe, comme sur la photo.
            val h = if (x in 30f..56f) 4.5f else 2.2f
            for (j in 0 until 4) {
                p.color = blanc(1f - t, 210f)
                c.drawCircle(x + (j - 1.5f) * 1.3f * t, rive - sin(PI.toFloat() * t) * h * (1f - abs(j - 1.5f) * 0.25f),
                    0.6f + 1.4f * t, p)
            }
        }
        c.restore()
        // Le plan de devant : la grosse vague et les rouleaux.
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[4] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[4] * hauteur * regardY)
        c.scale(e, e)
        val (c0, cy0, c1, cy1) = Paysages.VAGUE_CHATEAUX
        for (k in 0 until nEmbruns) {
            val t = (temps / rythmeEmbrun[k] + k / nEmbruns.toFloat()) % 1f
            val u = placeEmbrun[k]
            val x0 = c0 + (c1 - c0) * u; val y0 = cy0 + (cy1 - cy0) * u
            // Le vent rabat les embruns en arrière de la vague qui déferle vers la gauche.
            p.color = blanc(1f - t, 230f)
            c.drawCircle(x0 + 3.5f * t, y0 - sin(PI.toFloat() * t * 0.85f) * 3f, 0.35f + 0.7f * t, p)
        }
        for (k in 0 until nRouleaux) {
            val t = (temps / rythmeRouleau[k] + phaseRouleau[k]) % 1f
            val y = 61f - 18f * t
            val loin = 0.45f + 0.55f * (y - 41f) / 20f
            val rx = longueur[k] * loin
            p.color = blanc(sin(PI.toFloat() * t), 160f)
            c.drawOval(xRouleau[k] - rx, y - 0.3f * loin, xRouleau[k] + rx, y + 0.3f * loin, p)
        }
        c.restore()
    }
}

/**
 * Le ressac de la Désirade : des lignes d'écume qui naissent au large
 * ([Paysages.RESSAC_DESIRADE], plan du loin), roulent vers le rivage en
 * s'allongeant et s'effacent ; et des gerbes qui jaillissent par à-coups au
 * pied du morne ([Paysages.GERBES_DESIRADE], plan du milieu). Doux exprès :
 * vu de loin, le ressac respire, il ne gronde pas.
 *
 * Le soir et la nuit ([phare]), le faisceau du phare tourne depuis la
 * lanterne ([Paysages.PHARE_DESIRADE]). Vu de côté, il s'allonge vers la
 * gauche puis rapetisse, éclate en lueur quand il passe face à nous, et
 * repart plus pâle, de dos. Il balaie le ciel au-dessus du dessin du mot.
 *
 * Une secousse est un coup de mer : une gerbe haute jaillit de chaque point
 * d'écume au pied du morne, de proche en proche, et retombe.
 */
private class Ressac(zone: RectF, graine: Int, private val phare: Boolean) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val nLignes = 7
    private val xLigne = FloatArray(nLignes) { hasard() }
    private val rythmeLigne = FloatArray(nLignes) { 5f + hasard() * 3f }
    private val phaseLigne = FloatArray(nLignes) { hasard() }
    private val longueur = FloatArray(nLignes) { 3f + hasard() * 4f }
    private val rythmeGerbe = FloatArray(Paysages.GERBES_DESIRADE.size) { 2.6f + hasard() * 1.6f }
    private val phaseGerbe = FloatArray(Paysages.GERBES_DESIRADE.size) { hasard() }
    private var temps = 0f
    /** Depuis quand la mer a donné son coup, ou -1 ; et sa force. */
    private var coup = -1f
    private var forceCoup = 0f

    override fun secouer(force: Float) {
        if (coup in 0f..0.8f) return
        coup = 0f
        forceCoup = force
    }
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (coup >= 0f) { coup += dt; if (coup > 2.5f) coup = -1f }
    }

    private fun blanc(t: Float, force: Float) = ((t.coerceIn(0f, 1f) * force).toInt() shl 24) or 0xFFFFFF

    private fun suivre(c: Canvas, plan: Int) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[plan] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[plan] * hauteur * regardY)
        c.scale(e, e)
    }

    override fun dessiner(c: Canvas, p: Paint) {
        p.style = Paint.Style.FILL
        val (x0, x1, large, rivage) = Paysages.RESSAC_DESIRADE
        suivre(c, 2)
        for (k in 0 until nLignes) {
            val t = (temps / rythmeLigne[k] + phaseLigne[k]) % 1f
            val y = large + 2f + (rivage - large - 2.6f) * t
            val pres = 0.5f + 0.5f * t
            val x = x0 + 4f + (x1 - x0 - 12f) * xLigne[k]
            val rx = longueur[k] * pres * (1f + 0.6f * t)
            p.color = blanc(sin(PI.toFloat() * t), 190f)
            c.drawOval(x - rx, y - 0.32f * pres, x + rx, y + 0.32f * pres, p)
        }
        c.restore()
        suivre(c, 3)
        Paysages.GERBES_DESIRADE.forEachIndexed { i, (x, y) ->
            val t = (temps / rythmeGerbe[i] + phaseGerbe[i]) % 1f
            for (j in 0 until 4) {
                p.color = blanc(1f - t, 200f)
                c.drawCircle(x + (j - 1.5f) * 1.1f * t, y - sin(PI.toFloat() * t) * 2.4f * (1f - abs(j - 1.5f) * 0.25f),
                    0.5f + 1.1f * t, p)
            }
            // Le coup de mer, de gauche à droite le long du pied du morne.
            val u = (coup - i * 0.12f) / GERBE_HAUTE
            if (coup >= 0f && u in 0f..1f) {
                val haut = (4f + 4f * forceCoup) * sin(PI.toFloat() * u)
                for (j in 0 until 7) {
                    val ouvert = (j - 3f) / 3f
                    p.color = blanc(1f - u * u, 230f)
                    c.drawCircle(x + ouvert * 2.6f * u, y - haut * (1f - ouvert * ouvert * 0.45f), 0.6f + 1.2f * u, p)
                }
            }
        }
        if (phare) faisceau(c, p)
        c.restore()
    }

    private val cone = Path()

    private fun faisceau(c: Canvas, p: Paint) {
        val (lx, ly) = Paysages.PHARE_DESIRADE
        faisceauDePhare(c, p, cone, lx, ly, temps)
    }

    private companion object {
        /** Le temps qu'une gerbe du coup de mer met à monter et retomber, en secondes. */
        const val GERBE_HAUTE = 1.3f
    }
}

/** Un tour du faisceau d'un phare, en secondes. */
private const val TOUR_PHARE = 9f

/**
 * Le faisceau d'un phare dont la lanterne est en ([lx], [ly]), [temps] secondes
 * après le début : il tourne, s'allonge vers un côté puis rapetisse, éclate en
 * lueur quand il passe face à nous et repart plus pâle, de dos.
 */
private fun faisceauDePhare(c: Canvas, p: Paint, cone: Path, lx: Float, ly: Float, temps: Float) {
    val a = 2f * PI.toFloat() * (temps / TOUR_PHARE % 1f)
    val face = sin(a).coerceAtLeast(0f)
    val longueur = 92f * abs(cos(a))
    val force = 0.3f + 0.7f * face
    if (longueur > 1.5f) {
        val sens = if (cos(a) < 0f) -1f else 1f
        val bout = lx + sens * longueur
        val demi = 0.7f + 0.055f * longueur
        cone.rewind()
        cone.moveTo(lx, ly - 0.7f)
        cone.lineTo(bout, ly - demi)
        cone.lineTo(bout, ly + demi)
        cone.lineTo(lx, ly + 0.7f)
        cone.close()
        p.color = 0xFFFFFFFF.toInt()
        p.shader = LinearGradient(lx, ly, bout, ly, ((force * 150f).toInt() shl 24) or 0xFFF2C4, 0x00FFF2C4,
            Shader.TileMode.CLAMP)
        c.drawPath(cone, p)
        p.shader = null
    }
    // L'éclat, quand le faisceau passe face à nous.
    val eclat = face * face * face * face
    p.color = ((40f + eclat * 170f).toInt() shl 24) or 0xFFF2C4
    c.drawCircle(lx, ly, 1.6f + eclat * 3.4f, p)
}

/**
 * Un phare allumé le soir et la nuit, sa lanterne en [lanterne] (x, y) sur le
 * plan de rang [rang] : son faisceau tourne au-dessus du paysage. Celui de
 * Terre-de-Bas à Petite-Terre, celui de l'Îlet du Gosier.
 */
private class Phare(zone: RectF, graine: Int, private val lanterne: FloatArray, private val rang: Int) : Ambiance(zone, graine) {
    // Calé comme le calque du plan, qui déborde de la fenêtre (voir `Cascade`).
    private val mx = Paysages.marge(rang, largeur.toInt()).toFloat()
    private val my = Paysages.marge(rang, hauteur.toInt()).toFloat()
    private val cadre = Paysages.cadrage(largeur + 2f * mx, hauteur + 2f * my)
    private val cone = Path()
    private var temps = hasard() * TOUR_PHARE
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) { temps += dt }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left - mx + cadre[1] + Paysages.GLISSEMENT[rang] * largeur * regardX,
            zone.top - my + cadre[2] + Paysages.GLISSEMENT[rang] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        faisceauDePhare(c, p, cone, lanterne[0], lanterne[1], temps)
        c.restore()
    }
}

/**
 * La houle qui se brise au loin sur le récif de Petite-Terre
 * ([Paysages.RECIF_PETITE_TERRE], plan du milieu) : au repos, des traits
 * d'écume naissent et s'effacent le long du récif ; à la secousse, un
 * rouleau blanc court d'un bout à l'autre, se gonfle et retombe.
 */
private class Brisants(zone: RectF, graine: Int, nuit: Boolean) : Ambiance(zone, graine) {
    private val rang = Paysages.MILIEU
    // Calés comme le calque du plan, qui déborde de la fenêtre (voir `Cascade`).
    private val mx = Paysages.marge(rang, largeur.toInt()).toFloat()
    private val my = Paysages.marge(rang, hauteur.toInt()).toFloat()
    private val cadre = Paysages.cadrage(largeur + 2f * mx, hauteur + 2f * my)
    private val n = 7
    private val xTrait = FloatArray(n) { hasard() }
    private val rythme = FloatArray(n) { 2.6f + hasard() * 2f }
    private val phase = FloatArray(n) { hasard() }
    private val teinte = if (nuit) 0x9FB3D8 else 0xFFFFFF
    private var temps = 0f
    /** Depuis quand le rouleau est parti, ou -1 ; et sa force. */
    private var coup = -1f
    private var forceCoup = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        if (coup in 0f..0.8f) return
        coup = 0f
        forceCoup = force
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (coup >= 0f) { coup += dt; if (coup > COURSE + RETOMBE) coup = -1f }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left - mx + cadre[1] + Paysages.GLISSEMENT[rang] * largeur * regardX,
            zone.top - my + cadre[2] + Paysages.GLISSEMENT[rang] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        val (x0, x1, y) = Paysages.RECIF_PETITE_TERRE
        // Au repos, des traits d'écume qui naissent, s'allongent et s'effacent.
        for (k in 0 until n) {
            val t = (temps / rythme[k] + phase[k]) % 1f
            val x = x0 + 3f + (x1 - x0 - 6f) * xTrait[k]
            val rx = 1.2f + 2.2f * t
            p.color = ((sin(PI.toFloat() * t) * 200f).toInt() shl 24) or teinte
            c.drawOval(x - rx, y - 0.3f, x + rx, y + 0.3f, p)
        }
        // À la secousse, le rouleau court le long du récif et retombe derrière lui.
        if (coup >= 0f) {
            val front = x0 + (x1 - x0) * (coup / COURSE).coerceAtMost(1f)
            val haut = 0.8f + 1f * forceCoup
            var x = x0
            while (x <= front) {
                // Depuis combien de temps l'écume s'est levée à cet endroit.
                val age = coup - (x - x0) / (x1 - x0) * COURSE
                val u = (age / RETOMBE).coerceIn(0f, 1f)
                val h = haut * sin(PI.toFloat() * (0.15f + 0.85f * u)) * (1f - u * 0.5f)
                p.color = (((1f - u) * 230f).toInt() shl 24) or teinte
                val r = 0.5f + 0.5f * h
                c.drawOval(x - r * 1.6f, y - h - r * 0.5f, x + r * 1.6f, y + r * 0.4f, p)
                x += 1.4f
            }
        }
        c.restore()
    }

    private companion object {
        /** Le temps que le rouleau met à courir le long du récif, puis à retomber là où il est passé, en secondes. */
        const val COURSE = 1.4f
        const val RETOMBE = 1.6f
    }
}

/**
 * La mer au fond du trou de Gueule Grand Gouffre (plan du milieu). Au repos,
 * la houle entre par la porte ([Paysages.PORTE_GOUFFRE]) : des lignes
 * d'écume en sortent, s'élargissent dans le bassin et s'effacent. À la
 * secousse, la mer s'engouffre par la porte : une nappe d'écume bouillonnante
 * s'étale de la porte à tout le bassin, une gerbe jaillit hors du trou,
 * puis l'écume reflue et se dissout.
 */
private class Gouffre(zone: RectF, graine: Int, nuit: Boolean) : Ambiance(zone, graine) {
    private val rang = Paysages.MILIEU
    // Calée comme le calque du plan, qui déborde de la fenêtre (voir `Cascade`).
    private val mx = Paysages.marge(rang, largeur.toInt()).toFloat()
    private val my = Paysages.marge(rang, hauteur.toInt()).toFloat()
    private val cadre = Paysages.cadrage(largeur + 2f * mx, hauteur + 2f * my)
    private val teinte = if (nuit) 0x9FB3D8 else 0xFFFFFF
    private val bassin = Paysages.bassinGouffre()
    private val nLignes = 4
    /** L'écume qui bouillonne : direction, distance (de 0 à 1) et taille de chaque boule, tirées une fois. */
    private val bulles = FloatArray(3 * 54) { hasard() }
    private val rythme = FloatArray(nLignes) { 3f + hasard() * 1.2f }
    private val phase = FloatArray(nLignes) { hasard() }
    private var temps = 0f
    /** Depuis quand la mer s'est engouffrée, ou -1 ; et sa force. */
    private var coup = -1f
    private var forceCoup = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        if (coup in 0f..1.2f) return
        coup = 0f
        forceCoup = force
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (coup >= 0f) { coup += dt; if (coup > MONTE + GERBE + REFLUE) coup = -1f }
    }

    private fun blanc(o: Float) = ((o.coerceIn(0f, 1f) * 255f).toInt() shl 24) or teinte

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left - mx + cadre[1] + Paysages.GLISSEMENT[rang] * largeur * regardX,
            zone.top - my + cadre[2] + Paysages.GLISSEMENT[rang] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        p.shader = null
        val (px, py) = Paysages.PORTE_GOUFFRE
        c.save()
        c.clipPath(bassin)
        // La houle qui entre par la porte et s'élargit dans le bassin.
        for (k in 0 until nLignes) {
            val t = (temps / rythme[k] + phase[k]) % 1f
            val y = py + 0.6f + 10f * t
            val l = 4f + 10f * t
            p.color = blanc(sin(PI.toFloat() * t) * 0.7f)
            c.drawOval(px - l, y - 0.3f, px + l, y + 0.3f, p)
        }
        // La mer qui s'engouffre : l'écume s'étale de la porte à tout le bassin, puis reflue.
        if (coup >= 0f) {
            val etendue = (coup / MONTE).coerceAtMost(1f).let { 1f - (1f - it) * (1f - it) }
            val o = when {
                coup < MONTE + GERBE -> 1f
                else -> 1f - (coup - MONTE - GERBE) / REFLUE
            }
            for (k in 0 until bulles.size / 3) {
                val a = PI.toFloat() * (0.05f + 0.9f * bulles[3 * k])
                val d = bulles[3 * k + 1] * etendue
                val bx = px + cos(a) * d * 24f
                val by = py + sin(a) * d * 12f
                val v = sin(k * 1.7f + coup * 5f)
                p.color = blanc(o * (0.3f + 0.4f * bulles[3 * k + 2]) * (1f - d * 0.4f))
                // Aplaties : vues d'en haut, rondes elles se lisaient comme des billes.
                val r = 0.5f + 1.1f * bulles[3 * k + 2]
                c.drawOval(bx - r, by + 0.3f * v - r * 0.55f, bx + r, by + 0.3f * v + r * 0.55f, p)
            }
        }
        c.restore()
        // La gerbe qui jaillit hors du trou.
        if (coup >= MONTE * 0.7f) {
            val u = (coup - MONTE * 0.7f) / GERBE
            for (j in 0 until 5)
                Paysages.gerbe(c, p, px + (j - 2f) * 3f, py + 6f, (14f + 8f * forceCoup) * (1f - abs(j - 2f) * 0.18f),
                    8f, u - abs(j - 2f) * 0.07f, teinte, j)
        }
        c.restore()
    }

    private companion object {
        /** Le temps que l'écume met à envahir le bassin, que la gerbe dure, que l'écume met à refluer, en secondes. */
        const val MONTE = 0.6f
        const val GERBE = 1.6f
        const val REFLUE = 1.8f
    }
}

/**
 * La mer qui se brise au pied de l'aiguille et du cap de la Grande Vigie
 * ([Paysages.RESSAC_VIGIE], plan du milieu), ou de la falaise dans la passe
 * de la Porte d'Enfer ([Paysages.RESSAC_PORTE_ENFER]) : au repos, de petites
 * bouffées d'écume ; à la secousse, la houle donne un coup et de hautes
 * gerbes montent l'une après l'autre, de gauche à droite.
 */
private class Embruns(zone: RectF, graine: Int, nuit: Boolean,
                      private val points: Array<FloatArray> = Paysages.RESSAC_VIGIE) : Ambiance(zone, graine) {
    private val rang = Paysages.MILIEU
    // Calées comme le calque du plan, qui déborde de la fenêtre (voir `Cascade`).
    private val mx = Paysages.marge(rang, largeur.toInt()).toFloat()
    private val my = Paysages.marge(rang, hauteur.toInt()).toFloat()
    private val cadre = Paysages.cadrage(largeur + 2f * mx, hauteur + 2f * my)
    private val n = points.size
    private val rythme = FloatArray(n) { 2.4f + hasard() * 1.8f }
    private val phase = FloatArray(n) { hasard() }
    private val teinte = if (nuit) 0x9FB3D8 else 0xFFFFFF
    private var temps = 0f
    /** Depuis quand la houle a donné son coup, ou -1 ; et sa force. */
    private var coup = -1f
    private var forceCoup = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        if (coup in 0f..0.8f) return
        coup = 0f
        forceCoup = force
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (coup >= 0f) { coup += dt; if (coup > n * DECALAGE + GERBE_HAUTE) coup = -1f }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left - mx + cadre[1] + Paysages.GLISSEMENT[rang] * largeur * regardX,
            zone.top - my + cadre[2] + Paysages.GLISSEMENT[rang] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        points.forEachIndexed { i, (x, y, s) ->
            val u = (coup - i * DECALAGE) / GERBE_HAUTE
            if (coup >= 0f && u in 0f..1f) {
                Paysages.gerbe(c, p, x, y, (5f + 5f * forceCoup) * s, 4.4f * s, u, teinte, i)
            } else {
                // Au repos, la houle se brise doucement.
                val t = (temps / rythme[i] + phase[i]) % 1f
                Paysages.gerbe(c, p, x, y, 2f * s, 3f * s, t, teinte, i, force = 0.8f)
            }
        }
        c.restore()
    }

    private companion object {
        /** Le temps qu'une gerbe met à monter et retomber, en secondes. */
        const val GERBE_HAUTE = 1.5f
        /** Le retard d'une gerbe sur sa voisine de gauche, en secondes. */
        const val DECALAGE = 0.14f
    }
}

/**
 * Le bord d'un lagon sur sa plage ([bord], plan de devant ; la Porte d'Enfer
 * par défaut) : au repos, l'eau clapote d'un rien et son liseré d'écume
 * respire ; à la secousse, une vague monte sur le sable, s'étale, puis se
 * retire en laissant une ligne d'écume qui s'efface. À gauche de [debut] il
 * n'y a pas de plage, et la vague s'y amincit jusqu'à rien.
 */
private class Lame(zone: RectF, graine: Int, nuit: Boolean,
                   private val bord: (Float) -> Float = Paysages::bordPlagePorteEnfer,
                   private val debut: Float = -4f) : Ambiance(zone, graine) {
    private val rang = Paysages.DEVANT
    // Calée comme le calque du plan, qui déborde de la fenêtre (voir `Cascade`).
    private val mx = Paysages.marge(rang, largeur.toInt()).toFloat()
    private val my = Paysages.marge(rang, hauteur.toInt()).toFloat()
    private val cadre = Paysages.cadrage(largeur + 2f * mx, hauteur + 2f * my)
    private val eau = if (nuit) 0x4A6A8A else 0x8ED0D0
    private val ecume = if (nuit) 0x9FB3D8 else 0xFFFFFF
    private val phase = hasard() * 6f
    private val nappe = Path()
    private var temps = 0f
    /** Depuis quand la vague est partie, ou -1 ; et sa force. */
    private var vague = -1f
    private var forceVague = 0f
    /** Jusqu'où la dernière vague est montée, pour la ligne d'écume qu'elle laisse. */
    private var laisse = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        if (vague in 0f..1f) return
        vague = 0f
        forceVague = force
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (vague >= 0f) { vague += dt; if (vague > MONTE + RETIRE + EFFACE) vague = -1f }
    }

    /** Jusqu'où l'eau monte sur le sable à cet instant, en unités sous le bord. */
    private fun portee(): Float {
        val repos = 0.35f + 0.25f * sin(temps * 1.3f + phase)
        if (vague < 0f) return repos
        val haut = 2.4f + 2.4f * forceVague
        laisse = haut
        val v = vague
        return when {
            v < MONTE -> repos + haut * sin(PI.toFloat() / 2f * v / MONTE)
            v < MONTE + RETIRE -> repos + haut * (1f - (v - MONTE) / RETIRE).let { it * it }
            else -> repos
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left - mx + cadre[1] + Paysages.GLISSEMENT[rang] * largeur * regardX,
            zone.top - my + cadre[2] + Paysages.GLISSEMENT[rang] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        p.shader = null
        val r = portee()
        // La nappe : du bord de l'eau jusqu'à sa lèvre, qui ondule.
        nappe.rewind()
        var x = debut
        nappe.moveTo(x, bord(x) - 0.2f)
        while (x <= 104f) { nappe.lineTo(x, bord(x) - 0.2f); x += 4f }
        x = 104f
        while (x >= debut) { nappe.lineTo(x, levre(x, r)); x -= 2f }
        nappe.close()
        p.color = (150 shl 24) or eau
        c.drawPath(nappe, p)
        // Sa lèvre d'écume.
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 0.6f
        p.color = (200 shl 24) or ecume
        nappe.rewind()
        x = debut
        nappe.moveTo(x, levre(x, r))
        while (x <= 104f) { x += 2f; nappe.lineTo(x, levre(x, r)) }
        c.drawPath(nappe, p)
        // La ligne d'écume que la vague laisse en se retirant, et qui s'efface.
        val apres = vague - MONTE
        if (vague >= 0f && apres > 0f) {
            val o = (1f - apres / (RETIRE + EFFACE)).coerceIn(0f, 1f)
            p.strokeWidth = 0.3f
            p.color = ((o * 170f).toInt() shl 24) or ecume
            nappe.rewind()
            x = debut
            nappe.moveTo(x, levre(x, 0.35f + laisse))
            while (x <= 104f) { x += 2f; nappe.lineTo(x, levre(x, 0.35f + laisse)) }
            c.drawPath(nappe, p)
        }
        p.style = Paint.Style.FILL
        c.restore()
    }

    private fun levre(x: Float, r: Float) =
        bord(x) + r * ((x - debut) / AMINCI).coerceIn(0f, 1f) * (1f + 0.18f * sin(x * 0.35f + phase) + 0.1f * sin(x * 0.9f))

    private companion object {
        /** Le temps que la vague met à monter, à se retirer, puis que sa laisse s'efface, en secondes. */
        const val MONTE = 0.9f
        const val RETIRE = 1.6f
        const val EFFACE = 2f
        /** La largeur sur laquelle la vague s'amincit à gauche de la plage, en unités. */
        const val AMINCI = 10f
    }
}

/**
 * L'eau calme de l'anse de Bouillante ([Paysages.REFLETS_BOUILLANTE], plan du
 * milieu), ou celle de la mangrove de l'Îlet Macou ([Paysages.EAU_MACOU],
 * avec moins d'éclats) ou celle de la baie du Mémorial ACTe ([Paysages.EAU_ACTE],
 * plan de devant) : des éclats de soleil qui s'allument et s'éteignent, plus serrés
 * du côté du soleil, à gauche, comme sur la photo ; et de longues rides qui
 * glissent lentement. La nuit, les éclats sont rares et pâles.
 */
private class Reflets(
    zone: RectF, graine: Int, nuit: Boolean,
    private val eau: FloatArray = Paysages.REFLETS_BOUILLANTE, eclatsDuJour: Int = 34, private val plan: Int = 3,
    private val rive: ((Float) -> Float)? = null,
    private val devant: ((Float) -> Float)? = null
) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val nEclats = if (nuit) eclatsDuJour / 3 else eclatsDuJour
    private val force = if (nuit) 110f else 230f
    private val xEclat = FloatArray(nEclats) { val u = hasard(); u * u }
    private val yEclat = FloatArray(nEclats) { hasard() }
    private val rythme = FloatArray(nEclats) { 1.2f + hasard() * 1.8f }
    private val phase = FloatArray(nEclats) { hasard() }
    private val nRides = 6
    private val yRide = FloatArray(nRides) { hasard() }
    private val vitesse = FloatArray(nRides) { 1.2f + hasard() * 1.2f }
    private val depart = FloatArray(nRides) { hasard() }
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    /** Le bord gauche de l'eau à la hauteur [y] : [x0], ou plus à droite là où une plage avance ([rive]). */
    private fun gauche(x0: Float, y: Float) = rive?.let { maxOf(x0, it(y)) } ?: x0

    /** Le bord droit de l'eau visible à la hauteur [y] : [x1], ou moins là où un premier plan la cache ([devant]). */
    private fun droite(x1: Float, y: Float) = devant?.let { minOf(x1, it(y)) } ?: x1

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        val (x0, x1, y0, y1) = eau
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[plan] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[plan] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        for (k in 0 until nRides) {
            val u = ((depart[k] + temps * vitesse[k] / 60f) % 1f + 1f) % 1f
            val y = y0 + 1f + (y1 - y0 - 2f) * yRide[k]
            val pres = (y - y0) / (y1 - y0)
            val g = gauche(x0, y)
            val d = droite(x1, y)
            val x = g + (d - g + 10f) * u - 5f
            val rx = 4f + 5f * pres
            p.color = ((sin(PI.toFloat() * u) * 70f).toInt() shl 24) or 0xFFFFFF
            // Une ride ne monte jamais sur le sable ni devant un feuillage : coupée aux deux bords.
            if (x + rx > g && x - rx < d)
                c.drawOval(maxOf(x - rx, g), y - 0.18f - 0.12f * pres, minOf(x + rx, d), y + 0.18f + 0.12f * pres, p)
        }
        for (k in 0 until nEclats) {
            val t = (temps / rythme[k] + phase[k]) % 1f
            val vif = sin(PI.toFloat() * t).let { it * it }
            val y = y0 + (y1 - y0) * yEclat[k]
            val pres = (y - y0) / (y1 - y0)
            val g = gauche(x0, y)
            val d = droite(x1, y)
            if (d - g < 0.5f) continue
            val x = g + (d - g) * xEclat[k]
            val rx = (0.5f + 0.9f * pres) * (0.6f + 0.4f * vif)
            p.color = ((vif * force).toInt() shl 24) or 0xFFFFFF
            c.drawOval(x - rx, y - 0.2f - 0.1f * pres, x + rx, y + 0.2f + 0.1f * pres, p)
        }
        c.restore()
    }
}

/**
 * Les vagues de Grande Anse, sur le plan du milieu : toutes les six à huit
 * secondes, une lame monte vite sur le sable ([Paysages.rivageGrandeAnse]),
 * en nappe claire bordée d'écume, puis redescend lentement en s'effaçant, un
 * peu plus tard au loin qu'au bord. Chaque lame monte plus ou moins haut. La
 * frange peinte par le dessin reste là, au repos, entre deux lames.
 */
private class Ecume(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val periode = 6.5f + hasard() * 1.5f
    // Le rivage n'est animé que là où les raisiniers de droite ne le cachent pas.
    private val ys = generateSequence(35.5f) { it + 0.9f + 1.4f * (it - 34f) / 32f }
        .takeWhile { Paysages.rivageGrandeAnse(it) < Paysages.FEUILLAGE_GRANDE_ANSE[1] - 1f }.toList().toFloatArray()
    private val ecart = FloatArray(ys.size) { (hasard() - 0.5f) * 1.2f }
    private val haut = FloatArray(ys.size)
    private val nappe = Path()
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
    }

    /** Où la lame en est, de 0 (au repos) à 1 (au plus haut), au moment [u] de son cycle. */
    private fun montee(u: Float): Float =
        if (u < 0.28f) sin(PI.toFloat() / 2f * u / 0.28f)
        else cos(PI.toFloat() / 2f * (u - 0.28f) / 0.72f).let { it * it }

    /** Le bord du sable mouillé, là où la mer au repos s'arrête. */
    private fun mouille(y: Float) = Paysages.rivageGrandeAnse(y) + 1.2f + 1.5f * (y - 34f) / 32f

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left + cadre[1] + Paysages.GLISSEMENT[3] * largeur * regardX,
            zone.top + cadre[2] + Paysages.GLISSEMENT[3] * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        val cycle = temps / periode
        var force = 0f
        for (i in ys.indices) {
            val y = ys[i]
            val pres = (y - 34f) / 32f
            // Au loin, la lame arrive un peu après.
            val phase = cycle - 0.1f * (1f - pres)
            val lame = kotlin.math.floor(phase).toInt()
            val ampleur = 0.65f + 0.35f * abs(sin(lame * 12.9898f) * 43758.547f % 1f)
            val m = montee(phase - lame)
            haut[i] = mouille(y) - m * ampleur * (1.5f + 4.5f * pres)
            if (i == ys.size / 2) force = m
        }
        // La nappe d'eau claire sur le sable, entre le bord mouillé et la lame.
        nappe.rewind()
        nappe.moveTo(mouille(ys[0]) + 1f, ys[0])
        for (i in ys.indices) nappe.lineTo(haut[i], ys[i])
        for (i in ys.indices.reversed()) nappe.lineTo(mouille(ys[i]) + 1f, ys[i])
        nappe.close()
        p.color = ((force * 90f).toInt() shl 24) or 0xD8F4F0
        c.drawPath(nappe, p)
        // L'écume au front de la lame : les mêmes traits que la frange peinte.
        for (i in ys.indices) {
            val y = ys[i]
            val pres = (y - 34f) / 32f
            val recul = mouille(y) - haut[i]
            if (recul < 0.3f) continue
            val l = 2f + 5f * pres
            val ep = 0.25f + 0.5f * pres
            val x = haut[i] + 0.4f + ecart[i]
            p.color = (((recul / (1.5f + 4.5f * pres)).coerceIn(0f, 1f) * 230f).toInt() shl 24) or 0xFFFFFF
            c.drawRoundRect(x - l / 2f, y, x + l / 2f, y + ep, ep / 2f, ep / 2f, p)
        }
        c.restore()
    }
}

/**
 * Les bougies du cimetière de Morne-à-l'Eau, le soir et la nuit
 * ([Paysages.BOUGIES_MORNE]) : chaque flamme vacille à son rythme, s'étire
 * et penche un peu, et sa lueur chaude respire autour d'elle. Chacune suit
 * le plan qui la porte quand la carte penche.
 */
private class Bougies(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val bougies = Paysages.BOUGIES_MORNE
    private val phase = FloatArray(bougies.size) { hasard() * 6.28f }
    private val vitesse = FloatArray(bougies.size) { 5f + hasard() * 4f }
    private val flamme = android.graphics.Path()
    private var temps = 0f
    /** Depuis quand une secousse couche les flammes, ou -1 ; et sa force. */
    private var coup = -1f
    private var forceCoup = 0f

    override fun secouer(force: Float) {
        forceCoup = max(force, if (coup >= 0f) forceCoup else 0f)
        coup = 0f
    }
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (coup >= 0f) { coup += dt; if (coup > 3f) coup = -1f }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        p.style = Paint.Style.FILL
        // Une secousse couche les flammes d'un côté puis de l'autre, les
        // rapetisse, et elles se redressent en quelques secondes.
        val souffle = if (coup >= 0f) forceCoup * exp(-coup * 1.5f) else 0f
        for (plan in 0..2) {
            val g = Paysages.GLISSEMENT[plan + 2]
            c.save()
            c.translate(zone.left + cadre[1] + g * largeur * regardX, zone.top + cadre[2] + g * hauteur * regardY)
            c.scale(e, e)
            bougies.forEachIndexed { i, (x, y, pl) ->
                if (pl.toInt() != plan) return@forEachIndexed
                val t = temps * vitesse[i] + phase[i]
                val vacille = (0.75f + 0.15f * sin(t) + 0.1f * sin(t * 2.3f + 1f)) * (1f - 0.55f * souffle)
                val penche = 0.25f * sin(t * 0.7f) + souffle * 1.6f * sin(coup * 9f + phase[i] * 0.3f)
                p.color = ((38f * vacille).toInt() shl 24) or 0xFF9A3C
                c.drawCircle(x, y - 1.6f, 3.4f + 0.8f * vacille, p)
                p.color = ((80f * vacille).toInt() shl 24) or 0xFFB050
                c.drawCircle(x, y - 1.5f, 1.5f + 0.6f * vacille, p)
                val haut = 0.9f + 1.3f * vacille
                flamme.rewind()
                flamme.moveTo(x + penche, y - 0.8f - haut)
                flamme.quadTo(x + 0.42f, y - 1.1f, x, y - 0.8f)
                flamme.quadTo(x - 0.42f, y - 1.1f, x + penche, y - 0.8f - haut)
                flamme.close()
                p.color = 0xFFFFB238.toInt()
                c.drawPath(flamme, p)
                p.color = 0xFFFFF0B0.toInt()
                c.drawCircle(x, y - 1.05f, 0.17f, p)
            }
            c.restore()
        }
    }
}

/**
 * Les bêtes peintes d'un lieu, rendues vivantes sur la carte ouverte : la
 * même place et les mêmes couleurs que sur la vignette, et le mouvement de
 * chaque espèce (voir `Peintre.bete` dans [Paysages]). Chacune glisse avec le
 * plan qui la porte quand la carte penche, pour ne pas patiner sur son sol.
 *
 * Quand on secoue le téléphone, les touloulous détalent de côté jusqu'à
 * leur trou, à quelques pas, et s'y enfoncent ; quelques secondes plus tard,
 * ils en ressortent, attendent un peu et reviennent à leur place
 * (propriétaire, 2026-11-09). Pas plus loin : en courant jusqu'au bord de la
 * fenêtre, ils traversaient la mer et passaient devant les feuillages.
 *
 * Place de la Victoire (propriétaire, 2026-11-09), la secousse est une
 * rafale : les fanions claquent et les jardinières tremblent avant de
 * s'apaiser, et les tourterelles s'envolent de leur garde-corps, font une
 * boucle au-dessus de la rue et reviennent s'y poser.
 *
 * L'iguane, à la Désirade comme à Petite-Terre, fait demi-tour et file se
 * mettre à couvert hors de la fenêtre, puis revient à pas comptés.
 *
 * À Marie-Galante, chaque secousse décroche une ou deux mangues du
 * manguier : elles tombent, rebondissent dans l'herbe, roulent un peu et y
 * restent. Quand les quatre sont tombées, elles s'y fanent et repoussent à
 * leur branche (propriétaire, 2026-11-09).
 */
private class BetesDuLieu(zone: RectF, lieu: Lieu, heure: Heure) : Ambiance(zone, 0) {
    private val atelier = Paysages.Atelier(heure)
    /** La nuit, la paruline dort : elle n'est pas peinte, elle ne s'envole pas. */
    private val nuit = heure.nuit
    private val betes = Paysages.BETES[lieu].orEmpty()
    private val cadre = Paysages.cadrage(largeur, hauteur)
    /** Depuis quand chaque bête fuit, en secondes, ou -1 si elle est à sa place. */
    private val fuite = FloatArray(betes.size) { -1f }
    /** Son écart à sa place, en unités de carte, vers son trou. */
    private val ecart = FloatArray(betes.size)
    /** Sa hauteur hors du trou, de 1 (dehors) à 0 (enfoncée). */
    private val dehors = FloatArray(betes.size) { 1f }
    /** L'horloge de son geste habituel, arrêtée pendant la fuite pour qu'elle reparte d'où elle était. */
    private val geste = FloatArray(betes.size)
    /** Depuis quand une rafale secoue chaque bête, ou -1 ; et sa force. */
    private val rafale = FloatArray(betes.size) { -1f }
    private var forceRafale = 0f
    /** Depuis quand chaque tourterelle a pris peur, ou -1 si elle est posée. */
    private val envol = FloatArray(betes.size) { -1f }
    /** Depuis quand chaque tortue a plongé, ou -1 si elle nage sous la surface. */
    private val plongee = FloatArray(betes.size) { -1f }
    /** Depuis quand chaque baleine saute, ou -1 si elle souffle et sonde comme d'habitude. */
    private val saut = FloatArray(betes.size) { -1f }
    /** Depuis quand chaque mangue est tombée, ou -1 si elle pend encore. */
    private val chute = FloatArray(betes.size) { -1f }
    /** Depuis quand les mangues tombées se fanent et repoussent, ou -1. */
    private var repousse = -1f
    private val mangues = betes.indices.filter { betes[it].espece == Espece.MANGUE }
    private var temps = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        forceRafale = max(force, if (rafale.any { it >= 0f }) forceRafale else 0f)
        betes.forEachIndexed { i, b ->
            when (b.espece) {
                Espece.TOULOULOU, Espece.IGUANE, Espece.RATON, Espece.RATON_MANGROVE, Espece.RATON_FORET -> if (fuite[i] < 0f) fuite[i] = 0f
                Espece.FANIONS, Espece.PLANTE, Espece.FLEURS, Espece.BATEAU, Espece.CANOT, Espece.BARQUE_BOIS, Espece.ABEILLE, Espece.LIANE,
                Espece.LIBELLULE, Espece.BANANIER, Espece.MASSIF, Espece.SOURCE, Espece.GLACIS, Espece.PONTON -> rafale[i] = 0f
                Espece.MANGUE -> if (chute[i] < 0f) rafale[i] = 0f
                Espece.TOURTERELLE, Espece.PELICAN_PIEU, Espece.PELICAN -> if (envol[i] < 0f) envol[i] = 0f
                Espece.PARULINE, Espece.PELICAN_QUAI -> if (envol[i] < 0f && !nuit) envol[i] = 0f
                // La raie file vers le fond, comme la tortue y plonge.
                Espece.TORTUE, Espece.ECREVISSE, Espece.RAIE -> if (plongee[i] < 0f) plongee[i] = 0f
                Espece.PIC, Espece.ANOLI -> if (plongee[i] < 0f && !nuit) plongee[i] = 0f
                Espece.BALEINE -> if (saut[i] < 0f) saut[i] = 0f
                else -> Unit
            }
        }
        decrocher(force)
    }

    /**
     * Décroche les mangues qu'une secousse de [force] fait tomber : la
     * prochaine qui pend, et une deuxième si la secousse est forte.
     */
    private fun decrocher(force: Float) {
        var n = if (force > 0.6f) 2 else 1
        betes.forEachIndexed { i, b ->
            if (n > 0 && b.espece == Espece.MANGUE && chute[i] < 0f) { chute[i] = -2f; n-- }
        }
    }

    /** Combien de temps dure le vol de [b] avant qu'il se repose : le pélican fait un plus grand tour. */
    private fun duree(b: Bete) = when (b.espece) {
        Espece.PELICAN_PIEU, Espece.PELICAN_QUAI -> VOL_PELICAN
        Espece.PELICAN -> PECHE
        else -> VOL
    }

    /** La tourterelle [i] ne part pas avec les autres : un battement de cœur de retard chacune. */
    private fun retard(i: Int) = (i % 3) * 0.15f

    /** Jusqu'où [b] file à couvert : l'iguane vers la gauche, le raton des Bains Jaunes vers le rocher noir, à gauche aussi. */
    private fun couvert(b: Bete) = when (b.espece) {
        Espece.RATON -> RATON_COUVERT
        Espece.RATON_FORET -> RATON_FORET_COUVERT
        else -> COUVERT
    }

    /** Où est le trou de [b] : quelques pas de côté, en s'écartant du milieu de la fenêtre. */
    private fun trou(b: Bete) = if (b.x < 50f) -TROU else TROU

    override fun avancer(dt: Float) {
        temps += dt
        if (mangues.isNotEmpty()) {
            if (repousse < 0f && mangues.all { chute[it] >= AU_SOL }) repousse = 0f
            if (repousse >= 0f) {
                repousse += dt
                if (repousse > FANER + POUSSER) {
                    mangues.forEach { chute[it] = -1f }
                    repousse = -1f
                }
            }
        }
        betes.forEachIndexed { i, b ->
            if (rafale[i] >= 0f) { rafale[i] += dt; if (rafale[i] > RAFALE) rafale[i] = -1f }
            if (envol[i] >= 0f) { envol[i] += dt; if (envol[i] > retard(i) + duree(b)) envol[i] = -1f }
            if (plongee[i] >= 0f) {
                plongee[i] += dt
                val fin = when (b.espece) {
                    Espece.ECREVISSE -> RECUL + SOUS_GALET + RESSORT
                    Espece.PIC -> TOURNE + DERRIERE + GUETTE + TOURNE
                    Espece.ANOLI -> FILE_ANOLI + DERRIERE + REVIENT_ANOLI
                    else -> PLONGE + AU_FOND + REMONTE
                }
                if (plongee[i] > fin) plongee[i] = -1f
            }
            // -2 : décrochée à l'instant, elle part à la trame suivante.
            if (chute[i] == -2f) chute[i] = 0f else if (chute[i] >= 0f) chute[i] += dt
            if (saut[i] >= 0f) {
                saut[i] += dt
                // Retombée, elle reprend son cycle par le souffle, qui monte en fondu.
                if (saut[i] > SAUT) { saut[i] = -1f; geste[i] = 0f }
                return@forEachIndexed
            }
            if (fuite[i] < 0f) { geste[i] += dt; return@forEachIndexed }
            if (b.espece == Espece.IGUANE || b.espece == Espece.RATON || b.espece == Espece.RATON_MANGROVE || b.espece == Espece.RATON_FORET) {
                fuite[i] += dt
                val f = fuite[i]
                val couvert = couvert(b)
                ecart[i] = when {
                    f < FILE -> couvert * (f / FILE).let { it * it }
                    f < FILE + A_COUVERT -> couvert
                    f < FILE + A_COUVERT + REVIENT -> couvert * (1f - (f - FILE - A_COUVERT) / REVIENT).let { 1f - (1f - it) * (1f - it) }
                    else -> 0f
                }
                if (f >= FILE + A_COUVERT + REVIENT) fuite[i] = -1f
                return@forEachIndexed
            }
            fuite[i] += dt
            val loin = trou(b)
            val f = fuite[i]
            val course = TROU / DETALE
            val retour = TROU / PETITS_PAS
            // Les étapes : détaler, s'enfoncer, rester caché, ressortir, guetter, revenir.
            val t1 = course; val t2 = t1 + PLONGEE; val t3 = t2 + CACHE; val t4 = t3 + PLONGEE * 2f
            val t5 = t4 + GUET; val t6 = t5 + retour
            ecart[i] = when {
                f < t1 -> loin * f / t1
                f < t5 -> loin
                f < t6 -> loin * (1f - (f - t5) / retour)
                else -> 0f
            }
            dehors[i] = when {
                f < t1 -> 1f
                f < t2 -> 1f - (f - t1) / PLONGEE
                f < t3 -> 0f
                f < t4 -> (f - t3) / (PLONGEE * 2f)
                else -> 1f
            }
            if (f >= t6) fuite[i] = -1f
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        val e = cadre[0]
        c.save()
        c.translate(zone.left + cadre[1], zone.top + cadre[2])
        c.scale(e, e)
        betes.forEachIndexed { i, b ->
            c.save()
            c.translate(Paysages.GLISSEMENT[b.plan + 2] * largeur * regardX / e,
                Paysages.GLISSEMENT[b.plan + 2] * hauteur * regardY / e)
            if (fuite[i] >= 0f && (b.espece == Espece.IGUANE || b.espece == Espece.RATON || b.espece == Espece.RATON_MANGROVE ||
                    b.espece == Espece.RATON_FORET)) {
                // Il file tête vers le bord, puis revient tête vers sa pierre,
                // le corps qui ondule à chaque foulée.
                val f = fuite[i]
                val bouge = f < FILE || f > FILE + A_COUVERT
                c.translate(ecart[i], if (bouge) -abs(sin(f * 18f)) * 0.3f * b.taille else 0f)
                if (b.espece == Espece.RATON) {
                    // Le raton se tourne selon sa marche, arrêtée là où la secousse l'a surpris :
                    // il faut le remettre tête vers le rocher, puis tête vers sa place.
                    val a = geste[i] * 0.3f + i * 1.7f
                    val tourne = if (cos(a) >= 0f) 1f else -1f
                    val versLeRocher = if (RATON_COUVERT > 0f) 1f else -1f
                    val veut = if (f < FILE) versLeRocher else -versLeRocher
                    if (tourne != veut) c.scale(-1f, 1f, b.x + sin(a) * 6f, b.y)
                } else if (f < FILE) c.scale(-1f, 1f, if (b.espece == Espece.RATON_MANGROVE || b.espece == Espece.RATON_FORET) b.x else b.x + 5f * b.taille, b.y)
            } else if (fuite[i] >= 0f) {
                // Le trou, ouvert le temps que la bête y entre et en ressorte.
                val tx = b.x + trou(b)
                val ouvert = (1f - abs(ecart[i] - trou(b)) / TROU).coerceIn(0f, 1f)
                p.style = Paint.Style.FILL
                p.color = ((ouvert * 120f).toInt() shl 24) or 0x3A2A1A
                c.drawOval(tx - 1f, b.y + 0.1f, tx + 1f, b.y + 0.75f, p)
                c.translate(ecart[i], 0f)
                // S'enfoncer : la bête s'écrase vers le sol, à ses pattes.
                c.scale(1f, dehors[i], b.x, b.y + 1.1f)
            }
            val vol = envol[i] - retard(i)
            when {
                chute[i] >= 0f -> {
                    val (dx, dy, a) = mangueAuSol(b, i, chute[i])
                    if (repousse < 0f) atelier.mangueTombee(c, b, dx, dy, a)
                    else {
                        // Celle de l'herbe se fane pendant que la nouvelle grossit à la branche.
                        val fane = 1f - (repousse / FANER).coerceIn(0f, 1f)
                        if (fane > 0f) atelier.mangueTombee(c, b, dx, dy, a, fane)
                        val g = ((repousse - FANER * 0.5f) / POUSSER).coerceIn(0f, 1f)
                        if (g > 0f) atelier.mangueQuiPousse(c, b, g)
                    }
                }
                vol >= 0f && b.espece == Espece.PELICAN -> pecher(c, p, b, vol)
                vol >= 0f -> {
                    // Une boucle au-dessus de la rue, partie de son côté, qui la ramène à son perchoir.
                    // Le pélican rase l'eau sous le mot jusqu'à l'autre bord, en battements
                    // lents entrecoupés de longs planés, et revient à son pieu ; celui du
                    // Mémorial ACTe part vers le large, sort de la fenêtre et revient.
                    val pelican = b.espece == Espece.PELICAN_PIEU || b.espece == Espece.PELICAN_QUAI
                    val tau = vol / duree(b)
                    val cote = if (b.espece == Espece.PELICAN_QUAI || b.x >= 50f) -1f else 1f
                    val large = 20f + 4f * (i % 3)
                    val haut = 10f + 3f * (i % 2)
                    val a = 2f * PI.toFloat() * tau
                    if (pelican) c.translate(cote * TRAVERSEE * (1f - cos(a)) / 2f, 4f * sin(a / 2f))
                    else c.translate(cote * large * sin(a), -haut * (1f - cos(a)) / 2f)
                    val aile = when {
                        tau > 0.94f -> 0.9f
                        pelican -> if (vol % 3f < 1.4f) sin(vol * 5.5f) * 0.9f + 0.1f else 0.12f
                        tau in 0.42f..0.58f -> 0.35f
                        else -> sin(vol * 26f) * 0.8f + 0.2f
                    }
                    atelier.envol(c, b, aile, when {
                        pelican -> if (sin(a) >= 0f) cote else -cote
                        cos(a) >= 0f -> cote
                        else -> -cote
                    })
                }
                plongee[i] >= 0f && b.espece == Espece.ECREVISSE -> {
                    // D'un coup de queue elle file en arrière et se glisse sous un galet,
                    // puis en ressort à reculons et revient à sa place.
                    val f = plongee[i]
                    val arriere = -(if (i % 2 == 0) 1f else -1f) * 6f * b.taille
                    val (ecartRecul, vue) = when {
                        f < RECUL -> arriere * (1f - (1f - f / RECUL).let { it * it }) to 1f - (f / RECUL).let { it * it }
                        f < RECUL + SOUS_GALET -> arriere to 0f
                        else -> arriere * (1f - (f - RECUL - SOUS_GALET) / RESSORT) to ((f - RECUL - SOUS_GALET) / 0.6f).coerceAtMost(1f)
                    }
                    if (f >= RECUL && f < RECUL + SOUS_GALET) {
                        // Rien : elle est sous son galet.
                    } else if (vue > 0.01f) {
                        val l = 8f * b.taille
                        c.translate(ecartRecul, 0f)
                        c.saveLayerAlpha(b.x - l, b.y - l, b.x + l, b.y + l, (vue * 255f).toInt())
                        atelier.peindre(c, b, geste[i], i)
                        c.restore()
                    }
                }
                plongee[i] >= 0f && b.espece == Espece.ANOLI -> {
                    // Il file vers l'arrière de sa pierre et bascule derrière son sommet,
                    // reste caché, puis remonte la tête la première et revient à sa place.
                    val f = plongee[i]
                    val u = when {
                        f < FILE_ANOLI -> f / FILE_ANOLI
                        f < FILE_ANOLI + DERRIERE -> 1f
                        else -> 1f - (f - FILE_ANOLI - DERRIERE) / REVIENT_ANOLI
                    }.coerceIn(0f, 1f)
                    if (u < 0.98f) {
                        c.translate(2.4f * u, 0.5f * u)
                        c.scale(1f, 1f - u, b.x, b.y + 0.4f)
                        atelier.peindre(c, b, geste[i], i)
                    }
                }
                plongee[i] >= 0f && b.espece == Espece.PIC -> {
                    // Il fait le tour de son tronc et disparaît derrière, puis passe la tête
                    // de l'autre côté pour guetter, et revient se poser où il était.
                    val f = plongee[i]
                    val vue = when {
                        f < TOURNE -> 1f - f / TOURNE
                        f < TOURNE + DERRIERE -> 0f
                        f < TOURNE + DERRIERE + GUETTE -> 0.35f * ((f - TOURNE - DERRIERE) / 0.3f).coerceAtMost(1f)
                        else -> 0.35f + 0.65f * (f - TOURNE - DERRIERE - GUETTE) / TOURNE
                    }.coerceIn(0f, 1f)
                    if (vue > 0.01f) {
                        c.scale(vue, 1f, b.x + PIC_TRONC, b.y)
                        atelier.peindre(c, b, geste[i], i)
                    }
                }
                plongee[i] >= 0f -> {
                    // Elle s'enfonce : plus petite et plus pâle à mesure que
                    // l'eau la recouvre, invisible au fond, puis elle remonte.
                    val f = plongee[i]
                    val vue = when {
                        f < PLONGE -> 1f - f / PLONGE
                        f < PLONGE + AU_FOND -> 0f
                        else -> (f - PLONGE - AU_FOND) / REMONTE
                    }.coerceIn(0f, 1f)
                    if (vue > 0.01f) {
                        val l = 8f * b.taille
                        c.scale(0.6f + 0.4f * vue, 0.6f + 0.4f * vue, b.x, b.y)
                        c.saveLayerAlpha(b.x - l, b.y - l, b.x + l, b.y + l, (vue * vue * 255f).toInt())
                        atelier.peindre(c, b, geste[i], i)
                        c.restore()
                    }
                }
                saut[i] >= 0f -> atelier.saut(c, b, saut[i])
                dehors[i] > 0.02f -> {
                    val r = rafale[i]
                    if (r >= 0f) atelier.peindre(c, b, geste[i], i, forceRafale * exp(-r * 1.6f), r)
                    else atelier.peindre(c, b, geste[i], i)
                }
            }
            c.restore()
        }
        c.restore()
    }

    /**
     * Le pélican de l'Îlet du Gosier [t] secondes après la secousse : il
     * s'arrache de l'eau à grands battements, monte en tournant au-dessus
     * du lagon, se retourne, puis plonge à pic, ailes repliées, comme pêche
     * le pélican brun ; l'eau gicle, il reste un instant dessous, et
     * reparaît posé à sa place.
     */
    private fun pecher(c: Canvas, p: Paint, b: Bete, t: Float) {
        val haut = 16f
        val tombe = MONTEE + VIRAGE
        val sous = tombe + PIQUE
        when {
            t < MONTEE -> {
                // Il s'arrache et monte en biais vers la droite, à grands battements.
                val u = t / MONTEE
                val v = 1f - (1f - u) * (1f - u)
                c.translate(-12f * v, -haut * v)
                atelier.envol(c, b, sin(t * 6f) * 0.9f + 0.1f, -1f)
            }
            t < tombe -> {
                // Il plane en revenant au-dessus de sa place, et se retourne.
                val u = (t - MONTEE) / VIRAGE
                c.translate(-12f * (1f - u), -haut - 2f * sin(PI.toFloat() * u))
                atelier.envol(c, b, 0.15f, 1f)
            }
            t < sous -> {
                // Le piqué : tête en bas, ailes repliées, de plus en plus vite.
                val u = (t - tombe) / PIQUE
                c.translate(0f, -(haut + 2f) * (1f - u * u))
                c.rotate(80f, b.x, b.y - 3f * b.taille)
                atelier.envol(c, b, -0.25f, 1f)
            }
            else -> {
                // La gerbe de l'impact, puis il reparaît, posé, en se dandinant.
                val u = (t - sous) / GERBE_PECHE
                if (u < 1f) Paysages.gerbe(c, p, b.x, b.y, 3.2f * b.taille, 4f * b.taille, u, 0xFFFFFF, 7)
                // Les ronds qui s'élargissent sur le lagon.
                p.style = Paint.Style.STROKE
                p.strokeWidth = 0.3f
                for (k in 0 until 3) {
                    val o = ((t - sous) / RONDS - k * 0.18f)
                    if (o in 0f..1f) {
                        p.color = (((1f - o) * 200f).toInt() shl 24) or 0xFFFFFF
                        val rx = (2f + 9f * o) * b.taille * 0.7f
                        c.drawOval(b.x - rx, b.y - rx * 0.22f, b.x + rx, b.y + rx * 0.22f, p)
                    }
                }
                p.style = Paint.Style.FILL
                val r = ((t - sous - DESSOUS) / 0.5f).coerceIn(0f, 1f)
                if (r > 0f) {
                    c.save()
                    c.scale(0.5f + 0.5f * r, 0.5f + 0.5f * r, b.x, b.y)
                    c.saveLayerAlpha(b.x - 10f, b.y - 10f, b.x + 10f, b.y + 10f, (r * 255f).toInt())
                    atelier.poser(c, b, 0)
                    c.restore()
                    c.restore()
                }
            }
        }
    }

    /**
     * Où en est la mangue [b] (rang [i]) [t] secondes après s'être
     * détachée : sa chute, un rebond dans l'herbe, puis quelques tours en
     * roulant avant de s'arrêter. Rend le décalage du fruit et son angle.
     */
    private fun mangueAuSol(b: Bete, i: Int, t: Float): FloatArray {
        val sol = SOL_MANGUES + (i % 2) * 0.9f - b.y
        val tombe = kotlin.math.sqrt(2f * sol / PESANTEUR)
        if (t < tombe) return floatArrayOf(0f, PESANTEUR * t * t / 2f, t * 120f)
        val u = t - tombe
        val roule = (u / ROULADE).coerceAtMost(1f)
        val avance = (if (i % 2 == 0) 1f else -0.7f) * 2.6f * (1f - (1f - roule) * (1f - roule))
        val rebond = if (u < 0.3f) -sin(u / 0.3f * PI.toFloat()) * 1.1f else 0f
        return floatArrayOf(avance, sol + rebond, tombe * 120f + avance * 70f)
    }

    private companion object {
        /** Le temps que la tortue met à disparaître en plongeant, qu'elle reste au fond, qu'elle met à remonter. */
        const val PLONGE = 1.2f
        /** Le saut de la baleine, de l'eau qui se soulève à l'écume qui s'efface, en secondes. */
        const val SAUT = 5.4f
        const val AU_FOND = 5f
        const val REMONTE = 2.5f
        /** Où l'herbe reçoit les mangues, sous le manguier de Marie-Galante. */
        const val SOL_MANGUES = 58.8f
        /** Leur chute, en unités de carte par seconde au carré. */
        const val PESANTEUR = 90f
        /** Le temps qu'une mangue tombée roule avant de s'arrêter. */
        const val ROULADE = 0.7f
        /** Combien de temps la dernière tombée reste dans l'herbe avant que la repousse commence. */
        const val AU_SOL = 4f
        /** Le temps que les mangues de l'herbe mettent à se faner, puis celles de l'arbre à repousser. */
        const val FANER = 1.5f
        const val POUSSER = 2.5f
        /** La distance du touloulou à son trou, en unités de carte. */
        const val TROU = 5f
        /** Sa vitesse quand il détale, en unités de carte par seconde. */
        const val DETALE = 16f
        /** Le temps de s'enfoncer dans le trou, en secondes (le double pour ressortir). */
        const val PLONGEE = 0.2f
        /** Combien de temps il reste au fond. */
        const val CACHE = 4f
        /** Combien de temps il guette au bord du trou avant de revenir. */
        const val GUET = 1.2f
        /** Sa vitesse quand il revient à sa place, prudent. */
        const val PETITS_PAS = 3f
        /** Où l'iguane va se mettre à couvert, en unités de carte : hors de la fenêtre, vers la gauche. */
        const val COUVERT = -42f
        /** L'écrevisse : son coup de queue en arrière, le temps sous son galet, son retour. */
        const val RECUL = 0.35f
        /** Le pic de Matouba : le temps de passer derrière son tronc, d'y rester, de guetter d'un œil. */
        const val TOURNE = 0.5f
        const val DERRIERE = 3f
        const val GUETTE = 1.4f
        /** L'anoli du Fort Delgrès : le temps de filer derrière sa pierre, puis d'en revenir. */
        const val FILE_ANOLI = 0.35f
        const val REVIENT_ANOLI = 0.9f
        /** L'axe du tronc du pic, à sa droite, en unités de carte. */
        const val PIC_TRONC = 1.2f
        const val SOUS_GALET = 3f
        const val RESSORT = 2.2f
        const val RATON_COUVERT = -30f
        /** Le raton de la Traversée file à droite, dans les fourrés, hors de la fenêtre. */
        const val RATON_FORET_COUVERT = 34f
        /** Le temps qu'il met à y filer, celui qu'il y reste, celui qu'il met à revenir. */
        const val FILE = 0.9f
        const val A_COUVERT = 4f
        const val REVIENT = 4.5f
        /** Combien de temps une rafale agite les fanions et les jardinières, en secondes. */
        const val RAFALE = 3f
        /** La durée de la boucle d'une tourterelle, de l'envol au retour sur son garde-corps. */
        const val VOL = 6.5f
        const val VOL_PELICAN = 9f
        /** Le pélican de l'Îlet du Gosier : sa montée, son virage, son piqué, sa gerbe, son temps sous l'eau. */
        const val MONTEE = 2.4f
        const val VIRAGE = 1.6f
        const val PIQUE = 0.45f
        const val GERBE_PECHE = 1.3f
        const val RONDS = 2.2f
        const val DESSOUS = 1f
        const val PECHE = MONTEE + VIRAGE + PIQUE + DESSOUS + 0.5f
        /** Jusqu'où le pélican de l'îlet Macou rase l'eau avant de faire demi-tour. */
        const val TRAVERSEE = 76f
    }
}

/**
 * La rue de Pointe-à-Pitre derrière Vélo, quand on secoue le téléphone
 * (propriétaire, 2026-11-09). Les persiennes battent : leurs battants
 * s'ouvrent d'un coup vers la rue, claquent deux ou trois fois de moins en
 * moins fort et se referment, l'une après l'autre. Et le ka de Vélo résonne :
 * trois coups, des cercles qui partent de sa peau et s'effacent ; la statue,
 * elle, ne bouge pas.
 *
 * Les fanions, les jardinières et les tourterelles sont dans [BetesDuLieu],
 * parce que la vignette les peint au repos.
 */
private class RueVictoire(zone: RectF, heure: Heure) : Ambiance(zone, 0) {
    private val atelier = Paysages.Atelier(heure)
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val anneau = if (heure.nuit) 0xFFFFE6A8.toInt() else 0xFFFFF6E0.toInt()
    private var depuis = -1f
    private var force = 0f
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        // Une deuxième secousse pendant que tout claque encore ne relance rien.
        if (depuis in 0f..1.2f) return
        depuis = 0f
        this.force = force
    }

    override fun avancer(dt: Float) {
        if (depuis < 0f) return
        depuis += dt
        if (depuis > DUREE) depuis = -1f
    }

    /** L'ouverture de la persienne [k] : chacune part un peu après la précédente. */
    private fun ouverture(k: Int): Float {
        val t = depuis - k * 0.13f
        if (t < 0f || t > BATTEMENTS) return 0f
        val q = Paysages.PERSIENNES_VICTOIRE[k]
        return q[5] * (0.55f + force * 0.45f) * abs(sin(t * PI.toFloat() / CLAQUE)) * exp(-t * 1.3f)
    }

    override fun dessiner(c: Canvas, p: Paint) {
        if (depuis < 0f) return
        val e = cadre[0]
        c.save()
        c.translate(zone.left + cadre[1], zone.top + cadre[2])
        c.scale(e, e)
        Paysages.PERSIENNES_VICTOIRE.forEachIndexed { k, q ->
            val a = ouverture(k)
            if (a < 0.01f) return@forEachIndexed
            val g = Paysages.GLISSEMENT[q[4].toInt() + 2]
            c.save()
            c.translate(g * largeur * regardX / e, g * hauteur * regardY / e)
            atelier.persienne(c, k, a)
            c.restore()
        }
        val g = Paysages.GLISSEMENT[Paysages.DEVANT]
        c.translate(g * largeur * regardX / e, g * hauteur * regardY / e)
        val (kx, ky) = Paysages.PEAU_KA
        p.style = Paint.Style.STROKE
        for (coup in COUPS) for (r in 0..1) {
            val q = (depuis - coup - r * 0.14f) / ECHO
            if (q < 0f || q > 1f) continue
            p.strokeWidth = 0.15f + 0.4f * (1f - q)
            p.color = anneau
            p.alpha = ((1f - q) * (1f - q) * (0.5f + force * 0.3f) * 255f).toInt().coerceIn(0, 255)
            c.drawCircle(kx, ky, 3.6f + q * 11f, p)
        }
        p.style = Paint.Style.FILL
        c.restore()
    }

    private companion object {
        /** Le temps qu'un battant met à s'ouvrir et à claquer, en secondes. */
        const val CLAQUE = 0.45f
        /** Au bout de combien de temps les persiennes se sont refermées. */
        const val BATTEMENTS = 2.6f
        /** Les trois coups du ka, en secondes après la secousse. */
        val COUPS = floatArrayOf(0f, 0.28f, 0.75f)
        /** Combien de temps un cercle met à s'effacer. */
        const val ECHO = 1.1f
        const val DUREE = 3f
    }
}

/**
 * Des fleurs qu'une secousse arrache à un arbre : les bractées du
 * bougainvillier de Marie-Galante, les fleurs du flamboyant de Bouillante.
 * La rafale en emporte une poignée de la [source] (x0, x1, y0, y1) vers
 * [sens] en tournoyant ; elles retombent en papillonnant jusqu'au sol, à
 * [sol] et quelques unités plus bas, et s'y fanent en quelques secondes. Sur
 * le [plan] de l'arbre. [chute] est la hauteur qu'elles ont à descendre
 * au-delà de la source : un grand arbre les laisse tomber plus loin ; [elan]
 * les fait porter plus loin par le vent. [feuille] : des feuilles en
 * amande plutôt que des fleurs en cœur. [envol] les lance plus haut : des
 * feuilles mortes soulevées du sol plutôt que tombées d'un arbre ;
 * [grandeur] agrandit chacune. [surLEau] : là où une feuille qui se pose
 * touche l'eau, un rond s'y élargit et s'efface.
 */
private class Petales(zone: RectF, graine: Int, private val source: FloatArray, private val couleurs: IntArray,
                      private val sol0: Float, private val sens: Float, private val plan: Int,
                      private val chute: Float = 0f, private val elan: Float = 1f,
                      private val feuille: Boolean = false, private val envol: Float = 1f,
                      private val grandeur: Float = 1f,
                      private val surLEau: ((Float, Float) -> Boolean)? = null,
                      private val auRepos: Float = 0f) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val n = 16
    private val x = FloatArray(n)
    private val y = FloatArray(n)
    private val vx = FloatArray(n)
    private val vy = FloatArray(n)
    private val sol = FloatArray(n)
    private val angle = FloatArray(n)
    /** L'âge de chaque fleur depuis qu'elle s'est posée, -1 en l'air ; -2 : aucune fleur dans cette case. */
    private val pose = FloatArray(n) { -2f }
    /** Si chaque feuille s'est posée sur l'eau, où elle fait un rond. */
    private val onde = BooleanArray(n)
    private val chemin = Path()
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    /** Le temps avant la prochaine feuille qui tombe d'elle-même, si [auRepos] en fait tomber une de temps en temps. */
    private var attente = auRepos * 0.5f

    override fun secouer(force: Float) {
        val combien = (5f + force * 8f).toInt()
        var k = 0
        for (i in 0 until n) {
            if (k >= combien) break
            if (pose[i] == -1f) continue
            lacher(i, force)
            k++
        }
    }

    /** Détache la feuille [i] de sa source, poussée d'autant plus fort que [force]. */
    private fun lacher(i: Int, force: Float) {
        val (x0, x1, y0, y1) = source
        x[i] = x0 + hasard() * (x1 - x0)
        y[i] = y0 + hasard() * (y1 - y0)
        vx[i] = sens * elan * (5f + hasard() * 7f * force)
        vy[i] = (-3f - hasard() * 4f * force) * envol
        sol[i] = sol0 + chute * hasard() + hasard() * 2.4f
        angle[i] = hasard() * 360f
        pose[i] = -1f
    }

    override fun avancer(dt: Float) {
        // Au repos, une feuille se détache de temps en temps, seule, sans élan.
        if (auRepos > 0f) {
            attente -= dt
            if (attente <= 0f) {
                attente = auRepos * (0.6f + 0.8f * hasard())
                val libre = (0 until n).firstOrNull { pose[it] != -1f }
                if (libre != null) lacher(libre, 0f)
            }
        }
        for (i in 0 until n) {
            when {
                pose[i] == -1f -> {
                    // Le vent les pousse, freiné ; elles retombent lentement, en papillonnant.
                    vx[i] *= (1f - 0.6f * dt)
                    vy[i] = (vy[i] + 6f * dt).coerceAtMost(2.6f)
                    x[i] += vx[i] * dt
                    y[i] += (vy[i] + sin(angle[i] * 0.05f) * 1.2f) * dt
                    angle[i] += 260f * dt
                    if (y[i] >= sol[i] && vy[i] > 0f) {
                        y[i] = sol[i]; pose[i] = 0f
                        onde[i] = surLEau?.invoke(x[i], y[i]) == true
                    }
                }
                pose[i] >= 0f -> { pose[i] += dt; if (pose[i] > FANE) pose[i] = -2f }
            }
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        if (pose.all { it == -2f }) return
        val e = cadre[0]
        val g = Paysages.GLISSEMENT[plan]
        c.save()
        c.translate(zone.left + cadre[1] + g * largeur * regardX, zone.top + cadre[2] + g * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        for (i in 0 until n) {
            if (pose[i] == -2f) continue
            if (pose[i] >= 0f && onde[i] && pose[i] < ONDE) {
                // Le rond qui part de la feuille, couché sur l'eau.
                val r = 0.6f + pose[i] * 2f
                p.style = Paint.Style.STROKE
                p.strokeWidth = 0.28f
                p.color = 0xFFFFFFFF.toInt()
                p.alpha = ((1f - pose[i] / ONDE) * 220f).toInt().coerceIn(0, 255)
                c.drawOval(x[i] - r, y[i] - r * 0.3f, x[i] + r, y[i] + r * 0.3f, p)
                p.style = Paint.Style.FILL
            }
            p.color = couleurs[i % 2]
            if (pose[i] > 0f) p.alpha = ((1f - pose[i] / FANE) * 255f).toInt().coerceIn(0, 255)
            c.save()
            c.rotate(angle[i], x[i], y[i])
            if (grandeur != 1f) c.scale(grandeur, grandeur, x[i], y[i])
            // Une bractée : un cœur arrondi, aplati en tournant pour qu'on la voie de profil.
            c.scale(1f, 0.35f + 0.65f * abs(cos(angle[i] * 0.02f)), x[i], y[i])
            chemin.rewind()
            if (feuille) {
                chemin.moveTo(x[i] - 0.8f, y[i])
                chemin.quadTo(x[i], y[i] - 0.5f, x[i] + 0.8f, y[i])
                chemin.quadTo(x[i], y[i] + 0.5f, x[i] - 0.8f, y[i])
                chemin.close()
                c.drawPath(chemin, p)
                c.restore()
                continue
            }
            chemin.moveTo(x[i], y[i] + 0.6f)
            chemin.quadTo(x[i] - 0.9f, y[i] - 0.1f, x[i] - 0.3f, y[i] - 0.55f)
            chemin.quadTo(x[i], y[i] - 0.6f, x[i], y[i] - 0.3f)
            chemin.quadTo(x[i], y[i] - 0.6f, x[i] + 0.3f, y[i] - 0.55f)
            chemin.quadTo(x[i] + 0.9f, y[i] - 0.1f, x[i], y[i] + 0.6f)
            chemin.close()
            c.drawPath(chemin, p)
            c.restore()
        }
        c.restore()
    }

    private companion object {
        /** Combien de temps une fleur posée met à se faner, en secondes. */
        const val FANE = 4f
        /** Combien de temps vit le rond d'une feuille tombée sur l'eau. */
        const val ONDE = 2.2f
    }
}

/**
 * Le vieux mur du Figuier maudit qui s'effrite quand on secoue le
 * téléphone : quelques gravats d'enduit se détachent de son faîte
 * ([Paysages.MUR_FIGUIER]), tombent le long du mur en tournant, rebondissent
 * une fois au pied et s'y effacent. Sur le plan du milieu, comme le mur.
 */
private class Gravats(zone: RectF, graine: Int, private val couleurs: IntArray) : Ambiance(zone, graine) {
    private val cadre = Paysages.cadrage(largeur, hauteur)
    private val n = 10
    private val x = FloatArray(n)
    private val y = FloatArray(n)
    private val vx = FloatArray(n)
    private val vy = FloatArray(n)
    private val angle = FloatArray(n)
    private val taille = FloatArray(n)
    private val rebonds = IntArray(n)
    /** L'âge de chaque gravat depuis qu'il s'est posé, -1 en chute ; -2 : case libre. */
    private val pose = FloatArray(n) { -2f }
    private var regardX = 0f
    private var regardY = 0f

    override fun regarder(x: Float, y: Float) {
        regardX = x
        regardY = y
    }

    override fun secouer(force: Float) {
        val (x0, x1) = Paysages.MUR_FIGUIER
        val combien = (5f + force * 5f).toInt()
        var k = 0
        for (i in 0 until n) {
            if (k >= combien) break
            if (pose[i] == -1f) continue
            x[i] = x0 + hasard() * (x1 - x0)
            // Le faîte du mur monte doucement vers la droite.
            y[i] = 4.6f + (x[i] + 4f) / 12f + hasard() * 1.5f
            vx[i] = (hasard() - 0.5f) * 3f
            vy[i] = hasard() * 2f
            angle[i] = hasard() * 360f
            taille[i] = 0.5f + hasard() * 0.5f
            rebonds[i] = 0
            pose[i] = -1f
            k++
        }
    }

    override fun avancer(dt: Float) {
        val sol = Paysages.MUR_FIGUIER[2]
        for (i in 0 until n) {
            when {
                pose[i] == -1f -> {
                    vy[i] += PESANTEUR * dt
                    x[i] += vx[i] * dt
                    y[i] += vy[i] * dt
                    angle[i] += 300f * dt
                    if (y[i] >= sol + (i % 3) * 0.5f) {
                        y[i] = sol + (i % 3) * 0.5f
                        if (rebonds[i] == 0) { vy[i] = -vy[i] * 0.3f; vx[i] *= 0.5f; rebonds[i] = 1 }
                        else pose[i] = 0f
                    }
                }
                pose[i] >= 0f -> { pose[i] += dt; if (pose[i] > EFFACE) pose[i] = -2f }
            }
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        if (pose.all { it == -2f }) return
        val e = cadre[0]
        val g = Paysages.GLISSEMENT[Paysages.MILIEU]
        c.save()
        c.translate(zone.left + cadre[1] + g * largeur * regardX, zone.top + cadre[2] + g * hauteur * regardY)
        c.scale(e, e)
        p.style = Paint.Style.FILL
        for (i in 0 until n) {
            if (pose[i] == -2f) continue
            p.color = couleurs[i % 2]
            if (pose[i] > 0f) p.alpha = ((1f - pose[i] / EFFACE) * 255f).toInt().coerceIn(0, 255)
            val s = taille[i]
            c.save()
            c.rotate(angle[i], x[i], y[i])
            c.drawRect(x[i] - s, y[i] - s * 0.7f, x[i] + s, y[i] + s * 0.7f, p)
            c.restore()
        }
        c.restore()
    }

    private companion object {
        const val PESANTEUR = 60f
        /** Combien de temps un gravat posé met à s'effacer, en secondes. */
        const val EFFACE = 2.5f
    }
}

/**
 * Deux ou trois frégates en V arrondi qui tournent en larges cercles dans les
 * courants chauds, comme les vraies, en dérivant lentement avec le vent.
 * Elles planent presque tout le temps et donnent de loin en loin deux coups
 * d'ailes lents, chacune à son rythme (propriétaire, 2026-10-19). Le cercle
 * est vu de biais, donc aplati, et l'oiseau penche vers l'intérieur.
 */
private class Fregates(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val u = largeur / 100f
    private val n = 2 + (hasard() * 2f).toInt()
    private val cx = FloatArray(n) { zone.left + hasard() * largeur }
    private val cy = FloatArray(n) { zone.top + hauteur * (0.12f + hasard() * 0.22f) }
    private val rayon = FloatArray(n) { (9f + hasard() * 7f) * u }
    private val angle = FloatArray(n) { hasard() * 6.28f }
    private val tour = FloatArray(n) { (0.22f + hasard() * 0.15f) * (if (hasard() < 0.5f) 1f else -1f) }
    private val t = FloatArray(n) { (4.5f + hasard() * 2.5f) * u }
    private val derive = (0.8f + hasard() * 0.8f) * u * (if (hasard() < 0.5f) 1f else -1f)
    private val phase = FloatArray(n) { hasard() * 6.28f }
    private val periode = FloatArray(n) { 5f + hasard() * 3f }
    private val chemin = android.graphics.Path()
    private var temps = 0f

    override fun avancer(dt: Float) {
        temps += dt
        for (i in 0 until n) {
            angle[i] += tour[i] * dt
            cx[i] += derive * dt
            val marge = rayon[i] + t[i] * 1.5f
            if (cx[i] > zone.right + marge) cx[i] = zone.left - marge
            if (cx[i] < zone.left - marge) cx[i] = zone.right + marge
        }
    }

    /**
     * L'ouverture des ailes : 1 en vol plané, jusqu'à -0,55 au bas d'un coup
     * d'aile. Deux battements de 0,45 s par période, le reste plané.
     */
    private fun aile(i: Int): Float {
        val cycle = (temps + phase[i] * periode[i]) % periode[i]
        if (cycle > BATTEMENT) return 1f
        return 0.225f + 0.775f * cos(cycle / BATTEMENT * 2f * PI.toFloat() * 2f)
    }

    override fun dessiner(c: Canvas, p: Paint) {
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        p.color = COULEUR
        for (i in 0 until n) {
            // Sur son cercle, vu de biais ; l'aile intérieure plus basse.
            val xx = cx[i] + cos(angle[i]) * rayon[i]
            val yy = cy[i] + sin(angle[i]) * rayon[i] * 0.3f
            val roulis = 0.12f * (if (tour[i] > 0f) 1f else -1f) * (0.6f + 0.4f * sin(angle[i]))
            val ti = t[i]
            val k = aile(i)
            p.strokeWidth = ti * 0.11f
            chemin.rewind()
            chemin.moveTo(xx - ti, yy - ti * (0.35f * k + roulis))
            chemin.quadTo(xx - ti * 0.35f, yy - ti * 0.3f * k, xx, yy + ti * 0.1f)
            chemin.quadTo(xx + ti * 0.35f, yy - ti * 0.3f * k, xx + ti, yy - ti * (0.35f * k - roulis))
            c.drawPath(chemin, p)
        }
        p.style = Paint.Style.FILL
    }

    private companion object {
        const val COULEUR = 0xD91E1A22.toInt()
        const val BATTEMENT = 0.9f
    }
}

/**
 * Un colibri qui butine : il file d'une fleur à l'autre en un éclair, puis
 * reste suspendu devant, ailes en battement flou. Les fleurs sont celles des
 * balisiers peints au premier plan, à gauche et à droite.
 */
private class Colibri(zone: RectF, graine: Int) : Ambiance(zone, graine) {
    private val u = largeur / 100f
    private val cibles = arrayOf(
        floatArrayOf(0.12f, 0.74f), floatArrayOf(0.86f, 0.74f), floatArrayOf(0.5f, 0.42f), floatArrayOf(0.3f, 0.6f)
    )
    private var vers = 0
    private var trajet = 1f
    private var duree = 0.45f
    private var attente = 1f + hasard()
    private var temps = 0f
    private var x = zone.left + cibles[0][0] * largeur
    private var y = zone.top + cibles[0][1] * hauteur
    private var depX = x
    private var depY = y
    private var arrX = x
    private var arrY = y
    private var regard = 1f
    /** Effrayé par une secousse : il a filé hors de la fenêtre et attend d'y revenir. */
    private var dehors = false

    /** Part de là où il est vers ([bx], [by]), en [d] secondes. */
    private fun partir(bx: Float, by: Float, d: Float) {
        depX = x; depY = y; arrX = bx; arrY = by
        duree = d
        trajet = 0f
    }

    /** Une secousse l'effraie : il file d'un trait hors de la fenêtre, par le haut, et y reste un moment. */
    override fun secouer(force: Float) {
        if (dehors) return
        dehors = true
        val gauche = x < zone.left + largeur / 2f
        partir(zone.left + (if (gauche) -0.12f else 1.12f) * largeur, zone.top + 0.04f * hauteur, 0.3f)
        attente = 2.5f + hasard() * 1.5f
    }

    override fun avancer(dt: Float) {
        temps += dt
        if (trajet < 1f) {
            trajet = (trajet + dt / duree).coerceAtMost(1f)
            val e = 1f - (1f - trajet) * (1f - trajet)
            x = depX + (arrX - depX) * e
            y = depY + (arrY - depY) * e - sin(e * PI.toFloat()) * 6f * u
            regard = if (arrX >= depX) 1f else -1f
        } else {
            attente -= dt
            if (attente <= 0f) {
                // D'une fleur à une autre ; au retour de sa fuite, vers n'importe laquelle.
                var suivant = (hasard() * cibles.size).toInt().coerceAtMost(cibles.size - 1)
                if (suivant == vers && !dehors) suivant = (suivant + 1) % cibles.size
                vers = suivant
                partir(zone.left + cibles[vers][0] * largeur, zone.top + cibles[vers][1] * hauteur, if (dehors) 0.8f else 0.45f)
                dehors = false
                attente = 1.2f + hasard() * 1.8f
            }
        }
    }

    override fun dessiner(c: Canvas, p: Paint) {
        p.shader = null
        p.style = Paint.Style.FILL
        // Le vol stationnaire : un tremblement de quelques dixièmes d'unité.
        val fx = x + sin(temps * 9f) * 0.25f * u
        val fy = y + sin(temps * 6.5f) * 0.35f * u
        val l = 1.6f * u
        // Les ailes : un voile qui bat trop vite pour être vu net.
        val battement = 0.55f + 0.45f * abs(sin(temps * 40f))
        p.color = AILE
        p.alpha = 120
        c.drawOval(fx - l * 0.5f, fy - l * 1.3f * battement, fx + l * 0.3f, fy, p)
        p.alpha = 255
        p.color = CORPS
        c.drawOval(fx - l * 0.75f, fy - l * 0.3f, fx + l * 0.75f, fy + l * 0.3f, p)
        c.drawCircle(fx + regard * l * 0.7f, fy - l * 0.25f, l * 0.3f, p)
        p.color = GORGE
        c.drawCircle(fx + regard * l * 0.55f, fy, l * 0.18f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = l * 0.12f
        p.color = CORPS
        c.drawLine(fx + regard * l * 0.95f, fy - l * 0.25f, fx + regard * l * 1.9f, fy - l * 0.05f, p)
        p.style = Paint.Style.FILL
    }

    private companion object {
        const val CORPS = 0xFF1F5A3C.toInt()
        const val GORGE = 0xFF8E2A6A.toInt()
        const val AILE = 0xFFE6F0EA.toInt()
    }
}

/** Le papier kraft des pièces découpées (voir [Peintre.peint] dans [Paysages]). */
private const val KRAFT = 0xFFB08A5A.toInt()

/** L'ombre d'une pièce de papier : le bleu nuit des ombres de carton. */
private const val OMBRE_PAPIER = 0xFF0B1020.toInt()

/** La nervure d'une feuille de papier. */
private const val NERVURE = 0xFF5A3214.toInt()
