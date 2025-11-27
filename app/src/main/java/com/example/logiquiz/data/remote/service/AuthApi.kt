package com.example.logiquiz.data.remote.service

import com.example.logiquiz.data.remote.dto.LoginRequest
import com.example.logiquiz.data.remote.dto.LoginResponse
import com.example.logiquiz.data.remote.dto.MeStatsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    // 👇 Esto genera:  BASE_URL + "login"  ->  https://.../api/login
    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // 👇 Esto genera:  BASE_URL + "me/stats"  ->  https://.../api/me/stats
    @GET("me/stats")
    suspend fun getMyStats(
        @Header("Authorization") token: String   // "Bearer TU_TOKEN"
    ): Response<MeStatsResponse>
}
