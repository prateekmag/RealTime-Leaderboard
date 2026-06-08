package com.leaderboard.realtime.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.leaderboard.realtime.data.engine.ScoreGeneratorEngine
import com.leaderboard.realtime.data.model.Player
import com.leaderboard.realtime.domain.leaderboard.LeaderboardManager
import com.leaderboard.realtime.domain.model.LeaderboardEntry
import com.leaderboard.realtime.domain.ranking.StandardRankingStrategy
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel that bridges the Score Generator and Leaderboard modules with the UI.
 * 
 * Responsibilities:
 * - Creates and manages the ScoreGeneratorEngine lifecycle
 * - Creates and manages the LeaderboardManager
 * - Connects the two modules (subscribes LeaderboardManager to ScoreGenerator)
 * - Exposes leaderboard state to UI via StateFlow
 * - Handles lifecycle events (start/stop)
 * 
 * Design decisions:
 * - ViewModel is thin: it only orchestrates, doesn't contain business logic
 * - Ranking logic lives in domain layer (LeaderboardManager), not here
 * - Uses viewModelScope for coroutine management (auto-canceled on clear)
 * - StateFlow ensures UI gets latest state and survives configuration changes
 */
class LeaderboardViewModel(
    private val playerCount: Int = 10
) : ViewModel() {
    
    // Sample players for the leaderboard
    private val players = generatePlayers(playerCount)
    
    // Module 1: Score Generator Engine
    private val scoreGeneratorEngine = ScoreGeneratorEngine(
        scope = viewModelScope,
        players = players,
        randomSeed = System.currentTimeMillis()  // Deterministic per session
    )
    
    // Module 2: Leaderboard Manager
    private val leaderboardManager = LeaderboardManager(
        scope = viewModelScope,
        rankingStrategy = StandardRankingStrategy()
    )
    
    // Expose leaderboard state to UI
    val leaderboardState: StateFlow<List<LeaderboardEntry>> = leaderboardManager.leaderboardState
    
    init {
        // Connect the two modules
        leaderboardManager.subscribeToScoreUpdates(scoreGeneratorEngine.scoreUpdates)
        
        // Start the score generator
        scoreGeneratorEngine.start()
    }
    
    /**
     * Generates sample players for the leaderboard.
     */
    private fun generatePlayers(count: Int): List<Player> {
        val names = listOf(
            "DragonSlayer", "NightHawk", "ShadowHunter", "StormBringer",
            "FireMaster", "IceQueen", "ThunderBolt", "WindWalker",
            "EarthShaker", "LightningStrike", "PhoenixRise", "MysticWolf",
            "CrystalMage", "DarkKnight", "HolyPaladin", "VoidWalker",
            "StarGazer", "MoonWalker", "SunBlaze", "OceanDepth"
        )
        
        return (0 until count).map { index ->
            Player(
                id = "player_$index",
                name = names[index % names.size],
                initialScore = (0..100).random()
            )
        }
    }
    
    /**
     * Restarts the leaderboard simulation.
     * Useful for testing or resetting the session.
     */
    fun restartSimulation() {
        scoreGeneratorEngine.stop()
        leaderboardManager.reset()
        scoreGeneratorEngine.start()
    }
    
    /**
     * Stops the score generator when ViewModel is cleared.
     * This prevents memory leaks and unnecessary background work.
     */
    override fun onCleared() {
        super.onCleared()
        scoreGeneratorEngine.stop()
    }
}
