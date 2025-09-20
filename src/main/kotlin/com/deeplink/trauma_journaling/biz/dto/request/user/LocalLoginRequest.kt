package com.deeplink.trauma_journaling.biz.dto.request.user

data class LocalLoginRequest(
        val email: String,
        val password: String
)