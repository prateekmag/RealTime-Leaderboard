package com.leaderboard.realtime.domain.model

/**
 * Represents a single entry in the leaderboard.
 * This is the domain model used by the Leaderboard Module.
 */
data class LeaderboardEntry(
    val playerId: String,
    val playerName: String,
    val score: Int,
    val rank: Int,
    val scoreChanged: Boolean = false  // For UI animation
)
