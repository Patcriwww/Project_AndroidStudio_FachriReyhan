package com.example.a0112523013_fachrireyhan_p1.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

/** Singleton Retrofit client untuk akses REST API JSONPlaceholder. */
object NetworkModule {
    val api: RemoteUserApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RemoteUserApiService::class.java)
    }
}
