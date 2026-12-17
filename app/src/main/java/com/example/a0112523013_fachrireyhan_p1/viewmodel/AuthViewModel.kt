package com.example.a0112523013_fachrireyhan_p1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0112523013_fachrireyhan_p1.data.auth.AuthRepository
import com.example.a0112523013_fachrireyhan_p1.data.auth.AuthState
import com.example.a0112523013_fachrireyhan_p1.data.auth.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** AuthViewModel: mengekspos StateFlow<AuthState> read-only.
 *  Mengelola sign-in, sign-out, session initialization, dan token refresh. */
class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    /** AuthState read-only dari repository */
    val authState: StateFlow<AuthState> = repository.authState

    /** Initialize session saat ViewModel dibuat (cold start) */
    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    /** Sign in dengan email/password */
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            val result = repository.signIn(email, password)
            // Result sudah di-handle di repository (update authState)
            // Bisa tambah logging di sini jika perlu (tanpa token)
        }
    }

    /** Sign out */
    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    /** Coba refresh token (dipanggil saat API return 401) */
    suspend fun tryRefreshToken(): Boolean {
        return repository.refreshToken()
    }

    /** Cek session valid untuk API calls */
    suspend fun isSessionValid(): Boolean {
        return repository.isSessionValid()
    }

    /** Get access token untuk Authorization header (TIDAK untuk UI/logging) */
    suspend fun getAccessToken(): String? {
        return repository.getAccessToken()
    }

    /** Simulasi expired session (untuk testing) */
    fun simulateExpiredSession() {
        viewModelScope.launch {
            repository.simulateExpiredSession()
        }
    }
}

/** Factory untuk dependency injection */
class AuthViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}