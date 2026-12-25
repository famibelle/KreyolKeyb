package com.example.kreyolkeyboard

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Le magazine *Klavyé Kréyòl* dans l'application : la liste des numéros parus,
 * leur téléchargement, et leur lecture hors ligne.
 *
 * **C'est le seul endroit de l'application qui touche au réseau**, et
 * `INTERNET` n'est déclarée que pour lui (choix du propriétaire, 2026-12-24).
 * Le clavier n'appelle rien : dictionnaires, n-grammes, gloses et carnet sont
 * dans l'appareil, et rien de ce qui est tapé ne sort. Un téléchargement part
 * à la demande, sur un toucher, vers `famibelle.github.io` et nulle part
 * ailleurs ; il n'envoie aucune donnée, pas même un identifiant.
 *
 * Ce qui descend, ce sont **les pages en images**, celles que lit déjà
 * `docs/feuilleter.html` : 147 Ko la page, environ 3 Mo le numéro, contre 15 à
 * 22 Mo pour le même numéro en PDF. Elles vont dans `filesDir/magazine/<id>/`,
 * que les deux fichiers de règles de sauvegarde laissent sur le téléphone :
 * le transfert d'appareil n'inclut que les préférences, donc un numéro ne
 * voyage pas, et le nuage ne reçoit rien.
 *
 * La liste et les couvertures (138 Ko) sont dans l'APK, écrites par
 * `scripts/generate_magazine_asset.py` depuis la table `NUMEROS` de
 * `docs/feuilleter.html` ; `magazine/fabriquer.py --site` l'appelle, car une
 * liste que seul un pas séparé tiendrait à jour vieillirait.
 */
object Magazine {

    private const val TAG = "Magazine"
    private const val ACTIF = "magazine.json"

    /** Un numéro paru. [cle] est l'ancre de la page du site, pas le dossier. */
    data class Numero(
        val id: String,
        val cle: String,
        val niveau: String,
        val titre: String,
        val numero: String,
        val pages: Int
    ) {
        /**
         * « n° 4 · 20 pages », la ligne sous le titre. Le niveau n'y est pas :
         * il est sur le jeton de kraft juste au-dessus, et une ligne qui le
         * répète fait lire deux fois la même chose.
         */
        fun sousTitre(): String =
            listOf(numero, "$pages pages").filter { it.isNotEmpty() }.joinToString(" · ")

        /** Ce que lit TalkBack, où le jeton et la ligne se suivent : le niveau y est. */
        fun annonce(): String = "$titre, $niveau, ${sousTitre()}"
    }

    private var liste: List<Numero>? = null
    private var site: String = "https://famibelle.github.io/KreyolKeyb/"

    /**
     * Les numéros, du plus récent au plus ancien, dans l'ordre du site.
     * Lit l'actif une fois ; à appeler hors du fil principal la première fois.
     */
    @Synchronized
    fun numeros(ctx: Context): List<Numero> {
        liste?.let { return it }
        val lus = ArrayList<Numero>()
        try {
            val racine = JSONObject(
                ctx.assets.open(ACTIF).bufferedReader().use { it.readText() }
            )
            site = racine.optString("site", site)
            val tableau = racine.getJSONArray("numeros")
            for (i in 0 until tableau.length()) {
                val o = tableau.getJSONObject(i)
                lus += Numero(
                    id = o.getString("id"),
                    cle = o.getString("cle"),
                    niveau = o.getString("niveau"),
                    titre = o.getString("titre"),
                    numero = o.optString("numero"),
                    pages = o.getInt("pages")
                )
            }
        } catch (e: Exception) {
            // Un actif absent ou tronqué laisse l'écran vide et dit pourquoi,
            // plutôt que de faire tomber l'onglet d'accueil.
            Log.e(TAG, "liste des numéros illisible", e)
        }
        liste = lus
        return lus
    }

    /** La couverture en vignette, ou `null` si l'actif manque. */
    fun couverture(ctx: Context, n: Numero): Bitmap? = try {
        ctx.assets.open("magazine/${n.id}.webp").use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        Log.e(TAG, "couverture absente : ${n.id}", e)
        null
    }

