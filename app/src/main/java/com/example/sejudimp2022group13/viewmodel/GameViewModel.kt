package com.example.sejudimp2022group13.viewmodel

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.sejudimp2022group13.dataclasses.Cell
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

class GameViewModel: ViewModel(), SupabaseCallback {
    val serverState
        get() = SupabaseService.serverState
    val player: Player?
        get() = SupabaseService.player
    val users
        get() = SupabaseService.users
    val games
        get() = SupabaseService.games
    val currentGame
        get() = SupabaseService.currentGame

    val currentPlayerName: String?
        get() = player?.name

    val opponentPlayerName: String?
        get() = currentGame?.let {
            if (player?.id == it.player1?.id) {
                it.player2?.name
            } else {
                it.player1?.name
            }
        }

    private val gameBoard = GameBoard()
    private val _gameResult = MutableStateFlow<GameResult?>(null)
    //val gameResult: StateFlow<GameResult?> = _gameResult
    // Callback that is set from GameScreen to handle navigation when game finishes
    var onNavigateToResultScreen: (GameResult) -> Unit = {}

    private val _isPlayerTurn = MutableStateFlow(false)
    val isPlayerTurn: StateFlow<Boolean> = _isPlayerTurn

    // Access the state of the game board through the getBoard function
    val gameBoardState: List<List<Cell>>
        get() = gameBoard.gameGrid

    // Calls gameFinish and sets the appropriate result (win or draw)
    suspend fun handleUserMove(column: Int) {
        println("handleUserMove 1 c: $column")

        if (!_isPlayerTurn.value){
            return
        }
        if (serverState.value != ServerState.GAME) {
            return
        }
        println("handleUserMove 2")
        val player = player ?: return
        println("handleUserMove 3 ${player.id} | ${currentGame?.player1?.id} | ${currentGame?.player1} | $currentGame | ${SupabaseService.currentGame}")

        // Represent current player
        val playerInt = if (player.id == currentGame?.player1?.id) 1 else 2
        println("handleUserMove 4 playerInt: $playerInt")

        // Call SupabaseService to send the turn to the opponent
        // Handle the move locally in the game board
        if (gameBoard.makeMove(column, playerInt)) {
            println("handleUserMove 5")
            // Check for connect four
            if (checkForConnectFour()) {
                println("handleUserMove 6")
                // Handle game over
                SupabaseService.gameFinish(GameResult.LOSE) // Assuming it's a win
                _gameResult.value = GameResult.WIN
                onNavigateToResultScreen(GameResult.WIN)
            } else if (gameBoard.isFull()) {
                println("handleUserMove 7")
                // Handle draw condition after the opponent's move
                SupabaseService.gameFinish(GameResult.DRAW)
                _gameResult.value = GameResult.DRAW
                onNavigateToResultScreen(GameResult.DRAW)
                // Later on, add redirection to the ResultScreen for a draw.
                // Example: navController.navigate(Screen.Result.route)
            } else {
                _isPlayerTurn.value = false
                println("handleUserMove 8")
                println("Sending turn: $column")
                SupabaseService.sendTurn(column)
                println("Releasing turn")
                SupabaseService.releaseTurn()
            }
            // Call SupabaseService to release turn at the end
        } else println("handleUserMove Invalid move")
    }

    // Expose a method to check for connect four
    private fun checkForConnectFour(): Boolean {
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

    fun playerReady() {
        println("Sending playerReady")
        viewModelScope.launch {
            SupabaseService.playerReady()
        }
    }

    fun leaveGame() {
        viewModelScope.launch {
            SupabaseService.leaveGame()
        }
    }

    override suspend fun playerReadyHandler() {
        println("PlayerReadyHandler ${player?.id} ${currentGame?.player1?.id}")
        // Handle player ready event if needed
        _isPlayerTurn.value = player?.id == currentGame?.player1?.id
        println("PlayerReadyHandler ${_isPlayerTurn.value}")
    }

    //keep track of
    override suspend fun releaseTurnHandler() {
        println("Release turn handler")
        _isPlayerTurn.value = true
    }

    override suspend fun actionHandler(x: Int, y: Int) {
        // Handle opponent's move (x, y) received from Supabase
        // Update local game board or state accordingly
        println("actionHandler: $x")

        val playerInt = if (player?.id == currentGame?.player1?.id) 2 else 1
        println("actionHandler playerInt: $playerInt")
        gameBoard.makeMove(x, playerInt)
    }

    override suspend fun answerHandler(status: ActionResult) {
        // Handle answer event if needed
    }

    //Updates gameResult state flow with provided game result
    // Trigger the callback to navigate to the ResultScreen

    override suspend fun finishHandler(status: GameResult) {
        println("finishHandler $status")
        _gameResult.value = status
        // Handle finish event if needed
        onNavigateToResultScreen(status)
    }

    fun resetGame() {
        gameBoard.reset()
    }



}
