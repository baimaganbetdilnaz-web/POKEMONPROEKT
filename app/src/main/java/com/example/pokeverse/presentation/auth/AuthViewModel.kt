package com.example.pokeverse.presentation.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeverse.data.local.PokeDatabase
import com.example.pokeverse.data.repository.AuthRepository
import com.example.pokeverse.data.repository.UserPreferencesRepository
import com.example.pokeverse.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val sessionReady: Boolean = false,
    val isGuest: Boolean = false,
    val userEmail: String? = null,
    val userName: String = "Жаттықтырушы",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val userPrefs = UserPreferencesRepository(app)
    private val authRepo = AuthRepository(PokeDatabase.get(app).pokemonDao(), userPrefs)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                userPrefs.isLoggedIn,
                userPrefs.userName,
                userPrefs.userEmail,
                userPrefs.isGuest
            ) { loggedIn, name, email, guest ->
                AuthUiState(
                    isLoggedIn = loggedIn,
                    sessionReady = true,
                    isGuest = guest,
                    userEmail = email?.takeIf { it.isNotBlank() },
                    userName = name
                )
            }.collect { session ->
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = session.isLoggedIn,
                    sessionReady = true,
                    isGuest = session.isGuest,
                    userEmail = session.userEmail,
                    userName = session.userName
                )
            }
        }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit) = viewModelScope.launch {
        val emailErr = ValidationUtils.validateEmail(email)
        val passErr = ValidationUtils.validatePassword(pass)
        if (emailErr != null || passErr != null) {
            _uiState.value = _uiState.value.copy(errorMessage = emailErr ?: passErr)
            return@launch
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        authRepo.login(email, pass)
            .onSuccess { user ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    userEmail = user.email,
                    userName = user.name
                )
                onSuccess()
            }
            .onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Кіру қатесі орын алды."
                )
            }
    }

    fun register(name: String, email: String, pass: String, repeatPass: String, onSuccess: () -> Unit) = viewModelScope.launch {
        val nameErr = ValidationUtils.validateName(name)
        val emailErr = ValidationUtils.validateEmail(email)
        val passErr = ValidationUtils.validatePassword(pass)
        val matchErr = ValidationUtils.validatePasswordsMatch(pass, repeatPass)

        val firstErr = nameErr ?: emailErr ?: passErr ?: matchErr
        if (firstErr != null) {
            _uiState.value = _uiState.value.copy(errorMessage = firstErr)
            return@launch
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        authRepo.register(name, email, pass)
            .onSuccess { user ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    userEmail = user.email,
                    userName = user.name,
                    successMessage = "Тіркелу сәтті аяқталды!"
                )
                onSuccess()
            }
            .onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Тіркелу кезінде қате орын алды."
                )
            }
    }

    fun loginAsGuest(onSuccess: () -> Unit) = viewModelScope.launch {
        authRepo.loginAsGuest()
        _uiState.value = _uiState.value.copy(isLoggedIn = true, isGuest = true, userName = "Қонақ Жаттықтырушы")
        onSuccess()
    }

    fun logout() = viewModelScope.launch {
        authRepo.logout()
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
