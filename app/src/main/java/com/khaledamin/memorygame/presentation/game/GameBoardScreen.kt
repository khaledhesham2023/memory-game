package com.khaledamin.memorygame.presentation.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khaledamin.memorygame.domain.model.GameCard
import com.khaledamin.memorygame.presentation.theme.getCardBack
import com.khaledamin.memorygame.presentation.theme.getCardFace
import com.khaledamin.memorygame.presentation.theme.getEnvironmentTheme


@Composable
fun GameBoardScreen(
    cardsList: List<GameCard>,
    environmentId: String,
    onCardTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (cardsList.isEmpty()) return

    val theme = getEnvironmentTheme(environmentId)
    val cardBack = getCardBack(environmentId)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val gap = 6.dp
        val minimumSize = 48.dp
        val cardCount = cardsList.size

        fun sizeForColumns(columns: Int): Dp {
            val rows = (cardCount + columns - 1) / columns
            val widthPerCard = (maxWidth - gap * (columns - 1)) / columns
            val heightPerCard = (maxHeight - gap * (rows - 1)) / rows

            return minOf(widthPerCard, heightPerCard)
        }

        val bestColumns = (1..cardCount).maxByOrNull {
            sizeForColumns(it)
        } ?: 1

        val fittedSize = sizeForColumns(bestColumns)
        val fits = fittedSize >= minimumSize

        val columns = if (fits) {
            bestColumns
        } else {
            ((maxWidth + gap) / (minimumSize + gap)).toInt().coerceIn(1, cardCount)
        }

        val cardSize = if (fits) fittedSize else minimumSize
        val rows = (cardCount + columns - 1) / columns

        val gridWidth = cardSize * columns + gap * (columns - 1)
        val gridHeight = cardSize * rows + gap * (rows - 1)

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = modifier
                .width(gridWidth)
                .height(if (fits) gridHeight else maxHeight),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            items(cardsList, key = { it.id }) { card ->
                val face = getCardFace(environmentId, card.pairId)
                val isRevealed = card.isFaceUp || card.isMatched
                val description = when {
                    card.isMatched -> "Matched card: [${face.label}]"
                    card.isFaceUp -> "Card: [${face.label}]"
                    else -> "Hidden card"
                }

                Card(
                    onClick = { onCardTap(card.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cardSize)
                        .semantics { contentDescription = description },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isRevealed) Color.White else theme.primaryColor,
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardSize),
                        contentAlignment = Alignment.Center,
                        content = {
                            Text(
                                text = if (isRevealed) face.symbol else cardBack,
                                fontSize = if (cardSize < 64.dp) 24.sp else 32.sp,
                            )
                        })
                }
            }
        }
    }
}