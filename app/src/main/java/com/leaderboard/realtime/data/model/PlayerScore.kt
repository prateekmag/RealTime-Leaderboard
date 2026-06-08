package com.leaderboard.realtime.data.model

/**
 * Represents a score update event from the game engine.
 * This is the data model emitted by the Score Generator module.
 */
data class ScoreUpdate(
    val playerId: String,
    val playerName: String,
    val score: Int,
    val timestamp: Long = System.currentTimeMillis()
)
