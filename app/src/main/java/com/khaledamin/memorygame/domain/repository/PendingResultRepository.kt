package com.khaledamin.memorygame.domain.repository

import com.khaledamin.memorygame.domain.model.PendingLevelResult

interface PendingResultRepository {
    suspend fun save(result: PendingLevelResult)
    suspend fun getAll(): List<PendingLevelResult>
    suspend fun remove(result: PendingLevelResult)
}