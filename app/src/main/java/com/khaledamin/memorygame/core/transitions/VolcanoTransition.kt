package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.sin
import kotlin.random.Random

private fun smoothFire(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
fun VolcanoTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val randomValues = remember {
        val random = Random(81)
        List(100) { random.nextFloat() }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)

        if (p == 0f || p == 1f) return@Canvas

        val enter = smoothFire(p / 0.42f)
        val exit = smoothFire((p - 0.58f) / 0.42f)
        val coverage = enter * (1f - exit)

        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) return@Canvas

        val top = h * (1f - coverage)

        // Briefly hide the screen switch.
        val backdropOpacity = smoothFire(
            (coverage - 0.88f) / 0.12f
        )

        if (backdropOpacity > 0f) {
            drawRect(
                color = Color(0xFF8E260E).copy(
                    alpha = backdropOpacity
                ),
                topLeft = Offset(0f, top),
                size = androidx.compose.ui.geometry.Size(
                    w,
                    h - top
                )
            )
        }

        val flameWidth = w / 5f
        val rowHeight = h / 6f

        // Large background flames.
        for (row in 0 until 6) {
            for (column in 0 until 7) {
                val index = row * 7 + column
                val variation = randomValues[index]

                val x = (
                        column - 0.5f +
                                if (row % 2 == 0) 0f else 0.5f
                        ) * flameWidth

                val baseY = top +
                        (row + 1.4f) * rowHeight

                val flameHeight = rowHeight *
                        (1.25f + variation * 0.55f)

                val sway = sin(
                    p * 18f + index * 1.7f
                ) * flameWidth * 0.18f

                drawCartoonFlame(
                    x = x,
                    baseY = baseY,
                    width = flameWidth * 1.65f,
                    height = flameHeight,
                    sway = sway,
                    outerColor = Color(0xFFFF4713),
                    innerColor = Color(0xFFFFA322),
                    opacity = 0.68f
                )
            }
        }

        // Smaller glowing embers.
        for (i in 0 until 40) {
            val x = randomValues[i] * w

            val y = (
                    randomValues[i + 40] - p * 1.4f + 2f
                    ) % 1f * h

            if (y >= top) {
                drawCircle(
                    color = Color(0xFFFFC857).copy(
                        alpha = 0.7f * coverage
                    ),
                    radius = w * (
                            0.002f + randomValues[i] * 0.004f
                            ),
                    center = Offset(x, y)
                )
            }
        }
    }
}

private fun DrawScope.drawCartoonFlame(
    x: Float,
    baseY: Float,
    width: Float,
    height: Float,
    sway: Float,
    outerColor: Color,
    innerColor: Color,
    opacity: Float
) {
    val outer = Path().apply {
        moveTo(x - width * 0.5f, baseY)

        cubicTo(
            x - width * 0.7f,
            baseY - height * 0.38f,
            x - width * 0.1f,
            baseY - height * 0.55f,
            x + sway,
            baseY - height
        )

        cubicTo(
            x + width * 0.05f,
            baseY - height * 0.62f,
            x + width * 0.7f,
            baseY - height * 0.35f,
            x + width * 0.5f,
            baseY
        )

        close()
    }

    drawPath(
        path = outer,
        brush = Brush.verticalGradient(
            colors = listOf(
                outerColor.copy(alpha = opacity * 0.6f),
                outerColor.copy(alpha = opacity)
            ),
            startY = baseY - height,
            endY = baseY
        )
    )

    val inner = Path().apply {
        moveTo(x - width * 0.27f, baseY)

        cubicTo(
            x - width * 0.35f,
            baseY - height * 0.23f,
            x + sway * 0.4f,
            baseY - height * 0.42f,
            x + sway * 0.5f,
            baseY - height * 0.65f
        )

        cubicTo(
            x + width * 0.1f,
            baseY - height * 0.36f,
            x + width * 0.35f,
            baseY - height * 0.2f,
            x + width * 0.27f,
            baseY
        )

        close()
    }

    drawPath(
        path = inner,
        brush = Brush.verticalGradient(
            colors = listOf(
                innerColor.copy(alpha = opacity * 0.55f),
                Color(0xFFFFDD69).copy(alpha = opacity * 0.85f)
            ),
            startY = baseY - height * 0.65f,
            endY = baseY
        )
    )
}