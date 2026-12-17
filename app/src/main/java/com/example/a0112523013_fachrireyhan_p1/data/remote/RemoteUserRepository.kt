package com.example.a0112523013_fachrireyhan_p1.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.HttpException

/** Repository sebagai entry point data layer untuk remote user API. */
class RemoteUserRepository(
    private val api: RemoteUserApiService
) {

    // 1️⃣ Suspend function (existing) - untuk manual refresh / detail
    suspend fun getUsers(): List<RemoteUserDto> = api.getUsers()

    suspend fun getUserById(id: Int): RemoteUserDto = api.getUserById(id)

    // 2️⃣ Flow untuk reactive pipeline (requirement Pertemuan 9)
    // Mengembalikan Flow cold yang setiap kali dikoleksi akan fetch ke network
    // catch operator menangani error network tanpa crash
    fun getUsersFlow(): Flow<List<RemoteUserDto>> = flow {
        // emit akan mengirim data ke downstream collector
        emit(api.getUsers())
    }
        .flowOn(Dispatchers.IO)           // pindah ke IO thread untuk network call
        .catch { e ->                     // operator Flow: catch - handle error tanpa crash
            // Log error jika perlu, emit empty list agar UI bisa handle Empty state
            emit(emptyList())
        }
}