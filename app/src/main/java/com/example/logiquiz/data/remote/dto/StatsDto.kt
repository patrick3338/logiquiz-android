package com.example.logiquiz.data.remote.dto

data class StatsDto(
    val total_score: Int,
    val total_correct: Int,
    val total_wrong: Int,
    val streak_best: Int,
    val rank: Int
)
