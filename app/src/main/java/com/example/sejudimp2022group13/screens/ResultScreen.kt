package com.example.sejudimp2022group13.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.sejudimp2022group13.viewmodel.GameViewModel
import io.garrit.android.multiplayer.GameResult
import io.garrit.android.multiplayer.Player
import io.garrit.android.multiplayer.ServerState
import io.garrit.android.multiplayer.SupabaseService

@Composable
fun ResultScreen (navController: NavController, gameViewModel: GameViewModel){
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val result = navBackStackEntry?.arguments?.getString("result")
    val serverState by gameViewModel.serverState.collectAsState()

    LaunchedEffect(serverState) {
        when (serverState) {
            ServerState.LOBBY -> {
                navController.navigate(Screen.Lobby.route)
            }
            else -> {

            }
        }
    }

    Box (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ){
        Column (
            modifier = Modifier
                .background(Color.Transparent)
                .border(2.dp, Color.Black, MaterialTheme.shapes.medium)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text("Game Result: $result",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (result) {
                "win" -> {
                    Text("Congratulations! You won!", fontSize = 25.sp)
                }
                "lose" -> {
                    Text("You lost! Better luck next time!", fontSize = 25.sp)
                }
                "draw" -> {
                    Text("It's a draw!", fontSize = 25.sp)
                }
                "surrender" -> {
                    Text("You surrendered.", fontSize = 25.sp)
                }

                else -> {
                    println("Unknown result! $result")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                gameViewModel.leaveGame()
                gameViewModel.player?.let {currentPlayer ->
                    gameViewModel.joinLobby(currentPlayer)
                }
                gameViewModel.resetGame()


                val navOptions = NavOptions.Builder()
                    .setPopUpTo(Screen.Lobby.route, inclusive = true)
                    .build()
                println("Navigating to Lobby...")
                navController.navigate(Screen.Lobby.route, navOptions)
            },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
            ) {
                Text("Back to Lobby",
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Serif,
                )
            }
        }
    }


}