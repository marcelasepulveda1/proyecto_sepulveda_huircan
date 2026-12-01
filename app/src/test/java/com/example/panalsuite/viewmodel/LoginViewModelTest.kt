package com.example.panalsuite.viewmodel

import com.example.panalsuite.R
import com.example.panalsuite.local.SessionManager
import com.example.panalsuite.api.UserApi
import com.example.panalsuite.api.dto.UserDto
import com.example.panalsuite.repository.AuthRepository
import com.example.panalsuite.model.Role
import com.example.panalsuite.testutil.MainDispatcherRule
import com.example.panalsuite.testutil.TestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Mocked: UserApi (inside a real AuthRepository) and SessionManager (DataStore). */
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = mockk<UserApi>()
    private val sessionManager = mockk<SessionManager> {
        coEvery { saveSession(any()) } just runs
    }
    private val viewModel = LoginViewModel(AuthRepository(api), sessionManager)

    @Test
    fun invalidEmail_showsErrorWhileTyping() {
        viewModel.onEmailChange("camila@")

        assertEquals(R.string.error_email_invalid, viewModel.uiState.value.emailError)
        assertFalse(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun shortPassword_showsError() {
        viewModel.onPasswordChange("abc")

        assertEquals(R.string.error_password_length, viewModel.uiState.value.passwordError)
    }

    @Test
    fun login_emptyFields_doesNotCallServer() {
        viewModel.login()

        assertEquals(R.string.error_email_required, viewModel.uiState.value.emailError)
        coVerify(exactly = 0) { api.login(any()) }
    }

    @Test
    fun login_success_savesSession() {
        coEvery { api.login(any()) } returns UserDto("supervisor@panalsuite.test", "Andrea Muñoz", "SUPERVISOR")
        viewModel.fillDemoAccount(Role.SUPERVISOR)

        viewModel.login()

        assertTrue(viewModel.uiState.value.isLoggedIn)
        coVerify { sessionManager.saveSession(match { it.role == Role.SUPERVISOR }) }
    }

    @Test
    fun login_wrongPassword_showsInvalidCredentials() {
        coEvery { api.login(any()) } throws TestData.httpError(401)
        viewModel.onEmailChange("supervisor@panalsuite.test")
        viewModel.onPasswordChange("Clave1234")

        viewModel.login()

        assertEquals(R.string.error_invalid_credentials, viewModel.uiState.value.loginError)
        assertFalse(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun togglePasswordVisibility() {
        viewModel.onTogglePasswordVisibility()

        assertTrue(viewModel.uiState.value.isPasswordVisible)
        assertNull(viewModel.uiState.value.loginError)
    }
}
