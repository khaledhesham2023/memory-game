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
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SnowImpact(
    val x: Float,
    val y: Float,
    val time: Float
)

private data class SnowSpark(
    val angle: Float,
    val distance: Float,
    val radius: Float
)

@Composable
fun SnowCardDisappear(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val impacts = remember {
        listOf(
            SnowImpact(0.28f, 0.82f, 0.16f),
            SnowImpact(0.75f, 0.60f, 0.32f),
            SnowImpact(0.25f, 0.37f, 0.48f),
            SnowImpact(0.68f, 0.16f, 0.64f)
        )
    }

    val sparks = remember {
        val random = Random(81)

        List(22) {
            SnowSpark(
                angle = random.nextFloat() * 2f * PI.toFloat(),
                distance = 0.2f + random.nextFloat() * 0.5f,
                radius = 0.015f + random.nextFloat() * 0.025f
            )
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height

        val fill = (p / 0.64f).coerceIn(0f, 1f)
        val melt = ((p - 0.70f) / 0.30f).coerceIn(0f, 1f)

        val snowTop = h * (1f - fill * (1f - melt))
        val waveHeight = h * 0.035f * sin(fill * PI.toFloat())

        // Accumulated snow
        val snow = Path().apply {
            moveTo(0f, h)

            for (i in 0..32) {
                val x = i / 32f
                val wave = sin(x * 15f + p * 8f)

                lineTo(
                    x * w,
                    (snowTop + wave * waveHeight).coerceIn(0f, h)
                )
            }

            lineTo(w, h)
            close()
        }

        drawPath(
            path = snow,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White,
                    Color(0xFFE1F4FF),
                    Color(0xFFADD8EF)
                )
            )
        )

        // Incoming snowballs and impact splashes
        impacts.forEachIndexed { index, impact ->
            val travel = ((p - (impact.time - 0.16f)) / 0.16f)
                .coerceIn(0f, 1f)

            val hit = Offset(impact.x * w, impact.y * h)

            if (travel > 0f && travel < 1f) {
                val fromX = if (index % 2 == 0) -w * 0.25f else w * 1.25f

                val ball = Offset(
                    x = fromX + (hit.x - fromX) * travel,
                    y = hit.y - sin(travel * PI.toFloat()) * h * 0.12f
                )

                drawCircle(
                    color = Color(0xFFC4E5F5),
                    radius = w * 0.12f,
                    center = ball
                )

                drawCircle(
                    color = Color.White,
                    radius = w * 0.10f,
                    center = ball - Offset(w * 0.02f, h * 0.01f)
                )
            }

            val splash = ((p - impact.time) / 0.22f)
                .coerceIn(0f, 1f)

            if (splash > 0f && splash < 1f) {
                sparks.forEach { spark ->
                    val distance = w * spark.distance * splash

                    drawCircle(
                        color = Color.White,
                        radius = w * spark.radius * (1f - splash),
                        center = Offset(
                            x = hit.x + cos(spark.angle) * distance,
                            y = hit.y + sin(spark.angle) * distance +
                                    h * splash * splash * 0.12f
                        ),
                        alpha = 1f - splash
                    )
                }
            }
        }

        // Melting snow droplets
        if (melt > 0f) {
            for (i in 0 until 8) {
                val x = w * (i + 0.5f) / 8f

                drawCircle(
                    color = Color(0xFF83D5F5),
                    radius = w * 0.025f * (1f - melt),
                    center = Offset(
                        x = x,
                        y = snowTop + h * melt * (i % 3) * 0.08f
                    ),
                    alpha = 1f - melt
                )
            }
        }
    }
}