package com.deeplink.trauma_journaling.biz.domain.writing

data class WritingFilter(
        val writingSeq: Int,
        val topicSeq: Int,
        val userSeq: Int,
        val content: String
)