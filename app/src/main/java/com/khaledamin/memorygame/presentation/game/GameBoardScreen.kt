package com.khaledamin.memorygame.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.R
import com.khaledamin.memorygame.domain.model.GameCard
import com.khaledamin.memorygame.presentation.theme.getCardFace


@Composable
fun GameBoardScreen(
    cardsList: List<GameCard>,
    environmentId: String,
    onCardTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onFlipStarted: (Int) -> Unit = {},
    onFlipFinished: (Int) -> Unit = {},
) {
    if (cardsList.isEmpty()) return

    val cardBack = painterResource(R.drawable.bg_card_background)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val gap = with(density) {6.dp.toPx().toInt().toDp() }
        val minimumSize = 44.dp
        val cardCount = cardsList.size

        val cardRatio = 2f / 3f

        fun widthForColumns(columns: Int): Dp {
            val rows = (cardCount + columns - 1) / columns

            val availableWidth =
                (maxWidth - gap * (columns - 1)) / columns

            val availableHeight =
                (maxHeight - gap * (rows - 1)) / rows

            return minOf(
                availableWidth,
                availableHeight * cardRatio
            )
        }

        val columns = (1..cardCount).maxByOrNull {
            widthForColumns(it)
        } ?: 1

        val fittedWidth = widthForColumns(columns)
        val cardWidth = fittedWidth.coerceAtLeast(1.dp)
        val cardHeight = cardWidth / cardRatio

        val emojiSize = with(density) {
            (cardWidth * 0.5f).toSp()
        }

        val rows = (cardCount + columns - 1) / columns

        val gridWidth = cardWidth * columns + gap * (columns - 1)
        val gridHeight = cardHeight * rows + gap * (rows - 1)

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = modifier
                .width(gridWidth)
                .height(gridHeight),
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
                    MatchedCardEffect(
                        environmentId = environmentId,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardHeight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(cardHeight)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = face.symbol,
                                fontSize = emojiSize
                            )
                        }
                    }
                } else {
                    Card(
                        onClick = { onCardTap(card.id) },
                        shape = RectangleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardHeight)
                            .semantics { contentDescription = description },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent,
                        )
                    ) {
                        FlippingCardContent(
                            isRevealed = isRevealed,
                            front = face.symbol,
                            back = cardBack,
                            fontSize = emojiSize,
                            frontColor = Color.White,
                            backColor = Color.Transparent,
                            onFlipStarted = { onFlipStarted(card.id) },
                            onFlipFinished = { onFlipFinished(card.id) }
                        )
                    }
                }
            }
        }
    }
}
