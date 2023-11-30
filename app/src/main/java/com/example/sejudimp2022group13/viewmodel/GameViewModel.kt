package com.example.sejudimp2022group13.viewmodel

import androidx.lifecycle.ViewModel
import com.example.sejudimp2022group13.dataclasses.GameBoard
import com.example.sejudimp2022group13.dataclasses.GameState
import com.example.sejudimp2022group13.dataclasses.Player
import io.garrit.android.multiplayer.ActionResult
import io.garrit.android.multiplayer.GameResult
import io.garrit.android.multiplayer.SupabaseCallback
import io.garrit.android.multiplayer.SupabaseService


//add link
class GameViewModel: ViewModel(), SupabaseCallback {
    private val players = mutableListOf<Player>() //lägga in färg?
    private var currentPlayerIndex = 0
    private val gameBoard = GameBoard()
    private var gameState = GameState.ONGOING

    init {
        SupabaseService.callbackHandler = this
    }

    fun startGame (player1: Player, player2: Player) {
        players.clear()
        players.add(player1)
        players.add(player2)
        currentPlayerIndex = 0
        gameBoard.resetBoard()
        gameState = GameState.ONGOING
    }

    private fun switchPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1 ) % players.size
    }

    fun makeMove(column: Int): Boolean {
        if (gameState != GameState.ONGOING) {
            return false
        }
        val currentPlayer = players[currentPlayerIndex]
        if (gameBoard.makeMove(column, currentPlayer.color ?: "")) {
            if (gameBoard.checkForWin(0, column)) {
                gameState = GameState.WON
            } else if (gameBoard.isBoardFull()) {
                gameState = GameState.DRAW
            } else {
                switchPlayer()
            }
            return true
        }
        return false
    }

    fun getPlayers(): List<Player> {
        return players
    }

    fun getCurrentPlayer(): Player {
        return players[currentPlayerIndex]
    }

    fun getGameState(): GameState {
        return gameState
    }

    override suspend fun playerReadyHandler() {
        println("Not yet implemented")
    }

    override suspend fun releaseTurnHandler() {
        println("Not yet implemented")
    }

    override suspend fun actionHandler(x: Int, y: Int) {
        println("Not yet implemented $x, $y")
    }

    override suspend fun answerHandler(status: ActionResult) {
        println("Not yet implemented")
    }

    override suspend fun finishHandler(status: GameResult) {
        println("Not yet implemented")
    }
}
