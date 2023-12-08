package com.example.sejudimp2022group13.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sejudimp2022group13.viewmodel.GameViewModel
import io.garrit.android.multiplayer.ServerState

@Composable
fun LobbyScreen (navController: NavController, gameViewModel: GameViewModel) {
    val connectedUsers by rememberUpdatedState(gameViewModel.users)
    val games by rememberUpdatedState(gameViewModel.games)
    val serverState by gameViewModel.serverState.collectAsState()
    var buttonTextMap by remember { mutableStateOf(mapOf<String, String>()) }

    LaunchedEffect(serverState) {
        when (serverState) {
            ServerState.GAME,
            ServerState.LOADING_GAME -> {
                println("Navigating to GameScreen")
                navController.navigate(Screen.Game.route)
                gameViewModel.playerReady()
            }
            ServerState.LOBBY -> {
                println("In lobby state")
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
        Box (
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color.Black, MaterialTheme.shapes.medium)
                .padding(8.dp)
        ){
            Text(
                text = "Connected Players: ",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                fontFamily = FontFamily.Serif,
            )
        }
        LazyColumn {
            items(connectedUsers) { user ->
                if (user.id != gameViewModel.player?.id) {
                    Row (
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ){
                        Text(user.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        val userButtonText = buttonTextMap[user.id] ?: "Challenge"
                        Button(
                            onClick = {
                                gameViewModel.invite(user)
                                buttonTextMap = buttonTextMap + (user.id to "Challenge Sent")
                            },
                            modifier = Modifier.padding(start = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
                        ) {
                            Text(
                                userButtonText,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                            )
                        }
                    }
                }
            }
        }
        Box (
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color.Black, MaterialTheme.shapes.medium)
                .padding(8.dp)
        ){
            Text(
                text = "Received Challenges: ",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                fontFamily = FontFamily.Serif,
            )
        }
        LazyColumn {
            items(games) { game ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Challenged by: ${game.player1.name}",
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                gameViewModel.acceptInvite(game.id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
                        ) {
                            Text(
                                text = "Accept",
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = {
                                gameViewModel.declineInvite(game.id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
                        ) {
                            Text(
                                text = "Decline",
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif,
                            )
                        }
                    }
                }
            }
        }
    }
}

