package com.example.a0112523013_fachrireyhan_p1.data.remote

/** Repository sebagai entry point data layer untuk remote user API. */
class RemoteUserRepository(
    private val api: RemoteUserApiService
) {
    suspend fun getUsers(): List<RemoteUserDto> = api.getUsers()

    suspend fun getUserById(id: Int): RemoteUserDto = api.getUserById(id)
}
