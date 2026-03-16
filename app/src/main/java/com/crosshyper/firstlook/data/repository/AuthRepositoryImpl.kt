package com.crosshyper.firstlook.data.repository

import com.crosshyper.firstlook.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {
    
    override suspend fun register(name: String, email: String, password: String): Result<Unit> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                val userData = hashMapOf(
                    "uid" to user.uid,
                    "name" to name,
                    "email" to email,
                    "credits" to 10,
                    "balance" to 0.0,
                    "isPro" to false
                )
                firestore.collection("users").document(user.uid).set(userData).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Registration failed: User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user
            if (user != null) {
                // Check if user exists in Firestore, if not create
                val doc = firestore.collection("users").document(user.uid).get().await()
                if (!doc.exists()) {
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "name" to (user.displayName ?: "New User"),
                        "email" to (user.email ?: ""),
                        "profileImageUrl" to (user.photoUrl?.toString() ?: ""),
                        "credits" to 10,
                        "balance" to 0.0,
                        "isPro" to false
                    )
                    firestore.collection("users").document(user.uid).set(userData).await()
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Google Sign-In failed: User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
