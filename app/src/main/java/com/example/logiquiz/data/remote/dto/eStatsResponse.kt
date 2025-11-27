package com.example.logiquiz.data.remote.dto

data class MeStatsResponse(
    val message: String,
    val user: UserDto,
    val stats: StatsDto
)
