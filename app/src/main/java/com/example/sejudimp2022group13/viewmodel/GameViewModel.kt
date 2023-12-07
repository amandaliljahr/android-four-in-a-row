package com.example.sejudimp2022group13.viewmodel

import androidx.compose.runtime.snapshots.SnapshotStateList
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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Communication with SupabaseService to send information back and forth

class GameViewModel: ViewModel(), SupabaseCallback {
    val serverState
        get() = SupabaseService.serverState
    val player: Player?
        get() = SupabaseService.player
    val users = SupabaseService.users
    val games = SupabaseService.games
    val currentGame = SupabaseService.currentGame
    private val gameBoard = GameBoard()
    private val _gameResult = MutableStateFlow<GameResult?>(null)
    val gameResult: StateFlow<GameResult?> = _gameResult

    // Callback that is set from GameScreen to handle navigation when game finishes
    var onNavigateToResultScreen: () -> Unit = {}

    // Access the state of the game board through the getBoard function
    val gameBoardState: SnapshotStateList<SnapshotStateList<Int>>
        get() = gameBoard.board

    // Handles user moves and checks for win or draw
    // Calls gameFinish and sets the appropriate result (win or draw)
    suspend fun handleUserMove(column: Int) {
        if (serverState.value != ServerState.GAME) {
            return
        }

        val player = player ?: return

        // Represent current player
        val playerInt = if (player.id == currentGame?.player1?.id) 1 else 2

        // Call SupabaseService to send the turn to the opponent
        // Handle the move locally in the game board
        val moveResult = gameBoard.makeMove(column, playerInt)
        moveResult?.let { result ->
            SupabaseService.sendTurn(column)

            // Check for connect four
            if (checkForConnectFour()) {
                // Handle game over
                SupabaseService.gameFinish(GameResult.WIN) // Assuming it's a win
                // Later on, add redirection to the ResultScreen.
            } else if (gameBoard.isFull()) {
                // Handle draw condition after the opponent's move
                SupabaseService.gameFinish(GameResult.DRAW)
                // Later on, add redirection to the ResultScreen for a draw.
                // Example: navController.navigate(Screen.Result.route)
            } else {
                SupabaseService.releaseTurn()
            }

            // Call SupabaseService to release turn at the end
        }
    }


    // ... existing code ...


    //releaseTurn happens in the end

    // Expose a method to check for connect four
    fun checkForConnectFour(): Boolean {
        return gameBoard.checkForConnectFour()
    }

    // Connection between the SupabaseService and GameViewModel
    init {
        SupabaseService.callbackHandler = this
    }

    fun joinLobby(player: Player) {
        viewModelScope.launch {
            SupabaseService.joinLobby(player)
        }
    }

    fun invite(opponent: Player) {
        viewModelScope.launch {
            SupabaseService.invite(opponent)
        }
    }

    fun acceptInvite(gameId: String) {
        viewModelScope.launch {
            val game = SupabaseService.games.firstOrNull { it.id == gameId }
            game?.let {
                SupabaseService.acceptInvite(it)
            }
        }
    }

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
    fun leaveGame() {
        viewModelScope.launch {
            SupabaseService.leaveGame()
        }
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

    //Updates gameResult state flow with provided game result
    // Trigger the callback to navigate to the ResultScreen

    override suspend fun finishHandler(status: GameResult) {
        _gameResult.value = status
        // Handle finish event if needed
        when (status) {
            GameResult.WIN -> {
                onNavigateToResultScreen.invoke()

            }
            else -> {
                onNavigateToResultScreen.invoke()
            }
        }
    }
}
