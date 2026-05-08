package com.example.agrismart.data

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ---------------- UI STATE ----------------
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

// ---------------- NAV EVENTS ----------------
sealed class AuthNavEvent {
    data object NavigateToDashboard : AuthNavEvent()
    data object NavigateToLogin : AuthNavEvent()
    data object Idle : AuthNavEvent()
}

// ---------------- USER MODEL ----------------
data class User(
    val uid: String = "",
    val email: String = ""
)

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _navEvent = MutableStateFlow<AuthNavEvent>(AuthNavEvent.Idle)
    val navEvent: StateFlow<AuthNavEvent> = _navEvent.asStateFlow()

    // ---------------- LOGIN ----------------
    fun login(email: String, password: String) {

        _authState.value = AuthUiState(isLoading = true)

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    _authState.value = AuthUiState(isLoading = false)
                    _navEvent.value = AuthNavEvent.NavigateToDashboard
                } else {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = task.exception?.message ?: "Login failed"
                    )
                }
            }
    }

    // ---------------- REGISTER ----------------
    fun register(email: String, password: String) {

        _authState.value = AuthUiState(isLoading = true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val uid = auth.currentUser?.uid ?: ""

                    val user = User(uid = uid, email = email)

                    database.child("users").child(uid).setValue(user)
                        .addOnSuccessListener {
                            _authState.value = AuthUiState(isLoading = false)
                            _navEvent.value = AuthNavEvent.NavigateToLogin
                        }
                        .addOnFailureListener { e ->
                            _authState.value = AuthUiState(
                                isLoading = false,
                                errorMessage = e.message
                            )
                        }

                } else {
                    _authState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = task.exception?.message ?: "Registration failed"
                    )
                }
            }
    }

    // ---------------- RESET EVENT ----------------
    fun resetNavEvent() {
        _navEvent.value = AuthNavEvent.Idle
    }

    fun resetState() {
        _authState.value = AuthUiState()
    }
}
