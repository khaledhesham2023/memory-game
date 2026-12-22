package com.khaledamin.memorygame.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.khaledamin.memorygame.domain.model.LevelResult
import kotlinx.coroutines.tasks.await

class FirestoreResultDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val authDataSource: FirebaseAuthDataSource = FirebaseAuthDataSource()
) {
    suspend fun saveResult(result: LevelResult){
        val playerId = authDataSource.getOrCreatePlayerId()
        require(result.playerId == playerId){
            "Result player ID does not match the signed-in player"
        }

        val resultFields = mapOf(
            "playerId" to result.playerId,
            "levelId" to result.levelId,
            "completedAtEpochMillis" to result.completedAtEpochMillis,
            "turns" to result.turns,
            "elapsedSeconds" to result.elapsedSeconds,
            "stars" to result.stars
        )

        val resultId = "${result.levelId}_${result.completedAtEpochMillis}"

        firestore.collection("players")
            .document(playerId)
            .collection("results")
            .document(resultId)
            .set(resultFields)
            .await()

    }
    suspend fun getCompletedLevelStars(): Map<String, Int>{
        val playerId = authDataSource.getOrCreatePlayerId()
        val snapshot = firestore.collection("players")
            .document(playerId)
            .collection("results")
            .get()
            .await()
        val starsByLevel = snapshot.documents.mapNotNull { document ->
            val levelId = document.getString("levelId")
            val stars = document.getLong("stars")?.toInt()

            if (levelId != null && stars != null) levelId to stars else null
        }

        return starsByLevel.groupBy(keySelector = { it.first }, valueTransform = { it.second})
            .mapValues { (_,stars) -> stars.maxOrNull() ?: 0}
    }
    suspend fun getPlayerId(): String {
       return authDataSource.getOrCreatePlayerId()
    }
}