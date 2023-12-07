package com.example.sejudimp2022group13.screens

sealed class Screen (val route: String) {
    object Main : Screen(route = "main")
    object Login : Screen(route = "login")
    object Lobby : Screen(route = "lobby")
    object Game : Screen(route = "game")
    object Result : Screen(route = "result/{result}")
}
