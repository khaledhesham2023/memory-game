package com.khaledamin.memorygame.presentation.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.khaledamin.memorygame.R

@Composable
fun SplashScreen(progress: Float = 0f){
    Box(
        modifier= Modifier
            .fillMaxSize()
            .background(Color(0xFF101827)),
        contentAlignment = Alignment.BottomCenter
    ){
        Image(painter = painterResource(R.drawable.bg_start_now),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Image(
            painter = painterResource(R.drawable.app_title),
            contentDescription = "Tooty and friends",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
                .fillMaxWidth(0.75f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 48.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .border(1.dp, Color(0xFFFFC857), RoundedCornerShape(50))
                .background(Color(0xFF343A50))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Color(0xFFFFC857))
            )
        }
    }
}