    /**
     * La page qui fait feuilleter le numéro. Le référent dit d'où vient la
     * visite, comme les codes imprimés du magazine le font déjà.
     */
    fun adresseLecture(n: Numero): String =
        "${site}feuilleter.html?depuis=application#${n.cle}"

    /** Le PDF à imprimer, le même fichier que celui du site. */
    fun adressePdf(n: Numero): String =
        "${site}magazine/klavye-kreyol-${n.id}.pdf"

    /** L'adresse d'une page, telle que la page du site la compose aussi. */
    fun adressePage(n: Numero, page: Int): String =
        "${site}magazine/pages/${n.id}/${if (page < 10) "0" else ""}$page.webp"

    /** Le dossier d'un numéro sur le téléphone. */
    fun dossier(ctx: Context, n: Numero): File = File(File(ctx.filesDir, "magazine"), n.id)

    /** Le fichier d'une page, qu'elle soit là ou non. */
    fun fichierPage(ctx: Context, n: Numero, page: Int): File =
        File(dossier(ctx, n), (if (page < 10) "0" else "") + page + ".webp")

    /**
     * Un numéro est là quand **toutes** ses pages y sont. Un téléchargement
     * coupé en route laisse un dossier à moitié plein : le dire « téléchargé »
     * ouvrirait un magazine troué.
     */
    fun estTelecharge(ctx: Context, n: Numero): Boolean =
        (1..n.pages).all { fichierPage(ctx, n, it).length() > 0 }

    /** Ce que le numéro occupe sur le téléphone, en octets. */
    fun poidsSurLeTelephone(ctx: Context, n: Numero): Long =
        dossier(ctx, n).listFiles()?.sumOf { it.length() } ?: 0L

    /** « 2,8 Mo », pour une ligne de la liste. */
    fun enMo(octets: Long): String =
        String.format(Locale.FRANCE, "%.1f Mo", octets / 1048576.0)

    /** Efface un numéro du téléphone. Le site le garde, il se reprend. */
    fun effacer(ctx: Context, n: Numero): Boolean =
        dossier(ctx, n).listFiles()?.all { it.delete() } != false && dossier(ctx, n).delete()

    /**
     * Télécharge les pages manquantes, une par une, en appelant [avance] après
     * chacune. À lancer sur un fil : la méthode bloque.
     *
     * Chaque page descend dans un fichier temporaire renommé une fois complet
     * (`.part`), sinon une coupure de réseau laisserait une image tronquée que
     * [estTelecharge] compterait comme bonne. La reprise est gratuite : les
     * pages déjà là ne sont pas redemandées.
     */
    fun telecharger(ctx: Context, n: Numero, avance: (Int, Int) -> Unit): Boolean {
        val dossier = dossier(ctx, n)
        if (!dossier.exists() && !dossier.mkdirs()) {
            Log.e(TAG, "dossier impossible : ${dossier.path}")
            return false
        }
        for (page in 1..n.pages) {
            val cible = fichierPage(ctx, n, page)
            if (cible.length() > 0) { avance(page, n.pages); continue }
            val part = File(cible.path + ".part")
            try {
                val lien = URL(adressePage(n, page))
                val co = (lien.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 20000
                    requestMethod = "GET"
                }
                try {
                    if (co.responseCode != 200) {
                        Log.e(TAG, "page $page : HTTP ${co.responseCode}")
                        return false
                    }
                    co.inputStream.use { entree ->
                        part.outputStream().use { sortie -> entree.copyTo(sortie, 16384) }
                    }
                } finally {
                    co.disconnect()
                }
                if (part.length() <= 0 || !part.renameTo(cible)) {
                    part.delete()
                    return false
                }
            } catch (e: Exception) {
                Log.e(TAG, "page $page de ${n.id} non téléchargée", e)
                part.delete()
                return false
            }
            avance(page, n.pages)
        }
        return true
    }

