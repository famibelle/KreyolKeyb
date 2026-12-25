package com.example.kreyolkeyboard

import android.annotation.SuppressLint
import android.content.Context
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
import androidx.fragment.app.DialogFragment

/**
 * La lecture d'un numéro téléchargé, page à page, sans réseau.
 *
 * Elle suit la page du site (`docs/feuilleter.html`), faite pour quelqu'un de
 * peu à l'aise avec un téléphone : deux gros boutons, un doigt pour agrandir,
 * un « ‹ » pour revenir. Rien d'autre : pas de sommaire, pas de réglage, pas
 * de signet. Qui cherche une page précise la tourne.
 *
 * Une page pèse environ 1 400 × 2 000 pixels, soit 11 Mo une fois décodée :
 * **seules les pages affichées sont en mémoire**, les anciennes recyclées, et
 * le décodage se fait sur un fil. Garder les pages voisines ferait 33 Mo pour
 * avancer d'un doigt.
 *
 * **Une tablette couchée ouvre deux pages côte à côte**, comme la page à
 * feuilleter du site au-delà de 900 px, et avec son pliage : la couverture
 * seule, puis 2-3, 4-5, et la dernière seule si elle tombe impaire. Ce n'est
 * pas de la place perdue reprise : la hauteur est ce qui limite la taille
 * d'une page, donc la seconde tient dans le vide que laissait la première
 * sans que rien rapetisse. Une page seule reste centrée, à la même taille.
 */
class LecteurMagazine : DialogFragment() {

    companion object {
        private const val ARG_ID = "numero"
        fun pour(n: Magazine.Numero): LecteurMagazine = LecteurMagazine().apply {
            arguments = Bundle().apply { putString(ARG_ID, n.id) }
        }
    }

    private var numero: Magazine.Numero? = null

    /** Vrai sur une tablette couchée : deux pages côte à côte. */
    private var double = false

    /** La première page de la double page ouverte ; ce qui survit à une rotation. */
    private var page = 1

    /** Les pages ouvertes, une ou deux par vue, dans l'ordre du numéro. */
    private var vues: List<List<Int>> = emptyList()
    private var v = 0

    private val images = arrayOfNulls<Bitmap>(2)
    private lateinit var vuesPage: List<VuePage>
    private lateinit var compteur: TextView
    private lateinit var avant: TextView
    private lateinit var apres: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        val id = arguments?.getString(ARG_ID)
        numero = Magazine.numeros(requireContext()).firstOrNull { it.id == id }
        page = savedInstanceState?.getInt("page") ?: 1
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("page", page)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        fun dp(v: Float) = Matiere.dp(ctx, v)
        val n = numero
        double = DeuxColonnes.actives(ctx)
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
        }

        // Bord à bord (Android 15+) : la fenêtre du dialogue passe sous la
        // barre d'état et sous celle de navigation. Sans ces encarts, le titre
        // se superpose à l'heure, vu sur l'émulateur le 2026-12-25.
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(colonne) { vue, encarts ->
            val barres = encarts.getInsets(
                androidx.core.view.WindowInsetsCompat.Type.systemBars() or
                    androidx.core.view.WindowInsetsCompat.Type.displayCutout()
            )
            vue.setPadding(barres.left, barres.top, barres.right, barres.bottom)
            encarts
        }
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4f) + marge, dp(6f), dp(16f) + marge, dp(4f))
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
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(compteur)
        })

        vuesPage = List(if (double) 2 else 1) {
            VuePage(ctx).apply {
                setBackgroundColor(Matiere.couleur(Matiere.CREUX))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                )
            }
        }
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8f), 0, dp(8f), dp(8f))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            vuesPage.forEachIndexed { i, vue ->
                if (i > 0) addView(View(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(8f), 1)
                })
                addView(vue)
            }
        })

        avant = bouton("‹ Avant") { allerA(v - 1) }
        apres = bouton("Après ›") { allerA(v + 1) }
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            // Les deux boutons tiennent dans la colonne de lecture : sur une
            // tablette couchée ils faisaient chacun la moitié de l'écran.
            setPadding(dp(12f) + marge, 0, dp(12f) + marge, dp(14f))
            addView(avant)
            addView(View(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(dp(10f), 1)
            })
            addView(apres)
        })

        monter(n)
        montrer()
        return colonne
    }

    /** Un bouton large : ils se touchent sans viser, comme sur le site. */
    private fun bouton(libelle: String, action: () -> Unit): TextView =
        TextView(requireContext()).apply {
            text = libelle
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = Matiere.pilule(context, "#27864D", 26f)
            setPadding(0, Matiere.dp(context, 14f), 0, Matiere.dp(context, 14f))
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { action() }
        }

    /**
     * Le pliage du numéro : la couverture seule, puis les pages par deux, et
     * la dernière seule quand elle tombe impaire. C'est celui de la page à
     * feuilleter du site, à la ligne près, pour qu'un numéro s'ouvre au même
     * endroit sur les deux. Sur un téléphone chaque vue n'a qu'une page.
     */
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

    private fun allerA(cible: Int) {
        if (cible < 0 || cible >= vues.size) return
        v = cible
        page = vues[v].first()
        montrer()
    }

    /**
     * Décode la page demandée sur un fil et la pose. Le numéro de trame
     * ([marque]) empêche une page lente d'écraser celle qu'on regarde quand on
     * tourne vite.
     */
    private var marque = 0
    private fun montrer() {
        val n = numero ?: return
        val ctx = requireContext()
        val ouvertes = vues.getOrNull(v) ?: return
        compteur.text = if (ouvertes.size > 1) {
            "${ouvertes[0]} et ${ouvertes[1]} / ${n.pages}"
        } else "${ouvertes[0]} / ${n.pages}"
        avant.alpha = if (v > 0) 1f else .35f
        apres.alpha = if (v < vues.size - 1) 1f else .35f
        val cette = ++marque
        vuesPage.forEachIndexed { i, vue ->
            val numeroPage = ouvertes.getOrNull(i)
            if (numeroPage == null) {
                // La couverture, et la dernière page quand elle tombe impaire :
                // la seconde vue s'efface pour que la page seule reste centrée.
                vue.visibility = View.GONE
                vue.poser(null)
                images[i]?.recycle()
                images[i] = null
                return@forEachIndexed
            }
            vue.visibility = View.VISIBLE
            vue.cote = if (ouvertes.size > 1) (if (i == 0) -1 else 1) else 0
            val fichier = Magazine.fichierPage(ctx, n, numeroPage).path
            Thread {
                val lue = try {
                    BitmapFactory.decodeFile(fichier)
                } catch (e: OutOfMemoryError) {
                    null
                }
                vue.post {
                    if (!isAdded || cette != marque) { lue?.recycle(); return@post }
                    val ancienne = images[i]
                    images[i] = lue
                    vue.poser(lue)
                    ancienne?.recycle()
                }
            }.start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        marque++
        for (i in images.indices) {
            images[i]?.recycle()
            images[i] = null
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

        private val pince = ScaleGestureDetector(ctx, object :
            ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(d: ScaleGestureDetector): Boolean {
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

        /** Remet la page entière, centrée, au plus grand qui tienne. */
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

        /** La page ne sort jamais de la vue, et se recentre si elle y tient. */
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
            // Tant qu'on est agrandi, le parent ne doit pas intercepter le
            // glissé : sinon on fait défiler l'écran au lieu de promener la page.
            parent?.requestDisallowInterceptTouchEvent(echelle > 1.01f)
            return true
        }
    }
}
