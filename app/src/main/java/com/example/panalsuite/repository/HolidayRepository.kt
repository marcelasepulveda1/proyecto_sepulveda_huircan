package com.example.panalsuite.repository

import com.example.panalsuite.api.HolidayApi
import com.example.panalsuite.model.Holiday
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Reads the public holidays of Chile from the external API (Nager.Date).
 * It is independent from our microservices and from the local tickets.
 */
class HolidayRepository(
    private val api: HolidayApi,
    private val today: () -> Calendar = { Calendar.getInstance() }
) {

    /** Holidays from today on, for this year and the next one, ordered by date. */
    suspend fun upcomingHolidays(): List<Holiday> {
        val now = today()
        val todayText = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now.time)
        val year = now.get(Calendar.YEAR)

        return (api.getHolidays(year) + api.getHolidays(year + 1))
            .mapNotNull { dto ->
                val date = dto.date ?: return@mapNotNull null
                Holiday(date = date, name = dto.localName ?: dto.name.orEmpty())
            }
            // ISO dates can be compared as text: "2026-12-08" > "2026-11-24"
            .filter { it.date >= todayText }
            .distinctBy { it.date to it.name }
            .sortedBy { it.date }
    }
}
