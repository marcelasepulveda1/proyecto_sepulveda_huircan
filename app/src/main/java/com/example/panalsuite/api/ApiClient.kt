package com.example.panalsuite.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Builds one Retrofit client per server: our two microservices and the external API. */
object ApiClient {

    /** 10.0.2.2 is the computer's localhost as seen from the Android emulator. */
    const val USER_SERVICE_URL = "http://10.0.2.2:8081/api/v1/"
    const val TICKET_SERVICE_URL = "http://10.0.2.2:8082/api/v1/"

    /** External public API (Nager.Date) with the public holidays of each country. */
    const val HOLIDAY_API_URL = "https://date.nager.at/api/v3/"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val userApi: UserApi by lazy { retrofit(USER_SERVICE_URL).create(UserApi::class.java) }

    val ticketApi: TicketApi by lazy { retrofit(TICKET_SERVICE_URL).create(TicketApi::class.java) }

    val holidayApi: HolidayApi by lazy { retrofit(HOLIDAY_API_URL).create(HolidayApi::class.java) }
}
