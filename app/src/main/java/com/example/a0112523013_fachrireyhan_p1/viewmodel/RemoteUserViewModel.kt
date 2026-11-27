package com.example.a0112523013_fachrireyhan_p1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0112523013_fachrireyhan_p1.data.remote.NetworkModule
import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserRepository
import com.example.a0112523013_fachrireyhan_p1.state.RemoteUserDetailUiState
import com.example.a0112523013_fachrireyhan_p1.state.RemoteUserListUiState
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** ViewModel untuk mengelola state daftar dan detail user dari REST API. */
class RemoteUserViewModel(
    private val repository: RemoteUserRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<RemoteUserListUiState>(RemoteUserListUiState.Loading)
    val listState: StateFlow<RemoteUserListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow<RemoteUserDetailUiState>(RemoteUserDetailUiState.Loading)
    val detailState: StateFlow<RemoteUserDetailUiState> = _detailState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _listState.value = RemoteUserListUiState.Loading
            _listState.value = try {
                val users = repository.getUsers()
                if (users.isEmpty()) RemoteUserListUiState.Empty
                else RemoteUserListUiState.Success(users)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RemoteUserListUiState.Error(formatErrorMessage(e))
            }
        }
    }

    fun loadUserDetail(userId: Int) {
        viewModelScope.launch {
            _detailState.value = RemoteUserDetailUiState.Loading
            _detailState.value = try {
                val user = repository.getUserById(userId)
                RemoteUserDetailUiState.Success(user)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RemoteUserDetailUiState.Error(formatErrorMessage(e))
            }
        }
    }

    private fun formatErrorMessage(e: Exception): String = when (e) {
        is IOException -> "Tidak ada koneksi internet atau server tidak terjangkau (${e.localizedMessage ?: "Network error"})."
        is HttpException -> "Gagal mengambil data dari server (HTTP ${e.code()})."
        else -> e.localizedMessage ?: "Terjadi kesalahan saat memuat data."
    }
}

class RemoteUserViewModelFactory(
    private val repository: RemoteUserRepository = RemoteUserRepository(NetworkModule.api)
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RemoteUserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RemoteUserViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
