package com.example.sejudimp2022group13.viewmodel

import androidx.lifecycle.ViewModel
import io.garrit.android.multiplayer.ActionResult
import io.garrit.android.multiplayer.GameResult
import io.garrit.android.multiplayer.Player
import io.garrit.android.multiplayer.ServerState
import io.garrit.android.multiplayer.SupabaseCallback
import io.garrit.android.multiplayer.SupabaseService
import kotlinx.coroutines.flow.MutableStateFlow


//add link
class GameViewModel: ViewModel(), SupabaseCallback {
    val serverState: MutableStateFlow<ServerState> = SupabaseService.serverState
    val player: Player? = SupabaseService.player
    val users = SupabaseService.users
    val games = SupabaseService.games
    val currentGame = SupabaseService.currentGame

    init {
        SupabaseService.callbackHandler = this
    }

    suspend fun joinLobby(player: Player) {
        SupabaseService.joinLobby(player)
    }


    suspend fun invite(opponent: Player) {
        SupabaseService.invite(opponent)
    }

    suspend fun acceptInvite(gameId: String) {
        val game = SupabaseService.games.firstOrNull { it.id == gameId }
        if (game != null) {
            SupabaseService.acceptInvite(game)
        }
    }

    suspend fun declineInvite(gameId: String) {
        val game = SupabaseService.games.firstOrNull { it.id == gameId }
        if (game != null) {
            SupabaseService.declineInvite(game)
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
        // Handle action event if needed
    }

    override suspend fun answerHandler(status: ActionResult) {
        // Handle answer event if needed
    }

    override suspend fun finishHandler(status: GameResult) {
        // Handle finish event if needed
    }
}
