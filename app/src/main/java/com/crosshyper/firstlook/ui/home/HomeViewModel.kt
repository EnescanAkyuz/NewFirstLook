package com.crosshyper.firstlook.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crosshyper.firstlook.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel() {
    
    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()
    
    var selectedMode by mutableStateOf("Partner")
        private set

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        refreshUser()
    }

    init {
        auth.addAuthStateListener(authStateListener)
        refreshUser()
    }

    fun refreshUser() {
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            viewModelScope.launch {
                try {
                    val document = firestore.collection("users").document(firebaseUser.uid).get().await()
                    if (document.exists()) {
                        val name = document.getString("name") ?: firebaseUser.displayName ?: "User"
                        val email = document.getString("email") ?: firebaseUser.email ?: ""
                        val profileImageUrl = document.getString("profileImageUrl") 
                            ?: firebaseUser.photoUrl?.toString() 
                            ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuBUkYXpSkNV4HE4QGg0siSnkjq_aaIUi7usJXdcSpLTJlSELlYNja5dTcBKvUn1SkUrhUyeu0ibNRiFgG2GSsewp8nvekv5d49EODhyDEMoPknZFRHp3INH8pUh1m4cFUFd5taNSkfZ6rv9U38B0Ms7v4R51SbCOxbpotZUSAH387dqF3HBDGCori85zGBx2iNbgphRM3Ltm5P_qgiizQ-wcF5Ug04RY3RpW-NOnjd0CggyvSj2-4xzW1cOKbbu8nYF-qLV_x-YCWKL"
                        val credits = document.getLong("credits")?.toInt() ?: 0
                        val balance = document.getDouble("balance") ?: 0.0
                        val isPro = document.getBoolean("isPro") ?: false
                        
                        _userState.value = User(name, email, profileImageUrl, credits, balance, isPro)
                    } else {
                        // Create initial doc if it doesn't exist but user is logged in
                        val newUser = User(
                            firebaseUser.displayName ?: "User",
                            firebaseUser.email ?: "",
                            firebaseUser.photoUrl?.toString() ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuBUkYXpSkNV4HE4QGg0siSnkjq_aaIUi7usJXdcSpLTJlSELlYNja5dTcBKvUn1SkUrhUyeu0ibNRiFgG2GSsewp8nvekv5d49EODhyDEMoPknZFRHp3INH8pUh1m4cFUFd5taNSkfZ6rv9U38B0Ms7v4R51SbCOxbpotZUSAH387dqF3HBDGCori85zGBx2iNbgphRM3Ltm5P_qgiizQ-wcF5Ug04RY3RpW-NOnjd0CggyvSj2-4xzW1cOKbbu8nYF-qLV_x-YCWKL",
                            10, 0.0, false
                        )
                        _userState.value = newUser
                        
                        // Async save to firestore
                        val userData = hashMapOf(
                            "uid" to firebaseUser.uid,
                            "name" to newUser.name,
                            "email" to newUser.email,
                            "credits" to newUser.credits,
                            "balance" to newUser.balance,
                            "isPro" to newUser.isPro
                        )
                        firestore.collection("users").document(firebaseUser.uid).set(userData)
                    }
                } catch (e: Exception) {
                    _userState.value = User(
                        firebaseUser.displayName ?: "User",
                        firebaseUser.email ?: "",
                        firebaseUser.photoUrl?.toString() ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuBUkYXpSkNV4HE4QGg0siSnkjq_aaIUi7usJXdcSpLTJlSELlYNja5dTcBKvUn1SkUrhUyeu0ibNRiFgG2GSsewp8nvekv5d49EODhyDEMoPknZFRHp3INH8pUh1m4cFUFd5taNSkfZ6rv9U38B0Ms7v4R51SbCOxbpotZUSAH387dqF3HBDGCori85zGBx2iNbgphRM3Ltm5P_qgiizQ-wcF5Ug04RY3RpW-NOnjd0CggyvSj2-4xzW1cOKbbu8nYF-qLV_x-YCWKL",
                        0, 0.0, false
                    )
                }
            }
        } else {
            _userState.value = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }

    fun onModeSelected(mode: String) {
        selectedMode = mode
    }
}
