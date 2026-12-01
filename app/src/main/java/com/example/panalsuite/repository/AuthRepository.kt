package com.example.panalsuite.repository

import com.example.panalsuite.api.UserApi
import com.example.panalsuite.api.dto.LoginRequestDto
import com.example.panalsuite.api.dto.toDomain
import com.example.panalsuite.model.Role
import com.example.panalsuite.model.User
import retrofit2.HttpException
import kotlin.coroutines.cancellation.CancellationException

/** Demo account used only for the academic MVP. No real credentials are stored. */
data class DemoAccount(val user: User, val password: String)

/**
 * Authenticates against the user-service microservice (POST /auth/login).
 * If the server cannot be reached, it falls back to the fictitious demo accounts.
 */
class AuthRepository(private val api: UserApi) {

    private val demoAccounts = listOf(
        DemoAccount(User("solicitante@panalsuite.test", "Camila Rojas", Role.REQUESTER), DEMO_PASSWORD),
        DemoAccount(User("resolutor@panalsuite.test", "Diego Fuentes", Role.RESOLVER), DEMO_PASSWORD),
        DemoAccount(User("resolutor2@panalsuite.test", "Valentina Soto", Role.RESOLVER), DEMO_PASSWORD),
        DemoAccount(User("supervisor@panalsuite.test", "Andrea Muñoz", Role.SUPERVISOR), DEMO_PASSWORD)
    )

    suspend fun login(email: String, password: String): User? {
        val normalizedEmail = email.trim().lowercase()
        return try {
            api.login(LoginRequestDto(normalizedEmail, password)).toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            // 401: the server answered that the email or password is wrong
            if (e.code() == HTTP_UNAUTHORIZED) null else loginOffline(normalizedEmail, password)
        } catch (e: Exception) {
            loginOffline(normalizedEmail, password)
        }
    }

    private fun loginOffline(email: String, password: String): User? =
        demoAccounts.firstOrNull { account ->
            account.user.email.equals(email, ignoreCase = true) && account.password == password
        }?.user

    fun demoAccountFor(role: Role): DemoAccount = demoAccounts.first { it.user.role == role }

    fun users(): List<User> = demoAccounts.map { it.user }

    companion object {
        private const val DEMO_PASSWORD = "Demo1234"
        private const val HTTP_UNAUTHORIZED = 401
    }
}
