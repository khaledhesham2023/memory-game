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

private fun DrawScope.drawMetalDoor(
    left: Float,
    width: Float,
    height: Float,
    opacity: Float
) {
    val right = left + width

    clipRect(
        left = left,
        top = 0f,
        right = right,
        bottom = height
    ) {
        // Brushed metal surface
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF46525E).copy(alpha = opacity),
                    Color(0xFFB5C3CE).copy(alpha = opacity),
                    Color(0xFF788995).copy(alpha = opacity),
                    Color(0xFF35414B).copy(alpha = opacity)
                ),
                startX = left,
                endX = right
            ),
            topLeft = Offset(left, 0f),
            size = Size(width, height)
        )

        // Horizontal metal ridges
        for (i in 1..6) {
            val y = height * i / 7f

            drawLine(
                color = Color(0xFF34414B).copy(alpha = opacity),
                start = Offset(left, y),
                end = Offset(right, y),
                strokeWidth = width * 0.035f
            )

            drawLine(
                color = Color(0xFFDCE6EC).copy(alpha = opacity),
                start = Offset(left, y + width * 0.035f),
                end = Offset(right, y + width * 0.035f),
                strokeWidth = width * 0.015f
            )
        }

        // Door frame
        drawRect(
            color = Color(0xFF29343E).copy(alpha = opacity),
            topLeft = Offset(left, 0f),
            size = Size(width * 0.07f, height)
        )

        drawRect(
            color = Color(0xFF29343E).copy(alpha = opacity),
            topLeft = Offset(right - width * 0.07f, 0f),
            size = Size(width * 0.07f, height)
        )

        // Corner bolts
        for (x in listOf(
            left + width * 0.16f,
            right - width * 0.16f
        )) {
            for (y in listOf(
                height * 0.06f,
                height * 0.94f
            )) {
                drawCircle(
                    color = Color(0xFF25313A).copy(alpha = opacity),
                    radius = width * 0.08f,
                    center = Offset(x, y)
                )

                drawCircle(
                    color = Color(0xFFD2DCE2).copy(alpha = opacity),
                    radius = width * 0.045f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun UrbanCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) return@Canvas

        val close = (p / 0.48f).coerceIn(0f, 1f)

        val easedClose = close * close * (3f - 2f * close)

        val vanish = ((p - 0.62f) / 0.38f)
            .coerceIn(0f, 1f)

        val opacity = 1f - vanish

        // Keep the doors inside the card area
        clipRect {
            // Left door slides inward
            translate(
                left = -w / 2f * (1f - easedClose)
            ) {
                drawMetalDoor(
                    left = 0f,
                    width = w / 2f,
                    height = h,
                    opacity = opacity
                )
            }

            // Right door slides inward
            translate(
                left = w / 2f * (1f - easedClose)
            ) {
                drawMetalDoor(
                    left = w / 2f,
                    width = w / 2f,
                    height = h,
                    opacity = opacity
                )
            }
        }
    }
}