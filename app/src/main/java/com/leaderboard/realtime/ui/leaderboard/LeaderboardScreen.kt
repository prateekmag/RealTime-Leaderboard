package com.leaderboard.realtime.ui.leaderboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leaderboard.realtime.domain.model.LeaderboardEntry

/**
 * Leaderboard Screen using Jetpack Compose.
 * 
 * Design choice: Compose over XML
 * - Better performance with real-time updates (smart recomposition)
 * - Declarative UI makes state management clearer
 * - Built-in animation support
 * - Modern Android development standard
 * - Easier to test UI components
 * 
 * Performance considerations:
 * - Uses LazyColumn for efficient list rendering
 * - Stable data classes to avoid unnecessary recompositions
 * - Key-based item identification for smooth updates
 * - Minimal state in composables
 */
@Composable
fun LeaderboardScreen(
    viewModel: LeaderboardViewModel = viewModel()
) {
    val leaderboard by viewModel.leaderboardState.collectAsState()
    
    Scaffold(
        topBar = {
            LeaderboardHeader()
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF1A1A2E))
        ) {
            if (leaderboard.isEmpty()) {
                LoadingState()
            } else {
                LeaderboardList(
                    entries = leaderboard,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun LeaderboardHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF16213E))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🏆 Live Leaderboard",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Initializing leaderboard...",
            color = Color.Gray,
            fontSize = 16.sp
        )
    }
}

@Composable
fun LeaderboardList(
    entries: List<LeaderboardEntry>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header row
        item {
            LeaderboardHeaderRow()
        }
        
        // Leaderboard entries
        itemsIndexed(
            items = entries,
            key = { _, entry -> entry.playerId }
        ) { _, entry ->
            LeaderboardEntryItem(entry = entry)
        }
    }
}

@Composable
fun LeaderboardHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Rank",
            color = Color(0xFF4A90E2),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.width(60.dp)
        )
        Text(
            text = "Player",
            color = Color(0xFF4A90E2),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "Score",
            color = Color(0xFF4A90E2),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.width(80.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun LeaderboardEntryItem(entry: LeaderboardEntry) {
    // Scale animation for score changes
    // Use LaunchedEffect to trigger animation when scoreChanged becomes true
    var scale by remember { mutableFloatStateOf(1f) }
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = tween(durationMillis = 300),
        label = "scale"
    )
    
    // Trigger animation when score changes
    androidx.compose.runtime.LaunchedEffect(entry.scoreChanged) {
        if (entry.scoreChanged) {
            scale = 1.1f
            // Reset scale after animation
            kotlinx.coroutines.delay(300)
            scale = 1f
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .scale(animatedScale),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.rank <= 3) {
                // Special color for top 3
                when (entry.rank) {
                    1 -> Color(0xFFFFD700) // Gold
                    2 -> Color(0xFFC0C0C0) // Silver
                    3 -> Color(0xFFCD7F32) // Bronze
                    else -> Color(0xFF0F3460)
                }
            } else {
                Color(0xFF0F3460)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank badge
            RankBadge(rank = entry.rank)
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Player name
            Text(
                text = entry.playerName,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            
            // Score with animation
            ScoreDisplay(
                score = entry.score,
                scoreChanged = entry.scoreChanged
            )
        }
    }
}

@Composable
fun RankBadge(rank: Int) {
    val backgroundColor = when (rank) {
        1 -> Color(0xFFFFD700)
        2 -> Color(0xFFC0C0C0)
        3 -> Color(0xFFCD7F32)
        else -> Color(0xFF4A90E2)
    }
    
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rank.toString(),
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
fun ScoreDisplay(score: Int, scoreChanged: Boolean) {
    val textColor = if (scoreChanged) {
        Color(0xFF00FF00) // Green highlight for score changes
    } else {
        Color.White
    }
    
    Text(
        text = score.toString(),
        color = textColor,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        modifier = Modifier.width(80.dp),
        textAlign = TextAlign.End
    )
}

@Preview(showBackground = true)
@Composable
fun LeaderboardEntryPreview() {
    MaterialTheme {
        LeaderboardEntryItem(
            entry = LeaderboardEntry(
                playerId = "player_1",
                playerName = "DragonSlayer",
                score = 150,
                rank = 1,
                scoreChanged = true
            )
        )
    }
}
