package com.example.kreyolkeyboard

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

/**
 * La lecture d'un numéro téléchargé, page à page, sans réseau.
 *
 * Elle suit la page du site (`docs/feuilleter.html`), faite pour quelqu'un de
 * peu à l'aise avec un téléphone : on tourne les pages du doigt, deux grosses
 * pastilles font la même chose pour qui préfère viser, et un « ‹ » revient.
 * Rien d'autre : pas de sommaire, pas de réglage, pas de signet.
 *
 * **Tout se fait au doigt** (demande du propriétaire, 2026-12-25) : glisser
 * pour tourner, pincer pour agrandir, double toucher pour agrandir d'un coup,
 * et un pincement qui referme pour sortir du plein écran.
 *
 * **Debout une page, couché la double page.** Ce n'est plus la taille de
 * l'écran qui décide mais la façon dont on le tient : une tablette tenue
 * debout montre une page en grand, couchée elle ouvre le numéro comme un vrai
 * magazine, avec le pliage du site : la couverture seule, puis 2-3, 4-5, et la
 * dernière seule si elle tombe impaire. La rotation refait l'écran, et la page
 * ouverte est retrouvée.
 *
 * **Le glissement est celui d'un [ViewPager2]**, pas une animation écrite à la
 * main : il suit le doigt, s'arrête où il faut, se lance d'une chiquenaude et
 * sait se laisser déborder par une page agrandie. Son prix est en mémoire :
 * une page pèse 1 405 × 1 988 pixels, soit 11 Mo une fois décodée, et pour
 * qu'on voie la suivante arriver il en faut deux de front. Le cache de vues
 * est donc mis à zéro et chaque page est recyclée dès que sa vue l'est : on
 * garde la double page qu'on lit et celle qui entre, jamais davantage.
 */
class LecteurMagazine : DialogFragment() {

    companion object {
        private const val ARG_ID = "numero"
        private const val ARG_PAGE = "page"

        /**
         * Ouvre [n] à sa page [page]. L'accueil y passe la page retenue par
         * [Magazine.derniereLecture], pour reprendre là où l'on s'est arrêté.
         */
        fun pour(n: Magazine.Numero, page: Int = 1): LecteurMagazine = LecteurMagazine().apply {
            arguments = Bundle().apply {
                putString(ARG_ID, n.id)
                putInt(ARG_PAGE, page.coerceIn(1, n.pages))
            }
        }
    }

    private var numero: Magazine.Numero? = null

    /** La première page ouverte : ce qui survit à une rotation. */
    private var page = 1

    /** Le pliage du numéro : une ou deux pages par vue, dans l'ordre. */
    private var vues: List<List<Int>> = emptyList()

    /** Vrai quand l'écran est couché : deux pages côte à côte. */
    private var double = false

    private var plein = false

