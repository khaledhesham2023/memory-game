package com.khaledamin.memorygame.data.local

import android.content.Context
import com.khaledamin.memorygame.domain.model.PendingLevelResult
import com.khaledamin.memorygame.domain.repository.PendingResultRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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

    private val _changes = MutableStateFlow(0L)
    val changes = _changes.asStateFlow()

    override suspend fun save(result: PendingLevelResult) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("levelId", result.levelId)
            put("completedAtEpochMillis", result.completedAtEpochMillis)
            put("turns", result.turns)
            put("elapsedSeconds", result.elapsedSeconds)
            put("stars", result.stars)
        }

        check(prefs.edit().putString(key(result),json.toString()).commit())
        _changes.update { it + 1 }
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
        _changes.update { it + 1 }
    }
}
