package com.example.panalsuite.api

import com.example.panalsuite.api.dto.HolidayDto
import retrofit2.http.GET
import retrofit2.http.Path

/** External API (not ours): https://date.nager.at — public holidays by year and country. */
interface HolidayApi {

    @GET("PublicHolidays/{year}/{countryCode}")
    suspend fun getHolidays(
        @Path("year") year: Int,
        @Path("countryCode") countryCode: String = "CL"
    ): List<HolidayDto>
}
