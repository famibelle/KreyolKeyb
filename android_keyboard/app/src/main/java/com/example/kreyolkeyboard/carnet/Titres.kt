package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import com.example.kreyolkeyboard.R

/**
 * Les titres de la collection, montrés dans Mäi Lëtzebuergesch.
 *
 * Repris des titres de profil de Kyara, avec les règles du carnet : un titre
 * se gagne en jouant, jamais en revenant un jour donné, et **un titre gagné
 * reste** (noté sur le téléphone), même si la carte qui l'a valu a été cédée
 * depuis. Les titres à venir se montrent avec ce qu'il faut faire : rien de
 * caché, rien à deviner.
 */
enum class Titre(val emoji: String, @StringRes val nom: Int, @StringRes val condition: Int) {
    PREMIERE_CARTE("🌱", R.string.titre_premiere_carte, R.string.titre_premiere_carte_cond),
    PETITE_COLLECTION("📗", R.string.titre_petite_collection, R.string.titre_petite_collection_cond),
    BELLE_COLLECTION("📚", R.string.titre_belle_collection, R.string.titre_belle_collection_cond),
    GRANDE_COLLECTION("🏛️", R.string.titre_grande_collection, R.string.titre_grande_collection_cond),
    MAIN_HEUREUSE("🍀", R.string.titre_main_heureuse, R.string.titre_main_heureuse_cond),
    QUATRE_RARETES("💎", R.string.titre_quatre_raretes, R.string.titre_quatre_raretes_cond),
    SERIE_COMPLETE("🏅", R.string.titre_serie_complete, R.string.titre_serie_complete_cond),
    TOUR_DES_JEUX("🎲", R.string.titre_tour_des_jeux, R.string.titre_tour_des_jeux_cond),
    CADEAU("🎁", R.string.titre_cadeau, R.string.titre_cadeau_cond);
    // Pas de « Carte en papier » ni de « Calendrier complet » : la carte
    // imprimée et l'Adventskalenner sont restés au clavier luxembourgeois.
}

object Titres {
    private const val PREFS = "carnet_titres"
    private const val CLE = "obtenus"

    /**
     * Les titres gagnés : ceux que le carnet vaut aujourd'hui, plus ceux déjà
     * notés. Lit les rangs de fréquence (1,27 Mo) : **hors du fil principal**.
     */
    fun obtenus(context: Context): Set<Titre> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val notes = prefs.getStringSet(CLE, emptySet()).orEmpty()
            .mapNotNull { n -> Titre.values().firstOrNull { it.name == n } }.toSet()
        val cartes = Carnet.cartes(context)
        val jeux = cartes.flatMapTo(HashSet()) { it.jeux }
        val raretes = if (cartes.isEmpty()) emptySet()
        else cartes.mapTo(HashSet()) { Carnet.rarete(context, it) }
        val n = cartes.size
        val maintenant = buildSet {
            if (n >= 1) add(Titre.PREMIERE_CARTE)
            if (n >= 25) add(Titre.PETITE_COLLECTION)
            if (n >= 100) add(Titre.BELLE_COLLECTION)
            if (n >= 500) add(Titre.GRANDE_COLLECTION)
            if (Rarete.TRES_RARE in raretes) add(Titre.MAIN_HEUREUSE)
            if (raretes.size == Rarete.values().size) add(Titre.QUATRE_RARETES)
            if (Series.nombreFetees(context) > 0) add(Titre.SERIE_COMPLETE)
            if (jeux.containsAll(JeuCarte.JEUX)) add(Titre.TOUR_DES_JEUX)
            if (JeuCarte.CADEAU in jeux) add(Titre.CADEAU)
        }
        val tous = notes + maintenant
        if (tous != notes) prefs.edit().putStringSet(CLE, tous.mapTo(HashSet()) { it.name }).apply()
        return tous
    }

    /**
     * La section de « Kréyòl an mwen » : un titre et une grille de deux
     * colonnes, remplie quand les titres sont calculés.
     */
    fun section(context: Context): LinearLayout {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val section = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(16f), dp(20f), dp(16f))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(24f)) }
        }
        val entete = TextView(context).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#212121"))
            text = context.getString(R.string.titres_titre, 0, Titre.values().size)
        }
        section.addView(entete)
        section.addView(TextView(context).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#757575"))
            text = context.getString(R.string.titres_legende)
            setPadding(0, dp(2f), 0, dp(10f))
        })
        val grille = GridLayout(context).apply { columnCount = 2 }
        section.addView(grille, LinearLayout.LayoutParams(-1, -2))

        fun remplir(obtenus: Set<Titre>) {
            entete.text = context.getString(R.string.titres_titre, obtenus.size, Titre.values().size)
            grille.removeAllViews()
            // Les titres gagnés d'abord, dans l'ordre de la liste.
            Titre.values().sortedBy { it !in obtenus }.forEach { t ->
                val gagne = t in obtenus
                grille.addView(LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(dp(8f), dp(10f), dp(8f), dp(10f))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(12f).toFloat()
                        setColor(if (gagne) 0xFFFFF3D6.toInt() else 0xFFF5F5F5.toInt())
                        setStroke(dp(1f), if (gagne) 0xFFE0B85C.toInt() else 0xFFE0E0E0.toInt())
                    }
                    layoutParams = GridLayout.LayoutParams(
                        GridLayout.spec(GridLayout.UNDEFINED, GridLayout.FILL),
                        GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    ).apply { width = 0; setMargins(dp(4f), dp(4f), dp(4f), dp(4f)) }
                    contentDescription = context.getString(t.nom) + ". " + context.getString(t.condition)
                    addView(TextView(context).apply {
                        text = if (gagne) t.emoji else "🔒"
                        textSize = 24f
                        gravity = Gravity.CENTER
                        alpha = if (gagne) 1f else 0.5f
                    })
                    addView(TextView(context).apply {
                        text = context.getString(t.nom)
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        gravity = Gravity.CENTER
                        setTextColor(if (gagne) Color.parseColor("#5D4037") else Color.parseColor("#9E9E9E"))
                    })
                    addView(TextView(context).apply {
                        text = context.getString(t.condition)
                        textSize = 12f
                        gravity = Gravity.CENTER
                        setTextColor(Color.parseColor(if (gagne) "#795548" else "#9E9E9E"))
                    })
                })
            }
        }
        remplir(emptySet())
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val obtenus = runCatching { obtenus(context) }.getOrDefault(emptySet())
            principal.post { remplir(obtenus) }
        }.start()
        return section
    }
}
