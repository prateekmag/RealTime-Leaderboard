package com.leaderboard.realtime.data.config

/**
 * Configuration for the Score Generator Engine.
 * 
 * Extracts magic numbers to a configuration class for:
 * - Better testability (can inject different configs for tests)
 * - Easier tuning of parameters
 * - Clear documentation of what the numbers mean
 */
data class ScoreGeneratorConfig(
    val minUpdateIntervalMs: Long = 500,
    val maxUpdateIntervalMs: Long = 2000,
    val minScoreIncrease: Int = 1,
    val maxScoreIncrease: Int = 10
) {
    init {
        require(minUpdateIntervalMs > 0) { "minUpdateIntervalMs must be positive" }
        require(maxUpdateIntervalMs >= minUpdateIntervalMs) { "maxUpdateIntervalMs must be >= minUpdateIntervalMs" }
        require(minScoreIncrease > 0) { "minScoreIncrease must be positive" }
        require(maxScoreIncrease >= minScoreIncrease) { "maxScoreIncrease must be >= minScoreIncrease" }
    }
}
