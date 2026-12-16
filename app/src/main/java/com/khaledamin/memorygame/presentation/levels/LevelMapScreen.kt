package com.khaledamin.memorygame.presentation.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.domain.model.Level

@Composable
fun LevelMapScreen(
    levels: List<Level>,
    completedStars: Map<String, Int>,
    onLevelSelected: (Level) -> Unit,
    modifier: Modifier = Modifier
){
    val orderedLevels = levels.sortedBy { it.number }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Level Map")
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