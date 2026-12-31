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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class DarkWisp(
    val angle: Float,
    val distance: Float,
    val size: Float,
    val phase: Float
)

@Composable
fun DarknessCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val wisps = remember {
        val random = Random(146)

        List(24) {
            DarkWisp(
                angle = random.nextFloat() * 2f * PI.toFloat(),
                distance = 0.6f + random.nextFloat() * 0.4f,
                size = 0.04f + random.nextFloat() * 0.08f,
                phase = random.nextFloat() * 6f
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height
        val base = min(w, h)

        if (base <= 0f) return@Canvas

        val center = Offset(w / 2f, h / 2f)

        val cover = (p / 0.55f).coerceIn(0f, 1f)
        val vanish = ((p - 0.65f) / 0.35f)
            .coerceIn(0f, 1f)

        val opacity = 1f - vanish

        // Darkness spreads outward from the center
        val radius = kotlin.math.sqrt(w * w + h * h) *
                0.55f * cover

        if (radius > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF080510),
                        Color(0xFF10091F),
                        Color(0xFF29133F),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center,
                alpha = opacity
            )
        }

        // Solid darkness covers the entire card
        val shadowCover = ((cover - 0.55f) / 0.45f)
            .coerceIn(0f, 1f)

        drawRect(
            color = Color(0xFF0C0718),
            alpha = shadowCover * opacity
        )

        // Purple shadow wisps swirl around the card
        wisps.forEachIndexed { index, wisp ->
            val angle = wisp.angle + p * 7f

            val drift = sin(p * 14f + wisp.phase) * 0.08f

            val position = Offset(
                x = center.x +
                        cos(angle) * w * (wisp.distance + drift) * 0.48f,
                y = center.y +
                        sin(angle) * h * (wisp.distance + drift) * 0.48f
            )

            val wispRadius = base * wisp.size *
                    cover * (1f - vanish * 0.7f)

            if (wispRadius > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (index % 2 == 0) {
                                Color(0xFF7134A8)
                            } else {
                                Color(0xFF39205E)
                            },
                            Color(0xFF170B29),
                            Color.Transparent
                        ),
                        center = position,
                        radius = wispRadius * 2f
                    ),
                    radius = wispRadius * 2f,
                    center = position,
                    alpha = opacity * 0.8f
                )
            }
        }

        // Dark aura pulses before fading
        val pulse = sin(p * 18f) * 0.03f

        val ringRadius = base * (0.35f + pulse) * cover

        if (ringRadius > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF8A48C7).copy(alpha = 0.45f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = ringRadius
                ),
                radius = ringRadius,
                center = center,
                alpha = opacity * cover
            )
        }
    }
}