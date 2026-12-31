package com.khaledamin.memorygame.core.transitions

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class DreamElement(
    val x: Float,
    val y: Float,
    val size: Float,
    val phase: Float
)

private fun smoothDreams(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

// Soft lavender cloud.
private fun DrawScope.drawDreamCloud(
    width: Float,
    height: Float
) {
    val cloud = Path().apply {
        moveTo(-width * 0.5f, 0f)

        cubicTo(
            -width * 0.65f, -height * 0.2f,
            -width * 0.42f, -height * 0.65f,
            -width * 0.25f, -height * 0.5f
        )

        cubicTo(
            -width * 0.2f, -height * 1.2f,
            width * 0.12f, -height * 1.25f,
            width * 0.22f, -height * 0.55f
        )

        cubicTo(
            width * 0.4f, -height * 0.85f,
            width * 0.65f, -height * 0.35f,
            width * 0.5f, 0f
        )

        cubicTo(
            width * 0.25f, height * 0.3f,
            -width * 0.3f, height * 0.3f,
            -width * 0.5f, 0f
        )

        close()
    }

    drawPath(
        path = cloud,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF4E5FF),
                Color(0xFFD2AEFF),
                Color(0xFF9869DF)
            ),
            startY = -height * 1.2f,
            endY = height * 0.3f
        )
    )
}

// Golden crescent moon.
private fun DrawScope.drawDreamMoon(radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFDF9E).copy(alpha = 0.4f),
                Color(0xFFFFDF9E).copy(alpha = 0f)
            ),
            center = Offset.Zero,
            radius = radius * 1.7f
        ),
        radius = radius * 1.7f,
        center = Offset.Zero
    )

    val moon = Path().apply {
        moveTo(radius * 0.4f, -radius * 0.92f)

        cubicTo(
            -radius * 1.1f, -radius * 1.15f,
            -radius * 1.3f, radius * 0.8f,
            radius * 0.05f, radius
        )

        cubicTo(
            radius * 0.6f, radius * 1.05f,
            radius * 0.95f, radius * 0.65f,
            radius * 0.98f, radius * 0.3f
        )

        cubicTo(
            -radius * 0.05f, radius * 0.75f,
            -radius * 0.65f, -radius * 0.3f,
            radius * 0.4f, -radius * 0.92f
        )

        close()
    }

    drawPath(
        path = moon,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF5CE),
                Color(0xFFFFD77E),
                Color(0xFFE9A758)
            ),
            startY = -radius,
            endY = radius
        )
    )
}

// Pink and purple fantasy flower.
private fun DrawScope.drawDreamFlower(
    radius: Float,
    petalColor: Color
) {
    for (petal in 0 until 6) {
        rotate(
            degrees = petal * 60f,
            pivot = Offset.Zero
        ) {
            drawOval(
                color = petalColor,
                topLeft = Offset(
                    -radius * 0.25f,
                    -radius
                ),
                size = Size(
                    radius * 0.5f,
                    radius * 0.85f
                )
            )

            drawOval(
                color = Color.White.copy(alpha = 0.3f),
                topLeft = Offset(
                    -radius * 0.1f,
                    -radius * 0.85f
                ),
                size = Size(
                    radius * 0.2f,
                    radius * 0.42f
                )
            )
        }
    }

    drawCircle(
        color = Color(0xFFFFD886),
        radius = radius * 0.27f,
        center = Offset.Zero
    )

    drawCircle(
        color = Color(0xFFFFF3C9),
        radius = radius * 0.12f,
        center = Offset.Zero
    )
}

// Four-point magical sparkle.
private fun DrawScope.drawDreamSparkle(
    radius: Float,
    alpha: Float
) {
    val sparkle = Path().apply {
        moveTo(0f, -radius)

        quadraticTo(
            radius * 0.12f, -radius * 0.15f,
            radius * 0.75f, 0f
        )

        quadraticTo(
            radius * 0.12f, radius * 0.15f,
            0f, radius
        )

        quadraticTo(
            -radius * 0.12f, radius * 0.15f,
            -radius * 0.75f, 0f
        )

        quadraticTo(
            -radius * 0.12f, -radius * 0.15f,
            0f, -radius
        )

        close()
    }

    drawPath(
        path = sparkle,
        color = Color(0xFFFFE8AC).copy(alpha = alpha)
    )
}

