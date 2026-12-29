package com.khaledamin.memorygame.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.presentation.character.CharacterAnimation
import com.khaledamin.memorygame.presentation.character.CharacterMood
import com.khaledamin.memorygame.utils.enums.GameCharacter

@Composable
fun ResultsScreen(
    stars: Int,
    turns: Int,
    elapsedSeconds: Int,
    onReplay: () -> Unit,
    onBackToTop: () -> Unit,
    saveState: ResultSaveState,
    character: GameCharacter,
    onRetrySave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        CharacterAnimation(
            mood = CharacterMood.Winning,
            modifier = Modifier.height(200.dp),
            character = character
        )
        Text(text = "Level Completed", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "★".repeat(stars) + "☆".repeat(3 - stars),
            style = MaterialTheme.typography.headlineLarge
        )
        Text(text = "Turns: $turns")
        Text(text = "Time: $elapsedSeconds seconds")

        when (saveState) {
            ResultSaveState.Idle -> Unit
            ResultSaveState.Saving -> {
                CircularProgressIndicator()
                Text("Saving progress...")
            }

            ResultSaveState.Saved -> {
                Text("Progress saved")
            }

            is ResultSaveState.Error -> {
                Text(saveState.message)

                Button(onClick = onRetrySave) {
                    Text("Retry save")
                }
            }

            is ResultSaveState.Waiting -> {
                Text("Waiting for connection to save progress…")
            }
        }

        Button(onClick = onReplay) {
            Text("Replay")
        }

        Button(onClick = onBackToTop) {
            Text("Back to map")
        }
    }
}

@Preview(widthDp = 752, heightDp = 336, showBackground = true)
@Composable
private fun PreviewResultsLandscape() {
    ResultsScreen(
        stars = 2,
        turns = 23,
        elapsedSeconds = 95,
        onReplay = {},
        onBackToTop = {},
        saveState = ResultSaveState.Error("Cloud sync failed. Please try again later."),
        character = GameCharacter.TOOTY,
        onRetrySave = {}
    )
}