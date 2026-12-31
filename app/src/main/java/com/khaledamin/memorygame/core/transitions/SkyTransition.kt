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
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.sin
import kotlin.random.Random

private data class SkyCloud(
    val x: Float,
    val y: Float,
    val size: Float,
    val direction: Float,
    val delay: Float
)

private fun smoothSky(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun DrawScope.drawFluffyCloud(radius: Float) {
    val r = radius

    // Rounded cloud silhouette.
    val cloud = Path().apply {
        moveTo(-1.2f * r, 0.15f * r)

        cubicTo(
            -1.5f * r, -0.3f * r,
            -1.0f * r, -0.75f * r,
            -0.65f * r, -0.55f * r
        )

        cubicTo(
            -0.65f * r, -1.2f * r,
            0.05f * r, -1.35f * r,
            0.3f * r, -0.8f * r
        )

        cubicTo(
            0.65f * r, -1.05f * r,
            1.05f * r, -0.75f * r,
            1.05f * r, -0.35f * r
        )

        cubicTo(
            1.55f * r, -0.25f * r,
            1.5f * r, 0.45f * r,
            0.95f * r, 0.5f * r
        )

        cubicTo(
            0.35f * r, 0.75f * r,
            -0.9f * r, 0.7f * r,
            -1.2f * r, 0.15f * r
        )

        close()
    }

    drawPath(
        path = cloud,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White,
                Color(0xFFF6FBFF),
                Color(0xFFD7EAF7),
                Color(0xFFADCDE5)
            ),
            startY = -r * 1.3f,
            endY = r * 0.7f
        )
    )

    // Soft highlights on the upper cloud lobes.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.8f),
                Color.White.copy(alpha = 0f)
            ),
            center = Offset(-r * 0.22f, -r * 0.6f),
            radius = r * 0.55f
        ),
        radius = r * 0.55f,
        center = Offset(-r * 0.22f, -r * 0.6f)
    )
}

@Composable
fun SkyTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val clouds = remember {
        val random = Random(81)

        buildList {
            for (row in -1..8) {
                for (column in -1..4) {
                    add(
                        SkyCloud(
                            x = (
                                    column + 0.5f +
                                            random.nextFloat() * 0.15f
                                    ) / 4f,
                            y = (
                                    row + 0.6f +
                                            random.nextFloat() * 0.12f
                                    ) / 8f,
                            size = 1f + random.nextFloat() * 0.15f,
                            direction = if (row % 2 == 0) 1f else -1f,
                            delay = random.nextFloat() * 0.15f
                        )
                    )
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val radius = maxOf(
            w / 4f * 0.65f,
            h / 8f * 1.05f
        )

        clouds.forEach { cloud ->
            // Each cloud enters at a slightly different time.
            val enter = smoothSky(
                (p - cloud.delay * 0.5f) / 0.4f
            )

            val exit = smoothSky(
                (p - 0.52f - cloud.delay * 0.4f) / 0.4f
            )

            val x = cloud.x * w +
                    cloud.direction * w * 2.5f * (enter - 1f + exit)

            val y = cloud.y * h +
                    sin(p * 6f + cloud.x * 4f) * h * 0.008f

            translate(left = x, top = y) {
                drawFluffyCloud(
                    radius = radius * cloud.size
                )
            }
        }
    }
}