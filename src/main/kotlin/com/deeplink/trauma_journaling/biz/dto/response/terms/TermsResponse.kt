package com.deeplink.trauma_journaling.biz.dto.response.terms

data class TermsResponse(
        val seq: Int,
        val content: String,
        val requiredYn: String
)