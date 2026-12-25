package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment

/**
 * L'écran « Magazine » : les numéros parus, le dernier en tête, qu'on
 * télécharge d'un toucher pour les lire ensuite hors ligne.
 *
 * Plein écran comme [SettingsActivity.SommaireAide], sur le carton de la
 * coque : une page est un objet posé sur une table, pas un formulaire. Le
 * niveau est un jeton de kraft, qui se lit sans la couleur ; le vert
 * Potomitan est le seul aplat, sur la seule action de l'écran.
 *
 * **Un numéro qui n'est pas sur le téléphone porte un petit nuage**
 * (`ic_nuage`, demandé par le propriétaire le 2026-12-24), celui qui y est
 * porte le chevron des pages qui s'ouvrent. L'état se lit donc sans lire :
 * le nuage dit « il est ailleurs », le chevron « il est là ». Rien n'est
 * téléchargé sans un toucher, et un appui long efface un numéro.
 *
 * Les couvertures (138 Ko dans l'APK) se décodent sur un fil : douze images
 * décodées pendant que l'écran s'ouvre feraient sauter des trames, et les
 * places creusées évitent que la liste bouge quand elles arrivent.
 *
 * **Sur une tablette, la page est tenue à la colonne de lecture**
 * ([LargeurLecture.margeFenetre]), comme les écrans de texte de l'onglet
 * Dékolaj. Étalée sur les 1 280 dp d'une tablette couchée, la liste rejetait
 * le petit nuage à l'autre bout de la table, à plus de mille points du titre
 * qu'il concerne, et la couverture du dernier numéro devenait un timbre collé
 * au bord d'une carte vide. Vu sur l'émulateur 10 pouces le 2026-12-25.
 */
class EcranMagazine : DialogFragment() {

    /** Une ligne de la liste, avec ce qu'il faut pour la remettre à jour. */
    private class Ligne(
        val numero: Magazine.Numero,
        val sousTitre: TextView,
        val nuage: ImageView,
        val chevron: TextView
    )

