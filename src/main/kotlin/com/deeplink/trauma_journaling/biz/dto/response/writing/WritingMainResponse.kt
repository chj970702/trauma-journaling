package com.deeplink.trauma_journaling.biz.dto.response.writing

data class WritingMainResponse(
        val seq: Int,
        val topic: String,
        val status: String,
        val dDay: String?,
        val participantCnt: Int
)