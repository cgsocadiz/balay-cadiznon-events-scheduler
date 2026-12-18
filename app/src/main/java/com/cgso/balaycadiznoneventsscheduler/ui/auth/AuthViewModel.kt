package com.cgso.balaycadiznoneventsscheduler.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.data.repository.AuthRepository
import com.cgso.balaycadiznoneventsscheduler.data.repository.AuthSessionState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val sessionState: AuthSessionState = AuthSessionState.Loading,
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val officeMembers: List<OfficeMember> = emptyList()
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var membersJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.observeSession().collect { session ->
                _uiState.update { state ->
                    state.copy(
                        sessionState = session,
                        isSubmitting = if (session is AuthSessionState.Authenticated ||
                            session is AuthSessionState.UnauthorizedMember
                        ) false else state.isSubmitting
                    )
                }

                if (session is AuthSessionState.Authenticated && session.member.isAdmin) {
                    startObservingOfficeMembers()
                } else {
                    membersJob?.cancel()
                    membersJob = null
                    _uiState.update { it.copy(officeMembers = emptyList()) }
                }
            }
        }
    }

    private fun startObservingOfficeMembers() {
        if (membersJob != null) return
        membersJob = viewModelScope.launch {
            authRepository.observeOfficeMembers().collect { members ->
                _uiState.update { it.copy(officeMembers = members) }
            }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun signIn() {
        val current = _uiState.value
        val email = current.email.trim()
        val password = current.password

        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Enter a valid CGSO office email address.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = authRepository.signIn(email, password)
            result.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "Unable to sign in."
                    )
                }
            }
        }
    }

    fun signInWithGoogleIdToken(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = authRepository.signInWithGoogleIdToken(idToken)
            result.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "Google Sign-In failed."
                    )
                }
            }
        }
    }

    fun onGoogleSignInError(message: String) {
        _uiState.update { it.copy(isSubmitting = false, errorMessage = message) }
    }

    fun signOut() {
        membersJob?.cancel()
        membersJob = null
        authRepository.signOut()
        _uiState.update {
            it.copy(
                password = "",
                errorMessage = null,
                isSubmitting = false,
                officeMembers = emptyList()
            )
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
