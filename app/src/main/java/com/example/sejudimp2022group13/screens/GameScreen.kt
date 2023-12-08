package com.example.sejudimp2022group13.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sejudimp2022group13.dataclasses.GameBoard
import com.example.sejudimp2022group13.viewmodel.GameViewModel
import io.garrit.android.multiplayer.GameResult
import kotlinx.coroutines.launch


@Composable
fun GameScreen(navController: NavController, gameViewModel: GameViewModel, gameBoardViewModel: GameBoard = viewModel()) {
    val gameBoardState = gameViewModel.gameBoardState
    val coroutineScope = rememberCoroutineScope()
    val isPlayerTurn = gameViewModel.isPlayerTurn.collectAsState().value

    // Set the callback for navigation in the ViewModel
    gameViewModel.onNavigateToResultScreen = {
        println("onNavigateToResultScreen Result: $it")
        val route = Screen.Result.route.replace("{result}", when(it) {
            GameResult.LOSE -> "lose"
            GameResult.WIN -> "win"
            GameResult.DRAW -> "draw"
            GameResult.SURRENDER -> "surrender"
            else -> "unknown"
        })
        println("route: $route")
        navController.navigate(route)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column (
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.align(Alignment.Center)
        ){
            LazyColumn(
                modifier = Modifier
                    .border(2.dp, Color.Black, MaterialTheme.shapes.medium)
                    .padding(10.dp)
            ) {
                items(gameBoardState) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEachIndexed { colIndex, cellColor ->
                            Button(
                                onClick = {
                                    // Call the function to handle the move
                                    coroutineScope.launch {
                                        gameViewModel.handleUserMove(colIndex)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = when {
                                    cellColor.isGreen.value -> Color(0xFF1B6FB9)
                                    cellColor.isMagenta.value -> Color(0xFFF830CD)
                                    else -> Color.White
                                }),
                                modifier = Modifier
                                    .aspectRatio(1f) // Make the button a circle
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color.White, MaterialTheme.shapes.medium)
                                        .fillMaxSize()
                                ) {
                                }
                            }
                        }
                    }
                }
            }
            Text(
                text = if (isPlayerTurn) {
                    "Your turn, ${gameViewModel.currentPlayerName}!"
                } else {
                    "${gameViewModel.opponentPlayerName}'s turn!"
                },
                color = Color.Black,
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color.Black
                ),
                modifier = Modifier
                    .padding(top = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}


