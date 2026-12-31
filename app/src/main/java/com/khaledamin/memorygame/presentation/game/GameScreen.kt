package com.khaledamin.memorygame.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.domain.model.GameCard
import com.khaledamin.memorygame.domain.model.GameRound
import com.khaledamin.memorygame.presentation.character.CharacterAnimation
import com.khaledamin.memorygame.presentation.character.CharacterMood
import com.khaledamin.memorygame.presentation.character.CharacterPortrait
import com.khaledamin.memorygame.presentation.theme.getEnvironmentBackground
import com.khaledamin.memorygame.utils.enums.Environments
import com.khaledamin.memorygame.utils.enums.GameCharacter

@Composable
fun GameScreen(
    environmentId: String,
    round: GameRound?,
    onCardTap: (Int) -> Unit,
    onBack: () -> Unit,
    remainingSeconds: Int = 0,
    isTimedOut: Boolean = false,
    character: GameCharacter = GameCharacter.TOOTY,
    onRetry: () -> Unit = {},
    onFlipStarted: (Int) -> Unit = {},
    onFlipFinished: (Int) -> Unit = {}
) {
    if (isTimedOut){
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Time is up!")},
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CharacterAnimation(
                        mood = CharacterMood.Losing,
                        modifier = Modifier.height(200.dp),
                        character = character
                    )
                    Text("Try harder next time")
                }
            },
            confirmButton = {
                TextButton(onClick = onRetry) {
                    Text("Try again")
                }
            }


        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(getEnvironmentBackground(environmentId)),
                sizeToIntrinsics = false,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter
            )
            .background(Color.Black.copy(alpha = 0.45f))
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (round != null) {
            val matchedPairs = round.cards.count { it.isMatched } / 2
            val totalPairs = round.cards.size / 2

            Row(verticalAlignment = Alignment.CenterVertically) {
                CharacterPortrait(
                    character = character,
                    size = 80.dp
                )
                Text(
                text = "Time: $remainingSeconds · Turns: ${round.turns} · Pairs: $matchedPairs / $totalPairs",
                color = Color.White,
                modifier = Modifier
                    .background(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
            }
            GameBoardScreen(
                cardsList = round.cards,
                environmentId = environmentId,
                onCardTap = onCardTap,
                modifier = Modifier.weight(1f),
                onFlipStarted = onFlipStarted,
                onFlipFinished = onFlipFinished
                )
        }
        Button(onClick = onBack) {
            Text("Back to Levels")
        }
    }
}

private class EnvironmentIdProvider: PreviewParameterProvider<String> {
    override val values: Sequence<String>
        get() = Environments.entries.map { it.id }.asSequence()

}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun PreviewGameScreen(
    @PreviewParameter(EnvironmentIdProvider::class) environmentId: String
){
val cards = List(40){ index ->
    GameCard(id = index, pairId = index/2, isMatched = index < 8)
}
    GameScreen(
        environmentId = environmentId,
        round = GameRound(cards =  cards, turns = 7),
        onCardTap = {},
        onBack = {}
    )
}

@Preview(widthDp = 800, heightDp = 1280)
@Composable
private fun PreviewGameScreenTablet(){
    PreviewGameScreen("snow")
}

@Preview(widthDp = 320, heightDp = 496)
@Composable
private fun PreviewGameScreenSmall() {
    PreviewGameScreen("snow")
}