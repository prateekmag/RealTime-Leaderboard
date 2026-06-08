package com.leaderboard.realtime.data.model

/**
 * Represents a player in the game system.
 */
data class Player(
    val id: String,
    val name: String,
    val initialScore: Int = 0
)
