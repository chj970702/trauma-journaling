package com.deeplink.trauma_journaling.biz.dto.response.joinqa

// 디폴트 값 null 이유 -> mybatis가 생성자 기본값 경로/세터 주입을 사용할 수 있도록
data class QuestionResponse(
        var questionSeq: Int? = null,
        var question: String? = null,
        var options: MutableList<OptionResponse> = mutableListOf()
)