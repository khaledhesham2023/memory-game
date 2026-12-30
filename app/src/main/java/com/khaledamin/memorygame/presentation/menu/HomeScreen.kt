package com.khaledamin.memorygame.presentation.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.khaledamin.memorygame.R
import com.khaledamin.memorygame.core.components.GameButton
import com.khaledamin.memorygame.presentation.character.FriendsTitle

@Composable
fun HomeScreen(
    musicEnabled: Boolean,
    onMusicToggle: () -> Unit,
    onStart: () -> Unit,
    onLeaderboard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.bg_start_now_blurred),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ){

            val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.girl_wave)
            )

            val progress by animateLottieCompositionAsState(
                composition = composition,
                iterations = LottieConstants.IterateForever
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {

                FriendsTitle(
                    modifier = Modifier
                        .padding(top = 48.dp)
                        .fillMaxWidth()
                )

                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                        .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
                ) {

                    GameButton(
                        text = "START GAME",
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth()
                    )

                    GameButton(
                        text = "LEADERBOARD",
                        onClick = onLeaderboard,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            TextButton(
                onClick = onMusicToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(
                        Color(0xFF172954),
                        RoundedCornerShape(50)
                    )
            ) {
                Text(
                    if (musicEnabled) "♫ On" else "♫ Off",
                    color =  if (musicEnabled) {
                        Color(0xFFFFC857)
                    } else {
                        Color.LightGray
                    }
                )
            }
        }
    }
}