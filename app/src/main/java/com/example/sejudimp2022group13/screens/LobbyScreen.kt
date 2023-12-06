package com.example.sejudimp2022group13.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sejudimp2022group13.viewmodel.GameViewModel
import io.garrit.android.multiplayer.Game
import io.garrit.android.multiplayer.Player
import io.garrit.android.multiplayer.ServerState
import kotlinx.coroutines.launch

@Composable
fun LobbyScreen (navController: NavController, gameViewModel: GameViewModel) {
    val connectedUsers by rememberUpdatedState(gameViewModel.users)
    val games by rememberUpdatedState(gameViewModel.games)
    val coroutineScope = rememberCoroutineScope()
    val serverState by gameViewModel.serverState.collectAsState()

    LaunchedEffect(serverState) {
        when (serverState) {
            ServerState.LOADING_GAME -> {
                navController.navigate(Screen.Game.route)
            }
            ServerState.GAME -> {
                navController.navigate(Screen.Game.route)
            }
            else -> {

            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Connected Players: ", fontWeight = FontWeight.Bold)
        LazyColumn {
            items(connectedUsers) { user ->
                Row (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text(user.name)
                    Button(onClick = {
                        println("Challenge button clicked")
                        if (user.id != gameViewModel.player?.id) {
                            coroutineScope.launch {
                                println("Inviting user: ${user.name}")
                                gameViewModel.invite(user)
                                println("Games: ${games}")
                            }
                        }
                    },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Challenge")
                    }
                }
            }
        }


        Text("Received Challenges: ", fontWeight = FontWeight.Bold)
        LazyColumn {
            items(games.filter { it.player2.id == gameViewModel.player?.id }) {game ->
                Row (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text("Challenged by: ${game.player1.name}")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    gameViewModel.acceptInvite(game.id)
                                    navController.navigate(Screen.Game.route)
                                    ServerState.LOADING_GAME

                                }
                            }
                        ) {
                            Text("Accept")
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    gameViewModel.declineInvite(game.id)
                                }
                            }
                        ) {
                            Text("Decline")
                        }
                    }
                }
            }
        }
    }
}
