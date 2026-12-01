package com.example.panalsuite.api

import com.example.panalsuite.api.dto.LoginRequestDto
import com.example.panalsuite.api.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints of our user-service microservice (Spring Boot, port 8081). */
interface UserApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): UserDto
}
