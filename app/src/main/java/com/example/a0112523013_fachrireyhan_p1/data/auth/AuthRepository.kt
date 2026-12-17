package com.example.a0112523013_fachrireyhan_p1.data.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/** AuthRepository: boundary session/authentication.
 *  - Mengelola token/refresh token di EncryptedSharedPreferences (aman)
 *  - Menyediakan suspend functions: signIn, signOut, refreshToken, checkSession
 *  - Menyediakan StateFlow<AuthState> untuk observe auth changes
 *  - Simulasi provider (fake) tanpa dependency eksternal */
class AuthRepository @Suppress("UNUSED_PARAMETER") constructor(
    private val context: Context
) {

    private val prefs = EncryptedSharedPreferences.create(
        "auth_session",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gson = Gson()

    companion object {
        // Keys untuk storage (encrypted)
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
        private const val KEY_USER_DATA = "user_data"
    }

    /** Current auth state sebagai StateFlow (read-only untuk observer) */
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /** Inisialisasi: cek session tersimpan saat app cold start */
    suspend fun initialize() = withContext(Dispatchers.IO) {
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null)
        val expiry = prefs.getLong(KEY_TOKEN_EXPIRY, 0)
        val userJson = prefs.getString(KEY_USER_DATA, null)

        if (accessToken != null && expiry > System.currentTimeMillis() && userJson != null) {
            val user = gson.fromJson(userJson, AuthUser::class.java)
            _authState.update { AuthState.SignedIn(user) }
        } else {
            _authState.update { AuthState.SignedOut }
        }
    }

    /** Simulasi sign-in dengan email/password (fake provider).
     *  Return AuthState.SignedIn atau AuthState.Error */
    suspend fun signIn(email: String, password: String): AuthState = withContext(Dispatchers.IO) {
        // Simulasi network delay
        kotlinx.coroutines.delay(800)

        // Validasi sederhana (fake provider)
        if (email.isBlank() || password.isBlank()) {
            return@withContext AuthState.Error("Email dan password wajib diisi")
        }
        if (!email.contains("@")) {
            return@withContext AuthState.Error("Format email tidak valid")
        }
        if (password.length < 6) {
            return@withContext AuthState.Error("Password minimal 6 karakter")
        }

        // Simulasi token response
        val accessToken = "fake_access_token_${System.currentTimeMillis()}"
        val refreshToken = "fake_refresh_token_${System.currentTimeMillis()}"
        val expiry = System.currentTimeMillis() + 3600_000 // 1 jam
        val user = AuthUser(id = "u_${email.hashCode()}", name = email.substringBefore("@"), email = email)

        // Simpan ke encrypted storage
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_TOKEN_EXPIRY, expiry)
            .putString(KEY_USER_DATA, gson.toJson(user))
            .apply()

        _authState.update { AuthState.SignedIn(user) }
        AuthState.SignedIn(user)
    }

    /** Sign out: hapus semua session data */
    suspend fun signOut() = withContext(Dispatchers.IO) {
        prefs.edit().clear().apply()
        _authState.update { AuthState.SignedOut }
    }

    /** Simulasi refresh token (untuk handle 401/expired).
     *  Return true jika berhasil, false jika gagal (perlu login ulang) */
    suspend fun refreshToken(): Boolean = withContext(Dispatchers.IO) {
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null)
        val expiry = prefs.getLong(KEY_TOKEN_EXPIRY, 0)

        if (refreshToken == null || expiry <= System.currentTimeMillis()) {
            // Refresh token expired atau tidak ada
            signOut()
            return@withContext false
        }

        // Simulasi refresh success - extend expiry
        val newAccessToken = "fake_access_token_${System.currentTimeMillis()}"
        val newExpiry = System.currentTimeMillis() + 3600_000

        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, newAccessToken)
            .putLong(KEY_TOKEN_EXPIRY, newExpiry)
            .apply()

        true
    }

    /** Cek apakah session masih valid (untuk interceptor/API calls) */
    suspend fun isSessionValid(): Boolean = withContext(Dispatchers.IO) {
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null)
        val expiry = prefs.getLong(KEY_TOKEN_EXPIRY, 0)
        accessToken != null && expiry > System.currentTimeMillis()
    }

    /** Get current access token (untuk Authorization header) - TIDAK untuk logging/UI */
    suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    /** Simulasi expired session (untuk testing) */
    suspend fun simulateExpiredSession() = withContext(Dispatchers.IO) {
        prefs.edit()
            .putLong(KEY_TOKEN_EXPIRY, System.currentTimeMillis() - 1000)
            .apply()
        _authState.update { AuthState.SignedOut }
    }
}