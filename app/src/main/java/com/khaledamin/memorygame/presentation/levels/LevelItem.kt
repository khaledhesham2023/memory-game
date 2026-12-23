package com.khaledamin.memorygame.presentation.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.presentation.theme.getEnvironmentTheme

@Composable
fun LevelItem(
    level: Level,
    isLocked: Boolean,
    completedStars: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
){
    val theme = getEnvironmentTheme(level.environmentId)
    val textColor = if (theme.backgroundColor.luminance() < 0.5) {
        Color.White
    } else {
        Color(0xFF212121)
    }

    val status = when {
        isLocked -> "Locked"
        completedStars != null -> "Completed $completedStars stars"
        else -> "Available"
    }

    val difficulty = when {
        level.pairCount <= 10 -> "Easy"
        level.pairCount in 11..13 -> "Medium"
        level.pairCount in 14..16 -> "Hard"
        else -> "Expert"
    }

    Card(
        onClick = onClick,
        enabled = !isLocked,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = theme.backgroundColor,
            contentColor = textColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(level.title)
                Text("$difficulty · ${level.pairCount} pairs")
                Text(status)
            }
            Text("Level ${level.number}")
        }
    }
}