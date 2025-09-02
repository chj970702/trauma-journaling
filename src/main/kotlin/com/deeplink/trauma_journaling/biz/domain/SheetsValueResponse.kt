package com.deeplink.trauma_journaling.biz.domain

data class SheetsValueResponse (
    val range: String? = null,
    val majorDimension: String? = null,
    val values: List<List<Any?>>? = null
)