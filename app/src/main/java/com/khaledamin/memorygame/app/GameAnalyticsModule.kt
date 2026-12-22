package com.khaledamin.memorygame.app

import com.khaledamin.memorygame.data.analytics.GameAnalytics
import com.khaledamin.memorygame.domain.analytics.GameEvents
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GameAnalyticsModule {

    @Binds
    abstract fun bindGameEvents(analytics: GameAnalytics): GameEvents
}