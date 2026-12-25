package com.khaledamin.memorygame.presentation.levels

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.presentation.theme.getEnvironmentBackground
import com.khaledamin.memorygame.utils.enums.Environments

@Composable
fun LevelItem(
    level: Level,
    isLocked: Boolean,
    completedStars: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = when {
        isLocked -> "\uD83D\uDD12 Locked"
        completedStars != null -> {
            val stars = "★".repeat(completedStars.coerceIn(0, 3))
            val emptyStars = "☆".repeat(3 - completedStars.coerceIn(0, 3))
            "$stars$emptyStars $completedStars / 3 stars"
        }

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
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp)
        ) {
            Image(
                painter = painterResource(
                    id = getEnvironmentBackground(level.environmentId)
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.matchParentSize()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = if (isLocked) 0.65f else 0.05f),
                                Color.Black.copy(alpha = if (isLocked) 0.75f else 0.30f),
                                Color.Black.copy(alpha = if (isLocked) 0.95f else 0.80f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = level.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "$difficulty . ${level.pairCount} pairs",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )

                    Text(
                        text = status,
                        color = when {
                            isLocked -> Color.LightGray
                            completedStars != null -> Color(0xFFFFD54F)
                            else -> Color(0xFFB9F6CA)
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 1080, heightDp = 2250)
@Composable
fun PreviewLevelItem() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Environments.entries.forEach { environment ->
            val level = Level(
                id = "preview",
                number = 1,
                environmentId = environment.id,
                title = environment.id,
                pairCount = 10,
                turnTarget = 15,
                timeTargetSeconds = 120
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Available
                LevelItem(
                    level = level,
                    isLocked = false,
                    completedStars = null,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                // Completed
                LevelItem(
                    level = level,
                    isLocked = false,
                    completedStars = 2,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                // Locked
                LevelItem(
                    level = level,
                    isLocked = true,
                    completedStars = null,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}