package com.example.logiquiz.data.remote.client

import com.example.logiquiz.data.remote.service.AuthApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // 1) BASE_URL debe terminar en /api/
    private const val BASE_URL =
        "https://hyperalgesic-carlotta-adoringly.ngrok-free.dev/api/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val auth: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }
}
