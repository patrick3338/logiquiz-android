package com.example.logiquiz.data.remote.dto

data class LoginResponse(
    val token: String,
    val user: UserDto
)
