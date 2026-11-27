package com.example.a0112523013_fachrireyhan_p1.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/** Retrofit service untuk mengambil daftar user dan detail user berdasarkan ID. */
interface RemoteUserApiService {
    @GET("users")
    suspend fun getUsers(): List<RemoteUserDto>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): RemoteUserDto
}
