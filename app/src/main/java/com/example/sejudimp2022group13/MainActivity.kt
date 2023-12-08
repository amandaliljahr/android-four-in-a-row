package com.example.sejudimp2022group13

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sejudimp2022group13.screens.GameScreen
import com.example.sejudimp2022group13.screens.LobbyScreen
import com.example.sejudimp2022group13.screens.LoginScreen
import com.example.sejudimp2022group13.screens.MainScreen
import com.example.sejudimp2022group13.screens.ResultScreen
import com.example.sejudimp2022group13.screens.Screen
import com.example.sejudimp2022group13.ui.theme.Sejudimp2022group13Theme
import com.example.sejudimp2022group13.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            val navController = rememberNavController()

            val gameViewModel = GameViewModel()

            Sejudimp2022group13Theme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    val gradientBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEC94EC),
                            Color(0xFF7C7CDA)
                        )
                    )
                    Box (
                        modifier = Modifier
                            .fillMaxSize()
                            .background(brush = gradientBrush)
                    ){
                        NavHost(navController = navController, startDestination = Screen.Main.route){
                            composable(route = Screen.Main.route){
                                MainScreen(navController = navController)
                            }
                            composable(route = Screen.Lobby.route){
                                LobbyScreen(navController = navController, gameViewModel = gameViewModel)
                            }
                            composable(route = Screen.Login.route){
                                LoginScreen(navController = navController, gameViewModel = gameViewModel)
                            }
                            composable(route = Screen.Game.route){
                                GameScreen(navController = navController, gameViewModel = gameViewModel)
                            }
                            composable(route = Screen.Result.route){
                                println("MainActivity Result: ${it.arguments?.getString("result")}")
                                ResultScreen(navController = navController, gameViewModel = gameViewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
