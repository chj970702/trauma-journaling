package com.deeplink.trauma_journaling.biz.dto.request.feeling

data class FeelingAnswerRequest(
        val topicSeq: Int,
        val questionOptionList: List<FeelingQuestionOption>
)