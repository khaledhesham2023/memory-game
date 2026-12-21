package com.khaledamin.memorygame.presentation.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.domain.model.GameCard


@Composable
fun GameBoardScreen(
    cardsList: List<GameCard>,
    onCardTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 72.dp),
        modifier = modifier
    ) {
        items(cardsList){
            val state = when{
                it.isMatched -> "Matched card [${it.pairId}]"
                it.isFaceUp -> "Card [${it.pairId}]"
                else -> "Hidden card"
            }
            Card(onClick = { onCardTap(it.id)}, modifier = Modifier.padding(8.dp).semantics { contentDescription = state}) {
                Box(modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
                    contentAlignment = Alignment.Center,
                    content = {
                        Text(text = if (it.isFaceUp || it.isMatched) it.pairId.toString() else "?")
                    })
            }
        }
    }
}