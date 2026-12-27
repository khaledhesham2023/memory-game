package com.khaledamin.memorygame.presentation.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    musicEnabled: Boolean,
    onMusicToggle: () -> Unit,
    onStart: () -> Unit,
    onLeaderboard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF172954))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        TextButton(
            onClick = onMusicToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Text(
                if (musicEnabled) "♫ Music On" else "♫ Music Off",
                color = Color(0xFFFFC857)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(0.75f)
        ) {
            Text(
                text = "Tooty and Friends",
                color = Color(0xFFFFC857),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Game")
            }

            OutlinedButton(
                onClick = onLeaderboard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Leaderboard")
            }
        }

    }
}