    private lateinit var pager: ViewPager2
    private lateinit var enTete: View
    private lateinit var barre: View
    private lateinit var compteur: TextView
    private lateinit var avant: TextView
    private lateinit var apres: TextView
    private lateinit var agrandir: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        val id = arguments?.getString(ARG_ID)
        numero = Magazine.numeros(requireContext()).firstOrNull { it.id == id }
        page = savedInstanceState?.getInt("page")
            ?: arguments?.getInt(ARG_PAGE)?.takeIf { it > 0 } ?: 1
        plein = savedInstanceState?.getBoolean("plein") ?: false
    }

    /**
     * Un [androidx.activity.ComponentDialog] plutôt que le dialogue ordinaire :
     * lui seul porte un `onBackPressedDispatcher`, et c'est par là que le
     * retour sort d'abord du plein écran au lieu de fermer le lecteur. Le
     * geste de retour d'Android 13 ne passe plus par une touche, donc un
     * écouteur de touches ne suffirait pas.
     */
    override fun onCreateDialog(savedInstanceState: Bundle?): android.app.Dialog =
        androidx.activity.ComponentDialog(requireContext(), theme)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("page", page)
        outState.putBoolean("plein", plein)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        fun dp(v: Float) = Matiere.dp(ctx, v)
        val n = numero
        double = ctx.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val marge = LargeurLecture.margeFenetre(ctx)
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
        }
        if (n == null) {
            colonne.addView(TextView(ctx).apply {
                text = "Ce numéro n'est plus dans la liste."
                textSize = 15f
                setPadding(dp(20f), dp(20f), dp(20f), 0)
            })
            return colonne
        }

        compteur = TextView(ctx).apply {
            textSize = 15f
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            setPadding(dp(10f), 0, dp(6f), 0)
        }

        // Bord à bord (Android 15+) : la fenêtre du dialogue passe sous la
        // barre d'état et sous celle de navigation. Sans ces encarts, le titre
        // se superpose à l'heure, vu sur l'émulateur le 2026-12-25.
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(colonne) { vue, encarts ->
            val barres = encarts.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            vue.setPadding(barres.left, barres.top, barres.right, barres.bottom)
            encarts
        }

        agrandir = TextView(ctx).apply {
            text = "⤢"
            textSize = 22f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
            setPadding(dp(12f), dp(2f), dp(4f), dp(6f))
            isClickable = true
            isFocusable = true
            contentDescription = "Plein écran"
            setOnClickListener { pleinEcran(true) }
        }
        enTete = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4f) + marge, dp(6f), dp(12f) + marge, dp(4f))
            addView(TextView(ctx).apply {
                text = "‹"
                textSize = 30f
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setPadding(dp(16f), 0, dp(16f), dp(6f))
                isClickable = true
                isFocusable = true
                contentDescription = getString(R.string.fermer)
                setOnClickListener { dismiss() }
            })
            addView(TextView(ctx).apply {
                text = n.titre
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                maxLines = 1
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            })
            addView(compteur)
            addView(agrandir)
        }
        colonne.addView(enTete)

        monter(n)
        pager = ViewPager2(ctx).apply {
            adapter = Pages()
            // Le cache de vues à zéro : une vue qui sort est recyclée tout de
            // suite, donc sa page est rendue à la mémoire tout de suite.
            (getChildAt(0) as? RecyclerView)?.setItemViewCacheSize(0)
            setPageTransformer(null)
            setCurrentItem(v, false)
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    v = position
                    page = vues[position].first()
                    dire()
                }
            })
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { setMargins(dp(8f), 0, dp(8f), dp(8f)) }
        }
        colonne.addView(pager)

        avant = bouton("‹ Page précédente") { aller(v - 1) }
        apres = bouton("Page suivante ›") { aller(v + 1) }
        barre = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            // Les deux pastilles tiennent dans la colonne de lecture : sur une
            // tablette couchée elles faisaient chacune la moitié de l'écran.
            setPadding(dp(12f) + marge, 0, dp(12f) + marge, dp(14f))
            addView(avant)
            addView(View(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(dp(10f), 1)
            })
            addView(apres)
        }
        colonne.addView(barre)

        dire()
        return colonne
    }

    override fun onStart() {
        super.onStart()
        // Le plein écran survit à une rotation, et la fenêtre est neuve.
        pleinEcran(plein)
        // Pas de dialogue quand l'écran est posé dans une activité, ce que
        // font les planches de relecture : il n'y a alors rien à intercepter.
        val fenetre = dialog as? androidx.activity.ComponentDialog ?: return
        fenetre.onBackPressedDispatcher.addCallback(
            this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (plein) pleinEcran(false) else {
                        isEnabled = false
                        dismiss()
                    }
                }
            }
        )
    }

    /** Une pastille large : elle se touche sans viser, comme sur le site. */
    private fun bouton(libelle: String, action: () -> Unit): TextView =
        TextView(requireContext()).apply {
            text = libelle
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
            background = Matiere.pilule(context, "#27864D", 26f)
            setPadding(
                Matiere.dp(context, 6f), Matiere.dp(context, 14f),
                Matiere.dp(context, 6f), Matiere.dp(context, 14f)
            )
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            setOnClickListener { action() }
        }

    /**
     * Le pliage du numéro : la couverture seule, puis les pages par deux, et
     * la dernière seule quand elle tombe impaire. C'est celui de la page à
     * feuilleter du site, à la ligne près, pour qu'un numéro s'ouvre au même
     * endroit sur les deux. Debout, chaque vue n'a qu'une page.
     */
    private var v = 0
    private fun monter(n: Magazine.Numero) {
        val l = ArrayList<List<Int>>()
        var p = 1
        while (p <= n.pages) {
            val q = if (double && p > 1 && p < n.pages) listOf(p, p + 1) else listOf(p)
            l.add(q)
            p += q.size
        }
        vues = l
        v = l.indexOfFirst { page in it }.coerceAtLeast(0)
        page = l[v].first()
    }

    /** Tourne la page avec le glissement, comme le ferait le doigt. */
    private fun aller(cible: Int) {
        if (cible < 0 || cible >= vues.size) return
        pager.setCurrentItem(cible, true)
    }

    /** Met à jour ce qui dit où l'on est. */
    /**
     * Met à jour le compteur et les deux pastilles, et **note la page**.
     *
     * La note est ici plutôt que dans `onPageSelected` parce que `dire()` est
     * aussi appelée à l'ouverture : un numéro touché sans qu'on tourne une
     * seule page compte comme ouvert, ce qui éteint sa pastille « Nouveau ».
     */
    private fun dire() {
        val n = numero ?: return
        val ouvertes = vues.getOrNull(v) ?: return
        Magazine.noterLecture(requireContext(), n, ouvertes.first())
        compteur.text = if (ouvertes.size > 1) {
            "${ouvertes[0]} et ${ouvertes[1]} / ${n.pages}"
        } else "${ouvertes[0]} / ${n.pages}"
        avant.alpha = if (v > 0) 1f else .35f
        apres.alpha = if (v < vues.size - 1) 1f else .35f
    }

    /**
     * Le plein écran : la page seule, sans en-tête, sans pastilles et sans les
     * barres du système. On y entre par le « ⤢ » et **on en sort en pinçant**,
     * le geste qui referme une photo sur un téléphone ; la touche Retour en
     * sort aussi, avant de fermer le lecteur.
     */
    private fun pleinEcran(actif: Boolean) {
        plein = actif
        if (!::enTete.isInitialized) return
        enTete.visibility = if (actif) View.GONE else View.VISIBLE
        barre.visibility = if (actif) View.GONE else View.VISIBLE
        val fenetre = dialog?.window ?: return
        val controle = WindowInsetsControllerCompat(fenetre, fenetre.decorView)
        if (actif) {
            controle.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controle.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controle.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    /** Les vues du glissement : une rangée d'une ou deux pages. */
    private inner class Pages : RecyclerView.Adapter<Pages.Tenue>() {

        inner class Tenue(val rangee: LinearLayout, val pages: List<VuePage>) :
            RecyclerView.ViewHolder(rangee) {
            var marque = 0
            val images = arrayOfNulls<Bitmap>(2)
        }

        override fun getItemCount(): Int = vues.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tenue {
            val ctx = parent.context
            val pages = List(if (double) 2 else 1) {
                VuePage(ctx).apply {
                    setBackgroundColor(Matiere.couleur(Matiere.CREUX))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                    )
                }
            }
            val rangee = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                pages.forEachIndexed { i, vue ->
                    if (i > 0) addView(View(ctx).apply {
                        layoutParams = LinearLayout.LayoutParams(Matiere.dp(ctx, 8f), 1)
                    })
                    addView(vue)
                }
            }
            return Tenue(rangee, pages)
        }

        override fun onBindViewHolder(holder: Tenue, position: Int) {
            val n = numero ?: return
            val ctx = holder.rangee.context
            val ouvertes = vues[position]
            val cette = ++holder.marque
            holder.pages.forEachIndexed { i, vue ->
                val numeroPage = ouvertes.getOrNull(i)
                if (numeroPage == null) {
                    // La couverture, et la dernière page quand elle tombe
                    // impaire : la seconde vue s'efface pour que la page seule
                    // reste centrée.
                    vue.visibility = View.GONE
                    vue.poser(null)
                    holder.images[i]?.recycle()
                    holder.images[i] = null
                    return@forEachIndexed
                }
                vue.visibility = View.VISIBLE
                vue.cote = if (ouvertes.size > 1) (if (i == 0) -1 else 1) else 0
                vue.poser(null)
                val fichier = Magazine.fichierPage(ctx, n, numeroPage).path
                Thread {
                    val lue = try {
                        BitmapFactory.decodeFile(fichier)
                    } catch (e: OutOfMemoryError) {
                        null
                    }
                    vue.post {
                        if (!isAdded || cette != holder.marque) {
                            lue?.recycle(); return@post
                        }
                        val ancienne = holder.images[i]
                        holder.images[i] = lue
                        vue.poser(lue)
                        ancienne?.recycle()
                    }
                }.start()
            }
        }

        override fun onViewRecycled(holder: Tenue) {
            holder.marque++
            holder.pages.forEach { it.poser(null) }
            for (i in holder.images.indices) {
                holder.images[i]?.recycle()
                holder.images[i] = null
            }
        }
    }

    /**
     * La page, posée au plus grand dans la vue, qu'on agrandit d'un double
     * toucher ou de deux doigts et qu'on promène ensuite du doigt.
     *
     * Le texte du magazine est composé pour l'A4 : à la largeur d'un téléphone
     * il se devine plus qu'il ne se lit, donc l'agrandissement n'est pas un
     * agrément mais la condition pour lire. La matrice part toujours de la
     * page entière, et le recadrage est borné à l'image : on ne peut pas la
     * perdre hors de l'écran.
     */
    @SuppressLint("ViewConstructor")
    inner class VuePage(ctx: Context) : ImageView(ctx) {

        private val m = Matrix()
        private val base = Matrix()
        private var echelle = 1f
        private val maxi = 4f

        /**
         * Le bord contre lequel la page se range : -1 la page de gauche d'une
         * double page, +1 celle de droite, 0 une page seule, qui se centre.
         *
         * Sans cela chaque page se centrait dans sa moitié d'écran et les deux
         * s'écartaient d'un doigt de large : un magazine ouvert se tient par
         * la pliure, pas par deux pages posées loin l'une de l'autre.
         */
        var cote = 0

        /** Ce que le pincement en cours a fait, pour reconnaître un refermement. */
        private var pincement = 1f

        private val pince = ScaleGestureDetector(ctx, object :
            ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(d: ScaleGestureDetector): Boolean {
                pincement = 1f
                return true
            }

            override fun onScale(d: ScaleGestureDetector): Boolean {
                pincement *= d.scaleFactor
                // Pincer une page déjà entière referme le plein écran, comme
                // on referme une photo. Le seuil évite qu'un pincement hésitant
                // fasse sortir sans qu'on l'ait voulu.
                if (plein && echelle <= 1.02f && pincement < .8f) {
                    pleinEcran(false)
                    pincement = 1f
                    return true
                }
                zoomer(d.scaleFactor, d.focusX, d.focusY)
                return true
            }
        })

        private val gestes = GestureDetector(ctx, object :
            GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (echelle > 1.05f) reposer() else zoomer(2.6f, e.x, e.y)
                return true
            }

            override fun onScroll(
                e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float
            ): Boolean {
                if (echelle <= 1.01f) return false
                m.postTranslate(-dx, -dy)
                borner()
                return true
            }
        })

        init {
            scaleType = ScaleType.MATRIX
            isClickable = true
        }

        fun poser(b: Bitmap?) {
            setImageBitmap(b)
            reposer()
        }

        /** Remet la page entière, rangée contre la pliure, au plus grand. */
        fun reposer() {
            val b = drawable ?: return
            if (width == 0 || height == 0) { post { reposer() }; return }
            val k = minOf(
                width.toFloat() / b.intrinsicWidth,
                height.toFloat() / b.intrinsicHeight
            )
            base.reset()
            base.setScale(k, k)
            base.postTranslate(
                rangee(width - b.intrinsicWidth * k),
                (height - b.intrinsicHeight * k) / 2f
            )
            m.set(base)
            echelle = 1f
            imageMatrix = m
        }

        /** Où poser une page plus étroite que sa vue, selon son [cote]. */
        private fun rangee(reste: Float): Float = when (cote) {
            -1 -> reste
            1 -> 0f
            else -> reste / 2f
        }

        private fun zoomer(facteur: Float, x: Float, y: Float) {
            val vise = (echelle * facteur).coerceIn(1f, maxi)
            val vrai = vise / echelle
            echelle = vise
            m.postScale(vrai, vrai, x, y)
            borner()
        }

        /** La page ne sort jamais de la vue, et se range si elle y tient. */
        private fun borner() {
            val b = drawable ?: return
            val r = RectF(0f, 0f, b.intrinsicWidth.toFloat(), b.intrinsicHeight.toFloat())
            m.mapRect(r)
            var dx = 0f
            var dy = 0f
            // Une page redevenue entière se range contre la pliure, comme au
            // premier affichage : la recentrer dans sa moitié écarterait la
            // double page après un retour au petit format.
            if (r.width() <= width) dx = rangee(width - r.width()) - r.left
            else if (r.left > 0) dx = -r.left
            else if (r.right < width) dx = width - r.right
            if (r.height() <= height) dy = (height - r.height()) / 2f - r.top
            else if (r.top > 0) dy = -r.top
            else if (r.bottom < height) dy = height - r.bottom
            m.postTranslate(dx, dy)
            imageMatrix = m
        }

        override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
            super.onSizeChanged(w, h, ow, oh)
            reposer()
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(event: MotionEvent): Boolean {
            pince.onTouchEvent(event)
            gestes.onTouchEvent(event)
            // Tant qu'on est agrandi, le glissement des pages ne doit pas
            // prendre le doigt : sinon on tourne la page au lieu de promener
            // celle qu'on lit. C'est aussi la règle que ViewPager2 demande
            // pour un enfant qu'on agrandit.
            parent?.requestDisallowInterceptTouchEvent(echelle > 1.01f)
            return true
        }
    }
}