    private val images = HashMap<String, ImageView>()
    private val lignes = HashMap<String, Ligne>()
    private val enCours = HashSet<String>()
    private var carteUne: Magazine.Numero? = null
    private var boutonUne: TextView? = null
    private var sousTitreUne: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        fun dp(v: Float) = Matiere.dp(ctx, v)
        val encre = Matiere.couleur(Matiere.ENCRE)
        val attenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)

        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
        }


        // Bord à bord (Android 15+) : la fenêtre du dialogue passe sous la
        // barre d'état et sous celle de navigation. Sans ces encarts, le titre
        // se superpose à l'heure, vu sur l'émulateur le 2026-12-25.
        val colonneLecture = LargeurLecture.margeFenetre(ctx)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(colonne) { vue, encarts ->
            val barres = encarts.getInsets(
                androidx.core.view.WindowInsetsCompat.Type.systemBars() or
                    androidx.core.view.WindowInsetsCompat.Type.displayCutout()
            )
            vue.setPadding(
                barres.left + colonneLecture, barres.top,
                barres.right + colonneLecture, barres.bottom
            )
            encarts
        }
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4f), dp(8f), dp(16f), dp(4f))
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
                text = "Magazine"
                textSize = 22f
                setTypeface(null, Typeface.BOLD)
                setTextColor(encre)
            })
        })

        val liste = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12f), 0, dp(12f), dp(16f))
        }
        colonne.addView(ScrollView(ctx).apply {
            isVerticalScrollBarEnabled = false
            addView(liste)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        })

        val numeros = Magazine.numeros(ctx)
        if (numeros.isEmpty()) {
            liste.addView(TextView(ctx).apply {
                text = "Les numéros ne sont pas lisibles sur ce téléphone. " +
                    "Ils restent tous sur le site, à la page Magazine."
                textSize = 15f
                setTextColor(encre)
                setPadding(dp(8f), dp(20f), dp(8f), 0)
            })
            return colonne
        }

        liste.addView(Matiere.surtitre(ctx, "Le dernier numéro").apply {
            setPadding(dp(6f), dp(4f), dp(6f), 0)
        })
        liste.addView(carteDeUne(numeros.first()))

        liste.addView(Matiere.surtitre(ctx, "Tous les numéros").apply {
            setPadding(dp(6f), dp(10f), dp(6f), 0)
        })
        val pile = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = Matiere.papier(ctx, 16f)
            setPadding(0, dp(4f), 0, dp(4f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10f) }
        }
        numeros.drop(1).forEachIndexed { i, n ->
            if (i > 0) pile.addView(View(ctx).apply {
                setBackgroundColor(Matiere.couleur(Matiere.FILET))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1f)
                ).apply { setMargins(dp(14f), 0, dp(14f), 0) }
            })
            pile.addView(ligne(n))
        }
        liste.addView(pile)

        liste.addView(TextView(ctx).apply {
            text = "Le magazine est gratuit. Un numéro téléchargé se lit ensuite " +
                "sans réseau ; appui long sur un numéro pour l'effacer du téléphone. " +
                "Le clavier, lui, n'a jamais besoin d'Internet."
            textSize = 13f
            setTextColor(attenuee)
            setPadding(dp(8f), 0, dp(8f), dp(4f))
        })

        // Les couvertures arrivent après coup, à leur place déjà creusée.
        Thread {
            val chargees = numeros.mapNotNull { n ->
                Magazine.couverture(ctx, n)?.let { n.id to it }
            }.toMap()
            val vue = view ?: return@Thread
            vue.post {
                if (!isAdded) return@post
                for ((id, image) in chargees) images[id]?.poser(image)
            }
        }.start()

        return colonne
    }

    override fun onResume() {
        super.onResume()
        // Un numéro a pu être effacé, ou son téléchargement fini ailleurs.
        carteUne?.let { majUne(it) }
        for (l in lignes.values) if (l.numero.id !in enCours) majLigne(l)
    }

    /** Pose la couverture et retire le fond creusé qui tenait sa place. */
    private fun ImageView.poser(image: Bitmap) {
        setImageBitmap(image)
        background = null
    }

    /** La carte du dernier numéro : la couverture en grand, une seule action. */
    private fun carteDeUne(n: Magazine.Numero): View {
        val ctx = requireContext()
        fun dp(v: Float) = Matiere.dp(ctx, v)
        val encre = Matiere.couleur(Matiere.ENCRE)
        val attenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)

        carteUne = n
        val carte = Matiere.carte(ctx, 14f)
        val haut = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }
        haut.addView(ImageView(ctx).apply {
            background = Matiere.creux(ctx, 4f)
            scaleType = ImageView.ScaleType.FIT_XY
            contentDescription = "Couverture : ${n.titre}"
            layoutParams = LinearLayout.LayoutParams(dp(78f), dp(110f))
                .apply { rightMargin = dp(12f) }
            images[n.id] = this
        })
        val texte = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        texte.addView(jeton(n.niveau))
        texte.addView(TextView(ctx).apply {
            text = n.titre
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            setPadding(0, dp(4f), 0, 0)
        })
        val sous = TextView(ctx).apply {
            textSize = 13f
            setTextColor(attenuee)
            setPadding(0, dp(2f), 0, dp(8f))
        }
        sousTitreUne = sous
        texte.addView(sous)
        val bouton = TextView(ctx).apply {
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = Matiere.pilule(ctx, "#27864D", 24f)
            setPadding(dp(26f), dp(10f), dp(26f), dp(10f))
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { toucher(n) }
        }
        boutonUne = bouton
        texte.addView(bouton)
        texte.addView(TextView(ctx).apply {
            text = "PDF à imprimer ›"
            textSize = 13f
            setTextColor(Color.parseColor("#1565C0"))   // 5,42:1 sur le papier
            isClickable = true
            isFocusable = true
            setPadding(dp(2f), dp(10f), dp(8f), dp(2f))
            setOnClickListener { imprimer(n) }
        })
        haut.addView(texte)
        carte.addView(haut)
        // Le dernier numéro s'efface comme les autres : la carte du haut est
        // une ligne de la liste en plus grand, pas une exception.
        carte.isLongClickable = true
        carte.setOnLongClickListener { proposerEffacement(n); true }
        majUne(n)
        return carte
    }

    /** Une ligne de la pile : couverture, niveau, titre, et sa marque d'état. */
    private fun ligne(n: Magazine.Numero): View {
        val ctx = requireContext()
        fun dp(v: Float) = Matiere.dp(ctx, v)
        val encre = Matiere.couleur(Matiere.ENCRE)
        val attenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)

        val sous = TextView(ctx).apply {
            textSize = 12.5f
            setTextColor(attenuee)
            setPadding(0, dp(3f), 0, 0)
        }
        // Les deux marques existent toutes les deux, une seule se montre :
        // le nuage (« il est sur le site ») ou le chevron (« il s'ouvre »).
        val nuage = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_nuage)
            layoutParams = LinearLayout.LayoutParams(dp(24f), dp(24f))
                .apply { leftMargin = dp(8f) }
            contentDescription = "À télécharger"
        }
        val chevron = TextView(ctx).apply {
            text = "›"
            textSize = 20f
            setTextColor(attenuee)
            setPadding(dp(8f), 0, 0, 0)
        }
        val ligne = Ligne(n, sous, nuage, chevron)
        lignes[n.id] = ligne

        return LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64f)
            setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
            isClickable = true
            isFocusable = true
            contentDescription = n.annonce()
            addView(ImageView(ctx).apply {
                background = Matiere.creux(ctx, 3f)
                scaleType = ImageView.ScaleType.FIT_XY
                layoutParams = LinearLayout.LayoutParams(dp(34f), dp(48f))
                    .apply { rightMargin = dp(12f) }
                images[n.id] = this
            })
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(jeton(n.niveau))
                    addView(TextView(ctx).apply {
                        text = n.titre
                        textSize = 16f
                        setTextColor(encre)
                        setPadding(dp(8f), 0, 0, 0)
                    })
                })
                addView(sous)
            })
            addView(nuage)
            addView(chevron)
            setOnClickListener { toucher(n) }
            setOnLongClickListener { proposerEffacement(n); true }
            majLigne(ligne)
        }
    }

    /** Le niveau en jeton de kraft : le blanc y fait 7,61:1. */
    private fun jeton(niveau: String): View = TextView(requireContext()).apply {
        text = niveau
        textSize = 11f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = Matiere.pilule(context, Matiere.KRAFT, 10f)
        val h = Matiere.dp(context, 9f)
        val v = Matiere.dp(context, 3f)
        setPadding(h, v, h, v)
        // Sans cela, dans une colonne, le jeton s'étire sur toute la largeur.
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    // ----- les états -----------------------------------------------------

    /** Le poids annoncé avant de télécharger : une page pèse environ 147 Ko. */
    private fun poidsAnnonce(n: Magazine.Numero): String =
        Magazine.enMo(n.pages * 147L * 1024L)

    private fun majUne(n: Magazine.Numero) {
        val ctx = context ?: return
        val la = Magazine.estTelecharge(ctx, n)
        boutonUne?.text = if (la) "Lire" else "Télécharger"
        sousTitreUne?.text = when {
            n.id in enCours -> sousTitreUne?.text ?: n.sousTitre()
            la -> "${n.sousTitre()} · sur le téléphone"
            else -> "${n.sousTitre()} · ${poidsAnnonce(n)} à télécharger"
        }
    }

    private fun majLigne(l: Ligne) {
        val ctx = context ?: return
        val la = Magazine.estTelecharge(ctx, l.numero)
        l.sousTitre.text =
            if (la) "${l.numero.sousTitre()} · sur le téléphone"
            else "${l.numero.sousTitre()} · ${poidsAnnonce(l.numero)}"
        l.nuage.visibility = if (la) View.GONE else View.VISIBLE
        l.chevron.visibility = if (la) View.VISIBLE else View.GONE
    }

    private fun progres(n: Magazine.Numero, fait: Int, total: Int) {
        val texte = "Téléchargement… $fait / $total"
        if (n.id == carteUne?.id) sousTitreUne?.text = texte
        lignes[n.id]?.sousTitre?.text = texte
    }

    // ----- les actions ---------------------------------------------------

    /** Un toucher : ouvrir si le numéro est là, le faire venir sinon. */
    private fun toucher(n: Magazine.Numero) {
        val ctx = context ?: return
        if (n.id in enCours) return
        if (Magazine.estTelecharge(ctx, n)) {
            LecteurMagazine.pour(n).show(parentFragmentManager, "lecture")
            return
        }
        enCours += n.id
        progres(n, 0, n.pages)
        if (n.id == carteUne?.id) boutonUne?.text = "…"
        Thread {
            val ok = Magazine.telecharger(ctx, n) { fait, total ->
                view?.post { if (isAdded) progres(n, fait, total) }
            }
            view?.post {
                enCours -= n.id
                if (!isAdded) return@post
                carteUne?.let { majUne(it) }
                lignes[n.id]?.let { majLigne(it) }
                if (ok) LecteurMagazine.pour(n).show(parentFragmentManager, "lecture")
                else Toast.makeText(
                    requireContext(),
                    "Le numéro n'a pas pu être téléchargé en entier. " +
                        "Vérifiez la connexion et touchez-le à nouveau.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.start()
    }

    private fun proposerEffacement(n: Magazine.Numero) {
        val ctx = context ?: return
        if (!Magazine.estTelecharge(ctx, n) || n.id in enCours) return
        // Le cadre du dialogue suit le thème du système, qui donne un gris
        // sombre au milieu d'un écran de papier (vu sur l'émulateur le
        // 2026-12-25, en thème clair). Même remède qu'ailleurs dans
        // l'application : on pose le papier dessous.
        val dedans = LinearLayout(requireActivity()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.PAPIER))
            val m = Matiere.dp(context, 22f)
            setPadding(m, m, m, Matiere.dp(context, 8f))
            addView(TextView(context).apply {
                text = n.titre
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
            })
            addView(TextView(context).apply {
                text = "Effacer ce numéro du téléphone ? Il libère " +
                    "${Magazine.enMo(Magazine.poidsSurLeTelephone(ctx, n))} " +
                    "et reste disponible : vous pourrez le reprendre."
                textSize = 15f
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setPadding(0, Matiere.dp(context, 10f), 0, 0)
            })
        }
        AlertDialog.Builder(requireActivity())
            .setView(dedans)
            .setPositiveButton("Effacer") { _, _ ->
                Magazine.effacer(ctx, n)
                carteUne?.let { majUne(it) }
                lignes[n.id]?.let { majLigne(it) }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun imprimer(n: Magazine.Numero) {
        if (!Magazine.ouvrir(requireContext(), Magazine.adressePdf(n))) {
            Toast.makeText(
                requireContext(),
                "Aucun navigateur sur ce téléphone pour ouvrir le PDF.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
