package com.deeplink.trauma_journaling.biz.dto.rabbit

data class LLMJobResult(
        val jobId: String,
        val html: String?,
        val question: String?,
        val model: String,
        val latency: Double
)