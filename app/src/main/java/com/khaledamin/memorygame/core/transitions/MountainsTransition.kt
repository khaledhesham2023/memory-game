package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.random.Random

private data class FallingRock(
    val vertices: List<Offset>,
    val center: Offset,
    val row: Int,
    val order: Int,
    val shade: Int
)

private fun rockPolygon(points: List<Offset>): Path =
    Path().apply {
        moveTo(points.first().x, points.first().y)

        points.drop(1).forEach {
            lineTo(it.x, it.y)
        }

        close()
    }

private fun rockFallProgress(value: Float): Float {
    val t = value.coerceIn(0f, 1f)

    // Accelerate downward, then bounce slightly on landing.
    return if (t < 0.78f) {
        val fall = t / 0.78f
        fall * fall * 1.035f
    } else {
        val bounce = (t - 0.78f) / 0.22f
        1f + 0.035f * (1f - bounce) * (1f - bounce)
    }
}

private fun createFallingRocks(
    columns: Int,
    rows: Int
): List<FallingRock> {
    val random = Random(73)

    // Shared corners create irregular, tightly packed rocks.
    val grid = Array(rows + 1) { row ->
        Array(columns + 1) { column ->
            val jitterX = if (column == 0 || column == columns) {
                0f
            } else {
                (random.nextFloat() - 0.5f) * 0.45f
            }

            val jitterY = if (row == 0 || row == rows) {
                0f
            } else {
                (random.nextFloat() - 0.5f) * 0.4f
            }

            Offset(
                (column + jitterX) / columns,
                (row + jitterY) / rows
            )
        }
    }

    val rocks = mutableListOf<FallingRock>()

    // Bottom rows land first.
    for (row in rows - 1 downTo 0) {
        val columnOrder = (0 until columns).shuffled(random)

        for (column in columnOrder) {
            val corners = listOf(
                grid[row][column],
                grid[row][column + 1],
                grid[row + 1][column + 1],
                grid[row + 1][column]
            )

            val center = Offset(
                corners.sumOf { it.x.toDouble() }.toFloat() / 4f,
                corners.sumOf { it.y.toDouble() }.toFloat() / 4f
            )

            val vertices = buildList {
                for (i in corners.indices) {
                    val current = corners[i]
                    val previous = corners[(i + 3) % 4]
                    val next = corners[(i + 1) % 4]

                    val cut = 0.12f + random.nextFloat() * 0.18f

                    val a = current + (previous - current) * cut
                    val b = current + (next - current) * cut

                    add(center + (a - center) * 0.98f)
                    add(center + (b - center) * 0.98f)
                }
            }

            rocks.add(
                FallingRock(
                    vertices = vertices,
                    center = center,
                    row = row,
                    order = rocks.size,
                    shade = random.nextInt(5)
                )
            )
        }
    }

    return rocks
}

@Composable
fun MountainsTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val columns = 4
    val rows = 6

    val rocks = remember {
        createFallingRocks(columns, rows)
    }

    val colors = remember {
        listOf(
            Color(0xFF79858F),
            Color(0xFF697582),
            Color(0xFF8B9298),
            Color(0xFF606D79),
            Color(0xFF828B91)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) return@Canvas

        val count = rocks.size

        fun startTime(order: Int): Float {
            return order.toFloat() / (count - 1) * 0.30f
        }

        // Dark stone fills the cracks as each row lands.
        for (row in 0 until rows) {
            val lastOrder = (rows - row) * columns - 1
            val firstOrder = lastOrder - columns + 1

            val landedAt = startTime(lastOrder) + 0.17f
            val leavesAt = 0.52f + startTime(firstOrder)

            val fillAlpha = (
                    ((p - landedAt) / 0.02f).coerceIn(0f, 1f) *
                            (1f - ((p - leavesAt) / 0.02f).coerceIn(0f, 1f))
                    )

            if (fillAlpha > 0f) {
                drawRect(
                    color = Color(0xFF303943).copy(alpha = fillAlpha),
                    topLeft = Offset(0f, row * h / rows),
                    size = Size(w, h / rows + 1f)
                )
            }
        }

        rocks.forEach { rock ->
            // Each rock starts falling at a different time.
            val enterStart = startTime(rock.order)
            val enter = (
                    (p - enterStart) / 0.17f
                    ).coerceIn(0f, 1f)

            // Once covered, rocks fall away in sequence.
            val exitStart = 0.52f + startTime(rock.order)
            val exit = (
                    (p - exitStart) / 0.17f
                    ).coerceIn(0f, 1f)

            if (enter <= 0f || exit >= 1f) return@forEach

            val points = rock.vertices.map {
                Offset(it.x * w, it.y * h)
            }

            val center = Offset(
                rock.center.x * w,
                rock.center.y * h
            )

            val top = points.minOf { it.y }
            val bottom = points.maxOf { it.y }
            val rockHeight = bottom - top

            // Start completely above the screen.
            val initialOffset = -(bottom + rockHeight * 0.1f)

            val fallOffset = initialOffset *
                    (1f - rockFallProgress(enter))

            // Move completely below the screen during removal.
            val exitOffset = (h - top + rockHeight) * exit * exit

            val verticalOffset = fallOffset + exitOffset

            val base = colors[rock.shade]

            translate(top = verticalOffset) {
                // Rock shadow.
                translate(
                    left = w * 0.004f,
                    top = w * 0.006f
                ) {
                    drawPath(
                        path = rockPolygon(points),
                        color = Color.Black.copy(alpha = 0.25f)
                    )
                }

                // Main stone surface.
                drawPath(
                    path = rockPolygon(points),
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lerp(base, Color.White, 0.22f),
                            base,
                            lerp(base, Color.Black, 0.35f)
                        ),
                        startY = top,
                        endY = bottom.coerceAtLeast(top + 1f)
                    )
                )

                // Angular stone faces.
                for (i in points.indices) {
                    val a = points[i]
                    val b = points[(i + 1) % points.size]

                    val edgeY = (a.y + b.y) / 2f

                    val brightness = (
                            (center.y - edgeY) /
                                    rockHeight.coerceAtLeast(1f)
                            ).coerceIn(-0.5f, 0.5f)

                    val faceColor = if (brightness > 0f) {
                        lerp(base, Color.White, brightness * 0.7f)
                    } else {
                        lerp(base, Color.Black, -brightness * 0.7f)
                    }

                    drawPath(
                        path = rockPolygon(listOf(a, b, center)),
                        color = faceColor.copy(alpha = 0.7f)
                    )
                }

                // Highlights along upper edges.
                for (i in points.indices) {
                    val a = points[i]
                    val b = points[(i + 1) % points.size]

                    if (a.y < center.y && b.y < center.y) {
                        drawLine(
                            color = Color(0xFFC5D2DA)
                                .copy(alpha = 0.55f),
                            start = a,
                            end = b,
                            strokeWidth = w * 0.002f
                        )
                    }
                }
            }
        }

        // Fully opaque at the navigation midpoint.
        if (p in 0.49f..0.52f) {
            // The landed rocks and stone backing cover the screen.
        }
    }
}