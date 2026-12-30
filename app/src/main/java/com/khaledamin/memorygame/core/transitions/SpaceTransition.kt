package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class SpacePlanet(
    val x: Float,
    val y: Float,
    val size: Float,
    val light: Color,
    val dark: Color,
    val rings: Boolean
)

@Composable
fun SpaceTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val random = Random(32)

        List(150) {
            Triple(
                random.nextFloat(),
                random.nextFloat(),
                0.5f + random.nextFloat() * 2f
            )
        }
    }

    val planets = remember {
        listOf(
            SpacePlanet(
                0.20f, 0.23f, 0.18f,
                Color(0xFFFFC06B), Color(0xFF9D3828), true
            ),
            SpacePlanet(
                0.76f, 0.32f, 0.15f,
                Color(0xFF71E7FF), Color(0xFF1644AD), false
            ),
            SpacePlanet(
                0.30f, 0.68f, 0.13f,
                Color(0xFFCE91FF), Color(0xFF5420A0), false
            ),
            SpacePlanet(
                0.75f, 0.79f, 0.20f,
                Color(0xFFFFDC8A), Color(0xFFB65C29), true
            )
        )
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
        val coverage = enter * (1f - exit)

        if (coverage <= 0f) return@Canvas

        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)

        val radius = sqrt(w * w + h * h) / 2f * coverage + 2f

        val portal = Path().apply {
            addOval(Rect(center, radius))
        }

        clipPath(portal) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080B29),
                        Color(0xFF27134F),
                        Color(0xFF101A46)
                    )
                )
            )

            stars.forEach { (x, y, r) ->
                val brightness = 0.65f + 0.3f * sin(p * 18f + x * 20f)

                drawCircle(
                    color = Color(0xFFD0E8FF).copy(alpha = brightness),
                    radius = r,
                    center = Offset(x * w, y * h)
                )
            }

            planets.forEach { planet ->
                val dx = if (planet.x < 0.5f) -w else w
                val dy = if (planet.y < 0.5f) -h else h

                val x = planet.x * w + dx * (1f - coverage)
                val y = planet.y * h + dy * (1f - coverage)
                val r = w * planet.size

                translate(left = x, top = y) {
                    rotate(
                        degrees = -18f + p * 24f,
                        pivot = Offset.Zero
                    ) {
                        drawSpacePlanet(r, planet)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSpacePlanet(
    r: Float,
    planet: SpacePlanet
) {
    if (planet.rings) {
        rotate(degrees = -20f, pivot = Offset.Zero) {
            drawOval(
                color = planet.light.copy(alpha = 0.85f),
                topLeft = Offset(-r * 1.65f, -r * 0.36f),
                size = Size(r * 3.3f, r * 0.72f),
                style = Stroke(width = r * 0.18f)
            )
        }
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                planet.light,
                planet.dark
            ),
            center = Offset(-r * 0.4f, -r * 0.5f),
            radius = r * 1.7f
        ),
        radius = r,
        center = Offset.Zero
    )

    drawCircle(
        color = Color.White.copy(alpha = 0.18f),
        radius = r * 0.16f,
        center = Offset(-r * 0.4f, -r * 0.45f)
    )
}