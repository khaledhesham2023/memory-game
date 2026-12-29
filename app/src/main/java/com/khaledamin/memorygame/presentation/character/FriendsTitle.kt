package com.khaledamin.memorygame.presentation.character

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.khaledamin.memorygame.R

@Composable
fun FriendsTitle(modifier: Modifier) {
    val composation by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.title_friends)
    )
    val animatable = rememberLottieAnimatable()

    LaunchedEffect(composation) {
        val loaded = composation ?: return@LaunchedEffect

        animatable.animate(loaded, clipSpec = LottieClipSpec.Marker("enter"))

        animatable.animate(
            loaded, clipSpec = LottieClipSpec.Marker("wave"),
            iterations = LottieConstants.IterateForever
        )
    }

    LottieAnimation(
        composition = composation,
        progress = { animatable.progress },
        modifier = modifier
            .aspectRatio(1080f / 800f)
            .semantics { contentDescription = "Tooty and Friends" }
    )
}