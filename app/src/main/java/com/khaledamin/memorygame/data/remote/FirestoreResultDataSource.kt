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

        firestore.collection("players")
            .document(playerId)
            .collection("results")
            .add(resultFields)
            .await()

    }
}