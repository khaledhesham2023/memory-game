package com.khaledamin.memorygame.app

import com.khaledamin.memorygame.data.local.PendingResultStore
import com.khaledamin.memorygame.domain.repository.PendingResultRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PendingResultModule {

    @Binds
    abstract fun bindPendingResultRepository(
        store: PendingResultStore
    ): PendingResultRepository
}