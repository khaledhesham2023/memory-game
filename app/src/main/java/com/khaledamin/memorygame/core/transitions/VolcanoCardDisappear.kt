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
import kotlin.math.sin
import kotlin.random.Random

private data class Ember(
    val x: Float,
    val delay: Float,
    val drift: Float,
    val size: Float
)

@Composable
fun VolcanoCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val embers = remember {
        val random = Random(56)

        List(35) {
            Ember(
                x = random.nextFloat(),
                delay = random.nextFloat() * 0.45f,
                drift = random.nextFloat() - 0.5f,
                size = 0.008f + random.nextFloat() * 0.018f
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        val burn = (p / 0.75f).coerceIn(0f, 1f)
        val fade = 1f - ((p - 0.75f) / 0.25f).coerceIn(0f, 1f)
        val fireY = h * (1f - burn)

        // Charred area below the fire
        val ash = Path().apply {
            moveTo(0f, h)

            for (i in 0..32) {
                val x = i / 32f
                val wave = sin(x * 18f + p * 20f)

                lineTo(
                    x * w,
                    (fireY + wave * h * 0.025f).coerceIn(0f, h)
                )
            }

            lineTo(w, h)
            close()
        }

        drawPath(
            path = ash,
            color = Color(0xFF25100B),
            alpha = fade * burn
        )

        // Flames along the burning edge
        if (burn < 1f) {
            for (i in 0 until 14) {
                val x = w * (i + 0.5f) / 14f
                val flameWidth = w / 10f

                val flicker = sin(
                    p * 35f + i * 2f * PI.toFloat() / 7f
                )

                val flameHeight = h * (0.12f + 0.05f * flicker)

                val flame = Path().apply {
                    moveTo(x - flameWidth / 2f, fireY)

                    cubicTo(
                        x - flameWidth, fireY - flameHeight * 0.4f,
                        x + flameWidth, fireY - flameHeight * 0.7f,
                        x, fireY - flameHeight
                    )

                    cubicTo(
                        x + flameWidth * 0.2f, fireY - flameHeight * 0.6f,
                        x + flameWidth, fireY - flameHeight * 0.2f,
                        x + flameWidth / 2f, fireY
                    )

                    close()
                }

                drawPath(
                    path = flame,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFF3D00),
                            Color(0xFFFF8C00),
                            Color(0xFFFFE066)
                        ),
                        startY = fireY - flameHeight,
                        endY = fireY
                    ),
                    alpha = fade * (burn * 10f).coerceIn(0f, 1f)
                )
            }
        }

        // Rising embers
        embers.forEach { ember ->
            val life = ((p - ember.delay) / (1f - ember.delay))
                .coerceIn(0f, 1f)

            if (life > 0f) {
                drawCircle(
                    color = Color(0xFFFFB347),
                    radius = w * ember.size * (1f - life),
                    center = Offset(
                        x = ember.x * w + ember.drift * w * life,
                        y = h * (1f - life * 1.5f)
                    ),
                    alpha = 1f - life
                )
            }
        }
    }
}