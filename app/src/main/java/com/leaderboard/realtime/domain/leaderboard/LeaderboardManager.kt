package com.leaderboard.realtime.domain.leaderboard

import com.leaderboard.realtime.data.model.ScoreUpdate
import com.leaderboard.realtime.domain.model.LeaderboardEntry
import com.leaderboard.realtime.domain.ranking.RankingStrategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Module 2: Leaderboard Module (Consumer)
 * 
 * Responsibilities:
 * - Listens to real-time score updates from Score Generator
 * - Maintains leaderboard state
 * - Applies ranking rules
 * - Exposes leaderboard as a reactive stream (StateFlow)
 * 
 * Design decisions:
 * - Does NOT generate scores itself (consumes from Score Generator)
 * - Ranking logic lives here (domain layer), not in UI or ViewModel
 * - Uses StateFlow for single source of truth
 * - Optimized to avoid unnecessary recomputation
 * - Tracks score changes for UI animations
 * 
 * This module is independent and testable without Android dependencies.
 */
class LeaderboardManager(
    private val scope: CoroutineScope,
    private val rankingStrategy: RankingStrategy
) {
    // Internal state: map of playerId -> LeaderboardEntry
    private val _leaderboardState = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    
    // Public read-only state
    val leaderboardState: StateFlow<List<LeaderboardEntry>> = _leaderboardState.asStateFlow()
    
    // Track previous scores to detect changes for animation
    private val previousScores = mutableMapOf<String, Int>()
    
    // Track which entries need animation reset
    private val entriesToResetAnimation = mutableSetOf<String>()
    
    init {
        // Start processing score updates when created
        // In a real app, this would subscribe to the ScoreGenerator's Flow
    }
    
    /**
     * Subscribes to score updates from the Score Generator.
     * This is called by the ViewModel to connect the two modules.
     */
    fun subscribeToScoreUpdates(scoreUpdates: Flow<ScoreUpdate>) {
        scope.launch {
            try {
                scoreUpdates.collect { update ->
                    processScoreUpdate(update)
                }
            } catch (e: Exception) {
                // Log error and consider retry logic or fallback behavior
                // In production, this would use a proper logging framework
                println("Error collecting score updates: ${e.message}")
            }
        }
    }
    
    /**
     * Processes a single score update and updates the leaderboard.
     * Optimized to minimize recomputation.
     */
    private fun processScoreUpdate(update: ScoreUpdate) {
        val previousScore = previousScores[update.playerId]
        val scoreChanged = previousScore != null && previousScore != update.score
        
        // Validate that scores only increase (anti-cheat measure)
        if (previousScore != null && update.score < previousScore) {
            // Log warning but still process (in production, might reject)
            println("Warning: Score decreased for ${update.playerId}: $previousScore -> ${update.score}")
        }
        
        // Update score tracking
        previousScores[update.playerId] = update.score
        
        // Mark for animation reset if score changed
        if (scoreChanged) {
            entriesToResetAnimation.add(update.playerId)
            // Schedule reset after animation completes (300ms)
            scope.launch {
                delay(300)
                resetAnimationFlag(update.playerId)
            }
        }
        
        _leaderboardState.update { currentEntries ->
            // Find existing entry or create new one
            val existingEntry = currentEntries.find { it.playerId == update.playerId }
            
            val updatedEntry = LeaderboardEntry(
                playerId = update.playerId,
                playerName = update.playerName,
                score = update.score,
                rank = 0,  // Will be calculated by ranking strategy
                scoreChanged = scoreChanged
            )
            
            // Update or add entry
            val mutableEntries = currentEntries.toMutableList()
            if (existingEntry != null) {
                val index = mutableEntries.indexOf(existingEntry)
                mutableEntries[index] = updatedEntry
            } else {
                mutableEntries.add(updatedEntry)
            }
            
            // Sort by score DESC
            val sortedEntries = mutableEntries.sortedByDescending { it.score }
            
            // Apply ranking strategy
            rankingStrategy.calculateRanks(sortedEntries)
        }
    }
    
    /**
     * Resets the animation flag for a player after animation completes.
     */
    private fun resetAnimationFlag(playerId: String) {
        entriesToResetAnimation.remove(playerId)
        _leaderboardState.update { currentEntries ->
            currentEntries.map { entry ->
                if (entry.playerId == playerId && !entriesToResetAnimation.contains(playerId)) {
                    entry.copy(scoreChanged = false)
                } else {
                    entry
                }
            }
        }
    }
    
    /**
     * Resets the leaderboard state.
     */
    fun reset() {
        _leaderboardState.value = emptyList()
        previousScores.clear()
        entriesToResetAnimation.clear()
    }
    
    /**
     * Gets the current leaderboard snapshot.
     */
    fun getCurrentLeaderboard(): List<LeaderboardEntry> {
        return _leaderboardState.value
    }
}
