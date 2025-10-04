package com.deeplink.trauma_journaling.biz.dto.rabbit

data class LLMJob(
        val prompt: String,
        val userSeq: Int,
        val topicSeq: Int,
        val jobId: String
)