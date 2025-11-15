package com.deeplink.trauma_journaling.biz.dto.response.user

data class LoginResponse(
        val goToJoinQA: Boolean = false,
        val goToAgreeTerm: Boolean = false
)