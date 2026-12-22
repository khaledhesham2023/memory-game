package com.khaledamin.memorygame.data.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.khaledamin.memorygame.domain.analytics.GameEvents
import com.khaledamin.memorygame.domain.model.Level
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class GameAnalytics @Inject constructor(
    @ApplicationContext context: Context
): GameEvents {
    private val analytics = FirebaseAnalytics.getInstance(context)

    override fun levelStarted(level: Level) {
        val params = Bundle().apply {
            putString(FirebaseAnalytics.Param.LEVEL_NAME, level.id)
        }
        analytics.logEvent(FirebaseAnalytics.Event.LEVEL_START, params)
    }

    override fun levelCompleted(level: Level, stars: Int) {
        val params = Bundle().apply {
            putString(FirebaseAnalytics.Param.LEVEL_NAME, level.id)
            putInt("stars", stars)
        }
        analytics.logEvent(FirebaseAnalytics.Event.LEVEL_END, params)
    }
}