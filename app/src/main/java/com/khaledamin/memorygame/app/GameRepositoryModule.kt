package com.khaledamin.memorygame.app

import com.khaledamin.memorygame.data.repository.FirebaseGameRepository
import com.khaledamin.memorygame.domain.repository.GameRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class GameRepositoryModule {
@Provides
@Singleton
fun provideGameRepository(): GameRepository = FirebaseGameRepository()
}