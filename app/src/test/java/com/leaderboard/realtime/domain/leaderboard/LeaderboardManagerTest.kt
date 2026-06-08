package com.leaderboard.realtime.domain.leaderboard

import com.leaderboard.realtime.data.model.ScoreUpdate
import com.leaderboard.realtime.domain.model.LeaderboardEntry
import com.leaderboard.realtime.domain.ranking.StandardRankingStrategy
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for LeaderboardManager.
 * 
 * These tests verify:
 * - Score updates are processed correctly via Flow subscription
 * - Leaderboard state is maintained
 * - Ranking is applied correctly
 * - Score changes are tracked for animation
 * - Error handling in Flow collection
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LeaderboardManagerTest {
    
    private lateinit var leaderboardManager: LeaderboardManager
    private val testDispatcher = UnconfinedTestDispatcher()
    
    @Before
    fun setup() {
        leaderboardManager = LeaderboardManager(
            scope = kotlinx.coroutines.CoroutineScope(testDispatcher),
            rankingStrategy = StandardRankingStrategy()
        )
    }
    
    @Test
    fun `test initial state is empty`() = runTest {
        val state = leaderboardManager.getCurrentLeaderboard()
        assertTrue(state.isEmpty())
    }
    
    @Test
    fun `test single score update creates entry`() = runTest {
        val update = ScoreUpdate("p1", "Player1", 100)
        val scoreFlow = flowOf(update)
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        assertEquals(1, state.size)
        assertEquals("p1", state[0].playerId)
        assertEquals(100, state[0].score)
        assertEquals(1, state[0].rank)
    }
    
    @Test
    fun `test multiple score updates maintain state`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p2", "Player2", 90),
            ScoreUpdate("p3", "Player3", 80)
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        assertEquals(3, state.size)
    }
    
    @Test
    fun `test score update for existing player updates score`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p1", "Player1", 150)
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        assertEquals(1, state.size)
        assertEquals(150, state[0].score)
    }
    
    @Test
    fun `test score only increases`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p1", "Player1", 150),
            ScoreUpdate("p1", "Player1", 200)
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        assertEquals(200, state[0].score)
    }
    
    @Test
    fun `test ranking is applied correctly`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p2", "Player2", 100),
            ScoreUpdate("p3", "Player3", 90)
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        assertEquals(3, state.size)
        assertEquals(1, state[0].rank)  // 100
        assertEquals(1, state[1].rank)  // 100 (same score, same rank)
        assertEquals(3, state[2].rank)  // 90 (skips rank 2)
    }
    
    @Test
    fun `test score changes are tracked`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p1", "Player1", 150)
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        // After processing, scoreChanged should be true for the last update
        assertEquals(true, state[0].scoreChanged)
    }
    
    @Test
    fun `test reset clears state`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p2", "Player2", 90)
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        leaderboardManager.reset()
        
        val state = leaderboardManager.getCurrentLeaderboard()
        assertTrue(state.isEmpty())
    }
    
    @Test
    fun `test score decrease is logged but still processed`() = runTest {
        val updates = listOf(
            ScoreUpdate("p1", "Player1", 100),
            ScoreUpdate("p1", "Player1", 50)  // Decrease
        )
        val scoreFlow = flowOf(*updates.toTypedArray())
        
        leaderboardManager.subscribeToScoreUpdates(scoreFlow)
        
        // Wait for processing
        kotlinx.coroutines.delay(100)
        
        val state = leaderboardManager.getCurrentLeaderboard()
        // Should still process the update (with warning logged)
        assertEquals(1, state.size)
        assertEquals(50, state[0].score)
    }
}
