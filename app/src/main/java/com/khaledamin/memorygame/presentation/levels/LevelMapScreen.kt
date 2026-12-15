package com.khaledamin.memorygame.presentation.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.domain.model.Level

@Composable
fun LevelMapScreen(
    levels: List<Level>,
    completedStars: Map<String, Int>,
    onLevelSelected: (Level) -> Unit,
    modifier: Modifier
){
    val orderedLevels = levels.sortedBy { it.number }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Level Map")
        if (orderedLevels.isEmpty()){
            Text("No levels available yet.")
        }
    }
}