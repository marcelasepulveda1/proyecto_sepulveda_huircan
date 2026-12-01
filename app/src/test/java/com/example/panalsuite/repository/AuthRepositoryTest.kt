package com.example.panalsuite.repository

import com.example.panalsuite.api.UserApi
import com.example.panalsuite.api.dto.LoginRequestDto
import com.example.panalsuite.api.dto.UserDto
import com.example.panalsuite.model.Role
import com.example.panalsuite.testutil.TestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

/** Mocked: UserApi (the user-service microservice). */
class AuthRepositoryTest {

    private val api = mockk<UserApi>()
    private val repository = AuthRepository(api)

    @Test
    fun login_validCredentials_returnsUserFromServer() = runTest {
        coEvery { api.login(any()) } returns UserDto("supervisor@panalsuite.test", "Andrea Muñoz", "SUPERVISOR")

        val user = repository.login("  Supervisor@PanalSuite.test ", "Demo1234")

        assertEquals(Role.SUPERVISOR, user?.role)
        coVerify { api.login(LoginRequestDto("supervisor@panalsuite.test", "Demo1234")) }
    }

    @Test
    fun login_serverAnswers401_returnsNull() = runTest {
        coEvery { api.login(any()) } throws TestData.httpError(401)

        assertNull(repository.login("supervisor@panalsuite.test", "Demo1234"))
    }

    @Test
    fun login_serverDown_usesDemoAccounts() = runTest {
        coEvery { api.login(any()) } throws IOException("no connection")

        assertEquals("Camila Rojas", repository.login("solicitante@panalsuite.test", "Demo1234")?.name)
        assertNull(repository.login("solicitante@panalsuite.test", "Otra1234"))
    }

    @Test
    fun login_server500_usesDemoAccounts() = runTest {
        coEvery { api.login(any()) } throws TestData.httpError(500)

        assertEquals(Role.RESOLVER, repository.login("resolutor@panalsuite.test", "Demo1234")?.role)
    }

    @Test
    fun demoAccounts_oneForEachRole() {
        assertEquals(Role.SUPERVISOR, repository.demoAccountFor(Role.SUPERVISOR).user.role)
        assertEquals(4, repository.users().size)
    }
}
