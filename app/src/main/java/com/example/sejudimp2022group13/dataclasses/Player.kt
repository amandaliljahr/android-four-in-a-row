package com.example.sejudimp2022group13.dataclasses

import java.util.UUID

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: String? = null,
    var isReady: Boolean = false
) {
    fun makeMove() {

    }
}