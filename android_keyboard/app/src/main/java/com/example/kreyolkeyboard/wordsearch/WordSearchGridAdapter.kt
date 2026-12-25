package com.example.kreyolkeyboard.wordsearch

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import android.graphics.Color
import com.example.kreyolkeyboard.table.TableDeJeu
import android.util.TypedValue
import android.view.Gravity

/**
 * Adaptateur pour la grille de mots mêlés
 */
class WordSearchGridAdapter(
    private val context: Context,
    private val puzzle: WordSearchPuzzle,
    /**
     * Le rang, dans la grille, du mot trouvé qui colore la case [Int], ou
     * `null` si aucun mot trouvé ne la couvre (27.21.0). Tenu par l'écran pour
     * survivre à une rotation : l'adaptateur, lui, est refait avec la vue.
     */
    private val teinte: (Int) -> Int? = { null }
) : BaseAdapter() {

    /** La gélule du tracé, posée sur la grille par l'écran (27.21.0). */
    var gelule: Gelule? = null

    /** Chaque tracé rendu d'au moins deux cases, et s'il a donné un mot : la précision du bilan (27.21.0). */
    var surTrace: ((Boolean) -> Unit)? = null

    /** Faux en animations réduites : la gélule s'efface sans fondu. */
    var anime: Boolean = true

    private val selectedCells = mutableSetOf<Int>()
    private var isSelecting = false
    private var selectionStart = -1
    private var onWordFoundListener: ((String) -> Unit)? = null
    
    fun setOnWordFoundListener(listener: (String) -> Unit) {
        onWordFoundListener = listener
    }
    
    override fun getCount(): Int = puzzle.gridSize * puzzle.gridSize
    
    override fun getItem(position: Int): Any = getCharAt(position)
    
    override fun getItemId(position: Int): Long = position.toLong()
    
    private fun getCharAt(position: Int): Char {
        val row = position / puzzle.gridSize
        val col = position % puzzle.gridSize
        return puzzle.grid[row][col]
    }
    
    private fun getRowCol(position: Int): Pair<Int, Int> {
        return Pair(position / puzzle.gridSize, position % puzzle.gridSize)
    }
    
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val textView = convertView as? TextView ?: TextView(context).apply {
            // Taille dynamique basée sur la largeur utile du parent : ses
            // marges et les espacements entre colonnes déduits, sans quoi la
            // dernière colonne et la dernière rangée débordaient de 20 px.
            val espace = (parent as? android.widget.GridView)?.horizontalSpacing ?: 4
            val utile = parent?.let {
                it.width - it.paddingLeft - it.paddingRight - espace * (puzzle.gridSize - 1)
            } ?: 800
            val cellSize = utile / puzzle.gridSize
            layoutParams = ViewGroup.LayoutParams(cellSize, cellSize)
            gravity = Gravity.CENTER
            // Proportionnelle à la case : à 20 sp fixes, les lettres étaient
            // coupées dans les petites cases d'un téléphone couché. Sur un
            // téléphone debout, 0,42 de la case redonne ces 20 sp.
            setTextSize(TypedValue.COMPLEX_UNIT_PX, cellSize * 0.42f)
            includeFontPadding = false
        }
        
        // Afficher la lettre
        textView.text = getCharAt(position).toString()
        
        // La table de jeu (27.21.0) : chaque lettre est une tuile en relief.
        // Trouvée, elle prend la couleur de son mot (27.21.0), encre foncée de
        // la même famille (5,34:1 au moins) ; le tracé en cours, lui, est la
        // gélule posée par-dessus.
        val rang = teinte(position)
        val (fond, encre) = when {
            rang != null -> CouleursDesMots.fond(rang) to CouleursDesMots.encre(rang)
            else -> Color.WHITE to Color.parseColor(TableDeJeu.ENCRE)
        }
        textView.background = if (fond == Color.WHITE)
            TableDeJeu.tuile(context, fond, Color.parseColor(TableDeJeu.BORD_BLANC), rayon = 6f)
        else TableDeJeu.tuile(context, fond, rayon = 6f)
        textView.setTextColor(encre)
        // La lettre se centre sur la face de la tuile, au-dessus de son bord.
        textView.setPadding(0, 0, 0, TableDeJeu.dp(context, 3f))
        
        return textView
    }
    
    /**
     * Méthode publique pour gérer les événements tactiles depuis la GridView
     */
    fun handleTouchEvent(
        position: Int,
        event: android.view.MotionEvent,
        vue: android.view.View? = null
    ): Boolean {
        when (event.action) {
            android.view.MotionEvent.ACTION_DOWN -> {
                startSelection(position)
                return true
            }
            android.view.MotionEvent.ACTION_MOVE -> {
                if (isSelecting) {
                    val avant = selectedCells.size
                    updateSelection(position)
                    // Un cran et un tic par lettre traversée : le doigt sent la
                    // grille sous lui, comme l'éventail d'un casier.
                    if (vue != null && selectedCells.size != avant) {
                        com.example.kreyolkeyboard.carnet.Sensations.jouer(vue, com.example.kreyolkeyboard.carnet.Sensations.Geste.LETTRE)
                    }
                }
                return true
            }
            // Le système reprend le geste : le tracé s'efface sans être jugé.
            android.view.MotionEvent.ACTION_CANCEL -> {
                isSelecting = false
                selectedCells.clear()
                gelule?.lacher(false, anime)
                return true
            }
            // Lâché entre deux cases ou hors de la grille, le tracé vaut pour
            // sa dernière case : [position] n'y sert pas.
            android.view.MotionEvent.ACTION_UP -> {
                if (isSelecting) {
                    endSelection(position, vue)
                }
                return true
            }
        }
        return false
    }
    
    private fun startSelection(position: Int) {
        // Autoriser de commencer sur une cellule déjà trouvée
        isSelecting = true
        selectionStart = position
        selectedCells.clear()
        selectedCells.add(position)
        gelule?.tracer(position, position)
    }
    
    private fun updateSelection(position: Int) {
        if (!isSelecting || selectionStart == -1) return
        
        // Calculer la ligne droite entre le début et la position actuelle
        val cellsInLine = getCellsInLine(selectionStart, position)
        
        // Ne pas filtrer les cellules déjà trouvées - on peut les traverser
        selectedCells.clear()
        selectedCells.addAll(cellsInLine)
        gelule?.tracer(selectionStart, cellsInLine.last())
    }
    
    private fun endSelection(position: Int, vue: android.view.View? = null) {
        if (!isSelecting) return
        
        isSelecting = false
        
        // Vérifier si la sélection forme un mot valide
        val selectedWord = getSelectedWord()
        val trouve = isValidWord(selectedWord)
        gelule?.lacher(trouve, anime)
        if (selectedCells.size > 1) surTrace?.invoke(trouve)
        if (trouve) {
            // Le son du mot trouvé part de l'écran du jeu, qui sait s'il finit
            // la grille ; c'est aussi lui qui retient le mot, donc sa couleur.
            onWordFoundListener?.invoke(selectedWord)
        } else if (vue != null && selectedCells.size > 1) {
            // Un tracé rendu pour rien : la double secousse, et pas un bruit.
            com.example.kreyolkeyboard.carnet.Sensations.jouer(vue, com.example.kreyolkeyboard.carnet.Sensations.Geste.ESSAI_RATE)
        }
        
        selectedCells.clear()
        if (trouve) notifyDataSetChanged()
    }
    
    private fun getCellsInLine(start: Int, end: Int): List<Int> {
        val startPos = getRowCol(start)
        val endPos = getRowCol(end)
        
        val deltaRow = when {
            endPos.first > startPos.first -> 1
            endPos.first < startPos.first -> -1
            else -> 0
        }
        
        val deltaCol = when {
            endPos.second > startPos.second -> 1
            endPos.second < startPos.second -> -1
            else -> 0
        }
        
        // Vérifier que c'est une ligne droite valide
        if (deltaRow != 0 && deltaCol != 0 && 
            kotlin.math.abs(endPos.first - startPos.first) != kotlin.math.abs(endPos.second - startPos.second)) {
            return listOf(start) // Pas une diagonale valide
        }
        
        val cells = mutableListOf<Int>()
        var currentRow = startPos.first
        var currentCol = startPos.second
        
        while (true) {
            val position = currentRow * puzzle.gridSize + currentCol
            cells.add(position)
            
            if (currentRow == endPos.first && currentCol == endPos.second) break
            
            currentRow += deltaRow
            currentCol += deltaCol
            
            // Sécurité pour éviter les boucles infinies
            if (currentRow < 0 || currentRow >= puzzle.gridSize || 
                currentCol < 0 || currentCol >= puzzle.gridSize) {
                break
            }
        }
        
        return cells
    }
    
    private fun getSelectedWord(): String {
        return selectedCells.sorted().map { getCharAt(it) }.joinToString("")
    }
    
    private fun isValidWord(word: String): Boolean {
        // Vérifier si le mot (ou son inverse) est dans la liste des mots à trouver
        val normalizedWord = word.uppercase()
        val reversedWord = normalizedWord.reversed()
        
        // Un mot déjà trouvé ne se compte pas deux fois.
        return puzzle.words.any { puzzleWord ->
            if (puzzleWord.isFound) return@any false
            val puzzleWordUpper = puzzleWord.word.uppercase()
            puzzleWordUpper == normalizedWord || puzzleWordUpper == reversedWord
        }
    }
}