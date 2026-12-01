package com.example.panalsuite.repository

import com.example.panalsuite.api.HolidayApi
import com.example.panalsuite.api.dto.HolidayDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

/** Mocked: HolidayApi (the external API) and today's date. */
class HolidayRepositoryTest {

    private val api = mockk<HolidayApi>()
    private val today = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 24) }
    private val repository = HolidayRepository(api) { today }

    @Test
    fun upcomingHolidays_onlyFutureOnes_sortedByDate() = runTest {
        coEvery { api.getHolidays(2026, "CL") } returns listOf(
            HolidayDto("2026-12-25", "Navidad", "Christmas Day"),
            HolidayDto("2026-09-18", "Independencia Nacional", "National Day"),
            HolidayDto("2026-12-08", "Inmaculada Concepción", "Immaculate Conception"),
            HolidayDto(null, "Sin fecha", "No date")
        )
        coEvery { api.getHolidays(2027, "CL") } returns listOf(HolidayDto("2027-01-01", null, "New Year's Day"))

        val result = repository.upcomingHolidays()

        assertEquals(listOf("2026-12-08", "2026-12-25", "2027-01-01"), result.map { it.date })
        assertEquals("New Year's Day", result.last().name)
    }
}
