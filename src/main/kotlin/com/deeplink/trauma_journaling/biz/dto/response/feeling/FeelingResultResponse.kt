package com.deeplink.trauma_journaling.biz.dto.response.feeling

data class FeelingResultResponse(
        val score: Int,
        val weather: String,
        val feedback: String
)