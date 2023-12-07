package com.example.sejudimp2022group13.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sejudimp2022group13.dataclasses.GameBoard
import com.example.sejudimp2022group13.viewmodel.GameViewModel
import io.garrit.android.multiplayer.GameResult
import kotlinx.coroutines.launch


// Add method to handle user input like tapping on a column to place a disc


@Composable
fun GameScreen(navController: NavController, gameViewModel: GameViewModel, gameBoardViewModel: GameBoard = viewModel()) {
    val gameBoardState = gameViewModel.gameBoardState
    val coroutineScope = rememberCoroutineScope()
    val gameResult by gameViewModel.gameResult.collectAsState()


    val gameBoard = gameBoardViewModel.createGameBoard()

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
    ) {
        LazyColumn {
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
                                cellColor.isGreen.value -> Color.Green
                                cellColor.isMagenta.value -> Color.Magenta
                                else -> Color.Red
                            }),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            // Optionally, you can include content here
                        }
                    }
                }
            }
        }

        // Check for gameResult and navigate accordingly
        //if (gameResult != null) {
        //    navController.navigate(Screen.Result.route)
        //}
    }
}

@Composable
fun GameBoardViewCell(cell: Color) {
    // You can customize how each cell is displayed, e.g., using GameBoardView
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(text = cell.toString())
    }
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    val exampleGameBoardState = List(6) { List(7) { 0 } } // Example game board state

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn {
            items(exampleGameBoardState) { row ->
                Row {
                    row.forEach { cell ->
                        Button(
                            onClick = {
                                // To be implemented: Handle button click, make a move and more.
                            },
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            Text(text = cell.toString())
                        }
                    }
                }
            }
        }
    }
}