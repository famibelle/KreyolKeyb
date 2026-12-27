package com.example.kreyolkeyboard.lyannaj

import android.content.Context
import android.util.Log
import com.example.kreyolkeyboard.AccentTolerantMatcher
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import org.json.JSONArray
import kotlin.random.Random

/**
 * « Lyannaj » : des lettres en rond, qu'on relie d'un trait pour écrire les mots
 * cachés. `lyannaj`, « liaison, lien, solidarité », est au dictionnaire livré.
 *
 * Aucun actif préparé hors du téléphone : une roue se déduit du dictionnaire et
 * de la table de gloses en quelques millisecondes, et ne peut donc jamais être
 * en retard sur eux. Mokwaré et Mo an plas, eux, ont des croisements à résoudre.
 */

/** Un mot jouable et sa fréquence dans le corpus. */
data class MotJouable(val forme: String, val frequence: Int)

/**
 * Une roue : ses [lettres] (celles de [mot], le plus long), les [cibles] à
 * trouver, de la plus courte à la plus longue, et les mots [enPlus] que ses
 * lettres écrivent aussi sans être demandés.
 */
data class Roue(
    val mot: String,
    val lettres: List<Char>,
    val cibles: List<String>,
    val enPlus: Set<String>
)

object LyannajData {

    private const val TAG = "LyannajData"
    const val LONGUEUR_MIN = 3
    const val LONGUEUR_MAX = 7

    /**
     * Ce que change la difficulté : la taille de la roue, le nombre de mots,
     * et la [marge] de tirage. À 0 on demande les mots les plus fréquents que
     * les lettres permettent ; plus elle monte, plus un mot rare peut sortir.
     */
    enum class Reglage(val lettres: Int, val mots: Int, val marge: Int, val frequenceMin: Int) {
        FACILE(5, 4, 0, 2),
        NORMALE(6, 5, 2, 1),
        DIFFICILE(7, 6, Int.MAX_VALUE, 1);

        companion object {
            fun pour(d: CrosswordDifficulty): Reglage = values()[d.ordinal]
        }
    }

    private var reserveCache: List<MotJouable>? = null

    /** Les derniers mots de tête, pour ne pas revoir la même roue aussitôt. */
    private val recentes = ArrayDeque<String>()

    /**
     * Les mots jouables : glosés **tels qu'ils sont écrits** (sans repli sur la
     * forme pliée, `lèt` n'est pas `let`), en minuscules, d'un seul tenant.
     * Une glose qui décrit un préfixe ou un suffixe n'est pas un mot à deviner.
     */
    @Synchronized
    fun reserve(context: Context): List<MotJouable> {
        reserveCache?.let { return it }
        return try {
            val brut = context.assets.open("creole_dict.json").bufferedReader().use { it.readText() }
            val table = JSONArray(brut)
            (0 until table.length()).mapNotNull { i ->
                val paire = table.getJSONArray(i)
                val forme = paire.getString(0)
                if (forme.length !in LONGUEUR_MIN..LONGUEUR_MAX || !forme.all { it.isLowerCase() }) return@mapNotNull null
                if (!TranslationDictionary.aUnSensPropre(context, forme)) return@mapNotNull null
                val glose = TranslationDictionary.traduire(context, forme).orEmpty()
                if (glose.isBlank() || glose.startsWith("préfixe") || glose.startsWith("suffixe")) return@mapNotNull null
                MotJouable(forme, paire.getInt(1))
            }.also { reserveCache = it }
        } catch (e: Exception) {
            Log.e(TAG, "Dictionnaire illisible : ${e.message}", e)
            emptyList()
        }
    }

    /** Vrai si [mot] s'écrit avec [lettres], chacune ne servant qu'une fois. */
    fun sEcritAvec(mot: String, lettres: String): Boolean {
        val reste = lettres.toMutableList()
        return mot.all { reste.remove(it) }
    }

