package com.khaledamin.memorygame.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun getOrCreatePlayerId(): String {
        auth.currentUser?.let { return it.uid }

        return auth.signInAnonymously()
            .await()
            .user
            ?.uid ?: error("Anonymous sign-in completed without a user")
    }
}