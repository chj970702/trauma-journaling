package com.deeplink.trauma_journaling.biz.dto.response.writing

data class MyProjectResponse(
        val topic: String,
        val rowNo: Int,
        val writingResponseList: List<MyWritingResponse>
)