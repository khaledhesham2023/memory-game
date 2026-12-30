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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.random.Random

private data class ForestLeaf(
    val x: Float,
    val y: Float,
    val rotation: Float,
    val size: Float,
    val direction: Int,
    val color: Color
)

private fun smoothForest(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
fun ForestTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val leaves = remember {
        val random = Random(72)

        val colors = listOf(
            Color(0xFF43A047),
            Color(0xFF66BB6A),
            Color(0xFF2E7D32),
            Color(0xFF8BC34A),
            Color(0xFF388E3C),
            Color(0xFF689F38)
        )

        List(72) { index ->
            ForestLeaf(
                x = (index % 6 + 0.3f +
                        random.nextFloat() * 0.4f) / 6f,
                y = (index / 6 + 0.3f +
                        random.nextFloat() * 0.4f) / 12f,
                rotation = random.nextFloat() * 360f,
                size = 0.85f + random.nextFloat() * 0.4f,
                direction = index % 4,
                color = colors.random(random)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val enter = smoothForest(p / 0.42f)
        val exit = smoothForest((p - 0.58f) / 0.42f)
        val distance = 1f - enter + exit

        val w = size.width
        val h = size.height

        val leafSize = minOf(w / 6f, h / 12f) * 2.2f

        // Briefly cover the screen during navigation.
        val coverOpacity = smoothForest(
            (enter * (1f - exit) - 0.88f) / 0.12f
        )

        if (coverOpacity > 0f) {
            drawRect(
                color = Color(0xFF24552B).copy(
                    alpha = coverOpacity
                )
            )
        }

        leaves.forEach { leaf ->
            val dx = when (leaf.direction) {
                0 -> -w * 1.4f
                1 -> w * 1.4f
                else -> 0f
            }

            val dy = when (leaf.direction) {
                2 -> -h * 1.4f
                3 -> h * 1.4f
                else -> 0f
            }

            val x = leaf.x * w + dx * distance
            val y = leaf.y * h + dy * distance

            translate(left = x, top = y) {
                rotate(
                    degrees = leaf.rotation + distance * 180f,
                    pivot = Offset.Zero
                ) {
                    drawForestLeaf(
                        length = leafSize * leaf.size,
                        color = leaf.color
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawForestLeaf(
    length: Float,
    color: Color
) {
    val width = length * 0.46f

    val leaf = Path().apply {
        moveTo(0f, length * 0.5f)

        cubicTo(
            -width, length * 0.18f,
            -width, -length * 0.25f,
            0f, -length * 0.5f
        )

        cubicTo(
            width, -length * 0.23f,
            width, length * 0.18f,
            0f, length * 0.5f
        )

        close()
    }

    drawPath(
        path = leaf,
        brush = Brush.verticalGradient(
            colors = listOf(
                color,
                color.copy(
                    red = color.red * 0.65f,
                    green = color.green * 0.8f,
                    blue = color.blue * 0.65f
                )
            ),
            startY = -length * 0.5f,
            endY = length * 0.5f
        )
    )

    // Central vein and stem.
    val veinColor = Color(0xFFB9E889).copy(alpha = 0.7f)

    drawLine(
        color = veinColor,
        start = Offset(0f, length * 0.58f),
        end = Offset(0f, -length * 0.4f),
        strokeWidth = length * 0.025f
    )

    // Side veins.
    for (i in 0 until 3) {
        val y = length * (0.23f - i * 0.2f)

        for (side in listOf(-1f, 1f)) {
            drawLine(
                color = veinColor.copy(alpha = 0.45f),
                start = Offset(0f, y),
                end = Offset(
                    side * width * 0.55f,
                    y - length * 0.16f
                ),
                strokeWidth = length * 0.012f
            )
        }
    }
}