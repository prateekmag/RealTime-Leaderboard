package com.leaderboard.realtime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.leaderboard.realtime.ui.leaderboard.LeaderboardScreen

/**
 * Main Activity for the Real-Time Leaderboard application.
 * 
 * Lifecycle behavior:
 * - Screen rotation: ViewModel survives, state preserved
 * - App goes to background: ScoreGenerator continues in background,
 *   but could be paused to save battery (implementation decision)
 * - App comes to foreground: Leaderboard automatically syncs with latest state
 * 
 * Memory leak prevention:
 * - viewModelScope automatically cancels coroutines on clear
 * - ScoreGenerator.stop() called in ViewModel.onCleared()
 * - No static references to Activity/Context
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {
                LeaderboardScreen()
            }
        }
    }
}
