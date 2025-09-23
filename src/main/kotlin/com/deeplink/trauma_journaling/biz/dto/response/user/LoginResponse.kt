package com.deeplink.trauma_journaling.biz.dto.response.user

data class LoginResponse(
        val success: Boolean,
        val message: String,
        val goToJoinQA: Boolean,
        val goToAgreeTerm: Boolean
)