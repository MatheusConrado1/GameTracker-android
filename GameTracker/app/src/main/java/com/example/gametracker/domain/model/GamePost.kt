package com.example.gametracker.domain.model

data class GamePost(
    val id: Long = 0,
    val gameId: Long,
    val imagePath: String,
    val caption: String,
    val date: Long
)