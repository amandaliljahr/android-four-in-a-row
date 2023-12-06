package com.example.sejudimp2022group13.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.sejudimp2022group13.viewmodel.GameViewModel
import io.garrit.android.multiplayer.GameResult
import io.garrit.android.multiplayer.SupabaseService

@Composable
fun ResultScreen (navController: NavController, gameViewModel: GameViewModel){
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val result = navBackStackEntry?.arguments?.getSerializable("result") as? GameResult

    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text("Game Result: ${result?.name}", fontWeight = FontWeight.Bold)

        when (result) {
            GameResult.WIN -> {
                Text("Congratulations! You won!")
            }
            GameResult.LOSE -> {
                Text("You lost! Better luck next time!")
            }
            GameResult.DRAW -> {
                Text("It's a draw!")
            }
            GameResult.SURRENDER -> {
                Text("You surrendered.")
            }

            else -> {

            }
        }

        Button(onClick = {
            navController.navigate(Screen.Lobby.route)
            gameViewModel.leaveGame()
        },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
        ) {
            Text("Back to Lobby")
        }
    }
}