package com.deeplink.trauma_journaling.biz.domain.thought

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

data class ThoughtVO(
        var batchId: String? = null,
        var jobId: String? = null,              // uuid
        var userSeq: Int = 0,                   // 사용자 일련번호
        var topicSeq: Int = 0,                  // 글쓰기 주제 일련번호
        var html: String? = null,               // 생각거리 본문
        var question: String? = null,           // 생각거리 질문
        var model: String? = null,              // LLM 모델
        var latency: Double? = 0.0,             // 요청 -> 응답 소요시간
        override var seq: Int = 0,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
): BaseVO(seq, createDate, updateDate)