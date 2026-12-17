package com.example.a0112523013_fachrireyhan_p1.state

import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserDto

/** State UI untuk daftar user dari REST API (Loading, Success, Empty, Error). */
sealed interface RemoteUserListUiState {
    data object Loading : RemoteUserListUiState
    data class Success(val users: List<RemoteUserDto>) : RemoteUserListUiState
    data object Empty : RemoteUserListUiState
    data class Error(val message: String) : RemoteUserListUiState

    /** Factory method: convert List<RemoteUserDto> ke UI State yang sesuai.
     *  Digunakan di reactive pipeline ViewModel (map operator). */
    companion object {
        fun from(users: List<RemoteUserDto>): RemoteUserListUiState =
            if (users.isEmpty()) Empty else Success(users)
    }
}

/** State UI untuk detail user berdasarkan ID dari REST API. */
sealed interface RemoteUserDetailUiState {
    data object Loading : RemoteUserDetailUiState
    data class Success(val user: RemoteUserDto) : RemoteUserDetailUiState
    data class Error(val message: String) : RemoteUserDetailUiState
}