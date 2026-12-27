package com.khaledamin.memorygame.presentation.character

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.khaledamin.memorygame.R
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

enum class CharacterMood { Idle, Winning, Losing, Waving }

private const val Width = 240f
private const val Height = 260f
private const val Ground = 244f
private const val Columns = 16
private const val Rows = 24

private fun smooth(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private class SpriteMesh {
    val vertices = FloatArray((Columns + 1) * (Rows + 1) * 2)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun draw(
        canvas: android.graphics.Canvas,
        bitmap: Bitmap,
        breath: Float,
        crouch: Float = 0f,
        lean: Float = 0f,
        lift: Float = 0f,
        opacity: Float = 1f
    ) {
        if (opacity <= 0f) return
        var n = 0
        for (row in 0..Rows) {
            val y = Height * row / Rows
            val aboveFeet = ((Ground - y) / 210f).coerceIn(0f, 1f)
            val chest = exp(-((y - 133f) / 34f) * ((y - 133f) / 34f))
            for (col in 0..Columns) {
                val x = Width * col / Columns
                // Breathing expands the chest and gently raises the head.
                vertices[n++] = x + (x - Width / 2f) * breath * chest * 0.032f + lean * aboveFeet * 10f
                vertices[n++] = y - breath * 2.4f * aboveFeet +
                    crouch * 17f * aboveFeet - lift
            }
        }
        paint.alpha = (255 * opacity.coerceIn(0f, 1f)).toInt()
        canvas.drawBitmapMesh(bitmap, Columns, Rows, vertices, 0, null, 0, paint)
    }
}

@Composable
fun CharacterAnimation(mood: CharacterMood, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sprites = remember(context) {
        intArrayOf(R.drawable.turtle_idle, R.drawable.turtle_win,
            R.drawable.turtle_jump, R.drawable.turtle_lose, R.drawable.turtle_wave).map {
            BitmapFactory.decodeResource(context.resources, it, BitmapFactory.Options().apply {
                inScaled = false
            })
        }
    }
    val mesh = remember { SpriteMesh() }
    val waveMesh = remember { WaveMesh() }
    var elapsed by remember(mood) { mutableFloatStateOf(0f) }
    LaunchedEffect(mood) {
        val start = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsed = (now - start) / 1_000_000_000f
            if (mood == CharacterMood.Winning && elapsed >= 2.15f) {
                elapsed = 2.15f
                break
            }
        }
    }
    Canvas(modifier.aspectRatio(Width / Height)) {
        val canvas = drawContext.canvas.nativeCanvas
        val save = canvas.save()
        val scale = min(size.width / Width, size.height / Height)
        canvas.translate((size.width - Width * scale) / 2f, (size.height - Height * scale) / 2f)
        canvas.scale(scale, scale)
        val breath = sin(elapsed * (2f * PI.toFloat() / 3.2f))
        when (mood) {
            CharacterMood.Idle -> mesh.draw(canvas, sprites[0], breath)
            CharacterMood.Waving -> waveMesh.draw(canvas, sprites[4], elapsed)
            CharacterMood.Winning -> {
                // Two ballistic jumps, with a crouch and a soft landing each time.
                val t = elapsed
                val cycle = if (t < 0.95f) t else if (t < 1.9f) t - 0.95f else 0.95f
                val airborne = ((cycle - 0.22f) / 0.52f).coerceIn(0f, 1f)
                val jump = 4f * airborne * (1f - airborne)
                val crouch = when {
                    cycle < 0.22f -> sin(PI.toFloat() * cycle / 0.22f)
                    cycle > 0.74f -> sin(PI.toFloat() * (cycle - 0.74f) / 0.21f)
                    else -> 0f
                }
                val airborneBlend = min(smooth(airborne / 0.16f), smooth((1f - airborne) / 0.16f))
                val readyBlend = smooth(t / 0.16f)
                if (readyBlend < 1f) mesh.draw(canvas, sprites[0], breath, crouch, opacity = 1f - readyBlend)
                mesh.draw(canvas, sprites[1], breath * 0.4f, crouch, lift = jump * 24f,
                    opacity = readyBlend * (1f - airborneBlend))
                mesh.draw(canvas, sprites[2], 0f, lift = jump * 24f, opacity = airborneBlend)
            }
            CharacterMood.Losing -> {
                val seatedBreath = breath * 0.65f
                val seatedLean = 0.35f + breath * 0.08f
                mesh.draw(canvas, sprites[3], seatedBreath, lean = seatedLean)
                drawTears(canvas, elapsed, seatedBreath, seatedLean)
            }
        }
        canvas.restoreToCount(save)
    }
}


