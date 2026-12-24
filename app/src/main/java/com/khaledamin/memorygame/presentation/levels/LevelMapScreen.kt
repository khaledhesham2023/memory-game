package com.khaledamin.memorygame.presentation.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.presentation.composition.localScaffoldPadding

@Composable
fun LevelMapScreen(
    levels: List<Level>,
    completedStars: Map<String, Int>,
    onLevelSelected: (Level) -> Unit,
    modifier: Modifier = Modifier
){
    val orderedLevels = levels.sortedBy { it.number }
    val completedCount = orderedLevels.count {
        it.id in completedStars
    }
    val progress = if (orderedLevels.isEmpty()){
        0f
    } else {
        completedCount.toFloat() / orderedLevels.size
    }
    val scaffoldPadding = localScaffoldPadding.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(scaffoldPadding)
            .consumeWindowInsets(scaffoldPadding)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Level Map",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Choose a level to play",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$completedCount / ${orderedLevels.size} levels completed",
                style = MaterialTheme.typography.labelLarge
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF4CAF50)
            )
        }
        if (orderedLevels.isEmpty()){
            Text("No levels available yet.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    items = orderedLevels,
                    key = { _, level -> level.id }
                ) { index, level ->
                    val isLocked = orderedLevels.take(index)
                        .any { earlierLevel -> earlierLevel.id !in completedStars }
                    LevelItem(
                        level = level,
                        isLocked = isLocked,
                        completedStars = completedStars[level.id],
                        onClick = { onLevelSelected(level) }
                    )
                }
            }
        }
    }
}