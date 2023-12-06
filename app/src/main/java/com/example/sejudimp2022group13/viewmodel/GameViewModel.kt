package com.example.sejudimp2022group13.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sejudimp2022group13.dataclasses.GameBoard
import io.garrit.android.multiplayer.ActionResult
import io.garrit.android.multiplayer.GameResult
import io.garrit.android.multiplayer.Player
import io.garrit.android.multiplayer.ServerState
import io.garrit.android.multiplayer.SupabaseCallback
import io.garrit.android.multiplayer.SupabaseService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class GameViewModel: ViewModel(), SupabaseCallback {
    val serverState get() = SupabaseService.serverState
    val player: Player? = SupabaseService.player
    val users = SupabaseService.users
    val games = SupabaseService.games
    val currentGame = SupabaseService.currentGame
    private val gameBoard = GameBoard()

    val gameBoardState: Array<Array<Int>>
        get() = gameBoard.getBoard()

    // Expose a method to make a move in the game board
    // Remove function?
    suspend fun makeMove(column: Int) {
        if (serverState.value == ServerState.GAME) {

            // Call SupabaseService to release turn
            SupabaseService.releaseTurn()

            // Handle the move locally in the game board
            val player = SupabaseService.player
            if (player != null) {
                val playerInt = if (player.id == currentGame?.player1?.id) 1 else 2
                if (gameBoard.makeMove(column, playerInt)) {
                    // Check for connect four
                    if (checkForConnectFour()) {
                        // Handle game over
                        // Later on add redirection to resultScreen.
                    }
                }
            }
        }
    }

    suspend fun handleUserMove(column: Int) {
        if (serverState.value == ServerState.GAME) {
            // Call SupabaseService to release turn
            SupabaseService.releaseTurn()

            // Handle the move locally in the game board
            val player = player
            if (player != null) {
                val playerInt = if (player.id == currentGame?.player1?.id) 1 else 2
                if (gameBoard.makeMove(column, playerInt)) {
                    // Check for connect four
                    if (checkForConnectFour()) {
                        // Handle game over
                        // Later on, add redirection to the ResultScreen.
                    } else {
                        // Send the turn to the opponent
                        SupabaseService.sendTurn(column)

                        // Check for connect four again after the opponent's move
                        if (checkForConnectFour()) {
                            // Handle game over after the opponent's move
                            // Later on, add redirection to the ResultScreen.
                        } else if (gameBoard.isFull()) {
                            // Handle draw condition after the opponent's move
                            SupabaseService.gameFinish(GameResult.DRAW)
                            // Later on, add redirection to the ResultScreen for a draw.
                            // Example: navController.navigate(Screen.Result.route)
                        }
                    }
                }
            }
        }
    }

    // Expose a method to check for connect four
    fun checkForConnectFour(): Boolean {
        return gameBoard.checkForConnectFour()
    }

    init {
        SupabaseService.callbackHandler = this
    }

    suspend fun joinLobby(player: Player) {
        SupabaseService.joinLobby(player)
    }

    fun invite(opponent: Player) {
        viewModelScope.launch {
            SupabaseService.invite(opponent)
        }
    }

    // Example method for accepting an invite
    fun acceptInvite(gameId: String) {
        viewModelScope.launch {
            val game = SupabaseService.games.firstOrNull { it.id == gameId }
            game?.let {
                SupabaseService.acceptInvite(it)
            }
        }
    }

    // Example method for declining an invite
    fun declineInvite(gameId: String) {
        viewModelScope.launch {
            val game = SupabaseService.games.firstOrNull { it.id == gameId }
            game?.let {
                SupabaseService.declineInvite(it)
            }
        }
    }

    suspend fun releaseTurn() {
        SupabaseService.releaseTurn()
    }

    suspend fun sendTurn(x: Int, y: Int) {
        SupabaseService.sendTurn(x, y)
    }

    suspend fun sendAnswer(result: ActionResult) {
        SupabaseService.sendAnswer(result)
    }

    suspend fun leaveGame() {
        SupabaseService.leaveGame()
    }

    override suspend fun playerReadyHandler() {
        // Handle player ready event if needed
    }

    override suspend fun releaseTurnHandler() {
        // Handle release turn event if needed
    }

    override suspend fun actionHandler(x: Int, y: Int) {
        // Handle opponent's move (x, y) received from Supabase
        // Update local game board or state accordingly

        val playerInt = if (player?.id == currentGame?.player1?.id) 1 else 2
        gameBoard.makeMove(x, playerInt)

        // Maybe later use the existing gameBoardState property instead of doing it this way
    }

    override suspend fun answerHandler(status: ActionResult) {
        // Handle answer event if needed
    }

    override suspend fun finishHandler(status: GameResult) {
        // Handle finish event if needed
        if (status == GameResult.DRAW) {
            // Add logic to navigate to the ResultScreen for a draw
            // Example: navController.navigate(Screen.Result.route)
        }
    }
}