    /** La page d'un numéro téléchargé, décodée depuis le téléphone. */
    fun page(ctx: Context, n: Numero, page: Int): Bitmap? = try {
        BitmapFactory.decodeFile(fichierPage(ctx, n, page).path)
    } catch (e: Exception) {
        Log.e(TAG, "page $page illisible", e)
        null
    }

    // ------------------------------------------------------------------
    // La mémoire de lecture (27.20.0)
    //
    // Deux choses, et rien de plus : la page où l'on s'est arrêté dans chaque
    // numéro, et le fait qu'un numéro ait été ouvert au moins une fois. La
    // première fait la carte « Reprendre » de l'accueil, la seconde fait
    // taire la pastille « Nouveau » quand elle a cessé d'être vraie.
    //
    // Elles vivent dans `kreyol_accueil_prefs`, à côté du dernier jeu joué,
    // et pour la même raison : c'est une trace d'usage. `data_extraction_rules.xml`
    // en exclut le fichier du transfert d'appareil, et les deux fichiers de
    // règles ferment le nuage ; `BackupRulesTest` le vérifie. Rien ne sort
    // du téléphone, pas même vers un autre téléphone.
    // ------------------------------------------------------------------

    private const val PREFS_LECTURE = "kreyol_accueil_prefs"
    private const val CLE_DERNIER = "magazine_dernier_lu"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS_LECTURE, Context.MODE_PRIVATE)

    /** Ce qu'on sait d'une lecture commencée. */
    data class Lecture(val numero: Numero, val page: Int) {
        /** La part du numéro déjà tournée, de 0 à 1, pour la barre d'avancement. */
        val avance: Float get() = (page.toFloat() / numero.pages).coerceIn(0f, 1f)

        /** Vrai quand il reste des pages à lire : sinon il n'y a rien à reprendre. */
        val aReprendre: Boolean get() = page in 1 until numero.pages
    }

    /**
     * Note la page ouverte, et que ce numéro a été ouvert.
     *
     * Appelée à chaque page tournée : c'est un `apply()`, donc une écriture
     * asynchrone, et la valeur écrasée est toujours celle du même numéro.
     */
    fun noterLecture(ctx: Context, n: Numero, page: Int) {
        prefs(ctx).edit()
            .putString(CLE_DERNIER, n.id)
            .putInt("magazine_page_${n.id}", page)
            .putBoolean("magazine_ouvert_${n.id}", true)
            .apply()
    }

    /** La page où l'on s'est arrêté dans ce numéro, 0 s'il n'a jamais été ouvert. */
    fun pageLue(ctx: Context, n: Numero): Int = prefs(ctx).getInt("magazine_page_${n.id}", 0)

    /** Vrai si ce numéro a déjà été ouvert : la pastille « Nouveau » s'éteint alors. */
    fun estOuvert(ctx: Context, n: Numero): Boolean =
        prefs(ctx).getBoolean("magazine_ouvert_${n.id}", false)

    /**
     * Le dernier numéro ouvert, avec sa page, ou `null` si aucun ne l'a été
     * ou si celui-là est fini.
     *
     * Un numéro lu jusqu'au bout ne se « reprend » pas : l'accueil revient
     * alors à la couverture du mois.
     */
    fun derniereLecture(ctx: Context): Lecture? {
        val id = prefs(ctx).getString(CLE_DERNIER, null) ?: return null
        val n = numeros(ctx).firstOrNull { it.id == id } ?: return null
        return Lecture(n, pageLue(ctx, n)).takeIf { it.aReprendre }
    }

    /**
     * Ouvre une adresse dans le navigateur du téléphone. `NEW_TASK` parce que
     * l'écran est un dialogue : sans lui, la page s'ouvrirait dans la pile de
     * l'application et le retour ramènerait sur un écran vide.
     */
    fun ouvrir(ctx: Context, adresse: String): Boolean = try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(adresse))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    } catch (e: Exception) {
        Log.e(TAG, "aucun navigateur pour $adresse", e)
        false
    }
}
