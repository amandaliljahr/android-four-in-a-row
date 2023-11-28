package com.example.sejudimp2022group13.dataclasses

//add link

class GameBoard {
    private val numRows = 6
    private val numColumns = 7
    private val board: Array<Array<String?>> = Array(numRows) { arrayOfNulls(numColumns) }

    fun makeMove(column: Int, playerColor: String): Boolean {
        for (row in numRows - 1 downTo 0) {
            if (board[row][column] == null) {
                board[row][column] == playerColor
                return true
            }
        }
        return false
    }

    private fun checkLine(startRow: Int, startColumn: Int, rowDelta: Int, colDelta: Int, playerColor: String): Boolean {
        for (i in 0 until 4) {
            val row = startRow + i * rowDelta
            val col = startColumn + i * colDelta

            if (row < 0 || row >= numRows || col < 0 || board[row][col] != playerColor) {
                return false
            }
        }
        return true
    }

    fun checkForWin(row: Int, column: Int): Boolean {
        val playerColor = board[row][column] ?: return false

        if (checkLine(row, 0, 0, 1, playerColor)) return true
        if (checkLine(0, column, 1, 0, playerColor)) return true
        if (checkLine(row, column, 1, 0, playerColor)) return true
        if (checkLine(row, column, -1, 1, playerColor)) return true

        return false
    }

    fun isBoardFull(): Boolean {
        for (row in 0 until numRows) {
            for (col in 0 until numColumns) {
                if (board[row][col] == null) {
                    return false
                }
            }
        }
        return true
    }

    fun resetBoard() {
        for (row in 0 until numRows) {
            for (col in 0 until numColumns) {
                board[row][col] = null
            }
        }
    }
}




