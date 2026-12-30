package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.random.Random

private data class Sweet(
    val x: Float,
    val y: Float,
    val rotation: Float,
    val type: Int,
    val color: Color
)

@Composable
fun CandyTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val sweets = remember {
        val random = Random(24)
        val colors = listOf(
            Color(0xFFFF4081),
            Color(0xFF9C5CFF),
            Color(0xFF00C9E8),
            Color(0xFFFFC400),
            Color(0xFFFF5252),
            Color(0xFF65D943)
        )

        List(40) { index ->
            Sweet(
                x = (index % 4 + 0.5f) / 4f,
                y = (index / 4 + 0.5f) / 10f,
                rotation = random.nextFloat() * 70f - 35f,
                type = index % 3,
                color = colors.random(random)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        fun smooth(value: Float): Float {
            val t = value.coerceIn(0f, 1f)
            return t * t * (3f - 2f * t)
        }

        val enter = smooth(p / 0.42f)
        val exit = smooth((p - 0.58f) / 0.42f)
        val distance = 1f - enter + exit

        val w = size.width
        val h = size.height
        val cellW = w / 4f
        val cellH = h / 10f
        val r = minOf(cellW, cellH) * 0.32f

        sweets.forEachIndexed { index, sweet ->
            val direction = index % 4

            val dx = when (direction) {
                0 -> -w * 1.25f
                1 -> w * 1.25f
                else -> 0f
            }

            val dy = when (direction) {
                2 -> -h * 1.25f
                3 -> h * 1.25f
                else -> 0f
            }

            val x = sweet.x * w + dx * distance
            val y = sweet.y * h + dy * distance

            translate(left = x, top = y) {
                // Large unwrapped candy body.
                drawRoundRect(
                    color = if (sweet.type == 2) {
                        Color(0xFF713B22)
                    } else {
                        sweet.color
                    },
                    topLeft = Offset(-cellW * 0.625f, -cellH * 0.625f),
                    size = Size(width = cellW * 1.25f, height = cellH * 1.25f),
                    cornerRadius = CornerRadius(
                        minOf(cellW, cellH) * 0.14f
                    )
                )

                rotate(
                    degrees = sweet.rotation * (1f + distance),
                    pivot = Offset.Zero
                ) {
                    when (sweet.type) {
                        0 -> drawLollipop(r, sweet.color)
                        1 -> drawJellyCandy(r, sweet.color)
                        2 -> drawChocolate(r)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawChocolate(r: Float) {
    drawRoundRect(
        color = Color(0xFF572915),
        topLeft = Offset(-r * 0.85f, -r * 1.2f),
        size = Size(r * 1.7f, r * 2.4f),
        cornerRadius = CornerRadius(r * 0.18f)
    )

    for (row in 0 until 3) {
        for (col in 0 until 2) {
            drawRoundRect(
                color = Color(0xFFAA6035),
                topLeft = Offset(
                    -r * 0.72f + col * r * 0.75f,
                    -r * 1.05f + row * r * 0.75f
                ),
                size = Size(r * 0.62f, r * 0.62f),
                cornerRadius = CornerRadius(r * 0.1f)
            )
        }
    }
}

private fun DrawScope.drawLollipop(r: Float, color: Color) {
    drawLine(
        color = Color(0xFFFFE4BF),
        start = Offset.Zero,
        end = Offset(0f, r * 1.8f),
        strokeWidth = r * 0.22f,
        cap = StrokeCap.Round
    )

    drawCircle(Color(0xFFB85B87), r * 1.05f)
    drawCircle(color, r)

    for (i in 0 until 3) {
        drawArc(
            color = Color.White,
            startAngle = i * 120f,
            sweepAngle = 60f,
            useCenter = true,
            topLeft = Offset(-r * 0.83f, -r * 0.83f),
            size = Size(r * 1.66f, r * 1.66f)
        )
    }
}

private fun DrawScope.drawJellyCandy(r: Float, color: Color) {
    // Candy shadow
    drawRoundRect(
        color = Color(0xFF6E2455),
        topLeft = Offset(-r, -r * 0.55f),
        size = Size(r * 2f, r * 1.5f),
        cornerRadius = CornerRadius(r * 0.7f)
    )

    // Main jelly
    drawRoundRect(
        color = color,
        topLeft = Offset(-r, -r * 0.75f),
        size = Size(r * 2f, r * 1.4f),
        cornerRadius = CornerRadius(r * 0.7f)
    )

    // Glossy highlight
    drawOval(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(-r * 0.65f, -r * 0.55f),
        size = Size(r * 0.9f, r * 0.27f)
    )

    drawCircle(
        color = Color.White.copy(alpha = 0.7f),
        radius = r * 0.11f,
        center = Offset(-r * 0.73f, -r * 0.25f)
    )
}