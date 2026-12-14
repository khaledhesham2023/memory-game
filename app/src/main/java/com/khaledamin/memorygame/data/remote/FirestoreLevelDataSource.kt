package com.khaledamin.memorygame.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.khaledamin.memorygame.domain.model.Level
import kotlinx.coroutines.tasks.await

class FirestoreLevelDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getLevels(): List<Level> {
        val snapshot = firestore.collection("levels")
            .orderBy("number", Query.Direction.ASCENDING)
            .get()
            .await()

        return snapshot.documents.map { document ->
            Level(
                id = document.id,
                number = document.getLong("number")?.toInt() ?: error("Missing or invalid number in ${document.id}"),
                environmentId = document.getString("environmentId")
            )
        }
    }
}