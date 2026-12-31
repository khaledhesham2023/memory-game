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
    private var desertTransition: Int = 0
    private var candyTransition: Int = 0
    private var oceanTransition: Int = 0
    private var spaceTransition: Int = 0
    private var volcanoTransition: Int = 0
    private var forestTransition: Int = 0
    private var urbanTransition: Int = 0
    private var snowTransition: Int = 0
    private var swampTransition: Int = 0
    private var dreamsTransition: Int = 0
    private var mountainsTransition: Int = 0
    private var skyTransition: Int = 0
    private var dataTransition: Int = 0
    private var darknessTransition: Int = 0

    init {
        desertTransition = sounds.load(app, R.raw.sound_desert_transition, 1)
        candyTransition = sounds.load(app, R.raw.sound_candy_transition, 1)
        oceanTransition = sounds.load(app, R.raw.sound_ocean_transition, 1)
        spaceTransition = sounds.load(app, R.raw.sound_space_transition, 1)
        volcanoTransition = sounds.load(app, R.raw.sound_volcano_transition, 1)
        forestTransition = sounds.load(app, R.raw.sound_forest_transition, 1)
        urbanTransition = sounds.load(app, R.raw.sound_urban_transition, 1)
        snowTransition = sounds.load(app, R.raw.sound_snow_transition, 1)
        swampTransition = sounds.load(app, R.raw.sound_swamp_transition, 1)
        dreamsTransition = sounds.load(app, R.raw.sound_dreams_transtion, 1)
        mountainsTransition = sounds.load(app, R.raw.sound_mountains_transtion, 1)
        skyTransition = sounds.load(app, R.raw.sound_sky_transition, 1)
        dataTransition = sounds.load(app, R.raw.sound_data_transition, 1)
        darknessTransition = sounds.load(app, R.raw.sound_darkness_transition, 1)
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

    fun playDesertTransition() = play(desertTransition)
    fun playCandyTransition() = play(candyTransition)
    fun playOceanTransition() = play(oceanTransition)
    fun playSpaceTransition() = play(spaceTransition)
    fun playVolcanoTransition() = play(volcanoTransition)
    fun playForestTransition() = play(forestTransition)
    fun playUrbanTransition() = play(urbanTransition)
    fun playSnowTransition() = play(snowTransition)
    fun playSwampTransition() = play(swampTransition)
    fun playDreamsTransition() = play(dreamsTransition)
    fun playMountainsTransition() = play(mountainsTransition)
    fun playSkyTransition() = play(skyTransition)
    fun playDataTransition() = play(dataTransition)
    fun playDarknessTransition() = play(darknessTransition)

    private fun play(id: Int) {
        if (active && id in loaded) sounds.play(id, 0.55f, 0.55f, 1, 0, 1f)
    }

    fun release() {
        player?.release()
        player = null
        sounds.release()
    }
}
