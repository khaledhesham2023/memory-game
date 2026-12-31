package com.khaledamin.memorygame.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.khaledamin.memorygame.presentation.character.CharacterAnimation
import com.khaledamin.memorygame.presentation.character.CharacterMood
import com.khaledamin.memorygame.ui.theme.GameDisplayFont
import com.khaledamin.memorygame.utils.enums.GameCharacter

@Composable
fun GameDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val panelShape = RoundedCornerShape(24.dp)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // rope
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(48.dp)
                        .background(Color(0xFFFFCAA2))
                )
                // dialog panel
                Box(
                    modifier = Modifier
                        .sizeIn(maxWidth = 440.dp)
                        .fillMaxWidth(fraction = 0.88f)
                        .shadow(shape = panelShape, elevation = 6.dp)
                        .clip(panelShape)
                        .background(color = Color(0xFFFFE4CC))
                        .border(3.dp, Color(0xFFCC780F), panelShape)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 20.dp, end = 20.dp,
                                top = 48.dp, bottom = 20.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        content()
                    }

                    // Close button
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD84315))
                            .semantics { contentDescription = "Close Dialog" }
                            .clickable(
                                role = Role.Button,
                                onClick = onDismiss
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "x",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(
    widthDp = 360,
    heightDp = 740,
    showBackground = true,
    backgroundColor = 0xFF263238
)
@Composable
private fun PreviewGameDialog() {
    MaterialTheme {
        GameDialog(onDismiss = {}) {
            Text(
                text = "Level 12",
                fontFamily = GameDisplayFont,
                color = Color(0xFFCC780F),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            CharacterAnimation(
                mood = CharacterMood.Waving,
                character = GameCharacter.TOOTY,
                modifier = Modifier.height(160.dp)
            )
            Text(
                text = "Claim all the pairs before time runs out.",
                fontFamily = GameDisplayFont,
                color = Color(0xFFCC780F),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            GameButton(
                text = "PLAY",
                onClick = {},
                modifier = Modifier.fillMaxWidth(0.9f),
                buttonHeight = 48.dp,
                fontSize = 20.sp
            )
        }
    }
}