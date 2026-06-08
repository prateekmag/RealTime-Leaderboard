package com.leaderboard.realtime.domain.ranking

import com.leaderboard.realtime.domain.model.LeaderboardEntry

/**
 * Standard ranking strategy implementation.
 * 
 * Ranking rules:
 * - Entries must be pre-sorted by score DESC
 * - Same score gets same rank
 * - Next rank skips the count of tied players
 * 
 * This logic lives in the domain layer, separate from UI and ViewModel,
 * making it testable and reusable.
 */
class StandardRankingStrategy : RankingStrategy {
    
    override fun calculateRanks(entries: List<LeaderboardEntry>): List<LeaderboardEntry> {
        if (entries.isEmpty()) return emptyList()
        
        val rankedEntries = mutableListOf<LeaderboardEntry>()
        var currentRank = 1
        var previousScore: Int? = null
        var tiedCount = 0
        
        entries.forEachIndexed { index, entry ->
            if (previousScore == null) {
                // First entry
                rankedEntries.add(entry.copy(rank = currentRank))
            } else if (entry.score == previousScore) {
                // Same score as previous - same rank
                tiedCount++
                rankedEntries.add(entry.copy(rank = currentRank))
            } else {
                // Different score - calculate new rank
                currentRank = index + 1
                tiedCount = 0
                rankedEntries.add(entry.copy(rank = currentRank))
            }
            
            previousScore = entry.score
        }
        
        return rankedEntries
    }
}
