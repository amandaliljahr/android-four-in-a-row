package com.example.sejudimp2022group13.dataclasses

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList

// Add method to update the game board state to reflect disc placement

class GameBoard {
    private val numRows = 6
    private val numColumns = 7
    private val _board = mutableStateOf(mutableStateListOf<SnapshotStateList<Int>>())

    init {
        for (i in 0 until numRows) {
            val row = SnapshotStateList<Int>()
            for (j in 0 until numColumns) {
                row.add(0)
            }
            _board.value.add(row)
        }
    }

    data class MoveResult(val player: Int, val color: Int)

    //change to mutablestatelistof instead, snapshotstatelist
    // init function to initialize functions

    //Add player's disc to specified column if there is space, checks if you can place
    fun makeMove(column: Int, player: Int): MoveResult? {
        for (row in numRows -1 downTo 0) {
            if (board[row][column] == 0) {
                board[row][column] = player
                return MoveResult(player, board[row][column])
            }
        }
        return null // Column is full
    }

    fun isFull(): Boolean {
        for (row in 0 until numRows) {
            for (col in 0 until numColumns) {
                if (board[row][col] == 0) {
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
                if (board[row][col] != 0 &&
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
                if (board[row][col] != 0 &&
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
                if (board[row][col] != 0 &&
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
                if (board[row][col] != 0 &&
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
    val board: SnapshotStateList<SnapshotStateList<Int>> get() = _board.value

    // Extension function to convert List to SnapshotStateList
    private fun List<Int>.toSnapshotStateList(): SnapshotStateList<Int> {
        return SnapshotStateList<Int>().apply {
            addAll(this@toSnapshotStateList)
        }
    }
}
