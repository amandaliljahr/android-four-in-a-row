package com.example.sejudimp2022group13.dataclasses

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color

// Add method to update the game board state to reflect disc placement

class GameBoard {
    private val numRows = 6
    private val numColumns = 7
    private val emptyColor = Color.White
    private val player1Color = Color.Green
    private val player2Color = Color.Magenta
    private val _board = mutableStateOf(mutableStateListOf<SnapshotStateList<Color>>())

    init {
        for (i in 0 until numRows) {
            val row = SnapshotStateList<Color>()
            for (j in 0 until numColumns) {
                row.add(emptyColor)
            }
            _board.value.add(row)
        }
    }

    fun makeMove(column: Int, player: Int): Boolean {
        val playerColor = if (player == 1) player1Color else player2Color

        for (row in numRows - 1 downTo 0) {
            if (_board.value[row][column] == emptyColor) {
                _board.value[row][column] = playerColor
                return true
            }
        }
        return false // Column is full
    }

    fun isFull(): Boolean {
        for (row in 0 until numRows) {
            for (col in 0 until numColumns) {
                if (_board.value[row][col] == emptyColor) {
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
                if (board[row][col] != emptyColor &&
                    board[row][col] == board[row][col + 1] &&
                    board[row][col] == board[row][col + 2] &&
                    board[row][col] == board[row][col + 3]
                ) {
                    return true
                }
            }
        }

        // Check vertically
        for (row in 0 until numRows - 3) {
            for (col in 0 until numColumns) {
                if (board[row][col] != emptyColor &&
                    board[row][col] == board[row + 1][col] &&
                    board[row][col] == board[row + 2][col] &&
                    board[row][col] == board[row + 3][col]
                ) {
                    return true
                }
            }
        }

        // Check diagonally (from bottom-left to top-right)
        for (row in 3 until numRows) {
            for (col in 0 until numColumns - 3) {
                if (board[row][col] != emptyColor &&
                    board[row][col] == board[row - 1][col + 1] &&
                    board[row][col] == board[row - 2][col + 2] &&
                    board[row][col] == board[row - 3][col + 3]
                ) {
                    return true
                }
            }
        }

        // Check diagonally (from top-left to bottom-right)
        for (row in 0 until numRows - 3) {
            for (col in 0 until numColumns - 3) {
                if (board[row][col] != emptyColor &&
                    board[row][col] == board[row + 1][col + 1] &&
                    board[row][col] == board[row + 2][col + 2] &&
                    board[row][col] == board[row + 3][col + 3]
                ) {
                    return true
                }
            }
        }

        return false
    }


    // Access the current state through the state property
    val board: SnapshotStateList<SnapshotStateList<Color>> get() = _board.value

}