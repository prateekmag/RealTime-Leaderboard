package com.leaderboard.realtime.data.engine

import com.leaderboard.realtime.data.config.ScoreGeneratorConfig
import com.leaderboard.realtime.data.model.Player
import com.leaderboard.realtime.data.model.ScoreUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Module 1: Score Generator / Game Engine
 * 
 * Responsibilities:
 * - Maintains a list of players
 * - Generates random score updates at random intervals
 * - Emits score updates continuously via Flow
 * 
 * Design decisions:
 * - UI-agnostic: Pure data layer with no Android dependencies
 * - Reusable: Can be used by any consumer (not just leaderboard)
 * - Testable: Uses dependency injection for scope and random seed
 * - Deterministic: Uses seeded random for reproducible sessions
 * 
 * This simulates a game backend/match engine that emits score events
 * during gameplay.
 */
class ScoreGeneratorEngine(
    private val scope: CoroutineScope,
    private val players: List<Player>,
    private val config: ScoreGeneratorConfig = ScoreGeneratorConfig(),
    private val randomSeed: Long = System.currentTimeMillis()
) {
    private val random = Random(randomSeed)
    
    // Track current scores for each player (scores only increase)
    private val currentScores = mutableMapOf<String, Int>()
    
    // SharedFlow for hot stream of score updates
    private val _scoreUpdates = MutableSharedFlow<ScoreUpdate>(
        replay = 0,
        extraBufferCapacity = 100,
        onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
    )
    
    val scoreUpdates: SharedFlow<ScoreUpdate> = _scoreUpdates.asSharedFlow()
    
    private var isRunning = false
    
    init {
        // Initialize scores
        players.forEach { player ->
            currentScores[player.id] = player.initialScore
        }
    }
    
    /**
     * Starts generating score updates.
     * Emits updates at random intervals (configurable) for random players.
     */
    fun start() {
        if (isRunning) return
        isRunning = true
        
        scope.launch {
            while (isRunning) {
                val randomPlayer = players.random(random)
                val playerId = randomPlayer.id
                val currentScore = currentScores[playerId]!!
                
                // Score only increases by random amount (configurable)
                val scoreIncrease = random.nextInt(
                    config.minScoreIncrease,
                    config.maxScoreIncrease + 1
                )
                val newScore = currentScore + scoreIncrease
                currentScores[playerId] = newScore
                
                // Emit score update
                val update = ScoreUpdate(
                    playerId = playerId,
                    playerName = randomPlayer.name,
                    score = newScore
                )
                _scoreUpdates.emit(update)
                
                // Random delay before next update (configurable)
                val delayMs = random.nextInt(
                    config.minUpdateIntervalMs.toInt(),
                    config.maxUpdateIntervalMs.toInt() + 1
                ).toLong()
                delay(delayMs)
            }
        }
    }
    
    /**
     * Stops generating score updates.
     */
    fun stop() {
        isRunning = false
    }
    
    /**
     * Gets the current score for a player.
     */
    fun getCurrentScore(playerId: String): Int? {
        return currentScores[playerId]
    }
}
