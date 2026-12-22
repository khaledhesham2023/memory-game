package com.khaledamin.memorygame.data.local

import android.content.Context
import com.khaledamin.memorygame.domain.model.Level
import com.khaledamin.memorygame.domain.model.LevelResult
import com.khaledamin.memorygame.domain.model.PendingLevelResult
import com.khaledamin.memorygame.domain.repository.PendingResultRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PendingResultStore @Inject constructor(
    @ApplicationContext context: Context
): PendingResultRepository {
    private val prefs = context.getSharedPreferences(
        "pending_results",
        Context.MODE_PRIVATE
    )

    private fun key(result: PendingLevelResult): String =
        "${result.levelId}_${result.completedAtEpochMillis}"

    override suspend fun save(result: PendingLevelResult) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("levelId", result.levelId)
            put("completedAtEpochMillis", result.completedAtEpochMillis)
            put("turns", result.turns)
            put("elapsedSeconds", result.elapsedSeconds)
            put("stars", result.stars)
        }

        check(prefs.edit().putString(key(result),json.toString()).commit())
    }

    override suspend fun getAll(): List<PendingLevelResult> = withContext(Dispatchers.IO){
        prefs.all.values.map { value ->
            val json = JSONObject(value as String)

            PendingLevelResult(
                levelId = json.getString("levelId"),
                completedAtEpochMillis = json.getLong("completedAtEpochMillis"),
                turns = json.getInt("turns"),
                elapsedSeconds = json.getInt("elapsedSeconds"),
                stars = json.getInt("stars")
            )
        }
    }

    override suspend fun remove(result: PendingLevelResult) = withContext(Dispatchers.IO){
        check(prefs.edit().remove(key(result)).commit())
    }
}
