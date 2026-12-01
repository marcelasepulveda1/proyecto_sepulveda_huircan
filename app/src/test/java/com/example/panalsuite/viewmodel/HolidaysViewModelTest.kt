package com.example.panalsuite.viewmodel

import com.example.panalsuite.repository.HolidayRepository
import com.example.panalsuite.model.Holiday
import com.example.panalsuite.testutil.MainDispatcherRule
import com.example.panalsuite.viewmodel.HolidaysViewModel
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** Mocked: HolidayRepository (external API). */
class HolidaysViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<HolidayRepository>()

    @Test
    fun load_success_showsHolidays() {
        coEvery { repository.upcomingHolidays() } returns listOf(Holiday("2026-12-25", "Navidad"))

        val state = HolidaysViewModel(repository).uiState.value

        assertFalse(state.isLoading)
        assertEquals("Navidad", state.holidays.single().name)
    }

    @Test
    fun load_error_thenRetryWorks() {
        coEvery { repository.upcomingHolidays() } throws IOException("no internet")
        val viewModel = HolidaysViewModel(repository)
        assertTrue(viewModel.uiState.value.hasError)

        coEvery { repository.upcomingHolidays() } returns emptyList()
        viewModel.load()

        assertFalse(viewModel.uiState.value.hasError)
    }
}
