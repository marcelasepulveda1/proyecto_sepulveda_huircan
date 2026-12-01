package com.example.panalsuite.api

import com.example.panalsuite.api.dto.StatusChangeDto
import com.example.panalsuite.api.dto.TicketDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints of our ticket-service microservice (Spring Boot, port 8082): full CRUD. */
interface TicketApi {

    @GET("tickets")
    suspend fun getTickets(): List<TicketDto>

    @POST("tickets")
    suspend fun createTicket(@Body ticket: TicketDto): TicketDto

    @PUT("tickets/{id}")
    suspend fun updateTicket(
        @Path("id") id: String,
        @Body ticket: TicketDto
    ): TicketDto

    @PATCH("tickets/{id}/status")
    suspend fun changeStatus(
        @Path("id") id: String,
        @Body request: StatusChangeDto
    ): TicketDto

    /** Response<Unit> because the server answers 204 No Content (empty body). */
    @DELETE("tickets/{id}")
    suspend fun deleteTicket(@Path("id") id: String): Response<Unit>
}