@Composable
fun DreamsTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val elements = remember {
        val random = Random(123)

        fun createElements(count: Int): List<DreamElement> =
            List(count) {
                DreamElement(
                    x = random.nextFloat(),
                    y = random.nextFloat(),
                    size = 0.7f + random.nextFloat() * 0.6f,
                    phase = random.nextFloat() * 6.2831855f
                )
            }

        mapOf(
            "clouds" to createElements(9),
            "moons" to createElements(3),
            "flowers" to createElements(15),
            "sparkles" to createElements(60)
        )
    }

    // Magic continues moving while the blanket is visible.
    val animation = rememberInfiniteTransition(
        label = "Dream magic"
    )

    val phase by animation.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 4000,
                easing = LinearEasing
            )
        ),
        label = "Dream animation"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Dream blanket rises and retreats.
        val enter = smoothDreams(p / 0.48f)
        val exit = smoothDreams((p - 0.52f) / 0.48f)
        val coverage = enter * (1f - exit)

        val dreamTop = h * (1f - coverage)

        val waveHeight = h * 0.035f *
                coverage * (1f - coverage) * 4f

        val dreamPath = Path().apply {
            moveTo(
                0f,
                dreamTop + sin(p * 3f) * waveHeight
            )

            for (i in 1..80) {
                val fraction = i / 80f
                val wave = sin(fraction * 10f + p * 3f)

                lineTo(
                    fraction * w,
                    dreamTop + wave * waveHeight
                )
            }

            lineTo(w, h + waveHeight)
            lineTo(0f, h + waveHeight)
            close()
        }

        // Purple dream background.
        drawPath(
            path = dreamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE3C5FF),
                    Color(0xFFB58AF2),
                    Color(0xFF8050C7),
                    Color(0xFF482477)
                ),
                startY = dreamTop.coerceAtMost(h - 1f),
                endY = h
            )
        )

        clipPath(dreamPath) {
            // Layer 1 — Floating clouds.
            elements.getValue("clouds").forEach { cloud ->
                val x = cloud.x * w +
                        sin(phase + cloud.phase) * w * 0.06f

                val y = dreamTop + cloud.y * h

                translate(left = x, top = y) {
                    drawDreamCloud(
                        width = w * 0.4f * cloud.size,
                        height = w * 0.13f * cloud.size
                    )
                }
            }

            // Layer 2 — Floating crescent moons.
            elements.getValue("moons").forEach { moon ->
                val x = moon.x * w +
                        sin(phase + moon.phase) * w * 0.025f

                val y = dreamTop + moon.y * h +
                        cos(phase + moon.phase) * h * 0.015f

                translate(left = x, top = y) {
                    rotate(
                        degrees = sin(phase + moon.phase) * 12f,
                        pivot = Offset.Zero
                    ) {
                        drawDreamMoon(
                            radius = w * 0.075f * moon.size
                        )
                    }
                }
            }

            // Layer 3 — Magical flowers.
            elements.getValue("flowers").forEachIndexed { index, flower ->
                val x = flower.x * w +
                        sin(phase + flower.phase) * w * 0.02f

                val y = dreamTop + flower.y * h +
                        cos(phase + flower.phase) * h * 0.01f

                val petalColor = when (index % 3) {
                    0 -> Color(0xFFFF87C9)
                    1 -> Color(0xFFCF89FF)
                    else -> Color(0xFFFFB0E5)
                }

                translate(left = x, top = y) {
                    rotate(
                        degrees = sin(phase + flower.phase) * 15f,
                        pivot = Offset.Zero
                    ) {
                        drawDreamFlower(
                            radius = w * 0.035f * flower.size,
                            petalColor = petalColor
                        )
                    }
                }
            }

            // Layer 4 — Twinkling magic.
            elements.getValue("sparkles").forEach { sparkle ->
                val x = sparkle.x * w +
                        sin(phase + sparkle.phase) * w * 0.035f

                val y = dreamTop + sparkle.y * h +
                        cos(phase * 2f + sparkle.phase) * h * 0.025f

                val twinkle = (
                        0.55f + 0.45f *
                                sin(phase * 3f + sparkle.phase)
                        ).coerceIn(0f, 1f)

                val radius = w * 0.018f *
                        sparkle.size * twinkle

                if (radius > 0.1f) {
                    translate(left = x, top = y) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFE4A8)
                                        .copy(alpha = twinkle * 0.5f),
                                    Color(0xFFFFE4A8)
                                        .copy(alpha = 0f)
                                ),
                                center = Offset.Zero,
                                radius = radius * 3f
                            ),
                            radius = radius * 3f,
                            center = Offset.Zero
                        )

                        drawDreamSparkle(
                            radius = radius,
                            alpha = twinkle
                        )
                    }
                }
            }
        }
    }
}