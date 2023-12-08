package com.example.sejudimp2022group13.dataclasses

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel


data class Cell(
    val isGreen: MutableState<Boolean> = mutableStateOf(false),
    val isMagenta: MutableState<Boolean> = mutableStateOf(false)
)

class GameBoard: ViewModel() {
    private val numRows = 6
    private val numColumns = 7
    private val _board = mutableListOf<List<Cell>>()

    val gameGrid: List<List<Cell>> = createGameBoard()

    private fun createGameBoard(): List<List<Cell>>{
        for (i in 0 until numRows) {
            val row = mutableListOf<Cell>()
            for (j in 0 until numColumns) {
                row.add(Cell())
            }
            _board.add(row)
        }
        return _board
    }

    fun reset() {
        for (row in 0 until numRows) {
            for (col in 0 until numColumns) {
                _board[row][col].isGreen.value = false
                _board[row][col].isMagenta.value = false
            }
        }
    }

    fun makeMove(column: Int, player: Int): Boolean {
        for (row in numRows - 1 downTo 0) {
            val cell = _board[row][column]
            if (!cell.isGreen.value && !cell.isMagenta.value) {
                if (player == 1) {
                    cell.isGreen.value = true
                } else {
                    cell.isMagenta.value = true
                }
                return true
            }
        }
        return false // Column is full
    }

    fun isFull(): Boolean {
        for (row in 0 until numRows) {
            for (col in 0 until numColumns) {
                val cell = _board[row][col]
                if (!cell.isGreen.value && !cell.isMagenta.value) {
                    // There is an empty space, the board is not full
                    return false
                }
            }
        }
        // All spaces are filled, the board is full
        return true
    }

    fun checkForConnectFour(): Boolean {
        // Check horizontally
        for (row in 0 until numRows) {
            for (col in 0 until numColumns - 3) {
                if (_board[row][col].isGreen.value &&
                    _board[row][col + 1].isGreen.value &&
                    _board[row][col + 2].isGreen.value &&
                    _board[row][col + 3].isGreen.value
                ) {
                    return true
                } else if (
                    _board[row][col].isMagenta.value &&
                    _board[row][col + 1].isMagenta.value &&
                    _board[row][col + 2].isMagenta.value &&
                    _board[row][col + 3].isMagenta.value
                ) {
                    return true
                }
            }
        }

        // Check vertically
        for (row in 0 until numRows - 3) {
            for (col in 0 until numColumns) {
                if (_board[row][col].isGreen.value &&
                    _board[row + 1][col].isGreen.value &&
                    _board[row + 2][col].isGreen.value &&
                    _board[row + 3][col].isGreen.value
                ) {
                    return true
                } else if (
                    _board[row][col].isMagenta.value &&
                    _board[row + 1][col].isMagenta.value &&
                    _board[row + 2][col].isMagenta.value &&
                    _board[row + 3][col].isMagenta.value
                ) {
                    return true
                }
            }
        }

        // Check diagonally (from bottom-left to top-right)
        for (row in 3 until numRows) {
            for (col in 0 until numColumns - 3) {
                if (_board[row][col].isGreen.value &&
                    _board[row - 1][col + 1].isGreen.value &&
                    _board[row - 2][col + 2].isGreen.value &&
                    _board[row - 3][col + 3].isGreen.value
                ) {
                    return true
                } else if (
                    _board[row][col].isMagenta.value &&
                    _board[row - 1][col + 1].isMagenta.value &&
                    _board[row - 2][col + 2].isMagenta.value &&
                    _board[row - 3][col + 3].isMagenta.value
                ) {
                    return true
                }
            }
        }

        // Check diagonally (from top-left to bottom-right)
        for (row in 0 until numRows - 3) {
            for (col in 0 until numColumns - 3) {
                if (_board[row][col].isGreen.value &&
                    _board[row + 1][col + 1].isGreen.value &&
                    _board[row + 2][col + 2].isGreen.value &&
                    _board[row + 3][col + 3].isGreen.value
                ) {
                    return true
                } else if (
                    _board[row][col].isMagenta.value &&
                    _board[row + 1][col + 1].isMagenta.value &&
                    _board[row + 2][col + 2].isMagenta.value &&
                    _board[row + 3][col + 3].isMagenta.value
                ) {
                    return true
                }
            }
        }

        return false
    }


}
