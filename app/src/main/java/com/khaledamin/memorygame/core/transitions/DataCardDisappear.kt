package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import kotlin.random.Random

private data class BinaryDigit(
    val value: String,
    val delay: Float,
    val flicker: Float
)

@Composable
fun DataCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val columns = 8
    val rows = 14

    val digits = remember {
        val random = Random(128)

        List(columns * rows) {
            BinaryDigit(
                value = if (random.nextBoolean()) "1" else "0",
                delay = random.nextFloat() * 0.08f,
                flicker = random.nextFloat() * 6f
            )
        }
    }

    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val cellWidth = w / columns
        val cellHeight = h / rows

        val cover = (p / 0.55f).coerceIn(0f, 1f)
        val fade = ((p - 0.65f) / 0.35f).coerceIn(0f, 1f)
        val opacity = 1f - fade

        val canvas = drawContext.canvas.nativeCanvas
        paint.textSize = minOf(cellWidth * 0.9f, cellHeight * 0.85f)

        digits.forEachIndexed { index, digit ->
            val column = index % columns
            val row = index / columns

            // Both sides move toward the center.
            val distanceFromEdge = minOf(
                column,
                columns - 1 - column
            )

            val arrival = (
                    (cover - digit.delay) / (1f - digit.delay)
                    ).coerceIn(0f, 1f)

            val reached = arrival * (columns / 2f)

            val visibility = (
                    reached - distanceFromEdge
                    ).coerceIn(0f, 1f)

            if (visibility > 0f) {
                val x = column * cellWidth
                val y = row * cellHeight
                val alpha = visibility * opacity

                drawRect(
                    color = Color(0xFF071B29),
                    topLeft = Offset(x, y),
                    size = Size(cellWidth, cellHeight),
                    alpha = alpha * 0.96f
                )

                val flicker = 0.85f +
                        0.15f * kotlin.math.sin(p * 30f + digit.flicker)

                paint.color = android.graphics.Color.rgb(80, 255, 175)
                paint.alpha = (255 * alpha * flicker)
                    .toInt().coerceIn(0, 255)

                val baseline = y + cellHeight / 2f -
                        (paint.ascent() + paint.descent()) / 2f

                canvas.drawText(
                    digit.value,
                    x + cellWidth / 2f,
                    baseline,
                    paint
                )
            }
        }
    }
}