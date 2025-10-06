package com.deeplink.trauma_journaling.biz.dto.response.writing

import java.util.*

data class WritingResponse(
        var topicSeq: Int = 0,
        var startDate: Date? = null,
        var endDate: Date? = null,
        var topic: String? = null,
        var status: String? = null,
        var startLabel: String? = null,
        var endLabel: String? = null
)