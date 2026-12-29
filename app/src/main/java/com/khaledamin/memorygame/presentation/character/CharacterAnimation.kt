package com.khaledamin.memorygame.presentation.character

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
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
import com.khaledamin.memorygame.utils.enums.GameCharacter
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

enum class CharacterMood { Idle, Winning, Losing, Waving }

private const val Width = 240f
private const val Height = 260f
private fun smooth(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private class RoosterRenderer {
    private val bounds = RectF(0f, 0f, Width, Height)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    fun draw(canvas: android.graphics.Canvas, image: Bitmap, x: Float = 0f, y: Float = 0f,
             angle: Float = 0f, scaleX: Float = 1f, opacity: Float = 1f) {
        if (opacity <= 0f) return
        val saved = canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle, Width / 2f, Height / 2f)
        canvas.scale(scaleX, 1f, Width / 2f, Height / 2f)
        paint.alpha = (255 * opacity.coerceIn(0f, 1f)).toInt()
        canvas.drawBitmap(image, null, bounds, paint)
        canvas.restoreToCount(saved)
    }

    fun breathe(canvas: android.graphics.Canvas, image: Bitmap, breath: Float) {
        val saved = canvas.save()
        canvas.scale(1f + breath * 0.003f, 1f + breath * 0.007f, 120f, 244f)
        draw(canvas, image)
        canvas.restoreToCount(saved)
    }

    fun wave(canvas: android.graphics.Canvas, body: Bitmap, wing: Bitmap, time: Float) {
        val angle = 16f * (1f - kotlin.math.cos(time * 2f * PI.toFloat() / 1.2f)) * 0.5f
        val saved = canvas.save()
        canvas.rotate(angle, 134f, 120f)
        draw(canvas, wing)
        canvas.restoreToCount(saved)
        draw(canvas, body)
    }
}

@Composable
fun CharacterAnimation(
    mood: CharacterMood,
    modifier: Modifier = Modifier,
    character: GameCharacter = GameCharacter.TOOTY
) {
    val context = LocalContext.current
    val sprites = remember(context, character) {
        val resources = intArrayOf(
            character.idle,
            character.win,
            character.jump,
            character.lose,
            if (character == GameCharacter.BOKSHA)
                R.drawable.rooster_wave_body else character.wave,
            R.drawable.rooster_wave_wing,
            R.drawable.sprite_win_2
        )
        resources.map {
            BitmapFactory.decodeResource(
                context.resources,
                it,
                BitmapFactory.Options().apply { inScaled = false })
        }
    }
    val renderer = remember { RoosterRenderer() }
    var elapsed by remember(mood) { mutableFloatStateOf(0f) }
    LaunchedEffect(mood) {
        val start = withFrameNanos { it }
        while (true) {
            elapsed = (withFrameNanos { it } - start) / 1_000_000_000f
            if (mood == CharacterMood.Winning && elapsed >= 2.4f) {
                elapsed = 2.4f
                break
            }
        }
    }
    Canvas(modifier.aspectRatio(Width / Height)) {
        val canvas = drawContext.canvas.nativeCanvas
        val saved = canvas.save()
        val scale = min(size.width / Width, size.height / Height)
        canvas.translate((size.width - Width * scale) / 2f, (size.height - Height * scale) / 2f)
        canvas.scale(scale, scale)
        val t = elapsed
        val bob = sin(t * 2f * PI.toFloat() / 3.2f)
        when (mood) {
            CharacterMood.Idle -> renderer.breathe(canvas, sprites[0], bob)
            CharacterMood.Waving -> {
                when (character) {
                    GameCharacter.BOKSHA -> {
                        renderer.wave(canvas, sprites[4], sprites[5], t)
                    }

                    GameCharacter.TOOTY -> {
                        val wave = sin(t * 2f * PI.toFloat() / 0.9f)
                        val frame = if (wave >= 0f) sprites[4] else sprites[6]

                        renderer.draw(canvas, frame)
                    }

                    else -> renderer.draw(canvas, sprites[4])
                }

            }
            CharacterMood.Losing -> {
                val drift = sin(t * 2f * PI.toFloat() / 3f)
                renderer.draw(canvas, sprites[3], y = 1f + drift * 0.6f,
                    angle = drift * 0.35f, scaleX = 1f + drift * 0.004f)
            }
            CharacterMood.Winning -> {
                val phase = if (t < 1.1f) t / 1.1f else if (t < 2.2f) (t - 1.1f) / 1.1f else 1f
                val leap = 4f * phase * (1f - phase)
                val blend = min(smooth(phase / 0.18f), smooth((1f - phase) / 0.18f))
                renderer.draw(canvas, sprites[1], y = -leap * 19f, angle = -leap * 5f, opacity = 1f - blend)
                renderer.draw(canvas, sprites[2], y = -leap * 19f, angle = -leap * 5f, opacity = blend)
            }
        }
        canvas.restoreToCount(saved)
    }
}
