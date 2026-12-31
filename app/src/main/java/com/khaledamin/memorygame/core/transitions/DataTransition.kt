package com.khaledamin.memorygame.core.transitions

import androidx.compose.ui.graphics.toArgb
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import kotlin.math.sin
import kotlin.random.Random

private fun smoothData(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
fun DataTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val randomBits = remember {
        val random = Random(42)
        Array(32) {
            CharArray(80) {
                if (random.nextBoolean()) '1' else '0'
            }
        }
    }

    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
        }
    }

    val animation = rememberInfiniteTransition(
        label = "Binary stream"
    )

    val phase by animation.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2000,
                easing = LinearEasing
            )
        ),
        label = "Binary movement"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val enter = smoothData(p / 0.48f)
        val exit = smoothData((p - 0.52f) / 0.48f)
        val coverage = enter * (1f - exit)

        val halfWidth = w * 0.5f * coverage

        val textSize = w / 28f
        val cellWidth = textSize * 0.75f
        val cellHeight = textSize * 1.25f

        paint.textSize = textSize

        val columns = (w / cellWidth).toInt() + 2
        val rows = (h / cellHeight).toInt() + 3

        // Dark green background behind the binary digits.
        drawRect(
            color = Color(0xFF001A08),
            topLeft = Offset.Zero,
            size = Size(halfWidth, h)
        )

        drawRect(
            color = Color(0xFF001A08),
            topLeft = Offset(w - halfWidth, 0f),
            size = Size(halfWidth, h)
        )

        // Render streams from both directions.
        for (side in 0..1) {
            val clipLeft = if (side == 0) 0f else w - halfWidth
            val clipRight = if (side == 0) halfWidth else w

            if (clipRight <= clipLeft) continue

            clipRect(
                left = clipLeft,
                top = 0f,
                right = clipRight,
                bottom = h
            ) {
                drawIntoCanvas { canvas ->
                    val native = canvas.nativeCanvas

                    for (column in 0 until columns) {
                        val x = column * cellWidth

                        val direction = if (side == 0) 1f else -1f
                        val shift = phase * cellWidth * 32f * direction

                        val speed = 0.6f +
                                (column % 5) * 0.12f

                        val verticalShift =
                            phase * cellHeight * 80f * speed

                        for (row in 0 until rows) {
                            val index = (
                                    row + (verticalShift / cellHeight).toInt()
                                    ) % 80

                            val bit = randomBits[column % 32][index]

                            val y = row * cellHeight -
                                    verticalShift % cellHeight

                            val pulse = 0.65f +
                                    0.35f * sin(
                                column * 1.7f +
                                        row * 0.8f +
                                        phase * 6.2831855f
                            )

                            val green = when {
                                (row + column) % 9 == 0 ->
                                    Color(0xFFB6FFC6)

                                (row + column) % 3 == 0 ->
                                    Color(0xFF39FF14)

                                else ->
                                    Color(0xFF00B83F)
                            }

                            paint.color = green
                                .copy(alpha = pulse)
                                .toArgb()

                            val wrappedX = (
                                    (x + shift) % w + w
                                    ) % w

                            native.drawText(
                                bit.toString(),
                                wrappedX,
                                y,
                                paint
                            )
                        }
                    }
                }
            }
        }

        // Bright leading edges.
        if (coverage < 0.999f) {
            drawLine(
                color = Color(0xFF39FF14),
                start = Offset(halfWidth, 0f),
                end = Offset(halfWidth, h),
                strokeWidth = w * 0.003f
            )

            drawLine(
                color = Color(0xFF39FF14),
                start = Offset(w - halfWidth, 0f),
                end = Offset(w - halfWidth, h),
                strokeWidth = w * 0.003f
            )
        }
    }
}