package com.deeplink.trauma_journaling.biz.dto.response.writing

data class MyProjectResponse(
        val topicSeq: Int,
        val topic: String,
) {
        val writingResponseList: MutableList<MyWritingResponse> = mutableListOf()
}