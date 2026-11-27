package com.example.a0112523013_fachrireyhan_p1

import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserApiService
import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserDto
import com.example.a0112523013_fachrireyhan_p1.data.remote.RemoteUserRepository
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteUserRepositoryTest {

    @Test
    fun `getUsers returns 10 items on success`() = runBlocking {
        val sampleUsers = (1..10).map { id ->
            RemoteUserDto(
                id = id,
                name = "User $id",
                username = "user$id",
                email = "user$id@example.com"
            )
        }
        val repo = RemoteUserRepository(object : RemoteUserApiService {
            override suspend fun getUsers(): List<RemoteUserDto> = sampleUsers
            override suspend fun getUserById(id: Int): RemoteUserDto = sampleUsers.first { it.id == id }
        })

        val result = repo.getUsers()
        assertEquals(10, result.size)
        assertEquals("User 1", repo.getUserById(1).name)
    }

    @Test
    fun `getUsers returns empty list when server returns no data`() = runBlocking {
        val repo = RemoteUserRepository(object : RemoteUserApiService {
            override suspend fun getUsers(): List<RemoteUserDto> = emptyList()
            override suspend fun getUserById(id: Int): RemoteUserDto = error("Not found")
        })

        val result = repo.getUsers()
        assertTrue(result.isEmpty())
    }

    @Test(expected = IOException::class)
    fun `getUsers throws IOException when offline`(): Unit = runBlocking {
        val repo = RemoteUserRepository(object : RemoteUserApiService {
            override suspend fun getUsers(): List<RemoteUserDto> = throw IOException("No internet")
            override suspend fun getUserById(id: Int): RemoteUserDto = throw IOException("No internet")
        })

        repo.getUsers()
    }
}
