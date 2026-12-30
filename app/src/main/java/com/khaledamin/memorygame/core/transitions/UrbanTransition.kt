package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate

private fun smoothUrban(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
fun UrbanTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) return@Canvas

        val blockW = w / 4f
        val blockH = h / 8f

        for (row in 0 until 8) {
            val stagger = row * 0.012f

            val enter = smoothUrban(
                (p - stagger) / (0.42f - 7 * 0.012f)
            )

            val exit = smoothUrban(
                (p - 0.58f - stagger) / (0.42f - 7 * 0.012f)
            )

            val distance = 1f - enter + exit

            val slide = if (row % 2 == 0) {
                -w * 1.5f * distance
            } else {
                w * 1.5f * distance
            }

            val staggerX = if (row % 2 == 0) 0f else blockW * 0.5f

            for (column in -1..4) {
                val x = column * blockW + staggerX + slide
                val y = row * blockH

                translate(left = x, top = y) {
                    drawConstructionBlock(
                        width = blockW + 1f,
                        height = blockH + 1f,
                        hazard = row == 2 || row == 5
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawConstructionBlock(
    width: Float,
    height: Float,
    hazard: Boolean
) {
    if (hazard) {
        drawRect(
            color = Color(0xFFFFC107),
            size = Size(width, height)
        )

        clipRect(0f, 0f, width, height) {
            for (i in -3..10) {
                val x = i * width / 6f

                drawLine(
                    color = Color(0xFF292929),
                    start = Offset(x, height),
                    end = Offset(x + height * 0.65f, 0f),
                    strokeWidth = width / 9f
                )
            }
        }
    } else {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFB8C1C8),
                    Color(0xFF82909B),
                    Color(0xFF596570)
                ),
                startY = 0f,
                endY = height
            ),
            size = Size(width, height)
        )

        // Concrete edges.
        drawLine(
            color = Color(0xFFD6DDE2),
            start = Offset(0f, 2f),
            end = Offset(width, 2f),
            strokeWidth = 3f
        )

        drawLine(
            color = Color(0xFF38434D),
            start = Offset(0f, height - 2f),
            end = Offset(width, height - 2f),
            strokeWidth = 4f
        )

        drawLine(
            color = Color(0xFF48545E),
            start = Offset(width - 2f, 0f),
            end = Offset(width - 2f, height),
            strokeWidth = 4f
        )

        // Steel bolts.
        val boltRadius = minOf(width, height) * 0.055f

        for (position in listOf(0.12f, 0.88f)) {
            val center = Offset(width * position, height * 0.5f)

            drawCircle(
                color = Color(0xFF37434D),
                radius = boltRadius,
                center = center
            )

            drawCircle(
                color = Color(0xFFCFD8DC),
                radius = boltRadius * 0.45f,
                center = center + Offset(-boltRadius * 0.2f, -boltRadius * 0.2f)
            )
        }
    }
}