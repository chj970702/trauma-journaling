package com.deeplink.trauma_journaling.biz.dto.thought

data class ThoughtCSVRow(
        val seq: Int? = 0,
        val post1: String? = null,
        val post2: String? = null,
        val post3: String? = null,
        val post4: String? = null,
        val html: String? = null,
        val question: String? = null
)