    /**
     * La roue du mot de tête [mot], ou `null` si ses lettres n'écrivent pas
     * assez de mots. Deux mots qui ne diffèrent que d'un accent (`épi`, `èpi`)
     * ne sont jamais demandés ensemble : leurs cases seraient identiques.
     */
    fun composer(reserve: List<MotJouable>, mot: String, reglage: Reglage, hasard: Random): Roue? {
        val possibles = reserve.filter { it.forme != mot && sEcritAvec(it.forme, mot) }
        val vus = hashSetOf(AccentTolerantMatcher.normalize(mot))
        val distincts = possibles.sortedByDescending { it.frequence }
            .filter { vus.add(AccentTolerantMatcher.normalize(it.forme)) }
        val voulus = reglage.mots - 1
        if (distincts.size < voulus) return null
        val choisis = distincts
            .take(if (reglage.marge > distincts.size) distincts.size else voulus + reglage.marge)
            .shuffled(hasard).take(voulus).map { it.forme }
        val cibles = (choisis + mot).sortedWith(compareBy({ it.length }, { it }))
        return Roue(
            mot = mot,
            lettres = melanger(mot.toList(), hasard),
            cibles = cibles,
            enPlus = possibles.map { it.forme }.toSet() - cibles.toSet()
        )
    }

    /** Une roue au hasard, ou `null` si la réserve est vide. */
    fun tirer(context: Context, difficulte: CrosswordDifficulty, hasard: Random = Random.Default): Roue? {
        val reglage = Reglage.pour(difficulte)
        val reserve = reserve(context)
        val tetes = reserve
            .filter { it.forme.length == reglage.lettres && it.frequence >= reglage.frequenceMin }
            .shuffled(hasard)
        val roue = tetes.asSequence().filter { it.forme !in recentes }
            .mapNotNull { composer(reserve, it.forme, reglage, hasard) }.firstOrNull() ?: return null
        recentes.addLast(roue.mot)
        if (recentes.size > 20) recentes.removeFirst()
        return roue
    }

    /** Les [lettres] dans un autre ordre, qui n'écrit pas le mot de départ. */
    fun melanger(lettres: List<Char>, hasard: Random = Random.Default): List<Char> {
        repeat(10) { lettres.shuffled(hasard).let { if (it != lettres) return it } }
        return lettres
    }
}

/** La partie, sans rien d'Android : ce qui est trouvé, donné, et ce que vaut un tracé. */
class LyannajSession(val roue: Roue) {

    /** Ce que vaut un tracé. */
    enum class Verdict { TROUVE, DEJA_TROUVE, EN_PLUS, DEJA_EN_PLUS, INCONNU }

    /** Les lettres dans l'ordre où la roue les montre ; « Mélanger » le change. */
    var ordre: List<Char> = roue.lettres
        private set

    private val donnees = HashMap<String, Int>()
    private val _trouves = LinkedHashSet<String>()
    private val _montres = LinkedHashSet<String>()
    private val _enPlus = LinkedHashSet<String>()

    /** Les mots reliés par le joueur, dans l'ordre. */
    val trouves: Set<String> get() = _trouves
    /** Les mots que les indices ont écrits en entier : montrés, pas trouvés. */
    val montres: Set<String> get() = _montres
    /** Les mots justes que la grille ne demandait pas. */
    val enPlus: Set<String> get() = _enPlus

    var indices = 0
        private set

    val finie: Boolean get() = _trouves.size + _montres.size == roue.cibles.size

    fun resolu(mot: String): Boolean = mot in _trouves || mot in _montres

    /** Combien de lettres de [mot] les indices ont écrites. */
    fun lettresDonnees(mot: String): Int = donnees[mot] ?: 0

    fun essayer(trace: String): Verdict = when {
        trace in roue.cibles -> if (resolu(trace)) Verdict.DEJA_TROUVE else {
            _trouves.add(trace)
            Verdict.TROUVE
        }
        trace in roue.enPlus -> if (_enPlus.add(trace)) Verdict.EN_PLUS else Verdict.DEJA_EN_PLUS
        else -> Verdict.INCONNU
    }

    /**
     * Écrit la lettre suivante de [mot]. La dernière le résout, mais il est
     * alors montré et non trouvé : il ne donnera pas de carte.
     */
    fun donnerUneLettre(mot: String): Boolean {
        if (mot !in roue.cibles || resolu(mot)) return false
        val n = lettresDonnees(mot) + 1
        donnees[mot] = n
        indices++
        if (n >= mot.length) _montres.add(mot)
        return true
    }

    fun melanger(hasard: Random = Random.Default) {
        ordre = LyannajData.melanger(ordre, hasard)
    }
}
