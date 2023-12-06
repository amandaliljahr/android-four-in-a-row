package com.example.sejudimp2022group13.dataclasses

// Add method to update the game board state to reflect disc placement

class GameBoard {
    private val numRows = 6
    private val numColumns = 7
    private val board: Array<Array<Int>> = Array(numRows) { Array(numColumns) { 0 } } //change to mutablestatelistof instead, snapshotstatelist
                                    //init function to initialize functions

    //Add player's disc to specified column if there is space, checks if you can place
    fun makeMove(column: Int, player: Int): Boolean {
        for (row in numRows -1 downTo 0) {
            if (board[row][column] == 0) {
                board[row][column] = player
                return true
            }
        }
        return false // Column is full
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

    fun getBoard(): Array<Array<Int>> {
        return board
    }

}
