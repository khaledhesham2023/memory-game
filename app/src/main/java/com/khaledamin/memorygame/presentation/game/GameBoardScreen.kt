package com.khaledamin.memorygame.presentation.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
        val density = LocalDensity.current
        val gap = with(density) {6.dp.toPx().toInt().toDp() }
        val minimumSize = 44.dp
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

        val idealSize = if (fits) fittedSize else minimumSize
        val cardSize = with(density){ idealSize.toPx().toInt().toDp()}
        val emojiSize = with(LocalDensity.current) { (cardSize * 0.5f).toSp()}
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
            itemsIndexed(cardsList, key = { _,card -> card.id }) { index, card ->
                val face = getCardFace(environmentId, card.pairId)
                val isRevealed = card.isFaceUp || card.isMatched
                val position = index + 1
                val description = when {
                    card.isMatched -> "Card $position, ${face.label}, matched"
                    card.isFaceUp -> "Card $position, ${face.label}"
                    else -> "Card $position, hidden"
                }
                if (card.isMatched) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardSize)
                    )
                } else {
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
                                    fontSize = emojiSize,
                                    lineHeight = emojiSize * 1.2
                                )
                            })
                    }
                }
            }
        }
    }
}