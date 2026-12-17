package com.example.a0112523013_fachrireyhan_p1.data.auth

/** AuthState merepresentasikan state autentikasi aplikasi.
 *  Minimal 4 state: Loading, SignedOut, SignedIn, Error.
 *  SignedIn membawa data user (tanpa token/secret). */
sealed interface AuthState {
    /** Inisialisasi / memeriksa session tersimpan */
    data object Loading : AuthState

    /** Belum login / session expired / logout */
    data object SignedOut : AuthState

    /** Login berhasil, user terautentikasi.
     *  Hanya data non-sensitif (id, name, email). Token TIDAK disimpan di sini. */
    data class SignedIn(
        val user: AuthUser
    ) : AuthState

    /** Error autentikasi (network, invalid credential, dll) */
    data class Error(
        val message: String
    ) : AuthState
}

/** Data user non-sensitif untuk UI. Token/secret TIDAK termasuk. */
data class AuthUser(
    val id: String,
    val name: String,
    val email: String
)