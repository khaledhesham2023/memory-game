package com.khaledamin.memorygame.presentation.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.khaledamin.memorygame.R

class GameAudio(context: Context) {
    private val app = context.applicationContext
    private val preferences = app.getSharedPreferences("game_audio", Context.MODE_PRIVATE)
    var musicEnabled by mutableStateOf(preferences.getBoolean("music_enabled", true))
        private set
    private var player: MediaPlayer? = null
    private var track = 0
    private var active = false
    private val loaded = mutableSetOf<Int>()
    private val sounds = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val flip: Int
    private val match: Int

    init {
        sounds.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loaded.add(sampleId)
        }
        flip = sounds.load(app, R.raw.sfx_flip, 1)
        match = sounds.load(app, R.raw.sfx_match, 1)
    }

    fun selectTrack(resource: Int) {
        if (track == resource) return
        track = resource
        player?.release()
        player = null
        updatePlayback()
    }

    fun toggleMusic() {
        musicEnabled = !musicEnabled
        preferences.edit().putBoolean("music_enabled", musicEnabled).apply()
        updatePlayback()
    }

    fun setActive(value: Boolean) {
        active = value
        updatePlayback()
    }

    private fun updatePlayback() {
        if (active && musicEnabled && track != 0) {
            if (player == null) {
                player = MediaPlayer.create(app, track)?.apply {
                    isLooping = true
                    setVolume(0.28f, 0.28f)
                }
            }
            player?.start()
        } else {
            player?.let { if (it.isPlaying) it.pause() }
        }
    }

    fun playFlip() = play(flip)
    fun playMatch() = play(match)

    private fun play(id: Int) {
        if (active && id in loaded) sounds.play(id, 0.55f, 0.55f, 1, 0, 1f)
    }

    fun release() {
        player?.release()
        player = null
        sounds.release()
    }
}
