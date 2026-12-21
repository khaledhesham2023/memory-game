package com.khaledamin.memorygame.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ResultsScreen(
    stars: Int,
    turns:Int,
    elapsedSeconds: Int,
    onReplay: () -> Unit,
    onBackToTop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(text = "Level Completed", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "★".repeat(stars) + "☆".repeat(3 - stars),
            style = MaterialTheme.typography.headlineLarge
        )
        Text(text = "Turns: $turns")
        Text(text = "Time: $elapsedSeconds seconds")

        Button(onClick = onReplay) {
            Text("Replay")
        }

        Button(onClick = onBackToTop) {
            Text("Back to map")
        }
    }
}