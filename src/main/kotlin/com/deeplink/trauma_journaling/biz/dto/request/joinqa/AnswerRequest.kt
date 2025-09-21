package com.deeplink.trauma_journaling.biz.dto.request.joinqa

import jakarta.validation.constraints.Size

data class AnswerRequest(
        val questionSeq: Int,
        val optionSeq: Int,
        @field:Size(max = 300, message = "직접 입력은 300자 이하로 입력해주세요.")
        val etcAnswer: String? = null
)