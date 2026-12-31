package com.khaledamin.memorygame.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.TextUnit

const val CARD_FLIP_DURATION_MS = 350

@Composable
fun FlippingCardContent(
    isRevealed: Boolean,
    modifier: Modifier = Modifier,
    front: String,
    back: Painter,
    frontColor: Color,
    backColor: Color,
    fontSize: TextUnit,
    onFlipStarted: () -> Unit,
    onFlipFinished: () -> Unit
) {
    val rotation = remember { Animatable(if (isRevealed) 180f else 0f) }
    val onStarted by rememberUpdatedState(onFlipStarted)
    val onFinished by rememberUpdatedState(onFlipFinished)

    LaunchedEffect(isRevealed) {
        val target = if (isRevealed) 180f else 0f
        if (rotation.value != target){
            onStarted()
            try {
                rotation.animateTo(target, tween(durationMillis = CARD_FLIP_DURATION_MS))
            } finally {
                onFinished()
            }
        }
    }
    val showFront = rotation.value >= 90

    Box(
        modifier = modifier.fillMaxSize()
            .graphicsLayer {
                rotationY = if (showFront){
                    rotation.value - 180f
                } else {
                    rotation.value
                }
                cameraDistance = 12f * density
            }
            .background(if (showFront) frontColor else backColor),
        contentAlignment = Alignment.Center
    ){
        if (showFront){
            Text(text = front, fontSize = fontSize, lineHeight = fontSize * 1.2)
        } else {
            Image(
                painter = back,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}