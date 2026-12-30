package com.khaledamin.memorygame.core.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class SandParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float
)

@Composable
fun SandstormTransition(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val particles = remember {
        val random = Random(42)
        List(120) {
            SandParticle(
                x = random.nextFloat(),
                y = random.nextFloat(),
                size = random.nextFloat(),
                speed = 0.5f + random.nextFloat()
            )
        }
    }

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val p = progress.coerceIn(0f, 1f)
        val enter = (p / 0.42f).coerceIn(0f, 1f)
        val exit = ((p - 0.58f) / 0.42f).coerceIn(0f, 1f)

        if (p == 0f || p == 1f) return@Canvas

        val w = size.width
        val h = size.height

        fun edge(fraction: Float, y: Float): Float {
            if (fraction == 0f) return 0f
            if (fraction == 1f) return w

            val wave = sin(
                y * 18f + p * 15f
            )
            return w * fraction + wave * w * 0.08f * sin(PI * fraction).toFloat()
        }

        val storm = Path().apply {
            moveTo(edge(exit, 0f), 0f)
            lineTo(edge(enter,0f),0f)

            for (i in 1..48){
                val y = i /48f
                lineTo(edge(enter, y), h * y)
            }

            for (i in 48 downTo 1){
                val y = i /48f
                lineTo(edge(exit, y), h * y)
            }

            close()
        }

        clipPath(storm){
            drawPath(
                path = storm,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAB76C),
                        Color(0xFFD99A46),
                        Color(0xFFC48234),
                        Color(0xFFE6AC59)
                    )
                )
            )

        for (i in 0 until 18) {
            val y = h * (i / 18f)
            val x = ((i * 0.173f + p * 1.8f) % 1.4f) * w

            drawLine(
                color = Color(0xFFFFD993).copy(alpha = 0.45f),
                start = Offset(x - w * 0.25f, y + 8f),
                end = Offset(x, y),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }

            particles.forEach { particle ->
                val x = (
                        particle.x + p * particle.speed * 3f
                        ) % 1f

                drawCircle(
                    color = Color(0xFFFFDC98).copy(alpha = 0.7f),
                    radius = 1f + particle.size * 3f,
                    center = Offset(
                        x = x * w,
                        y = particle.y * h
                    )
                )
            }
        }
    }
}


@androidx.compose.ui.tooling.preview.Preview(
    widthDp = 360,
    heightDp = 740
)
@Composable
private fun SandstormPreview() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                Modifier.background(Color(0xFF75BDE8))
            )
    ) {
        SandstormTransition(progress = 0.25f)
    }
}