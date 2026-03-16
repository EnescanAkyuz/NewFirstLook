package com.crosshyper.firstlook.data.history

import com.crosshyper.firstlook.domain.model.AnalysisMode
import com.crosshyper.firstlook.domain.model.SavedAnalysis
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirestoreAnalysesRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AnalysesRepository {

    private val collection = firestore.collection(COLLECTION_NAME)

    override suspend fun saveAnalysis(imageUri: String, mode: AnalysisMode, resultText: String): String {
        val user = auth.currentUser ?: error("User must be logged in")
        if (user.isAnonymous) error("Guest users cannot save results")

        val payload = hashMapOf(
            "userId" to user.uid,
            "imageUri" to imageUri,
            "mode" to mode.name,
            "resultText" to resultText,
            "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        val docRef = collection.add(payload).await()
        return docRef.id
    }

    override suspend fun getUserHistory(modeFilter: AnalysisMode?): List<SavedAnalysis> {
        val user = auth.currentUser ?: error("User not logged in")

        var q: Query = collection
            .whereEqualTo("userId", user.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)

        if (modeFilter != null) {
            q = q.whereEqualTo("mode", modeFilter.name)
        }

        val snap = q.get().await()
        return snap.documents.mapNotNull { doc ->
            doc.toSavedAnalysisOrNull()
        }
    }

    override suspend fun getAnalysisById(id: String): SavedAnalysis? {
        val doc = collection.document(id).get().await()
        if (!doc.exists()) return null

        // Güvenlik: kullanıcı sadece kendi analizini görsün
        val user = auth.currentUser ?: error("User not logged in")
        val ownerId = doc.getString("userId") ?: return null
        if (ownerId != user.uid) return null

        return doc.toSavedAnalysisOrNull()
    }

    override suspend fun deleteAnalysis(id: String) {
        val user = auth.currentUser ?: error("User not logged in")
        val doc = collection.document(id).get().await()
        if (!doc.exists()) return

        val ownerId = doc.getString("userId") ?: return
        if (ownerId != user.uid) error("Not allowed")

        collection.document(id).delete().await()
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toSavedAnalysisOrNull(): SavedAnalysis? {
        val userId = getString("userId") ?: return null
        val imageUri = getString("imageUri") ?: return null
        val modeRaw = getString("mode") ?: return null
        val resultText = getString("resultText") ?: ""
        val ts = getTimestamp("timestamp")

        val mode = runCatching { AnalysisMode.valueOf(modeRaw) }.getOrNull() ?: return null

        return SavedAnalysis(
            id = id,
            userId = userId,
            imageUri = imageUri,
            mode = mode,
            resultText = resultText,
            createdAt = ts?.toDate()
        )
    }

    private companion object {
        private const val COLLECTION_NAME = "analyses"
    }
}
