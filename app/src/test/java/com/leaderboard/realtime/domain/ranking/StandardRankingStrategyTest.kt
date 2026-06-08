package com.leaderboard.realtime.domain.ranking

import com.leaderboard.realtime.domain.model.LeaderboardEntry
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for StandardRankingStrategy.
 * 
 * These tests verify the ranking logic correctness:
 * - Same score gets same rank
 * - Next rank skips tied players
 * - Rankings are calculated correctly for various scenarios
 */
class StandardRankingStrategyTest {
    
    private lateinit var rankingStrategy: StandardRankingStrategy
    
    @Before
    fun setup() {
        rankingStrategy = StandardRankingStrategy()
    }
    
    @Test
    fun `test empty list returns empty`() {
        val entries = emptyList<LeaderboardEntry>()
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(0, result.size)
    }
    
    @Test
    fun `test single entry gets rank 1`() {
        val entries = listOf(
            LeaderboardEntry("p1", "Player1", 100, 0)
        )
        
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(1, result.size)
        assertEquals(1, result[0].rank)
    }
    
    @Test
    fun `test distinct scores get sequential ranks`() {
        val entries = listOf(
            LeaderboardEntry("p1", "Player1", 100, 0),
            LeaderboardEntry("p2", "Player2", 90, 0),
            LeaderboardEntry("p3", "Player3", 80, 0)
        )
        
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(3, result.size)
        assertEquals(1, result[0].rank)
        assertEquals(2, result[1].rank)
        assertEquals(3, result[2].rank)
    }
    
    @Test
    fun `test same scores get same rank`() {
        val entries = listOf(
            LeaderboardEntry("p1", "Player1", 100, 0),
            LeaderboardEntry("p2", "Player2", 100, 0),
            LeaderboardEntry("p3", "Player3", 90, 0)
        )
        
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(3, result.size)
        assertEquals(1, result[0].rank)  // Both 100s get rank 1
        assertEquals(1, result[1].rank)  // Both 100s get rank 1
        assertEquals(3, result[2].rank)  // 90 gets rank 3 (skips rank 2)
    }
    
    @Test
    fun `test multiple ties skip ranks correctly`() {
        val entries = listOf(
            LeaderboardEntry("p1", "Player1", 100, 0),
            LeaderboardEntry("p2", "Player2", 100, 0),
            LeaderboardEntry("p3", "Player3", 100, 0),
            LeaderboardEntry("p4", "Player4", 90, 0),
            LeaderboardEntry("p5", "Player5", 90, 0),
            LeaderboardEntry("p6", "Player6", 80, 0)
        )
        
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(6, result.size)
        assertEquals(1, result[0].rank)  // 100
        assertEquals(1, result[1].rank)  // 100
        assertEquals(1, result[2].rank)  // 100
        assertEquals(4, result[3].rank)  // 90 (skips 2,3)
        assertEquals(4, result[4].rank)  // 90
        assertEquals(6, result[5].rank)  // 80 (skips 5)
    }
    
    @Test
    fun `test all same scores get rank 1`() {
        val entries = listOf(
            LeaderboardEntry("p1", "Player1", 100, 0),
            LeaderboardEntry("p2", "Player2", 100, 0),
            LeaderboardEntry("p3", "Player3", 100, 0),
            LeaderboardEntry("p4", "Player4", 100, 0)
        )
        
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(4, result.size)
        result.forEach { entry ->
            assertEquals(1, entry.rank)
        }
    }
    
    @Test
    fun `test entries must be pre-sorted by score DESC`() {
        // This test assumes entries are already sorted by score DESC
        // The strategy doesn't sort, it just assigns ranks
        val entries = listOf(
            LeaderboardEntry("p1", "Player1", 100, 0),
            LeaderboardEntry("p2", "Player2", 95, 0),
            LeaderboardEntry("p3", "Player3", 95, 0),
            LeaderboardEntry("p4", "Player4", 90, 0)
        )
        
        val result = rankingStrategy.calculateRanks(entries)
        
        assertEquals(4, result.size)
        assertEquals(1, result[0].rank)
        assertEquals(2, result[1].rank)
        assertEquals(2, result[2].rank)
        assertEquals(4, result[3].rank)
    }
}
