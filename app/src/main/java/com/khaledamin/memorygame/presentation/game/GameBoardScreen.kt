package com.khaledamin.memorygame.presentation.game

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun GameBoardScreen(
    pairCount: Int,
    onCardTap: (Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 72.dp),
    ) {
        items(count = pairCount * 2) { index ->
            Card(onClick = { onCardTap(index) }, modifier = Modifier.padding(8.dp)) {
                Text("?", modifier = Modifier.padding(16.dp))
            }
        }
    }
}