// Tears follow the same head deformation as the seated sprite.
private fun drawTears(canvas: android.graphics.Canvas, time: Float, breath: Float, lean: Float) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    fun mapped(x: Float, y: Float): Pair<Float, Float> {
        val feet = ((Ground - y) / 210f).coerceIn(0f, 1f)
        val chest = exp(-((y - 133f) / 34f) * ((y - 133f) / 34f))
        return Pair(x + (x - Width / 2f) * breath * chest * 0.032f + lean * feet * 10f,
            y - breath * 2.4f * feet)
    }
    fun move(path: Path, x: Float, y: Float) {
        val p = mapped(x, y)
        path.moveTo(p.first, p.second)
    }
    fun curve(path: Path, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
        val a = mapped(x1, y1)
        val b = mapped(x2, y2)
        val c = mapped(x3, y3)
        path.cubicTo(a.first, a.second, b.first, b.second, c.first, c.second)
    }
    for (side in 0..1) {
        val x = if (side == 0) 125f else 160f
        val y = 137f
        val direction = if (side == 0) -1f else 1f
        val stream = Path()
        move(stream, x, y)
        curve(stream, x + direction * 2f, y + 5f, x + direction * 3f, y + 10f,
            x + direction * 2f, y + 15f)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = 2.1f
        paint.color = Color.argb(200, 74, 167, 207)
        canvas.drawPath(stream, paint)
        paint.strokeWidth = 0.85f
        paint.color = Color.argb(235, 208, 246, 255)
        canvas.drawPath(stream, paint)
        for (drop in 0..1) {
            val phase = (time * 0.85f + side * 0.37f + drop * 0.5f) % 1f
            val dx = x + direction * (2f + phase * 2f)
            val dy = y + 13f + phase * 23f
            val tear = Path()
            move(tear, dx, dy - 2.5f)
            curve(tear, dx - 0.7f, dy - 1f, dx - 1.7f, dy, dx - 1.7f, dy + 1f)
            curve(tear, dx - 1.7f, dy + 3.2f, dx + 1.7f, dy + 3.2f, dx + 1.7f, dy + 1f)
            curve(tear, dx + 1.7f, dy, dx + 0.7f, dy - 1f, dx, dy - 2.5f)
            tear.close()
            val fade = min(1f, (1f - phase) * 5f)
            paint.style = Paint.Style.FILL
            paint.color = Color.argb((210 * fade).toInt(), 91, 187, 226)
            canvas.drawPath(tear, paint)
            val highlight = mapped(dx - 0.5f, dy + 0.5f)
            paint.color = Color.argb((220 * fade).toInt(), 220, 249, 255)
            canvas.drawCircle(highlight.first, highlight.second, 0.6f, paint)
        }
    }
}


// Move the raised hand smoothly, keeping the arm attached to the body.
private class WaveMesh {
    private val columns = 60
    private val rows = 65
    private val vertices = FloatArray((columns + 1) * (rows + 1) * 2)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun draw(canvas: android.graphics.Canvas, sprite: Bitmap, time: Float) {
        val active = (time % 2.4f).coerceAtMost(1.8f)
        val amplitude = -9f * (1f - kotlin.math.cos(active * 2f * PI.toFloat() / 0.9f)) *
            smooth(active / 0.2f) * smooth((1.8f - active) / 0.25f)
        var index = 0
        for (row in 0..rows) {
            val y = Height * row / rows
            val lower = ((y - 132f) / 25f).coerceIn(0f, 1f)
            val left = 76f + 8f * lower
            val right = 84f + 20f * lower
            val vertical = 1f - smooth((y - 148f) / 35f)
            for (column in 0..columns) {
                val x = Width * column / columns
                val weight = vertical * (1f - smooth((x - left) / (right - left)))
                vertices[index++] = x
                vertices[index++] = y + amplitude * weight
            }
        }
        canvas.drawBitmapMesh(sprite, columns, rows, vertices, 0, null, 0, paint)
    }
}
