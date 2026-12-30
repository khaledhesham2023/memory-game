package com.khaledamin.memorygame.app

import com.khaledamin.memorygame.data.repository.FirestoreGlobalLeaderboardRepository
import com.khaledamin.memorygame.domain.repository.GlobalLeaderboardRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LeaderboardModule {

    @Binds
    abstract fun bindGlobalLeaderboardRepository(
        implementation: FirestoreGlobalLeaderboardRepository
    ): GlobalLeaderboardRepository

}