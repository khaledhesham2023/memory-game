package com.khaledamin.memorygame.data.repository

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.khaledamin.memorygame.BuildConfig
import com.khaledamin.memorygame.domain.model.GlobalLeaderboardEntry
import com.khaledamin.memorygame.domain.repository.GlobalLeaderboardRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreGlobalLeaderboardRepository @Inject constructor(
    @ApplicationContext context: Context
) : GlobalLeaderboardRepository {

    private val firestore = if (BuildConfig.DEBUG){
        val options = FirebaseOptions.Builder()
            .setProjectId("demo-memory-game")
            .setApplicationId("1:1234567890:android:abcdef123456")
            .setApiKey("demo-api-key")
            .build()

        val app = FirebaseApp.getApps(context)
            .firstOrNull { it.name == "leaderboard-demo" }
            ?: FirebaseApp.initializeApp(context, options, "leaderboard-demo")

        FirebaseFirestore.getInstance(app).apply {
            useEmulator("10.0.2.2", 8080)
        }
    } else{
        FirebaseFirestore.getInstance()
    }

    override suspend fun getTopPlayers(): List<GlobalLeaderboardEntry> {
        val snapshot = firestore.collection("globalLeaderboard")
            .orderBy("totalStars", Query.Direction.DESCENDING)
            .orderBy("completedLevels", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            val publicId = document.getString("publicId") ?: return@mapNotNull null
            val stars = document.getLong("totalStars") ?: return@mapNotNull null
            val levels = document.getLong("completedLevels") ?: return@mapNotNull null

            if (stars !in 0L..720L || levels !in 0L..240L) {
                return@mapNotNull null
            }

            GlobalLeaderboardEntry(
                publicId = publicId,
                totalStars = stars.toInt(),
                completedLevels = levels.toInt()
            )
        }
    }
}