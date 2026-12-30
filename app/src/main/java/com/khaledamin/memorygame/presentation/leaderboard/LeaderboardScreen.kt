package com.khaledamin.memorygame.presentation.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LeaderboardScreen(
    personalState: PersonalLeaderboardState,
    globalState: GlobalLeaderboardState,
    onRetry: () -> Unit,
    onGlobalRetry: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    val tabs = listOf("Personal", "Global")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Leaderboard",
            style = MaterialTheme.typography.headlineLarge
        )

        PrimaryTabRow(
            selectedTabIndex = selectedTab
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = title) }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when (selectedTab) {
                0 -> when (personalState) {
                    PersonalLeaderboardState.Loading -> {
                        CircularProgressIndicator()
                    }

                    is PersonalLeaderboardState.Content -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Your Best Scores",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(text = "⭐ Total stars: ${personalState.summary.totalStars}")

                            Text(text = "Completed levels: ${personalState.summary.completedLevels}")
                        }
                    }

                    is PersonalLeaderboardState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = personalState.message)

                            Button(onClick = onRetry) {
                                Text(text = "Retry")
                            }

                        }
                    }
                }

                1 -> when (globalState) {
                    GlobalLeaderboardState.Loading -> {
                        CircularProgressIndicator()
                    }

                    is GlobalLeaderboardState.Content -> {
                        if (globalState.players.isEmpty()) {
                            Text(text = "No global scores yet.")
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(globalState.players) { index, player ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "#${index + 1} Player ${player.publicId.take(6)}"
                                        )
                                        Text("⭐ ${player.totalStars} stars")
                                        Text("Completed levels: ${player.completedLevels}")
                                    }
                                }
                            }
                        }
                    }

                    is GlobalLeaderboardState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = globalState.message)

                            Button(onClick = onGlobalRetry) {
                                Text(text = "Retry")
                            }

                        }
                    }
                }
            }
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Back")
        }
    }
}