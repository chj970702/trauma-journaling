package com.deeplink.trauma_journaling.biz.dto.response.feeling

data class FeelingQuestionResponse(
        var questionSeq: Int? = 0,
        var question: String? = null,
        var options: MutableList<FeelingOptionResponse> = mutableListOf()
)