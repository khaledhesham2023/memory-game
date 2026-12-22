package com.khaledamin.memorygame.data.repository

import com.khaledamin.memorygame.data.local.BundledLevelDataSource
import com.khaledamin.memorygame.data.remote.FirestoreLevelDataSource
import com.khaledamin.memorygame.data.remote.FirestoreResultDataSource
import com.khaledamin.memorygame.domain.model.LevelLoadResult
import com.khaledamin.memorygame.domain.model.LevelResult
import com.khaledamin.memorygame.domain.repository.GameRepository
import kotlinx.coroutines.CancellationException

class FirebaseGameRepository(
    private val levelDataSource: FirestoreLevelDataSource = FirestoreLevelDataSource(),
    private val resultDataSource: FirestoreResultDataSource = FirestoreResultDataSource(),
    private val bundledLevelDataSource: BundledLevelDataSource = BundledLevelDataSource()
) : GameRepository {
    override suspend fun getLevels(): LevelLoadResult {
        return try {
            val remoteLevels = levelDataSource.getLevels()
            if (remoteLevels.isNotEmpty()) {
                LevelLoadResult(levels = remoteLevels, isUsingBundleFallback = false)
            } else {
                LevelLoadResult(
                    levels = bundledLevelDataSource.getLevels(),
                    isUsingBundleFallback = true,
                    message = "No online levels found. Showing bundled levels."
                )
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception){
            LevelLoadResult(
                levels = bundledLevelDataSource.getLevels(),
                isUsingBundleFallback = true,
                message = "Couldn't load online levels. Showing bundled levels."
            )
        }
    }

    override suspend fun saveResult(result: LevelResult) {
        resultDataSource.saveResult(result)
    }

    override suspend fun getCompletedLevelStars(): Map<String, Int> =  resultDataSource.getCompletedLevelStars()
    override suspend fun getPlayerId(): String {
        return resultDataSource.getPlayerId()
    }


}