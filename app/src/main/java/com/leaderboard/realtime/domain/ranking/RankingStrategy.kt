package com.leaderboard.realtime.domain.ranking

import com.leaderboard.realtime.domain.model.LeaderboardEntry

/**
 * Ranking strategy interface.
 * Allows for different ranking algorithms (standard, competition, etc.)
 */
interface RankingStrategy {
    /**
     * Calculates ranks for a list of entries sorted by score DESC.
     * 
     * Business rules:
     * - Leaderboard sorted by score DESC
     * - Same score → same rank
     * - Next rank should skip accordingly
     * 
     * Example:
     * - Score 100 → Rank 1
     * - Score 100 → Rank 1 (same score, same rank)
     * - Score 95 → Rank 3 (skip rank 2)
     * - Score 90 → Rank 4
     */
    fun calculateRanks(entries: List<LeaderboardEntry>): List<LeaderboardEntry>
}
