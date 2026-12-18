package com.example.kreyolkeyboard.wordsearch

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity

/**
 * Adaptateur pour la grille de mots mêlés
 */
class WordSearchGridAdapter(
    private val context: Context,
    private val puzzle: WordSearchPuzzle,
    /**
     * Cases des mots déjà trouvés. Fournies par l'écran pour survivre à une
     * rotation : l'adaptateur, lui, est refait avec la vue.
     */
    private val foundCells: MutableSet<Int> = mutableSetOf()
) : BaseAdapter() {
    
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
            val utile = parent?.let {
                it.width - it.paddingLeft - it.paddingRight - 4 * (puzzle.gridSize - 1)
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
        
        // Appliquer les couleurs selon l'état avec bordures
        when {
            foundCells.contains(position) -> {
                // Mot déjà trouvé - vert avec bordure
                textView.setBackgroundColor(Color.parseColor("#81C784"))
                textView.setTextColor(Color.WHITE)
            }
            selectedCells.contains(position) -> {
                // Sélection en cours - jaune comme dans le screenshot
                textView.setBackgroundColor(Color.parseColor("#FFE082"))
                textView.setTextColor(Color.BLACK)
            }
            else -> {
                // Normal - blanc avec bordure grise
                textView.setBackgroundColor(Color.WHITE)
                textView.setTextColor(Color.BLACK)
            }
        }
        
        // Ajouter une bordure visible à toutes les cellules
        textView.setPadding(0, 0, 0, 0)
        val drawable = android.graphics.drawable.GradientDrawable()
        drawable.setColor(when {
            foundCells.contains(position) -> Color.parseColor("#81C784")
            selectedCells.contains(position) -> Color.parseColor("#FFE082")
            else -> Color.WHITE
        })
        drawable.setStroke(1, Color.parseColor("#CCCCCC")) // Bordure grise de 1px
        drawable.cornerRadius = 4f // Coins légèrement arrondis
        textView.background = drawable
        
        return textView
    }
    
    /**
     * Méthode publique pour gérer les événements tactiles depuis la GridView
     */
    fun handleTouchEvent(
        position: Int,
        event: android.view.MotionEvent,
        /** La grille elle-même : voir [Sensations], qui en a besoin pour jouer. */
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
                    // Un cran et un tic par lettre traversée : le doigt sent
                    // la grille sous lui, comme l'éventail d'un casier.
                    if (vue != null && selectedCells.size != avant) {
                        com.example.kreyolkeyboard.carnet.Sensations.jouer(vue, com.example.kreyolkeyboard.carnet.Sensations.Geste.LETTRE)
                    }
                }
                return true
            }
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
        notifyDataSetChanged()
    }
    
    private fun updateSelection(position: Int) {
        if (!isSelecting || selectionStart == -1) return
        
        // Calculer la ligne droite entre le début et la position actuelle
        val cellsInLine = getCellsInLine(selectionStart, position)
        
        // Ne pas filtrer les cellules déjà trouvées - on peut les traverser
        selectedCells.clear()
        selectedCells.addAll(cellsInLine)
        notifyDataSetChanged()
    }
    
    private fun endSelection(position: Int, vue: android.view.View? = null) {
        if (!isSelecting) return
        
        isSelecting = false
        
        // Vérifier si la sélection forme un mot valide
        val selectedWord = getSelectedWord()
        if (isValidWord(selectedWord)) {
            // Mot trouvé ! Ajouter seulement les nouvelles cellules
            foundCells.addAll(selectedCells)
            vue?.let { com.example.kreyolkeyboard.carnet.Sensations.jouer(it, com.example.kreyolkeyboard.carnet.Sensations.Geste.MOT_TROUVE) }
            onWordFoundListener?.invoke(selectedWord)
        } else if (vue != null && selectedCells.size > 1) {
            // Un tracé rendu pour rien : la double secousse, et pas un bruit.
            com.example.kreyolkeyboard.carnet.Sensations.jouer(vue, com.example.kreyolkeyboard.carnet.Sensations.Geste.ESSAI_RATE)
        }
        
        selectedCells.clear()
        notifyDataSetChanged()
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
        
        return puzzle.words.any { puzzleWord ->
            val puzzleWordUpper = puzzleWord.word.uppercase()
            puzzleWordUpper == normalizedWord || puzzleWordUpper == reversedWord
        }
    }
}