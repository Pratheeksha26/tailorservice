package com.example.tailorservice.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

object FirebaseUtils {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    // Collection references
    val usersCollection = firestore.collection("users")
    val tailorsCollection = firestore.collection("tailors")
    val appointmentsCollection = firestore.collection("appointments")

    suspend fun getCurrentUser(): com.example.tailorservice.models.User? {
        val userId = auth.currentUser?.uid ?: return null
        return try {
            val document = usersCollection.document(userId).get().await()
            document.toObject(com.example.tailorservice.models.User::class.java)
        } catch (e: Exception) {
            null
        }
    }
}