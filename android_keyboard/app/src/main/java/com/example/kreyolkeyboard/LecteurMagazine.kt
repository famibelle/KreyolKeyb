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
 * **une seule à la fois en mémoire**, l'ancienne recyclée, et le décodage sur
 * un fil. Trois pages gardées feraient 33 Mo pour avancer d'un doigt.
 */
class LecteurMagazine : DialogFragment() {

    companion object {
        private const val ARG_ID = "numero"
        fun pour(n: Magazine.Numero): LecteurMagazine = LecteurMagazine().apply {
            arguments = Bundle().apply { putString(ARG_ID, n.id) }
        }
    }

    private var numero: Magazine.Numero? = null
    private var page = 1
    private var image: Bitmap? = null
    private lateinit var vuePage: VuePage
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
            setPadding(dp(4f), dp(6f), dp(16f), dp(4f))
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

        vuePage = VuePage(ctx).apply {
            setBackgroundColor(Matiere.couleur(Matiere.CREUX))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { setMargins(dp(8f), 0, dp(8f), dp(8f)) }
        }
        colonne.addView(vuePage)

        avant = bouton("‹ Avant") { allerA(page - 1) }
        apres = bouton("Après ›") { allerA(page + 1) }
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12f), 0, dp(12f), dp(14f))
            addView(avant)
            addView(View(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(dp(10f), 1)
            })
            addView(apres)
        })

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

    private fun allerA(cible: Int) {
        val n = numero ?: return
        if (cible < 1 || cible > n.pages) return
        page = cible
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
        compteur.text = "$page / ${n.pages}"
        avant.alpha = if (page > 1) 1f else .35f
        apres.alpha = if (page < n.pages) 1f else .35f
        val cette = ++marque
        val fichier = Magazine.fichierPage(ctx, n, page).path
        Thread {
            val lue = try {
                BitmapFactory.decodeFile(fichier)
            } catch (e: OutOfMemoryError) {
                null
            }
            vuePage.post {
                if (!isAdded || cette != marque) { lue?.recycle(); return@post }
                val ancienne = image
                image = lue
                vuePage.poser(lue)
                ancienne?.recycle()
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        marque++
        image?.recycle()
        image = null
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
                (width - b.intrinsicWidth * k) / 2f,
                (height - b.intrinsicHeight * k) / 2f
            )
            m.set(base)
            echelle = 1f
            imageMatrix = m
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
            if (r.width() <= width) dx = (width - r.width()) / 2f - r.left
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
