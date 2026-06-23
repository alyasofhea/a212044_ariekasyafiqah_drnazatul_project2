package com.example.a212044_ariekasyafiqah_drnazatul_project2

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

data class CommunityPost(
    val userName: String = "",
    val activity: String = "",
    val minutes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

object FirestoreRepository {

    private val db = Firebase.firestore
    private val collection = db.collection("community_workouts")

    suspend fun postWorkout(post: CommunityPost): Boolean {
        return try {
            collection.add(post).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getCommunityPosts(): List<CommunityPost> {
        return try {
            val snapshot = collection
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()
            snapshot.documents.mapNotNull { it.toObject(CommunityPost::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}